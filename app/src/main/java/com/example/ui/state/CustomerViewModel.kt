package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.AddressItem
import com.example.data.api.ApiResult
import com.example.data.api.CategoryItem
import com.example.data.api.CreateAddressRequest
import com.example.data.api.OrderItemPayload
import com.example.data.api.OrderSummary
import com.example.data.api.ProductItem
import com.example.data.api.ReviewRequest
import com.example.data.api.SolarAppliancePayload
import com.example.data.api.SolarDesignRequest
import com.example.data.api.SolarDesignResult
import com.example.data.api.StoreSummary
import com.example.data.repository.SmartSolarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CustomerViewModel(private val repository: SmartSolarRepository) : ViewModel() {

    private val _categoriesState = MutableStateFlow<UiState<List<CategoryItem>>>(UiState.Idle)
    val categoriesState: StateFlow<UiState<List<CategoryItem>>> = _categoriesState.asStateFlow()

    private val _productsState = MutableStateFlow<UiState<List<ProductItem>>>(UiState.Idle)
    val productsState: StateFlow<UiState<List<ProductItem>>> = _productsState.asStateFlow()

    // Full unfiltered snapshot used to build the real Stores & Sellers directory without cross-contamination
    private val _storesState = MutableStateFlow<UiState<List<StoreSummary>>>(UiState.Idle)
    val storesState: StateFlow<UiState<List<StoreSummary>>> = _storesState.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<Long?>(null)
    val selectedCategoryId: StateFlow<Long?> = _selectedCategoryId.asStateFlow()

    private val _selectedCurrencyFilter = MutableStateFlow<String?>(null)
    val selectedCurrencyFilter: StateFlow<String?> = _selectedCurrencyFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Cart kept strictly local before checkout; grouped per currency so currencies are NEVER summed together.
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _addressesState = MutableStateFlow<UiState<List<AddressItem>>>(UiState.Idle)
    val addressesState: StateFlow<UiState<List<AddressItem>>> = _addressesState.asStateFlow()

    private val _addressActionState = MutableStateFlow<UiState<AddressItem>>(UiState.Idle)
    val addressActionState: StateFlow<UiState<AddressItem>> = _addressActionState.asStateFlow()

    private val _ordersState = MutableStateFlow<UiState<List<OrderSummary>>>(UiState.Idle)
    val ordersState: StateFlow<UiState<List<OrderSummary>>> = _ordersState.asStateFlow()

    private val _orderActionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val orderActionState: StateFlow<UiState<String>> = _orderActionState.asStateFlow()

    private val _lastCreatedOrder = MutableStateFlow<OrderSummary?>(null)
    val lastCreatedOrder: StateFlow<OrderSummary?> = _lastCreatedOrder.asStateFlow()

    // Solar Design state
    private val _appliances = MutableStateFlow<List<ApplianceLoadItem>>(emptyList())
    val appliances: StateFlow<List<ApplianceLoadItem>> = _appliances.asStateFlow()

    private val _designResultState = MutableStateFlow<UiState<SolarDesignResult>>(UiState.Idle)
    val designResultState: StateFlow<UiState<SolarDesignResult>> = _designResultState.asStateFlow()

    val sessionSolarDesigns: StateFlow<List<SolarDesignResult>> = repository.sessionSolarDesigns

    private val _reviewState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val reviewState: StateFlow<UiState<String>> = _reviewState.asStateFlow()

    private val _cartNotice = MutableStateFlow<String?>(null)
    val cartNotice: StateFlow<String?> = _cartNotice.asStateFlow()

    private var nextApplianceId = 1L

    /**
     * Loads public categories and products lazily ONLY when a browsing screen needs them.
     * Reuses cached Success states unless forceRefresh = true to avoid redundant network requests.
     */
    fun ensurePublicCatalogLoaded(forceRefresh: Boolean = false) {
        if (forceRefresh || _categoriesState.value is UiState.Idle) {
            loadCategories(forceRefresh)
        }
        if (forceRefresh || _productsState.value is UiState.Idle) {
            loadProducts(
                categoryId = if (forceRefresh) _selectedCategoryId.value else null,
                currency = if (forceRefresh) _selectedCurrencyFilter.value else null,
                query = if (forceRefresh) _searchQuery.value else "",
                forceRefresh = forceRefresh,
            )
        }
    }

    /**
     * Ensures the approved active stores list is populated from real unfiltered server products.
     */
    fun ensureStoresLoaded(forceRefresh: Boolean = false) {
        if (!forceRefresh && _storesState.value is UiState.Success && !(_storesState.value as UiState.Success).isFromCache) return
        viewModelScope.launch {
            _storesState.value = UiState.Loading
            when (val res = repository.fetchProducts(categoryId = null, currency = null, query = null, forceRefresh = forceRefresh)) {
                is ApiResult.Success -> {
                    val stores = StoreSummary.fromProducts(res.data)
                    _storesState.value = UiState.Success(
                        data = stores,
                        isFromCache = res.isFromCache,
                        cacheNotice = if (res.isFromCache) res.message else null,
                    )
                    if (_productsState.value is UiState.Idle || forceRefresh) {
                        _productsState.value = UiState.Success(
                            data = res.data,
                            isFromCache = res.isFromCache,
                            cacheNotice = if (res.isFromCache) res.message else null,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _storesState.value = UiState.Error(res.message, res.isUnauthorized, res.technicalDetails)
                }
            }
        }
    }

    fun loadHomeData(forceRefresh: Boolean = false) {
        ensurePublicCatalogLoaded(forceRefresh)
        ensureStoresLoaded(forceRefresh)
        loadAddresses()
        loadOrders()
    }

    fun resetCatalogForServerChange() {
        _categoriesState.value = UiState.Idle
        _productsState.value = UiState.Idle
        _storesState.value = UiState.Idle
        _selectedCategoryId.value = null
        _selectedCurrencyFilter.value = null
        _searchQuery.value = ""
    }

    fun loadCategories(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _categoriesState.value = UiState.Loading
            when (val res = repository.fetchCategories(forceRefresh = forceRefresh)) {
                is ApiResult.Success -> _categoriesState.value = UiState.Success(
                    data = res.data,
                    isFromCache = res.isFromCache,
                    cacheNotice = if (res.isFromCache) res.message else null,
                )
                is ApiResult.Error -> _categoriesState.value = UiState.Error(
                    res.message, res.isUnauthorized, res.technicalDetails
                )
            }
        }
    }

    fun loadProducts(
        categoryId: Long? = _selectedCategoryId.value,
        currency: String? = _selectedCurrencyFilter.value,
        query: String = _searchQuery.value,
        forceRefresh: Boolean = false,
    ) {
        _selectedCategoryId.value = categoryId
        _selectedCurrencyFilter.value = currency
        _searchQuery.value = query
        viewModelScope.launch {
            _productsState.value = UiState.Loading
            when (val res = repository.fetchProducts(categoryId, currency, query, forceRefresh)) {
                is ApiResult.Success -> {
                    _productsState.value = UiState.Success(
                        data = res.data,
                        isFromCache = res.isFromCache,
                        cacheNotice = if (res.isFromCache) res.message else null,
                    )
                    if (categoryId == null && currency.isNullOrBlank() && query.isBlank()) {
                        _storesState.value = UiState.Success(
                            data = StoreSummary.fromProducts(res.data),
                            isFromCache = res.isFromCache,
                            cacheNotice = if (res.isFromCache) res.message else null,
                        )
                    }
                }
                is ApiResult.Error -> _productsState.value = UiState.Error(
                    res.message, res.isUnauthorized, res.technicalDetails
                )
            }
        }
    }

    fun findStoreForProduct(product: ProductItem): StoreSummary? {
        val currentStores = (_storesState.value as? UiState.Success)?.data
        val match = currentStores?.firstOrNull { it.storeKey == product.storeKey }
        if (match != null) return match
        // Fallback: build single-store view from currently loaded products strictly matching this seller key
        val loadedProducts = (_productsState.value as? UiState.Success)?.data.orEmpty()
        val sellerProducts = loadedProducts.filter { it.storeKey == product.storeKey && it.isPubliclyAvailable }
        return StoreSummary.fromProducts(if (sellerProducts.isNotEmpty()) sellerProducts else listOf(product)).firstOrNull()
    }

    fun clearSessionForLogout() {
        _cartItems.value = emptyList()
        _addressesState.value = UiState.Idle
        _ordersState.value = UiState.Idle
        _orderActionState.value = UiState.Idle
        _designResultState.value = UiState.Idle
    }

    fun addToCart(product: ProductItem, qty: Int = 1): Boolean {
        if (qty <= 0) {
            _cartNotice.value = "الكمية يجب أن تكون أكبر من صفر."
            return false
        }
        if (product.stockQty <= 0) {
            _cartNotice.value = "هذا المنتج غير متوفر في المخزون حالياً."
            return false
        }
        val current = _cartItems.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.product.id == product.id }
        if (existingIdx >= 0) {
            val newQty = current[existingIdx].quantity + qty
            if (newQty > product.stockQty) {
                _cartNotice.value = "الكمية المطلوبة تتجاوز المخزون المتاح (${product.stockQty})."
                return false
            }
            current[existingIdx] = current[existingIdx].copy(quantity = newQty)
        } else {
            val safeQty = qty.coerceAtMost(product.stockQty)
            current.add(CartItem(product = product, quantity = safeQty))
        }
        _cartItems.value = current
        _cartNotice.value = "تمت إضافة ${product.displayName} إلى السلة."
        return true
    }

    fun updateCartQuantity(productId: Long, newQty: Int) {
        if (newQty <= 0) {
            removeFromCart(productId)
            return
        }
        _cartItems.value = _cartItems.value.map { item ->
            if (item.product.id == productId) {
                val max = item.product.stockQty.coerceAtLeast(1)
                item.copy(quantity = newQty.coerceAtMost(max))
            } else {
                item
            }
        }
    }

    fun removeFromCart(productId: Long) {
        _cartItems.value = _cartItems.value.filterNot { it.product.id == productId }
    }

    fun clearCartCurrency(currencyCode: String) {
        _cartItems.value = _cartItems.value.filterNot { it.product.currencyCode.equals(currencyCode, true) }
    }

    fun clearCartNotice() { _cartNotice.value = null }
    fun clearOrderActionState() { _orderActionState.value = UiState.Idle }
    fun clearAddressActionState() { _addressActionState.value = UiState.Idle }
    fun clearReviewState() { _reviewState.value = UiState.Idle }

    fun loadAddresses() {
        viewModelScope.launch {
            _addressesState.value = UiState.Loading
            when (val res = repository.fetchAddresses()) {
                is ApiResult.Success -> _addressesState.value = UiState.Success(res.data)
                is ApiResult.Error -> _addressesState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun addAddress(
        label: String,
        city: String,
        district: String,
        streetAddress: String,
        latitude: Double?,
        longitude: Double?,
        isDefault: Boolean,
    ) {
        if (latitude == null || longitude == null || (latitude == 0.0 && longitude == 0.0)) {
            _addressActionState.value = UiState.Error("يجب تحديد الموقع وإحداثيات GPS الفعلية قبل حفظ العنوان.")
            return
        }
        if (label.isBlank() || city.isBlank() || streetAddress.isBlank()) {
            _addressActionState.value = UiState.Error("يرجى إكمال اسم العنوان والمدينة والشارع.")
            return
        }
        viewModelScope.launch {
            _addressActionState.value = UiState.Loading
            val req = CreateAddressRequest(
                label = label.trim(),
                city = city.trim(),
                district = district.trim(),
                streetAddress = streetAddress.trim(),
                latitude = latitude,
                longitude = longitude,
                isDefault = if (isDefault) 1 else 0,
            )
            when (val res = repository.createAddress(req)) {
                is ApiResult.Success -> {
                    _addressActionState.value = UiState.Success(res.data)
                    loadAddresses()
                }
                is ApiResult.Error -> {
                    _addressActionState.value = UiState.Error(res.message, res.isUnauthorized)
                }
            }
        }
    }

    fun submitProductOrder(currencyCode: String, addressId: Long, notes: String? = null) {
        val itemsForCurrency = _cartItems.value.filter { it.product.currencyCode.equals(currencyCode, true) }
        if (itemsForCurrency.isEmpty()) {
            _orderActionState.value = UiState.Error("لا توجد منتجات بهذه العملة داخل السلة.")
            return
        }
        viewModelScope.launch {
            _orderActionState.value = UiState.Loading
            val payloads = itemsForCurrency.map { OrderItemPayload(it.product.id, it.quantity) }
            when (val res = repository.createProductOrder(addressId, currencyCode, payloads, notes)) {
                is ApiResult.Success -> {
                    _lastCreatedOrder.value = res.data
                    clearCartCurrency(currencyCode)
                    _orderActionState.value = UiState.Success(
                        "تم إنشاء الطلب بنجاح برقم ${res.data.displayNumber}"
                    )
                    loadOrders()
                }
                is ApiResult.Error -> _orderActionState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun submitServiceOrder(
        orderType: String,
        addressId: Long,
        description: String,
        solarDesignId: Long?,
        currencyCode: String,
        agreedFee: Double,
    ) {
        if (description.isBlank()) {
            _orderActionState.value = UiState.Error("يرجى إدخال وصف الطلب.")
            return
        }
        viewModelScope.launch {
            _orderActionState.value = UiState.Loading
            when (
                val res = repository.createServiceOrder(
                    orderType = orderType,
                    addressId = addressId,
                    description = description,
                    solarDesignId = solarDesignId,
                    currencyCode = currencyCode,
                    agreedFee = agreedFee,
                )
            ) {
                is ApiResult.Success -> {
                    _lastCreatedOrder.value = res.data
                    _orderActionState.value = UiState.Success(
                        "تم إرسال طلب ${SolarFormatters.orderTypeLabel(orderType)} بنجاح (${res.data.displayNumber})"
                    )
                    loadOrders()
                }
                is ApiResult.Error -> _orderActionState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun loadOrders() {
        viewModelScope.launch {
            _ordersState.value = UiState.Loading
            when (val res = repository.fetchOrders()) {
                is ApiResult.Success -> _ordersState.value = UiState.Success(res.data)
                is ApiResult.Error -> _ordersState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun requestOrderDeletion(orderId: Long, reason: String) {
        if (reason.isBlank()) {
            _orderActionState.value = UiState.Error("يرجى ذكر سبب طلب الحذف أو الإلغاء.")
            return
        }
        viewModelScope.launch {
            _orderActionState.value = UiState.Loading
            when (val res = repository.requestOrderDeletion(orderId, reason)) {
                is ApiResult.Success -> {
                    _orderActionState.value = UiState.Success("تم إرسال طلب الحذف إلى الإدارة، وسيتم إشعارك بالقرار.")
                    loadOrders()
                }
                is ApiResult.Error -> {
                    val msg = if (res.isConflict) {
                        "يوجد طلب حذف مرسل مسبقاً لهذا الطلب وينتظر مراجعة الإدارة."
                    } else res.message
                    _orderActionState.value = UiState.Error(msg, res.isUnauthorized)
                }
            }
        }
    }

    fun confirmOrderReceived(orderId: Long) {
        viewModelScope.launch {
            _orderActionState.value = UiState.Loading
            when (val res = repository.confirmOrderReceived(orderId)) {
                is ApiResult.Success -> {
                    _orderActionState.value = UiState.Success("تم تأكيد استلام الطلب بنجاح.")
                    loadOrders()
                }
                is ApiResult.Error -> _orderActionState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    // Solar Design
    fun addAppliance(name: String, watts: Double, quantity: Int, dailyHours: Double) {
        if (name.isBlank() || watts <= 0 || quantity <= 0 || dailyHours <= 0 || dailyHours > 24) return
        val item = ApplianceLoadItem(nextApplianceId++, name.trim(), watts, quantity, dailyHours)
        _appliances.value = _appliances.value + item
    }

    fun removeAppliance(id: Long) {
        _appliances.value = _appliances.value.filterNot { it.id == id }
    }

    fun submitSolarDesign(title: String, currencyCode: String, estimatedCost: Double?) {
        val current = _appliances.value
        if (current.isEmpty()) {
            _designResultState.value = UiState.Error("أضف جهازاً كهربائياً واحداً على الأقل لحساب المنظومة.")
            return
        }
        viewModelScope.launch {
            _designResultState.value = UiState.Loading
            val req = SolarDesignRequest(
                title = title.ifBlank { "تصميم منظومة شمسية" },
                currencyCode = currencyCode,
                estimatedCost = estimatedCost,
                items = current.map {
                    SolarAppliancePayload(
                        applianceName = it.name,
                        watts = it.watts,
                        quantity = it.quantity,
                        dailyHours = it.dailyHours,
                    )
                },
            )
            when (val res = repository.submitSolarDesign(req)) {
                is ApiResult.Success -> _designResultState.value = UiState.Success(res.data)
                is ApiResult.Error -> _designResultState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun submitReview(orderId: Long, targetType: String, targetId: Long, rating: Int, comment: String) {
        if (rating !in 1..5) {
            _reviewState.value = UiState.Error("اختر تقييماً بين 1 و 5 نجوم.")
            return
        }
        viewModelScope.launch {
            _reviewState.value = UiState.Loading
            when (val res = repository.submitReview(ReviewRequest(orderId, targetType, targetId, rating, comment.trim()))) {
                is ApiResult.Success -> _reviewState.value = UiState.Success("تم إرسال التقييم بنجاح. شكراً لك!")
                is ApiResult.Error -> _reviewState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }
}
