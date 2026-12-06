package com.citraproductions.citrapoint.feature.faq

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.ui.CitraTopBar
import com.citraproductions.citrapoint.core.ui.PaginationBar
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.clampPage
import com.citraproductions.citrapoint.core.ui.pageCount
import com.citraproductions.citrapoint.core.ui.pageItems
import com.citraproductions.citrapoint.core.ui.tr

private val DefaultFaqs = listOf(
    "Bagaimana cara memesan produk?" to "Pilih produk di katalog, lalu buka halaman detail. Gunakan tombol WhatsApp untuk menanyakan ketersediaan dan mendiskusikan pesanan dengan tim Citra.",
    "Di mana saya bisa melihat harga produk?" to "Rentang harga tampil di kartu produk dan halaman detail.",
    "Bisakah produk memakai desain saya?" to "Bisa. Kirim desain Anda melalui WhatsApp.",
    "Bagaimana cara menanyakan pengiriman?" to "Hubungi admin melalui WhatsApp untuk info ongkos dan estimasi kirim.",
    "Bagaimana cara mengecek status pesanan?" to "Hubungi admin melalui WhatsApp dengan menyebutkan nama pemesan."
)

@Composable
fun FaqScreen(vm: AppViewModel, onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val state by vm.ui.collectAsStateWithLifecycle()
    val faqs = if (state.faqs.isNotEmpty()) state.faqs.map { it.question to it.answer } else DefaultFaqs
    var page by rememberSaveable { mutableIntStateOf(1) }
    val totalPages = pageCount(faqs.size)
    val currentPage = clampPage(page, faqs.size)
    var question by rememberSaveable { mutableStateOf("") }
    var faqSending by remember { mutableStateOf(false) }
    var faqFeedback by remember { mutableStateOf<String?>(null) }
    var faqFailed by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().navigationBarsPadding().testTag("faq_screen")) {
        CitraTopBar(title = "FAQ", onBack = onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                tr(
                    "Temukan jawaban untuk pertanyaan umum seputar produk dan pemesanan.",
                    "Find answers to common questions about products and ordering."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant
            )
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = cs.surfaceContainerLow,
                border = BorderStroke(1.dp, cs.outlineVariant)
            ) {
                Column {
                    val visibleFaqs = pageItems(faqs, currentPage)
                    visibleFaqs.forEachIndexed { index, (q, a) ->
                        var open by rememberSaveable(q) { mutableStateOf(false) }
                        Column(
                            Modifier.fillMaxWidth().clickable { open = !open }
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    q, Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Icon(
                                    if (open) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    null, Modifier.size(20.dp), tint = cs.primary
                                )
                            }
                            if (open) {
                                Text(
                                    a, Modifier.padding(top = 8.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                        if (index != visibleFaqs.lastIndex) {
                            HorizontalDivider(color = cs.outlineVariant)
                        }
                    }
                }
            }
            PaginationBar(currentPage, totalPages, onPage = { page = it })
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = cs.surfaceContainerLow,
                border = BorderStroke(1.dp, cs.outlineVariant)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        tr("Belum menemukan jawaban?", "Still haven't found an answer?"),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        tr(
                            "Kirim pertanyaan Anda. Admin akan menjawab dan menerbitkannya setelah diperiksa.",
                            "Send your question. An admin will answer and publish it after review."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = question, onValueChange = { question = it },
                        label = { Text(tr("Pertanyaan", "Question"), style = MaterialTheme.typography.bodySmall) },
                        textStyle = MaterialTheme.typography.bodyMedium,
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (faqFeedback != null) {
                        Text(
                            faqFeedback!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (faqFailed) cs.error else cs.primary
                        )
                    }
                    Button(
                        onClick = {
                            faqSending = true
                            vm.submitFaq(question) { ok, message ->
                                faqSending = false
                                faqFailed = !ok
                                faqFeedback = message
                                if (ok) question = ""
                            }
                        },
                        enabled = !faqSending && question.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(
                            if (faqSending) tr("Mengirim...", "Sending...") else tr("Kirim pertanyaan", "Send question"),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
