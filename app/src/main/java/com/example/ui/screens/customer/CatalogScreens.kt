package com.example.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.api.AddressItem
import com.example.data.api.CategoryItem
import com.example.data.api.CurrencyConfig
import com.example.data.api.ProductItem
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingView
import com.example.ui.components.ServerGapNoticeCard
import com.example.ui.components.SmartSolarTopBar
import com.example.ui.components.SolarPrimaryButton
import com.example.ui.state.CartItem
import com.example.ui.state.SolarFormatters
import com.example.ui.state.UiState
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarSuccess
import com.example.ui.theme.SolarSuccessContainer

@Composable
fun ProductsScreen(
    categoriesState: UiState<List<CategoryItem>>,
    productsState: UiState<List<ProductItem>>,
    selectedCategoryId: Long?,
    selectedCurrency: String?,
    searchQuery: String,
    currencies: List<CurrencyConfig>,
    cartCount: Int,
    resolveAssetUrl: (String?) -> String?,
    onFilter: (Long?, String?, String) -> Unit,
    onSelectProduct: (ProductItem) -> Unit,
    onOpenCart: () -> Unit,
) {
    var query by remember(searchQuery) { mutableStateOf(searchQuery) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SmartSolarTopBar(
            title = "المنتجات الشمسية",
            actions = {
                IconButton(onClick = onOpenCart, modifier = Modifier.testTag("products_cart_button")) {
                    BadgedBox(badge = { if (cartCount > 0) Badge { Text(cartCount.toString()) } }) {
                        Icon(Icons.Filled.ShoppingCart, contentDescription = "سلة الشراء")
                    }
                }
            },
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث باسم المنتج أو المواصفات...") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    TextButton(onClick = { onFilter(selectedCategoryId, selectedCurrency, query) }) {
                        Text("بحث")
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("products_search_input"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            // Currency Filter (strictly YER, SAR, USD)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCurrency == null,
                        onClick = { onFilter(selectedCategoryId, null, query) },
                        label = { Text("كل العملات") },
                    )
                }
                items(currencies, key = { it.code }) { c ->
                    FilterChip(
                        selected = selectedCurrency.equals(c.code, true),
                        onClick = { onFilter(selectedCategoryId, c.code.uppercase(), query) },
                        label = { Text(c.code.uppercase()) },
                    )
                }
            }
            // Category Filter
            if (categoriesState is UiState.Success && categoriesState.data.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategoryId == null,
                            onClick = { onFilter(null, selectedCurrency, query) },
                            label = { Text("جميع التصنيفات") },
                        )
                    }
                    items(categoriesState.data, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { onFilter(cat.id, selectedCurrency, query) },
                            label = { Text(cat.displayName) },
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        when (productsState) {
            is UiState.Loading, UiState.Idle -> LoadingView("جاري تحميل المنتجات...")
            is UiState.Error -> ErrorStateView(productsState.message, onRetry = { onFilter(selectedCategoryId, selectedCurrency, query) })
            is UiState.Success -> {
                if (productsState.data.isEmpty()) {
                    EmptyStateView(
                        title = "لا توجد منتجات مطابقة",
                        subtitle = "جرّب تغيير التصنيف أو العملة أو كلمة البحث.",
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(productsState.data, key = { it.id }) { product ->
                            ProductRowCard(
                                product = product,
                                currencies = currencies,
                                resolveAssetUrl = resolveAssetUrl,
                                onClick = { onSelectProduct(product) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductDetailScreen(
    product: ProductItem,
    currencies: List<CurrencyConfig>,
    resolveAssetUrl: (String?) -> String?,
    onAddToCart: (ProductItem, Int) -> Unit,
    onBack: () -> Unit,
) {
    var quantity by remember { mutableStateOf(1) }
    val imgUrl = resolveAssetUrl(product.primaryImage)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(title = "تفاصيل المنتج", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(20.dp)),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                if (!imgUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = imgUrl,
                        contentDescription = product.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.SolarPower,
                            contentDescription = product.displayName,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp),
                        )
                    }
                }
            }
            Text(product.displayName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = SolarFormatters.formatAmount(product.price, product.currencyCode, currencies),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                if (product.displayRating != null && product.displayRating!! > 0.0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, null, tint = SolarGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(String.format("%.1f", product.displayRating), style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Storefront, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("المتجر: ${product.displayStore}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        text = "المخزون المتاح: ${product.stockQty}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (product.stockQty > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    )
                    if ((product.warrantyYears ?: 0) > 0) {
                        Text("الضمان: ${product.warrantyYears} سنوات", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (!product.sku.isNullOrBlank()) {
                        Text("الرمز (SKU): ${product.sku}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (!product.description.isNullOrBlank()) {
                Text("الوصف", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(product.description, style = MaterialTheme.typography.bodyMedium)
            }
            ServerGapNoticeCard(
                title = "قائمة التقييمات المستقلة",
                message = "التفاصيل المعروضة مأخوذة مباشرة من قائمة المنتجات (/products). مسار جلب قائمة التقييمات وتفاصيل المتجر المنفصل غير منفذ بعد في API.",
            )
        }
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (quantity > 1) quantity-- }) {
                        Icon(Icons.Filled.Remove, contentDescription = "إنقاص الكمية")
                    }
                    Text(quantity.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { if (quantity < product.stockQty) quantity++ }) {
                        Icon(Icons.Filled.Add, contentDescription = "زيادة الكمية")
                    }
                }
                SolarPrimaryButton(
                    text = if (product.stockQty > 0) "إضافة إلى السلة" else "نفد المخزون",
                    enabled = product.stockQty > 0,
                    testTag = "add_to_cart_button",
                    onClick = { onAddToCart(product, quantity) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
fun StoresScreen(
    productsState: UiState<List<ProductItem>>,
    onOpenProducts: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(title = "المتاجر والبائعون", onBack = onBack)
        when (productsState) {
            is UiState.Loading, UiState.Idle -> LoadingView("جاري جلب المتاجر...")
            is UiState.Error -> ErrorStateView(productsState.message)
            is UiState.Success -> {
                val grouped = productsState.data.groupBy { it.displayStore }
                if (grouped.isEmpty()) {
                    EmptyStateView(title = "لا توجد متاجر متاحة حالياً")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            ServerGapNoticeCard(
                                title = "مصدر بيانات المتاجر",
                                message = "يتم عرض المتاجر المستخرجة من استجابة /products لعدم وجود مسار مستقل لعرض المتاجر في API الحالية.",
                            )
                        }
                        items(grouped.entries.toList(), key = { it.key }) { (store, items) ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Filled.Storefront, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(store, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text("عدد المنتجات المتاحة: ${items.size}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    TextButton(onClick = onOpenProducts) { Text("عرض المنتجات") }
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
fun CartScreen(
    cartItems: List<CartItem>,
    addressesState: UiState<List<AddressItem>>,
    currencies: List<CurrencyConfig>,
    orderActionState: UiState<String>,
    onUpdateQty: (Long, Int) -> Unit,
    onRemove: (Long) -> Unit,
    onCheckoutCurrency: (String, Long) -> Unit,
    onOpenAddresses: () -> Unit,
    onBack: () -> Unit,
) {
    val groupedByCurrency = remember(cartItems) {
        cartItems.groupBy { it.product.currencyCode.uppercase() }
    }
    var selectedAddressId by remember { mutableStateOf<Long?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(title = "سلة الشراء", onBack = onBack)
        if (cartItems.isEmpty()) {
            EmptyStateView(
                title = "سلة الشراء فارغة",
                subtitle = "أضف منتجات شمسية لإنشاء طلب شراء جديد.",
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    ServerGapNoticeCard(
                        title = "فصل العملات والسعر الرسمي",
                        message = "لا يتم جمع عملات مختلفة (YER / SAR / USD) في إجمالي واحد، ويتولى الخادم التحقق النهائي من الأسعار والمخزون عند إنشاء الطلب.",
                    )
                }

                if (orderActionState is UiState.Success) {
                    item {
                        Surface(color = SolarSuccessContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(orderActionState.data, color = SolarSuccess, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
                if (orderActionState is UiState.Error) {
                    item {
                        Text(orderActionState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }

                // Address selector
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("عنوان التسليم", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                TextButton(onClick = onOpenAddresses) { Text("إدارة العناوين") }
                            }
                            when (addressesState) {
                                is UiState.Success -> {
                                    if (addressesState.data.isEmpty()) {
                                        Text("أضف عنواناً بإحداثيات الخريطة أولاً لإتمام الطلب.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                    } else {
                                        val effectiveSelected = selectedAddressId ?: addressesState.data.first().id
                                        addressesState.data.forEach { addr ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                RadioButton(
                                                    selected = effectiveSelected == addr.id,
                                                    onClick = { selectedAddressId = addr.id },
                                                )
                                                Column {
                                                    Text(addr.label ?: "عنوان", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                    Text(addr.formattedAddress, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }
                                }
                                is UiState.Loading -> LoadingView("جاري تحميل العناوين...")
                                is UiState.Error -> Text(addressesState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                UiState.Idle -> Unit
                            }
                        }
                    }
                }

                // Currency groups
                groupedByCurrency.forEach { (currencyCode, items) ->
                    val subtotal = items.sumOf { it.subtotal }
                    item(key = "group_$currencyCode") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "طلب بعملة ${SolarFormatters.currencyLabel(currencyCode, currencies)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                items.forEach { cartItem ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(cartItem.product.displayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                SolarFormatters.formatAmount(cartItem.product.price, currencyCode, currencies),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                        IconButton(onClick = { onUpdateQty(cartItem.product.id, cartItem.quantity - 1) }) {
                                            Icon(Icons.Filled.Remove, contentDescription = "إنقاص")
                                        }
                                        Text(cartItem.quantity.toString(), fontWeight = FontWeight.Bold)
                                        IconButton(onClick = { onUpdateQty(cartItem.product.id, cartItem.quantity + 1) }) {
                                            Icon(Icons.Filled.Add, contentDescription = "زيادة")
                                        }
                                        IconButton(onClick = { onRemove(cartItem.product.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                    HorizontalDivider()
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("الإجمالي التقديري (${currencyCode})", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        SolarFormatters.formatAmount(subtotal, currencyCode, currencies),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                val addrId = selectedAddressId
                                    ?: (addressesState as? UiState.Success)?.data?.firstOrNull()?.id
                                SolarPrimaryButton(
                                    text = "إرسال الطلب بعملة $currencyCode",
                                    enabled = addrId != null && orderActionState !is UiState.Loading,
                                    isLoading = orderActionState is UiState.Loading,
                                    testTag = "checkout_button_$currencyCode",
                                    onClick = { if (addrId != null) onCheckoutCurrency(currencyCode, addrId) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
