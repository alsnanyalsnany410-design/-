package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.api.EngineerTaskItem
import com.example.data.api.ProductItem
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
import com.example.ui.screens.customer.SolarDesignScreen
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

object Routes {
    const val LOGIN = "login"
    const val CUSTOMER_REGISTER = "customer_register"
    const val PARTNER_REGISTER = "partner_register"
    const val SERVER_SETTINGS = "server_settings"
    const val NOTIFICATIONS = "notifications"
    const val SUPPORT = "support"

    // Customer
    const val CUST_HOME = "cust_home"
    const val CUST_PRODUCTS = "cust_products"
    const val CUST_DESIGN = "cust_design"
    const val CUST_ORDERS = "cust_orders"
    const val CUST_PROFILE = "cust_profile"
    const val CUST_PRODUCT_DETAIL = "cust_product_detail"
    const val CUST_STORES = "cust_stores"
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
    val currentUser by mainVm.currentUser.collectAsStateWithLifecycle()
    val authActionState by mainVm.authActionState.collectAsStateWithLifecycle()
    val cities by mainVm.cities.collectAsStateWithLifecycle()
    val citiesFallback by mainVm.citiesUsingFallback.collectAsStateWithLifecycle()
    val notificationsState by mainVm.notificationsState.collectAsStateWithLifecycle()
    val supportState by mainVm.supportState.collectAsStateWithLifecycle()
    val sessionExpiredMsg by mainVm.sessionExpiredBanner.collectAsStateWithLifecycle()

    val platformName = appSettings?.platform?.shortName ?: appSettings?.platform?.nameEn ?: "SMART SOLAR"
    val currencies = mainVm.supportedCurrencies

    when (startDest) {
        AppStartDestination.SPLASH -> SplashScreen(platformName = platformName)
        AppStartDestination.ONBOARDING -> OnboardingScreen(onFinish = mainVm::completeOnboarding)
        AppStartDestination.PARTNER_PENDING -> PartnerPendingScreen(
            role = currentUser?.userType,
            statusMessage = (authActionState as? UiState.Success)?.data,
            onRefreshStatus = mainVm::refreshProfile,
            onLogout = mainVm::logout,
        )
        AppStartDestination.AUTH -> {
            val nav = rememberNavController()
            var partnerInitialRole by remember { mutableStateOf("seller") }
            NavHost(navController = nav, startDestination = Routes.LOGIN) {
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
                    )
                }
                composable(Routes.CUSTOMER_REGISTER) {
                    CustomerRegisterScreen(
                        cities = cities,
                        citiesUsingFallback = citiesFallback,
                        authActionState = authActionState,
                        onRegister = mainVm::registerCustomer,
                        onBack = { nav.popBackStack() },
                    )
                }
                composable(Routes.PARTNER_REGISTER) {
                    PartnerRegisterScreen(
                        initialRole = partnerInitialRole,
                        cities = cities,
                        authActionState = authActionState,
                        onSubmitPartner = mainVm::registerPartner,
                        onBack = { nav.popBackStack() },
                    )
                }
                composable(Routes.SERVER_SETTINGS) {
                    ServerSettingsScreen(
                        currentConfig = serverConfig,
                        connectionStatus = connectionStatus,
                        onTestConnection = mainVm::testConnection,
                        onSaveConfig = mainVm::saveServerConfig,
                        onBack = { nav.popBackStack() },
                    )
                }
            }
        }
        AppStartDestination.CUSTOMER_HOME -> CustomerShell(
            mainVm = mainVm,
            customerVm = customerVm,
            currencies = currencies,
        )
        AppStartDestination.SELLER_HOME -> SellerShell(
            mainVm = mainVm,
            sellerVm = sellerVm,
            currencies = currencies,
        )
        AppStartDestination.ENGINEER_HOME -> EngineerShell(
            mainVm = mainVm,
            engineerVm = engineerVm,
            currencies = currencies,
        )
    }
}

