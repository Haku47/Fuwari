# Fuwari

> **Weightless Japanese Learning • 100% Free & Offline**

**Fuwari** (`io.github.haku47.fuwari`) adalah aplikasi Android belajar bahasa Jepang yang dirancang **100% offline-first** untuk komunitas open-source (tanpa iklan, tanpa paywall, dan tanpa izin `INTERNET`). Mendukung akun komunitas lokal (Login, Daftar, Lupa Password) maupun mode Tamu offline, dengan seluruh materi kurikulum JLPT N5–N1, kamus Kanji/Kana, jadwal ulasan Spaced Repetition, hingga backup progres tersimpan lokal di perangkat.

---

## Fitur Utama

- **100% Offline & Open-Source Community**
  - Tidak memerlukan koneksi internet (`AndroidManifest.xml` tidak mendeklarasikan izin `INTERNET`), namun tetap menyediakan autentikasi lokal (Daftar, Masuk, Lupa Password, & Mode Tamu) yang siap disambungkan ke backend komunitas.
  - Seluruh data kurikulum dan kanji dimuat langsung dari aset lokal ke database SQLite melalui Room (`fuwari_offline.db`).
- **Kurikulum JLPT N5 – N1 & Placement Test**
  - Jalur belajar terstruktur (`LearningPathScreen`) dari level `N5` hingga `N1` dengan unit, pelajaran, dan mode **Legendary**.
  - **Placement Test** (`PlacementTestEngine`) untuk langsung menempatkan pengguna ke level yang sesuai.
- **Kamus Aksara & Latihan Goresan (Stroke Practice)**
  - Eksplorasi Hiragana, Katakana, dan Kanji N5–N1 (`AksaraScreen`).
  - Pencarian cepat menggunakan **Room Full-Text Search (FTS)** (`KanjiFtsEntity`).
  - Detail karakter (`KanjiDetailSheet`) lengkap dengan kanvas latihan menulis (`FuwariStrokeCanvas`), parser SVG path (`SvgPathParser`), dan validasi goresan (`StrokeValidator`).
- **Spaced Repetition System (SM-2) & Review Kesalahan**
  - Penjadwalan ulasan kartu otomatis menggunakan algoritma **SuperMemo-2** (`Sm2SrsCalculator`) dengan skor kualitas `Again (0)`, `Hard (3)`, `Good (4)`, dan `Easy (5)`.
  - Pelacakan kesalahan (`MistakeEntity`) untuk latihan ulang terarah di `PracticeScreen`.
- **Gamifikasi Ringan**
  - Sistem **XP**, **Streak** harian, dan **Hearts** (`StreakAndXpEngine`), lengkap dengan mode latihan **Refill Hearts** secara gratis dan offline.
- **Text-to-Speech (TTS) Bahasa Jepang**
  - Dukungan pelafalan bahasa Jepang menggunakan engine TTS sistem Android (`JapaneseTtsManager`).
- **Backup & Restore Lokal (JSON)**
  - Ekspor dan impor progres belajar (profil, XP, streak, hearts, bookmark kanji, status SM-2, pelajaran selesai) ke file JSON lokal melalui `LocalBackupDto`.

---

## Tech Stack & Spesifikasi

| Komponen | Detail |
|---|---|
| **Application ID** | `io.github.haku47.fuwari` |
| **Versi** | `1.0.0` (`versionCode = 1`) |
| **SDK** | `minSdk = 26`, `targetSdk = 35`, `compileSdk = 36` |
| **Bahasa & JVM** | Kotlin `2.0.21` (JVM Target `17`) |
| **Build System** | Android Gradle Plugin `8.7.3`, KSP `2.0.21-1.0.28`, R8 Full Mode |
| **UI Framework** | Jetpack Compose (BOM `2024.12.01`), Material 3, Navigation Compose `2.8.5` |
| **Database & Storage** | Room `2.6.1` (+ FTS & Schema Export), DataStore Preferences `1.1.1` |
| **Async & Serialization** | Kotlinx Coroutines `1.9.0`, Kotlinx Serialization JSON `1.7.3`, Immutable Collections `0.3.8` |
| **Arsitektur** | Single-Activity (`MainActivity`), Manual DI (`AppContainer`), Baseline Profile (`ProfileInstaller 1.4.1`) |

---

## Struktur Proyek

```text
Fuwari/
├── app/
│   ├── schemas/                  # Ekspor skema Room database (v1)
│   └── src/main/
│       ├── assets/
│       │   ├── curriculum/       # Kurikulum offline JLPT (n1..n5_curriculum.json)
│       │   └── kanji/            # Data Kanji N1–N5 & kana_strokes.json
│       ├── java/io/github/haku47/fuwari/
│       │   ├── core/             # DI (AppContainer), Perf (FrameRateHelper, JapaneseTtsManager), Stroke parser & validator
│       │   ├── data/             # Room DB, DAO, Entity, DTO, Repository
│       │   ├── domain/           # Model domain & UseCase (SM-2, Streak/XP, PlacementTest)
│       │   └── ui/               # Theme, Components, Navigation, Screens (splash, path, aksara, practice, profile, lesson)
│       └── res/                  # Resource aplikasi (strings, themes, drawable)
├── docs/                         # Dokumentasi proyek
├── gradle/                       # Version catalog (libs.versions.toml)
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

---

## Cara Menjalankan & Build

### Prasyarat
- **Android Studio** (mendukung AGP `8.7.3` & Kotlin `2.0.21`)
- **JDK 17**
- **Android SDK** (Platform API 36 / target API 35)

### Langkah Build
1. Clone repositori ini:
   ```bash
   git clone https://github.com/Haku47/Fuwari.git
   ```
2. Buka folder `Fuwari` di **Android Studio**.
3. Pastikan file `local.properties` memiliki `sdk.dir` yang sesuai dengan lokasi Android SDK di komputer Anda.
4. Lakukan **Sync Project with Gradle Files**, lalu jalankan ke emulator/perangkat (**Run**) atau build APK melalui **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

> **Catatan:** Anda juga dapat melakukan build langsung dari terminal menggunakan Gradle Wrapper (`./gradlew assembleDebug` atau `gradlew.bat assembleDebug`).

---

## Dokumentasi Lengkap

Informasi lebih rinci tersedia di folder [`docs/`](./docs/README.md):

- [Implementation Guide](./docs/implementation.md) — Detail arsitektur, database Room, algoritma SM-2, dan struktur modul.
- [Future Plan](./docs/future-plan.md) — Roadmap pengembangan fitur & peningkatan teknis.
- [Changelog](./docs/changelog.md) — Riwayat perubahan versi aplikasi.
- [Help & Troubleshooting](./docs/help.md) — Panduan penggunaan fitur dan solusi kendala umum.

---

## Atribusi Data

- Data Kanji JLPT N5–N1 dilengkapi menggunakan dataset [jlpt_kanji_json_msgpack](https://github.com/christianytan/jlpt_kanji_json_msgpack) / [kanjiapi.dev](https://kanjiapi.dev/) yang bersumber dari file kamus **EDICT** & **KANJIDIC** milik *Electronic Dictionary Research and Development Group (EDRDG)* serta daftar JLPT dari Jonathan Waller.
