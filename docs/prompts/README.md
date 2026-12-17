# Fuwari Prompts & Stage Roadmap

Folder ini berisi **aturan proyek utama** dan **rencana prompt bertahap** yang diturunkan langsung dari [`../future-plan.md`](../future-plan.md) agar setiap rilis berikutnya dapat dieksekusi secara konsisten, terukur, dan patuh pada standar Fuwari.

## Aturan Utama (Wajib Dibaca Pertama)

- **[`Gemini.MD`](./Gemini.MD)** — Pedoman arsitektur, manifesto offline-first & open-source, isolasi 5 kursus multi-bahasa, standar UI/UX Sumi-Indigo, Room migration, dan alur pengujian wajib.

## Daftar Tahapan Prompt (`v1.4.5` – `v2.0.0`)

| No | File Prompt | Target Versi | Fokus Utama |
|---|---|---|---|
| 01 | [`01_v1.4.5_bunpou_and_mini_moshi.md`](./01_v1.4.5_bunpou_and_mini_moshi.md) | `v1.4.5` | Bunpou Reference, Simulasi Mini-Moshi, & Audio Native Offline opsional |
| 02 | [`02_v1.5.0_offline_dictionary_and_sentences.md`](./02_v1.5.0_offline_dictionary_and_sentences.md) | `v1.5.0` | Kamus Offline FTS (JMdict/Tatoeba), Kalimat Contoh, & Multi-Input Search |
| 03 | [`03_v1.6.0_conjugation_and_keigo_lab.md`](./03_v1.6.0_conjugation_and_keigo_lab.md) | `v1.6.0` | Drill Konjugasi Kata Kerja/Sifat, Keigo Lab, & Time Attack 60 Detik |
| 04 | [`04_v1.7.0_roleplay_and_shadowing.md`](./04_v1.7.0_roleplay_and_shadowing.md) | `v1.7.0` | Roleplay Dialog Situasional, Shadowing Lokal, & Visualisasi Mora |
| 05 | [`05_v1.8.0_full_mock_exam.md`](./05_v1.8.0_full_mock_exam.md) | `v1.8.0` | Simulasi Ujian Penuh JLPT/JFT Berwaktu, Diagnostik, & Riwayat Skor |
| 06 | [`06_v1.9.0_modular_packs_pomodoro_themes.md`](./06_v1.9.0_modular_packs_pomodoro_themes.md) | `v1.9.0` | Paket Modular `.fuwari-pack`, Timer Pomodoro Heatmap, & Tema Musiman *Shiki* |
| 07 | [`07_v2.0.0_p2p_sync_adaptive_srs_tablet.md`](./07_v2.0.0_p2p_sync_adaptive_srs_tablet.md) | `v2.0.0` | P2P Local Sync (QR/Share), Adaptive SRS, & Tablet/Foldable Two-Pane Layout |

## Cara Menggunakan
Cukup arahkan asisten AI ke file aturan dan tahap yang ingin dikerjakan, misalnya:
> *"Ikuti `docs/prompts/Gemini.MD` dan kerjakan tahap `docs/prompts/01_v1.4.5_bunpou_and_mini_moshi.md`."*
