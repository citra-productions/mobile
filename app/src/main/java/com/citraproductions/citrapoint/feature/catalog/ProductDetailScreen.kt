package com.citraproductions.citrapoint.feature.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.model.Product
import com.citraproductions.citrapoint.core.ui.BackRow
import com.citraproductions.citrapoint.core.ui.LogoBar
import com.citraproductions.citrapoint.core.ui.NavyDeep
import com.citraproductions.citrapoint.core.ui.ProductImage
import com.citraproductions.citrapoint.core.ui.Text
import kotlinx.coroutines.launch

@Composable
fun ProductDetailScreen(id: String, vm: AppViewModel, onBack: () -> Unit) {
    val state by vm.ui.collectAsStateWithLifecycle()
    val p = state.products.firstOrNull { it.id == id }
    if (p == null) {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            LogoBar()
            BackRow("Kembali", strong = true) { onBack() }
            if (state.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(20.dp))
            else Text("Produk tidak ditemukan", Modifier.padding(20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        ProductDetailContent(p, vm, favourite = p.id in state.favorites, onBack = onBack)
    }
}

@Composable
private fun ProductDetailContent(p: Product, vm: AppViewModel, favourite: Boolean, onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val n = maxOf(1, p.photos.size)
    val pager = rememberPagerState(pageCount = { n })
    val scope = rememberCoroutineScope()
    Box(Modifier.fillMaxSize().navigationBarsPadding().testTag("product_detail")) {
        Column(Modifier.fillMaxSize()) {
            LogoBar()
            Column(Modifier.verticalScroll(rememberScrollState())) {
                BackRow("Kembali", strong = true) { onBack() }
                Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Pager mengukur halaman tanpa batas lebar, jadi ukuran halaman
                        // dihitung dari lebar jendela dikurangi padding layar (40dp).
                        val pageWidth = with(LocalDensity.current) {
                            LocalWindowInfo.current.containerSize.width.toDp()
                        } - 40.dp
                        Box(Modifier.fillMaxWidth()) {
                            HorizontalPager(
                                state = pager,
                                modifier = Modifier.fillMaxWidth(),
                                pageSize = PageSize.Fixed(pageWidth)
                            ) { i ->
                                Box(
                                    Modifier.width(pageWidth).height(220.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                ) {
                                    ProductImage(p.photos.getOrNull(i)?.url, Modifier.fillMaxSize())
                                }
                            }
                            val alt = p.photos.getOrNull(pager.currentPage)?.alt.orEmpty().ifBlank { p.name.lowercase() }
                            Text("${pager.currentPage + 1}/$n $alt", fontSize = 12.sp, lineHeight = 20.sp,
                                color = NavyDeep, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                                    .background(Color.White.copy(alpha = 0.92f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 16.dp))
                        }
                        if (p.photos.size > 1) {
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                repeat(n) { i ->
                                    val shape = RoundedCornerShape(4.dp)
                                    ProductImage(p.photos.getOrNull(i)?.url, Modifier.size(44.dp).clip(shape)
                                        .border(if (i == pager.currentPage) 1.dp else 0.dp, cs.primary, shape)
                                        .clickable { scope.launch { pager.animateScrollToPage(i) } })
                                }
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(p.price, fontSize = 28.sp, lineHeight = 36.sp)
                        Text(
                            p.name, fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("product_detail_title")
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Spesifikasi", fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold)
                        Column {
                            SpecRow("kategori:", p.categoryName)
                            HorizontalDivider(color = cs.outlineVariant)
                            SpecRow("packaging:", p.packaging)
                            HorizontalDivider(color = cs.outlineVariant)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Deskripsi", fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold)
                        Text(p.desc, fontSize = 16.sp, lineHeight = 24.sp, color = cs.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(88.dp))
                }
            }
        }
        FloatingActionButton(
            { vm.toggleFav(p.id) }, Modifier.align(Alignment.BottomEnd).padding(16.dp).size(64.dp),
            shape = CircleShape,
            containerColor = cs.primary, contentColor = cs.onPrimary
        ) {
            Icon(if (favourite) Icons.Filled.Star else Icons.Outlined.StarBorder, "Favorit", Modifier.size(32.dp))
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) = Row(Modifier.padding(vertical = 8.dp)) {
    Text(label, Modifier.width(132.dp), fontSize = 16.sp, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, fontSize = 16.sp, lineHeight = 24.sp)
}
