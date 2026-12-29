package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PaymentMethodInfo
import com.example.model.PaymentType

enum class CardBrand(val displayName: String) {
    GENERIC("Tarjeta"),
    VISA("Visa"),
    MASTERCARD("Mastercard"),
    AMEX("Amex")
}

fun detectCardBrand(rawDigits: String): CardBrand {
    val d = rawDigits.filter { it.isDigit() }
    if (d.isEmpty()) return CardBrand.GENERIC
    if (d.startsWith("4")) return CardBrand.VISA
    if (d.length >= 2) {
        val prefix2 = d.take(2).toIntOrNull()
        if (prefix2 != null && (prefix2 in 51..55 || prefix2 in 22..27)) {
            return CardBrand.MASTERCARD
        }
        if (prefix2 == 34 || prefix2 == 37) {
            return CardBrand.AMEX
        }
    }
    return CardBrand.GENERIC
}

@Composable
fun YapeBrandLogo(modifier: Modifier = Modifier, size: Dp = 42.dp) {
    Image(
        painter = painterResource(id = R.drawable.ic_logo_yape),
        contentDescription = "Logo Yape",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@Composable
fun PlinBrandLogo(modifier: Modifier = Modifier, size: Dp = 42.dp) {
    Image(
        painter = painterResource(id = R.drawable.ic_logo_plin),
        contentDescription = "Logo Plin",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@Composable
fun VisaBrandLogo(
    onDarkSurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(
            id = if (onDarkSurface) R.drawable.ic_logo_visa_white else R.drawable.ic_logo_visa
        ),
        contentDescription = "Logo Visa",
        contentScale = ContentScale.Fit,
        modifier = modifier.height(if (onDarkSurface) 20.dp else 26.dp)
    )
}

@Composable
fun MastercardBrandLogo(
    modifier: Modifier = Modifier,
    circleSize: Dp = 20.dp
) {
    Image(
        painter = painterResource(id = R.drawable.ic_logo_mastercard),
        contentDescription = "Logo Mastercard",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(width = circleSize * 1.6f, height = circleSize)
    )
}

@Composable
fun AmexBrandLogo(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_logo_amex),
        contentDescription = "Logo American Express",
        contentScale = ContentScale.Fit,
        modifier = modifier.height(26.dp)
    )
}

@Composable
fun CardNetworkLogo(
    brand: CardBrand,
    onCardSurface: Boolean,
    modifier: Modifier = Modifier
) {
    when (brand) {
        CardBrand.VISA -> VisaBrandLogo(onDarkSurface = onCardSurface, modifier = modifier)
        CardBrand.MASTERCARD -> MastercardBrandLogo(modifier = modifier, circleSize = if (onCardSurface) 26.dp else 20.dp)
        CardBrand.AMEX -> AmexBrandLogo(modifier = modifier)
        CardBrand.GENERIC -> Icon(
            imageVector = Icons.Filled.CreditCard,
            contentDescription = "Tarjeta",
            tint = if (onCardSurface) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.size(24.dp)
        )
    }
}

@Composable
fun PaymentMethodBrandIcon(
    method: PaymentMethodInfo,
    modifier: Modifier = Modifier
) {
    when (method.type) {
        PaymentType.YAPE -> YapeBrandLogo(modifier = modifier, size = 44.dp)
        PaymentType.PLIN -> PlinBrandLogo(modifier = modifier, size = 44.dp)
        PaymentType.TRANSFER -> Image(
            painter = painterResource(id = R.drawable.ic_logo_transfer),
            contentDescription = "Transferencia bancaria",
            contentScale = ContentScale.Fit,
            modifier = modifier.size(44.dp)
        )
        PaymentType.CARD -> {
            val lower = method.label.lowercase()
            when {
                "visa" in lower -> Image(
                    painter = painterResource(id = R.drawable.ic_logo_visa),
                    contentDescription = "Visa",
                    contentScale = ContentScale.Fit,
                    modifier = modifier.size(width = 44.dp, height = 30.dp)
                )
                "mastercard" in lower -> Surface(
                    color = Color(0xFF1F242E),
                    shape = RoundedCornerShape(10.dp),
                    modifier = modifier.size(width = 44.dp, height = 32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        MastercardBrandLogo(circleSize = 18.dp)
                    }
                }
                "amex" in lower -> Image(
                    painter = painterResource(id = R.drawable.ic_logo_amex),
                    contentDescription = "Amex",
                    contentScale = ContentScale.Fit,
                    modifier = modifier.size(width = 44.dp, height = 32.dp)
                )
                else -> Box(
                    modifier = modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.CreditCard, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun InteractivePaymentCardPreview(
    rawDigits: String,
    rawExpiry: String,
    rawCvv: String,
    label: String,
    brand: CardBrand,
    isFlipped: Boolean,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberPrefersReducedMotion()
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = if (reduceMotion) tween(0) else spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "cardFlip"
    )

    val startColor by animateColorAsState(
        targetValue = when (brand) {
            CardBrand.VISA -> Color(0xFF1D4ED8)
            CardBrand.MASTERCARD -> Color(0xFF232732)
            CardBrand.AMEX -> Color(0xFF0077D9)
            CardBrand.GENERIC -> Color(0xFF7950E8)
        },
        animationSpec = tween(if (reduceMotion) 0 else 320),
        label = "cardStartColor"
    )

    val endColor by animateColorAsState(
        targetValue = when (brand) {
            CardBrand.VISA -> Color(0xFF0F266B)
            CardBrand.MASTERCARD -> Color(0xFF0E1016)
            CardBrand.AMEX -> Color(0xFF00478A)
            CardBrand.GENERIC -> Color(0xFF4B21B5)
        },
        animationSpec = tween(if (reduceMotion) 0 else 320),
        label = "cardEndColor"
    )

    val formattedMaskedNumber = remember(rawDigits) {
        val padded = rawDigits.padEnd(16, '•')
        "${padded.substring(0, 4)}  ${padded.substring(4, 8)}  ${padded.substring(8, 12)}  ${padded.substring(12, 16)}"
    }

    val formattedExpiry = remember(rawExpiry) {
        when {
            rawExpiry.isEmpty() -> "MM/AA"
            rawExpiry.length <= 2 -> "${rawExpiry.padEnd(2, 'M')}/AA"
            else -> "${rawExpiry.substring(0, 2)}/${rawExpiry.substring(2).padEnd(2, 'A')}"
        }
    }

    val formattedCvv = remember(rawCvv) {
        rawCvv.padEnd(3, '•')
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(188.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .shadow(10.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(startColor, endColor)))
    ) {
        if (rotation <= 90f) {
            // FRONT FACE
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Gold EMV Chip
                    Box(
                        modifier = Modifier
                            .size(width = 40.dp, height = 28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFF6D97E), Color(0xFFC99724))
                                )
                            )
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val line = Color(0xFF9C7214).copy(alpha = 0.55f)
                            drawLine(line, Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), 1.5f)
                            drawLine(line, Offset(size.width * 0.35f, 0f), Offset(size.width * 0.35f, size.height), 1.5f)
                            drawLine(line, Offset(size.width * 0.65f, 0f), Offset(size.width * 0.65f, size.height), 1.5f)
                        }
                    }

                    CardNetworkLogo(brand = brand, onCardSurface = true)
                }

                Text(
                    text = formattedMaskedNumber,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    letterSpacing = 1.4.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ETIQUETA",
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = label.trim().ifBlank { "Tu tarjeta" },
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "VENCE",
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = formattedExpiry,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            // BACK FACE — rotated 180° on Y so text is readable left-to-right!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .padding(vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .background(Color(0xFF0B0D12))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "CVV",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = formattedCvv,
                                color = Color(0xFF1F2D3D),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 4.sp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Los 3 dígitos al reverso de tu tarjeta",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 11.sp
                    )
                    CardNetworkLogo(brand = brand, onCardSurface = true)
                }
            }
        }
    }
}

class CardNumberVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = text.text.take(16)
        val out = StringBuilder()
        for (i in trimmed.indices) {
            out.append(trimmed[i])
            if (i % 4 == 3 && i != 15 && i != trimmed.lastIndex) {
                out.append(' ')
            }
        }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 0) return 0
                val spaces = ((offset - 1) / 4).coerceAtMost(3)
                return (offset + spaces).coerceAtMost(out.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val spacesBefore = out.take(offset).count { it == ' ' }
                return (offset - spacesBefore).coerceAtMost(trimmed.length)
            }
        }
        return TransformedText(AnnotatedString(out.toString()), mapping)
    }
}

class ExpiryVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = text.text.take(4)
        val out = if (trimmed.length >= 3) {
            "${trimmed.substring(0, 2)}/${trimmed.substring(2)}"
        } else {
            trimmed
        }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return if (offset <= 2) offset else (offset + 1).coerceAtMost(out.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                return if (offset <= 2) offset.coerceAtMost(trimmed.length) else (offset - 1).coerceAtMost(trimmed.length)
            }
        }
        return TransformedText(AnnotatedString(out), mapping)
    }
}

@Composable
fun AddPaymentMethodSheetContent(
    onClose: () -> Unit,
    onSave: (PaymentMethodInfo) -> Unit
) {
    var selectedType by remember { mutableStateOf(PaymentType.CARD) }
    var cardDigits by remember { mutableStateOf("") }
    var expiryDigits by remember { mutableStateOf("") }
    var cvvDigits by remember { mutableStateOf("") }
    var cardLabel by remember { mutableStateOf("") }
    var phoneDigits by remember { mutableStateOf("") }
    var walletLabel by remember { mutableStateOf("") }
    var isDefault by remember { mutableStateOf(true) }
    var isCvvFocused by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val detectedBrand = remember(cardDigits) { detectCardBrand(cardDigits) }

    val isCardValid = cardDigits.length == 16 && expiryDigits.length == 4 && cvvDigits.length == 3
    val isWalletValid = phoneDigits.length == 9
    val canSave = if (selectedType == PaymentType.CARD) isCardValid else isWalletValid

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Sheet Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Agregar medio de pago",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "Cerrar")
            }
        }

        // Segmented Pill Tabs: Yape | Plin | Tarjeta
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val options = listOf(
                    PaymentType.YAPE to "Yape",
                    PaymentType.PLIN to "Plin",
                    PaymentType.CARD to "Tarjeta"
                )
                options.forEach { (type, title) ->
                    val selected = selectedType == type
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedType = type
                                isCvvFocused = false
                            }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (selectedType == PaymentType.CARD) {
            InteractivePaymentCardPreview(
                rawDigits = cardDigits,
                rawExpiry = expiryDigits,
                rawCvv = cvvDigits,
                label = cardLabel,
                brand = detectedBrand,
                isFlipped = isCvvFocused
            )

            // 1. Etiqueta inicial
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row {
                    Text("Etiqueta ", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text("(opcional)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedTextField(
                    value = cardLabel,
                    onValueChange = { cardLabel = it.take(26) },
                    placeholder = { Text("Ej. Mi tarjeta del BCP") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { if (it.isFocused) isCvvFocused = false }
                )
            }

            // 2. Número de tarjeta
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Número de tarjeta", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = cardDigits,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() }.take(16)
                        cardDigits = filtered
                    },
                    placeholder = { Text("0000 0000 0000 0000") },
                    visualTransformation = CardNumberVisualTransformation(),
                    trailingIcon = {
                        Box(modifier = Modifier.padding(end = 8.dp)) {
                            CardNetworkLogo(brand = detectedBrand, onCardSurface = false)
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { if (it.isFocused) isCvvFocused = false }
                )
            }

            // 3. Vencimiento y CVV
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Vencimiento", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = expiryDigits,
                        onValueChange = { input ->
                            expiryDigits = input.filter { it.isDigit() }.take(4)
                        },
                        placeholder = { Text("MM/AA") },
                        visualTransformation = ExpiryVisualTransformation(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (it.isFocused) isCvvFocused = false }
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("CVV", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = cvvDigits,
                        onValueChange = { input ->
                            cvvDigits = input.filter { it.isDigit() }.take(3)
                        },
                        placeholder = { Text("123") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = {
                            isCvvFocused = false
                            focusManager.clearFocus()
                        }),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isCvvFocused = it.isFocused }
                    )
                }
            }
        } else {
            // Yape or Plin Branded Preview
            val isYape = selectedType == PaymentType.YAPE
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isYape) Color(0xFF6B1E7B) else Color(0xFF0085D6),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isYape) YapeBrandLogo(size = 48.dp) else PlinBrandLogo(size = 48.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = if (isYape) "Billetera Yape" else "Billetera Plin",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (phoneDigits.isEmpty()) "+51 9•• ••• •••" else "+51 $phoneDigits",
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row {
                    Text("Etiqueta ", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text("(opcional)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedTextField(
                    value = walletLabel,
                    onValueChange = { walletLabel = it.take(24) },
                    placeholder = { Text(if (isYape) "Ej. Yape Personal" else "Ej. Plin Interbank") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Número celular vinculado", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = phoneDigits,
                    onValueChange = { input ->
                        phoneDigits = input.filter { it.isDigit() }.take(9)
                    },
                    prefix = { Text("+51 ") },
                    placeholder = { Text("987654321") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Default Checkbox (min 48dp touch height)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable { isDefault = !isDefault },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isDefault,
                onCheckedChange = { isDefault = it }
            )
            Text(
                text = "Usar como método predeterminado",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Save Button
        Button(
            onClick = {
                val method = if (selectedType == PaymentType.CARD) {
                    val last4 = cardDigits.takeLast(4)
                    val exp = "${expiryDigits.substring(0, 2)}/${expiryDigits.substring(2)}"
                    val titlePrefix = cardLabel.trim().ifBlank { detectedBrand.displayName }
                    PaymentMethodInfo(
                        id = "pm_${System.currentTimeMillis()}",
                        type = PaymentType.CARD,
                        label = "$titlePrefix (${detectedBrand.displayName}) •••• $last4",
                        detail = "Expira $exp",
                        isDefault = isDefault
                    )
                } else {
                    val namePrefix = walletLabel.trim().ifBlank { selectedType.displayName }
                    PaymentMethodInfo(
                        id = "pm_${System.currentTimeMillis()}",
                        type = selectedType,
                        label = "$namePrefix • +51 $phoneDigits",
                        detail = selectedType.subtitle,
                        isDefault = isDefault
                    )
                }
                onSave(method)
            },
            enabled = canSave,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Guardar método", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}
