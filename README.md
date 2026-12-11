# Fuwari

> **Weightless Japanese Learning • 100% Free & Offline**

**Fuwari** (`io.github.haku47.fuwari`) adalah aplikasi Android belajar bahasa Jepang bertema **Sumi-Indigo** yang dirancang **100% offline-first** untuk komunitas open-source (tanpa iklan, tanpa paywall, dan tanpa izin `INTERNET`). Mendukung akun komunitas lokal (Login, Daftar, Lupa Password) maupun mode Tamu offline dengan isolasi progres per akun, lengkap dengan kurikulum JLPT N5–N1, 2.393 Kanji (100% Jōyō Kanji) & 92 Kana, SRS SM-2, pengingat lokal, serta Home Screen Widget.

---

## Fitur Utama

- **100% Offline & Local Community Auth**
  - Tidak memerlukan koneksi internet (`AndroidManifest.xml` tidak mendeklarasikan izin `INTERNET`), namun tetap menyediakan autentikasi lokal (Daftar, Masuk, Lupa Password, Mode Tamu, & Logout) dengan isolasi progres per akun.
  - Seluruh data kurikulum dan kanji dimuat langsung dari aset lokal ke database SQLite melalui Room (`fuwari_offline.db`, v2 dengan `MIGRATION_1_2` eksplisit) dan *seed versioning* via `DataStore`.
- **Kurikulum JLPT N5 – N1 Lengkap & Japanese Chapter Scroll**
  - Jalur belajar bergaya **Japanese Chapter Scroll** (`LearningPathScreen`: stempel bab `第1章–第10章`, *Quick JLPT Bar* `N5–N1`, kartu *Continue Study*, dan daftar pelajaran vertikal rapi) mencakup **47 Unit, 143 Pelajaran & 871 Soal** (`N5` & `N4`: 31 pelajaran/level; `N3`–`N1`: 27 pelajaran/level, minimal 3 pelajaran di setiap Unit 1–9 dan 6 variasi soal termasuk latihan menulis goresan KanjiVG) serta mode **Legendary**.
  - **Placement Test** (`PlacementTestEngine`) untuk langsung menempatkan pengguna ke level yang sesuai.
