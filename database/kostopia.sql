-- PERHATIAN: script ini menghapus database lama lalu membuatnya ulang.
DROP DATABASE IF EXISTS kostopia;
CREATE DATABASE kostopia;
USE kostopia;

CREATE TABLE IF NOT EXISTS user (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    role ENUM('Pemilik', 'Penyewa') NOT NULL
);

CREATE TABLE IF NOT EXISTS kategori_kamar (
    id_kategori INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(50) NOT NULL,
    deskripsi TEXT
);

CREATE TABLE IF NOT EXISTS kamar (
    id_kamar INT AUTO_INCREMENT PRIMARY KEY,
    id_user INT NOT NULL,
    id_kategori INT NOT NULL,
    nomor_kamar VARCHAR(20) NOT NULL UNIQUE,
    status_kamar ENUM('Tersedia', 'Terisi', 'Perbaikan') NOT NULL DEFAULT 'Tersedia',
    harga DOUBLE NOT NULL,
    fasilitas TEXT,
    FOREIGN KEY (id_user) REFERENCES user(id_user) ON DELETE CASCADE,
    FOREIGN KEY (id_kategori) REFERENCES kategori_kamar(id_kategori) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS penyewaan (
    id_pemesanan INT AUTO_INCREMENT PRIMARY KEY,
    id_user INT NOT NULL,
    id_kamar INT NOT NULL,
    tanggal_pesan DATE NOT NULL,
    tanggal_mulai DATE NOT NULL,
    tanggal_selesai DATE NOT NULL,
    status_pemesanan ENUM('Pending', 'Aktif', 'Selesai', 'Batal') NOT NULL DEFAULT 'Aktif',
    FOREIGN KEY (id_user) REFERENCES user(id_user) ON DELETE RESTRICT,
    FOREIGN KEY (id_kamar) REFERENCES kamar(id_kamar) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS tagihan (
    id_tagihan INT AUTO_INCREMENT PRIMARY KEY,
    id_pemesanan INT NOT NULL,
    tanggal_tagihan DATE NOT NULL,
    jatuh_tempo DATE NOT NULL,
    total_tagihan DOUBLE NOT NULL,
    status_tagihan ENUM('Belum Lunas', 'Lunas') NOT NULL DEFAULT 'Belum Lunas',
    FOREIGN KEY (id_pemesanan) REFERENCES penyewaan(id_pemesanan) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS pembayaran (
    id_pembayaran INT AUTO_INCREMENT PRIMARY KEY,
    id_tagihan INT NOT NULL,
    tanggal_bayar DATE NOT NULL,
    jumlah_bayar DOUBLE NOT NULL,
    metode_pembayaran VARCHAR(50) NOT NULL,
    bukti_pembayaran VARCHAR(255),
    FOREIGN KEY (id_tagihan) REFERENCES tagihan(id_tagihan) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS komplain (
    id_komplain INT AUTO_INCREMENT PRIMARY KEY,
    id_user INT NOT NULL,
    judul VARCHAR(150) NOT NULL,
    deskripsi TEXT NOT NULL,
    tanggal_komplain DATE NOT NULL,
    status_komplain ENUM('Diajukan', 'Diproses', 'Selesai') NOT NULL DEFAULT 'Diajukan',
    tanggapan TEXT,
    FOREIGN KEY (id_user) REFERENCES user(id_user) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS pengeluaran (
    id_pengeluaran INT AUTO_INCREMENT PRIMARY KEY,
    id_user INT NOT NULL,
    id_kamar INT NULL,
    kategori_pengeluaran VARCHAR(50) NOT NULL,
    tanggal_pengeluaran DATE NOT NULL,
    jumlah DOUBLE NOT NULL,
    keterangan TEXT,
    FOREIGN KEY (id_user) REFERENCES user(id_user) ON DELETE RESTRICT,
    FOREIGN KEY (id_kamar) REFERENCES kamar(id_kamar) ON DELETE SET NULL
);

INSERT INTO user (nama, email, password, no_hp, role) VALUES
('Budi Santoso', 'budi@kostopia.com', SHA2('pemilik123',256), '081234567890', 'Pemilik'),
('Ani Wijaya', 'ani@gmail.com', SHA2('penyewa123',256), '081298765432', 'Penyewa'),
('Citra Lestari', 'citra@gmail.com', SHA2('penyewa123',256), '081345678901', 'Penyewa'),
('Doni Pratama', 'doni@gmail.com', SHA2('penyewa123',256), '081456789012', 'Penyewa');

INSERT INTO kategori_kamar (nama_kategori, deskripsi) VALUES
('Reguler', 'Kamar standar dengan kasur, lemari, meja belajar, dan kipas angin'),
('VIP', 'Kamar eksklusif dengan AC, WiFi kecepatan tinggi, kamar mandi dalam, dan TV');

INSERT INTO kamar (id_user, id_kategori, nomor_kamar, status_kamar, harga, fasilitas) VALUES
(1, 1, 'A-101', 'Tersedia', 850000, 'Kasur Single, Lemari, Meja, Kipas Angin'),
(1, 1, 'A-102', 'Terisi', 900000, 'Kasur Single, Lemari, Meja, Kipas Angin, Jendela Luar'),
(1, 2, 'B-201', 'Tersedia', 1500000, 'AC, WiFi, Kamar Mandi Dalam, Kasur Queen, TV'),
(1, 2, 'B-202', 'Perbaikan', 1600000, 'AC, WiFi, Kamar Mandi Dalam, Water Heater, Balkon');

INSERT INTO penyewaan (id_user, id_kamar, tanggal_pesan, tanggal_mulai, tanggal_selesai, status_pemesanan) VALUES
(2, 2, '2026-12-01', '2026-12-01', '2027-01-01', 'Aktif');

INSERT INTO tagihan (id_pemesanan, tanggal_tagihan, jatuh_tempo, total_tagihan, status_tagihan) VALUES
(1, '2026-12-01', '2026-12-05', 900000, 'Lunas');

INSERT INTO pembayaran (id_tagihan, tanggal_bayar, jumlah_bayar, metode_pembayaran, bukti_pembayaran) VALUES
(1, '2026-12-02', 900000, 'Transfer Bank', 'TRF-20261202-001.jpg');

INSERT INTO komplain (id_user, judul, deskripsi, tanggal_komplain, status_komplain, tanggapan) VALUES
(2, 'Lampu Kamar Redup', 'Lampu utama di kamar A-102 mulai berkedip dan redup sejak kemarin malam.', '2026-12-10', 'Diproses', 'Teknisi akan mengganti lampu sore ini.'),
(3, 'WiFi Lambat di Lantai 2', 'Koneksi WiFi sering putus saat malam hari.', '2026-12-12', 'Diajukan', NULL);

INSERT INTO pengeluaran (id_user, id_kamar, kategori_pengeluaran, tanggal_pengeluaran, jumlah, keterangan) VALUES
(1, NULL, 'Listrik', '2026-12-05', 350000, 'Tagihan listrik area umum'),
(1, 2, 'Perbaikan', '2026-12-11', 50000, 'Ganti lampu kamar A-102');
