package com.citraproductions.citrapoint.feature.others

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.storage.ThemeMode
import com.citraproductions.citrapoint.core.ui.LogoBar
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.selectedOption

@Composable
private fun SettingCard(
    icon: ImageVector, title: String, subtitle: String? = null,
    tag: String? = null,
    onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(cs.surfaceVariant)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(20.dp)); Spacer(Modifier.width(12.dp))
            Text(title, Modifier.weight(1f), fontSize = 16.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold)
            if (onClick != null) Icon(Icons.AutoMirrored.Filled.ArrowRight, null, Modifier.size(20.dp))
        }
        if (subtitle != null) Text(subtitle, fontSize = 16.sp, lineHeight = 24.sp, color = cs.onSurfaceVariant)
        content()
    }
}

@Composable
private fun OptionChip(
    selected: Boolean, icon: ImageVector, label: String, tag: String,
    modifier: Modifier, onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier.height(36.dp).clip(shape).background(if (selected) cs.selectedOption else cs.surface)
            .border(1.dp, if (selected) cs.primary else cs.outline, shape)
            .testTag(tag)
            .selectable(selected = selected, onClick = onClick).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, Modifier.size(16.dp), tint = if (selected) cs.onSurface else cs.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 14.sp, lineHeight = 16.sp, maxLines = 1,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) cs.onSurface else cs.onSurfaceVariant)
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
        LogoBar()
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingCard(
                Icons.Outlined.PhotoLibrary, "Portofolio",
                "Lihat hasil kerja untuk acara dan momen sebelumnya.",
                tag = "more_portfolio", onClick = onOpenPortfolio
            )
            SettingCard(
                Icons.Outlined.ThumbUp, "Testimoni",
                "Baca cerita pelanggan atau kirim testimoni Anda.",
                tag = "more_testimony", onClick = onOpenTestimony
            )
            SettingCard(
                Icons.Outlined.Email, "Pertanyaan umum",
                "Lihat jawaban cepat untuk pertanyaan yang sering ditanyakan.",
                tag = "more_faq", onClick = onOpenFaq
            )
            SettingCard(
                Icons.Outlined.Email, "Hubungi admin",
                "Butuh bantuan lebih lanjut? Hubungi tim admin kami.",
                tag = "more_contact", onClick = onOpenContact
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            SettingCard(Icons.Outlined.LightMode, "Mode tampilan") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OptionChip(
                        state.themeMode == ThemeMode.SYSTEM, Icons.Outlined.SettingsBrightness,
                        "Sistem", "more_theme_system", Modifier.weight(1f)
                    ) { vm.setThemeMode(ThemeMode.SYSTEM) }
                    OptionChip(
                        state.themeMode == ThemeMode.LIGHT, Icons.Outlined.LightMode,
                        "Terang", "more_theme_light", Modifier.weight(1f)
                    ) { vm.setThemeMode(ThemeMode.LIGHT) }
                    OptionChip(
                        state.themeMode == ThemeMode.DARK, Icons.Outlined.DarkMode,
                        "Gelap", "more_theme_dark", Modifier.weight(1f)
                    ) { vm.setThemeMode(ThemeMode.DARK) }
                }
            }
            SettingCard(Icons.Outlined.Language, "Bahasa aplikasi") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OptionChip(!state.english, Icons.Outlined.Language, "Indonesia", "more_language_id", Modifier.weight(1f)) { vm.changeLanguage(false) }
                    OptionChip(state.english, Icons.Outlined.Language, "English", "more_language_en", Modifier.weight(1f)) { vm.changeLanguage(true) }
                }
                // Catatan hanya relevan saat antarmuka Inggris: konten dari API tetap Indonesia.
                if (state.english) {
                    Text(
                        "App menus and buttons are available in English. Product details, FAQs, and other catalog content may still appear in Indonesian.",
                        fontSize = 12.sp, lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("more_language_note")
                    )
                }
            }
            SettingCard(
                Icons.Outlined.Info, "Tentang aplikasi",
                "Versi dan informasi aplikasi.",
                tag = "more_about", onClick = onOpenAbout
            )
        }
    }
}
