# Reservasi Restoran

Tugas Rancang (TR) - Aplikasi reservasi restoran berbasis GUI dan database.
Admin mengelola menu, meja, dan sesi waktu. Member memesan meja pada sesi tertentu.

## Teknologi

- Java (Swing) - NetBeans
- MySQL
- Git & GitHub

## Fitur

**Admin**
- Kelola menu (tambah, lihat, ubah, hapus) dan harga
- Kelola meja (kapasitas 20 meja) dan sesi waktu
- Melihat jadwal dan rekap transaksi member
- Menghapus admin lain

**Member**
- Memilih tanggal, sesi waktu, dan meja (hanya meja yang tersedia)
- Melihat pesanan dan riwayat transaksi
- Mengubah jadwal pesanan dan data pribadi
- Membatalkan pesanan (tanpa refund)

## Cara Menjalankan

1. Clone atau pull repo ini (bisa pakai CMD atau terminal VS Code jika pakai VS Code):
   - Clone (jika baru pertama kali):
     ```
     git clone [https://github.com/KasemBiak/reservasi-restoran](https://github.com/KasemBiak/reservasi-restoran)
     ```
   - Pull (jika sudah pernah clone sebelumnya):
     ```
     git pull
     ```
2. Buat database dan import skema:
   - Buka MySQL (bisa pakai XAMPP atau LARAGON atau sejenis bebas / phpMyAdmin / Workbench)
   - Jalankan seluruh isi file `database/database.sql`
3. Buka project di NetBeans: `File -> Open Project` -> pilih folder `RestoranApp`.
   **Jangan** membuat New Project sendiri.
4. Sesuaikan koneksi database (user dan password MySQL) di `reservasi/config/Koneksi.java`.
5. Pastikan library MySQL Connector ada di folder `lib/` dan terdaftar di `Libraries` project.
6. Run `reservasi.Main`.

## Akun Dummy

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Member | `member1` | `member123` |
| Member | `member2` | `member123` |

## Struktur Repo

```
reservasi-restoran/
├── README.md
├── .gitignore
├── database/
│   └── database.sql        # skema + data dummy
├── lib/                    # library (mysql-connector-j.jar)
└── RestoranApp/            # project NetBeans
    └── src/reservasi/
        ├── Main.java
        ├── config/
        │   └── Koneksi.java        # koneksi ke database
        ├── model/                  # wadah data (1 class = 1 tabel)
        │   ├── User.java
        │   ├── Menu.java
        │   ├── Meja.java
        │   ├── Waktu.java          # tabel slot_waktu
        │   └── Reservasi.java
        ├── dao/                    # semua query SQL (1 class = 1 tabel)
        │   ├── UserDAO.java
        │   ├── MenuDAO.java
        │   └── ReservasiDAO.java
        ├── view/
        │   ├── auth/               # login, register
        │   ├── admin/              # form admin
        │   └── member/             # form member
        └── util/                   # helper (validasi, format tanggal, dll.)
```

## Cara Kerja Kode

Alurnya selalu satu arah:

```
Form GUI (view)  ->  DAO  ->  Database
                      ^
                    Model
```

| Bagian | Tugasnya |
|---|---|
| **view** | Tampilan (form Swing). Hanya menerima input dan menampilkan hasil. **Tidak boleh ada SQL di sini.** |
| **dao** | Data Access Object: satu-satunya tempat yang menjalankan query ke database. |
| **model** | Wadah data. Satu objek mewakili satu baris tabel (misalnya `Menu` = satu baris tabel `menu`). |
| **config** | Pengaturan koneksi database. |
| **util** | Fungsi bantu yang dipakai banyak form. |

Contoh memakai DAO dari sebuah form:

```java
// mengambil semua menu
List<Menu> daftar = new MenuDAO().getAll();

// menambah menu
Menu m = new Menu();
m.setNamaMenu("Soto Ayam");
m.setKategori("makanan");
m.setHarga(22000);
m.setStatus("tersedia");
boolean berhasil = new MenuDAO().insert(m);
```

