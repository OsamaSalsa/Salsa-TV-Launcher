[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | [Türkçe](README_tr.md) | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | **Bahasa Indonesia** | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher v5.18

**Rasakan masa depan hiburan rumah dengan antarmuka TV yang modern, super cepat, dan sinematik.**

[![Android](https://img.shields.io/badge/Platform-Android%20TV-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-5.18-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Kotlin-100%25-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Ad-Free](https://img.shields.io/badge/Experience-100%25%20Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Download APK](https://img.shields.io/badge/Download-APK%20Release-FF0055?style=for-the-badge&logo=github)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)

<br>

### 📥 [Klik di Sini untuk Mengunduh Rilis APK Terbaru (Siap Dipasang)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)

<br>

<img src="docs/screenshots/home.png" alt="Salsa TV Launcher Main Preview" width="800"/>

</div>

---

## ✨ Ringkasan

**Salsa TV Launcher** bukan sekadar layar beranda biasa; ini adalah ekosistem hiburan lengkap yang dirancang dari awal untuk **Android TV dan Smart TV Box**. Dibangun 100% dengan **Kotlin** dan **Jetpack Compose**, Salsa memadukan estetika "Glassmorphism" sinematik yang halus dengan berbagai fitur bawaan canggih seperti pemutar **IPTV / TV Langsung** bawaan, **Hub Cloud Gaming**, **Toko Aplikasi Salsa Store**, serta **Pengunduh (Downloader)** untuk memasang paket APK secara langsung.

Dirancang khusus untuk remote TV (navigasi D-Pad), setiap animasi, efek fokus, dan transisi disempurnakan untuk menghadirkan pengalaman 60 FPS yang mulus tanpa lag.

---

## 🚀 Fitur Utama

### 🆕 Yang Baru di Versi 5.18
* **📺 Parsing IPTV M3U Lebih Andal & Pesan Error Terlokalisasi**: Mengikuti hingga 5 pengalihan HTTP/HTTPS dan relatif secara manual, menghapus UTF-8 BOM, mempertahankan koma pada nama saluran, mendukung `#EXTGRP:` dan `#EXTVLCOPT`, serta menampilkan pesan error yang jelas dalam 21 bahasa.
* **🧭 Stabilitas Siklus Hidup & Ganti Bahasa Tanpa Reset**: ViewModel terikat pada Activity dengan pembersihan yang tepat, mempertahankan layar aktif dan bagian Pengaturan saat mengganti bahasa, pemeriksaan pembaruan sekali per proses, dan pengurutan ulang D-Pad yang terverifikasi.
* **📦 Rilis v5.18 Dapat Diperbarui via GitHub Releases**: Distribusi OTA bersih melalui **GitHub Releases (`releases/latest/download/salsa-tv-launcher.apk`)** tanpa menyimpan APK di direktori utama.

### 🆕 Yang Baru di Versi 5.13
* **🌍 Nama & Ubin Dinamis di 21 Bahasa (YouTube, Pengunduh, TechnoBaldy)**: `Pengunduh (Downloader)` resmi berganti nama menjadi **Pengunduh (Downloader)** dan bersama **YouTube**, **TechnoBaldy**, serta portal bawaan lainnya menyesuaikan secara dinamis di semua 21 bahasa.
* **🧠 Pencarian Cerdas Multibahasa, Toleran Typo & Kata Mirip**: Mencari lintas 21 bahasa sekaligus, memahami salah ketik (`yutube`, `downloder`), dan menemukan kata serupa di Aplikasi, Suara, Salsa Store, dan IPTV.
* **📦 Distribusi Bersih melalui GitHub Releases**: Unduhan APK dan pembaruan otomatis OTA langsung dari **GitHub Releases (`releases/latest/download/salsa-tv-launcher.apk`)**.

### 🆕 Yang Baru di Versi 5.10
* **🏠 Permintaan Peluncur Default yang Bersih saat Mulai (ADB Hanya di Pengaturan)**: Saat pertama dijalankan, aplikasi hanya meminta pengaturan **Peluncur Default** melalui dialog sistem standar tanpa dialog ADB di awal; **Pengelola Peluncur (ADB Lokal)** tersedia khusus di dalam **Pengaturan > Sistem & Pintasan TV**.
* **🧸 Perlindungan Ketuk Ganda (`Double-tap`) Mode Anak & Panduan Remote**: Di Mode Anak, menekan sekali Pengaturan, Menu (`☰`), Ganti Akun, IPTV, atau menahan `OK` menampilkan pesan tenang **2 detik**; menekan dua kali (`Double-tap`) dalam 2 detik membuka dialog PIN — kini didokumentasikan dalam **Panduan Remote TV** di semua 21 bahasa.
* **📁 Izin File & Penyimpanan, Wallpaper Kustom & Unduhan Umum**: Kelola **Izin File & Penyimpanan** dan pilih **Wallpaper Kustom** langsung dari file perangkat di **Pengaturan** maupun **Pusat Kontrol Cepat**, ditambah penyimpanan file umum ke folder `Downloads` melalui **Pengunduh (Downloader)**.

### 🆕 Yang Baru di Versi 3.4
* **🎨 Ikon Seluler SalsaTV Bercahaya Baru & Banner TV HD / Splash**: Tampilan baru dengan ikon adaptif SalsaTV bercahaya untuk ponsel dan banner HD 16:9 tajam untuk Android TV serta layar splash pembuka.
* **🧸 Font Arab Kids Mode Lengkap (`Playpen Sans Arabic`) & Posisi Awal Aplikasi yang Dapat Diatur**: Pembaruan font Arab Kids Mode ke **Playpen Sans Arabic** penuh, menyamakan jarak awal aplikasi default dengan Mode Standar (`450dp`) dengan pengecilan bilah atas yang mulus saat digulir, serta kontrol langsung **Posisi Awal Aplikasi** di Kids Live UI.
* **🎛️ Pusat Kontrol Cepat Lebih Ringkas**: Menghapus sub-panel warna/tema panjang di dalam halaman Pusat Kontrol agar tetap ringkas, rapi, dan cepat dibuka, dengan tetap mempertahankan penggantian gaya wallpaper & screensaver sekali klik.
* **🏆 Hub Olahraga Langsung 9 Cabang Utama**: Memfokuskan Hub Olahraga pada **9 olahraga utama** (Sepak Bola, Bola Basket, Tenis, Bola Tangan, Bola Voli, Sepak Bola Amerika, Hoki Es, Bisbol, dan Rugbi).
* **⚡ APK Lebih Ringan ~5,4 MB, Performa 60fps Lebih Mulus & Penguatan Keamanan**: Ukuran APK menyusut menjadi **~5,4 MB** berkat kompresi WebP berkualitas tinggi serta penghapusan 2.100+ string dan kode tak terpakai; animasi pencarian suara lebih ringan, WebView diperkuat, validasi cadangan lebih aman (tanpa PIN, batas 5 MB), serta kompatibilitas penuh TV & ponsel.

### 📦 Sorotan dari Versi 3.2
* **🕒 Screensaver Jam Terpadu dengan 8 Tema (Termasuk 4 Tema Alarm Kawaii Anak)**: Semua jam disatukan dalam mode **Jam**: **Klasik Minimalis**, **Refleksi Aurora Zamrud** (dilengkapi **refleksi cermin vertikal nyata dari angka jam dan detik langsung** yang sejajar di bawah dasar angka, berubah secara real-time, dan memudar lembut ke bawah), **Cincin Aktivitas Tech** (indikator RAM/Penyimpanan/CPU langsung), **Kronograf Emas Kerajaan** (jarum analog halus, sub-dial TEMP/RAM/DISK langsung, serta **emblem mahkota emas Salsa TV** di belakang jarum jam dan sebagai watermark latar layar penuh transparan 15%), serta **4 Tema Jam Alarm Kawaii Anak** yang cocok otomatis dengan latar Mode Anak.
* **🔐 Izin Profil Terperinci untuk Pengaturan & Tampilan Langsung (`Live UI`)**: Atur akses **Pengaturan & Pusat Kontrol** (termasuk Menu, bilah atas, dan Pusat Kontrol) serta **Pengaturan Tampilan Langsung** secara terpisah per profil sebagai **Terbuka**, **Terkunci PIN**, atau **Tersembunyi** di seluruh aplikasi.
* **🎛️ Pusat Kontrol Layar Penuh & Aurora Dinamis Default**: **Aurora Dinamis Beranimasi** serta ikon **Pengaturan + Pusat Kontrol** aktif secara default; dilengkapi **Pengalih Input TV (HDMI / Tuner / AV)**, **Bluetooth & perangkat dipasangkan**, dan **Pengaturan Utama** yang diterjemahkan 100% dalam 21 bahasa.
* **👤 Isolasi Profil Penuh**: Setiap profil menyimpan **Screensaver**, **kota cuaca manual & satuan °C/°F**, serta **liga & klub olahraga favorit** secara mandiri.
* **⚡ Mesin 60fps Tanpa Macet, WebView Lebih Aman & Pemutaran `m.youtube.com` Lancar**: Mempertahankan kualitas penuh wallpaper dinamis sambil menghilangkan lag, memutar video `m.youtube.com` dengan lancar, mencegah loop muat ulang offline, memperketat validasi host YouTube, melengkapi 100% teks 21 bahasa, dan merampingkan APK (~5,6 MB).

### 📦 Sorotan dari Versi 3.15
* **🏆 Pusat Olahraga Multi-Cabang Langsung (10 Olahraga — Didukung 365Scores)**: Mengubah tampilan Sepak Bola menjadi **Hub 10 Cabang Olahraga Lengkap**: **Sepak Bola** (halaman utama default), **Bola Basket** (NBA, EuroLeague), **Tenis** (ATP/WTA), **Bola Tangan**, **Bola Voli**, **American Football** (NFL), **Hoki Es** (NHL), **Bisbol** (MLB), **Rugbi**, dan **Kriket** — lengkap dengan skor & peluang langsung, filter kompetisi, klasemen, pemimpin statistik, berita, **latar belakang animasi dinamis per cabang**, dan dukungan **Screensaver Olahraga**.
* **🌌 Latar Belakang Dinamis Animasi & 9 Palet Aurora**: Peningkatan **Dynamic Aurora Live** berbasis GPU dengan **9 palet warna pilihan** serta latar animasi khusus di **Beranda**, **Mode Anak**, **Berita**, **Pusat Olahraga**, **Ekonomi**, dan **Teks Siaran**.
* **🧸 Penyempurnaan Mode Anak (`Kids Mode`), Kartu Pastel & Kontrol IPTV Ringkas**: Menjaga **ikon Profil melingkar** tetap tampil saat digulir, memberi kartu saluran favorit **warna pastel cerah yang jelas** serasi dengan bingkainya, menyederhanakan **Pengaturan Live UI Anak**, dan memakai **panah saluran berikutnya/sebelumnya yang ringkas** di pemutar IPTV anak.
* **📊 Bilah Info Teknis Sistem Langsung & Ringkasan Atas Saat Gulir**: Bilah kaca waktu nyata (**Perangkat, Jaringan, RAM, Penyimpanan, CPU, Suhu, Uptime, Bluetooth, Daya**) ditambah **ringkasan 3–4 metrik dinamis utama** di bilah atas saat digulir.
* **🌤️ Layar Cuaca 3-Tahap Progresif & Pencarian Kota Bersih**: Tata letak cuaca 3 tahap yang mulus (kondisi saat ini, prakiraan 7 hari, detail per jam) dengan pencarian kota langsung & GPS tanpa daftar kota saran.
* **📰 Kartu Berita Lebih Luas & Pembaca Suara Screensaver**: Menghapus kotak tumpang-tindih "Berita Berikutnya" dan baris pembaruan bawah agar gambar dan judul tampil penuh; pembaca suara berita (TTS) tetap tersedia di Berita & Screensaver.
* **🎬 Judul Resmi YouTube Terlokalisasi & 5 Video Preset**: Memperluas preset video `m.youtube.com` menjadi **5 stream** (plus video USB/perangkat lokal) dengan pengambilan otomatis **judul asli** dan **terjemahan resmi kreator YouTube** sesuai bahasa aplikasi — tanpa terjemahan AI dan tanpa API key di APK.
* **🌐 Preset Web Baru (`TechnoBaldy`, `YouTube Kids TV`) & Keamanan Tanpa API Key**: Menambahkan **TechnoBaldy** dan **YouTube Kids TV** serta menghapus seluruh `API_KEY` / `GEMINI_API_KEY` dari `BuildConfig`.

### 📦 Sorotan dari Versi 3.1
* **🧸 Mode Anak (`Kids Mode`) & 4 Tema Anak di GitHub (`Unicorn Pelangi`, `Taman Ajaib`, `Penjelajah Luar Angkasa`, `Hutan Dinosaurus`)**: Buat profil khusus anak yang dilindungi **PIN 4 digit wajib** saat pembuatan untuk membuka Pengaturan atau menu edit. Menghadirkan tata letak ceria dengan bilah atas **khusus Pengaturan** (Jam, Cuaca, Tanggal, dan tombol Pengaturan saja), font **Playpen Sans Arabic** / **Comic Relief**, ikon aplikasi & banner TV asli tetap utuh, **Perlindungan DNS Keluarga** aktif otomatis, serta **4 tema anak** dengan wallpaper `1920×1080` yang diunduh langsung dari GitHub (`/kids_themes/`).
* **🛒 Katalog `Salsa Store` 100% Live & Kategori TV Native**: Tidak ada nama aplikasi yang disimpan di dalam aplikasi — setiap kali membuka **Salsa Store**, daftar nama, ikon, deskripsi, dan tautan unduhan dimuat secara langsung dalam tampilan kategori TV native, dimulai dengan **Peramban Web (`Web Browsers`)** di urutan pertama, diikuti **Media Sosial (`Social Media`)**, lalu kategori lainnya.
* **⌨️ Keyboard Otomatis Saat Mengklik Kolom Teks & Pencarian di Web (Kecuali YouTube)**: Mengklik kolom pencarian atau input teks di dalam situs web langsung memunculkan keyboard default sistem untuk mengetik (kecuali halaman **YouTube** yang memiliki keyboard bawaannya sendiri).
* **🔐 Sistem PIN Per Profil, Konfirmasi Dua Kali Tersembunyi, Kunci Masuk Profil & `Master PIN` Admin**: Tanpa PIN bawaan (`1234` dihapus). Sebelum mengunci aplikasi, bagian, atau kategori IPTV, pengguna harus membuat PIN 4 digit dengan **memasukkannya dua kali untuk konfirmasi**. PIN selalu disembunyikan (`••••`), mengubah atau menghapus PIN memerlukan PIN lama, setiap profil memiliki opsi **Kunci Masuk Profil dengan PIN**, dan profil **`Main` adalah Admin** (tidak dapat dihapus) yang PIN-nya berfungsi sebagai **`Master PIN Code`** untuk membuka atau mengedit profil mana pun jika lupa PIN.
* **🎙️ Peningkatan Keandalan Pencarian Suara Android TV**: Terhubung langsung ke layanan suara Android TV (`katniss`) dengan batas waktu mikrofon remote Bluetooth lebih panjang dan coba ulang otomatis.
* **🛠️ Launcher Manager (`Pengaturan > Pintasan Sistem > Launcher Manager` — Atur sebagai Beranda Default via ADB Lokal)**: Panduan interaktif 3 langkah langsung di dalam aplikasi untuk menjadikan **Salsa TV Launcher** sebagai peluncur `HOME` permanen yang bertahan setelah mulai ulang melalui koneksi ADB lokal perangkat sendiri (`127.0.0.1:5555`) tanpa memerlukan PC atau ponsel eksternal (`cmd package set-home-activity --user 0`), lengkap dengan opsi nonaktifkan peluncur bawaan dan pemulihan satu klik.
* **🎨 Warna Aksen Tema Dinamis Per Pengguna**: Warna aksen profil pilihan setiap pengguna secara dinamis menggantikan warna kuning/emas default di seluruh aplikasi — termasuk sapaan sambutan, sorotan teks, header bagian Aplikasi/Game/Web, Pengaturan, IPTV, Salsa Store, dan batas fokus.
* **👤 Profil Multi-Pengguna & Isolasi Per Pengguna (`Profiles / Users`)**: Buat beberapa profil keluarga independen — masing-masing dengan **Tampilan, Warna Aksen & Wallpaper**, **Screensaver**, **Bahasa**, **Favorit & Urutan IPTV**, **Urutan Aplikasi/Web/Game**, **PIN Profil 4 digit opsional**, serta **kontrol per bagian** (Tampilkan, Kunci PIN, atau Sembunyikan **IPTV**, **Aplikasi**, **Web**, atau **Game**). Dapat diakses lewat ikon avatar lingkaran datar tanpa bingkai di ujung paling luar bilah atas (**paling kanan di LTR, paling kiri di RTL**).
* **🔢 Pindah Saluran Cepat dengan Angka (`0–9`) & Lencana Nomor Kontras Tinggi**: Tekan tombol angka (`0–9`) pada remote dari Layar Beranda, Daftar IPTV, atau Pemutar Langsung untuk langsung melompat ke nomor saluran — dilengkapi lencana nomor saluran kontras tinggi (angka hitam di atas latar putih transparan).
* **🎞️ Screensaver Video Lokal dari Perangkat / USB (`Media3 / ExoPlayer`)**: Selain aliran layar penuh bersih via `m.youtube.com` tanpa overlay teks, pilih file video lokal dari penyimpanan TV atau USB lewat pemilih sistem tanpa izin (`SAF`) untuk pemutaran berulang layar penuh yang mulus.
* **📡 Screensaver Teks Siaran (12 Tema Animasi, Latar Gelap Dinamis & Pembaca Suara)**: 12 tema studio unik — 6 klasik plus 6 tema animasi kreatif baru (**Aurora Silk**, **Synthwave 80s**, **Cosmic Orbit**, **Royal Arabesque**, **Audio Studio Equalizer**, **Crystal Prism Hologram**) — dengan gerakan, tata letak, dan **latar belakang gelap dinamis khusus untuk setiap tema** beserta bayangan warna kontras + pratinjau langsung di Pengaturan, baris teks dapat diedit (`3–15d`), **Pembaca Suara (TTS)** yang menunggu narasi selesai sebelum berpindah, serta musik latar lembut atau MP3 lokal opsional.
* **📺 Pemulihan Error IPTV Cerdas (`Saluran Berikutnya` + 15d) & Hadiah Rahasia 3× OK**: Saat saluran IPTV gagal dimuat, menampilkan layar bersih dengan satu tombol fokus (**Saluran Berikutnya**) dan **hitung mundur 15 detik** yang otomatis mencoba ulang saluran yang sama. Selain itu, menekan `OK` 3 kali pada kartu IPTV kosong membuka daftar putar bawaan dengan animasi kotak hadiah.
* **🛒 Kategori Teratas Salsa Store & Video Screensaver Bersih `m.youtube.com`**: **Salsa Store** memprioritaskan **Browser Web** dan **Media Sosial** di urutan teratas katalog 9 kategori utilitas & pemutar Android TV resmi (dengan cadangan offline); screensaver video selalu memutar layar penuh melalui `m.youtube.com` tanpa teks atau overlay apa pun di layar.
* **🎨 Pengaturan UI Langsung (`Live UI Settings`) — Format Jam Langsung**: Panel melayang di beranda kini memiliki pengalih langsung **Format Jam** (**`24j • 22:00`** / **`12j • AM/PM`**) di samping ukuran jam dan format tanggal, plus pratinjau real-time untuk wallpaper 4K, kecerahan, posisi aplikasi, kisi, transparansi, sapaan, cuaca, filter malam, Material You, dan mode ringan.
* **🖥️ Screensaver Dasbor, Pembaca Suara Berita & Musik Jernih Terpadu**: Tampilkan **Cuaca**, **Berita**, **Ekonomi**, **Olahraga**, atau **Putar Semua**; mode Berita mendukung **Pembaca Suara (TTS)** hingga 6 berita selesai dibacakan sebelum berganti, dan semua dasbor memakai trek musik latar jernih yang sama (**Bossa Nova**, **Smooth Jazz**, **Calm Ocean Waves**, **Classic Chillout**, ambien & MP3) dengan peredupan otomatis saat TTS berbicara.
* **🌙 Waktu Tunggu Default Screensaver 10 Menit**: Batas waktu tidak aktif default diperbarui ke **10 menit** (dapat diatur: 2, 5, 10, 15, 30 menit, atau Nonaktif).
* **🖱️ Mouse Virtual Tepi-ke-Tepi, Tombol Menu Kontekstual (`☰`) & Versi Layar Awal**: Kursor virtual di portal web dan game HTML5 menjangkau penuh tepi atas dan bawah; tombol **Menu (`☰` Tiga Garis)** membuka **Pengaturan** di Beranda, **Pengaturan IPTV** di IPTV, dan mengganti **Mouse Virtual** di portal web/game; tekan lama `OK` yang andal; ikon ringkas **Salsa Store**; indikator `v3.0` serta **pembaruan otomatis GitHub OTA**.
* **🌐 Pusat 4 Dasbor Langsung, Portal Web & Mesin v3.0 dalam 21 Bahasa**: **Cuaca**, **Berita** (21 bahasa, 5 kategori), **Ekonomi & Pasar**, **Pusat 10 Olahraga (365Scores)**, portal bawaan (**TechnoBaldy**, **YouTube TV**, **YouTube Kids TV**, **Google**, **CrazyGames**, **Poki**, **Playhop**, **EasyGames**), bilah atas responsif, dan mesin v3.0 60 FPS.

### 🖥️ 1. Layar Beranda Sinematik & Dinamis
* **Fokus Cerdas dengan Efek Zoom:** Kartu aplikasi tampak hidup saat dipilih dengan tepi bercahaya, bayangan lembut, dan skala dinamis.
* **Header Kontekstual & Cuaca Langsung:** Menampilkan sapaan puitis sesuai waktu hari, jam real-time (12j/24j), status jaringan (Wi-Fi / Ethernet), dan kondisi cuaca lokal secara langsung.
* **Favorit & Penyematan Cepat:** Sematkan aplikasi favorit Anda ke baris akses cepat atau atur ulang urutannya secara instan.
* **Dukungan 21 Bahasa (LTR & RTL):** Dilokalkan sepenuhnya ke dalam **21 bahasa**, termasuk Bahasa Indonesia, Inggris, Arab, Jerman, Prancis, Italia, Rusia, Spanyol, Portugis, Turki, Polandia, Belanda, Yunani, Vietnam, Thailand, Mandarin, Jepang, Korea, Hindi, Urdu, dan Persia.

<div align="center">
  <img src="docs/screenshots/home_screen.png" alt="Home Screen" width="48%"/>
  <img src="docs/screenshots/wallpaper_grid.png" alt="Wallpaper and Grid" width="48%"/>
</div>

---

### 📺 2. Pemutar IPTV & TV Langsung Bawaan
* **Dukungan Daftar Putar M3U / M3U8:** Tambahkan daftar putar IPTV Anda sendiri atau jelajahi saluran global yang sudah tersedia.
* **Mesin ExoPlayer (Media3) Native:** Perpindahan saluran super cepat dengan dukungan streaming HLS dan DASH.
* **Filter Kategori & Pencarian:** Saring saluran berdasarkan Olahraga, Berita, Film, Anak-anak, atau cari secara instan.
* **Saluran Favorit:** Simpan saluran yang paling sering Anda tonton untuk akses satu klik dari layar beranda.

<div align="center">
  <img src="docs/screenshots/iptv_player.png" alt="IPTV Player" width="750"/>
</div>

---

### 🛍️ 3. Salsa Store (Toko Aplikasi TV)
* **Katalog Pilihan untuk Android TV:** Unduh dan pasang aplikasi streaming terbaik, pemutar media, browser, dan utilitas yang dioptimalkan untuk TV tanpa memerlukan akun Google.
* **Unduh & Pasang Langsung:** Bilah progres waktu nyata dengan pemicu pemasang paket otomatis.

<div align="center">
  <img src="docs/screenshots/aura_store.png" alt="Salsa Store" width="750"/>
</div>

---

### 🎮 4. Portal Cloud Gaming & Aplikasi Web
* **Bermain Game Tanpa Konsol:** Akses satu klik langsung ke **Xbox Cloud Gaming**, **NVIDIA GeForce NOW**, **Amazon Luna**, dan portal game retro/web.
* **Dioptimalkan untuk Gamepad:** Hubungkan stik Bluetooth Anda dan ubah TV Anda menjadi pusat bermain game yang lengkap.

<div align="center">
  <img src="docs/screenshots/gaming_portals.png" alt="Gaming Portals" width="750"/>
</div>

---

### 📥 5. Pengunduh (Downloader) & Sideloader APK via URL/Kode
* **Unduh lewat URL atau Kode Pendek:** Masukkan tautan `.apk` langsung atau kode angka pendek menggunakan keyboard layar yang ramah remote TV.
* **Riwayat Unduhan:** Kelola, pasang ulang, atau hapus file APK yang telah diunduh sebelumnya dengan mudah.

<div align="center">
  <img src="docs/screenshots/mini_downloader.png" alt="Pengunduh (Downloader)" width="750"/>
</div>

---

### 🎨 6. Kustomisasi Mendalam & Kontrol Orang Tua
* **Wallpaper 4K & Tema:** Pilih dari puluhan wallpaper definisi tinggi (Alam, Luar Angkasa, Abstrak, Cyberpunk, Minimalis) atau atur gambar kustom dari penyimpanan internal/USB.
* **Mode Ikon Bilah Atas:** Pilih untuk menampilkan ikon **Pusat Kontrol Cepat**, melewati Pusat Kontrol untuk menampilkan **Pengaturan Langsung**, atau **Tampilkan Keduanya Bersama** di Layar Beranda.
* **Format Tanggal AS & Internasional:** Format AS (`MM/dd/yyyy`, `MMMM d, yyyy`, `EEEE, MMMM d, yyyy`, `EEE, MMM d`), Internasional (`dd/MM/yyyy`), ISO (`yyyy-MM-dd`), Eropa (`dd.MM.yyyy`), atau disembunyikan.
* **Skala Antarmuka, Warna Dinamis (Material You) & Semua Aplikasi Android (Sideloaded APKs):** Sesuaikan jumlah kolom, transparansi kartu (10%–100%), aktifkan **Warna Dinamis Material You**, serta beralih antara menampilkan aplikasi TV saja atau **semua aplikasi Android yang terpasang (termasuk APK ponsel)**.
* **Screensaver Sinematik (`m.youtube.com`), Video YouTube Kustom & Slideshow Foto (`Slideshow`):** Putar video layar penuh secara bersih via `m.youtube.com` tanpa teks atau overlay, tambahkan video YouTube kustom dengan tombol **pratinjau langsung**, atau tampilkan slideshow foto dari folder perangkat/USB atau galeri 4K dengan durasi per foto (`5d`–`5m`), gerakan **Ken Burns / Zoom Halus / Statis**, 6 transisi masuk, 7 efek partikel (**Salju ❄️**, **Kunang-kunang ✨**, **Hujan 🌧️**, **Daun Musim Gugur 🍂**, **Sakura 🌸**, **Bintang ⭐**, **Bokeh 🔮**), jam sudut, serta musik jernih (**Bossa Nova**, **Smooth Jazz**, **Calm Ocean Waves**, **Classic Chillout**) atau MP3 kustom.
* **Manajer Penyimpanan Aplikasi Bawaan & 10 Pintasan Sistem Cepat (Termasuk `Launcher Manager`):** Lihat semua aplikasi yang terpasang berdasarkan ukuran (`MB`), buka info sistem, atau **copot pemasangan aplikasi secara langsung** untuk mengosongkan ruang TV, ditambah 10 pintasan cepat (**Wi-Fi, Ethernet, Layar, Suara, Tanggal/Waktu, Semua Pengaturan, Info Aplikasi, Manajer Penyimpanan, Launcher Manager (ADB Default Home), dan Opsi Pengembang**).
* **Perisai DNS Mode Ganda (AdBlock + Perlindungan Keluarga dengan PIN) & Kunci PIN:** Pilih antara **Blokir Iklan & Pelacak** atau **Mode Perlindungan Keluarga** (**keluar dari Mode Keluarga wajib memasukkan PIN 4 digit**), serta lindungi aplikasi atau kategori IPTV dengan kode PIN 4 digit.
* **Pencarian Suara Universal (`🎤`), Bookmark Web Cerdas & Multi-Playlist IPTV:** Pencarian suara terintegrasi, kelola **beberapa playlist M3U**, bookmark web cerdas dengan ikon HD otomatis & mode **YouTube TV Leanback**, baris aplikasi terbaru, serta pembaruan OTA GitHub yang terverifikasi.

> ⚠️ **Catatan Penting Mode Anak / Perlindungan Keluarga:** Menonaktifkan mode di dalam peluncur dilindungi oleh PIN 4 digit. Namun **peluncur saja tidak dapat mencegah anak keluar melalui aplikasi lain atau tombol `Home`**, kecuali **Salsa TV Launcher** ditetapkan sebagai **Beranda Default** dan **Pengaturan Sistem** ikut dikunci dengan PIN.

---

## 📱 Tangkapan Layar Tambahan

<div align="center">

| Pengaturan & Pintasan TV | Mode Screensaver |
| :---: | :---: |
| *![Pengaturan & Pintasan TV](docs/screenshots/settings_screen.png)* | *![Mode Screensaver](docs/screenshots/screensaver_modes.jpg)* |

| Pusat Berita | Hub Olahraga Langsung |
| :---: | :---: |
| *![Pusat Berita](docs/screenshots/news_center.png)* | *![Hub Olahraga Langsung](docs/screenshots/sports_hub.png)* |

| Dasbor Ekonomi | Cuaca Langsung |
| :---: | :---: |
| *![Dasbor Ekonomi](docs/screenshots/economic_dashboard.png)* | *![Cuaca Langsung](docs/screenshots/weather_screen.png)* |

| Pencarian Universal & Suara |
| :---: |
| *![Pencarian Universal & Suara](docs/screenshots/voice_search.png)* |

</div>

---

## 🛡️ Keamanan & Transparansi Izin

* **HTTPS Secara Default (`network_security_config.xml`)**: Lalu lintas HTTP tidak terenkripsi dinonaktifkan secara global (`cleartextTrafficPermitted="false"`), dengan pengecualian terbatas hanya bila diperlukan.
* **WebView Safe Browsing Aktif**: Google Safe Browsing diaktifkan (`EnableSafeBrowsing=true`) tanpa pelaporan telemetri (`MetricsOptOut=true`).
* **Pembaruan OTA Terverifikasi**: Sebelum memasang pembaruan dari GitHub, `AppUpdateManager` memverifikasi hash **SHA-256** (`version.json`), **nama paket**, serta **sertifikat tanda tangan APK**.
* **Tanpa Izin Semua File Luas (`Tanpa MANAGE_EXTERNAL_STORAGE`)**: Tidak pernah meminta `MANAGE_EXTERNAL_STORAGE`; memakai pemilih aman **SAF** serta izin media/penyimpanan opsional (`READ_MEDIA_IMAGES` / `VIDEO` / `AUDIO`, `READ_EXTERNAL_STORAGE` ≤ API 32, `WRITE_EXTERNAL_STORAGE` ≤ API 29) yang dikelola dari **Pengaturan** & **Pusat Kontrol** untuk wallpaper kustom dan unduhan.
* **Penjelasan Izin**: `INTERNET`/`ACCESS_NETWORK_STATE` (IPTV, dasbor, toko, OTA), `ACCESS_COARSE_LOCATION` opsional (cuaca kota), `RECORD_AUDIO` opsional (khusus Pencarian Suara `🎤`), `REQUEST_INSTALL_PACKAGES`/`REQUEST_DELETE_PACKAGES` (hanya atas tindakan langsung pengguna), `BIND_VPN_SERVICE` (perisai DNS lokal AdGuard), dan `RECEIVE_BOOT_COMPLETED`.

---

## 🎮 Panduan Pintasan Remote TV

Salsa TV Launcher dirancang agar mudah dikendalikan dengan remote standar Android TV apa pun:

| Tombol Remote | Tempat Penggunaan | Tindakan yang Dilakukan |
| :--- | :--- | :--- |
| **Tombol OK / Pilih (Tekan Singkat)** | Aplikasi atau kartu apa pun | Membuka aplikasi, saluran, atau portal yang dipilih. |
| **Tombol OK / Pilih (Tekan Lama)** | Di atas ikon aplikasi atau saluran | Membuka **Menu Opsi Cepat** (Pindahkan, Sembunyikan, Kunci PIN, Kategori Game, Info Aplikasi, Copot Pemasangan). |
| **Tombol Angka (`0–9`)** | Beranda • Daftar IPTV • Pemutar IPTV | **Pindah Saluran Cepat**: ketik nomor saluran untuk langsung melompat (`OK` konfirmasi, `Back` ubah). |
| **Tombol Menu (☰ Tiga Garis)** | Sesuai layar aktif | Di **Layar Beranda** membuka **Pengaturan**, di **IPTV** (daftar saluran & pemutar) membuka **Pengaturan IPTV** (`INFO`/`GUIDE` untuk bilah saluran), dan di **Portal Web / Game** mengaktifkan/menonaktifkan **Mouse Virtual**. |
| **Tombol Suara / Google Assistant (🎤)** | Di mana saja dalam Launcher | Membuka **Pencarian Suara Universal** Salsa untuk mencari aplikasi, saluran IPTV, atau menjalankan perintah suara. |
| **Tombol Arah (D-Pad)** | Di seluruh aplikasi | Navigasi mulus antar kategori, aplikasi, saluran, dan kontrol pemutar. |
| **Tombol Kembali (Back)** | Di dalam jendela / pemutar | Menutup menu yang terbuka, keluar dari pemutar layar penuh, atau kembali ke bagian atas layar beranda. |
| **Ketuk Ganda (`Double-tap • 2×`)** | Mode Anak • Pengaturan • Profil • Menu | Tekan sekali menampilkan pesan tenang 2 detik; tekan dua kali (`Double-tap`) dalam 2 detik untuk membuka dialog PIN perlindungan. |

> 💡 **Tips:** Anda juga dapat melihat panduan tombol lengkap ini langsung di dalam aplikasi melalui **Pengaturan > Panduan Remote**.

---

## 🛠️ Arsitektur & Teknologi

* **Bahasa Pemrograman:** 100% [Kotlin](https://kotlinlang.org/) dengan Coroutines dan StateFlow.
* **Antarmuka (UI):** 100% [Jetpack Compose](https://developer.android.com/jetpack/compose) + Material Design 3 adaptif untuk TV.
* **Arsitektur:** MVVM (Model-View-ViewModel) dengan pemisahan status yang bersih (`UiState`).
* **Pemutar Media:** [AndroidX Media3 / ExoPlayer](https://developer.android.com/guide/topics/media/media3) untuk stream HLS/M3U8.
* **Pemuatan Gambar:** [Coil](https://coil-kt.github.io/coil/) dengan cache disk dan memori yang dioptimalkan.
* **Jaringan & Cuaca:** OkHttp + Open-Meteo API untuk data cuaca akurat tanpa memerlukan kunci API.

---

## 📦 Cara Pemasangan

> ℹ️ **Catatan Platform**: Salsa TV Launcher dirancang terutama untuk **Android TV, Google TV, dan TV Box** dengan remote control (`D-Pad`). *(Dukungan untuk layar sentuh/ponsel kecil saat ini bersifat **eksperimental / sedang dikembangkan**).*

### Metode 1: Unduh APK Langsung (Disarankan)
1. Unduh file [`salsa-tv-launcher.apk`](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk).
   👉 **[Kode Singkat Downloader / Tautan Langsung: aftv.news/8829018](http://aftv.news/8829018)**
2. Kirim ke Android TV Anda melalui flashdisk USB, aplikasi *Send Files to TV*, atau *Downloader*.
3. Pasang APK dan berikan izin yang diminta.
4. Tekan tombol **Home** pada remote Anda dan pilih **Salsa TV Launcher** sebagai aplikasi beranda bawaan (**"Selalu"**).

### Metode 2: Pemasangan via ADB
```bash
adb connect <IP_ANDROID_TV>:5555
adb install -r salsa-tv-launcher.apk
```

---

## 📄 Lisensi & Hak Cipta

Dirancang dan dikembangkan oleh **© Osama Salsa**.  
Repositori ini menyediakan APK rilis resmi yang telah dikompilasi, dokumentasi multibahasa, tangkapan layar, serta manifes pembaruan OTA terverifikasi (`version.json`).
