# PS3 Timer

**PS3 Timer** adalah aplikasi timer rental PlayStation 3 untuk **Google TV** dan perangkat **Android** yang dirancang untuk memudahkan pengelolaan durasi bermain, perhitungan tarif kumulatif, peringatan waktu habis, konfirmasi pembayaran **CASH** maupun **QRIS**, serta peniduran/penguncian layar TV secara otomatis. Aplikasi berjalan di latar belakang dengan indikator sisa waktu mikro di pojok kanan atas layar sehingga tidak mengganggu tampilan game saat sumber TV dialihkan ke **HDMI PS3**.

---

## Ringkasan Pembaruan Terbaru

* **Fokus Otomatis Tombol `Kembali Ke Menu Timer`:** Saat layar tagihan akhir dan hitung mundur muncul, tombol **`Kembali Ke Menu Timer`** langsung terpilih secara otomatis sehingga pengguna cukup menekan tombol **OK** pada remote TV untuk kembali ke menu utama.
* **Keluar Aplikasi ke Homescreen dengan Tombol Kembali / Back:** Menekan tombol **Kembali / Back** pada remote TV saat dialog konfirmasi waktu habis maupun saat layar tagihan/hitung mundur berjalan akan langsung menghentikan seluruh layanan timer, menutup overlay, mengarahkan layar ke **Homescreen**, dan keluar dari aplikasi sepenuhnya.
* **Label Metode Pembayaran Lengkap (`Bayar Pakai CASH atau QRIS`):** Layar pembayaran akhir menampilkan nominal total biaya (`Total Biaya Rental PS3 Anda Adalah Rp...,-`), keterangan **`Bayar Pakai CASH atau QRIS`**, serta kode QRIS berbingkai putih agar mudah dipindai dari jarak sofa/kursi rental.
* **Hitung Mundur 5 Menit (`05:00`) Sebelum Auto-Shutdown TV:** Durasi hitung mundur pada layar pembayaran akhir diatur menjadi **5 menit (`05:00`)** agar pemain memiliki waktu cukup untuk membuka aplikasi *m-banking* atau *e-wallet* sebelum layar TV otomatis mati/standby.
* **Alarm Peringatan 1 Menit & Tarif Kumulatif:** Alarm berbunyi selama **1 menit (60 detik)** saat waktu habis (berhenti seketika ketika **YA** atau **TIDAK** dipilih). Jika pemain memilih **YA** untuk menambah waktu lewat paket cepat, **Input Harga**, maupun **Tambah Waktu**, seluruh biaya sesi tetap terhitung dan dijumlahkan ke total tagihan akhir.
* **Antarmuka Konsisten Tanpa Efek Zoom:** Seluruh tombol dan kartu menu menggunakan perubahan warna fokus yang tegas tanpa efek pembesaran (*zoom-in*) saat dinavigasi memakai remote TV.

---

## Fitur Utama

### 1. Pilihan Paket Cepat
* **1 Jam - Rp6000,-** (`60 Menit • Tarif Standar`)
* **2 Jam - Rp12.000,-** (`120 Menit • Tarif Standar`)
* **3 Jam - Rp15.000,-** (`180 Menit • Tarif Hemat Anjay!`)
* **4 Jam - Rp24.000,-** (`240 Menit • Tarif Standar`)

### 2. Custom Harga (`Input Harga`)
* Masukkan nominal pembayaran mulai dari minimal **Rp 12.000** dengan perhitungan durasi otomatis berdasarkan tarif proporsional **Rp 6.000/jam** (**Rp 100/menit**).
* Dilengkapi tombol penyesuaian cepat (**`- Rp 1.000`**, **`+ Rp 1.000`**, **`+ Rp 5.000`**, **`Min 12.000`**), tombol **`OK`**, tombol **`Batal`**, serta tombol **`Mulai Waktu`**.

### 3. Custom Waktu (`Tambah Waktu`)
* Tambahkan durasi bermain mulai dari minimal **10 menit** seharga **Rp1000,-** (`Rp 1.000 per 10 menit`, berlaku kelipatan blok 10 menit).
* Dilengkapi tombol penyesuaian cepat (**`- 10 Menit`**, **`+ 10 Menit`**, **`+ 30 Menit`**, **`Min 10 Menit`**), tombol **`OK`**, tombol **`Batal`**, serta tombol **`Mulai Waktu`**.

### 4. Overlay Timer Mikro di Pojok Layar
* Menampilkan sisa waktu dalam format **`HH:MM:SS`** berukuran ringkas di pojok kanan atas layar agar tetap terbaca selama bermain di input HDMI PS3.
* Indikator berubah menjadi status peringatan (**`SISA`**) saat sisa waktu memasuki **5 menit terakhir**.

### 5. Alarm, Konfirmasi Tagihan CASH/QRIS, & Auto-Shutdown TV
* **Saat Waktu Habis:** Alarm berbunyi selama **1 menit** dan memunculkan dialog **`Waktu Anda Habis. Tambah Waktu?`** dengan pilihan **`YA`** dan **`TIDAK`**.
* **Memilih `YA`:** Alarm berhenti dan aplikasi kembali ke menu untuk memilih paket, **Input Harga**, atau **Tambah Waktu** dengan akumulasi biaya yang tetap tercatat.
* **Memilih `TIDAK`:** Alarm berhenti dan tampil panel pembayaran akhir:
  * **`Total Biaya Rental PS3 Anda Adalah Rp...,-`**
  * **`Bayar Pakai CASH atau QRIS`** beserta gambar kode QRIS.
  * Hitung mundur **5 menit (`05:00`)** menuju *shutdown/standby* TV.
  * Tombol **`Kembali Ke Menu Timer`** yang sudah otomatis terpilih sehingga cukup menekan **OK** di remote TV.
