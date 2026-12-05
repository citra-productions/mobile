package com.citraproductions.citrapoint.core.network

import com.citraproductions.citrapoint.core.model.Photo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MappersTest {

    @Test
    fun `price without bounds asks the buyer to contact`() {
        assertEquals("Hubungi kami", formatPrice(null, null))
    }

    @Test
    fun `single price is formatted without a range`() {
        assertEquals("Rp50.000", formatPrice(50000, 50000))
        assertEquals("Rp50.000", formatPrice(50000, null))
    }

    @Test
    fun `price range separates both bounds`() {
        assertEquals("Rp50.000 - Rp150.000", formatPrice(50000, 150000))
    }

    @Test
    fun `thousands are grouped from the right`() {
        assertEquals("Rp1.234.567", formatRupiah(1234567))
        assertEquals("Rp0", formatRupiah(0))
    }

    @Test
    fun `product dto maps photos in position order`() {
        val dto = ProductDto(
            slug = "piagam",
            title = "Piagam",
            priceMin = 25000,
            priceMax = 25000,
            category = CategoryDto(slug = "plakat", title = "Plakat"),
            packagings = listOf(PackagingDto("Kayu"), PackagingDto("Akrilik")),
            photos = listOf(
                PhotoDto(url = "b.jpg", altText = "belakang", position = 2),
                PhotoDto(url = "a.jpg", altText = "depan", position = 1),
                PhotoDto(url = null, position = 3)
            )
        )

        val product = dto.toProduct()

        assertEquals("piagam", product.id)
        assertEquals("plakat", product.categoryId)
        assertEquals("Rp25.000", product.price)
        assertEquals("Kayu, Akrilik", product.packaging)
        assertEquals(listOf(Photo("a.jpg", "depan"), Photo("b.jpg", "belakang")), product.photos)
    }

    @Test
    fun `product dto tolerates missing fields`() {
        val product = ProductDto().toProduct()

        assertEquals("", product.id)
        assertEquals("Hubungi kami", product.price)
        assertEquals("-", product.packaging)
        assertTrue(product.photos.isEmpty())
    }

    @Test
    fun `faq dto without answer is dropped`() {
        assertEquals(null, FaqDto(question = "Hanya pertanyaan").toFaq())
        assertEquals("Tanya", FaqDto(question = "Tanya", answer = "Jawab").toFaq()?.question)
    }

    @Test
    fun `testimony keeps product title and upvote count`() {
        val testimony = TestimonyDto(
            id = 7,
            authorName = "Rina",
            content = "Rapi",
            product = ProductRefDto(title = "Plakat Akrilik"),
            upvoteCount = 3
        ).toTestimony()

        assertEquals(7, testimony.id)
        assertEquals("Plakat Akrilik", testimony.productName)
        assertEquals(3, testimony.upvoteCount)
    }
}
