package com.citraproductions.citrapoint.feature.others

import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.ui.LogoBar
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.selectedOption
import com.citraproductions.citrapoint.navigation.ContactActivity
import com.citraproductions.citrapoint.navigation.FaqActivity
import com.citraproductions.citrapoint.navigation.PortfolioActivity
import com.citraproductions.citrapoint.navigation.TestimonyActivity

@Composable
private fun SectionLabel(t: String) =
    Text(t, fontSize = 12.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
private fun SettingCard(
    icon: ImageVector, title: String, subtitle: String? = null,
    onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(cs.surfaceVariant)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(20.dp)); Spacer(Modifier.width(12.dp))
            Text(title, Modifier.weight(1f), fontSize = 16.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold)
            Icon(Icons.Filled.ArrowRight, null, Modifier.size(20.dp))
        }
        if (subtitle != null) Text(subtitle, fontSize = 16.sp, lineHeight = 24.sp, color = cs.onSurfaceVariant)
        content()
    }
}

@Composable
private fun OptionChip(selected: Boolean, icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier.height(36.dp).clip(shape).background(if (selected) cs.selectedOption else cs.surface)
            .border(1.dp, if (selected) cs.primary else cs.outline, shape)
            .clickable(onClick = onClick).padding(horizontal = 12.dp),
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
fun OthersScreen(vm: AppViewModel) {
    val ctx = LocalContext.current
    val state by vm.ui.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        LogoBar()
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("KONTEN")
                SettingCard(Icons.Outlined.PhotoLibrary, "Portofolio",
                    "Lihat hasil kerja untuk acara dan momen sebelumnya.",
                    onClick = { ctx.startActivity(Intent(ctx, PortfolioActivity::class.java)) })
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingCard(Icons.Outlined.ThumbUp, "Testimoni",
                    "Baca cerita pelanggan atau kirim testimoni Anda.",
                    onClick = { ctx.startActivity(Intent(ctx, TestimonyActivity::class.java)) })
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("FAQ")
                SettingCard(Icons.Outlined.Email, "Pertanyaan umum",
                    "Lihat jawaban cepat untuk pertanyaan yang sering ditanyakan.",
                    onClick = { ctx.startActivity(Intent(ctx, FaqActivity::class.java)) })
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("KONTAK")
                SettingCard(Icons.Outlined.Email, "Hubungi admin",
                    "Butuh bantuan lebih lanjut? Hubungi tim admin kami.",
                    onClick = { ctx.startActivity(Intent(ctx, ContactActivity::class.java)) })
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("TEMA APLIKASI")
                SettingCard(Icons.Outlined.LightMode, "Mode tampilan") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionChip(!state.dark, Icons.Outlined.LightMode, "Terang", Modifier.weight(1f)) { vm.setDark(false) }
                        OptionChip(state.dark, Icons.Outlined.DarkMode, "Gelap", Modifier.weight(1f)) { vm.setDark(true) }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("BAHASA")
                SettingCard(Icons.Outlined.Language, "Bahasa aplikasi") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionChip(!state.english, Icons.Outlined.Language, "Indonesia", Modifier.weight(1f)) { vm.changeLanguage(false) }
                        OptionChip(state.english, Icons.Outlined.Language, "English", Modifier.weight(1f)) { vm.changeLanguage(true) }
                    }
                }
            }
        }
    }
}
