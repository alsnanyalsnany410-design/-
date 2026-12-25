package com.example.data.api

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed class ApiResult<out T> {
    data class Success<out T>(val data: T, val message: String? = null) : ApiResult<T>()
    data class Error(
        val message: String,
        val code: Int? = null,
        val isUnauthorized: Boolean = false,
        val isConflict: Boolean = false,
        val isNetworkError: Boolean = false,
    ) : ApiResult<Nothing>()
}

fun mapHttpErrorMessage(code: Int, serverMessage: String? = null): String {
    if (!serverMessage.isNullOrBlank()) return serverMessage
    return when (code) {
        400 -> "طلب غير صالح، يرجى التحقق من البيانات المدخلة."
        401 -> "انتهت جلسة الدخول، يرجى تسجيل الدخول مرة أخرى."
        403 -> "لا يمكن تنفيذ العملية بسبب صلاحيات الحساب."
        404 -> "المسار أو العنصر المطلوب غير موجود على الخادم."
        409 -> "تم تنفيذ هذا الطلب مسبقاً أو يوجد تعارض مع حالة العملية الحالية."
        422 -> "البيانات المدخلة غير مكتملة أو غير مطابقة لشروط الخادم."
        429 -> "تم إرسال طلبات كثيرة جداً، يرجى الانتظار قليلاً والمحاولة مرة أخرى."
        in 500..599 -> "حدث خطأ داخلي في الخادم. يرجى المحاولة لاحقاً."
        else -> "تعذر إتمام الطلب (رمز الحالة: $code)."
    }
}

private fun extractErrorMessage(response: Response<*>): String? {
    return try {
        val raw = response.errorBody()?.string() ?: return null
        val json = JSONObject(raw)
        val msg = json.optString("message_ar").ifBlank {
            json.optString("message").ifBlank {
                json.optString("error")
            }
        }
        msg.ifBlank { null }
    } catch (_: Exception) {
        null
    }
}

suspend fun <T> safeApiCall(
    onUnauthorized: (suspend () -> Unit)? = null,
    block: suspend () -> Response<ApiEnvelope<T>>,
): ApiResult<T> {
    return try {
        val response = block()
        val code = response.code()
        if (response.isSuccessful) {
            val body = response.body()
            if (body?.success == false) {
                return ApiResult.Error(
                    message = body.displayMessage() ?: "تعذر تنفيذ العملية على الخادم.",
                    code = code,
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
            val serverMsg = extractErrorMessage(response)
            if (code == 401) {
                onUnauthorized?.invoke()
            }
            ApiResult.Error(
                message = mapHttpErrorMessage(code, serverMsg),
                code = code,
                isUnauthorized = code == 401,
                isConflict = code == 409,
            )
        }
    } catch (_: UnknownHostException) {
        ApiResult.Error(
            message = "لا يوجد اتصال بالخادم. تحقق من اتصال الشبكة أو عنوان IP في الإعدادات.",
            isNetworkError = true,
        )
    } catch (_: SocketTimeoutException) {
        ApiResult.Error(
            message = "انتهت مهلة الاتصال بالخادم. تأكد من توفر الخادم على الشبكة.",
            isNetworkError = true,
        )
    } catch (e: IOException) {
        ApiResult.Error(
            message = "تعذر الاتصال بالخادم: ${e.localizedMessage ?: "خطأ شبكة"}",
            isNetworkError = true,
        )
    } catch (e: Exception) {
        ApiResult.Error(
            message = "حدث خطأ غير متوقع أثناء معالجة الاستجابة: ${e.localizedMessage ?: ""}".trim()
        )
    }
}

val smartSolarMoshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()
