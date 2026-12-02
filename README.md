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
- Mode terang dan gelap, bahasa Indonesia dan Inggris, serta cache katalog untuk
  mode offline.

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

Kode masih berada di satu paket `com.citra.point` dengan pemisahan bertahap:
model dan DTO di `Data.kt`, layar Compose di `Screens.kt` dan
`ContentScreens.kt`, komponen bersama di `Components.kt`, serta navigasi
Activity di `Nav.kt`. Refactor paket penuh dilacak di issue #6.

## API

- Base URL: `https://cp-api.atalariq.dev/api/v1/`
- Kontrak: <https://cp-api.atalariq.dev/docs>
- Endpoint yang dipakai: `categories`, `products`, `portfolios`, `testimonies`,
  `faqs`, `site-contents`, kirim FAQ, kirim testimoni, dan dukungan testimoni.
