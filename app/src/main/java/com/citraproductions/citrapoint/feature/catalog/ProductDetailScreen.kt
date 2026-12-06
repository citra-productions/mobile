package com.citraproductions.citrapoint.feature.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.model.Product
import com.citraproductions.citrapoint.core.ui.CitraTopBar
import com.citraproductions.citrapoint.core.ui.ProductImage
import com.citraproductions.citrapoint.core.ui.priceColor
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.tr
import kotlinx.coroutines.launch

@Composable
fun ProductDetailScreen(id: String, vm: AppViewModel, onBack: () -> Unit) {
    val state by vm.ui.collectAsStateWithLifecycle()
    val p = state.products.firstOrNull { it.id == id }
    if (p == null) {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            CitraTopBar(title = tr("Detail produk", "Product detail"), onBack = onBack)
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (state.isLoading) {
                    LinearProgressIndicator(Modifier.fillMaxWidth(0.4f))
                } else {
                    Text(
                        tr("Produk tidak ditemukan", "Product not found"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    } else {
        ProductDetailContent(
            p = p,
            favourite = p.id in state.favorites,
            onToggleFav = { vm.toggleFav(p.id) },
            onBack = onBack
        )
    }
}

@Composable
fun ProductDetailContent(
    p: Product,
    favourite: Boolean,
    onToggleFav: () -> Unit,
    onBack: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val n = maxOf(1, p.photos.size)
    val pager = rememberPagerState(pageCount = { n })
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().navigationBarsPadding().testTag("product_detail")) {
        CitraTopBar(
            title = tr("Detail produk", "Product detail"),
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = onToggleFav,
                    modifier = Modifier.testTag("product_favorite_button")
                ) {
                    Icon(
                        if (favourite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        tr("Favorit", "Favorite"),
                        Modifier.size(24.dp),
                        tint = if (favourite) cs.primary else cs.onSurfaceVariant
                    )
                }
            }
        )
        Column(
            Modifier.verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                HorizontalPager(
                    state = pager,
                    modifier = Modifier.fillMaxSize(),
                    pageSize = PageSize.Fill
                ) { i ->
                    ProductImage(p.photos.getOrNull(i)?.url, Modifier.fillMaxSize())
                }
                val alt = p.photos.getOrNull(pager.currentPage)?.alt.orEmpty().ifBlank { p.name.lowercase() }
                Text(
                    "${pager.currentPage + 1}/$n · $alt",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            if (p.photos.size > 1) {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(n) { i ->
                        val shape = RoundedCornerShape(8.dp)
                        ProductImage(
                            p.photos.getOrNull(i)?.url,
                            Modifier.size(48.dp).clip(shape)
                                .border(
                                    if (i == pager.currentPage) 2.dp else 1.dp,
                                    if (i == pager.currentPage) cs.primary else cs.outlineVariant,
                                    shape
                                )
                                .clickable { scope.launch { pager.animateScrollToPage(i) } }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    p.price,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold
                    ),
                    color = cs.priceColor
                )
                Text(
                    p.name,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.testTag("product_detail_title")
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Spesifikasi", "Specifications"), style = MaterialTheme.typography.titleLarge)
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = cs.surfaceContainerLow,
                    border = BorderStroke(1.dp, cs.outlineVariant)
                ) {
                    Column {
                        SpecRow(tr("Kategori", "Category"), p.categoryName)
                        HorizontalDivider(color = cs.outlineVariant)
                        SpecRow(tr("Packaging", "Packaging"), p.packaging.ifBlank { "-" })
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Deskripsi", "Description"), style = MaterialTheme.typography.titleLarge)
                Text(
                    p.desc,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                    color = cs.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) = Row(
    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically
) {
    Text(
        label,
        Modifier.width(96.dp),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
}
