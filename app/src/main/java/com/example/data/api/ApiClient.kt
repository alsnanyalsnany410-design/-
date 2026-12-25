package com.example.data.api

import com.example.data.preferences.AppPreferences
import com.example.data.preferences.ServerConfig
import com.example.data.security.SecureTokenStore
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Centralized API manager for SMART SOLAR.
 * Supports changing the server IP, project path, and API path at runtime without restarting the app.
 * Never logs Authorization Bearer tokens or passwords.
 */
class ApiClient(
    private val appPreferences: AppPreferences,
    private val tokenStore: SecureTokenStore,
) {
    @Volatile
    private var currentConfig: ServerConfig = ServerConfig()

    fun getCurrentConfig(): ServerConfig = currentConfig

    fun setConfig(config: ServerConfig) {
        currentConfig = config
    }

    suspend fun refreshConfigFromStore() {
        currentConfig = appPreferences.getServerConfig()
    }

    /**
     * Resolves relative or absolute image paths returned by PHP API.
     */
    fun resolveAssetUrl(path: String?): String? {
        if (path.isNullOrBlank()) return null
        val trimmed = path.trim()
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) return trimmed
        val origin = currentConfig.originUrl.trimEnd('/')
        val projectPrefix = currentConfig.projectPath.trim().trim('/')
        return when {
            trimmed.startsWith("/") && projectPrefix.isNotEmpty() && !trimmed.startsWith("/$projectPrefix") ->
                "$origin/$projectPrefix$trimmed"
            trimmed.startsWith("/") -> "$origin$trimmed"
            projectPrefix.isNotEmpty() -> "$origin/$projectPrefix/$trimmed"
            else -> "$origin/$trimmed"
        }
    }

    private val dynamicBaseUrlInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val targetBase = currentConfig.baseUrl.toHttpUrlOrNull()
        val request = if (targetBase != null) {
            val placeholderPrefix = "/api/v1/"
            val relativePath = originalRequest.url.encodedPath
                .removePrefix(placeholderPrefix)
                .trimStart('/')
            val newUrlBuilder = targetBase.newBuilder()
                .addEncodedPathSegments(relativePath)
            // Preserve query parameters
            originalRequest.url.queryParameterNames.forEach { name ->
                originalRequest.url.queryParameterValues(name).forEach { value ->
                    newUrlBuilder.addQueryParameter(name, value)
                }
            }
            originalRequest.newBuilder().url(newUrlBuilder.build()).build()
        } else {
            originalRequest
        }
        chain.proceed(request)
    }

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
        // BASIC logs method, URL, status code, and duration ONLY — never request/response bodies or auth tokens.
        level = HttpLoggingInterceptor.Level.BASIC
        redactHeader("Authorization")
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .addInterceptor(dynamicBaseUrlInterceptor)
        .addInterceptor(authHeaderInterceptor)
        .addInterceptor(safeLoggingInterceptor)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("http://10.46.17.35/api/v1/") // Dynamically rewritten by dynamicBaseUrlInterceptor
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(smartSolarMoshi))
        .build()

    val api: SmartSolarApiService = retrofit.create(SmartSolarApiService::class.java)

    /**
     * Tests connectivity against an explicit ServerConfig using GET /app/settings.
     */
    suspend fun testConnection(config: ServerConfig): ApiResult<AppSettingsData> {
        val tempRetrofit = Retrofit.Builder()
            .baseUrl(config.baseUrl)
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .build()
            )
            .addConverterFactory(MoshiConverterFactory.create(smartSolarMoshi))
            .build()
        val tempService = tempRetrofit.create(SmartSolarApiService::class.java)
        return safeApiCall { tempService.getAppSettings() }
    }
}
