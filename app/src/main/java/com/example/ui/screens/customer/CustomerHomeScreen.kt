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
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.api.CategoryItem
import com.example.data.api.CurrencyConfig
import com.example.data.api.ProductItem
import com.example.data.api.UserProfile
import com.example.ui.components.ActionTile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.HeroSolarBanner
import com.example.ui.components.LoadingView
import com.example.ui.state.SolarFormatters
import com.example.ui.state.UiState
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarNavy

@Composable
fun CustomerHomeScreen(
    user: UserProfile?,
    categoriesState: UiState<List<CategoryItem>>,
    productsState: UiState<List<ProductItem>>,
    currencies: List<CurrencyConfig>,
    cartCount: Int,
    resolveAssetUrl: (String?) -> String?,
    onSearch: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenSolarDesign: () -> Unit,
    onOpenProducts: (Long?) -> Unit,
    onOpenStores: () -> Unit,
    onOpenInstallation: () -> Unit,
    onOpenMaintenance: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenAddresses: () -> Unit,
    onSelectProduct: (ProductItem) -> Unit,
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
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    val photoUrl = resolveAssetUrl(user?.displayPhoto)
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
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
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "مرحباً، ${user?.displayName?.ifBlank { "عميلنا العزيز" } ?: "عميلنا العزيز"}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "استثمر في طاقة شمسية ذكية ومستدامة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row {
                    IconButton(
                        onClick = onOpenCart,
                        modifier = Modifier.testTag("home_cart_button"),
                    ) {
                        BadgedBox(
                            badge = {
                                if (cartCount > 0) {
                                    Badge { Text(cartCount.toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = stringResource(R.string.cd_cart))
                        }
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button"),
                    ) {
                        Icon(Icons.Filled.Notifications, contentDescription = stringResource(R.string.cd_notifications))
                    }
                }
            }
        }

        // Search
        item {
            OutlinedTextField(
                value = searchInput,
                onValueChange = { searchInput = it },
                placeholder = { Text("ابحث عن ألواح، عاكسات، بطاريات...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.cd_search)) },
                trailingIcon = {
                    if (searchInput.isNotBlank()) {
                        TextButton(onClick = { onSearch(searchInput) }) { Text("بحث") }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input"),
            )
        }

        // Hero Banner
        item {
            HeroSolarBanner(
                title = "صمّم منظومتك الشمسية الآن",
                subtitle = "احسب احتياجك اليومي وعدد الألواح والبطاريات مباشرة عبر خادم SMART SOLAR",
                onClick = onOpenSolarDesign,
            )
        }

        // Quick Actions Grid (2 rows x 3 cols)
        item {
            Text(
                text = "الخدمات السريعة",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionTile(
                    icon = Icons.Filled.SolarPower,
                    label = "التصميم الشمسي",
                    accent = SolarGold,
                    onClick = onOpenSolarDesign,
                    modifier = Modifier.weight(1f),
                )
                ActionTile(
                    icon = Icons.Filled.Storefront,
                    label = "المتاجر",
                    accent = SolarNavy,
                    onClick = onOpenStores,
                    modifier = Modifier.weight(1f),
                )
                ActionTile(
                    icon = Icons.Filled.Engineering,
                    label = "طلب تركيب",
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = onOpenInstallation,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionTile(
                    icon = Icons.Filled.Build,
                    label = "طلب صيانة",
                    accent = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenMaintenance,
                    modifier = Modifier.weight(1f),
                )
                ActionTile(
                    icon = Icons.Filled.ReceiptLong,
                    label = "طلباتي",
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = onOpenOrders,
                    modifier = Modifier.weight(1f),
                )
                ActionTile(
                    icon = Icons.Filled.LocationOn,
                    label = "عناويني",
                    accent = SolarNavy,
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
                Text("التصنيفات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = { onOpenProducts(null) }) { Text("عرض الكل") }
            }
            when (categoriesState) {
                is UiState.Loading -> LoadingView("جاري تحميل التصنيفات...")
                is UiState.Error -> Text(categoriesState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                is UiState.Success -> {
                    if (categoriesState.data.isEmpty()) {
                        Text("لا توجد تصنيفات متاحة حالياً.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categoriesState.data, key = { it.id }) { category ->
                                FilterChip(
                                    selected = false,
                                    onClick = { onOpenProducts(category.id) },
                                    label = { Text(category.displayName) },
                                )
                            }
                        }
                    }
                }
                UiState.Idle -> Unit
            }
        }

        // Latest Products
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("أحدث المنتجات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = { onOpenProducts(null) }) { Text("تصفح المنتجات") }
            }
        }

        when (productsState) {
            is UiState.Loading, UiState.Idle -> item { LoadingView("جاري تحميل المنتجات من الخادم...") }
            is UiState.Error -> item { ErrorStateView(productsState.message, onRetry = onRetry) }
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
                        )
                    }

                    // Show Top Rated ONLY if the server actually returns rating data
                    val topRated = productsState.data.filter { (it.displayRating ?: 0.0) > 0.0 }
                        .sortedByDescending { it.displayRating ?: 0.0 }
                        .take(4)
                    if (topRated.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("الأعلى تقييماً", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        items(topRated, key = { "top_${it.id}" }) { product ->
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
fun ProductRowCard(
    product: ProductItem,
    currencies: List<CurrencyConfig>,
    resolveAssetUrl: (String?) -> String?,
    onClick: () -> Unit,
) {
    val imgUrl = resolveAssetUrl(product.primaryImage)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier
                    .size(82.dp)
                    .aspectRatio(1f),
                shape = RoundedCornerShape(12.dp),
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
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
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
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = product.displayStore,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = SolarFormatters.formatAmount(product.price, product.currencyCode, currencies),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    if (product.displayRating != null && product.displayRating!! > 0.0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, null, tint = SolarGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = String.format("%.1f", product.displayRating),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    } else {
                        Text(
                            text = if (product.stockQty > 0) "متاح (${product.stockQty})" else "نفد المخزون",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (product.stockQty > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}
