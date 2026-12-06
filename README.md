# Citra Productions Android

Aplikasi katalog souvenir Citra Productions untuk Android. Dibangun dengan
Kotlin dan Jetpack Compose, memakai REST API `https://cp-api.atalariq.dev/api/v1`.

## Fitur

- Katalog produk dengan kategori, pencarian, dan produk pilihan.
- Detail produk dengan harga, packaging, deskripsi, dan galeri foto.
- Favorit yang tersimpan lokal.
- Portofolio acara dengan foto dan tanggal.
- Testimoni tayang, dukungan, dan form kirim testimoni.
- FAQ dari API dan form kirim pertanyaan.
- Kontak dari `/site-contents`: WhatsApp, Instagram, alamat, dan jam operasional.
- Beranda dengan carousel kategori, produk unggulan (tombol See All ke Katalog),
  dan produk favorit yang tetap tampil walau masih kosong.
- Halaman About App berisi versi dan informasi aplikasi.
- Mode terang, gelap, atau mengikuti sistem; bahasa Indonesia dan Inggris; serta
  cache katalog untuk mode offline.

## Menjalankan

Prasyarat: JDK 21 dan Android SDK 37.

```bash
bash ./gradlew :app:assembleDebug
bash ./gradlew :app:testDebugUnitTest
```

Pasang APK debug di perangkat:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Build release

Build release memakai keystore lokal. Jangan commit keystore atau password.

```bash
export CITRA_RELEASE_STORE_FILE=/path/citra-release.keystore
export CITRA_RELEASE_STORE_PASSWORD=...
export CITRA_RELEASE_KEY_ALIAS=citra
export CITRA_RELEASE_KEY_PASSWORD=...
bash ./gradlew :app:assembleRelease
```

Hasil ada di `app/build/outputs/apk/release/app-release.apk`.

## Arsitektur

Paket aplikasi `com.citraproductions.citrapoint`, dipisah per tanggung jawab:

- `core/model`: model tampilan.
- `core/network`: DTO, Retrofit, pemetaan DTO ke model, dan cek koneksi.
- `core/storage`: preferensi DataStore dan cache katalog.
- `core/ui`: tema, komponen bersama, dan kamus bahasa.
- `data`: `CatalogRepository`, satu sumber state katalog untuk semua layar.
- `feature`: layar per fitur (home, search, catalog, favorites, others, contact,
  faq, portfolio, testimony).
- `navigation`: satu Activity dengan Navigation Compose, route bertipe jelas,
  dan state per tab yang disimpan saat berpindah tab.

Splash memakai `androidx.core:core-splashscreen` untuk starting window native,
lalu layar brand Compose singkat (650-1200 ms) dengan wordmark, progress, dan
transisi yang sama. Ikon launcher memakai adaptive icon Citra dengan layer
monochrome dan ikon legacy untuk API 24-25. Tipografi, spacing, dan permukaan
card mengikuti token Material 3 di `core/ui/Theme.kt`.

`CitraApp` membuat satu `AppContainer` berisi repository dan preferensi.
`AppViewModel` membaca `StateFlow<AppUiState>` dari container tersebut, jadi
data tidak dimuat ulang saat berpindah layar.

Daftar produk, FAQ, portofolio, dan testimoni memakai 12 item per halaman.
Kontrol halaman hanya muncul bila isinya lebih dari satu halaman. Repository
mengambil semua halaman API (mengikuti `meta.last_page`) agar pencarian dan
carousel tidak terpotong pada halaman pertama.

Beranda memakai tiga deret horizontal: kategori (semua), produk unggulan
(`is_featured`), dan produk favorit (maksimal enam, dengan tautan ke tab
Favorit).

## Pengujian

Tes state, repository, dan layar Compose berjalan di JVM tanpa emulator:

```bash
bash ./gradlew :app:testDebugUnitTest
bash ./gradlew :app:lintDebug
```

Tes layar memakai Compose UI Test dengan Robolectric dan dirender langsung dari
state, sehingga tidak butuh perangkat.

Alur end-to-end memakai Maestro dengan selector dari `testTag`:

```bash
nix run nixpkgs#maestro -- test .maestro
```

Alur yang tersedia: `home.yaml` (favorit kosong dan detail), `catalog.yaml`
(pagination dan kembali dari detail), `settings.yaml` (bahasa dan tema), dan
`navigation.yaml` (See All, state per tab, About, dan tombol kembali). Panduan
kerja agent untuk perubahan berikutnya ada di `AGENTS.md`.

## Mengarahkan API ke server lokal

Build debug bisa diarahkan ke API lokal tanpa mengubah kode:

```bash
bash ./gradlew :app:assembleDebug -Pcitra.apiBaseUrl=http://10.0.2.2:8000/api/v1/
```

`10.0.2.2` adalah alamat host dari emulator Android. Build tanpa properti itu
memakai API produksi.

## API

- Base URL: `https://cp-api.atalariq.dev/api/v1/`
- Kontrak: <https://cp-api.atalariq.dev/docs>
- Endpoint yang dipakai: `categories`, `products`, `portfolios`, `testimonies`,
  `faqs`, `site-contents`, kirim FAQ, kirim testimoni, dan dukungan testimoni.
