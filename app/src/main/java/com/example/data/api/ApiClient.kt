package com.example.data.api

import com.example.data.preferences.AppPreferences
import com.example.data.preferences.ServerConfig
import com.example.data.security.SecureTokenStore
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

data class ConnectionDiagnosticReport(
    val testedUrl: String,
    val isReachable: Boolean,
    val isApiValid: Boolean,
    val httpCode: Int?,
    val latencyMs: Long,
    val errorType: ConnectionErrorType?,
    val summaryMessage: String,
    val technicalDetails: String,
    val platformName: String? = null,
    val probePath: String,
)

/**
 * Centralized API manager for SMART SOLAR.
 * Rebuilds Retrofit cleanly from ONE single saved Base URL (zero hardcoded `/solar-admin` or `/api/v1/`).
 * Never logs Authorization Bearer tokens, passwords, or request/response bodies.
 */
class ApiClient(
    private val appPreferences: AppPreferences,
    private val tokenStore: SecureTokenStore,
) {
    private val authHeaderInterceptor = Interceptor { chain ->
        val original = chain.request()
        val builder = original.newBuilder()
            .header("Accept", "application/json")
        val token = tokenStore.getCachedTokenSync()
        if (!token.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $token")
        }
        chain.proceed(builder.build())
    }

    private val safeLoggingInterceptor = HttpLoggingInterceptor().apply {
        // BASIC logs method, URL, status code, and duration ONLY — never bodies or auth headers.
        level = HttpLoggingInterceptor.Level.BASIC
        redactHeader("Authorization")
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(40, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .addInterceptor(authHeaderInterceptor)
        .addInterceptor(safeLoggingInterceptor)
        .build()

    @Volatile
    private var currentConfig: ServerConfig = ServerConfig()

    @Volatile
    private var currentRetrofit: Retrofit = buildRetrofit(currentConfig.baseUrl)

    @Volatile
    private var currentApi: SmartSolarApiService = currentRetrofit.create(SmartSolarApiService::class.java)

    val api: SmartSolarApiService
        get() = currentApi

    fun getCurrentConfig(): ServerConfig = currentConfig

    @Synchronized
    fun setConfig(config: ServerConfig) {
        val normalized = ServerConfig(ServerConfig.normalizeBaseUrl(config.baseUrlInput))
        currentConfig = normalized
        currentRetrofit = buildRetrofit(normalized.baseUrl)
        currentApi = currentRetrofit.create(SmartSolarApiService::class.java)
    }

    suspend fun refreshConfigFromStore() {
        setConfig(appPreferences.getServerConfig())
    }

    /**
     * Resolves relative or absolute image paths returned by PHP API against the active Base URL.
     */
    fun resolveAssetUrl(path: String?): String? {
        if (path.isNullOrBlank()) return null
        val trimmed = path.trim()
        if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
            return trimmed
        }
        val origin = currentConfig.originUrl.trimEnd('/')
        val assetRoot = currentConfig.assetBaseUrl.trimEnd('/')
        return when {
            trimmed.startsWith("/") -> "$origin$trimmed"
            else -> "$assetRoot/$trimmed"
        }
    }

    private fun buildRetrofit(normalizedBaseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(normalizedBaseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(smartSolarMoshi))
            .build()
    }

    /**
     * Performs a real diagnostic connection test against the explicit full Base URL.
     * Uses `app/settings` first (the documented endpoint), and if it returns 404/non-JSON it
     * reports clearly whether the server itself IS reachable vs. endpoint mismatch.
     */
    suspend fun diagnoseConnection(rawUrl: String): ConnectionDiagnosticReport {
        val validationError = ServerConfig.validateBaseUrl(rawUrl)
        if (validationError != null) {
            return ConnectionDiagnosticReport(
                testedUrl = rawUrl.trim(),
                isReachable = false,
                isApiValid = false,
                httpCode = null,
                latencyMs = 0L,
                errorType = ConnectionErrorType.INVALID_URL,
                summaryMessage = validationError,
                technicalDetails = "صيغة الرابط المدخل غير صالحة: \"$rawUrl\"",
                probePath = "",
            )
        }

        val normalized = ServerConfig.normalizeBaseUrl(rawUrl)
        val probeClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()

        val primaryUrl = "${normalized}app/settings"
        val start = System.currentTimeMillis()

        return try {
            val req = Request.Builder()
                .url(primaryUrl)
                .header("Accept", "application/json")
                .get()
                .build()

            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                probeClient.newCall(req).execute().use { resp ->
                    val latency = System.currentTimeMillis() - start
                    val code = resp.code
                    val contentType = resp.header("Content-Type") ?: "غير محدد"
                    val bodyText = resp.body?.string()?.trim().orEmpty()
                    val preview = bodyText.take(260)

                    when {
                        resp.isSuccessful -> {
                            // Try parsing JSON envelope
                            val adapter = smartSolarMoshi.adapter<ApiEnvelope<AppSettingsData>>(
                                com.squareup.moshi.Types.newParameterizedType(
                                    ApiEnvelope::class.java,
                                    AppSettingsData::class.java,
                                )
                            )
                            val parsed = try {
                                adapter.fromJson(bodyText)
                            } catch (je: Exception) {
                                return@use ConnectionDiagnosticReport(
                                    testedUrl = primaryUrl,
                                    isReachable = true,
                                    isApiValid = false,
                                    httpCode = code,
                                    latencyMs = latency,
                                    errorType = ConnectionErrorType.JSON_PARSE_ERROR,
                                    summaryMessage = "الخادم يستجيب (HTTP $code) لكن البيانات المسترجعة ليست JSON متوافقاً مع عقد API.",
                                    technicalDetails = "HTTP $code (${latency}ms) | Content-Type: $contentType\nالاستجابة: $preview\nخطأ التحليل: ${je.message}",
                                    probePath = "app/settings",
                                )
                            }
                            val name = parsed?.data?.platform?.nameAr
                                ?: parsed?.data?.platform?.nameEn
                                ?: "SMART SOLAR"
                            ConnectionDiagnosticReport(
                                testedUrl = primaryUrl,
                                isReachable = true,
                                isApiValid = true,
                                httpCode = code,
                                latencyMs = latency,
                                errorType = null,
                                summaryMessage = "تم الاتصال بنجاح بالمنصة: $name (${latency}ms)",
                                technicalDetails = "HTTP $code | Content-Type: $contentType | زمن الاستجابة: ${latency}ms\nالرابط المختبر: $primaryUrl",
                                platformName = name,
                                probePath = "app/settings",
                            )
                        }
                        code == 404 -> {
                            // Fallback probe to `categories` strictly to verify if API base works without /app/settings
                            val secondaryUrl = "${normalized}categories"
                            val secondaryResult = probeStatusOnly(probeClient, secondaryUrl)
                            val extraHint = if (secondaryResult.first in 200..299) {
                                "لكن المسار categories استجاب بنجاح (HTTP ${secondaryResult.first}) — قد لا يكون /app/settings موجوداً في نسخة PHP هذه."
                            } else if (secondaryResult.first != null) {
                                "والمسار categories أعاد HTTP ${secondaryResult.first}."
                            } else {
                                "تعذر أيضاً الوصول إلى categories."
                            }
                            ConnectionDiagnosticReport(
                                testedUrl = primaryUrl,
                                isReachable = true,
                                isApiValid = false,
                                httpCode = code,
                                latencyMs = latency,
                                errorType = ConnectionErrorType.HTTP_ERROR,
                                summaryMessage = "تم الوصول إلى الخادم لكن المسار app/settings غير موجود (HTTP 404). $extraHint",
                                technicalDetails = "HTTP $code (${latency}ms) | Content-Type: $contentType\nالرابط: $primaryUrl\nالاستجابة: $preview",
                                probePath = "app/settings",
                            )
                        }
                        else -> ConnectionDiagnosticReport(
                            testedUrl = primaryUrl,
                            isReachable = true,
                            isApiValid = false,
                            httpCode = code,
                            latencyMs = latency,
                            errorType = ConnectionErrorType.HTTP_ERROR,
                            summaryMessage = mapHttpErrorMessage(code),
                            technicalDetails = "HTTP $code (${latency}ms) | Content-Type: $contentType\nالرابط: $primaryUrl\nالاستجابة: $preview",
                            probePath = "app/settings",
                        )
                    }
                }
            }
        } catch (e: Exception) {
            val latency = System.currentTimeMillis() - start
            val classified = classifyNetworkException(e, primaryUrl)
            ConnectionDiagnosticReport(
                testedUrl = primaryUrl,
                isReachable = false,
                isApiValid = false,
                httpCode = classified.code,
                latencyMs = latency,
                errorType = classified.errorType,
                summaryMessage = classified.message,
                technicalDetails = "${classified.technicalDetails ?: e.javaClass.simpleName}\nالزمن قبل الفشل: ${latency}ms",
                probePath = "app/settings",
            )
        }
    }

    private fun probeStatusOnly(client: OkHttpClient, url: String): Pair<Int?, String?> {
        return try {
            val req = Request.Builder().url(url).header("Accept", "application/json").get().build()
            client.newCall(req).execute().use { resp -> resp.code to resp.header("Content-Type") }
        } catch (e: Exception) {
            null to e.javaClass.simpleName
        }
    }
}
