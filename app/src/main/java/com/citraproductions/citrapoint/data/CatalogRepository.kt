package com.citraproductions.citrapoint.data

import com.citraproductions.citrapoint.core.model.CategoryOrder
import com.citraproductions.citrapoint.core.model.Faq
import com.citraproductions.citrapoint.core.model.Portfolio
import com.citraproductions.citrapoint.core.model.Product
import com.citraproductions.citrapoint.core.model.ProductCategory
import com.citraproductions.citrapoint.core.model.SiteContents
import com.citraproductions.citrapoint.core.model.Testimony
import com.citraproductions.citrapoint.core.network.CitraApi
import com.citraproductions.citrapoint.core.network.FaqRequest
import com.citraproductions.citrapoint.core.network.PageDto
import com.citraproductions.citrapoint.core.network.TestimonyRequest
import com.citraproductions.citrapoint.core.network.toCategory
import com.citraproductions.citrapoint.core.network.toFaq
import com.citraproductions.citrapoint.core.network.toPortfolio
import com.citraproductions.citrapoint.core.network.toProduct
import com.citraproductions.citrapoint.core.network.toSiteContents
import com.citraproductions.citrapoint.core.network.toTestimony
import com.citraproductions.citrapoint.core.storage.CachedCatalog
import com.citraproductions.citrapoint.core.storage.CatalogCache
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

data class CatalogState(
    val categories: List<ProductCategory> = emptyList(),
    val products: List<Product> = emptyList(),
    val faqs: List<Faq> = emptyList(),
    val portfolios: List<Portfolio> = emptyList(),
    val testimonies: List<Testimony> = emptyList(),
    val siteContents: SiteContents? = null,
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
    val hasLoaded: Boolean = false
)

sealed interface SubmitOutcome {
    data class Success(val message: String) : SubmitOutcome
    data class Failure(val message: String) : SubmitOutcome
}

/**
 * Sumber tunggal katalog. Dimiliki Application, jadi semua Activity membaca state yang sama
 * dan pemuatan data tidak diulang setiap kali layar dibuka.
 */
