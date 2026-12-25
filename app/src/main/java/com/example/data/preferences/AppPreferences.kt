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
     * Normalized base URL guaranteed to end with `/api/v1/` (or user-specified `/api/vN/`)
     * without duplicating `/api/v1/` segments or hardcoding any folder name.
     */
    val baseUrl: String
        get() = normalizeBaseUrl(baseUrlInput)

    /**
     * Indicates whether normalization automatically upgraded/adjusted the raw input
     * (e.g., appended `/v1/` to `/api/` or collapsed duplicated `/api/v1/api/v1/`).
     */
    val wasNormalizedFromInput: Boolean
        get() = baseUrlInput.trim().isNotEmpty() && baseUrlInput.trim() != baseUrl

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
     * Project public root derived by stripping the trailing `/api/v<N>` (or `/api`) segment
     * so relative PHP upload paths (e.g., `uploads/products/a.jpg`) resolve accurately.
     */
    val assetBaseUrl: String
        get() {
            val normalized = baseUrl.trimEnd('/')
            val withoutApi = when {
                API_VERSION_SUFFIX_REGEX.containsMatchIn(normalized) ->
                    normalized.replace(API_VERSION_SUFFIX_REGEX, "")
                normalized.endsWith("/api", ignoreCase = true) ->
                    normalized.dropLast(4)
                else -> normalized
            }
            return "${withoutApi.trimEnd('/')}/"
        }

    val isValid: Boolean
        get() = validateBaseUrl(baseUrlInput) == null

    /**
     * Joins a relative API endpoint safely onto [baseUrl] with zero double slashes
     * or duplicated `/api/v1/` segments.
     */
    fun resolveEndpointUrl(relativePath: String): String {
        val cleanBase = baseUrl.trimEnd('/')
        val cleanRel = relativePath.trim().trimStart('/')
            .replace(Regex("^api/v\\d+/", RegexOption.IGNORE_CASE), "")
            .replace(Regex("^api/", RegexOption.IGNORE_CASE), "")
        return "$cleanBase/$cleanRel"
    }

    companion object {
        const val DEFAULT_BASE_URL = "http://10.134.253.35/smart-solar234/public/api/v1/"
        const val API_PATH_SUFFIX = "api/v1/"
        const val URL_SCHEMA_VERSION = 2

        private val API_VERSION_SUFFIX_REGEX = Regex("/api/v(\\d+)$", RegexOption.IGNORE_CASE)
        private val DUPLICATE_API_V_REGEX = Regex("(/api/v\\d+)(?:/api/v\\d+)+", RegexOption.IGNORE_CASE)
        private val DUPLICATE_SLASHES_REGEX = Regex("/{2,}")

        fun normalizeBaseUrl(raw: String): String {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return DEFAULT_BASE_URL
            val withScheme = when {
                trimmed.startsWith("http://", ignoreCase = true) ||
                    trimmed.startsWith("https://", ignoreCase = true) -> trimmed
                else -> "http://$trimmed"
            }
            // Strip any accidentally pasted query string or fragment
            val withoutQuery = withScheme.substringBefore('#').substringBefore('?').trim()
            val schemeSplitIdx = withoutQuery.indexOf("://")
            val scheme = if (schemeSplitIdx > 0) withoutQuery.substring(0, schemeSplitIdx + 3) else "http://"
            val rest = if (schemeSplitIdx > 0) withoutQuery.substring(schemeSplitIdx + 3) else withoutQuery

            // Collapse accidental repeated slashes in path (keep host untouched)
            val firstSlash = rest.indexOf('/')
            val authority = if (firstSlash >= 0) rest.substring(0, firstSlash) else rest
            var path = if (firstSlash >= 0) {
                rest.substring(firstSlash).replace(DUPLICATE_SLASHES_REGEX, "/")
            } else {
                ""
            }
            path = path.trimEnd('/')

            // Deduplicate any repeated `/api/v1/api/v1` segments
            path = path.replace(DUPLICATE_API_V_REGEX, "$1")

            // Enforce `/api/v1` cleanly without duplicating existing `/api/vN`
            path = when {
                API_VERSION_SUFFIX_REGEX.containsMatchIn(path) -> path
                path.endsWith("/api", ignoreCase = true) -> "$path/v1"
                path.isEmpty() -> "/api/v1"
                else -> "$path/api/v1"
            }

            return "$scheme$authority$path/"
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
        private val KEY_URL_SCHEMA_VERSION = longPreferencesKey("server_url_schema_version")
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        private val KEY_CACHED_SETTINGS_JSON = stringPreferencesKey("cached_settings_json")
        private val KEY_SETTINGS_VERSION = stringPreferencesKey("settings_version")
        private val KEY_CACHED_PRODUCTS_JSON = stringPreferencesKey("cached_products_json")
        private val KEY_CACHED_CATEGORIES_JSON = stringPreferencesKey("cached_categories_json")
        private val KEY_CACHED_CATALOG_TS = longPreferencesKey("cached_catalog_timestamp")
    }

    val serverConfigFlow: Flow<ServerConfig> = context.appPrefsDataStore.data.map { prefs ->
        val saved = prefs[KEY_SERVER_BASE_URL]?.trim().orEmpty()
        val version = prefs[KEY_URL_SCHEMA_VERSION] ?: 1L
        val candidate = when {
            saved.isEmpty() -> ServerConfig.DEFAULT_BASE_URL
            // Auto-migrate legacy broken URL missing `/public/api/v1/` if it was the exact old default
            version < ServerConfig.URL_SCHEMA_VERSION &&
                saved.trimEnd('/').equals("http://10.134.253.35/smart-solar234/api", ignoreCase = true) ->
                ServerConfig.DEFAULT_BASE_URL
            version < ServerConfig.URL_SCHEMA_VERSION &&
                saved.trimEnd('/').equals("http://10.46.17.35/solar-admin/api/v1", ignoreCase = true) ->
                ServerConfig.DEFAULT_BASE_URL
            else -> ServerConfig.normalizeBaseUrl(saved)
        }
        ServerConfig(baseUrlInput = candidate)
    }

    val onboardingDoneFlow: Flow<Boolean> = context.appPrefsDataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_DONE] ?: false
    }

    suspend fun getServerConfig(): ServerConfig {
        val current = serverConfigFlow.first()
        // Persist migrated normalized URL immediately so old `/api/` entries are cleaned up on disk
        val prefs = context.appPrefsDataStore.data.first()
        val saved = prefs[KEY_SERVER_BASE_URL]?.trim().orEmpty()
        val version = prefs[KEY_URL_SCHEMA_VERSION] ?: 1L
        if (version < ServerConfig.URL_SCHEMA_VERSION || (saved.isNotEmpty() && saved != current.baseUrl)) {
            saveServerConfig(current)
        }
        return current
    }

    suspend fun saveServerConfig(config: ServerConfig) {
        val normalized = ServerConfig.normalizeBaseUrl(config.baseUrlInput)
        context.appPrefsDataStore.edit { prefs ->
            prefs[KEY_SERVER_BASE_URL] = normalized
            prefs[KEY_URL_SCHEMA_VERSION] = ServerConfig.URL_SCHEMA_VERSION.toLong()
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
