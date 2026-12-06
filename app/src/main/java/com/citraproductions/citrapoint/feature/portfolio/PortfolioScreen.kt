package com.citraproductions.citrapoint.feature.portfolio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.model.Photo
import com.citraproductions.citrapoint.core.ui.CitraTopBar
import com.citraproductions.citrapoint.core.ui.EmptyState
import com.citraproductions.citrapoint.core.ui.PaginationBar
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.clampPage
import com.citraproductions.citrapoint.core.ui.pageCount
import com.citraproductions.citrapoint.core.ui.pageItems
import com.citraproductions.citrapoint.core.ui.tr

private fun monthName(month: Int): String = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
).getOrElse(month - 1) { "-" }

@Composable
private fun PhotoPager(photos: List<Photo>) {
    if (photos.isEmpty()) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Text(
                tr("Belum ada foto", "No photos yet"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }
    val pager = rememberPagerState(pageCount = { photos.size })
    Box(Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(12.dp))) {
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
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
fun PortfolioScreen(vm: AppViewModel, onBack: () -> Unit) {
    val state by vm.ui.collectAsStateWithLifecycle()
    val items = state.portfolios
    var page by rememberSaveable { mutableIntStateOf(1) }
    val totalPages = pageCount(items.size)
    val currentPage = clampPage(page, items.size)
    LaunchedEffect(items.size) { if (page > totalPages) page = totalPages }

    Column(Modifier.fillMaxSize().navigationBarsPadding().testTag("portfolio_screen")) {
        CitraTopBar(title = tr("Portofolio", "Portfolio"), onBack = onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                tr(
                    "Hasil kerja untuk acara dan momen yang pernah dikerjakan.",
                    "Work from events and moments we have handled."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (items.isEmpty()) {
                EmptyState(
                    Icons.Outlined.ThumbUp, tr("Belum ada portofolio", "No portfolio yet"),
                    tr(
                        "Portofolio akan tampil di sini setelah admin menambahkannya.",
                        "Portfolio will appear here after an admin adds it."
                    ),
                    tr("Coba lagi", "Try again"), { vm.load() }
                )
            } else {
                pageItems(items, currentPage).forEach { item ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PhotoPager(item.photos)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    item.title, Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (item.isFeatured) {
                                    Text(
                                        tr("Pilihan", "Featured"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.background(
                                            MaterialTheme.colorScheme.primaryContainer,
                                            RoundedCornerShape(999.dp)
                                        ).padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                "${monthName(item.month)} ${item.year}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (item.description.isNotBlank()) {
                                Text(
                                    item.description,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
            PaginationBar(currentPage, totalPages, onPage = { page = it })
            Spacer(Modifier.height(8.dp))
        }
    }
}
