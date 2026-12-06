package com.citraproductions.citrapoint.core.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.citraproductions.citrapoint.R
import com.citraproductions.citrapoint.core.model.Product

fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (_: ActivityNotFoundException) {
        // Perangkat tanpa aplikasi tujuan: biarkan layar tetap terbuka.
    }
}

// ---------------------------------------------------------------- Logo
/** Logo segitiga Citra (res/drawable/ic_citra_mark.xml). */
@Composable
fun CitraMark(dimension: Dp) {
    Image(painterResource(R.drawable.ic_citra_mark), null, Modifier.size(dimension))
}

/** Tulisan "Citra Productions" versi teks, mengikuti warna tema. */
@Composable
fun CitraWordmark(
    citraSize: TextUnit = 24.sp,
    subSize: TextUnit = 7.sp,
    citraColor: Color = CitraRed,
    subColor: Color = MaterialTheme.colorScheme.primary
) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text("Citra", color = citraColor, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
            fontSize = citraSize, letterSpacing = 1.sp)
        Spacer(Modifier.width(4.dp))
        Text("Productions", color = subColor, fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold, fontSize = subSize, modifier = Modifier.padding(bottom = 3.dp))
    }
}

/** Brand header khusus Beranda. Layar lain memakai CitraTopBar/CitraTabHeader. */
@Composable
fun LogoBar() {
    Column(Modifier.background(MaterialTheme.colorScheme.surface).statusBarsPadding()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CitraMark(28.dp)
            Spacer(Modifier.width(8.dp))
            CitraWordmark()
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

// ---------------------------------------------------------------- Top bar & header
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitraTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        modifier = modifier,
        navigationIcon = {
            IconButton(onClick = onBack, modifier = Modifier.testTag("back_row")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Kembali", "Back"))
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
fun CitraTabHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Column(
        modifier.fillMaxWidth().statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (subtitle != null) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ---------------------------------------------------------------- Search
@Composable
fun CitraSearchField(
    query: String,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String? = null,
    onClear: (() -> Unit)? = null,
    clearTag: String? = null
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        shape = MaterialTheme.shapes.medium,
        color = cs.surfaceContainerLow,
        border = BorderStroke(1.dp, cs.outlineVariant)
    ) {
        Row(
            Modifier.padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, null, Modifier.size(20.dp), tint = cs.onSurfaceVariant)
            Spacer(Modifier.width(10.dp))
            Text(
                query.ifBlank { placeholder },
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = if (query.isBlank()) cs.onSurfaceVariant else cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (query.isNotBlank() && onClear != null) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.size(48.dp).then(if (clearTag != null) Modifier.testTag(clearTag) else Modifier)
                ) {
                    Icon(Icons.Default.Close, tr("Hapus kata kunci", "Clear search"), Modifier.size(18.dp))
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Navbar bawah
private data class NavItem(val route: String, val label: String, val icon: ImageVector)

@Composable
fun CitraNavBar(selected: String, onSelect: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val items = listOf(
        NavItem("home", "Beranda", Icons.Outlined.Home),
        NavItem("catalog", "Katalog", Icons.Outlined.Search),
        NavItem("favorites", "Favorit", Icons.Outlined.StarBorder),
        NavItem("more", "Lainnya", Icons.Filled.MoreHoriz)
    )
    Column(Modifier.background(cs.surface)) {
        HorizontalDivider(color = cs.navBorder)
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(top = 6.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEach { item ->
                val active = item.route == selected
                val background by animateColorAsState(
                    if (active) cs.primaryContainer else Color.Transparent,
                    animationSpec = tween(200), label = "nav_bg_${item.route}"
                )
                val tint by animateColorAsState(
                    if (active) cs.onPrimaryContainer else cs.navInactive,
                    animationSpec = tween(200), label = "nav_tint_${item.route}"
                )
                Column(
                    Modifier.weight(1f).heightIn(min = 52.dp)
                        .testTag("nav_${item.route}")
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(item.route) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        Modifier.size(56.dp, 30.dp).clip(RoundedCornerShape(16.dp)).background(background),
                        contentAlignment = Alignment.Center
                    ) { Icon(item.icon, item.label, Modifier.size(22.dp), tint = tint) }
                    Text(
                        item.label, style = MaterialTheme.typography.labelMedium,
                        color = tint, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Umum
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier = modifier, style = MaterialTheme.typography.titleLarge)

/** Foto produk dari URL API (Coil). Kalau URL kosong, tampil placeholder netral. */
@Composable
fun ProductImage(url: String?, modifier: Modifier = Modifier) {
    if (url.isNullOrBlank()) {
        Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh), contentAlignment = Alignment.Center) {
            Icon(
                Icons.Default.EmojiEvents, null, Modifier.fillMaxSize(0.42f),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    } else {
        AsyncImage(model = url, contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop)
    }
}

@Composable
fun ProductCard(
    p: Product, fav: Boolean, onFav: () -> Unit, onClick: () -> Unit,
    modifier: Modifier = Modifier, favTestTag: String? = null
) {
    val cs = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerLow),
        border = BorderStroke(1.dp, cs.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
            ProductImage(p.photos.firstOrNull()?.url, Modifier.fillMaxSize())
            IconButton(
                onClick = onFav,
                modifier = Modifier.align(Alignment.TopEnd).size(48.dp)
                    .then(if (favTestTag != null) Modifier.testTag(favTestTag) else Modifier)
            ) {
                Box(
                    Modifier.size(36.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.38f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (fav) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        tr("Favorit", "Favorite"), Modifier.size(20.dp), tint = Color.White
                    )
                }
            }
        }
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                p.categoryName, style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                p.name, style = MaterialTheme.typography.titleMedium,
                maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis
            )
            Text(
                p.price, style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold, color = cs.priceColor
            )
        }
    }
}

/** Grid 2 kolom tanpa LazyGrid, jadi aman di dalam Column yang bisa di-scroll. */
@Composable
fun ProductGrid(
    list: List<Product>, favorites: List<String>, onFav: (String) -> Unit,
    modifier: Modifier = Modifier, gap: Dp = 12.dp,
    itemTagPrefix: String? = null, firstItemTag: String? = null,
    favTagPrefix: String? = null, onOpen: (Product) -> Unit
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        var index = 0
        list.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                pair.forEach { p ->
                    val tag = when {
                        index == 0 && firstItemTag != null -> firstItemTag
                        itemTagPrefix != null -> "${itemTagPrefix}_${p.id}"
                        else -> null
                    }
                    ProductCard(
                        p = p,
                        fav = p.id in favorites,
                        onFav = { onFav(p.id) },
                        onClick = { onOpen(p) },
                        modifier = Modifier.weight(1f).then(if (tag != null) Modifier.testTag(tag) else Modifier),
                        favTestTag = favTagPrefix?.let { "${it}_${p.id}" }
                    )
                    index++
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun CategoryPill(
    label: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String? = null
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize().heightIn(min = 40.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        shape = CircleShape,
        color = cs.surfaceContainerLow,
        border = BorderStroke(1.dp, cs.outlineVariant)
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (iconRes != 0) {
                Image(
                    painterResource(iconRes), null,
                    Modifier.size(20.dp).clip(CircleShape), contentScale = ContentScale.Crop
                )
            } else {
                Icon(Icons.Default.Category, null, Modifier.size(18.dp), tint = cs.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

// ---------------------------------------------------------------- Skeleton (state Loading)
@Composable
fun SkeletonBox(modifier: Modifier, shape: Shape = RoundedCornerShape(8.dp)) {
    val a by rememberInfiniteTransition(label = "sk").animateFloat(
        0.4f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "a"
    )
    Box(modifier.alpha(a).background(MaterialTheme.colorScheme.surfaceContainerHigh, shape))
}

@Composable
private fun SkeletonCategory(modifier: Modifier) {
    Box(modifier.height(108.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))) {
        Column(Modifier.fillMaxSize().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            SkeletonBox(Modifier.size(48.dp), CircleShape)
            Spacer(Modifier.height(12.dp))
            SkeletonBox(Modifier.width(72.dp).height(12.dp))
        }
    }
}

@Composable
fun SkeletonHome() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { repeat(3) { SkeletonCategory(Modifier.weight(1f)) } }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeletonCategory(Modifier.weight(1f)); SkeletonCategory(Modifier.weight(2f))
        }
    }
}

@Composable
private fun SkeletonProduct(modifier: Modifier) {
    Column(
        modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SkeletonBox(Modifier.fillMaxWidth().aspectRatio(1f), RoundedCornerShape(8.dp))
        SkeletonBox(Modifier.width(44.dp).height(10.dp))
        SkeletonBox(Modifier.width(118.dp).height(14.dp))
        SkeletonBox(Modifier.fillMaxWidth(0.8f).height(10.dp))
    }
}

@Composable
fun SkeletonProducts() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SkeletonProduct(Modifier.weight(1f)); SkeletonProduct(Modifier.weight(1f))
            }
        }
    }
}

// ---------------------------------------------------------------- Pagination
/** Kontrol halaman. Tidak tampil saat daftar muat dalam satu halaman. */
@Composable
fun PaginationBar(
    page: Int, totalPages: Int, onPage: (Int) -> Unit,
    modifier: Modifier = Modifier, tagPrefix: String? = null
) {
    if (totalPages <= 1) return
    val cs = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = { onPage(page - 1) }, enabled = page > 1,
            modifier = (if (tagPrefix != null) Modifier.testTag("${tagPrefix}_prev_button") else Modifier)
                .heightIn(min = 44.dp),
            shape = MaterialTheme.shapes.small,
            contentPadding = PaddingValues(horizontal = 14.dp),
            border = BorderStroke(1.dp, cs.outlineVariant)
        ) { Text(tr("Sebelumnya", "Previous"), style = MaterialTheme.typography.labelLarge) }
        Text(
            tr("Halaman $page dari $totalPages", "Page $page of $totalPages"),
            style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant,
            modifier = if (tagPrefix != null) Modifier.testTag("${tagPrefix}_page_indicator") else Modifier
        )
        OutlinedButton(
            onClick = { onPage(page + 1) }, enabled = page < totalPages,
            modifier = (if (tagPrefix != null) Modifier.testTag("${tagPrefix}_next_button") else Modifier)
                .heightIn(min = 44.dp),
            shape = MaterialTheme.shapes.small,
            contentPadding = PaddingValues(horizontal = 14.dp),
            border = BorderStroke(1.dp, cs.outlineVariant)
        ) { Text(tr("Berikutnya", "Next"), style = MaterialTheme.typography.labelLarge) }
    }
}

// ---------------------------------------------------------------- Banner & empty state
@Composable
fun OfflineBanner(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = cs.surfaceContainerLow,
        border = BorderStroke(1.dp, cs.outlineVariant)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WifiOff, null, Modifier.size(16.dp), tint = cs.priceColor)
                Spacer(Modifier.width(8.dp))
                Text(
                    tr("Mode offline · Menampilkan data tersimpan", "Offline mode · Showing saved data"),
                    style = MaterialTheme.typography.titleSmall, color = cs.priceColor
                )
            }
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text(
                    tr("Belum dapat memuat pembaruan.", "Unable to load updates yet."),
                    style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = onRetry,
                    modifier = Modifier.heightIn(min = 40.dp),
                    shape = MaterialTheme.shapes.small,
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    border = BorderStroke(1.dp, cs.outlineVariant)
                ) { Text(tr("Coba lagi", "Try again"), style = MaterialTheme.typography.labelLarge, color = cs.priceColor) }
            }
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector, title: String, description: String,
    buttonText: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    buttonTag: String? = null
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, Modifier.size(44.dp), tint = cs.primary.copy(alpha = 0.4f))
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            description, style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurfaceVariant, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick,
            Modifier.heightIn(min = 44.dp).then(if (buttonTag != null) Modifier.testTag(buttonTag) else Modifier),
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary)
        ) { Text(buttonText, style = MaterialTheme.typography.labelLarge) }
    }
}

@Composable
fun WhatsAppButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick, modifier.fillMaxWidth().heightIn(min = 52.dp), shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = WaGreen, contentColor = Color.White)
    ) {
        Icon(Icons.AutoMirrored.Filled.Chat, null, Modifier.size(20.dp)); Spacer(Modifier.width(8.dp))
        Text(tr("Chat melalui WhatsApp", "Chat via WhatsApp"), style = MaterialTheme.typography.labelLarge)
    }
}
