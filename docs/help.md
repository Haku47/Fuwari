# Help & User / Developer Guide

## Bagian 1: Panduan Pengguna

### 1. Memulai Belajar & Multi-Language Course Switcher
- Saat pertama kali masuk (atau setelah *Log Out*), pilih salah satu dari **5 kursus offline** di layar **Welcome** (*Japanese from English*, *Japanese from Indonesian*, *English*, *Basa Jawa*, atau *Korean*), lalu masuk atau daftar akun lokal Anda.
- Ketuk **bendera kursus** di pojok kiri atas *Learn Menu* kapan saja untuk membuka dropdown switcher atau ketuk **`+ Courses`** untuk membuka katalog kursus penuh. Bahasa antarmuka otomatis menyesuaikan kursus aktif.
- Di kursus Jepang, gunakan **Placement Test** untuk langsung menempatkan progres pada level JLPT (`N5`–`N1`) yang sesuai, dan selesaikan pelajaran untuk memperoleh **XP**, menjaga **Streak** harian, serta membuka tingkat **Legendary**.

### 2. Hearts, Freeze Shield & Dojo Shop (100% Gratis)
- Kesalahan saat mengerjakan pelajaran mengurangi **Hearts** (kecuali saat **Zen Mode** aktif). Gunakan latihan **Refill** gratis di tab *Practice* untuk memulihkan Hearts kapan saja.
- Bertahan belajar **≥ 5 hari** otomatis membuka **Freeze Domination Shield** gratis (hingga 3 perisai).
- Ketuk ikon **💎 XP** di Top Bar untuk membuka **Fuwari Dojo Shop** (*Early Bird* & *Night Owl Chests*, status *Freeze Shield*, *power-ups* `0 💎`, dan kode komunitas offline).

### 3. Lab Multi-Aksara & Latihan Goresan
- Tab ke-2 (ikon dinamis sesuai kursus) otomatis menampilkan **Japanese Script Lab** (92 Kana + 2.393 Kanji dengan FTS & kanvas goresan KanjiVG), **Javanese Script Lab** (*Hanacaraka, Sandhangan, Angka Jawa*), **Korean Hangul Lab** (Konsonan, Vokal, & Frasa TOPIK), atau **English Phonetics & Phrase Lab** (CEFR A1–B1 + IPA).

### 4. Latihan & Spaced Repetition (Practice)
- Buka tab **Practice** untuk mengulas kartu yang jatuh tempo berdasarkan algoritma SM-2 dan meninjau kembali kesalahan sebelumnya.
- Beri penilaian jujur (`Again`, `Hard`, `Good`, `Easy`) agar jadwal ulasan berikutnya optimal.

### 5. Backup & Restore Data
- Buka tab **Profile** untuk mengekspor seluruh progres (XP, streak, bookmark kanji, status SM-2, pelajaran selesai) ke file JSON lokal.
- Gunakan fitur impor/restore untuk memulihkan progres dari file backup JSON tersebut (misalnya saat berpindah perangkat).

---

## Bagian 2: Panduan Developer & Troubleshooting

### Cara Membuka & Build Proyek
1. Pastikan **Android Studio** (mendukung AGP `8.8.2` & Kotlin `2.0.21`) dan **Android SDK** (Compile SDK `36`, Target SDK `35`, Java `17`) sudah terpasang.
2. Buka folder proyek `Fuwari` di Android Studio, atau jalankan langsung lewat CLI menggunakan Gradle Wrapper:
   - Linux/macOS: `./gradlew testDebugUnitTest assembleDebug`
   - Windows PowerShell: `$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"; .\gradlew.bat testDebugUnitTest assembleDebug`
3. Pastikan `local.properties` berisi path `sdk.dir` yang valid untuk komputer Anda (file ini diabaikan oleh `.gitignore`).
4. Lihat [prompts/Gemini.MD](./prompts/Gemini.MD) untuk aturan arsitektur, multi-bahasa, dan pengujian proyek.

### Troubleshooting Umum
- **`SDK location not found` saat build lewat CLI:** Set environment variable `ANDROID_HOME` ke lokasi Android SDK (di Windows biasanya `%LOCALAPPDATA%\Android\Sdk`) atau buat file `local.properties` dengan `sdk.dir=...`.
- **Suara TTS tidak keluar:** Pastikan di perangkat/emulator Android sudah terpasang engine Text-to-Speech (misalnya *Speech Recognition and Synthesis from Google*) beserta data suara bahasa Jepang (`ja-JP`).
- **Error cache setelah memindahkan folder proyek:** Jalankan **Build > Clean Project** lalu **Rebuild Project** di Android Studio, atau hapus folder `.gradle/`, `.kotlin/`, `build/`, dan `app/build/`.
