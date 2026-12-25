package com.example.data.repository

import android.content.Context
import android.net.Uri
import android.os.Build
import com.example.data.api.AddressItem
import com.example.data.api.ApiClient
import com.example.data.api.ApiResult
import com.example.data.api.AppSettingsData
import com.example.data.api.AuthData
import com.example.data.api.ConnectionDiagnosticReport
import com.example.data.api.BalanceItem
import com.example.data.api.CategoryItem
import com.example.data.api.CityItem
import com.example.data.api.ConfirmOrderReceivedRequest
import com.example.data.api.CreateAddressRequest
import com.example.data.api.CreateProductOrderRequest
import com.example.data.api.CreateServiceOrderRequest
import com.example.data.api.CurrencyConfig
import com.example.data.api.EngineerTaskItem
import com.example.data.api.LoginRequest
import com.example.data.api.MultipartHelper
import com.example.data.api.NotificationItem
import com.example.data.api.OrderDeletionRequest
import com.example.data.api.OrderItemPayload
import com.example.data.api.OrderSummary
import com.example.data.api.ProductItem
import com.example.data.api.RegisterCustomerRequest
import com.example.data.api.RejectTaskRequest
import com.example.data.api.ReviewRequest
import com.example.data.api.SellerOrderSummary
import com.example.data.api.SolarDesignRequest
import com.example.data.api.SolarDesignResult
import com.example.data.api.SupportTicketRequest
import com.example.data.api.SupportTicketResult
import com.example.data.api.UpdateAvailabilityRequest
import com.example.data.api.UpdateSellerOrderStatusRequest
import com.example.data.api.ConnectionErrorType
import com.example.data.api.UserProfile
import com.example.data.api.classifyNetworkException
import com.example.data.api.extractErrorMessage
import com.example.data.api.mapHttpErrorMessage
import com.example.data.api.safeApiCall
import com.example.data.api.smartSolarMoshi
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.ServerConfig
import com.example.data.security.SecureTokenStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.MultipartBody

