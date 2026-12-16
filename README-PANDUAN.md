# SMART LIBRARY — Java + MySQL + Scan Barcode HP

## Fitur
- Pendataan buku (barcode unik, judul, penulis, kategori, stok)
- Pendataan anggota
- Peminjaman buku dengan tanggal jatuh tempo
- Pengembalian buku melalui barcode
- Perhitungan denda otomatis
- Riwayat transaksi dan ringkasan laporan
- Penandaan pembayaran denda
- Tampilan responsif untuk laptop dan HP

## Teknologi
- Java 17
- Spring Boot 3.4.5
- Spring Data JPA / Hibernate
- MySQL atau MariaDB XAMPP
- HTML, Bootstrap, JavaScript
- html5-qrcode untuk kamera browser

## Persiapan
1. Instal JDK 17 atau lebih baru.
2. Instal Maven 3.6+.
3. Instal VS Code dan Extension Pack for Java (opsional tetapi disarankan).
4. Instal XAMPP, lalu jalankan MySQL.
5. Buat database `smart_library` melalui phpMyAdmin atau jalankan `database/schema.sql`.

## Konfigurasi database
Buka `src/main/resources/application.properties`.
Default XAMPP:
- username: `root`
- password: kosong

Jika MySQL menggunakan password, ubah `spring.datasource.password=`.

## Menjalankan aplikasi
1. Ekstrak ZIP.
2. Buka folder `Smart-Library-Full` di VS Code.
3. Pastikan MySQL XAMPP aktif.
4. Buka Terminal pada folder yang berisi `pom.xml`.
5. Jalankan: `mvn spring-boot:run`
6. Tunggu hingga Spring Boot menampilkan `Started SmartLibraryApplication`.
7. Buka `http://localhost:8080`.

Spring Boot membuat tabel otomatis karena konfigurasi `spring.jpa.hibernate.ddl-auto=update`.

## Membuka melalui HP
1. Laptop dan HP harus berada pada Wi-Fi yang sama.
2. Jalankan `ipconfig` di Command Prompt laptop.
3. Catat IPv4 Address laptop, misalnya `192.168.1.10`.
4. Izinkan Java/Maven menerima koneksi pada Windows Firewall jika diminta.
5. Buka browser HP dan akses `http://192.168.1.10:8080`.

### Penting tentang kamera HP
Saat menu Transaksi diklik, aplikasi otomatis meminta izin kamera dan memulai pemindaian. Browser modern hanya mengizinkan akses kamera pada secure context (umumnya HTTPS atau localhost). Alamat IP lokal dengan HTTP seperti `http://192.168.1.10:8080` biasanya tidak diizinkan mengakses kamera.
Untuk scan langsung dari HP, gunakan salah satu:
- Deploy aplikasi ke hosting yang menyediakan HTTPS; atau
- Siapkan HTTPS lokal dengan sertifikat tepercaya pada perangkat HP dan laptop.
Untuk pengujian lokal tanpa HTTPS, masukkan barcode secara manual. Jika dibuka dari laptop dengan `localhost`, kamera laptop dapat bekerja.

Library `html5-qrcode` dimuat dari CDN, sehingga koneksi internet diperlukan untuk memuat library tersebut.

## Cara merakit / menyiapkan barcode
Tidak ada rangkaian elektronik yang perlu dirakit untuk pilihan phone-only. Smartphone bertindak sebagai alat pemindai kamera, laptop menjalankan server, dan MySQL menyimpan data.
1. Menu Buku otomatis membuat kode berurutan, mulai dari `BK001`, `BK002`, `BK003`, dan seterusnya.
2. Aplikasi otomatis menggambar barcode Code 128 yang berisi kode buku tersebut (misalnya garis barcode untuk teks `BK001`).
3. Cetak dan tempel label barcode pada buku.
4. Simpan buku dengan kode barcode yang sudah dibuat.
5. Daftarkan anggota melalui menu Anggota.
6. Untuk meminjam: menu Transaksi → scan barcode → isi kode anggota → tentukan lama pinjam → Catat peminjaman.
7. Untuk mengembalikan: scan barcode yang sama → Catat pengembalian.
8. Lihat riwayat, denda, dan ringkasan pada menu Laporan & Denda.

## Aturan denda
- Lama pinjam default 7 hari (dapat diatur 1–30 hari saat transaksi).
- Denda Rp1.000 per hari keterlambatan.
- Tarif dapat diubah di `LibraryController.java`, konstanta `FINE_PER_DAY`.
- Denda hanya dibuat jika ada keterlambatan.
- Petugas dapat menandai denda sebagai lunas pada menu Laporan & Denda.

## Endpoint API
- `GET /api/barcodes/generate`
- `GET /api/books`
- `POST /api/books`
- `PUT /api/books/{id}`
- `DELETE /api/books/{id}`
- `GET /api/members`
- `POST /api/members`
- `PUT /api/members/{id}`
- `DELETE /api/members/{id}`
- `POST /api/borrow`
- `POST /api/return`
- `GET /api/loans`
- `GET /api/fines`
- `POST /api/fines/{id}/pay`
- `GET /api/reports`

## Catatan keamanan dan batasan prototipe
Ini prototipe pembelajaran untuk jaringan lokal. Belum memiliki login/otorisasi, backup otomatis, audit log, atau perlindungan untuk penggunaan publik. Jangan membuka port server ke internet tanpa menambahkan autentikasi, HTTPS, validasi, dan konfigurasi keamanan yang sesuai.
