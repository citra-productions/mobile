package com.citraproductions.citrapoint.feature.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import com.citraproductions.citrapoint.core.ui.CitraTopBar
import com.citraproductions.citrapoint.core.ui.PaginationBar
import com.citraproductions.citrapoint.core.ui.ProductGrid
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.clampPage
import com.citraproductions.citrapoint.core.ui.pageCount
import com.citraproductions.citrapoint.core.ui.pageItems
import com.citraproductions.citrapoint.core.ui.tr
import kotlinx.coroutines.launch

@Composable
fun CategoryScreen(
    initialId: String,
    vm: AppViewModel,
    onOpenProduct: (String) -> Unit,
    onBack: () -> Unit
) {
    val state by vm.ui.collectAsStateWithLifecycle()
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    var id by rememberSaveable { mutableStateOf(initialId) }
    var page by rememberSaveable(id) { mutableIntStateOf(1) }
    val list = state.visibleProducts.filter { it.categoryId == id }
    val totalPages = pageCount(list.size)
    val currentPage = clampPage(page, list.size)
    val title = state.categories.firstOrNull { it.id == id }?.name ?: tr("Kategori", "Category")

    LaunchedEffect(id, list.size) { if (page > totalPages) page = totalPages }

    Column(Modifier.fillMaxSize().navigationBarsPadding().testTag("category_screen")) {
        CitraTopBar(title = title, onBack = onBack)
        Column(
            Modifier.verticalScroll(scroll).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LazyRow(
                contentPadding = PaddingValues(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.categories, key = { it.id }, contentType = { "category" }) { category ->
                    val selected = category.id == id
                    FilterChip(
                        selected = selected,
                        onClick = { id = category.id },
                        label = { Text(category.name, style = MaterialTheme.typography.labelLarge) },
                        modifier = Modifier.testTag("category_chip_${category.id}"),
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
            ProductGrid(
                list = pageItems(list, currentPage),
                favorites = state.favorites,
                onFav = vm::toggleFav,
                gap = 12.dp
            ) { onOpenProduct(it.id) }
            if (list.isEmpty()) {
                Text(
                    tr("Belum ada produk di kategori ini", "No products in this category yet"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
            PaginationBar(currentPage, totalPages, onPage = {
                page = it
                scope.launch { scroll.animateScrollTo(0) }
            })
            Spacer(Modifier.height(8.dp))
        }
    }
}