@Composable
private fun CustomerShell(
    mainVm: MainViewModel,
    customerVm: CustomerViewModel,
    currencies: List<com.example.data.api.CurrencyConfig>,
) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.CUST_HOME

    val user by mainVm.currentUser.collectAsStateWithLifecycle()
    val cities by mainVm.cities.collectAsStateWithLifecycle()
    val serverConfig by mainVm.serverConfig.collectAsStateWithLifecycle()
    val connStatus by mainVm.connectionStatus.collectAsStateWithLifecycle()
    val notifications by mainVm.notificationsState.collectAsStateWithLifecycle()
    val support by mainVm.supportState.collectAsStateWithLifecycle()

    val categories by customerVm.categoriesState.collectAsStateWithLifecycle()
    val products by customerVm.productsState.collectAsStateWithLifecycle()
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

    var selectedProduct by remember { mutableStateOf<ProductItem?>(null) }
    var installDesignId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) {
        customerVm.loadHomeData()
    }

    val tabs = remember {
        listOf(
            NavTab(Routes.CUST_HOME, "الرئيسية", Icons.Filled.Home),
            NavTab(Routes.CUST_PRODUCTS, "المنتجات", Icons.Filled.Storefront),
            NavTab(Routes.CUST_DESIGN, "التصميم", Icons.Filled.SolarPower),
            NavTab(Routes.CUST_ORDERS, "طلباتي", Icons.Filled.ReceiptLong),
            NavTab(Routes.CUST_PROFILE, "حسابي", Icons.Filled.Person),
        )
    }
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { nav.navigateSingleTop(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) },
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            NavHost(navController = nav, startDestination = Routes.CUST_HOME) {
                composable(Routes.CUST_HOME) {
                    CustomerHomeScreen(
                        user = user,
                        categoriesState = categories,
                        productsState = products,
                        currencies = currencies,
                        cartCount = cart.sumOf { it.quantity },
                        resolveAssetUrl = mainVm.repository::resolveAssetUrl,
                        onSearch = { q ->
                            customerVm.loadProducts(null, selectedCurr, q)
                            nav.navigateSingleTop(Routes.CUST_PRODUCTS)
                        },
                        onOpenNotifications = { nav.navigate(Routes.NOTIFICATIONS) },
                        onOpenCart = { nav.navigate(Routes.CUST_CART) },
                        onOpenSolarDesign = { nav.navigateSingleTop(Routes.CUST_DESIGN) },
                        onOpenProducts = { catId ->
                            customerVm.loadProducts(catId, selectedCurr, "")
                            nav.navigateSingleTop(Routes.CUST_PRODUCTS)
                        },
                        onOpenStores = { nav.navigate(Routes.CUST_STORES) },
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
                            selectedProduct = p
                            nav.navigate(Routes.CUST_PRODUCT_DETAIL)
                        },
                        onRetry = customerVm::loadHomeData,
                    )
                }
                composable(Routes.CUST_PRODUCTS) {
                    ProductsScreen(
                        categoriesState = categories,
                        productsState = products,
                        selectedCategoryId = selectedCatId,
                        selectedCurrency = selectedCurr,
                        searchQuery = searchQuery,
                        currencies = currencies,
                        cartCount = cart.sumOf { it.quantity },
                        resolveAssetUrl = mainVm.repository::resolveAssetUrl,
                        onFilter = customerVm::loadProducts,
                        onSelectProduct = { p ->
                            selectedProduct = p
                            nav.navigate(Routes.CUST_PRODUCT_DETAIL)
                        },
                        onOpenCart = { nav.navigate(Routes.CUST_CART) },
                    )
                }
                composable(Routes.CUST_PRODUCT_DETAIL) {
                    selectedProduct?.let { p ->
                        ProductDetailScreen(
                            product = p,
                            currencies = currencies,
                            resolveAssetUrl = mainVm.repository::resolveAssetUrl,
                            onAddToCart = { prod, qty ->
                                customerVm.addToCart(prod, qty)
                                nav.navigate(Routes.CUST_CART)
                            },
                            onBack = { nav.popBackStack() },
                        )
                    }
                }
                composable(Routes.CUST_STORES) {
                    StoresScreen(
                        productsState = products,
                        onOpenProducts = { nav.navigateSingleTop(Routes.CUST_PRODUCTS) },
                        onBack = { nav.popBackStack() },
                    )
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
                        onLogout = mainVm::logout,
                        extraActions = {
                            androidx.compose.material3.OutlinedButton(
                                onClick = { nav.navigate(Routes.CUST_ADDRESSES) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                            ) {
                                Text("عناويني ومواقع GPS")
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
                    ServerSettingsScreen(serverConfig, connStatus, mainVm::testConnection, mainVm::saveServerConfig) { nav.popBackStack() }
                }
            }
        }
    }
}

@Composable
private fun SellerShell(
    mainVm: MainViewModel,
    sellerVm: SellerViewModel,
    currencies: List<com.example.data.api.CurrencyConfig>,
) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.SELLER_HOME

    val user by mainVm.currentUser.collectAsStateWithLifecycle()
    val serverConfig by mainVm.serverConfig.collectAsStateWithLifecycle()
    val connStatus by mainVm.connectionStatus.collectAsStateWithLifecycle()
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
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { nav.navigateSingleTop(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) },
                        )
                    }
                }
            }
        }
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
                        onLogout = mainVm::logout,
                        extraActions = {
                            androidx.compose.material3.OutlinedButton(
                                onClick = { sellerVm.clearActionState(); nav.navigate(Routes.SELLER_STORE_PROFILE) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                            ) {
                                Text("استكمال / تحديث بيانات المتجر")
                            }
                        },
                    )
                }
                composable(Routes.NOTIFICATIONS) { NotificationsScreen(notifications, mainVm::loadNotifications) { nav.popBackStack() } }
                composable(Routes.SUPPORT) { SupportScreen(support, mainVm::submitSupportTicket, mainVm::clearSupportState) { nav.popBackStack() } }
                composable(Routes.SERVER_SETTINGS) { ServerSettingsScreen(serverConfig, connStatus, mainVm::testConnection, mainVm::saveServerConfig) { nav.popBackStack() } }
            }
        }
    }
}

@Composable
private fun EngineerShell(
    mainVm: MainViewModel,
    engineerVm: EngineerViewModel,
    currencies: List<com.example.data.api.CurrencyConfig>,
) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.ENG_HOME

    val user by mainVm.currentUser.collectAsStateWithLifecycle()
    val serverConfig by mainVm.serverConfig.collectAsStateWithLifecycle()
    val connStatus by mainVm.connectionStatus.collectAsStateWithLifecycle()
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
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { nav.navigateSingleTop(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) },
                        )
                    }
                }
            }
        }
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
                    // Always prefer refreshed copy from tasks list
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
                        onLogout = mainVm::logout,
                    )
                }
                composable(Routes.NOTIFICATIONS) { NotificationsScreen(notifications, mainVm::loadNotifications) { nav.popBackStack() } }
                composable(Routes.SUPPORT) { SupportScreen(support, mainVm::submitSupportTicket, mainVm::clearSupportState) { nav.popBackStack() } }
                composable(Routes.SERVER_SETTINGS) { ServerSettingsScreen(serverConfig, connStatus, mainVm::testConnection, mainVm::saveServerConfig) { nav.popBackStack() } }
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
