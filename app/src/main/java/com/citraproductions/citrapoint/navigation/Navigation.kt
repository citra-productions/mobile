package com.citraproductions.citrapoint.navigation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.WindowCompat

fun Context.findActivity(): Activity? {
    var c = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

fun Activity.paintWindow(dark: Boolean) {
    window.setBackgroundDrawable((if (dark) 0xFF0F1320.toInt() else 0xFFFFFFFF.toInt()).toDrawable())
}

/** Splash selalu putih; setelah splash, ikon system bar mengikuti tema aplikasi. */
fun Activity.setLightSystemBars(light: Boolean) {
    WindowCompat.getInsetsController(window, window.decorView).apply {
        isAppearanceLightStatusBars = light
        isAppearanceLightNavigationBars = light
    }
}
