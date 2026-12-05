package com.citraproductions.citrapoint.feature.testimony

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.ui.BackRow
import com.citraproductions.citrapoint.core.ui.LogoBar
import com.citraproductions.citrapoint.core.ui.PaginationBar
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.clampPage
import com.citraproductions.citrapoint.core.ui.pageCount
import com.citraproductions.citrapoint.core.ui.pageItems
import com.citraproductions.citrapoint.core.ui.tr

@Composable
fun TestimonyScreen(vm: AppViewModel, onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val state by vm.ui.collectAsStateWithLifecycle()
    val testimonies = state.testimonies
    var page by rememberSaveable { mutableIntStateOf(1) }
    val totalPages = pageCount(testimonies.size)
    val currentPage = clampPage(page, testimonies.size)
    LaunchedEffect(testimonies.size) { if (page > totalPages) page = totalPages }

    var name by rememberSaveable { mutableStateOf("") }
    var context by rememberSaveable { mutableStateOf("") }
    var content by rememberSaveable { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var failed by remember { mutableStateOf(false) }
    var upvotingId by remember { mutableStateOf<Int?>(null) }
    var upvotedId by remember { mutableStateOf<Int?>(null) }
    var upvoteFeedback by remember { mutableStateOf<String?>(null) }
    var upvoteFailed by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().navigationBarsPadding().testTag("testimony_screen")) {
        LogoBar()
        Column(Modifier.verticalScroll(rememberScrollState())) {
            BackRow(tr("Kembali", "Back")) { onBack() }
            Column(
                Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(tr("Testimoni", "Testimonials"), fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                Text(
                    tr(
                        "Ceritakan pengalaman Anda. Testimoni tampil setelah diperiksa admin.",
                        "Tell us about your experience. Testimonials appear after admin review."
                    ),
                    fontSize = 16.sp, lineHeight = 24.sp, color = cs.onSurfaceVariant
                )

                Text(tr("Testimoni terbaru", "Latest testimonials"), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                if (testimonies.isEmpty()) {
                    Text(
                        tr("Belum ada testimoni tayang.", "No published testimonials yet."),
                        fontSize = 14.sp, color = cs.onSurfaceVariant
                    )
                } else {
                    pageItems(testimonies, currentPage).forEach { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, cs.outlineVariant)
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(item.author, fontWeight = FontWeight.SemiBold)
                                if (item.context.isNotBlank()) {
                                    Text(item.context, fontSize = 12.sp, color = cs.onSurfaceVariant)
                                }
                                Text(item.content, fontSize = 14.sp, lineHeight = 21.sp)
                                if (item.productName != null) {
                                    Text(
                                        tr("Produk: ", "Product: ") + item.productName,
                                        fontSize = 12.sp, color = cs.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${item.upvoteCount}", fontSize = 13.sp)
                                    Spacer(Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = {
                                            upvotingId = item.id
                                            vm.upvote(item.id) { ok, message ->
                                                upvotingId = null
                                                upvotedId = item.id
                                                upvoteFailed = !ok
                                                upvoteFeedback = message
                                            }
                                        },
                                        enabled = upvotingId == null
                                    ) {
                                        Icon(Icons.Outlined.ThumbUp, null, Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(tr("Dukung", "Support"))
                                    }
                                }
                                if (upvotedId == item.id && upvoteFeedback != null) {
                                    Text(
                                        upvoteFeedback!!, fontSize = 12.sp,
                                        color = if (upvoteFailed) cs.error else cs.primary
                                    )
                                }
                            }
                        }
                    }
                    PaginationBar(currentPage, totalPages, onPage = { page = it })
                }

                Card(
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, cs.outlineVariant)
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
                            Text(feedback!!, fontSize = 13.sp, color = if (failed) cs.error else cs.primary)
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
                        ) {
                            Text(
                                if (submitting) tr("Mengirim...", "Sending...")
                                else tr("Kirim testimoni", "Send testimonial")
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
