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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.api.CategoryItem
import com.example.data.api.CurrencyConfig
import com.example.data.api.ProductItem
import com.example.data.api.StoreSummary
import com.example.data.api.UserProfile
import com.example.ui.components.ActionTile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.HeroSolarBanner
import com.example.ui.components.LoadingView
import com.example.ui.components.SmartSolarLogo
import com.example.ui.state.SolarFormatters
import com.example.ui.state.UiState
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldContainer
import com.example.ui.theme.SolarEmeraldDark
import com.example.ui.theme.SolarEmeraldSecondary
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldContainer
import com.example.ui.theme.SolarGoldDark
import com.example.ui.theme.SolarOutlineLight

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
        // Header with Logo + Welcome + Actions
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
                                color = SolarEmeraldContainer,
                                border = BorderStroke(1.dp, SolarEmeraldSecondary.copy(alpha = 0.4f)),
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
                                            tint = SolarGoldDark,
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
                                    "أهلاً بك في SMART SOLAR"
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
                                    "وضع الزائر — تصفح المنتجات والمتاجر الحقيقية"
                                } else {
                                    "استثمر في طاقة شمسية ذكية ومستدامة"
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
                                        Badge(containerColor = SolarGold, contentColor = MaterialTheme.colorScheme.onSurface) {
                                            Text(cartCount.toString(), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                },
                            ) {
                                Icon(
                                    Icons.Filled.ShoppingCart,
                                    contentDescription = stringResource(R.string.cd_cart),
                                    tint = SolarEmerald,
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
                                tint = SolarEmerald,
                            )
                        }
                    }
                }

                // Clear Guest Auth Prompt Bar (Login + Register)
                if (isGuest) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, SolarOutlineLight),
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
                                    containerColor = SolarEmerald,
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
                                border = BorderStroke(1.2.dp, SolarEmerald),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("guest_home_register_button"),
                            ) {
                                Icon(
                                    Icons.Filled.PersonAdd,
                                    contentDescription = null,
                                    tint = SolarEmerald,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إنشاء حساب", color = SolarEmerald, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchInput,
                onValueChange = { searchInput = it },
                placeholder = { Text("ابحث عن ألواح، عاكسات، بطاريات...") },
                leadingIcon = {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = stringResource(R.string.cd_search),
                        tint = SolarEmerald,
                    )
                },
                trailingIcon = {
                    if (searchInput.isNotBlank()) {
                        TextButton(onClick = { onSearch(searchInput) }) {
                            Text("بحث", color = SolarEmerald, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = SolarEmerald,
                    unfocusedBorderColor = SolarOutlineLight,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input"),
            )
        }

        // Hero Banner
        item {
            HeroSolarBanner(
                title = "صمّم منظومتك الشمسية بذكاء",
                subtitle = "تصفح المنتجات والمتاجر المعتمدة أو سجّل الدخول لحساب احتياجك الشمسي وطلب التركيب والصيانة.",
                onClick = onOpenSolarDesign,
            )
        }

        // Quick Actions Grid (2 rows x 3 cols)
        item {
            Text(
                text = "الخدمات السريعة",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionTile(
                    icon = Icons.Filled.SolarPower,
                    label = "التصميم الشمسي",
                    accent = SolarGoldDark,
                    onClick = onOpenSolarDesign,
                    modifier = Modifier.weight(1f),
                )
                ActionTile(
                    icon = Icons.Filled.Storefront,
                    label = "المتاجر والبائعون",
                    accent = SolarEmerald,
                    onClick = onOpenStores,
                    modifier = Modifier.weight(1f),
                )
                ActionTile(
                    icon = Icons.Filled.Engineering,
                    label = "طلب تركيب",
                    accent = SolarEmeraldSecondary,
                    onClick = onOpenInstallation,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionTile(
                    icon = Icons.Filled.Build,
                    label = "طلب صيانة",
                    accent = SolarGoldDark,
                    onClick = onOpenMaintenance,
                    modifier = Modifier.weight(1f),
                )
                ActionTile(
                    icon = Icons.Filled.ReceiptLong,
                    label = "طلباتي",
                    accent = SolarEmerald,
                    onClick = onOpenOrders,
                    modifier = Modifier.weight(1f),
                )
                ActionTile(
                    icon = Icons.Filled.LocationOn,
                    label = "عناويني",
                    accent = SolarEmeraldSecondary,
                    onClick = onOpenAddresses,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Categories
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
                    Text("عرض الكل", color = SolarEmerald, fontWeight = FontWeight.SemiBold)
                }
            }
            when (categoriesState) {
                is UiState.Loading -> LoadingView("جاري تحميل التصنيفات...")
                is UiState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SolarOutlineLight),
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
                                Icon(Icons.Filled.Refresh, contentDescription = "إعادة المحاولة", tint = SolarEmerald)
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
                                    label = { Text(category.displayName) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        labelColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = false,
                                        borderColor = SolarOutlineLight,
                                    ),
                                )
                            }
                        }
                    }
                }
                UiState.Idle -> Unit
            }
        }

        // Real Stores & Sellers Preview Section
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
                        tint = SolarGoldDark,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "المتاجر والبائعون",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                TextButton(onClick = onOpenStores) {
                    Text("عرض الكل", color = SolarEmerald, fontWeight = FontWeight.SemiBold)
                }
            }
            when (storesState) {
                is UiState.Loading -> LoadingView("جاري جلب المتاجر المعتمدة...")
                is UiState.Success -> {
                    if (storesState.data.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SolarOutlineLight),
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

        // Latest Real Products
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
                    Text("تصفح المنتجات", color = SolarEmerald, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        when (productsState) {
            is UiState.Loading, UiState.Idle -> item { LoadingView("جاري تحميل المنتجات من الخادم...") }
            is UiState.Error -> item {
                ErrorStateView(
                    message = if (productsState.isUnauthorized && isGuest) {
                        "يتطلب الخادم حالياً تسجيل الدخول لعرض المنتجات (401). سجّل الدخول أو أتح مسار GET /products للزوار في خادم PHP."
                    } else {
                        productsState.message
                    },
                    onRetry = onRetry,
                    secondaryActionLabel = if (productsState.isUnauthorized && isGuest) "تسجيل الدخول" else null,
                    onSecondaryAction = if (productsState.isUnauthorized && isGuest) onLoginClick else null,
                )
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
                    val latest = productsState.data.take(6)
                    items(latest, key = { it.id }) { product ->
                        ProductRowCard(
                            product = product,
                            currencies = currencies,
                            resolveAssetUrl = resolveAssetUrl,
                            onClick = { onSelectProduct(product) },
                            onStoreClick = { onOpenStoreForProduct(product) },
                        )
                    }

                    // Show Top Rated ONLY if the server actually returns rating data
                    val topRated = productsState.data
                        .filter { (it.displayRating ?: 0.0) > 0.0 }
                        .sortedByDescending { it.displayRating ?: 0.0 }
                        .take(4)
                    if (topRated.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "الأعلى تقييماً",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        items(topRated, key = { "top_${it.id}" }) { product ->
                            ProductRowCard(
                                product = product,
                                currencies = currencies,
                                resolveAssetUrl = resolveAssetUrl,
                                onClick = { onSelectProduct(product) },
                                onStoreClick = { onOpenStoreForProduct(product) },
                            )
                        }
                    }
                }
            }
        }

        // Brief SMART SOLAR Intro Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SolarEmeraldContainer),
                border = BorderStroke(1.dp, SolarEmeraldSecondary.copy(alpha = 0.35f)),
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
                                tint = SolarEmerald,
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
                            color = SolarEmeraldDark,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "منصة متكاملة تجمع المتاجر المعتمدة والمهندسين المؤهلين لتوفير منظومات طاقة شمسية موثوقة وخدمات التركيب والصيانة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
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
            .width(190.dp)
            .clickable(onClick = onClick)
            .testTag("home_store_card_${store.storeKey}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SolarOutlineLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SolarEmeraldContainer,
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
                                tint = SolarEmerald,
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
                        tint = SolarGoldDark,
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
                color = SolarEmeraldContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "زيارة المتجر",
                    style = MaterialTheme.typography.labelMedium,
                    color = SolarEmeraldDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 10.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SolarOutlineLight),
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
                color = SolarEmeraldContainer,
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
                            tint = SolarEmerald.copy(alpha = 0.7f),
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
                    modifier = if (onStoreClick != null) {
                        Modifier.clickable(onClick = onStoreClick)
                    } else {
                        Modifier
                    },
                ) {
                    Icon(
                        Icons.Filled.Storefront,
                        contentDescription = null,
                        tint = SolarGoldDark,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = product.displayStore,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (onStoreClick != null) SolarEmeraldDark else MaterialTheme.colorScheme.onSurfaceVariant,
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
                        color = SolarEmerald,
                        fontWeight = FontWeight.Bold,
                    )
                    if (product.displayRating != null && product.displayRating!! > 0.0) {
                        Surface(
                            color = SolarGoldContainer,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Icon(Icons.Filled.Star, null, tint = SolarGoldDark, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = String.format("%.1f", product.displayRating),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolarGoldDark,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    } else {
                        Surface(
                            color = if (product.stockQty > 0) SolarEmeraldContainer else MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = if (product.stockQty > 0) "متاح (${product.stockQty})" else "نفد المخزون",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (product.stockQty > 0) SolarEmeraldDark else MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
