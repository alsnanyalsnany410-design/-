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

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

enum class ProbeStatus {
    OK_200,
    AUTH_401,
    FORBIDDEN_403,
    NOT_FOUND_404,
    VALIDATION_422,
    SERVER_500,
    HTTP_OTHER,
    JSON_ERROR,
    NETWORK_ERROR,
}

data class EndpointProbeResult(
    val label: String,
    val method: String,
    val path: String,
    val fullUrl: String,
    val httpCode: Int?,
    val latencyMs: Long,
    val status: ProbeStatus,
    val isExpectedHealthy: Boolean,
    val statusMessage: String,
    val responsePreview: String? = null,
)

fun classifyHttpProbeStatus(
    code: Int,
    expectAuthRejection: Boolean = false,
): Pair<ProbeStatus, String> = when (code) {
    in 200..299 -> ProbeStatus.OK_200 to if (expectAuthRejection) {
        "استجاب 200 (ملاحظة: تحقق من منطق التحقق من كلمة المرور في PHP)."
    } else {
        "200: نجاح — استجاب المسار بنجاح."
    }
    401 -> ProbeStatus.AUTH_401 to if (expectAuthRejection) {
        "401: المسار يعمل بشكل صحيح (رفض بيانات الدخول التجريبية غير الصحيحة)."
    } else {
        "401: المسار يعمل لكنه يتطلب مصادقة / تسجيل الدخول."
    }
    403 -> ProbeStatus.FORBIDDEN_403 to "403: المسار يعمل لكن الصلاحيات غير كافية."
    404 -> ProbeStatus.NOT_FOUND_404 to "404: المسار غير موجود أو خطأ في توجيه PHP / .htaccess."
    422 -> ProbeStatus.VALIDATION_422 to if (expectAuthRejection) {
        "422: المسار يعمل (تم الوصول لقواعد التحقق من البيانات)."
    } else {
        "422: بيانات الطلب غير صحيحة أو ناقصة."
    }
    in 500..599 -> ProbeStatus.SERVER_500 to "HTTP $code: خطأ داخلي في خادم PHP أو قاعدة البيانات."
    else -> ProbeStatus.HTTP_OTHER to "HTTP $code: استجابة غير متوقعة من الخادم."
}

