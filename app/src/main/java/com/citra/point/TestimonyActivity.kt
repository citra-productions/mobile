package com.citra.point

import android.os.Bundle
import androidx.activity.ComponentActivity

class TestimonyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setCitraContent("others") { TestimonyScreen(it) }
    }
}
