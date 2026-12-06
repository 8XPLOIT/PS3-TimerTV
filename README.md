# PS3 Timer

**PS3 Timer** adalah aplikasi timer rental PlayStation 3 untuk **Google TV** dan perangkat **Android** yang dirancang untuk memudahkan pengelolaan durasi bermain, perhitungan tarif, peringatan waktu habis, konfirmasi tagihan QRIS, hingga peniduran/penguncian layar TV secara otomatis[cite: 11, 17, 18, 20, 21, 22, 23, 24]. Aplikasi ini tetap berjalan di latar belakang dan menampilkan indikator waktu kecil di pojok kanan atas layar agar tidak mengganggu permainan ketika sumber TV dialihkan ke **HDMI PS3**[cite: 11, 17, 23].

---

## Ringkasan Pembaruan Terbaru

Seluruh pembaruan terkini telah diselaraskan untuk pengalaman penggunaan yang konsisten, jelas, dan bebas efek transisi berlebih pada layar TV maupun Android[cite: 17, 20, 21, 22, 23, 24]:

* **Antarmuka & Teks Selaras dengan Tampilan Terbaru:** Susunan menu utama, banner sesi aktif, serta dialog **Custom Harga** dan **Custom Waktu** menggunakan tata letak yang rapi, kontras tinggi, tanpa efek *zoom-in* saat fokus berpindah menggunakan remote atau sentuhan[cite: 17, 20, 21, 22, 23, 24].
* **Alarm Peringatan 1 Menit Saat Waktu Habis:** Saat waktu sewa mencapai akhir, alarm berbunyi selama **1 menit (60 detik)** dan akan berhenti lebih awal segera setelah pengguna memilih **YA** atau **TIDAK**[cite: 17, 24].
* **Perhitungan Tarif Kumulatif di Seluruh Sesi & Tambahan Waktu:** Jika pengguna kehabisan waktu lalu memilih **YA** untuk melanjutkan dan memilih paket, **Input Harga**, maupun **Tambah Waktu**, setiap nominal sesi atau perpanjangan dihitung dan diakumulasikan sehingga tidak ada waktu atau biaya yang terlewat[cite: 24].
* **Pop-up Tagihan Akhir, QRIS, & Tombol Kembali ke Menu Timer:** Saat pengguna memilih **TIDAK** untuk mengakhiri sesi, layar menampilkan **`Total Biaya Rental PS3 Anda Adalah Rp...,-`**, diikuti label **`Bayar Pakai QRIS`**, kode QRIS berbingkai putih agar mudah dipindai, hitung mundur penutupan layar TV, serta tombol **`Kembali Ke Menu Timer`**[cite: 17, 18, 24].
* **Tombol Kembali / Back Menuju Homescreen:** Jika pengguna menekan tombol **Kembali / Back** pada remote saat berada pada alur konfirmasi/perpanjangan setelah waktu habis tanpa menentukan pilihan, aplikasi menghentikan sesi/overlay dan langsung kembali ke **Homescreen** (keluar dari aplikasi)[cite: 24].

---

## Fitur Utama

### 1. Pilihan Paket Cepat
Tersedia pilihan paket durasi siap pakai dengan rincian waktu dan tarif yang jelas[cite: 11, 17, 22, 23]:
* **1 Jam - Rp6000,-** (`60 Menit • Tarif Standar`)[cite: 17, 22, 23]
* **2 Jam - Rp12.000,-** (`120 Menit • Tarif Standar`)[cite: 17, 22, 23]
* **3 Jam - Rp15.000,-** (`180 Menit • Tarif Hemat Anjay!`)[cite: 17, 22, 23]
* **4 Jam - Rp24.000,-** (`240 Menit • Tarif Standar`)[cite: 17, 22, 23]

### 2. Custom Harga (`Input Harga`)
* Memungkinkan memasukkan nominal harga sesuai kebutuhan mulai dari minimal **Rp 12.000** dengan perhitungan durasi otomatis (tarif proporsional **Rp 6.000/jam** atau **Rp 100/menit**)[cite: 11, 20, 24].
* Dilengkapi tombol penyesuaian cepat (**`- Rp 1.000`**, **`+ Rp 1.000`**, **`+ Rp 5.000`**, **`Min 12.000`**), tombol **`OK`** untuk memastikan input, tombol **`Batal`**, serta tombol **`Mulai Waktu`**[cite: 11, 20, 24].

### 3. Custom Waktu (`Tambah Waktu`)
* Memungkinkan penambahan durasi bermain mulai dari minimal **10 menit** seharga **Rp1000,-** (`Rp 1.000 per 10 menit`, berlaku kelipatan blok 10 menit)[cite: 11, 21, 24].
* Dilengkapi tombol penyesuaian cepat (**`- 10 Menit`**, **`+ 10 Menit`**, **`+ 30 Menit`**, **`Min 10 Menit`**), tombol **`OK`**, tombol **`Batal`**, serta tombol **`Mulai Waktu`**[cite: 11, 21, 24].

### 4. Overlay Timer Mikro di Pojok Layar
* Menampilkan sisa waktu dalam format **`HH:MM:SS`** berukuran ringkas di pojok kanan atas agar tetap terbaca selama bermain game di input HDMI PS3[cite: 11, 17, 23].
* Indikator visual berubah saat sisa waktu memasuki **5 menit terakhir** sebagai penanda awal bagi pemain[cite: 11, 17].

