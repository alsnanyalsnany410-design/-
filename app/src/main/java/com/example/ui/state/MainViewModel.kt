package com.example.ui.state

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiResult
import com.example.data.api.AppSettingsData
import com.example.data.api.CityItem
import com.example.data.api.CurrencyConfig
import com.example.data.api.NotificationItem
import com.example.data.api.SupportTicketResult
import com.example.data.api.UserProfile
import com.example.data.preferences.ServerConfig
import com.example.data.repository.SmartSolarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class AppStartDestination {
    SPLASH,
    ONBOARDING,
    AUTH,
    PARTNER_PENDING,
    CUSTOMER_HOME,
    SELLER_HOME,
    ENGINEER_HOME,
}

class MainViewModel(val repository: SmartSolarRepository) : ViewModel() {

    private val _startDestination = MutableStateFlow(AppStartDestination.SPLASH)
    val startDestination: StateFlow<AppStartDestination> = _startDestination.asStateFlow()

    private val _appSettings = MutableStateFlow<AppSettingsData?>(null)
    val appSettings: StateFlow<AppSettingsData?> = _appSettings.asStateFlow()

    val supportedCurrencies: List<CurrencyConfig>
        get() = _appSettings.value?.currencies?.filter { it.isSupported }?.ifEmpty { CurrencyConfig.DEFAULT_LIST }
            ?: CurrencyConfig.DEFAULT_LIST

    private val _serverConfig = MutableStateFlow(ServerConfig())
    val serverConfig: StateFlow<ServerConfig> = _serverConfig.asStateFlow()

    private val _connectionStatus = MutableStateFlow<UiState<String>>(UiState.Idle)
    val connectionStatus: StateFlow<UiState<String>> = _connectionStatus.asStateFlow()

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val _authActionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val authActionState: StateFlow<UiState<String>> = _authActionState.asStateFlow()

