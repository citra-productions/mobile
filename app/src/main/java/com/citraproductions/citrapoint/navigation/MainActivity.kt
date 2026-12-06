package com.citraproductions.citrapoint.navigation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.storage.ThemeMode
import com.citraproductions.citrapoint.core.ui.CitraNavBar
import com.citraproductions.citrapoint.core.ui.CitraTheme
import com.citraproductions.citrapoint.feature.about.AboutScreen
import com.citraproductions.citrapoint.feature.catalog.CategoryScreen
import com.citraproductions.citrapoint.feature.catalog.ProductDetailScreen
import com.citraproductions.citrapoint.feature.contact.ContactScreen
import com.citraproductions.citrapoint.feature.faq.FaqScreen
import com.citraproductions.citrapoint.feature.favorites.FavoritesScreen
import com.citraproductions.citrapoint.feature.home.HomeScreen
import com.citraproductions.citrapoint.feature.others.OthersScreen
import com.citraproductions.citrapoint.feature.portfolio.PortfolioScreen
import com.citraproductions.citrapoint.feature.search.CatalogRoute
import com.citraproductions.citrapoint.feature.search.SearchInputScreen
import com.citraproductions.citrapoint.feature.splash.SplashScreen
import com.citraproductions.citrapoint.feature.testimony.TestimonyScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { CitraRoot() }
    }
}

@Composable
fun CitraRoot() {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val vm: AppViewModel = viewModel()
    val state by vm.ui.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val dark = when (state.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    LaunchedEffect(dark, vm.splashDone) {
        activity?.paintWindow(dark)
        activity?.setLightSystemBars(if (vm.splashDone) !dark else true)
    }
    CitraTheme(dark, state.english) {
        Crossfade(
            targetState = vm.splashDone,
            animationSpec = tween(CitraMotion.SplashMs),
            label = "splash"
        ) { done ->
            if (done) {
                CitraNavHost(vm)
            } else {
                SplashScreen(
                    loading = state.isLoading,
                    ready = state.hasLoaded || state.isOffline,
                    startedAt = vm.splashStartedAt,
                    onDone = vm::finishSplash
                )
            }
        }
    }
}

@Composable
private fun CitraNavHost(vm: AppViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    var selectedTab by rememberSaveable { mutableStateOf(Routes.Home) }
    val showBar = route == null || route in Routes.Tabs

    LaunchedEffect(route) {
        if (route != null && route in Routes.Tabs) selectedTab = route
    }

    Scaffold(
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            AnimatedVisibility(
                visible = showBar,
                enter = fadeIn(tween(200)) + expandVertically(tween(200)),
                exit = fadeOut(tween(160)) + shrinkVertically(tween(160))
            ) {
                CitraNavBar(selectedTab) { tab ->
                    selectedTab = tab
                    nav.navigateToTab(tab)
                }
            }
        }
    ) { pad ->
        NavHost(
            navController = nav,
            startDestination = Routes.Home,
            modifier = Modifier.fillMaxSize().padding(pad),
            enterTransition = {
                CitraMotion.enterFor(initialState.destination.route, targetState.destination.route)
            },
            exitTransition = {
                CitraMotion.exitFor(initialState.destination.route, targetState.destination.route)
            },
            popEnterTransition = {
                CitraMotion.popEnterFor(initialState.destination.route, targetState.destination.route)
            },
            popExitTransition = {
                CitraMotion.popExitFor(initialState.destination.route, targetState.destination.route)
            }
        ) {
            composable(Routes.Home) {
                HomeScreen(
                    vm,
                    onOpenProduct = { nav.navigate(Routes.product(it)) },
                    onOpenCategory = { nav.navigate(Routes.category(it)) },
                    onOpenFavorites = { nav.navigateToTab(Routes.Favorites) },
                    onOpenCatalog = {
                        vm.query = ""
                        vm.chip = null
                        nav.navigateToTab(Routes.Catalog)
                    },
                    onOpenSearch = {
                        vm.query = ""
                        vm.chip = null
                        nav.navigateToTab(Routes.Catalog)
                        nav.navigate(Routes.SearchInput)
                    }
                )
            }
            composable(Routes.Catalog) {
                CatalogRoute(
                    vm,
                    onOpenProduct = { nav.navigate(Routes.product(it)) },
                    onOpenInput = { nav.navigate(Routes.SearchInput) }
                )
            }
            composable(Routes.SearchInput) {
                SearchInputScreen(
                    vm,
                    initial = vm.query,
                    onSubmit = { q ->
                        vm.addHistory(q)
                        vm.query = q
                        nav.popBackStack()
                    },
                    onBack = { nav.popBackStack() }
                )
            }
            composable(Routes.Favorites) {
                FavoritesScreen(
                    vm,
                    onOpenProduct = { nav.navigate(Routes.product(it)) },
                    onBrowse = { nav.navigateToTab(Routes.Catalog) }
                )
            }
            composable(Routes.More) {
                OthersScreen(
                    vm,
                    onOpenPortfolio = { nav.navigate(Routes.Portfolio) },
                    onOpenTestimony = { nav.navigate(Routes.Testimony) },
                    onOpenFaq = { nav.navigate(Routes.Faq) },
                    onOpenContact = { nav.navigate(Routes.Contact) },
                    onOpenAbout = { nav.navigate(Routes.About) }
                )
            }
            composable(
                route = Routes.Category,
                arguments = listOf(navArgument("slug") { type = NavType.StringType })
            ) { entry ->
                CategoryScreen(
                    initialId = entry.arguments?.getString("slug").orEmpty(),
                    vm = vm,
                    onOpenProduct = { nav.navigate(Routes.product(it)) },
                    onBack = { nav.popBackStack() }
                )
            }
            composable(
                route = Routes.Product,
                arguments = listOf(navArgument("slug") { type = NavType.StringType })
            ) { entry ->
                ProductDetailScreen(
                    id = entry.arguments?.getString("slug").orEmpty(),
                    vm = vm,
                    onBack = { nav.popBackStack() }
                )
            }
            composable(Routes.Portfolio) { PortfolioScreen(vm) { nav.popBackStack() } }
            composable(Routes.Faq) { FaqScreen(vm) { nav.popBackStack() } }
            composable(Routes.Testimony) { TestimonyScreen(vm) { nav.popBackStack() } }
            composable(Routes.Contact) { ContactScreen(vm) { nav.popBackStack() } }
            composable(Routes.About) { AboutScreen { nav.popBackStack() } }
        }
    }
}

private fun NavHostController.navigateToTab(route: String) {
    if (currentDestination?.route == route) return
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
