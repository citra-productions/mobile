package com.citraproductions.citrapoint.feature.search

import androidx.compose.runtime.Immutable
import com.citraproductions.citrapoint.core.model.Product
import com.citraproductions.citrapoint.core.model.ProductCategory

@Immutable
data class CatalogUiState(
    val loading: Boolean = false,
    val offline: Boolean = false,
    val products: List<Product> = emptyList(),
    val categories: List<ProductCategory> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val query: String = "",
    val selectedCategory: String? = null,
    val page: Int = 1,
    val totalPages: Int = 1,
    val totalCount: Int = 0
)

sealed interface CatalogEvent {
    data object OpenSearch : CatalogEvent
    data object ClearQuery : CatalogEvent
    data object ClearFilters : CatalogEvent
    data class SelectCategory(val id: String?) : CatalogEvent
    data class ToggleFavorite(val id: String) : CatalogEvent
    data class OpenProduct(val id: String) : CatalogEvent
    data class ChangePage(val page: Int) : CatalogEvent
    data object Retry : CatalogEvent
}
