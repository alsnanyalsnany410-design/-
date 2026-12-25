package com.example.data.api

import com.squareup.moshi.JsonDataException
import com.squareup.moshi.JsonEncodingException
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.json.JSONObject
import retrofit2.Response
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.net.UnknownServiceException
import javax.net.ssl.SSLException

enum class ConnectionErrorType {
    INVALID_URL,
    UNKNOWN_HOST,
    CONNECT_REFUSED,
    NO_ROUTE,
    TIMEOUT,
    SSL_ERROR,
    CLEARTEXT_BLOCKED,
    JSON_PARSE_ERROR,
    HTTP_ERROR,
    NETWORK_OTHER,
    UNKNOWN,
}

sealed class ApiResult<out T> {
    data class Success<out T>(
        val data: T,
        val message: String? = null,
        val isFromCache: Boolean = false,
    ) : ApiResult<T>()

    data class Error(
        val message: String,
        val code: Int? = null,
        val isUnauthorized: Boolean = false,
        val isConflict: Boolean = false,
        val isNetworkError: Boolean = false,
        val errorType: ConnectionErrorType = ConnectionErrorType.UNKNOWN,
        val technicalDetails: String? = null,
    ) : ApiResult<Nothing>()
}

fun mapHttpErrorMessage(code: Int, serverMessage: String? = null): String {
    if (!serverMessage.isNullOrBlank()) return serverMessage
    return when (code) {
        400 -> "طلب غير صالح (HTTP 400). تحقق من البيانات المرسلة."
        401 -> "غير مصرح أو انتهت الجلسة (HTTP 401). سجّل الدخول مرة أخرى."
        403 -> "الوصول مرفوض بسبب الصلاحيات (HTTP 403)."
        404 -> "الخادم يعمل لكن المسار المطلوب غير موجود (HTTP 404). تحقق من مسار API."
        405 -> "طريقة الطلب غير مدعومة لهذا المسار (HTTP 405)."
        409 -> "يوجد تعارض مع حالة العملية الحالية أو تم إرسال الطلب مسبقاً (HTTP 409)."
        422 -> "البيانات غير مكتملة أو غير مطابقة لشروط الخادم (HTTP 422)."
        429 -> "طلبات كثيرة جداً، انتظر قليلاً ثم أعد المحاولة (HTTP 429)."
        in 500..599 -> "خطأ داخلي في خادم PHP (HTTP $code). افحص سجل أخطاء الخادم."
        else -> "تعذر إتمام الطلب (رمز الحالة: HTTP $code)."
    }
}

internal fun extractErrorMessage(response: Response<*>): Pair<String?, String?> {
    return try {
        val raw = response.errorBody()?.string()?.trim().orEmpty()
        if (raw.isEmpty()) return null to null
        val preview = raw.take(260)
        val parsed = try {
            val json = JSONObject(raw)
            json.optString("message_ar").ifBlank {
                json.optString("message").ifBlank {
                    json.optString("error")
                }
            }.ifBlank { null }
        } catch (_: Exception) {
            null
        }
        parsed to preview
    } catch (_: Exception) {
        null to null
    }
}