Method yang umum ada di setiap DAO:

| Method | Fungsi |
|---|---|
| `getAll()` | Mengambil semua data |
| `getById(id)` | Mengambil satu data |
| `insert(obj)` | Menambah data, mengembalikan `true` jika berhasil |
| `update(obj)` | Mengubah data, mengembalikan `true` jika berhasil |
| `delete(id)` | Menghapus data, mengembalikan `true` jika berhasil |

Method khusus di `ReservasiDAO`: `getMejaTersedia(tanggal, slotId)`, `getByUser(userId)`, `updateJadwal(...)`, dan `batalkan(id)`.

## Database

| Tabel | Isi | Class model |
|---|---|---|
| `users` | Admin dan member | `User` |
| `menu` | Daftar menu dan harga | `Menu` |
| `meja` | 20 meja beserta kapasitas | `Meja` |
| `slot_waktu` | Sesi (siang, sore, malam) dan biayanya | `Waktu` |
| `reservasi` | Pesanan member | `Reservasi` |
| `detail_reservasi` | Pre-order menu per pesanan (opsional) | - |

Catatan:
- Pembatalan pesanan **tidak menghapus baris**. Statusnya diubah menjadi `dibatalkan` supaya riwayat tetap ada.
- Nama class tidak harus sama dengan nama tabel (contoh: tabel `slot_waktu`, class `Waktu`).

## Konvensi Kode

- Nama class diawali huruf besar (`MenuDAO`), nama variabel dan method diawali huruf kecil (`getAll`).
- Beri nama komponen GUI yang jelas: `btnSimpan`, `txtNamaMenu`, `tblMenu`, `cmbSesi`. **Bukan** `jButton1` atau `jTextField3`.
- Query SQL memakai `PreparedStatement`, tidak menggabungkan string input langsung.
- Tiap anggota hanya mengubah folder bagiannya sendiri untuk menghindari konflik saat merge.
- Kalau perlu mengubah file milik orang lain (misalnya menambah kolom di model), kabari di grup dulu.

## Alur Kerja Git

Satu siklus kerja:

```
git checkout main
git pull origin main                  # 1. ambil perubahan terbaru
git checkout -b feature/nama-fitur    # 2. buat branch (sekali di awal)
# ... koding ...
git add .
git commit -m "tambah CRUD menu admin"   # 3. commit dengan pesan jelas
git push origin feature/nama-fitur       # 4. push branch kamu
```

Setelah push, buka GitHub lalu buat **Pull Request** ke `main`. Ketua akan me-review dan merge.

Contoh nama branch: `feature/auth`, `feature/database`, `feature/admin-gui`, `feature/member-gui`.

Aturan:
- **Jangan push langsung ke `main`.**
- Pesan commit harus jelas, contoh `tambah CRUD menu admin`, bukan `update` atau `fix`.
- Sebelum mulai kerja dan sebelum push, selalu `git pull origin main`.
- Jangan commit folder `nbproject/private/`, `build/`, dan `dist/` (sudah ada di `.gitignore`).
- Kalau muncul konflik saat merge, jangan panik: bilang ke ketua dan selesaikan bareng.

## Masalah Umum

| Masalah | Penyebab dan solusi |
|---|---|
| `Koneksi gagal` di Output | MySQL belum jalan, atau user/password di `Koneksi.java` berbeda. Nyalakan MySQL dan sesuaikan isinya. |
| `Unknown database 'reservasi_restoran'` | `database.sql` belum di-import. Jalankan dulu filenya. |
| Error `missing library` saat membuka project | Jar MySQL Connector tidak ada di `lib/`. Pastikan sudah `git pull` dan file jar ada. |
| `Communications link failure` | Port MySQL tidak 3306 atau MySQL mati. Cek port di XAMPP / MySQL Workbench. |
| Push ditolak (`rejected`) | Ada perubahan baru di GitHub. Jalankan `git pull origin main` dulu, lalu push lagi. |
