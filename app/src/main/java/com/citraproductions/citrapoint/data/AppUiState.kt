package com.citraproductions.citrapoint.data

import com.citraproductions.citrapoint.core.model.Faq
import com.citraproductions.citrapoint.core.model.Portfolio
import com.citraproductions.citrapoint.core.model.Product
import com.citraproductions.citrapoint.core.model.ProductCategory
import com.citraproductions.citrapoint.core.model.SiteContents
import com.citraproductions.citrapoint.core.model.Testimony
import com.citraproductions.citrapoint.core.storage.ThemeMode

/** Seluruh data yang dibaca layar. Satu sumber, diperbarui oleh repository dan preferensi. */
data class AppUiState(
    val categories: List<ProductCategory> = emptyList(),
    val products: List<Product> = emptyList(),
    val faqs: List<Faq> = emptyList(),
    val portfolios: List<Portfolio> = emptyList(),
    val testimonies: List<Testimony> = emptyList(),
    val siteContents: SiteContents? = null,
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
    val hasLoaded: Boolean = false,
    val favorites: List<String> = emptyList(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val english: Boolean = false,
    val history: List<String> = emptyList()
) {
    /** Saat offline hanya favorit yang tampil karena data lain belum tentu tersimpan. */
    val visibleProducts: List<Product>
        get() = if (isOffline) products.filter { it.id in favorites } else products

    val favoriteProducts: List<Product>
        get() = visibleProducts.filter { it.id in favorites }

    /** Semua produk unggulan, tanpa pengganti bila kosong. */
    val featuredProducts: List<Product>
        get() = products.filter { it.isFeatured }

    fun filtered(query: String, chip: String?): List<Product> = visibleProducts.filter { p ->
        (chip == null || p.categoryId == chip) &&
            (query.isBlank() || p.name.contains(query, true) || p.categoryName.contains(query, true))
    }
}
