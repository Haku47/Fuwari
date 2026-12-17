# Gemini.MD — Fuwari Engineering & AI Assistant Rules

Dokumen ini adalah pedoman resmi (*source of truth*) yang **wajib dipatuhi** oleh kontributor maupun asisten AI (Gemini / Antigravity) saat mengembangkan, memodifikasi, atau merilis fitur baru pada proyek **Fuwari** (`io.github.haku47.fuwari`).

---

## 1. Manifesto Produk (Offline-First, Open-Source & Komunitas Sehat)

1. **100% Offline-First:**
   - **Dilarang** menambahkan izin `android.permission.INTERNET` di `AndroidManifest.xml`.
   - Seluruh kurikulum, kamus aksara, latihan, progres, backup, dan pengingat wajib berjalan 100% lokal di perangkat (Room + DataStore + aset JSON).
2. **Zero Paywall & Zero Ads:**
   - Tidak boleh ada fitur berbayar, langganan, pembatasan nyawa berbasis iklan, atau tombol beli XP/gem dengan uang sungguhan.
   - Fitur seperti **Freeze Domination Shield** (didapat gratis tiap 5 hari streak, maks 3), **Dojo Shop** (peti harian & *power-up* `0 💎`), dan **Zen Mode** harus selalu gratis selamanya.
3. **Komunitas Sehat (Anti-Toksik):**
   - **Leaderboard (`LeaderboardScreen`):** Wajib menerapkan **anti-farming cap (`150 XP/hari`)**, **Zero Demotion** (tidak ada zona degradasi/hukuman turun liga), dan interaksi positif 1-ketuk (tanpa kolom komentar toksik).
4. **Transparansi Lisensi Open-Source:**
   - Setiap penambahan dataset bahasa, fonetik, aksara, atau library baru **wajib** mencantumkan atribusi resmi di `OpenSourceLicensesScreen.kt` dan `README.md`.

---

## 2. Aturan Arsitektur Multi-Bahasa (5 Kursus Aktif)

Fuwari saat ini mendukung 5 kursus di `LearningCourse` (`UserPreferencesRepository.kt`):
- `JAPANESE` (`JP` — *Japanese from English*, JLPT N5–N1)
- `JAPANESE_ID` (`JP` — *Japanese from Indonesian*, JLPT N5–N1)
- `ENGLISH` (`EN` — *English from Indonesian*, CEFR A1–B1)
- `JAVANESE` (`JV` — *Javanese from Indonesian*, Ngoko / Krama / Aksara Jawa)
- `KOREAN` (`KR` — *Korean from Indonesian*, Hangul / TOPIK I / TOPIK II)

### Aturan Ketat Multi-Bahasa:
1. **Isolasi Bahasa Penuh (`JAPANESE` vs `JAPANESE_ID`):**
   - Pada kursus `JAPANESE` (*from English*), **dilarang ada kebocoran Bahasa Indonesia** di UI, prompt, opsi jawaban, pasangan kata (*PairMatching*), guidebook, Kana/Kanji Lab, Stories, maupun JFT/SSW.
   - Pada `n1..n5_curriculum.json`, jawaban bilingual menggunakan format `"English / Indonesian"` dan dipotong otomatis oleh `CurriculumRepository.resolveBilingual(...)` sesuai kursus aktif.
2. **Bahasa Antarmuka 100% Dinamis (`LearningCourse.isIndonesianUi`):**
   - **Jangan** menambahkan kembali saklar manual *Interface Language* di Settings (`ProfileScreen.kt`).
   - Seluruh layar & ViewModel wajib menentukan `isIndonesian = prefs.activeCourse.isIndonesianUi` (`false` untuk `JAPANESE`, `true` untuk kursus dari Bahasa Indonesia).
3. **Anti-Flash Saat Berpindah Tab:**
   - ViewModel tab utama (`AksaraViewModel`, `PracticeViewModel`, `ProfileViewModel`, `LeaderboardViewModel`) wajib menggunakan `SharingStarted.Eagerly` **dan** disinkronkan langsung dengan `pathState.activeCourse` & `pathState.isIndonesian` di `FuwariNavGraph.kt`.
