package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.CatalogSeed
import com.example.model.MainTab
import com.example.model.UserRole
import com.example.ui.components.FloatingCartAddedToast
import com.example.ui.components.FloatingKoraMessageToast
import com.example.ui.components.KoraBottomBar
import com.example.ui.components.KoraNavigationRail
import com.example.ui.components.OfflineBanner
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.CouponsScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HelpFaqScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LegalDocumentScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.OrdersListScreen
import com.example.ui.screens.PaymentMethodsScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedAddressesScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SellerMainScreen
import com.example.ui.screens.WelcomeAuthScreen
import com.example.ui.state.StoreEvent
import com.example.ui.state.StoreViewModel
import com.example.ui.theme.KoraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KoraAppRoot()
        }
    }
}

private object KoraRoutes {
    const val SEARCH = "search"
    const val PRODUCT = "product/{productId}"
    const val CHECKOUT = "checkout"
    const val ORDERS = "orders"
    const val ORDER_TRACKING = "order/{orderId}"
    const val NOTIFICATIONS = "notifications"
    const val ADDRESSES = "addresses"
    const val PAYMENT_METHODS = "payment_methods"
    const val COUPONS = "coupons"
    const val HELP = "help"
    const val TERMS = "terms"
    const val PRIVACY = "privacy"

    fun product(id: String) = "product/$id"
    fun orderTracking(id: String) = "order/$id"
}

