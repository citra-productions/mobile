package com.citraproductions.citrapoint.feature.home

import android.content.res.Resources
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.R
import com.citraproductions.citrapoint.core.model.ProductCategory
import com.citraproductions.citrapoint.data.AppUiState
import com.citraproductions.citrapoint.core.ui.CategoryPill
import com.citraproductions.citrapoint.core.ui.CitraSearchField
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
    onOpenCatalog: () -> Unit,
    onOpenSearch: () -> Unit
) {
    val state by vm.ui.collectAsStateWithLifecycle()
    HomeContent(
        state = state,
        onLoad = vm::load,
        onToggleFav = vm::toggleFav,
        onOpenProduct = onOpenProduct,
        onOpenCategory = onOpenCategory,
        onOpenFavorites = onOpenFavorites,
        onOpenCatalog = onOpenCatalog,
        onOpenSearch = onOpenSearch
    )
}

@Composable
fun HomeContent(
    state: AppUiState,
    onLoad: () -> Unit,
    onToggleFav: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenSearch: () -> Unit
) {
    val skeleton = state.isLoading && state.products.isEmpty() && !state.isOffline
    val resources = LocalResources.current
    val packageName = resources.getResourcePackageName(R.drawable.ic_citra_mark)
    val categoryIcons = remember(state.categories, resources) {
        state.categories.associate { c -> c.id to resolveCategoryIcon(resources, packageName, c.id) }
    }

    Column(Modifier.fillMaxSize().testTag("home_screen")) {
        LogoBar()
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(top = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            CitraSearchField(
                query = "",
                placeholder = tr("Cari produk atau kategori...", "Search products or categories..."),
                onClick = onOpenSearch,
                modifier = Modifier.padding(horizontal = 16.dp),
                tag = "home_search_bar"
            )

            if (state.isLoading) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    Arrangement.SpaceBetween, Alignment.CenterVertically
                ) {
                    Text(
                        tr("Memuat kategori dan produk...", "Loading categories and products..."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        Modifier.width(64.dp).height(3.dp).clip(RoundedCornerShape(2.dp)),
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                }
            }

            if (state.isOffline) {
                OfflineBanner({ onLoad() }, Modifier.padding(horizontal = 16.dp))
                if (state.visibleProducts.isEmpty()) {
                    EmptyState(
                        Icons.Outlined.StarBorder, tr("Belum ada produk tersimpan", "No saved products yet"),
                        tr(
                            "Saat offline hanya produk favorit yang bisa dilihat. Sambungkan internet, lalu coba lagi.",
                            "While offline, only favorite products can be viewed. Connect to the internet, then try again."
                        ),
                        tr("Coba lagi", "Try again"), { onLoad() }, Modifier.padding(top = 40.dp)
                    )
                } else {
                    SectionTitle(tr("Produk Favorit", "Favorite Products"), Modifier.padding(horizontal = 16.dp))
                    ProductGrid(
                        state.visibleProducts, state.favorites, onToggleFav, gap = 12.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) { onOpenProduct(it.id) }
                }
            } else if (!skeleton && state.products.isEmpty()) {
                EmptyState(
                    Icons.Default.WifiOff, tr("Tidak dapat memuat data", "Unable to load data"),
                    tr("Periksa koneksi internet kamu, lalu coba lagi.", "Check your internet connection, then try again."),
                    tr("Coba lagi", "Try again"), { onLoad() }, Modifier.padding(top = 48.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle(tr("Kategori Produk", "Product Categories"), Modifier.padding(horizontal = 16.dp))
                    if (skeleton) {
                        CarouselSkeleton(count = 5, itemWidth = 112.dp, itemHeight = 40.dp)
                    } else {
                        CategoryPills(
                            categories = state.categories,
                            icons = categoryIcons,
                            onClick = onOpenCategory
                        )
                    }
                }

                if (skeleton) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(tr("Produk Unggulan", "Featured Products"), "home_see_all_featured", onOpenCatalog)
                        CarouselSkeleton(count = 3, itemWidth = 168.dp, itemHeight = 260.dp)
                    }
                } else if (state.featuredProducts.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(tr("Produk Unggulan", "Featured Products"), "home_see_all_featured", onOpenCatalog)
                        ProductCarousel(
                            state.featuredProducts, state.favorites, onToggleFav, onOpenProduct,
                            firstItemTag = "home_first_featured"
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(tr("Produk Favorit", "Favorite Products"), "home_see_all_favorites", onOpenFavorites)
                    when {
                        skeleton -> CarouselSkeleton(count = 2, itemWidth = 168.dp, itemHeight = 260.dp)
                        state.favoriteProducts.isEmpty() -> FavoritesEmptyCard()
                        else -> ProductCarousel(
                            state.favoriteProducts.take(6), state.favorites, onToggleFav, onOpenProduct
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
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        Arrangement.SpaceBetween, Alignment.CenterVertically
    ) {
        SectionTitle(title)
        Box(
            Modifier.testTag(actionTag).heightIn(min = 48.dp)
                .clickable(onClick = onAction)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                tr("Lihat semua", "See all"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun FavoritesEmptyCard() {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("home_favorites_empty"),
        shape = MaterialTheme.shapes.medium,
        color = cs.surfaceContainerLow,
        border = BorderStroke(1.dp, cs.outlineVariant)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.StarBorder, null, Modifier.size(24.dp), tint = cs.onSurfaceVariant)
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    tr("Belum ada produk favorit", "No favorite products yet"),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    tr(
                        "Ketuk ikon bintang pada produk untuk menyimpannya di sini.",
                        "Tap the star icon on a product to save it here."
                    ),
                    style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CategoryPills(
    categories: List<ProductCategory>,
    icons: Map<String, Int>,
    onClick: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories, key = { it.id }, contentType = { "category" }) { category ->
            CategoryPill(
                label = category.name,
                iconRes = icons[category.id] ?: 0,
                onClick = { onClick(category.id) },
                tag = "home_category_${category.id}"
            )
        }
    }
}

@Composable
private fun ProductCarousel(
    products: List<com.citraproductions.citrapoint.core.model.Product>,
    favorites: List<String>,
    onFav: (String) -> Unit,
    onOpen: (String) -> Unit,
    firstItemTag: String? = null
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(products, key = { it.id }, contentType = { "product" }) { product ->
            val isFirst = product.id == products.firstOrNull()?.id
            ProductCard(
                p = product,
                fav = product.id in favorites,
                onFav = { onFav(product.id) },
                onClick = { onOpen(product.id) },
                modifier = Modifier.width(168.dp)
                    .then(if (isFirst && firstItemTag != null) Modifier.testTag(firstItemTag) else Modifier)
            )
        }
    }
}

/** getIdentifier bisa mengembalikan ID tidak valid di layoutlib; validasi sebelum dipakai painter. */
private fun resolveCategoryIcon(resources: Resources, packageName: String, id: String): Int {
    val resId = resources.getIdentifier("cat_" + id.replace("-", "_"), "drawable", packageName)
    if (resId == 0) return 0
    return try {
        resources.getDrawable(resId, null)
        resId
    } catch (_: Resources.NotFoundException) {
        0
    }
}

@Composable
private fun CarouselSkeleton(count: Int, itemWidth: androidx.compose.ui.unit.Dp, itemHeight: androidx.compose.ui.unit.Dp) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(count) {
            SkeletonBox(Modifier.width(itemWidth).height(itemHeight), RoundedCornerShape(12.dp))
        }
    }
}
