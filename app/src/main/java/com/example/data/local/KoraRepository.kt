package com.example.data.local

import com.example.model.Address
import com.example.model.CartItem
import com.example.model.CatalogFilter
import com.example.model.Coupon
import com.example.model.DeliveryType
import com.example.model.DemoSimulationSettings
import com.example.model.NotificationCategory
import com.example.model.NotificationItem
import com.example.model.NotificationPreferences
import com.example.model.Order
import com.example.model.OrderItemSnapshot
import com.example.model.OrderStatus
import com.example.model.OrderTimelineEntry
import com.example.model.PaymentMethodInfo
import com.example.model.PaymentType
import com.example.model.PaymentVerificationStatus
import com.example.model.Product
import com.example.model.ProductReview
import com.example.model.ProductVisualType
import com.example.model.SavedForLaterItem
import com.example.model.SortOption
import com.example.R
import com.example.model.ProductVariant
import com.example.model.ThemeMode
import com.example.model.UserRole
import com.example.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.min

class KoraRepository(
    private val dao: KoraDao,
    private val prefs: PreferencesManager
) {
    private val _productsFlow = MutableStateFlow(CatalogSeed.products)
    val products: StateFlow<List<Product>> = _productsFlow.asStateFlow()

    private val _couponsFlow = MutableStateFlow(CatalogSeed.coupons)
    val coupons: StateFlow<List<Coupon>> = _couponsFlow.asStateFlow()

    private fun currentProductMap(): Map<String, Product> =
        _productsFlow.value.associateBy { it.id }

    val userSession: Flow<UserSession> = prefs.userSession
    val themeMode: Flow<ThemeMode> = prefs.themeMode
    val activeCouponCode: Flow<String?> = prefs.activeCouponCode
    val notificationPreferences: Flow<NotificationPreferences> = prefs.notificationPreferences
    val demoSettings: Flow<DemoSimulationSettings> = prefs.demoSettings

    val cartItems: Flow<List<CartItem>> = combine(dao.observeCart(), _productsFlow) { entities, productList ->
        val byId = productList.associateBy { it.id }
        entities.mapNotNull { entity ->
            val product = byId[entity.productId] ?: return@mapNotNull null
            val variant = product.variants.find { it.id == entity.variantId }
                ?: product.variants.firstOrNull()
                ?: return@mapNotNull null
            CartItem(
                id = entity.id,
                product = product,
                variant = variant,
                quantity = entity.quantity.coerceAtLeast(1)
            )
        }
    }

    val savedForLaterItems: Flow<List<SavedForLaterItem>> = combine(dao.observeSavedItems(), _productsFlow) { entities, productList ->
        val byId = productList.associateBy { it.id }
        entities.mapNotNull { entity ->
            val product = byId[entity.productId] ?: return@mapNotNull null
            val variant = product.variants.find { it.id == entity.variantId }
                ?: product.variants.firstOrNull()
                ?: return@mapNotNull null
            SavedForLaterItem(id = entity.id, product = product, variant = variant)
        }
    }

    val favoriteIds: Flow<Set<String>> = dao.observeFavorites().map { list ->
        list.map { it.productId }.toSet()
    }

    val recentlyViewedProducts: Flow<List<Product>> = combine(dao.observeRecentlyViewed(), _productsFlow) { list, productList ->
        val byId = productList.associateBy { it.id }
        list.mapNotNull { byId[it.productId] }
    }

    val searchHistory: Flow<List<String>> = dao.observeSearchHistory().map { list ->
        list.map { it.query }
    }

    val addresses: Flow<List<Address>> = dao.observeAddresses().map { list ->
        list.map {
            Address(
                id = it.id,
                label = it.label,
                recipientName = it.recipientName,
                phone = it.phone,
                street = it.street,
                district = it.district,
                reference = it.reference,
                latRatio = it.latRatio,
                lngRatio = it.lngRatio,
                isDefault = it.isDefault
            )
        }
    }

    val paymentMethods: Flow<List<PaymentMethodInfo>> = dao.observePaymentMethods().map { list ->
        list.map {
            PaymentMethodInfo(
                id = it.id,
                type = runCatching { PaymentType.valueOf(it.typeName) }.getOrDefault(PaymentType.YAPE),
                label = it.label,
                detail = it.detail,
                isDefault = it.isDefault
            )
        }
    }

    val orders: Flow<List<Order>> = dao.observeOrders().map { list ->
        list.map { it.toDomain() }
    }

    val notifications: Flow<List<NotificationItem>> = dao.observeNotifications().map { list ->
        list.map {
            NotificationItem(
                id = it.id,
                title = it.title,
                message = it.message,
                timestampLabel = it.timestampLabel,
                category = runCatching { NotificationCategory.valueOf(it.categoryName) }
                    .getOrDefault(NotificationCategory.SYSTEM),
                isRead = it.isRead,
                targetOrderId = it.targetOrderId,
                targetProductId = it.targetProductId
            )
        }
    }

    suspend fun seedDemoDataIfEmpty() {
        val currentAddresses = dao.observeAddresses().first()
        val currentOrders = dao.observeOrders().first()
        if (currentAddresses.isNotEmpty() || currentOrders.isNotEmpty()) return

        seedAllDemoData()
    }

    suspend fun resetDemoData() {
        dao.clearCart()
        dao.clearOrders()
        dao.clearAddresses()
        dao.clearPaymentMethods()
        dao.clearNotifications()
        dao.clearSearchHistory()
        prefs.setActiveCoupon(null)
        _productsFlow.value = CatalogSeed.products
        _couponsFlow.value = CatalogSeed.coupons
        seedAllDemoData()
    }

    private suspend fun seedAllDemoData() {
        dao.upsertAddress(
            AddressEntity(
                id = "addr_home",
                label = "Casa — Miraflores",
                recipientName = "Mateo Paredes",
                phone = "+51 987 654 321",
                street = "Av. José Larco 840, Dpto 602",
                district = "Miraflores, Lima",
                reference = "Frente al parque Kennedy, edificio gris con portón negro",
                latRatio = 0.42f,
                lngRatio = 0.56f,
                isDefault = true
            )
        )
        dao.upsertAddress(
            AddressEntity(
                id = "addr_office",
                label = "Oficina — San Isidro",
                recipientName = "Mateo Paredes",
                phone = "+51 987 654 321",
                street = "Calle Las Begonias 475, Piso 8",
                district = "San Isidro, Lima",
                reference = "Torre empresarial, recepción pide DNI",
                latRatio = 0.65f,
                lngRatio = 0.34f,
                isDefault = false
            )
        )

        dao.upsertPaymentMethod(
            PaymentMethodEntity(
                id = "pm_yape",
                typeName = PaymentType.YAPE.name,
                label = "Yape • +51 987 654 321",
                detail = "Aprobación instantánea",
                isDefault = true
            )
        )
        dao.upsertPaymentMethod(
            PaymentMethodEntity(
                id = "pm_card",
                typeName = PaymentType.CARD.name,
                label = "Visa Signature •••• 4829",
                detail = "Expira 09/28",
                isDefault = false
            )
        )
        dao.upsertPaymentMethod(
            PaymentMethodEntity(
                id = "pm_plin",
                typeName = PaymentType.PLIN.name,
                label = "Plin • +51 987 654 321",
                detail = "Interbank / BBVA",
                isDefault = false
            )
        )

        dao.addFavorite(FavoriteEntity("p_studio_one"))
        dao.addFavorite(FavoriteEntity("p_chrono_ti"))

        dao.upsertRecentlyViewed(RecentlyViewedEntity("p_studio_one", System.currentTimeMillis() - 1000))
        dao.upsertRecentlyViewed(RecentlyViewedEntity("p_airpods_pulse", System.currentTimeMillis() - 2000))
        dao.upsertRecentlyViewed(RecentlyViewedEntity("p_mag_stand", System.currentTimeMillis() - 3000))

        dao.upsertSearchHistory(SearchHistoryEntity("Audífonos ANC", System.currentTimeMillis() - 1000))
        dao.upsertSearchHistory(SearchHistoryEntity("Yape", System.currentTimeMillis() - 2000))

        val now = System.currentTimeMillis()
        val demoOrderInTransit = Order(
            id = "ord_demo_1",
            orderNumber = "KR-2026-8419",
            createdAtMillis = now - 3_600_000L,
            createdAtLabel = "Hoy, 11:20 AM",
            items = listOf(
                OrderItemSnapshot(
                    productId = "p_airpods_pulse",
                    productName = "Kora Pulse Buds Pro",
                    brand = "Kora Audio",
                    variantLabel = "Blanco Perla • Estuche Qi2",
                    quantity = 1,
                    unitPrice = 649.0,
                    imageRes = CatalogSeed.products[1].primaryImageRes,
                    visualType = ProductVisualType.EARBUDS
                )
            ),
            subtotal = 649.0,
            discount = 45.0,
            deliveryFee = 0.0,
            total = 604.0,
            addressLabel = "Casa — Miraflores",
            addressStreet = "Av. José Larco 840, Dpto 602, Miraflores",
            addressReference = "Frente al parque Kennedy, edificio gris",
            deliveryType = DeliveryType.HOME_EXPRESS,
            deliveryEta = "Hoy, 2:00 PM - 5:00 PM",
            paymentType = PaymentType.YAPE,
            paymentDetail = "Yape • Operación #839210",
            paymentStatus = PaymentVerificationStatus.VERIFIED,
            status = OrderStatus.IN_TRANSIT,
            courierName = "Luis Mendoza (Kora Express)",
            courierProgress = 0.68f,
            timeline = buildTimelineForStatus(OrderStatus.IN_TRANSIT, PaymentVerificationStatus.VERIFIED)
        )

        val demoOrderDelivered = Order(
            id = "ord_demo_2",
            orderNumber = "KR-2026-7902",
            createdAtMillis = now - 86_400_000L * 4,
            createdAtLabel = "Hace 4 días",
            items = listOf(
                OrderItemSnapshot(
                    productId = "p_mag_stand",
                    productName = "VoltLab MagDock Qi2",
                    brand = "VoltLab",
                    variantLabel = "Titanio Gris • Solo Base",
                    quantity = 1,
                    unitPrice = 289.0,
                    imageRes = CatalogSeed.products[4].primaryImageRes,
                    visualType = ProductVisualType.CHARGER
                )
            ),
            subtotal = 289.0,
            discount = 0.0,
            deliveryFee = 0.0,
            total = 289.0,
            addressLabel = "Oficina — San Isidro",
            addressStreet = "Calle Las Begonias 475, Piso 8",
            addressReference = "Torre empresarial",
            deliveryType = DeliveryType.HOME_STANDARD,
            deliveryEta = "Entregado el martes",
            paymentType = PaymentType.CARD,
            paymentDetail = "Visa •••• 4829",
            paymentStatus = PaymentVerificationStatus.VERIFIED,
            status = OrderStatus.DELIVERED,
            courierName = "Andrea Torres",
            courierProgress = 1.0f,
            timeline = buildTimelineForStatus(OrderStatus.DELIVERED, PaymentVerificationStatus.VERIFIED)
        )

        dao.upsertOrder(demoOrderInTransit.toEntity())
        dao.upsertOrder(demoOrderDelivered.toEntity())

        val notifications = listOf(
            NotificationEntity(
                id = "n1",
                title = "Tu pedido KR-2026-8419 está en camino",
                message = "Luis Mendoza se dirige a Av. José Larco 840. Llega en aprox. 18 min.",
                timestampLabel = "Hace 12 min",
                categoryName = NotificationCategory.ORDERS.name,
                isRead = false,
                targetOrderId = "ord_demo_1",
                targetProductId = null,
                createdAt = now - 60_000L
            ),
            NotificationEntity(
                id = "n2",
                title = "Oferta relámpago: Studio One ANC -16%",
                message = "Llévate los audífonos insignia con S/ 250.00 de ahorro solo por hoy.",
                timestampLabel = "Hace 1 h",
                categoryName = NotificationCategory.PROMOS.name,
                isRead = false,
                targetOrderId = null,
                targetProductId = "p_studio_one",
                createdAt = now - 120_000L
            ),
            NotificationEntity(
                id = "n3",
                title = "Cupón YAPE15 disponible en tu cuenta",
                message = "Obtén S/ 45.00 de descuento en pedidos desde S/ 350.00.",
                timestampLabel = "Hace 3 h",
                categoryName = NotificationCategory.PROMOS.name,
                isRead = false,
                targetOrderId = null,
                targetProductId = null,
                createdAt = now - 240_000L
            ),
            NotificationEntity(
                id = "n4",
                title = "Alerta de reposición: Chrono Titanium",
                message = "Quedan pocas unidades en Titanio Grafito 45 mm.",
                timestampLabel = "Ayer",
                categoryName = NotificationCategory.ALERTS.name,
                isRead = true,
                targetOrderId = null,
                targetProductId = "p_chrono_ti",
                createdAt = now - 360_000L
            ),
            NotificationEntity(
                id = "n5",
                title = "Pago verificado en orden KR-2026-8419",
                message = "Tu pago vía Yape fue validado correctamente. Garantía Kora activa.",
                timestampLabel = "Hoy, 11:22 AM",
                categoryName = NotificationCategory.SYSTEM.name,
                isRead = true,
                targetOrderId = "ord_demo_1",
                targetProductId = null,
                createdAt = now - 480_000L
            )
        )
        notifications.forEach { dao.upsertNotification(it) }
    }

    // Catalog & Smart Search
    fun getProduct(productId: String): Product? = _productsFlow.value.find { it.id == productId }

    fun filterProducts(filter: CatalogFilter, query: String = ""): List<Product> {
        val base = if (query.isBlank()) {
            _productsFlow.value
        } else {
            searchProducts(query).results
        }

        val filtered = base.filter { p ->
            val catOk = filter.categoryId == null || p.categoryId == filter.categoryId
            val subOk = filter.subcategory == null || p.subcategory == filter.subcategory
            val brandOk = filter.brand == null || p.brand == filter.brand
            val priceOk = p.price >= filter.minPrice && p.price <= filter.maxPrice
            val stockOk = !filter.onlyInStock || p.isAvailable
            val discOk = !filter.onlyDiscounted || p.discountPercent > 0
            catOk && subOk && brandOk && priceOk && stockOk && discOk
        }

        return when (filter.sortOption) {
            SortOption.RELEVANCE -> filtered
            SortOption.PRICE_ASC -> filtered.sortedBy { it.price }
            SortOption.PRICE_DESC -> filtered.sortedByDescending { it.price }
            SortOption.NEWEST -> filtered.sortedByDescending { "new" in it.tags }
            SortOption.TOP_RATED -> filtered.sortedByDescending { it.rating }
        }
    }

    data class SearchResult(
        val results: List<Product>,
        val correctedSuggestion: String? = null
    )

    fun searchProducts(rawQuery: String): SearchResult {
        val allProducts = _productsFlow.value
        val q = rawQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) return SearchResult(allProducts)

        val directMatches = allProducts.filter { p ->
            p.name.lowercase(Locale.ROOT).contains(q) ||
                p.subtitle.lowercase(Locale.ROOT).contains(q) ||
                p.brand.lowercase(Locale.ROOT).contains(q) ||
                p.subcategory.lowercase(Locale.ROOT).contains(q) ||
                p.description.lowercase(Locale.ROOT).contains(q)
        }
        if (directMatches.isNotEmpty()) {
            return SearchResult(directMatches)
        }

        // Typo-tolerant fallback using token Levenshtein distance
        val tokens = q.split(" ").filter { it.length >= 3 }
        if (tokens.isEmpty()) return SearchResult(emptyList())

        val allVocab = allProducts.flatMap { p ->
            (p.name + " " + p.brand + " " + p.subcategory).lowercase(Locale.ROOT).split(" ")
        }.filter { it.length >= 3 }.distinct()

        var bestCorrection: String? = null
        var bestDist = Int.MAX_VALUE
        for (token in tokens) {
            for (word in allVocab) {
                val d = levenshtein(token, word)
                if (d in 1..2 && d < bestDist) {
                    bestDist = d
                    bestCorrection = word
                }
            }
        }

        if (bestCorrection != null) {
            val fuzzyMatches = allProducts.filter { p ->
                val text = (p.name + " " + p.brand + " " + p.subcategory).lowercase(Locale.ROOT)
                text.contains(bestCorrection)
            }
            return SearchResult(fuzzyMatches, correctedSuggestion = bestCorrection)
        }

        return SearchResult(emptyList())
    }

    // Cart & Favorites
    suspend fun addToCart(productId: String, variantId: String, quantity: Int = 1): Result<Unit> {
        val product = getProduct(productId) ?: return Result.failure(IllegalArgumentException("Producto no encontrado"))
        val variant = product.variants.find { it.id == variantId }
            ?: product.variants.firstOrNull()
            ?: return Result.failure(IllegalArgumentException("Variante no disponible"))

        if (variant.stock <= 0) {
            return Result.failure(IllegalStateException("Esta variante se encuentra agotada."))
        }

        val existing = dao.findCartItem(productId, variant.id)
        if (existing != null) {
            val newQty = (existing.quantity + quantity).coerceAtMost(variant.stock)
            dao.updateCartQuantity(existing.id, newQty)
        } else {
            dao.upsertCartItem(
                CartEntity(
                    productId = productId,
                    variantId = variant.id,
                    quantity = quantity.coerceAtMost(variant.stock)
                )
            )
        }
        return Result.success(Unit)
    }

    suspend fun updateCartQuantity(itemId: Long, newQuantity: Int, maxStock: Int) {
        if (newQuantity <= 0) {
            dao.deleteCartItem(itemId)
        } else {
            dao.updateCartQuantity(itemId, newQuantity.coerceAtMost(maxStock.coerceAtLeast(1)))
        }
    }

    suspend fun updateCartVariant(itemId: Long, newVariantId: String) {
        dao.updateCartVariant(itemId, newVariantId)
    }

    suspend fun removeCartItem(itemId: Long) = dao.deleteCartItem(itemId)

    suspend fun saveItemForLater(item: CartItem) {
        dao.insertSavedItem(SavedItemEntity(productId = item.product.id, variantId = item.variant.id))
        dao.deleteCartItem(item.id)
    }

    suspend fun moveSavedItemToCart(savedItem: SavedForLaterItem): Result<Unit> {
        val result = addToCart(savedItem.product.id, savedItem.variant.id, 1)
        if (result.isSuccess) {
            dao.deleteSavedItem(savedItem.id)
        }
        return result
    }

    suspend fun removeSavedItem(id: Long) = dao.deleteSavedItem(id)

    suspend fun toggleFavorite(productId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) dao.removeFavorite(productId)
        else dao.addFavorite(FavoriteEntity(productId))
    }

    suspend fun recordProductView(productId: String) {
        dao.upsertRecentlyViewed(RecentlyViewedEntity(productId))
    }

    suspend fun addSearchQuery(query: String) {
        val cleaned = query.trim()
        if (cleaned.isNotEmpty()) {
            dao.upsertSearchHistory(SearchHistoryEntity(cleaned))
        }
    }

    suspend fun deleteSearchQuery(query: String) = dao.deleteSearchHistory(query)
    suspend fun clearSearchHistory() = dao.clearSearchHistory()

    // Coupons
    fun findCoupon(code: String): Coupon? =
        _couponsFlow.value.find { it.code.equals(code.trim(), ignoreCase = true) }

    suspend fun applyCoupon(code: String): Result<Coupon> {
        val coupon = findCoupon(code)
            ?: return Result.failure(IllegalArgumentException("Cupón inválido. Prueba KORA10, YAPE15 o ENVIOGRATIS."))
        prefs.setActiveCoupon(coupon.code)
        return Result.success(coupon)
    }

    suspend fun clearCoupon() = prefs.setActiveCoupon(null)

    // Addresses & Payment Methods
    suspend fun saveAddress(address: Address) {
        if (address.isDefault) {
            dao.clearDefaultAddresses()
        }
        dao.upsertAddress(
            AddressEntity(
                id = address.id.ifBlank { "addr_${UUID.randomUUID().toString().take(8)}" },
                label = address.label,
                recipientName = address.recipientName,
                phone = address.phone,
                street = address.street,
                district = address.district,
                reference = address.reference,
                latRatio = address.latRatio,
                lngRatio = address.lngRatio,
                isDefault = address.isDefault
            )
        )
    }

    suspend fun setDefaultAddress(id: String) {
        dao.clearDefaultAddresses()
        dao.setDefaultAddress(id)
    }

    suspend fun deleteAddress(id: String) = dao.deleteAddress(id)

    suspend fun savePaymentMethod(method: PaymentMethodInfo) {
        if (method.isDefault) {
            dao.clearDefaultPayments()
        }
        dao.upsertPaymentMethod(
            PaymentMethodEntity(
                id = method.id.ifBlank { "pm_${UUID.randomUUID().toString().take(8)}" },
                typeName = method.type.name,
                label = method.label,
                detail = method.detail,
                isDefault = method.isDefault
            )
        )
    }

    suspend fun setDefaultPayment(id: String) {
        dao.clearDefaultPayments()
        dao.setDefaultPayment(id)
    }

    suspend fun deletePaymentMethod(id: String) = dao.deletePaymentMethod(id)

    // Checkout & Orders
    suspend fun placeOrder(
        items: List<CartItem>,
        subtotal: Double,
        discount: Double,
        deliveryFee: Double,
        total: Double,
        address: Address,
        deliveryType: DeliveryType,
        paymentType: PaymentType,
        paymentDetail: String,
        paymentVerificationStatus: PaymentVerificationStatus
    ): Order {
        val now = System.currentTimeMillis()
        val orderId = "ord_${UUID.randomUUID().toString().take(8)}"
        val orderNum = "KR-2026-${(1000..9999).random()}"
        val timeFmt = SimpleDateFormat("dd MMM, hh:mm a", Locale("es", "PE")).format(Date(now))

        val initialOrderStatus = when (paymentVerificationStatus) {
            PaymentVerificationStatus.VERIFIED -> OrderStatus.PAYMENT_CONFIRMED
            PaymentVerificationStatus.PENDING -> OrderStatus.PAYMENT_PENDING
            PaymentVerificationStatus.REJECTED -> OrderStatus.PAYMENT_PENDING
        }

        val order = Order(
            id = orderId,
            orderNumber = orderNum,
            createdAtMillis = now,
            createdAtLabel = timeFmt,
            items = items.map {
                OrderItemSnapshot(
                    productId = it.product.id,
                    productName = it.product.name,
                    brand = it.product.brand,
                    variantLabel = "${it.variant.colorName} • ${it.variant.modelOrSize}",
                    quantity = it.quantity,
                    unitPrice = it.unitPrice,
                    imageRes = it.product.primaryImageRes,
                    visualType = it.product.visualType
                )
            },
            subtotal = subtotal,
            discount = discount,
            deliveryFee = deliveryFee,
            total = total,
            addressLabel = if (deliveryType == DeliveryType.STORE_PICKUP) "Kora Studio Miraflores" else address.label,
            addressStreet = if (deliveryType == DeliveryType.STORE_PICKUP) "Av. José Larco 840, Tienda 1" else "${address.street}, ${address.district}",
            addressReference = if (deliveryType == DeliveryType.STORE_PICKUP) "Mostrar documento de identidad en módulo Express" else address.reference,
            deliveryType = deliveryType,
            deliveryEta = deliveryType.eta,
            paymentType = paymentType,
            paymentDetail = paymentDetail,
            paymentStatus = paymentVerificationStatus,
            status = initialOrderStatus,
            courierName = "Asignando repartidor Kora...",
            courierProgress = 0.0f,
            timeline = buildTimelineForStatus(initialOrderStatus, paymentVerificationStatus)
        )

        dao.upsertOrder(order.toEntity())

        // Only clear cart when payment wasn't outright rejected; or if rejected, keep order in history as rejected so user can retry!
        if (paymentVerificationStatus != PaymentVerificationStatus.REJECTED) {
            dao.clearCart()
            prefs.setActiveCoupon(null)
        }

        val notifTitle = when (paymentVerificationStatus) {
            PaymentVerificationStatus.VERIFIED -> "Compra confirmada $orderNum"
            PaymentVerificationStatus.PENDING -> "Pedido $orderNum registrado (pago pendiente)"
            PaymentVerificationStatus.REJECTED -> "Pago rechazado en $orderNum"
        }
        val notifBody = when (paymentVerificationStatus) {
            PaymentVerificationStatus.VERIFIED -> "Tu pago fue validado. Empezaremos a preparar tu pedido."
            PaymentVerificationStatus.PENDING -> "Tu pedido espera verificación de transferencia antes de pasar a preparación."
            PaymentVerificationStatus.REJECTED -> "No se pudo validar tu pago. Reintenta con otro medio desde Seguimiento."
        }
        dao.upsertNotification(
            NotificationEntity(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                title = notifTitle,
                message = notifBody,
                timestampLabel = "Ahora",
                categoryName = NotificationCategory.ORDERS.name,
                isRead = false,
                targetOrderId = orderId,
                targetProductId = null,
                createdAt = now
            )
        )
        return order
    }

    suspend fun advanceOrderStatusForSellerDemo(orderId: String) {
        val current = dao.getOrderById(orderId)?.toDomain() ?: return
        val nextStatus = when (current.status) {
            OrderStatus.RECEIVED -> OrderStatus.PAYMENT_CONFIRMED
            OrderStatus.PAYMENT_PENDING -> OrderStatus.PAYMENT_CONFIRMED
            OrderStatus.PAYMENT_CONFIRMED -> OrderStatus.PREPARING
            OrderStatus.PREPARING -> OrderStatus.READY_TO_SHIP
            OrderStatus.READY_TO_SHIP -> OrderStatus.IN_TRANSIT
            OrderStatus.IN_TRANSIT -> OrderStatus.DELIVERED
            OrderStatus.DELIVERED, OrderStatus.CANCELLED, OrderStatus.RETURNED -> return
        }
        val newPayStatus = if (nextStatus.stepIndex >= 1) PaymentVerificationStatus.VERIFIED else current.paymentStatus
        val newProgress = when (nextStatus) {
            OrderStatus.IN_TRANSIT -> 0.55f
            OrderStatus.DELIVERED -> 1.0f
            else -> 0.0f
        }
        val courier = if (nextStatus == OrderStatus.IN_TRANSIT || nextStatus == OrderStatus.DELIVERED) {
            "Carlos Ramos (Kora Express)"
        } else current.courierName

        val updated = current.copy(
            status = nextStatus,
            paymentStatus = newPayStatus,
            courierName = courier,
            courierProgress = newProgress,
            timeline = buildTimelineForStatus(nextStatus, newPayStatus)
        )
        dao.upsertOrder(updated.toEntity())
        dao.upsertNotification(
            NotificationEntity(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                title = "${current.orderNumber}: ${nextStatus.label}",
                message = nextStatus.description,
                timestampLabel = "Ahora",
                categoryName = NotificationCategory.ORDERS.name,
                isRead = false,
                targetOrderId = current.id,
                targetProductId = null
            )
        )
    }

    suspend fun retryOrderPayment(orderId: String, paymentType: PaymentType, paymentDetail: String) {
        val current = dao.getOrderById(orderId)?.toDomain() ?: return
        val updated = current.copy(
            paymentType = paymentType,
            paymentDetail = paymentDetail,
            paymentStatus = PaymentVerificationStatus.VERIFIED,
            status = OrderStatus.PAYMENT_CONFIRMED,
            timeline = buildTimelineForStatus(OrderStatus.PAYMENT_CONFIRMED, PaymentVerificationStatus.VERIFIED)
        )
        dao.upsertOrder(updated.toEntity())
        dao.upsertNotification(
            NotificationEntity(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                title = "Pago verificado en ${current.orderNumber}",
                message = "Tu nuevo intento de pago fue aprobado. Preparamos tu orden.",
                timestampLabel = "Ahora",
                categoryName = NotificationCategory.ORDERS.name,
                isRead = false,
                targetOrderId = current.id,
                targetProductId = null
            )
        )
    }

    suspend fun cancelOrReturnOrder(orderId: String, isReturn: Boolean) {
        val current = dao.getOrderById(orderId)?.toDomain() ?: return
        val newStatus = if (isReturn) OrderStatus.RETURNED else OrderStatus.CANCELLED
        val updated = current.copy(
            status = newStatus,
            timeline = buildTimelineForStatus(newStatus, current.paymentStatus)
        )
        dao.upsertOrder(updated.toEntity())
        dao.upsertNotification(
            NotificationEntity(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                title = "${current.orderNumber}: ${newStatus.label}",
                message = newStatus.description,
                timestampLabel = "Ahora",
                categoryName = NotificationCategory.ORDERS.name,
                isRead = false,
                targetOrderId = current.id,
                targetProductId = null
            )
        )
    }

    // Notifications
    suspend fun markNotificationRead(id: String) = dao.markNotificationRead(id)
    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()

    // Session & Settings
    suspend fun completeOnboardingAsGuest() = prefs.completeOnboardingAsGuest()
    suspend fun enterAsSeller() = prefs.enterAsSeller()
    suspend fun switchUserRole(role: UserRole) = prefs.setUserRole(role)
    suspend fun signInDemoUser(name: String, email: String, phone: String, verified: Boolean = true) =
        prefs.signInDemoUser(name, email, phone, verified)
    suspend fun verifyAccount() = prefs.verifyAccount()
    suspend fun updateProfile(name: String, email: String, phone: String) = prefs.updateProfile(name, email, phone)
    suspend fun updateAvatarUri(uri: String?) = prefs.updateAvatarUri(uri)
    suspend fun signOut() = prefs.signOut()
    suspend fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)
    suspend fun updateNotificationPrefs(updated: NotificationPreferences) = prefs.updateNotificationPrefs(updated)
    suspend fun updateDemoSettings(updated: DemoSimulationSettings) = prefs.updateDemoSettings(updated)

    // Seller Store Operations (synced live with Buyer catalog & orders)
    fun updateProductPriceAndStock(
        productId: String,
        newPrice: Double,
        newOriginalPrice: Double?,
        variantStocks: Map<String, Int>
    ) {
        _productsFlow.update { list ->
            list.map { p ->
                if (p.id != productId) p
                else p.copy(
                    price = newPrice.coerceAtLeast(1.0),
                    originalPrice = newOriginalPrice?.takeIf { it > newPrice },
                    variants = p.variants.map { v ->
                        v.copy(stock = (variantStocks[v.id] ?: v.stock).coerceAtLeast(0))
                    }
                )
            }
        }
    }

    fun quickRestockProduct(productId: String, amount: Int = 5) {
        _productsFlow.update { list ->
            list.map { p ->
                if (p.id != productId) p
                else p.copy(
                    variants = p.variants.mapIndexed { index, v ->
                        if (index == 0) v.copy(stock = (v.stock + amount).coerceAtLeast(0)) else v
                    }
                )
            }
        }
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
    ): Product {
        val imageRes = when (visualType) {
            ProductVisualType.HEADPHONES -> R.drawable.img_hero_studio
            ProductVisualType.EARBUDS -> R.drawable.img_prod_earbuds
            ProductVisualType.SMARTWATCH -> R.drawable.img_prod_smartwatch
            ProductVisualType.SPEAKER -> R.drawable.img_prod_speaker
            ProductVisualType.CHARGER -> R.drawable.img_prod_charger
            ProductVisualType.USB_HUB -> R.drawable.img_prod_hub
            ProductVisualType.KEYBOARD, ProductVisualType.SLEEVE -> R.drawable.img_prod_desk_setup
        }
        val pid = "p_seller_${System.currentTimeMillis()}"
        val newProduct = Product(
            id = pid,
            name = name.trim(),
            subtitle = subtitle.trim().ifBlank { "Edición Kora Studio" },
            brand = brand.trim().ifBlank { "Kora Audio" },
            categoryId = categoryId,
            subcategory = subcategory.trim().ifBlank { "Destacados" },
            price = price.coerceAtLeast(1.0),
            originalPrice = originalPrice?.takeIf { it > price },
            rating = 5.0f,
            reviewCount = 1,
            description = description.trim().ifBlank { "Producto oficial publicado desde Kora Seller." },
            highlights = listOf("Garantía oficial Kora Perú 12 meses", "Envío express el mismo día"),
            specs = mapOf("Disponibilidad" to "Stock directo tienda", "Garantía" to "12 meses Kora"),
            warrantyInfo = "12 meses de garantía directa Kora Studio Perú.",
            deliveryEstimate = "Hoy en 2 - 4 horas (Lima) / 24h provincias",
            supportsStorePickup = true,
            visualType = visualType,
            primaryImageRes = imageRes,
            variants = listOf(
                ProductVariant(
                    id = "${pid}_v1",
                    colorName = "Negro Mate",
                    colorHex = 0xFF281D3B,
                    modelOrSize = "Estándar",
                    stock = initialStock.coerceAtLeast(0)
                ),
                ProductVariant(
                    id = "${pid}_v2",
                    colorName = "Lavanda Studio",
                    colorHex = 0xFF7950E8,
                    modelOrSize = "Edición Color",
                    stock = (initialStock / 2).coerceAtLeast(1)
                )
            ),
            reviews = emptyList(),
            tags = setOf("new", "recommended"),
            relatedProductIds = _productsFlow.value.take(2).map { it.id }
        )
        _productsFlow.update { listOf(newProduct) + it }
        return newProduct
    }

    fun addSellerCoupon(coupon: Coupon) {
        _couponsFlow.update { list ->
            val clean = coupon.copy(code = coupon.code.trim().uppercase())
            listOf(clean) + list.filterNot { it.code.equals(clean.code, ignoreCase = true) }
        }
    }

    fun removeSellerCoupon(code: String) {
        _couponsFlow.update { list -> list.filterNot { it.code.equals(code, ignoreCase = true) } }
    }

    suspend fun approvePendingOrderPayment(orderId: String) {
        val current = dao.getOrderById(orderId)?.toDomain() ?: return
        val nextStatus = if (current.status == OrderStatus.PAYMENT_PENDING || current.status == OrderStatus.RECEIVED) {
            OrderStatus.PAYMENT_CONFIRMED
        } else current.status
        val updated = current.copy(
            paymentStatus = PaymentVerificationStatus.VERIFIED,
            status = nextStatus,
            timeline = buildTimelineForStatus(nextStatus, PaymentVerificationStatus.VERIFIED)
        )
        dao.upsertOrder(updated.toEntity())
        dao.upsertNotification(
            NotificationEntity(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                title = "Pago aprobado: ${current.orderNumber}",
                message = "La tienda confirmó tu pago. Empezaremos a preparar tu pedido.",
                timestampLabel = "Ahora",
                categoryName = NotificationCategory.ORDERS.name,
                isRead = false,
                targetOrderId = current.id,
                targetProductId = null
            )
        )
    }

    suspend fun assignCourierAndShip(orderId: String, courierName: String) {
        val current = dao.getOrderById(orderId)?.toDomain() ?: return
        val updated = current.copy(
            status = OrderStatus.IN_TRANSIT,
            paymentStatus = PaymentVerificationStatus.VERIFIED,
            courierName = courierName.ifBlank { "Carlos Ramos (Kora Express)" },
            courierProgress = 0.55f,
            timeline = buildTimelineForStatus(OrderStatus.IN_TRANSIT, PaymentVerificationStatus.VERIFIED)
        )
        dao.upsertOrder(updated.toEntity())
        dao.upsertNotification(
            NotificationEntity(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                title = "${current.orderNumber}: En camino",
                message = "Repartidor asignado: ${updated.courierName}. Sigue la ruta en vivo.",
                timestampLabel = "Ahora",
                categoryName = NotificationCategory.ORDERS.name,
                isRead = false,
                targetOrderId = current.id,
                targetProductId = null
            )
        )
    }

    suspend fun broadcastSellerPromoNotification(title: String, message: String) {
        dao.upsertNotification(
            NotificationEntity(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                title = title.trim(),
                message = message.trim(),
                timestampLabel = "Ahora",
                categoryName = NotificationCategory.PROMOS.name,
                isRead = false,
                targetOrderId = null,
                targetProductId = _productsFlow.value.firstOrNull()?.id
            )
        )
    }

    private fun buildTimelineForStatus(
        status: OrderStatus,
        paymentStatus: PaymentVerificationStatus
    ): List<OrderTimelineEntry> {
        if (status == OrderStatus.CANCELLED || status == OrderStatus.RETURNED) {
            return listOf(
                OrderTimelineEntry("Pedido recibido", "Completado", "Orden registrada en Kora.", true),
                OrderTimelineEntry(status.label, "Actualizado", status.description, true)
            )
        }

        val currentStep = status.stepIndex
        val payStepTitle = when (paymentStatus) {
            PaymentVerificationStatus.VERIFIED -> "Pago confirmado"
            PaymentVerificationStatus.PENDING -> "Pago pendiente de verificación"
            PaymentVerificationStatus.REJECTED -> "Pago rechazado"
        }
        val payStepDetail = when (paymentStatus) {
            PaymentVerificationStatus.VERIFIED -> "Transacción validada de forma segura."
            PaymentVerificationStatus.PENDING -> "Esperando validación de abono para continuar."
            PaymentVerificationStatus.REJECTED -> "La entidad financiera rechazó el cobro. Reintenta abajo."
        }

        return listOf(
            OrderTimelineEntry("Pedido recibido", if (currentStep >= 0) "Completado" else "Pendiente", "Orden registrada en sistema.", currentStep >= 0),
            OrderTimelineEntry(payStepTitle, if (paymentStatus == PaymentVerificationStatus.VERIFIED) "Verificado" else "Acción requerida", payStepDetail, paymentStatus == PaymentVerificationStatus.VERIFIED),
            OrderTimelineEntry("Preparando pedido", if (currentStep >= 2) "Completado" else "En espera", "Control de calidad y empaque.", currentStep >= 2),
            OrderTimelineEntry("Listo para envío", if (currentStep >= 3) "Completado" else "En espera", "Etiquetado en centro Kora Miraflores.", currentStep >= 3),
            OrderTimelineEntry("En camino", if (currentStep >= 4) "Activo" else "En espera", "Repartidor en ruta hacia tu ubicación.", currentStep >= 4),
            OrderTimelineEntry("Entregado", if (currentStep >= 5) "Finalizado" else "Pendiente", "Confirmación de recepción.", currentStep >= 5)
        )
    }

    private fun Order.toEntity(): OrderEntity {
        val itemsArr = JSONArray()
        items.forEach { item ->
            itemsArr.put(
                JSONObject().apply {
                    put("productId", item.productId)
                    put("productName", item.productName)
                    put("brand", item.brand)
                    put("variantLabel", item.variantLabel)
                    put("quantity", item.quantity)
                    put("unitPrice", item.unitPrice)
                    put("imageRes", item.imageRes)
                    put("visualType", item.visualType.name)
                }
            )
        }
        val timelineArr = JSONArray()
        timeline.forEach { t ->
            timelineArr.put(
                JSONObject().apply {
                    put("statusTitle", t.statusTitle)
                    put("timestampLabel", t.timestampLabel)
                    put("detail", t.detail)
                    put("isCompleted", t.isCompleted)
                }
            )
        }
        return OrderEntity(
            id = id,
            orderNumber = orderNumber,
            createdAtMillis = createdAtMillis,
            createdAtLabel = createdAtLabel,
            itemsJson = itemsArr.toString(),
            subtotal = subtotal,
            discount = discount,
            deliveryFee = deliveryFee,
            total = total,
            addressLabel = addressLabel,
            addressStreet = addressStreet,
            addressReference = addressReference,
            deliveryTypeName = deliveryType.name,
            deliveryEta = deliveryEta,
            paymentTypeName = paymentType.name,
            paymentDetail = paymentDetail,
            paymentStatusName = paymentStatus.name,
            statusName = status.name,
            courierName = courierName,
            courierProgress = courierProgress,
            timelineJson = timelineArr.toString()
        )
    }

    private fun OrderEntity.toDomain(): Order {
        val parsedItems = mutableListOf<OrderItemSnapshot>()
        val itemsArr = JSONArray(itemsJson)
        val byId = currentProductMap()
        for (i in 0 until itemsArr.length()) {
            val obj = itemsArr.getJSONObject(i)
            val pid = obj.getString("productId")
            val fallbackProduct = byId[pid]
            parsedItems.add(
                OrderItemSnapshot(
                    productId = pid,
                    productName = obj.getString("productName"),
                    brand = obj.getString("brand"),
                    variantLabel = obj.getString("variantLabel"),
                    quantity = obj.getInt("quantity"),
                    unitPrice = obj.getDouble("unitPrice"),
                    imageRes = fallbackProduct?.primaryImageRes ?: obj.optInt("imageRes"),
                    visualType = runCatching { ProductVisualType.valueOf(obj.getString("visualType")) }
                        .getOrDefault(ProductVisualType.HEADPHONES)
                )
            )
        }

        val parsedTimeline = mutableListOf<OrderTimelineEntry>()
        val timelineArr = JSONArray(timelineJson)
        for (i in 0 until timelineArr.length()) {
            val obj = timelineArr.getJSONObject(i)
            parsedTimeline.add(
                OrderTimelineEntry(
                    statusTitle = obj.getString("statusTitle"),
                    timestampLabel = obj.getString("timestampLabel"),
                    detail = obj.getString("detail"),
                    isCompleted = obj.getBoolean("isCompleted")
                )
            )
        }

        return Order(
            id = id,
            orderNumber = orderNumber,
            createdAtMillis = createdAtMillis,
            createdAtLabel = createdAtLabel,
            items = parsedItems,
            subtotal = subtotal,
            discount = discount,
            deliveryFee = deliveryFee,
            total = total,
            addressLabel = addressLabel,
            addressStreet = addressStreet,
            addressReference = addressReference,
            deliveryType = runCatching { DeliveryType.valueOf(deliveryTypeName) }.getOrDefault(DeliveryType.HOME_EXPRESS),
            deliveryEta = deliveryEta,
            paymentType = runCatching { PaymentType.valueOf(paymentTypeName) }.getOrDefault(PaymentType.YAPE),
            paymentDetail = paymentDetail,
            paymentStatus = runCatching { PaymentVerificationStatus.valueOf(paymentStatusName) }
                .getOrDefault(PaymentVerificationStatus.VERIFIED),
            status = runCatching { OrderStatus.valueOf(statusName) }.getOrDefault(OrderStatus.RECEIVED),
            courierName = courierName,
            courierProgress = courierProgress,
            timeline = parsedTimeline
        )
    }

    private fun levenshtein(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = min(min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost)
            }
        }
        return dp[a.length][b.length]
    }
}
