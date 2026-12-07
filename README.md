# PS3 Timer

**PS3 Timer** adalah aplikasi timer dan manajemen tarif rental PlayStation 3 untuk **Google TV** dan perangkat **Android**. Aplikasi ini berjalan di latar belakang dengan indikator mikro di pojok kanan atas layar agar tidak mengganggu permainan ketika input TV dialihkan ke **HDMI PS3**, serta dilengkapi paket cepat **1 Jam, 2 Jam, dan 3 Jam**, **Input Harga**, **Tambah Waktu**, mode *pay-as-you-go* **Up To You**, alarm peringatan, konfirmasi pembayaran **CASH atau QRIS**, dan **Auto-Shutdown / Standby TV**.

---

## Ringkasan Pembaruan Terbaru

* **Perlindungan Anti-Kecurangan Saat Mengakhiri Sesi (`Berhenti Bermain`):** Setiap kali sesi sudah berjalan (meski baru beberapa detik, baik pada mode **Up To You** maupun paket berdurasi) lalu **Berhenti Bermain** ditekan, aplikasi otomatis menghitung tagihan dan memunculkan popup **`Total Pembayaran Rental PS3 Anda Rp...,-`**, **`Bayar Pakai CASH atau QRIS`**, kode QRIS, dan *countdown* **5 menit (`05:00`)**.

* **Argo Berjalan Up To You Mulai dari Menit Pertama (`Rp100,-`):** Saat sesi **Up To You** berjalan, HUD pojok kanan atas dan banner menampilkan biaya berjalan mulai `Rp0,-` lalu naik `Rp100,-` saat masuk menit pertama (`Rp200,-` menit kedua, dst.), sedangkan batas minimal `Rp6.000,-` diterapkan saat sesi diakhiri pada tagihan akhir.

* **Proporsi Tombol Layar Utama Google TV Disempurnakan:** Tinggi setiap baris menu disesuaikan secara proporsional tanpa tinggi paksa berlebih sehingga seluruh teks pada baris 1 (**1 Jam**, **2 Jam**, **3 Jam**), baris 2 (**Input Harga**, **Tambah Waktu**), dan baris 3 (**Up To You** beserta catatan minimal `Rp6.000,-` dan `Waktu Adalah Uang`) tampil penuh dan rapi di layar TV.
* **Label Overlay HUD Mode Up To You (`Total`):** Indikator mengambang di pojok kanan atas menampilkan label **`Total`** diikuti nominal biaya berjalan secara *real-time*.

* **Susunan Menu Utama Sesuai Tata Letak Terbaru:**
  * **Baris 1 (3 Kolom):** `1 Jam - Rp6000,-`, `2 Jam - Rp12.000,-`, dan `3 Jam - Rp15.000,-`.
  * **Baris 2 (2 Kolom):** `Input Harga` dan `Tambah Waktu`.
  * **Baris 3 (Lebar Penuh):** `Up To You` (`Rp100 / Menit • Waktu Adalah Uang`).
* **Paket 4 Jam Dihapus:** Pilihan paket 4 jam telah dihapus sepenuhnya dari menu maupun perhitungan paket aplikasi.
* **Teks Total Pembayaran Diperbarui:** Pada layar pembayaran akhir, nominal tagihan ditampilkan dengan format **`Total Pembayaran Rental PS3 Anda <total harga>`** (contoh: `Total Pembayaran Rental PS3 Anda Rp6.000,-`).
* **Mode `Up To You` (`Rp100,- / Menit`):** Argo berjalan setiap 1 menit sebesar `Rp100,-` tanpa batas durasi awal dengan minimal total `Rp6.000,-`. Saat aplikasi **PS3 Timer** dibuka kembali, tersedia tombol **Kembali ke Game** dan **Berhenti Bermain** untuk menyelesaikan perhitungan dan memunculkan layar tagihan akhir.
* **Menu `Input Harga` (Minimal Rp 6.000, 1 Menit = Rp100,-):** Mendukung nominal bebas maupun ganjil mulai dari `Rp 6.000` ke atas (contoh: `6100` otomatis menjadi `1 Jam 1 Menit / 61 Menit`).
* **Siklus Akumulasi Rapi (Reset Saat `TIDAK`):** Biaya terakumulasi selama perpanjangan dengan memilih **YA**, dan di-reset baru setelah pemain memilih **TIDAK** untuk mengakhiri sesi.
* **Layar Tagihan QRIS, Fokus Otomatis, & Countdown 5 Menit:** Menampilkan **`Total Pembayaran Rental PS3 Anda ...`**, **`Bayar Pakai CASH atau QRIS`**, kode QRIS, hitung mundur **5 menit (`05:00`)**, tombol **`Kembali Ke Menu Timer`** yang langsung terpilih otomatis, serta keluar penuh ke **Homescreen** saat menekan tombol **Kembali / Back** di remote TV.

---

## Fitur Utama

### 1. Pilihan Paket Cepat
* **1 Jam - Rp6000,-** (`60 Menit • Tarif Standar`)
* **2 Jam - Rp12.000,-** (`120 Menit • Tarif Standar`)
* **3 Jam - Rp15.000,-** (`180 Menit • Tarif Hemat Anjay!`)

### 2. Input Harga (`Custom Harga`)
* Masukkan nominal pembayaran bebas maupun ganjil mulai dari minimal **Rp 6.000** ke atas dengan rumus **1 menit = Rp100,-** (`Rp6.000,-` per jam).
* Dilengkapi tombol penyesuaian cepat (**`- Rp 1.000`**, **`+ Rp 1.000`**, **`+ Rp 5.000`**, **`Min 6.000`**), tombol **`OK`**, tombol **`Batal`**, serta tombol **`Mulai Waktu`**.

### 3. Tambah Waktu (`Custom Waktu`)
* Tambahkan durasi bermain mulai dari minimal **10 menit** seharga **Rp1000,-** (`Rp 1.000 per 10 menit`, berlaku kelipatan blok 10 menit).
* Dilengkapi tombol penyesuaian cepat (**`- 10 Menit`**, **`+ 10 Menit`**, **`+ 30 Menit`**, **`Min 10 Menit`**), tombol **`OK`**, tombol **`Batal`**, serta tombol **`Mulai Waktu`**.

### 4. Up To You (`Pay-As-You-Go`)
* Bermain bebas tanpa batas durasi awal dengan argo **Rp100,- setiap 1 menit** (`Minimal Total Rp6.000,-`).
* Buka kembali **PS3 Timer** kapan saja lalu tekan **`Kembali ke Game`** atau **`Berhenti Bermain`** untuk menyudahi sesi dan menampilkan layar pembayaran akhir.

### 5. Pembayaran CASH / QRIS & Auto-Shutdown TV
* Saat waktu habis (**1 menit** alarm) atau saat **Berhenti Bermain** pada **Up To You** dipilih, layar menampilkan **`Total Pembayaran Rental PS3 Anda ...`**, keterangan **`Bayar Pakai CASH atau QRIS`**, kode QRIS, hitung mundur **5 menit (`05:00`)** menuju *shutdown/standby* TV, serta tombol **`Kembali Ke Menu Timer`** yang otomatis terpilih.
