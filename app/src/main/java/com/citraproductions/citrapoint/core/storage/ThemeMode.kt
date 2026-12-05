package com.citraproductions.citrapoint.core.storage

/** Pilihan tema: ikuti sistem, selalu terang, atau selalu gelap. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * Baca tema baru; kalau belum ada, teruskan pilihan lama (`dark`) atau ikuti sistem.
 * Nilai baru yang tidak dikenal diabaikan agar preferensi rusak tidak mengunci aplikasi.
 */
internal fun resolveThemeMode(stored: String?, legacyDark: Boolean?): ThemeMode {
    stored?.let { value ->
        ThemeMode.entries.firstOrNull { it.name == value }?.let { return it }
    }
    return when (legacyDark) {
        true -> ThemeMode.DARK
        false -> ThemeMode.LIGHT
        null -> ThemeMode.SYSTEM
    }
}
