# Fuwari Documentation

**Fuwari** (`io.github.haku47.fuwari`) adalah aplikasi belajar multi-bahasa (*Japanese EN/ID, English, Javanese, Korean*) berbasis Android yang **100% offline-first** untuk komunitas open-source (mendukung akun lokal/tamu tanpa koneksi internet atau paywall).

## Daftar Dokumen

| Dokumen | Deskripsi |
|---|---|
| [implementation.md](./implementation.md) | Arsitektur teknis, stack teknologi, skema database Room, SRS SM-2, validasi stroke, dan struktur modul. |
| [future-plan.md](./future-plan.md) | Rencana pengembangan bertahap dari `v1.0.1`–`v1.0.9` hingga jangka panjang `v1.1.0`–`v2.0.0`. |
| [changelog.md](./changelog.md) | Catatan perubahan tiap versi aplikasi (`v1.0.0`–`v1.6.0`). |
| [help.md](./help.md) | Panduan penggunaan aplikasi serta panduan build dan troubleshooting untuk developer. |
| [prompts/Gemini.MD](./prompts/Gemini.MD) | Aturan pengembangan proyek, standar multi-bahasa, UI/UX Sumi-Indigo, & pedoman asisten AI. |
| [prompts/README.md](./prompts/README.md) | Indeks 7 tahap prompt bertahap (`01`–`07`) dari `v1.4.5` hingga `v2.0.0`. |

## Ringkasan Proyek

- **Package / Application ID:** `io.github.haku47.fuwari`
- **Versi:** `1.6.0` (`versionCode = 18`)
- **Min / Target / Compile SDK:** `26` / `35` / `36`
- **Bahasa & UI:** Kotlin `2.0.21`, Jetpack Compose (BOM `2024.12.01`), Material 3 (Sumi-Indigo)
- **Penyimpanan Lokal:** Room `2.6.1` (v2 + `MIGRATION_1_2` + FTS) + DataStore Preferences `1.1.1`
