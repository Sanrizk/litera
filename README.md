# 📚 Litera - Aplikasi Komunitas E-Book Android

![Android](https://img.shields.io/badge/Platform-Android-green.svg)
![Language](https://img.shields.io/badge/Language-Java-orange.svg)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%2FRepository-blue.svg)
![MinSDK](https://img.shields.io/badge/MinSDK-API%2024%20(7.0)-brightgreen.svg)
![TargetSDK](https://img.shields.io/badge/TargetSDK-API%2035%20(15)-blue.svg)

**Litera** adalah aplikasi Android komunitas e-book modern berstandar profesional yang dibangun 100% menggunakan bahasa **Java**, komponen UI **Material Design 3**, dan arsitektur yang terintegrasi dengan RESTful API Laravel backend v1 (`https://litera.sanrizk.online/api/v1/`).

Aplikasi ini mendukung pembacaan e-book berformat **PDF** murni secara grafis (*Native `PdfRenderer`*) dan **EPUB** (*Spine OPF Parser & WebView Engine*), sinkronisasi progress membaca offline-first via **Room Database**, enkripsi sesi aman (**EncryptedSharedPreferences AES-256 GCM**), serta manajemen pengguna berbasis peran (*Role-Based Access Control*).

---

## ✨ Fitur Utama

### 📱 1. Autentikasi & Keamanan Sesi
- **Splash Screen Loader:** Layar pembuka berdurasi 1 detik (1000ms) berlatar putih dengan logo Litera dan routing otomatis berdasarkan status login.
- **Login & Register:** Autentikasi token Sanctum via RESTful API Laravel (`POST /api/v1/auth/login`). Pendaftaran akun baru otomatis diset sebagai role **Reader/Member**.
- **Keamanan Sandboxed:** Token JWT/Sanctum dan data user disimpan di memori terenkripsi **EncryptedSharedPreferences (AES-256 GCM & MasterKey)**.
- **Profil & Edit Identitas:** Mengubah Nama & Email secara real-time. Peran/Role akun terlindungi sebagai *read-only*.

### 📖 2. Katalog & Pencarian E-Book
- **Daftar E-Book Real-Time:** Memuat daftar e-book langsung dari REST API Laravel dengan dukungan pagination dan gambar cover.
- **Dynamic Category Pill Buttons:** Pill button kategori dibuat secara dinamis berdasarkan query kategori unik (*distinct categories*) dari database Laravel.
- **Live Search & Filter:** Filter pencarian real-time berdasarkan judul, penulis, atau kategori tanpa reload.

### 📚 3. Pembaca E-Book Native (PDF & EPUB Engine)
- **Native PDF Renderer:** Merender halaman PDF secara visual per halaman ke dalam `ImageView` berlatar belakang kertas putih solid menggunakan API bawaan Android `android.graphics.pdf.PdfRenderer`.
- **EPUB OPF Spine Parser Engine (`EpubSpineParser.java`):** Membaca manifes `container.xml` dan `content.opf` dari arsip ZIP EPUB untuk merender bab cerita secara terurut di `WebView` dengan CSS responsif.
- **Offline Storage Manager:** File `.pdf` dan `.epub` yang diunduh disimpan di penyimpanan internal private aplikasi (`context.getFilesDir()/ebooks/`) untuk pembacaan offline tanpa kuota.

### 🔖 4. Rak Buku & Auto-Resume Progress
- **Dual Tab Status:** Filter daftar bacaan hanya 2 status: *"Sedang Dibaca"* (`READING`) dan *"Selesai"* (`FINISHED`).
- **Auto-Resume Reading Progress:** Menyimpan posisi halaman terakhir yang dibaca secara otomatis ke Room Database lokal dan melakukan background sync ke server Laravel (`POST /api/v1/progress`).

### 👑 5. Tab "Adm Manage" (Khusus Pengelola Komunitas / Admin)
- **Manajemen Anggota Komunitas:** Menampilkan 2 seksi daftar anggota terpisah (*Reader* dan *Admin*) yang terpaginasi 5 baris/halaman dengan aksi Penangguhan Akun (*Ban/Unban*).
- **Polling & Voting Sesi Admin:** Menampilkan sesi voting kandidat Admin baru dengan 3 tombol aksi (*Setuju*, *Netral*, *Tidak Setuju*) dan indikator persentase rekapitulasi.
- **Extended Floating Action Button (FAB):** Tombol melayang untuk membuat Sesi Voting baru dengan Dropdown Kandidat Member Non-Admin.

---

## 🛠️ Teknologi & Library

| Komponen | Spesifikasi / Library |
| :--- | :--- |
| **Bahasa Pemrograman** | 100% Java (JDK 17) |
| **Minimum SDK** | API 24 (Android 7.0 Nougat) |
| **Target SDK** | API 35 (Android 15) |
| **Networking** | Retrofit 2.11, OkHttp 4.12, Gson 2.10 |
| **Local Database** | Room Persistence Library 2.6.1 |
| **Security / Crypto** | androidx.security:security-crypto 1.1.0-alpha06 |
| **Image Loading** | Glide 4.16.0 |
| **UI Framework** | Material Components 1.12.0, ViewBinding, ConstraintLayout |
| **Base API URL** | `https://litera.sanrizk.online/api/v1/` |

---

## 💻 Panduan Build & Running di Android Studio

### 📋 Prasyarat Sistem
1. **Android Studio:** Versi Ladybug (2024.2+), Iguana, Jellyfish, atau lebih baru.
2. **Java Development Kit (JDK):** JDK 17 (disertakan bawaan di Android Studio).
3. **Android SDK:** Build Tools 35.0.0, SDK Platform API 35.
4. **Perangkat Uji:** Emulator Android atau HP Fisik (Android 7.0+ / API 24+) dengan koneksi Internet.

---

### 🚀 Langkah 1: Clone Repository
Buka Terminal atau Command Prompt, lalu jalankan:
```bash
git clone https://github.com/username/Litera.git
cd Litera
```

---

### 🚀 Langkah 2: Buka Proyek di Android Studio
1. Jalankan **Android Studio**.
2. Pilih **Open** (atau *File > Open*).
3. Cari dan pilih folder hasil clone proyek `Litera`.
4. Tunggu beberapa saat hingga Android Studio menyelesaikan proses **Gradle Sync** dan mengunduh seluruh dependensi yang diperlukan.

---

### 🚀 Langkah 3: Konfigurasi API Base URL (Opsional)
Secara bawaan, aplikasi sudah terhubung ke server produksi HTTPS:
```java
// File: app/src/main/java/com/kedua/litera/data/remote/ApiClient.java
public static final String BASE_URL = "https://litera.sanrizk.online/api/v1/";
```

Jika Anda ingin menguji menggunakan server Laravel lokal di komputer Anda sendiri:
1. Ubah `BASE_URL` di `ApiClient.java`:
   ```java
   public static final String BASE_URL = "http://192.168.x.x:8000/api/v1/"; // Ganti IP Wi-Fi Anda
   ```
2. Pastikan file `AndroidManifest.xml` mempertahankan `android:usesCleartextTraffic="true"`.

---

### 🚀 Langkah 4: Build & Run Aplikasi
1. Hubungkan HP Android fisik via kabel USB (aktifkan *USB Debugging*) **ATAU** jalankan Android Emulator (*AVD Manager*).
2. Pilih target device di bagian atas toolbar Android Studio.
3. Klik tombol hijau **Run 'app'** (atau tekan `Shift + F10`).
4. Gradle akan mengompilasi proyek (`./gradlew app:assembleDebug`) dan menginstal APK secara otomatis ke perangkat Anda.

---

## 🔑 Akun Uji Coba (Demo Account)

Anda dapat langsung mencoba login di aplikasi menggunakan akun berikut:

| Peran (Role) | Email | Password | Hak Akses |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin@litera.app` | `password` | Akses Katalog, Bacaanku, Tab Adm Manage (Manajemen Anggota, Sesi Voting, Banned/Unbanned) |
| **Reader / Member** | `reader@litera.app` | `password` | Akses Katalog, Bacaanku, Baca Langsung PDF/EPUB, Beri Ulasan, Voting Suara |

---

## 📁 Struktur Direktori Utama Proyek

```text
com.kedua.litera/
├── adapter/              # RecyclerView Adapters (BookAdapter, MemberAdapter, VotingAdapter, dll)
├── data/
│   ├── local/           # Room Database (AppDatabase, BookDao, BookEntity) & EncryptedSharedPrefManager
│   ├── remote/          # Retrofit Client (ApiClient, ApiService, AuthInterceptor)
│   └── storage/         # InternalFileManager (Files Directory Storage Manager)
├── model/               # Data Models (Book, User, VotingSession, Review, PaginatedData, dll)
├── ui/
│   ├── admin/           # AdminManageFragment & AdminDashboardFragment
│   ├── auth/            # SplashActivity, LoginActivity, RegisterActivity
│   ├── catalog/         # HomeFragment (Live Search, Category Chips, Book Grid)
│   ├── contributor/     # MyUploadsFragment & UploadBookActivity
│   ├── detail/          # BookDetailActivity & Review Dialogs
│   ├── library/         # LibraryFragment (Bacaanku Dual Status)
│   ├── profile/         # ProfileActivity (Edit Name/Email & Session Logout)
│   ├── reader/          # ReaderActivity (Native PDF Renderer & EPUB Engine)
│   └── voting/          # VotingFragment (3-Action Voting Card)
└── util/                # NetworkUtils & NetworkDialogHelper
```

---

## 📄 Lisensi & Kredit

Dikembangkan untuk proyek komunitas e-book **Litera**. 
Hak Cipta © 2026 Litera Team. Dilindungi Undang-Undang.
