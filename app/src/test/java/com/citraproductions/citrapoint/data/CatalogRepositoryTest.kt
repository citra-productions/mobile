package com.citraproductions.citrapoint.data

import com.citraproductions.citrapoint.core.model.Faq
import com.citraproductions.citrapoint.core.model.Product
import com.citraproductions.citrapoint.core.model.ProductCategory
import com.citraproductions.citrapoint.core.model.Testimony
import com.citraproductions.citrapoint.core.network.CategoryDto
import com.citraproductions.citrapoint.core.network.CitraApi
import com.citraproductions.citrapoint.core.network.DataDto
import com.citraproductions.citrapoint.core.network.FaqDto
import com.citraproductions.citrapoint.core.network.FaqRequest
import com.citraproductions.citrapoint.core.network.MessageDto
import com.citraproductions.citrapoint.core.network.MetaDto
import com.citraproductions.citrapoint.core.network.PageDto
import com.citraproductions.citrapoint.core.network.PortfolioDto
import com.citraproductions.citrapoint.core.network.ProductDto
import com.citraproductions.citrapoint.core.network.SiteContentsDto
import com.citraproductions.citrapoint.core.network.TestimonyDto
import com.citraproductions.citrapoint.core.network.TestimonyRequest
import com.citraproductions.citrapoint.core.network.UpvoteDto
import com.citraproductions.citrapoint.core.storage.CachedCatalog
import com.citraproductions.citrapoint.core.storage.CatalogCache
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class CatalogRepositoryTest {

    private class FakeCache(var stored: CachedCatalog? = null) : CatalogCache {
        var writes = 0
        override suspend fun read(): CachedCatalog? = stored
        override suspend fun write(snapshot: CachedCatalog) {
            stored = snapshot
            writes++
        }
    }

    private class FakeApi : CitraApi {
        var productPages: List<PageDto<ProductDto>> = listOf(
            PageDto(data = listOf(ProductDto(slug = "piagam", title = "Piagam")), meta = MetaDto(lastPage = 1))
        )
        var categoryList: List<CategoryDto> = listOf(
            CategoryDto(slug = "selempang", title = "Selempang"),
            CategoryDto(slug = "pin", title = "Pin"),
            CategoryDto(slug = "tes", title = "Tes")
        )
        var failProducts = false
        var failTestimonyReload = false
        var failSubmit = false
        var upvoteResult: UpvoteDto? = null
        var testimonyList: List<TestimonyDto> = listOf(
            TestimonyDto(id = 1, authorName = "Rina", content = "Rapi", upvoteCount = 2)
        )
        var categoryPage2: List<CategoryDto>? = null
        var faqPage2: List<FaqDto>? = null
        var portfolioPage2: List<PortfolioDto>? = null
        var testimonyPage2: List<TestimonyDto>? = null

        private fun <T> paged(page: Int, first: List<T>, second: List<T>?): PageDto<T> {
            val last = if (second == null) 1 else 2
            return if (page == 1) PageDto(data = first, meta = MetaDto(lastPage = last))
            else PageDto(data = second.orEmpty(), meta = MetaDto(lastPage = last))
        }

        override suspend fun categories(page: Int, perPage: Int): PageDto<CategoryDto> =
            paged(page, categoryList, categoryPage2)

        override suspend fun products(page: Int, perPage: Int): PageDto<ProductDto> {
            if (failProducts) throw IOException("offline")
            return productPages.getOrElse(page - 1) { PageDto(meta = MetaDto(lastPage = page)) }
        }

        override suspend fun faqs(page: Int, perPage: Int): PageDto<FaqDto> =
            paged(page, listOf(FaqDto(question = "Bisa desain sendiri?", answer = "Bisa.")), faqPage2)

        override suspend fun portfolios(page: Int, perPage: Int): PageDto<PortfolioDto> =
            paged(page, listOf(PortfolioDto(id = 1, title = "Wisuda", eventYear = 2025, eventMonth = 6)), portfolioPage2)

        override suspend fun testimonies(page: Int, sort: String, perPage: Int): PageDto<TestimonyDto> {
            if (failTestimonyReload) throw IOException("reload failed")
            return paged(page, testimonyList, testimonyPage2)
        }

        override suspend fun siteContents(): DataDto<SiteContentsDto> =
            DataDto(data = SiteContentsDto(whatsapp = "628123", address = "Bandung"))

        override suspend fun submitTestimony(body: TestimonyRequest): MessageDto {
            if (failSubmit) throw IOException("submit failed")
            return MessageDto(message = "Testimoni tersimpan")
        }

        override suspend fun upvote(id: Int): UpvoteDto {
            upvoteResult?.let { return it }
            throw IOException("upvote failed")
        }

        override suspend fun submitFaq(body: FaqRequest): MessageDto =
            MessageDto(message = "Pertanyaan tersimpan")
    }

    private fun repository(
        api: CitraApi = FakeApi(),
        cache: CatalogCache = FakeCache(),
        online: Boolean = true,
        scope: kotlinx.coroutines.CoroutineScope
    ) = CatalogRepository(api, cache, online = { online }, scope = scope)

    @Test
    fun `load fills state from every endpoint`() = runTest {
        val api = FakeApi()
        val cache = FakeCache()
        val repo = repository(api, cache, scope = this)

        repo.load()

        val state = repo.state.value
        assertEquals("Piagam", state.products.single().name)
        assertEquals(listOf("Selempang", "Pin"), state.categories.map { it.name })
        assertEquals("Bisa.", state.faqs.single().answer)
        assertEquals("Wisuda", state.portfolios.single().title)
        assertEquals("Rina", state.testimonies.single().author)
        assertEquals("628123", state.siteContents?.whatsapp)
        assertFalse(state.isOffline)
        assertTrue(state.hasLoaded)
        assertTrue(cache.writes == 1)
        assertEquals(1, cache.stored?.products?.size)
    }

    @Test
    fun `products from multiple pages are combined`() = runTest {
        val api = FakeApi().apply {
            productPages = listOf(
                PageDto(data = listOf(ProductDto(slug = "a", title = "A")), meta = MetaDto(lastPage = 2)),
                PageDto(data = listOf(ProductDto(slug = "b", title = "B")), meta = MetaDto(lastPage = 2))
            )
        }
        val repo = repository(api, scope = this)

        repo.load()

        assertEquals(listOf("a", "b"), repo.state.value.products.map { it.id })
    }

    @Test
    fun `cache is restored before the network answers`() = runTest {
        val cached = CachedCatalog(
            categories = listOf(ProductCategory("selempang", "Selempang")),
            products = listOf(Product("piagam", "plakat", "Plakat", "Piagam", "Rp1", "-", "", emptyList())),
            faqs = listOf(Faq("Tanya", "Jawab"))
        )
        val repo = repository(cache = FakeCache(cached), online = false, scope = this)

        repo.restoreCache()
        repo.load()

        assertEquals("Piagam", repo.state.value.products.single().name)
        assertTrue(repo.state.value.isOffline)
    }

    @Test
    fun `without connection the repository reports offline and keeps old data`() = runTest {
        val api = FakeApi()
        val repo = repository(api, online = true, scope = this)
        repo.load()

        val offline = repository(api, online = false, scope = this)
        offline.restoreCache()
        offline.load()

        assertTrue(offline.state.value.isOffline)
        assertFalse(offline.state.value.isLoading)
    }

    @Test
    fun `network failure keeps the previous catalog and flags offline`() = runTest {
        val api = FakeApi()
        val repo = repository(api, scope = this)
        repo.load()

        api.failProducts = true
        repo.load(force = true)

        assertEquals("Piagam", repo.state.value.products.single().name)
        assertTrue(repo.state.value.isOffline)
        assertFalse(repo.state.value.isLoading)
    }

    @Test
    fun `submitted testimony counts as success when the reload fails`() = runTest {
        val api = FakeApi().apply { failTestimonyReload = true }
        val repo = repository(api, scope = this)

        val outcome = repo.submitTestimony("Rina", "", "Rapi", null)

        assertTrue(outcome is SubmitOutcome.Success)
        assertEquals("Testimoni tersimpan", (outcome as SubmitOutcome.Success).message)
    }

    @Test
    fun `failed submission reports a readable message`() = runTest {
        val api = FakeApi().apply { failSubmit = true }
        val repo = repository(api, scope = this)

        val outcome = repo.submitTestimony("Rina", "", "Rapi", null)

        assertTrue(outcome is SubmitOutcome.Failure)
        assertEquals(
            "Tidak dapat mengirim data. Periksa koneksi lalu coba lagi.",
            (outcome as SubmitOutcome.Failure).message
        )
    }

    @Test
    fun `upvote updates the testimony count`() = runTest {
        val api = FakeApi().apply { upvoteResult = UpvoteDto(upvoted = true, upvoteCount = 9) }
        val repo = repository(api, scope = this)
        repo.load()

        val outcome = repo.upvote(1)

        assertTrue(outcome is SubmitOutcome.Success)
        assertEquals(9, repo.state.value.testimonies.single().upvoteCount)
    }

    @Test
    fun `upvote failure is reported instead of swallowed`() = runTest {
        val repo = repository(FakeApi(), scope = this)
        repo.load()

        val outcome = repo.upvote(1)

        assertTrue(outcome is SubmitOutcome.Failure)
        assertEquals(2, repo.state.value.testimonies.single().upvoteCount)
    }

    @Test
    fun `only official and used categories are shown in the official order`() = runTest {
        val api = FakeApi().apply {
            categoryList = listOf(
                CategoryDto(slug = "tes", title = "Tes"),
                CategoryDto(slug = "random", title = "Random"),
                CategoryDto(slug = "pin", title = "Pin"),
                CategoryDto(slug = "selempang", title = "Selempang")
            )
            productPages = listOf(
                PageDto(
                    data = listOf(ProductDto(slug = "p", title = "P", category = CategoryDto("random", "Random"))),
                    meta = MetaDto(lastPage = 1)
                )
            )
        }
        val repo = repository(api, scope = this)

        repo.load()

        assertEquals(listOf("selempang", "pin", "random"), repo.state.value.categories.map { it.id })
    }

    @Test
    fun `offline flag is cleared after a successful retry`() = runTest {
        val api = FakeApi()
        val repo = repository(api, online = false, scope = this)
        repo.load()
        assertTrue(repo.state.value.isOffline)

        val online = repository(api, online = true, scope = this)
        online.load()

        assertFalse(online.state.value.isOffline)
    }

    @Test
    fun `all list endpoints combine pages`() = runTest {
        val api = FakeApi().apply {
            categoryPage2 = listOf(CategoryDto(slug = "souvenir", title = "Souvenir"))
            faqPage2 = listOf(FaqDto(question = "Kedua", answer = "Jawab"))
            portfolioPage2 = listOf(PortfolioDto(id = 2, title = "Wisuda 2", eventYear = 2026, eventMonth = 1))
            testimonyPage2 = listOf(TestimonyDto(id = 2, authorName = "Budi", content = "Oke", upvoteCount = 0))
        }
        val repo = repository(api, scope = this)

        repo.load()

        assertEquals(listOf("selempang", "souvenir", "pin"), repo.state.value.categories.map { it.id })
        assertEquals(2, repo.state.value.faqs.size)
        assertEquals(2, repo.state.value.portfolios.size)
        assertEquals(2, repo.state.value.testimonies.size)
    }

    @Test
    fun `testimony list is refreshed after a successful submission`() = runTest {
        val api = FakeApi()
        val repo = repository(api, scope = this)
        repo.load()
        api.testimonyList = api.testimonyList + TestimonyDto(id = 2, authorName = "Baru", content = "Mantap")

        repo.submitTestimony("Baru", "", "Mantap", null)

        assertEquals(listOf(1, 2), repo.state.value.testimonies.map { it.id })
    }
}