    private val _cities = MutableStateFlow<List<CityItem>>(emptyList())
    val cities: StateFlow<List<CityItem>> = _cities.asStateFlow()
    private val _citiesUsingFallback = MutableStateFlow(false)
    val citiesUsingFallback: StateFlow<Boolean> = _citiesUsingFallback.asStateFlow()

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
                _startDestination.value = AppStartDestination.AUTH
            }
        }
        bootstrap()
    }

    fun bootstrap() {
        viewModelScope.launch {
            _startDestination.value = AppStartDestination.SPLASH
            _serverConfig.value = repository.initServerConfig()

            // Load cached branding settings immediately for fast startup
            repository.getCachedAppSettings()?.let { _appSettings.value = it }

            // Fetch live settings if server reachable
            when (val settingsResult = repository.fetchAppSettings()) {
                is ApiResult.Success -> _appSettings.value = settingsResult.data
                is ApiResult.Error -> Unit // Keep cached or default branding
            }

            // Load Yemen cities
            loadCities()

            val onboardingDone = repository.onboardingDoneFlow.first()
            val token = repository.restoreToken()
            if (token.isNullOrBlank()) {
                _startDestination.value = if (onboardingDone) AppStartDestination.AUTH else AppStartDestination.ONBOARDING
                return@launch
            }

            when (val profileRes = repository.fetchProfile()) {
                is ApiResult.Success -> {
                    _currentUser.value = profileRes.data
                    routeForUser(profileRes.data)
                }
                is ApiResult.Error -> {
                    if (profileRes.isUnauthorized) {
                        _startDestination.value = AppStartDestination.AUTH
                    } else {
                        // Offline fallback: preserve stored role only if already known
                        val savedRole = repository.tokenStore.userTypeFlow.first()
                        val savedStatus = repository.tokenStore.userStatusFlow.first()
                        val savedName = repository.tokenStore.userNameFlow.first()
                        val savedEmail = repository.tokenStore.userEmailFlow.first()
                        if (!savedRole.isNullOrBlank()) {
                            val cachedProfile = UserProfile(
                                userType = savedRole,
                                status = savedStatus,
                                fullName = savedName,
                                email = savedEmail,
                            )
                            _currentUser.value = cachedProfile
                            routeForUser(cachedProfile)
                        } else {
                            _startDestination.value = AppStartDestination.AUTH
                        }
                    }
                }
            }
        }
    }

    private fun routeForUser(user: UserProfile) {
        _startDestination.value = when (user.userType?.lowercase()) {
            "customer" -> AppStartDestination.CUSTOMER_HOME
            "seller" -> if (user.isAccountActive) AppStartDestination.SELLER_HOME else AppStartDestination.PARTNER_PENDING
            "engineer" -> if (user.isAccountActive) AppStartDestination.ENGINEER_HOME else AppStartDestination.PARTNER_PENDING
            else -> AppStartDestination.AUTH
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repository.setOnboardingDone()
            _startDestination.value = AppStartDestination.AUTH
        }
    }

    fun clearAuthActionState() {
        _authActionState.value = UiState.Idle
    }

    fun clearSessionExpiredBanner() {
        _sessionExpiredBanner.value = null
    }

    fun clearConnectionStatus() {
        _connectionStatus.value = UiState.Idle
    }

    fun clearSupportState() {
        _supportState.value = UiState.Idle
    }

    fun testConnection(config: ServerConfig) {
        viewModelScope.launch {
            _connectionStatus.value = UiState.Loading
            when (val res = repository.testConnection(config)) {
                is ApiResult.Success -> {
                    val name = res.data.platform?.nameAr ?: res.data.platform?.nameEn ?: "SMART SOLAR"
                    _connectionStatus.value = UiState.Success("تم الاتصال بنجاح بالمنصة: $name")
                }
                is ApiResult.Error -> {
                    _connectionStatus.value = UiState.Error(res.message)
                }
            }
        }
    }

    fun saveServerConfig(config: ServerConfig) {
        viewModelScope.launch {
            repository.saveServerConfig(config)
            _serverConfig.value = config
            _connectionStatus.value = UiState.Loading
            when (val res = repository.fetchAppSettings()) {
                is ApiResult.Success -> {
                    _appSettings.value = res.data
                    _connectionStatus.value = UiState.Success("تم حفظ الإعدادات وتحديث هوية التطبيق من الخادم.")
                    loadCities()
                }
                is ApiResult.Error -> {
                    _connectionStatus.value = UiState.Error("تم حفظ العنوان، لكن تعذر الاتصال حالياً: ${res.message}")
                }
            }
        }
    }

    fun loadCities() {
        viewModelScope.launch {
            when (val res = repository.fetchYemenCities()) {
                is ApiResult.Success -> {
                    if (res.data.isNotEmpty()) {
                        _cities.value = res.data
                        _citiesUsingFallback.value = false
                    } else {
                        _cities.value = SolarFormatters.fallbackYemenCities.map { CityItem(nameAr = it) }
                        _citiesUsingFallback.value = true
                    }
                }
                is ApiResult.Error -> {
                    if (_cities.value.isEmpty()) {
                        _cities.value = SolarFormatters.fallbackYemenCities.map { CityItem(nameAr = it) }
                        _citiesUsingFallback.value = true
                    }
                }
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authActionState.value = UiState.Error("يرجى إدخال البريد الإلكتروني وكلمة المرور.")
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
        if (password.length < 8) {
            _authActionState.value = UiState.Error("كلمة المرور يجب أن تكون 8 أحرف على الأقل.")
            return
        }
        viewModelScope.launch {
            _authActionState.value = UiState.Loading
            when (val res = repository.registerCustomer(fullName, email, phone, password, city, address)) {
                is ApiResult.Success -> {
                    _authActionState.value = UiState.Success(res.message ?: "تم إنشاء حساب العميل بنجاح.")
                    if (!res.data.token.isNullOrBlank()) {
                        val user = res.data.user ?: UserProfile(fullName = fullName, email = email, phone = phone, city = city, address = address, userType = "customer", status = "active")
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
        if (password.length < 8) {
            _authActionState.value = UiState.Error("كلمة المرور يجب أن تكون 8 أحرف على الأقل.")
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
            _startDestination.value = AppStartDestination.AUTH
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
