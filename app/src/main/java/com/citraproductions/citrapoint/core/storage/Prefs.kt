package com.citraproductions.citrapoint.core.storage

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal val Context.citraStore by preferencesDataStore(name = "citra_prefs")

/** Tema, bahasa, favorit, dan riwayat pencarian. Disimpan di DataStore, dibaca sebagai Flow. */
class Prefs(context: Context) {
    private val ctx = context.applicationContext
    private val FAV = stringSetPreferencesKey("favorites")
    private val THEME = stringPreferencesKey("theme_mode")
    private val DARK = booleanPreferencesKey("dark")
    private val EN = booleanPreferencesKey("english")
    private val HIST = stringPreferencesKey("history")

    val favorites: Flow<List<String>> = ctx.citraStore.data.map { p ->
        (p[FAV] ?: emptySet()).toList().sorted()
    }
    val themeMode: Flow<ThemeMode> = ctx.citraStore.data.map { p ->
        resolveThemeMode(p[THEME], if (DARK in p) p[DARK] else null)
    }
    val english: Flow<Boolean> = ctx.citraStore.data.map { it[EN] ?: false }
    val history: Flow<List<String>> = ctx.citraStore.data.map { p ->
        p[HIST]?.split("\n")?.filter { it.isNotBlank() } ?: listOf("piagam")
    }

    suspend fun toggleFavorite(id: String) {
        ctx.citraStore.edit { p ->
            val cur = p[FAV] ?: emptySet()
            p[FAV] = if (id in cur) cur - id else cur + id
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        ctx.citraStore.edit { it[THEME] = mode.name }
    }

    suspend fun setEnglish(value: Boolean) {
        ctx.citraStore.edit { it[EN] = value }
    }

    suspend fun setHistory(list: List<String>) {
        ctx.citraStore.edit { it[HIST] = list.joinToString("\n") }
    }
}
