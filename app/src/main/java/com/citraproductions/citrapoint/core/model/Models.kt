package com.citraproductions.citrapoint.core.model

/** Urutan kategori resmi di beranda. Kategori lain tampil setelahnya. */
val CategoryOrder = listOf("selempang", "plakat", "souvenir", "pin", "samir-medali")

data class ProductCategory(val id: String, val name: String)          // id = slug dari API

data class Photo(val url: String, val alt: String)

data class Faq(val question: String, val answer: String)

data class Product(
    val id: String,               // slug dari API
    val categoryId: String, val categoryName: String,
    val name: String, val price: String, val packaging: String, val desc: String,
    val photos: List<Photo>, val isFeatured: Boolean = false
)

data class Portfolio(
    val id: Int, val title: String, val year: Int, val month: Int,
    val description: String, val isFeatured: Boolean, val photos: List<Photo>
)

data class Testimony(
    val id: Int, val author: String, val context: String, val content: String,
    val productName: String?, val upvoteCount: Int
)

data class SiteContents(
    val about: String, val address: String, val hours: String,
    val whatsapp: String, val instagram: String
)