4. **Checklist Wajib Saat Menambah Kursus Bahasa Baru:**
   - Minimal 3 track JSON di `app/src/main/assets/curriculum/` (masing-masing ≥ 6 unit, ≥ 3 pelajaran/unit, ≥ 6 variasi soal/pelajaran).
   - Ikon bendera (`ic_flag_*.xml`) + ikon tab bawah Lab (`ic_nav_*_lab.xml`) + layar Script/Phrase Lab khusus di `MultiLanguageScriptLabs.kt`.
   - Daftarkan versi seed di `CurriculumRepository.targetSeedVersion(...)`, validasi otomatis di `AssetIntegrityTest.kt`, dan atribusi di `OpenSourceLicensesScreen.kt`.

---

## 3. Aturan UI / UX & Sistem Desain (Sumi-Indigo)

1. **Identitas Visual Orisinal:**
   - Pertahankan tema gelap **Sumi-Indigo** (`#0F111A` / `#181B29`), maskot **Awan Fuwari**, jalur batu taman **Tobi-ishi (飛び石)**, dan 8 lencana vektor custom **Fuwari Dojo Crests** (hindari menyalin aset atau piala generik aplikasi lain).
2. **Konsistensi Ukuran Bento & Tombol:**
   - `PracticeScreen` Bento Tiles: tinggi seragam `164.dp`.
   - `CustomDeckScreen` tombol aksi (`Import JSON/CSV` & `Export JSON`): tinggi seragam `46.dp`.
   - `LessonScreen`:
     - `PairMatching`: wajib memakai baris berpasangan (`Row`) dengan tinggi seragam `62.dp` dan tipografi identik kiri–kanan.
     - `SentenceBuilder`: chip kata tinggi seragam `48.dp`, `widthIn(min = 96.dp)`.
     - `MultipleChoice`: tinggi minimal seragam `56.dp`.
3. **Layar Penuh & Android 15 Edge-to-Edge (`WindowInsets`):**
   - Layar penuh (seperti `CourseCatalog`, `DojoShop`, `About`, `Licenses`, `Stories`, `JftSsw`, `Lesson`) **wajib** didaftarkan sebagai route di `FuwariRoutes` & `FuwariNavGraph` — **jangan** dibungkus `Dialog(...)` karena Android 15 edge-to-edge tidak melaporkan `WindowInsets.navigationBars` secara konsisten di dalam `Dialog`.
   - Tab bawah hanya tampil untuk 5 route utama (`PATH`, `AKSARA`, `LEADERBOARD`, `PRACTICE`, `PROFILE`).
4. **Aksesibilitas (*Deaf-Friendly Mode*):**
   - Semua soal audio wajib memiliki fallback visual + umpan balik haptik saat *Deaf-Friendly Mode* aktif, tanpa mengurangi XP atau Hearts.

---

## 4. Aturan Database, Build & Pengujian

1. **Room Migration & Seed Versioning:**
   - **Dilarang** menggunakan `fallbackToDestructiveMigration()` di `FuwariDatabase`. Setiap perubahan skema wajib menambah versi DB + `Migration` eksplisit + ekspor skema di `app/schemas/`.
   - Setiap perubahan isi file JSON di `assets/curriculum/` atau `assets/kanji/` **wajib** menaikkan angka versi di `CurriculumRepository.targetSeedVersion` atau `KanjiRepository` agar perangkat pengguna otomatis memperbarui data lokal.
2. **Build & Unit Test Wajib Sebelum Selesai:**
   - Di Windows PowerShell 5.1, gunakan `;` (bukan `&&`) dan pastikan `ANDROID_HOME` terset:
     ```powershell
     $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"; .\gradlew.bat testDebugUnitTest assembleDebug
     ```
   - Semua unit test (`Sm2SrsCalculatorTest`, `StreakAndXpEngineTest`, `PlacementTestEngineTest`, `PasswordHasherTest`, `StrokeValidatorTest`, `CustomDeckParserTest`, `PitchAccentAnalyzerTest`, `AssetIntegrityTest`) **wajib lulus 100%** sebelum instalasi APK atau commit.

---

## 5. Dokumentasi & Git Hygiene

1. Setiap perubahan fitur besar, kursus baru, atau rilis versi **wajib** memperbarui seluruh dokumentasi terkait:
   - `README.md`
   - `docs/README.md`
   - `docs/changelog.md`
   - `docs/future-plan.md`
   - `docs/implementation.md`
   - `docs/help.md`
2. Jangan menjalankan `git commit` atau `git push` tanpa permintaan eksplisit dari pengguna.
