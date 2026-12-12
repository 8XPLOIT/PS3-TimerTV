<div align="center">

<img src="docs/images/banner.png" alt="PS3 Timer" width="100%">

<br>

![Platform](https://img.shields.io/badge/platform-Google%20TV%20%7C%20Android-3DDC84?logo=android&logoColor=white&style=for-the-badge)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9-7F52FF?logo=kotlin&logoColor=white&style=for-the-badge)
![minSdk](https://img.shields.io/badge/minSdk-26-1E1B4B?style=for-the-badge)
![Versi](https://img.shields.io/badge/versi-1.4.4%20Final-DC2626?style=for-the-badge)
![Lisensi](https://img.shields.io/badge/lisensi-MIT-FBBF24?style=for-the-badge)

**Timer, tarif, dan tagihan rental PlayStation 3 yang berjalan senyap di pojok layar TV.**

[Pratinjau](#-pratinjau) · [Fitur](#-fitur) · [Tarif](#-tarif) · [Instalasi](#-instalasi) · [Build](#-build-dari-source) · [Struktur](#-struktur-project)

</div>

---

## Tentang

**PS3 Timer** (`com.ps3timertv.nemo`) membantu pemilik rental PS3 mengelola waktu main dan biaya langsung dari **Google TV**, tanpa perangkat tambahan.

Pelanggan memilih paket di menu, lalu pindah ke input HDMI PS3. Timer terus berjalan sebagai overlay kecil di pojok kanan atas, jadi permainan tidak terganggu. Saat waktu habis, layar tagihan muncul lengkap dengan QRIS, dan TV otomatis masuk standby bila pembayaran tidak dilanjutkan.

---

## 📺 Pratinjau

> Gambar di bawah dirender dari layout, warna, dan teks asli project. Untuk dokumentasi yang lebih akurat, ganti dengan tangkapan layar dari TV Anda (`adb exec-out screencap -p > docs/images/screen-menu.png`).

<table>
  <tr>
    <td width="50%"><img src="docs/images/screen-menu.png" alt="Menu utama"><br><sub><b>Menu utama</b> · pilih paket 1 s/d 5 jam, Custom, atau Up To You</sub></td>
    <td width="50%"><img src="docs/images/screen-popup.png" alt="Popup sesi berjalan"><br><sub><b>Popup sesi berjalan</b> · muncul saat user kembali ke menu, menampilkan waktu dan biaya</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/images/screen-hud.png" alt="HUD timer"><br><sub><b>HUD mikro</b> · timer di pojok kanan atas selama bermain</sub></td>
    <td width="50%"><img src="docs/images/screen-hud-warning.png" alt="HUD peringatan"><br><sub><b>HUD peringatan</b> · berubah merah saat sisa waktu 5 menit atau kurang</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/images/screen-timeout.png" alt="Layar waktu habis"><br><sub><b>Waktu habis</b> · total pembayaran, QRIS, dan hitung mundur standby TV</sub></td>
    <td width="50%"><img src="docs/images/screen-custom.png" alt="Custom waktu"><br><sub><b>Custom Waktu</b> · input jam dengan pratinjau biaya langsung</sub></td>
  </tr>
</table>

---

## ✨ Fitur

| | Fitur | Keterangan |
|---|---|---|
| ⏱️ | **Paket jam** | Preset 1, 2, 3, 4, dan 5 jam dengan tarif tetap. |
| 🎛️ | **Custom Waktu** | Input jumlah jam bebas (minimal 1 jam), biaya dihitung otomatis. |
| 🔄 | **Up To You** | Mode *pay as you go*, Rp100 per menit tanpa batas waktu. |
| 🪟 | **Popup sesi berjalan** | Saat user kembali ke menu, popup besar menampilkan waktu dan biaya. Fokus remote langsung ke **Kembali ke Game**, dan **Hentikan Timer** ada di sebelahnya. |
| 📍 | **HUD overlay** | Timer mengambang di pojok kanan atas, berubah merah di 5 menit terakhir. |
| 🔔 | **Alarm waktu habis** | Alarm berbunyi dan layar tagihan tampil otomatis. |
| 💳 | **Tagihan CASH / QRIS** | Total pembayaran dan kode QRIS tampil di layar. |
| 🔌 | **Auto-Shutdown TV** | Hitung mundur 5 menit, lalu TV dikunci atau standby otomatis. |
| ➕ | **Perpanjang sesi** | Tambah waktu tanpa kehilangan akumulasi biaya sesi sebelumnya. |
| 🎮 | **Ramah remote** | Navigasi D-pad penuh, fokus ditandai warna merah. |

### Popup sesi berjalan

Sebelumnya tombol *Kembali ke Game* dan *Hentikan Timer* menyatu di menu. Sekarang keduanya berada di popup, sehingga pelanggan selalu melihat biaya berjalan sebelum memutuskan.

- **Paket biasa:** menampilkan sisa waktu dan total biaya paket.
- **Up To You:** menampilkan durasi bermain dan biaya yang naik tiap menit, diperbarui langsung selama popup terbuka.
- Tombol **Back** di remote sama dengan *Kembali ke Game*.
- Popup menutup sendiri saat timer berhenti atau waktu habis.

---

## 💰 Tarif

| Paket | Durasi | Biaya | Catatan |
|---|---|---|---|
| 1 Jam | 60 menit | Rp6.000 | Tarif standar |
| 2 Jam | 120 menit | Rp12.000 | Tarif standar |
| 3 Jam | 180 menit | Rp15.000 | **Tarif hemat** |
| 4 Jam | 240 menit | Rp24.000 | Tarif standar |
| 5 Jam | 300 menit | Rp30.000 | Tarif standar |
| Custom | N jam (min. 1) | N × Rp6.000 | Contoh: 12 jam = Rp72.000 |
| Up To You | Bebas | Rp100 / menit | Minimal total Rp6.000 |

Semua angka tarif berada di satu tempat: [`RentalPricingCalculator.kt`](app/src/main/java/com/ps3timertv/nemo/model/RentalPricingCalculator.kt). Ubah di sana bila tarif rental Anda berbeda, lalu sesuaikan teks di `res/values/strings.xml`.

---

## 🔁 Alur Penggunaan

```mermaid
flowchart TD
    A[Buka PS3 Timer di Google TV] --> B[Pilih paket / Custom / Up To You]
    B --> C[Timer berjalan di latar belakang]
    C --> D[Pindah ke input HDMI PS3]
    D --> E[HUD timer tampil di pojok kanan atas]
    E --> F{User kembali ke menu?}
    F -- Ya --> G[Popup: waktu + biaya]
    G --> H[Kembali ke Game]
    G --> I[Hentikan Timer]
    H --> E
    I --> K
    F -- Tidak --> J{Waktu habis?}
    J -- Belum --> E
    J -- Ya --> K[Alarm + layar tagihan CASH / QRIS]
    K --> L{Pelanggan lanjut?}
    L -- Tambah waktu --> B
    L -- Selesai --> M[Hitung mundur 5 menit]
    M --> N[TV standby otomatis]
```

---

## 📲 Instalasi

### Prasyarat

- Google TV atau Android TV dengan **Android 8.0 (API 26)** atau lebih baru
- Developer options dan **USB/Network debugging** aktif di TV (untuk instalasi via ADB)

### 1. Pasang APK

Unduh APK dari tab **Actions → Artifacts** di repositori ini (lihat [Build](#-build-dari-source)), lalu pasang lewat ADB:

```bash
adb connect <IP-TV>:5555
adb install -r PS3-Timer-v1.4.4-debug.apk
```

### 2. Beri izin

Aplikasi butuh dua izin agar berfungsi penuh. Tombol pintasnya ada di pojok kanan atas menu utama.

| Izin | Fungsi | Cara |
|---|---|---|
| **Tampil di atas aplikasi lain** | Menampilkan HUD dan layar tagihan di atas HDMI | Tekan **Izin Overlay**, atau lewat ADB (di bawah) |
| **Admin Perangkat** | Mematikan layar TV saat waktu habis | Tekan **Auto-Shutdown TV** lalu aktifkan |

```bash
adb shell appops set com.ps3timertv.nemo SYSTEM_ALERT_WINDOW allow
```

> Beberapa firmware Google TV membatasi menu Aksesibilitas untuk APK luar. Bila Admin Perangkat gagal, aktifkan **HDMI-CEC** di setelan TV agar TV ikut standby, atau gunakan layanan aksesibilitas bawaan aplikasi sebagai cadangan.

### 3. Ganti QRIS

Kode QRIS bawaan adalah placeholder. Timpa file berikut dengan QRIS toko Anda sebelum build:

```
app/src/main/res/drawable/qr_payment_qris.png
```

---

## 🛠 Build dari Source

### GitHub Actions (disarankan)

Setiap push ke `main` atau `master` menjalankan workflow [`build-apk.yml`](.github/workflows/build-apk.yml):

1. Menjalankan unit test tarif (`testDebugUnitTest`)
2. Membangun APK **debug** dan **release (unsigned)**
3. Mengunggah keduanya sebagai artifact (disimpan 90 hari)

Anda juga bisa memicunya manual lewat **Actions → Build PS3 Timer APK → Run workflow**.

### Build lokal

Butuh **JDK 17**, **Android SDK 34**, dan **Gradle 8.7**.

```bash
gradle testDebugUnitTest      # jalankan unit test
gradle assembleDebug          # APK debug
gradle assembleRelease        # APK release (unsigned)
```

Hasil berada di `app/build/outputs/apk/`.

---

## 🧩 Cara Kerja

```
┌──────────────────┐   start / stop / finish    ┌───────────────────────┐
│   MainActivity   │ ─────────────────────────► │  TimerOverlayService  │
│  menu + popup    │                            │  foreground service   │
│  sesi berjalan   │ ◄───────────────────────── │  timer · HUD · alarm  │
└──────────────────┘     broadcast tick         └──────────┬────────────┘
                                                           │ waktu habis
                                                           ▼
                                                ┌───────────────────────┐
                                                │   TvShutdownManager   │
                                                │ Device Admin · Aksesi-│
                                                │ bilitas · shell       │
                                                └───────────────────────┘
```

- **`MainActivity`** menampilkan menu paket dan popup sesi berjalan. Ia menerima *broadcast tick* dari service dan memperbarui waktu serta biaya tanpa polling.
- **`TimerOverlayService`** adalah *foreground service* pemilik seluruh state sesi: `CountDownTimer` untuk paket jam, penghitung biaya per menit untuk Up To You, HUD overlay, layar tagihan, dan alarm.
- **`TvShutdownManager`** mencoba mematikan layar berurutan: Device Admin `lockNow()`, aksi kunci layar via Aksesibilitas, lalu perintah shell sebagai pilihan terakhir.
- **`RentalPricingCalculator`** menyimpan seluruh aturan tarif dan format tampilan. Logikanya murni, jadi mudah diuji.

---

## 📁 Struktur Project

```
PS3-TimerTV/
├── .github/workflows/build-apk.yml      # CI: test + build APK
├── docs/images/                         # gambar untuk README
└── app/src/
    ├── main/
    │   ├── java/com/ps3timertv/nemo/
    │   │   ├── ui/MainActivity.kt                 # menu + popup sesi berjalan
    │   │   ├── service/TimerOverlayService.kt     # timer, HUD, tagihan, alarm
    │   │   ├── service/TvPowerAccessibilityService.kt
    │   │   ├── receiver/TvDeviceAdminReceiver.kt
    │   │   ├── model/RentalPricingCalculator.kt   # tarif & format
    │   │   └── util/TvShutdownManager.kt          # standby TV
    │   ├── res/layout/
    │   │   ├── activity_main.xml                  # menu utama
    │   │   ├── dialog_active_session.xml          # popup sesi berjalan
    │   │   ├── dialog_custom_time.xml
    │   │   ├── layout_floating_timer.xml          # HUD
    │   │   └── layout_timeout_overlay.xml         # layar waktu habis
    │   └── AndroidManifest.xml
    └── test/.../RentalPricingCalculatorTest.kt    # unit test tarif
```

---

## 🧰 Teknologi

| | |
|---|---|
| Bahasa | Kotlin (JVM 17) |
| SDK | `minSdk 26` · `targetSdk 34` · `compileSdk 34` |
| UI | Android View + AppCompat, tema gelap indigo |
| Build | Gradle 8.7, GitHub Actions |
| Pengujian | JUnit 4 |

---

## 🗒 Riwayat Rilis

### v1.4.4 Final

- Nama paket baru: `com.ps3timertv.nemo`.
- Klik menu manapun langsung membuka menu yang dipilih dalam satu kali klik.
- Layar waktu habis menampilkan total pembayaran, QRIS, dan hitung mundur 5 menit menuju standby TV.
- Tipografi tombol paket diperbesar agar nyaman dibaca dari jarak TV.
- **Popup sesi berjalan:** tombol *Kembali ke Game* dan *Hentikan Timer* kini berupa popup yang menampilkan waktu dan biaya.

---

## 📄 Lisensi

Dirilis di bawah [Lisensi MIT](LICENSE). © 2026 Infinite Exploit.

<div align="center">
<sub>Dibuat oleh <b>Kapten Nemo</b> untuk rental PS3 yang tertib waktu dan jelas biayanya.</sub>
</div>
