[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | [Türkçe](README_tr.md) | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | **Bahasa Indonesia** | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![Layar Utama](docs/screenshots/home_id.jpg)

![Pilih Mode Pengalaman - TV atau Seluler](docs/screenshots/mode_selection.png)

**Launcher dan pusat media Android TV & Seluler modern, dapat disesuaikan, cepat, dan bebas iklan yang dibangun dengan Jetpack Compose.**  
*Solusi lengkap TV & Ponsel yang menyatukan aplikasi, IPTV langsung, portal hiburan, dan dasbor informasi.*

✅ **Kompatibel dengan Android 8.0+ (Android TV, Google TV, TV Box & Ponsel/Tablet)**

[![Android](https://img.shields.io/badge/Platform-Android%20TV%20%26%20Mobile-green.svg?style=for-the-badge&logo=android)](https://developer.android.com/tv)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-5.31-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/OsamaSalsa/Salsa-TV-Launcher/total?style=for-the-badge&logo=github&label=Downloads&color=FF0055)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)
[![Clean & Fast](https://img.shields.io/badge/Performance-Fast%20%26%20Lightweight-FFD700.svg?style=for-the-badge&logo=speedtest)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Ad-Free](https://img.shields.io/badge/Launcher-Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)

---

</div>

## 🚀 Modul Terintegrasi Utama

Sebagian besar antarmuka Smart TV penuh dengan banner promosi, pratinjau video otomatis, dan baris bersponsor. **Salsa TV Launcher** adalah launcher bebas iklan (tanpa iklan dari launcher itu sendiri dan tanpa SDK analitik atau pelacakan) yang menggabungkan kebutuhan TV dan ponsel dalam satu pusat ringan:

1. **📺 IPTV Terintegrasi & Baris Favorit**: Pemutar multi-daftar M3U / `XMLTV EPG` dengan favorit 1-klik di Beranda, perpindahan angka `0–9`, pemulihan error (`Saluran Berikutnya` + coba ulang 15d), dan kejutan **3× `OK`** pada kartu IPTV kosong.
2. **🎥 YouTube TV Terlokalisasi**: Pengalaman Leanback penuh (`YouTube TV`) di Mode TV maupun Mode Seluler dengan stabilitas H.264 / `SurfaceView`, overlay mengambang transparan **D-Pad + Kembali** di ponsel (sembunyi otomatis saat video/iklan diputar, menyisakan 15% bawah bebas untuk Skip Ad), dan penamaan dinamis dalam 21 bahasa.
3. **📥 Downloader**: Pengunduh file dan APK cepat dalam 21 bahasa dengan pemasangan 1-klik dan penyimpanan langsung ke `Downloads`.
4. **🛒 Toko Langsung (`Store`)**: Katalog online dinamis (tanpa daftar aplikasi statis bawaan) berisi **Browser Web**, **Media Sosial**, pemutar, dan utilitas dalam 9 kategori.
5. **🕹️ 4 Portal Game Instan**: Game HTML5 dengan dukungan mouse virtual di **CrazyGames**, **Poki**, **Playhop**, dan **EasyGames** (`easy-games.io`), ditambah bookmark web (**TechnoBaldy**, **YouTube Kids TV**, **Google**, situs kustom) dengan ikon HD dan keyboard IME otomatis.
6. **🛡️ Perisai AdGuard DNS Sistem**: Filter DNS VPN lokal untuk **Blokir Iklan & Pelacak** atau **Mode Keluarga ber-PIN** *(situs eksternal, YouTube, atau portal game mungkin tetap menampilkan iklan pihak ketiganya sendiri)*.
7. **🎙️ Pencarian Suara Universal (`🎤`)**: Mencari aplikasi terpasang, saluran IPTV, Store, dan kueri web/YouTube secara bersamaan di 21 bahasa dengan toleransi salah ketik.

---

## 🆕 Yang Baru (Rilis Terbaru)

### Versi 5.30
* 🎥 **YouTube TV di Mode Seluler & D-Pad Mengambang Cerdas**: YouTube kini membuka antarmuka **YouTube TV** juga di Mode Seluler, dilengkapi kontrol mengambang transparan **D-Pad + Kembali** di kanan bawah yang otomatis sembunyi saat video/iklan mulai diputar, muncul kembali 10 detik saat bagian atas disentuh, dan membiarkan 15% bagian bawah tetap bebas agar **Lewati Iklan (Skip Ad)** bisa langsung diketuk.
* 🛡️ **Photo Picker Tanpa Izin & APK Ringkas (5,19 MB)**: Menghapus izin luas `READ_MEDIA_*` dan menggantinya dengan **Photo Picker** serta **SAF** Android tanpa izin, memperbaiki pencerminan ikon RTL, dan menghadirkan build ringkas 5,19 MB yang bersih.

### Versi 5.27
* 📱 **Ikon Mobile Seragam & Kartu Info 2×2 di Mode Potret**: Dalam Mode Mobile semua ikon tampil sebagai ikon persegi tanpa banner TV persegi panjang, sementara Kartu Info potret menampilkan 4 kartu pertama dalam 2 baris tanpa tumpang tindih dengan ikon.
* 🎛️ **Jendela Tunggal Pengaturan Live di Potret & Perbaikan Pusat Kontrol**: Dalam mode potret, membuka jendela sekunder di Pengaturan Live otomatis menyembunyikan jendela utama, ditambah tata letak Bluetooth vertikal dan sorotan tab aktif yang akurat di Pengaturan.

### Versi 5.26
* 📱 **Dock Bawah Persisten di Mode Potret Seluler**: Dalam orientasi potret, Dock Akses Cepat menjadi bilah horizontal buram yang tetap di bagian bawah di atas area sistem, mendukung seret-untuk-mengurutkan dengan tekan lama.
* 📐 **Layar Potret Adaptif & Pengaturan Seluler**: Tata letak potret responsif di **Pengaturan** (bilah navigasi bawah), **Cuaca**, **Ekonomi**, **Olahraga**, dan **Berita**; opsi **Aplikasi Per Baris** dipindahkan ke dalam **Pengaturan Seluler**.

> 📜 Lihat riwayat rilis lengkap dari **v3.1 hingga v5.30** di **[CHANGELOG.md](CHANGELOG.md)** dan **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)**.

---

## 🏠 Layar Utama, Kustomisasi & Mode Seluler

* **Layar Utama Bersih (Clean Home Screen)**: Tampilan kisi bawah yang rapi tanpa tombol Edit yang mengganggu (urutkan lewat **Tekan Lama `OK`** di TV atau **seret** di Mode Seluler), kursor tidak mencolok, dan jam yang mengecil otomatis saat digulir `240dp`.
* **Desain Datar 100% Tanpa Bayangan**: Batas fokus datar yang tajam di setiap layar, kartu, dialog, dan tombol.
* **Kontrol Tata Letak, Kaca & Warna**: Atur ikon bilah atas (**Pusat Kontrol**, **Pengaturan Langsung**, atau **Keduanya**), label bilah atas (tersembunyi secara default), **Posisi Awal Aplikasi** (6 tingkat, default `450`), **3–7 ikon per baris**, opasitas kaca (10%–100%), **Material You**, **8 warna aksen per profil**, dan **Live UI HUD**.
* **Jam, Tanggal & Sapaan dalam 21 Bahasa**: Tipografi lengkap (**Cairo**, **Playpen Sans Arabic** / **Comic Relief**), format `12j/24j` dengan detik & 3 ukuran, 9 format tanggal, dan sapaan kustom.
* **Mode Seluler & Dock Akses Cepat**: Dirancang juga untuk ponsel & tablet Android — dock geser samping di lanskap (bilah bawah tetap di potret), aplikasi ponsel tanpa bingkai, dan penyusunan sentuh.

---

## ⚡ Performa & Arsitektur Ringan

* **Pramuat Ikon Paralel**: Paket aplikasi, ikon, dan banner didekode secara paralel di banyak inti CPU saat startup.
* **Transisi GPU 60fps**: Animasi fokus `graphicsLayer` (110ms) dan gradien radial ringan menjaga pengguliran tetap mulus bahkan di TV Box hemat.
* **APK Ringkas (~5,2 MB)**: Pengurangan kode R8 dan optimasi WebP tanpa SDK iklan atau pelacakan latar belakang.

---

## 🌙 Screensaver Cerdas & Mode Tidur

* **Serahkan ke Sistem (`Nonaktif`)**: Melepas `FLAG_KEEP_SCREEN_ON` agar screensaver bawaan Android TV berjalan normal.
* **Mode Tidur Bawaan (`Aktif`)**: Default **10 menit** (`2`, `5`, `10`, `15`, `30` mnt) dengan **Pratinjau Langsung** dan 5 mode:
  * **Mode Jam (8 Tema)**: Klasik Minimalis, **Aurora Zamrud dengan Pantulan**, **Cincin Aktivitas Tekno** (RAM/Penyimpanan/CPU), **Kronograf Emas Kerajaan**, plus **4 Jam Alarm Kawaii Anak**.
  * **Wallpaper 4K & Info**: Gradien sudut 45° dengan latar 4K atau Aurora dinamis (9 palet), jam, tanggal, dan sapaan.
  * **Video Sinematik & USB Lokal (`m.youtube.com` / `Media3`)**: 5 preset video, URL/ID YouTube kustom dengan judul terjemahan, atau file video lokal/USB via SAF.
  * **Slideshow Foto**: Folder lokal/USB, foto pilihan, atau koleksi 4K dengan gerakan **Ken Burns / Zoom Halus / Statis**, 6 transisi, 7 efek partikel (Salju, Kunang-kunang, Hujan, Daun Gugur, Sakura, Bintang, Bokeh), musik/MP3, dan peredupan malam.
  * **Dasbor Info & Teks Siaran (12 Tema)**: Siklus otomatis Cuaca / Berita / Ekonomi / Olahraga, atau 12 tema teks animasi dengan **Pembaca Suara (TTS)** dan musik tenang.

---

## 🔒 Profil, Mode Anak, Privasi & Alat Sistem

* **Profil Multi-Pengguna Terisolasi**: Preferensi terpisah per pengguna (warna aksen, wallpaper, screensaver, bahasa, daftar/favorit IPTV, kota cuaca, favorit olahraga, serta izin **Terbuka / Terkunci PIN / Tersembunyi** untuk **Aplikasi, Game, Web, IPTV, Pengaturan, dan Live UI**).
* **Mode Anak dengan PIN Wajib (`4 Tema`)**: **Unicorn Pelangi**, **Taman Ajaib**, **Penjelajah Luar Angkasa**, dan **Hutan Dino** (`1920×1080` dari GitHub), pelindung **Ketuk Ganda (`2×`)**, efek suara, dan **DNS Keluarga** terkunci.
* **PIN Terenkripsi & `Master PIN` Admin**: Tanpa PIN default (`1234` dihapus); konfirmasi dua kali saat membuat PIN, kunci masuk profil opsional, cadangan JSON terenkripsi, dan **`Master PIN` profil `Main`**.
* **Manajer Penyimpanan & 10 Pintasan Sistem**: Urutkan aplikasi berdasarkan ukuran (`MB`) dengan hapus instalan langsung, plus Wi-Fi, Ethernet, Layar, Suara, Tanggal/Waktu, Opsi Pengembang, Pengaturan Sistem, Info Aplikasi, dan **Launcher Manager (ADB Lokal)**.

> ⚠️ **Catatan Penting tentang Mode Anak / Perlindungan Keluarga**: Keluar dari Perlindungan Keluarga di dalam launcher dilindungi oleh PIN 4 digit Anda. Namun, **launcher saja tidak dapat mencegah anak keluar melalui aplikasi lain yang terpasang atau tombol `Home` sistem** kecuali **Salsa TV Launcher** ditetapkan sebagai **Aplikasi Beranda Default** dan Anda juga mengunci **Pengaturan Sistem** (serta launcher/browser lain) dengan PIN.

---

## 🌐 4 Dasbor Langsung Terintegrasi

Akses langsung dari Bilah Atas atau Screensaver Dasbor:
* **🌤️ Cuaca Langsung**: Tampilan 3 tahap (adegan cuaca animasi, prakiraan 7 hari, detail per jam), pencarian kota, dan GPS (`°C` / `°F`).
* **📰 Pusat Berita**: Kartu berita layar penuh di 5 kategori dalam 21 bahasa dengan **Pembaca Suara (TTS)**.
* **💹 Dasbor Ekonomi**: Indeks pasar, mata uang, dan indikator keuangan secara real-time.
* **🏆 Hub Olahraga 9 Cabang (365Scores)**: Skor langsung, peluang menang, klasemen, pemain top, berita, dan latar arena dinamis untuk **9 olahraga utama**: **Sepak Bola**, **Bola Basket**, **Tenis**, **Bola Tangan**, **Bola Voli**, **Sepak Bola Amerika**, **Hoki Es**, **Bisbol**, dan **Rugbi**.

---

## 🛡️ Keamanan & Transparansi Izin

Salsa TV Launcher **tidak memiliki SDK analitik atau pelacakan** dan menjaga privasi di perangkat:
* **HTTPS Secara Default (`network_security_config.xml`)**: Lalu lintas HTTP tidak terenkripsi dinonaktifkan secara global (`cleartextTrafficPermitted="false"`), dengan pengecualian terbatas hanya bila diperlukan.
* **WebView Safe Browsing**: Google Safe Browsing aktif di seluruh WebView (`EnableSafeBrowsing=true`, `MetricsOptOut=true`).
* **Pembaruan OTA Terverifikasi**: `AppUpdateManager` memeriksa **hash SHA-256** (`version.json`), **nama paket**, dan **sertifikat penandatanganan APK** sebelum memasang pembaruan.
* **Tanpa Izin Penyimpanan/Media Luas (`Tanpa MANAGE_EXTERNAL_STORAGE`, `Tanpa READ_MEDIA_*`)**: Menggunakan **Photo Picker** dan pemilih **SAF** Android tanpa izin serta unduhan dalam ruang aplikasi (dicerminkan ke `Downloads` melalui `MediaStore` di Android 10+).

| Izin | Alasan Diperlukan |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Streaming IPTV, mengambil data Cuaca/Berita/Ekonomi/Olahraga, katalog Store, dan pembaruan GitHub OTA. |
| `ACCESS_COARSE_LOCATION` | Lokasi perkiraan opsional (tingkat kota, tanpa GPS presisi) untuk cuaca lokal. |
| `RECORD_AUDIO` | Opsional; hanya digunakan saat Anda memicu **Pencarian Suara (`🎤`)**. |
| `REQUEST_INSTALL_PACKAGES` | Hanya digunakan saat Anda memasang APK lewat **Downloader**, **Store**, atau **Pembaruan OTA**. |
| `REQUEST_DELETE_PACKAGES` | Hanya digunakan saat Anda mengetuk **Hapus** di **Manajer Penyimpanan Aplikasi**. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Hanya digunakan saat Anda mengaktifkan **Perisai AdGuard DNS / Perlindungan Keluarga** lokal. |
| `RECEIVE_BOOT_COMPLETED` | Memulai launcher dan memulihkan perlindungan DNS opsional saat perangkat menyala. |

---

## 📱 Tangkapan Layar

<div align="center">

| Layar Utama & Cahaya Sekitar | Wallpaper 4K & Foto Sendiri |
| :---: | :---: |
| ![Layar Utama](docs/screenshots/home_screen.png) | ![Wallpaper](docs/screenshots/wallpaper_grid.png) |

| Pemutar IPTV Terintegrasi | Toko (`Store`) |
| :---: | :---: |
| ![Pemutar IPTV](docs/screenshots/iptv_player.png) | ![Toko](docs/screenshots/store_screen.png) |

| Portal Game | Downloader |
| :---: | :---: |
| ![Portal Game](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| Pengaturan & Pintasan TV | Mode Screensaver |
| :---: | :---: |
| ![Pengaturan & Pintasan TV](docs/screenshots/settings_screen.png) | ![Mode Screensaver](docs/screenshots/screensaver_modes.jpg) |

| Pusat Berita | Hub Olahraga |
| :---: | :---: |
| ![Pusat Berita](docs/screenshots/news_center.png) | ![Hub Olahraga](docs/screenshots/sports_hub.png) |

| Dasbor Ekonomi | Cuaca Langsung |
| :---: | :---: |
| ![Dasbor Ekonomi](docs/screenshots/economic_dashboard.png) | ![Cuaca Langsung](docs/screenshots/weather_screen.png) |

| Pencarian Universal & Suara |
| :---: |
| ![Pencarian Universal & Suara](docs/screenshots/voice_search.png) |

| Pilih Mode Pengalaman (TV / Seluler) |
| :---: |
| ![Pilih Mode Pengalaman (TV / Seluler)](docs/screenshots/mode_selection.png) |

| Pengaturan Mode Seluler | Launcher dalam Mode Seluler |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Pengaturan Mode Seluler" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Launcher dalam Mode Seluler" /> |

</div>

---

## 📥 Unduh & Pemasangan APK

> ℹ️ **Catatan Platform**: Salsa TV Launcher berjalan secara native di **Android TV, Google TV, dan TV Box** (navigasi remote D-Pad) serta mendukung **smartphone dan tablet Android** melalui **Mode Seluler** bawaan (seret sentuh untuk mengurutkan, orientasi Potret/Lanskap/Otomatis, ikon ponsel tanpa bingkai, dan dock bawah persisten di potret atau dock samping di lanskap). Alat khusus TV seperti `Launcher Manager` via ADB lokal dan pintasan remote ditujukan untuk TV, sedangkan ponsel mengatur launcher default melalui Pengaturan Beranda Android standar.

### Opsi 1: Unduh APK Langsung
Unduh APK rilis terbaru langsung ke perangkat Android TV atau ponsel Anda:

👉 **[Unduh APK Salsa TV Launcher Terbaru](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **Tautan Singkat Eksternal Downloader (Kode AFTVnews `8829018`)**: **[https://aftv.news/8829018](https://aftv.news/8829018)** *(pemendek URL eksternal pihak ketiga)*

### Opsi 2: Pemasangan via ADB
```bash
# Hubungkan ke alamat IP Android TV Anda
adb connect <ALAMAT_IP_TV_ANDA>:5555

# Pasang APK
adb install -r salsa-tv-launcher.apk
```

### Opsi 3: Tetapkan sebagai Launcher Default (`Launcher Manager` via ADB Lokal)
1. Buka **Pengaturan > Sistem & Pintasan TV** dan pilih **Launcher Manager** (atau gunakan pengaturan Beranda Android di ponsel).
2. Ikuti panduan 3 langkah TV: aktifkan **Opsi Pengembang & Debugging Jaringan**, ketuk **Hubungkan**, lalu **Tetapkan sebagai HOME** (dilengkapi peringatan keamanan dan pemulihan 1-klik).

---

## 🎮 Pintasan Remote Control

| Tombol Remote | Aksi |
| :--- | :--- |
| **Panah D-Pad** | Navigasi cepat antar aplikasi, saluran, dan pengaturan. |
| **OK / Tengah** | Membuka aplikasi atau memutar saluran IPTV terpilih. |
| **Tekan Lama OK** | Membuka menu pengelolaan (Urutkan, Kunci PIN, Sembunyikan, Game, Info/Hapus). |
| **Tombol Angka (`0–9`)** | **Pindah Saluran Cepat**: ketik nomor saluran dari Beranda, Daftar IPTV, atau Pemutar (`OK` konfirmasi, `Kembali` ubah). |
| **Menu (`☰` Tiga Garis)** | Kontekstual: membuka **Pengaturan** di Beranda, **Pengaturan IPTV** di IPTV (`INFO`/`GUIDE` untuk OSD), dan **Mouse Virtual** di Web & Game. |
| **Suara / Assistant (`🎤`)** | Membuka Pencarian Suara Universal. |
| **Tombol Pengaturan** | Membuka Pusat Kontrol atau Pengaturan sesuai preferensi Anda. |
| **Tombol Kembali** | Kembali ke layar sebelumnya atau tetap aman di Beranda tanpa keluar ke sistem. |
| **Ketuk Ganda (`Double-tap • 2×`)** | **Perlindungan Mode Anak**: ketukan ke-1 pada Pengaturan, Menu (`☰`), Profil, IPTV, atau `OK` lama menampilkan petunjuk 2d; ketukan ke-2 membuka PIN. |

---

## 🛠️ Tumpukan Teknologi

* **Bahasa**: [Kotlin](https://kotlinlang.org/)
* **Kerangka UI**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Arsitektur**: MVVM + Coroutines & StateFlow
* **Mesin Gambar**: [Coil](https://coil-kt.github.io/coil/)
* **Pemutar Media**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 Dukungan & Kontak

Salsa TV Launcher adalah alat yang gratis dan bermanfaat. Untuk dukungan, pertanyaan, atau saran, hubungi kami di 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## 📄 Lisensi & Hak Cipta

Dirancang dan dikembangkan oleh **© Osama Salsa**.  
Repositori ini menyimpan APK rilis resmi yang dikompilasi, dokumentasi multibahasa, catatan perubahan, tangkapan layar, dan manifes pembaruan OTA terverifikasi (`version.json`).

<div align="center">
  <sub>Dibuat dengan ❤️ untuk pengalaman launcher yang bersih, cepat, dan bebas iklan di seluruh dunia.</sub>
</div>
