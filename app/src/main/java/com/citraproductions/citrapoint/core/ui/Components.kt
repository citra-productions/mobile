package com.citraproductions.citrapoint.core.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Chat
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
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
import coil.compose.AsyncImage
import com.citraproductions.citrapoint.R
import com.citraproductions.citrapoint.core.model.Product
import com.citraproductions.citrapoint.core.model.ProductCategory

fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: ActivityNotFoundException) {
        // Perangkat tanpa aplikasi tujuan: biarkan layar tetap terbuka.
    }
}

// ---------------------------------------------------------------- Logo
/** Logo segitiga Citra (res/drawable/logo_citra.png). */
@Composable
fun CitraMark(dimension: Dp) {
    Image(painterResource(R.drawable.logo_citra), null, Modifier.size(dimension))
}

/** Tulisan "Citra Productions" versi teks (cadangan). */
@Composable
fun CitraWordmark(citraSize: TextUnit = 28.sp, subSize: TextUnit = 8.sp) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text("Citra", color = CitraRed, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
            fontSize = citraSize, letterSpacing = 1.sp)
        Spacer(Modifier.width(4.dp))
        Text("Productions", color = MaterialTheme.colorScheme.primary, fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold, fontSize = subSize, modifier = Modifier.padding(bottom = 4.dp))
    }
}

@Composable
fun LogoBar() {
    Column(Modifier.background(MaterialTheme.colorScheme.surface).statusBarsPadding()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            CitraMark(32.dp)
            Spacer(Modifier.width(10.dp))
            Image(
                painterResource(R.drawable.logofont_citra), null,
                Modifier.height(32.dp).width(108.dp), contentScale = ContentScale.Fit
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(top = 8.dp, bottom = 12.dp)) {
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
                    Modifier.weight(1f).testTag("nav_${item.route}").clickable(
                        interactionSource = remember { MutableInteractionSource() }, indication = null
                    ) { onSelect(item.route) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        Modifier.size(60.dp, 30.dp).clip(RoundedCornerShape(18.dp))
                            .background(background),
                        contentAlignment = Alignment.Center
                    ) { Icon(item.icon, item.label, Modifier.size(22.dp), tint = tint) }
                    Text(item.label, fontSize = 12.sp, lineHeight = 16.sp, color = tint,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Umum
@Composable
fun BackRow(text: String, strong: Boolean = false, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().testTag("back_row").clickable(onClick = onBack)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(24.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 16.sp, lineHeight = 24.sp,
            fontWeight = if (strong) FontWeight.Medium else FontWeight.Normal,
            color = if (strong) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier = modifier, fontSize = 21.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold)

/** Foto produk dari URL API (Coil). Kalau URL kosong, tampil placeholder abu-abu. */
@Composable
fun ProductImage(url: String?, modifier: Modifier = Modifier) {
    if (url.isNullOrBlank()) {
        Box(modifier.background(Color(0xFF8D8478)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.EmojiEvents, null, Modifier.fillMaxSize(0.5f), tint = Color.White.copy(alpha = 0.8f))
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
        onClick = onClick, modifier = modifier, shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        border = BorderStroke(1.dp, cs.outlineVariant)
    ) {
        Column(Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp))) {
                ProductImage(p.photos.firstOrNull()?.url, Modifier.fillMaxSize())
                IconButton(
                    onFav,
                    Modifier.align(Alignment.TopEnd).padding(top = 3.dp, end = 3.dp).size(32.dp)
                        .then(if (favTestTag != null) Modifier.testTag(favTestTag) else Modifier)
                ) {
                    Icon(if (fav) Icons.Filled.Star else Icons.Outlined.StarBorder, "Favorit",
                        Modifier.size(24.dp), tint = Color.White)
                }
            }
            Column {
                Text(p.categoryName, fontSize = 12.sp, lineHeight = 20.sp, color = cs.onSurfaceVariant)
                Text(p.name, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(p.price, fontSize = 12.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, color = cs.priceColor)
        }
    }
}

/** Grid 2 kolom tanpa LazyGrid, jadi aman di dalam Column yang bisa di-scroll. */
@Composable
fun ProductGrid(
    list: List<Product>, favorites: List<String>, onFav: (String) -> Unit,
    gap: Dp = 12.dp, modifier: Modifier = Modifier,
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
fun CategoryCard(c: ProductCategory, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Card(
        onClick = onClick, modifier = modifier, shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) cs.primary else cs.outlineVariant)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Foto kategori: res/drawable/cat_<slug>.png (tanda "-" jadi "_"). Kalau belum ada, tampil placeholder.
            val ctx = LocalContext.current
            val resId = remember(c.id) { ctx.resources.getIdentifier("cat_" + c.id.replace("-", "_"), "drawable", ctx.packageName) }
            if (resId != 0) {
                Image(painterResource(resId), null, Modifier.size(50.dp).clip(CircleShape), contentScale = ContentScale.Crop)
            } else {
                Box(Modifier.size(50.dp).clip(CircleShape).background(Color(0xFF9A9186)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Category, null, Modifier.size(24.dp), tint = Color.White.copy(alpha = 0.85f))
                }
            }
            Text(c.name, fontSize = 16.sp, lineHeight = 24.sp, maxLines = 1)
        }
    }
}

/** Layout Figma: baris 1 = 3 kartu, baris 2 = 1 kartu + 1 kartu lebar (2x), sisanya 3 per baris. */
@Composable
fun CategoryGrid(categories: List<ProductCategory>, selected: String?, onClick: (String) -> Unit) {
    val first = categories.take(3)
    val rest = categories.drop(3)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            first.forEach { c -> CategoryCard(c, c.id == selected, { onClick(c.id) }, Modifier.weight(1f)) }
            repeat(3 - first.size) { Spacer(Modifier.weight(1f)) }
        }
        if (rest.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CategoryCard(rest[0], rest[0].id == selected, { onClick(rest[0].id) }, Modifier.weight(1f))
                if (rest.size > 1) CategoryCard(rest[1], rest[1].id == selected, { onClick(rest[1].id) }, Modifier.weight(2f))
                else Spacer(Modifier.weight(2f))
            }
            rest.drop(2).chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { c -> CategoryCard(c, c.id == selected, { onClick(c.id) }, Modifier.weight(1f)) }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Skeleton (state Loading)
@Composable
fun SkeletonBox(modifier: Modifier, shape: Shape = RoundedCornerShape(6.dp)) {
    val a by rememberInfiniteTransition(label = "sk").animateFloat(
        0.4f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "a"
    )
    Box(modifier.alpha(a).background(MaterialTheme.colorScheme.outlineVariant, shape))
}

@Composable
private fun SkeletonCategory(modifier: Modifier) {
    Box(modifier.height(108.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))) {
        Column(Modifier.fillMaxSize().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            SkeletonBox(Modifier.size(50.dp), CircleShape)
            Spacer(Modifier.height(14.dp))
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
        modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp)).padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SkeletonBox(Modifier.fillMaxWidth().aspectRatio(1f), RoundedCornerShape(8.dp))
        SkeletonBox(Modifier.width(44.dp).height(10.dp))
        SkeletonBox(Modifier.width(118.dp).height(14.dp))
        SkeletonBox(Modifier.fillMaxWidth(0.8f).height(10.dp))
        Spacer(Modifier.height(2.dp))
    }
}

@Composable
fun SkeletonProducts() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = { onPage(page - 1) }, enabled = page > 1,
            modifier = if (tagPrefix != null) Modifier.testTag("${tagPrefix}_prev_button") else Modifier,
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 14.dp),
            border = BorderStroke(1.dp, cs.outlineVariant)
        ) { Text("Sebelumnya", fontSize = 12.sp, fontWeight = FontWeight.Medium) }
        Text(
            tr("Halaman $page dari $totalPages", "Page $page of $totalPages"),
            fontSize = 12.sp, lineHeight = 16.sp, color = cs.onSurfaceVariant,
            modifier = if (tagPrefix != null) Modifier.testTag("${tagPrefix}_page_indicator") else Modifier
        )
        OutlinedButton(
            onClick = { onPage(page + 1) }, enabled = page < totalPages,
            modifier = if (tagPrefix != null) Modifier.testTag("${tagPrefix}_next_button") else Modifier,
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 14.dp),
            border = BorderStroke(1.dp, cs.outlineVariant)
        ) { Text("Berikutnya", fontSize = 12.sp, fontWeight = FontWeight.Medium) }
    }
}

