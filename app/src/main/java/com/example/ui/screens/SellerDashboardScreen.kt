package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Coupon
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.model.PaymentVerificationStatus
import com.example.model.Product
import com.example.model.ProductVisualType
import com.example.model.SellerTab
import com.example.model.formatPen
import com.example.ui.state.StoreUiState
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.KoraLavenderSoft
import com.example.ui.theme.KoraPeachSoft
import com.example.ui.theme.KoraYellowButter

private enum class SellerOrderFilter(val label: String) {
    ALL("Todos"),
    PENDING("Por atender"),
    IN_TRANSIT("En camino"),
    DELIVERED("Entregados"),
    CANCELLED("Cancelados")
}

@Composable
fun SellerMainScreen(
    uiState: StoreUiState,
    onSwitchToBuyer: () -> Unit,
    onSignOut: () -> Unit,
    onAdvanceOrderStatus: (String) -> Unit,
    onApprovePayment: (String) -> Unit,
    onAssignCourierAndShip: (String, String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onUpdateProduct: (productId: String, price: Double, originalPrice: Double?, stocks: Map<String, Int>) -> Unit,
    onQuickRestock: (String, Int) -> Unit,
    onCreateProduct: (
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
    ) -> Unit,
    onCreateCoupon: (Coupon) -> Unit,
    onRemoveCoupon: (String) -> Unit,
    onBroadcastPromo: (String, String) -> Unit
) {
    var activeTab by rememberSaveable { mutableStateOf(SellerTab.OVERVIEW) }
    var orderFilter by remember { mutableStateOf(SellerOrderFilter.ALL) }
    var catalogQuery by remember { mutableStateOf("") }

    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showNewProductSheet by remember { mutableStateOf(false) }
    var showNewCouponSheet by remember { mutableStateOf(false) }
    var showBroadcastDialog by remember { mutableStateOf(false) }
    var shipDialogOrder by remember { mutableStateOf<Order?>(null) }

    val activeOrdersCount = remember(uiState.orders) {
        uiState.orders.count {
            it.status != OrderStatus.DELIVERED &&
                it.status != OrderStatus.CANCELLED &&
                it.status != OrderStatus.RETURNED
        }
    }
    val lowStockProducts = remember(uiState.products) {
        uiState.products.filter { it.totalStock <= 8 }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Storefront,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Kora Vendedor",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Panel Tienda • $activeOrdersCount pedido(s) activo(s)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                onClick = onSwitchToBuyer,
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                modifier = Modifier.testTag("switch_to_buyer_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ShoppingBag,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Comprador",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            IconButton(
                                onClick = onSignOut,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = "Salir",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (!useRail && !isImeVisible) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        SellerTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            val (filled, outlined) = sellerTabIcons(tab)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) filled else outlined,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) }
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (activeTab == SellerTab.CATALOG) {
                    FloatingActionButton(
                        onClick = { showNewProductSheet = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("seller_add_product_fab")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Nuevo producto")
                    }
                } else if (activeTab == SellerTab.PROMOS) {
                    FloatingActionButton(
                        onClick = { showNewCouponSheet = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("seller_add_coupon_fab")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Nuevo cupón")
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(12.dp))
                        SellerTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            val (filled, outlined) = sellerTabIcons(tab)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) filled else outlined,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (activeTab) {
                        SellerTab.OVERVIEW -> SellerOverviewTab(
                            uiState = uiState,
                            activeOrdersCount = activeOrdersCount,
                            lowStockProducts = lowStockProducts,
                            onGoOrders = { activeTab = SellerTab.ORDERS },
                            onGoCatalog = { activeTab = SellerTab.CATALOG },
                            onOpenNewProduct = { showNewProductSheet = true },
                            onOpenNewCoupon = { showNewCouponSheet = true },
                            onOpenBroadcast = { showBroadcastDialog = true },
                            onAdvanceOrder = onAdvanceOrderStatus,
                            onApprovePayment = onApprovePayment,
                            onQuickRestock = { pid -> onQuickRestock(pid, 5) }
                        )

                        SellerTab.ORDERS -> SellerOrdersTab(
                            orders = uiState.orders,
                            selectedFilter = orderFilter,
                            onSelectFilter = { orderFilter = it },
                            onAdvanceOrder = onAdvanceOrderStatus,
                            onApprovePayment = onApprovePayment,
                            onOpenShipDialog = { shipDialogOrder = it },
                            onCancelOrder = onCancelOrder
                        )

                        SellerTab.CATALOG -> SellerCatalogTab(
                            products = uiState.products,
                            query = catalogQuery,
                            onQueryChange = { catalogQuery = it },
                            onEditProduct = { editingProduct = it },
                            onQuickRestock = { pid -> onQuickRestock(pid, 5) },
                            onNewProduct = { showNewProductSheet = true }
                        )

                        SellerTab.PROMOS -> SellerPromosTab(
                            coupons = uiState.coupons,
                            onNewCoupon = { showNewCouponSheet = true },
                            onRemoveCoupon = onRemoveCoupon,
                            onOpenBroadcast = { showBroadcastDialog = true }
                        )
                    }
                }
            }
        }
    }

    editingProduct?.let { target ->
        SellerEditProductSheet(
            product = target,
            onDismiss = { editingProduct = null },
            onSave = { price, origPrice, stocks ->
                onUpdateProduct(target.id, price, origPrice, stocks)
                editingProduct = null
            }
        )
    }

    if (showNewProductSheet) {
        SellerNewProductSheet(
            onDismiss = { showNewProductSheet = false },
            onCreate = { name, sub, brand, catId, subcat, price, orig, stock, desc, visual ->
                onCreateProduct(name, sub, brand, catId, subcat, price, orig, stock, desc, visual)
                showNewProductSheet = false
            }
        )
    }

    if (showNewCouponSheet) {
        SellerNewCouponSheet(
            onDismiss = { showNewCouponSheet = false },
            onCreate = { coupon ->
                onCreateCoupon(coupon)
                showNewCouponSheet = false
            }
        )
    }

    shipDialogOrder?.let { order ->
        SellerAssignCourierDialog(
            orderNumber = order.orderNumber,
            onDismiss = { shipDialogOrder = null },
            onConfirm = { courier ->
                onAssignCourierAndShip(order.id, courier)
                shipDialogOrder = null
            }
        )
    }

    if (showBroadcastDialog) {
        SellerBroadcastPromoDialog(
            onDismiss = { showBroadcastDialog = false },
            onSend = { title, message ->
                onBroadcastPromo(title, message)
                showBroadcastDialog = false
            }
        )
    }
}

