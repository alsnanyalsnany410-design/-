package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.api.CurrencyConfig
import com.example.data.api.EngineerTaskItem
import com.example.data.api.ProductItem
import com.example.data.api.StoreSummary
import com.example.ui.components.LoginRequiredDialog
import com.example.ui.screens.CustomerRegisterScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PartnerPendingScreen
import com.example.ui.screens.PartnerRegisterScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ServerSettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.customer.AddAddressScreen
import com.example.ui.screens.customer.AddressesScreen
import com.example.ui.screens.customer.CartScreen
import com.example.ui.screens.customer.CustomerHomeScreen
import com.example.ui.screens.customer.CustomerOrdersScreen
import com.example.ui.screens.customer.ProductDetailScreen
import com.example.ui.screens.customer.ProductsScreen
import com.example.ui.screens.customer.ServiceOrderScreen
import com.example.ui.screens.customer.ServicesOverviewScreen
import com.example.ui.screens.customer.SolarDesignScreen
import com.example.ui.screens.customer.StoreDetailScreen
import com.example.ui.screens.customer.StoresScreen
import com.example.ui.screens.engineer.EngineerDashboardScreen
import com.example.ui.screens.engineer.EngineerTaskDetailScreen
import com.example.ui.screens.engineer.EngineerTasksScreen
import com.example.ui.screens.seller.BalancesScreen
import com.example.ui.screens.seller.SellerAddProductScreen
import com.example.ui.screens.seller.SellerDashboardScreen
import com.example.ui.screens.seller.SellerOrdersScreen
import com.example.ui.screens.seller.SellerProductsScreen
import com.example.ui.screens.seller.SellerStoreProfileScreen
import com.example.ui.state.AppStartDestination
import com.example.ui.state.CustomerViewModel
import com.example.ui.state.EngineerViewModel
import com.example.ui.state.MainViewModel
import com.example.ui.state.SellerViewModel
import com.example.ui.state.UiState
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldContainer

object Routes {
    const val LOGIN = "login"
    const val CUSTOMER_REGISTER = "customer_register"
    const val PARTNER_REGISTER = "partner_register"
    const val SERVER_SETTINGS = "server_settings"
    const val NOTIFICATIONS = "notifications"
    const val SUPPORT = "support"

    // Guest & Customer shared browse routes
    const val CUST_HOME = "cust_home"
    const val CUST_PRODUCTS = "cust_products"
    const val CUST_STORES = "cust_stores"
    const val CUST_STORE_DETAIL = "cust_store_detail"
    const val CUST_PRODUCT_DETAIL = "cust_product_detail"
    const val GUEST_SERVICES = "guest_services"

    // Authenticated Customer routes
    const val CUST_DESIGN = "cust_design"
    const val CUST_ORDERS = "cust_orders"
    const val CUST_PROFILE = "cust_profile"
    const val CUST_CART = "cust_cart"
    const val CUST_ADDRESSES = "cust_addresses"
    const val CUST_ADD_ADDRESS = "cust_add_address"
    const val CUST_INSTALL = "cust_install"
    const val CUST_MAINTENANCE = "cust_maintenance"

    // Seller
    const val SELLER_HOME = "seller_home"
    const val SELLER_PRODUCTS = "seller_products"
    const val SELLER_ORDERS = "seller_orders"
    const val SELLER_BALANCES = "seller_balances"
    const val SELLER_PROFILE = "seller_profile"
    const val SELLER_ADD_PRODUCT = "seller_add_product"
    const val SELLER_STORE_PROFILE = "seller_store_profile"

    // Engineer
    const val ENG_HOME = "eng_home"
    const val ENG_TASKS = "eng_tasks"
    const val ENG_BALANCES = "eng_balances"
    const val ENG_PROFILE = "eng_profile"
    const val ENG_TASK_DETAIL = "eng_task_detail"
}

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

