# Implementation Guide

Dokumen ini menjelaskan arsitektur dan detail implementasi teknis aplikasi **Fuwari**.

## 1. Prinsip Desain

- **100% Offline-First & Local Community Auth:** Tidak menggunakan izin `INTERNET` (`AndroidManifest.xml` hanya mendeklarasikan `POST_NOTIFICATIONS` untuk pengingat lokal Android 13+ dan `<queries>` untuk `android.intent.action.TTS_SERVICE`). Mendukung autentikasi lokal (`LocalAuthRepository` dengan `PBKDF2WithHmacSHA256`) dan mode Tamu melalui kontrak `AuthRepository`.
- **Branding & Adaptive Icon:** Menggunakan Android Adaptive Icon (`mipmap-anydpi-v26/ic_launcher.xml` & `ic_launcher_round.xml`) bertema **Sumi-Indigo** (`ic_launcher_background.xml` berlatar `#0F111A`, `ic_launcher_foreground.xml` berikon awan Fuwa `#F3F4F8` dengan outline `#6C7BFF`, mata `#4B56CC`, pipi `#FF6B8B`, serta layer `<monochrome>` untuk Android 13+).
- **Manual Dependency Injection:** Menggunakan `AppContainer` (`core/di/AppContainer.kt`) dengan `lazy` initialization untuk menghindari overhead refleksi saat startup.
- **Performa UI:** Mendukung Baseline Profile (`app/src/main/baseline-prof.txt` + `androidx.profileinstaller`), R8 full mode (`android.enableR8.fullMode=true`), dan `FrameRateHelper` (`core/perf/FrameRateHelper.kt`).

## 2. Tech Stack

| Komponen | Teknologi / Versi |
|---|---|
| Android Gradle Plugin | `8.8.2` |
| Kotlin | `2.0.21` |
| KSP | `2.0.21-1.0.28` |
| Jetpack Compose | BOM `2024.12.01` + Material 3 + Material Icons Extended |
| Navigation | `androidx.navigation:navigation-compose:2.8.5` |
| Database | Room `2.6.1` (dengan FTS & schema export di `app/schemas/`) |
| Preferences | DataStore Preferences `1.1.1` |
| Serialisasi & Koleksi | `kotlinx-serialization-json:1.7.3`, `kotlinx-collections-immutable:0.3.8` |
| Coroutines | `kotlinx-coroutines-android:1.9.0` |
| Java / JVM Target | Java 17 |

## 3. Struktur Paket (`io.github.haku47.fuwari`)

```text
├── FuwariApp.kt                  # Application class (inisialisasi AppContainer)
├── MainActivity.kt               # Single-activity host untuk Compose NavGraph
├── core/
│   ├── di/AppContainer.kt        # Manual DI container
│   ├── perf/
│   │   ├── FrameRateHelper.kt    # Pengaturan refresh rate tampilan
│   │   └── JapaneseTtsManager.kt # Wrapper Android TextToSpeech bahasa Jepang
│   ├── reminder/                 # StudyReminderScheduler & StudyReminderReceiver (offline AlarmManager)
│   ├── security/                 # PasswordHasher (PBKDF2WithHmacSHA256)
│   └── stroke/
│       ├── SvgPathParser.kt      # Parser path SVG 109x109 KanjiVG untuk data urutan goresan
│       └── StrokeValidator.kt    # Validasi urutan & bentuk goresan (STRICT / NORMAL / RELAXED)
├── data/
│   ├── local/
│   │   ├── FuwariDatabase.kt     # Room DB ("fuwari_offline.db", version = 2, MIGRATION_1_2)
│   │   ├── converters/           # TypeConverters Room
│   │   ├── dao/                  # CurriculumDao, KanjiDao, ProgressDao
│   │   └── entity/               # 9 entity Room (termasuk DailyActivityEntity)
│   ├── model/                    # DTO serialisasi (CurriculumDto, KanjiDto, LocalBackupDto v2, CustomDeckDto, JftSswDto, StoryDto)
│   └── repository/               # Auth, Curriculum (JP v6 / EN,JV,KR v2), Kanji (v6), Progress, UserPreferences, CustomDeck, JftSsw, Story
├── domain/
│   ├── model/                    # Domain model (Exercise, KanjiItem, LearningNode)
│   └── usecase/
│       ├── PitchAccentAnalyzer.kt# Pemecah mora & kontur Pitch Accent (Heiban/Atamadaka/Nakadaka/Odaka)
│       ├── PlacementTestEngine.kt# Evaluasi tes penempatan JLPT
│       ├── Sm2SrsCalculator.kt   # Algoritma Spaced Repetition SM-2
│       └── StreakAndXpEngine.kt  # Perhitungan streak harian, XP, dan hearts
├── ui/
│   ├── components/               # FuwaMascot, Fuwari3DButton, Fuwari3DCard, FuwariStrokeCanvas, FuwariTopStatsBar, PitchAccentBadge
│   ├── navigation/               # FuwariRoutes, FuwariNavGraph
│   ├── screens/                  # splash (+ onboarding), auth, path (+ switcher & dojo shop), aksara (+ multi-lang labs), leaderboard, practice, deck, jft, story, profile, lesson, about
│   └── theme/                    # Color (Sumi-Indigo), Theme (fontScale & highContrast), Type
└── widget/                       # FuwariStreakWidgetProvider (Home Screen Widget)
```

