package com.example.model

import androidx.annotation.DrawableRes

enum class ThemeMode(val label: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Oscuro")
}

enum class UserRole(val label: String) {
    BUYER("Comprador"),
    SELLER("Vendedor")
}

enum class MainTab(val route: String, val label: String) {
    HOME("home", "Inicio"),
    EXPLORE("explore", "Explorar"),
    FAVORITES("favorites", "Favoritos"),
    CART("cart", "Carrito"),
    PROFILE("profile", "Perfil")
}

enum class SellerTab(val route: String, val label: String) {
    OVERVIEW("seller_overview", "Resumen"),
    ORDERS("seller_orders", "Pedidos"),
    CATALOG("seller_catalog", "Catálogo"),
    PROMOS("seller_promos", "Cupones")
}

enum class ProductVisualType {
    HEADPHONES,
    EARBUDS,
    SMARTWATCH,
    SPEAKER,
    CHARGER,
    USB_HUB,
    KEYBOARD,
    SLEEVE
}

enum class GallerySlideStyle {
    STUDIO_PHOTO,
    COLOR_SHOWCASE,
    TECH_BLUEPRINT
}

data class ProductVariant(
    val id: String,
    val colorName: String,
    val colorHex: Long,
    val modelOrSize: String,
    val priceDelta: Double = 0.0,
    val stock: Int
)

data class ProductReview(
    val id: String,
    val author: String,
    val rating: Float,
    val dateLabel: String,
    val comment: String,
    val verifiedPurchase: Boolean = true
)

data class Product(
    val id: String,
    val name: String,
    val subtitle: String,
    val brand: String,
    val categoryId: String,
    val subcategory: String,
    val price: Double,
    val originalPrice: Double? = null,
    val rating: Float,
    val reviewCount: Int,
    val description: String,
    val highlights: List<String>,
    val specs: Map<String, String>,
    val warrantyInfo: String,
    val deliveryEstimate: String,
    val supportsStorePickup: Boolean,
    val visualType: ProductVisualType,
    @DrawableRes val primaryImageRes: Int,
    val variants: List<ProductVariant>,
    val reviews: List<ProductReview>,
    val tags: Set<String> = emptySet(), // "recommended", "flash_deal", "bestseller", "new", "popular"
    val relatedProductIds: List<String> = emptyList()
) {
    val discountPercent: Int
        get() = if (originalPrice != null && originalPrice > price) {
            (((originalPrice - price) / originalPrice) * 100).toInt()
        } else 0

    val totalStock: Int
        get() = variants.sumOf { it.stock }

    val isAvailable: Boolean
        get() = totalStock > 0
}

data class Category(
    val id: String,
    val name: String,
    val subcategories: List<String>,
    @DrawableRes val imageRes: Int
)

data class Brand(
    val id: String,
    val name: String,
    val tagline: String,
    val origin: String
)

data class PromoBanner(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    val targetCategoryId: String? = null,
    val targetProductId: String? = null,
    @DrawableRes val imageRes: Int
)

data class Coupon(
    val code: String,
    val title: String,
    val description: String,
    val discountPercent: Int = 0,
    val flatDiscount: Double = 0.0,
    val minSubtotal: Double = 0.0,
    val freeShipping: Boolean = false
)

data class CartItem(
    val id: Long = 0,
    val product: Product,
    val variant: ProductVariant,
    val quantity: Int
) {
    val unitPrice: Double get() = product.price + variant.priceDelta
    val lineTotal: Double get() = unitPrice * quantity
    val originalLineTotal: Double get() = ((product.originalPrice ?: product.price) + variant.priceDelta) * quantity
}

data class SavedForLaterItem(
    val id: Long = 0,
    val product: Product,
    val variant: ProductVariant
)

data class Address(
    val id: String,
    val label: String,
    val recipientName: String,
    val phone: String,
    val street: String,
    val district: String,
    val reference: String,
    val latRatio: Float = 0.45f,
    val lngRatio: Float = 0.52f,
    val isDefault: Boolean = false
)

enum class PaymentType(val displayName: String, val subtitle: String) {
    YAPE("Yape", "Pago instantáneo con código de aprobación"),
    PLIN("Plin", "Transferencia inmediata desde tu banco"),
    CARD("Tarjeta de crédito o débito", "Visa, Mastercard, Amex con 3DS"),
    TRANSFER("Transferencia bancaria", "BCP, Interbank o BBVA (verificación manual)")
}

data class PaymentMethodInfo(
    val id: String,
    val type: PaymentType,
    val label: String,
    val detail: String,
    val isDefault: Boolean = false
)

