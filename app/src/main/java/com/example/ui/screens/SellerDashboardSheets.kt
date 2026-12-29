package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogSeed
import com.example.model.Coupon
import com.example.model.Product
import com.example.model.ProductVisualType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerEditProductSheet(
    product: Product,
    onDismiss: () -> Unit,
    onSave: (newPrice: Double, newOriginalPrice: Double?, variantStocks: Map<String, Int>) -> Unit
) {
    var priceText by remember(product.id) { mutableStateOf(product.price.toInt().toString()) }
    var originalPriceText by remember(product.id) {
        mutableStateOf(product.originalPrice?.toInt()?.toString() ?: "")
    }
    val variantStocks = remember(product.id) {
        mutableStateMapOf<String, Int>().apply {
            product.variants.forEach { put(it.id, it.stock) }
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Editar: ${product.name}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Los cambios en precio y stock se reflejan al instante en la vista de comprador.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { input -> priceText = input.filter { it.isDigit() || it == '.' }.take(7) },
                    label = { Text("Precio venta (S/)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = originalPriceText,
                    onValueChange = { input -> originalPriceText = input.filter { it.isDigit() || it == '.' }.take(7) },
                    label = { Text("Antes (opcional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "Stock por variante",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            product.variants.forEach { variant ->
                val stock = variantStocks[variant.id] ?: variant.stock
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(variant.colorName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(variant.modelOrSize, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { variantStocks[variant.id] = (stock - 1).coerceAtLeast(0) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Reducir stock")
                            }
                            Text(
                                text = "$stock u.",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(
                                onClick = { variantStocks[variant.id] = stock + 1 },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Aumentar stock")
                            }
                        }
                    }
                }
            }

            val parsedPrice = priceText.toDoubleOrNull()
            Button(
                onClick = {
                    if (parsedPrice != null && parsedPrice > 0.0) {
                        onSave(
                            parsedPrice,
                            originalPriceText.toDoubleOrNull(),
                            variantStocks.toMap()
                        )
                    }
                },
                enabled = parsedPrice != null && parsedPrice > 0.0,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Guardar cambios en tienda")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerNewProductSheet(
    onDismiss: () -> Unit,
    onCreate: (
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
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("Kora Audio") }
    var selectedCatId by remember { mutableStateOf(CatalogSeed.categories.first().id) }
    var priceText by remember { mutableStateOf("299") }
    var originalPriceText by remember { mutableStateOf("359") }
    var stockCount by remember { mutableIntStateOf(15) }
    var description by remember { mutableStateOf("") }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Publicar nuevo producto",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre del producto") },
                placeholder = { Text("Ej. Kora AirPods Max Studio") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("Subtítulo corto") },
                placeholder = { Text("Ej. Audio espacial inalámbrico") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text("Marca") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Categoría", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CatalogSeed.categories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCatId == cat.id,
                        onClick = { selectedCatId = cat.id },
                        label = { Text(cat.name) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { input -> priceText = input.filter { it.isDigit() || it == '.' }.take(7) },
                    label = { Text("Precio (S/)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = originalPriceText,
                    onValueChange = { input -> originalPriceText = input.filter { it.isDigit() || it == '.' }.take(7) },
                    label = { Text("Antes (S/)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Stock inicial", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { stockCount = (stockCount - 1).coerceAtLeast(1) }) {
                        Icon(Icons.Filled.Remove, contentDescription = "Menos stock")
                    }
                    Text("$stockCount u.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { stockCount += 1 }) {
                        Icon(Icons.Filled.Add, contentDescription = "Más stock")
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción para el cliente") },
                minLines = 2,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            val parsedPrice = priceText.toDoubleOrNull()
            Button(
                onClick = {
                    val cat = CatalogSeed.categories.find { it.id == selectedCatId } ?: CatalogSeed.categories.first()
                    val visual = when (selectedCatId) {
                        "audio_over_ear" -> ProductVisualType.HEADPHONES
                        "earbuds" -> ProductVisualType.EARBUDS
                        "wearables" -> ProductVisualType.SMARTWATCH
                        "speakers" -> ProductVisualType.SPEAKER
                        "charging" -> ProductVisualType.CHARGER
                        else -> ProductVisualType.USB_HUB
                    }
                    if (name.isNotBlank() && parsedPrice != null && parsedPrice > 0.0) {
                        onCreate(
                            name,
                            subtitle,
                            brand,
                            selectedCatId,
                            cat.subcategories.firstOrNull() ?: cat.name,
                            parsedPrice,
                            originalPriceText.toDoubleOrNull(),
                            stockCount,
                            description,
                            visual
                        )
                    }
                },
                enabled = name.isNotBlank() && parsedPrice != null && parsedPrice > 0.0,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Publicar producto en Kora")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerNewCouponSheet(
    onDismiss: () -> Unit,
    onCreate: (Coupon) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var percentText by remember { mutableStateOf("15") }
    var minSubtotalText by remember { mutableStateOf("150") }
    var freeShipping by remember { mutableStateOf(true) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Crear cupón promocional", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = code,
                onValueChange = { code = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(14) },
                label = { Text("Código del cupón (ej. CHICLAYO20)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título breve") },
                placeholder = { Text("Ej. 15% de descuento en toda la tienda") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = percentText,
                    onValueChange = { input -> percentText = input.filter { it.isDigit() }.take(2) },
                    label = { Text("Descuento (%)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = minSubtotalText,
                    onValueChange = { input -> minSubtotalText = input.filter { it.isDigit() }.take(5) },
                    label = { Text("Compra mínima (S/)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Incluye envío express gratis", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = freeShipping, onCheckedChange = { freeShipping = it })
            }
            Button(
                onClick = {
                    val pct = (percentText.toIntOrNull() ?: 0).coerceIn(0, 90)
                    val minSub = (minSubtotalText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                    if (code.length >= 3) {
                        onCreate(
                            Coupon(
                                code = code,
                                title = title.ifBlank { if (pct > 0) "$pct% de descuento" else "Envío gratis" },
                                description = "Válido en compras desde S/ ${minSub.toInt()}${if (freeShipping) " con envío gratis incluido." else "."}",
                                discountPercent = pct,
                                flatDiscount = 0.0,
                                minSubtotal = minSub,
                                freeShipping = freeShipping
                            )
                        )
                    }
                },
                enabled = code.length >= 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Activar cupón")
            }
        }
    }
}

@Composable
fun SellerAssignCourierDialog(
    orderNumber: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val presets = listOf(
        "Carlos Ramos (Kora Express)",
        "Lucía Torres (Moto Flash)",
        "Diego Salazar (Courier Perú)"
    )
    var selected by remember { mutableStateOf(presets.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("Despachar $orderNumber") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Elige el repartidor asignado para poner la orden En camino:", style = MaterialTheme.typography.bodySmall)
                presets.forEach { courier ->
                    Surface(
                        onClick = { selected = courier },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected == courier) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (selected == courier) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = courier,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected == courier) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(selected) }) {
                Text("Confirmar envío")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun SellerBroadcastPromoDialog(
    onDismiss: () -> Unit,
    onSend: (title: String, message: String) -> Unit
) {
    var title by remember { mutableStateOf("Oferta Relámpago Kora") }
    var message by remember { mutableStateOf("Aprovecha envíos gratis hoy y hasta 20% dscto en audio y smartwatches.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Notificar a clientes") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título del aviso") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Mensaje promocional") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank() && message.isNotBlank()) onSend(title, message) },
                enabled = title.isNotBlank() && message.isNotBlank()
            ) {
                Text("Enviar aviso")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
