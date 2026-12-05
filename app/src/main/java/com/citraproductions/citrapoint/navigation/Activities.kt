package com.citraproductions.citrapoint.navigation

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.ui.CitraTheme
import com.citraproductions.citrapoint.feature.catalog.CategoryScreen
import com.citraproductions.citrapoint.feature.catalog.ProductDetailScreen
import com.citraproductions.citrapoint.feature.contact.ContactScreen
import com.citraproductions.citrapoint.feature.faq.FaqScreen
import com.citraproductions.citrapoint.feature.favorites.FavoritesScreen
import com.citraproductions.citrapoint.feature.home.HomeScreen
import com.citraproductions.citrapoint.feature.others.OthersScreen
import com.citraproductions.citrapoint.feature.portfolio.PortfolioScreen
import com.citraproductions.citrapoint.feature.search.SearchInputScreen
import com.citraproductions.citrapoint.feature.search.SearchScreen
import com.citraproductions.citrapoint.feature.splash.SplashScreen
import com.citraproductions.citrapoint.feature.testimony.TestimonyScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setCitraContent("home") { HomeScreen(it) }
    }
}

class SearchActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setCitraContent("search") { vm ->
            // Layar input pencarian = Activity terpisah, hasil query dikirim balik lewat Activity Result
            val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
                if (r.resultCode == Activity.RESULT_OK) vm.query = r.data?.getStringExtra(EXTRA_QUERY).orEmpty()
            }
            SearchScreen(vm) {
                launcher.launch(
                    Intent(this@SearchActivity, SearchInputActivity::class.java).putExtra(EXTRA_QUERY, vm.query)
                )
            }
        }
    }
}

class SearchInputActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initial = intent.getStringExtra(EXTRA_QUERY).orEmpty()
        setCitraContent("search") { vm ->
            SearchInputScreen(
                vm, initial,
                onSubmit = { q ->
                    vm.addHistory(q)
                    setResult(Activity.RESULT_OK, Intent().putExtra(EXTRA_QUERY, q))
                    finish()
                },
                onBack = { finish() }
            )
        }
    }
}

class FavoriteActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setCitraContent("favorites") { FavoritesScreen(it) }
    }
}

class OthersActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setCitraContent("others") { OthersScreen(it) }
    }
}

class CategoryListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getStringExtra(EXTRA_CATEGORY_ID).orEmpty()
        setCitraContent("home") { CategoryScreen(id, it) }
    }
}

class ProductDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getStringExtra(EXTRA_PRODUCT_ID).orEmpty()
        setCitraContent("home") { ProductDetailScreen(id, it) }
    }
}

class PortfolioActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setCitraContent("others") { PortfolioScreen(it) }
    }
}

class TestimonyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setCitraContent("others") { TestimonyScreen(it) }
    }
}

class FaqActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setCitraContent("others") { FaqScreen(it) }
    }
}

class ContactActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setCitraContent("others") { ContactScreen(it) }
    }
}

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AppViewModel = viewModel()
            val state by vm.ui.collectAsStateWithLifecycle()
            LaunchedEffect(state.dark) { paintWindow(state.dark) }
            CitraTheme(state.dark, state.english) {
                SplashScreen {
                    startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                    finish()
                }
            }
        }
    }
}