fun classifyNetworkException(e: Throwable, attemptedUrl: String? = null): ApiResult.Error {
    val urlLine = attemptedUrl?.let { "\nالرابط: $it" }.orEmpty()
    return when (e) {
        is UnknownHostException -> ApiResult.Error(
            message = "تعذر العثور على عنوان الخادم (UnknownHostException). تأكد من اتصال الإنترنت/الواي فاي وصحة عنوان IP أو النطاق.",
            isNetworkError = true,
            errorType = ConnectionErrorType.UNKNOWN_HOST,
            technicalDetails = "${e.javaClass.simpleName}: ${e.message ?: "Host not resolved"}$urlLine",
        )
        is NoRouteToHostException -> ApiResult.Error(
            message = "لا يوجد مسار شبكة إلى الخادم (NoRouteToHostException). تأكد أن الهاتف والحاسوب متصلان بنفس شبكة Wi-Fi.",
            isNetworkError = true,
            errorType = ConnectionErrorType.NO_ROUTE,
            technicalDetails = "${e.javaClass.simpleName}: ${e.message ?: "No route to host"}$urlLine",
        )
        is ConnectException -> ApiResult.Error(
            message = "تم رفض الاتصال بالخادم (ConnectException). تحقق من تشغيل Apache/Nginx، والمنفذ (Port)، وجدار الحماية (Firewall)، وعنوان IP.",
            isNetworkError = true,
            errorType = ConnectionErrorType.CONNECT_REFUSED,
            technicalDetails = "${e.javaClass.simpleName}: ${e.message ?: "Connection refused"}$urlLine",
        )
        is SocketTimeoutException -> ApiResult.Error(
            message = "انتهت مهلة الاتصال بالخادم (SocketTimeoutException). قد يكون الخادم بطيئاً أو محجوباً بجدار الحماية أو الهاتف على شبكة مختلفة.",
            isNetworkError = true,
            errorType = ConnectionErrorType.TIMEOUT,
            technicalDetails = "${e.javaClass.simpleName}: ${e.message ?: "Timed out"}$urlLine",
        )
        is SSLException -> ApiResult.Error(
            message = "خطأ في شهادة الأمان HTTPS (SSLException). تحقق من صلاحية شهادة SSL أو جرّب رابط HTTP للشبكة المحلية فقط.",
            isNetworkError = true,
            errorType = ConnectionErrorType.SSL_ERROR,
            technicalDetails = "${e.javaClass.simpleName}: ${e.message ?: "SSL handshake failed"}$urlLine",
        )
        is UnknownServiceException -> ApiResult.Error(
            message = "نظام Android منع اتصال HTTP غير المشفر (Cleartext). راجع إعدادات الأمان في التطبيق.",
            isNetworkError = true,
            errorType = ConnectionErrorType.CLEARTEXT_BLOCKED,
            technicalDetails = "${e.javaClass.simpleName}: ${e.message ?: "Cleartext traffic blocked"}$urlLine",
        )
        is JsonDataException, is JsonEncodingException, is EOFException -> ApiResult.Error(
            message = "استجاب الخادم لكن صيغة البيانات ليست JSON متوقعة. قد يعرض PHP رسالة خطأ أو صفحة HTML بدلاً من API.",
            isNetworkError = false,
            errorType = ConnectionErrorType.JSON_PARSE_ERROR,
            technicalDetails = "${e.javaClass.simpleName}: ${e.message ?: "Invalid JSON format"}$urlLine",
        )
        is IOException -> ApiResult.Error(
            message = "فشل الاتصال الشبكي بالخادم: ${e.localizedMessage ?: e.javaClass.simpleName}",
            isNetworkError = true,
            errorType = ConnectionErrorType.NETWORK_OTHER,
            technicalDetails = "${e.javaClass.simpleName}: ${e.message ?: "IO error"}$urlLine",
        )
        else -> ApiResult.Error(
            message = "خطأ غير متوقع أثناء معالجة الاستجابة: ${e.localizedMessage ?: e.javaClass.simpleName}",
            errorType = ConnectionErrorType.UNKNOWN,
            technicalDetails = "${e.javaClass.simpleName}: ${e.message ?: "Unknown"}$urlLine",
        )
    }
}

suspend fun <T> safeApiCall(
    onUnauthorized: (suspend () -> Unit)? = null,
    block: suspend () -> Response<ApiEnvelope<T>>,
): ApiResult<T> {
    return try {
        val response = block()
        val code = response.code()
        val attemptedUrl = response.raw().request.url.toString()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null && !body.isRequestSuccessful) {
                return ApiResult.Error(
                    message = body.displayMessage() ?: "رفض الخادم تنفيذ العملية.",
                    code = code,
                    errorType = ConnectionErrorType.HTTP_ERROR,
                    technicalDetails = "HTTP $code | $attemptedUrl",
                )
            }
            val data = body?.data
            if (data != null) {
                ApiResult.Success(data, body.displayMessage())
            } else {
                @Suppress("UNCHECKED_CAST")
                ApiResult.Success(Unit as T, body?.displayMessage())
            }
        } else {
            val (serverMsg, rawPreview) = extractErrorMessage(response)
            if (code == 401) {
                onUnauthorized?.invoke()
            }
            val contentType = response.headers()["Content-Type"] ?: "unknown"
            val details = buildString {
                append("HTTP $code | Content-Type: $contentType\n")
                append("الرابط: $attemptedUrl")
                if (!rawPreview.isNullOrBlank()) {
                    append("\nالاستجابة: $rawPreview")
                }
            }
            ApiResult.Error(
                message = mapHttpErrorMessage(code, serverMsg),
                code = code,
                isUnauthorized = code == 401,
                isConflict = code == 409,
                errorType = ConnectionErrorType.HTTP_ERROR,
                technicalDetails = details,
            )
        }
    } catch (e: Exception) {
        classifyNetworkException(e)
    }
}

val smartSolarMoshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()
