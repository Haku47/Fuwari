# Future Plan & Roadmap

Rencana pengembangan bertahap **Fuwari** dari **v1.0.1** hingga **v1.0.9** sebelum rilis **v1.1.0**.

## Milestone v1.0.1 – v1.0.9

### v1.0.1 — Stabilitas Seed & Unit Test Inti
- [x] **Gradle Wrapper (`gradlew` / `gradlew.bat`):** Menambahkan Gradle Wrapper ke repositori agar proyek dapat di-build langsung melalui CLI maupun CI/CD.
- [ ] **Seed Versioning Eksplisit:** Mengganti pengecekan seed berbasis jumlah baris di `KanjiRepository` dan `CurriculumRepository` menjadi versi seed eksplisit (via `DataStore`) agar pembaruan aset JSON di versi berikutnya selalu aman.
- [ ] **Unit Test Inti & Validasi JSON:** Menambahkan unit test untuk `Sm2SrsCalculator`, `StreakAndXpEngine`, `PlacementTestEngine`, `StrokeValidator`, serta validasi otomatis integritas JSON aset.

### v1.0.2 — Ekspansi Kurikulum JLPT N5 & N4
- [ ] **Konten N5 & N4 Lengkap:** Memperkaya `n5_curriculum.json` dan `n4_curriculum.json` (kosakata & tata bahasa dari materi `Minna no Nihongo Bab 1–50` dan `90 bunpou N4`).
- [ ] **Variasi Soal Seimbang:** Memperbanyak variasi `MultipleChoiceMeaning`, `FillInTheBlank`, `SentenceBuilder`, `PairMatching`, dan `KanjiReadingAndCompound`.

### v1.0.3 — Ekspansi Kurikulum JLPT N3 – N1
- [ ] **Konten N3 – N1 Lengkap:** Memperkaya `n3_curriculum.json`, `n2_curriculum.json`, dan `n1_curriculum.json` agar jalur belajar N5–N1 seimbang dan tidak sekadar *starter pack*.
- [ ] **Sinkronisasi `targetKanji`:** Menyelaraskan seluruh `targetKanji` pada latihan dengan 580 Kanji yang tersedia di `kanji_n5`–`kanji_n1.json`.

### v1.0.4 — Stroke Order Lengkap (KanjiVG) & Kanvas Goresan
- [ ] **Lengkapi `strokePathsSvg` Asli:** Menambahkan data path SVG asli (berbasis KanjiVG) untuk seluruh 92 Kana dan 580 Kanji N5–N1 yang saat ini masih kosong (`[]`).
- [ ] **Animasi & Toleransi Goresan:** Menambahkan *stroke animation playback* serta pengaturan sensitivitas di `StrokeValidator`.

### v1.0.5 — Peningkatan Lab Aksara & Pencarian FTS
- [ ] **Filter Bookmark & Level di Pencarian:** Menambahkan filter **Bookmark** di `AksaraScreen` dan opsi penyaringan hasil pencarian FTS per tab/level JLPT.
- [ ] **TTS per Contoh Kata:** Menambahkan tombol suara TTS langsung pada setiap contoh kata (*compounds*) di `KanjiDetailSheet`.

### v1.0.6 — Mode Latihan SRS & Kontrol Listening (TTS)
- [ ] **Kontrol Kecepatan TTS:** Menambahkan pengaturan kecepatan bicara (`0.75x`, `1.0x`, `1.25x`) di `JapaneseTtsManager`.
- [ ] **Mode Listening / Dikte & Filter Sesi:** Menambahkan mode latihan mendengar/dikte serta filter sesi di `PracticeScreen` (khusus *Mistake Review* atau per level JLPT).

### v1.0.7 — Statistik Progres & Migrasi Database Aman
- [ ] **Statistik Penguasaan & Heatmap:** Menampilkan ringkasan penguasaan Kanji/Pelajaran per level (N5–N1) dan kalender *heatmap* streak tahunan di `ProfileScreen`.
- [ ] **Room Migration Eksplisit:** Mengganti `fallbackToDestructiveMigration()` di `FuwariDatabase` dengan `Migration(1, 2)` eksplisit agar data progres pengguna tetap aman saat skema database berubah.

### v1.0.8 — Pengingat Belajar Offline & Widget
- [ ] **Notifikasi Pengingat Lokal:** Pengingat belajar harian offline via `WorkManager` tanpa layanan push server.
- [ ] **Home Screen Widget:** Widget Android (*Jetpack Glance*) untuk menampilkan streak harian dan jumlah kartu SRS yang jatuh tempo hari ini.

### v1.0.9 — Polish UI, Aksesibilitas & Persiapan v1.1.0
- [ ] **Kustomisasi Tampilan:** Pengaturan ukuran font aksara Jepang, tema kontras tinggi, atau palet warna musiman.
- [ ] **Compose UI Test & Audit Rilis:** Menambahkan Compose UI test untuk alur utama (`Path → Lesson → Feedback → Profile Backup/Restore`) serta audit R8 & Baseline Profile sebelum rilis **v1.1.0**.

---

## Rencana Jangka Panjang (v1.1.0 – v2.0.0)

