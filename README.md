# PS3 Timer

**PS3 Timer** adalah aplikasi timer dan manajemen tarif rental PlayStation 3 untuk **Google TV** dan perangkat **Android**. Aplikasi berjalan di latar belakang dengan indikator mikro di pojok kanan atas layar agar tidak mengganggu permainan ketika input TV dialihkan ke **HDMI PS3**, serta mendukung pilihan paket jam, **Custom Waktu** berbasis input jam, mode *pay-as-you-go* **Up To You**, alarm peringatan, konfirmasi pembayaran **CASH atau QRIS**, dan **Auto-Shutdown / Standby TV**.

---

## Ringkasan Pembaruan Terbaru

* **Menu `Input Harga` dan `Tambah Waktu` Dihapus, Diganti `4 Jam`, `5 Jam`, dan `Custom Waktu`:**
  * **Baris 1 (3 Kolom):** `1 Jam - Rp6000,-`, `2 Jam - Rp12.000,-`, dan `3 Jam - Rp15.000,-`.
  * **Baris 2 (3 Kolom):** `4 Jam - Rp24.000,-`, `5 Jam - Rp30.000,-`, dan `Custom Waktu` (input jumlah jam dengan tarif `Rp6.000,-` per jam, misalnya `1 jam = Rp6.000,-` sampai `12 jam = Rp72.000,-` atau jumlah jam bebas).
  * **Baris 3 (Lebar Penuh):** `Up To You` (`Rp100 / Menit • Waktu Adalah Uang`).
* **Perbaikan Bug Total Menjadi `Rp0,-` Saat Berpindah Menu Kedua Kalinya:** Nominal tagihan sesi kini dipertahankan melalui penyimpanan tagihan terakhir (`lastKnownBillingRupiah`) sehingga meskipun pengguna menekan/berpindah menu berkali-kali saat sesi berjalan, total pada popup tagihan & QRIS tetap tampil akurat dan tidak berubah menjadi `Rp0,-`.
* **Proteksi Anti-Akali Saat Klik Menu Saat Timer Berjalan:** Klik menu manapun (termasuk menu yang sama) saat timer berjalan memunculkan **popup Total Pembayaran & QRIS** beserta *countdown* **5 menit (`05:00`)**.
* **Mode `Up To You` (`Rp100,- / Menit`):** Argo berjalan mulai dari `Rp0,-` lalu naik `Rp100,-` setiap 1 menit (HUD pojok kanan atas berlabel `Total`), dengan minimal total `Rp6.000,-` saat tagihan akhir dihitung.

---

## Fitur Utama

### 1. Paket Jam & Custom Waktu
* **1 Jam - Rp6000,-** (`60 Menit • Tarif Standar`)
* **2 Jam - Rp12.000,-** (`120 Menit • Tarif Standar`)
* **3 Jam - Rp15.000,-** (`180 Menit • Tarif Hemat Anjay!`)
* **4 Jam - Rp24.000,-** (`240 Menit • Rp6.000,- / Jam`)
* **5 Jam - Rp30.000,-** (`300 Menit • Rp6.000,- / Jam`)
* **Custom Waktu:** Masukkan jumlah jam (`1 jam = Rp6.000,-` s/d `12 jam = Rp72.000,-` atau berapa jam pun mulai minimal `1 jam`), kalkulasi durasi dan total harga otomatis terhitung sebelum timer dimulai.

### 2. Up To You (`Pay-As-You-Go`)
* Bermain tanpa batas durasi awal dengan argo **Rp100,- setiap 1 menit** (minimal total **Rp6.000,-** pada tagihan akhir).

### 3. Pembayaran CASH / QRIS & Auto-Shutdown TV
* Menampilkan **`Total Pembayaran Rental PS3 Anda <total harga>`**, keterangan **`Bayar Pakai CASH atau QRIS`**, kode QRIS, hitung mundur **5 menit (`05:00`)** menuju *shutdown/standby* TV, serta tombol **`Kembali Ke Menu Timer`** yang otomatis terpilih.