private fun sellerTabIcons(tab: SellerTab) = when (tab) {
    SellerTab.OVERVIEW -> Icons.Filled.Dashboard to Icons.Outlined.Dashboard
    SellerTab.ORDERS -> Icons.Filled.ReceiptLong to Icons.Outlined.ReceiptLong
    SellerTab.CATALOG -> Icons.Filled.Inventory2 to Icons.Outlined.Inventory2
    SellerTab.PROMOS -> Icons.Filled.LocalOffer to Icons.Outlined.LocalOffer
}

@Composable
private fun SellerOverviewTab(
    uiState: StoreUiState,
    activeOrdersCount: Int,
    lowStockProducts: List<Product>,
    onGoOrders: () -> Unit,
    onGoCatalog: () -> Unit,
    onOpenNewProduct: () -> Unit,
    onOpenNewCoupon: () -> Unit,
    onOpenBroadcast: () -> Unit,
    onAdvanceOrder: (String) -> Unit,
    onApprovePayment: (String) -> Unit,
    onQuickRestock: (String) -> Unit
) {
    val validOrders = remember(uiState.orders) {
        uiState.orders.filter {
            it.status != OrderStatus.CANCELLED &&
                it.status != OrderStatus.RETURNED &&
                it.paymentStatus != PaymentVerificationStatus.REJECTED
        }
    }
    val totalRevenue = remember(validOrders) { validOrders.sumOf { it.total } }
    val avgTicket = if (validOrders.isNotEmpty()) totalRevenue / validOrders.size else 0.0
    val pendingQueue = remember(uiState.orders) {
        uiState.orders.filter {
            it.status != OrderStatus.DELIVERED &&
                it.status != OrderStatus.CANCELLED &&
                it.status != OrderStatus.RETURNED
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Resumen de tu tienda",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Todo lo que publiques o actualices aquí se sincroniza en vivo con la vista de comprador.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // KPI 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SellerKpiCard(
                        label = "Ingresos totales",
                        value = formatPen(totalRevenue),
                        subtitle = "${validOrders.size} venta(s) válidas",
                        bgColor = KoraLavenderSoft,
                        modifier = Modifier.weight(1f)
                    )
                    SellerKpiCard(
                        label = "Por despachar",
                        value = "$activeOrdersCount",
                        subtitle = "Pedidos activos",
                        bgColor = KoraPeachSoft,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SellerKpiCard(
                        label = "Ticket promedio",
                        value = formatPen(avgTicket),
                        subtitle = "Promedio por orden",
                        bgColor = KoraYellowButter,
                        modifier = Modifier.weight(1f)
                    )
                    SellerKpiCard(
                        label = "Alerta stock",
                        value = "${lowStockProducts.size}",
                        subtitle = "Productos con <= 8 u.",
                        bgColor = Color(0xFFE3F5EA),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Seller Actions
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Button(
                        onClick = onOpenNewProduct,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Nuevo producto")
                    }
                }
                item {
                    OutlinedButton(
                        onClick = onOpenNewCoupon,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.LocalOffer, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Crear cupón")
                    }
                }
                item {
                    OutlinedButton(
                        onClick = onOpenBroadcast,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Enviar aviso")
                    }
                }
            }
        }

        // Urgent Orders Queue
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pedidos por atender", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = onGoOrders) { Text("Ver todos") }
            }
        }

        if (pendingQueue.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                        Spacer(Modifier.width(10.dp))
                        Text("Todos los pedidos están al día.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            items(pendingQueue.take(3), key = { it.id }) { order ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.24f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(order.orderNumber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(formatPen(order.total), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            text = "${order.addressStreet} • ${order.status.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (order.paymentStatus == PaymentVerificationStatus.PENDING) {
                                Button(
                                    onClick = { onApprovePayment(order.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("Aprobar pago", style = MaterialTheme.typography.labelMedium)
                                }
                            } else {
                                Button(
                                    onClick = { onAdvanceOrder(order.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("Avanzar estado", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Low stock inventory alerts
        if (lowStockProducts.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Stock bajo o agotado", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onGoCatalog) { Text("Ir a catálogo") }
                }
            }
            items(lowStockProducts.take(4), key = { it.id }) { prod ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.24f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = prod.primaryImageRes),
                            contentDescription = prod.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "Stock actual: ${prod.totalStock} u.",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (prod.totalStock == 0) CoralAlert else AmberWarning,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        OutlinedButton(
                            onClick = { onQuickRestock(prod.id) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("+5 u.", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerKpiCard(
    label: String,
    value: String,
    subtitle: String,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, Color(0xFF281D3B).copy(alpha = 0.12f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color(0xFF281D3B).copy(alpha = 0.78f))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF281D3B))
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFF281D3B).copy(alpha = 0.65f))
        }
    }
}

@Composable
private fun SellerOrdersTab(
    orders: List<Order>,
    selectedFilter: SellerOrderFilter,
    onSelectFilter: (SellerOrderFilter) -> Unit,
    onAdvanceOrder: (String) -> Unit,
    onApprovePayment: (String) -> Unit,
    onOpenShipDialog: (Order) -> Unit,
    onCancelOrder: (String) -> Unit
) {
    val filtered = remember(orders, selectedFilter) {
        when (selectedFilter) {
            SellerOrderFilter.ALL -> orders
            SellerOrderFilter.PENDING -> orders.filter {
                it.status == OrderStatus.RECEIVED ||
                    it.status == OrderStatus.PAYMENT_PENDING ||
                    it.status == OrderStatus.PAYMENT_CONFIRMED ||
                    it.status == OrderStatus.PREPARING ||
                    it.status == OrderStatus.READY_TO_SHIP
            }
            SellerOrderFilter.IN_TRANSIT -> orders.filter { it.status == OrderStatus.IN_TRANSIT }
            SellerOrderFilter.DELIVERED -> orders.filter { it.status == OrderStatus.DELIVERED }
            SellerOrderFilter.CANCELLED -> orders.filter { it.status == OrderStatus.CANCELLED || it.status == OrderStatus.RETURNED }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SellerOrderFilter.entries) { f ->
                androidx.compose.material3.FilterChip(
                    selected = selectedFilter == f,
                    onClick = { onSelectFilter(f) },
                    label = { Text(f.label) }
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { order ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.24f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(order.orderNumber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(order.createdAtLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = order.status.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "${order.items.sumOf { it.quantity }} artículo(s) • ${order.items.joinToString { it.productName }}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Destino: ${order.addressStreet}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${order.paymentDetail} • ${order.paymentStatus.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (order.paymentStatus == PaymentVerificationStatus.VERIFIED) EmeraldSuccess else AmberWarning,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = formatPen(order.total),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (order.status != OrderStatus.DELIVERED &&
                            order.status != OrderStatus.CANCELLED &&
                            order.status != OrderStatus.RETURNED
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (order.paymentStatus != PaymentVerificationStatus.VERIFIED) {
                                    Button(
                                        onClick = { onApprovePayment(order.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Aprobar pago")
                                    }
                                } else if (order.status == OrderStatus.READY_TO_SHIP) {
                                    Button(
                                        onClick = { onOpenShipDialog(order) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Despachar")
                                    }
                                } else {
                                    Button(
                                        onClick = { onAdvanceOrder(order.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Avanzar estado")
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onCancelOrder(order.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralAlert)
                                ) {
                                    Text("Cancelar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerCatalogTab(
    products: List<Product>,
    query: String,
    onQueryChange: (String) -> Unit,
    onEditProduct: (Product) -> Unit,
    onQuickRestock: (String) -> Unit,
    onNewProduct: () -> Unit
) {
    val filtered = remember(products, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) products
        else products.filter {
            it.name.lowercase().contains(q) ||
                it.brand.lowercase().contains(q) ||
                it.subcategory.lowercase().contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Buscar en inventario...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Limpiar")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onNewProduct,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Crear")
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { prod ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.24f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = prod.primaryImageRes),
                            contentDescription = prod.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(66.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(prod.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${prod.brand} • ${prod.variants.size} variante(s)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(formatPen(prod.price), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                val stockColor = when {
                                    prod.totalStock <= 0 -> CoralAlert
                                    prod.totalStock <= 8 -> AmberWarning
                                    else -> EmeraldSuccess
                                }
                                Surface(
                                    color = stockColor.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = if (prod.totalStock <= 0) "Agotado" else "Stock: ${prod.totalStock}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = stockColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = { onEditProduct(prod) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Editar producto", tint = MaterialTheme.colorScheme.primary)
                            }
                            TextButton(
                                onClick = { onQuickRestock(prod.id) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("+5 stock", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerPromosTab(
    coupons: List<Coupon>,
    onNewCoupon: () -> Unit,
    onRemoveCoupon: (String) -> Unit,
    onOpenBroadcast: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                onClick = onOpenBroadcast,
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                        .copy(alpha = 0.65f)
                        .compositeOver(MaterialTheme.colorScheme.surface)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enviar aviso promocional a clientes", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Aparecerá al instante en la campana de notificaciones del comprador", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Cupones activos (${coupons.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = onNewCoupon) { Text("+ Crear cupón") }
            }
        }

        items(coupons, key = { it.code }) { coupon ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.24f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = coupon.code,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Text(coupon.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(coupon.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (coupons.size > 1) {
                        IconButton(onClick = { onRemoveCoupon(coupon.code) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Eliminar cupón", tint = CoralAlert)
                        }
                    }
                }
            }
        }
    }
}
