# Future Plan & Roadmap

Rencana pengembangan untuk versi-versi mendatang **Fuwari**:

## Prioritas Tinggi (Teknis & Kualitas)
- [ ] **Gradle Wrapper (`gradlew` / `gradlew.bat`):** Menambahkan Gradle Wrapper ke repositori agar proyek dapat di-build langsung melalui CLI maupun CI/CD tanpa bergantung pada instalasi Android Studio.
- [ ] **Unit & Instrumentation Tests:** Menambahkan cakupan unit test untuk `Sm2SrsCalculator`, `StreakAndXpEngine`, `PlacementTestEngine`, dan `StrokeValidator`, serta Compose UI test untuk alur utama pelajaran.
- [ ] **Room Migration Strategy:** Menyiapkan migrasi eksplisit (`Migration(1, 2)`) sebelum ada perubahan skema database agar data progres pengguna tetap aman (menggantikan `fallbackToDestructiveMigration` saat rilis publik).

## Fitur Pembelajaran
- [ ] **Pitch Accent & Audio Native:** Penambahan indikator aksen nada (pitch accent) pada kosakata serta opsi audio pre-recorded offline selain TTS sistem.
- [ ] **Mode Latihan Mendengarkan & Dikte:** Latihan mendengarkan kalimat/kosakata menggunakan `JapaneseTtsManager` dengan kontrol kecepatan bicara.
- [ ] **Filter & Statistik Penguasaan JLPT:** Grafik progres penguasaan Kanji dan Kosakata per level N5–N1 serta kalender heatmap streak tahunan.
- [ ] **Custom Flashcard Deck:** Kemampuan membuat dek kartu pribadi dan mengekspor/mengimpor dek dalam format JSON.

## UI/UX & Platform
- [ ] **Home Screen Widget:** Widget Android (Glance) untuk menampilkan streak harian dan jumlah kartu SRS yang jatuh tempo hari ini.
- [ ] **Notifikasi Pengingat Lokal:** Pengingat belajar harian offline via `WorkManager` tanpa layanan push server.
- [ ] **Kustomisasi Tema:** Pilihan tema tambahan (misal mode kontras tinggi atau palet warna musiman) serta preferensi ukuran font aksara Jepang.
