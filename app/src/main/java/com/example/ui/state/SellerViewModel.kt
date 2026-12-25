package com.example.ui.state

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiResult
import com.example.data.api.BalanceItem
import com.example.data.api.CategoryItem
import com.example.data.api.ProductItem
import com.example.data.api.SellerOrderSummary
import com.example.data.api.UserProfile
import com.example.data.repository.SmartSolarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SellerViewModel(private val repository: SmartSolarRepository) : ViewModel() {

    private val _productsState = MutableStateFlow<UiState<List<ProductItem>>>(UiState.Idle)
    val productsState: StateFlow<UiState<List<ProductItem>>> = _productsState.asStateFlow()

    private val _ordersState = MutableStateFlow<UiState<List<SellerOrderSummary>>>(UiState.Idle)
    val ordersState: StateFlow<UiState<List<SellerOrderSummary>>> = _ordersState.asStateFlow()

    private val _balancesState = MutableStateFlow<UiState<List<BalanceItem>>>(UiState.Idle)
    val balancesState: StateFlow<UiState<List<BalanceItem>>> = _balancesState.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoryItem>>(emptyList())
    val categories: StateFlow<List<CategoryItem>> = _categories.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    fun loadDashboard() {
        loadProducts()
        loadOrders()
        loadBalances()
        loadCategories()
    }

    fun loadCategories() {
        viewModelScope.launch {
            when (val res = repository.fetchCategories()) {
                is ApiResult.Success -> _categories.value = res.data
                is ApiResult.Error -> Unit
            }
        }
    }

    fun loadProducts() {
        viewModelScope.launch {
            _productsState.value = UiState.Loading
            when (val res = repository.fetchSellerProducts()) {
                is ApiResult.Success -> _productsState.value = UiState.Success(res.data)
                is ApiResult.Error -> _productsState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun loadOrders() {
        viewModelScope.launch {
            _ordersState.value = UiState.Loading
            when (val res = repository.fetchSellerOrders()) {
                is ApiResult.Success -> _ordersState.value = UiState.Success(res.data)
                is ApiResult.Error -> _ordersState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun loadBalances() {
        viewModelScope.launch {
            _balancesState.value = UiState.Loading
            when (val res = repository.fetchBalances()) {
                is ApiResult.Success -> _balancesState.value = UiState.Success(res.data)
                is ApiResult.Error -> _balancesState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun addProduct(
        sku: String,
        name: String,
        categoryId: Long?,
        description: String,
        priceText: String,
        currencyCode: String,
        stockText: String,
        warrantyText: String,
        imageUris: List<Uri>,
    ) {
        val price = priceText.toDoubleOrNull()
        val stock = stockText.toIntOrNull()
        val warranty = warrantyText.toIntOrNull() ?: 0
        if (name.isBlank() || sku.isBlank() || categoryId == null) {
            _actionState.value = UiState.Error("يرجى إدخال اسم المنتج ورمز SKU واختيار التصنيف.")
            return
        }
        if (price == null || price <= 0) {
            _actionState.value = UiState.Error("أدخل سعراً صحيحاً أكبر من صفر.")
            return
        }
        if (stock == null || stock < 0) {
            _actionState.value = UiState.Error("أدخل كمية مخزون صحيحة (0 أو أكثر).")
            return
        }
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (
                val res = repository.createSellerProduct(
                    sku = sku,
                    name = name,
                    categoryId = categoryId,
                    description = description,
                    price = price,
                    currencyCode = currencyCode,
                    stockQty = stock,
                    warrantyYears = warranty.coerceAtLeast(0),
                    imageUris = imageUris,
                )
            ) {
                is ApiResult.Success -> {
                    _actionState.value = UiState.Success("تمت إضافة المنتج وحفظه على الخادم بنجاح.")
                    loadProducts()
                }
                is ApiResult.Error -> _actionState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun advanceOrderStatus(order: SellerOrderSummary) {
        val next = order.nextAllowedStatus ?: return
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (val res = repository.updateSellerOrderStatus(order.id, next)) {
                is ApiResult.Success -> {
                    _actionState.value = UiState.Success("تم تحديث حالة الطلب إلى: ${SolarFormatters.statusLabel(next)}")
                    loadOrders()
                }
                is ApiResult.Error -> _actionState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun completeStoreProfile(
        city: String,
        address: String,
        shopName: String,
        description: String,
        shopSpecs: String,
        logoUri: Uri?,
        shopPhotoUri: Uri?,
        onUpdated: (UserProfile) -> Unit,
    ) {
        if (shopName.isBlank()) {
            _actionState.value = UiState.Error("اسم المتجر مطلوب.")
            return
        }
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (
                val res = repository.completeSellerProfile(
                    city, address, shopName, description, shopSpecs, logoUri, shopPhotoUri
                )
            ) {
                is ApiResult.Success -> {
                    _actionState.value = UiState.Success("تم تحديث بيانات المتجر بنجاح.")
                    onUpdated(res.data)
                }
                is ApiResult.Error -> _actionState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun clearActionState() { _actionState.value = UiState.Idle }
}
