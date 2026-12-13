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
- **Local Storage:** DataStore Preferences (Token JWT)

## Status Fitur

Keterangan: ✅ Selesai · 🚧 Sedang dikerjakan · ⏳ Belum

| Fitur | Status | Update terakhir |
|---|---|---|
| Setup project, tema, dan dependensi (Hilt, Retrofit, Navigation) | ✅ Selesai | 13/12/2026 |
| Login (UI + integrasi API + penyimpanan token) | ✅ Selesai | 13/12/2026 |
| JWT dan Refresh Token (Interceptor Authorization) | ✅ Selesai | 13/12/2026 |
| Role-based UI (Pemilik dan Penghuni) | ✅ Selesai | 13/12/2026 |
| Navigasi (Navigation Compose & Bottom Navigation) | ✅ Selesai | 13/12/2026 |
| List Penghuni (UI + integrasi API) | ✅ Selesai | 13/12/2026 |
| Register | ⏳ Belum | - |
| Form Tambah Penghuni | ⏳ Belum | - |
| CRUDS Kamar (Mobile) | ⏳ Belum | - |
| CRUDS Pembayaran | ⏳ Belum | - |
| CRUDS Keluhan | ⏳ Belum | - |
| CRUDS Pengumuman | ⏳ Belum | - |
| Dashboard | ⏳ Belum | - |
| File Storage (foto kamar dan bukti transfer) | ⏳ Belum | - |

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
- Menyusun SRS KosKita sesuai template (kebutuhan fungsional, non-fungsional, antarmuka, model data)
- Membuat repository untuk Mobile

**Rencana berikutnya:** Melengkapi SRS dan mulai setup project Android

---

### Pertemuan 11 (26 November - 2 Desember 2026)

**Yang dikerjakan:**
- Membuat struktur folder dan push SRS ke `docs/`
- Menambahkan Activity, Flow, Usecase diagram, ERD, dan RAT
- Setup project Android (Jetpack Compose dan Navigation Compose)

**Rencana berikutnya:** Mulai tahap implementasi (database, backend, project Android)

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
- Implementasi UI Login (Jetpack Compose)
- Integrasi API Login dari Backend menggunakan Retrofit
- Menyimpan Access Token dan Refresh Token ke DataStore
- Setup Auth Interceptor untuk menyisipkan token JWT ke header
- Implementasi Navigation Compose dan Bottom Navigation (Beranda, Penghuni, Profil)
- Implementasi Role-based UI sederhana
- Implementasi UI List Penghuni dan integrasi ke API Backend
- Menampilkan data penghuni sesuai atribut SRS (nama, kamar, no HP, status, tanggal masuk/keluar)

**Rencana berikutnya:** Implementasi halaman Register dan Form Tambah Penghuni

## Struktur Folder

```text
app/src/main/java/com/example/koskita/
├── data/
│   ├── local/          (TokenManager - DataStore)
│   ├── remote/         (ApiService, DTO)
│   └── repository/     (PenghuniRepository)
├── di/                 (Hilt Modules - AppModule)
├── ui/
│   ├── navigation/     (Navigation, BottomNav)
│   ├── screen/         (auth, home, penghuni)
│   └── theme/          (Color, Type, Theme)
├── MainActivity.kt
└── KosKitaApplication.kt
```

Cara Menjalankan
Clone repo: git clone https://github.com/fadlan243/0224_KosKita.git

Buka folder project di Android Studio.

Pastikan Backend sudah berjalan (lihat repo 0224_API_KosKita).

Sesuaikan BASE_URL di di/AppModule.kt:

Emulator: http://10.0.2.2:5204/

HP Fisik: http://<IP_LAN_KAMU>:5204/

Jalankan aplikasi di Emulator atau HP fisik.

Login dengan akun Pemilik: owner@koskita.local / Owner123!
