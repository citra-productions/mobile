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
import androidx.compose.ui.unit.dp
import com.citraproductions.citrapoint.BuildConfig
import com.citraproductions.citrapoint.core.ui.CitraMark
import com.citraproductions.citrapoint.core.ui.CitraTopBar
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.tr

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().navigationBarsPadding().testTag("about_screen")) {
        CitraTopBar(title = tr("Tentang aplikasi", "About app"), onBack = onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CitraMark(56.dp)
                Spacer(Modifier.width(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("CitraPoint", style = MaterialTheme.typography.titleLarge)
                    Text(
                        tr(
                            "Aplikasi katalog souvenir Citra Productions",
                            "Citra Productions souvenir catalog app"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }
            Text(
                tr("Versi aplikasi", "App version") + " " + BuildConfig.VERSION_NAME,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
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
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                tr(
                    "Katalog, portofolio, testimoni, dan FAQ diambil dari API Citra Productions.",
                    "The catalog, portfolio, testimonials, and FAQ come from the Citra Productions API."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )
            Text(
                tr(
                    "Dibuat dengan Kotlin, Jetpack Compose, dan Material 3.",
                    "Built with Kotlin, Jetpack Compose, and Material 3."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )
            Text(
                "© 2026 Citra Productions",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
