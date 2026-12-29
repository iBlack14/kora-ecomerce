package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CatalogSeed
import com.example.data.local.KoraDatabase
import com.example.data.local.KoraRepository
import com.example.data.local.PreferencesManager
import com.example.model.Address
import com.example.model.CartItem
import com.example.model.CatalogFilter
import com.example.model.Coupon
import com.example.model.DeliveryType
import com.example.model.DemoSimulationSettings
import com.example.model.NotificationItem
import com.example.model.NotificationPreferences
import com.example.model.Order
import com.example.model.PaymentMethodInfo
import com.example.model.PaymentType
import com.example.model.PaymentVerificationStatus
import com.example.model.Product
import com.example.model.ProductReview
import com.example.model.ProductVisualType
import com.example.model.SavedForLaterItem
import com.example.model.SortOption
import com.example.model.ThemeMode
import com.example.model.UserRole
import com.example.model.UserSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CartPricingSummary(
    val subtotal: Double = 0.0,
    val itemSavings: Double = 0.0,
    val couponDiscount: Double = 0.0,
    val deliveryFee: Double = 0.0,
    val total: Double = 0.0,
    val activeCoupon: Coupon? = null
)

data class CheckoutDraft(
    val stepIndex: Int = 0, // 0: Address, 1: Delivery, 2: Payment, 3: Confirm
    val selectedAddressId: String? = null,
    val deliveryType: DeliveryType = DeliveryType.HOME_EXPRESS,
    val selectedPaymentType: PaymentType = PaymentType.YAPE,
    val yapeOrPlinCode: String = "482910",
    val cardHolder: String = "Mateo Paredes",
    val cardNumber: String = "4532 8910 3320 4829",
    val cardExpiry: String = "09/28",
    val cardCvv: String = "742",
    val transferReference: String = "BCP-991204",
    val simulatePaymentOutcome: PaymentVerificationStatus = PaymentVerificationStatus.VERIFIED,
    val isSubmitting: Boolean = false,
    val completedOrder: Order? = null
)

data class StoreUiState(
    val isInitialLoading: Boolean = true,
    val session: UserSession = UserSession(),
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val demoSettings: DemoSimulationSettings = DemoSimulationSettings(),
    val notificationPrefs: NotificationPreferences = NotificationPreferences(),
    val cartItems: List<CartItem> = emptyList(),
    val savedItems: List<SavedForLaterItem> = emptyList(),
    val cartPricing: CartPricingSummary = CartPricingSummary(),
    val favoriteIds: Set<String> = emptySet(),
    val recentlyViewed: List<Product> = emptyList(),
    val searchHistory: List<String> = emptyList(),
    val addresses: List<Address> = emptyList(),
    val paymentMethods: List<PaymentMethodInfo> = emptyList(),
    val orders: List<Order> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val products: List<Product> = CatalogSeed.products,
    val coupons: List<Coupon> = CatalogSeed.coupons,
    val catalogFilter: CatalogFilter = CatalogFilter(),
    val searchQuery: String = "",
    val isExplorerGrid: Boolean = true,
    val customReviews: Map<String, List<ProductReview>> = emptyMap(),
    val checkoutDraft: CheckoutDraft = CheckoutDraft()
) {
    val totalCartCount: Int get() = cartItems.sumOf { it.quantity }
    val unreadNotificationsCount: Int get() = notifications.count { !it.isRead }
    val defaultAddress: Address? get() = addresses.firstOrNull { it.isDefault } ?: addresses.firstOrNull()

    val filteredProducts: List<Product>
        get() {
            val base = products.filter { p ->
                val catOk = catalogFilter.categoryId == null || p.categoryId == catalogFilter.categoryId
                val subOk = catalogFilter.subcategory == null || p.subcategory == catalogFilter.subcategory
                val brandOk = catalogFilter.brand == null || p.brand == catalogFilter.brand
                val priceOk = p.price >= catalogFilter.minPrice && p.price <= catalogFilter.maxPrice
                val stockOk = !catalogFilter.onlyInStock || p.isAvailable
                val discOk = !catalogFilter.onlyDiscounted || p.discountPercent > 0
                catOk && subOk && brandOk && priceOk && stockOk && discOk
            }
            return when (catalogFilter.sortOption) {
                SortOption.RELEVANCE -> base
                SortOption.PRICE_ASC -> base.sortedBy { it.price }
                SortOption.PRICE_DESC -> base.sortedByDescending { it.price }
                SortOption.NEWEST -> base.sortedByDescending { "new" in it.tags }
                SortOption.TOP_RATED -> base.sortedByDescending { it.rating }
            }
        }
}