@Composable
private fun SolarNavigationBar(
    tabs: List<NavTab>,
    currentRoute: String,
    onSelect: (String) -> Unit,
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 2.dp,
    ) {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = { onSelect(tab.route) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SolarEmerald,
                    selectedTextColor = SolarEmerald,
                    indicatorColor = SolarEmeraldContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

@Composable
fun SmartSolarRoot(
    mainVm: MainViewModel,
    customerVm: CustomerViewModel,
    sellerVm: SellerViewModel,
    engineerVm: EngineerViewModel,
) {
    val startDest by mainVm.startDestination.collectAsStateWithLifecycle()
    val appSettings by mainVm.appSettings.collectAsStateWithLifecycle()
    val serverConfig by mainVm.serverConfig.collectAsStateWithLifecycle()
    val connectionStatus by mainVm.connectionStatus.collectAsStateWithLifecycle()
    val diagnosticReport by mainVm.lastDiagnosticReport.collectAsStateWithLifecycle()
    val serverSavedNotice by mainVm.serverSavedNotice.collectAsStateWithLifecycle()
    val currentUser by mainVm.currentUser.collectAsStateWithLifecycle()
    val authActionState by mainVm.authActionState.collectAsStateWithLifecycle()
    val authInitialTab by mainVm.authInitialTab.collectAsStateWithLifecycle()
    val cities by mainVm.cities.collectAsStateWithLifecycle()
    val citiesLoading by mainVm.citiesLoading.collectAsStateWithLifecycle()
    val citiesFallback by mainVm.citiesUsingFallback.collectAsStateWithLifecycle()
    val citiesErrorMsg by mainVm.citiesErrorMessage.collectAsStateWithLifecycle()
    val sessionExpiredMsg by mainVm.sessionExpiredBanner.collectAsStateWithLifecycle()

    val platformName = appSettings?.platform?.shortName ?: appSettings?.platform?.nameEn ?: "SMART SOLAR"
    val currencies = mainVm.supportedCurrencies

    // Keep selected product / store in root scope so guests seamlessly keep context after logging in
    var sharedSelectedProduct by remember { mutableStateOf<ProductItem?>(null) }
    var sharedSelectedStore by remember { mutableStateOf<StoreSummary?>(null) }

    when (startDest) {
        AppStartDestination.SPLASH -> SplashScreen(platformName = platformName)
        AppStartDestination.ONBOARDING -> OnboardingScreen(onFinish = mainVm::completeOnboarding)
        AppStartDestination.PARTNER_PENDING -> PartnerPendingScreen(
            role = currentUser?.userType,
            statusMessage = (authActionState as? UiState.Success)?.data,
            onRefreshStatus = mainVm::refreshProfile,
            onLogout = {
                customerVm.clearSessionForLogout()
                mainVm.logout()
            },
        )
        AppStartDestination.GUEST_HOME -> GuestShell(
            mainVm = mainVm,
            customerVm = customerVm,
            currencies = currencies,
            selectedProduct = sharedSelectedProduct,
            onSelectProduct = { sharedSelectedProduct = it },
            selectedStore = sharedSelectedStore,
            onSelectStore = { sharedSelectedStore = it },
        )
        AppStartDestination.AUTH -> {
            val nav = rememberNavController()
            var partnerInitialRole by remember { mutableStateOf("seller") }
            val startRoute = if (authInitialTab == "register") Routes.CUSTOMER_REGISTER else Routes.LOGIN

            NavHost(navController = nav, startDestination = startRoute) {
                composable(Routes.LOGIN) {
                    LoginScreen(
                        serverBaseUrl = serverConfig.baseUrl,
                        sessionExpiredMessage = sessionExpiredMsg,
                        authActionState = authActionState,
                        onLogin = { e, p ->
                            mainVm.clearSessionExpiredBanner()
                            mainVm.login(e, p)
                        },
                        onNavigateCustomerRegister = {
                            mainVm.clearAuthActionState()
                            nav.navigate(Routes.CUSTOMER_REGISTER)
                        },
                        onNavigatePartnerRegister = { role ->
                            partnerInitialRole = role
                            mainVm.clearAuthActionState()
                            nav.navigate(Routes.PARTNER_REGISTER)
                        },
                        onOpenServerSettings = {
                            mainVm.clearConnectionStatus()
                            nav.navigate(Routes.SERVER_SETTINGS)
                        },
                        onContinueAsGuest = mainVm::continueAsGuest,
                    )
                }
                composable(Routes.CUSTOMER_REGISTER) {
                    CustomerRegisterScreen(
                        cities = cities,
                        citiesLoading = citiesLoading,
                        citiesUsingFallback = citiesFallback,
                        citiesErrorMessage = citiesErrorMsg,
                        authActionState = authActionState,
                        onNeedCities = { mainVm.loadCities() },
                        onRetryCities = { mainVm.loadCities(force = true) },
                        onRegister = mainVm::registerCustomer,
                        onBack = {
                            if (!nav.popBackStack()) {
                                mainVm.continueAsGuest()
                            }
                        },
                    )
                }
                composable(Routes.PARTNER_REGISTER) {
                    PartnerRegisterScreen(
                        initialRole = partnerInitialRole,
                        cities = cities,
                        citiesLoading = citiesLoading,
                        citiesUsingFallback = citiesFallback,
                        citiesErrorMessage = citiesErrorMsg,
                        authActionState = authActionState,
                        onNeedCities = { mainVm.loadCities() },
                        onRetryCities = { mainVm.loadCities(force = true) },
                        onSubmitPartner = mainVm::registerPartner,
                        onBack = { nav.popBackStack() },
                    )
                }
                composable(Routes.SERVER_SETTINGS) {
                    ServerSettingsScreen(
                        currentConfig = serverConfig,
                        connectionStatus = connectionStatus,
                        diagnosticReport = diagnosticReport,
                        savedNotice = serverSavedNotice,
                        onTestConnection = mainVm::testConnection,
                        onSaveConfig = { url ->
                            val ok = mainVm.saveServerConfig(url)
                            if (ok) customerVm.resetCatalogForServerChange()
                            ok
                        },
                        onReplayOnboarding = mainVm::replayOnboarding,
                        onBack = { nav.popBackStack() },
                    )
                }
            }
        }
        AppStartDestination.CUSTOMER_HOME -> CustomerShell(
            mainVm = mainVm,
            customerVm = customerVm,
            currencies = currencies,
            selectedProduct = sharedSelectedProduct,
            onSelectProduct = { sharedSelectedProduct = it },
            selectedStore = sharedSelectedStore,
            onSelectStore = { sharedSelectedStore = it },
        )
        AppStartDestination.SELLER_HOME -> SellerShell(
            mainVm = mainVm,
            customerVm = customerVm,
            sellerVm = sellerVm,
            currencies = currencies,
        )
        AppStartDestination.ENGINEER_HOME -> EngineerShell(
            mainVm = mainVm,
            customerVm = customerVm,
            engineerVm = engineerVm,
            currencies = currencies,
        )
    }
}

@Composable
private fun GuestShell(
    mainVm: MainViewModel,
    customerVm: CustomerViewModel,
    currencies: List<CurrencyConfig>,
    selectedProduct: ProductItem?,
    onSelectProduct: (ProductItem?) -> Unit,
    selectedStore: StoreSummary?,
    onSelectStore: (StoreSummary?) -> Unit,
) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.CUST_HOME

    val categories by customerVm.categoriesState.collectAsStateWithLifecycle()
    val products by customerVm.productsState.collectAsStateWithLifecycle()
    val stores by customerVm.storesState.collectAsStateWithLifecycle()
    val selectedCatId by customerVm.selectedCategoryId.collectAsStateWithLifecycle()
    val selectedCurr by customerVm.selectedCurrencyFilter.collectAsStateWithLifecycle()
    val searchQuery by customerVm.searchQuery.collectAsStateWithLifecycle()
    val serverConfig by mainVm.serverConfig.collectAsStateWithLifecycle()
    val connStatus by mainVm.connectionStatus.collectAsStateWithLifecycle()
    val diagnosticReport by mainVm.lastDiagnosticReport.collectAsStateWithLifecycle()
    val serverSavedNotice by mainVm.serverSavedNotice.collectAsStateWithLifecycle()

    var showLoginDialog by remember { mutableStateOf(false) }

    // Lazy load public catalog & platform settings in background ONLY after entering Guest Home (never during Splash/Onboarding)
    LaunchedEffect(Unit) {
        mainVm.refreshAppSettingsInBackground()
        customerVm.ensurePublicCatalogLoaded()
        customerVm.ensureStoresLoaded()
    }

    val openLoginDialog = { showLoginDialog = true }

    if (showLoginDialog) {
        LoginRequiredDialog(
            onLogin = {
                showLoginDialog = false
                mainVm.openAuth(initialTab = "login", returnRoute = currentRoute)
            },
            onRegister = {
                showLoginDialog = false
                mainVm.openAuth(initialTab = "register", returnRoute = currentRoute)
            },
            onDismiss = { showLoginDialog = false },
        )
    }

    val tabs = remember {
        listOf(
            NavTab(Routes.CUST_HOME, "الرئيسية", Icons.Filled.Home),
            NavTab(Routes.CUST_PRODUCTS, "المنتجات", Icons.Filled.Inventory2),
            NavTab(Routes.CUST_STORES, "المتاجر", Icons.Filled.Storefront),
            NavTab(Routes.GUEST_SERVICES, "الخدمات", Icons.Filled.Build),
            NavTab("guest_account", "حسابي", Icons.Filled.Person),
        )
    }
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                SolarNavigationBar(
                    tabs = tabs,
                    currentRoute = currentRoute,
                    onSelect = { route ->
                        if (route == "guest_account") {
                            mainVm.openAuth(initialTab = "login", returnRoute = currentRoute)
                        } else {
                            nav.navigateSingleTop(route)
                        }
                    },
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            NavHost(navController = nav, startDestination = Routes.CUST_HOME) {
                composable(Routes.CUST_HOME) {
                    CustomerHomeScreen(
                        user = null,
                        isGuest = true,
                        categoriesState = categories,
                        productsState = products,
                        storesState = stores,
                        currencies = currencies,
                        cartCount = 0,
                        resolveAssetUrl = mainVm.repository::resolveAssetUrl,
                        onSearch = { q ->
                            customerVm.loadProducts(null, selectedCurr, q)
                            nav.navigateSingleTop(Routes.CUST_PRODUCTS)
                        },
                        onOpenNotifications = openLoginDialog,
                        onOpenCart = openLoginDialog,
                        onOpenSolarDesign = openLoginDialog,
                        onOpenProducts = { catId ->
                            customerVm.loadProducts(catId, selectedCurr, "")
                            nav.navigateSingleTop(Routes.CUST_PRODUCTS)
                        },
                        onOpenStores = { nav.navigateSingleTop(Routes.CUST_STORES) },
                        onOpenStore = { store ->
                            onSelectStore(store)
                            nav.navigate(Routes.CUST_STORE_DETAIL)
                        },
                        onOpenStoreForProduct = { p ->
                            customerVm.findStoreForProduct(p)?.let { store ->
                                onSelectStore(store)
                                nav.navigate(Routes.CUST_STORE_DETAIL)
                            }
                        },
                        onOpenInstallation = openLoginDialog,
                        onOpenMaintenance = openLoginDialog,
                        onOpenOrders = openLoginDialog,
                        onOpenAddresses = openLoginDialog,
                        onSelectProduct = { p ->
                            onSelectProduct(p)
                            nav.navigate(Routes.CUST_PRODUCT_DETAIL)
                        },
                        onLoginClick = { mainVm.openAuth("login", Routes.CUST_HOME) },
                        onRegisterClick = { mainVm.openAuth("register", Routes.CUST_HOME) },
                        onOpenServerSettings = {
                            mainVm.clearConnectionStatus()
                            nav.navigate(Routes.SERVER_SETTINGS)
                        },
                        onRetry = {
                            customerVm.ensurePublicCatalogLoaded(forceRefresh = true)
                            customerVm.ensureStoresLoaded(forceRefresh = true)
                        },
                    )
                }
                composable(Routes.CUST_PRODUCTS) {
                    ProductsScreen(
                        categoriesState = categories,
                        productsState = products,
                        selectedCategoryId = selectedCatId,
                        searchQuery = searchQuery,
                        currencies = currencies,
                        cartCount = 0,
                        isGuest = true,
                        resolveAssetUrl = mainVm.repository::resolveAssetUrl,
                        onFilter = { cat, curr, q, force -> customerVm.loadProducts(cat, curr, q, force) },
                        onSelectProduct = { p ->
                            onSelectProduct(p)
                            nav.navigate(Routes.CUST_PRODUCT_DETAIL)
                        },
                        onOpenStoreForProduct = { p ->
                            customerVm.findStoreForProduct(p)?.let { store ->
                                onSelectStore(store)
                                nav.navigate(Routes.CUST_STORE_DETAIL)
                            }
                        },
                        onOpenCart = openLoginDialog,
                        onLoginClick = { mainVm.openAuth("login", Routes.CUST_PRODUCTS) },
                        onOpenServerSettings = {
                            mainVm.clearConnectionStatus()
                            nav.navigate(Routes.SERVER_SETTINGS)
                        },
                    )
                }
                composable(Routes.CUST_PRODUCT_DETAIL) {
                    selectedProduct?.let { p ->
                        ProductDetailScreen(
                            product = p,
                            currencies = currencies,
                            isGuest = true,
                            resolveAssetUrl = mainVm.repository::resolveAssetUrl,
                            onAddToCart = { _, _ -> openLoginDialog() },
                            onOpenStore = { prod ->
                                customerVm.findStoreForProduct(prod)?.let { store ->
                                    onSelectStore(store)
                                    nav.navigate(Routes.CUST_STORE_DETAIL)
                                }
                            },
                            onBack = { nav.popBackStack() },
                        )
                    }
                }
                composable(Routes.CUST_STORES) {
                    StoresScreen(
                        storesState = stores,
                        isGuest = true,
                        resolveAssetUrl = mainVm.repository::resolveAssetUrl,
                        onSelectStore = { store ->
                            onSelectStore(store)
                            nav.navigate(Routes.CUST_STORE_DETAIL)
                        },
                        onRetry = { customerVm.ensureStoresLoaded(forceRefresh = true) },
                        onLoginClick = { mainVm.openAuth("login", Routes.CUST_STORES) },
                        onOpenServerSettings = {
                            mainVm.clearConnectionStatus()
                            nav.navigate(Routes.SERVER_SETTINGS)
                        },
                    )
                }
                composable(Routes.CUST_STORE_DETAIL) {
                    selectedStore?.let { store ->
                        StoreDetailScreen(
                            store = store,
                            currencies = currencies,
                            resolveAssetUrl = mainVm.repository::resolveAssetUrl,
                            onSelectProduct = { p ->
                                onSelectProduct(p)
                                nav.navigate(Routes.CUST_PRODUCT_DETAIL)
                            },
                            onBack = { nav.popBackStack() },
                        )
                    }
                }
                composable(Routes.GUEST_SERVICES) {
                    ServicesOverviewScreen(onRequireLogin = openLoginDialog)
                }
                composable(Routes.SERVER_SETTINGS) {
                    ServerSettingsScreen(
                        currentConfig = serverConfig,
                        connectionStatus = connStatus,
                        diagnosticReport = diagnosticReport,
                        savedNotice = serverSavedNotice,
                        onTestConnection = mainVm::testConnection,
                        onSaveConfig = { url ->
                            val ok = mainVm.saveServerConfig(url)
                            if (ok) customerVm.resetCatalogForServerChange()
                            ok
                        },
                        onReplayOnboarding = mainVm::replayOnboarding,
                        onBack = { nav.popBackStack() },
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomerShell(
    mainVm: MainViewModel,
    customerVm: CustomerViewModel,
    currencies: List<CurrencyConfig>,
    selectedProduct: ProductItem?,
    onSelectProduct: (ProductItem?) -> Unit,
    selectedStore: StoreSummary?,
    onSelectStore: (StoreSummary?) -> Unit,
) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.CUST_HOME

    val user by mainVm.currentUser.collectAsStateWithLifecycle()
    val cities by mainVm.cities.collectAsStateWithLifecycle()
    val serverConfig by mainVm.serverConfig.collectAsStateWithLifecycle()
    val connStatus by mainVm.connectionStatus.collectAsStateWithLifecycle()
    val diagnosticReport by mainVm.lastDiagnosticReport.collectAsStateWithLifecycle()
    val serverSavedNotice by mainVm.serverSavedNotice.collectAsStateWithLifecycle()
    val notifications by mainVm.notificationsState.collectAsStateWithLifecycle()
    val support by mainVm.supportState.collectAsStateWithLifecycle()

    val categories by customerVm.categoriesState.collectAsStateWithLifecycle()
    val products by customerVm.productsState.collectAsStateWithLifecycle()
    val stores by customerVm.storesState.collectAsStateWithLifecycle()
    val selectedCatId by customerVm.selectedCategoryId.collectAsStateWithLifecycle()
    val selectedCurr by customerVm.selectedCurrencyFilter.collectAsStateWithLifecycle()
    val searchQuery by customerVm.searchQuery.collectAsStateWithLifecycle()
    val cart by customerVm.cartItems.collectAsStateWithLifecycle()
    val addresses by customerVm.addressesState.collectAsStateWithLifecycle()
    val addressAction by customerVm.addressActionState.collectAsStateWithLifecycle()
    val orders by customerVm.ordersState.collectAsStateWithLifecycle()
    val orderAction by customerVm.orderActionState.collectAsStateWithLifecycle()
    val reviewState by customerVm.reviewState.collectAsStateWithLifecycle()
    val appliances by customerVm.appliances.collectAsStateWithLifecycle()
    val designResult by customerVm.designResultState.collectAsStateWithLifecycle()
    val savedDesigns by customerVm.sessionSolarDesigns.collectAsStateWithLifecycle()

    var installDesignId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) {
        mainVm.refreshAppSettingsInBackground()
        customerVm.loadHomeData()
        // Restore guest's previous screen if returning from Login/Register
        val returnRoute = mainVm.consumePendingReturnRoute()
        when (returnRoute) {
            Routes.CUST_PRODUCTS -> nav.navigateSingleTop(Routes.CUST_PRODUCTS)
            Routes.CUST_STORES -> nav.navigateSingleTop(Routes.CUST_STORES)
            Routes.CUST_PRODUCT_DETAIL -> if (selectedProduct != null) nav.navigate(Routes.CUST_PRODUCT_DETAIL)
            Routes.CUST_STORE_DETAIL -> if (selectedStore != null) nav.navigate(Routes.CUST_STORE_DETAIL)
            Routes.GUEST_SERVICES -> nav.navigateSingleTop(Routes.CUST_DESIGN)
        }
    }

    val tabs = remember {
        listOf(
            NavTab(Routes.CUST_HOME, "الرئيسية", Icons.Filled.Home),
            NavTab(Routes.CUST_PRODUCTS, "المنتجات", Icons.Filled.Inventory2),
            NavTab(Routes.CUST_STORES, "المتاجر", Icons.Filled.Storefront),
            NavTab(Routes.CUST_ORDERS, "طلباتي", Icons.Filled.ReceiptLong),
            NavTab(Routes.CUST_PROFILE, "حسابي", Icons.Filled.Person),
        )
    }
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                SolarNavigationBar(
                    tabs = tabs,
                    currentRoute = currentRoute,
                    onSelect = { nav.navigateSingleTop(it) },
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            NavHost(navController = nav, startDestination = Routes.CUST_HOME) {
                composable(Routes.CUST_HOME) {
                    CustomerHomeScreen(
                        user = user,
                        isGuest = false,
                        categoriesState = categories,
                        productsState = products,
                        storesState = stores,
                        currencies = currencies,
                        cartCount = cart.sumOf { it.quantity },
                        resolveAssetUrl = mainVm.repository::resolveAssetUrl,
                        onSearch = { q ->
                            customerVm.loadProducts(null, selectedCurr, q)
                            nav.navigateSingleTop(Routes.CUST_PRODUCTS)
                        },
                        onOpenNotifications = { nav.navigate(Routes.NOTIFICATIONS) },
                        onOpenCart = { nav.navigate(Routes.CUST_CART) },
                        onOpenSolarDesign = { nav.navigate(Routes.CUST_DESIGN) },
                        onOpenProducts = { catId ->
                            customerVm.loadProducts(catId, selectedCurr, "")
                            nav.navigateSingleTop(Routes.CUST_PRODUCTS)
                        },
                        onOpenStores = { nav.navigateSingleTop(Routes.CUST_STORES) },
                        onOpenStore = { store ->
                            onSelectStore(store)
                            nav.navigate(Routes.CUST_STORE_DETAIL)
                        },
                        onOpenStoreForProduct = { p ->
                            customerVm.findStoreForProduct(p)?.let { store ->
                                onSelectStore(store)
                                nav.navigate(Routes.CUST_STORE_DETAIL)
                            }
                        },
                        onOpenInstallation = {
                            installDesignId = null
                            customerVm.clearOrderActionState()
                            nav.navigate(Routes.CUST_INSTALL)
                        },
                        onOpenMaintenance = {
                            customerVm.clearOrderActionState()
                            nav.navigate(Routes.CUST_MAINTENANCE)
                        },
                        onOpenOrders = { nav.navigateSingleTop(Routes.CUST_ORDERS) },
                        onOpenAddresses = { nav.navigate(Routes.CUST_ADDRESSES) },
                        onSelectProduct = { p ->
                            onSelectProduct(p)
                            nav.navigate(Routes.CUST_PRODUCT_DETAIL)
                        },
                        onLoginClick = {},
                        onRegisterClick = {},
                        onOpenServerSettings = {
                            mainVm.clearConnectionStatus()
                            nav.navigate(Routes.SERVER_SETTINGS)
                        },
                        onRetry = { customerVm.loadHomeData(forceRefresh = true) },
                    )
                }
                composable(Routes.CUST_PRODUCTS) {
                    ProductsScreen(
                        categoriesState = categories,
                        productsState = products,
                        selectedCategoryId = selectedCatId,
                        searchQuery = searchQuery,
                        currencies = currencies,
                        cartCount = cart.sumOf { it.quantity },
                        isGuest = false,
                        resolveAssetUrl = mainVm.repository::resolveAssetUrl,
                        onFilter = { cat, curr, q, force -> customerVm.loadProducts(cat, curr, q, force) },
                        onSelectProduct = { p ->
                            onSelectProduct(p)
                            nav.navigate(Routes.CUST_PRODUCT_DETAIL)
                        },
                        onOpenStoreForProduct = { p ->
                            customerVm.findStoreForProduct(p)?.let { store ->
                                onSelectStore(store)
                                nav.navigate(Routes.CUST_STORE_DETAIL)
                            }
                        },
                        onOpenCart = { nav.navigate(Routes.CUST_CART) },
                        onOpenServerSettings = {
                            mainVm.clearConnectionStatus()
                            nav.navigate(Routes.SERVER_SETTINGS)
                        },
                    )
                }
                composable(Routes.CUST_PRODUCT_DETAIL) {
                    selectedProduct?.let { p ->
                        ProductDetailScreen(
                            product = p,
                            currencies = currencies,
                            isGuest = false,
                            resolveAssetUrl = mainVm.repository::resolveAssetUrl,
                            onAddToCart = { prod, qty ->
                                customerVm.addToCart(prod, qty)
                                nav.navigate(Routes.CUST_CART)
                            },
                            onOpenStore = { prod ->
                                customerVm.findStoreForProduct(prod)?.let { store ->
                                    onSelectStore(store)
                                    nav.navigate(Routes.CUST_STORE_DETAIL)
                                }
                            },
                            onBack = { nav.popBackStack() },
                        )
                    }
                }
                composable(Routes.CUST_STORES) {
                    StoresScreen(
                        storesState = stores,
                        isGuest = false,
                        resolveAssetUrl = mainVm.repository::resolveAssetUrl,
                        onSelectStore = { store ->
                            onSelectStore(store)
                            nav.navigate(Routes.CUST_STORE_DETAIL)
                        },
                        onRetry = { customerVm.ensureStoresLoaded(forceRefresh = true) },
                        onOpenServerSettings = {
                            mainVm.clearConnectionStatus()
                            nav.navigate(Routes.SERVER_SETTINGS)
                        },
                    )
                }
                composable(Routes.CUST_STORE_DETAIL) {
                    selectedStore?.let { store ->
                        StoreDetailScreen(
                            store = store,
                            currencies = currencies,
                            resolveAssetUrl = mainVm.repository::resolveAssetUrl,
                            onSelectProduct = { p ->
                                onSelectProduct(p)
                                nav.navigate(Routes.CUST_PRODUCT_DETAIL)
                            },
                            onBack = { nav.popBackStack() },
                        )
                    }
                }
                composable(Routes.CUST_CART) {
                    CartScreen(
                        cartItems = cart,
                        addressesState = addresses,
                        currencies = currencies,
                        orderActionState = orderAction,
                        onUpdateQty = customerVm::updateCartQuantity,
                        onRemove = customerVm::removeFromCart,
                        onCheckoutCurrency = { curr, addrId -> customerVm.submitProductOrder(curr, addrId) },
                        onOpenAddresses = { nav.navigate(Routes.CUST_ADDRESSES) },
                        onBack = { nav.popBackStack() },
                    )
                }
                composable(Routes.CUST_ADDRESSES) {
                    AddressesScreen(
                        state = addresses,
                        onRefresh = customerVm::loadAddresses,
                        onAddAddress = {
                            customerVm.clearAddressActionState()
                            nav.navigate(Routes.CUST_ADD_ADDRESS)
                        },
                        onBack = { nav.popBackStack() },
                    )
                }
                composable(Routes.CUST_ADD_ADDRESS) {
                    LaunchedEffect(Unit) { mainVm.loadCities() }
                    AddAddressScreen(
                        cities = cities,
                        actionState = addressAction,
                        onSave = customerVm::addAddress,
                        onSaved = { nav.popBackStack() },
                        onBack = { nav.popBackStack() },
                    )
                }
                composable(Routes.CUST_DESIGN) {
                    SolarDesignScreen(
                        appliances = appliances,
                        currencies = currencies,
                        resultState = designResult,
                        onAddAppliance = customerVm::addAppliance,
                        onRemoveAppliance = customerVm::removeAppliance,
                        onSubmitDesign = customerVm::submitSolarDesign,
                        onRequestInstallation = { designId ->
                            installDesignId = designId
                            customerVm.clearOrderActionState()
                            nav.navigate(Routes.CUST_INSTALL)
                        },
                    )
                }
                composable(Routes.CUST_INSTALL) {
                    ServiceOrderScreen(
                        orderType = "installation",
                        preselectedDesignId = installDesignId,
                        savedDesigns = savedDesigns,
                        addressesState = addresses,
                        currencies = currencies,
                        actionState = orderAction,
                        onSubmit = customerVm::submitServiceOrder,
                        onOpenAddresses = { nav.navigate(Routes.CUST_ADDRESSES) },
                        onBack = { nav.popBackStack() },
                    )
                }
                composable(Routes.CUST_MAINTENANCE) {
                    ServiceOrderScreen(
                        orderType = "maintenance",
                        preselectedDesignId = null,
                        savedDesigns = savedDesigns,
                        addressesState = addresses,
                        currencies = currencies,
                        actionState = orderAction,
                        onSubmit = customerVm::submitServiceOrder,
                        onOpenAddresses = { nav.navigate(Routes.CUST_ADDRESSES) },
                        onBack = { nav.popBackStack() },
                    )
                }
                composable(Routes.CUST_ORDERS) {
                    CustomerOrdersScreen(
                        ordersState = orders,
                        actionState = orderAction,
                        reviewState = reviewState,
                        currencies = currencies,
                        onRefresh = customerVm::loadOrders,
                        onRequestDeletion = customerVm::requestOrderDeletion,
                        onConfirmReceived = customerVm::confirmOrderReceived,
                        onSubmitReview = customerVm::submitReview,
                        onClearAction = customerVm::clearOrderActionState,
                    )
                }
                composable(Routes.CUST_PROFILE) {
                    ProfileScreen(
                        user = user,
                        onRefresh = mainVm::refreshProfile,
                        onOpenServerSettings = { nav.navigate(Routes.SERVER_SETTINGS) },
                        onOpenSupport = { mainVm.clearSupportState(); nav.navigate(Routes.SUPPORT) },
                        onOpenNotifications = { nav.navigate(Routes.NOTIFICATIONS) },
                        onLogout = {
                            customerVm.clearSessionForLogout()
                            mainVm.logout()
                        },
                        onReplayOnboarding = mainVm::replayOnboarding,
                        extraActions = {
                            OutlinedButton(
                                onClick = { nav.navigate(Routes.CUST_ADDRESSES) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text("عناويني ومواقع GPS")
                            }
                            OutlinedButton(
                                onClick = { nav.navigate(Routes.CUST_DESIGN) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text("التصميم والحساب الشمسي")
                            }
                        },
                    )
                }
                composable(Routes.NOTIFICATIONS) {
                    NotificationsScreen(notifications, mainVm::loadNotifications) { nav.popBackStack() }
                }
                composable(Routes.SUPPORT) {
                    SupportScreen(support, mainVm::submitSupportTicket, mainVm::clearSupportState) { nav.popBackStack() }
                }
                composable(Routes.SERVER_SETTINGS) {
                    ServerSettingsScreen(
                        currentConfig = serverConfig,
                        connectionStatus = connStatus,
                        diagnosticReport = diagnosticReport,
                        savedNotice = serverSavedNotice,
                        onTestConnection = mainVm::testConnection,
                        onSaveConfig = { url ->
                            val ok = mainVm.saveServerConfig(url)
                            if (ok) customerVm.resetCatalogForServerChange()
                            ok
                        },
                        onReplayOnboarding = mainVm::replayOnboarding,
                        onBack = { nav.popBackStack() },
                    )
                }
            }
        }
    }
}

@Composable
private fun SellerShell(
    mainVm: MainViewModel,
    customerVm: CustomerViewModel,
    sellerVm: SellerViewModel,
    currencies: List<CurrencyConfig>,
) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.SELLER_HOME

    val user by mainVm.currentUser.collectAsStateWithLifecycle()
    val serverConfig by mainVm.serverConfig.collectAsStateWithLifecycle()
    val connStatus by mainVm.connectionStatus.collectAsStateWithLifecycle()
    val diagnosticReport by mainVm.lastDiagnosticReport.collectAsStateWithLifecycle()
    val serverSavedNotice by mainVm.serverSavedNotice.collectAsStateWithLifecycle()
    val notifications by mainVm.notificationsState.collectAsStateWithLifecycle()
    val support by mainVm.supportState.collectAsStateWithLifecycle()

    val products by sellerVm.productsState.collectAsStateWithLifecycle()
    val orders by sellerVm.ordersState.collectAsStateWithLifecycle()
    val balances by sellerVm.balancesState.collectAsStateWithLifecycle()
    val categories by sellerVm.categories.collectAsStateWithLifecycle()
    val actionState by sellerVm.actionState.collectAsStateWithLifecycle()

    val tabs = remember {
        listOf(
            NavTab(Routes.SELLER_HOME, "الرئيسية", Icons.Filled.Home),
            NavTab(Routes.SELLER_PRODUCTS, "المنتجات", Icons.Filled.Inventory2),
            NavTab(Routes.SELLER_ORDERS, "الطلبات", Icons.Filled.ReceiptLong),
            NavTab(Routes.SELLER_BALANCES, "الأرصدة", Icons.Filled.AccountBalanceWallet),
            NavTab(Routes.SELLER_PROFILE, "حسابي", Icons.Filled.Person),
        )
    }
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                SolarNavigationBar(
                    tabs = tabs,
                    currentRoute = currentRoute,
                    onSelect = { nav.navigateSingleTop(it) },
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            NavHost(navController = nav, startDestination = Routes.SELLER_HOME) {
                composable(Routes.SELLER_HOME) {
                    SellerDashboardScreen(
                        user = user,
                        productsState = products,
                        ordersState = orders,
                        balancesState = balances,
                        currencies = currencies,
                        onOpenNotifications = { nav.navigate(Routes.NOTIFICATIONS) },
                        onOpenAddProduct = { sellerVm.clearActionState(); nav.navigate(Routes.SELLER_ADD_PRODUCT) },
                        onOpenProducts = { nav.navigateSingleTop(Routes.SELLER_PRODUCTS) },
                        onOpenOrders = { nav.navigateSingleTop(Routes.SELLER_ORDERS) },
                        onOpenStoreProfile = { sellerVm.clearActionState(); nav.navigate(Routes.SELLER_STORE_PROFILE) },
                        onRefresh = sellerVm::loadDashboard,
                    )
                }
                composable(Routes.SELLER_PRODUCTS) {
                    SellerProductsScreen(
                        productsState = products,
                        currencies = currencies,
                        onAddProduct = { sellerVm.clearActionState(); nav.navigate(Routes.SELLER_ADD_PRODUCT) },
                        onRefresh = sellerVm::loadProducts,
                    )
                }
                composable(Routes.SELLER_ADD_PRODUCT) {
                    SellerAddProductScreen(
                        categories = categories,
                        currencies = currencies,
                        actionState = actionState,
                        onSubmit = sellerVm::addProduct,
                        onSaved = { nav.popBackStack() },
                        onBack = { nav.popBackStack() },
                    )
                }
                composable(Routes.SELLER_ORDERS) {
                    SellerOrdersScreen(
                        ordersState = orders,
                        actionState = actionState,
                        currencies = currencies,
                        onRefresh = sellerVm::loadOrders,
                        onAdvanceStatus = sellerVm::advanceOrderStatus,
                        onClearAction = sellerVm::clearActionState,
                    )
                }
                composable(Routes.SELLER_BALANCES) {
                    BalancesScreen("أرباح وأرصدة المتجر", balances, currencies, sellerVm::loadBalances)
                }
                composable(Routes.SELLER_STORE_PROFILE) {
                    SellerStoreProfileScreen(
                        user = user,
                        actionState = actionState,
                        onSubmit = { city, addr, shop, desc, specs, logo, photo ->
                            sellerVm.completeStoreProfile(city, addr, shop, desc, specs, logo, photo) {
                                mainVm.refreshProfile()
                            }
                        },
                        onBack = { nav.popBackStack() },
                    )
                }
                composable(Routes.SELLER_PROFILE) {
                    ProfileScreen(
                        user = user,
                        onRefresh = mainVm::refreshProfile,
                        onOpenServerSettings = { nav.navigate(Routes.SERVER_SETTINGS) },
                        onOpenSupport = { mainVm.clearSupportState(); nav.navigate(Routes.SUPPORT) },
                        onOpenNotifications = { nav.navigate(Routes.NOTIFICATIONS) },
                        onLogout = {
                            customerVm.clearSessionForLogout()
                            mainVm.logout()
                        },
                        onReplayOnboarding = mainVm::replayOnboarding,
                        extraActions = {
                            OutlinedButton(
                                onClick = { sellerVm.clearActionState(); nav.navigate(Routes.SELLER_STORE_PROFILE) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text("استكمال / تحديث بيانات المتجر")
                            }
                        },
                    )
                }
                composable(Routes.NOTIFICATIONS) { NotificationsScreen(notifications, mainVm::loadNotifications) { nav.popBackStack() } }
                composable(Routes.SUPPORT) { SupportScreen(support, mainVm::submitSupportTicket, mainVm::clearSupportState) { nav.popBackStack() } }
                composable(Routes.SERVER_SETTINGS) {
                    ServerSettingsScreen(
                        currentConfig = serverConfig,
                        connectionStatus = connStatus,
                        diagnosticReport = diagnosticReport,
                        savedNotice = serverSavedNotice,
                        onTestConnection = mainVm::testConnection,
                        onSaveConfig = { url ->
                            val ok = mainVm.saveServerConfig(url)
                            if (ok) customerVm.resetCatalogForServerChange()
                            ok
                        },
                        onReplayOnboarding = mainVm::replayOnboarding,
                        onBack = { nav.popBackStack() },
                    )
                }
            }
        }
    }
}

@Composable
private fun EngineerShell(
    mainVm: MainViewModel,
    customerVm: CustomerViewModel,
    engineerVm: EngineerViewModel,
    currencies: List<CurrencyConfig>,
) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.ENG_HOME

    val user by mainVm.currentUser.collectAsStateWithLifecycle()
    val serverConfig by mainVm.serverConfig.collectAsStateWithLifecycle()
    val connStatus by mainVm.connectionStatus.collectAsStateWithLifecycle()
    val diagnosticReport by mainVm.lastDiagnosticReport.collectAsStateWithLifecycle()
    val serverSavedNotice by mainVm.serverSavedNotice.collectAsStateWithLifecycle()
    val notifications by mainVm.notificationsState.collectAsStateWithLifecycle()
    val support by mainVm.supportState.collectAsStateWithLifecycle()

    val tasks by engineerVm.tasksState.collectAsStateWithLifecycle()
    val balances by engineerVm.balancesState.collectAsStateWithLifecycle()
    val availability by engineerVm.availability.collectAsStateWithLifecycle()
    val actionState by engineerVm.actionState.collectAsStateWithLifecycle()

    var selectedTask by remember { mutableStateOf<EngineerTaskItem?>(null) }

    val tabs = remember {
        listOf(
            NavTab(Routes.ENG_HOME, "الرئيسية", Icons.Filled.Home),
            NavTab(Routes.ENG_TASKS, "المهام", Icons.Filled.Assignment),
            NavTab(Routes.ENG_BALANCES, "المستحقات", Icons.Filled.AccountBalanceWallet),
            NavTab(Routes.ENG_PROFILE, "حسابي", Icons.Filled.Person),
        )
    }
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                SolarNavigationBar(
                    tabs = tabs,
                    currentRoute = currentRoute,
                    onSelect = { nav.navigateSingleTop(it) },
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            NavHost(navController = nav, startDestination = Routes.ENG_HOME) {
                composable(Routes.ENG_HOME) {
                    engineerVm.syncAvailability(user?.availability)
                    EngineerDashboardScreen(
                        user = user,
                        availability = availability,
                        tasksState = tasks,
                        balancesState = balances,
                        currencies = currencies,
                        actionState = actionState,
                        onUpdateAvailability = engineerVm::updateAvailability,
                        onOpenNotifications = { nav.navigate(Routes.NOTIFICATIONS) },
                        onOpenTasks = { nav.navigateSingleTop(Routes.ENG_TASKS) },
                        onRefresh = engineerVm::loadDashboard,
                    )
                }
                composable(Routes.ENG_TASKS) {
                    EngineerTasksScreen(
                        tasksState = tasks,
                        onSelectTask = { t ->
                            selectedTask = t
                            engineerVm.clearActionState()
                            nav.navigate(Routes.ENG_TASK_DETAIL)
                        },
                        onRefresh = engineerVm::loadTasks,
                    )
                }
                composable(Routes.ENG_TASK_DETAIL) {
                    val freshTask = (tasks as? UiState.Success)?.data?.firstOrNull { it.id == selectedTask?.id } ?: selectedTask
                    freshTask?.let { t ->
                        EngineerTaskDetailScreen(
                            task = t,
                            actionState = actionState,
                            onAccept = engineerVm::acceptTask,
                            onReject = engineerVm::rejectTask,
                            onStart = engineerVm::startTask,
                            onSubmitReport = engineerVm::submitReport,
                            onClearAction = engineerVm::clearActionState,
                            onBack = { nav.popBackStack() },
                        )
                    }
                }
                composable(Routes.ENG_BALANCES) {
                    BalancesScreen("مستحقات المهندس", balances, currencies, engineerVm::loadBalances)
                }
                composable(Routes.ENG_PROFILE) {
                    ProfileScreen(
                        user = user,
                        onRefresh = mainVm::refreshProfile,
                        onOpenServerSettings = { nav.navigate(Routes.SERVER_SETTINGS) },
                        onOpenSupport = { mainVm.clearSupportState(); nav.navigate(Routes.SUPPORT) },
                        onOpenNotifications = { nav.navigate(Routes.NOTIFICATIONS) },
                        onLogout = {
                            customerVm.clearSessionForLogout()
                            mainVm.logout()
                        },
                        onReplayOnboarding = mainVm::replayOnboarding,
                    )
                }
                composable(Routes.NOTIFICATIONS) { NotificationsScreen(notifications, mainVm::loadNotifications) { nav.popBackStack() } }
                composable(Routes.SUPPORT) { SupportScreen(support, mainVm::submitSupportTicket, mainVm::clearSupportState) { nav.popBackStack() } }
                composable(Routes.SERVER_SETTINGS) {
                    ServerSettingsScreen(
                        currentConfig = serverConfig,
                        connectionStatus = connStatus,
                        diagnosticReport = diagnosticReport,
                        savedNotice = serverSavedNotice,
                        onTestConnection = mainVm::testConnection,
                        onSaveConfig = { url ->
                            val ok = mainVm.saveServerConfig(url)
                            if (ok) customerVm.resetCatalogForServerChange()
                            ok
                        },
                        onReplayOnboarding = mainVm::replayOnboarding,
                        onBack = { nav.popBackStack() },
                    )
                }
            }
        }
    }
}

private fun NavHostController.navigateSingleTop(route: String) {
    navigate(route) {
        launchSingleTop = true
        restoreState = true
    }
}
