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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.api.CurrencyConfig
import com.example.data.api.ProductItem
import com.example.data.api.StoreSummary
import com.example.ui.components.CachedDataBanner
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingView
import com.example.ui.components.ServerGapNoticeCard
import com.example.ui.components.SmartSolarTopBar
import com.example.ui.components.SolarPrimaryButton
import com.example.ui.state.UiState
import com.example.ui.theme.SolarBorderSoft
import com.example.ui.theme.SolarEarthyGold
import com.example.ui.theme.SolarEarthyGoldDark
import com.example.ui.theme.SolarEarthyGoldSoft
import com.example.ui.theme.SolarForestGreen
import com.example.ui.theme.SolarForestGreenDark
import com.example.ui.theme.SolarSageGreen
import com.example.ui.theme.SolarSageMuted

@Composable
fun StoresScreen(
    storesState: UiState<List<StoreSummary>>,
    isGuest: Boolean,
    resolveAssetUrl: (String?) -> String?,
    onSelectStore: (StoreSummary) -> Unit,
    onRetry: () -> Unit,
    onLoginClick: (() -> Unit)? = null,
    onOpenServerSettings: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
) {
    var query by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .let { if (onBack != null) it.safeDrawingPadding() else it },
    ) {
        SmartSolarTopBar(
            title = "المتاجر والبائعون",
            subtitle = "المتاجر المعتمدة ومنتجاتها الفعلية",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = onRetry,
                    modifier = Modifier.testTag("stores_refresh_button"),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "تحديث المتاجر", tint = SolarForestGreen)
                }
            },
        )
        when (storesState) {
            is UiState.Loading, UiState.Idle -> LoadingView("جاري جلب المتاجر والبائعين من الخادم...")
            is UiState.Error -> ErrorStateView(
                message = if (storesState.isUnauthorized && isGuest) {
                    "يتطلب الخادم حالياً تسجيل الدخول لعرض قائمة المتاجر المستخرجة من /products (HTTP 401)."
                } else {
                    storesState.message
                },
                onRetry = onRetry,
                secondaryActionLabel = when {
                    storesState.isUnauthorized && isGuest && onLoginClick != null -> "تسجيل الدخول"
                    onOpenServerSettings != null -> "إعداد الخادم"
                    else -> null
                },
                onSecondaryAction = when {
                    storesState.isUnauthorized && isGuest -> onLoginClick
                    else -> onOpenServerSettings
                },
            )
            is UiState.Success -> {
                // Cities derived strictly from real loaded store records
                val availableCities = remember(storesState.data) {
                    storesState.data
                        .mapNotNull { it.city?.trim()?.takeIf { c -> c.isNotEmpty() } }
                        .distinct()
                        .sorted()
                }
                val filteredStores = remember(storesState.data, query, selectedCity) {
                    val q = query.trim().lowercase()
                    storesState.data.filter { store ->
                        val cityMatch = selectedCity == null ||
                            store.city?.trim().equals(selectedCity, ignoreCase = true)
                        val queryMatch = q.isEmpty() ||
                            store.shopName.lowercase().contains(q) ||
                            (store.sellerName?.lowercase()?.contains(q) == true) ||
                            (store.city?.lowercase()?.contains(q) == true) ||
                            (store.description?.lowercase()?.contains(q) == true)
                        cityMatch && queryMatch
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text("ابحث باسم المتجر أو البائع أو المدينة...") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = SolarForestGreen) },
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
                                .testTag("stores_search_input"),
                        )

                        if (availableCities.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedCity == null,
                                        onClick = { selectedCity = null },
                                        label = { Text("الكل") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = Color.White,
                                            selectedContainerColor = SolarForestGreen,
                                            selectedLabelColor = Color.White,
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selectedCity == null,
                                            borderColor = SolarBorderSoft,
                                        ),
                                    )
                                }
                                items(availableCities) { city ->
                                    val selected = selectedCity.equals(city, ignoreCase = true)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedCity = city },
                                        label = { Text(city) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = Color.White,
                                            selectedContainerColor = SolarForestGreen,
                                            selectedLabelColor = Color.White,
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = SolarBorderSoft,
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    if (filteredStores.isEmpty()) {
                        EmptyStateView(
                            title = if (query.isBlank() && selectedCity == null) "لا توجد متاجر متاحة حالياً" else "لا توجد متاجر مطابقة",
                            subtitle = if (query.isBlank() && selectedCity == null) {
                                "يتم عرض المتاجر النشطة والمعتمدة المستخرجة من منتجات الخادم."
                            } else {
                                "جرّب مسح البحث أو اختيار مدينة أخرى."
                            },
                            actionLabel = if (query.isBlank() && selectedCity == null) "إعادة التحميل" else "إظهار جميع المتاجر",
                            onAction = {
                                if (query.isBlank() && selectedCity == null) onRetry()
                                else {
                                    query = ""
                                    selectedCity = null
                                }
                            },
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (storesState.isFromCache) {
                                item {
                                    CachedDataBanner(
                                        message = storesState.cacheNotice
                                            ?: "تُعرض آخر بيانات متاجر محفوظة محلياً لأن الخادم غير متاح حالياً.",
                                        onRetry = onRetry,
                                    )
                                }
                            }
                            item {
                                ServerGapNoticeCard(
                                    title = "مصدر بيانات المتاجر (ملاحظة API)",
                                    message = "مسار GET /stores المستقل غير مفعّل بعد في خادم PHP؛ لذا تُبنى هذه القائمة حصرياً من سجلات المنتجات الفعلية في /products مع عزل تام لمنتجات كل بائع.",
                                )
                            }
                            items(filteredStores, key = { it.storeKey }) { store ->
                                StoreDirectoryCard(
                                    store = store,
                                    resolveAssetUrl = resolveAssetUrl,
                                    onClick = { onSelectStore(store) },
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
private fun StoreDirectoryCard(
    store: StoreSummary,
    resolveAssetUrl: (String?) -> String?,
    onClick: () -> Unit,
) {
    val coverUrl = resolveAssetUrl(store.coverPhotoUrl)
    val logoUrl = resolveAssetUrl(store.logoUrl)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("store_card_${store.storeKey}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SolarBorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column {
            if (!coverUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                ) {
                    AsyncImage(
                        model = coverUrl,
                        contentDescription = store.shopName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SolarSageGreen,
                        border = BorderStroke(1.dp, SolarForestGreen.copy(alpha = 0.25f)),
                        modifier = Modifier.size(56.dp),
                    ) {
                        if (!logoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = logoUrl,
                                contentDescription = store.shopName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.Storefront,
                                    contentDescription = store.shopName,
                                    tint = SolarForestGreen,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = store.shopName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!store.sellerName.isNullOrBlank() && store.sellerName != store.shopName) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = store.sellerName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (!store.city.isNullOrBlank() || !store.address.isNullOrBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = SolarEarthyGoldDark,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = listOfNotNull(store.city, store.address)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" - "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                if (!store.description.isNullOrBlank()) {
                    Text(
                        text = store.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = SolarEarthyGoldSoft,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = "${store.productCount} منتج متاح",
                            style = MaterialTheme.typography.labelMedium,
                            color = SolarEarthyGoldDark,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                    Button(
                        onClick = onClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SolarForestGreen,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("زيارة المتجر", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun StoreDetailScreen(
    store: StoreSummary,
    currencies: List<CurrencyConfig>,
    resolveAssetUrl: (String?) -> String?,
    onSelectProduct: (ProductItem) -> Unit,
    onBack: () -> Unit,
) {
    var searchInStore by remember { mutableStateOf("") }
    // Strictly isolate products belonging ONLY to this seller/store key
    val isolatedProducts = remember(store) {
        store.products.filter { it.storeKey == store.storeKey && it.isPubliclyAvailable }
    }
    val filteredProducts = remember(isolatedProducts, searchInStore) {
        val q = searchInStore.trim().lowercase()
        if (q.isEmpty()) isolatedProducts
        else isolatedProducts.filter { p ->
            p.displayName.lowercase().contains(q) ||
                (p.description?.lowercase()?.contains(q) == true) ||
                (p.categoryName?.lowercase()?.contains(q) == true)
        }
    }

    val coverUrl = resolveAssetUrl(store.coverPhotoUrl)
    val logoUrl = resolveAssetUrl(store.logoUrl)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(
            title = store.shopName,
            subtitle = "${isolatedProducts.size} منتج متاح",
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SolarBorderSoft),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(21f / 9f)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(SolarSageGreen, SolarEarthyGoldSoft)
                                    )
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (!coverUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = coverUrl,
                                    contentDescription = store.shopName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Filled.Storefront,
                                        contentDescription = store.shopName,
                                        tint = SolarForestGreen,
                                        modifier = Modifier.size(40.dp),
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = store.shopName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SolarForestGreenDark,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SolarSageGreen,
                                    border = BorderStroke(1.dp, SolarForestGreen.copy(alpha = 0.25f)),
                                    modifier = Modifier.size(56.dp),
                                ) {
                                    if (!logoUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = logoUrl,
                                            contentDescription = store.shopName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Filled.Storefront,
                                                contentDescription = store.shopName,
                                                tint = SolarForestGreen,
                                                modifier = Modifier.size(28.dp),
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = store.shopName,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (!store.sellerName.isNullOrBlank()) {
                                        Text(
                                            text = "البائع: ${store.sellerName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            if (!store.description.isNullOrBlank()) {
                                Text(
                                    text = store.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            val locationText = listOfNotNull(store.city, store.address)
                                .filter { it.isNotBlank() }
                                .joinToString(" - ")
                            if (locationText.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = SolarEarthyGoldDark,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = locationText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            Surface(
                                color = SolarSageGreen,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = "عدد المنتجات: ${isolatedProducts.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SolarForestGreenDark,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    OutlinedTextField(
                        value = searchInStore,
                        onValueChange = { searchInStore = it },
                        placeholder = { Text("ابحث داخل منتجات ${store.shopName}...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = SolarForestGreen) },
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
                            .testTag("store_detail_search_input"),
                    )
                }
            }

            item {
                Text(
                    text = "منتجات هذا المتجر فقط",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            if (filteredProducts.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "لا توجد منتجات مطابقة في هذا المتجر",
                        subtitle = if (searchInStore.isNotBlank()) "جرّب مسح كلمة البحث." else "لم يتم العثور على منتجات منشورة لهذا البائع.",
                        actionLabel = if (searchInStore.isNotBlank()) "عرض جميع منتجات المتجر" else null,
                        onAction = if (searchInStore.isNotBlank()) { { searchInStore = "" } } else null,
                    )
                }
            } else {
                val rows = filteredProducts.chunked(2)
                items(rows, key = { row -> "store_row_${row.first().id}" }) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ProductGridCard(
                            product = pair[0],
                            currencies = currencies,
                            resolveAssetUrl = resolveAssetUrl,
                            onClick = { onSelectProduct(pair[0]) },
                            modifier = Modifier.weight(1f),
                        )
                        if (pair.size > 1) {
                            ProductGridCard(
                                product = pair[1],
                                currencies = currencies,
                                resolveAssetUrl = resolveAssetUrl,
                                onClick = { onSelectProduct(pair[1]) },
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ServicesOverviewScreen(
    onRequireLogin: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SmartSolarTopBar(
            title = "الخدمات الشمسية",
            subtitle = "تعرّف على خدمات SMART SOLAR",
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SolarEarthyGoldSoft,
                    border = BorderStroke(1.dp, SolarEarthyGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = SolarEarthyGoldDark, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "لتقديم طلبات التصميم أو التركيب أو الصيانة وحفظها في حسابك، يرجى تسجيل الدخول أو إنشاء حساب جديد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
            item {
                GuestServiceCard(
                    icon = Icons.Filled.SolarPower,
                    accent = SolarEarthyGoldDark,
                    container = SolarEarthyGoldSoft,
                    title = "تصميم وحساب المنظومة الشمسية",
                    description = "أدخل أجهزتك الكهربائية وساعات التشغيل اليومية لحساب حجم المنظومة المقترح وعدد الألواح والبطاريات وحفظ التصميم.",
                    ctaLabel = "ابدأ تصميم منظومتك",
                    testTag = "guest_service_design_button",
                    onClick = onRequireLogin,
                )
            }
            item {
                GuestServiceCard(
                    icon = Icons.Filled.Engineering,
                    accent = SolarForestGreen,
                    container = SolarSageGreen,
                    title = "طلب تركيب منظومة شمسية",
                    description = "اطلب مهندساً معتمداً لتركيب منظومتك الجديدة في موقعك مع متابعة حالة الطلب وإصدار التقارير الفنية.",
                    ctaLabel = "طلب تركيب",
                    testTag = "guest_service_install_button",
                    onClick = onRequireLogin,
                )
            }
            item {
                GuestServiceCard(
                    icon = Icons.Filled.Build,
                    accent = SolarSageMuted,
                    container = SolarSageGreen,
                    title = "طلب صيانة وفحص فني",
                    description = "احصل على خدمات الصيانة الدورية أو إصلاح الأعطال للألواح والعاكسات والبطاريات عبر مهندسين مختصين.",
                    ctaLabel = "طلب صيانة",
                    testTag = "guest_service_maintenance_button",
                    onClick = onRequireLogin,
                )
            }
            item {
                Spacer(modifier = Modifier.height(6.dp))
                SolarPrimaryButton(
                    text = "تسجيل الدخول للاستفادة من الخدمات",
                    testTag = "guest_services_login_button",
                    onClick = onRequireLogin,
                )
            }
        }
    }
}

@Composable
private fun GuestServiceCard(
    icon: ImageVector,
    accent: Color,
    container: Color,
    title: String,
    description: String,
    ctaLabel: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SolarBorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = container,
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SolarForestGreen,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(testTag),
            ) {
                Text(ctaLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}