data class ConnectionDiagnosticReport(
    val testedUrl: String,
    val normalizedBaseUrl: String,
    val isReachable: Boolean,
    val isApiValid: Boolean,
    val httpCode: Int?,
    val latencyMs: Long,
    val errorType: ConnectionErrorType?,
    val summaryMessage: String,
    val technicalDetails: String,
    val platformName: String? = null,
    val probePath: String,
    val endpoints: List<EndpointProbeResult> = emptyList(),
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
     * Performs a real 5-endpoint diagnostic test against the normalized `/api/v1/` Base URL:
     * 1. GET app/settings
     * 2. GET categories
     * 3. GET products
     * 4. GET meta/yemen-cities
     * 5. POST auth/login (invalid dummy credentials — expects HTTP 401/422, NOT 404)
     *
     * Never declares connection success just because the IP responded.
     */
    suspend fun diagnoseConnection(rawUrl: String): ConnectionDiagnosticReport {
        val validationError = ServerConfig.validateBaseUrl(rawUrl)
        if (validationError != null) {
            return ConnectionDiagnosticReport(
                testedUrl = rawUrl.trim(),
                normalizedBaseUrl = rawUrl.trim(),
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

        val config = ServerConfig(rawUrl)
        val normalized = config.baseUrl
        val probeClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()

        val startAll = System.currentTimeMillis()
        var detectedPlatformName: String? = null

        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val probes = mutableListOf<EndpointProbeResult>()

            // 1. GET app/settings
            val settingsProbe = probeGetEndpoint(
                client = probeClient,
                label = "إعدادات التطبيق",
                path = "app/settings",
                fullUrl = config.resolveEndpointUrl("app/settings"),
                validateJson = true,
                onJsonBody = { bodyText ->
                    val adapter = smartSolarMoshi.adapter<ApiEnvelope<AppSettingsData>>(
                        com.squareup.moshi.Types.newParameterizedType(
                            ApiEnvelope::class.java,
                            AppSettingsData::class.java,
                        )
                    )
                    val parsed = adapter.fromJson(bodyText)
                    detectedPlatformName = parsed?.data?.platform?.nameAr
                        ?: parsed?.data?.platform?.nameEn
                        ?: "SMART SOLAR"
                    parsed != null
                },
            )
            probes.add(settingsProbe)

            // If network completely unreachable on the very first probe, abort remaining probes quickly
            if (settingsProbe.status == ProbeStatus.NETWORK_ERROR) {
                val totalMs = System.currentTimeMillis() - startAll
                return@withContext ConnectionDiagnosticReport(
                    testedUrl = settingsProbe.fullUrl,
                    normalizedBaseUrl = normalized,
                    isReachable = false,
                    isApiValid = false,
                    httpCode = null,
                    latencyMs = totalMs,
                    errorType = ConnectionErrorType.NETWORK_OTHER,
                    summaryMessage = settingsProbe.statusMessage,
                    technicalDetails = buildDetailsText(normalized, probes),
                    probePath = "app/settings",
                    endpoints = probes,
                )
            }

            // 2. GET categories
            probes.add(
                probeGetEndpoint(
                    client = probeClient,
                    label = "التصنيفات",
                    path = "categories",
                    fullUrl = config.resolveEndpointUrl("categories"),
                    validateJson = true,
                )
            )

            // 3. GET products
            probes.add(
                probeGetEndpoint(
                    client = probeClient,
                    label = "المنتجات",
                    path = "products",
                    fullUrl = config.resolveEndpointUrl("products"),
                    validateJson = true,
                )
            )

            // 4. GET meta/yemen-cities
            probes.add(
                probeGetEndpoint(
                    client = probeClient,
                    label = "المدن اليمنية",
                    path = "meta/yemen-cities",
                    fullUrl = config.resolveEndpointUrl("meta/yemen-cities"),
                    validateJson = true,
                    onJsonBody = { bodyText ->
                        val adapter = smartSolarMoshi.adapter<ApiEnvelope<YemenCitiesData>>(
                            com.squareup.moshi.Types.newParameterizedType(
                                ApiEnvelope::class.java,
                                YemenCitiesData::class.java,
                            )
                        )
                        val parsed = adapter.fromJson(bodyText)
                        parsed != null && parsed.isRequestSuccessful && parsed.data != null
                    },
                )
            )

            // 5. POST auth/login with deliberately invalid credentials (expects 401/422, proving routing works)
            probes.add(
                probeLoginRoute(
                    client = probeClient,
                    fullUrl = config.resolveEndpointUrl("auth/login"),
                )
            )

            val totalMs = System.currentTimeMillis() - startAll
            val allHealthy = probes.all { it.isExpectedHealthy }
            val any404 = probes.any { it.status == ProbeStatus.NOT_FOUND_404 }
            val any500 = probes.any { it.status == ProbeStatus.SERVER_500 }
            val anyJsonErr = probes.any { it.status == ProbeStatus.JSON_ERROR }
            val productsRequiresAuth = probes.firstOrNull { it.path == "products" }?.status == ProbeStatus.AUTH_401
            val categoriesRequiresAuth = probes.firstOrNull { it.path == "categories" }?.status == ProbeStatus.AUTH_401
            val coreHealthy = settingsProbe.isExpectedHealthy &&
                probes.filter { it.path in listOf("categories", "products", "auth/login") }.all { it.isExpectedHealthy }

            val summary = when {
                allHealthy -> "تم الاتصال بنجاح بجميع مسارات API v1 الخمسة (${detectedPlatformName ?: "SMART SOLAR"}) — ${totalMs}ms"
                coreHealthy -> "المسارات الأساسية لـ API v1 تعمل بنجاح (${detectedPlatformName ?: "SMART SOLAR"}) مع ملاحظة في أحد المسارات الفرعية."
                any404 -> "تم الوصول إلى الخادم لكن توجد مسارات API غير موجودة (HTTP 404). تأكد أن الرابط ينتهي بـ /public/api/v1/ وأن توجيه PHP (.htaccess / index.php) مهيأ للمجلد الفرعي."
                any500 -> "تم الوصول إلى مسارات API v1 لكن خادم PHP أو قاعدة البيانات أعاد خطأ داخلياً (HTTP 500)."
                anyJsonErr -> "الخادم يستجيب لكن البيانات ليست JSON صالحاً. قد يطبع PHP تحذيرات أو صفحة HTML بدلاً من استجابة API."
                productsRequiresAuth || categoriesRequiresAuth -> "تم الوصول إلى API v1، لكن مسارات المنتجات/التصنيفات تتطلب تسجيل الدخول (401) — أتحها للزوار في PHP ليعمل التصفح دون دخول."
                else -> settingsProbe.statusMessage
            }

            ConnectionDiagnosticReport(
                testedUrl = settingsProbe.fullUrl,
                normalizedBaseUrl = normalized,
                isReachable = true,
                isApiValid = allHealthy || coreHealthy,
                httpCode = settingsProbe.httpCode,
                latencyMs = totalMs,
                errorType = when {
                    allHealthy || coreHealthy -> null
                    anyJsonErr -> ConnectionErrorType.JSON_PARSE_ERROR
                    else -> ConnectionErrorType.HTTP_ERROR
                },
                summaryMessage = summary,
                technicalDetails = buildDetailsText(normalized, probes),
                platformName = detectedPlatformName,
                probePath = "app/settings",
                endpoints = probes,
            )
        }
    }

    private fun probeGetEndpoint(
        client: OkHttpClient,
        label: String,
        path: String,
        fullUrl: String,
        validateJson: Boolean,
        onJsonBody: ((String) -> Boolean)? = null,
    ): EndpointProbeResult {
        val start = System.currentTimeMillis()
        return try {
            val req = Request.Builder()
                .url(fullUrl)
                .header("Accept", "application/json")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val latency = System.currentTimeMillis() - start
                val code = resp.code
                val bodyText = resp.body?.string()?.trim().orEmpty()
                val preview = bodyText.take(220)
                val (status, msg) = classifyHttpProbeStatus(code, expectAuthRejection = false)

                if (status == ProbeStatus.OK_200 && validateJson) {
                    val looksLikeJson = bodyText.startsWith("{") || bodyText.startsWith("[")
                    val jsonOk = if (!looksLikeJson) {
                        false
                    } else if (onJsonBody != null) {
                        try {
                            onJsonBody(bodyText)
                        } catch (_: Exception) {
                            false
                        }
                    } else {
                        true
                    }
                    if (!jsonOk) {
                        return@use EndpointProbeResult(
                            label = label,
                            method = "GET",
                            path = path,
                            fullUrl = fullUrl,
                            httpCode = code,
                            latencyMs = latency,
                            status = ProbeStatus.JSON_ERROR,
                            isExpectedHealthy = false,
                            statusMessage = "استجاب 200 لكن المحتوى ليس JSON متوافقاً مع عقد API v1.",
                            responsePreview = preview,
                        )
                    }
                }

                EndpointProbeResult(
                    label = label,
                    method = "GET",
                    path = path,
                    fullUrl = fullUrl,
                    httpCode = code,
                    latencyMs = latency,
                    status = status,
                    isExpectedHealthy = status == ProbeStatus.OK_200,
                    statusMessage = msg,
                    responsePreview = if (status != ProbeStatus.OK_200) preview else null,
                )
            }
        } catch (e: Exception) {
            val latency = System.currentTimeMillis() - start
            val classified = classifyNetworkException(e, fullUrl)
            EndpointProbeResult(
                label = label,
                method = "GET",
                path = path,
                fullUrl = fullUrl,
                httpCode = null,
                latencyMs = latency,
                status = ProbeStatus.NETWORK_ERROR,
                isExpectedHealthy = false,
                statusMessage = classified.message,
                responsePreview = e.javaClass.simpleName,
            )
        }
    }

    private fun probeLoginRoute(
        client: OkHttpClient,
        fullUrl: String,
    ): EndpointProbeResult {
        val start = System.currentTimeMillis()
        val jsonBody = """{"email":"probe-check@invalid.local","password":"000000","device_name":"smart-solar-probe"}"""
            .toRequestBody("application/json; charset=utf-8".toMediaType())
        return try {
            val req = Request.Builder()
                .url(fullUrl)
                .header("Accept", "application/json")
                .post(jsonBody)
                .build()
            client.newCall(req).execute().use { resp ->
                val latency = System.currentTimeMillis() - start
                val code = resp.code
                val preview = resp.body?.string()?.trim().orEmpty().take(220)
                val (status, msg) = classifyHttpProbeStatus(code, expectAuthRejection = true)
                EndpointProbeResult(
                    label = "اختبار مسار الدخول",
                    method = "POST",
                    path = "auth/login",
                    fullUrl = fullUrl,
                    httpCode = code,
                    latencyMs = latency,
                    status = status,
                    isExpectedHealthy = status == ProbeStatus.AUTH_401 || status == ProbeStatus.VALIDATION_422,
                    statusMessage = msg,
                    responsePreview = preview,
                )
            }
        } catch (e: Exception) {
            val latency = System.currentTimeMillis() - start
            val classified = classifyNetworkException(e, fullUrl)
            EndpointProbeResult(
                label = "اختبار مسار الدخول",
                method = "POST",
                path = "auth/login",
                fullUrl = fullUrl,
                httpCode = null,
                latencyMs = latency,
                status = ProbeStatus.NETWORK_ERROR,
                isExpectedHealthy = false,
                statusMessage = classified.message,
                responsePreview = e.javaClass.simpleName,
            )
        }
    }

    private fun buildDetailsText(normalizedBaseUrl: String, probes: List<EndpointProbeResult>): String {
        return buildString {
            appendLine("Base URL المُطبّق: $normalizedBaseUrl")
            probes.forEach { p ->
                val codeStr = p.httpCode?.toString() ?: "ERR"
                appendLine("• [${p.method} ${p.path}] -> HTTP $codeStr (${p.latencyMs}ms): ${p.statusMessage}")
                if (!p.responsePreview.isNullOrBlank()) {
                    appendLine("  الاستجابة: ${p.responsePreview.replace("\n", " ").take(140)}")
                }
            }
        }.trim()
    }
}
