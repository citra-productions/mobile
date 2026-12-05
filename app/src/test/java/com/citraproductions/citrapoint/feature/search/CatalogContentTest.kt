package com.citraproductions.citrapoint.feature.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.citraproductions.citrapoint.core.model.Product
import com.citraproductions.citrapoint.core.model.ProductCategory
import com.citraproductions.citrapoint.core.ui.CitraTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class CatalogContentTest {

    @get:Rule
    val rule = createComposeRule()

    private val categories = listOf(
        ProductCategory("selempang", "Selempang"),
        ProductCategory("plakat", "Plakat")
    )

    private fun product(id: String, name: String) = Product(
        id = id,
        categoryId = "plakat",
        categoryName = "Plakat",
        name = name,
        price = "Rp50.000",
        packaging = "-",
        desc = "",
        photos = emptyList()
    )

    private fun render(
        state: CatalogUiState,
        events: MutableList<CatalogEvent> = mutableListOf()
    ): MutableList<CatalogEvent> {
        rule.setContent {
            CitraTheme(dark = false) {
                CatalogContent(state = state, onEvent = { events += it })
            }
        }
        return events
    }

    @Test
    fun loadingStateShowsIndicator() {
        render(CatalogUiState(loading = true, categories = categories))

        rule.onNodeWithTag("catalog_loading").assertExists()
    }

    @Test
    fun emptyStateClearsFilters() {
        val events = render(CatalogUiState(categories = categories, totalCount = 0))

        rule.onNodeWithTag("catalog_empty").assertExists()
        rule.onNodeWithTag("catalog_clear_filters").performClick()

        assertEquals(listOf(CatalogEvent.ClearFilters), events)
    }

    @Test
    fun offlineStateOffersRetry() {
        val events = render(CatalogUiState(offline = true, categories = categories))

        rule.onNodeWithTag("catalog_offline").assertExists()
        rule.onNodeWithTag("catalog_retry").performClick()

        assertEquals(listOf(CatalogEvent.Retry), events)
    }

    @Test
    fun successStateRendersProductsAndPagination() {
        render(
            CatalogUiState(
                categories = categories,
                products = listOf(product("piagam", "Piagam"), product("plakat", "Plakat Akrilik")),
                totalCount = 14,
                page = 1,
                totalPages = 2
            )
        )

        rule.onNodeWithTag("catalog_first_product").assertExists()
        rule.onNodeWithTag("catalog_product_plakat").assertExists()
        rule.onNodeWithTag("catalog_page_indicator")
            .assertTextContains("Halaman 1 dari 2")
    }

    @Test
    fun nextPageEmitsPageChange() {
        val events = render(
            CatalogUiState(
                categories = categories,
                products = listOf(product("piagam", "Piagam")),
                totalCount = 14,
                page = 1,
                totalPages = 2
            )
        )

        rule.onNodeWithTag("catalog_next_button").performClick()

        assertEquals(listOf(CatalogEvent.ChangePage(2)), events)
    }

    @Test
    fun categoryChipEmitsSelection() {
        val events = render(CatalogUiState(categories = categories, products = listOf(product("piagam", "Piagam"))))

        rule.onNodeWithTag("catalog_chip_plakat").performClick()

        assertEquals(listOf(CatalogEvent.SelectCategory("plakat")), events)
    }

    @Test
    fun clearQueryIsOfferedOnlyWhenSearchIsActive() {
        var state by mutableStateOf(CatalogUiState(categories = categories, query = "", products = listOf(product("piagam", "Piagam"))))
        val events = mutableListOf<CatalogEvent>()
        rule.setContent {
            CitraTheme(dark = false) {
                CatalogContent(state = state, onEvent = { events += it })
            }
        }

        rule.onNodeWithTag("catalog_clear_query").assertDoesNotExist()

        state = state.copy(query = "medali", totalCount = 1)
        rule.waitForIdle()
        rule.onNodeWithTag("catalog_clear_query").assertIsDisplayed().performClick()

        assertEquals(listOf(CatalogEvent.ClearQuery), events)
    }
}
