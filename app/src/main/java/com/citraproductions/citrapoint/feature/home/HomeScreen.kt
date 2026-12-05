package com.citraproductions.citrapoint.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.ui.CategoryGrid
import com.citraproductions.citrapoint.core.ui.EmptyState
import com.citraproductions.citrapoint.core.ui.LogoBar
import com.citraproductions.citrapoint.core.ui.OfflineBanner
import com.citraproductions.citrapoint.core.ui.ProductGrid
import com.citraproductions.citrapoint.core.ui.SectionTitle
import com.citraproductions.citrapoint.core.ui.SkeletonHome
import com.citraproductions.citrapoint.core.ui.SkeletonProducts
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.navigation.openCategory
import com.citraproductions.citrapoint.navigation.openProduct
import com.citraproductions.citrapoint.navigation.openTab

@Composable
fun HomeScreen(vm: AppViewModel) {
    val ctx = LocalContext.current
    val state by vm.ui.collectAsStateWithLifecycle()
    val skeleton = state.isLoading && state.products.isEmpty() && !state.isOffline
    Column(Modifier.fillMaxSize()) {
        LogoBar()
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.isLoading) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Memuat kategori dan produk...", fontSize = 12.sp, lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LinearProgressIndicator(Modifier.width(72.dp).height(4.dp).clip(RoundedCornerShape(2.dp)),
                        trackColor = MaterialTheme.colorScheme.outlineVariant)
                }
            }
            if (state.isOffline) {
                // MODE OFFLINE: hanya produk favorit, tanpa kategori
                OfflineBanner { vm.load() }
                if (state.visibleProducts.isEmpty()) {
                    EmptyState(
                        Icons.Outlined.StarBorder, "Belum ada produk tersimpan",
                        "Saat offline hanya produk favorit yang bisa dilihat. Sambungkan internet, lalu coba lagi.",
                        "Coba lagi", { vm.load() }, Modifier.padding(top = 40.dp)
                    )
                } else {
                    SectionTitle("Produk Favorite")
                    ProductGrid(state.visibleProducts, state.favorites, vm::toggleFav, gap = 8.dp) {
                        ctx.openProduct(it.id)
                    }
                }
            } else if (!skeleton && state.products.isEmpty()) {
                EmptyState(
                    Icons.Default.WifiOff, "Tidak dapat memuat data",
                    "Periksa koneksi internet kamu, lalu coba lagi.", "Coba lagi", { vm.load() },
                    Modifier.padding(top = 80.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle("Kategori Produk")
                    if (skeleton) SkeletonHome() else CategoryGrid(state.categories, null) { ctx.openCategory(it) }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        SectionTitle("Produk Unggulan")
                        Text("Lihat semua", fontSize = 12.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { ctx.openTab("search") })
                    }
                    if (skeleton) SkeletonProducts()
                    else ProductGrid(state.featuredProducts, state.favorites, vm::toggleFav, gap = 8.dp) {
                        ctx.openProduct(it.id)
                    }
                }
            }
        }
    }
}
