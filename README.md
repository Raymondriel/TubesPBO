# Sistem Kostopia

Aplikasi manajemen kos (Java Swing + JDBC + MySQL/MariaDB). Role: **Pemilik** dan **Penyewa**.

## Cara menjalankan
1. Nyalakan MySQL (XAMPP > Start MySQL).
2. Import `database/kostopia.sql` (phpMyAdmin > tab Import).
   **PERHATIAN: script ini menghapus database `kostopia` yang lama.** Backup dulu bila perlu.
3. Jalankan `java -jar Kostopia.jar` (Java 8 ke atas).

Koneksi: `localhost:3306`, user `root`, password kosong. Jika berbeda, ubah
`src/dao/DatabaseConnection.java`, lalu jalankan `build.bat`.

## Akun contoh
| Role | Email | Password |
|---|---|---|
| Pemilik | budi@kostopia.com | pemilik123 |
| Penyewa | ani@gmail.com | penyewa123 |
| Penyewa | citra@gmail.com | penyewa123 |
| Penyewa | doni@gmail.com | penyewa123 |

## Isi folder
- `src/` kode (model, view, dao, contracts, exception, util)
- `database/` skrip SQL
- `lib/` driver JDBC (MariaDB Connector/J 2.7.6, kompatibel dengan MySQL/MariaDB di XAMPP)
- `diagram/` use case, class diagram, ERD, tabel relasi (buka di draw.io)
- `Laporan_Kostopia.docx` laporan
- `Kostopia.jar` program siap jalan
- `build.bat` membuat ulang jar (Windows)
