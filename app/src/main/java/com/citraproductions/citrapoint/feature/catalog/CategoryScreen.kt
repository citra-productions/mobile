package com.citraproductions.citrapoint.feature.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.ui.BackRow
import com.citraproductions.citrapoint.core.ui.CategoryGrid
import com.citraproductions.citrapoint.core.ui.LogoBar
import com.citraproductions.citrapoint.core.ui.Pagination
import com.citraproductions.citrapoint.core.ui.ProductGrid
import com.citraproductions.citrapoint.core.ui.SectionTitle
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.pageCount
import com.citraproductions.citrapoint.core.ui.pageItems
import com.citraproductions.citrapoint.core.ui.tr
import com.citraproductions.citrapoint.navigation.finishActivity
import com.citraproductions.citrapoint.navigation.openProduct

@Composable
fun CategoryScreen(initialId: String, vm: AppViewModel) {
    val ctx = LocalContext.current
    val state by vm.ui.collectAsStateWithLifecycle()
    var id by remember { mutableStateOf(initialId) }
    var page by remember(id) { mutableIntStateOf(1) }
    val list = state.visibleProducts.filter { it.categoryId == id }
    Column(Modifier.fillMaxSize()) {
        LogoBar()
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BackRow("Kembali", strong = true) { ctx.finishActivity() }
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle("Kategori Produk")
                CategoryGrid(state.categories, id) { id = it }
                ProductGrid(pageItems(list, page), state.favorites, vm::toggleFav) { ctx.openProduct(it.id) }
                if (list.isEmpty()) {
                    Text(tr("Belum ada produk di kategori ini", "No products in this category yet"),
                        fontSize = 14.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 24.dp))
                }
                if (list.isNotEmpty()) Pagination(page, pageCount(list.size)) { page = it }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
