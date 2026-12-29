package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogSeed
import com.example.ui.components.EmptyOrErrorView
import com.example.ui.components.ProductGridCard
import com.example.ui.state.StoreUiState

@Composable
fun FavoritesScreen(
    uiState: StoreUiState,
    onOpenProduct: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onQuickAdd: (String) -> Unit,
    onExploreCatalog: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val favoriteProducts = remember(uiState.favoriteIds, uiState.products) {
        uiState.products.filter { it.id in uiState.favoriteIds }
    }
    val visibleFavorites = remember(favoriteProducts, selectedCategory) {
        if (selectedCategory == null) favoriteProducts
        else favoriteProducts.filter { it.categoryId == selectedCategory }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mis favoritos",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                if (favoriteProducts.isNotEmpty()) {
                    Text(
                        text = "${favoriteProducts.size} guardados",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (favoriteProducts.isNotEmpty()) {
                val presentCategories = CatalogSeed.categories.filter { cat ->
                    favoriteProducts.any { it.categoryId == cat.id }
                }
                if (presentCategories.size > 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("Todos") }
                            )
                        }
                        items(presentCategories, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat.id,
                                onClick = {
                                    selectedCategory = if (selectedCategory == cat.id) null else cat.id
                                },
                                label = { Text(cat.name) }
                            )
                        }
                    }
                }
            }
        }

        if (favoriteProducts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyOrErrorView(
                    icon = Icons.Filled.FavoriteBorder,
                    title = "Guarda tus favoritos",
                    subtitle = "Toca el corazón en cualquier producto para comparar precios, revisar stock o comprarlo después.",
                    actionLabel = "Explorar productos",
                    onAction = onExploreCatalog
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 165.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(visibleFavorites, key = { it.id }) { product ->
                    ProductGridCard(
                        product = product,
                        isFavorite = true,
                        onClick = { onOpenProduct(product.id) },
                        onToggleFavorite = { onToggleFavorite(product.id) },
                        onQuickAdd = { onQuickAdd(product.id) }
                    )
                }
            }
        }
    }
}
