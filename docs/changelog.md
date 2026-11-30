# Changelog

Semua perubahan penting pada proyek **Fuwari** dicatat di dokumen ini.

## [1.0.0] - 2026-11-30

### Added
- Rilis awal aplikasi **Fuwari** (`io.github.haku47.fuwari`), aplikasi belajar bahasa Jepang 100% offline-first dan zero-login.
- **Kurikulum JLPT N5–N1:** Data unit, pelajaran, dan latihan offline di `app/src/main/assets/curriculum/`.
- **Aksara & Kanji:** Data Kanji N5–N1, Kana strokes, pencarian cepat berbasis Room FTS (`KanjiFtsEntity`), detail kanji (`KanjiDetailSheet`), dan kanvas latihan goresan (`FuwariStrokeCanvas` + `StrokeValidator`).
- **Spaced Repetition (SM-2):** Penjadwalan ulasan kartu dengan `Sm2SrsCalculator` dan mode latihan (`PracticeScreen`).
- **Gamifikasi Offline:** Sistem XP, streak harian, hearts, mode legendary, serta `PlacementTestEngine`.
- **Text-to-Speech (TTS):** Pengucapan bahasa Jepang menggunakan `JapaneseTtsManager`.
- **Backup & Restore Lokal:** Ekspor dan impor progres pengguna ke/dari JSON melalui `LocalBackupDto`.
- **Dokumentasi & Git:** Penambahan folder `docs/` (`README.md`, `implementation.md`, `future-plan.md`, `changelog.md`, `help.md`) serta inisialisasi repositori Git dengan `.gitignore`.
