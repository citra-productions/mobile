package com.citraproductions.citrapoint.feature.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.citraproductions.citrapoint.core.ui.BackRow
import com.citraproductions.citrapoint.core.ui.LogoBar
import com.citraproductions.citrapoint.core.ui.PaginationBar
import com.citraproductions.citrapoint.core.ui.ProductGrid
import com.citraproductions.citrapoint.core.ui.SectionTitle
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

    LaunchedEffect(id, list.size) { if (page > totalPages) page = totalPages }

    Column(Modifier.fillMaxSize().navigationBarsPadding().testTag("category_screen")) {
        LogoBar()
        Column(Modifier.verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BackRow("Kembali", strong = true) { onBack() }
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle("Kategori Produk")
                LazyRow(
                    contentPadding = PaddingValues(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.categories, key = { it.id }) { category ->
                        val selected = category.id == id
                        val cs = MaterialTheme.colorScheme
                        val shape = RoundedCornerShape(8.dp)
                        Box(
                            Modifier.clip(shape)
                                .background(if (selected) cs.primary else Color.Transparent)
                                .border(1.dp, cs.outline, shape)
                                .clickable { id = category.id }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                category.name, fontSize = 14.sp, lineHeight = 20.sp,
                                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                                color = if (selected) cs.onPrimary else cs.onSurface
                            )
                        }
                    }
                }
                ProductGrid(
                    pageItems(list, currentPage), state.favorites, vm::toggleFav
                ) { onOpenProduct(it.id) }
                if (list.isEmpty()) {
                    Text(
                        tr("Belum ada produk di kategori ini", "No products in this category yet"),
                        fontSize = 14.sp, lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 24.dp)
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
}
