package com.citraproductions.citrapoint.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.Image
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.model.Product
import com.citraproductions.citrapoint.core.model.ProductCategory
import com.citraproductions.citrapoint.core.ui.EmptyState
import com.citraproductions.citrapoint.core.ui.LogoBar
import com.citraproductions.citrapoint.core.ui.OfflineBanner
import com.citraproductions.citrapoint.core.ui.ProductCard
import com.citraproductions.citrapoint.core.ui.ProductGrid
import com.citraproductions.citrapoint.core.ui.SectionTitle
import com.citraproductions.citrapoint.core.ui.SkeletonBox
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.tr

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onOpenProduct: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenCatalog: () -> Unit
) {
    val state by vm.ui.collectAsStateWithLifecycle()
    val skeleton = state.isLoading && state.products.isEmpty() && !state.isOffline

    Column(Modifier.fillMaxSize().testTag("home_screen")) {
        LogoBar()
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.isLoading) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    Arrangement.SpaceBetween, Alignment.CenterVertically
                ) {
                    Text("Memuat kategori dan produk...", fontSize = 12.sp, lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LinearProgressIndicator(
                        Modifier.width(72.dp).height(4.dp).clip(RoundedCornerShape(2.dp)),
                        trackColor = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }

            if (state.isOffline) {
                OfflineBanner({ vm.load() }, Modifier.padding(horizontal = 20.dp))
                if (state.visibleProducts.isEmpty()) {
                    EmptyState(
                        Icons.Outlined.StarBorder, "Belum ada produk tersimpan",
                        "Saat offline hanya produk favorit yang bisa dilihat. Sambungkan internet, lalu coba lagi.",
                        "Coba lagi", { vm.load() }, Modifier.padding(top = 40.dp)
                    )
                } else {
                    SectionTitle("Produk Favorit", Modifier.padding(horizontal = 20.dp))
                    ProductGrid(
                        state.visibleProducts, state.favorites, vm::toggleFav, gap = 8.dp,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    ) { onOpenProduct(it.id) }
                }
            } else if (!skeleton && state.products.isEmpty()) {
                EmptyState(
                    Icons.Default.WifiOff, "Tidak dapat memuat data",
                    "Periksa koneksi internet kamu, lalu coba lagi.", "Coba lagi", { vm.load() },
                    Modifier.padding(top = 80.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle("Kategori Produk", Modifier.padding(horizontal = 20.dp))
                    if (skeleton) CarouselSkeleton(count = 5, itemWidth = 96.dp, itemHeight = 104.dp)
                    else CategoryCarousel(state.categories, onOpenCategory)
                }

                if (skeleton) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader("Produk Unggulan", "home_see_all_featured", onOpenCatalog)
                        CarouselSkeleton(count = 3, itemWidth = 152.dp, itemHeight = 236.dp)
                    }
                } else if (state.featuredProducts.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader("Produk Unggulan", "home_see_all_featured", onOpenCatalog)
                        ProductCarousel(
                            state.featuredProducts, state.favorites, vm::toggleFav, onOpenProduct,
                            firstItemTag = "home_first_featured"
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader("Produk Favorit", "home_see_all_favorites", onOpenFavorites)
                    when {
                        skeleton -> CarouselSkeleton(count = 2, itemWidth = 152.dp, itemHeight = 236.dp)
                        state.favoriteProducts.isEmpty() -> FavoritesEmptyCard()
                        else -> ProductCarousel(
                            state.favoriteProducts.take(6), state.favorites, vm::toggleFav, onOpenProduct
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, actionTag: String, onAction: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        Arrangement.SpaceBetween, Alignment.CenterVertically
    ) {
        SectionTitle(title)
        Text(
            "Lihat semua", fontSize = 12.sp, lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag(actionTag).clickable(onClick = onAction)
        )
    }
}

@Composable
private fun FavoritesEmptyCard() {
    val cs = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            .testTag("home_favorites_empty"),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, cs.outlineVariant)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.StarBorder, null, Modifier.size(24.dp), tint = cs.onSurfaceVariant)
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Belum ada produk favorit", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Ketuk ikon bintang pada produk untuk menyimpannya di sini.",
                    fontSize = 12.sp, lineHeight = 18.sp, color = cs.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CategoryCarousel(categories: List<ProductCategory>, onClick: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories, key = { it.id }) { category ->
            CompactCategoryCard(
                category, modifier = Modifier.testTag("home_category_${category.id}"),
                onClick = { onClick(category.id) }
            )
        }
    }
}

@Composable
private fun CompactCategoryCard(
    category: ProductCategory,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val resId = androidx.compose.runtime.remember(category.id) {
        ctx.resources.getIdentifier("cat_" + category.id.replace("-", "_"), "drawable", ctx.packageName)
    }
    Card(
        onClick = onClick,
        modifier = modifier.width(96.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, cs.outlineVariant)
    ) {
        Column(
            Modifier.padding(vertical = 10.dp, horizontal = 6.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (resId != 0) {
                Image(
                    painterResource(resId), null,
                    Modifier.size(40.dp).clip(CircleShape), contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF9A9186)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Category, null, Modifier.size(20.dp), tint = Color.White.copy(alpha = 0.85f))
                }
            }
            Text(
                category.name, fontSize = 12.sp, lineHeight = 16.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProductCarousel(
    products: List<Product>,
    favorites: List<String>,
    onFav: (String) -> Unit,
    onOpen: (String) -> Unit,
    firstItemTag: String? = null
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(products, key = { it.id }) { product ->
            val isFirst = product.id == products.firstOrNull()?.id
            ProductCard(
                p = product,
                fav = product.id in favorites,
                onFav = { onFav(product.id) },
                onClick = { onOpen(product.id) },
                modifier = Modifier.width(152.dp)
                    .then(if (isFirst && firstItemTag != null) Modifier.testTag(firstItemTag) else Modifier)
            )
        }
    }
}

@Composable
private fun CarouselSkeleton(count: Int, itemWidth: androidx.compose.ui.unit.Dp, itemHeight: androidx.compose.ui.unit.Dp) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(count) {
            SkeletonBox(Modifier.width(itemWidth).height(itemHeight), RoundedCornerShape(10.dp))
        }
    }
}
