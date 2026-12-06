package com.citraproductions.citrapoint.core.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.citraproductions.citrapoint.core.model.Product
import com.citraproductions.citrapoint.core.model.ProductCategory
import com.citraproductions.citrapoint.core.storage.ThemeMode
import com.citraproductions.citrapoint.data.AppUiState
import com.citraproductions.citrapoint.feature.catalog.ProductDetailContent
import com.citraproductions.citrapoint.feature.home.HomeContent
import com.citraproductions.citrapoint.feature.others.LanguageSelector
import com.citraproductions.citrapoint.feature.others.SettingCard
import com.citraproductions.citrapoint.feature.others.ThemeSelector
import com.citraproductions.citrapoint.feature.search.CatalogContent
import com.citraproductions.citrapoint.feature.search.CatalogUiState
import com.citraproductions.citrapoint.feature.splash.SplashContent

private val previewProduct = Product(
    id = "samir-emerald",
    categoryId = "samir-medali",
    categoryName = "Samir & Medali",
    name = "Samir Wisuda Emerald dengan Bordir Nama",
    price = "Rp45.000 - Rp65.000",
    packaging = "Paper bag",
    desc = "Samir wisuda satin dengan bordir nama dan tahun angkatan.",
    photos = emptyList(),
    isFeatured = true
)

private val previewCategories = listOf(
    ProductCategory("selempang", "Selempang"),
    ProductCategory("plakat", "Plakat"),
    ProductCategory("souvenir", "Souvenir"),
    ProductCategory("pin", "Pin"),
    ProductCategory("samir-medali", "Samir & Medali")
)

@Preview(name = "Product card light", showBackground = true, widthDp = 200, heightDp = 300)
@Composable
private fun ProductCardLightPreview() {
    CitraTheme(dark = false) {
        Box(Modifier.background(Color.White).padding(16.dp)) {
            ProductCard(previewProduct, fav = true, onFav = {}, onClick = {})
        }
    }
}

@Preview(name = "Product card dark", showBackground = true, widthDp = 200, heightDp = 300,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProductCardDarkPreview() {
    CitraTheme(dark = true) {
        Box(Modifier.background(Color(0xFF0F1320)).padding(16.dp)) {
            ProductCard(previewProduct, fav = false, onFav = {}, onClick = {})
        }
    }
}

@Preview(name = "Splash", showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun SplashPreview() {
    CitraTheme(dark = false) {
        SplashContent(loading = true)
    }
}

@Preview(name = "Home light", showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun HomeLightPreview() {
    CitraTheme(dark = false) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            HomeContent(
                state = AppUiState(
                    categories = previewCategories,
                    products = listOf(previewProduct),
                    favorites = listOf(previewProduct.id),
                    hasLoaded = true
                ),
                onLoad = {},
                onToggleFav = {},
                onOpenProduct = {},
                onOpenCategory = {},
                onOpenFavorites = {},
                onOpenCatalog = {},
                onOpenSearch = {}
            )
        }
    }
}

@Preview(name = "Home dark", showBackground = true, widthDp = 411, heightDp = 891,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeDarkPreview() {
    CitraTheme(dark = true) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            HomeContent(
                state = AppUiState(
                    categories = previewCategories,
                    products = listOf(previewProduct),
                    hasLoaded = true
                ),
                onLoad = {},
                onToggleFav = {},
                onOpenProduct = {},
                onOpenCategory = {},
                onOpenFavorites = {},
                onOpenCatalog = {},
                onOpenSearch = {}
            )
        }
    }
}

@Preview(name = "Catalog light", showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun CatalogLightPreview() {
    CitraTheme(dark = false) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            CatalogContent(
                state = CatalogUiState(
                    categories = previewCategories,
                    products = listOf(previewProduct),
                    favorites = setOf(previewProduct.id),
                    totalCount = 1
                ),
                onEvent = {}
            )
        }
    }
}

@Preview(name = "Catalog dark", showBackground = true, widthDp = 411, heightDp = 891,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CatalogDarkPreview() {
    CitraTheme(dark = true) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            CatalogContent(
                state = CatalogUiState(
                    categories = previewCategories,
                    products = listOf(previewProduct),
                    totalCount = 1
                ),
                onEvent = {}
            )
        }
    }
}

@Preview(name = "Product detail light", showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun ProductDetailLightPreview() {
    CitraTheme(dark = false) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            ProductDetailContent(
                p = previewProduct,
                favourite = true,
                onToggleFav = {},
                onBack = {}
            )
        }
    }
}

@Preview(name = "Product detail dark", showBackground = true, widthDp = 411, heightDp = 891,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProductDetailDarkPreview() {
    CitraTheme(dark = true) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            ProductDetailContent(
                p = previewProduct,
                favourite = false,
                onToggleFav = {},
                onBack = {}
            )
        }
    }
}

@Preview(name = "Settings light", showBackground = true, widthDp = 411, heightDp = 520)
@Composable
private fun SettingsLightPreview() {
    CitraTheme(dark = false) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SettingCard(Icons.Outlined.LightMode, "Mode tampilan") {
                    ThemeSelector(ThemeMode.SYSTEM) {}
                }
                SettingCard(Icons.Outlined.Language, "Bahasa aplikasi") {
                    LanguageSelector(english = false) {}
                }
            }
        }
    }
}

@Preview(name = "Settings dark", showBackground = true, widthDp = 411, heightDp = 520,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsDarkPreview() {
    CitraTheme(dark = true) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SettingCard(Icons.Outlined.LightMode, "Mode tampilan") {
                    ThemeSelector(ThemeMode.DARK) {}
                }
                SettingCard(Icons.Outlined.Language, "Bahasa aplikasi") {
                    LanguageSelector(english = true) {}
                }
            }
        }
    }
}

@Preview(name = "Empty state", showBackground = true, widthDp = 411, heightDp = 400)
@Composable
private fun EmptyStatePreview() {
    CitraTheme(dark = false) {
        Box(Modifier.fillMaxSize().background(Color.White).padding(24.dp)) {
            EmptyState(
                Icons.Outlined.StarBorder,
                "Belum ada Favorit",
                "Ketuk ikon bintang pada produk untuk menyimpannya di sini.",
                "Jelajahi produk",
                {}
            )
        }
    }
}
