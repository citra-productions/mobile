package com.citraproductions.citrapoint.navigation

import android.net.Uri

object Routes {
    const val Home = "home"
    const val Catalog = "catalog"
    const val Favorites = "favorites"
    const val More = "more"
    const val SearchInput = "search-input"
    const val Portfolio = "portfolio"
    const val Faq = "faq"
    const val Testimony = "testimony"
    const val Contact = "contact"
    const val About = "about"

    private const val CategoryBase = "category"
    const val Category = "$CategoryBase/{slug}"
    fun category(slug: String) = "$CategoryBase/${Uri.encode(slug)}"

    private const val ProductBase = "product"
    const val Product = "$ProductBase/{slug}"
    fun product(slug: String) = "$ProductBase/${Uri.encode(slug)}"

    val Tabs = setOf(Home, Catalog, Favorites, More)
}
