package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.net.URI

private val Context.appPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "smart_solar_app_prefs"
)

/**
 * Single source of truth for the SMART SOLAR PHP API base URL.
 * Accepts any full HTTP/HTTPS URL regardless of IP, domain, folder depth, or API path.
 * Never hardcodes `/solar-admin` or `/api/v1/` segments.
 */
data class ServerConfig(
    val baseUrlInput: String = DEFAULT_BASE_URL,
) {
    /**
     * Normalized base URL guaranteed to end with `/` (as required by Retrofit),
     * without altering the scheme, host, port, folder names, or path segments entered by the user.
     */
    val baseUrl: String
        get() = normalizeBaseUrl(baseUrlInput)

    /**
     * Origin (`scheme://host[:port]`) extracted from the full URL.
     */
    val originUrl: String
        get() = try {
            val uri = URI(baseUrl)
            val portPart = if (uri.port > 0) ":${uri.port}" else ""
            "${uri.scheme}://${uri.host}$portPart"
        } catch (_: Exception) {
            baseUrl.trimEnd('/')
        }

    /**
     * Best-effort project root derived by stripping the trailing `/api/` segment
     * so relative PHP upload paths (e.g., `uploads/products/a.jpg`) resolve properly.
     */
    val assetBaseUrl: String
        get() {
            val normalized = baseUrl.trimEnd('/')
            val withoutApi = if (normalized.endsWith("/api", ignoreCase = true)) {
                normalized.dropLast(4)
            } else {
                normalized.replace(Regex("/api/v\\d+$", RegexOption.IGNORE_CASE), "")
            }
            return "${withoutApi.trimEnd('/')}/"
        }

    val isValid: Boolean
        get() = validateBaseUrl(baseUrlInput) == null

    companion object {
        const val DEFAULT_BASE_URL = "http://10.134.253.35/smart-solar234/api/"

        fun normalizeBaseUrl(raw: String): String {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return DEFAULT_BASE_URL
            val withScheme = when {
                trimmed.startsWith("http://", ignoreCase = true) ||
                    trimmed.startsWith("https://", ignoreCase = true) -> trimmed
                else -> "http://$trimmed"
            }
            // Remove query or fragment accidentally pasted into Base URL
            val cleaned = withScheme.substringBefore('#').substringBefore('?').trim()
            return if (cleaned.endsWith("/")) cleaned else "$cleaned/"
        }

        fun validateBaseUrl(raw: String): String? {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) {
                return "يرجى إدخال رابط الاتصال الكامل بالخادم."
            }
            if (trimmed.contains(" ")) {
                return "رابط الاتصال لا يجب أن يحتوي على مسافات."
            }
            val candidate = if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
                trimmed
            } else {
                return "يجب أن يبدأ الرابط بـ http:// أو https://"
            }
            return try {
                val uri = URI(candidate)
                val scheme = uri.scheme?.lowercase()
                if (scheme != "http" && scheme != "https") {
                    "يدعم التطبيق روابط http:// أو https:// فقط."
                } else if (uri.host.isNullOrBlank()) {
                    "الرابط لا يحتوي على عنوان IP أو اسم نطاق صحيح."
                } else {
                    null
                }
            } catch (_: Exception) {
                "صيغة الرابط غير صحيحة. مثال: $DEFAULT_BASE_URL"
            }
        }
    }
}

class AppPreferences(private val context: Context) {

    companion object {
        private val KEY_SERVER_BASE_URL = stringPreferencesKey("server_base_url")
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        private val KEY_CACHED_SETTINGS_JSON = stringPreferencesKey("cached_settings_json")
        private val KEY_SETTINGS_VERSION = stringPreferencesKey("settings_version")
        private val KEY_CACHED_PRODUCTS_JSON = stringPreferencesKey("cached_products_json")
        private val KEY_CACHED_CATEGORIES_JSON = stringPreferencesKey("cached_categories_json")
        private val KEY_CACHED_CATALOG_TS = longPreferencesKey("cached_catalog_timestamp")
    }

    val serverConfigFlow: Flow<ServerConfig> = context.appPrefsDataStore.data.map { prefs ->
        val saved = prefs[KEY_SERVER_BASE_URL]?.trim().orEmpty()
        ServerConfig(baseUrlInput = saved.ifEmpty { ServerConfig.DEFAULT_BASE_URL })
    }

    val onboardingDoneFlow: Flow<Boolean> = context.appPrefsDataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_DONE] ?: false
    }

    suspend fun getServerConfig(): ServerConfig = serverConfigFlow.first()

    suspend fun saveServerConfig(config: ServerConfig) {
        val normalized = ServerConfig.normalizeBaseUrl(config.baseUrlInput)
        context.appPrefsDataStore.edit { prefs ->
            prefs[KEY_SERVER_BASE_URL] = normalized
        }
    }

    suspend fun setOnboardingDone(done: Boolean = true) {
        context.appPrefsDataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_DONE] = done
        }
    }

    suspend fun saveCachedSettings(json: String, version: String?) {
        context.appPrefsDataStore.edit { prefs ->
            prefs[KEY_CACHED_SETTINGS_JSON] = json
            if (version != null) prefs[KEY_SETTINGS_VERSION] = version
        }
    }

    suspend fun getCachedSettingsJson(): String? =
        context.appPrefsDataStore.data.first()[KEY_CACHED_SETTINGS_JSON]

    suspend fun getCachedSettingsVersion(): String? =
        context.appPrefsDataStore.data.first()[KEY_SETTINGS_VERSION]

    suspend fun saveCachedProducts(json: String) {
        context.appPrefsDataStore.edit { prefs ->
            prefs[KEY_CACHED_PRODUCTS_JSON] = json
            prefs[KEY_CACHED_CATALOG_TS] = System.currentTimeMillis()
        }
    }

    suspend fun getCachedProductsJson(): String? =
        context.appPrefsDataStore.data.first()[KEY_CACHED_PRODUCTS_JSON]

    suspend fun saveCachedCategories(json: String) {
        context.appPrefsDataStore.edit { prefs ->
            prefs[KEY_CACHED_CATEGORIES_JSON] = json
        }
    }

    suspend fun getCachedCategoriesJson(): String? =
        context.appPrefsDataStore.data.first()[KEY_CACHED_CATEGORIES_JSON]

    suspend fun clearCachedCatalog() {
        context.appPrefsDataStore.edit { prefs ->
            prefs.remove(KEY_CACHED_PRODUCTS_JSON)
            prefs.remove(KEY_CACHED_CATEGORIES_JSON)
            prefs.remove(KEY_CACHED_CATALOG_TS)
        }
    }

    suspend fun getCachedCatalogTimestamp(): Long? =
        context.appPrefsDataStore.data.first()[KEY_CACHED_CATALOG_TS]
}
