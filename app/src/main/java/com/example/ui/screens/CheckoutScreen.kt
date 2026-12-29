package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.example.model.Address
import com.example.model.DeliveryType
import com.example.model.Order
import com.example.model.PaymentType
import com.example.model.PaymentVerificationStatus
import com.example.model.formatPen
import com.example.ui.components.CardNetworkLogo
import com.example.ui.components.CardNumberVisualTransformation
import com.example.ui.components.ExpiryVisualTransformation
import com.example.ui.components.InteractivePaymentCardPreview
import com.example.ui.components.KoraGeoLocation
import com.example.ui.components.KoraInteractiveAddressMap
import com.example.ui.components.MastercardBrandLogo
import com.example.ui.components.PlinBrandLogo
import com.example.ui.components.VisaBrandLogo
import com.example.ui.components.YapeBrandLogo
import com.example.ui.components.detectCardBrand
import com.example.ui.components.geocodeAddressLive
import com.example.ui.components.resolveLocalPeruLocation
import com.example.ui.state.CheckoutDraft
import com.example.ui.state.StoreUiState
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldSuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    uiState: StoreUiState,
    onUpdateDraft: ((CheckoutDraft) -> CheckoutDraft) -> Unit,
    onSaveNewAddress: (Address) -> Unit,
    onConfirmOrder: () -> Unit,
    onTrackOrder: (String) -> Unit,
    onDoneBackHome: () -> Unit,
    onBack: () -> Unit
) {
    val draft = uiState.checkoutDraft
    val completedOrder = draft.completedOrder
    var showNewAddressSheet by remember { mutableStateOf(false) }

    BackHandler {
        if (completedOrder != null) {
            onDoneBackHome()
        } else if (draft.stepIndex > 0) {
            onUpdateDraft { it.copy(stepIndex = it.stepIndex - 1) }
        } else {
            onBack()
        }
    }

    if (completedOrder != null) {
        OrderResultScreen(
            order = completedOrder,
            onTrackOrder = { onTrackOrder(completedOrder.id) },
            onBackHome = onDoneBackHome
        )
        return
    }

    val selectedAddress = uiState.addresses.find { it.id == draft.selectedAddressId } ?: uiState.defaultAddress
    val stepTitles = listOf("Dirección", "Entrega", "Pago", "Confirmar")

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = {
                        if (draft.stepIndex > 0) onUpdateDraft { it.copy(stepIndex = it.stepIndex - 1) }
                        else onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Checkout • Paso ${draft.stepIndex + 1} de 4",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stepTitles[draft.stepIndex],
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = formatPen(uiState.cartPricing.total),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (draft.stepIndex + 1) / 4f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                )
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    val canProceedStep2 = when (draft.selectedPaymentType) {
                        PaymentType.CARD ->
                            draft.cardNumber.filter { it.isDigit() }.length == 16 &&
                                draft.cardExpiry.filter { it.isDigit() }.length == 4 &&
                                draft.cardCvv.filter { it.isDigit() }.length == 3
                        PaymentType.YAPE, PaymentType.PLIN -> draft.yapeOrPlinCode.length >= 4
                        PaymentType.TRANSFER -> draft.transferReference.isNotBlank()
                    }
                    Button(
                        onClick = {
                            if (draft.stepIndex < 3) {
                                onUpdateDraft { it.copy(stepIndex = it.stepIndex + 1) }
                            } else {
                                onConfirmOrder()
                            }
                        },
                        enabled = !draft.isSubmitting && (draft.stepIndex != 2 || canProceedStep2),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("checkout_next_btn")
                    ) {
                        if (draft.isSubmitting) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Text(
                                text = if (draft.stepIndex < 3) "Continuar a ${stepTitles[draft.stepIndex + 1]}"
                                else "Confirmar compra • ${formatPen(uiState.cartPricing.total)}"
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = draft.stepIndex,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            label = "checkoutSteps"
        ) { step ->
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (step) {
                    0 -> {
                        item {
                            Text(
                                text = "Selecciona dónde recibir tu pedido",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(uiState.addresses.size) { idx ->
                            val addr = uiState.addresses[idx]
                            val isSelected = addr.id == (selectedAddress?.id)
                            Surface(
                                onClick = { onUpdateDraft { it.copy(selectedAddressId = addr.id) } },
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                        .copy(alpha = 0.55f)
                                        .compositeOver(MaterialTheme.colorScheme.surface)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 1.8.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    RadioButton(selected = isSelected, onClick = {
                                        onUpdateDraft { it.copy(selectedAddressId = addr.id) }
                                    })
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(addr.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${addr.street}, ${addr.district}", style = MaterialTheme.typography.bodyMedium)
                                        if (addr.reference.isNotBlank()) {
                                            Text("Ref: ${addr.reference}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            OutlinedButton(
                                onClick = { showNewAddressSheet = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Filled.AddLocationAlt, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Agregar nueva dirección y pin en mapa")
                            }
                        }
                    }

                    1 -> {
                        item {
                            Text(
                                text = "Elige el método de entrega",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        DeliveryType.entries.forEach { dType ->
                            item {
                                val selected = draft.deliveryType == dType
                                val effectiveFee = if (dType == DeliveryType.HOME_EXPRESS && uiState.cartPricing.subtotal >= 500.0) 0.0 else dType.fee
                                Surface(
                                    onClick = { onUpdateDraft { it.copy(deliveryType = dType) } },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { onUpdateDraft { it.copy(deliveryType = dType) } }
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(dType.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(dType.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Spacer(Modifier.height(4.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                                Spacer(Modifier.width(4.dp))
                                                Text(dType.eta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                        Text(
                                            text = if (effectiveFee == 0.0) "Gratis" else formatPen(effectiveFee),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (effectiveFee == 0.0) EmeraldSuccess else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        item {
                            Text(
                                text = "Selecciona tu medio de pago",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        PaymentType.entries.forEach { pType ->
                            item {
                                val selected = draft.selectedPaymentType == pType
                                Surface(
                                    onClick = { onUpdateDraft { it.copy(selectedPaymentType = pType) } },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(selected = selected, onClick = {
                                            onUpdateDraft { it.copy(selectedPaymentType = pType) }
                                        })
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(pType.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(pType.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        when (pType) {
                                            PaymentType.YAPE -> YapeBrandLogo(size = 38.dp)
                                            PaymentType.PLIN -> PlinBrandLogo(size = 38.dp)
                                            PaymentType.CARD -> Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                VisaBrandLogo(onDarkSurface = false)
                                                MastercardBrandLogo(circleSize = 18.dp)
                                            }
                                            PaymentType.TRANSFER -> Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.AccountBalance,
                                                    contentDescription = "Transferencia bancaria",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Payment details input
                        item {
                            var isCheckoutCvvFocused by remember { mutableStateOf(false) }
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    when (draft.selectedPaymentType) {
                                        PaymentType.YAPE, PaymentType.PLIN -> {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                if (draft.selectedPaymentType == PaymentType.YAPE) {
                                                    YapeBrandLogo(size = 40.dp)
                                                } else {
                                                    PlinBrandLogo(size = 40.dp)
                                                }
                                                Text(
                                                    text = "Número ${draft.selectedPaymentType.displayName} Kora: 987 654 321 (Kora Studio SAC)",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            Text(
                                                text = "Realiza el pago de ${formatPen(uiState.cartPricing.total)} e ingresa tu código de aprobación para verificación inmediata.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            OutlinedTextField(
                                                value = draft.yapeOrPlinCode,
                                                onValueChange = { if (it.length <= 6) onUpdateDraft { d -> d.copy(yapeOrPlinCode = it) } },
                                                label = { Text("Código de aprobación (6 dígitos)") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        PaymentType.CARD -> {
                                            val rawCardDigits = draft.cardNumber.filter { it.isDigit() }.take(16)
                                            val rawExpiryDigits = draft.cardExpiry.filter { it.isDigit() }.take(4)
                                            val rawCvvDigits = draft.cardCvv.filter { it.isDigit() }.take(3)
                                            val detectedBrand = detectCardBrand(rawCardDigits)

                                            InteractivePaymentCardPreview(
                                                rawDigits = rawCardDigits,
                                                rawExpiry = rawExpiryDigits,
                                                rawCvv = rawCvvDigits,
                                                label = draft.cardHolder,
                                                brand = detectedBrand,
                                                isFlipped = isCheckoutCvvFocused
                                            )

                                            OutlinedTextField(
                                                value = draft.cardHolder,
                                                onValueChange = { onUpdateDraft { d -> d.copy(cardHolder = it.take(28)) } },
                                                label = { Text("Titular o etiqueta de la tarjeta") },
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .onFocusChanged { if (it.isFocused) isCheckoutCvvFocused = false }
                                            )
                                            OutlinedTextField(
                                                value = rawCardDigits,
                                                onValueChange = { input ->
                                                    val digits = input.filter { it.isDigit() }.take(16)
                                                    onUpdateDraft { d -> d.copy(cardNumber = digits) }
                                                },
                                                label = { Text("Número de tarjeta") },
                                                placeholder = { Text("0000 0000 0000 0000") },
                                                visualTransformation = CardNumberVisualTransformation(),
                                                trailingIcon = {
                                                    Box(modifier = Modifier.padding(end = 8.dp)) {
                                                        CardNetworkLogo(brand = detectedBrand, onCardSurface = false)
                                                    }
                                                },
                                                keyboardOptions = KeyboardOptions(
                                                    keyboardType = KeyboardType.Number,
                                                    imeAction = ImeAction.Next
                                                ),
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .onFocusChanged { if (it.isFocused) isCheckoutCvvFocused = false }
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                OutlinedTextField(
                                                    value = rawExpiryDigits,
                                                    onValueChange = { input ->
                                                        val digits = input.filter { it.isDigit() }.take(4)
                                                        onUpdateDraft { d -> d.copy(cardExpiry = digits) }
                                                    },
                                                    label = { Text("Vencimiento") },
                                                    placeholder = { Text("MM/AA") },
                                                    visualTransformation = ExpiryVisualTransformation(),
                                                    keyboardOptions = KeyboardOptions(
                                                        keyboardType = KeyboardType.Number,
                                                        imeAction = ImeAction.Next
                                                    ),
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .onFocusChanged { if (it.isFocused) isCheckoutCvvFocused = false }
                                                )
                                                OutlinedTextField(
                                                    value = rawCvvDigits,
                                                    onValueChange = { input ->
                                                        val digits = input.filter { it.isDigit() }.take(3)
                                                        onUpdateDraft { d -> d.copy(cardCvv = digits) }
                                                    },
                                                    label = { Text("CVV") },
                                                    placeholder = { Text("123") },
                                                    keyboardOptions = KeyboardOptions(
                                                        keyboardType = KeyboardType.Number,
                                                        imeAction = ImeAction.Done
                                                    ),
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .onFocusChanged { isCheckoutCvvFocused = it.isFocused }
                                                )
                                            }
                                        }
                                        PaymentType.TRANSFER -> {
                                            Text(
                                                text = "Cuenta BCP Soles: 193-9948210-0-42 • CCI: 00219300994821004215",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Nota: El pedido se registrará con pago pendiente hasta verificar el abono bancario.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = AmberWarning
                                            )
                                            OutlinedTextField(
                                                value = draft.transferReference,
                                                onValueChange = { onUpdateDraft { d -> d.copy(transferReference = it) } },
                                                label = { Text("N° de operación bancaria") },
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Demo Payment Outcome Tester
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Simulación de validación (Demo)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        PaymentVerificationStatus.entries.forEach { outcome ->
                                            FilterChip(
                                                selected = draft.simulatePaymentOutcome == outcome,
                                                onClick = { onUpdateDraft { d -> d.copy(simulatePaymentOutcome = outcome) } },
                                                label = {
                                                    Text(
                                                        when (outcome) {
                                                            PaymentVerificationStatus.VERIFIED -> "Aprobado"
                                                            PaymentVerificationStatus.PENDING -> "Pendiente"
                                                            PaymentVerificationStatus.REJECTED -> "Rechazado"
                                                        }
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        item {
                            Text(
                                text = "Revisa y confirma tu pedido",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("Productos (${uiState.totalCartCount})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    uiState.cartItems.forEach { item ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${item.quantity}x ${item.product.name} (${item.variant.colorName})",
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(formatPen(item.lineTotal), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    HorizontalDivider()
                                    Text(
                                        text = if (draft.deliveryType == DeliveryType.STORE_PICKUP)
                                            "Recojo en tienda: Kora Studio Miraflores (${draft.deliveryType.eta})"
                                        else "Entrega: ${selectedAddress?.street ?: ""}, ${selectedAddress?.district ?: ""}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "Pago: ${draft.selectedPaymentType.displayName}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    HorizontalDivider()
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Total a pagar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(formatPen(uiState.cartPricing.total), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewAddressSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showNewAddressSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            NewAddressWithMapSheet(
                defaultName = uiState.session.fullName,
                defaultPhone = uiState.session.phone,
                onSave = { addr ->
                    onSaveNewAddress(addr)
                    onUpdateDraft { it.copy(selectedAddressId = addr.id) }
                    showNewAddressSheet = false
                }
            )
        }
    }
}

@Composable
fun NewAddressWithMapSheet(
    defaultName: String,
    defaultPhone: String,
    onSave: (Address) -> Unit
) {
    val context = LocalContext.current
    var label by remember { mutableStateOf("Casa Nueva") }
    var street by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("Miraflores, Lima") }
    var reference by remember { mutableStateOf("") }
    var pinX by remember { mutableFloatStateOf(0.5f) }
    var pinY by remember { mutableFloatStateOf(0.5f) }
    var manualOverride by remember { mutableStateOf(false) }
    var liveGeo by remember { mutableStateOf<KoraGeoLocation?>(null) }
    var isSearchingGeo by remember { mutableStateOf(false) }

    val localGeo = remember(street, district) {
        resolveLocalPeruLocation(street, district)
    }

    LaunchedEffect(street, district) {
        manualOverride = false
        liveGeo = null
        pinX = localGeo.suggestedPinX
        pinY = localGeo.suggestedPinY

        val cleanStreet = street.trim()
        val cleanDistrict = district.trim()
        if (cleanStreet.length >= 3 || cleanDistrict.length >= 3) {
            delay(420)
            isSearchingGeo = true
            val resolved = geocodeAddressLive(context, cleanStreet, cleanDistrict)
            isSearchingGeo = false
            if (resolved != null) {
                liveGeo = resolved
                if (!manualOverride) {
                    pinX = resolved.suggestedPinX
                    pinY = resolved.suggestedPinY
                }
            }
        } else {
            isSearchingGeo = false
        }
    }

    val activeGeo = liveGeo ?: localGeo
    val mapZoom = if (street.trim().length >= 5) 16 else 14

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Nueva dirección de entrega", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("El mapa se actualiza mientras escribes; toca o arrastra el pin para afinar:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        // Interactive Reactive Urban Map Pin Picker
        KoraInteractiveAddressMap(
            pinX = pinX,
            pinY = pinY,
            onPinMoved = { nx, ny ->
                manualOverride = true
                pinX = nx
                pinY = ny
            },
            centerLat = activeGeo.lat,
            centerLon = activeGeo.lon,
            zoomLevel = mapZoom,
            zoneLabel = activeGeo.zoneLabel,
            primaryStreetLabel = activeGeo.primaryStreet,
            landmarkLabel = activeGeo.landmark,
            secondaryStreetLabel = activeGeo.secondaryStreet,
            hasWaterfront = activeGeo.hasWaterfront,
            isSearching = isSearchingGeo,
            isLiveGeocoded = activeGeo.isLiveGeocoded,
            manualOverride = manualOverride,
            onRecenterToAddress = {
                manualOverride = false
                pinX = activeGeo.suggestedPinX
                pinY = activeGeo.suggestedPinY
            }
        )

        OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            label = { Text("Nombre (ej. Casa, Trabajo)") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = street,
            onValueChange = { street = it },
            label = { Text("Dirección exacta y departamento") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = district,
            onValueChange = { district = it },
            label = { Text("Distrito / Ciudad") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = reference,
            onValueChange = { reference = it },
            label = { Text("Referencia para el repartidor") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (street.isNotBlank()) {
                    onSave(
                        Address(
                            id = "addr_${System.currentTimeMillis()}",
                            label = label.ifBlank { "Mi dirección" },
                            recipientName = defaultName,
                            phone = defaultPhone,
                            street = street.trim(),
                            district = district.trim(),
                            reference = reference.trim(),
                            latRatio = pinX,
                            lngRatio = pinY,
                            isDefault = true
                        )
                    )
                }
            },
            enabled = street.isNotBlank(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Guardar dirección")
        }
    }
}

@Composable
private fun OrderResultScreen(
    order: Order,
    onTrackOrder: () -> Unit,
    onBackHome: () -> Unit
) {
    val isRejected = order.paymentStatus == PaymentVerificationStatus.REJECTED
    val isPending = order.paymentStatus == PaymentVerificationStatus.PENDING

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = when {
                isRejected -> MaterialTheme.colorScheme.errorContainer
                isPending -> Color(0xFFFEF3C7)
                else -> MaterialTheme.colorScheme.tertiaryContainer
            },
            shape = CircleShape,
            modifier = Modifier.size(92.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = when {
                        isRejected -> Icons.Filled.ErrorOutline
                        isPending -> Icons.Filled.HourglassTop
                        else -> Icons.Filled.CheckCircle
                    },
                    contentDescription = null,
                    tint = when {
                        isRejected -> CoralAlert
                        isPending -> AmberWarning
                        else -> EmeraldSuccess
                    },
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = when {
                isRejected -> "Pago rechazado"
                isPending -> "Pedido recibido — Pago pendiente"
                else -> "¡Compra confirmada!"
            },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Orden ${order.orderNumber}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = when {
                isRejected -> "La transacción fue rechazada por la entidad financiera. El pedido no figura como pagado; puedes reintentar desde Seguimiento."
                isPending -> "Tu orden quedó reservada, pero no se marcará como pagada hasta verificar el abono."
                else -> "Tu pago fue verificado correctamente. Puedes seguir el progreso y ubicación en vivo."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(28.dp))
        Button(
            onClick = onTrackOrder,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("result_track_order_btn")
        ) {
            Text(if (isRejected) "Ir al pedido y reintentar pago" else "Seguir mi pedido")
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onBackHome,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Volver al inicio")
        }
    }
}
