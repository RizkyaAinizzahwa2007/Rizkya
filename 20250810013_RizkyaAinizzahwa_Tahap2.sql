-- ============================================================================
-- Skrip Basis Data Proyek Tahap 2 - Pemrograman Desktop (TINFCW242108)
-- Judul Proyek : Aplikasi Manajemen Jasa Event Organizer (Studi Kasus: Fariq Organizer)
-- Mahasiswa    : Rizkya Ainizzahwa (20250810013) - TINFC-2025-03
-- Basis Data   : db_fariq_organizer (MySQL / MariaDB)
-- ============================================================================

DROP DATABASE IF EXISTS db_fariq_organizer;
CREATE DATABASE db_fariq_organizer
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE db_fariq_organizer;

-- ----------------------------------------------------------------------------
-- 1. Tabel Pengguna (tbl_pengguna)
-- ----------------------------------------------------------------------------
CREATE TABLE tbl_pengguna (
    id_pengguna    INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,
    nama_lengkap   VARCHAR(100) NOT NULL,
    peran          ENUM('Project Manager', 'Admin Keuangan', 'Koordinator Vendor') NOT NULL,
    status_aktif   TINYINT(1)   NOT NULL DEFAULT 1,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. Tabel Klien (tbl_klien)
-- ----------------------------------------------------------------------------
CREATE TABLE tbl_klien (
    id_klien       INT AUTO_INCREMENT PRIMARY KEY,
    nama_klien     VARCHAR(100) NOT NULL,
    instansi       VARCHAR(100) NULL,
    no_telepon     VARCHAR(20)  NOT NULL,
    email          VARCHAR(100) NULL,
    alamat         TEXT         NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. Tabel Paket Event (tbl_paket_event)
-- ----------------------------------------------------------------------------
CREATE TABLE tbl_paket_event (
    id_paket       INT AUTO_INCREMENT PRIMARY KEY,
    nama_paket     VARCHAR(100)   NOT NULL,
    deskripsi      TEXT           NULL,
    harga_dasar    DECIMAL(15,2)  NOT NULL,
    created_at     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_paket_harga CHECK (harga_dasar >= 0)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. Tabel Vendor (tbl_vendor)
-- ----------------------------------------------------------------------------
CREATE TABLE tbl_vendor (
    id_vendor      INT AUTO_INCREMENT PRIMARY KEY,
    nama_vendor    VARCHAR(100) NOT NULL,
    kategori       VARCHAR(50)  NOT NULL,
    kontak         VARCHAR(20)  NOT NULL,
    alamat         TEXT         NULL,
    status_aktif   TINYINT(1)   NOT NULL DEFAULT 1,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. Tabel Project Event (tbl_project_event) - Header Transaksi
-- ----------------------------------------------------------------------------
CREATE TABLE tbl_project_event (
    id_project           INT AUTO_INCREMENT PRIMARY KEY,
    kode_project         VARCHAR(20)    NOT NULL UNIQUE,
    nama_event           VARCHAR(150)   NOT NULL,
    id_klien             INT            NOT NULL,
    id_paket             INT            NOT NULL,
    tanggal_event        DATE           NOT NULL,
    lokasi_event         VARCHAR(150)   NOT NULL,
    anggaran_disepakati  DECIMAL(15,2)  NOT NULL,
    total_anggaran       DECIMAL(15,2)  NOT NULL DEFAULT 0.00,
    status_project       ENUM('Perencanaan', 'Persiapan', 'Berlangsung', 'Selesai', 'Dibatalkan')
                                        NOT NULL DEFAULT 'Perencanaan',
    persentase_progres   INT            NOT NULL DEFAULT 0,
    id_pengguna          INT            NOT NULL,
    created_at           TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_project_anggaran CHECK (anggaran_disepakati >= 0 AND total_anggaran >= 0),
    CONSTRAINT chk_project_progres  CHECK (persentase_progres BETWEEN 0 AND 100),
    CONSTRAINT fk_project_klien     FOREIGN KEY (id_klien)
        REFERENCES tbl_klien(id_klien) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_project_paket     FOREIGN KEY (id_paket)
        REFERENCES tbl_paket_event(id_paket) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_project_pengguna  FOREIGN KEY (id_pengguna)
        REFERENCES tbl_pengguna(id_pengguna) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. Tabel Detail Anggaran (tbl_detail_anggaran) - Detail Transaksi
-- ----------------------------------------------------------------------------
CREATE TABLE tbl_detail_anggaran (
    id_detail         INT AUTO_INCREMENT PRIMARY KEY,
    id_project        INT            NOT NULL,
    id_vendor         INT            NULL,
    nama_item         VARCHAR(150)   NOT NULL,
    jumlah            INT            NOT NULL,
    harga_satuan      DECIMAL(15,2)  NOT NULL,
    subtotal          DECIMAL(15,2)  NOT NULL,
    status_item       ENUM('Belum Dipesan', 'Dipesan', 'Selesai')
                                     NOT NULL DEFAULT 'Belum Dipesan',
    nilai_vendor      TINYINT        NULL,
    catatan_evaluasi  TEXT           NULL,
    CONSTRAINT chk_detail_jumlah    CHECK (jumlah >= 1),
    CONSTRAINT chk_detail_harga     CHECK (harga_satuan >= 0 AND subtotal >= 0),
    CONSTRAINT chk_detail_nilai     CHECK (nilai_vendor IS NULL OR (nilai_vendor BETWEEN 1 AND 5)),
    CONSTRAINT fk_detail_project    FOREIGN KEY (id_project)
        REFERENCES tbl_project_event(id_project) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_detail_vendor     FOREIGN KEY (id_vendor)
        REFERENCES tbl_vendor(id_vendor) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- DATA UJI (SEED DATA)
-- Password default semua akun uji:
--   pm_fariq     / pm123
--   keuangan     / keuangan123
--   koord_vendor / vendor123
-- (Disimpan dalam format hash BCrypt $2a$10$...)
-- ============================================================================

INSERT INTO tbl_pengguna (username, password_hash, nama_lengkap, peran, status_aktif) VALUES
('pm_fariq',     '$2a$10$Mcs1yacfNHDf0LKwL0IEc.5VydrorFTjeyScdAwrcZVrPUrlKtEsO', 'Fariq Hidayat',  'Project Manager',    1),
('keuangan',     '$2a$10$PCMaH9CcPIxeS75zN7HtT.bL9FjNk5wnyRwSsYU5OW/ajGHX3TyPi', 'Siti Rahmawati', 'Admin Keuangan',     1),
('koord_vendor', '$2a$10$CfIQrRMYamn1gWwHkQVLVu3KVaJ1lLwyny6ik.mVL6eHy0dhzpRCW', 'Dedi Kurniawan', 'Koordinator Vendor', 1);

INSERT INTO tbl_klien (nama_klien, instansi, no_telepon, email, alamat) VALUES
('Andi Pratama',       'Keluarga Pratama',            '081223344551', 'andi.pratama@email.com',   'Jl. Siliwangi No. 45, Kuningan'),
('Dr. Rina Kusuma',    'Universitas Kuningan',        '081324455662', 'rina.kusuma@uniku.ac.id',  'Jl. Cut Nyak Dhien No. 36A, Cijoho, Kuningan'),
('Budi Santoso',       'PT Kuningan Sejahtera',       '082112233443', 'budi@kuningansejahtera.id','Jl. Veteran No. 12, Kuningan'),
('Nadia Putri',        'Keluarga Putri',              '085223344554', 'nadia.putri@email.com',    'Jl. Raya Kadugede No. 88, Kuningan'),
('Hendra Wijaya',      'Dinas Pariwisata Kuningan',   '081998877665', 'hendra@dispar.kuningan.go.id','Jl. RE Martadinata No. 20, Kuningan');

INSERT INTO tbl_paket_event (nama_paket, deskripsi, harga_dasar) VALUES
('Paket Pernikahan Silver',   'Dekorasi pelaminan standar, MC, tata suara 3000W, dan dokumentasi foto/video', 25000000.00),
('Paket Pernikahan Gold',     'Dekorasi lengkap, katering 500 pax, tata suara 5000W, MC, dan dokumentasi lengkap', 55000000.00),
('Paket Seminar & Workshop',  'Sound system indoor, backdrop panggung, dokumentasi, dan konsumsi peserta', 15000000.00),
('Paket Corporate Gathering', 'Konsep acara perusahaan, panggung hiburan, katering prasmanan, dan dokumentasi', 35000000.00);

INSERT INTO tbl_vendor (nama_vendor, kategori, kontak, alamat, status_aktif) VALUES
('Catering Rasa Sunda',     'Katering',    '081234567801', 'Jl. Ahmad Yani No. 14, Kuningan', 1),
('Pesona Dekorasi Kuningan','Dekorasi',    '081234567802', 'Jl. Raya Cigugur No. 7, Kuningan', 1),
('Gema Sound & Lighting',   'Tata Suara',  '081234567803', 'Jl. Otista No. 31, Kuningan', 1),
('Lensa Abadi Studio',      'Dokumentasi', '081234567804', 'Jl. Dewi Sartika No. 9, Kuningan', 1),
('Tenda & Panggung Jaya',   'Perlengkapan','081234567805', 'Jl. Raya Cilimus No. 52, Kuningan', 1);

INSERT INTO tbl_project_event
    (kode_project, nama_event, id_klien, id_paket, tanggal_event, lokasi_event,
     anggaran_disepakati, total_anggaran, status_project, persentase_progres, id_pengguna)
VALUES
('PRJ-2026-001', 'Resepsi Pernikahan Andi & Sinta',     1, 2, '2026-11-15', 'Gedung Pertemuan Kuningan', 55000000.00, 49500000.00, 'Persiapan',   75, 1),
('PRJ-2026-002', 'Seminar Nasional Teknologi Informasi', 2, 3, '2026-11-22', 'Auditorium FKOM Uniku',     18000000.00, 15500000.00, 'Perencanaan', 40, 1),
('PRJ-2026-003', 'Annual Gathering PT Kuningan Sejahtera',3, 4, '2026-12-05', 'Hotel Prima Sangkanhurip', 38000000.00, 32000000.00, 'Selesai',    100, 1);

INSERT INTO tbl_detail_anggaran
    (id_project, id_vendor, nama_item, jumlah, harga_satuan, subtotal, status_item, nilai_vendor, catatan_evaluasi)
VALUES
(1, 1, 'Katering Prasmanan 500 Pax',        500,    55000.00, 27500000.00, 'Dipesan',       NULL, NULL),
(1, 2, 'Dekorasi Pelaminan & Gate Masuk',     1, 12000000.00, 12000000.00, 'Dipesan',       NULL, NULL),
(1, 3, 'Sound System 5000W & Lighting',       1,  4500000.00,  4500000.00, 'Selesai',          5, 'Pemasangan tepat waktu dan kualitas audio jernih'),
(1, 4, 'Dokumentasi Foto & Video Cinematic',  1,  5500000.00,  5500000.00, 'Dipesan',       NULL, NULL),
(2, 3, 'Sound System Indoor & Proyektor',     1,  3500000.00,  3500000.00, 'Dipesan',       NULL, NULL),
(2, 1, 'Snack Box & Makan Siang 200 Peserta',200,   45000.00,  9000000.00, 'Belum Dipesan', NULL, NULL),
(2, 4, 'Dokumentasi & Live Streaming',        1,  3000000.00,  3000000.00, 'Belum Dipesan', NULL, NULL),
(3, 1, 'Katering Gathering 300 Pax',        300,    60000.00, 18000000.00, 'Selesai',          5, 'Makanan lezat dan pelayanan rapi'),
(3, 2, 'Dekorasi Panggung Corporate',         1,  8000000.00,  8000000.00, 'Selesai',          4, 'Sesuai tema, sedikit keterlambatan bongkar'),
(3, 5, 'Panggung & Tenda VIP',                1,  6000000.00,  6000000.00, 'Selesai',          5, 'Konstruksi kokoh dan bersih');
