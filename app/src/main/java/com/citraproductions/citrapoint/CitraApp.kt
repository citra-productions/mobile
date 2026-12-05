package com.citraproductions.citrapoint

import android.app.Application
import android.content.Context
import com.citraproductions.citrapoint.core.network.ApiFactory
import com.citraproductions.citrapoint.core.network.isOnline
import com.citraproductions.citrapoint.core.storage.Prefs
import com.citraproductions.citrapoint.core.storage.PrefsCatalogCache
import com.citraproductions.citrapoint.core.storage.ThemeMode
import com.citraproductions.citrapoint.data.AppUiState
import com.citraproductions.citrapoint.data.CatalogRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CitraApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        container // mulai muat data saat aplikasi dibuka, bukan saat layar pertama tampil
    }
}

/** Dependency aplikasi: satu repository dan satu alur state untuk semua Activity. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val prefs = Prefs(appContext)
    private val repository = CatalogRepository(
        api = ApiFactory.create(),
        cache = PrefsCatalogCache(appContext),
        online = { isOnline(appContext) },
        scope = scope
    )

    val state: StateFlow<AppUiState> = combine(
        repository.state,
        prefs.favorites,
        prefs.themeMode,
        prefs.english,
        prefs.history
    ) { catalog, favorites, themeMode, english, history ->
        AppUiState(
            categories = catalog.categories,
            products = catalog.products,
            faqs = catalog.faqs,
            portfolios = catalog.portfolios,
            testimonies = catalog.testimonies,
            siteContents = catalog.siteContents,
            isLoading = catalog.isLoading,
            isOffline = catalog.isOffline,
            hasLoaded = catalog.hasLoaded,
            favorites = favorites,
            themeMode = themeMode,
            english = english,
            history = history
        )
    }.stateIn(scope, SharingStarted.Eagerly, AppUiState())

    init {
        repository.preload()
    }

    fun refresh() = repository.refresh(force = true)

    fun toggleFavorite(id: String) {
        scope.launch { prefs.toggleFavorite(id) }
    }

    fun setThemeMode(mode: ThemeMode) {
        scope.launch { prefs.setThemeMode(mode) }
    }

    fun setEnglish(value: Boolean) {
        scope.launch { prefs.setEnglish(value) }
    }

    fun addHistory(query: String) {
        if (query.isBlank()) return
        val next = (listOf(query) + state.value.history.filter { it != query }).take(5)
        scope.launch { prefs.setHistory(next) }
    }

    suspend fun submitTestimony(name: String, context: String, content: String, productSlug: String?) =
        repository.submitTestimony(name, context, content, productSlug)

    suspend fun submitFaq(question: String) = repository.submitFaq(question)

    suspend fun upvote(id: Int) = repository.upvote(id)
}
