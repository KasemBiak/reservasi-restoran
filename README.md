# Reservasi Restoran

Tugas Rancang (TR) - Aplikasi reservasi restoran berbasis GUI (Java Swing) dan database MySQL.

## Anggota Tim

| Nama | Peran | Branch |
|---|---|---|
| (isi nama) | Ketua / Integrator + Auth | `feature/auth` |
| (isi nama) | Database & Backend | `feature/database` |
| (isi nama) | GUI Admin | `feature/admin-gui` |
| (isi nama) | GUI Member | `feature/member-gui` |

## Teknologi

- Java (Swing) - NetBeans
- MySQL
- Git & GitHub

## Cara Menjalankan

1. Clone repo ini:
   ```
   git clone <url-repo>
   ```
2. Buat database dan import skema:
   - Buka MySQL (XAMPP / phpMyAdmin / Workbench)
   - Jalankan isi file `database/database.sql`
3. Buka project di NetBeans: `File -> Open Project` -> pilih folder project (`RestoranApp`).
4. Sesuaikan koneksi database (host, user, password) di `reservasi/config/Koneksi.java`.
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
        ├── config/         # koneksi database
        ├── model/          # User, Menu, Meja, SlotWaktu, Reservasi
        ├── dao/            # query CRUD
        ├── view/
        │   ├── auth/       # login, register
        │   ├── admin/      # form admin
        │   └── member/     # form member
        └── util/           # helper
```

## Aturan Kerja Tim

- Jangan push langsung ke `main`. Kerjakan di branch sendiri, lalu buat Pull Request.
- Pesan commit harus jelas, contoh: `tambah CRUD menu admin`, bukan `update`.
- Sebelum mulai kerja: `git pull origin main`.
- Jangan commit folder `nbproject/private/`, `build/`, dan `dist/`.