class SmartSolarRepository(
    private val context: Context,
    val apiClient: ApiClient,
    val appPreferences: AppPreferences,
    val tokenStore: SecureTokenStore,
) {
    private val api get() = apiClient.api

    private val _sessionExpiredEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpiredEvent: SharedFlow<Unit> = _sessionExpiredEvent.asSharedFlow()

    // Cached in-session solar designs returned by POST /solar-designs (since GET /solar-designs is not implemented in PHP yet)
    private val _sessionSolarDesigns = MutableStateFlow<List<SolarDesignResult>>(emptyList())
    val sessionSolarDesigns: StateFlow<List<SolarDesignResult>> = _sessionSolarDesigns.asStateFlow()

    // Device name sent to PHP auth endpoints
    private val deviceName: String
        get() = "${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})".take(80)

    private val settingsAdapter = smartSolarMoshi.adapter(AppSettingsData::class.java)

    val serverConfigFlow: Flow<ServerConfig> = appPreferences.serverConfigFlow
    val onboardingDoneFlow: Flow<Boolean> = appPreferences.onboardingDoneFlow

    private suspend fun handleUnauthorized() {
        tokenStore.clearSession()
        _sessionExpiredEvent.tryEmit(Unit)
    }

    // ==========================
    // Config & App Settings
    // ==========================
    private val productsListAdapter = smartSolarMoshi.adapter<List<ProductItem>>(
        com.squareup.moshi.Types.newParameterizedType(List::class.java, ProductItem::class.java)
    )
    private val categoriesListAdapter = smartSolarMoshi.adapter<List<CategoryItem>>(
        com.squareup.moshi.Types.newParameterizedType(List::class.java, CategoryItem::class.java)
    )

    suspend fun initServerConfig(): ServerConfig {
        apiClient.refreshConfigFromStore()
        return apiClient.getCurrentConfig()
    }

    suspend fun saveServerConfig(config: ServerConfig) {
        val normalized = ServerConfig(ServerConfig.normalizeBaseUrl(config.baseUrlInput))
        appPreferences.saveServerConfig(normalized)
        apiClient.setConfig(normalized)
        clearPublicCatalogCache()
        appPreferences.clearCachedCatalog()
    }

    suspend fun testConnection(rawUrl: String): ConnectionDiagnosticReport =
        apiClient.diagnoseConnection(rawUrl)

    suspend fun getCachedAppSettings(): AppSettingsData? {
        val raw = appPreferences.getCachedSettingsJson() ?: return null
        return try {
            settingsAdapter.fromJson(raw)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchAppSettings(): ApiResult<AppSettingsData> {
        val result = safeApiCall { api.getAppSettings() }
        if (result is ApiResult.Success) {
            val filtered = filterSupportedCurrencies(result.data)
            val newVersion = filtered.platform?.settingsVersion
            val oldVersion = appPreferences.getCachedSettingsVersion()
            if (newVersion != null || oldVersion == null || newVersion != oldVersion) {
                try {
                    appPreferences.saveCachedSettings(settingsAdapter.toJson(filtered), newVersion)
                } catch (_: Exception) {
                    // Ignore cache serialization failures
                }
            }
            return ApiResult.Success(filtered, result.message)
        }
        return result
    }

    private fun filterSupportedCurrencies(data: AppSettingsData): AppSettingsData {
        val valid = data.currencies.filter { it.isSupported }
        return data.copy(currencies = valid.ifEmpty { CurrencyConfig.DEFAULT_LIST })
    }

    suspend fun setOnboardingDone(done: Boolean = true) = appPreferences.setOnboardingDone(done)

    private var cachedCategories: List<CategoryItem>? = null
    private var cachedAllProducts: List<ProductItem>? = null

    fun clearPublicCatalogCache() {
        cachedCategories = null
        cachedAllProducts = null
    }

    fun resolveAssetUrl(path: String?): String? = apiClient.resolveAssetUrl(path)

    // ==========================
    // Meta
    // ==========================
    suspend fun fetchYemenCities(): ApiResult<List<CityItem>> {
        return try {
            val response = api.getYemenCities()
            val code = response.code()
            val attemptedUrl = response.raw().request.url.toString()
            if (response.isSuccessful) {
                val body = response.body()
                if (body == null) {
                    return ApiResult.Error(
                        message = "استجابة قائمة المدن فارغة من الخادم.",
                        code = code,
                        errorType = ConnectionErrorType.JSON_PARSE_ERROR,
                        technicalDetails = "HTTP $code | $attemptedUrl",
                    )
                }
                if (!body.isRequestSuccessful) {
                    return ApiResult.Error(
                        message = body.displayMessage() ?: "رفض الخادم إعادة قائمة المدن.",
                        code = code,
                        errorType = ConnectionErrorType.HTTP_ERROR,
                        technicalDetails = "HTTP $code | $attemptedUrl",
                    )
                }
                val cities = body.data?.cities
                    ?.filter { it.displayName.isNotBlank() }
                    ?.distinctBy { "${it.displayName}|${it.governorateDisplay}" }
                    ?: return ApiResult.Error(
                        message = "استجابة المدن لا تحتوي على الحقل data.cities.",
                        code = code,
                        errorType = ConnectionErrorType.JSON_PARSE_ERROR,
                        technicalDetails = "HTTP $code | Missing data.cities | $attemptedUrl",
                    )
                ApiResult.Success(cities, body.displayMessage())
            } else {
                val (serverMsg, rawPreview) = extractErrorMessage(response)
                ApiResult.Error(
                    message = mapHttpErrorMessage(code, serverMsg),
                    code = code,
                    isUnauthorized = code == 401,
                    isConflict = code == 409,
                    errorType = ConnectionErrorType.HTTP_ERROR,
                    technicalDetails = buildString {
                        append("HTTP $code | $attemptedUrl")
                        if (!rawPreview.isNullOrBlank()) append("\nالاستجابة: $rawPreview")
                    },
                )
            }
        } catch (e: Exception) {
            classifyNetworkException(e)
        }
    }

    // ==========================
    // Auth & Session
    // ==========================
    suspend fun login(email: String, password: String): ApiResult<AuthData> {
        val result = safeApiCall {
            api.login(LoginRequest(email = email.trim(), password = password, deviceName = deviceName))
        }
        if (result is ApiResult.Success) {
            val token = result.data.token
            val user = result.data.user
            val role = user?.userType?.lowercase()
            if (role == "admin") {
                return ApiResult.Error("لوحة إدارة مدير النظام متاحة حصراً عبر موقع SMART SOLAR PHP ADMIN وليس داخل التطبيق.")
            }
            if (role !in listOf("customer", "seller", "engineer")) {
                return ApiResult.Error("نوع الحساب غير مدعوم في هذا التطبيق.")
            }
            if (token.isNullOrBlank()) {
                return ApiResult.Error("لم يُرجع الخادم رمز جلسة صالح (token).")
            }
            tokenStore.saveSession(
                token = token,
                userId = user?.id,
                userType = role!!,
                status = user?.effectiveStatus,
                fullName = user?.displayName,
                email = user?.email,
            )
        }
        return result
    }

    suspend fun registerCustomer(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        city: String,
        address: String,
    ): ApiResult<AuthData> {
        val result = safeApiCall {
            api.registerCustomer(
                RegisterCustomerRequest(
                    fullName = fullName.trim(),
                    email = email.trim(),
                    phone = phone.trim(),
                    password = password,
                    city = city.trim(),
                    address = address.trim(),
                    deviceName = deviceName,
                )
            )
        }
        if (result is ApiResult.Success && !result.data.token.isNullOrBlank()) {
            val user = result.data.user
            tokenStore.saveSession(
                token = result.data.token,
                userId = user?.id,
                userType = "customer",
                status = user?.effectiveStatus ?: "active",
                fullName = user?.displayName ?: fullName.trim(),
                email = user?.email ?: email.trim(),
            )
        }
        return result
    }

    suspend fun registerPartner(
        userType: String, // "seller" or "engineer"
        fullName: String,
        email: String,
        phone: String,
        password: String,
        city: String,
        address: String,
        // Seller fields
        shopName: String = "",
        description: String = "",
        shopSpecs: String = "",
        shopPhotoUri: Uri? = null,
        shopLogoUri: Uri? = null,
        shopDocumentUris: List<Uri> = emptyList(),
        // Engineer fields
        specialization: String = "",
        qualifications: String = "",
        experienceText: String = "",
        previousWorkText: String = "",
        experienceYears: String = "",
        engineerPhotoUri: Uri? = null,
        portfolioUris: List<Uri> = emptyList(),
    ): ApiResult<AuthData> {
        val parts = mutableListOf(
            MultipartHelper.formPart("user_type", userType),
            MultipartHelper.formPart("full_name", fullName.trim()),
            MultipartHelper.formPart("email", email.trim()),
            MultipartHelper.formPart("phone", phone.trim()),
            MultipartHelper.formPart("password", password),
            MultipartHelper.formPart("city", city.trim()),
            MultipartHelper.formPart("address", address.trim()),
            MultipartHelper.formPart("device_name", deviceName),
        )
        val files = mutableListOf<MultipartBody.Part>()

        if (userType == "seller") {
            parts.add(MultipartHelper.formPart("shop_name", shopName.trim()))
            parts.add(MultipartHelper.formPart("description", description.trim()))
            parts.add(MultipartHelper.formPart("shop_specs", shopSpecs.trim()))
            shopPhotoUri?.let {
                when (val r = MultipartHelper.buildImagePart(context, it, "shop_photo")) {
                    is MultipartHelper.FileBuildResult.Ok -> files.add(r.part)
                    is MultipartHelper.FileBuildResult.Error -> return ApiResult.Error(r.message)
                }
            }
            shopLogoUri?.let {
                when (val r = MultipartHelper.buildImagePart(context, it, "shop_logo")) {
                    is MultipartHelper.FileBuildResult.Ok -> files.add(r.part)
                    is MultipartHelper.FileBuildResult.Error -> return ApiResult.Error(r.message)
                }
            }
            shopDocumentUris.forEach { uri ->
                when (val r = MultipartHelper.buildImagePart(context, uri, "shop_documents[]")) {
                    is MultipartHelper.FileBuildResult.Ok -> files.add(r.part)
                    is MultipartHelper.FileBuildResult.Error -> return ApiResult.Error(r.message)
                }
            }
        } else {
            parts.add(MultipartHelper.formPart("specialization", specialization.trim()))
            parts.add(MultipartHelper.formPart("qualifications", qualifications.trim()))
            parts.add(MultipartHelper.formPart("experience_text", experienceText.trim()))
            parts.add(MultipartHelper.formPart("previous_work_text", previousWorkText.trim()))
            if (experienceYears.isNotBlank()) {
                parts.add(MultipartHelper.formPart("experience_years", experienceYears.trim()))
            }
            engineerPhotoUri?.let {
                when (val r = MultipartHelper.buildImagePart(context, it, "engineer_photo")) {
                    is MultipartHelper.FileBuildResult.Ok -> files.add(r.part)
                    is MultipartHelper.FileBuildResult.Error -> return ApiResult.Error(r.message)
                }
            }
            portfolioUris.forEach { uri ->
                when (val r = MultipartHelper.buildImagePart(context, uri, "portfolio_images[]")) {
                    is MultipartHelper.FileBuildResult.Ok -> files.add(r.part)
                    is MultipartHelper.FileBuildResult.Error -> return ApiResult.Error(r.message)
                }
            }
        }

        // Note: Do NOT open seller/engineer dashboard immediately; wait for Admin approval.
        return safeApiCall { api.registerPartner(parts, files) }
    }

    suspend fun logout(): ApiResult<Unit> {
        val result = safeApiCall { api.logout() }
        tokenStore.clearSession()
        _sessionSolarDesigns.value = emptyList()
        return result
    }

    suspend fun restoreToken(): String? = tokenStore.getToken()

    // ==========================
    // Profile
    // ==========================
    suspend fun fetchProfile(): ApiResult<UserProfile> {
        val result = safeApiCall(onUnauthorized = ::handleUnauthorized) { api.getProfile() }
        if (result is ApiResult.Success) {
            tokenStore.updateUserMeta(
                status = result.data.effectiveStatus,
                fullName = result.data.displayName,
                email = result.data.email,
            )
        }
        return result
    }

    suspend fun completeSellerProfile(
        city: String,
        address: String,
        shopName: String,
        description: String,
        shopSpecs: String,
        logoUri: Uri?,
        shopPhotoUri: Uri?,
    ): ApiResult<UserProfile> {
        val parts = listOf(
            MultipartHelper.formPart("city", city.trim()),
            MultipartHelper.formPart("address", address.trim()),
            MultipartHelper.formPart("shop_name", shopName.trim()),
            MultipartHelper.formPart("description", description.trim()),
            MultipartHelper.formPart("shop_specs", shopSpecs.trim()),
        )
        val files = mutableListOf<MultipartBody.Part>()
        logoUri?.let {
            when (val r = MultipartHelper.buildImagePart(context, it, "logo")) {
                is MultipartHelper.FileBuildResult.Ok -> files.add(r.part)
                is MultipartHelper.FileBuildResult.Error -> return ApiResult.Error(r.message)
            }
        }
        shopPhotoUri?.let {
            when (val r = MultipartHelper.buildImagePart(context, it, "shop_photo")) {
                is MultipartHelper.FileBuildResult.Ok -> files.add(r.part)
                is MultipartHelper.FileBuildResult.Error -> return ApiResult.Error(r.message)
            }
        }
        return safeApiCall(onUnauthorized = ::handleUnauthorized) { api.completeProfile(parts, files) }
    }

    suspend fun completeEngineerProfile(
        city: String,
        address: String,
        specialization: String,
        qualifications: String,
        experienceText: String,
        previousWorkText: String,
        experienceYears: String,
        availability: String,
        engineerPhotoUri: Uri?,
        portfolioUris: List<Uri>,
    ): ApiResult<UserProfile> {
        val parts = mutableListOf(
            MultipartHelper.formPart("city", city.trim()),
            MultipartHelper.formPart("address", address.trim()),
            MultipartHelper.formPart("specialization", specialization.trim()),
            MultipartHelper.formPart("qualifications", qualifications.trim()),
            MultipartHelper.formPart("experience_text", experienceText.trim()),
            MultipartHelper.formPart("previous_work_text", previousWorkText.trim()),
            MultipartHelper.formPart("availability", availability),
        )
        if (experienceYears.isNotBlank()) {
            parts.add(MultipartHelper.formPart("experience_years", experienceYears.trim()))
        }
        val files = mutableListOf<MultipartBody.Part>()
        engineerPhotoUri?.let {
            when (val r = MultipartHelper.buildImagePart(context, it, "engineer_photo")) {
                is MultipartHelper.FileBuildResult.Ok -> files.add(r.part)
                is MultipartHelper.FileBuildResult.Error -> return ApiResult.Error(r.message)
            }
        }
        portfolioUris.forEach { uri ->
            when (val r = MultipartHelper.buildImagePart(context, uri, "portfolio_images[]")) {
                is MultipartHelper.FileBuildResult.Ok -> files.add(r.part)
                is MultipartHelper.FileBuildResult.Error -> return ApiResult.Error(r.message)
            }
        }
        return safeApiCall(onUnauthorized = ::handleUnauthorized) { api.completeProfile(parts, files) }
    }

    // ==========================
    // Catalog (Public Read + In-Memory Cache)
    // ==========================
    suspend fun fetchCategories(forceRefresh: Boolean = false): ApiResult<List<CategoryItem>> {
        if (!forceRefresh) {
            cachedCategories?.let { return ApiResult.Success(it, isFromCache = false) }
        }
        val res = safeApiCall { api.getCategories() }
        if (res is ApiResult.Success) {
            cachedCategories = res.data
            try {
                appPreferences.saveCachedCategories(categoriesListAdapter.toJson(res.data))
            } catch (_: Exception) {
                // Ignore disk cache write errors
            }
            return res
        }
        // Only fall back to previously fetched REAL server categories when network fails
        if (res is ApiResult.Error && res.isNetworkError) {
            val saved = cachedCategories ?: loadPersistedCategories()
            if (!saved.isNullOrEmpty()) {
                cachedCategories = saved
                return ApiResult.Success(
                    data = saved,
                    message = "بيانات تصنيفات محفوظة مسبقاً (غير محدثة): ${res.message}",
                    isFromCache = true,
                )
            }
        }
        return res
    }

    suspend fun fetchProducts(
        categoryId: Long? = null,
        currency: String? = null,
        query: String? = null,
        forceRefresh: Boolean = false,
    ): ApiResult<List<ProductItem>> {
        val isUnfiltered = categoryId == null && currency.isNullOrBlank() && query.isNullOrBlank()
        if (isUnfiltered && !forceRefresh) {
            cachedAllProducts?.let { return ApiResult.Success(it, isFromCache = false) }
        }
        val res = safeApiCall {
            api.getProducts(
                categoryId = categoryId,
                currency = currency?.takeIf { it in CurrencyConfig.SUPPORTED_CURRENCIES },
                query = query?.trim()?.takeIf { it.isNotEmpty() },
            )
        }
        if (res is ApiResult.Success) {
            val publicOnly = res.data.filter { it.isPubliclyAvailable }
            if (isUnfiltered) {
                cachedAllProducts = publicOnly
                try {
                    appPreferences.saveCachedProducts(productsListAdapter.toJson(publicOnly))
                } catch (_: Exception) {
                    // Ignore disk cache write errors
                }
            }
            return ApiResult.Success(publicOnly, res.message, isFromCache = false)
        }
        // If live fetch fails due to network issue, show previously loaded REAL cached products labeled clearly as stale
        if (isUnfiltered && res is ApiResult.Error && res.isNetworkError) {
            val saved = cachedAllProducts ?: loadPersistedProducts()
            if (!saved.isNullOrEmpty()) {
                cachedAllProducts = saved
                return ApiResult.Success(
                    data = saved,
                    message = "بيانات منتجات محفوظة مسبقاً (غير محدثة): ${res.message}",
                    isFromCache = true,
                )
            }
        }
        return res
    }

    private suspend fun loadPersistedCategories(): List<CategoryItem>? = try {
        val raw = appPreferences.getCachedCategoriesJson() ?: return null
        categoriesListAdapter.fromJson(raw)
    } catch (_: Exception) {
        null
    }

    private suspend fun loadPersistedProducts(): List<ProductItem>? = try {
        val raw = appPreferences.getCachedProductsJson() ?: return null
        productsListAdapter.fromJson(raw)?.filter { it.isPubliclyAvailable }
    } catch (_: Exception) {
        null
    }

    // ==========================
    // Addresses
    // ==========================
    suspend fun fetchAddresses(): ApiResult<List<AddressItem>> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) { api.getAddresses() }

    suspend fun createAddress(request: CreateAddressRequest): ApiResult<AddressItem> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) { api.createAddress(request) }

    // ==========================
    // Orders
    // ==========================
    suspend fun fetchOrders(): ApiResult<List<OrderSummary>> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) { api.getOrders() }

    suspend fun createProductOrder(
        addressId: Long,
        currencyCode: String,
        items: List<OrderItemPayload>,
        notes: String? = null,
    ): ApiResult<OrderSummary> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) {
            api.createProductOrder(
                CreateProductOrderRequest(
                    orderType = "product",
                    addressId = addressId,
                    currencyCode = currencyCode,
                    items = items,
                    notes = notes?.takeIf { it.isNotBlank() },
                )
            )
        }

    suspend fun createServiceOrder(
        orderType: String, // "installation" or "maintenance"
        addressId: Long,
        description: String,
        solarDesignId: Long? = null,
        currencyCode: String,
        agreedFee: Double = 0.0,
    ): ApiResult<OrderSummary> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) {
            api.createServiceOrder(
                CreateServiceOrderRequest(
                    orderType = orderType,
                    addressId = addressId,
                    description = description.trim(),
                    solarDesignId = solarDesignId,
                    currencyCode = currencyCode,
                    agreedFee = agreedFee,
                )
            )
        }

    suspend fun requestOrderDeletion(orderId: Long, reason: String): ApiResult<Unit> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) {
            api.requestOrderDeletion(OrderDeletionRequest(orderId = orderId, reason = reason.trim()))
        }

    suspend fun confirmOrderReceived(orderId: Long): ApiResult<Unit> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) {
            api.confirmOrderReceived(ConfirmOrderReceivedRequest(orderId = orderId))
        }

    // ==========================
    // Solar Design
    // ==========================
    suspend fun submitSolarDesign(request: SolarDesignRequest): ApiResult<SolarDesignResult> {
        val result = safeApiCall(onUnauthorized = ::handleUnauthorized) { api.submitSolarDesign(request) }
        if (result is ApiResult.Success) {
            _sessionSolarDesigns.value = listOf(result.data) + _sessionSolarDesigns.value
        }
        return result
    }

    // ==========================
    // Seller
    // ==========================
    suspend fun fetchSellerProducts(): ApiResult<List<ProductItem>> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) { api.getSellerProducts() }

    suspend fun createSellerProduct(
        sku: String,
        name: String,
        categoryId: Long,
        description: String,
        price: Double,
        currencyCode: String,
        stockQty: Int,
        warrantyYears: Int,
        imageUris: List<Uri>,
    ): ApiResult<ProductItem> {
        val imageParts = mutableListOf<MultipartBody.Part>()
        imageUris.forEach { uri ->
            when (val r = MultipartHelper.buildImagePart(context, uri, "images[]")) {
                is MultipartHelper.FileBuildResult.Ok -> imageParts.add(r.part)
                is MultipartHelper.FileBuildResult.Error -> return ApiResult.Error(r.message)
            }
        }
        return safeApiCall(onUnauthorized = ::handleUnauthorized) {
            api.createSellerProduct(
                sku = MultipartHelper.textPart(sku.trim()),
                name = MultipartHelper.textPart(name.trim()),
                categoryId = MultipartHelper.textPart(categoryId.toString()),
                description = MultipartHelper.textPart(description.trim()),
                price = MultipartHelper.textPart(price.toString()),
                currencyCode = MultipartHelper.textPart(currencyCode),
                stockQty = MultipartHelper.textPart(stockQty.toString()),
                warrantyYears = MultipartHelper.textPart(warrantyYears.toString()),
                images = imageParts,
            )
        }
    }

    suspend fun fetchSellerOrders(): ApiResult<List<SellerOrderSummary>> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) { api.getSellerOrders() }

    suspend fun updateSellerOrderStatus(subOrderId: Long, nextStatus: String): ApiResult<SellerOrderSummary> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) {
            api.updateSellerOrderStatus(subOrderId, UpdateSellerOrderStatusRequest(nextStatus))
        }

    // ==========================
    // Engineer
    // ==========================
    suspend fun updateEngineerAvailability(availability: String): ApiResult<Unit> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) {
            api.updateEngineerAvailability(UpdateAvailabilityRequest(availability))
        }

    suspend fun fetchEngineerTasks(): ApiResult<List<EngineerTaskItem>> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) { api.getEngineerTasks() }

    suspend fun acceptEngineerTask(taskId: Long): ApiResult<Unit> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) { api.acceptEngineerTask(taskId) }

    suspend fun rejectEngineerTask(taskId: Long, reason: String): ApiResult<Unit> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) {
            api.rejectEngineerTask(taskId, RejectTaskRequest(reason.trim()))
        }

    suspend fun startEngineerTask(taskId: Long): ApiResult<Unit> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) { api.startEngineerTask(taskId) }

    /**
     * Supports both backend report formats:
     * - If serviceRequestId is provided with multiple images -> POST /engineer/tasks/report (before_images[], after_images[])
     * - Otherwise -> POST /engineer/tasks/{id}/report (before_image, after_image)
     */
    suspend fun submitEngineerReport(
        taskId: Long,
        serviceRequestId: Long?,
        reportText: String,
        beforeUris: List<Uri>,
        afterUris: List<Uri>,
    ): ApiResult<Unit> {
        val useGeneral = serviceRequestId != null && (beforeUris.size > 1 || afterUris.size > 1)
        return if (useGeneral) {
            val beforeParts = mutableListOf<MultipartBody.Part>()
            val afterParts = mutableListOf<MultipartBody.Part>()
            beforeUris.forEach { uri ->
                when (val r = MultipartHelper.buildImagePart(context, uri, "before_images[]")) {
                    is MultipartHelper.FileBuildResult.Ok -> beforeParts.add(r.part)
                    is MultipartHelper.FileBuildResult.Error -> return ApiResult.Error(r.message)
                }
            }
            afterUris.forEach { uri ->
                when (val r = MultipartHelper.buildImagePart(context, uri, "after_images[]")) {
                    is MultipartHelper.FileBuildResult.Ok -> afterParts.add(r.part)
                    is MultipartHelper.FileBuildResult.Error -> return ApiResult.Error(r.message)
                }
            }
            safeApiCall(onUnauthorized = ::handleUnauthorized) {
                api.submitGeneralTaskReport(
                    serviceRequestId = MultipartHelper.textPart(serviceRequestId!!.toString()),
                    reportText = MultipartHelper.textPart(reportText.trim()),
                    beforeImages = beforeParts,
                    afterImages = afterParts,
                )
            }
        } else {
            val beforePart = beforeUris.firstOrNull()?.let { uri ->
                when (val r = MultipartHelper.buildImagePart(context, uri, "before_image")) {
                    is MultipartHelper.FileBuildResult.Ok -> r.part
                    is MultipartHelper.FileBuildResult.Error -> return ApiResult.Error(r.message)
                }
            }
            val afterPart = afterUris.firstOrNull()?.let { uri ->
                when (val r = MultipartHelper.buildImagePart(context, uri, "after_image")) {
                    is MultipartHelper.FileBuildResult.Ok -> r.part
                    is MultipartHelper.FileBuildResult.Error -> return ApiResult.Error(r.message)
                }
            }
            safeApiCall(onUnauthorized = ::handleUnauthorized) {
                api.submitTaskReport(
                    taskId = taskId,
                    reportText = MultipartHelper.textPart(reportText.trim()),
                    beforeImage = beforePart,
                    afterImage = afterPart,
                )
            }
        }
    }

    // ==========================
    // Notifications, Balances, Reviews, Support
    // ==========================
    suspend fun fetchNotifications(): ApiResult<List<NotificationItem>> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) { api.getNotifications() }

    suspend fun fetchBalances(): ApiResult<List<BalanceItem>> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) { api.getBalances() }

    suspend fun submitReview(request: ReviewRequest): ApiResult<Unit> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) { api.submitReview(request) }

    suspend fun createSupportTicket(
        subject: String,
        message: String,
        priority: String,
    ): ApiResult<SupportTicketResult> =
        safeApiCall(onUnauthorized = ::handleUnauthorized) {
            api.createSupportTicket(SupportTicketRequest(subject.trim(), message.trim(), priority))
        }
}
