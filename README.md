# PS3 Timer

Aplikasi timer rental PlayStation 3 untuk **Google TV** dan perangkat Android. Aplikasi ini membantu memantau durasi bermain di pojok layar saat input HDMI PS3 aktif, memutar alarm saat waktu habis, menampilkan nominal tagihan yang harus dibayar, serta membantu mengalihkan/menidurkan layar TV ketika sesi berakhir.

---

## Fitur Utama

* **Pilihan Paket Cepat**
  * **1 Jam - Rp6000,-** (60 menit, tarif standar)
  * **2 Jam - Rp12.000,-** (120 menit, tarif standar)
  * **3 Jam - Rp15.000,-** (180 menit, tarif hemat)
  * **4 Jam - Rp24.000,-** (240 menit, tarif standar)
* **Custom Harga**
  * Masukkan nominal harga sesuai kebutuhan dengan minimal **Rp 12.000** (tarif proporsional Rp 6.000/jam atau Rp 100/menit).
  * Tersedia tombol penyesuaian cepat (`- Rp 1.000`, `+ Rp 1.000`, `+ Rp 5.000`, `Min 12.000`) serta tombol **OK** untuk memastikan input dan memindahkan fokus ke tombol mulai.
* **Custom Waktu**
  * Tambah durasi bermain mulai dari minimal **10 menit** seharga **Rp1000,-** (dan kelipatan Rp 1.000 per blok 10 menit).
  * Dilengkapi tombol cepat (`- 10 Menit`, `+ 10 Menit`, `+ 30 Menit`, `Min 10 Menit`) serta tombol **OK**.
* **Overlay Timer Mikro di Pojok Layar**
  * Menampilkan sisa waktu (`HH:MM:SS`) dalam ukuran ringkas di pojok kanan atas agar tetap terbaca tanpa menutupi tampilan game PS3.
  * Warna indikator berubah saat sisa waktu memasuki 5 menit terakhir.
* **Alarm & Konfirmasi Pembayaran Saat Waktu Habis**
  * Saat waktu habis, alarm berbunyi dan muncul pilihan **YA** atau **TIDAK**.
  * Jika memilih **YA**, alarm berhenti dan aplikasi kembali ke menu untuk memilih paket atau menambah waktu.
  * Jika memilih **TIDAK**, alarm berhenti dan layar menampilkan **`OK. Silahkan bayar Rp...`** sesuai nominal sesi yang dipilih, diikuti hitung mundur 15 detik menuju aksi standby/shutdown TV.
* **Auto-Shutdown / Standby TV**
  * Menggunakan **Admin Perangkat (Device Admin)** agar layar TV dapat dikunci/ditidurkan otomatis saat hitung mundur selesai, dengan dukungan cadangan perintah daya/sleep dan pengembalian ke layar utama TV agar sesi HDMI PS3 tidak berlanjut tanpa batas.

---

## Persiapan Awal Sebelum Dipakai

1. **Instal Aplikasi**
   * Pasang file APK di Google TV atau perangkat Android.
2. **Aktifkan Izin Overlay (`Tampil di atas aplikasi lain`)**
   * Tekan tombol **Izin Overlay** di bagian atas menu utama, lalu izinkan **PS3 Timer** agar timer mengambang bisa tampil di atas game/input HDMI.
3. **Aktifkan Auto-Shutdown TV**
   * Tekan tombol **Auto-Shutdown TV** di bagian atas menu utama, lalu setujui aktivasi **Admin Perangkat** pada dialog yang muncul.

---

## Cara Menggunakan

1. **Mulai Sesi Bermain**
   * Buka **PS3 Timer**, pilih paket yang diinginkan (atau atur lewat **Custom Harga** / **Custom Waktu**), lalu tekan mulai.
   * Aplikasi akan menjalankan timer di latar belakang dan membawa Anda kembali ke layar utama/game; pindahkan sumber TV ke **HDMI PS3** bila belum.
2. **Mengecek Sisa Waktu yang Sedang Jalan**
   * Sisa waktu terlihat pada overlay kecil di pojok kanan atas layar, atau buka kembali aplikasi **PS3 Timer** untuk melihat status sesi aktif, kembali ke game, atau menghentikan timer lebih awal.
3. **Saat Waktu Habis**
   * Dengarkan alarm peringatan lalu pilih **YA** jika pemain ingin lanjut, atau **TIDAK** untuk menampilkan nominal pembayaran dan menjalankan hitung mundur penutupan layar TV.
   * Bila operator perlu segera membuka menu kembali setelah hitung mundur selesai, gunakan tombol reset yang tersedia di layar.

---

## Catatan & Tips Pemakaian

* Pastikan volume media/alarm TV cukup terdengar agar bunyi peringatan waktu habis tidak terlewat.
* Jika **Auto-Shutdown TV** belum berhasil mematikan daya penuh pada model TV tertentu (karena pembatasan sistem pabrikan), periksa pengaturan **Admin Perangkat** atau aktifkan **HDMI-CEC** pada TV.
* Gunakan tombol arah dan tombol pilih pada remote TV (atau sentuhan/keyboard di perangkat Android) untuk berpindah antar menu dan dialog.
```[cite: 11]