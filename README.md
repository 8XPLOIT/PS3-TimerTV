# PS3 Timer (`com.ps3timer.nemo`)

Aplikasi timer rental PlayStation 3 khusus **TCL Google TV 32 Inch Tipe V5C (32V5C)** dengan tampilan HUD mengambang (*floating overlay*) di pojok kanan atas layar saat bermain PS3 via HDMI.

## Spesifikasi Target Perangkat (TCL 32V5C)
- **Layar:** 32 Inch QLED Full HD (1920 x 1080 @ 60Hz, HDR10, 16:9)
- **Sistem Operasi:** Google TV berbasis **Android 14 (API 34)**
- **Prosesor & Memori:** Quad-Core ARM Cortex-A55 @ 1.1GHz–1.45GHz, GPU Mali-G31 MP2, RAM 1GB–1.5GB, Storage 8GB
- **Optimasi Arsitektur:** Dibangun murni dengan Kotlin & AndroidX tanpa library native `.so` sehingga menghasilkan **Universal APK** ringan (< 3 MB, konsumsi RAM < 15 MB) yang berjalan mulus di arsitektur 32-bit (`armeabi-v7a`) maupun 64-bit (`arm64-v8a`) pada TCL 32V5C tanpa terbunuh oleh *Low Memory Killer* Android 14.

## Fitur Utama MVP
1. **Floating HUD Pojok Kanan Atas:** Mengambang di atas input HDMI PS3 dan aplikasi lain dengan blok frame kontras tinggi (`#09090B` + border merah `#DC2626`) dan angka tabular (`HH:MM:SS`) agar mudah dibaca dari jarak jauh.
2. **Alur Waktu Habis & Auto-Shutdown TV:**
   - Muncul popup D-pad fokus **"Waktu Anda Habis. Tambah Waktu?"** dengan tombol besar **YA** dan **TIDAK**.
   - **YA:** Kembali ke menu utama untuk memilih paket tambahan waktu.
   - **TIDAK:** Menampilkan teks **"OK. Sekarang silahkan bayar!"** disertai hitungan mundur **15 detik** lalu otomatis mematikan layar / standby TV.
3. **Paket Waktu & Kalkulator Custom Harga:**
   - `1 Jam - Rp6000,-` (60 Menit)
   - `2 Jam - Rp12.000,-` (120 Menit)
   - `3 Jam - Rp15.000,-` (180 Menit)
   - `4 Jam - Rp24.000,-` (240 Menit)
   - `Masukkan Nominal Harga` (Custom Harga minimal **Rp 12.000 ke atas**, tarif proporsional **Rp 100 / menit** atau **10 menit per Rp 1.000**):
     - Rp 12.000 = `2 Jam 0 Menit`
     - Rp 15.000 = `2 Jam 30 Menit`
     - Rp 17.000 = `2 Jam 50 Menit`
     - Rp 20.000 = `3 Jam 20 Menit`
     - Rp 25.000 = `4 Jam 10 Menit`

## Cara Build Otomatis di GitHub
1. Buat repository baru di GitHub (misalnya `ps3-timer-googletv`).
2. Ekstrak seluruh isi file ZIP ini dan upload ke root repository GitHub Anda.
3. Masuk ke tab **Actions** pada repository GitHub.
4. Workflow **Build PS3 Timer APK (TCL Google TV)** akan berjalan otomatis dan menghasilkan file APK di bagian **Artifacts -> `PS3-Timer-TCL-32V5C-APK`**.

## Aktivasi Izin Overlay & Auto-Standby di TCL 32V5C
Jika menu pengaturan Google TV menyembunyikan tombol izin overlay, aktifkan sekali saja melalui ADB (Wi-Fi/USB):
```bash
adb connect <IP_TCL_TV>:5555
adb shell appops set com.ps3timer.nemo SYSTEM_ALERT_WINDOW allow
adb shell settings put secure enabled_accessibility_services com.ps3timer.nemo/com.ps3timer.nemo.service.TvPowerAccessibilityService
```
