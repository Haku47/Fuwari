# Changelog

Semua perubahan penting pada proyek **Fuwari** dicatat di dokumen ini mengikuti format [Keep a Changelog](https://keepachangelog.com/id/1.1.0/) dan [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Planned
- Roleplay Dialog Situasional, Shadowing Lokal & Visualisasi Mora (`v1.7.0`).

---

## [1.6.0] - 2026-12-25

### Added
- **Mesin & Drill Konjugasi Interaktif (`JapaneseConjugationEngine` & `ConjugationDrillScreen`):** Latihan refleks 9 bentuk konjugasi (*Masu, Te, Ta, Nai, Potential, Passive, Causative, Volitional, Conditional -ba*) untuk kata kerja *Ichidan*, *Godan*, *Irregular (する/来る)*, serta kata sifat *i/na*, lengkap dengan penjelasan aturan instan dan **Mode Time Attack 60 Detik** (maupun *Calm Untimed*).
- **Keigo Lab (`KeigoLabScreen` & `keigo_lab_pack.json`):** Perbandingan lengkap 12 kata kerja inti dunia kerja Jepang dalam bentuk *Teineigo* (Sopan), *Sonkeigo* (Hormat), & *Kenjougo* (Merendah), lengkap dengan contoh kalimat, audio TTS/Offline Pack, dan simpan 1-ketuk ke *Custom Deck*.
- **Unit Test Baru:** Penambahan `JapaneseConjugationEngineTest` & validasi `keigoLabPackParsesCleanly()` di `AssetIntegrityTest`.
- **8 Ekspresi Maskot Fuwa (`FuwaMascot` — Pure Compose Canvas):** Menambahkan 4 ekspresi baru (*`PROUD`* dengan mahkota emas, *`SLEEPY`* dengan huruf `Z`, *`EXCITED`* mata bintang berlian, dan *`LOVE`* mata hati) melengkapi 4 ekspresi awal (`HAPPY`, `CHEERING`, `THINKING`, `SAD`) tanpa tambahan ukuran aset PNG — tampil reaktif sesuai progres tiap bab di `LearningPathScreen`.
- **Ekspansi Kurikulum Multi-Bahasa (`seed v3`):** Memperluas seluruh 9 track **English (CEFR A1–B1)**, **Basa Jawa (Ngoko, Krama, Aksara)**, dan **Korean (Hangul, TOPIK I & II)** dari 6 menjadi **9 Unit per track** (+27 Unit, +81 Pelajaran, +486 Soal). Total keseluruhan kini mencapai **128 Unit, 386 Pelajaran, & 2.329 Soal** offline di seluruh 5 kursus.

---

## [1.5.0] - 2026-12-25

### Added
- **Kamus Offline Terpadu (`DictionaryScreen` & `core_dictionary.json`):** **2.274 entri kosakata** Jepang–Inggris–Indonesia (dari seluruh 2.709 *compounds* Kanji N5–N1, 60 pola Bunpou, JFT/SSW, Cerita Rakyat, serta kata kerja/sifat inti) lengkap dengan *Romaji*, *Pitch Accent*, kelas kata (*Ichidan/Godan*, *i/na-Adj*, *Noun*, *Particle*, *Expression*), jumlah goresan, radikal, kalimat contoh, audio TTS/Offline Pack, dan simpan 1-ketuk ke *Custom Deck*.
- **Room Database v3 (`MIGRATION_2_3`) & FTS4 Sync Triggers:** Penambahan tabel `dictionary_entries`, `dictionary_fts`, serta 4 *content sync trigger* otomatis tanpa `fallbackToDestructiveMigration()` (skema v3 diekspor di `app/schemas/`).
- **Ekspansi Lengkap Kanji Jepang — 6.669 Kanji + 92 Kana (`seed v9`):**
  - **100% Jōyō (`2.140/2.140`)** + **100% Jinmeiyō (`864/864` — `kanji_extra.json`)** + **100% Heisig RTK (`3.034/3.034` — `kanji_hyogai.json`)** + **3.351 Kanji JIS X 0208 Level 1+2 (`kanji_jis.json`, 98,5% bermakna KANJIDIC)** dengan **100% goresan asli KanjiVG SVG** (`6.761` total karakter offline), lengkap dengan filter **`EXTRA`**, **`HYOGAI`**, & **`JIS`** di `AksaraScreen`.
- **Validasi Aset & Atribusi Lisensi:** Penambahan `offlineDictionaryPackParsesCleanly()` di `AssetIntegrityTest`, validasi `kanji_extra.json` (`>= 3.000 Kanji`), serta atribusi JMdict/Tatoeba di `OpenSourceLicensesScreen`.

---

## [1.4.5] - 2026-12-17

### Added
- **Bank Referensi Tata Bahasa (`BunpouScreen` & `bunpou_pack.json`):** **60 pola tata bahasa & partikel inti lengkap** (14 Partikel inti + 10 pola N5, 10 pola N4, 10 pola N3, 8 pola N2, & 8 pola N1) lengkap dengan aturan sambungan, catatan kontras (`は vs が`, `に vs で`, `について vs にとって`, dll.), contoh kalimat ber-Furigana, pemutar audio, pencarian, dan simpan 1-ketuk ke *Custom Deck*.
- **Simulasi Mini-Moshi (`MiniMoshiScreen` & `MiniMoshiViewModel`):** Ujian kilat berwaktu 5 menit (10 soal acak, target lulus ≥ 70%, tanpa penalti *Hearts*) untuk seluruh 5 kursus, lengkap dengan opsi **Reading & Vocabulary Only** khusus *Deaf-Friendly Mode* dan ulasan jawaban terlewat.
- **Infrastruktur Audio Native Offline Opsional (`OfflineAudioPlayer`):** Mendukung paket audio lokal `.ogg/.mp3` di `filesDir/audio_packs/` dengan fallback mulus ke Android TTS tanpa membengkakkan ukuran APK dasar.
- **Validasi Integritas Aset (`AssetIntegrityTest`):** Penambahan unit test `bunpouReferencePackParsesCleanly()`.

---

## [1.4.0] - 2026-12-12

### Added
- **Multi-Language Course Switcher (5 Kursus Offline):** Pemisahan penuh **Japanese (from English — 100% EN tanpa kebocoran Bahasa Indonesia)** dan **Japanese (from Indonesian — 100% ID lengkap di soal, Kana Lab, Stories, & JFT/SSW)**, ditambah **English (CEFR A1–B1)**, **Basa Jawa (Ngoko, Krama Inggil & Aksara Jawa)**, dan **Korean (Hangul, TOPIK I & TOPIK II)** — total **101 Unit, 305 Pelajaran, & 1.843 Soal** offline!
- **Top Slide-Down Course Switcher & Full-Screen Course Catalog (`CourseSwitcherOverlay.kt`):** Panel dropdown langsung di bawah `FuwariTopStatsBar` lengkap dengan sub-flag bahasa pengantar, kartu skor kursus, jalur spesial offline, serta route layar penuh `COURSE_CATALOG` tanpa navigasi bawah.
- **Bahasa Korea Offline (`ko_hangul`, `ko_topik1`, `ko_topik2` + `KoreanHangulLabScreen`):** 18 unit, 54 pelajaran, 324 soal, Lab Hangul (19 Konsonan, 15 Vokal, & Frasa TOPIK), bendera Taegeukgi (`ic_flag_kr`), ikon tab bawah `한` (`ic_nav_kr_lab`), serta validasi otomatis di `AssetIntegrityTest`.
- **Remake Healthy Dojo Leaderboard (8 Custom Fuwari Dojo Crests):** Carousel lencana horizontal (*Shiro → Sakura → Seiji → Fuji → Akane → Kitsune → Murasaki → Sumi Master*), baris anggota lega dengan medali Top 3, bendera kursus (`JP`/`EN`/`JV`/`KR`), anti-farming cap 150 XP/hari, dan 1-tap ❤️.
- **Open-Source Fuwari Dojo Shop (`DojoShopDialog.kt` & route `DOJO_SHOP`):** Akses lewat tap 💎 XP di Top Bar berisi Hero Open-Source, Peti Harian (*Early Bird* & *Night Owl*), status gratis **Freeze Shield**, *power-ups* `0 💎`, dan penukaran kode komunitas offline.
- **Alur Onboarding 3-Tahap (`MainActivity.kt` & `OnboardingFlowScreens.kt`):** Animated Splash Screen → Social Status Screen (`FREE` / `ZEN` / `FREEZE ×N`) → Welcome Course Picker sebelum Login/Register.
- **Pedoman Proyek & Aturan AI (`docs/prompts/Gemini.MD`):** Dokumentasi standar arsitektur offline-first, isolasi multi-bahasa, konsistensi UI Sumi-Indigo, Room migration, dan pengujian proyek.

### Changed
- **Bahasa Antarmuka Dinamis per Kursus:** Menghapus saklar manual *Interface Language* di Settings — seluruh antarmuka kini otomatis mengikuti bahasa pengantar kursus aktif (`LearningCourse.isIndonesianUi`).
- **Konsistensi UI & Perbaikan Lintas Layar:** Eliminasi *flash* `Script Lab` saat berpindah tab (`SharingStarted.Eagerly` + sinkronisasi `activeCourse` di `FuwariNavGraph`), penyeragaman tinggi tombol *PairMatching* (`62.dp`), *SentenceBuilder* (`48.dp`), dan *MultipleChoice* (`56.dp`) di `LessonScreen`, serta penyelarasan posisi maskot awan di jalur *Tobi-ishi* (`LearningPathScreen`).

---

## [1.3.5] - 2026-12-12

### Added
- **Healthy Dojo Leaderboard (`LeaderboardScreen` & tab baru di Bottom Navigation):** Papan kehormatan komunitas sehat sejajar di navigasi bawah (`Learn | Kana | Practice | Rank | Profile`) dengan **Honor Roll Konsistensi Mingguan**, batas skor **150 XP/hari** (anti-*farming*), tanpa zona degradasi, tombol apresiasi positif **`お疲れ様!`**, serta salin **Weekly Dojo Card**.
- **Freeze Domination (Open-Source Streak Shield):** Menggantikan tombol JLPT kiri atas di `FuwariTopStatsBar` dengan pill **Freeze Shield** gratis & tanpa paywall yang otomatis aktif saat bertahan **≥ 5 hari** dan melindungi 1 hari terlewat secara tenang di `StreakAndXpEngine`.

---

## [1.3.0] - 2026-12-12

### Added
- **Graded Reading & Story Telling (`StoryScreen` & `folktales_pack.json`):** 4 cerita rakyat Jepang bertingkat N5–N3 (*Momotaro*, *Kaguyahime*, *Urashimatarou*, *Tsuru no Ongaeshi*) dengan toggle Furigana & terjemahan (EN/ID) serta tombol TTS per paragraf.
- **Tap-to-Lookup Kosakata:** Ketuk kata pada paragraf untuk melihat bacaan, kontur *Pitch Accent*, arti, TTS, dan simpan 1-ketuk ke **Custom Flashcard Deck**.
- **Mini-Kuis Pemahaman (*Dokkai*):** Soal pemahaman bacaan di akhir setiap cerita.

### Changed
- **Redesign Learn Menu (`LearningPathScreen`) ke Gaya Japanese Chapter Scroll:** Merombak tampilan *zig-zag stepping stones* menjadi kartu bab bergaya Jepang (`第1章`, `第2章`, ...) dengan *Quick JLPT Bar* (`N5`–`N1`), kartu **Continue Study**, *progress bar* per bab, dan daftar pelajaran vertikal yang konsisten.
- **Grid Bento 2×3 Seragam di `PracticeScreen` & Tombol `CustomDeckScreen`:** Menyeragamkan tinggi ke-6 kartu Dojo (`164.dp`) dalam 3 baris 2 kolom serta menyamakan tinggi tombol `Import JSON/CSV` dan `Export JSON` (`46.dp`).

---

## [1.2.0] - 2026-12-12

### Added
- **Persiapan JFT-Basic A2 (`JftSswScreen` & `jft_ssw_pack.json`):** Modul frasa kehidupan sehari-hari dan komunikasi kerja (*Hou-Ren-Sou*) lengkap dengan TTS & kuis pemahaman.
- **Kosakata Kejuruan SSW (*Tokutei Ginou*):** 6 bidang kerja (*Kaigo*, *Pengolahan Makanan*, *Perhotelan*, *Restoran*, *Pertanian*, *Konstruksi & Otomotif*) lengkap dengan *Pitch Accent*, TTS, dan simpan cepat ke Dek Pribadi.
- **Simulasi Wawancara Kerja (*Mensetsu*):** Pertanyaan wawancara kerja Jepang (*Jikoshoukai*, motivasi, kelebihan, menangani kesalahan) dengan pemutar TTS, contoh jawaban *Keigo*, dan penyimpanan catatan jawaban pribadi 100% offline.

---

## [1.1.0] - 2026-12-12

### Added
- **Custom Flashcard Deck (`CustomDeckScreen` & `CustomDeckRepository`):** Membuat dan menghapus dek pribadi secara 100% offline, menambah/menghapus kartu, sesi belajar *flip-card* dengan TTS, ekspor ke JSON, impor dari JSON maupun **CSV/TSV (ekspor Anki)**, serta tombol simpan cepat (`Save to Custom Deck`) dari `KanjiDetailSheet`.
- **Indikator Pitch Accent (`PitchAccentAnalyzer` & `PitchAccentBadge`):** Visualisasi kontur nada per mora (*Heiban / 平板*, *Atamadaka / 頭高*, *Nakadaka / 中高*, *Odaka / 尾高*) pada kata majemuk (*compounds*) di `KanjiDetailSheet` dan kartu dek pribadi.
- **Quick Toggle Furigana & Romaji di `LessonScreen`:** Saklar cepat **`ふりがな ON/OFF`** dan **`Romaji ON/OFF`** langsung di layar sesi pelajaran tanpa perlu kembali ke Settings.
- **Unit Test Baru:** Penambahan `CustomDeckParserTest` dan `PitchAccentAnalyzerTest`.

---

## [1.0.9] - 2026-12-11

### Added
- **Single Source of Truth Versi:** Mengaktifkan `buildConfig = true` dan menghubungkan `AboutScreen` langsung ke `BuildConfig.VERSION_NAME` (tanpa label versi *hardcoded*).
- **Kustomisasi Tampilan & Aksesibilitas:** Pengaturan skala font aksara Jepang (`Normal / Besar / XL`) via `LocalDensity` serta **Mode Kontras Tinggi** di `FuwariTheme` & `ProfileScreen`.
- **CI/CD GitHub Actions:** Penambahan workflow `.github/workflows/android-ci.yml` untuk menjalankan `testDebugUnitTest` dan `assembleDebug` secara otomatis pada setiap push/PR.
- **Pelengkapan Kurikulum JLPT Unit 1–9 (N5–N1, `curriculum seed v3`):** Seluruh Unit 1–9 pada setiap level (`N5`–`N1`) kini memiliki minimal **3 pelajaran lengkap** (total **47 Unit, 143 Pelajaran, 871 Soal**) dengan minimal **6 variasi soal per pelajaran** termasuk latihan menulis goresan (`KanjiOrKanaWriting`) berbasis path SVG KanjiVG asli.
- **100% Jōyō Kanji Resmi Jepang (`kanji seed v6`):** Penambahan **163 Jōyō Kanji** yang sebelumnya belum tercakup (total kini **2.393 Kanji** + **92 Kana** = **2.485 karakter**), seluruhnya dilengkapi path SVG goresan asli dari **KanjiVG**.
- **Adaptive Icon Sumi-Indigo:** Pembaruan ikon aplikasi (`@mipmap/ic_launcher` & `@mipmap/ic_launcher_round`) dengan tetap mempertahankan bentuk awan Fuwa dan mengganti warna ke palet **Sumi-Indigo** agar kontras dan jelas di home screen.

### Fixed
- **Konsistensi Bahasa Default (English):** Menyamakan state awal seluruh ViewModel (`Auth`, `LearningPath`, `Aksara`, `Practice`, `Lesson`, `Profile`), notifikasi pengingat, dan label **JLPT Track** agar konsisten berbahasa Inggris secara default saat pertama dibuka maupun relaunch, serta otomatis mengikuti pilihan bahasa di Settings.

---

## [1.0.8] - 2026-12-11

### Added
- **Pengingat Belajar Harian Offline:** Penjadwalan notifikasi lokal menggunakan `AlarmManager` (`StudyReminderScheduler` & `StudyReminderReceiver`) dengan pengaturan saklar & pilihan jam (`08:00`, `19:00`, `20:00`, `21:00`) di `ProfileScreen` serta dukungan izin `POST_NOTIFICATIONS` Android 13+.
- **Home Screen Widget Sumi-Indigo (`FuwariStreakWidgetProvider`):** Widget layar utama Android yang menampilkan badge JLPT aktif, streak harian, total XP, dan jumlah kartu SRS jatuh tempo.

---

## [1.0.7] - 2026-12-11

### Added
- **Room Migration Eksplisit (`FuwariDatabase` v1 → v2):** Penggantian `fallbackToDestructiveMigration()` menjadi `MIGRATION_1_2` eksplisit dengan penambahan tabel `daily_activity` (`DailyActivityEntity`).
- **Kalender Heatmap Aktivitas (12 Minggu):** Visualisasi 84 hari aktivitas belajar harian pada tab Ringkasan di `ProfileScreen`.
- **Backup Multi-Akun (`LocalBackupDto` v2):** Penambahan metadata `accountId` dan `schemaVersion = 2` (tetap kompatibel mundur dengan backup v1).

---

## [1.0.6] - 2026-12-11

### Added
- **Mode Listening / Dikte di `PracticeScreen`:** Dialog latihan dengar 4 pilihan dengan tombol putar normal & pelan, yang otomatis beradaptasi menjadi **Kuis Bacaan Visual** saat *Deaf-Friendly Mode* aktif.
- **Filter Sesi Latihan & Kontrol Cepat TTS:** Chip filter sesi (`Semua`, `Evaluasi`, `N5`–`N1`) serta pengatur cepat kecepatan bicara TTS (`0.75x`, `1.0x`, `1.25x`) di `PracticeScreen`.

---

## [1.0.5] - 2026-12-11

### Changed
- **Filter Tab & Level JLPT pada Pencarian FTS:** Hasil pencarian Room FTS di `AksaraViewModel` kini otomatis mengikuti tab aktif (`Hiragana` / `Katakana` / `Kanji`) dan filter level JLPT yang dipilih.

---

## [1.0.4] - 2026-12-11

### Added
- **Sensitivitas Validasi Goresan (`StrokeSensitivity`):** Opsi `Ketat`, `Normal`, dan `Santai` pada `StrokeValidator`, `UserPreferencesRepository`, `FuwariStrokeCanvas`, dan `ProfileScreen`.
- **Umpan Balik Haptik Kanvas Goresan:** Getaran haptik halus di `FuwariStrokeCanvas` untuk goresan benar, salah, maupun saat karakter selesai ditulis.
- **Data Stroke Order KanjiVG 100% Lengkap (`seed v5`):** Penambahan path SVG goresan asli dari **KanjiVG** (`r20260714`, CC BY-SA 3.0) untuk seluruh **92 Kana** dan **2.230 Kanji JLPT N5–N1** (`0` kosong) beserta atribusi di `OpenSourceLicensesScreen` & `README.md`.
- **Unit Test Goresan & Integritas Aset:** Penambahan `StrokeValidatorTest` dan `AssetIntegrityTest` (memvalidasi seluruh file JSON kurikulum N5–N1, 92 Kana, 2.230 Kanji, kelengkapan 100% `strokePathsSvg`, serta referensi `targetKanji`).

---

## [1.0.3] - 2026-12-02

### Added
- **Ekspansi Kurikulum JLPT N3, N2 & N1 (`seed v2`):** Penambahan konten kurikulum penuh masing-masing 26 pelajaran untuk N3, N2, dan N1 (total **47 Unit & 134 Pelajaran** untuk N5–N1).
- **Layar Tentang (`AboutScreen`) & Transparansi Kode:**
  - Kartu identitas aplikasi, info versi dengan tombol salin cepat, dan dialog **What's New**.
  - **Source Code Transparency:** Task Gradle `generateSourceTransparency` yang menghitung jumlah baris & file Kotlin serta total proyek secara dinamis saat *build time*.
  - **`OpenSourceLicensesScreen`:** Daftar lisensi open-source termasuk atribusi dataset **EDRDG**.
- **Peningkatan TTS di Lab Aksara:** Prompt instalasi data suara bahasa Jepang (`ja-JP`) jika belum terpasang di perangkat, serta tombol speaker per bacaan (*Onyomi* & *Kunyomi*) di `KanjiDetailSheet`.
- **Filter Bookmark di `AksaraScreen`:** Penyaringan cepat karakter yang ditandai (*bookmarked*) dan default filter level N5.

### Changed
- **Redesign `PracticeScreen`:** Pembaruan tampilan ruang latihan ke gaya **Sumi-Indigo Dojo**.
- **Redesign `AksaraScreen`:** Perombakan tata letak Lab Aksara dengan fokus keterbacaan dan navigasi filter.
- **Copywriting Autentikasi Lokal:** Pembaruan teks UI yang sebelumnya menyebut *zero-login* menjadi pesan **Local Community Auth** (akun lokal + mode tamu).

### Fixed
- **TopBar Transparan saat Scroll:** Menjadikan `topBar` di `PracticeScreen` dan `ProfileScreen` bersifat *opaque* dan tersemat (*pinned*) agar konten tidak tumpang tindih di bawah *status bar*.

### Performance
- **Optimasi `LazyVerticalGrid` di `AksaraScreen`:** Pengoptimalan rendering tile karakter agar tetap mulus saat menampung 2.225 Kanji dan 92 Kana.

---

## [1.0.2] - 2026-12-02

### Added
- **Ekspansi Kurikulum JLPT N5 & N4:** Perluasan `n5_curriculum.json` dan `n4_curriculum.json` menjadi masing-masing 28 pelajaran dengan mekanisme *seed versioning*.
- **Dataset Penuh 2.225 Kanji JLPT N5–N1 (`seed v3` → `seed v4`):** Perluasan bertahap dari 580 → 953 → **2.225 Kanji** lengkap dengan atribusi **EDRDG**.
- **Autentikasi Lokal & Mode Tamu (`AuthScreen` & `AuthRepository`):**
  - Alur hybrid **Masuk (Login)**, **Daftar (Register)**, **Lupa Password**, **Mode Tamu (Guest Mode)**, dan **Keluar (Logout)** sepenuhnya offline.
  - Hashing kata sandi lokal teruji dengan `PasswordHasherTest`.

### Changed
- **Redesign `ProfileScreen`:** Penambahan *unified stats strip* serta pemisahan konten menjadi tab **Overview** dan **Settings**.

### Fixed
- **Akurasi JLPT Tracker & Isolasi Progres:** Perhitungan progres JLPT tracker berbasis data nyata serta isolasi/reset progres secara aman untuk setiap akun lokal dan mode tamu.

---

## [1.0.1] - 2026-12-02

### Added
- **Seed Versioning Eksplisit:** Penggantian pengecekan seed berbasis jumlah baris di repository menjadi versi seed eksplisit via `DataStore` agar pembaruan aset JSON selalu terpicu dengan aman.
- **Unit Test Inti:** Penambahan unit test untuk `Sm2SrsCalculatorTest`, `StreakAndXpEngineTest`, dan `PlacementTestEngineTest`.
- **Dataset 580 Kanji JLPT N5–N1:** Ekspansi awal daftar Kanji lintas level N5–N1.
- **Mode Ramah Tunarungu (*Deaf-Friendly Mode*):** Preferensi tanpa audio di `UserPreferencesRepository` & `ProfileScreen`, konversi otomatis soal audio `KanaOrKanjiListen` ke tampilan visual, serta umpan balik visual & haptik di sesi belajar.
- **Tema Gelap Sumi-Indigo:** Palet tema gelap khusus yang terinspirasi tinta *sumi* dan nila Jepang.

---

## [1.0.0] - 2026-11-30

### Added
- Rilis awal aplikasi **Fuwari** (`io.github.haku47.fuwari`), aplikasi belajar bahasa Jepang 100% offline-first.
- **Kurikulum JLPT N5–N1:** Data unit, pelajaran, dan latihan offline di `app/src/main/assets/curriculum/`.
- **Aksara & Kanji:** Data Kanji N5–N1, Kana strokes, pencarian cepat berbasis Room FTS (`KanjiFtsEntity`), detail kanji (`KanjiDetailSheet`), dan kanvas latihan goresan (`FuwariStrokeCanvas` + `StrokeValidator`).
- **Spaced Repetition (SM-2):** Penjadwalan ulasan kartu dengan `Sm2SrsCalculator` dan mode latihan (`PracticeScreen`).
- **Gamifikasi Offline:** Sistem XP, streak harian, hearts, mode legendary, serta `PlacementTestEngine`.
- **Text-to-Speech (TTS):** Pengucapan bahasa Jepang menggunakan `JapaneseTtsManager`.
- **Backup & Restore Lokal:** Ekspor dan impor progres pengguna ke/dari JSON melalui `LocalBackupDto`.
- **Dokumentasi & Git:** Penambahan folder `docs/` (`README.md`, `implementation.md`, `future-plan.md`, `changelog.md`, `help.md`) serta inisialisasi repositori Git dengan `.gitignore`.
