# Help & User / Developer Guide

## Bagian 1: Panduan Pengguna

### 1. Memulai Belajar (Learning Path)
- Buka tab **Path** untuk melihat jalur belajar bertahap berdasarkan level JLPT (`N5` hingga `N1`).
- Jika Anda sudah memiliki dasar bahasa Jepang, gunakan **Placement Test** untuk langsung menempatkan progres pada level yang sesuai.
- Selesaikan pelajaran untuk memperoleh **XP**, menjaga **Streak** harian, dan membuka tingkat **Legendary**.

### 2. Hearts & Refill
- Kesalahan saat mengerjakan pelajaran mengurangi **Hearts**.
- Jika Hearts habis, Anda dapat melakukan sesi latihan **Refill** melalui jalur latihan (`lesson/{lessonId}?refill=true`) untuk memulihkan Hearts secara gratis dan offline.

### 3. Aksara & Latihan Goresan (Stroke Practice)
- Buka tab **Aksara** untuk menjelajahi Hiragana, Katakana, dan Kanji (N5–N1).
- Gunakan kolom pencarian untuk mencari kanji berdasarkan karakter, bacaan, atau arti (didukung Room FTS).
- Ketuk karakter untuk membuka detail (`KanjiDetailSheet`), melihat animasi/panduan urutan goresan, menandai bookmark, serta berlatih menulis langsung di kanvas.

### 4. Latihan & Spaced Repetition (Practice)
- Buka tab **Practice** untuk mengulas kartu yang jatuh tempo berdasarkan algoritma SM-2 dan meninjau kembali kesalahan sebelumnya.
- Beri penilaian jujur (`Again`, `Hard`, `Good`, `Easy`) agar jadwal ulasan berikutnya optimal.

### 5. Backup & Restore Data
- Buka tab **Profile** untuk mengekspor seluruh progres (XP, streak, bookmark kanji, status SM-2, pelajaran selesai) ke file JSON lokal.
- Gunakan fitur impor/restore untuk memulihkan progres dari file backup JSON tersebut (misalnya saat berpindah perangkat).

---

## Bagian 2: Panduan Developer & Troubleshooting

### Cara Membuka & Build Proyek
1. Pastikan **Android Studio** (terbaru, mendukung AGP `8.7.3` & Kotlin `2.0.21`) dan **Android SDK** (Compile SDK `36`, Java `17`) sudah terpasang.
2. Buka folder `d:\Project\Mobile\Fuwari` di Android Studio.
3. Pastikan `local.properties` berisi path `sdk.dir` yang valid untuk komputer Anda (file ini diabaikan oleh `.gitignore`).
4. Klik **Sync Project with Gradle Files**, lalu tekan **Run** (`Shift+F10`) atau **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

### Troubleshooting Umum
- **Perintah `gradlew` tidak ditemukan di terminal:** Saat ini proyek belum menyertakan Gradle Wrapper (`gradlew.bat`). Jalankan build melalui Android Studio, atau generate wrapper menggunakan Gradle yang terpasang (`gradle wrapper`).
- **Suara TTS Jepang tidak keluar:** Pastikan di perangkat/emulator Android sudah terpasang engine Text-to-Speech (misalnya *Speech Recognition and Synthesis from Google*) beserta data suara bahasa Jepang (`ja-JP`).
- **Error cache setelah memindahkan folder proyek:** Jalankan **Build > Clean Project** lalu **Rebuild Project** di Android Studio, atau hapus folder `.gradle/`, `.kotlin/`, `build/`, dan `app/build/`.