enum class DeliveryType(val title: String, val subtitle: String, val fee: Double, val eta: String) {
    HOME_EXPRESS("Envío Express a domicilio", "Entrega prioritaria hoy mismo (2 - 4 horas)", 14.90, "Hoy, 2:00 PM - 5:00 PM"),
    HOME_STANDARD("Envío Estándar", "Entrega programada en Lima Metropolitana", 0.0, "Mañana, 10:00 AM - 6:00 PM"),
    STORE_PICKUP("Recojo en Kora Studio", "Miraflores — Av. Larco 840 (Listo en 45 min)", 0.0, "Hoy en 45 min")
}

enum class PaymentVerificationStatus(val label: String) {
    VERIFIED("Pago confirmado"),
    PENDING("Pago pendiente de verificación"),
    REJECTED("Pago rechazado")
}

enum class OrderStatus(val label: String, val description: String, val stepIndex: Int) {
    RECEIVED("Pedido recibido", "Registramos tu orden en Kora.", 0),
    PAYMENT_PENDING("Pago pendiente", "Esperando validación del pago.", 0),
    PAYMENT_CONFIRMED("Pago confirmado", "El pago fue validado correctamente.", 1),
    PREPARING("Preparando pedido", "Empacando tus productos con sello de garantía.", 2),
    READY_TO_SHIP("Listo para envío", "Esperando al repartidor asignado.", 3),
    IN_TRANSIT("En camino", "Tu repartidor está rumbo a tu dirección.", 4),
    DELIVERED("Entregado", "Pedido entregado con éxito.", 5),
    CANCELLED("Cancelado", "Pedido cancelado por el usuario o tienda.", -1),
    RETURNED("Devuelto", "Devolución completada y reembolso emitido.", -1)
}

data class OrderItemSnapshot(
    val productId: String,
    val productName: String,
    val brand: String,
    val variantLabel: String,
    val quantity: Int,
    val unitPrice: Double,
    @DrawableRes val imageRes: Int,
    val visualType: ProductVisualType
)

data class OrderTimelineEntry(
    val statusTitle: String,
    val timestampLabel: String,
    val detail: String,
    val isCompleted: Boolean
)

data class Order(
    val id: String,
    val orderNumber: String,
    val createdAtMillis: Long,
    val createdAtLabel: String,
    val items: List<OrderItemSnapshot>,
    val subtotal: Double,
    val discount: Double,
    val deliveryFee: Double,
    val total: Double,
    val addressLabel: String,
    val addressStreet: String,
    val addressReference: String,
    val deliveryType: DeliveryType,
    val deliveryEta: String,
    val paymentType: PaymentType,
    val paymentDetail: String,
    val paymentStatus: PaymentVerificationStatus,
    val status: OrderStatus,
    val courierName: String,
    val courierProgress: Float,
    val timeline: List<OrderTimelineEntry>
)

enum class NotificationCategory(val label: String) {
    PROMOS("Promociones"),
    ORDERS("Pedidos"),
    ALERTS("Alertas de producto"),
    SYSTEM("Avisos de tienda")
}

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timestampLabel: String,
    val category: NotificationCategory,
    val isRead: Boolean,
    val targetOrderId: String? = null,
    val targetProductId: String? = null
)

data class UserSession(
    val isOnboardingDone: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isGuest: Boolean = true,
    val isVerified: Boolean = true,
    val role: UserRole = UserRole.BUYER,
    val fullName: String = "Invitado Kora",
    val email: String = "hola@kora.pe",
    val phone: String = "+51 987 654 321",
    val avatarUri: String? = null
)

data class NotificationPreferences(
    val promos: Boolean = true,
    val orders: Boolean = true,
    val productAlerts: Boolean = true,
    val storeNotices: Boolean = true
)

data class DemoSimulationSettings(
    val isOffline: Boolean = false,
    val isServerError: Boolean = false,
    val isSellerControlsVisible: Boolean = true
)

enum class SortOption(val label: String) {
    RELEVANCE("Relevancia"),
    PRICE_ASC("Menor precio"),
    PRICE_DESC("Mayor precio"),
    NEWEST("Novedades"),
    TOP_RATED("Mejor valorados")
}

data class CatalogFilter(
    val categoryId: String? = null,
    val subcategory: String? = null,
    val brand: String? = null,
    val minPrice: Double = 0.0,
    val maxPrice: Double = 3500.0,
    val onlyInStock: Boolean = false,
    val onlyDiscounted: Boolean = false,
    val sortOption: SortOption = SortOption.RELEVANCE
)

fun formatPen(amount: Double): String {
    val rounded = kotlin.math.round(amount * 100) / 100.0
    val intPart = rounded.toLong()
    val decPart = kotlin.math.round((rounded - intPart) * 100).toInt().coerceIn(0, 99)
    val intFormatted = String.format(java.util.Locale.US, "%,d", intPart)
    val decFormatted = decPart.toString().padStart(2, '0')
    return "S/ $intFormatted.$decFormatted"
}
