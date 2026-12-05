package com.citraproductions.citrapoint.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.ui.EmptyState
import com.citraproductions.citrapoint.core.ui.LogoBar
import com.citraproductions.citrapoint.core.ui.PaginationBar
import com.citraproductions.citrapoint.core.ui.ProductGrid
import com.citraproductions.citrapoint.core.ui.SkeletonProducts
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.clampPage
import com.citraproductions.citrapoint.core.ui.pageCount
import com.citraproductions.citrapoint.core.ui.pageItems
import com.citraproductions.citrapoint.core.ui.tr
import kotlinx.coroutines.launch

@Composable
private fun CatalogChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(8.dp)
    Box(
        Modifier.clip(shape).background(if (selected) cs.primary else Color.Transparent)
            .border(1.dp, cs.outline, shape).clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(label, fontSize = 16.sp, lineHeight = 24.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = if (selected) cs.onPrimary else cs.onSurface)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogScreen(vm: AppViewModel, onOpenProduct: (String) -> Unit, onOpenInput: () -> Unit) {
    val state by vm.ui.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    var page by rememberSaveable { mutableIntStateOf(1) }
    var lastQuery by rememberSaveable { mutableStateOf(vm.query) }
    var lastChip by rememberSaveable { mutableStateOf(vm.chip.orEmpty()) }
    val list = state.filtered(vm.query, vm.chip)
    val totalPages = pageCount(list.size)
    val currentPage = clampPage(page, list.size)

    // Reset halaman hanya saat filter benar-benar berubah, bukan saat layar dipulihkan.
    LaunchedEffect(vm.query, vm.chip) {
        if (vm.query != lastQuery || vm.chip.orEmpty() != lastChip) {
            page = 1
            lastQuery = vm.query
            lastChip = vm.chip.orEmpty()
        }
    }
    LaunchedEffect(list.size) { if (page > totalPages) page = totalPages }

    Column(Modifier.fillMaxSize()) {
        LogoBar()
        Column(
            Modifier.verticalScroll(scroll)
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val barShape = RoundedCornerShape(12.dp)
                Row(
                    Modifier.fillMaxWidth().height(48.dp).clip(barShape).border(1.dp, cs.outline, barShape)
                        .clickable { onOpenInput() }.padding(start = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Search, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        vm.query.ifBlank { "Cari produk atau kategori..." },
                        Modifier.weight(1f), fontSize = 16.sp, lineHeight = 24.sp,
                        color = if (vm.query.isBlank()) cs.onSurfaceVariant else cs.onSurface,
                        maxLines = 1
                    )
                    if (vm.query.isNotBlank()) {
                        IconButton(onClick = { vm.query = "" }, Modifier.size(40.dp)) {
                            Icon(Icons.Default.Close, "Hapus kata kunci", Modifier.size(20.dp))
                        }
                    }
                }
                if (!state.isOffline) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CatalogChip("Semua", vm.chip == null) { vm.chip = null }
                        state.categories.forEach { c ->
                            CatalogChip(c.name, vm.chip == c.id) { vm.chip = c.id }
                        }
                    }
                }
            }

            when {
                state.isOffline -> EmptyState(
                    Icons.Default.WifiOff, "Butuh koneksi untuk mencari",
                    "Periksa koneksi internet kamu, lalu coba lagi.", "Coba lagi", { vm.load() },
                    Modifier.padding(top = 150.dp)
                )
                state.isLoading && state.products.isEmpty() -> SkeletonProducts()
                list.isEmpty() -> EmptyState(
                    Icons.Default.SearchOff, "Produk tidak ditemukan",
                    "Coba kata kunci lain atau ubah kategori.", "Hapus filter",
                    { vm.query = ""; vm.chip = null }, Modifier.padding(top = 150.dp)
                )
                else -> {
                    if (vm.query.isNotBlank()) {
                        Text(
                            tr("Menampilkan ${list.size} produk", "Showing ${list.size} products"),
                            fontSize = 12.sp, lineHeight = 14.sp, color = cs.onSurfaceVariant
                        )
                    }
                    ProductGrid(
                        pageItems(list, currentPage), state.favorites, vm::toggleFav
                    ) { onOpenProduct(it.id) }
                    PaginationBar(currentPage, totalPages, onPage = {
                        page = it
                        scope.launch { scroll.animateScrollTo(0) }
                    })
                }
            }
        }
    }
}

@Composable
fun SearchInputScreen(vm: AppViewModel, initial: String, onSubmit: (String) -> Unit, onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val state by vm.ui.collectAsStateWithLifecycle()
    var text by rememberSaveable { mutableStateOf(initial) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onBack, Modifier.size(32.dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") }
            Spacer(Modifier.width(4.dp))
            OutlinedTextField(
                text, { text = it }, Modifier.weight(1f).focusRequester(focus), singleLine = true,
                shape = RoundedCornerShape(12.dp),
                placeholder = { Text("Cari produk atau kategori...", color = cs.onSurfaceVariant) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = cs.primary, unfocusedBorderColor = cs.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmit(text.trim()) })
            )
        }
        Spacer(Modifier.height(16.dp))
        Text("Pencarian terakhir", fontSize = 12.sp, lineHeight = 20.sp, color = cs.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        if (state.history.isNotEmpty()) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(cs.outline).padding(5.dp)) {
                state.history.forEach { h ->
                    Row(
                        Modifier.fillMaxWidth().height(42.dp).clickable { onSubmit(h) }.padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.History, null, Modifier.size(20.dp), tint = cs.onSurfaceVariant)
                        Spacer(Modifier.width(12.dp))
                        Text(h, fontSize = 16.sp, lineHeight = 24.sp, color = cs.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
