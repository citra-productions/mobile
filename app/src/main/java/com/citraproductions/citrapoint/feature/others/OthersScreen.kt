package com.citraproductions.citrapoint.feature.others

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.storage.ThemeMode
import com.citraproductions.citrapoint.core.ui.CitraTabHeader
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.tr

@Composable
internal fun SettingCard(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    tag: String? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth()
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = MaterialTheme.shapes.medium,
        color = cs.surfaceContainerLow,
        border = BorderStroke(1.dp, cs.outlineVariant)
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, Modifier.size(20.dp), tint = cs.primary)
                Spacer(Modifier.width(12.dp))
                Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                if (onClick != null) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowRight, null,
                        Modifier.size(20.dp), tint = cs.onSurfaceVariant
                    )
                }
            }
            if (subtitle != null) {
                Text(
                    subtitle, style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant
                )
            }
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ThemeSelector(current: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    val items = listOf(
        Triple(ThemeMode.SYSTEM, Icons.Outlined.SettingsBrightness, tr("Sistem", "System")),
        Triple(ThemeMode.LIGHT, Icons.Outlined.LightMode, tr("Terang", "Light")),
        Triple(ThemeMode.DARK, Icons.Outlined.DarkMode, tr("Gelap", "Dark"))
    )
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        items.forEachIndexed { index, (mode, icon, label) ->
            SegmentedButton(
                selected = current == mode,
                onClick = { onSelect(mode) },
                shape = SegmentedButtonDefaults.itemShape(index, items.size),
                icon = { Icon(icon, null, Modifier.size(16.dp)) },
                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                modifier = Modifier.weight(1f).testTag(
                    when (mode) {
                        ThemeMode.SYSTEM -> "more_theme_system"
                        ThemeMode.LIGHT -> "more_theme_light"
                        ThemeMode.DARK -> "more_theme_dark"
                    }
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LanguageSelector(english: Boolean, onSelect: (Boolean) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        SegmentedButton(
            selected = !english,
            onClick = { onSelect(false) },
            shape = SegmentedButtonDefaults.itemShape(0, 2),
            label = { Text(tr("Indonesia", "Indonesian"), style = MaterialTheme.typography.labelMedium) },
            modifier = Modifier.weight(1f).testTag("more_language_id")
        )
        SegmentedButton(
            selected = english,
            onClick = { onSelect(true) },
            shape = SegmentedButtonDefaults.itemShape(1, 2),
            label = { Text("English", style = MaterialTheme.typography.labelMedium) },
            modifier = Modifier.weight(1f).testTag("more_language_en")
        )
    }
}

@Composable
fun OthersScreen(
    vm: AppViewModel,
    onOpenPortfolio: () -> Unit,
    onOpenTestimony: () -> Unit,
    onOpenFaq: () -> Unit,
    onOpenContact: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val state by vm.ui.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().testTag("more_screen")) {
        CitraTabHeader(tr("Lainnya", "More"))
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingCard(
                Icons.Outlined.PhotoLibrary, tr("Portofolio", "Portfolio"),
                tr(
                    "Lihat hasil kerja untuk acara dan momen sebelumnya.",
                    "See work from previous events and moments."
                ),
                tag = "more_portfolio", onClick = onOpenPortfolio
            )
            SettingCard(
                Icons.Outlined.ThumbUp, tr("Testimoni", "Testimonials"),
                tr(
                    "Baca cerita pelanggan atau kirim testimoni Anda.",
                    "Read customer stories or send your own testimonial."
                ),
                tag = "more_testimony", onClick = onOpenTestimony
            )
            SettingCard(
                Icons.Outlined.Email, tr("Pertanyaan umum", "Frequently asked questions"),
                tr(
                    "Lihat jawaban cepat untuk pertanyaan yang sering ditanyakan.",
                    "See quick answers to common questions."
                ),
                tag = "more_faq", onClick = onOpenFaq
            )
            SettingCard(
                Icons.Outlined.Email, tr("Hubungi admin", "Contact admin"),
                tr(
                    "Butuh bantuan lebih lanjut? Hubungi tim admin kami.",
                    "Need more help? Contact our admin team."
                ),
                tag = "more_contact", onClick = onOpenContact
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            SettingCard(Icons.Outlined.LightMode, tr("Mode tampilan", "Display mode")) {
                ThemeSelector(state.themeMode, vm::setThemeMode)
            }
            SettingCard(Icons.Outlined.Language, tr("Bahasa aplikasi", "App language")) {
                LanguageSelector(state.english, vm::changeLanguage)
                if (state.english) {
                    Text(
                        tr(
                            "Menu dan tombol tersedia dalam Bahasa Inggris. Detail produk, FAQ, dan konten katalog lain bisa tetap dalam Bahasa Indonesia.",
                            "App menus and buttons are available in English. Product details, FAQs, and other catalog content may still appear in Indonesian."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("more_language_note")
                    )
                }
            }
            SettingCard(
                Icons.Outlined.Info, tr("Tentang aplikasi", "About app"),
                tr("Versi dan informasi aplikasi.", "App version and information."),
                tag = "more_about", onClick = onOpenAbout
            )
        }
    }
}
