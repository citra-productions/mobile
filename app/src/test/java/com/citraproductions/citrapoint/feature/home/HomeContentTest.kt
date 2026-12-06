package com.citraproductions.citrapoint.feature.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.citraproductions.citrapoint.core.model.Product
import com.citraproductions.citrapoint.core.model.ProductCategory
import com.citraproductions.citrapoint.core.ui.CitraTheme
import com.citraproductions.citrapoint.data.AppUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class HomeContentTest {

    @get:Rule
    val rule = createComposeRule()

    private val product = Product(
        id = "samir-emerald",
        categoryId = "samir-medali",
        categoryName = "Samir & Medali",
        name = "Samir Wisuda Emerald",
        price = "Rp45.000 - Rp65.000",
        packaging = "Paper bag",
        desc = "",
        photos = emptyList(),
        isFeatured = true
    )

    private fun render(state: AppUiState) {
        rule.setContent {
            CitraTheme(dark = false) {
                HomeContent(
                    state = state,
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

    @Test
    fun homeShowsSearchCategoriesAndFeaturedProduct() {
        render(
            AppUiState(
                categories = listOf(ProductCategory("selempang", "Selempang")),
                products = listOf(product),
                hasLoaded = true
            )
        )

        rule.onNodeWithTag("home_search_bar").assertIsDisplayed()
        rule.onNodeWithTag("home_category_selempang").assertIsDisplayed()
        rule.onNodeWithTag("home_first_featured").assertIsDisplayed()
    }

    @Test
    fun emptyFavoritesShowsPrompt() {
        render(
            AppUiState(
                categories = listOf(ProductCategory("selempang", "Selempang")),
                products = listOf(product),
                hasLoaded = true
            )
        )

        rule.onNodeWithTag("home_favorites_empty").assertIsDisplayed()
    }
}