sealed interface StoreEvent {
    data class ShowMessage(
        val message: String,
        val isError: Boolean = false,
        val triggerId: Long = System.nanoTime()
    ) : StoreEvent
    data class CartAddedBanner(
        val productId: String,
        val productName: String,
        val imageRes: Int,
        val triggerId: Long = System.nanoTime()
    ) : StoreEvent
}

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = KoraRepository(
        dao = KoraDatabase.getInstance(application).koraDao(),
        prefs = PreferencesManager(application)
    )

    private val _isInitialLoading = MutableStateFlow(true)
    private val _catalogFilter = MutableStateFlow(CatalogFilter())
    private val _searchQuery = MutableStateFlow("")
    private val _isExplorerGrid = MutableStateFlow(true)
    private val _customReviews = MutableStateFlow<Map<String, List<ProductReview>>>(emptyMap())
    private val _checkoutDraft = MutableStateFlow(CheckoutDraft())

    private val _events = MutableSharedFlow<StoreEvent>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    private data class CoreFlows(
        val session: UserSession,
        val themeMode: ThemeMode,
        val demo: DemoSimulationSettings,
        val notifPrefs: NotificationPreferences,
        val couponCode: String?
    )

    private data class UserCollections(
        val cart: List<CartItem>,
        val saved: List<SavedForLaterItem>,
        val favIds: Set<String>,
        val recent: List<Product>,
        val history: List<String>
    )

    private data class AccountRecords(
        val addresses: List<Address>,
        val payments: List<PaymentMethodInfo>,
        val orders: List<Order>,
        val notifications: List<NotificationItem>
    )

    private val coreFlow = combine(
        repository.userSession,
        repository.themeMode,
        repository.demoSettings,
        repository.notificationPreferences,
        repository.activeCouponCode
    ) { session, theme, demo, notifPrefs, coupon ->
        CoreFlows(session, theme, demo, notifPrefs, coupon)
    }

    private val collectionsFlow = combine(
        repository.cartItems,
        repository.savedForLaterItems,
        repository.favoriteIds,
        repository.recentlyViewedProducts,
        repository.searchHistory
    ) { cart, saved, favs, recent, history ->
        UserCollections(cart, saved, favs, recent, history)
    }

    private val recordsFlow = combine(
        repository.addresses,
        repository.paymentMethods,
        repository.orders,
        repository.notifications
    ) { addrs, pays, orders, notifs ->
        AccountRecords(addrs, pays, orders, notifs)
    }

    private val localUiFlow = combine(
        _isInitialLoading,
        _catalogFilter,
        _searchQuery,
        _isExplorerGrid,
        _customReviews,
        _checkoutDraft
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        LocalUiParams(
            isLoading = arr[0] as Boolean,
            filter = arr[1] as CatalogFilter,
            query = arr[2] as String,
            isGrid = arr[3] as Boolean,
            reviews = arr[4] as Map<String, List<ProductReview>>,
            draft = arr[5] as CheckoutDraft
        )
    }

    private data class LocalUiParams(
        val isLoading: Boolean,
        val filter: CatalogFilter,
        val query: String,
        val isGrid: Boolean,
        val reviews: Map<String, List<ProductReview>>,
        val draft: CheckoutDraft
    )

    private val catalogFlow = combine(
        repository.products,
        repository.coupons
    ) { products, coupons ->
        products to coupons
    }

    val uiState: StateFlow<StoreUiState> = combine(
        coreFlow,
        collectionsFlow,
        recordsFlow,
        localUiFlow,
        catalogFlow
    ) { core, col, rec, local, cat ->
        val pricing = computeCartPricing(col.cart, core.couponCode, local.draft.deliveryType)
        StoreUiState(
            isInitialLoading = local.isLoading,
            session = core.session,
            themeMode = core.themeMode,
            demoSettings = core.demo,
            notificationPrefs = core.notifPrefs,
            cartItems = col.cart,
            savedItems = col.saved,
            cartPricing = pricing,
            favoriteIds = col.favIds,
            recentlyViewed = col.recent,
            searchHistory = col.history,
            addresses = rec.addresses,
            paymentMethods = rec.payments,
            orders = rec.orders,
            notifications = rec.notifications,
            products = cat.first,
            coupons = cat.second,
            catalogFilter = local.filter,
            searchQuery = local.query,
            isExplorerGrid = local.isGrid,
            customReviews = local.reviews,
            checkoutDraft = local.draft
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StoreUiState()
    )

    init {
        viewModelScope.launch {
            repository.seedDemoDataIfEmpty()
            delay(450) // Brief studio shimmer reveal on launch
            _isInitialLoading.value = false
        }
    }

    fun getProduct(productId: String): Product? {
        val base = repository.getProduct(productId) ?: return null
        val extra = _customReviews.value[productId].orEmpty()
        return if (extra.isEmpty()) base else base.copy(
            reviews = extra + base.reviews,
            reviewCount = base.reviewCount + extra.size
        )
    }

    fun searchProducts(query: String): KoraRepository.SearchResult = repository.searchProducts(query)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun commitSearch(query: String) {
        val cleaned = query.trim()
        if (cleaned.isNotEmpty()) {
            viewModelScope.launch { repository.addSearchQuery(cleaned) }
        }
    }

    fun deleteSearchHistory(query: String) {
        viewModelScope.launch { repository.deleteSearchQuery(query) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { repository.clearSearchHistory() }
    }

    fun updateFilter(transform: (CatalogFilter) -> CatalogFilter) {
        _catalogFilter.update(transform)
    }

    fun resetFilters() {
        _catalogFilter.value = CatalogFilter()
    }

    fun toggleExplorerViewMode() {
        _isExplorerGrid.update { !it }
    }

    fun recordProductView(productId: String) {
        viewModelScope.launch { repository.recordProductView(productId) }
    }

    fun addProductReview(productId: String, rating: Float, comment: String) {
        val author = uiState.value.session.fullName.ifBlank { "Cliente Kora" }
        val newReview = ProductReview(
            id = "rev_${System.currentTimeMillis()}",
            author = author,
            rating = rating,
            dateLabel = "Hoy",
            comment = comment.trim()
        )
        _customReviews.update { current ->
            val existing = current[productId].orEmpty()
            current + (productId to (listOf(newReview) + existing))
        }
        emitMessage("Gracias por tu reseña verificada.")
    }

    fun addToCart(productId: String, variantId: String? = null, quantity: Int = 1) {
        viewModelScope.launch {
            val product = repository.getProduct(productId) ?: return@launch
            val chosenVariant = variantId
                ?: product.variants.firstOrNull { it.stock > 0 }?.id
                ?: product.variants.firstOrNull()?.id
                ?: return@launch

            val result = repository.addToCart(productId, chosenVariant, quantity)
            result.onSuccess {
                _events.tryEmit(
                    StoreEvent.CartAddedBanner(
                        productId = product.id,
                        productName = product.name,
                        imageRes = product.primaryImageRes,
                        triggerId = System.nanoTime()
                    )
                )
            }.onFailure { err ->
                emitMessage(err.message ?: "No se pudo añadir el producto", isError = true)
            }
        }
    }

    fun updateCartQuantity(itemId: Long, newQty: Int, maxStock: Int) {
        viewModelScope.launch { repository.updateCartQuantity(itemId, newQty, maxStock) }
    }

    fun updateCartVariant(itemId: Long, newVariantId: String) {
        viewModelScope.launch { repository.updateCartVariant(itemId, newVariantId) }
    }

    fun removeCartItem(itemId: Long) {
        viewModelScope.launch {
            repository.removeCartItem(itemId)
            emitMessage("Producto eliminado del carrito")
        }
    }

    fun saveCartItemForLater(item: CartItem) {
        viewModelScope.launch {
            repository.saveItemForLater(item)
            emitMessage("${item.product.name} guardado para después")
        }
    }

    fun moveSavedToCart(savedItem: SavedForLaterItem) {
        viewModelScope.launch {
            val res = repository.moveSavedItemToCart(savedItem)
            res.onSuccess {
                _events.tryEmit(
                    StoreEvent.CartAddedBanner(
                        productId = savedItem.product.id,
                        productName = savedItem.product.name,
                        imageRes = savedItem.product.primaryImageRes,
                        triggerId = System.nanoTime()
                    )
                )
            }.onFailure { err ->
                emitMessage(err.message ?: "Producto sin stock", isError = true)
            }
        }
    }

    fun removeSavedItem(id: Long) {
        viewModelScope.launch { repository.removeSavedItem(id) }
    }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            val isFav = productId in uiState.value.favoriteIds
            repository.toggleFavorite(productId, isFav)
            emitMessage(if (isFav) "Quitado de favoritos" else "Guardado en favoritos")
        }
    }

    fun applyCoupon(code: String) {
        viewModelScope.launch {
            val res = repository.applyCoupon(code)
            res.onSuccess { coupon ->
                emitMessage("Cupón ${coupon.code} aplicado: ${coupon.title}")
            }.onFailure { err ->
                emitMessage(err.message ?: "Cupón no válido", isError = true)
            }
        }
    }

    fun clearCoupon() {
        viewModelScope.launch {
            repository.clearCoupon()
            emitMessage("Cupón retirado")
        }
    }

    // Checkout Flow
    fun startCheckout(directOrderDelivery: DeliveryType? = null) {
        val defaultAddrId = uiState.value.defaultAddress?.id
        _checkoutDraft.value = CheckoutDraft(
            stepIndex = 0,
            selectedAddressId = defaultAddrId,
            deliveryType = directOrderDelivery ?: DeliveryType.HOME_EXPRESS
        )
    }

    fun updateCheckoutDraft(transform: (CheckoutDraft) -> CheckoutDraft) {
        _checkoutDraft.update(transform)
    }

    fun confirmOrder() {
        val state = uiState.value
        val draft = state.checkoutDraft
        if (state.demoSettings.isOffline) {
            emitMessage("Sin conexión a internet. Reconecta para confirmar tu compra.", isError = true)
            return
        }
        if (state.demoSettings.isServerError) {
            emitMessage("Error temporal del servidor de pagos. Intenta nuevamente.", isError = true)
            return
        }
        if (state.cartItems.isEmpty()) {
            emitMessage("Tu carrito está vacío.", isError = true)
            return
        }

        val chosenAddress = state.addresses.find { it.id == draft.selectedAddressId }
            ?: state.defaultAddress
            ?: Address("tmp", "Lima", state.session.fullName, state.session.phone, "Av. Larco 840", "Miraflores", "Sin referencia", isDefault = true)

        val pricing = computeCartPricing(state.cartItems, state.cartPricing.activeCoupon?.code, draft.deliveryType)

        val effectivePaymentStatus = when {
            draft.simulatePaymentOutcome == PaymentVerificationStatus.REJECTED -> PaymentVerificationStatus.REJECTED
            draft.selectedPaymentType == PaymentType.TRANSFER -> PaymentVerificationStatus.PENDING
            draft.simulatePaymentOutcome == PaymentVerificationStatus.PENDING -> PaymentVerificationStatus.PENDING
            else -> PaymentVerificationStatus.VERIFIED
        }

        val paymentDetail = when (draft.selectedPaymentType) {
            PaymentType.YAPE -> "Yape • Cód. ${draft.yapeOrPlinCode}"
            PaymentType.PLIN -> "Plin • Cód. ${draft.yapeOrPlinCode}"
            PaymentType.CARD -> "Tarjeta •••• ${draft.cardNumber.takeLast(4).ifBlank { "4829" }}"
            PaymentType.TRANSFER -> "Transferencia • Ref. ${draft.transferReference}"
        }

        viewModelScope.launch {
            _checkoutDraft.update { it.copy(isSubmitting = true) }
            delay(750)
            val createdOrder = repository.placeOrder(
                items = state.cartItems,
                subtotal = pricing.subtotal,
                discount = pricing.itemSavings + pricing.couponDiscount,
                deliveryFee = pricing.deliveryFee,
                total = pricing.total,
                address = chosenAddress,
                deliveryType = draft.deliveryType,
                paymentType = draft.selectedPaymentType,
                paymentDetail = paymentDetail,
                paymentVerificationStatus = effectivePaymentStatus
            )
            _checkoutDraft.update { it.copy(isSubmitting = false, completedOrder = createdOrder) }
        }
    }

    fun clearCompletedOrder() {
        _checkoutDraft.update { it.copy(completedOrder = null) }
    }

    // Order Actions & Seller Demo
    fun advanceOrderStatusDemo(orderId: String) {
        viewModelScope.launch {
            repository.advanceOrderStatusForSellerDemo(orderId)
            emitMessage("Estado del pedido actualizado (Demo Vendedor)")
        }
    }

    fun retryOrderPayment(orderId: String, type: PaymentType, detail: String) {
        viewModelScope.launch {
            repository.retryOrderPayment(orderId, type, detail)
            emitMessage("Pago verificado correctamente")
        }
    }

    fun cancelOrReturnOrder(orderId: String, isReturn: Boolean) {
        viewModelScope.launch {
            repository.cancelOrReturnOrder(orderId, isReturn)
            emitMessage(if (isReturn) "Devolución solicitada con éxito" else "Pedido cancelado")
        }
    }

    // Addresses & Payments
    fun saveAddress(address: Address) {
        viewModelScope.launch {
            repository.saveAddress(address)
            emitMessage("Dirección guardada")
        }
    }

    fun setDefaultAddress(id: String) {
        viewModelScope.launch { repository.setDefaultAddress(id) }
    }

    fun deleteAddress(id: String) {
        viewModelScope.launch {
            repository.deleteAddress(id)
            emitMessage("Dirección eliminada")
        }
    }

    fun savePaymentMethod(method: PaymentMethodInfo) {
        viewModelScope.launch {
            repository.savePaymentMethod(method)
            emitMessage("Método de pago guardado")
        }
    }

    fun setDefaultPayment(id: String) {
        viewModelScope.launch { repository.setDefaultPayment(id) }
    }

    fun deletePaymentMethod(id: String) {
        viewModelScope.launch {
            repository.deletePaymentMethod(id)
            emitMessage("Método de pago eliminado")
        }
    }

    // Notifications
    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
            emitMessage("Todas las notificaciones marcadas como leídas")
        }
    }

    fun updateNotificationPrefs(prefs: NotificationPreferences) {
        viewModelScope.launch { repository.updateNotificationPrefs(prefs) }
    }

    // Auth, Roles & Profile
    fun continueAsGuest() {
        viewModelScope.launch { repository.completeOnboardingAsGuest() }
    }

    fun enterAsSeller() {
        viewModelScope.launch {
            repository.enterAsSeller()
            emitMessage("¡Bienvenido al Panel de Vendedor Kora!")
        }
    }

    fun switchUserRole(role: UserRole) {
        viewModelScope.launch {
            repository.switchUserRole(role)
            emitMessage(
                if (role == UserRole.SELLER) "¡Vista Vendedor activada!"
                else "¡Vista Comprador activada!"
            )
        }
    }

    fun signIn(email: String, name: String = "Mateo Paredes") {
        viewModelScope.launch {
            repository.signInDemoUser(name = name, email = email, phone = "+51 987 654 321", verified = true)
            emitMessage("¡Hola de nuevo, $name!")
        }
    }

    fun registerAccount(name: String, email: String, phone: String) {
        viewModelScope.launch {
            repository.signInDemoUser(name = name, email = email, phone = phone, verified = false)
            emitMessage("¡Cuenta creada! Verifica tu código para activar beneficios.")
        }
    }

    fun verifyAccountCode() {
        viewModelScope.launch {
            repository.verifyAccount()
            emitMessage("¡Cuenta verificada con éxito!")
        }
    }

    fun updateProfile(name: String, email: String, phone: String) {
        viewModelScope.launch {
            repository.updateProfile(name, email, phone)
            emitMessage("¡Datos personales actualizados!")
        }
    }

    fun updateAvatarUri(uri: String?) {
        viewModelScope.launch {
            repository.updateAvatarUri(uri)
            emitMessage("¡Foto de perfil actualizada!")
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
        }
    }

    // Seller Store Operations
    fun updateProductPriceAndStock(
        productId: String,
        newPrice: Double,
        newOriginalPrice: Double?,
        variantStocks: Map<String, Int>
    ) {
        repository.updateProductPriceAndStock(productId, newPrice, newOriginalPrice, variantStocks)
        emitMessage("¡Producto actualizado en catálogo!")
    }

    fun quickRestockProduct(productId: String, amount: Int = 5) {
        repository.quickRestockProduct(productId, amount)
        emitMessage("¡+$amount unidades añadidas al stock!")
    }

    fun addSellerProduct(
        name: String,
        subtitle: String,
        brand: String,
        categoryId: String,
        subcategory: String,
        price: Double,
        originalPrice: Double?,
        initialStock: Int,
        description: String,
        visualType: ProductVisualType
    ) {
        val created = repository.addSellerProduct(
            name = name,
            subtitle = subtitle,
            brand = brand,
            categoryId = categoryId,
            subcategory = subcategory,
            price = price,
            originalPrice = originalPrice,
            initialStock = initialStock,
            description = description,
            visualType = visualType
        )
        emitMessage("¡${created.name} publicado en la tienda!")
    }

    fun addSellerCoupon(coupon: Coupon) {
        repository.addSellerCoupon(coupon)
        emitMessage("¡Cupón ${coupon.code} creado y activo para clientes!")
    }

    fun removeSellerCoupon(code: String) {
        repository.removeSellerCoupon(code)
        emitMessage("Cupón $code eliminado")
    }

    fun approvePendingOrderPayment(orderId: String) {
        viewModelScope.launch {
            repository.approvePendingOrderPayment(orderId)
            emitMessage("¡Pago verificado y pedido confirmado!")
        }
    }

    fun assignCourierAndShip(orderId: String, courierName: String) {
        viewModelScope.launch {
            repository.assignCourierAndShip(orderId, courierName)
            emitMessage("¡Repartidor asignado: pedido en camino!")
        }
    }

    fun broadcastSellerPromo(title: String, message: String) {
        viewModelScope.launch {
            repository.broadcastSellerPromoNotification(title, message)
            emitMessage("¡Aviso enviado a los compradores!")
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun updateDemoSettings(settings: DemoSimulationSettings) {
        viewModelScope.launch { repository.updateDemoSettings(settings) }
    }

    fun retryConnection() {
        viewModelScope.launch {
            val current = uiState.value.demoSettings
            repository.updateDemoSettings(current.copy(isOffline = false, isServerError = false))
            emitMessage("Conexión restablecida")
        }
    }

    fun resetAllDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            emitMessage("Datos demo restaurados")
        }
    }

    private fun emitMessage(msg: String, isError: Boolean = false) {
        _events.tryEmit(StoreEvent.ShowMessage(msg, isError))
    }

    private fun computeCartPricing(
        items: List<CartItem>,
        couponCode: String?,
        deliveryType: DeliveryType
    ): CartPricingSummary {
        if (items.isEmpty()) return CartPricingSummary()
        val rawOriginal = items.sumOf { it.originalLineTotal }
        val subtotal = items.sumOf { it.lineTotal }
        val itemSavings = (rawOriginal - subtotal).coerceAtLeast(0.0)
        val coupon = couponCode?.let { repository.findCoupon(it) }

        var couponDiscount = 0.0
        var freeShipByCoupon = false
        if (coupon != null && subtotal >= coupon.minSubtotal) {
            if (coupon.discountPercent > 0) {
                couponDiscount += subtotal * (coupon.discountPercent / 100.0)
            }
            if (coupon.flatDiscount > 0.0) {
                couponDiscount += coupon.flatDiscount
            }
            freeShipByCoupon = coupon.freeShipping
        }
        couponDiscount = couponDiscount.coerceAtMost(subtotal)

        val baseDeliveryFee = when {
            deliveryType == DeliveryType.STORE_PICKUP -> 0.0
            deliveryType == DeliveryType.HOME_STANDARD -> 0.0
            freeShipByCoupon -> 0.0
            subtotal >= 500.0 -> 0.0 // Free express shipping on orders >= S/ 500
            else -> deliveryType.fee
        }
        val total = (subtotal - couponDiscount + baseDeliveryFee).coerceAtLeast(0.0)

        return CartPricingSummary(
            subtotal = subtotal,
            itemSavings = itemSavings,
            couponDiscount = couponDiscount,
            deliveryFee = baseDeliveryFee,
            total = total,
            activeCoupon = coupon
        )
    }
}
