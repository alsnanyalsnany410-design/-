package com.example.data.api

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import kotlin.math.min

/**
 * Validates, compresses, and builds multipart parts for image uploads.
 * Enforces allowed image MIME types, blocks executables, and respects server size limits (5MB default).
 */
object MultipartHelper {
    const val MAX_IMAGE_BYTES = 5 * 1024 * 1024 // 5MB
    private val ALLOWED_MIMES = setOf("image/jpeg", "image/jpg", "image/png", "image/webp")
    private val FORBIDDEN_EXTS = setOf("apk", "dex", "exe", "sh", "php", "js", "jar", "so")

    fun textPart(value: String): RequestBody =
        value.toRequestBody("text/plain".toMediaTypeOrNull())

    fun formPart(name: String, value: String): MultipartBody.Part =
        MultipartBody.Part.createFormData(name, value)

    sealed class FileBuildResult {
        data class Ok(val part: MultipartBody.Part) : FileBuildResult()
        data class Error(val message: String) : FileBuildResult()
    }

    fun buildImagePart(
        context: Context,
        uri: Uri,
        fieldName: String,
        maxBytes: Int = MAX_IMAGE_BYTES,
    ): FileBuildResult {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri)?.lowercase() ?: "image/jpeg"
        val displayName = getDisplayName(context, uri) ?: "photo.jpg"
        val ext = displayName.substringAfterLast('.', "jpg").lowercase()

        if (ext in FORBIDDEN_EXTS) {
            return FileBuildResult.Error("نوع الملف غير مسموح لأسباب أمنية.")
        }
        if (mime !in ALLOWED_MIMES && !mime.startsWith("image/")) {
            return FileBuildResult.Error("يرجى اختيار صورة بصيغة JPG أو PNG أو WEBP.")
        }

        val compressedBytes = compressImage(context, uri, maxBytes)
            ?: return FileBuildResult.Error("تعذر قراءة الصورة المختارة.")

        if (compressedBytes.size > maxBytes) {
            return FileBuildResult.Error("حجم الصورة يتجاوز الحد المسموح (5 ميجابايت).")
        }

        val body = compressedBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
        val safeName = if (ext in listOf("jpg", "jpeg", "png", "webp")) displayName else "upload.jpg"
        return FileBuildResult.Ok(MultipartBody.Part.createFormData(fieldName, safeName, body))
    }

    private fun compressImage(context: Context, uri: Uri, maxBytes: Int): ByteArray? {
        return try {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return null
            if (rawBytes.size <= 1_200_000) return rawBytes

            val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size) ?: return rawBytes
            val maxDim = 1600f
            val scale = min(1f, min(maxDim / bitmap.width, maxDim / bitmap.height))
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * scale).toInt().coerceAtLeast(1),
                    (bitmap.height * scale).toInt().coerceAtLeast(1),
                    true,
                )
            } else {
                bitmap
            }
            var quality = 85
            var output: ByteArray
            do {
                val stream = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, stream)
                output = stream.toByteArray()
                quality -= 10
            } while (output.size > maxBytes && quality >= 35)
            output
        } catch (_: Exception) {
            null
        }
    }

    private fun getDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        } catch (_: Exception) {
            null
        }
    }
}
