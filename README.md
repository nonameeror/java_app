# Sistem Inventaris Gudang (CLI) — Java Spring Boot

Aplikasi **Sistem Inventaris Gudang berbasis Command-Line Interface (CLI)** yang dibangun menggunakan **Java** dan **Spring Boot** dengan penerapan konsep **Object-Oriented Programming (OOP)**, arsitektur berlapis (*layered architecture*), serta penyimpanan data lokal menggunakan file **JSON**.

---

## Fitur Utama

### Master Data
1. **Manajemen Master Barang (CRUD)** — Tambah, lihat, cari, ubah, dan hapus data barang lengkap dengan kode barang, kategori, lokasi rak, stok, stok minimum, dan satuan.
2. **Manajemen Kategori Barang** — CRUD kategori barang dengan validasi agar kategori yang masih digunakan oleh barang tidak dapat dihapus.
3. **Manajemen Lokasi Rak (*Bin Location*)** — Tambah, lihat, dan hapus lokasi rak dengan validasi kode rak unik serta perlindungan terhadap rak yang masih dipakai barang.
4. **Manajemen Master Supplier (CRUD)** — Tambah, lihat, cari, ubah, dan hapus data supplier.

### Transaksi & Stok
5. **Transaksi Barang Masuk (*Inbound*)** — Mencatat penambahan stok barang dari supplier beserta riwayat transaksi keseluruhan maupun per barang.
6. **Transaksi Barang Keluar (*Outbound*)** — Mencatat pengeluaran barang dengan validasi kecukupan stok dan pencatatan riwayat transaksi.
7. **Penyesuaian Stok (*Stock Opname / Adjustment*)** — Menyesuaikan stok sistem dengan stok fisik aktual beserta selisih perubahan, alasan, dan riwayat.

### Monitoring & Pencarian
8. **Peringatan Stok Menipis (*Low Stock Alert*)** — Menampilkan daftar barang dengan `stok <= minStok`.
9. **Peringatan Stok Habis (*Out of Stock Alert*)** — Menampilkan daftar barang dengan `stok == 0`.
10. **Pencarian Barang (*Search*)** — Mencari barang berdasarkan kode atau nama barang.

### Pengalaman CLI
- **Tabel ASCII Rapi (`TablePrinter`)** — Lebar kolom otomatis sejajar, pemotongan nama panjang (`...`), serta penandaan warna merah (`*`) untuk stok yang menipis.
- **Pagination Daftar Barang (`CliPaginator`)** — Membatasi tampilan menjadi **20 barang per halaman** (`PAGE_SIZE = 20`) dengan info halaman (`Halaman 1 dari 15 (Menampilkan 1-20 dari 300 barang)`) dan navigasi interaktif:
  - `N` — Halaman berikutnya (*Next*)
  - `P` — Halaman sebelumnya (*Prev*)
  - `1..N` — Lompat langsung ke nomor halaman tertentu
  - `0` atau `Q` — Kembali ke menu sebelumnya

---

## Teknologi yang Digunakan

- **Java** & **Spring Boot 4.2.0**
- **Gradle** (menggunakan Gradle Wrapper)
- **Jackson Databind 2.18.2** (serialisasi & deserialisasi JSON)
- **JUnit 5** (`spring-boot-starter-test`) untuk pengujian unit

---

## Struktur Proyek

```text
java_app/
├── README.md
└── demo/
    ├── build.gradle
    ├── gradlew / gradlew.bat
    ├── data/                                   # Penyimpanan data JSON lokal
    │   ├── items.json
    │   ├── categories.json
    │   ├── racks.json
    │   ├── suppliers.json
    │   ├── inbound_transactions.json
    │   ├── outbound_transactions.json
    │   └── stock_adjustments.json
    └── src/
        ├── main/java/ada/deh/demo/
        │   ├── DemoApplication.java            # Entry point Spring Boot
        │   ├── cli/                            # Menu CLI, TablePrinter, CliPaginator
        │   ├── config/                         # Konfigurasi Jackson ObjectMapper
        │   ├── model/                          # Entitas domain (BaseEntity, Item, Category, Rack, Supplier, Transaction)
        │   ├── repository/                     # Abstraksi CRUD & GenericJsonRepository
        │   └── service/                        # Logika bisnis & aturan alert (StockAlertRule)
        └── test/java/ada/deh/demo/             # Unit test (Service, TablePrinter, CliPaginator, Context)
```

---

## Penerapan Konsep OOP

- **Encapsulation**: Field model bersifat `private` dengan validasi pada setter (misalnya stok tidak boleh negatif).
- **Inheritance**: Entitas berbagi atribut dasar (`id`, `createdAt`, `updatedAt`) dari `BaseEntity`, dan transaksi berbagi struktur dasar dari `StockTransaction`.
- **Abstraction & Polymorphism**: Pemisahan interface dan implementasi pada layer `repository` dan `service`, serta penerapan strategi `StockAlertRule` (`LowStockAlertRule` dan `OutOfStockAlertRule`).
- **Generics & Modularity**: `GenericJsonRepository<T>` untuk operasi penyimpanan JSON dan `CliPaginator` (`Page<T>`) untuk pagination yang dapat dipakai ulang.

---

## Cara Menjalankan Aplikasi

Pastikan **Java (JDK)** sudah terpasang di sistem.

### 1. Masuk ke direktori proyek
```bash
cd demo
```

### 2. Jalankan aplikasi (CLI interaktif)

**Windows (PowerShell / CMD):**
```powershell
.\gradlew.bat bootRun
```

**Linux / macOS:**
```bash
./gradlew bootRun
```

---

## Menjalankan Unit Test

**Windows (PowerShell / CMD):**
```powershell
.\gradlew.bat test
```

**Linux / macOS:**
```bash
./gradlew test
```

---

## Konfigurasi Pagination

Jumlah data per halaman diatur melalui konstanta `PAGE_SIZE` di `demo/src/main/java/ada/deh/demo/cli/CliPaginator.java`:

```java
public static final int PAGE_SIZE = 20;
```

Ubah nilai tersebut (misalnya menjadi `10`) jika ingin menyesuaikan jumlah item yang ditampilkan per halaman.
