package com.example.ui.state

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiResult
import com.example.data.api.AppSettingsData
import com.example.data.api.CityItem
import com.example.data.api.ConnectionDiagnosticReport
import com.example.data.api.CurrencyConfig
import com.example.data.api.NotificationItem
import com.example.data.api.SupportTicketResult
import com.example.data.api.UserProfile
import com.example.data.preferences.ServerConfig
import com.example.data.repository.SmartSolarRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class AppStartDestination {
    SPLASH,
    ONBOARDING,
    GUEST_HOME,
    AUTH,
    PARTNER_PENDING,
    CUSTOMER_HOME,
    SELLER_HOME,
    ENGINEER_HOME,
}

class MainViewModel(
    val repository: SmartSolarRepository,
    private val splashDelayMs: Long = 900L,
) : ViewModel() {

    private val _startDestination = MutableStateFlow(AppStartDestination.SPLASH)
    val startDestination: StateFlow<AppStartDestination> = _startDestination.asStateFlow()

    private val _appSettings = MutableStateFlow<AppSettingsData?>(null)
    val appSettings: StateFlow<AppSettingsData?> = _appSettings.asStateFlow()

    val supportedCurrencies: List<CurrencyConfig>
        get() = _appSettings.value?.currencies?.filter { it.isSupported }?.ifEmpty { CurrencyConfig.DEFAULT_LIST }
            ?: CurrencyConfig.DEFAULT_LIST

    private val _serverConfig = MutableStateFlow(ServerConfig())
    val serverConfig: StateFlow<ServerConfig> = _serverConfig.asStateFlow()

    private val _connectionStatus = MutableStateFlow<UiState<ConnectionDiagnosticReport>>(UiState.Idle)
    val connectionStatus: StateFlow<UiState<ConnectionDiagnosticReport>> = _connectionStatus.asStateFlow()

    private val _lastDiagnosticReport = MutableStateFlow<ConnectionDiagnosticReport?>(null)
    val lastDiagnosticReport: StateFlow<ConnectionDiagnosticReport?> = _lastDiagnosticReport.asStateFlow()

    private val _serverSavedNotice = MutableStateFlow<String?>(null)
    val serverSavedNotice: StateFlow<String?> = _serverSavedNotice.asStateFlow()

    private var appSettingsLoadedForCurrentUrl = false

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val _authActionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val authActionState: StateFlow<UiState<String>> = _authActionState.asStateFlow()

    // Remembers where the guest was browsing before tapping Login/Register
    private val _pendingReturnRoute = MutableStateFlow<String?>(null)
    val pendingReturnRoute: StateFlow<String?> = _pendingReturnRoute.asStateFlow()

    private val _authInitialTab = MutableStateFlow("login")
    val authInitialTab: StateFlow<String> = _authInitialTab.asStateFlow()

    private val _cities = MutableStateFlow<List<CityItem>>(emptyList())
    val cities: StateFlow<List<CityItem>> = _cities.asStateFlow()
    private val _citiesLoading = MutableStateFlow(false)
    val citiesLoading: StateFlow<Boolean> = _citiesLoading.asStateFlow()
    private val _citiesUsingFallback = MutableStateFlow(false)
    val citiesUsingFallback: StateFlow<Boolean> = _citiesUsingFallback.asStateFlow()
    private val _citiesErrorMessage = MutableStateFlow<String?>(null)
    val citiesErrorMessage: StateFlow<String?> = _citiesErrorMessage.asStateFlow()
    private var citiesFetched = false

    private val _notificationsState = MutableStateFlow<UiState<List<NotificationItem>>>(UiState.Idle)
    val notificationsState: StateFlow<UiState<List<NotificationItem>>> = _notificationsState.asStateFlow()

    private val _supportState = MutableStateFlow<UiState<SupportTicketResult>>(UiState.Idle)
    val supportState: StateFlow<UiState<SupportTicketResult>> = _supportState.asStateFlow()

    private val _profileState = MutableStateFlow<UiState<UserProfile>>(UiState.Idle)
    val profileState: StateFlow<UiState<UserProfile>> = _profileState.asStateFlow()

    private val _sessionExpiredBanner = MutableStateFlow<String?>(null)
    val sessionExpiredBanner: StateFlow<String?> = _sessionExpiredBanner.asStateFlow()

    init {
        viewModelScope.launch {
            repository.sessionExpiredEvent.collect {
                _currentUser.value = null
                _sessionExpiredBanner.value = "انتهت جلسة الدخول، يرجى تسجيل الدخول مرة أخرى."
                _authInitialTab.value = "login"
                _startDestination.value = AppStartDestination.AUTH
            }
        }
        bootstrap()
    }

    /**
     * Strictly offline/local startup: ZERO network calls, ZERO waiting for PHP or session checks.
     * Opens Splash instantly, then navigates to Onboarding (first run) or Guest Home / saved local role.
     */
    fun bootstrap() {
        viewModelScope.launch {
            _startDestination.value = AppStartDestination.SPLASH
            _serverConfig.value = repository.initServerConfig()

            // Read locally cached branding settings only — no HTTP call at launch
            repository.getCachedAppSettings()?.let { _appSettings.value = it }

            val onboardingDone = repository.onboardingDoneFlow.first()
            val token = repository.restoreToken()
            val savedRole = if (!token.isNullOrBlank()) repository.tokenStore.userTypeFlow.first() else null
            val savedStatus = if (!token.isNullOrBlank()) repository.tokenStore.userStatusFlow.first() else null
            val savedName = if (!token.isNullOrBlank()) repository.tokenStore.userNameFlow.first() else null
            val savedEmail = if (!token.isNullOrBlank()) repository.tokenStore.userEmailFlow.first() else null

            if (splashDelayMs > 0L) {
                delay(splashDelayMs)
            }

            if (!onboardingDone) {
                _startDestination.value = AppStartDestination.ONBOARDING
                return@launch
            }

            if (!token.isNullOrBlank() && !savedRole.isNullOrBlank()) {
                val cachedProfile = UserProfile(
                    userType = savedRole,
                    status = savedStatus,
                    fullName = savedName,
                    email = savedEmail,
                )
                _currentUser.value = cachedProfile
                routeForUser(cachedProfile)
            } else {
                _startDestination.value = AppStartDestination.GUEST_HOME
            }
        }
    }

    private fun routeForUser(user: UserProfile) {
        _startDestination.value = when (user.userType?.lowercase()) {
            "customer" -> AppStartDestination.CUSTOMER_HOME
            "seller" -> if (user.isAccountActive) AppStartDestination.SELLER_HOME else AppStartDestination.PARTNER_PENDING
            "engineer" -> if (user.isAccountActive) AppStartDestination.ENGINEER_HOME else AppStartDestination.PARTNER_PENDING
            else -> AppStartDestination.GUEST_HOME
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repository.setOnboardingDone(true)
            val user = _currentUser.value
            if (user != null) {
                routeForUser(user)
            } else {
                _startDestination.value = AppStartDestination.GUEST_HOME
            }
        }
    }

    fun replayOnboarding() {
        viewModelScope.launch {
            repository.setOnboardingDone(false)
            _startDestination.value = AppStartDestination.ONBOARDING
        }
    }

    fun openAuth(initialTab: String = "login", returnRoute: String? = null) {
        _authActionState.value = UiState.Idle
        _authInitialTab.value = initialTab
        if (returnRoute != null) {
            _pendingReturnRoute.value = returnRoute
        }
        _startDestination.value = AppStartDestination.AUTH
    }

    fun consumePendingReturnRoute(): String? {
        val route = _pendingReturnRoute.value
        _pendingReturnRoute.value = null
        return route
    }

    fun continueAsGuest() {
        _authActionState.value = UiState.Idle
        _sessionExpiredBanner.value = null
        _startDestination.value = AppStartDestination.GUEST_HOME
    }

    fun clearAuthActionState() {
        _authActionState.value = UiState.Idle
    }

    fun clearSessionExpiredBanner() {
        _sessionExpiredBanner.value = null
    }

    fun clearConnectionStatus() {
        _connectionStatus.value = UiState.Idle
        _lastDiagnosticReport.value = null
        _serverSavedNotice.value = null
    }

    fun clearSupportState() {
        _supportState.value = UiState.Idle
    }

    /**
     * Loads platform branding/theme/currencies in the background ONLY after entering Home.
     * Never blocks Splash or Onboarding.
     */
    fun refreshAppSettingsInBackground(force: Boolean = false) {
        if (!force && appSettingsLoadedForCurrentUrl && _appSettings.value != null) return
        viewModelScope.launch {
            when (val res = repository.fetchAppSettings()) {
                is ApiResult.Success -> {
                    _appSettings.value = res.data
                    appSettingsLoadedForCurrentUrl = true
                }
                is ApiResult.Error -> {
                    // Keep cached settings silently; catalog screens surface real connection errors.
                }
            }
        }
    }

    fun testConnection(rawUrl: String) {
        viewModelScope.launch {
            _serverSavedNotice.value = null
            _lastDiagnosticReport.value = null
            _connectionStatus.value = UiState.Loading
            val report = repository.testConnection(rawUrl)
            _lastDiagnosticReport.value = report
            if (report.isApiValid) {
                _connectionStatus.value = UiState.Success(report)
            } else {
                _connectionStatus.value = UiState.Error(
                    message = report.summaryMessage,
                    technicalDetails = report.technicalDetails,
                )
            }
        }
    }

    fun saveServerConfig(rawUrl: String): Boolean {
        val validationError = ServerConfig.validateBaseUrl(rawUrl)
        if (validationError != null) {
            _serverSavedNotice.value = null
            _lastDiagnosticReport.value = null
            _connectionStatus.value = UiState.Error(
                message = validationError,
                technicalDetails = "القيمة المدخلة: \"$rawUrl\"",
            )
            return false
        }
        val normalized = ServerConfig(ServerConfig.normalizeBaseUrl(rawUrl))
        viewModelScope.launch {
            repository.saveServerConfig(normalized)
            _serverConfig.value = normalized
            citiesFetched = false
            _cities.value = emptyList()
            _citiesUsingFallback.value = false
            _citiesErrorMessage.value = null
            appSettingsLoadedForCurrentUrl = false
            _lastDiagnosticReport.value = null
            // Never claim saving equals a successful connection — inform the user honestly.
            _connectionStatus.value = UiState.Idle
            _serverSavedNotice.value = "تم حفظ الرابط المُطبّق وتحديث جميع خدمات الاتصال إلى:\n${normalized.baseUrl}\nاضغط «اختبار الاتصال» للتحقق من مسارات API v1 الخمسة."
        }
        return true
    }

    fun loadCities(force: Boolean = false) {
        if (citiesFetched && !force && !_citiesUsingFallback.value && _cities.value.isNotEmpty()) return
        if (_citiesLoading.value) return
        viewModelScope.launch {
            _citiesLoading.value = true
            _citiesErrorMessage.value = null
            try {
                when (val res = repository.fetchYemenCities()) {
                    is ApiResult.Success -> {
                        if (res.data.isNotEmpty()) {
                            citiesFetched = true
                            _cities.value = res.data
                            _citiesUsingFallback.value = false
                            _citiesErrorMessage.value = null
                        } else {
                            citiesFetched = false
                            _cities.value = emptyList()
                            _citiesUsingFallback.value = false
                            _citiesErrorMessage.value = "أعاد الخادم قائمة مدن فارغة."
                        }
                    }
                    is ApiResult.Error -> {
                        citiesFetched = false
                        _citiesErrorMessage.value = res.message
                        if (res.isNetworkError) {
                            // Keep offline fallback ONLY when the network/connection is unreachable.
                            _cities.value = SolarFormatters.fallbackYemenCityItems
                            _citiesUsingFallback.value = true
                        } else {
                            // Surface real server/JSON error instead of masking it as fallback server data.
                            _cities.value = emptyList()
                            _citiesUsingFallback.value = false
                        }
                    }
                }
            } finally {
                _citiesLoading.value = false
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank()) {
            _authActionState.value = UiState.Error("يرجى إدخال البريد الإلكتروني.")
            return
        }
        val loginPasswordError = PasswordValidator.validateLoginPassword(password)
        if (loginPasswordError != null) {
            _authActionState.value = UiState.Error(loginPasswordError)
            return
        }

        viewModelScope.launch {
            _authActionState.value = UiState.Loading
            when (val res = repository.login(email, password)) {
                is ApiResult.Success -> {
                    val user = res.data.user
                    if (user != null) {
                        _currentUser.value = user
                        _sessionExpiredBanner.value = null
                        _authActionState.value = UiState.Success("تم تسجيل الدخول بنجاح")
                        routeForUser(user)
                    } else {
                        refreshProfile()
                        _currentUser.value?.let { routeForUser(it) }
                    }
                }
                is ApiResult.Error -> {
                    _authActionState.value = UiState.Error(res.message)
                }
            }
        }
    }

    fun registerCustomer(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String,
        city: String,
        address: String,
    ) {
        if (fullName.isBlank()) {
            _authActionState.value = UiState.Error("الاسم الكامل مطلوب.")
            return
        }
        if (!email.contains("@") || !email.contains(".")) {
            _authActionState.value = UiState.Error("يرجى إدخال بريد إلكتروني صحيح.")
            return
        }
        if (phone.isBlank()) {
            _authActionState.value = UiState.Error("رقم الهاتف مطلوب.")
            return
        }
        val passwordError = PasswordValidator.validateRegistrationPassword(password)
        if (passwordError != null) {
            _authActionState.value = UiState.Error(passwordError)
            return
        }
        val confirmError = PasswordValidator.validatePasswordConfirmation(password, confirmPassword)
        if (confirmError != null) {
            _authActionState.value = UiState.Error(confirmError)
            return
        }

        viewModelScope.launch {
            _authActionState.value = UiState.Loading
            when (val res = repository.registerCustomer(fullName, email, phone, password, city, address)) {
                is ApiResult.Success -> {
                    _authActionState.value = UiState.Success(res.message ?: "تم إنشاء حساب العميل بنجاح.")
                    if (!res.data.token.isNullOrBlank()) {
                        val user = res.data.user ?: UserProfile(
                            fullName = fullName,
                            email = email,
                            phone = phone,
                            city = city,
                            address = address,
                            userType = "customer",
                            status = "active",
                        )
                        _currentUser.value = user
                        routeForUser(user)
                    }
                }
                is ApiResult.Error -> {
                    _authActionState.value = UiState.Error(res.message)
                }
            }
        }
    }

    fun registerPartner(
        userType: String,
        fullName: String,
        email: String,
        phone: String,
        password: String,
        city: String,
        address: String,
        shopName: String = "",
        description: String = "",
        shopSpecs: String = "",
        shopPhotoUri: Uri? = null,
        shopLogoUri: Uri? = null,
        shopDocumentUris: List<Uri> = emptyList(),
        specialization: String = "",
        qualifications: String = "",
        experienceText: String = "",
        previousWorkText: String = "",
        experienceYears: String = "",
        engineerPhotoUri: Uri? = null,
        portfolioUris: List<Uri> = emptyList(),
    ) {
        if (fullName.isBlank() || phone.isBlank() || !email.contains("@")) {
            _authActionState.value = UiState.Error("يرجى إكمال الاسم والبريد الصحيح ورقم الهاتف.")
            return
        }
        val passwordError = PasswordValidator.validateRegistrationPassword(password)
        if (passwordError != null) {
            _authActionState.value = UiState.Error(passwordError)
            return
        }
        if (userType == "seller" && shopName.isBlank()) {
            _authActionState.value = UiState.Error("اسم المتجر مطلوب لحساب البائع.")
            return
        }
        if (userType == "engineer" && specialization.isBlank()) {
            _authActionState.value = UiState.Error("التخصص مطلوب لحساب المهندس.")
            return
        }
        viewModelScope.launch {
            _authActionState.value = UiState.Loading
            val res = repository.registerPartner(
                userType = userType,
                fullName = fullName,
                email = email,
                phone = phone,
                password = password,
                city = city,
                address = address,
                shopName = shopName,
                description = description,
                shopSpecs = shopSpecs,
                shopPhotoUri = shopPhotoUri,
                shopLogoUri = shopLogoUri,
                shopDocumentUris = shopDocumentUris,
                specialization = specialization,
                qualifications = qualifications,
                experienceText = experienceText,
                previousWorkText = previousWorkText,
                experienceYears = experienceYears,
                engineerPhotoUri = engineerPhotoUri,
                portfolioUris = portfolioUris,
            )
            when (res) {
                is ApiResult.Success -> {
                    _authActionState.value = UiState.Success(
                        "تم إرسال طلب الانضمام بنجاح، وسيتم مراجعة بياناتك من إدارة SMART SOLAR."
                    )
                    _currentUser.value = UserProfile(
                        fullName = fullName,
                        email = email,
                        userType = userType,
                        status = "pending",
                    )
                    _startDestination.value = AppStartDestination.PARTNER_PENDING
                }
                is ApiResult.Error -> {
                    _authActionState.value = UiState.Error(res.message)
                }
            }
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            _profileState.value = UiState.Loading
            when (val res = repository.fetchProfile()) {
                is ApiResult.Success -> {
                    _currentUser.value = res.data
                    _profileState.value = UiState.Success(res.data)
                    routeForUser(res.data)
                }
                is ApiResult.Error -> {
                    _profileState.value = UiState.Error(res.message, res.isUnauthorized)
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _currentUser.value = null
            _authActionState.value = UiState.Idle
            _notificationsState.value = UiState.Idle
            _profileState.value = UiState.Idle
            _pendingReturnRoute.value = null
            _startDestination.value = AppStartDestination.GUEST_HOME
        }
    }

    fun loadNotifications() {
        viewModelScope.launch {
            _notificationsState.value = UiState.Loading
            when (val res = repository.fetchNotifications()) {
                is ApiResult.Success -> _notificationsState.value = UiState.Success(res.data)
                is ApiResult.Error -> _notificationsState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun submitSupportTicket(subject: String, message: String, priority: String) {
        if (subject.isBlank() || message.isBlank()) {
            _supportState.value = UiState.Error("يرجى إدخال عنوان المشكلة وتفاصيلها.")
            return
        }
        viewModelScope.launch {
            _supportState.value = UiState.Loading
            when (val res = repository.createSupportTicket(subject, message, priority)) {
                is ApiResult.Success -> _supportState.value = UiState.Success(res.data)
                is ApiResult.Error -> _supportState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }
}
