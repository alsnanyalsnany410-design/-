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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.api.CategoryItem
import com.example.data.api.CurrencyConfig
import com.example.data.api.ProductItem
import com.example.data.api.StoreSummary
import com.example.data.api.UserProfile
import com.example.ui.components.CachedDataBanner
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.HeroSolarBanner
import com.example.ui.components.LoadingView
import com.example.ui.components.SmartSolarLogo
import com.example.ui.components.YemeniGeomDivider
import com.example.ui.state.SolarFormatters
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
fun CustomerHomeScreen(
    user: UserProfile?,
    isGuest: Boolean,
    categoriesState: UiState<List<CategoryItem>>,
    productsState: UiState<List<ProductItem>>,
    storesState: UiState<List<StoreSummary>>,
    currencies: List<CurrencyConfig>,
    cartCount: Int,
    resolveAssetUrl: (String?) -> String?,
    onSearch: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenSolarDesign: () -> Unit,
    onOpenProducts: (Long?) -> Unit,
    onOpenStores: () -> Unit,
    onOpenStore: (StoreSummary) -> Unit,
    onOpenStoreForProduct: (ProductItem) -> Unit,
    onOpenInstallation: () -> Unit,
    onOpenMaintenance: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenAddresses: () -> Unit,
    onSelectProduct: (ProductItem) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onOpenServerSettings: () -> Unit,
    onRetry: () -> Unit,
) {
    var searchInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header: Logo, Greeting, Avatar/Guest Badge, Notifications & Cart
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        if (isGuest) {
                            SmartSolarLogo(sizeDp = 46, showText = false)
                        } else {
                            val photoUrl = resolveAssetUrl(user?.displayPhoto)
                            Surface(
                                modifier = Modifier.size(48.dp),
                                shape = CircleShape,
                                color = SolarSageGreen,
                                border = BorderStroke(1.dp, SolarEarthyGold.copy(alpha = 0.55f)),
                            ) {
                                if (!photoUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = photoUrl,
                                        contentDescription = user?.displayName ?: "صورة العميل",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Filled.WbSunny,
                                            contentDescription = null,
                                            tint = SolarEarthyGoldDark,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isGuest) {
                                    "SMART SOLAR"
                                } else {
                                    "مرحباً، ${user?.displayName?.ifBlank { "عميلنا العزيز" } ?: "عميلنا العزيز"}"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (isGuest) {
                                    "وضع الزائر — تصفح المنتجات والمتاجر المعتمدة"
                                } else {
                                    "منصة الطاقة الشمسية الذكية"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenCart,
                            modifier = Modifier.testTag("home_cart_button"),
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
                                Icon(
                                    Icons.Filled.ShoppingCart,
                                    contentDescription = stringResource(R.string.cd_cart),
                                    tint = SolarForestGreen,
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_button"),
                        ) {
                            Icon(
                                Icons.Filled.Notifications,
                                contentDescription = stringResource(R.string.cd_notifications),
                                tint = SolarForestGreen,
                            )
                        }
                    }
                }

                // Clear Guest Login / Register strip
                if (isGuest) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, SolarBorderSoft),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Button(
                                onClick = onLoginClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SolarForestGreen,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("guest_home_login_button"),
                            ) {
                                Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تسجيل الدخول", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onRegisterClick,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.2.dp, SolarForestGreen),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("guest_home_register_button"),
                            ) {
                                Icon(
                                    Icons.Filled.PersonAdd,
                                    contentDescription = null,
                                    tint = SolarForestGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إنشاء حساب", color = SolarForestGreen, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Prominent Search Bar
        item {
            OutlinedTextField(
                value = searchInput,
                onValueChange = { searchInput = it },
                placeholder = {
                    Text(
                        "ابحث عن ألواح، بطاريات، عواكس، أو منتجات أخرى...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = stringResource(R.string.cd_search),
                        tint = SolarForestGreen,
                    )
                },
                trailingIcon = {
                    if (searchInput.isNotBlank()) {
                        TextButton(onClick = { onSearch(searchInput) }) {
                            Text("بحث", color = SolarForestGreen, fontWeight = FontWeight.Bold)
                        }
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
                    .testTag("home_search_input"),
            )
        }

        // Stale cache banner when offline showing previously fetched real data
        if (productsState is UiState.Success && productsState.isFromCache) {
            item {
                CachedDataBanner(
                    message = productsState.cacheNotice
                        ?: "تعذر الاتصال بالخادم حالياً — تُعرض آخر بيانات حقيقية محفوظة محلياً.",
                    onRetry = onRetry,
                )
            }
        }

        // Large Hero Banner
        item {
            HeroSolarBanner(
                title = "صمّم منظومتك الشمسية بنفسك",
                subtitle = "احسب احتياجك من الطاقة واكتشف المنظومة المناسبة لمنزلك",
                ctaLabel = "ابدأ تصميم منظومتك",
                onClick = onOpenSolarDesign,
            )
        }

        // 4 Main Services Cards (2 x 2 commercial grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "الخدمات الرئيسية",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MainServiceCard(
                        icon = Icons.Filled.Inventory2,
                        title = "المنتجات",
                        subtitle = "ألواح وبطاريات وعواكس",
                        accent = SolarForestGreen,
                        container = SolarSageGreen,
                        testTag = "home_service_products",
                        onClick = { onOpenProducts(null) },
                        modifier = Modifier.weight(1f),
                    )
                    MainServiceCard(
                        icon = Icons.Filled.SolarPower,
                        title = "تصميم وحساب المنظومة",
                        subtitle = "احسب استهلاكك وأجهزتك",
                        accent = SolarEarthyGoldDark,
                        container = SolarEarthyGoldSoft,
                        testTag = "home_service_design",
                        onClick = onOpenSolarDesign,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MainServiceCard(
                        icon = Icons.Filled.Engineering,
                        title = "طلب التركيب",
                        subtitle = "مهندس معتمد في موقعك",
                        accent = SolarForestGreenDark,
                        container = SolarSageGreen,
                        testTag = "home_service_install",
                        onClick = onOpenInstallation,
                        modifier = Modifier.weight(1f),
                    )
                    MainServiceCard(
                        icon = Icons.Filled.Build,
                        title = "طلب الصيانة",
                        subtitle = "فحص وإصلاح الأعطال",
                        accent = SolarEarthyGoldDark,
                        container = SolarEarthyGoldSoft,
                        testTag = "home_service_maintenance",
                        onClick = onOpenMaintenance,
                        modifier = Modifier.weight(1f),
                    )
                }
                // Secondary quick links row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickPillLink(
                        icon = Icons.Filled.Storefront,
                        label = "المتاجر",
                        onClick = onOpenStores,
                        modifier = Modifier.weight(1f),
                    )
                    QuickPillLink(
                        icon = Icons.Filled.ReceiptLong,
                        label = "طلباتي",
                        onClick = onOpenOrders,
                        modifier = Modifier.weight(1f),
                    )
                    QuickPillLink(
                        icon = Icons.Filled.LocationOn,
                        label = "عناويني",
                        onClick = onOpenAddresses,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        item { YemeniGeomDivider() }

        // Categories (real DB categories only)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "التصنيفات",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(onClick = { onOpenProducts(null) }) {
                    Text("عرض الكل", color = SolarForestGreen, fontWeight = FontWeight.Bold)
                }
            }
            when (categoriesState) {
                is UiState.Loading -> LoadingView("جاري تحميل التصنيفات...")
                is UiState.Error -> {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SolarBorderSoft),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                categoriesState.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = onRetry) {
                                Icon(Icons.Filled.Refresh, contentDescription = "إعادة المحاولة", tint = SolarForestGreen)
                            }
                        }
                    }
                }
                is UiState.Success -> {
                    if (categoriesState.data.isEmpty()) {
                        Text(
                            "لا توجد تصنيفات متاحة حالياً.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categoriesState.data, key = { it.id }) { category ->
                                FilterChip(
                                    selected = false,
                                    onClick = { onOpenProducts(category.id) },
                                    label = { Text(category.displayName, fontWeight = FontWeight.Medium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color.White,
                                        labelColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = false,
                                        borderColor = SolarBorderSoft,
                                    ),
                                )
                            }
                        }
                    }
                }
                UiState.Idle -> Unit
            }
        }

        // Featured Products (derived strictly from loaded real products)
        if (productsState is UiState.Success && productsState.data.isNotEmpty()) {
            val featured = productsState.data
                .sortedByDescending { it.displayRating ?: 0.0 }
                .take(6)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = SolarEarthyGoldDark,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "منتجات مميزة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    TextButton(onClick = { onOpenProducts(null) }) {
                        Text("عرض الكل", color = SolarForestGreen, fontWeight = FontWeight.Bold)
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(featured, key = { "feat_${it.id}" }) { product ->
                        ProductGridCard(
                            product = product,
                            currencies = currencies,
                            resolveAssetUrl = resolveAssetUrl,
                            onClick = { onSelectProduct(product) },
                            onStoreClick = { onOpenStoreForProduct(product) },
                            modifier = Modifier.width(196.dp),
                        )
                    }
                }
            }
        }

        // Featured Stores (real seller stores from API)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Storefront,
                        contentDescription = null,
                        tint = SolarEarthyGoldDark,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "المتاجر المميزة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                TextButton(onClick = onOpenStores) {
                    Text("عرض الكل", color = SolarForestGreen, fontWeight = FontWeight.Bold)
                }
            }
            when (storesState) {
                is UiState.Loading -> LoadingView("جاري جلب المتاجر المعتمدة...")
                is UiState.Success -> {
                    if (storesState.data.isEmpty()) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SolarBorderSoft),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                "لا توجد متاجر متاحة حالياً من الخادم.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(storesState.data.take(6), key = { it.storeKey }) { store ->
                                StorePreviewCard(
                                    store = store,
                                    resolveAssetUrl = resolveAssetUrl,
                                    onClick = { onOpenStore(store) },
                                )
                            }
                        }
                    }
                }
                is UiState.Error -> {
                    Text(
                        storesState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                UiState.Idle -> Unit
            }
        }

        // Latest Products (2-column grid cards)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "أحدث المنتجات",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(onClick = { onOpenProducts(null) }) {
                    Text("تصفح المنتجات", color = SolarForestGreen, fontWeight = FontWeight.Bold)
                }
            }
        }

        when (productsState) {
            is UiState.Loading, UiState.Idle -> item { LoadingView("جاري تحميل المنتجات من الخادم...") }
            is UiState.Error -> item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ErrorStateView(
                        message = if (productsState.isUnauthorized && isGuest) {
                            "يتطلب الخادم حالياً تسجيل الدخول لعرض المنتجات (HTTP 401). سجّل الدخول أو أتح مسار GET /products للزوار في خادم PHP."
                        } else {
                            productsState.message
                        },
                        onRetry = onRetry,
                        secondaryActionLabel = if (productsState.isUnauthorized && isGuest) "تسجيل الدخول" else "إعداد الخادم",
                        onSecondaryAction = if (productsState.isUnauthorized && isGuest) onLoginClick else onOpenServerSettings,
                    )
                }
            }
            is UiState.Success -> {
                if (productsState.data.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "لا توجد منتجات حالياً",
                            subtitle = "تأكد من الاتصال بالخادم أو أعد المحاولة لاحقاً.",
                            actionLabel = "إعادة التحميل",
                            onAction = onRetry,
                        )
                    }
                } else {
                    val latestRows = productsState.data.take(8).chunked(2)
                    items(latestRows) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ProductGridCard(
                                product = pair[0],
                                currencies = currencies,
                                resolveAssetUrl = resolveAssetUrl,
                                onClick = { onSelectProduct(pair[0]) },
                                onStoreClick = { onOpenStoreForProduct(pair[0]) },
                                modifier = Modifier.weight(1f),
                            )
                            if (pair.size > 1) {
                                ProductGridCard(
                                    product = pair[1],
                                    currencies = currencies,
                                    resolveAssetUrl = resolveAssetUrl,
                                    onClick = { onSelectProduct(pair[1]) },
                                    onStoreClick = { onOpenStoreForProduct(pair[1]) },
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

        // Brief SMART SOLAR Brand Promise Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SolarSageGreen),
                border = BorderStroke(1.dp, SolarForestGreen.copy(alpha = 0.2f)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Verified,
                                contentDescription = null,
                                tint = SolarForestGreen,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "عن SMART SOLAR",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SolarForestGreenDark,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "متجر ومنصة خدمات طاقة شمسية تجمع المتاجر المعتمدة والمهندسين المؤهلين لتصميم وتركيب وصيانة منظومتك بكل موثوقية.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MainServiceCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    container: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SolarBorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = container,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QuickPillLink(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SolarBorderSoft),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = SolarForestGreen,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StorePreviewCard(
    store: StoreSummary,
    resolveAssetUrl: (String?) -> String?,
    onClick: () -> Unit,
) {
    val logoUrl = resolveAssetUrl(store.logoUrl ?: store.coverPhotoUrl)
    Card(
        modifier = Modifier
            .width(196.dp)
            .clickable(onClick = onClick)
            .testTag("home_store_card_${store.storeKey}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SolarBorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SolarSageGreen,
                    modifier = Modifier.size(44.dp),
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
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = store.shopName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${store.productCount} منتج",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (!store.city.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = SolarEarthyGoldDark,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = store.city,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = SolarSageGreen,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "زيارة المتجر",
                    style = MaterialTheme.typography.labelMedium,
                    color = SolarForestGreenDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 10.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/**
 * Commercial 2-column e-commerce product card used in Home and Products screens.
 */
@Composable
fun ProductGridCard(
    product: ProductItem,
    currencies: List<CurrencyConfig>,
    resolveAssetUrl: (String?) -> String?,
    onClick: () -> Unit,
    onStoreClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val imgUrl = resolveAssetUrl(product.primaryImage)
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SolarBorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
    ) {
        Column {
            // Product Image (4:3) + Stock Badge overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(SolarSageGreen),
            ) {
                if (!imgUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = imgUrl,
                        contentDescription = product.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.SolarPower,
                            contentDescription = product.displayName,
                            tint = SolarForestGreen.copy(alpha = 0.65f),
                            modifier = Modifier.size(40.dp),
                        )
                    }
                }
                Surface(
                    color = if (product.stockQty > 0) Color.White.copy(alpha = 0.92f) else MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                ) {
                    Text(
                        text = if (product.stockQty > 0) "متوفر" else "نفد",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (product.stockQty > 0) SolarForestGreenDark else MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
                if (product.displayRating != null && product.displayRating!! > 0.0) {
                    Surface(
                        color = SolarEarthyGoldSoft.copy(alpha = 0.96f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Icon(Icons.Filled.Star, null, tint = SolarEarthyGoldDark, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = String.format("%.1f", product.displayRating),
                                style = MaterialTheme.typography.labelSmall,
                                color = SolarEarthyGoldDark,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = product.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!product.description.isNullOrBlank()) {
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = if (onStoreClick != null) Modifier.clickable(onClick = onStoreClick) else Modifier,
                ) {
                    Icon(
                        Icons.Filled.Storefront,
                        contentDescription = null,
                        tint = SolarEarthyGoldDark,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = product.displayStore,
                        style = MaterialTheme.typography.labelSmall,
                        color = SolarSageMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = SolarFormatters.formatAmount(product.price, product.currencyCode, currencies),
                    style = MaterialTheme.typography.titleMedium,
                    color = SolarForestGreen,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    color = SolarSageGreen,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                ) {
                    Text(
                        text = "عرض التفاصيل",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolarForestGreenDark,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 7.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ProductRowCard(
    product: ProductItem,
    currencies: List<CurrencyConfig>,
    resolveAssetUrl: (String?) -> String?,
    onClick: () -> Unit,
    onStoreClick: (() -> Unit)? = null,
) {
    val imgUrl = resolveAssetUrl(product.primaryImage)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SolarBorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier
                    .size(84.dp)
                    .aspectRatio(1f),
                shape = RoundedCornerShape(14.dp),
                color = SolarSageGreen,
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
                            tint = SolarForestGreen.copy(alpha = 0.7f),
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = if (onStoreClick != null) Modifier.clickable(onClick = onStoreClick) else Modifier,
                ) {
                    Icon(
                        Icons.Filled.Storefront,
                        contentDescription = null,
                        tint = SolarEarthyGoldDark,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = product.displayStore,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (onStoreClick != null) SolarForestGreenDark else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (onStoreClick != null) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = SolarFormatters.formatAmount(product.price, product.currencyCode, currencies),
                        style = MaterialTheme.typography.titleMedium,
                        color = SolarForestGreen,
                        fontWeight = FontWeight.Bold,
                    )
                    Surface(
                        color = if (product.stockQty > 0) SolarSageGreen else MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = if (product.stockQty > 0) "متاح (${product.stockQty})" else "نفد المخزون",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (product.stockQty > 0) SolarForestGreenDark else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }
    }
}