### 5. Alarm, Kalkulasi Total, QRIS, & Auto-Shutdown TV
* **Saat Waktu Habis:** Alarm berbunyi hingga **1 menit** dan memunculkan pertanyaan **`Waktu Anda Habis. Tambah Waktu?`** dengan pilihan **`YA`** dan **`TIDAK`**[cite: 17, 24].
* **Jika Memilih `YA`:** Alarm berhenti dan aplikasi membuka menu agar pengguna dapat memilih paket, **Input Harga**, atau **Tambah Waktu** dengan perhitungan tarif yang terus terakumulasi[cite: 11, 24].
* **Jika Memilih `TIDAK`:** Alarm berhenti dan muncul tampilan tagihan akhir:
  * Judul nominal: **`Total Biaya Rental PS3 Anda Adalah Rp...,-`** (menyesuaikan total biaya rental yang dihitung)[cite: 24].
  * Panduan pembayaran: **`Bayar Pakai QRIS`** lengkap dengan gambar QRIS di atas latar putih bersih[cite: 17, 24].
  * Hitung mundur **15 detik** menuju aksi *shutdown* / *standby* layar TV serta tombol **`Kembali Ke Menu Timer`** untuk membuka kembali menu aplikasi[cite: 11, 17, 24].
* **Auto-Shutdown / Standby TV:** Memanfaatkan **Admin Perangkat (Device Admin)** dengan cadangan dukungan *Accessibility Service*, perintah daya/sleep, serta pengembalian ke layar utama TV agar sesi HDMI PS3 tidak berlangsung tanpa batas[cite: 11, 17].

---

## Persiapan Awal Sebelum Dipakai

1. **Pasang Aplikasi**
   * Instal file APK **PS3 Timer** pada perangkat **Google TV** atau **Android** Anda[cite: 11].
2. **Aktifkan Izin Overlay (`Tampil di atas aplikasi lain`)**
   * Tekan tombol **Izin Overlay** di bagian atas menu utama, lalu berikan izin **Tampil di atas aplikasi lain** untuk **PS3 Timer** agar timer mengambang dapat muncul di atas permainan atau input HDMI[cite: 11, 22].
   * Alternatif melalui ADB (bila diperlukan pada perangkat Google TV tertentu):
     ```bash
     adb shell appops set com.ps3timer.nemo SYSTEM_ALERT_WINDOW allow
     ```
    [cite: 17]
3. **Aktifkan Auto-Shutdown TV**
   * Tekan tombol **Auto-Shutdown TV** di bagian atas menu utama, lalu setujui aktivasi **Admin Perangkat** (`PS3 Timer Auto-Standby TV`) pada dialog yang muncul[cite: 11, 17, 22].

---

## Panduan Penggunaan

### Memulai Sesi Bermain
1. Buka **PS3 Timer**[cite: 11].
2. Pilih salah satu paket cepat (**1 Jam**, **2 Jam**, **3 Jam**, atau **4 Jam**), atau atur durasi/biaya melalui **Input Harga** maupun **Tambah Waktu**[cite: 11, 22].
3. Tekan mulai / **Mulai Waktu**—timer berjalan di latar belakang, menampilkan *overlay* di pojok kanan atas, lalu pindahkan sumber TV ke **HDMI PS3** bila belum[cite: 11, 17, 23].

### Memeriksa atau Mengelola Sesi yang Sedang Jalan
* Lihat sisa waktu langsung pada *overlay* di pojok kanan atas layar[cite: 11, 23].
* Buka kembali **PS3 Timer** kapan saja untuk melihat banner **TIMER PS3 SEDANG BERJALAN**, menekan **Kembali ke Game**, atau menekan **Hentikan Timer**[cite: 17, 23].

### Saat Waktu Habis
* **Ingin Lanjut Bermain (`YA`):** Alarm langsung berhenti dan Anda diarahkan ke menu untuk memilih paket, **Input Harga**, atau **Tambah Waktu**. Total biaya tetap terhitung[cite: 11, 24].
* **Selesai Bermain (`TIDAK`):** Alarm berhenti dan layar menampilkan **`Total Biaya Rental PS3 Anda Adalah Rp...,-`**, teks **`Bayar Pakai QRIS`**, kode QRIS, hitung mundur 15 detik sebelum TV *shutdown/standby*, serta tombol **`Kembali Ke Menu Timer`**[cite: 11, 17, 24].
* **Menekan Tombol Kembali / Back di Remote:** Jika belum mengonfirmasi pilihan lanjut/tambah waktu setelah waktu habis lalu menekan **Kembali / Back**, aplikasi akan menghentikan sesi/overlay dan langsung kembali ke **Homescreen**[cite: 24].

---

## Tips & Catatan Operasional

* Pastikan volume media dan alarm TV berada pada tingkat yang cukup jelas agar bunyi peringatan waktu habis terdengar oleh pemain[cite: 11].
* Jika **Auto-Shutdown TV** belum mematikan daya penuh pada merek atau model TV tertentu akibat pembatasan sistem pabrikan, periksa kembali status **Admin Perangkat** atau aktifkan **HDMI-CEC** pada pengaturan TV[cite: 11, 17].
* Gunakan tombol arah dan tombol pilih pada remote TV (atau sentuhan/keyboard pada perangkat Android) untuk berpindah antar tombol maupun dialog dengan nyaman[cite: 11].