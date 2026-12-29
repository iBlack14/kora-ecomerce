package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String,
    val variantId: String,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_items")
data class SavedItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String,
    val variantId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recently_viewed")
data class RecentlyViewedEntity(
    @PrimaryKey val productId: String,
    val viewedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val searchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey val id: String,
    val label: String,
    val recipientName: String,
    val phone: String,
    val street: String,
    val district: String,
    val reference: String,
    val latRatio: Float,
    val lngRatio: Float,
    val isDefault: Boolean
)

@Entity(tableName = "payment_methods")
data class PaymentMethodEntity(
    @PrimaryKey val id: String,
    val typeName: String,
    val label: String,
    val detail: String,
    val isDefault: Boolean
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val orderNumber: String,
    val createdAtMillis: Long,
    val createdAtLabel: String,
    val itemsJson: String,
    val subtotal: Double,
    val discount: Double,
    val deliveryFee: Double,
    val total: Double,
    val addressLabel: String,
    val addressStreet: String,
    val addressReference: String,
    val deliveryTypeName: String,
    val deliveryEta: String,
    val paymentTypeName: String,
    val paymentDetail: String,
    val paymentStatusName: String,
    val statusName: String,
    val courierName: String,
    val courierProgress: Float,
    val timelineJson: String
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val timestampLabel: String,
    val categoryName: String,
    val isRead: Boolean,
    val targetOrderId: String?,
    val targetProductId: String?,
    val createdAt: Long = System.currentTimeMillis()
)
