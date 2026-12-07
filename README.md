# PS3 Timer

**PS3 Timer** adalah aplikasi timer dan manajemen tarif rental PlayStation 3 untuk **Google TV** dan perangkat **Android**. Aplikasi ini berjalan di latar belakang dengan indikator mikro mengambang di pojok kanan atas layar agar tidak mengganggu permainan ketika input TV dialihkan ke **HDMI PS3**, serta dilengkapi pilihan paket cepat, mode *pay-as-you-go* **Up To You**, **Input Harga**, **Tambah Waktu**, alarm peringatan, konfirmasi tagihan **CASH atau QRIS**, dan **Auto-Shutdown / Standby TV**.

---

## Ringkasan Pembaruan Terbaru

* **Menu Mode `Up To You` (Pay-As-You-Go):** Tersusun tepat di bawah tombol **Input Harga** dan **Tambah Waktu**. Saat dipilih, aplikasi tidak memakai hitung mundur batas waktu, melainkan menghitung biaya berjalan sebesar **Rp100,- setiap 1 menit** tanpa batas durasi. Ketika aplikasi **PS3 Timer** dibuka kembali, tersedia tombol **Kembali ke Game** dan **Berhenti Bermain** untuk menyelesaikan perhitungan dan memunculkan layar tagihan akhir.
* **Menu `Input Harga` Minimal Rp 6.000 (1 Menit = Rp100,-):** Mendukung nominal bebas maupun ganjil mulai dari **Rp 6.000** ke atas dengan rumus **1 menit = Rp100,-** (contoh: memasukkan `6100` otomatis dikonversi menjadi durasi bermain **1 Jam 1 Menit / 61 Menit**).
* **Siklus Akumulasi Rapi (Reset Saat `TIDAK`):** Selama sesi aktif atau diperpanjang setelah waktu habis dengan memilih **YA**, seluruh biaya sesi tetap terhitung dan dijumlahkan dalam satu siklus. Siklus perhitungan baru di-reset kembali setelah pemain memilih **TIDAK** untuk mengakhiri rental (atau menyelesaikan sesi **Up To You**).
* **Tampilan Responsif untuk Layar Google TV:** Menu utama (`activity_main.xml`), dialog input (`dialog_custom_price.xml` & `dialog_custom_time.xml`), maupun popup peringatan dan tagihan (`layout_timeout_overlay.xml`) disesuaikan secara responsif agar seluruh tombol, kode QRIS, dan teks muat penuh di layar Google TV (720p maupun 1080p) tanpa terpotong.
* **Layar Tagihan Akhir, QRIS, Fokus Otomatis, & Countdown 5 Menit:**
  * Menampilkan nominal total tagihan: **`Total Pembayaran Rental PS3 Anda Rp...,-`** dengan ukuran font tegas dan jelas.
  * Menampilkan keterangan **`Bayar Pakai CASH atau QRIS`** beserta kode QRIS berbingkai putih agar mudah dipindai.
  * Hitung mundur menuju *auto-shutdown/standby* TV berdurasi **5 menit (`05:00`)** agar pemain memiliki waktu cukup membuka aplikasi *m-banking* atau *e-wallet*.
  * Tombol **`Kembali Ke Menu Timer`** langsung terpilih otomatis (*auto-focused*) saat layar tagihan muncul sehingga cukup menekan tombol **OK** di remote TV.
* **Tombol Kembali / Back Menuju Homescreen:** Menekan tombol **Kembali / Back** pada remote TV saat popup waktu habis maupun layar tagihan/hitung mundur berjalan akan langsung menghentikan seluruh layanan timer, menutup overlay, mengarahkan layar ke **Homescreen**, dan keluar dari aplikasi sepenuhnya.
* **Antarmuka Konsisten Tanpa Efek Zoom:** Seluruh kartu menu dan tombol menggunakan perubahan warna fokus yang tegas tanpa efek pembesaran (*zoom-in*) saat dinavigasi memakai remote TV.

---

## Fitur Utama

### 1. Pilihan Paket Cepat
Tersedia empat paket durasi tetap dengan tarif standar dan paket hemat:
* **1 Jam - Rp6000,-** (`60 Menit • Tarif Standar`)
* **2 Jam - Rp12.000,-** (`120 Menit • Tarif Standar`)
* **3 Jam - Rp15.000,-** (`180 Menit • Tarif Hemat Anjay!`)
* **4 Jam - Rp24.000,-** (`240 Menit • Tarif Standar`)