## 4. Database Lokal (`FuwariDatabase`)

Database Room bernama `fuwari_offline.db` (versi `2` dengan `MIGRATION_1_2` eksplisit, `exportSchema = true`) terdiri dari 9 entity:
1. `UnitEntity` — Unit kurikulum JLPT.
2. `LessonEntity` — Pelajaran di dalam unit.
3. `ExerciseEntity` — Soal latihan per pelajaran.
4. `KanjiEntity` — Data 2.393 Kanji (100% Jōyō + ekstra JLPT) & 92 Kana beserta path SVG KanjiVG.
5. `KanjiFtsEntity` — Tabel Full-Text Search untuk pencarian kanji cepat.
6. `UserProgressEntity` — XP, streak, hearts, JLPT aktif, daftar pelajaran selesai/legendary.
7. `CardMasteryEntity` — Status SRS SM-2 per kartu (`intervalDays`, `easeFactor`, `repetitions`, `nextReviewEpochDay`, `lastScore`).
8. `MistakeEntity` — Catatan kesalahan untuk sesi latihan ulang.
9. `DailyActivityEntity` — Log aktivitas belajar harian untuk kalender *heatmap* 12 minggu.

## 5. Aset Offline (`app/src/main/assets/`)

- **Kurikulum Multi-Bahasa (`curriculum/`):**
  - Bahasa Jepang (JLPT N5–N1, mendukung mode EN & ID): `n5_curriculum.json` hingga `n1_curriculum.json` (47 Unit, 143 Pelajaran, 871 Soal).
  - Bahasa Inggris (CEFR A1–B1): `en_a1_curriculum.json`, `en_a2_curriculum.json`, `en_b1_curriculum.json` (18 Unit, 54 Pelajaran, 324 Soal).
  - Basa Jawa (*Ngoko, Krama, Aksara*): `jv_ngoko_curriculum.json`, `jv_krama_curriculum.json`, `jv_aksara_curriculum.json` (18 Unit, 54 Pelajaran, 324 Soal).
  - Bahasa Korea (*Hangul, TOPIK I & II*): `ko_hangul_curriculum.json`, `ko_topik1_curriculum.json`, `ko_topik2_curriculum.json` (18 Unit, 54 Pelajaran, 324 Soal).
- **Kanji & Goresan Kana (`kanji/`):** `kanji_n5.json` hingga `kanji_n1.json` (2.393 Kanji = 100% Jōyō + ekstra JLPT), serta `kana_strokes.json` (92 Kana, 100% KanjiVG SVG).
- **JFT-SSW & Cerita Rakyat:** `jft_ssw/jft_ssw_pack.json` dan `stories/folktales_pack.json`.

## 6. Algoritma Spaced Repetition (`Sm2SrsCalculator`)

Menggunakan algoritma SuperMemo-2 (SM-2) dengan skala kualitas `0` (Again), `3` (Hard), `4` (Good), dan `5` (Easy):
- `easeFactor` awal `2.5f` dengan batas bawah `1.3f`.
- Jika `quality < 3`: `repetitions` di-reset ke `0` dan `intervalDays = 1`.
- Jika `quality >= 3`: pengulangan ke-1 = `1` hari, ke-2 = `6` hari, selanjutnya `round(prevInterval * newEase)`.

## 7. Backup & Restore Lokal (`LocalBackupDto`)

Ekspor dan impor progres pengguna dalam format JSON (`schemaVersion = 2`, terisolasi per `accountId`) mencakup profil (`displayName`, `avatarColorHex`), `currentJlpt`, `totalXp`, `streakDays`, `hearts`, `completedLessonIds`, `legendaryLessonIds`, `streakHistoryEpochDays`, `bookmarkedKanjiIds`, dan `cardMasteries`.

## 8. Navigasi (`FuwariRoutes`)

- `splash` / `welcome` / `auth` — Alur onboarding 3-tahap (Animated Splash → Social Status `FREE`/`ZEN`/`FREEZE` → Welcome Course Picker → Login/Register).
- `tab_path` — Jalur belajar *Tobi-ishi* (飛び石), Top Course Dropdown, & Placement Test.
- `tab_aksara` — Lab Multi-Aksara dinamis (*Japanese Script Lab*, *Javanese Hanacaraka Lab*, *Korean Hangul Lab*, *English Phonetics Lab*).
- `tab_leaderboard` — Healthy Dojo Leaderboard (8 *Fuwari Dojo Crests*, cap 150 XP/hari, tanpa degradasi).
- `tab_practice` — Dojo Latihan, SRS SM-2, Listening/Dikte, & bank evaluasi kesalahan.
- `tab_profile` — Profil, progres jalur kursus aktif, *heatmap* 12 minggu, backup/restore lokal, & Settings (tanpa toggle bahasa manual; otomatis mengikuti kursus aktif).
- Layar Penuh (tanpa bottom nav): `course_catalog`, `dojo_shop`, `custom_decks`, `jft_ssw`, `stories`, `lesson/{lessonId}?refill={refill}`, `about`, & `licenses`.

> Lihat juga [prompts/Gemini.MD](./prompts/Gemini.MD) untuk aturan arsitektur & pedoman kontribusi proyek.
- `lesson/{lessonId}?refill={refill}` — Layar sesi pelajaran interaktif dan refill hearts.
