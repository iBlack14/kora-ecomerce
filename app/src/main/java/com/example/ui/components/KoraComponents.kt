package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.GallerySlideStyle
import com.example.model.MainTab
import com.example.model.Product
import com.example.model.ProductVariant
import com.example.model.formatPen
import com.example.ui.state.StoreEvent
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.KoraLavenderSoft
import com.example.ui.theme.KoraPeachSoft
import com.example.ui.theme.KoraPlumInk
import com.example.ui.theme.KoraVioletPrimary
import com.example.ui.theme.KoraYellowButter
import kotlinx.coroutines.delay

@Composable
fun rememberPrefersReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}

@Composable
fun FloatingCartAddedToast(
    event: StoreEvent.CartAddedBanner?,
    onViewCart: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberPrefersReducedMotion()
    val haptic = LocalHapticFeedback.current
    val progressAnim = remember { Animatable(1f) }
    val checkDrawAnim = remember { Animatable(0f) }
    val thumbPopAnim = remember { Animatable(1f) }

    LaunchedEffect(event?.triggerId) {
        if (event != null) {
            progressAnim.snapTo(1f)
            if (reduceMotion) {
                checkDrawAnim.snapTo(1f)
                thumbPopAnim.snapTo(1f)
            } else {
                checkDrawAnim.snapTo(0f)
                thumbPopAnim.snapTo(0.82f)
                thumbPopAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
                checkDrawAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 360)
                )
            }
            progressAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 3000, easing = LinearEasing)
            )
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = event != null,
        enter = if (reduceMotion) {
            fadeIn(tween(90))
        } else {
            slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialOffsetY = { it / 2 }
            ) + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(tween(180))
        },
        exit = if (reduceMotion) {
            fadeOut(tween(90))
        } else {
            slideOutVertically(
                animationSpec = tween(220),
                targetOffsetY = { it / 2 }
            ) + fadeOut(tween(190))
        },
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        if (event != null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF1F1830),
                shadowElevation = 14.dp,
                border = BorderStroke(1.dp, Color(0xFF3E3159)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("floating_cart_toast")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Animated product photo + green self-drawing check badge
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .scale(thumbPopAnim.value)
                        ) {
                            Image(
                                painter = painterResource(id = event.imageRes),
                                contentDescription = event.productName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .align(Alignment.CenterStart)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                            )
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(EmeraldSuccess)
                                    .border(2.dp, Color(0xFF1F1830), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(14.dp)) {
                                    val p = checkDrawAnim.value
                                    val p1 = Offset(size.width * 0.16f, size.height * 0.54f)
                                    val p2 = Offset(size.width * 0.42f, size.height * 0.78f)
                                    val p3 = Offset(size.width * 0.86f, size.height * 0.26f)
                                    val path = Path()
                                    if (p > 0f) {
                                        path.moveTo(p1.x, p1.y)
                                        val firstSeg = (p / 0.42f).coerceIn(0f, 1f)
                                        path.lineTo(
                                            p1.x + (p2.x - p1.x) * firstSeg,
                                            p1.y + (p2.y - p1.y) * firstSeg
                                        )
                                        if (p > 0.42f) {
                                            val secondSeg = ((p - 0.42f) / 0.58f).coerceIn(0f, 1f)
                                            path.lineTo(
                                                p2.x + (p3.x - p2.x) * secondSeg,
                                                p2.y + (p3.y - p2.y) * secondSeg
                                            )
                                        }
                                        drawPath(
                                            path = path,
                                            color = Color.White,
                                            style = Stroke(
                                                width = 2.4.dp.toPx(),
                                                cap = StrokeCap.Round,
                                                join = StrokeJoin.Round
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Añadido al carrito",
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = event.productName,
                                color = Color(0xFFD9D0EE),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onViewCart()
                            },
                            color = Color.White,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("toast_view_cart_btn")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Ver carrito",
                                    color = Color(0xFF7950E8),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // 3-second shrinking purple timer bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressAnim.value.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF7950E8), Color(0xFFA78BFA))
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}

private data class JoyfulToastStyle(
    val title: String,
    val icon: ImageVector,
    val badgeBg: Color,
    val cardBgLight: Color,
    val cardBgDark: Color,
    val borderTint: Color,
    val progressColors: List<Color>
)

@Composable
fun FloatingKoraMessageToast(
    event: StoreEvent.ShowMessage?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberPrefersReducedMotion()
    val progressAnim = remember { Animatable(1f) }
    val iconPopAnim = remember { Animatable(1f) }
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f

    LaunchedEffect(event?.triggerId) {
        if (event != null) {
            progressAnim.snapTo(1f)
            if (reduceMotion) {
                iconPopAnim.snapTo(1f)
            } else {
                iconPopAnim.snapTo(0.74f)
                iconPopAnim.animateTo(
                    targetValue = 1.08f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
                iconPopAnim.animateTo(1f, animationSpec = tween(140))
            }
            progressAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 2700, easing = LinearEasing)
            )
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = event != null,
        enter = if (reduceMotion) {
            fadeIn(tween(90))
        } else {
            slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialOffsetY = { it / 2 }
            ) + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(tween(180))
        },
        exit = if (reduceMotion) {
            fadeOut(tween(90))
        } else {
            slideOutVertically(
                animationSpec = tween(220),
                targetOffsetY = { it / 2 }
            ) + fadeOut(tween(180))
        },
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        if (event != null) {
            val lower = event.message.lowercase()
            val style = remember(event.triggerId) {
                when {
                    event.isError && ("conexión" in lower || "internet" in lower) -> JoyfulToastStyle(
                        title = "Modo sin conexión",
                        icon = Icons.Filled.WifiOff,
                        badgeBg = CoralAlert,
                        cardBgLight = Color(0xFFFFF1EE),
                        cardBgDark = Color(0xFF3A1E22),
                        borderTint = CoralAlert.copy(alpha = 0.45f),
                        progressColors = listOf(CoralAlert, Color(0xFFFFA599))
                    )
                    event.isError -> JoyfulToastStyle(
                        title = "Revisa este detalle",
                        icon = Icons.Filled.ErrorOutline,
                        badgeBg = CoralAlert,
                        cardBgLight = Color(0xFFFFF2F0),
                        cardBgDark = Color(0xFF3A1F23),
                        borderTint = CoralAlert.copy(alpha = 0.45f),
                        progressColors = listOf(CoralAlert, Color(0xFFFFA599))
                    )
                    "vendedor" in lower || "tienda" in lower || "catálogo" in lower || "stock" in lower -> JoyfulToastStyle(
                        title = "Panel de Tienda Kora",
                        icon = Icons.Filled.Storefront,
                        badgeBg = KoraVioletPrimary,
                        cardBgLight = KoraLavenderSoft,
                        cardBgDark = Color(0xFF2B2046),
                        borderTint = KoraVioletPrimary.copy(alpha = 0.45f),
                        progressColors = listOf(KoraVioletPrimary, Color(0xFFFF7869))
                    )
                    "comprador" in lower -> JoyfulToastStyle(
                        title = "Modo Compras",
                        icon = Icons.Filled.ShoppingBag,
                        badgeBg = Color(0xFFFF7869),
                        cardBgLight = KoraPeachSoft,
                        cardBgDark = Color(0xFF3B2421),
                        borderTint = CoralAlert.copy(alpha = 0.45f),
                        progressColors = listOf(CoralAlert, KoraVioletPrimary)
                    )
                    "repartidor" in lower || "camino" in lower -> JoyfulToastStyle(
                        title = "Envío en marcha",
                        icon = Icons.Filled.LocalShipping,
                        badgeBg = KoraVioletPrimary,
                        cardBgLight = KoraLavenderSoft,
                        cardBgDark = Color(0xFF2B2046),
                        borderTint = KoraVioletPrimary.copy(alpha = 0.45f),
                        progressColors = listOf(KoraVioletPrimary, EmeraldSuccess)
                    )
                    "cupón" in lower || "descuento" in lower -> JoyfulToastStyle(
                        title = "Beneficio activo",
                        icon = Icons.Filled.LocalOffer,
                        badgeBg = AmberWarning,
                        cardBgLight = KoraYellowButter,
                        cardBgDark = Color(0xFF382E15),
                        borderTint = AmberWarning.copy(alpha = 0.5f),
                        progressColors = listOf(AmberWarning, KoraVioletPrimary)
                    )
                    "aviso" in lower -> JoyfulToastStyle(
                        title = "Promoción enviada",
                        icon = Icons.Filled.Campaign,
                        badgeBg = KoraVioletPrimary,
                        cardBgLight = KoraLavenderSoft,
                        cardBgDark = Color(0xFF2B2046),
                        borderTint = KoraVioletPrimary.copy(alpha = 0.45f),
                        progressColors = listOf(KoraVioletPrimary, AmberWarning)
                    )
                    "favorito" in lower -> JoyfulToastStyle(
                        title = "Tus favoritos",
                        icon = Icons.Filled.Favorite,
                        badgeBg = CoralAlert,
                        cardBgLight = KoraPeachSoft,
                        cardBgDark = Color(0xFF3A2125),
                        borderTint = CoralAlert.copy(alpha = 0.45f),
                        progressColors = listOf(CoralAlert, Color(0xFFFFB2A6))
                    )
                    "hola" in lower || "bienvenido" in lower || "cuenta" in lower -> JoyfulToastStyle(
                        title = "¡Qué gusto verte!",
                        icon = Icons.Filled.AutoAwesome,
                        badgeBg = KoraVioletPrimary,
                        cardBgLight = KoraLavenderSoft,
                        cardBgDark = Color(0xFF2C2147),
                        borderTint = KoraVioletPrimary.copy(alpha = 0.45f),
                        progressColors = listOf(KoraVioletPrimary, Color(0xFFFF7869))
                    )
                    else -> JoyfulToastStyle(
                        title = "¡Todo listo!",
                        icon = Icons.Filled.Check,
                        badgeBg = EmeraldSuccess,
                        cardBgLight = Color(0xFFECFAF4),
                        cardBgDark = Color(0xFF163329),
                        borderTint = EmeraldSuccess.copy(alpha = 0.45f),
                        progressColors = listOf(EmeraldSuccess, KoraVioletPrimary)
                    )
                }
            }

            val cardBg = if (isDarkTheme) style.cardBgDark else style.cardBgLight
            val titleColor = if (isDarkTheme) Color(0xFFFFFBF5) else KoraPlumInk
            val subtitleColor = if (isDarkTheme) Color(0xFFDAD0EE) else KoraPlumInk.copy(alpha = 0.80f)

            Surface(
                onClick = onDismiss,
                shape = RoundedCornerShape(22.dp),
                color = cardBg,
                shadowElevation = 12.dp,
                border = BorderStroke(1.2.dp, style.borderTint),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("floating_kora_message_toast")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .scale(iconPopAnim.value)
                                .clip(CircleShape)
                                .background(style.badgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = style.icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = style.title,
                                color = titleColor,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = event.message,
                                color = subtitleColor,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Cerrar aviso",
                                tint = subtitleColor.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .background(style.borderTint.copy(alpha = 0.16f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressAnim.value.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(Brush.horizontalGradient(style.progressColors))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KoraLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    primaryColor: Color = Color(0xFF281D3B),
    accentColor: Color = Color(0xFF7950E8)
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Left vertical pillar of K
        val stem = Path().apply {
            moveTo(w * 0.22f, h * 0.16f)
            lineTo(w * 0.36f, h * 0.22f)
            lineTo(w * 0.36f, h * 0.84f)
            lineTo(w * 0.22f, h * 0.78f)
            close()
        }
        drawPath(stem, color = primaryColor)

        // Upper prism wing
        val upperWing = Path().apply {
            moveTo(w * 0.40f, h * 0.48f)
            lineTo(w * 0.64f, h * 0.16f)
            lineTo(w * 0.80f, h * 0.16f)
            lineTo(w * 0.44f, h * 0.50f)
            close()
        }
        drawPath(upperWing, color = primaryColor)

        // Sapphire prism core
        val core = Path().apply {
            moveTo(w * 0.40f, h * 0.50f)
            lineTo(w * 0.76f, h * 0.20f)
            lineTo(w * 0.66f, h * 0.52f)
            lineTo(w * 0.78f, h * 0.84f)
            lineTo(w * 0.60f, h * 0.84f)
            close()
        }
        drawPath(core, color = accentColor)
    }
}

@Composable
fun KoraProductVisual(
    product: Product,
    variant: ProductVariant? = null,
    slideStyle: GallerySlideStyle = GallerySlideStyle.STUDIO_PHOTO,
    modifier: Modifier = Modifier
) {
    val activeVariant = variant ?: product.variants.firstOrNull()
    val tintColor = activeVariant?.let { Color(it.colorHex) } ?: MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        when (slideStyle) {
            GallerySlideStyle.STUDIO_PHOTO -> {
                Image(
                    painter = painterResource(id = product.primaryImageRes),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    colorFilter = if (!product.isAvailable) {
                        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.25f) })
                    } else null
                )
            }

            GallerySlideStyle.COLOR_SHOWCASE -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    tintColor.copy(alpha = 0.28f),
                                    MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        )
                )
                Image(
                    painter = painterResource(id = product.primaryImageRes),
                    contentDescription = "${product.name} — ${activeVariant?.colorName ?: ""}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
                if (activeVariant != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = CircleShape,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(tintColor)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Acabado ${activeVariant.colorName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            GallerySlideStyle.TECH_BLUEPRINT -> {
                val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 28.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                        y += step
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "ESPECIFICACIÓN TÉCNICA • ${product.brand.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        product.specs.entries.take(4).forEach { (k, v) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = k,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = v,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 12.dp)
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductGridCard(
    product: Product,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onQuickAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.12f)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            ) {
                KoraProductVisual(
                    product = product,
                    modifier = Modifier.fillMaxSize()
                )

                // Discount or Out of Stock Pill
                if (!product.isAvailable) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Agotado",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else if (product.discountPercent > 0) {
                    Surface(
                        color = CoralAlert,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "-${product.discountPercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Favorite button (48dp target)
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleFavorite()
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .minimumInteractiveComponentSize()
                        .testTag("fav_btn_${product.id}")
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "Quitar de favoritos" else "Agregar a favoritos",
                            tint = if (isFavorite) CoralAlert else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(7.dp)
                                .size(18.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = product.brand,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = String.format(java.util.Locale.US, "%.1f", product.rating),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = product.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        if (product.originalPrice != null) {
                            Text(
                                text = formatPen(product.originalPrice),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                        Text(
                            text = formatPen(product.price),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    var addTrigger by remember { mutableIntStateOf(0) }
                    var showAddedCheck by remember { mutableStateOf(false) }
                    val reduceMotion = rememberPrefersReducedMotion()
                    val addScale = remember { Animatable(1f) }

                    LaunchedEffect(addTrigger) {
                        if (addTrigger > 0) {
                            showAddedCheck = true
                            if (!reduceMotion) {
                                addScale.snapTo(0.86f)
                                addScale.animateTo(
                                    targetValue = 1.12f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                                )
                                addScale.animateTo(1f, animationSpec = tween(140))
                            }
                            delay(1300)
                            showAddedCheck = false
                        }
                    }

                    val addBgColor by animateColorAsState(
                        targetValue = when {
                            !product.isAvailable -> MaterialTheme.colorScheme.surfaceVariant
                            showAddedCheck -> EmeraldSuccess
                            else -> MaterialTheme.colorScheme.primary
                        },
                        animationSpec = tween(if (reduceMotion) 0 else 220),
                        label = "quickAddBg"
                    )

                    Surface(
                        onClick = {
                            if (product.isAvailable) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                addTrigger++
                                onQuickAdd()
                            }
                        },
                        enabled = product.isAvailable,
                        shape = CircleShape,
                        color = addBgColor,
                        modifier = Modifier
                            .size(44.dp)
                            .scale(addScale.value)
                            .minimumInteractiveComponentSize()
                            .testTag("quick_add_${product.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedContent(
                                targetState = showAddedCheck,
                                transitionSpec = {
                                    (scaleIn(tween(160)) + fadeIn(tween(140))) togetherWith
                                        (scaleOut(tween(120)) + fadeOut(tween(120)))
                                },
                                label = "quickAddIcon"
                            ) { added ->
                                Icon(
                                    imageVector = if (added) Icons.Filled.Check else Icons.Filled.Add,
                                    contentDescription = "Añadir ${product.name} al carrito",
                                    tint = if (product.isAvailable) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductListCard(
    product: Product,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onQuickAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                KoraProductVisual(product = product, modifier = Modifier.fillMaxSize())
                if (product.discountPercent > 0 && product.isAvailable) {
                    Surface(
                        color = CoralAlert,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = "-${product.discountPercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.brand,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "${product.rating} (${product.reviewCount})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = product.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatPen(product.price),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (product.originalPrice != null) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = formatPen(product.originalPrice),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleFavorite()
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorito",
                                tint = if (isFavorite) CoralAlert else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        var listAddTrigger by remember { mutableIntStateOf(0) }
                        var showListCheck by remember { mutableStateOf(false) }
                        val listReduceMotion = rememberPrefersReducedMotion()

                        LaunchedEffect(listAddTrigger) {
                            if (listAddTrigger > 0) {
                                showListCheck = true
                                delay(1300)
                                showListCheck = false
                            }
                        }

                        val listAddBg by animateColorAsState(
                            targetValue = when {
                                !product.isAvailable -> MaterialTheme.colorScheme.surfaceVariant
                                showListCheck -> EmeraldSuccess
                                else -> MaterialTheme.colorScheme.primary
                            },
                            animationSpec = tween(if (listReduceMotion) 0 else 220),
                            label = "listAddBg"
                        )

                        Surface(
                            onClick = {
                                if (product.isAvailable) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    listAddTrigger++
                                    onQuickAdd()
                                }
                            },
                            enabled = product.isAvailable,
                            shape = RoundedCornerShape(12.dp),
                            color = listAddBg,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (showListCheck && product.isAvailable) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = when {
                                        !product.isAvailable -> "Agotado"
                                        showListCheck -> "Listo"
                                        else -> "Añadir"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (product.isAvailable) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SkeletonHomeShimmer(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "skeleton")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmerAlpha"
    )
    val shimmerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(shimmerColor)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(shimmerColor)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(shimmerColor)
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(2) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(220.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(shimmerColor)
                )
            }
        }
    }
}

@Composable
fun OfflineBanner(
    visible: Boolean,
    onReconnect: () -> Unit
) {
    AnimatedVisibility(visible = visible) {
        Surface(
            color = CoralAlert,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.WifiOff,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Sin conexión a internet. Navegando modo caché.",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
                Text(
                    text = "Reconectar",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { onReconnect() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyOrErrorView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = CircleShape,
            modifier = Modifier.size(84.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(38.dp)
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(22.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(actionLabel)
            }
        }
        if (secondaryActionLabel != null && onSecondaryAction != null) {
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onSecondaryAction,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(secondaryActionLabel)
            }
        }
    }
}

@Composable
fun ServerErrorScreen(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        EmptyOrErrorView(
            icon = Icons.Filled.CloudOff,
            title = "Error temporal de servidor",
            subtitle = "No pudimos sincronizar la información en este momento. Tus datos locales siguen seguros.",
            actionLabel = "Reintentar conexión",
            onAction = onRetry
        )
    }
}

@Composable
fun KoraBottomBar(
    currentTab: MainTab,
    cartCount: Int,
    cartPulseTrigger: Int,
    onSelectTab: (MainTab) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val reduceMotion = rememberPrefersReducedMotion()
    val badgeScale = remember { Animatable(1f) }

    LaunchedEffect(cartPulseTrigger, cartCount) {
        if (cartPulseTrigger > 0 && cartCount > 0 && !reduceMotion) {
            badgeScale.snapTo(1f)
            badgeScale.animateTo(
                targetValue = 1.38f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            badgeScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(36.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                        else Color.Transparent,
                        animationSpec = tween(if (reduceMotion) 0 else 220),
                        label = "pillColor_${tab.route}"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                        animationSpec = tween(if (reduceMotion) 0 else 220),
                        label = "contentColor_${tab.route}"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected && !reduceMotion) 1.06f else 1.0f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "iconScale_${tab.route}"
                    )

                    val icon = when (tab) {
                        MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                        MainTab.EXPLORE -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
                        MainTab.FAVORITES -> if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
                        MainTab.CART -> if (selected) Icons.Filled.ShoppingBag else Icons.Outlined.ShoppingBag
                        MainTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(30.dp))
                            .background(pillColor)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTab(tab)
                            }
                            .minimumInteractiveComponentSize()
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("nav_tab_${tab.route}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            if (tab == MainTab.CART && cartCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = CoralAlert,
                                            contentColor = Color.White,
                                            modifier = Modifier.scale(badgeScale.value)
                                        ) {
                                            AnimatedContent(
                                                targetState = cartCount,
                                                transitionSpec = {
                                                    if (reduceMotion) {
                                                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                                    } else {
                                                        (slideInVertically { -it } + fadeIn(tween(160))) togetherWith
                                                            (slideOutVertically { it } + fadeOut(tween(120)))
                                                    }
                                                },
                                                label = "cartBadgeCount"
                                            ) { count ->
                                                Text(
                                                    text = if (count > 99) "99+" else count.toString(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = tab.label,
                                        tint = contentColor,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .scale(iconScale)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    tint = contentColor,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .scale(iconScale)
                                )
                            }

                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KoraNavigationRail(
    currentTab: MainTab,
    cartCount: Int,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Spacer(Modifier.height(16.dp))
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                KoraLogoMark(
                    size = 30.dp,
                    primaryColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    accentColor = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        MainTab.entries.forEach { tab ->
            val selected = currentTab == tab
            val icon = when (tab) {
                MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                MainTab.EXPLORE -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
                MainTab.FAVORITES -> if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
                MainTab.CART -> if (selected) Icons.Filled.ShoppingBag else Icons.Outlined.ShoppingBag
                MainTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    if (tab == MainTab.CART && cartCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge { Text(cartCount.toString()) }
                            }
                        ) {
                            Icon(icon, contentDescription = tab.label)
                        }
                    } else {
                        Icon(icon, contentDescription = tab.label)
                    }
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) }
            )
        }
    }
}
