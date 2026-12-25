package com.example.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.api.AddressItem
import com.example.data.api.CategoryItem
import com.example.data.api.CurrencyConfig
import com.example.data.api.ProductItem
import com.example.ui.components.CachedDataBanner
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingView
import com.example.ui.components.ServerGapNoticeCard
import com.example.ui.components.SmartSolarTopBar
import com.example.ui.components.SolarPrimaryButton
import com.example.ui.state.CartItem
import com.example.ui.state.SolarFormatters
import com.example.ui.state.UiState
import com.example.ui.theme.SolarBorderSoft
import com.example.ui.theme.SolarEarthyGold
import com.example.ui.theme.SolarEarthyGoldDark
import com.example.ui.theme.SolarEarthyGoldSoft
import com.example.ui.theme.SolarForestGreen
import com.example.ui.theme.SolarForestGreenDark
import com.example.ui.theme.SolarSageGreen
import com.example.ui.theme.SolarSuccess
import com.example.ui.theme.SolarSuccessContainer

enum class ProductSortOption(val label: String) {
    LATEST("الأحدث"),
    PRICE_LOW("السعر الأقل"),
    PRICE_HIGH("السعر الأعلى"),
    TOP_RATED("الأعلى تقييماً"),
    IN_STOCK("المتوفر في المخزون"),
}

