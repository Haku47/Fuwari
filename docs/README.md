# Fuwari Documentation

**Fuwari** (`io.github.haku47.fuwari`) adalah aplikasi belajar bahasa Jepang berbasis Android yang **100% offline-first** untuk komunitas open-source (mendukung akun lokal/tamu tanpa koneksi internet atau paywall).

## Daftar Dokumen

| Dokumen | Deskripsi |
|---|---|
| [implementation.md](./implementation.md) | Arsitektur teknis, stack teknologi, skema database Room, SRS SM-2, validasi stroke, dan struktur modul. |
| [future-plan.md](./future-plan.md) | Rencana pengembangan dan peningkatan fitur ke depan. |
| [changelog.md](./changelog.md) | Catatan perubahan tiap versi aplikasi. |
| [help.md](./help.md) | Panduan penggunaan aplikasi serta panduan build dan troubleshooting untuk developer. |

## Ringkasan Proyek

- **Package / Application ID:** `io.github.haku47.fuwari`
- **Versi:** `1.0.0` (`versionCode = 1`)
- **Min / Target / Compile SDK:** `26` / `35` / `36`
- **Bahasa & UI:** Kotlin `2.0.21`, Jetpack Compose (BOM `2024.12.01`), Material 3
- **Penyimpanan Lokal:** Room (`2.6.1`) + DataStore Preferences (`1.1.1`)
