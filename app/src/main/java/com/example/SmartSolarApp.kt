package com.example

import android.app.Application
import com.example.data.api.ApiClient
import com.example.data.preferences.AppPreferences
import com.example.data.repository.SmartSolarRepository
import com.example.data.security.SecureTokenStore

class AppContainer(application: Application) {
    val appPreferences = AppPreferences(application)
    val tokenStore = SecureTokenStore(application)
    val apiClient = ApiClient(appPreferences, tokenStore)
    val repository = SmartSolarRepository(application, apiClient, appPreferences, tokenStore)
}

class SmartSolarApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
