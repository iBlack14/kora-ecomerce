package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.CatalogSeed
import com.example.model.Address
import com.example.model.Brand
import com.example.model.Category
import com.example.model.Product
import com.example.model.PromoBanner
import com.example.ui.components.ProductGridCard
import com.example.ui.components.ServerErrorScreen
import com.example.ui.components.SkeletonHomeShimmer
import com.example.ui.state.StoreUiState
import com.example.ui.theme.CoralAlert

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: StoreUiState,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenExploreWithCategory: (String?) -> Unit,
    onOpenExploreWithBrand: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onQuickAddToCart: (String) -> Unit,
    onSelectDefaultAddress: (String) -> Unit,
    onOpenAddressManager: () -> Unit,
    onRetryServer: () -> Unit
) {
    if (uiState.demoSettings.isServerError) {
        ServerErrorScreen(onRetry = onRetryServer)
        return
    }

    if (uiState.isInitialLoading) {
        SkeletonHomeShimmer()
        return
    }

    var showAddressSheet by remember { mutableStateOf(false) }

    val flashDeals = remember(uiState.products) { uiState.products.filter { "flash_deal" in it.tags } }
    val recommended = remember(uiState.products) { uiState.products.filter { "recommended" in it.tags } }
    val bestSellers = remember(uiState.products) { uiState.products.filter { "bestseller" in it.tags } }
    val newArrivals = remember(uiState.products) { uiState.products.filter { "new" in it.tags } }
    val popular = remember(uiState.products) { uiState.products.filter { "popular" in it.tags } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // 1. Header: Greeting, Delivery Address, Notifications, Profile Avatar + Search Bar
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val firstName = uiState.session.fullName.substringBefore(" ").ifBlank { "Kora" }
                        Text(
                            text = if (uiState.session.isGuest) "Bienvenido a Kora" else "Hola, $firstName",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showAddressSheet = true }
                                .padding(vertical = 2.dp)
                                .testTag("home_address_selector")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = "Ubicación de entrega",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = uiState.defaultAddress?.let { "${it.label} • ${it.street.substringBefore(",")}" }
                                    ?: "Miraflores, Lima",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Cambiar dirección",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_notifications_btn")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (uiState.unreadNotificationsCount > 0) {
                                        Badge(containerColor = CoralAlert, contentColor = Color.White) {
                                            Text(uiState.unreadNotificationsCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (uiState.unreadNotificationsCount > 0) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                                    contentDescription = "Notificaciones"
                                )
                            }
                        }

                        Spacer(Modifier.width(4.dp))

                        Surface(
                            onClick = onOpenProfile,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("home_profile_avatar")
                        ) {
                            if (uiState.session.avatarUri != null) {
                                AsyncImage(
                                    model = uiState.session.avatarUri,
                                    contentDescription = "Mi perfil",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = uiState.session.fullName.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }

                // Prominent Search Bar Trigger
                Surface(
                    onClick = onOpenSearch,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("home_search_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Buscar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Buscar audífonos, relojes, carga Qi2...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 2. Hero Promo Banner + Carousel
        item {
            PromoCarouselSection(
                banners = CatalogSeed.promoBanners,
                onBannerClick = { banner ->
                    when {
                        banner.targetProductId != null -> onOpenProduct(banner.targetProductId)
                        banner.targetCategoryId != null -> onOpenExploreWithCategory(banner.targetCategoryId)
                        else -> onOpenExploreWithCategory(null)
                    }
                }
            )
        }

        // 3. Horizontal Categories Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Categorías",
                    actionLabel = "Ver todo",
                    onAction = { onOpenExploreWithCategory(null) }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(CatalogSeed.categories, key = { it.id }) { cat ->
                        CategoryTile(
                            category = cat,
                            onClick = { onOpenExploreWithCategory(cat.id) }
                        )
                    }
                }
            }
        }

        // 4. Ofertas del día
        item {
            ProductCarouselSection(
                title = "Ofertas del día",
                badgeText = "Solo hoy • Express",
                products = flashDeals,
                favoriteIds = uiState.favoriteIds,
                onSeeAll = { onOpenExploreWithCategory(null) },
                onProductClick = onOpenProduct,
                onToggleFavorite = onToggleFavorite,
                onQuickAdd = onQuickAddToCart
            )
        }

        // 5. Recomendados
        item {
            ProductCarouselSection(
                title = "Recomendados para ti",
                products = recommended,
                favoriteIds = uiState.favoriteIds,
                onSeeAll = { onOpenExploreWithCategory(null) },
                onProductClick = onOpenProduct,
                onToggleFavorite = onToggleFavorite,
                onQuickAdd = onQuickAddToCart
            )
        }

        // 6. Marcas Destacadas
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = "Marcas destacadas")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(CatalogSeed.brands, key = { it.id }) { brand ->
                        BrandCard(
                            brand = brand,
                            onClick = { onOpenExploreWithBrand(brand.name) }
                        )
                    }
                }
            }
        }

        // 7. Más vendidos
        item {
            ProductCarouselSection(
                title = "Los más vendidos",
                products = bestSellers,
                favoriteIds = uiState.favoriteIds,
                onSeeAll = { onOpenExploreWithCategory(null) },
                onProductClick = onOpenProduct,
                onToggleFavorite = onToggleFavorite,
                onQuickAdd = onQuickAddToCart
            )
        }

        // 8. Nuevos ingresos
        item {
            ProductCarouselSection(
                title = "Nuevos ingresos",
                products = newArrivals,
                favoriteIds = uiState.favoriteIds,
                onSeeAll = { onOpenExploreWithCategory(null) },
                onProductClick = onOpenProduct,
                onToggleFavorite = onToggleFavorite,
                onQuickAdd = onQuickAddToCart
            )
        }

        // 9. Populares
        item {
            ProductCarouselSection(
                title = "Populares en Kora",
                products = popular,
                favoriteIds = uiState.favoriteIds,
                onSeeAll = { onOpenExploreWithCategory(null) },
                onProductClick = onOpenProduct,
                onToggleFavorite = onToggleFavorite,
                onQuickAdd = onQuickAddToCart
            )
        }

        // 10. Vistos recientemente
        if (uiState.recentlyViewed.isNotEmpty()) {
            item {
                ProductCarouselSection(
                    title = "Vistos recientemente",
                    products = uiState.recentlyViewed,
                    favoriteIds = uiState.favoriteIds,
                    onSeeAll = null,
                    onProductClick = onOpenProduct,
                    onToggleFavorite = onToggleFavorite,
                    onQuickAdd = onQuickAddToCart
                )
            }
        }
    }

    if (showAddressSheet) {
        ModalBottomSheet(onDismissRequest = { showAddressSheet = false }) {
            AddressPickerSheetContent(
                addresses = uiState.addresses,
                onSelect = { addrId ->
                    onSelectDefaultAddress(addrId)
                    showAddressSheet = false
                },
                onManage = {
                    showAddressSheet = false
                    onOpenAddressManager()
                }
            )
        }
    }
}

