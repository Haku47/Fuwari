# Future Plan & Roadmap

Rencana pengembangan bertahap **Fuwari** dari **v1.0.1** hingga **v1.0.9** (fase stabilisasi & kelengkapan fitur inti) serta peta jalan jangka panjang **v1.1.0 – v2.0.0**.

---

## Milestone v1.0.1 – v1.0.9

### v1.0.1 — Stabilitas Seed, Mode Ramah Tunarungu & Unit Test Inti
- [x] **Gradle Wrapper (`gradlew` / `gradlew.bat`):** Menambahkan Gradle Wrapper ke repositori agar proyek dapat di-build langsung melalui CLI maupun CI/CD.
- [x] **Seed Versioning Eksplisit:** Mengganti pengecekan seed berbasis jumlah baris di `KanjiRepository` dan `CurriculumRepository` menjadi versi seed eksplisit (via `DataStore`) agar pembaruan aset JSON di versi berikutnya selalu aman.
- [x] **Unit Test Inti (Domain & Keamanan):** Menambahkan unit test untuk `Sm2SrsCalculator`, `StreakAndXpEngine`, `PlacementTestEngine`, dan `PasswordHasher`.
- [x] **Tema Sumi-Indigo Dark & Mode Ramah Tunarungu (Dasar):** Palet gelap Sumi-Indigo dan saklar mode tanpa audio dengan konversi visual untuk `KanaOrKanjiListen`.

### v1.0.2 — Ekspansi Kurikulum JLPT N5–N4, Dataset Kanji Penuh & Auth Lokal
- [x] **Konten N5 & N4 Lengkap:** Memperkaya `n5_curriculum.json` dan `n4_curriculum.json` (28 pelajaran per level dengan variasi soal seimbang).
- [x] **Dataset Penuh 2.225 Kanji JLPT N5–N1 (`seed v4`):** Menggabungkan dataset 2.225 Kanji N5–N1 beserta atribusi **EDRDG**.
- [x] **Autentikasi Komunitas Lokal & Mode Tamu:** Login, Register, Forgot Password, Guest Mode, Logout, serta isolasi progres per akun & kalkulasi JLPT tracker aktual.

### v1.0.3 — Ekspansi Kurikulum JLPT N3–N1, Redesign UI & Transparansi Kode
- [x] **Konten N3 – N1 Lengkap (`seed v2`):** Memperkaya `n3_curriculum.json`, `n2_curriculum.json`, dan `n1_curriculum.json` (masing-masing 26 pelajaran; total 47 unit & 134 pelajaran).
- [x] **Redesign UI Sumi-Indigo:** Pembaruan `ProfileScreen`, `PracticeScreen` (Dojo), dan `AksaraScreen` (optimasi `LazyVerticalGrid`, default filter N5, filter Bookmark).
- [x] **`AboutScreen` & Source Code Transparency:** Layar tentang aplikasi, dialog *What's New*, `OpenSourceLicensesScreen`, serta penghitung baris/file dinamis saat *build time*.

### v1.0.4 — Stroke Order Lengkap, Kanvas Goresan & Validasi Integritas Aset
- [x] **Validasi Integritas JSON & `targetKanji` (`AssetIntegrityTest`):** Unit test otomatis untuk memverifikasi seluruh file `n5`–`n1_curriculum.json`, `kana_strokes.json`, dan `kanji_n5`–`kanji_n1.json` (struktur valid, ID unik, serta kecocokan `targetKanji` dengan dataset 2.225 Kanji).
- [x] **Kanvas Goresan Interaktif (`FuwariStrokeCanvas`):**
  - Animasi urutan goresan (*stroke animation playback*) dengan kontrol Putar/Ulang.
  - Pengaturan **toleransi/sensitivitas validasi goresan** (*Ketat / Normal / Santai*) di `StrokeValidator` dan preferensi pengguna (`ProfileScreen`).
  - Umpan balik **haptik halus** saat goresan benar/salah dan saat karakter selesai ditulis.
- [x] **Unit Test `StrokeValidatorTest`:** Pengujian akurasi arah, titik awal/akhir, dan mode sensitivitas `STRICT` / `NORMAL` / `RELAXED`.
- [x] **Cakupan Penuh Data `strokePathsSvg` (KanjiVG):** Melengkapi path SVG goresan asli berbasis **KanjiVG** (`r20260714`, CC BY-SA 3.0) untuk seluruh **92/92 Kana** dan **2.230/2.230 Kanji JLPT N5–N1** (`seed v5`).

