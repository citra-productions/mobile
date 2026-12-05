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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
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
    // FAQ dari API; kalau belum ada data (offline & cache kosong) pakai daftar bawaan
    val faqs = if (state.faqs.isNotEmpty()) state.faqs.map { it.question to it.answer } else DefaultFaqs
    var page by rememberSaveable { mutableIntStateOf(1) }
    val totalPages = pageCount(faqs.size)
    val currentPage = clampPage(page, faqs.size)
    var question by rememberSaveable { mutableStateOf("") }
    var faqSending by remember { mutableStateOf(false) }
    var faqFeedback by remember { mutableStateOf<String?>(null) }
    var faqFailed by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().navigationBarsPadding().testTag("faq_screen")) {
        LogoBar()
        Column(Modifier.verticalScroll(rememberScrollState())) {
            BackRow("Kembali") { onBack() }
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("FAQ", fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Temukan jawaban untuk pertanyaan umum seputar produk dan pemesanan.",
                    fontSize = 16.sp, lineHeight = 24.sp, color = cs.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                pageItems(faqs, currentPage).forEach { (q, a) ->
                    var open by rememberSaveable(q) { mutableStateOf(false) }
                    Column(Modifier.fillMaxWidth().clickable { open = !open }.padding(vertical = 16.dp, horizontal = 4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(q, Modifier.weight(1f), fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
                            Icon(if (open) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, null,
                                Modifier.size(20.dp), tint = cs.primary)
                        }
                        if (open) Text(a, Modifier.padding(top = 8.dp), fontSize = 16.sp, lineHeight = 24.sp, color = cs.onSurfaceVariant)
                    }
                    HorizontalDivider(color = cs.outlineVariant)
                }
                PaginationBar(currentPage, totalPages, onPage = { page = it })
                Spacer(Modifier.height(16.dp))
                OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, cs.outline)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Belum menemukan jawaban?", fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Kirim pertanyaan Anda. Admin akan menjawab dan menerbitkannya setelah diperiksa.",
                            fontSize = 14.sp, lineHeight = 21.sp, color = cs.onSurfaceVariant)
                        OutlinedTextField(
                            value = question, onValueChange = { question = it },
                            label = { Text("Pertanyaan") }, minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (faqFeedback != null) {
                            Text(
                                faqFeedback!!, fontSize = 13.sp,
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
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (faqSending) "Mengirim..." else "Kirim pertanyaan") }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