### 2. Input Harga (`Custom Harga`)
* Memungkinkan memasukkan nominal pembayaran bebas maupun ganjil mulai dari minimal **Rp 6.000** ke atas.
* Durasi bermain dihitung otomatis menggunakan rumus **1 menit = Rp100,-** (Rp 6.000/jam). Contoh: `Rp 6.100,-` = **61 Menit (1 Jam 1 Menit)**.
* Dilengkapi tombol penyesuaian cepat (**`- Rp 1.000`**, **`+ Rp 1.000`**, **`+ Rp 5.000`**, **`Min 6.000`**), tombol **`OK`**, tombol **`Batal`**, serta tombol **`Mulai Waktu`**.

### 3. Tambah Waktu (`Custom Waktu`)
* Memungkinkan penambahan durasi bermain mulai dari minimal **10 menit** seharga **Rp1000,-** (`Rp 1.000 per 10 menit`, berlaku kelipatan blok 10 menit).
* Dilengkapi tombol penyesuaian cepat (**`- 10 Menit`**, **`+ 10 Menit`**, **`+ 30 Menit`**, **`Min 10 Menit`**), tombol **`OK`**, tombol **`Batal`**, serta tombol **`Mulai Waktu`**.

### 4. Up To You (`Pay-As-You-Go`)
* Mode bermain fleksibel tanpa batas durasi awal dengan argo biaya **Rp100,- setiap 1 menit**.
* *Overlay* mikro di pojok kanan atas menampilkan label **`UTY`** dan biaya berjalan secara *real-time* (`Rp0,-`, `Rp100,-`, `Rp200,-`, dst.).
* Ketika Anda masuk kembali ke menu aplikasi **PS3 Timer**, banner aktif menyediakan tombol **`Kembali ke Game`** dan **`Berhenti Bermain`** untuk menyelesaikan sesi dan memunculkan layar tagihan akhir.

### 5. Overlay Timer Mikro di Pojok Layar
* Pada mode paket berdurasi, *overlay* mikro di pojok kanan atas menampilkan sisa waktu dalam format **`HH:MM:SS`** berukuran ringkas agar tetap terbaca selama bermain game di input **HDMI PS3**.
* Indikator visual berubah menjadi status peringatan (**`SISA`**) saat sisa waktu memasuki **5 menit terakhir**.

### 6. Alarm, Konfirmasi Tagihan CASH/QRIS, & Auto-Shutdown TV
* **Saat Waktu Habis:** Alarm berbunyi selama **1 menit (60 detik)** (berhenti seketika ketika **YA** atau **TIDAK** dipilih) dan memunculkan dialog **`Waktu Anda Habis. Tambah Waktu?`**.
* **Memilih `YA`:** Alarm berhenti dan aplikasi kembali ke menu untuk memilih paket cepat, **Input Harga**, **Tambah Waktu**, maupun **Up To You** dengan akumulasi biaya yang tetap dijumlahkan.
* **Memilih `TIDAK`:** Alarm berhenti dan layar menampilkan panel tagihan akhir:
  * Judul nominal: **`Total Pembayaran Rental PS3 Anda Rp...,-`**
  * Metode bayar: **`Bayar Pakai CASH atau QRIS`** beserta gambar kode QRIS.
  * Hitung mundur **5 menit (`05:00`)** menuju aksi *shutdown/standby* layar TV.
  * Tombol **`Kembali Ke Menu Timer`** yang otomatis terpilih (*focused*) untuk kembali ke menu utama dan me-reset siklus transaksi.
* **Menekan Tombol Kembali / Back di Remote:** Menghentikan layanan dan *overlay*, kembali ke **Homescreen**, serta menutup aplikasi sepenuhnya.
* **Auto-Shutdown / Standby TV:** Memanfaatkan **Admin Perangkat (Device Admin)** dengan cadangan *Accessibility Service*, perintah daya/sleep, serta pengembalian ke layar utama TV agar sesi HDMI PS3 tidak menyala terus tanpa batas.

---

## Persiapan Awal Sebelum Dipakai

1. **Instal Aplikasi**
   * Pasang file APK **PS3 Timer** pada perangkat **Google TV** atau **Android** Anda.
