# Aplikasi Manajemen Jasa Event Organizer (Studi Kasus: Fariq Organizer)

Proyek Mata Kuliah **Pemrograman Desktop (TINFCW242108)** – Tahap 2 (Implementasi Aplikasi)  
Program Studi S1 Teknik Informatika, Fakultas Ilmu Komputer, Universitas Kuningan

- **Nama Mahasiswa:** Rizkya Ainizzahwa
- **NIM:** 20250810013
- **Kelas / Rombel:** TINFC-2025-03
- **Jalur Tema:** Jalur A – SDGs (Tujuan 8, Target 8.3)
- **Dosen Pengampu:** Rio Andriyat Krisdiawan, S.Kom., M.Kom.

## Fitur Utama (Tahap 2)
- **Login 3 Peran (Hash BCrypt):** Project Manager, Admin Keuangan, Koordinator Vendor dengan pembatasan menu sesuai peran.
- **4 Modul Master (CRUD + Cari):** Pengguna, Klien, Paket Event, dan Vendor.
- **Modul Transaksi Master–Detail:** Project Event & Rincian Anggaran (`setAutoCommit(false)`, `addBatch()`, `commit()`, `rollback()`).
- **Arsitektur & Keamanan:** Model–DAO–View + `util`, seluruh query memakai `PreparedStatement` & `try-with-resources`, konfigurasi basis data di `db.properties`.

## Cara Menjalankan
1. Import `20250810013_RizkyaAinizzahwa_Tahap2.sql` ke MySQL/MariaDB (XAMPP).
2. Sesuaikan konfigurasi koneksi di `FariqOrganizer/db.properties` bila perlu.
3. Buka folder `FariqOrganizer` di NetBeans IDE atau jalankan `FariqOrganizer/run.bat`.

## Akun Uji
| Peran | Username | Kata Sandi |
|---|---|---|
| Project Manager | `pm_fariq` | `pm123` |
| Admin Keuangan | `keuangan` | `keuangan123` |
| Koordinator Vendor | `koord_vendor` | `vendor123` |
