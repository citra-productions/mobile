package com.citra.point

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private fun monthName(month: Int): String = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
).getOrElse(month - 1) { "-" }

@Composable
private fun PhotoPager(photos: List<Photo>, title: String) {
    if (photos.isEmpty()) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) { Text(tr("Belum ada foto", "No photos yet"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        return
    }
    val pager = rememberPagerState(pageCount = { photos.size })
    Box(Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(8.dp))) {
        HorizontalPager(state = pager) { page ->
            val photo = photos[page]
            AsyncImage(
                model = photo.url, contentDescription = photo.alt,
                modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
            )
        }
        if (photos.size > 1) {
            Text(
                "${pager.currentPage + 1}/${photos.size}",
                Modifier.align(Alignment.BottomStart).padding(8.dp)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun PortfolioScreen() {
    val ctx = LocalContext.current
    val catalogs = Catalog.portfolios
    Column(Modifier.fillMaxSize()) {
        LogoBar()
        Column(Modifier.verticalScroll(rememberScrollState())) {
            BackRow(tr("Kembali ke Others Activity", "Back to Others")) { ctx.finishActivity() }
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(tr("Portofolio", "Portfolio"), fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                Text(
                    tr("Hasil kerja untuk acara dan momen yang pernah dikerjakan.", "Work from events and moments we have handled."),
                    fontSize = 16.sp, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (catalogs.isEmpty()) {
                    EmptyState(
                        Icons.Outlined.ThumbUp, tr("Belum ada portofolio", "No portfolio yet"),
                        tr("Portofolio akan tampil di sini setelah admin menambahkannya.", "Portfolio will appear here after an admin adds it."),
                        tr("Coba lagi", "Try again"), { }
                    )
                } else {
                    catalogs.forEach { item ->
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                PhotoPager(item.photos, item.title)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.title, Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                                    if (item.isFeatured) {
                                        Text(
                                            tr("Pilihan", "Featured"), fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.background(
                                                MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(4.dp)
                                            ).padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    "${monthName(item.month)} ${item.year}",
                                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (item.description.isNotBlank()) {
                                    Text(item.description, fontSize = 14.sp, lineHeight = 21.sp)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun TestimonyScreen(vm: AppViewModel) {
    val ctx = LocalContext.current
    var name by remember { mutableStateOf("") }
    var context by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var failed by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        LogoBar()
        Column(Modifier.verticalScroll(rememberScrollState())) {
            BackRow(tr("Kembali ke Others Activity", "Back to Others")) { ctx.finishActivity() }
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(tr("Testimoni", "Testimonials"), fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                Text(
                    tr("Ceritakan pengalaman Anda. Testimoni tampil setelah diperiksa admin.",
                        "Tell us about your experience. Testimonials appear after admin review."),
                    fontSize = 16.sp, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Card(
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tr("Kirim testimoni", "Send a testimonial"), fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = name, onValueChange = { name = it },
                            label = { Text(tr("Nama", "Name")) },
                            singleLine = true, modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = context, onValueChange = { context = it },
                            label = { Text(tr("Instansi atau acara (opsional)", "Institution or event (optional)")) },
                            singleLine = true, modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = content, onValueChange = { content = it },
                            label = { Text(tr("Isi testimoni", "Testimonial")) },
                            minLines = 3, modifier = Modifier.fillMaxWidth()
                        )
                        if (feedback != null) {
                            Text(
                                feedback!!, fontSize = 13.sp,
                                color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(
                            onClick = {
                                submitting = true
                                vm.submitTestimony(name, context, content, null) { ok, message ->
                                    submitting = false
                                    failed = !ok
                                    feedback = message
                                    if (ok) { name = ""; context = ""; content = "" }
                                }
                            },
                            enabled = !submitting && name.isNotBlank() && content.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (submitting) tr("Mengirim...", "Sending...") else tr("Kirim testimoni", "Send testimonial")) }
                    }
                }

                Text(tr("Testimoni terbaru", "Latest testimonials"), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                if (vm.testimonies.isEmpty()) {
                    Text(
                        tr("Belum ada testimoni tayang.", "No published testimonials yet."),
                        fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    vm.testimonies.forEach { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(item.author, fontWeight = FontWeight.SemiBold)
                                if (item.context.isNotBlank()) {
                                    Text(item.context, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(item.content, fontSize = 14.sp, lineHeight = 21.sp)
                                if (item.productName != null) {
                                    Text(
                                        tr("Produk: ", "Product: ") + item.productName,
                                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${item.upvoteCount}", fontSize = 13.sp)
                                    Spacer(Modifier.width(8.dp))
                                    OutlinedButton(onClick = { vm.upvote(item.id) { _, _ -> } }) {
                                        Icon(Icons.Outlined.ThumbUp, null, Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(tr("Dukung", "Support"))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