// ---------------------------------------------------------------- Banner & empty state
@Composable
fun OfflineBanner(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surfaceVariant),
        border = BorderStroke(1.dp, cs.outlineVariant)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WifiOff, null, Modifier.size(14.dp), tint = cs.priceColor)
                Spacer(Modifier.width(6.dp))
                Text("Mode offline · Menampilkan data tersimpan", fontSize = 12.sp, lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold, color = cs.priceColor)
            }
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("Belum dapat memuat pembaruan.", fontSize = 12.sp, lineHeight = 20.sp, color = cs.onSurfaceVariant)
                OutlinedButton(
                    onRetry, Modifier.height(32.dp), shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    border = BorderStroke(1.dp, cs.outlineVariant)
                ) { Text("Coba lagi", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = cs.priceColor) }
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
        modifier.fillMaxWidth().padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, Modifier.size(44.dp), tint = cs.primary.copy(alpha = 0.4f))
        Spacer(Modifier.height(8.dp))
        Text(title, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(description, fontSize = 12.sp, lineHeight = 18.sp, color = cs.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Button(
            onClick,
            Modifier.height(34.dp).then(if (buttonTag != null) Modifier.testTag(buttonTag) else Modifier),
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 22.dp),
            colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary)
        ) { Text(buttonText, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
    }
}

@Composable
fun WhatsAppButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick, modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = WaGreen, contentColor = Color.White)
    ) {
        Icon(Icons.Default.Chat, null, Modifier.size(20.dp)); Spacer(Modifier.width(8.dp))
        Text("Chat melalui WhatsApp", fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}
