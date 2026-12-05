package com.citraproductions.citrapoint.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween

/**
 * Satu bahasa gerak untuk seluruh navigasi:
 * tab bertukar dengan crossfade, detail memakai push/pop, input pencarian memakai modal.
 */
internal object CitraMotion {
    const val SplashMs = 320

    private const val TabMs = 200
    private const val EnterMs = 280
    private const val ExitMs = 240
    private const val SlideDivisor = 6
    private const val ModalDivisor = 8

    private val tabEnter: EnterTransition =
        fadeIn(tween(TabMs, easing = LinearOutSlowInEasing))
    private val tabExit: ExitTransition =
        fadeOut(tween(TabMs, easing = FastOutLinearInEasing))

    private val pushEnter: EnterTransition =
        slideInHorizontally(tween(EnterMs, easing = FastOutSlowInEasing)) { it / SlideDivisor } +
            fadeIn(tween(EnterMs, easing = LinearOutSlowInEasing))
    private val pushExit: ExitTransition =
        slideOutHorizontally(tween(ExitMs, easing = FastOutSlowInEasing)) { -it / SlideDivisor } +
            fadeOut(tween(ExitMs, easing = FastOutLinearInEasing))

    private val popEnter: EnterTransition =
        slideInHorizontally(tween(EnterMs, easing = FastOutSlowInEasing)) { -it / SlideDivisor } +
            fadeIn(tween(EnterMs, easing = LinearOutSlowInEasing))
    private val popExit: ExitTransition =
        slideOutHorizontally(tween(ExitMs, easing = FastOutSlowInEasing)) { it / SlideDivisor } +
            fadeOut(tween(ExitMs, easing = FastOutLinearInEasing))

    private val modalEnter: EnterTransition =
        slideInVertically(tween(EnterMs, easing = FastOutSlowInEasing)) { it / ModalDivisor } +
            fadeIn(tween(EnterMs, easing = LinearOutSlowInEasing))
    private val modalExit: ExitTransition =
        slideOutVertically(tween(ExitMs, easing = FastOutSlowInEasing)) { it / ModalDivisor } +
            fadeOut(tween(ExitMs, easing = FastOutLinearInEasing))

    fun enterFor(from: String?, to: String?): EnterTransition = when {
        to == Routes.SearchInput -> modalEnter
        to.isTab() -> tabEnter
        else -> pushEnter
    }

    fun exitFor(from: String?, to: String?): ExitTransition = when {
        to == Routes.SearchInput -> tabExit
        to.isTab() -> tabExit
        else -> pushExit
    }

    fun popEnterFor(from: String?, to: String?): EnterTransition = when {
        from == Routes.SearchInput -> tabEnter
        from.isTab() -> tabEnter
        else -> popEnter
    }

    fun popExitFor(from: String?, to: String?): ExitTransition = when {
        from == Routes.SearchInput -> modalExit
        from.isTab() -> tabExit
        else -> popExit
    }
}

private fun String?.isTab(): Boolean = this != null && this in Routes.Tabs
