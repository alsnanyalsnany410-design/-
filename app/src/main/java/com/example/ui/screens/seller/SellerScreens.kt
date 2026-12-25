package com.example.ui.screens.seller

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.api.BalanceItem
import com.example.data.api.CategoryItem
import com.example.data.api.CurrencyConfig
import com.example.data.api.ProductItem
import com.example.data.api.SellerOrderSummary
import com.example.data.api.UserProfile
import com.example.ui.components.BalanceCardPerCurrency
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.ImagePickerStrip
import com.example.ui.components.LoadingView
import com.example.ui.components.ServerGapNoticeCard
import com.example.ui.components.SmartSolarTopBar
import com.example.ui.components.SolarPrimaryButton
import com.example.ui.components.StatCard
import com.example.ui.components.StatusBadge
import com.example.ui.state.SolarFormatters
import com.example.ui.state.UiState
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarNavy
import com.example.ui.theme.SolarSuccess
import com.example.ui.theme.SolarSuccessContainer
import com.example.ui.theme.SolarWarning

@Composable
fun SellerDashboardScreen(
    user: UserProfile?,
    productsState: UiState<List<ProductItem>>,
    ordersState: UiState<List<SellerOrderSummary>>,
    balancesState: UiState<List<BalanceItem>>,
    currencies: List<CurrencyConfig>,
    onOpenNotifications: () -> Unit,
    onOpenAddProduct: () -> Unit,
    onOpenProducts: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenStoreProfile: () -> Unit,
    onRefresh: () -> Unit,
) {
    LaunchedEffect(Unit) { onRefresh() }

    val productsCount = (productsState as? UiState.Success)?.data?.size ?: 0
    val lowStockCount = (productsState as? UiState.Success)?.data?.count { it.stockQty in 1..5 } ?: 0
    val outOfStockCount = (productsState as? UiState.Success)?.data?.count { it.stockQty <= 0 } ?: 0
    val newOrdersCount = (ordersState as? UiState.Success)?.data?.count { it.status.equals("pending", true) } ?: 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user?.shopName?.ifBlank { user.displayName } ?: "لوحة البائع",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge(user?.effectiveStatus)
                        if (user?.displayRating != null && user.displayRating!! > 0.0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, null, tint = SolarGold, modifier = Modifier.size(16.dp))
                                Text(String.format("%.1f", user.displayRating), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                Row {
                    IconButton(onClick = onRefresh) { Icon(Icons.Filled.Refresh, contentDescription = "تحديث") }
                    IconButton(onClick = onOpenNotifications) { Icon(Icons.Filled.Notifications, contentDescription = "الإشعارات") }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("المنتجات", productsCount.toString(), Icons.Filled.Inventory2, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                StatCard("طلبات جديدة", newOrdersCount.toString(), Icons.Filled.ReceiptLong, SolarGold, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("مخزون منخفض", lowStockCount.toString(), Icons.Filled.Warning, SolarWarning, Modifier.weight(1f))
                StatCard("نفد المخزون", outOfStockCount.toString(), Icons.Filled.Warning, MaterialTheme.colorScheme.error, Modifier.weight(1f))
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpenAddProduct, modifier = Modifier.weight(1f).height(48.dp)) {
                    Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إضافة منتج")
                }
                OutlinedButton(onClick = onOpenStoreProfile, modifier = Modifier.weight(1f).height(48.dp)) {
                    Icon(Icons.Filled.Storefront, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("بيانات المتجر")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("الأرصدة والمستحقات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = onOpenOrders) { Text("إدارة الطلبات") }
            }
        }

        when (balancesState) {
            is UiState.Loading, UiState.Idle -> item { LoadingView("جاري تحميل الأرصدة...") }
            is UiState.Error -> item { ErrorStateView(balancesState.message, onRetry = onRefresh) }
            is UiState.Success -> {
                if (balancesState.data.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "لا توجد أرصدة مسجلة بعد",
                            subtitle = "تُسجّل العمولات والمستحقات من الخادم بعد تأكيد العميل للاستلام.",
                        )
                    }
                } else {
                    items(balancesState.data, key = { it.currencyCode }) { b ->
                        BalanceCardPerCurrency(b, currencies)
                    }
                }
            }
        }
    }
}

@Composable
fun SellerProductsScreen(
    productsState: UiState<List<ProductItem>>,
    currencies: List<CurrencyConfig>,
    onAddProduct: () -> Unit,
    onRefresh: () -> Unit,
) {
    LaunchedEffect(Unit) { onRefresh() }

    Scaffold(
        topBar = {
            SmartSolarTopBar(
                title = "منتجاتي والمخزون",
                actions = { IconButton(onClick = onRefresh) { Icon(Icons.Filled.Refresh, contentDescription = "تحديث") } },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddProduct,
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("seller_add_product_fab"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "إضافة منتج", tint = MaterialTheme.colorScheme.onPrimary)
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            ServerGapNoticeCard(
                title = "تعديل وحذف المنتجات غير متاح عبر API",
                message = "تدعم API الحالية عرض المنتجات وإضافتها فقط (GET / POST /seller/products). مسارات PATCH/DELETE غير منفذة فعلياً في PHP.",
                modifier = Modifier.padding(16.dp),
            )
            when (productsState) {
                is UiState.Loading, UiState.Idle -> LoadingView("جاري تحميل منتجاتك...")
                is UiState.Error -> ErrorStateView(productsState.message, onRetry = onRefresh)
                is UiState.Success -> {
                    if (productsState.data.isEmpty()) {
                        EmptyStateView(
                            title = "لم تضف أي منتجات بعد",
                            subtitle = "اضغط + لإضافة منتجك الأول مع الصور والكمية.",
                            actionLabel = "إضافة منتج",
                            onAction = onAddProduct,
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(productsState.data, key = { it.id }) { p ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(p.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            val stockStatus = when {
                                                p.stockQty <= 0 -> "cancelled" to "نفد المخزون"
                                                p.stockQty <= 5 -> "pending" to "مخزون منخفض (${p.stockQty})"
                                                else -> "active" to "متاح (${p.stockQty})"
                                            }
                                            StatusBadge(stockStatus.first, stockStatus.second)
                                        }
                                        Text(
                                            SolarFormatters.formatAmount(p.price, p.currencyCode, currencies),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        if (!p.sku.isNullOrBlank()) {
                                            Text("SKU: ${p.sku}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SellerAddProductScreen(
    categories: List<CategoryItem>,
    currencies: List<CurrencyConfig>,
    actionState: UiState<String>,
    onSubmit: (String, String, Long?, String, String, String, String, String, List<Uri>) -> Unit,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    var sku by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf(categories.firstOrNull()?.id) }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf(currencies.firstOrNull()?.code?.uppercase() ?: "YER") }
    var stockQty by remember { mutableStateOf("10") }
    var warrantyYears by remember { mutableStateOf("2") }
    var imageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

    LaunchedEffect(actionState) {
        if (actionState is UiState.Success) onSaved()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(title = "إضافة منتج جديد", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("رمز المنتج (SKU) *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم المنتج *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            if (categories.isNotEmpty()) {
                Text("التصنيف *", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories, key = { it.id }) { cat ->
                        FilterChip(
                            selected = categoryId == cat.id,
                            onClick = { categoryId = cat.id },
                            label = { Text(cat.displayName) },
                        )
                    }
                }
            } else {
                Text("تعذر جلب التصنيفات من الخادم، أعد المحاولة قبل إضافة المنتج.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("وصف المنتج والمواصفات") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("السعر *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = stockQty, onValueChange = { stockQty = it }, label = { Text("المخزون *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.7f))
                OutlinedTextField(value = warrantyYears, onValueChange = { warrantyYears = it }, label = { Text("الضمان (سنة)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.8f))
            }
            Text("العملة *", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                currencies.forEach { c ->
                    FilterChip(
                        selected = currency == c.code.uppercase(),
                        onClick = { currency = c.code.uppercase() },
                        label = { Text(c.code.uppercase()) },
                    )
                }
            }
            ImagePickerStrip(
                label = "صور المنتج (images[])",
                selectedUris = imageUris,
                maxItems = 5,
                onAddUris = { imageUris = (imageUris + it).take(5) },
                onRemoveUri = { imageUris = imageUris - it },
            )
            if (actionState is UiState.Error) {
                Text(actionState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            SolarPrimaryButton(
                text = "حفظ المنتج وإرساله للخادم",
                isLoading = actionState is UiState.Loading,
                testTag = "seller_save_product_button",
                onClick = { onSubmit(sku, name, categoryId, description, price, currency, stockQty, warrantyYears, imageUris) },
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun SellerOrdersScreen(
    ordersState: UiState<List<SellerOrderSummary>>,
    actionState: UiState<String>,
    currencies: List<CurrencyConfig>,
    onRefresh: () -> Unit,
    onAdvanceStatus: (SellerOrderSummary) -> Unit,
    onClearAction: () -> Unit,
) {
    LaunchedEffect(Unit) { onRefresh() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SmartSolarTopBar(
            title = "طلبات المتجر",
            actions = { IconButton(onClick = onRefresh) { Icon(Icons.Filled.Refresh, contentDescription = "تحديث") } },
        )
        if (actionState is UiState.Success) {
            Surface(color = SolarSuccessContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(actionState.data, color = SolarSuccess, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = onClearAction) { Text("حسناً") }
                }
            }
        } else if (actionState is UiState.Error) {
            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(actionState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = onClearAction) { Text("إغلاق") }
                }
            }
        }

        when (ordersState) {
            is UiState.Loading, UiState.Idle -> LoadingView("جاري تحميل طلبات المتجر...")
            is UiState.Error -> ErrorStateView(ordersState.message, onRetry = onRefresh)
            is UiState.Success -> {
                if (ordersState.data.isEmpty()) {
                    EmptyStateView(title = "لا توجد طلبات حالياً", subtitle = "ستظهر هنا الطلبات الفرعية الخاصة بمنتجات متجرك.")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(ordersState.data, key = { it.id }) { order ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "طلب ${order.subOrderNumber ?: order.orderNumber ?: "#${order.id}"}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        StatusBadge(order.status)
                                    }
                                    if (!order.customerName.isNullOrBlank()) {
                                        Text("العميل: ${order.customerName}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (!order.customerPhone.isNullOrBlank()) {
                                        Text("الهاتف: ${order.customerPhone}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    val addr = order.deliveryAddress ?: order.city
                                    if (!addr.isNullOrBlank()) {
                                        Text("عنوان التسليم: $addr", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(
                                        text = SolarFormatters.formatAmount(order.displayTotal, order.currencyCode, currencies),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (order.items.isNotEmpty()) {
                                        HorizontalDivider()
                                        order.items.forEach { item ->
                                            Text("• ${item.displayName} × ${item.quantity}", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                    order.nextAllowedStatus?.let { next ->
                                        Spacer(modifier = Modifier.height(4.dp))
                                        SolarPrimaryButton(
                                            text = "تحديث الحالة إلى: ${SolarFormatters.statusLabel(next)}",
                                            isLoading = actionState is UiState.Loading,
                                            onClick = { onAdvanceStatus(order) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SellerStoreProfileScreen(
    user: UserProfile?,
    actionState: UiState<String>,
    onSubmit: (String, String, String, String, String, Uri?, Uri?) -> Unit,
    onBack: () -> Unit,
) {
    var city by remember(user) { mutableStateOf(user?.city ?: "") }
    var address by remember(user) { mutableStateOf(user?.address ?: "") }
    var shopName by remember(user) { mutableStateOf(user?.shopName ?: "") }
    var description by remember(user) { mutableStateOf(user?.description ?: "") }
    var specs by remember(user) { mutableStateOf(user?.shopSpecs ?: "") }
    var logo by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var photo by remember { mutableStateOf<List<Uri>>(emptyList()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(title = "استكمال بيانات المتجر", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("اسم المتجر *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("المدينة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("العنوان") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("وصف المتجر") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = specs, onValueChange = { specs = it }, label = { Text("مواصفات المحل") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            ImagePickerStrip(
                label = "شعار المتجر (logo)",
                selectedUris = logo,
                maxItems = 1,
                onAddUris = { logo = it.take(1) },
                onRemoveUri = { logo = emptyList() },
            )
            ImagePickerStrip(
                label = "صورة المحل (shop_photo)",
                selectedUris = photo,
                maxItems = 1,
                onAddUris = { photo = it.take(1) },
                onRemoveUri = { photo = emptyList() },
            )
            if (actionState is UiState.Error) {
                Text(actionState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            } else if (actionState is UiState.Success) {
                Text(actionState.data, color = SolarSuccess, style = MaterialTheme.typography.bodySmall)
            }
            SolarPrimaryButton(
                text = "حفظ بيانات المتجر",
                isLoading = actionState is UiState.Loading,
                onClick = { onSubmit(city, address, shopName, description, specs, logo.firstOrNull(), photo.firstOrNull()) },
            )
        }
    }
}

@Composable
fun BalancesScreen(
    title: String,
    balancesState: UiState<List<BalanceItem>>,
    currencies: List<CurrencyConfig>,
    onRefresh: () -> Unit,
) {
    LaunchedEffect(Unit) { onRefresh() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SmartSolarTopBar(
            title = title,
            actions = { IconButton(onClick = onRefresh) { Icon(Icons.Filled.Refresh, contentDescription = "تحديث") } },
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                ServerGapNoticeCard(
                    title = "فصل العملات والعمولات",
                    message = "تُحتسب العمولات داخل خادم PHP (FinanceService) وتُعرض الأرصدة لكل عملة (YER / SAR / USD) بشكل مستقل دون جمع أو تحويل. سجل العمليات التفصيلي غير متاح حالياً في API.",
                )
            }
            when (balancesState) {
                is UiState.Loading, UiState.Idle -> item { LoadingView("جاري تحميل الأرصدة...") }
                is UiState.Error -> item { ErrorStateView(balancesState.message, onRetry = onRefresh) }
                is UiState.Success -> {
                    if (balancesState.data.isEmpty()) {
                        item { EmptyStateView(title = "لا توجد أرصدة حالياً", subtitle = "تُحدَّث الأرصدة بعد تأكيد العملاء للطلبات المكتملة.") }
                    } else {
                        items(balancesState.data, key = { it.currencyCode }) { b ->
                            BalanceCardPerCurrency(b, currencies)
                        }
                    }
                }
            }
        }
    }
}