@Composable
fun KoraAppRoot(viewModel: StoreViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var cartPulse by remember { mutableIntStateOf(0) }
    var activeCartBanner by remember { mutableStateOf<StoreEvent.CartAddedBanner?>(null) }
    var activeMessageBanner by remember { mutableStateOf<StoreEvent.ShowMessage?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is StoreEvent.ShowMessage -> {
                    activeCartBanner = null
                    activeMessageBanner = event
                }
                is StoreEvent.CartAddedBanner -> {
                    activeMessageBanner = null
                    cartPulse++
                    activeCartBanner = event
                }
            }
        }
    }

    KoraTheme(themeMode = uiState.themeMode) {
        if (!uiState.session.isOnboardingDone) {
            Box(modifier = Modifier.fillMaxSize()) {
                WelcomeAuthScreen(
                    onContinueGuest = { viewModel.continueAsGuest() },
                    onEnterSeller = { viewModel.enterAsSeller() },
                    onSignIn = { email, name -> viewModel.signIn(email, name) },
                    onRegister = { name, email, phone -> viewModel.registerAccount(name, email, phone) },
                    onVerifyAccount = { viewModel.verifyAccountCode() }
                )
                FloatingKoraMessageToast(
                    event = activeMessageBanner,
                    onDismiss = { activeMessageBanner = null },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 14.dp)
                )
            }
            return@KoraTheme
        }

        if (uiState.session.role == UserRole.SELLER) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val sellerUseRail = maxWidth >= 600.dp
                val sellerImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    ) {
                        SellerMainScreen(
                            uiState = uiState,
                            onSwitchToBuyer = { viewModel.switchUserRole(UserRole.BUYER) },
                            onSignOut = { viewModel.signOut() },
                            onAdvanceOrderStatus = { viewModel.advanceOrderStatusDemo(it) },
                            onApprovePayment = { viewModel.approvePendingOrderPayment(it) },
                            onAssignCourierAndShip = { id, courier -> viewModel.assignCourierAndShip(id, courier) },
                            onCancelOrder = { viewModel.cancelOrReturnOrder(it, false) },
                            onUpdateProduct = { id, price, orig, stocks ->
                                viewModel.updateProductPriceAndStock(id, price, orig, stocks)
                            },
                            onQuickRestock = { id, amt -> viewModel.quickRestockProduct(id, amt) },
                            onCreateProduct = { n, sub, b, c, sc, p, orig, stk, desc, vis ->
                                viewModel.addSellerProduct(n, sub, b, c, sc, p, orig, stk, desc, vis)
                            },
                            onCreateCoupon = { viewModel.addSellerCoupon(it) },
                            onRemoveCoupon = { viewModel.removeSellerCoupon(it) },
                            onBroadcastPromo = { t, m -> viewModel.broadcastSellerPromo(t, m) }
                        )

                        FloatingKoraMessageToast(
                            event = activeMessageBanner,
                            onDismiss = { activeMessageBanner = null },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = if (!sellerUseRail && !sellerImeVisible) 90.dp else 14.dp)
                        )
                    }
                }
            }
            return@KoraTheme
        }

        val navController = rememberNavController()
        val navBackStack by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStack?.destination?.route

        val activeTab = MainTab.entries.find { it.route == currentRoute }
        val showMainNav = activeTab != null

        fun navigateToTab(tab: MainTab) {
            navController.navigate(tab.route) {
                popUpTo(MainTab.HOME.route) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp
            val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (showMainNav && !useRail && !isImeVisible) {
                        KoraBottomBar(
                            currentTab = activeTab ?: MainTab.HOME,
                            cartCount = uiState.totalCartCount,
                            cartPulseTrigger = cartPulse,
                            onSelectTab = ::navigateToTab
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                ) {
                    if (showMainNav && useRail) {
                        KoraNavigationRail(
                            currentTab = activeTab ?: MainTab.HOME,
                            cartCount = uiState.totalCartCount,
                            onSelectTab = ::navigateToTab
                        )
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        OfflineBanner(
                            visible = uiState.demoSettings.isOffline,
                            onReconnect = { viewModel.retryConnection() }
                        )

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            NavHost(
                                navController = navController,
                                startDestination = MainTab.HOME.route
                            ) {
                                composable(MainTab.HOME.route) {
                                    HomeScreen(
                                        uiState = uiState,
                                        onOpenSearch = { navController.navigate(KoraRoutes.SEARCH) },
                                        onOpenNotifications = { navController.navigate(KoraRoutes.NOTIFICATIONS) },
                                        onOpenProfile = { navigateToTab(MainTab.PROFILE) },
                                        onOpenExploreWithCategory = { catId ->
                                            viewModel.updateFilter {
                                                it.copy(categoryId = catId, subcategory = null, brand = null)
                                            }
                                            navigateToTab(MainTab.EXPLORE)
                                        },
                                        onOpenExploreWithBrand = { brandName ->
                                            viewModel.updateFilter {
                                                it.copy(brand = brandName, categoryId = null, subcategory = null)
                                            }
                                            navigateToTab(MainTab.EXPLORE)
                                        },
                                        onOpenProduct = { pid -> navController.navigate(KoraRoutes.product(pid)) },
                                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                                        onQuickAddToCart = { viewModel.addToCart(it) },
                                        onSelectDefaultAddress = { viewModel.setDefaultAddress(it) },
                                        onOpenAddressManager = { navController.navigate(KoraRoutes.ADDRESSES) },
                                        onRetryServer = { viewModel.retryConnection() }
                                    )
                                }

                                composable(MainTab.EXPLORE.route) {
                                    ExploreScreen(
                                        uiState = uiState,
                                        onOpenSearch = { navController.navigate(KoraRoutes.SEARCH) },
                                        onUpdateFilter = { viewModel.updateFilter(it) },
                                        onResetFilters = { viewModel.resetFilters() },
                                        onToggleViewMode = { viewModel.toggleExplorerViewMode() },
                                        onOpenProduct = { pid -> navController.navigate(KoraRoutes.product(pid)) },
                                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                                        onQuickAdd = { viewModel.addToCart(it) },
                                        onRetryServer = { viewModel.retryConnection() }
                                    )
                                }

                                composable(MainTab.FAVORITES.route) {
                                    FavoritesScreen(
                                        uiState = uiState,
                                        onOpenProduct = { pid -> navController.navigate(KoraRoutes.product(pid)) },
                                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                                        onQuickAdd = { viewModel.addToCart(it) },
                                        onExploreCatalog = { navigateToTab(MainTab.EXPLORE) }
                                    )
                                }

                                composable(MainTab.CART.route) {
                                    CartScreen(
                                        uiState = uiState,
                                        onOpenProduct = { pid -> navController.navigate(KoraRoutes.product(pid)) },
                                        onUpdateQuantity = { id, qty, max -> viewModel.updateCartQuantity(id, qty, max) },
                                        onUpdateVariant = { id, vId -> viewModel.updateCartVariant(id, vId) },
                                        onRemoveCartItem = { viewModel.removeCartItem(it) },
                                        onSaveForLater = { viewModel.saveCartItemForLater(it) },
                                        onMoveSavedToCart = { viewModel.moveSavedToCart(it) },
                                        onRemoveSaved = { viewModel.removeSavedItem(it) },
                                        onApplyCoupon = { viewModel.applyCoupon(it) },
                                        onClearCoupon = { viewModel.clearCoupon() },
                                        onContinueShopping = { navigateToTab(MainTab.EXPLORE) },
                                        onProceedCheckout = {
                                            viewModel.startCheckout()
                                            navController.navigate(KoraRoutes.CHECKOUT)
                                        }
                                    )
                                }

                                composable(MainTab.PROFILE.route) {
                                    ProfileScreen(
                                        uiState = uiState,
                                        onUpdateProfile = { n, e, p -> viewModel.updateProfile(n, e, p) },
                                        onUpdateAvatar = { viewModel.updateAvatarUri(it) },
                                        onOpenOrders = { navController.navigate(KoraRoutes.ORDERS) },
                                        onOpenAddresses = { navController.navigate(KoraRoutes.ADDRESSES) },
                                        onOpenPaymentMethods = { navController.navigate(KoraRoutes.PAYMENT_METHODS) },
                                        onOpenFavorites = { navigateToTab(MainTab.FAVORITES) },
                                        onOpenNotifications = { navController.navigate(KoraRoutes.NOTIFICATIONS) },
                                        onOpenCoupons = { navController.navigate(KoraRoutes.COUPONS) },
                                        onOpenHelp = { navController.navigate(KoraRoutes.HELP) },
                                        onOpenTerms = { navController.navigate(KoraRoutes.TERMS) },
                                        onOpenPrivacy = { navController.navigate(KoraRoutes.PRIVACY) },
                                        onChangeTheme = { viewModel.setThemeMode(it) },
                                        onUpdateDemoSettings = { viewModel.updateDemoSettings(it) },
                                        onResetDemoData = { viewModel.resetAllDemoData() },
                                        onSwitchToSeller = { viewModel.switchUserRole(UserRole.SELLER) },
                                        onSignOut = { viewModel.signOut() }
                                    )
                                }

                                composable(KoraRoutes.SEARCH) {
                                    SearchScreen(
                                        uiState = uiState,
                                        searchProvider = { viewModel.searchProducts(it) },
                                        onQueryChange = { viewModel.updateSearchQuery(it) },
                                        onCommitSearch = { viewModel.commitSearch(it) },
                                        onDeleteHistory = { viewModel.deleteSearchHistory(it) },
                                        onClearHistory = { viewModel.clearSearchHistory() },
                                        onOpenProduct = { pid -> navController.navigate(KoraRoutes.product(pid)) },
                                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                                        onQuickAdd = { viewModel.addToCart(it) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(
                                    route = KoraRoutes.PRODUCT,
                                    arguments = listOf(navArgument("productId") { type = NavType.StringType })
                                ) { entry ->
                                    val productId = entry.arguments?.getString("productId") ?: return@composable
                                    val product = viewModel.getProduct(productId) ?: return@composable
                                    ProductDetailScreen(
                                        product = product,
                                        isFavorite = product.id in uiState.favoriteIds,
                                        favoriteIds = uiState.favoriteIds,
                                        onBack = { navController.popBackStack() },
                                        onRecordView = { viewModel.recordProductView(it) },
                                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                                        onAddToCart = { pid, vid -> viewModel.addToCart(pid, vid, 1) },
                                        onBuyNow = { pid, vid ->
                                            viewModel.addToCart(pid, vid, 1)
                                            viewModel.startCheckout()
                                            navController.navigate(KoraRoutes.CHECKOUT)
                                        },
                                        onOpenProduct = { pid -> navController.navigate(KoraRoutes.product(pid)) },
                                        onSubmitReview = { rating, comment ->
                                            viewModel.addProductReview(product.id, rating, comment)
                                        },
                                        onNotifyRestock = { prodName ->
                                            viewModel.toggleFavorite(product.id)
                                        }
                                    )
                                }

                                composable(KoraRoutes.CHECKOUT) {
                                    CheckoutScreen(
                                        uiState = uiState,
                                        onUpdateDraft = { viewModel.updateCheckoutDraft(it) },
                                        onSaveNewAddress = { viewModel.saveAddress(it) },
                                        onConfirmOrder = { viewModel.confirmOrder() },
                                        onTrackOrder = { orderId ->
                                            viewModel.clearCompletedOrder()
                                            navController.navigate(KoraRoutes.orderTracking(orderId)) {
                                                popUpTo(MainTab.HOME.route)
                                            }
                                        },
                                        onDoneBackHome = {
                                            viewModel.clearCompletedOrder()
                                            navController.popBackStack(MainTab.HOME.route, inclusive = false)
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(KoraRoutes.ORDERS) {
                                    OrdersListScreen(
                                        orders = uiState.orders,
                                        onBack = { navController.popBackStack() },
                                        onOpenOrder = { oid -> navController.navigate(KoraRoutes.orderTracking(oid)) }
                                    )
                                }

                                composable(
                                    route = KoraRoutes.ORDER_TRACKING,
                                    arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                                ) { entry ->
                                    val orderId = entry.arguments?.getString("orderId") ?: return@composable
                                    val order = uiState.orders.find { it.id == orderId } ?: return@composable
                                    OrderTrackingScreen(
                                        order = order,
                                        showSellerDemoControls = uiState.demoSettings.isSellerControlsVisible,
                                        onBack = { navController.popBackStack() },
                                        onAdvanceSellerStatus = { viewModel.advanceOrderStatusDemo(it) },
                                        onRetryPayment = { id, type, detail -> viewModel.retryOrderPayment(id, type, detail) },
                                        onCancelOrReturnOrder = { id, isReturn -> viewModel.cancelOrReturnOrder(id, isReturn) }
                                    )
                                }

                                composable(KoraRoutes.NOTIFICATIONS) {
                                    NotificationsScreen(
                                        uiState = uiState,
                                        onBack = { navController.popBackStack() },
                                        onMarkRead = { viewModel.markNotificationRead(it) },
                                        onMarkAllRead = { viewModel.markAllNotificationsRead() },
                                        onUpdatePrefs = { viewModel.updateNotificationPrefs(it) },
                                        onOpenOrder = { oid -> navController.navigate(KoraRoutes.orderTracking(oid)) },
                                        onOpenProduct = { pid -> navController.navigate(KoraRoutes.product(pid)) }
                                    )
                                }

                                composable(KoraRoutes.ADDRESSES) {
                                    SavedAddressesScreen(
                                        uiState = uiState,
                                        onBack = { navController.popBackStack() },
                                        onSaveAddress = { viewModel.saveAddress(it) },
                                        onSetDefault = { viewModel.setDefaultAddress(it) },
                                        onDeleteAddress = { viewModel.deleteAddress(it) }
                                    )
                                }

                                composable(KoraRoutes.PAYMENT_METHODS) {
                                    PaymentMethodsScreen(
                                        uiState = uiState,
                                        onBack = { navController.popBackStack() },
                                        onSaveMethod = { viewModel.savePaymentMethod(it) },
                                        onSetDefault = { viewModel.setDefaultPayment(it) },
                                        onDeleteMethod = { viewModel.deletePaymentMethod(it) }
                                    )
                                }

                                composable(KoraRoutes.COUPONS) {
                                    CouponsScreen(
                                        coupons = uiState.coupons,
                                        activeCouponCode = uiState.cartPricing.activeCoupon?.code,
                                        onApplyCoupon = { code ->
                                            viewModel.applyCoupon(code)
                                            navigateToTab(MainTab.CART)
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(KoraRoutes.HELP) {
                                    HelpFaqScreen(onBack = { navController.popBackStack() })
                                }

                                composable(KoraRoutes.TERMS) {
                                    LegalDocumentScreen(
                                        title = "Términos y condiciones",
                                        body = CatalogSeed.TERMS_TEXT,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(KoraRoutes.PRIVACY) {
                                    LegalDocumentScreen(
                                        title = "Política de privacidad",
                                        body = CatalogSeed.PRIVACY_TEXT,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }

                            FloatingCartAddedToast(
                                event = activeCartBanner,
                                onViewCart = {
                                    activeCartBanner = null
                                    if (currentRoute != MainTab.CART.route) {
                                        navigateToTab(MainTab.CART)
                                    }
                                },
                                onDismiss = { activeCartBanner = null },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = if (currentRoute == KoraRoutes.PRODUCT) 88.dp else 8.dp)
                            )

                            FloatingKoraMessageToast(
                                event = activeMessageBanner,
                                onDismiss = { activeMessageBanner = null },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = if (currentRoute == KoraRoutes.PRODUCT) 88.dp else 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
