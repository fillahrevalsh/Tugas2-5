# Sistem Penjualan Ayam Geprek (JavaFX MVC)

Aplikasi desktop manajemen menu, pelanggan, dan transaksi penjualan **Sistem Ayam Geprek** berbasis **JavaFX** dan **Maven**, yang telah direstrukturisasi ke dalam pola arsitektur **Model–View–Controller (MVC)** disertai pengujian unit menggunakan **JUnit 4**.

---

## 1. Tujuan Pengembangan & Refactoring

1. **Pemisahan Tanggung Jawab (*Separation of Concerns*)**: Memisahkan logika data/bisnis, tampilan antarmuka (FXML & dialog), serta pengendali alur interaksi pengguna ke dalam paket tersendiri.
2. **Kemudahan Pemeliharaan (*Maintainability*)**: Memecah kode monolitik menjadi kelas dan *helper method* yang ringkas (*Extract Method*) serta mengganti nilai berulang dengan konstanta (*Introduce Constant*).
3. **Keterujian (*Testability*)**: Memungkinkan pengujian otomatis pada lapisan `Model` tanpa bergantung pada komponen UI JavaFX.
4. **Persistensi Data**: Menyimpan dan memuat data pesanan serta pelanggan ke berkas biner (`.dat`), sekaligus mencatat riwayat transaksi ke berkas teks (`.txt`).

---

## 2. Struktur Direktori & Paket (MVC)

```text
SistemAyamGeprek/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/mycompany/sistemayamgeprek/
    │   │   ├── Launcher.java
    │   │   ├── SistemAyamGeprek.java
    │   │   ├── controller/
    │   │   │   ├── DashboardController.java
    │   │   │   └── LoginController.java
    │   │   ├── model/
    │   │   │   ├── AyamGeprek.java
    │   │   │   ├── GeprekBiasa.java
    │   │   │   ├── GeprekKeju.java
    │   │   │   ├── PaketGeprek.java
    │   │   │   ├── Pelanggan.java
    │   │   │   ├── PesananTidakDitemukanException.java
    │   │   │   ├── SistemAyamGeprekModel.java
    │   │   │   └── TransaksiPenjualan.java
    │   │   └── view/
    │   │       └── DialogHelper.java
    │   └── resources/fxml/
    │       ├── DashboardView.fxml
    │       └── LoginView.fxml
    └── test/
        └── java/com/mycompany/sistemayamgeprek/test/
            └── SistemAyamGeprekModelTest.java
```

---

## 3. Penjelasan Tiap Lapisan Arsitektur

### A. Lapisan Model (`com.mycompany.sistemayamgeprek.model`)
* **`AyamGeprek`**: Kelas induk abstrak (*abstract class*) yang merepresentasikan entitas menu dasar (nama, harga, kategori, tanggal masuk, status ketersediaan, rating, catatan) serta menerapkan `Serializable`.
* **`GeprekBiasa`, `GeprekKeju`, `PaketGeprek`**: Kelas turunan (*subclass*) yang mewarisi `AyamGeprek` dengan atribut spesifik masing-masing (level pedas, jenis keju, isi paket).
* **`Pelanggan` & `TransaksiPenjualan`**: Entitas data pelanggan (termasuk pola validasi email `POLA_EMAIL`) dan catatan transaksi penjualan.
* **`PesananTidakDitemukanException`**: *Custom exception* ketika pencarian nama menu tidak ditemukan.
* **`SistemAyamGeprekModel`**: Pusat pengelolaan data koleksi pesanan/pelanggan, validasi aturan bisnis (seperti rentang rating 1–5 dan pencarian pesanan), pemrosesan transaksi, serta penyimpanan/pemuatan berkas data.

### B. Lapisan View (`resources/fxml` & `com.mycompany.sistemayamgeprek.view`)
* **`LoginView.fxml`**: Tata letak antarmuka halaman autentikasi petugas.
* **`DashboardView.fxml`**: Tata letak antarmuka utama yang mencakup pengelolaan menu pesanan, data pelanggan, pencatatan transaksi, serta tampilan log transaksi.
* **`DialogHelper`**: Kelas utilitas untuk menampilkan dialog informasi, peringatan, galat (*error*), konfirmasi, dan input pengguna secara konsisten.

### C. Lapisan Controller (`com.mycompany.sistemayamgeprek.controller`)
* **`LoginController`**: Menangani validasi kredensial login petugas (`admin` / `1234`), efek interaktif tombol, serta pintasan reset formulir (`ESC`).
* **`DashboardController`**: Menghubungkan input dari `DashboardView.fxml` ke `SistemAyamGeprekModel` (CRUD pesanan, pencarian *live* & tepat, pemberian rating, pendaftaran pelanggan, transaksi, dan penyimpanan manual).

### D. Entry Point & Bootstrapper (`com.mycompany.sistemayamgeprek`)
* **`SistemAyamGeprek`**: Menginisialisasi `SistemAyamGeprekModel`, memuat data awal dari berkas, memuat tampilan FXML lewat `FXMLLoader`, menyuntikkan model ke controller (*Dependency Injection*), serta mendaftarkan pintasan `ESC` dan `Ctrl + S`.
* **`Launcher`**: Kelas pembungkus (*wrapper*) titik masuk aplikasi untuk memanggil `SistemAyamGeprek.main(args)`.

### E. Pengujian Unit (`com.mycompany.sistemayamgeprek.test`)
* **`SistemAyamGeprekModelTest`**: Menguji penambahan & pencarian pesanan, pelemparan `PesananTidakDitemukanException`, validasi batas rating, serta konsistensi simpan-muat data menggunakan berkas sementara (*temporary files*) berbasis **JUnit 4**.

---

## 4. Fitur Utama Aplikasi

* **Autentikasi Petugas**: Halaman login dengan validasi kredensial serta dukungan tombol `Enter` dan pintasan `ESC`.
* **Manajemen Menu Pesanan**: Tambah menu baru berdasarkan jenis (`Geprek Biasa`, `Geprek Keju`, `Paket Geprek`), pencarian langsung (*live search*), pencarian nama tepat (*exact search*), pemberian rating (1–5), detail item via klik ganda, serta penghapusan item.
* **Manajemen Pelanggan**: Pendaftaran pelanggan baru dengan validasi ID unik, panjang karakter, dan format email.
* **Transaksi & Log Otomatis**: Pencatatan transaksi penjualan yang otomatis menghasilkan struk dan memperbarui log transaksi.
* **Persistensi Otomatis & Manual**: Data tersimpan otomatis saat logout atau menutup aplikasi, serta dapat disimpan kapan saja melalui tombol simpan maupun pintasan `Ctrl + S`.

---

## 5. Cara Menjalankan Aplikasi & Pengujian

### Menjalankan Aplikasi (Apache NetBeans)
1. Buka proyek **`SistemAyamGeprek`** di Apache NetBeans.
2. Klik kanan pada proyek atau berkas **`Launcher.java`**, lalu pilih **Run** (`F6`) atau **Run File** (`Shift + F6`).
3. Masuk pada halaman login menggunakan:
   * **Username**: `admin`
   * **Password**: `1234`

### Menjalankan Unit Test (JUnit 4)
1. Buka berkas **`SistemAyamGeprekModelTest.java`** pada bagian **Test Packages**.
2. Klik kanan di dalam editor, lalu pilih **Test File** (`Ctrl + F6`).
3. Pastikan seluruh kasus uji (*test cases*) berstatus **Passed**.