package com.citraproductions.citrapoint.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.ui.EmptyState
import com.citraproductions.citrapoint.core.ui.LogoBar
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
        LogoBar()
        Column(
            Modifier.verticalScroll(scroll)
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val barShape = RoundedCornerShape(12.dp)
                Row(
                    Modifier.fillMaxWidth().height(48.dp).clip(barShape)
                        .border(1.dp, cs.outline, barShape)
                        .testTag("catalog_search_bar")
                        .clickable { onEvent(CatalogEvent.OpenSearch) }
                        .padding(start = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Search, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        state.query.ifBlank { "Cari produk atau kategori..." },
                        Modifier.weight(1f), fontSize = 16.sp, lineHeight = 24.sp,
                        color = if (state.query.isBlank()) cs.onSurfaceVariant else cs.onSurface,
                        maxLines = 1
                    )
                    if (state.query.isNotBlank()) {
                        IconButton(
                            onClick = { onEvent(CatalogEvent.ClearQuery) },
                            modifier = Modifier.size(40.dp).testTag("catalog_clear_query")
                        ) {
                            Icon(Icons.Default.Close, "Hapus kata kunci", Modifier.size(20.dp))
                        }
                    }
                }
                if (!state.offline) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CatalogChip(
                            label = "Semua", selected = state.selectedCategory == null,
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
            }

            when {
                state.offline -> Box(Modifier.testTag("catalog_offline")) {
                    EmptyState(
                        Icons.Default.WifiOff, "Butuh koneksi untuk mencari",
                        "Periksa koneksi internet kamu, lalu coba lagi.", "Coba lagi",
                        { onEvent(CatalogEvent.Retry) }, Modifier.padding(top = 150.dp),
                        buttonTag = "catalog_retry"
                    )
                }
                state.loading -> Box(Modifier.testTag("catalog_loading")) { SkeletonProducts() }
                state.products.isEmpty() -> Box(Modifier.testTag("catalog_empty")) {
                    EmptyState(
                        Icons.Default.SearchOff, "Produk tidak ditemukan",
                        "Coba kata kunci lain atau ubah kategori.", "Hapus filter",
                        { onEvent(CatalogEvent.ClearFilters) }, Modifier.padding(top = 150.dp),
                        buttonTag = "catalog_clear_filters"
                    )
                }
                else -> {
                    if (state.query.isNotBlank()) {
                        Text(
                            tr("Menampilkan ${state.totalCount} produk", "Showing ${state.totalCount} products"),
                            fontSize = 12.sp, lineHeight = 14.sp, color = cs.onSurfaceVariant,
                            modifier = Modifier.testTag("catalog_result_count")
                        )
                    }
                    ProductGrid(
                        list = state.products,
                        favorites = state.favorites.toList(),
                        onFav = { onEvent(CatalogEvent.ToggleFavorite(it)) },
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
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(8.dp)
    Box(
        Modifier.clip(shape).background(if (selected) cs.primary else Color.Transparent)
            .border(1.dp, cs.outline, shape)
            .testTag(tag)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(label, fontSize = 16.sp, lineHeight = 24.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = if (selected) cs.onPrimary else cs.onSurface)
    }
}
