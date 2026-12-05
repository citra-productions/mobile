package com.citraproductions.citrapoint.core.network

import com.citraproductions.citrapoint.core.model.Faq
import com.citraproductions.citrapoint.core.model.Photo
import com.citraproductions.citrapoint.core.model.Portfolio
import com.citraproductions.citrapoint.core.model.Product
import com.citraproductions.citrapoint.core.model.ProductCategory
import com.citraproductions.citrapoint.core.model.SiteContents
import com.citraproductions.citrapoint.core.model.Testimony

fun formatRupiah(n: Long): String = "Rp" + n.toString().reversed().chunked(3).joinToString(".").reversed()

fun formatPrice(min: Long?, max: Long?): String = when {
    min == null && max == null -> "Hubungi kami"
    min == null || max == null || min == max -> formatRupiah(min ?: max!!)
    else -> "${formatRupiah(min)} - ${formatRupiah(max)}"
}

fun ProductDto.toProduct() = Product(
    id = slug.orEmpty(),
    categoryId = category?.slug.orEmpty(), categoryName = category?.title.orEmpty(),
    name = title.orEmpty(), price = formatPrice(priceMin, priceMax),
    packaging = packagings.orEmpty().mapNotNull { it.title }.joinToString(", ").ifBlank { "-" },
    desc = description.orEmpty(),
    photos = photos.orEmpty().sortedBy { it.position ?: 0 }
        .mapNotNull { p -> p.url?.let { Photo(it, p.altText.orEmpty()) } },
    isFeatured = isFeatured == true
)

fun PortfolioDto.toPortfolio() = Portfolio(
    id = id ?: 0, title = title.orEmpty(), year = eventYear ?: 0, month = eventMonth ?: 1,
    description = description.orEmpty(), isFeatured = isFeatured == true,
    photos = photos.orEmpty().sortedBy { it.position ?: 0 }
        .mapNotNull { p -> p.url?.let { Photo(it, p.altText.orEmpty()) } }
)

fun TestimonyDto.toTestimony() = Testimony(
    id = id ?: 0, author = authorName.orEmpty(), context = authorContext.orEmpty(),
    content = content.orEmpty(), productName = product?.title,
    upvoteCount = upvoteCount ?: 0
)

fun SiteContentsDto.toSiteContents() = SiteContents(
    about = about.orEmpty(), address = address.orEmpty(), hours = operatingHours.orEmpty(),
    whatsapp = whatsapp.orEmpty(), instagram = instagram.orEmpty()
)

fun FaqDto.toFaq(): Faq? = if (question != null && answer != null) Faq(question, answer) else null

fun CategoryDto.toCategory(): ProductCategory? =
    if (slug != null && title != null) ProductCategory(slug, title) else null
