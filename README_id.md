[English](README.md) | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | **Bahasa Indonesia** | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa – Peluncur TV (v6.15)

**Peluncur dan layar beranda Android TV bebas iklan dengan pemutar IPTV bawaan, pusat media, dan dukungan Google TV. Juga berfungsi di ponsel dan tablet Android.**

Dibuat dengan Kotlin dan Jetpack Compose. Kompatibel dengan Android 8.0+ (Android TV, Google TV, kotak TV, serta ponsel/tablet).

![Layar beranda Salsa TV Launcher di Android TV](docs/screenshots/home_id.jpg)

[![Android](https://img.shields.io/badge/Platform-Android%20TV%20%26%20Mobile-green.svg?style=for-the-badge&logo=android)](https://developer.android.com/tv)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-6.15-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest)
[![APK Size](https://img.shields.io/badge/APK-8.17%20MB-0284C7.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)
[![Downloads](https://img.shields.io/github/downloads/OsamaSalsa/Salsa-TV-Launcher/total?style=for-the-badge&logo=github&label=Downloads&color=FF0055)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)
[![Clean & Fast](https://img.shields.io/badge/Performance-Fast%20%26%20Lightweight-FFD700.svg?style=for-the-badge&logo=speedtest)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Ad-Free](https://img.shields.io/badge/Launcher-Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)

</div>

---

## Fitur

Sebagian besar layar beranda smart TV dipenuhi banner promosi, pratinjau video otomatis, dan baris bersponsor. Salsa TV Launcher adalah peluncur bebas iklan: tidak menampilkan iklan sendiri dan tidak menyertakan SDK analitik atau pelacakan. Menggabungkan alat TV dan seluler harian Anda dalam satu hub ringan.

1. **Pemutar IPTV dengan Favorit**: Pemutar yang mendukung banyak daftar putar M3U dan panduan XMLTV EPG dengan favorit 1 klik di Beranda, zapping saluran numerik 0–9, dan pemulihan kesalahan cerdas (Saluran Berikutnya plus coba lagi otomatis 15 detik). Menekan OK tiga kali pada kartu IPTV kosong membuka hadiah tersembunyi.
2. **YouTube TV (TV dan Ponsel)**: Pengalaman penuh YouTube TV Leanback di Mode TV dan Mode Ponsel, dengan stabilitas SurfaceView dan H.264, lapisan transparan, dan judul dalam 33 bahasa. Dalam Mode Ponsel, overlay D-Pad dan Kembali transparan di kanan bawah bersembunyi saat pemutaran, menyisakan 15% area bawah untuk Lewati Iklan dan kontrol.
3. **Pengunduh (Downloader)**: Pengunduh APK dan file cepat dalam 33 bahasa (misalnya Downloader dan داونلودر), dengan pemasangan APK 1 klik dan penyimpanan langsung ke folder Unduhan.
4. **Toko Langsung (Live Store)**: Katalog aplikasi daring dinamis tanpa daftar bawaan statis. Mencakup peramban web, media sosial, pemutar media, dan utilitas dalam 9 kategori.
5. **Empat Portal Game dan Penanda Web**: Mainkan game web HTML5 dengan dukungan mouse virtual di CrazyGames, Poki, Playhop, dan EasyGames (easy-games.io). Penanda web mencakup TechnoBaldy, YouTube Kids TV, Google, dan situs khusus, dengan pengambilan ikon resolusi tinggi dan papan ketik otomatis pada kolom input.
6. **Perisai AdGuard DNS**: Filter DNS lokal berbasis VPN dengan dua mode: Pemblokiran Iklan & Pelacak serta Mode Keluarga Dilindungi PIN. (Situs web eksternal, YouTube, dan portal game mungkin masih menampilkan iklan pihak ketiga mereka sendiri).
7. **Pencarian Suara dan Pencarian Samar Cerdas**: Mencari aplikasi terpasang, saluran IPTV, entri Toko, serta kueri web atau YouTube secara bersamaan dalam 33 bahasa dengan toleransi kesalahan ketik.
8. **Pusat Notifikasi, Pengingat & Google Kalender**: Buka dari ikon lonceng di bilah atas untuk melihat tampilan **Sebulan Penuh**, **Sehari Penuh (24 jam)**, dan **Pengingat Mendatang**. Buat atau edit acara dengan **Alarm Terkait** atau **Acara Saja**, sinkronkan akun Google Kalender masing-masing profil (kalender perangkat atau tautan `.ics`), tambahkan otomatis hari libur keagamaan dan nasional Google sesuai negara, serta sembunyikan tanpa menghapus.

> Lihat riwayat rilis lengkap dari v3.1 hingga v6.15 di [CHANGELOG.md](CHANGELOG.md) dan di [Rilis GitHub](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases).

### Yang Baru di v6.15

Versi stabil terbaru: **v6.15** (Build 90 • APK ringkas `8,17 MB` • SHA-256 terverifikasi)

* **Geser ikon dock seluler, wallpaper GitHub & Inputs (v6.15)**: Tekan lama dan seret langsung ikon dock bawah di Mode Seluler **tanpa menu** (tersimpan per profil, RTL/LTR); semua **202 wallpaper** dipindahkan ke GitHub dengan thumbnail dan kredit judul/pembuat saat slideshow; ikon seluler lebih besar dengan label 2 baris dan logo baru; menu **Inputs** mengambang dengan ikon Android TV serta kategori Kristen 4K.
* **Perbaikan Live UI & respons remote instan (v6.11)**: Memperbaiki navigasi D-pad di Live UI Settings, menghapus loop aurora ganda, mencegah penutupan di Mode Anak, dan melepas fokus saat keluar.
* **Pemulihan fokus di seluruh aplikasi (v6.09 & v6.11)**: Saat keluar dari Pengaturan, Cuaca, Ekonomi, Olahraga, Berita, Notifikasi, Jaringan, IPTV, Pencarian, Profil, atau Live UI, fokus langsung kembali ke ikon asal; tooltip bawaan tanpa `PopupWindow` dan perbaikan urutan tombol di pemutar IPTV & alarm.
* **Label menu ringkas & font Cairo (v6.11)**: Nama menu atas lebih singkat dalam **33 bahasa** tepat di bawah ikon dengan font **Cairo** untuk bahasa Arab.
* **Wizard Pengaturan Awal (v6.08–v6.11)**: Latar dinamis utama diredupkan **50%** dengan blok transparan **80% terlihat** (`alpha = 0.80f`), pemilih bahasa ringkas, Launcher Manager di lanskap bila diperlukan, dan pemilih kanal favorit 2 kolom.
* **Slideshow 4K, RSS & sinkronisasi (v6.08–v6.10)**: Slideshow 4K tiap 15 menit dengan transisi halus, visibilitas latar **80%**, kartu hitam tanpa bingkai (`0dp`, `50%`), **Pengelola Sumber RSS/Atom**, grafik `12H`, sinkronisasi otomatis Google Calendar tiap 15 menit, suara pembuka offline, dan kompatibilitas Play Protect.

---

## Layar Beranda dan Kustomisasi

* **Layar Beranda Bersih**: Kisi bawah tidak memiliki tombol edit yang mengganggu. Susun ulang aplikasi dengan menekan lama OK di TV atau dengan menyeret di Mode Ponsel. Kursor TV terparkir rapi dan jam utama mengecil menjadi bilah atas ringkas saat digulir lebih dari 240dp.
* **Desain Visual Rata (Flat)**: Garis tepi rata dan sorotan fokus yang tajam di setiap layar, kartu, dialog, dan tombol, tanpa bayangan jatuh atau halo kabur.
* **Kontrol Tata Letak, Kaca, dan Warna**: Pilih ikon bilah atas (Pusat Kontrol, Pengaturan Langsung, atau Keduanya) dan tampilkan atau sembunyikan label menu atas (tersembunyi secara default). Atur posisi mulai aplikasi (6 tingkat, default 450), 3 hingga 7 ikon per baris, dan opasitas kaca dari 10% hingga 100%. Tersedia juga: warna dinamis Material You, 8 warna aksen per profil, dan HUD Pengaturan Langsung di Beranda.
* **Jam, Tanggal, dan Salam Multibahasa**: Antarmuka dan tipografi lengkap dalam 33 bahasa, termasuk Cairo untuk Arab dan Playpen Sans Arabic / Comic Relief untuk anak-anak. Pilihan jam 12j atau 24j dengan detik opsional dan 3 ukuran. Format tanggal internasional atau AS, serta salam puitis yang berganti setiap jam.
* **Mode Ponsel dan Dok Akses Cepat**: Dirancang untuk ponsel dan tablet Android selain TV. Geser dok akses cepat vertikal dalam orientasi lanskap atau gunakan dok bawah tetap dalam potret. Aplikasi tampil dengan ikon tanpa bingkai dan mendukung penyusunan ulang sentuh langsung.
* **Ticker Berita Langsung Bawah (Opsional)**: Dinonaktifkan secara default dan disembunyikan di Mode Anak. Aktifkan di Pengaturan Live UI untuk menampilkan bilah mengalir dari ujung ke ujung di Beranda. Menampilkan Berita Terkini dengan kode warna, Ekonomi (indeks saham, 4 valas dan 4 kripto/logam dengan panah tren hijau/merah, serta agenda kalender ekonomi berbendera negara), Olahraga (berita sepak bola dan 3 laga terakhir tiap liga berlogo klub), dan Cuaca (buletin dan perkiraan 5 hari berikon mini). Navigasi D-pad dan sentuh tetap lancar.

---

## Performa

* **Pramuat Paralel Cepat**: Paket aplikasi, ikon, dan banner didekodekan secara bersamaan di prosesor multi-core saat booting, menjaga peluncuran tetap responsif.
* **Transisi Mulus 60fps**: Transisi fokus perangkat keras graphicsLayer hanya membutuhkan 110 ms, dan gradien ambient ringan menjaga pengguliran tetap mulus bahkan di kotak TV murah.
* **Ukuran Ringkas (sekitar ~8.17 MB)**: Penyusutan kode R8, optimasi banner WebP, dan ketiadaan aset tak terpakai menjaga ukuran unduhan tetap kecil. Aplikasi tidak menjalankan layanan analitik atau pelacakan di latar belakang.

---

## Screensaver dan Mode Tidur Ambient

* **Penyerahan Eksternal (Dinonaktifkan)**: Melepaskan kunci FLAG_KEEP_SCREEN_ON agar screensaver bawaan Android TV atau aplikasi ambient eksternal dapat mengambil alih.
* **Tidur Ambient Bawaan (Diaktifkan)**: Batas waktu default adalah 10 menit, dengan opsi 2, 5, 10, 15, dan 30 menit serta Pratinjau Langsung instan. Tersedia lima mode:
  * **Mode Jam (8 tema)**: Minimalis Klasik, Refleksi Aurora Zamrud (jam dan cuaca cermin), Cincin Aktivitas Teknologi (telemetri RAM, penyimpanan, dan CPU), Kronograf Emas Kerajaan (jarum bergerak, sub-dial, dan watermark mahkota), serta 4 tema alarm kawaii yang selaras dengan Mode Anak.
  * **Wallpaper 4K dan Informasi**: Gradien sudut 45 derajat menampilkan pemandangan alam 4K atau aurora (9 palet) beserta jam, tanggal, dan salam.
  * **Video Sinematik dan Pemutaran USB Lokal (m.youtube.com dan Media3)**: 5 preset video ambient, URL atau ID YouTube khusus, judul resmi YouTube tersimpan dalam bahasa aplikasi, dan file video lokal atau USB melalui Storage Access Framework (SAF).
  * **Tayangan Slide Foto**: Memutar folder penyimpanan lokal atau USB, foto pilihan, atau paket 4K. Opsi gerakan: Ken Burns, zoom lembut, dan statis. 6 transisi, 7 lapisan partikel (salju, kunang-kunang, hujan, daun gugur, sakura, bintang, bokeh), musik latar atau MP3, dan peredupan malam.
  * **Dasbor Cerdas dan Teks Berjalan (12 tema)**: Beralih otomatis antara dasbor Cuaca, Berita, Ekonomi, dan Olahraga, atau menampilkan 12 latar belakang teks animasi dengan pembaca suara TTS dan alunan musik santai.

---

## Profil, Mode Anak, dan Kontrol Privasi

* **Profil Multi-Pengguna**: Setiap pengguna memiliki preferensi warna aksen, wallpaper, screensaver, bahasa, daftar putar dan favorit IPTV, kota cuaca, serta tim olahraga favorit secara terpisah. Setiap profil juga mengatur akses Terbuka, Terkunci PIN, atau Tersembunyi untuk aplikasi, game, web, IPTV, pengaturan, dan Live UI.
* **Mode Anak dengan PIN Wajib**: Tersedia empat tema: Unicorn Pelangi, Taman Ajaib, Penjelajah Luar Angkasa, dan Hutan Dinosaurus (tema 1920×1080 dari GitHub). Perlindungan ketuk dua kali (2×) mengamankan tombol terlarang, efek suara ceria, dan DNS AdGuard ramah keluarga terkunci otomatis.
* **PIN dan Pemulihan Admin**: Tidak ada PIN bawaan (kode lama 1234 telah dihapus). Pembuatan PIN memerlukan pengetikan ganda. Pengaturan opsional mencakup kunci masuk profil, pencadangan dan pemulihan terenkripsi JSON (dengan sandi atau tanpa PIN), dan Master PIN Admin untuk pemulihan.
* **Pengelola Penyimpanan Aplikasi dan 10 Pintasan Sistem**: Lihat aplikasi terurut berdasarkan ukuran APK (MB), hapus instalasi aplikasi tak terpakai, dan buka Wi-Fi, Ethernet, Tampilan, Suara, Tanggal dan Waktu, Opsi Pengembang, Pengaturan Sistem, Info Aplikasi, Pengelola Penyimpanan, dan Launcher Manager melalui ADB lokal.

> **Catatan Penting tentang Mode Anak dan Perlindungan Keluarga**: Keluar dari mode perlindungan keluarga di dalam peluncur memerlukan PIN 4 digit Anda. Namun, peluncur saja tidak dapat mencegah anak keluar melalui aplikasi lain atau tombol Beranda remote. Untuk mencegahnya, jadikan Salsa TV Launcher sebagai aplikasi Beranda default perangkat dan kunci Pengaturan Sistem dengan PIN kunci aplikasi.

---

## Dasbor Langsung Terintegrasi

Buka dasbor ini dari Bilah Atas atau dari screensaver dasbor:

* **Cuaca Langsung**: Tampilan 4 tahap lanskap yang diawali langit beranimasi; geser ke atas untuk kartu perkiraan. Dilengkapi mode potret, perkiraan 7 hari, data per jam, pencarian kota langsung, dan deteksi GPS, dalam °C atau °F.
* **Pusat Berita Langsung**: Tata letak kartu editorial lengkap dalam 5 kategori tanpa duplikat dalam 33 bahasa, dilengkapi pembaca suara berita opsional (TTS).
* **Dasbor Ekonomi**: Indikator pasar waktu nyata, nilai tukar mata uang, dan indeks keuangan dalam tata letak TV yang bersih.
* **Pusat Olahraga Langsung 9 Cabang (365Scores)**: Skor langsung, peluang menang, klasemen liga, pencetak gol terbanyak, berita utama, dan latar belakang arena dinamis untuk sepak bola, bola basket, tenis, bola tangan, bola voli, sepak bola Amerika, hoki es, bisbol, dan rugbi.
* **Notifikasi & Google Kalender**: Perencana bulanan, harian 24 jam, dan pengingat dari bilah atas dengan alarm terkait, sinkronisasi per profil, hari libur Google, dan sembunyikan tanpa hapus.

---

## Keamanan dan Izin

Salsa TV Launcher tidak mengandung SDK pelacakan atau analitik apa pun dan menerapkan praktik privasi ketat di perangkat:

* **HTTPS Secara Default** (`network_security_config.xml`): Lalu lintas HTTP teks biasa dinonaktifkan secara global (cleartextTrafficPermitted="false"), dengan pengecualian terbatas hanya jika benar-benar diperlukan untuk siaran lama.
* **Penjelajahan Aman WebView**: Google Safe Browsing aktif di WebView bawaan (EnableSafeBrowsing=true) dengan penolakan pengumpulan metrik (MetricsOptOut=true).
* **Pembaruan OTA Terverifikasi**: AppUpdateManager memeriksa version.json dan rilis GitHub. Sebelum memasang pembaruan, aplikasi memverifikasi checksum SHA-256, nama paket, dan sertifikat penandatanganan APK yang cocok.
* **Tanpa Izin Penyimpanan Luas**: Tidak meminta MANAGE_EXTERNAL_STORAGE atau READ_MEDIA_*. Wallpaper, tayangan slide, video, dan audio menggunakan Pemilih Foto bawaan Android tanpa izin dan Storage Access Framework (SAF). Unduhan disimpan ke Unduhan melalui MediaStore di Android 10+.

| Izin | Mengapa Dibutuhkan |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Streaming saluran IPTV, memuat dasbor Cuaca, Berita, Ekonomi, dan Olahraga, katalog Toko, dan pembaruan OTA GitHub. |
| `ACCESS_COARSE_LOCATION` | Lokasi perkiraan tingkat kota untuk widget dan dasbor cuaca lokal (opsional). Tanpa pelacakan GPS persis. |
| `RECORD_AUDIO` | Opsional. Hanya digunakan saat memulai Pencarian Suara untuk mencari aplikasi, saluran IPTV, atau web dengan suara. |
| `REQUEST_INSTALL_PACKAGES` | Hanya digunakan saat Anda secara eksplisit memasang APK melalui Pengunduh, Toko, atau pembaruan GitHub. |
| `REQUEST_DELETE_PACKAGES` | Hanya digunakan saat Anda secara eksplisit mengetuk Hapus Instalasi di Pengelola Penyimpanan Aplikasi. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Hanya digunakan saat mengaktifkan perisai lokal AdGuard DNS / Perlindungan Keluarga, yang merutekan kueri DNS ke AdGuard DNS tanpa server luar. |
| `RECEIVE_BOOT_COMPLETED` | Menjalankan peluncur dan memulihkan perisai DNS opsional setelah perangkat dimulai ulang. |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `VIBRATE` | Opsional. Hanya digunakan saat Anda menautkan alarm pengingat ke acara kalender. |
| `READ_CALENDAR` & `WRITE_CALENDAR` | Opsional. Hanya digunakan saat profil menautkan akun Google Kalender Android miliknya sendiri. |

---

## Tangkapan Layar

<div align="center">

| Layar Beranda dan Cahaya Ambient | Wallpaper 4K dan Foto Khusus |
| :---: | :---: |
| ![Layar beranda Salsa TV Launcher dengan cahaya ambient](docs/screenshots/home_screen.png) | ![Kisi wallpaper 4K di Salsa TV Launcher](docs/screenshots/wallpaper_grid.png) |

| Pemutar IPTV Terintegrasi | Toko Aplikasi |
| :---: | :---: |
| ![Pemutar IPTV di dalam Salsa TV Launcher](docs/screenshots/iptv_player.png) | ![Layar Toko Aplikasi di Salsa TV Launcher](docs/screenshots/store_screen.png) |

| Portal Game | Pengunduh (Downloader) |
| :---: | :---: |
| ![Portal game web di Salsa TV Launcher](docs/screenshots/gaming_portals.png) | ![Layar Pengunduh di Salsa TV Launcher](docs/screenshots/mini_downloader.png) |

| Pengaturan dan Pintasan TV | Screensaver Ambient |
| :---: | :---: |
| ![Layar pengaturan dan pintasan TV](docs/screenshots/settings_screen.png) | ![Mode screensaver ambient](docs/screenshots/screensaver_modes.jpg) |

| Pusat Berita | Pusat Olahraga Langsung |
| :---: | :---: |
| ![Pusat berita langsung di Salsa TV Launcher](docs/screenshots/news_center.png) | ![Pusat olahraga langsung di Android TV](docs/screenshots/sports_hub.png) |

| Dasbor Ekonomi | Cuaca Langsung |
| :---: | :---: |
| ![Dasbor ekonomi di Android TV](docs/screenshots/economic_dashboard.png) | ![Layar cuaca langsung di Android TV](docs/screenshots/weather_screen.png) |

| Pencarian Suara dan Universal |
| :---: |
| ![Pencarian universal dan suara di Salsa TV Launcher](docs/screenshots/voice_search.png) |

| Ticker Berita Langsung Bawah |
| :---: |
| ![Ticker berita langsung di bagian bawah layar beranda](docs/screenshots/home_news_ticker.png) |

| Pengaturan Mode Ponsel | Peluncur di Mode Ponsel |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Pengaturan Mode Ponsel di Salsa TV Launcher" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Salsa TV Launcher berjalan dalam Mode Ponsel di smartphone" /> |

</div>

---

## Pemasangan

> **Catatan Platform**: Salsa TV Launcher berjalan secara native di Android TV, Google TV, dan kotak TV dengan navigasi remote D-pad. Juga mendukung ponsel dan tablet Android melalui Mode Ponsel, yang menawarkan penyusunan ulang sentuh seret, orientasi potret, lanskap, dan otomatis, ikon aplikasi tanpa bingkai, dan dok bawah (potret) atau dok akses cepat geser (lanskap). Fitur eksklusif TV, seperti Launcher Manager via ADB lokal dan pintasan remote, ditujukan untuk televisi. Pada ponsel dan tablet, atur peluncur default di pengaturan Beranda Android.

### Opsi 1: Unduhan APK Langsung

Unduh APK terbaru ke Android TV atau perangkat seluler Anda:

👉 **[Unduh APK Salsa TV Launcher terbaru](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Tautan pendek Downloader (kode AFTVnews 8829018)**: [https://aftv.news/8829018](https://aftv.news/8829018) *(pemendek URL pihak ketiga Downloader)*

**Checksum SHA-256 (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### Opsi 2: Pasang melalui ADB

```bash
# Hubungkan ke alamat IP Android TV Anda
adb connect <YOUR_TV_IP_ADDRESS>:5555

# Pasang file APK
adb install -r salsa-tv-launcher.apk
```

### Opsi 3: Jadikan Sebagai Peluncur Beranda Default

Gunakan alat bawaan Launcher Manager via ADB lokal, tanpa membutuhkan komputer:

1. Buka Pengaturan > Pintasan Sistem & TV di Salsa TV Launcher dan pilih Launcher Manager. Di ponsel, gunakan Atur/Ubah Peluncur Default di pengaturan Android.
2. Ikuti panduan 3 langkah di TV: aktifkan Opsi Pengembang dan Debugging USB/Jaringan, ketuk Hubungkan (setujui «Selalu izinkan» di TV), lalu ketuk «Set as HOME».

Aplikasi menampilkan peringatan keamanan sebelum menonaktifkan peluncur bawaan pabrik. Anda dapat memulihkan peluncur bawaan kapan saja hanya dengan satu ketukan.

---

## Pintasan Remote Control

| Tombol Remote | Tindakan |
| :--- | :--- |
| **Panah D-pad** | Navigasi cepat dan responsif antar aplikasi, saluran, dan pengaturan. |
| **OK / Tengah D-pad** | Membuka aplikasi yang dipilih atau memutar saluran IPTV. |
| **Tekan lama OK** | Membuka menu manajemen aplikasi dan saluran: susun ulang, kunci PIN, sembunyikan, pindahkan ke Game, info aplikasi, dan hapus instalasi. |
| **Tombol angka (0–9)** | Zapping saluran cepat: langsung lompat ke nomor saluran IPTV dari Beranda, daftar saluran, atau pemutar. Tekan OK untuk konfirmasi atau Kembali untuk mengoreksi. |
| **Tombol Menu (☰)** | Kontekstual: membuka Pengaturan di Beranda, Pengaturan IPTV di pemutar (di mana INFO atau GUIDE membuka overlay) dan Mode Mouse Virtual di portal web dan game. |
| **Tombol Pengaturan (KEYCODE_SETTINGS)** | Membuka Pusat Kontrol Cepat atau langsung ke Pengaturan, sesuai preferensi bilah atas Anda. |
| **Kembali (Back)** | Kembali ke layar sebelumnya, atau tetap di Beranda tanpa keluar ke sistem operasi. |
| **Ketuk dua kali (2×)** | Perlindungan Mode Anak: ketukan pertama pada Pengaturan, Menu, Profil, IPTV, atau tekan lama OK menampilkan petunjuk 2 detik. Ketukan kedua dalam 2 detik membuka dialog PIN. |

---

## Tumpukan Teknologi

* **Bahasa Pemrograman**: [Kotlin](https://kotlinlang.org/)
* **Framework UI**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Arsitektur**: MVVM dengan Coroutines dan StateFlow
* **Pemuatan Gambar**: [Coil](https://coil-kt.github.io/coil/)
* **Pemutaran Media**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## Dukungan dan Kontak

Salsa TV Launcher sepenuhnya gratis. Untuk bantuan, pertanyaan, atau saran, kirimkan email ke: [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## Lisensi dan Hak Cipta

Dirancang dan dikembangkan oleh © Osama Salsa. Repositori ini menampung APK rilis resmi, dokumentasi multibahasa, log perubahan, tangkapan layar, dan manifes pembaruan OTA terverifikasi (version.json).

## Pertanyaan Umum

### Apa versi terbaru Salsa TV Launcher?
Versi terbaru adalah **v6.15** (Build 90, `8,17 MB`).

### Bagaimana cara pasang lewat Downloader?
Masukkan kode **`8829018`** (atau `https://aftv.news/8829018`) di aplikasi Downloader untuk memasang **v6.15**.

### Apakah gratis, bebas iklan, dan mendukung IPTV?
Ya, gratis, tanpa iklan sendiri atau pelacak, mendukung M3U/XMLTV EPG dan **33 bahasa**.

**Kata kunci**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `downloader-8829018`, `4k-slideshow-wallpaper`, `salsa-tv-launcher`

*Launcher Android TV, Google TV & IPTV bebas iklan — Versi terbaru: v6.15 (8,17 MB).*

---
<div align="center">
  <sub>Dibuat untuk menghadirkan pengalaman peluncur TV yang bersih, cepat, dan bebas iklan di seluruh dunia.</sub>
</div>
