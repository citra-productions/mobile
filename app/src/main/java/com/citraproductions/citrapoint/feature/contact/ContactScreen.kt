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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.ui.BackRow
import com.citraproductions.citrapoint.core.ui.LogoBar
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.WhatsAppButton
import com.citraproductions.citrapoint.core.ui.openUrl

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
        LogoBar()
        Column(Modifier.verticalScroll(rememberScrollState())) {
            BackRow("Kembali") { onBack() }
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedCard({ mapUrl?.let(ctx::openUrl) }, Modifier.weight(1f), enabled = mapUrl != null, shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, cs.outlineVariant)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.LocationOn, null, Modifier.size(24.dp))
                            Text("Lokasi", fontSize = 16.sp, lineHeight = 24.sp)
                        }
                    }
                    OutlinedCard({ igUrl?.let(ctx::openUrl) }, Modifier.weight(1f), enabled = igUrl != null, shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, cs.outlineVariant)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.CameraAlt, null, Modifier.size(24.dp))
                            Text("Instagram", fontSize = 16.sp, lineHeight = 24.sp)
                        }
                    }
                }
                if (info == null) {
                    Text("Info kontak belum dapat dimuat.", fontSize = 14.sp, color = cs.onSurfaceVariant)
                } else {
                    if (info.address.isNotBlank()) Text(info.address, fontSize = 14.sp, lineHeight = 21.sp)
                    if (info.hours.isNotBlank()) Text(info.hours, fontSize = 14.sp, lineHeight = 21.sp, color = cs.onSurfaceVariant)
                    if (info.about.isNotBlank()) Text(info.about, fontSize = 14.sp, lineHeight = 21.sp)
                }
                if (waUrl != null) {
                    WhatsAppButton({ ctx.openUrl(waUrl) })
                } else {
                    Text("Nomor WhatsApp belum tersedia.", fontSize = 14.sp, color = cs.onSurfaceVariant)
                }
            }
        }
    }
}
