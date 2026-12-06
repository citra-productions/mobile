package com.citraproductions.citrapoint.feature.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.ui.CitraSearchField
import com.citraproductions.citrapoint.core.ui.CitraTabHeader
import com.citraproductions.citrapoint.core.ui.EmptyState
import com.citraproductions.citrapoint.core.ui.PaginationBar
import com.citraproductions.citrapoint.core.ui.ProductGrid
import com.citraproductions.citrapoint.core.ui.SkeletonProducts
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.clampPage
import com.citraproductions.citrapoint.core.ui.pageCount
import com.citraproductions.citrapoint.core.ui.pageItems
import com.citraproductions.citrapoint.core.ui.tr
import kotlinx.coroutines.launch

@Composable
fun CatalogRoute(
    vm: AppViewModel,
    onOpenProduct: (String) -> Unit,
    onOpenInput: () -> Unit
) {
    val app by vm.ui.collectAsStateWithLifecycle()
    var page by rememberSaveable { mutableIntStateOf(1) }
    var lastQuery by rememberSaveable { mutableStateOf(vm.query) }
    var lastChip by rememberSaveable { mutableStateOf(vm.chip.orEmpty()) }

    val filtered = app.filtered(vm.query, vm.chip)
    val totalPages = pageCount(filtered.size)
    val currentPage = clampPage(page, filtered.size)

    // Reset halaman hanya saat filter benar-benar berubah, bukan saat layar dipulihkan.
    LaunchedEffect(vm.query, vm.chip) {
        if (vm.query != lastQuery || vm.chip.orEmpty() != lastChip) {
            page = 1
            lastQuery = vm.query
            lastChip = vm.chip.orEmpty()
        }
    }
    LaunchedEffect(filtered.size) { if (page > totalPages) page = totalPages }

    CatalogContent(
        state = CatalogUiState(
            loading = app.isLoading && app.products.isEmpty(),
            offline = app.isOffline,
            products = pageItems(filtered, currentPage),
            categories = app.categories,
            favorites = app.favorites.toSet(),
            query = vm.query,
            selectedCategory = vm.chip,
            page = currentPage,
            totalPages = totalPages,
            totalCount = filtered.size
        ),
        onEvent = { event ->
            when (event) {
                CatalogEvent.OpenSearch -> onOpenInput()
                CatalogEvent.ClearQuery -> vm.query = ""
                CatalogEvent.ClearFilters -> {
                    vm.query = ""
                    vm.chip = null
                }
                is CatalogEvent.SelectCategory -> vm.chip = event.id
                is CatalogEvent.ToggleFavorite -> vm.toggleFav(event.id)
                is CatalogEvent.OpenProduct -> onOpenProduct(event.id)
                is CatalogEvent.ChangePage -> page = event.page
                CatalogEvent.Retry -> vm.load()
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogContent(
    state: CatalogUiState,
    onEvent: (CatalogEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()

    Column(modifier.fillMaxSize().testTag("catalog_screen")) {
        CitraTabHeader(tr("Katalog", "Catalog"))
        Column(
            Modifier.verticalScroll(scroll)
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CitraSearchField(
                query = state.query,
                placeholder = tr("Cari produk atau kategori...", "Search products or categories..."),
                onClick = { onEvent(CatalogEvent.OpenSearch) },
                tag = "catalog_search_bar",
                onClear = { onEvent(CatalogEvent.ClearQuery) },
                clearTag = "catalog_clear_query"
            )
            if (!state.offline) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CatalogChip(
                        label = tr("Semua", "All"), selected = state.selectedCategory == null,
                        tag = "catalog_chip_all",
                        onClick = { onEvent(CatalogEvent.SelectCategory(null)) }
                    )
                    state.categories.forEach { category ->
                        CatalogChip(
                            label = category.name,
                            selected = state.selectedCategory == category.id,
                            tag = "catalog_chip_${category.id}",
                            onClick = { onEvent(CatalogEvent.SelectCategory(category.id)) }
                        )
                    }
                }
            }

            when {
                state.offline -> Box(Modifier.testTag("catalog_offline")) {
                    EmptyState(
                        Icons.Default.WifiOff, tr("Butuh koneksi untuk mencari", "Connection needed to search"),
                        tr(
                            "Periksa koneksi internet kamu, lalu coba lagi.",
                            "Check your internet connection, then try again."
                        ),
                        tr("Coba lagi", "Try again"),
                        { onEvent(CatalogEvent.Retry) }, Modifier.padding(top = 96.dp),
                        buttonTag = "catalog_retry"
                    )
                }
                state.loading -> Box(Modifier.testTag("catalog_loading")) { SkeletonProducts() }
                state.products.isEmpty() -> Box(Modifier.testTag("catalog_empty")) {
                    EmptyState(
                        Icons.Default.SearchOff, tr("Produk tidak ditemukan", "No products found"),
                        tr(
                            "Coba kata kunci lain atau ubah kategori.",
                            "Try another keyword or change the category."
                        ),
                        tr("Hapus filter", "Clear filters"),
                        { onEvent(CatalogEvent.ClearFilters) }, Modifier.padding(top = 96.dp),
                        buttonTag = "catalog_clear_filters"
                    )
                }
                else -> {
                    if (state.query.isNotBlank()) {
                        Text(
                            tr(
                                "Menampilkan ${state.totalCount} produk",
                                "Showing ${state.totalCount} products"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.testTag("catalog_result_count")
                        )
                    }
                    ProductGrid(
                        list = state.products,
                        favorites = state.favorites.toList(),
                        onFav = { onEvent(CatalogEvent.ToggleFavorite(it)) },
                        gap = 12.dp,
                        itemTagPrefix = "catalog_product",
                        firstItemTag = "catalog_first_product",
                        favTagPrefix = "catalog_favorite"
                    ) { onEvent(CatalogEvent.OpenProduct(it.id)) }
                    PaginationBar(
                        page = state.page,
                        totalPages = state.totalPages,
                        onPage = {
                            onEvent(CatalogEvent.ChangePage(it))
                            scope.launch { scroll.animateScrollTo(0) }
                        },
                        tagPrefix = "catalog"
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogChip(label: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        modifier = Modifier.testTag(tag),
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}
