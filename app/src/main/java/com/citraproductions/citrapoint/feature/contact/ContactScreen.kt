package com.citraproductions.citrapoint.feature.contact

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.ui.CitraTopBar
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.WhatsAppButton
import com.citraproductions.citrapoint.core.ui.openUrl
import com.citraproductions.citrapoint.core.ui.tr

@Composable
fun ContactScreen(vm: AppViewModel, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val state by vm.ui.collectAsStateWithLifecycle()
    val info = state.siteContents
    val waUrl = info?.whatsapp?.takeIf { it.isNotBlank() }?.let { "https://wa.me/$it" }
    val igUrl = info?.instagram?.takeIf { it.isNotBlank() }?.let { "https://instagram.com/$it" }
    val mapUrl = info?.address?.takeIf { it.isNotBlank() }?.let { "geo:0,0?q=${Uri.encode(it)}" }

    Column(Modifier.fillMaxSize().navigationBarsPadding().testTag("contact_screen")) {
        CitraTopBar(title = tr("Kontak", "Contact"), onBack = onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ContactActionCard(
                    icon = Icons.Outlined.LocationOn,
                    label = tr("Lokasi", "Location"),
                    enabled = mapUrl != null,
                    modifier = Modifier.weight(1f)
                ) { mapUrl?.let(ctx::openUrl) }
                ContactActionCard(
                    icon = Icons.Outlined.CameraAlt,
                    label = "Instagram",
                    enabled = igUrl != null,
                    modifier = Modifier.weight(1f)
                ) { igUrl?.let(ctx::openUrl) }
            }
            if (info == null) {
                Text(
                    tr("Info kontak belum dapat dimuat.", "Contact info is not available yet."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant
                )
            } else {
                if (info.address.isNotBlank()) {
                    Text(info.address, style = MaterialTheme.typography.bodyMedium)
                }
                if (info.hours.isNotBlank()) {
                    Text(
                        info.hours, style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant
                    )
                }
                if (info.about.isNotBlank()) {
                    Text(info.about, style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (waUrl != null) {
                WhatsAppButton({ ctx.openUrl(waUrl) })
            } else {
                Text(
                    tr("Nomor WhatsApp belum tersedia.", "WhatsApp number is not available yet."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ContactActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.titleSmall)
        }
    }
}
