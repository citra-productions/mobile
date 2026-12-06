package com.citraproductions.citrapoint.feature.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.ui.CitraTabHeader
import com.citraproductions.citrapoint.core.ui.EmptyState
import com.citraproductions.citrapoint.core.ui.PaginationBar
import com.citraproductions.citrapoint.core.ui.ProductGrid
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.clampPage
import com.citraproductions.citrapoint.core.ui.pageCount
import com.citraproductions.citrapoint.core.ui.pageItems
import com.citraproductions.citrapoint.core.ui.tr
import kotlinx.coroutines.launch

@Composable
fun FavoritesScreen(
    vm: AppViewModel,
    onOpenProduct: (String) -> Unit,
    onBrowse: () -> Unit
) {
    val state by vm.ui.collectAsStateWithLifecycle()
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    var page by rememberSaveable { mutableIntStateOf(1) }
    val list = state.favoriteProducts
    val totalPages = pageCount(list.size)
    val currentPage = clampPage(page, list.size)

    LaunchedEffect(list.size) { if (page > totalPages) page = totalPages }

    Column(Modifier.fillMaxSize().testTag("favorites_screen")) {
        CitraTabHeader(tr("Favorit", "Favorites"))
        if (list.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyState(
                    Icons.Outlined.StarBorder, tr("Belum ada Favorit", "No Favorites Yet"),
                    tr(
                        "Ketuk ikon bintang pada produk untuk menyimpannya di sini.",
                        "Tap the star icon on a product to save it here."
                    ),
                    tr("Jelajahi produk", "Browse products"),
                    onBrowse
                )
            }
        } else {
            Column(
                Modifier.fillMaxSize().verticalScroll(scroll).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    tr(
                        "Menampilkan ${list.size} produk favorit",
                        "Showing ${list.size} favorite products"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ProductGrid(
                    pageItems(list, currentPage), state.favorites, vm::toggleFav, gap = 12.dp
                ) { onOpenProduct(it.id) }
                PaginationBar(currentPage, totalPages, onPage = {
                    page = it
                    scope.launch { scroll.animateScrollTo(0) }
                })
            }
        }
    }
}
