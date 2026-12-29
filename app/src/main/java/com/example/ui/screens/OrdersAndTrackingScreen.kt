package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import com.example.ui.components.KoraLiveTrackingMap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.model.PaymentType
import com.example.model.PaymentVerificationStatus
import com.example.model.formatPen
import com.example.ui.components.EmptyOrErrorView
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldSuccess

@Composable
fun OrdersListScreen(
    orders: List<Order>,
    onBack: () -> Unit,
    onOpenOrder: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Text("Mis pedidos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }

            if (orders.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyOrErrorView(
                        icon = Icons.Filled.ReceiptLong,
                        title = "Aún no tienes pedidos",
                        subtitle = "Cuando compres en Kora verás aquí tu historial y seguimiento en tiempo real."
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(orders, key = { it.id }) { order ->
                        OrderSummaryCard(order = order, onClick = { onOpenOrder(order.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderSummaryCard(
    order: Order,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(order.orderNumber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(order.createdAtLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OrderStatusBadge(order.status, order.paymentStatus)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                val firstItem = order.items.firstOrNull()
                if (firstItem != null) {
                    Image(
                        painter = painterResource(id = firstItem.imageRes),
                        contentDescription = firstItem.productName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(firstItem.productName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (order.items.size > 1) "+ ${order.items.size - 1} producto(s) más"
                            else firstItem.variantLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(formatPen(order.total), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun OrderTrackingScreen(
    order: Order,
    showSellerDemoControls: Boolean,
    onBack: () -> Unit,
    onAdvanceSellerStatus: (String) -> Unit,
    onRetryPayment: (String, PaymentType, String) -> Unit,
    onCancelOrReturnOrder: (String, Boolean) -> Unit
) {
    var confirmAction by remember { mutableStateOf<Boolean?>(null) } // false=cancel, true=return

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                    Column {
                        Text("Seguimiento", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(order.orderNumber, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Box(modifier = Modifier.padding(end = 12.dp)) {
                    OrderStatusBadge(order.status, order.paymentStatus)
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live Courier Map when IN_TRANSIT
                if (order.status == OrderStatus.IN_TRANSIT) {
                    item {
                        CourierLiveMapCard(
                            courierName = order.courierName,
                            eta = order.deliveryEta,
                            progress = order.courierProgress,
                            destinationStreet = order.addressStreet,
                            destinationLabel = order.addressLabel
                        )
                    }
                }

                // Payment Rejected / Pending Alert
                if (order.paymentStatus != PaymentVerificationStatus.VERIFIED &&
                    order.status != OrderStatus.CANCELLED &&
                    order.status != OrderStatus.RETURNED
                ) {
                    item {
                        val isRejected = order.paymentStatus == PaymentVerificationStatus.REJECTED
                        Surface(
                            color = if (isRejected) MaterialTheme.colorScheme.errorContainer else Color(0xFFFEF3C7),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = if (isRejected) CoralAlert else AmberWarning
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isRejected) "Pago rechazado" else "Pago pendiente de verificación",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (isRejected)
                                        "Tu orden no figura como pagada. Reintenta con Yape verificado para continuar con el envío."
                                    else "Estamos validando el abono antes de iniciar el empaque.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Button(
                                    onClick = { onRetryPayment(order.id, PaymentType.YAPE, "Yape • Verificado #901244") },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Verificar / Pagar ahora con Yape")
                                }
                            }
                        }
                    }
                }

                // Visual Progress Timeline
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Estado del pedido", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            order.timeline.forEachIndexed { idx, entry ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = if (entry.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (entry.isCompleted) EmeraldSuccess else MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        if (idx < order.timeline.lastIndex) {
                                            Box(
                                                modifier = Modifier
                                                    .width(2.dp)
                                                    .height(26.dp)
                                                    .background(
                                                        if (entry.isCompleted) EmeraldSuccess.copy(alpha = 0.5f)
                                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                                    )
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = entry.statusTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = if (entry.isCompleted) FontWeight.Bold else FontWeight.Medium
                                            )
                                            Text(
                                                text = entry.timestampLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = entry.detail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Seller Demo Simulator Controls
                if (showSellerDemoControls && order.status != OrderStatus.DELIVERED &&
                    order.status != OrderStatus.CANCELLED && order.status != OrderStatus.RETURNED
                ) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Simulador Vendedor (Demo en vivo)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Avanza el pedido al siguiente hito operativo para demostrar el seguimiento y las alertas automáticas.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Button(
                                    onClick = { onAdvanceSellerStatus(order.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("seller_advance_order_btn")
                                ) {
                                    Text("Avanzar estado del pedido")
                                }
                            }
                        }
                    }
                }

                // Delivery & Items Summary
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Detalles de compra", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            order.items.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${item.quantity}x ${item.productName}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    Text(formatPen(item.unitPrice * item.quantity), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            HorizontalDivider()
                            Text("Destino: ${order.addressStreet}", style = MaterialTheme.typography.bodySmall)
                            Text("Pago: ${order.paymentDetail} (${order.paymentStatus.label})", style = MaterialTheme.typography.bodySmall)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(formatPen(order.total), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Cancel or Return Actions
                if (order.status != OrderStatus.CANCELLED && order.status != OrderStatus.RETURNED) {
                    item {
                        val canReturn = order.status == OrderStatus.DELIVERED
                        OutlinedButton(
                            onClick = { confirmAction = canReturn },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralAlert),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(if (canReturn) "Solicitar devolución (14 días)" else "Cancelar pedido")
                        }
                    }
                }
            }
        }
    }

    if (confirmAction != null) {
        val isReturn = confirmAction!!
        AlertDialog(
            onDismissRequest = { confirmAction = null },
            title = { Text(if (isReturn) "¿Solicitar devolución?" else "¿Cancelar este pedido?") },
            text = {
                Text(
                    if (isReturn) "Generaremos la guía de recojo gratuito y reembolsaremos ${formatPen(order.total)} a tu medio de pago."
                    else "Esta acción anulará la orden ${order.orderNumber} de inmediato."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelOrReturnOrder(order.id, isReturn)
                        confirmAction = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralAlert)
                ) {
                    Text(if (isReturn) "Confirmar devolución" else "Sí, cancelar")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmAction = null }) {
                    Text("Volver")
                }
            }
        )
    }
}

@Composable
private fun CourierLiveMapCard(
    courierName: String,
    eta: String,
    progress: Float,
    destinationStreet: String,
    destinationLabel: String
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.DeliveryDining, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(courierName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Llegada estimada: $eta", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(color = MaterialTheme.colorScheme.primary, shape = CircleShape) {
                    Text(
                        text = "En vivo",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            KoraLiveTrackingMap(
                progress = progress,
                destinationStreet = destinationStreet,
                destinationLabel = destinationLabel
            )
        }
    }
}

@Composable
private fun OrderStatusBadge(status: OrderStatus, paymentStatus: PaymentVerificationStatus) {
    val (bg, fg, text) = when {
        status == OrderStatus.CANCELLED || status == OrderStatus.RETURNED ->
            Triple(MaterialTheme.colorScheme.errorContainer, CoralAlert, status.label)
        paymentStatus == PaymentVerificationStatus.REJECTED ->
            Triple(MaterialTheme.colorScheme.errorContainer, CoralAlert, "Pago rechazado")
        paymentStatus == PaymentVerificationStatus.PENDING ->
            Triple(Color(0xFFFEF3C7), AmberWarning, "Pago pendiente")
        status == OrderStatus.DELIVERED ->
            Triple(MaterialTheme.colorScheme.tertiaryContainer, EmeraldSuccess, status.label)
        else ->
            Triple(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, status.label)
    }

    Surface(color = bg, shape = CircleShape) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
