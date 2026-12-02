package com.citra.point

import android.os.Bundle
import androidx.activity.ComponentActivity

class PortfolioActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setCitraContent("others") { PortfolioScreen() }
    }
}
