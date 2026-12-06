package com.citraproductions.citrapoint.core.ui

import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit

/** true = tampilan Bahasa Inggris. Diisi oleh CitraTheme(...). */
val LocalEnglish = compositionLocalOf { false }

/** Untuk teks yang mengandung angka/variabel: tr("Menampilkan $n produk", "Showing $n products") */
@Composable
fun tr(id: String, en: String): String = if (LocalEnglish.current) en else id

/**
 * Text() milik aplikasi. Semua layar memakai ini supaya teks yang ada di [Translations]
 * otomatis berganti saat bahasa Inggris dipilih. Teks dinamis (nama produk, pesan server)
 * tampil apa adanya.
 */
@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current
) {
    val shown = if (LocalEnglish.current) Translations[text] ?: text else text
    androidx.compose.material3.Text(
        text = shown, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle,
        fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
        textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight,
        overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines,
        onTextLayout = onTextLayout ?: {}, style = style
    )
}

/** Kamus Indonesia -> English. Tambah baris baru di sini kalau ada teks baru. */
val Translations: Map<String, String> = mapOf(
    // Navbar & umum
    "Beranda" to "Home",
    "Katalog" to "Catalog",
    "Lainnya" to "More",
    "Favorit" to "Favorites",
    "Sebelumnya" to "Previous",
    "Berikutnya" to "Next",
    "Hapus filter" to "Clear filters",
    "Hapus kata kunci" to "Clear search",
    "Kembali" to "Back",
    "Hubungi kami" to "Contact us",
    "Tidak dapat memuat data" to "Unable to load data",
    "Kembali ke Others Activity" to "Back to Others",
    "Coba lagi" to "Try again",
    "Semua" to "All",
    "Memuat data..." to "Loading data...",
    "Chat melalui WhatsApp" to "Chat via WhatsApp",
    "kategori:" to "category:",
    // Banner offline
    "Mode offline · Menampilkan data tersimpan" to "Offline mode · Showing saved data",
    "Mode offline · Hanya produk favorit yang tersedia" to "Offline mode · Only favorite products available",
    "Belum dapat memuat pembaruan." to "Unable to load updates yet.",
    // Home
    "Memuat kategori dan produk..." to "Loading categories and products...",
    "Kategori Produk" to "Product Categories",
    "Produk Unggulan" to "Featured Products",
    "Lihat semua" to "See all",
    "Belum ada produk tersimpan" to "No saved products yet",
    "Saat offline hanya produk favorit yang bisa dilihat. Sambungkan internet, lalu coba lagi." to
            "While offline, only favorite products can be viewed. Connect to the internet, then try again.",
    // Search
    "Cari produk atau kategori..." to "Search products or categories...",
    "Pencarian terakhir" to "Recent searches",
    "Butuh koneksi untuk mencari" to "Connection needed to search",
    "Periksa koneksi internet kamu, lalu coba lagi." to "Check your internet connection, then try again.",
    "Produk tidak ditemukan" to "No products found",
    "Coba kata kunci lain atau ubah kategori." to "Try another keyword or change the category.",
    // Detail produk
    "Spesifikasi" to "Specifications",
    "Deskripsi" to "Description",
    // Favorit
    "Produk Favorite" to "Favorite Products",
    "Produk Favorit" to "Favorite Products",
    "Belum ada produk yang difavoritkan" to "No favorite products yet",
    "Belum ada Favorit" to "No Favorites Yet",
    "Ketuk ikon bintang pada produk untuk menyimpannya di sini." to "Tap the star icon on a product to save it here.",
    "Jelajahi produk" to "Browse products",
    // Others
    "KONTAK" to "CONTACT",
    "TEMA APLIKASI" to "APP THEME",
    "BAHASA" to "LANGUAGE",
    "Pertanyaan umum" to "Frequently asked questions",
    "Lihat jawaban cepat untuk pertanyaan yang sering ditanyakan." to "See quick answers to common questions.",
    "Hubungi admin" to "Contact admin",
    "Butuh bantuan lebih lanjut? Hubungi tim admin kami." to "Need more help? Contact our admin team.",
    "Mode tampilan" to "Display mode",
    "Sistem" to "System",
    "Terang" to "Light",
    "Gelap" to "Dark",
    "Bahasa aplikasi" to "App language",
    "Tentang aplikasi" to "About app",
    "Versi dan informasi aplikasi." to "Version and app information.",
    // Kontak
    "Lokasi" to "Location",
    "Portofolio" to "Portfolio",
    "Testimoni" to "Testimonials",
    "Lihat hasil kerja untuk acara dan momen sebelumnya." to "See work from previous events and moments.",
    "Baca cerita pelanggan atau kirim testimoni Anda." to "Read customer stories or send your own testimonial.",
    // FAQ
    "Temukan jawaban untuk pertanyaan umum seputar produk dan pemesanan." to "Find answers to common questions about products and orders.",
    "Bagaimana cara memesan produk?" to "How do I order a product?",
    "Pilih produk di katalog, lalu buka halaman detail. Gunakan tombol WhatsApp untuk menanyakan ketersediaan dan mendiskusikan pesanan dengan tim Citra." to
            "Pick a product in the catalog, then open its detail page. Use the WhatsApp button to ask about availability and discuss your order with the Citra team.",
    "Di mana saya bisa melihat harga produk?" to "Where can I see product prices?",
    "Rentang harga tampil di kartu produk dan halaman detail." to "The price range is shown on the product card and the detail page.",
    "Bisakah produk memakai desain saya?" to "Can the product use my own design?",
    "Bisa. Kirim desain Anda melalui WhatsApp." to "Yes. Send your design via WhatsApp.",
    "Bagaimana cara menanyakan pengiriman?" to "How do I ask about shipping?",
    "Hubungi admin melalui WhatsApp untuk info ongkos dan estimasi kirim." to "Contact the admin via WhatsApp for shipping cost and delivery estimates.",
    "Bagaimana cara mengecek status pesanan?" to "How do I check my order status?",
    "Hubungi admin melalui WhatsApp dengan menyebutkan nama pemesan." to "Contact the admin via WhatsApp and mention the name on the order.",
    "Belum menemukan jawaban?" to "Can't find an answer?",
    "Sampaikan pertanyaan Anda langsung melalui WhatsApp." to "Send your question directly via WhatsApp.",
    // Tambahan UI modern
    "Kategori" to "Category",
    "Detail produk" to "Product detail",
    "Kontak" to "Contact",
    "Menyiapkan aplikasi..." to "Preparing app...",
    "Belum ada pencarian tersimpan." to "No saved searches yet.",
    "Belum ada produk favorit" to "No favorite products yet",
    "Pertanyaan" to "Question",
    "Mengirim..." to "Sending...",
    "Kirim pertanyaan" to "Send question",
    "Kirim testimoni" to "Send testimonial",
    "Dukung" to "Support",
    "Testimoni terbaru" to "Latest testimonials",
    "Belum ada testimoni tayang." to "No published testimonials yet.",
    "Produk: " to "Product: ",
    "Nama" to "Name",
    "Instansi atau acara (opsional)" to "Institution or event (optional)",
    "Isi testimoni" to "Testimonial",
    "Ceritakan pengalaman Anda. Testimoni tampil setelah diperiksa admin." to
            "Tell us about your experience. Testimonials appear after admin review.",
    "Belum ada foto" to "No photos yet",
    "Pilihan" to "Featured",
    "Hasil kerja untuk acara dan momen yang pernah dikerjakan." to
            "Work from events and moments we have handled.",
    "Belum ada portofolio" to "No portfolio yet",
    "Portofolio akan tampil di sini setelah admin menambahkannya." to
            "Portfolio will appear here after an admin adds it.",
    "Belum ada produk di kategori ini" to "No products in this category yet",
    "Indonesia" to "Indonesian",
    "Aplikasi katalog souvenir Citra Productions" to "Citra Productions souvenir catalog app",
    "Versi aplikasi" to "App version",
    "CitraPoint membantu calon pembeli melihat katalog souvenir, menyimpan favorit, membaca portofolio dan testimoni, serta menghubungi admin Citra Productions." to
            "CitraPoint helps buyers browse the souvenir catalog, save favorites, read the portfolio and testimonials, and contact the Citra Productions admin.",
    "Katalog, portofolio, testimoni, dan FAQ diambil dari API Citra Productions." to
            "The catalog, portfolio, testimonials, and FAQ come from the Citra Productions API.",
    "Dibuat dengan Kotlin, Jetpack Compose, dan Material 3." to
            "Built with Kotlin, Jetpack Compose, and Material 3.",
    "Info kontak belum dapat dimuat." to "Contact info is not available yet.",
    "Nomor WhatsApp belum tersedia." to "WhatsApp number is not available yet.",
    "Kirim pertanyaan Anda. Admin akan menjawab dan menerbitkannya setelah diperiksa." to
            "Send your question. An admin will answer and publish it after review.",
    // Pesan pengiriman data
    "Terlalu banyak permintaan. Coba lagi beberapa saat." to "Too many requests. Try again in a moment.",
    "Periksa kembali isian Anda." to "Check your input again.",
    "Tidak dapat mengirim data. Periksa koneksi lalu coba lagi." to "Could not send your data. Check your connection and try again.",
    "Testimoni terkirim dan menunggu moderasi." to "Testimonial sent and awaiting moderation.",
    "Pertanyaan terkirim dan menunggu moderasi." to "Question sent and awaiting moderation.",
    "Dukungan tercatat." to "Support recorded.",
    "Dukungan sudah tercatat." to "Support already recorded."
)
