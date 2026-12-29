package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogSeed
import com.example.model.CatalogFilter
import com.example.model.SortOption
import com.example.model.formatPen
import com.example.ui.components.EmptyOrErrorView
import com.example.ui.components.ProductGridCard
import com.example.ui.components.ProductListCard
import com.example.ui.components.ServerErrorScreen
import com.example.ui.state.StoreUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExploreScreen(
    uiState: StoreUiState,
    onOpenSearch: () -> Unit,
    onUpdateFilter: ((CatalogFilter) -> CatalogFilter) -> Unit,
    onResetFilters: () -> Unit,
    onToggleViewMode: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onQuickAdd: (String) -> Unit,
    onRetryServer: () -> Unit
) {
    if (uiState.demoSettings.isServerError) {
        ServerErrorScreen(onRetry = onRetryServer)
        return
    }

    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    val filter = uiState.catalogFilter
    val products = uiState.filteredProducts
    val activeCategory = CatalogSeed.categories.find { it.id == filter.categoryId }

    val activeFilterCount = listOfNotNull(
        filter.brand,
        if (filter.minPrice > 0 || filter.maxPrice < 3500) "price" else null,
        if (filter.onlyInStock) "stock" else null,
        if (filter.onlyDiscounted) "disc" else null
    ).size

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Search & Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Explorar catálogo",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${products.size} productos",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                onClick = onOpenSearch,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("explore_search_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Buscar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Buscar modelo, marca o accesorio...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Main Categories
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filter.categoryId == null,
                        onClick = { onUpdateFilter { it.copy(categoryId = null, subcategory = null) } },
                        label = { Text("Todo") }
                    )
                }
                items(CatalogSeed.categories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = filter.categoryId == cat.id,
                        onClick = {
                            onUpdateFilter {
                                if (it.categoryId == cat.id) it.copy(categoryId = null, subcategory = null)
                                else it.copy(categoryId = cat.id, subcategory = null)
                            }
                        },
                        label = { Text(cat.name) }
                    )
                }
            }

            // Subcategories if a category is selected
            if (activeCategory != null) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(activeCategory.subcategories) { sub ->
                        FilterChip(
                            selected = filter.subcategory == sub,
                            onClick = {
                                onUpdateFilter {
                                    it.copy(subcategory = if (it.subcategory == sub) null else sub)
                                }
                            },
                            label = { Text(sub) }
                        )
                    }
                }
            }

            // Toolbar: Filter Sheet, Sort, Grid/List Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showFilterSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("explore_filter_btn")
                    ) {
                        Icon(Icons.Filled.FilterList, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (activeFilterCount > 0) "Filtros ($activeFilterCount)" else "Filtros")
                    }

                    Box {
                        OutlinedButton(
                            onClick = { showSortMenu = true },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(filter.sortOption.label)
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            SortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.label) },
                                    onClick = {
                                        onUpdateFilter { it.copy(sortOption = option) }
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onToggleViewMode,
                    modifier = Modifier.testTag("explore_view_toggle")
                ) {
                    Icon(
                        imageVector = if (uiState.isExplorerGrid) Icons.AutoMirrored.Filled.ViewList else Icons.Filled.GridView,
                        contentDescription = if (uiState.isExplorerGrid) "Cambiar a lista" else "Cambiar a cuadrícula"
                    )
                }
            }
        }

        // Catalog Content
        if (products.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyOrErrorView(
                    icon = Icons.Filled.SearchOff,
                    title = "Sin coincidencias",
                    subtitle = "Ningún producto cumple con los filtros actuales. Prueba ampliar el rango o limpiar filtros.",
                    actionLabel = "Limpiar filtros",
                    onAction = onResetFilters
                )
            }
        } else if (uiState.isExplorerGrid) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 165.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(products, key = { it.id }) { product ->
                    ProductGridCard(
                        product = product,
                        isFavorite = product.id in uiState.favoriteIds,
                        onClick = { onOpenProduct(product.id) },
                        onToggleFavorite = { onToggleFavorite(product.id) },
                        onQuickAdd = { onQuickAdd(product.id) }
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(products, key = { it.id }) { product ->
                    ProductListCard(
                        product = product,
                        isFavorite = product.id in uiState.favoriteIds,
                        onClick = { onOpenProduct(product.id) },
                        onToggleFavorite = { onToggleFavorite(product.id) },
                        onQuickAdd = { onQuickAdd(product.id) }
                    )
                }
            }
        }
    }

    if (showFilterSheet) {
        var draftFilter by remember(filter) { mutableStateOf(filter) }

        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filtrar catálogo",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = {
                        draftFilter = CatalogFilter()
                        onResetFilters()
                        showFilterSheet = false
                    }) {
                        Text("Restablecer")
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Rango de precio", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${formatPen(draftFilter.minPrice)} - ${formatPen(draftFilter.maxPrice)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    RangeSlider(
                        value = draftFilter.minPrice.toFloat()..draftFilter.maxPrice.toFloat(),
                        onValueChange = { range ->
                            draftFilter = draftFilter.copy(
                                minPrice = range.start.toDouble(),
                                maxPrice = range.endInclusive.toDouble()
                            )
                        },
                        valueRange = 0f..3500f
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Marca", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = draftFilter.brand == null,
                            onClick = { draftFilter = draftFilter.copy(brand = null) },
                            label = { Text("Todas") }
                        )
                        CatalogSeed.brands.forEach { brand ->
                            FilterChip(
                                selected = draftFilter.brand == brand.name,
                                onClick = {
                                    draftFilter = draftFilter.copy(
                                        brand = if (draftFilter.brand == brand.name) null else brand.name
                                    )
                                },
                                label = { Text(brand.name) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Solo productos disponibles", style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = draftFilter.onlyInStock,
                        onCheckedChange = { draftFilter = draftFilter.copy(onlyInStock = it) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Solo con descuento", style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = draftFilter.onlyDiscounted,
                        onCheckedChange = { draftFilter = draftFilter.copy(onlyDiscounted = it) }
                    )
                }

                Button(
                    onClick = {
                        onUpdateFilter { draftFilter }
                        showFilterSheet = false
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Aplicar filtros")
                }
            }
        }
    }
}