@Composable
fun ProductsScreen(
    categoriesState: UiState<List<CategoryItem>>,
    productsState: UiState<List<ProductItem>>,
    selectedCategoryId: Long?,
    searchQuery: String,
    currencies: List<CurrencyConfig>,
    cartCount: Int,
    isGuest: Boolean = false,
    resolveAssetUrl: (String?) -> String?,
    onFilter: (Long?, String?, String, Boolean) -> Unit,
    onSelectProduct: (ProductItem) -> Unit,
    onOpenStoreForProduct: ((ProductItem) -> Unit)? = null,
    onOpenCart: () -> Unit,
    onLoginClick: (() -> Unit)? = null,
    onOpenServerSettings: (() -> Unit)? = null,
) {
    var query by remember(searchQuery) { mutableStateOf(searchQuery) }
    var selectedSort by remember { mutableStateOf(ProductSortOption.LATEST) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SmartSolarTopBar(
            title = "المنتجات الشمسية",
            subtitle = "تصفح حسب التصنيف ورتّب النتائج",
            actions = {
                IconButton(
                    onClick = { onFilter(selectedCategoryId, null, query, true) },
                    modifier = Modifier.testTag("products_refresh_button"),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "تحديث المنتجات", tint = SolarForestGreen)
                }
                IconButton(
                    onClick = onOpenCart,
                    modifier = Modifier.testTag("products_cart_button"),
                ) {
                    BadgedBox(
                        badge = {
                            if (!isGuest && cartCount > 0) {
                                Badge(
                                    containerColor = SolarEarthyGold,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                ) {
                                    Text(cartCount.toString(), fontWeight = FontWeight.Bold)
                                }
                            }
                        },
                    ) {
                        Icon(Icons.Filled.ShoppingCart, contentDescription = "سلة الشراء", tint = SolarForestGreen)
                    }
                }
            },
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Search Bar
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث عن ألواح، بطاريات، عواكس...") },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = SolarForestGreen) },
                trailingIcon = {
                    TextButton(onClick = { onFilter(selectedCategoryId, null, query, false) }) {
                        Text("بحث", color = SolarForestGreen, fontWeight = FontWeight.Bold)
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = SolarForestGreen,
                    unfocusedBorderColor = SolarBorderSoft,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("products_search_input"),
            )

            // Real DB Categories Filter ONLY (currency filter chips removed from top area per spec)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { onFilter(null, null, query, false) },
                        label = { Text("الكل", fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            selectedContainerColor = SolarForestGreen,
                            selectedLabelColor = Color.White,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedCategoryId == null,
                            borderColor = SolarBorderSoft,
                        ),
                        modifier = Modifier.testTag("category_chip_all"),
                    )
                }
                if (categoriesState is UiState.Success) {
                    items(categoriesState.data, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { onFilter(cat.id, null, query, false) },
                            label = { Text(cat.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White,
                                selectedContainerColor = SolarForestGreen,
                                selectedLabelColor = Color.White,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedCategoryId == cat.id,
                                borderColor = SolarBorderSoft,
                            ),
                            modifier = Modifier.testTag("category_chip_${cat.id}"),
                        )
                    }
                }
            }

            // Sort options bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Sort,
                    contentDescription = "ترتيب المنتجات",
                    tint = SolarEarthyGoldDark,
                    modifier = Modifier.size(18.dp),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ProductSortOption.entries) { opt ->
                        val selected = selectedSort == opt
                        FilterChip(
                            selected = selected,
                            onClick = { selectedSort = opt },
                            label = { Text(opt.label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White,
                                selectedContainerColor = SolarEarthyGoldSoft,
                                selectedLabelColor = SolarEarthyGoldDark,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SolarBorderSoft,
                                selectedBorderColor = SolarEarthyGold,
                            ),
                            modifier = Modifier.testTag("sort_chip_${opt.name.lowercase()}"),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        when (productsState) {
            is UiState.Loading, UiState.Idle -> LoadingView("جاري تحميل المنتجات...")
            is UiState.Error -> ErrorStateView(
                message = if (productsState.isUnauthorized && isGuest) {
                    "يتطلب الخادم حالياً تسجيل الدخول لعرض المنتجات (HTTP 401). سجّل الدخول أو أتح مسار GET /products للزوار في PHP."
                } else {
                    productsState.message
                },
                onRetry = { onFilter(selectedCategoryId, null, query, true) },
                secondaryActionLabel = when {
                    productsState.isUnauthorized && isGuest && onLoginClick != null -> "تسجيل الدخول"
                    onOpenServerSettings != null -> "إعداد الخادم"
                    else -> null
                },
                onSecondaryAction = when {
                    productsState.isUnauthorized && isGuest -> onLoginClick
                    else -> onOpenServerSettings
                },
            )
            is UiState.Success -> {
                val baseList = productsState.data
                val hasMultipleCurrencies = remember(baseList) {
                    baseList.map { it.currencyCode.uppercase() }.distinct().size > 1
                }
                val isPriceSort = selectedSort == ProductSortOption.PRICE_LOW || selectedSort == ProductSortOption.PRICE_HIGH

                val sortedItems = remember(baseList, selectedSort) {
                    when (selectedSort) {
                        ProductSortOption.LATEST -> baseList
                        ProductSortOption.PRICE_LOW -> baseList.sortedBy { it.price }
                        ProductSortOption.PRICE_HIGH -> baseList.sortedByDescending { it.price }
                        ProductSortOption.TOP_RATED -> baseList.sortedByDescending { it.displayRating ?: -1.0 }
                        ProductSortOption.IN_STOCK -> baseList.filter { it.stockQty > 0 }.ifEmpty { emptyList() }
                    }
                }

                if (sortedItems.isEmpty()) {
                    EmptyStateView(
                        title = "لا توجد منتجات مطابقة",
                        subtitle = if (selectedSort == ProductSortOption.IN_STOCK) {
                            "لا توجد منتجات متوفرة في المخزون ضمن هذا التصنيف حالياً."
                        } else {
                            "جرّب تغيير التصنيف أو كلمة البحث."
                        },
                        actionLabel = "إعادة تعيين البحث",
                        onAction = {
                            query = ""
                            selectedSort = ProductSortOption.LATEST
                            onFilter(null, null, "", true)
                        },
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (productsState.isFromCache) {
                            item {
                                CachedDataBanner(
                                    message = productsState.cacheNotice
                                        ?: "تُعرض آخر منتجات محفوظة محلياً لأن الاتصال بالخادم غير متوفر.",
                                    onRetry = { onFilter(selectedCategoryId, null, query, true) },
                                )
                            }
                        }

                        // Strictly avoid mixing different currencies in one price sort
                        if (isPriceSort && hasMultipleCurrencies) {
                            item {
                                Surface(
                                    color = SolarEarthyGoldSoft,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, SolarEarthyGold.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(Icons.Filled.Info, null, tint = SolarEarthyGoldDark, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "يتم ترتيب كل عملة بشكل مستقل لمنع خلط أسعار YER و SAR و USD في ترتيب واحد.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                            val grouped = baseList.groupBy { it.currencyCode.uppercase() }
                            grouped.forEach { (cc, groupItems) ->
                                val ordered = if (selectedSort == ProductSortOption.PRICE_LOW) {
                                    groupItems.sortedBy { it.price }
                                } else {
                                    groupItems.sortedByDescending { it.price }
                                }
                                item(key = "hdr_$cc") {
                                    Text(
                                        text = "المنتجات بعملة ${SolarFormatters.currencyLabel(cc, currencies)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SolarForestGreenDark,
                                    )
                                }
                                val rows = ordered.chunked(2)
                                items(rows, key = { row -> "row_${cc}_${row.first().id}" }) { pair ->
                                    ProductPairRow(
                                        pair = pair,
                                        currencies = currencies,
                                        resolveAssetUrl = resolveAssetUrl,
                                        onSelectProduct = onSelectProduct,
                                        onOpenStoreForProduct = onOpenStoreForProduct,
                                    )
                                }
                            }
                        } else {
                            val rows = sortedItems.chunked(2)
                            items(rows, key = { row -> "row_${row.first().id}" }) { pair ->
                                ProductPairRow(
                                    pair = pair,
                                    currencies = currencies,
                                    resolveAssetUrl = resolveAssetUrl,
                                    onSelectProduct = onSelectProduct,
                                    onOpenStoreForProduct = onOpenStoreForProduct,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductPairRow(
    pair: List<ProductItem>,
    currencies: List<CurrencyConfig>,
    resolveAssetUrl: (String?) -> String?,
    onSelectProduct: (ProductItem) -> Unit,
    onOpenStoreForProduct: ((ProductItem) -> Unit)?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ProductGridCard(
            product = pair[0],
            currencies = currencies,
            resolveAssetUrl = resolveAssetUrl,
            onClick = { onSelectProduct(pair[0]) },
            onStoreClick = onOpenStoreForProduct?.let { cb -> { cb(pair[0]) } },
            modifier = Modifier.weight(1f),
        )
        if (pair.size > 1) {
            ProductGridCard(
                product = pair[1],
                currencies = currencies,
                resolveAssetUrl = resolveAssetUrl,
                onClick = { onSelectProduct(pair[1]) },
                onStoreClick = onOpenStoreForProduct?.let { cb -> { cb(pair[1]) } },
                modifier = Modifier.weight(1f),
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun ProductDetailScreen(
    product: ProductItem,
    currencies: List<CurrencyConfig>,
    isGuest: Boolean = false,
    resolveAssetUrl: (String?) -> String?,
    onAddToCart: (ProductItem, Int) -> Unit,
    onOpenStore: ((ProductItem) -> Unit)? = null,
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
                    .clip(RoundedCornerShape(22.dp)),
                color = SolarSageGreen,
                border = BorderStroke(1.dp, SolarBorderSoft),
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
                            tint = SolarForestGreen,
                            modifier = Modifier.size(64.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (!product.categoryName.isNullOrBlank()) {
                    Surface(
                        color = SolarEarthyGoldSoft,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = product.categoryName,
                            style = MaterialTheme.typography.labelSmall,
                            color = SolarEarthyGoldDark,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                Text(
                    product.displayName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = SolarFormatters.formatAmount(product.price, product.currencyCode, currencies),
                    style = MaterialTheme.typography.headlineSmall,
                    color = SolarForestGreen,
                    fontWeight = FontWeight.Bold,
                )
                if (product.displayRating != null && product.displayRating!! > 0.0) {
                    Surface(color = SolarEarthyGoldSoft, shape = RoundedCornerShape(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Icon(Icons.Filled.Star, null, tint = SolarEarthyGoldDark, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                String.format("%.1f", product.displayRating),
                                style = MaterialTheme.typography.titleSmall,
                                color = SolarEarthyGoldDark,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Store / Seller link card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .let { if (onOpenStore != null) it.clickable { onOpenStore(product) } else it },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SolarBorderSoft),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SolarSageGreen,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Storefront, null, tint = SolarForestGreen, modifier = Modifier.size(22.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    "المتجر والبائع",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    product.displayStore,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        if (onOpenStore != null) {
                            OutlinedButton(
                                onClick = { onOpenStore(product) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, SolarForestGreen),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("product_visit_store_button"),
                            ) {
                                Text("زيارة المتجر", color = SolarForestGreen, fontWeight = FontWeight.Bold)
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = SolarForestGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = SolarBorderSoft)

                    Text(
                        text = if (product.stockQty > 0) "حالة التوفر: متاح (${product.stockQty} وحدة)" else "حالة التوفر: نفد المخزون",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (product.stockQty > 0) SolarForestGreenDark else MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium,
                    )
                    if ((product.warrantyYears ?: 0) > 0) {
                        Text("الضمان: ${product.warrantyYears} سنوات", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (!product.sku.isNullOrBlank()) {
                        Text(
                            "الرمز (SKU): ${product.sku}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (!product.description.isNullOrBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SolarBorderSoft),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("وصف المنتج", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            product.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            ServerGapNoticeCard(
                title = "قائمة التقييمات المستقلة",
                message = "التفاصيل المعروضة مأخوذة مباشرة من قائمة المنتجات (/products). مسار جلب قائمة التقييمات وتفاصيل المتجر المنفصل غير منفذ بعد في API.",
            )
        }

        Surface(
            color = Color.White,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!isGuest) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (quantity > 1) quantity-- }) {
                            Icon(Icons.Filled.Remove, contentDescription = "إنقاص الكمية", tint = SolarForestGreen)
                        }
                        Text(quantity.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { if (quantity < product.stockQty) quantity++ }) {
                            Icon(Icons.Filled.Add, contentDescription = "زيادة الكمية", tint = SolarForestGreen)
                        }
                    }
                }
                SolarPrimaryButton(
                    text = when {
                        product.stockQty <= 0 -> "نفد المخزون"
                        isGuest -> "إضافة إلى السلة"
                        else -> "إضافة إلى السلة"
                    },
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
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SolarBorderSoft),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("عنوان التسليم", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                TextButton(onClick = onOpenAddresses) { Text("إدارة العناوين", color = SolarForestGreen) }
                            }
                            when (addressesState) {
                                is UiState.Success -> {
                                    if (addressesState.data.isEmpty()) {
                                        Text(
                                            "أضف عنواناً بإحداثيات الخريطة أولاً لإتمام الطلب.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error,
                                        )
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

                // Currency groups (strictly separated)
                groupedByCurrency.forEach { (currencyCode, items) ->
                    val subtotal = items.sumOf { it.subtotal }
                    item(key = "group_$currencyCode") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, SolarBorderSoft),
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
                                                color = SolarForestGreen,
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
                                    HorizontalDivider(color = SolarBorderSoft)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("الإجمالي التقديري ($currencyCode)", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        SolarFormatters.formatAmount(subtotal, currencyCode, currencies),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SolarForestGreen,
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
