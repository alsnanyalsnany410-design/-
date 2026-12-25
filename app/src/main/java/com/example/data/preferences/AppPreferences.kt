package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.appPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "smart_solar_app_prefs"
)

data class ServerConfig(
    val host: String = DEFAULT_HOST,
    val projectPath: String = DEFAULT_PROJECT_PATH,
    val apiPath: String = DEFAULT_API_PATH,
) {
    val baseUrl: String
        get() {
            val cleanHost = host.trim().trimEnd('/')
            val cleanProject = projectPath.trim().trim('/').let { if (it.isEmpty()) "" else "/$it" }
            val cleanApi = apiPath.trim().trim('/').let { if (it.isEmpty()) "" else "/$it" }
            // Prevent duplicate /v1 segments
            val combined = "$cleanProject$cleanApi".replace(Regex("/v1/+v1"), "/v1")
            val normalizedHost = if (cleanHost.startsWith("http://") || cleanHost.startsWith("https://")) {
                cleanHost
            } else {
                "http://$cleanHost"
            }
            return "$normalizedHost$combined/"
        }

    val originUrl: String
        get() {
            val cleanHost = host.trim().trimEnd('/')
            return if (cleanHost.startsWith("http://") || cleanHost.startsWith("https://")) {
                cleanHost
            } else {
                "http://$cleanHost"
            }
        }

    companion object {
        const val DEFAULT_HOST = "http://10.46.17.35"
        const val DEFAULT_PROJECT_PATH = "/solar-admin"
        const val DEFAULT_API_PATH = "/api/v1/"
    }
}

class AppPreferences(private val context: Context) {

    companion object {
        private val KEY_SERVER_HOST = stringPreferencesKey("server_host")
        private val KEY_PROJECT_PATH = stringPreferencesKey("project_path")
        private val KEY_API_PATH = stringPreferencesKey("api_path")
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        private val KEY_CACHED_SETTINGS_JSON = stringPreferencesKey("cached_settings_json")
        private val KEY_SETTINGS_VERSION = stringPreferencesKey("settings_version")
    }

    val serverConfigFlow: Flow<ServerConfig> = context.appPrefsDataStore.data.map { prefs ->
        ServerConfig(
            host = prefs[KEY_SERVER_HOST] ?: ServerConfig.DEFAULT_HOST,
            projectPath = prefs[KEY_PROJECT_PATH] ?: ServerConfig.DEFAULT_PROJECT_PATH,
            apiPath = prefs[KEY_API_PATH] ?: ServerConfig.DEFAULT_API_PATH,
        )
    }

    val onboardingDoneFlow: Flow<Boolean> = context.appPrefsDataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_DONE] ?: false
    }

    suspend fun getServerConfig(): ServerConfig = serverConfigFlow.first()

    suspend fun saveServerConfig(config: ServerConfig) {
        context.appPrefsDataStore.edit { prefs ->
            prefs[KEY_SERVER_HOST] = config.host.trim()
            prefs[KEY_PROJECT_PATH] = config.projectPath.trim()
            prefs[KEY_API_PATH] = config.apiPath.trim()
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
}