### v1.1.0 — Custom Flashcard Deck & Pitch Accent
- [ ] **Custom Flashcard Deck (Lokal JSON):** Membuat, mengedit, dan menghapus dek kartu pribadi langsung di aplikasi, lengkap dengan ekspor/impor JSON (serta kompatibilitas impor dasar CSV/TSV seperti ekspor Anki).
- [ ] **Indikator Pitch Accent & Furigana Toggle:** Penambahan pola aksen nada (*Heiban, Atamadaka, Nakadaka, Odaka*) pada kosakata dan *compounds* di `KanjiDetailSheet`, serta toggle cepat tampilkan/sembunyikan **Furigana** & **Romaji** saat latihan.

### v1.2.0 — Paket Persiapan JFT-Basic A2 & SSW (*Tokutei Ginou*)
- [ ] **Jalur Belajar JFT-Basic A2:** Trek khusus JFT A2 (kosakata kehidupan sehari-hari, percakapan praktis, dan kisi-kisi soal JFT) terpisah dari trek JLPT reguler.
- [ ] **Modul Kosakata Kejuruan SSW:** Paket kosakata & istilah kerja offline per bidang (*Kaigo*, *Pengolahan Makanan*, *Perhotelan*, *Restoran*, *Pertanian*, *Konstruksi/Otomotif*).
- [ ] **Latihan Mensetsu (Wawancara Kerja):** Simulasi tanya-jawab wawancara kerja Jepang (*Jikoshoukai*, alasan melamar, keigo dasar) dengan pemutar TTS dan catatan jawaban.

### v1.3.0 — Graded Reading (*Story Telling* & *Dokkai*)
- [ ] **Mode Baca Cerita Rakyat (*Story Telling*):** Modul bacaan interaktif offline (seperti *Momotaro*, *Kaguyahime*, *Urashimatarou*, *Tsuru no Ongaeshi*) dengan **Furigana interaktif**, terjemahan per kalimat (ID/EN), dan tombol TTS per paragraf.
- [ ] **Tap-to-Lookup Kamus & Kanji:** Ketuk kata/Kanji di dalam bacaan untuk melihat arti, bacaan, dan langsung menambahkan ke **Bookmark** atau **Custom Deck** SRS.
- [ ] **Mini-Kuis Pemahaman (*Dokkai*):** Soal pemahaman bacaan di akhir cerita untuk melatih membaca tingkat N5–N3.

### v1.4.0 — Audio Native Offline & Referensi Tata Bahasa (*Bunpou*)
- [ ] **Paket Audio Pre-Recorded (Opsional/Offline Pack):** Dukungan audio rekaman native (MP3/OGG terkompresi lokal) sebagai pelengkap atau pengganti TTS sistem.
- [ ] **Bank Referensi Tata Bahasa (*Bunpou Reference*):** Referensi cepat partikel (`は, が, を, に, で, へ, と, から, まで`) dan pola kalimat per level JLPT, lengkap dengan aturan sambungan dan contoh kontras.
- [ ] **Simulasi Mini-Moshi:** Mode ujian berwaktu (*timer*) tanpa *hearts* untuk mengukur kesiapan per level JLPT/JFT.

### v2.0.0 — Ekosistem Offline Lintas Perangkat & Adaptive SRS
- [ ] **Sinkronisasi Lokal Peer-to-Peer (Tanpa Server):** Transfer progres atau *Custom Deck* antar perangkat lewat **QR Code / Local Wi-Fi Direct / Nearby Share** tanpa perlu akun atau cloud server.
- [ ] **Adaptive SRS & Analitik Mendalam:** Penyesuaian beban harian otomatis berdasarkan akurasi, waktu respons, dan *retention rate* per kategori (Kanji, Kosakata, Tata Bahasa).
- [ ] **Tablet & Foldable Adaptive Layout:** Tampilan dua panel (*list-detail*) di layar lebar untuk *Aksara Lab*, *Story Reading*, dan *Bunpou Reference*.

---

## Aksesibilitas (Mode Ramah Tunarungu / Deaf-Friendly)
Agar **Fuwari** tetap 100% dapat digunakan tanpa ketergantungan pada audio:
- [ ] **Saklar "Mode Tanpa Audio (Ramah Tunarungu)":** Preferensi aksesibilitas di `UserPreferencesRepository` & `ProfileScreen` untuk menonaktifkan kewajiban audio di seluruh sesi belajar.
- [ ] **Konversi / Skip Otomatis Soal Audio (`KanaOrKanjiListen`):** Saat mode aktif, soal berbasis dengar otomatis dikonversi menjadi soal visual (berbasis **Romaji / Arti**) atau dilewati tanpa penalti *Hearts* maupun *XP*, termasuk opsi *Reading & Vocabulary Only* pada simulasi ujian (v1.4.0).
- [ ] **Visualisasi Pelafalan & Mora:** Pemecahan suku kata (*mora*, mis. `き・っ・て`), penanda visual konsonan ganda (`っ`) dan vokal panjang (`ー`/`う`), serta grafik tinggi-rendah *pitch accent*.
- [ ] **Umpan Balik Visual & Haptik:** Memastikan seluruh feedback benar/salah (`LessonFeedbackSheet`) dan validasi goresan (`FuwariStrokeCanvas`) mengandalkan animasi, warna kontras, serta getaran haptik halus (`HapticFeedback`).
- [ ] **Transkrip & Furigana Wajib:** Seluruh fitur audio di masa depan (*Story Telling* v1.3.0 & *Audio Native* v1.4.0) wajib disertai teks lengkap, Furigana, dan terjemahan.
