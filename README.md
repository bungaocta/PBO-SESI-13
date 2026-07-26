# Aplikasi CLI Toko Retail (Java)

Aplikasi Command Line Interface (CLI) sederhana untuk mengelola data barang
di sebuah toko retail, dibuat menggunakan **Java (JDBC)** dan database
**SQLite** bernama `toko_retail`.

## Fitur (Menu)

```
MENU TOKO RETAIL

1. Tampil Semua Data
2. Tambah Data
3. Cari Data
4. Ubah Data
5. Hapus Data
0. Keluar
```

| No | Menu               | Keterangan                                                     |
|----|---------------------|------------------------------------------------------------------|
| 1  | Tampil Semua Data   | Menampilkan seluruh data barang dalam bentuk tabel                |
| 2  | Tambah Data         | Menambahkan data barang baru (kode, nama, harga, stok)            |
| 3  | Cari Data           | Mencari barang berdasarkan kode atau nama                         |
| 4  | Ubah Data           | Mengubah data barang berdasarkan kode barang                       |
| 5  | Hapus Data          | Menghapus data barang berdasarkan kode barang (dengan konfirmasi)  |
| 0  | Keluar              | Keluar dari aplikasi                                               |

## Struktur Database

Database: `toko_retail.db` (SQLite), dibuat otomatis saat aplikasi pertama
kali dijalankan (lewat JDBC, tidak perlu instal SQLite server terpisah).

Tabel `barang`:

| Kolom       | Tipe    | Keterangan                   |
|-------------|---------|-------------------------------|
| id          | INTEGER | Primary key, auto increment   |
| kode        | TEXT    | Kode barang (unik)            |
| nama_barang | TEXT    | Nama barang                    |
| harga       | INTEGER | Harga satuan barang            |
| stok        | INTEGER | Jumlah stok barang             |

Data awal (seed) yang otomatis dibuat:

| Kode | Nama Barang     | Harga | Stok |
|------|-----------------|-------|------|
| B001 | Roti Tawar      | 10000 | 100  |
| B002 | Malkist         | 2000  | 100  |
| B003 | Kopi Kapal Api  | 3000  | 100  |

## Teknologi

- Java (JDK 17+ direkomendasikan, sudah diuji di JDK 21)
- JDBC driver: [sqlite-jdbc](https://github.com/xerial/sqlite-jdbc) (sudah disediakan di folder `lib/`)

## Struktur Folder

```
toko-retail-cli-java/
├── src/
│   └── Main.java           # source code utama aplikasi
├── lib/
│   └── sqlite-jdbc.jar     # driver JDBC SQLite
├── bin/                    # hasil kompilasi (.class), dibuat otomatis
├── README.md
└── screenshots/            # screenshot tampilan menu 1-5
    ├── menu1_tampil_semua_data.png
    ├── menu2_tambah_data.png
    ├── menu3_cari_data.png
    ├── menu4_ubah_data.png
    └── menu5_hapus_data.png
```

## Cara Menjalankan

### 1. Kompilasi

```bash
javac -encoding UTF-8 -cp lib/sqlite-jdbc.jar -d bin src/Main.java
```

### 2. Jalankan

**Linux / macOS:**
```bash
java -cp "bin:lib/sqlite-jdbc.jar" Main
```

**Windows (gunakan `;` bukan `:`):**
```bash
java -cp "bin;lib/sqlite-jdbc.jar" Main
```

File database `toko_retail.db` akan otomatis terbentuk di folder tempat
aplikasi dijalankan, lengkap dengan 3 data barang awal.

> Catatan: tampilan border menu sengaja dibuat pakai karakter ASCII biasa
> (`+ - |`), bukan karakter Unicode box-drawing, supaya tidak muncul
> karakter aneh/rusak di Command Prompt atau PowerShell Windows yang
> code page default-nya bukan UTF-8.

## Cara Upload ke GitHub

```bash
# 1. Buat repository baru di github.com (misal: toko-retail-cli-java)

# 2. Di folder proyek ini, jalankan:
git init
git add .
git commit -m "Aplikasi CLI Toko Retail (Java) - menu 1-5"
git branch -M main
git remote add origin https://github.com/<username-anda>/toko-retail-cli-java.git
git push -u origin main
```

Setelah berhasil, salin link repository GitHub tersebut dan isikan pada
edlink sesuai instruksi tugas.

## Screenshot Tampilan Menu

### 1. Tampil Semua Data
![Menu 1](screenshots/menu1_tampil_semua_data.png)

### 2. Tambah Data
![Menu 2](screenshots/menu2_tambah_data.png)

### 3. Cari Data
![Menu 3](screenshots/menu3_cari_data.png)

### 4. Ubah Data
![Menu 4](screenshots/menu4_ubah_data.png)

### 5. Hapus Data
![Menu 5](screenshots/menu5_hapus_data.png)