2. **Aktifkan Izin Overlay (`Tampil di atas aplikasi lain`)**
   * Tekan tombol **Izin Overlay** di bagian atas menu utama, lalu berikan izin **Tampil di atas aplikasi lain** untuk **PS3 Timer** agar indikator waktu atau argo biaya dapat muncul di atas permainan atau input HDMI.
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
2. Pilih salah satu opsi:
   * **Paket Cepat:** **1 Jam**, **2 Jam**, **3 Jam**, atau **4 Jam**.
   * **Input Harga:** Masukkan nominal minimal **Rp 6.000** (`Rp100,-` per menit), tekan **OK**, lalu **Mulai Waktu**.
   * **Tambah Waktu:** Masukkan durasi minimal **10 Menit** (`Rp1000,-` per 10 menit), tekan **OK**, lalu **Mulai Waktu**.
   * **Up To You:** Tekan tombol **Up To You** di baris paling bawah untuk mulai bermain dengan argo **Rp100,- per 1 menit**.
3. Setelah sesi aktif, *overlay* muncul di pojok kanan atas layar; pindahkan input TV ke **HDMI PS3** bila belum.

### Memeriksa atau Menghentikan Sesi yang Sedang Berjalan
* Pantau sisa waktu (`HH:MM:SS`) atau argo biaya berjalan (`UTY`) langsung pada *overlay* di pojok kanan atas layar.
* Buka kembali **PS3 Timer** kapan saja untuk melihat banner **TIMER PS3 SEDANG BERJALAN**, menekan **`Kembali ke Game`**, menekan **`Hentikan Timer`** (pada paket timer), atau menekan **`Berhenti Bermain`** (pada mode **Up To You** untuk memunculkan tagihan akhir).

### Saat Waktu Habis
* Tekan **YA** untuk menambah waktu bermain (seluruh biaya tetap diakumulasikan ke total tagihan).
* Tekan **TIDAK** untuk memunculkan **`Total Pembayaran Rental PS3 Anda Rp...,-`**, instruksi **`Bayar Pakai CASH atau QRIS`**, kode QRIS, dan hitung mundur **5 menit (`05:00`)**.
* Tekan **OK** pada remote TV untuk langsung memilih tombol **`Kembali Ke Menu Timer`** yang sudah otomatis terpilih, atau tekan **Kembali / Back** pada remote TV untuk keluar dari aplikasi menuju **Homescreen**.

---

## Struktur Proyek

```text
PS3-TimerTV/
├── .github/workflows/build-apk.yml          # Workflow build APK otomatis via GitHub Actions
├── README.md                                # Dokumentasi pengguna & panduan lengkap fitur
├── app/
│   ├── build.gradle.kts                     # Konfigurasi modul aplikasi Android / Google TV
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml          # Deklarasi Activity, Overlay Service, Device Admin & Accessibility
│       │   ├── java/com/ps3timer/nemo/
│       │   │   ├── model/
│       │   │   │   └── RentalPricingCalculator.kt   # Logika paket, rumus Rp100/menit, Up To You, & format Rupiah
│       │   │   ├── receiver/
│       │   │   │   └── TvDeviceAdminReceiver.kt     # Receiver Admin Perangkat untuk Auto-Standby TV
│       │   │   ├── service/
│       │   │   │   ├── TimerOverlayService.kt       # Service overlay HUD, Up To You ticker, alarm, QRIS, & countdown 5 menit
│       │   │   │   └── TvPowerAccessibilityService.kt # Cadangan aksi kunci layar via Accessibility
│       │   │   ├── ui/
│       │   │   │   └── MainActivity.kt              # Menu utama responsif, Input Harga, Tambah Waktu, Up To You, & navigasi Back
│       │   │   └── util/
│       │   │       └── TvShutdownManager.kt         # Eksekutor shutdown / standby layar TV berlapis
│       │   └── res/
│       │       ├── drawable/                        # Latar tombol fokus, bingkai HUD, & aset qr_payment_qris.png
│       │       ├── layout/                          # XML layout responsif TV (menu utama, HUD pojok, dialog, & overlay tagihan)
│       │       ├── values/                          # Warna tema indigo, string teks UI, & gaya tema
│       │       └── xml/                             # Konfigurasi Device Admin & Accessibility Service
│       └── test/java/com/ps3timer/nemo/
│           └── RentalPricingCalculatorTest.kt       # Unit test perhitungan harga, durasi, & Up To You
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```