@Composable
private fun PromoCarouselSection(
    banners: List<PromoBanner>,
    onBannerClick: (PromoBanner) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp
        ) { page ->
            val banner = banners[page]
            Card(
                onClick = { onBannerClick(banner) },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = banner.imageRes),
                        contentDescription = banner.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFEFE7FF).copy(alpha = 0.96f),
                                        Color(0xFFEFE7FF).copy(alpha = 0.80f),
                                        Color(0xFFEFE7FF).copy(alpha = 0.14f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = Color(0xFFFFF0AD),
                            shape = CircleShape
                        ) {
                            Text(
                                text = banner.badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF281D3B),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = banner.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF281D3B)
                            )
                            Text(
                                text = banner.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF4D4161),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(0.72f)
                            )
                            Spacer(Modifier.height(2.dp))
                            Surface(
                                color = Color(0xFF7950E8),
                                shape = CircleShape
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = banner.ctaLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(banners.size) { i ->
                val active = pagerState.currentPage == i
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(5.dp)
                        .width(if (active) 20.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        )
                )
            }
        }
    }
}

@Composable
private fun CategoryTile(
    category: Category,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(86.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier.size(72.dp)
        ) {
            Image(
                painter = painterResource(id = category.imageRes),
                contentDescription = category.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = category.name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BrandCard(
    brand: Brand,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.width(176.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = brand.origin.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = brand.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = brand.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    badgeText: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            if (badgeText != null) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = Color(0xFFFFF0AD),
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF281D3B),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun ProductCarouselSection(
    title: String,
    badgeText: String? = null,
    products: List<Product>,
    favoriteIds: Set<String>,
    onSeeAll: (() -> Unit)?,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onQuickAdd: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            title = title,
            badgeText = badgeText,
            actionLabel = if (onSeeAll != null) "Explorar" else null,
            onAction = onSeeAll
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products, key = { it.id }) { product ->
                ProductGridCard(
                    product = product,
                    isFavorite = product.id in favoriteIds,
                    onClick = { onProductClick(product.id) },
                    onToggleFavorite = { onToggleFavorite(product.id) },
                    onQuickAdd = { onQuickAdd(product.id) },
                    modifier = Modifier.width(184.dp)
                )
            }
        }
    }
}

@Composable
private fun AddressPickerSheetContent(
    addresses: List<Address>,
    onSelect: (String) -> Unit,
    onManage: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Elige tu ubicación de entrega",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        addresses.forEach { addr ->
            Surface(
                onClick = { onSelect(addr.id) },
                shape = RoundedCornerShape(16.dp),
                color = if (addr.isDefault) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                border = if (addr.isDefault) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = if (addr.isDefault) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(addr.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${addr.street}, ${addr.district}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (addr.isDefault) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Seleccionada",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        Button(
            onClick = onManage,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Administrar o agregar dirección")
        }
    }
}
