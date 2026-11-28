# ASALAGA — Multi-Role Sports Venue Booking & Management App

**ASALAGA** adalah aplikasi mobile Android berbasis **Java** yang dirancang untuk mempermudah pencarian *venue* olahraga, pemesanan (*booking*) slot lapangan secara terstruktur, serta pengelolaan transaksi dan bukti pembayaran. Aplikasi ini mendukung tiga peran pengguna utama (**Customer**, **Owner**, dan **Admin**) dalam satu ekosistem terintegrasi.

## Daftar Isi

* [Tentang Proyek](#tentang-proyek)
* [Peran & Fitur Utama](#peran--fitur-utama)
* [Arsitektur & Struktur Direktori](#arsitektur--struktur-direktori)
* [Model Data & Lapisan Database](#model-data--lapisan-database)
* [Teknologi yang Digunakan](#teknologi-yang-digunakan)
* [Cara Menjalankan Proyek](#cara-menjalankan-proyek)

## Tentang Proyek

Pengelolaan pemesanan lapangan olahraga sering kali terkendala pencatatan jadwal manual dan verifikasi pembayaran yang lambat. **ASALAGA** hadir sebagai solusi digital dengan memisahkan alur kerja antarpengguna: pelanggan dapat memesan slot waktu yang tersedia (*available/booked*), pemilik *venue* dapat mengelola daftar lapangan beserta tarif dan jadwalnya, sedangkan administrator mengawasi seluruh akun pengguna dan *venue* yang terdaftar.

## Peran & Fitur Utama

### 1. Autentikasi & Profil (`auth` & `ProfileActivity`)
* **Registrasi & Login (`LoginActivity`, `RegisterActivity`):** Pendaftaran akun baru dan autentikasi masuk sesuai peran pengguna.
* **Manajemen Sesi (`SessionManager`):** Menyimpan status login dan identitas pengguna aktif secara lokal.
* **Manajemen Profil (`ProfileActivity`, `CustomerProfileFragment`):** Melihat dan memperbarui informasi akun pengguna.

### 2. Pelanggan / Customer (`ui/customer`)
* **Eksplorasi Venue (`CustomerHomeFragment`):** Menjelajahi daftar *venue* olahraga berdasarkan kategori cabang olahraga (*Futsal*, *Badminton*, *Basketball*, *Tennis*).
* **Detail Venue & Lapangan (`VenueDetailsActivity`):** Melihat informasi fasilitas, daftar lapangan (*courts*), dan harga sewa.
* **Pemesanan & Slot Waktu (`BookingActivity`):** Memilih tanggal serta slot waktu yang tersedia dengan indikator visual status slot (*unselected*, *selected*, *booked*).
* **Riwayat Booking & Pembayaran (`CustomerBookingsFragment`):** Memantau status pesanan (*Pending*, *Confirmed*, *Cancelled*), melihat kode QR pembayaran (`dialog_payment_qr.xml`), serta mengunggah bukti transfer (`dialog_upload_payment.xml`).

### 3. Pemilik Venue / Owner (`ui/owner`)
* **Dashboard Pemilik (`OwnerHomeFragment`):** Ringkasan operasional *venue* dan aktivitas pemesanan.
* **Manajemen Venue (`OwnerVenuesFragment`):** Menambahkan dan mengelola data *venue* milik sendiri (`dialog_add_venue.xml`).
* **Manajemen Lapangan (`OwnerCourtsActivity`):** Mengatur daftar lapangan di setiap *venue*, jenis olahraga, dan detail lapangan (`dialog_add_court.xml`).
* **Pengelolaan Pesanan Masuk (`OwnerBookingsFragment`):** Meninjau bukti pembayaran pelanggan serta mengonfirmasi atau membatalkan reservasi.

### 4. Administrator / Admin (`ui/admin`)
* **Dashboard Admin (`AdminHomeFragment`):** Ikhtisar statistik platform secara keseluruhan.
* **Manajemen Pengguna (`AdminUsersFragment`):** Memantau dan mengelola daftar pengguna yang terdaftar pada sistem.
* **Manajemen Venue (`AdminVenuesFragment`):** Mengawasi dan memverifikasi seluruh *venue* yang beroperasi di aplikasi.

## Arsitektur & Struktur Direktori

```text
asalaga-main/
├── app/
│   ├── build.gradle                          # Konfigurasi dependensi & build modul aplikasi
│   ├── google-services.json                  # Konfigurasi layanan Google / Firebase
│   └── src/main/
│       ├── AndroidManifest.xml               # Deklarasi Activity, izin akses, & konfigurasi aplikasi
│       ├── java/com/example/asalaga1/
│       │   ├── database/                     # Lapisan persistensi data (Room / SQLite)
│       │   │   ├── AppDatabase.java          # Konfigurasi database utama
│       │   │   ├── AppRepository.java        # Repository pengelola operasi data terpusat
│       │   │   ├── BookingDao.java           # Data Access Object untuk entitas Booking
│       │   │   ├── CourtDao.java             # Data Access Object untuk entitas Court
│       │   │   ├── UserDao.java              # Data Access Object untuk entitas User
│       │   │   └── VenueDao.java             # Data Access Object untuk entitas Venue
│       │   ├── model/                        # Model entitas domain
│       │   │   ├── Booking.java
│       │   │   ├── Court.java
│       │   │   ├── User.java
│       │   │   └── Venue.java
│       │   ├── ui/                           # Antarmuka pengguna berbasis Activity & Fragment
│       │   │   ├── SplashActivity.java
│       │   │   ├── ProfileActivity.java
│       │   │   ├── auth/                     # Layar Login & Register
│       │   │   ├── customer/                 # Navigasi & fitur khusus Customer
│       │   │   ├── owner/                    # Navigasi & fitur khusus Owner
│       │   │   └── admin/                    # Navigasi & fitur khusus Admin
│       │   └── util/                         # Kelas utilitas pendukung
│       │       ├── ImageHelper.java          # Pengolahan & pemuatan gambar bukti/venue
│       │       └── SessionManager.java       # Pengelolaan sesi login pengguna
│       └── res/                              # Resource tampilan XML
│           ├── drawable/                     # Ikon vektor olahraga, status tag, & gaya slot waktu
│           ├── layout/                       # Layout Activity, Fragment, Dialog, & RecyclerView Item
│           ├── menu/                         # Bottom Navigation Menu per peran
│           ├── values/                       # Warna, string, & tema terang (Light Theme)
│           └── values-night/                 # Warna & tema gelap (Dark Theme)
├── gradle/                                   # Gradle Wrapper & Version Catalog (libs.versions.toml)
├── build.gradle                              # Konfigurasi Gradle tingkat proyek
└── settings.gradle                           # Pengaturan modul proyek
```

## Model Data & Lapisan Database

Aplikasi menerapkan pola arsitektur berlapis (*Layered Architecture*) untuk memisahkan logika tampilan dari pengelolaan data:

* **`User` & `UserDao`:** Menyimpan kredensial, profil, dan atribut peran (*Customer*, *Owner*, *Admin*).
* **`Venue` & `VenueDao`:** Menyimpan informasi tempat olahraga yang terhubung dengan akun *Owner*.
* **`Court` & `CourtDao`:** Menyimpan detail lapangan di bawah suatu *Venue* (kategori olahraga, harga, ketersediaan).
* **`Booking` & `BookingDao`:** Menyimpan transaksi pemesanan, jadwal slot waktu, referensi bukti pembayaran, dan status reservasi.
* **`AppRepository` & `AppDatabase`:** Menjadi perantara tunggal antara lapisan UI dan DAO untuk menjaga konsistensi data.

## Teknologi yang Digunakan

* **Bahasa Pemrograman:** Java (aplikasi utama) & Kotlin (unit/instrumented test)
* **Platform:** Android SDK
* **Arsitektur & Penyimpanan Lokal:** Android Room / SQLite (`DAO` & `Repository` pattern), `SharedPreferences` (`SessionManager`)
* **UI/UX & Komponen Android:** XML Layouts, Fragments, Bottom Navigation Bar terpisah per peran, Custom Drawable Shapes & Vector Icons, serta dukungan tema siang dan malam (`values` & `values-night`)
* **Build System:** Gradle dengan Version Catalog (`libs.versions.toml`)

## Cara Menjalankan Proyek

1. **Prasyarat:**
   * **Android Studio** (versi terbaru yang mendukung Gradle proyek).
   * **JDK 11** atau **JDK 17** sesuai konfigurasi *Gradle Daemon* (`gradle/gradle-daemon-jvm.properties`).
2. **Buka Proyek:**
   * Ekstrak arsip `asalaga-main.zip`.
   * Buka Android Studio → pilih **Open** → arahkan ke folder `asalaga-main/`.
3. **Sinkronisasi & Jalankan:**
   * Tunggu proses **Gradle Sync** selesai mengunduh seluruh dependensi.
   * Pilih perangkat emulator Android atau perangkat fisik dengan *USB Debugging* aktif.
   * Klik **Run (`Shift + F10`)** untuk memasang dan menjalankan aplikasi.