class CatalogRepository(
    private val api: CitraApi,
    private val cache: CatalogCache,
    private val online: () -> Boolean,
    private val scope: CoroutineScope
) {
    private val _state = MutableStateFlow(CatalogState())
    val state: StateFlow<CatalogState> = _state.asStateFlow()

    private val loadMutex = Mutex()
    private var loadJob: Job? = null
    private var cacheRestored = false

    /** Baca cache sekali, lalu ambil data terbaru dari API. */
    fun preload() {
        scope.launch {
            restoreCache()
            load()
        }
    }

    suspend fun restoreCache() {
        if (cacheRestored) return
        cacheRestored = true
        val cached = cache.read() ?: return
        _state.update {
            it.copy(
                categories = cached.categories,
                products = cached.products,
                faqs = cached.faqs
            )
        }
    }

    /** Tombol "Coba lagi" memakai force = true. */
    fun refresh(force: Boolean = false) {
        if (loadJob?.isActive == true) return
        loadJob = scope.launch { load(force) }
    }

    suspend fun load(force: Boolean = false) {
        loadMutex.withLock {
            if (_state.value.hasLoaded && !force) return
            if (!online()) {
                _state.update { it.copy(isOffline = true, isLoading = false) }
                return
            }
            _state.update { it.copy(isLoading = true) }
            try {
                val products = fetchAll { api.products(it, PER_PAGE) }.map { it.toProduct() }
                val used = products.map { it.categoryId }.toSet()
                val categories = fetchAll { api.categories(it, PER_PAGE) }
                    .mapNotNull { it.toCategory() }
                    // lima kategori resmi tetap tampil walau kosong; kategori lain hanya bila punya produk
                    .filter { it.id in CategoryOrder || it.id in used }
                    .sortedBy { CategoryOrder.indexOf(it.id).let { i -> if (i < 0) 99 else i } }
                val faqs = bestEffort({ fetchAll { api.faqs(it, PER_PAGE) }.mapNotNull { d -> d.toFaq() } }, _state.value.faqs)
                val portfolios = bestEffort({ fetchAll { api.portfolios(it, PER_PAGE) }.map { it.toPortfolio() } }, _state.value.portfolios)
                val testimonies = bestEffort({ fetchAll { page -> api.testimonies(page = page, perPage = PER_PAGE) }.map { it.toTestimony() } }, _state.value.testimonies)
                val contents = bestEffort({ api.siteContents().data?.toSiteContents() }, _state.value.siteContents)

                _state.update {
                    it.copy(
                        categories = categories,
                        products = products,
                        faqs = faqs,
                        portfolios = portfolios,
                        testimonies = testimonies,
                        siteContents = contents,
                        isLoading = false,
                        isOffline = false,
                        hasLoaded = true
                    )
                }
                writeCache()
            } catch (_: Exception) {
                _state.update { it.copy(isLoading = false, isOffline = true) }
            }
        }
    }

    suspend fun submitTestimony(
        name: String, context: String, content: String, productSlug: String?
    ): SubmitOutcome = try {
        val response = api.submitTestimony(
            TestimonyRequest(name.trim(), context.trim().ifBlank { null }, content.trim(), productSlug)
        )
        // Testimoni baru menunggu moderasi; gagal menyegarkan daftar tidak membatalkan kiriman.
        runCatching { reloadTestimonies() }
        SubmitOutcome.Success(response.message ?: "Testimoni terkirim dan menunggu moderasi.")
    } catch (e: Exception) {
        SubmitOutcome.Failure(friendlyError(e))
    }

    suspend fun submitFaq(question: String): SubmitOutcome = try {
        val response = api.submitFaq(FaqRequest(question.trim()))
        SubmitOutcome.Success(response.message ?: "Pertanyaan terkirim dan menunggu moderasi.")
    } catch (e: Exception) {
        SubmitOutcome.Failure(friendlyError(e))
    }

    suspend fun upvote(id: Int): SubmitOutcome = try {
        val result = api.upvote(id)
        val count = result.upvoteCount ?: 0
        _state.update { s ->
            s.copy(testimonies = s.testimonies.map { if (it.id == id) it.copy(upvoteCount = count) else it })
        }
        SubmitOutcome.Success(if (result.upvoted == true) "Dukungan tercatat." else "Dukungan sudah tercatat.")
    } catch (e: Exception) {
        SubmitOutcome.Failure(friendlyError(e))
    }

    private suspend fun reloadTestimonies() {
        val list = fetchAll { page -> api.testimonies(page = page, perPage = PER_PAGE) }.map { it.toTestimony() }
        _state.update { it.copy(testimonies = list) }
    }

    private suspend fun writeCache() {
        val s = _state.value
        runCatching {
            cache.write(CachedCatalog(s.categories, s.products, s.faqs))
        }
    }

    private suspend fun <T> bestEffort(fetch: suspend () -> T, fallback: T): T =
        try { fetch() } catch (_: Exception) { fallback }

    /** Ambil semua halaman supaya katalog, pencarian, dan daftar lain tidak terpotong. */
    private suspend fun <T> fetchAll(fetch: suspend (Int) -> PageDto<T>): List<T> {
        val out = mutableListOf<T>()
        var page = 1
        while (page <= MAX_PAGES) {
            val res = fetch(page)
            out += res.data.orEmpty()
            if (page >= (res.meta?.lastPage ?: 1)) break
            page++
        }
        return out
    }

    private fun friendlyError(e: Exception): String = when {
        e is HttpException && e.code() == 429 -> "Terlalu banyak permintaan. Coba lagi beberapa saat."
        e is HttpException && e.code() == 422 -> "Periksa kembali isian Anda."
        else -> "Tidak dapat mengirim data. Periksa koneksi lalu coba lagi."
    }

    companion object {
        const val PER_PAGE = 50
        private const val MAX_PAGES = 40
    }
}
