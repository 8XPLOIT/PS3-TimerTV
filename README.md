# PS3 Timer

**PS3 Timer** adalah aplikasi timer dan manajemen tarif rental PlayStation 3 untuk **Google TV** dan perangkat **Android**. Aplikasi berjalan di latar belakang dengan indikator mikro di pojok kanan atas layar agar tidak mengganggu permainan saat input TV dialihkan ke **HDMI PS3**, serta mendukung pilihan paket cepat, **Input Harga**, **Tambah Waktu**, mode *pay-as-you-go* **Up To You**, alarm peringatan, konfirmasi pembayaran **CASH atau QRIS**, dan **Auto-Shutdown / Standby TV**.

---

## Ringkasan Pembaruan Terbaru

* **Akurasi Total Bayar Menu `Tambah Waktu` (Contoh 50 Menit = Rp5.000,-):** Saat menu **Tambah Waktu** dihentikan ketika sesi masih berjalan, nominal total bayar mengikuti harga sesi/paket yang sebenarnya (misalnya 50 menit = **Rp5.000,-**), tanpa dipaksa naik menjadi Rp6.000,-.
* **Proteksi Anti-Akali Saat Klik Menu Saat Timer Berjalan (Termasuk Menu yang Sama):** Jika timer sedang berjalan lalu pengguna membuka menu dan menekan menu manapun—baik **1 Jam**, **2 Jam**, **3 Jam**, **Input Harga**, **Tambah Waktu**, **Up To You**, maupun mengklik ulang **menu yang sama** yang sedang berjalan—aplikasi langsung memunculkan **popup Total Pembayaran & QRIS** beserta *countdown* 5 menit sehingga pengguna tidak bisa mengakali berpindah atau mengklik ulang menu di tengah sesi.
* **Popup Tagihan & QRIS Saat `Berhenti Bermain` Ditekan:** Setiap kali sesi sudah berjalan meski baru beberapa detik lalu **Berhenti Bermain** ditekan, popup **Total Pembayaran Rental PS3 Anda ...**, **Bayar Pakai CASH atau QRIS**, kode QRIS, dan *countdown* **5 menit (`05:00`)** tetap muncul.
* **Susunan Menu Utama Google TV (Tanpa Paket 4 Jam):**
  * **Baris 1 (3 Kolom):** `1 Jam - Rp6000,-`, `2 Jam - Rp12.000,-`, dan `3 Jam - Rp15.000,-`.
  * **Baris 2 (2 Kolom):** `Input Harga` (minimal `Rp 6.000`, rumus `1 menit = Rp100,-`) dan `Tambah Waktu` (minimal `10 menit` = `Rp1000,-`, kelipatan blok 10 menit).
  * **Baris 3 (Lebar Penuh):** `Up To You` (`Rp100 / Menit • Waktu Adalah Uang`, argo berjalan mulai `Rp0,-` -> `Rp100,-` di menit pertama, dengan minimal total `Rp6.000,-` saat tagihan akhir).
* **Fokus Otomatis & Tombol Kembali / Back:** Tombol **`Kembali Ke Menu Timer`** langsung terpilih otomatis saat layar tagihan muncul, sementara menekan tombol **Kembali / Back** di remote TV saat popup konfirmasi/tagihan keluar dari aplikasi menuju **Homescreen**.

---

## Fitur Utama

### 1. Paket Cepat
* **1 Jam - Rp6000,-** (`60 Menit • Tarif Standar`)
* **2 Jam - Rp12.000,-** (`120 Menit • Tarif Standar`)
* **3 Jam - Rp15.000,-** (`180 Menit • Tarif Hemat Anjay!`)

### 2. Input Harga (`Custom Harga`)
* Nominal bebas/ganjil mulai dari minimal **Rp 6.000** ke atas dengan rumus **1 menit = Rp100,-** (contoh: `6100` = **1 Jam 1 Menit / 61 Menit**).

### 3. Tambah Waktu (`Custom Waktu`)
* Penambahan durasi mulai dari minimal **10 menit** seharga **Rp1000,-** per blok 10 menit (contoh: **50 menit** = **Rp5.000,-**).

### 4. Up To You (`Pay-As-You-Go`)
* Argo berjalan **Rp100,- setiap 1 menit** tanpa batas durasi awal (HUD pojok kanan atas menampilkan label **`Total`** dan nominal berjalan), dengan minimal total **Rp6.000,-** pada tagihan akhir.
* Saat membuka kembali **PS3 Timer**, tersedia tombol **Kembali ke Game** dan **Berhenti Bermain**.

### 5. Pembayaran CASH / QRIS & Auto-Shutdown TV
* Menampilkan **`Total Pembayaran Rental PS3 Anda <total harga>`**, keterangan **`Bayar Pakai CASH atau QRIS`**, kode QRIS, hitung mundur **5 menit (`05:00`)** menuju *shutdown/standby* TV, serta tombol **`Kembali Ke Menu Timer`** yang otomatis terfokus.