- **Lab Aksara, Pencarian FTS & Kanvas Goresan**
  - Eksplorasi **92 Kana** (Hiragana & Katakana) dan **2.393 Kanji** (mencakup **100% Jōyō Kanji resmi Jepang** + ekstra JLPT N5–N1) (`AksaraScreen`).
  - Pencarian cepat menggunakan **Room Full-Text Search (FTS)** (`KanjiFtsEntity`) dengan filter tab aktif, level JLPT, radikal, dan **Bookmark**.
  - Detail karakter (`KanjiDetailSheet`) dilengkapi kanvas latihan menulis (`FuwariStrokeCanvas`), parser SVG (`SvgPathParser`), pengaturan sensitivitas goresan (*Ketat / Normal / Santai*) di `StrokeValidator`, umpan balik haptik, serta tombol speaker TTS per bacaan (*Onyomi*/*Kunyomi*) & contoh kata (*compounds*).
- **Dojo Latihan, SRS (SM-2), Custom Flashcard Deck & Mode Listening / Dikte**
  - Penjadwalan ulasan kartu otomatis menggunakan algoritma **SuperMemo-2** (`Sm2SrsCalculator`) dan bank evaluasi kesalahan (`MistakeEntity`).
  - **Custom Flashcard Deck (Lokal):** Buat dek kartu pribadi, review *flip-card*, ekspor JSON, serta impor JSON atau **CSV/TSV (Anki)**, dilengkapi indikator visual **Pitch Accent** (*Heiban, Atamadaka, Nakadaka, Odaka*).
  - **Persiapan JFT-Basic A2, 6 Bidang SSW (*Tokutei Ginou*) & Simulasi Mensetsu:** Modul frasa JFT A2, kosakata kerja 6 bidang SSW (*Kaigo, Pengolahan Makanan, Perhotelan, Restoran, Pertanian, Konstruksi/Otomotif*), serta latihan wawancara *Mensetsu* dengan catatan pribadi offline.
  - **Graded Reading (*Story Telling* & *Dokkai*):** 4 cerita rakyat Jepang N5–N3 (*Momotaro, Kaguyahime, Urashimatarou, Tsuru no Ongaeshi*) dengan Furigana & terjemahan interaktif, TTS per paragraf, *Tap-to-Lookup* simpan ke dek, serta mini-kuis *Dokkai*.
  - Filter sesi latihan (`Semua`, `Evaluasi`, `N5`–`N1`), kontrol cepat kecepatan TTS (`0.75x`, `1.0x`, `1.25x`), quick toggle **Furigana & Romaji** saat pelajaran, serta mode **Listening / Dikte** (otomatis beradaptasi menjadi **Kuis Bacaan Visual** saat *Deaf-Friendly Mode* aktif).
- **Statistik Progres, Heatmap & Widget**
  - Pelacakan progres JLPT aktual per level, **kalender *heatmap* aktivitas 12 minggu** (`DailyActivityEntity`), sistem **XP**, **Streak**, **Hearts**, serta **Home Screen Widget** (`FuwariStreakWidgetProvider`) bertema Sumi-Indigo.
  - Pengingat belajar harian 100% offline (`StudyReminderScheduler` & `StudyReminderReceiver`) dengan pilihan jam pengingat di `ProfileScreen`.
- **Aksesibilitas & Transparansi Open-Source**
  - **Mode Ramah Tunarungu (*Deaf-Friendly Mode*):** Menonaktifkan kewajiban audio, mengonversi soal dengar ke mode visual, dan mengaktifkan umpan balik haptik.
  - **Kustomisasi Tampilan & Branding:** Tema gelap **Sumi-Indigo** / terang / sistem, **Adaptive Icon Sumi-Indigo** (`@mipmap/ic_launcher` & `@mipmap/ic_launcher_round` dengan maskot awan Fuwa beroutline `#6C7BFF` di atas latar `#0F111A` + dukungan `<monochrome>` Android 13+), **skala font aksara Jepang** (`Normal / Besar / XL`), dan **Mode Kontras Tinggi**.
  - **Backup & Restore Multi-Akun (`LocalBackupDto` v2):** Ekspor dan impor progres belajar ke JSON lokal secara aman per akun.
  - **`AboutScreen` & Source Code Transparency:** Menampilkan versi otomatis dari `BuildConfig`, catatan rilis *What's New*, statistik baris/file kode yang dihitung saat *build time*, serta daftar lisensi open-source (`OpenSourceLicensesScreen`).

---

## Tech Stack & Spesifikasi

| Komponen | Detail |
|---|---|
| **Application ID** | `io.github.haku47.fuwari` |
| **Versi** | `1.3.0` (`versionCode = 13`) |
| **SDK** | `minSdk = 26`, `targetSdk = 35`, `compileSdk = 36` |
| **Bahasa & JVM** | Kotlin `2.0.21` (JVM Target `17`) |
| **Build System** | Android Gradle Plugin `8.8.2`, KSP `2.0.21-1.0.28`, R8 Full Mode, GitHub Actions CI |
| **UI Framework** | Jetpack Compose (BOM `2024.12.01`), Material 3, Navigation Compose `2.8.5` |
| **Database & Storage** | Room `2.6.1` (v2 + `MIGRATION_1_2` + FTS + Schema Export), DataStore Preferences `1.1.1` |
| **Async & Serialization** | Kotlinx Coroutines `1.9.0`, Kotlinx Serialization JSON `1.7.3`, Immutable Collections `0.3.8` |
| **Arsitektur** | Single-Activity (`MainActivity`), Manual DI (`AppContainer`), Baseline Profile (`ProfileInstaller 1.4.1`) |

---

## Struktur Proyek

```text
Fuwari/
├── .github/workflows/            # CI GitHub Actions (unit test & assembleDebug)
├── app/
│   ├── schemas/                  # Ekspor skema Room database (v1 & v2)
│   └── src/
│       ├── main/
│       │   ├── assets/
│       │   │   ├── curriculum/   # Kurikulum offline JLPT (n1..n5_curriculum.json)
│       │   │   ├── jft_ssw/      # Paket JFT-Basic A2, 6 bidang SSW & Mensetsu (jft_ssw_pack.json)
│       │   │   ├── kanji/        # Data 2.393 Kanji (100% Jōyō + JLPT N1–N5) & 92 kana_strokes.json
│       │   │   └── stories/      # 4 cerita rakyat N5–N3 & Dokkai (folktales_pack.json)
│       │   ├── java/io/github/haku47/fuwari/
│       │   │   ├── core/         # DI, Perf/TTS, Security, Reminder, Stroke parser & validator
│       │   │   ├── data/         # Room DB (v2), DAO, Entity, DTO, Repository (termasuk CustomDeck, JftSsw, Story)
│       │   │   ├── domain/       # Model domain & UseCase (SM-2, Streak/XP, PlacementTest, PitchAccentAnalyzer)
│       │   │   ├── ui/           # Theme, Components, Navigation, Screens (splash, auth, path, aksara, practice, deck, jft, story, profile, lesson, about)
│       │   │   └── widget/       # Home Screen Widget (FuwariStreakWidgetProvider)
│       │   └── res/              # Resource aplikasi (strings, themes, drawable, mipmap-anydpi-v26 adaptive icon, layout, xml)
│       └── test/                 # Unit test (SM-2, Streak/XP, Placement, Auth Hasher, StrokeValidator, AssetIntegrity)
├── docs/                         # Dokumentasi proyek
├── gradle/                       # Version catalog (libs.versions.toml)
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

---

## Cara Menjalankan & Build

### Prasyarat
- **Android Studio** (mendukung AGP `8.8.2` & Kotlin `2.0.21`)
- **JDK 17**
- **Android SDK** (Platform API 36 / target API 35)

### Langkah Build & Test
1. Clone repositori ini:
   ```bash
   git clone https://github.com/Haku47/Fuwari.git
   ```
2. Buka folder `Fuwari` di **Android Studio** (atau pastikan `ANDROID_HOME` / `local.properties` mengarah ke Android SDK).
3. Jalankan unit test & build debug APK melalui Gradle Wrapper:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```
   *(Di Windows gunakan `.\gradlew.bat testDebugUnitTest assembleDebug`)*

---

## Dokumentasi Lengkap

Informasi lebih rinci tersedia di folder [`docs/`](./docs/README.md):

- [Implementation Guide](./docs/implementation.md) — Detail arsitektur, database Room, algoritma SM-2, dan struktur modul.
- [Future Plan](./docs/future-plan.md) — Roadmap pengembangan fitur (`v1.0.1`–`v2.0.0`, termasuk rencana detail `v1.5.0`–`v1.9.0`).
- [Changelog](./docs/changelog.md) — Riwayat perubahan versi aplikasi (`v1.0.0`–`v1.0.9`).
- [Help & Troubleshooting](./docs/help.md) — Panduan penggunaan fitur dan solusi kendala umum.

---

## Atribusi Data

- Data Kanji JLPT N5–N1 dilengkapi menggunakan dataset [jlpt_kanji_json_msgpack](https://github.com/christianytan/jlpt_kanji_json_msgpack) / [kanjiapi.dev](https://kanjiapi.dev/) yang bersumber dari file kamus **EDICT** & **KANJIDIC** milik *Electronic Dictionary Research and Development Group (EDRDG)* serta daftar JLPT dari Jonathan Waller.
- Data urutan goresan (*stroke order SVG*) untuk seluruh 92 Kana dan 2.393 Kanji bersumber dari proyek [KanjiVG](https://kanjivg.tagaini.net/) oleh Ulrich Apel (lisensi **Creative Commons Attribution-ShareAlike 3.0**).
