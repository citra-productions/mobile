package com.citraproductions.citrapoint.feature.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.citraproductions.citrapoint.BuildConfig
import com.citraproductions.citrapoint.core.ui.BackRow
import com.citraproductions.citrapoint.core.ui.CitraMark
import com.citraproductions.citrapoint.core.ui.LogoBar
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.tr

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().navigationBarsPadding().testTag("about_screen")) {
        LogoBar()
        Column(Modifier.verticalScroll(rememberScrollState())) {
            BackRow(tr("Kembali", "Back")) { onBack() }
            Column(
                Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    tr("Tentang aplikasi", "About app"),
                    fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CitraMark(64.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("CitraPoint", fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                        Text(
                            tr(
                                "Aplikasi katalog souvenir Citra Productions",
                                "Citra Productions souvenir catalog app"
                            ),
                            fontSize = 14.sp, lineHeight = 20.sp, color = cs.onSurfaceVariant
                        )
                    }
                }
                Text(
                    tr("Versi aplikasi", "App version") + " " + BuildConfig.VERSION_NAME,
                    fontSize = 14.sp, lineHeight = 20.sp,
                    modifier = Modifier.testTag("about_version")
                )
                HorizontalDivider(color = cs.outlineVariant)
                Text(
                    tr(
                        "CitraPoint membantu calon pembeli melihat katalog souvenir, menyimpan favorit, " +
                            "membaca portofolio dan testimoni, serta menghubungi admin Citra Productions.",
                        "CitraPoint helps buyers browse the souvenir catalog, save favorites, read the " +
                            "portfolio and testimonials, and contact the Citra Productions admin."
                    ),
                    fontSize = 16.sp, lineHeight = 24.sp
                )
                Text(
                    tr(
                        "Katalog, portofolio, testimoni, dan FAQ diambil dari API Citra Productions.",
                        "The catalog, portfolio, testimonials, and FAQ come from the Citra Productions API."
                    ),
                    fontSize = 14.sp, lineHeight = 21.sp, color = cs.onSurfaceVariant
                )
                Text(
                    tr(
                        "Dibuat dengan Kotlin, Jetpack Compose, dan Material 3.",
                        "Built with Kotlin, Jetpack Compose, and Material 3."
                    ),
                    fontSize = 14.sp, lineHeight = 21.sp, color = cs.onSurfaceVariant
                )
                Text(
                    "© 2026 Citra Productions",
                    fontSize = 12.sp, lineHeight = 18.sp, color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
