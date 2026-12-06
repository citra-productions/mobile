package com.citraproductions.citrapoint

import android.app.Application
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.citraproductions.citrapoint.data.AppUiState
import com.citraproductions.citrapoint.core.storage.ThemeMode
import com.citraproductions.citrapoint.data.SubmitOutcome
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val container = (app as CitraApp).container

    val ui: StateFlow<AppUiState> get() = container.state

    val splashStartedAt = SystemClock.uptimeMillis()
    var splashDone by mutableStateOf(false)
        private set

    var query by mutableStateOf("")
    var chip by mutableStateOf<String?>(null)

    fun finishSplash() {
        splashDone = true
    }

    fun load() = container.refresh()

    fun toggleFav(id: String) = container.toggleFavorite(id)

    fun setThemeMode(mode: ThemeMode) = container.setThemeMode(mode)

    fun changeLanguage(value: Boolean) = container.setEnglish(value)

    fun addHistory(query: String) = container.addHistory(query)

    fun upvote(id: Int, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch { container.upvote(id).deliver(onDone) }
    }

    fun submitTestimony(
        name: String, context: String, content: String, productSlug: String?,
        onDone: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            container.submitTestimony(name, context, content, productSlug).deliver(onDone)
        }
    }

    fun submitFaq(question: String, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch { container.submitFaq(question).deliver(onDone) }
    }

    private fun SubmitOutcome.deliver(callback: (Boolean, String) -> Unit) = when (this) {
        is SubmitOutcome.Success -> callback(true, message)
        is SubmitOutcome.Failure -> callback(false, message)
    }
}
