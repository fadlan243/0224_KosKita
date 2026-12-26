# KosKita – Aplikasi Manajemen Kos dan Penghuni (Android)

Project Akhir **Pengembangan Aplikasi Mobile 2026** – Universitas Muhammadiyah Yogyakarta

| | |
|---|---|
| Nama | Fadlan Nasrizal Parma |
| NIM | 20240140224 |
| Repository | `0224_KosKita` |
| Backend | [`0224_API_KosKita`](https://github.com/fadlan243/0224_API_KosKita) |
| Tema | Bisnis |

## Deskripsi

KosKita adalah aplikasi mobile berbasis Jetpack Compose untuk membantu pemilik kos mengelola kamar, data penghuni, pencatatan pembayaran sewa bulanan, keluhan penghuni, dan pengumuman dalam satu aplikasi.

Penghuni dapat melihat kamar, tagihan, dan pengumuman, mengunggah bukti transfer, serta mengirim keluhan. Pemilik kos dapat mengelola kamar dan penghuni, memverifikasi pembayaran, menanggapi keluhan, dan memantau ringkasan kos lewat dashboard. Pembayaran dilakukan manual di luar aplikasi, sehingga aplikasi hanya mencatat dan memverifikasi.

## Fitur Berdasarkan Role

**Pemilik**
- Dashboard ringkasan (kamar, penghuni, pembayaran, keluhan)
- Kelola kamar: lihat, tambah, ubah, hapus, dan cari
- Kelola penghuni: lihat, cari, tambah, dan hapus
- Pembayaran: lihat tagihan, buat tagihan bulanan, verifikasi atau tolak bukti transfer
- Keluhan: lihat, cari, tanggapi, dan hapus
- Pengumuman: buat, ubah, hapus, dan cari

**Penghuni**
- Beranda: kamar saya, tagihan bulan ini, dan pengumuman terbaru
- Lihat daftar kamar dan pengumuman
- Pembayaran: lihat tagihan dan unggah bukti transfer
- Keluhan: kirim, ubah (saat status Baru), cari, dan hapus keluhan sendiri

## Teknologi

- **Bahasa:** Kotlin
- **UI Framework:** Jetpack Compose (Material 3)
- **Arsitektur:** MVVM (Model-View-ViewModel)
- **Navigasi:** Navigation Compose + Side Navigation Bar berbasis role
- **Networking:** Retrofit + OkHttp + kotlinx.serialization
- **Dependency Injection:** Hilt (KSP)
- **Local Storage:** DataStore Preferences (token dan data sesi)
- **Autentikasi:** JWT (Access Token + Refresh Token), token disisipkan melalui OkHttp Interceptor
- **Database Backend:** MySQL
- **Backend API:** ASP.NET Core Web API
- **Animasi UI:** Jetpack Compose Animation (loading, transisi halaman, dan animasi komponen)

## Status Fitur
## Status Fitur

Keterangan: ✅ Selesai · 🚧 Sedang dikerjakan · ⏳ Belum

| Fitur | Status | Update terakhir |
|---|---|---|
| Setup project, tema, dan dependensi (Hilt, Retrofit, dll.) | ✅ Selesai | 13/12/2026 |
| Login dan Register (UI & API) | ✅ Selesai | 22/12/2026 |
| JWT: penyimpanan token dan penyisipan token di setiap request | ✅ Selesai | 22/12/2026 |
| JWT: refresh token otomatis dan logout ke server | ⏳ Belum | - |
| Role-based UI (Pemilik dan Penghuni) | ✅ Selesai | 13/12/2026 |
| Navigasi (Navigation Compose & SideNavBar) | ✅ Selesai | 26/12/2026 |
| CRUDS Kamar (list, tambah, ubah, hapus, search) | 🚧 Integrasi fasilitas dan penyempurnaan validasi | 26/12/2026 |
| Master Fasilitas (ambil fasilitas dari API dan tambah fasilitas baru) | 🚧 Integrasi dan pengujian akhir | 26/12/2026 |
| CRUDS Penghuni (list, tambah, ubah, search, tandai keluar) | 🚧 Pengujian alur dan validasi | 26/12/2026 |
| CRUDS Pembayaran (list, generate tagihan, upload bukti, verifikasi, tolak dengan alasan, edit, hapus) | 🚧 Integrasi dan pengujian akhir | 26/12/2026 |
| CRUDS Keluhan | ✅ Selesai | 22/12/2026 |
| CRUDS Pengumuman | ✅ Selesai | 22/12/2026 |
| Dashboard Pemilik dan Penghuni | ✅ Selesai | 22/12/2026 |
| Profil | 🚧 Tampilan dasar, data lengkap belum | 22/12/2026 |
| File Storage (foto kamar) | ⏳ Belum | - |
| Komponen animasi UI (loading, transisi, dan interaksi) | 🚧 Implementasi dan penyempurnaan | 26/12/2026 |
| Pengujian integrasi dan kesesuaian SRS | 🚧 Pengujian lanjutan | 26/12/2026 |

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

**Rencana berikutnya:** Lengkapi Android: Keluhan, Pengumuman, Dashboard, Profil

---

### Pertemuan 14 (17-23 Desember 2026)
**Yang dikerjakan:**
- Implementasi layar dan ViewModel Keluhan (kirim, ubah, tanggapi, hapus, cari)
- Implementasi layar dan ViewModel Pengumuman (buat, ubah, hapus, cari)
- Implementasi Dashboard Pemilik dan Penghuni di halaman Beranda
- Implementasi halaman Register dan Profil dasar
- Memperluas Bottom Navigation menjadi 7 menu untuk Pemilik dan 6 menu untuk Penghuni
- Menambahkan search pada Kamar dan Penghuni, serta form tambah penghuni (pilih akun dan kamar Kosong)
- Menambahkan upload bukti transfer pada halaman Pembayaran
- Menampilkan pesan error asli dari backend di layar
- Memperbaiki error build Hilt/KSP (binding ganda, import yang hilang) dan menyatukan konfigurasi jaringan di `AppModule`
- Menguji alur Pemilik dan Penghuni di emulator bersama backend
- Memeriksa kesesuaian aplikasi dengan SRS dan menyusun daftar kekurangan

**Rencana berikutnya:** Melengkapi fitur sesuai SRS: refresh token otomatis dan logout ke server, pindah kamar dan tandai keluar penghuni, buat/ubah/hapus/search tagihan, filter status kamar, foto kamar, profil lengkap, dan dialog konfirmasi hapus

### Pertemuan 15 (24-30 Desember 2026)

**Yang dikerjakan:**
- Mengembangkan navigasi aplikasi dari Bottom Navigation menjadi SideNavBar.
- Menambahkan komponen animasi reusable untuk mendukung interaksi dan pengalaman pengguna.
- Mengembangkan pengelolaan fasilitas kamar dengan mengambil daftar fasilitas dari backend.
- Menambahkan kemampuan Pemilik untuk memasukkan fasilitas baru melalui form kamar.
- Mengembangkan fitur pengelolaan data penghuni, termasuk ubah data dan tandai keluar.
- Mengembangkan pengelolaan pembayaran, termasuk edit dan hapus tagihan.
- Menambahkan alasan penolakan bukti pembayaran agar dapat dilihat oleh Penghuni.
- Mengembangkan alur upload ulang bukti pembayaran setelah penolakan.
- Menambahkan master data Fasilitas pada backend menggunakan MySQL.
- Melakukan commit perubahan Mobile dan RESTFULLAPI secara terpisah untuk setiap file.

**Rencana berikutnya:**
- Menyelesaikan pengujian seluruh fitur berdasarkan SRS.
- Mengimplementasikan refresh token otomatis dan logout ke server.
- Menyelesaikan profil dengan data lengkap.
- Mengimplementasikan dan menguji file storage foto kamar.
- Menyempurnakan animasi dan tampilan seluruh halaman.
- Melakukan pengujian integrasi Android dan RESTFULLAPI.
- Memastikan seluruh validasi dan hak akses Pemilik serta Penghuni berjalan sesuai SRS.

---

## Struktur Folder

```text
app/src/main/java/com/example/koskita/
├── data/
│   ├── local/          (TokenManager - DataStore)
│   ├── remote/         (ApiService, ErrorUtils, dto/)
│   └── repository/     (Dashboard, Kamar, Keluhan, Pembayaran,
│                        Penghuni, Pengumuman)
├── di/                 (AppModule.kt - Hilt module)
├── ui/
│   ├── components/    (Komponen UI dan animasi reusable)
│   ├── navigation/    (Navigation, SideNavBar)
│   ├── screen/
│   │   ├── auth/
│   │   ├── home/
│   │   ├── kamar/
│   │   ├── penghuni/
│   │   ├── pembayaran/
│   │   ├── keluhan/
│   │   ├── pengumuman/
│   │   └── profil/
│   └── theme/         (Color, Type, Theme)
├── MainActivity.kt
└── KosKitaApplication.kt
```   

## Cara Menjalankan

1. Clone repo:
   ```bash
   git clone https://github.com/fadlan243/0224_KosKita.git
   ```
2. Buka folder `Mobile` di Android Studio, lalu tunggu Gradle Sync selesai.
3. Pastikan backend sudah berjalan (lihat repo [`0224_API_KosKita`](https://github.com/fadlan243/0224_API_KosKita)).
4. Sesuaikan `BASE_URL` di `di/AppModul.kt`:
   - Emulator: `http://10.0.2.2:5204/`
   - HP fisik: `http://<IP_LAN_KAMU>:5204/`
5. Jalankan aplikasi di Emulator atau HP fisik.

Untuk menguji upload gambar di emulator, seret file JPG atau PNG ke jendela emulator, atau jalankan `adb push foto.jpg /sdcard/Pictures/`.

## Akun Uji

| Role | Email | Password |
|---|---|---|
| Pemilik | `owner@koskita.local` | `Owner123!` |
| Penghuni | `andi@koskita.local` | `Andi123!` |

Akun Penghuni baru dapat dibuat lewat halaman Register, lalu ditempatkan ke kamar oleh Pemilik melalui menu Penghuni.

## Dokumen

- SRS, diagram (Activity, Flow, Use Case), dan ERD ada di folder `docs/`.