### v1.0.5 — Peningkatan Lab Aksara & Pencarian FTS
- [x] **Filter Bookmark di `AksaraScreen`:** Menambahkan filter **Bookmark** di Lab Aksara.
- [x] **TTS per Bacaan & Kata Majemuk di `KanjiDetailSheet`:** Prompt instalasi suara `ja-JP`, tombol speaker per bacaan (*Onyomi*/*Kunyomi*), dan pemutaran suara saat mengetuk kartu contoh kata (*compounds*).
- [x] **Filter Tab & Level JLPT pada Pencarian FTS:** Menerapkan penyaringan hasil pencarian Room FTS sesuai tab aktif (Hiragana / Katakana / Kanji) dan level JLPT yang dipilih.

### v1.0.6 — Mode Latihan SRS & Kontrol Listening (TTS)
- [x] **Kontrol Kecepatan TTS (`0.75x`, `1.0x`, `1.25x`):** Pengaturan `ttsSpeechRate` di `UserPreferencesRepository`, `JapaneseTtsManager`, serta kontrol cepat di `ProfileScreen` (Settings) dan `PracticeScreen`.
- [x] **Filter Sesi Latihan di `PracticeScreen`:** Pilihan filter sesi (*Semua*, *Evaluasi*, atau per level **JLPT N5–N1**) agar pengguna bisa memfokuskan latihan.
- [x] **Mode Listening / Dikte di `PracticeScreen`:** Mode latihan dengar untuk menebak bacaan/arti dari audio TTS (otomatis dikonversi ke **Kuis Bacaan Visual** saat *Deaf-Friendly Mode* aktif).

### v1.0.7 — Statistik Progres, Backup Multi-Akun & Migrasi Database Aman
- [x] **Statistik Penguasaan & Heatmap Streak:** Ringkasan penguasaan per level (N5–N1) dan **kalender *heatmap* aktivitas belajar 12 minggu** di tab Ringkasan `ProfileScreen`.
- [x] **Room Migration Eksplisit (`FuwariDatabase`):** Mengganti `fallbackToDestructiveMigration()` dengan `MIGRATION_1_2` eksplisit (`version = 2`, tabel `daily_activity`) agar data progres pengguna tetap aman saat pembaruan aplikasi.
- [x] **Backup & Restore Multi-Akun (`LocalBackupDto`):** Metadata `accountId` dan `schemaVersion = 2` pada ekspor JSON agar tetap terisolasi per akun lokal dan kompatibel mundur dengan backup v1.

### v1.0.8 — Pengingat Belajar Offline & Home Screen Widget
- [x] **Notifikasi Pengingat Belajar Lokal:** Penjadwalan pengingat harian offline via `AlarmManager` (`StudyReminderScheduler` & `StudyReminderReceiver`), pengaturan jam pengingat & saklar di `ProfileScreen`, serta dukungan izin `POST_NOTIFICATIONS` (Android 13+).
- [x] **Home Screen Widget (`FuwariStreakWidgetProvider`):** Widget layar utama Android bertema Sumi-Indigo yang menampilkan **JLPT aktif**, **streak harian**, **XP**, dan **jumlah kartu SRS jatuh tempo** hari ini.

### v1.0.9 — Polish UI, CI/CD, Aksesibilitas & Persiapan v1.1.0
- [x] **Single Source of Truth Versi & CI/CD:** Mengaktifkan `buildConfig = true` agar `AboutScreen` membaca `BuildConfig.VERSION_NAME` otomatis, serta menambahkan workflow **GitHub Actions** (`.github/workflows/android-ci.yml`) untuk `testDebugUnitTest` & `assembleDebug`.
- [x] **Kustomisasi Tampilan & Aksesibilitas:** Pengaturan **skala font aksara Jepang** (`Normal / Besar / XL`) dan opsi **kontras tinggi** di `FuwariTheme` & `ProfileScreen` (Settings).
- [ ] **Compose UI Test & Audit Rilis:** Menambahkan Compose UI test terinstrumentasi untuk alur utama (`Auth/Guest → Path → Lesson → Feedback → Profile Backup/Restore`) serta audit R8 & Baseline Profile sebelum rilis **v1.1.0**.

---

## Rencana Jangka Panjang (v1.1.0 – v2.0.0)

### v1.1.0 — Custom Flashcard Deck & Pitch Accent
- [x] **Custom Flashcard Deck (Lokal JSON):** Membuat, mengedit, dan menghapus dek kartu pribadi langsung di aplikasi (`CustomDeckScreen` & `CustomDeckRepository`), lengkap dengan review *flip-card*, ekspor/impor JSON, serta impor CSV/TSV (format ekspor Anki) dan tombol simpan cepat dari `KanjiDetailSheet`.
- [x] **Indikator Pitch Accent & Furigana Toggle:** Penambahan pola aksen nada (*Heiban, Atamadaka, Nakadaka, Odaka* via `PitchAccentAnalyzer` & `PitchAccentBadge`) pada *compounds* di `KanjiDetailSheet` & dek pribadi, serta toggle cepat tampilkan/sembunyikan **Furigana** & **Romaji** langsung saat latihan di `LessonScreen`.

### v1.2.0 — Paket Persiapan JFT-Basic A2 & SSW (*Tokutei Ginou*)
- [x] **Jalur Belajar JFT-Basic A2:** Modul khusus JFT A2 (`JftSswScreen` & `jft_ssw_pack.json`: kehidupan sehari-hari, *Hou-Ren-Sou* tempat kerja, TTS, dan kuis pemahaman).
- [x] **Modul Kosakata Kejuruan SSW:** Paket kosakata & istilah kerja offline untuk 6 bidang (*Kaigo*, *Pengolahan Makanan*, *Perhotelan*, *Restoran*, *Pertanian*, *Konstruksi & Otomotif*) lengkap dengan Pitch Accent, TTS, dan simpan 1-ketuk ke Dek Pribadi.
- [x] **Latihan Mensetsu (Wawancara Kerja):** Simulasi tanya-jawab wawancara kerja Jepang (*Jikoshoukai*, alasan melamar, kelebihan/kerja tim, menangani kesalahan) dengan pemutar TTS, contoh jawaban *Keigo*, dan catatan jawaban pribadi lokal.

### v1.3.0 — Graded Reading (*Story Telling* & *Dokkai*)
- [x] **Mode Baca Cerita Rakyat (*Story Telling*):** Modul bacaan interaktif offline (`StoryScreen` & `folktales_pack.json`: *Momotaro*, *Kaguyahime*, *Urashimatarou*, *Tsuru no Ongaeshi*) dengan toggle **Furigana** & terjemahan (ID/EN), serta tombol TTS per paragraf.
- [x] **Tap-to-Lookup Kamus & Kanji:** Ketuk chip kosakata di dalam bacaan untuk melihat bacaan, kontur *Pitch Accent*, arti (EN/ID), TTS, dan langsung simpan ke **Custom Deck**.
- [x] **Mini-Kuis Pemahaman (*Dokkai*):** Soal pemahaman bacaan di akhir setiap cerita (tingkat N5–N3).

### v1.4.0 — Multi-Bahasa Penuh (`JP EN`, `JP ID`, `EN`, `JV`, `KR`), Dojo Crests Leaderboard & Dojo Shop
- [x] **Ekspansi 5 Kursus Multi-Bahasa Offline:** Memisahkan **Japanese (from English — 100% EN)** dan **Japanese (from Indonesian — 100% ID)**, serta menambahkan **English (CEFR A1–B1)**, **Basa Jawa (Ngoko, Krama Inggil & Aksara Jawa)**, dan **Korean (Hangul, TOPIK I & TOPIK II)** dengan total 101 Unit, 305 Pelajaran, & 1.843 Soal.
- [x] **Top Slide-Down Switcher, Course Catalog & Onboarding 3-Tahap:** Splash animasi → Social Status (`FREE`/`ZEN`/`FREEZE`) → Welcome Course Picker sebelum Login/Register, plus bahasa antarmuka dinamis mengikuti kursus aktif.
- [x] **Remake Healthy Dojo Leaderboard & Open-Source Dojo Shop:** 8 lencana vektor custom *Fuwari Dojo Crests* dengan carousel horizontal (tanpa degradasi, cap 150 XP/hari) serta Dojo Shop bebas paywall via tap 💎 XP.

### v1.4.5 — Audio Native Offline & Referensi Tata Bahasa (*Bunpou*)
- [x] **Paket Audio Pre-Recorded (Opsional/Offline Pack):** Infrastruktur `OfflineAudioPlayer` yang membaca paket audio lokal `.ogg/.mp3` di `filesDir/audio_packs/` dengan fallback otomatis ke Android TTS tanpa memperbesar ukuran APK dasar.
- [x] **Bank Referensi Tata Bahasa (*Bunpou Reference*):** Layar `BunpouScreen` & `bunpou_pack.json` mencakup partikel inti (`は, が, を, に, で, へ, と, から・まで`) dan pola kalimat JLPT N5–N1 lengkap dengan aturan sambungan, catatan kontras, contoh kalimat, & simpan ke *Custom Deck*.
- [x] **Simulasi Mini-Moshi:** Mode ujian kilat berwaktu (`MiniMoshiScreen`) 5 menit tanpa *hearts* untuk mengukur kesiapan per level (termasuk saklar *Reading & Vocabulary Only* untuk *Deaf-Friendly Mode*).

### v1.5.0 — Kamus Offline Terpadu (JMdict / Tatoeba) & Analisis Kalimat
- [x] **Kamus Offline Cepat (Room FTS4):** Pencarian 2.274 entri kosakata Jepang–Inggris–Indonesia secara 100% offline (`DictionaryScreen` & `FuwariDatabase` v3 `MIGRATION_2_3`) dengan filter kelas kata (*Ichidan/Godan*, *i/na-Adj*, *Noun*, *Particle*, *Expression*) & level JLPT.
- [x] **Bank Kalimat Contoh & Pitch Accent:** Tampilan kalimat contoh bertingkat lengkap dengan *dictionary form*, *Pitch Accent*, audio TTS/Offline Pack, dan tombol simpan 1-ketuk ke *Custom Deck*.
- [x] **Pencarian Multi-Input:** Dukungan pencarian gabungan menggunakan Kanji, Kana, Romaji, arti (EN/ID), jumlah goresan, dan radikal.

### v1.6.0 — Latihan Konjugasi Kata Kerja, Kata Sifat & Keigo Lab
- [ ] **Drill Konjugasi Interaktif:** Latihan khusus perubahan bentuk kata kerja (*Masu*, *Te*, *Ta*, *Nai*, *Potensial*, *Pasif*, *Kausatif*, *Volitional*, *Kondisional*) dan kata sifat (*i* & *na*) dengan umpan balik pola perubahan secara instan.
- [ ] **Keigo Lab (*Sonkeigo*, *Kenjougo*, *Teineigo*):** Modul perbandingan bahasa sopan, hormat, dan merendah untuk konteks dunia kerja Jepang (mendukung jalur N3–N1 dan SSW).
- [ ] **Mode Cepat *Time Attack* Konjugasi:** Sesi latihan singkat 60 detik untuk membangun refleks konjugasi sehari-hari.

### v1.7.0 — Skenario Percakapan & Shadowing Interaktif
- [ ] **Roleplay Dialog Situasional (Offline):** Percakapan interaktif sehari-hari (*Konbini*, stasiun kereta, rumah sakit, kantor pos, apartemen, tempat kerja) dengan cabang respons pilihan ganda.
- [ ] **Mode *Shadowing* & Rekaman Suara Lokal:** Pemutaran dialog per kalimat dengan jeda otomatis dan perekaman suara lokal sementara untuk membandingkan pelafalan sendiri (seluruh data audio tetap di perangkat).
- [ ] **Latihan *Mora* & Ritme Pengucapan:** Visualisasi pemecahan suku kata (*mora*, konsonan ganda `っ`, vokal panjang `ー`/`う`) untuk membantu akurasi bacaan maupun pengguna tunarungu.

### v1.8.0 — Simulasi Ujian Penuh (Full JLPT N5–N1 & JFT-Basic Mock Exam)
- [ ] **Ujian Lengkap Berbatas Waktu per Seksi:** Simulasi penuh *Mojigoi* (Kanji & Kosakata), *Bunpou* (Tata Bahasa), *Dokkai* (Membaca), dan *Choukai* (Mendengar — opsional di *Deaf-Friendly Mode*) dengan pembagian waktu resmi.
- [ ] **Laporan Diagnostik Kelulusan:** Penilaian skor terpisah per seksi, estimasi ambang lulus (*pass mark*), grafik kelemahan topik, serta rekomendasi otomatis pelajaran/kartu SRS yang perlu diulang.
- [ ] **Riwayat Skor Ujian:** Pelacakan perkembangan skor *mock exam* dari waktu ke waktu di `ProfileScreen`.

### v1.9.0 — Ekosistem Komunitas Lokal, Paket Modular & Tema Musiman
- [x] **Healthy Dojo Leaderboard (Tahap 1 — Offline & Study Circle):** Papan peringkat lokal dengan 8 *Dojo Crests*, **batas skor harian 150 XP/hari** anti-*farming*, **Honor Roll Konsistensi Mingguan**, tanpa zona degradasi, serta salin **Weekly Dojo Card**.
- [ ] **Impor/Ekspor Paket Belajar (`.fuwari-pack`):** Format paket konten modular offline agar pengguna/pengajar dapat berbagi kurikulum tambahan, *Custom Deck*, atau cerita *Dokkai* tanpa server pusat.
- [ ] **Mode Belajar Fokus & Pomodoro Terintegrasi:** Timer sesi belajar bawaan (mis. 25/5 menit) yang otomatis mencatat waktu belajar ke *heatmap* harian.
- [ ] **Koleksi Tema Musiman Jepang (*Shiki Themes*):** Palet warna tambahan selain Sumi-Indigo (*Sakura Spring*, *Matcha Summer*, *Momiji Autumn*, *Yuki Winter*) dengan tetap menjaga standar kontras aksesibilitas.

### v2.0.0 — Ekosistem Lintas Perangkat, Komunitas Sehat Sync & Adaptive SRS
- [x] **Ekspansi Kursus Multi-Bahasa (`JP EN` • `JP ID` • `EN` • `JV` • `KR`):** Switcher kursus top dropdown & katalog penuh dengan Lab Aksara Jawa (Hanacaraka), Lab Hangul Korea, & Lab Fonetik Inggris (dirilis lebih awal di `v1.4.0`).
- [ ] **Healthy Community Leaderboard (Tahap 2 — Opt-In Open-Source Sync):** Sinkronisasi opsional (*self-hostable*) untuk **Dojo Squad** mingguan dengan metrik konsistensi & akurasi, *daily XP cap*, tanpa zona degradasi, *nickname* anonim, serta tombol apresiasi positif (*Otsukaresama!* / *Ganbatte!*) tanpa kolom komentar toksik (aplikasi inti tetap 100% dapat digunakan offline).
- [ ] **Sinkronisasi Lokal Peer-to-Peer (Tanpa Server Cloud):** Transfer progres akun lokal atau *Custom Deck* antar perangkat lewat **QR Code / Local Wi-Fi Direct / Nearby Share** tanpa perlu server cloud.
- [ ] **Adaptive SRS & Analitik Mendalam:** Penyesuaian beban harian otomatis berdasarkan akurasi, waktu respons, dan *retention rate* per kategori (Kanji, Kosakata, Tata Bahasa).
- [ ] **Tablet & Foldable Adaptive Layout:** Tampilan dua panel (*list-detail*) di layar lebar untuk *Aksara Lab*, *Story Reading*, *Kamus Offline*, dan *Bunpou Reference*.

---

## Aksesibilitas (Mode Ramah Tunarungu / Deaf-Friendly)
Agar **Fuwari** tetap 100% dapat digunakan tanpa ketergantungan pada audio:
- [x] **Saklar "Mode Tanpa Audio (Ramah Tunarungu)":** Preferensi aksesibilitas di `UserPreferencesRepository` & `ProfileScreen` untuk menonaktifkan kewajiban audio di seluruh sesi belajar.
- [x] **Konversi Otomatis Soal Audio (`KanaOrKanjiListen`):** Saat mode aktif, soal berbasis dengar otomatis dikonversi menjadi soal visual tanpa penalti *Hearts* maupun *XP*.
- [ ] **Opsi *Reading & Vocabulary Only* pada Simulasi Ujian:** Opsi bebas audio khusus untuk mode simulasi ujian Mini-Moshi (`v1.4.0`) dan Full Mock Exam (`v1.8.0`).
- [ ] **Visualisasi Pelafalan & Mora:** Pemecahan suku kata (*mora*, mis. `き・っ・て`), penanda visual konsonan ganda (`っ`) dan vokal panjang (`ー`/`う`), serta grafik tinggi-rendah *pitch accent* (`v1.1.0` & `v1.7.0`).
- [x] **Umpan Balik Visual & Haptik di Sesi Pelajaran:** Feedback benar/salah di `LessonScreen` telah mendukung umpan balik visual dan haptik saat mode ramah tunarungu aktif.
- [x] **Umpan Balik Haptik pada Validasi Goresan (`FuwariStrokeCanvas`):** Melengkapi getaran haptik halus saat validasi goresan di kanvas aksara (`v1.0.4`).
- [ ] **Transkrip & Furigana Wajib:** Seluruh fitur audio di masa depan (*Story Telling* `v1.3.0`, *Audio Native* `v1.4.0`, *Shadowing* `v1.7.0`) wajib disertai teks lengkap, Furigana, dan terjemahan.
