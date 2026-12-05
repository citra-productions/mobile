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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.ui.EmptyState
import com.citraproductions.citrapoint.core.ui.LogoBar
import com.citraproductions.citrapoint.core.ui.Pagination
import com.citraproductions.citrapoint.core.ui.ProductGrid
import com.citraproductions.citrapoint.core.ui.SectionTitle
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.pageCount
import com.citraproductions.citrapoint.core.ui.pageItems
import com.citraproductions.citrapoint.core.ui.tr
import com.citraproductions.citrapoint.navigation.openProduct
import com.citraproductions.citrapoint.navigation.openTab

@Composable
fun FavoritesScreen(vm: AppViewModel) {
    val ctx = LocalContext.current
    val state by vm.ui.collectAsStateWithLifecycle()
    var page by remember { mutableIntStateOf(1) }
    val list = state.favoriteProducts
    if (page > pageCount(list.size)) page = pageCount(list.size)
    Column(Modifier.fillMaxSize()) {
        LogoBar()
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle("Produk Favorite")
            if (list.isEmpty()) {
                Text("Belum ada produk yang difavoritkan", fontSize = 12.sp, lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    EmptyState(Icons.Outlined.StarBorder, "Belum ada Favorit",
                        "Ketuk ikon bintang pada produk untuk menyimpannya di sini.", "Jelajahi produk",
                        { ctx.openTab("search") })
                }
            } else {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        tr("Menampilkan ${list.size} dari ${list.size} produk yang di favoritkan",
                            "Showing ${list.size} of ${list.size} favorite products"),
                        fontSize = 12.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurface
                    )
                    ProductGrid(pageItems(list, page), state.favorites, vm::toggleFav, gap = 8.dp) { ctx.openProduct(it.id) }
                    Pagination(page, pageCount(list.size)) { page = it }
                }
            }
        }
    }
}
