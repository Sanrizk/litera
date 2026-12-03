# Litera

Panduan untuk melakukan *build* dan menjalankan (*running*) proyek Android **Litera** (`com.kedua.litera`) di Android Studio.

## Prasyarat

Pastikan perangkat Anda sudah terpasang:

- **Android Studio** (disarankan versi terbaru yang mendukung Android Gradle Plugin & Gradle 9.5.0)
- **JDK 11** atau lebih baru (Android Studio biasanya sudah menyertakan JetBrains Runtime / JBR)
- **Android SDK**:
  - `compileSdk`: **35** (Android 15)
  - `targetSdk`: **35**
  - `minSdk`: **29** (Android 10)
- **Git**

## 1. Clone Repository

Buka terminal / Command Prompt, lalu jalankan:

```bash
git clone <URL_REPOSITORY_GITHUB>
cd Litera
```

> Ganti `<URL_REPOSITORY_GITHUB>` dengan URL repository GitHub proyek ini.

## 2. Buka Proyek di Android Studio

1. Buka **Android Studio**.
2. Pilih **Open** (atau **File > Open...**).
3. Arahkan ke folder hasil *clone* (`Litera`), lalu klik **OK**.
4. Tunggu proses **Gradle Sync** selesai. Android Studio akan mengunduh *dependencies* dan Gradle Wrapper secara otomatis.
   - Pastikan koneksi internet aktif saat *sync* pertama kali.
   - File `local.properties` akan dibuat secara otomatis oleh Android Studio sesuai lokasi Android SDK di komputer masing-masing.

## 3. Menjalankan Aplikasi (Run)

Anda dapat menjalankan aplikasi menggunakan **Emulator** atau **Perangkat Android Fisik**:

### Opsi A: Menggunakan Emulator (AVD)
1. Buka **Device Manager** di Android Studio (ikon ponsel di sidebar kanan atau **Tools > Device Manager**).
2. Buat atau pilih Virtual Device dengan sistem minimal **Android 10 (API 29)**.
3. Klik tombol **Run** (ikon segitiga hijau / `Shift + F10`).

### Opsi B: Menggunakan Perangkat Fisik
1. Aktifkan **Developer Options** dan **USB Debugging** di ponsel Android Anda (minimal Android 10 / API 29).
2. Hubungkan ponsel ke komputer menggunakan kabel USB (atau gunakan *Wireless Debugging*).
3. Pilih perangkat Anda pada dropdown target di toolbar atas Android Studio.
4. Klik tombol **Run** (`Shift + F10`).

## 4. Build via Terminal (Opsional)

Jika ingin melakukan *build* APK *debug* langsung dari terminal:

- **Linux / macOS:**
  ```bash
  ./gradlew assembleDebug
  ```
- **Windows:**
  ```cmd
  gradlew.bat assembleDebug
  ```

Hasil APK akan tersedia di `app/build/outputs/apk/debug/`.

## Troubleshooting

- **Gradle Sync gagal / SDK tidak ditemukan:**
  Buka **Tools > SDK Manager**, lalu pastikan **Android SDK Platform 35** dan **Android SDK Build-Tools** sudah terpasang.
- **Versi Java tidak cocok:**
  Buka **Settings / Preferences > Build, Execution, Deployment > Build Tools > Gradle**, lalu pastikan **Gradle JDK** menggunakan **JDK 11** atau versi yang lebih baru (misalnya JBR bawaan Android Studio).
- **Build error setelah pull perubahan terbaru:**
  Jalankan **File > Sync Project with Gradle Files** atau **Build > Clean Project** lalu **Build > Rebuild Project**.
