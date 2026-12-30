# KosKita – Aplikasi Manajemen Kos dan Penghuni (Android)

Project Akhir **Pengembangan Aplikasi Mobile 2026** – Universitas Muhammadiyah Yogyakarta

| | |
|---|---|
| Nama | Fadlan Nasrizal Parma |
| NIM | 20240140224 |
| Repository Mobile | [0224_KosKita](https://github.com/fadlan243/0224_KosKita) |
| Repository Backend | [0224_API_KosKita](https://github.com/fadlan243/0224_API_KosKita) |
| Tema | Bisnis |

## Deskripsi

KosKita adalah aplikasi mobile berbasis Android menggunakan Jetpack Compose yang dirancang untuk membantu pemilik kos mengelola kamar, data penghuni, pembayaran sewa bulanan, keluhan, dan pengumuman dalam satu aplikasi.

Aplikasi memiliki dua role pengguna, yaitu **Pemilik** dan **Penghuni**.

Pemilik dapat mengelola data kamar dan penghuni, membuat serta memverifikasi tagihan pembayaran, menanggapi keluhan, membuat pengumuman, dan memantau kondisi kos melalui dashboard.

Penghuni dapat melihat informasi kamar, tagihan, dan pengumuman, mengunggah bukti transfer, serta mengirim dan mengelola keluhan miliknya.

Pembayaran dilakukan secara manual di luar aplikasi. KosKita berfungsi untuk mencatat tagihan dan melakukan verifikasi pembayaran.

## Fitur Berdasarkan Role

### Pemilik
- Dashboard ringkasan kamar, penghuni, pembayaran (termasuk jumlah `pembayaranLunas` dan grafik), serta kartu keluhan informatif.
- Kelola kamar: lihat, tambah, ubah, hapus, cari kamar, filter chip status, kartu horizontal, dan layar penuh `KamarFormScreen`.
- Kelola fasilitas kamar melalui master data fasilitas serta input fasilitas baru di form kamar.
- Kelola penghuni: lihat, cari, tambah, ubah, tandai keluar, dan layar penuh `PenghuniFormScreen`.
- Pembayaran: lihat tagihan, buat tagihan bulanan, ubah dan hapus tagihan melalui `PembayaranFormScreen` serta `DetailPembayaranScreen`, dan verifikasi atau tolak bukti transfer.
- Keluhan: lihat, cari, tanggapi, ubah status, hapus keluhan, serta layar `DetailKeluhanScreen` dan `KeluhanFormScreen`.
- Pengumuman: buat, ubah, hapus, cari, dan buka detail melalui geser kartu ke kiri ke panel `Detail`.
- Profil Pemilik dan logout ke server.

### Penghuni
- Beranda: informasi kamar, tagihan bulan ini, dan pengumuman terbaru.
- Melihat daftar kamar dan pengumuman (buka detail dengan geser kartu ke kiri).
- Pembayaran: melihat tagihan dan mengunggah bukti transfer.
- Melihat alasan penolakan bukti pembayaran dan mengunggah ulang bukti.
- Keluhan: kirim, ubah saat status Baru, cari, dan hapus keluhan sendiri.
- Profil Penghuni (termasuk tampilan **Tanggal Masuk** saat berstatus Aktif).

## Teknologi

| Bagian | Teknologi |
|---|---|
| Bahasa | Kotlin |
| UI Framework | Jetpack Compose |
| Material Design | Material 3 |
| Arsitektur | MVVM |
| Navigasi | Navigation Compose + Side Navigation Bar |
| Networking | Retrofit + OkHttp |
| Serialization | kotlinx.serialization |
| Dependency Injection | Hilt (KSP) |
| Local Storage | DataStore Preferences |
| Autentikasi | JWT Access Token dan Refresh Token |
| Database Backend | MySQL |
| Backend API | ASP.NET Core Web API |
| Animasi | Jetpack Compose Animation |

## Status Fitur

Keterangan: ✅ Selesai · 🚧 Sedang dikerjakan · ⏳ Belum dikerjakan

| Fitur | Status | Update Terakhir |
|---|---|---|
| Setup project, tema, dan dependensi | ✅ Selesai | 13/12/2026 |
| Login dan Register (UI dan API) | ✅ Selesai | 22/12/2026 |
| JWT: penyimpanan token dan penyisipan token pada request | ✅ Selesai | 22/12/2026 |
| JWT: logout ke server & refresh token otomatis | 🚧 Logout server di `ProfilViewModel`; refresh otomatis belum | 30/12/2026 |
| Role-based UI Pemilik dan Penghuni | ✅ Selesai | 13/12/2026 |
| Navigation Compose dan SideNavBar | ✅ Selesai | 30/12/2026 |
| CRUDS Kamar | ✅ Selesai | 30/12/2026 |
| Master Fasilitas | ✅ Selesai | 30/12/2026 |
| CRUDS Penghuni | ✅ Selesai | 30/12/2026 |
| CRUDS Pembayaran | ✅ Selesai | 30/12/2026 |
| CRUDS Keluhan | ✅ Selesai | 30/12/2026 |
| CRUDS Pengumuman | ✅ Selesai | 30/12/2026 |
| Dashboard Pemilik dan Penghuni | ✅ Selesai | 30/12/2026 |
| Profil Pemilik dan Penghuni | 🚧 Tampilan & logout selesai; mapping `tanggalMasuk` DTO belum | 30/12/2026 |
| File Storage foto kamar | ✅ Selesai | 30/12/2026 |
| Komponen animasi UI | ✅ Selesai | 30/12/2026 |
| Pengujian integrasi dan kesesuaian SRS | ✅ Selesai | 30/12/2026 |

## Progress Mingguan

### Pertemuan 9 (12–18 November 2026)

**Yang dikerjakan:**
- Memilih tema Bisnis dan judul project KosKita.
- Menyusun deskripsi singkat project.
- Merancang fitur awal, role pengguna, dan struktur database.

**Rencana berikutnya:** Menyusun SRS sesuai template.

---

### Pertemuan 10 (19–25 November 2026)

**Yang dikerjakan:**
- Menyusun SRS KosKita sesuai template.
- Membuat repository Mobile.

**Rencana berikutnya:** Melengkapi SRS KosKita.

---

### Pertemuan 11 (26 November–2 Desember 2026)

**Yang dikerjakan:**
- Membuat struktur folder project.
- Mengunggah dokumen SRS ke folder `docs/`.
- Menambahkan Activity Diagram, Flow Diagram, Use Case Diagram, ERD, dan RAT.
- Setup project Android menggunakan Jetpack Compose dan Navigation Compose.

**Rencana berikutnya:** Memulai tahap implementasi Android.

---

### Pertemuan 12 (3–9 Desember 2026)

**Yang dikerjakan:**
- Implementasi desain UI, meliputi tema, warna, dan tipografi.
- Setup struktur folder MVVM.
- Setup Hilt dan Retrofit API Client.
- Implementasi DataStore untuk penyimpanan token lokal.

**Rencana berikutnya:** Implementasi halaman Login.

---

### Pertemuan 13 (10–16 Desember 2026)

**Yang dikerjakan:**
- Setup project Android dengan Hilt, Retrofit, dan TokenManager.
- Implementasi ApiService, DTO, dan Repository untuk Auth, Kamar, Penghuni, dan Pembayaran.
- Implementasi UI Login, Home, Kamar, Penghuni, dan Pembayaran.
- Implementasi navigasi awal menggunakan Bottom Navigation.
- Setup Navigation Compose.

**Rencana berikutnya:** Melengkapi halaman Keluhan, Pengumuman, Dashboard, dan Profil.

---

### Pertemuan 14 (17–23 Desember 2026)

**Yang dikerjakan:**
- Implementasi layar dan ViewModel Keluhan.
- Implementasi layar dan ViewModel Pengumuman.
- Implementasi Dashboard Pemilik dan Penghuni.
- Implementasi halaman Register dan Profil dasar.
- Menambahkan fitur pencarian pada Kamar dan Penghuni.
- Menambahkan form tambah penghuni dengan pemilihan akun dan kamar kosong.
- Menambahkan upload bukti transfer pada halaman Pembayaran.
- Menampilkan pesan error dari backend pada aplikasi.
- Memperbaiki error build Hilt/KSP.
- Menyatukan konfigurasi jaringan pada `AppModule`.
- Menguji alur Pemilik dan Penghuni menggunakan emulator bersama backend.
- Memeriksa kesesuaian aplikasi dengan SRS dan menyusun daftar kekurangan.

**Rencana berikutnya:** Melengkapi fitur sesuai SRS, termasuk pengelolaan penghuni, pembayaran, fasilitas, profil, dan animasi.

---

### Pertemuan 15 (24–30 Desember 2026)

**Yang dikerjakan:**
- Menyatukan `KosKitaTopBar`, merapikan `SideNavBar`, dan menambahkan komponen `KosKitaSnackbar` serta animasi reusable (`KosKitaAnimations.kt`).
- Mengintegrasikan master fasilitas kamar dengan backend serta menambahkan input fasilitas baru melalui form kamar.
- Menyelesaikan dan menguji CRUDS Kamar (`KamarFormScreen`, `KamarScreen`, `DetailKamarScreen`, `KamarViewModel`: filter chip status, kartu horizontal, dan swipe detail).
- Menyelesaikan dan menguji CRUDS Penghuni (`PenghuniFormScreen`, `PenghuniScreen`, `DetailPenghuniScreen`, `PenghuniViewModel`: ubah data dan tandai keluar).
- Menyelesaikan dan menguji CRUDS Pembayaran (`PembayaranFormScreen`, `PembayaranScreen`, `DetailPembayaranScreen`, `PembayaranViewModel`: edit/hapus tagihan, alasan penolakan, dan upload ulang bukti).
- Menyelesaikan dan menguji CRUDS Keluhan (`KeluhanDto`, `KeluhanRepository`, `KeluhanFormScreen`, `DetailKeluhanScreen`, dan `KeluhanScreen`).
- Menyelesaikan dan menguji CRUDS Pengumuman (`PengumumanScreen` dengan geser ke kiri ke panel `Detail` dan perbaikan pengambilan data).
- Memperbarui Dashboard Pemilik (`HomeScreen` & `HomeViewModel`) dengan jumlah `pembayaranLunas`, grafik lunas, kartu keluhan informatif, dan penghapusan okupansi.
- Memperbarui halaman Profil (`ProfilScreen` & `ProfilViewModel`) dengan tata letak `Profil Saya`, baris **Tanggal Masuk** untuk penghuni berstatus Aktif, serta pemanggilan `apiService.logout()` sebelum `tokenManager.clear()`.
- Melakukan pengujian integrasi seluruh fitur berdasarkan SRS serta commit per file di repository Mobile dan push terpisah untuk Mobile dan RESTFULLAPI.

**Rencana berikutnya:**
- Menghubungkan field `tanggalMasuk` secara langsung dari DTO/API profil agar tidak fallback `-`.
- Mengimplementasikan refresh token otomatis.
- Mengimplementasikan dan menguji file storage foto kamar.
- Menyeragamkan konsistensi efek slide kartu di seluruh halaman.

---

## Struktur Folder

```text
app/src/main/java/com/example/koskita/
├── data/
│   ├── local/             (TokenManager - DataStore)
│   ├── remote/            (ApiService, ErrorUtils, dto/)
│   └── repository/        (Repository setiap fitur)
├── di/                    (AppModule.kt - Hilt module)
├── ui/
│   ├── components/        (Komponen UI, Snackbar, dan animasi reusable)
│   ├── navigation/        (Navigation, SideNavBar)
│   ├── screen/
│   │   ├── auth/
│   │   ├── home/
│   │   ├── kamar/
│   │   ├── penghuni/
│   │   ├── pembayaran/
│   │   ├── keluhan/
│   │   ├── pengumuman/
│   │   └── profil/
│   └── theme/             (Color, Type, Theme)
├── MainActivity.kt
└── KosKitaApplication.kt
```


Cara Menjalankan
Clone repository Mobile:
```
git clone [https://github.com/fadlan243/0224_KosKita.git](https://github.com/fadlan243/0224_KosKita.git)
```
Buka folder Mobile menggunakan Android Studio.

Tunggu proses Gradle Sync selesai.

Pastikan backend sudah berjalan. Lihat repository 0224_API_KosKita.

Sesuaikan BASE_URL pada di/AppModule.kt:

Emulator Android:
```
[http://10.0.2.2:5204/](http://10.0.2.2:5204/)
HP fisik:

http://IP_LAN_KAMU:5204/
```
Jalankan aplikasi melalui emulator atau perangkat Android.

Untuk pengujian upload gambar di emulator, masukkan file JPG atau PNG ke emulator melalui fitur drag and drop atau gunakan perintah:

```
adb push foto.jpg /sdcard/Pictures/
```

Akun Uji
```
Role | Email | Password
Pemilik | owner@koskita.local | Owner123!
Penghuni | andi@koskita.local | Andi123!
Akun Penghuni baru dapat dibuat melalui halaman Register. Setelah registrasi, Pemilik dapat menempatkan penghuni ke kamar melalui menu Penghuni.
```

Dokumen
Dokumen pendukung project meliputi:

Software Requirements Specification (SRS).

Activity Diagram.

Flow Diagram.

Use Case Diagram.

Entity Relationship Diagram (ERD).

RAT.

Dokumen tersedia pada folder docs/ di repository Mobile.
