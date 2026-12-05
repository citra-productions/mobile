package com.citraproductions.citrapoint.core.storage

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {

    @Test
    fun storedModeWinsOverLegacyChoice() {
        assertEquals(ThemeMode.DARK, resolveThemeMode("DARK", false))
    }

    @Test
    fun legacyDarkBecomesDark() {
        assertEquals(ThemeMode.DARK, resolveThemeMode(null, true))
    }

    @Test
    fun legacyLightBecomesLight() {
        assertEquals(ThemeMode.LIGHT, resolveThemeMode(null, false))
    }

    @Test
    fun missingPreferenceFollowsSystem() {
        assertEquals(ThemeMode.SYSTEM, resolveThemeMode(null, null))
    }

    @Test
    fun invalidStoredValueFallsBackToLegacyChoice() {
        assertEquals(ThemeMode.LIGHT, resolveThemeMode("UNKNOWN", false))
    }
}
