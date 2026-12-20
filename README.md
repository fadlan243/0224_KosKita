# KosKita – Aplikasi Manajemen Kos dan Penghuni (Android)

Project Akhir **Pengembangan Aplikasi Mobile 2026** – Universitas Muhammadiyah Yogyakarta

| | |
|---|---|
| Nama | Fadlan Nasrizal Parma |
| NIM | 20240140224 |
| Repository | `0224_KosKita` |
| Tema | Bisnis |

## Deskripsi

KosKita adalah aplikasi mobile berbasis Jetpack Compose untuk membantu pemilik kos mengelola kamar, data penghuni, pencatatan pembayaran sewa bulanan, keluhan penghuni, dan pengumuman dalam satu aplikasi. Penghuni bisa melihat tagihan, mengunggah bukti transfer, dan mengirim keluhan, sedangkan pemilik kos bisa memverifikasi pembayaran dan memantau status kamar. Pembayaran dilakukan manual di luar aplikasi, jadi aplikasi hanya mencatat dan memverifikasi.

## Teknologi

- **Bahasa:** Kotlin
- **UI Framework:** Jetpack Compose (Material 3)
- **Arsitektur:** MVVM (Model-View-ViewModel)
- **Navigasi:** Navigation Compose
- **Networking:** Retrofit + OkHttp + kotlinx.serialization
- **Dependency Injection:** Hilt
- **Local Storage:** DataStore Preferences (Token)

## Status Fitur

Keterangan: ✅ Selesai · 🚧 Sedang dikerjakan · ⏳ Belum

| Fitur | Status | Update terakhir |
|---|---|---|
| Setup project, tema, dan dependensi (Hilt, Retrofit, dll) | ✅ Selesai | 13/12/2026 |
| Login dan Register (UI & API) | ✅ Selesai | 13/12/2026 |
| JWT dan Refresh Token (penyimpanan token) | ✅ Selesai | 13/12/2026 |
| Role-based UI (Pemilik dan Penghuni) | ✅ Selesai | 13/12/2026 |
| Navigasi (Navigation Compose & Bottom Navigation) | ✅ Selesai | 13/12/2026 |
| CRUDS Penghuni (List & Hapus) | ✅ Selesai | 13/12/2026 |
| CRUDS Pembayaran (List, Upload Bukti, Verifikasi) | ✅ Selesai | 13/12/2026 |
| CRUDS Kamar | 🚧 Sedang dikerjakan | - |
| CRUDS Keluhan | 🚧 Sedang dikerjakan | - |
| CRUDS Pengumuman | 🚧 Sedang dikerjakan | - |
| Dashboard | 🚧 Sedang dikerjakan | - |
| File Storage (foto kamar) | 🚧 Sedang dikerjakan | - |

## Progress Mingguan

### Pertemuan 9 (12-18 November 2026)
**Yang dikerjakan:**
- Memilih tema (Bisnis) dan judul project KosKita
- Menyusun deskripsi singkat project
- Merancang fitur awal, role pengguna, dan struktur database

**Rencana berikutnya:** Menyusun SRS sesuai template

---

### Pertemuan 10 (19-25 November 2026)
**Yang dikerjakan:**
- Menyusun SRS KosKita sesuai template
- Membuat repository untuk Mobile

**Rencana berikutnya:** Melengkapi SRS KosKita

---

### Pertemuan 11 (26 November - 2 Desember 2026)
**Yang dikerjakan:**
- Membuat struktur folder, push SRS ke `docs/`
- Menambahkan Activity, Flow, Usecase diagram, ERD, dan RAT 
- Setup project Android (Jetpack Compose dan Navigation Compose)

**Rencana berikutnya:** Mulai tahap implementasi Android

---

### Pertemuan 12 (3-9 Desember 2026)
**Yang dikerjakan:**
- Implementasi desain UI (Tema, Warna, Tipografi) di Jetpack Compose
- Setup struktur folder MVVM, Hilt, dan Retrofit API Client
- Implementasi DataStore untuk penyimpanan token lokal

**Rencana berikutnya:** Implementasi halaman Login

---

### Pertemuan 13 (10-16 Desember 2026)

**Yang dikerjakan:**
- Setup project Android dengan Hilt, Retrofit, TokenManager
- Implementasi ApiService, DTO, Repository untuk Auth, Kamar, Penghuni, Pembayaran
- Implementasi UI Login, Home, Kamar, Penghuni, Pembayaran
- Implementasi Bottom Navigation (5 menu)
- Setup Navigation Compose

**Rencana berikutnya:** Lengkapi Android — Keluhan, Pengumuman, Dashboard, Profil

## Struktur Folder

```text
app/src/main/java/com/example/koskita/
├── data/
│   ├── local/          (TokenManager - DataStore)
│   ├── remote/         (ApiService, DTO)
│   └── repository/     (PenghuniRepository, PembayaranRepository, dll)
├── di/                 (Hilt Modules - AppModule)
├── ui/
│   ├── navigation/     (Navigation, BottomNav)
│   ├── screen/         (auth, home, penghuni, pembayaran)
│   └── theme/          (Color, Type, Theme)
├── MainActivity.kt
└── KosKitaApplication.kt
```

## Cara Menjalankan

Clone repo: git clone https://github.com/fadlan243/0224_KosKita.git

Buka folder project di Android Studio.

Pastikan Backend sudah berjalan (lihat repo 0224_API_KosKita).

Sesuaikan BASE_URL di di/AppModule.kt:

Emulator: http://10.0.2.2:5204/

HP Fisik: http://<IP_LAN_KAMU>:5204/

Jalankan aplikasi di Emulator atau HP fisik.

Login sebagai Pemilik (owner@koskita.local / Owner123!) atau Penghuni (andi@koskita.local / Andi123!).

