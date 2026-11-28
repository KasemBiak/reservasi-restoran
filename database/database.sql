-- =============================================
-- Database: Reservasi Restoran
-- Jalankan seluruh file ini di MySQL
-- =============================================

DROP DATABASE IF EXISTS reservasi_restoran;
CREATE DATABASE reservasi_restoran;
USE reservasi_restoran;

-- ---------- USERS (admin & pelanggan) ----------
CREATE TABLE users (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nama      VARCHAR(100) NOT NULL,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(100) NOT NULL,
    no_hp     VARCHAR(20),
    role      ENUM('admin','pelanggan') NOT NULL DEFAULT 'pelanggan'
);

-- ---------- MENU ----------
CREATE TABLE menu (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    nama_menu  VARCHAR(100) NOT NULL,
    kategori   ENUM('makanan','minuman','dessert') NOT NULL,
    harga      INT NOT NULL,
    status     ENUM('tersedia','habis') NOT NULL DEFAULT 'tersedia'
);

-- ---------- MEJA (kapasitas restoran) ----------
CREATE TABLE meja (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nomor_meja  VARCHAR(10) NOT NULL UNIQUE,
    kapasitas   INT NOT NULL,           -- jumlah kursi per meja
    status      ENUM('aktif','nonaktif') NOT NULL DEFAULT 'aktif'
);

-- ---------- SLOT WAKTU (sesi / jam operasional) ----------
CREATE TABLE slot_waktu (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nama_sesi     VARCHAR(50) NOT NULL,
    jam_mulai     TIME NOT NULL,
    jam_selesai   TIME NOT NULL,
    biaya         INT NOT NULL DEFAULT 0   -- biaya reservasi per sesi
);

-- ---------- RESERVASI ----------
CREATE TABLE reservasi (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT NOT NULL,
    meja_id       INT NOT NULL,
    slot_id       INT NOT NULL,
    tanggal       DATE NOT NULL,
    status        ENUM('aktif','dibatalkan','selesai') NOT NULL DEFAULT 'aktif',
    total_harga   INT NOT NULL DEFAULT 0,
    dibuat_pada   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)      ON DELETE CASCADE,
    FOREIGN KEY (meja_id) REFERENCES meja(id),
    FOREIGN KEY (slot_id) REFERENCES slot_waktu(id)
);

-- ---------- DETAIL RESERVASI (pre-order menu, opsional) ----------
CREATE TABLE detail_reservasi (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    reservasi_id  INT NOT NULL,
    menu_id       INT NOT NULL,
    jumlah        INT NOT NULL,
    subtotal      INT NOT NULL,
    FOREIGN KEY (reservasi_id) REFERENCES reservasi(id) ON DELETE CASCADE,
    FOREIGN KEY (menu_id)      REFERENCES menu(id)
);

-- =============================================
-- DATA DUMMY
-- =============================================

INSERT INTO users (nama, username, password, no_hp, role) VALUES
('Administrator', 'admin',   'admin123',  '081200000000', 'admin'),
('Pelanggan Satu',   'pelanggan1', 'pelanggan123', '081211111111', 'pelanggan'),
('Pelanggan Dua',    'pelanggan2', 'pelanggan123', '081222222222', 'pelanggan');

INSERT INTO menu (nama_menu, kategori, harga) VALUES
('Nasi Goreng Spesial', 'makanan', 25000),
('Ayam Bakar',          'makanan', 30000),
('Soto Ayam',           'makanan', 22000),
('Mie Goreng',          'makanan', 20000),
('Es Teh Manis',        'minuman',  5000),
('Es Jeruk',            'minuman',  7000),
('Kopi Hitam',          'minuman',  8000),
('Es Krim Vanila',      'dessert', 12000);

-- 20 meja: M01 - M20 (M01-M10 kapasitas 4, M11-M16 kapasitas 6, M17-M20 kapasitas 2)
INSERT INTO meja (nomor_meja, kapasitas) VALUES
('M01',4),('M02',4),('M03',4),('M04',4),('M05',4),
('M06',4),('M07',4),('M08',4),('M09',4),('M10',4),
('M11',6),('M12',6),('M13',6),('M14',6),('M15',6),('M16',6),
('M17',2),('M18',2),('M19',2),('M20',2);

INSERT INTO slot_waktu (nama_sesi, jam_mulai, jam_selesai, biaya) VALUES
('Siang', '11:00:00', '14:00:00', 10000),
('Sore',  '14:00:00', '17:00:00', 10000),
('Malam', '18:00:00', '21:00:00', 20000);

-- Contoh 1 reservasi
INSERT INTO reservasi (user_id, meja_id, slot_id, tanggal, total_harga) VALUES
(2, 1, 1, CURDATE(), 10000);