* **Menekan Tombol Kembali / Back di Remote:** Menghentikan layanan dan overlay, kembali ke **Homescreen**, dan menutup aplikasi sepenuhnya.
* **Auto-Shutdown / Standby TV:** Memanfaatkan **Admin Perangkat (Device Admin)** dengan cadangan *Accessibility Service*, perintah daya/sleep, serta pengembalian ke layar utama TV agar sesi HDMI PS3 tidak berjalan terus tanpa batas.

---

## Persiapan Awal Sebelum Dipakai

1. **Instal Aplikasi**
   * Pasang file APK **PS3 Timer** di perangkat **Google TV** atau **Android**.
2. **Aktifkan Izin Overlay (`Tampil di atas aplikasi lain`)**
   * Tekan tombol **Izin Overlay** di bagian atas menu utama, lalu izinkan **PS3 Timer** agar timer mengambang dapat tampil di atas permainan atau input HDMI.
   * Alternatif melalui ADB untuk Google TV:
     ```bash
     adb shell appops set com.ps3timer.nemo SYSTEM_ALERT_WINDOW allow
     ```
3. **Aktifkan Auto-Shutdown TV**
   * Tekan tombol **Auto-Shutdown TV** di bagian atas menu utama, lalu setujui aktivasi **Admin Perangkat** (`PS3 Timer Auto-Standby TV`) pada dialog yang muncul.

---

## Panduan Penggunaan

### Memulai Sesi Bermain
1. Buka aplikasi **PS3 Timer**.
2. Pilih paket cepat (**1 Jam**, **2 Jam**, **3 Jam**, atau **4 Jam**), atau atur melalui **Input Harga** maupun **Tambah Waktu**.
3. Setelah timer aktif, *overlay* hitung mundur muncul di pojok kanan atas layar; pindahkan input TV ke **HDMI PS3** bila belum.

### Memeriksa atau Menghentikan Sesi Aktif
* Sisa waktu dapat dipantau langsung melalui *overlay* di pojok kanan atas layar.
* Buka kembali **PS3 Timer** untuk melihat banner **TIMER PS3 SEDANG BERJALAN**, menekan **Kembali ke Game**, atau menekan **Hentikan Timer**.

### Saat Waktu Habis
* Tekan **YA** untuk menambah waktu bermain (biaya tetap diakumulasikan ke total tagihan).
* Tekan **TIDAK** untuk menampilkan **`Total Biaya Rental PS3 Anda Adalah Rp...,-`**, instruksi **`Bayar Pakai CASH atau QRIS`**, kode QRIS, dan hitung mundur **5 menit (`05:00`)**.
* Tekan **OK** pada remote TV untuk langsung memilih tombol **`Kembali Ke Menu Timer`** yang sudah otomatis terfokus, atau tekan **Kembali / Back** pada remote TV untuk keluar dari aplikasi menuju **Homescreen**.

---

## Struktur Proyek

```text
PS3-TimerTV/
├── .github/workflows/build-apk.yml          # Workflow build APK otomatis via GitHub Actions
├── README.md                                # Dokumentasi pengguna & panduan fitur
├── app/
│   ├── build.gradle.kts                     # Konfigurasi modul aplikasi Android / Google TV
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml          # Deklarasi Activity, Overlay Service, Device Admin & Accessibility
│       │   ├── java/com/ps3timer/nemo/
│       │   │   ├── model/
│       │   │   │   └── RentalPricingCalculator.kt   # Logika paket, tarif proporsional, & format Rupiah
│       │   │   ├── receiver/
│       │   │   │   └── TvDeviceAdminReceiver.kt     # Receiver Admin Perangkat untuk Auto-Standby TV
│       │   │   ├── service/
│       │   │   │   ├── TimerOverlayService.kt       # Service overlay timer, alarm 1 menit, QRIS, & countdown 5 menit
│       │   │   │   └── TvPowerAccessibilityService.kt # Cadangan aksi kunci layar via Accessibility
│       │   │   ├── ui/
│       │   │   │   └── MainActivity.kt              # Menu utama, dialog Input Harga & Tambah Waktu, navigasi Back
│       │   │   └── util/
│       │   │       └── TvShutdownManager.kt         # Eksekutor shutdown / standby layar TV berlapis
│       │   └── res/
│       │       ├── drawable/                        # Latar tombol fokus, bingkai HUD, & aset qr_payment_qris.png
│       │       ├── layout/                          # XML layout menu utama, HUD pojok, dialog, & overlay tagihan
│       │       ├── values/                          # Warna tema indigo, string teks UI, & gaya tema
│       │       └── xml/                             # Konfigurasi Device Admin & Accessibility Service
│       └── test/java/com/ps3timer/nemo/
│           └── RentalPricingCalculatorTest.kt       # Unit test perhitungan harga & durasi
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```
