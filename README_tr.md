[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | **Türkçe** | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher v5.18

**Modern, ultra hızlı ve sinematik bir TV arayüzü ile ev eğlencesinin geleceğini deneyimleyin.**

[![Android](https://img.shields.io/badge/Platform-Android%20TV-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-5.18-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Kotlin-100%25-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Download APK](https://img.shields.io/badge/Download-APK%20Release-FF0055?style=for-the-badge&logo=github)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)

<br>

### 📥 [En Son APK Sürümünü İndirmek İçin Buraya Tıklayın (Kuruluma Hazır)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)

<br>

<img src="docs/screenshots/home.png" alt="Salsa TV Launcher Main Preview" width="800"/>

</div>

---

## ✨ Genel Bakış

**Salsa TV Launcher** sıradan bir ana ekran değildir; **Android TV ve Akıllı TV Kutuları (TV Box)** için sıfırdan tasarlanmış eksiksiz bir eğlence ekosistemidir. Tamamen **Kotlin** ve **Jetpack Compose** ile geliştirilen Salsa, akıcı ve sinematik "Glassmorphism" tasarımını yerleşik **IPTV / Canlı TV** oynatıcısı, **Bulut Oyun Merkezi**, **Salsa Uygulama Mağazası** ve doğrudan APK kurulumu sağlayan **Mini İndirici (Downloader)** gibi güçlü araçlarla birleştirir.

TV uzaktan kumandaları (D-Pad navigasyonu) için özel olarak optimize edilmiş her animasyon, odak efekti ve geçiş, takılma olmadan pürüzsüz bir 60 FPS deneyimi sunmak üzere ayarlanmıştır.

---

## 🚀 Temel Özellikler

### 🆕 Sürüm 5.18 Yenilikleri
* **📺 Daha Güvenilir IPTV M3U Ayrıştırma ve Yerelleştirilmiş Hatalar**: En fazla 5 HTTP/HTTPS ve göreli yönlendirmeyi manuel takip eder, UTF-8 BOM temizler, kanal adlarındaki virgülleri korur, `#EXTGRP:` ve `#EXTVLCOPT` destekler ve 21 dilde net hata mesajları sunar.
* **🧭 Kesintisiz Dil Değişimi ve Yaşam Döngüsü Kararlılığı**: Activity kapsamlı ViewModel temizliği, dil değişiminde mevcut ekranın ve Ayarlar bölümünün korunması, süreç başına tek otomatik güncelleme denetimi ve doğrulanmış D-Pad sıralama.
* **📦 GitHub Releases Üzerinden Güncellenebilir 5.18 Sürümü**: Ana dizinde APK dosyası olmadan doğrudan **GitHub Releases (`releases/latest/download/salsa-tv-launcher.apk`)** ile OTA güncelleme desteği.

### 🆕 Sürüm 5.13 Yenilikleri
* **🌍 21 Dilde Dinamik Uygulama Adları ve Kartları (YouTube, İndirici, TechnoBaldy)**: `İndirici (Downloader)` resmi olarak **İndirici (Downloader)** adına geçti; **YouTube**, **İndirici**, **TechnoBaldy** ve yerleşik portallar seçili uygulama diline göre dinamik olarak güncellenir.
* **🧠 Yazım Hatası ve Benzer Kelime Destekli Akıllı Çok Dilli Arama**: 21 dilde aynı anda arama yapar, yazım hatalarını (`yutube`, `downloder`) anlar ve Uygulamalar, Sesli Arama, Salsa Mağaza ve IPTV genelinde benzer kelimeleri bulur.
* **📦 GitHub Releases ile Temiz Dağıtım**: APK indirmeleri ve OTA otomatik güncellemeleri doğrudan **GitHub Releases (`releases/latest/download/salsa-tv-launcher.apk`)** üzerinden yapılır.

### 🆕 Sürüm 5.10 Yenilikleri
* **🏠 Açılışta Yalın Varsayılan Başlatıcı İstemi (ADB Yalnızca Ayarlar'da)**: Uygulama açılışta yalnızca standart Android sistem pencereleri üzerinden **Varsayılan Başlatıcı** olmayı ister — açılışta ADB penceresi gösterilmez. Yerel ADB **Başlatıcı Yöneticisi** yalnızca **Ayarlar > Sistem ve TV Kısayolları** içinde yer alır.
* **🧸 Çocuk Modu Çift Tıklama (`Double-tap`) Koruması & Kumanda Rehberi Güncellemesi**: Çocuk Modu'nda Ayarlar, Menü (`☰`), Profil Değiştirme, IPTV veya uzun `OK` basımına tek dokunuş sakin bir **2 saniyelik** uyarı gösterir; 2 saniye içinde çift tıklama (`Double-tap`) PIN ekranını açar — artık tüm 21 dilde **TV Kumanda Rehberi** içinde açıklanmaktadır.
* **📁 Dosya ve Depolama İzinleri, Özel Duvar Kağıtları ve Genel İndirmeler**: Hem **Ayarlar** hem de **Hızlı Kontrol Merkezi** üzerinden **Dosya ve Depolama İzni**ni yönetin ve cihaz dosyalarından **Özel Duvar Kağıdı** seçin; ayrıca **İndirici (Downloader)** ile genel dosyaları doğrudan `Downloads` klasörüne kaydedin.

### 🆕 Sürüm 3.4 Yenilikleri
* **🎨 Yeni Parlayan SalsaTV Mobil Simgesi ve HD TV Afişi / Açılış Ekranı**: Mobil cihazlar için yeni uyarlanabilir parlayan SalsaTV simgesi ve Android TV ile açılış ekranı için keskin 16:9 HD afiş.
* **🧸 Tam Arapça Çocuk Modu Yazı Tipi (`Playpen Sans Arabic`) ve Ayarlanabilir Uygulama Başlangıç Konumu**: Çocuk Modu Arapça yazı tipi tam değişken **Playpen Sans Arabic** sürümüne yükseltildi; varsayılan uygulama başlangıç boşluğu Standart Mod (`450dp`) ile eşitlendi, kaydırmada üst çubuk akıcı biçimde küçülür ve Çocuk Canlı Arayüz Ayarlarına **Uygulama Başlangıç Konumu** kontrolü eklendi.
* **🎛️ Kompakt Hızlı Kontrol Merkezi**: Sayfayı uzatan satır içi renk/tema alt panelleri kaldırılarak Kontrol Merkezi kısa, sade ve hızlı hale getirildi; duvar kağıdı ve ekran koruyucu tek tıkla değiştirilebilir.
* **🏆 9 Ana Spora Odaklı Canlı Spor Merkezi**: **9 temel spor** (Futbol, Basketbol, Tenis, Hentbol, Voleybol, Amerikan Futbolu, Buz Hokeyi, Beyzbol ve Ragbi) etrafında sadeleştirildi.
* **⚡ Daha Hafif ~5,4 MB APK, Daha Akıcı 60fps Motor ve Güvenlik Güçlendirmesi**: Yüksek kaliteli WebP sıkıştırması ve 2.100+ kullanılmayan metin ile gereksiz kodun silinmesi sayesinde APK **~5,4 MB** boyutuna indi; sesli arama animasyonları ve listeler hızlandırıldı, WebView ve yedek doğrulaması (PIN hariç, 5 MB sınır) ile TV + mobil uyumluluğu güçlendirildi.

### 📦 Sürüm 3.2 Öne Çıkanları
* **🕒 8 Temalı Birleşik Saat Ekran Koruyucu (4 Çocuk Kawaii Alarm Teması Dahil)**: Tüm saatler tek bir **Saat** modunda birleştirildi: **Klasik Minimalist**, **Zümrüt Aurora Yansıması** (gerçek saat ve saniye rakamlarının taban çizgisinin hemen altında **canlı güncellenen ve aşağı doğru yumuşakça kaybolan gerçek dikey ayna yansıması**), **Tech Aktivite Halkaları** (canlı RAM/Depolama/CPU göstergeleri), **Kraliyet Altın Kronograf** (akıcı analog ibreler, canlı TEMP/RAM/DISK alt kadranları ve hem kadran üzerinde ibrelerin arkasında hem de tam ekran %15 şeffaf arka plan filigranı olarak altın **Salsa TV taç logosu**) ve Çocuk Modu arka planlarıyla otomatik eşleşen **4 Çocuk Kawaii Alarm Saati** teması.
* **🔐 Profil Bazlı Ayarlar ve Canlı Görünüm (`Live UI`) İzinleri**: Her profilde **Ayarlar ve Kontrol Merkezi** (Menü, üst çubuk ve Kontrol Merkezi) ile **Canlı Görünüm Ayarları** erişimini ayrı ayrı **Açık**, **PIN Kilitli** veya **Gizli** olarak ayarlayın.
* **🎛️ Tam Ekran Kontrol Merkezi ve Varsayılan Dinamik Aurora**: **Hareketli Dinamik Aurora** ve her iki üst simge (**Ayarlar + Kontrol Merkezi**) varsayılan olarak etkindir; **TV Girişleri (HDMI / Tuner / AV)**, **Bluetooth ve eşleşen cihazlar** ve **Temel Uygulama Ayarları** 21 dilde %100 çeviriyle sunulur.
* **👤 Tam Profil İzolasyonu**: Her profil kendi **Ekran Koruyucu**, **manuel Hava Durumu şehri ve °C/°F birimi** ile **favori spor ligleri ve takımlarını** bağımsız olarak saklar.
* **⚡ Donmasız 60fps Motor, Güçlendirilmiş WebView ve Akıcı `m.youtube.com` Oynatma**: Dinamik duvar kağıdı kalitesinden ödün vermeden gereksiz yeniden çizimler kaldırıldı, `m.youtube.com` oynatımı hızlandırıldı, çevrimdışı sonsuz yeniden yükleme döngüleri önlendi, YouTube alan adı doğrulaması sıkılaştırıldı, 21 dilin tamamı %100 tamamlandı ve APK boyutu ~5,6 MB'a düşürüldü.

### 📦 Sürüm 3.15 Öne Çıkanlar
* **🏆 Çoklu Spor Canlı Spor Merkezi (10 Spor Dalı — 365Scores Destekli)**: Futbol ekranı eksiksiz bir **10 Spor Dallı Canlı Spor Merkezi**ne dönüştürüldü — **Futbol** (varsayılan ana sayfa), **Basketbol** (NBA, EuroLeague), **Tenis** (ATP/WTA), **Hentbol**, **Voleybol**, **Amerikan Futbolu** (NFL), **Buz Hokeyi** (NHL), **Beyzbol** (MLB), **Ragbi** ve **Kriket** — canlı skorlar ve kazanma olasılıkları, lig filtreleri, puan durumları, liderler, haberler, **her spora özel hareketli dinamik arena arka planları** ve tam **Spor Ekran Koruyucu** desteğiyle.
* **🌌 Gelişmiş Hareketli Dinamik Arka Planlar & 9 Aurora Renk Paleti**: **9 seçilebilir renk paletine** sahip GPU hızlandırmalı **Dynamic Aurora Live** ile **Ana Ekran**, **Çocuk Modu**, **Haberler**, **Spor Merkezi**, **Ekonomi** ve **Canlı Metin Yayını** ekranlarına özel hareketli arka planlar.
* **🧸 Çocuk Modu (`Kids Mode`) İyileştirmeleri, Pastel Kartlar & Kompakt IPTV Kontrolleri**: Aşağı kaydırıldığında bile **yuvarlak Profil simgesini** üst çubukta görünür tutar, favori kanal kartlarına çerçeve rengiyle uyumlu **canlı ve net pastel tonlar** verir, **Çocuk Live UI Ayarları**nı sadeleştirir ve çocuk IPTV oynatıcısında **kompakt önceki/sonraki kanal okları** kullanır.
* **📊 Canlı Sistem Teknik Bilgi Çubuğu & Kaydırmada Kompakt Üst Özet**: Gerçek zamanlı donanım telemetri şeridi (**Cihaz, Ağ, RAM, Depolama, CPU, Sıcaklık, Çalışma Süresi, Bluetooth, Güç**) ve kaydırma sırasında üst çubukta Profil simgesinin yanında görünen **3–4 dinamik ölçüm özeti**.
* **🌤️ 3 Aşamalı Hava Durumu Ekranı & Sade Şehir Arama**: 3 aşamalı akıcı hava durumu deneyimi (anlık hava, 7 günlük tahmin, saatlik ayrıntılar) ve önerilen şehir karmaşası olmadan doğrudan arama + GPS konumu.
* **📰 Genişletilmiş Haber Kartları & Ekran Koruyucu Sesli Okuma**: Üst üste binen "Sıradaki Haber" kutusu ve alt güncelleme satırı kaldırılarak başlıklar ve görseller net biçimde büyütüldü; **Sesli Haber Okuyucu (TTS)** Haber Merkezi ve Ekran Koruyucuda yer alır.
* **🎬 Resmi Yerelleştirilmiş YouTube Başlıkları & 5 Ortam Videosu**: `m.youtube.com` üzerinden **5 hazır ortam yayını** (ve yerel USB/cihaz videoları); yapay zekâ çevirisi veya gömülü API anahtarı olmadan **orijinal başlıkları** ve **resmi YouTube çevirilerini** uygulama dilinde otomatik önbelleğe alır.
* **🌐 Yeni Web Kısayolları (`TechnoBaldy`, `YouTube Kids TV`) & Sıfır Anahtar Güvenliği**: **TechnoBaldy** ve **YouTube Kids TV** eklendi; tüm `API_KEY` ve `GEMINI_API_KEY` alanları `BuildConfig` ve APK dışına çıkarıldı.

### 📦 Sürüm 3.1 Öne Çıkanlar
* **🧸 Çocuk Modu (`Kids Mode`) & GitHub Barındırmalı 4 Çocuk Teması (`Gökkuşağı Tekboynuz`, `Sihirli Bahçe`, `Uzay Kaşifi`, `Dino Ormanı`)**: Ayarları ve düzenleme menülerini korumak için oluşturma sırasında **zorunlu 4 haneli PIN** ile korunan özel çocuk profilleri oluşturun. **Yalnızca Ayarlar** içeren üst çubuk (yalnızca Saat, Hava Durumu, Tarih ve Ayarlar düğmesi), **Playpen Sans Arabic** / **Comic Relief** yazı tipleri, korunan orijinal uygulama simgeleri & TV afişleri, otomatik etkinleştirilen **Aile Koruması DNS** ve arka planları `1920×1080` çözünürlükte doğrudan GitHub'dan (`/kids_themes/`) indirilen **4 çocuk teması** sunar.
* **🛒 %100 Canlı Salsa Store Kataloğu (Uygulama İçinde Kayıtlı İsim Yok)**: Uygulama içinde saklanan tüm yerel uygulama listeleri kaldırıldı — **Salsa Store** her açılışta uygulama adlarını, logolarını, açıklamalarını ve indirme bağlantılarını canlı olarak çevrimiçi çeker ve yerel kategorili TV arayüzünde sunar: ilk sırada **İnternet Tarayıcıları**, ikinci sırada **Sosyal Medya** ve ardından diğer kategoriler yer alır.
* **⌨️ Web Sitelerindeki Yazı ve Arama Kutularına Tıklandığında Otomatik Ekran Klavyesi (YouTube Hariç)**: Web siteleri ve web uygulamaları içindeki herhangi bir metin veya arama alanına (`<input>`, `<textarea>`, `contenteditable` veya arama kutusu) tıklandığında otomatik olarak yerel metin giriş çubuğunu ve varsayılan Android TV ekran klavyesini açar, yazılan metni doğrudan web sayfasına aktarır (kendi yerleşik klavyesine sahip olan **YouTube** hariç).
* **🔐 Profile Özel Bağımsız PIN Koruması (Varsayılan `1234` Yok), Çift Girişli Doğrulama, Profil Giriş Kilidi & `Main` Yönetici `Master PIN`**: Varsayılan `1234` kodu kaldırıldı — kilit özelliğini kullanmadan önce 4 haneli yeni bir PIN'in iki kez girilerek doğrulanması gerekir. PIN Ayarlarda her zaman `••••` olarak gizlenir, değiştirmek veya kaldırmak için mevcut PIN (veya Master PIN) istenir; her profilin kendi bağımsız PIN'i ve **Profile Girişi PIN ile Kilitle** seçeneği vardır. **`Main` (Admin)** profili silinemez ve PIN'i unutulan herhangi bir profili açmak veya düzenlemek için **Master PIN** olarak çalışır.
* **🎙️ Geliştirilmiş Android TV Sesli Arama Güvenilirliği**: Doğrudan Android TV konuşma tanıma servislerine (`katniss` / Google Speech Services) bağlanır, Bluetooth kumanda mikrofonları için uzatılmış sessizlik süreleri ve otomatik yeniden deneme sunar.
* **🏠 Dahili `Launcher Manager` (Yerel ADB ile Varsayılan HOME Kurulumu — Harici PC veya Telefon Gerekmez)**: Kalıcı RSA anahtar doğrulaması, 3 adımlı sihirbaz (`cmd package set-home-activity` ve `pm` yedeği), anlık doğrulama, tek tıkla orijinal başlatıcıyı geri yükleme ve sistem seçici yedeğiyle yerel ADB (`127.0.0.1:5555`) üzerinden doğrudan uygulama içinden Salsa TV Launcher'ı kalıcı varsayılan HOME başlatıcınız yapın (**Ayarlar > Sistem ve TV Kısayolları > Launcher Manager**).
* **👤 Çoklu Kullanıcı Profilleri, Kullanıcıya Özel Dinamik Tema Vurgu Rengi ve Kişisel İzolasyon (`Profiller / Kullanıcılar`)**: Her aile üyesi için ayrı profiller oluşturun — her profilin kendine özel **Dinamik Tema Vurgu Rengi** (karşılama mesajı, Ana Ekran bölüm simgeleri [Uygulamalar, Oyunlar, Web, IPTV], Ayarlar, IPTV ve tüm odak çerçevelerinde sarı/altın rengin yerini dinamik olarak alan TV uyumlu 8 yüksek kontrastlı renk tonu), **Görünüm ve Duvar Kağıdı**, **Ekran Koruyucu**, **Dil**, **IPTV Favorileri ve Kanal Sırası**, **Uygulamalar / Web / Oyunlar Sırası**, isteğe bağlı **4 haneli Profil PIN'i** ve bölüm başına **Göster / PIN Kilidi / Gizle** kontrolü bulunur.
* **🔢 Hızlı Sayısal Kanal Geçişi (`0–9`) ve Yüksek Kontrastlı Kanal Numara Rozetleri**: IPTV ekranında ve tam ekran oynatıcıda kumandadaki `0–9` rakam tuşlarına basarak doğrudan herhangi bir kanal numarasına atlayın; yarı saydam beyaz rozet üzerinde siyah rakamlarla her arka planda anında okunabilirlik sağlar.
* **🎬 Yerel Cihaz / USB Video Ekran Koruyucusu (`Media3 / ExoPlayer`) ve Saf `m.youtube.com` Yayınları**: Sıfır depolama izni gerektiren Android SAF seçicisiyle cihazınızdan veya USB bellekten yerel video dosyalarını tam ekran koruyucu olarak oynatın ya da ekranda hiçbir yazı, HUD veya katman olmadan saf `m.youtube.com` tam ekran yayınlarını kullanın.
* **📡 Canlı Metin Yayın Ekran Koruyucusu (12 Animasyonlu Tema, Koyu Dinamik Arka Planlar & Sesli Okuyucu)**: 6 klasik artı 6 yaratıcı yeni animasyonlu tema (**Aurora Silk**, **Synthwave 80s**, **Cosmic Orbit**, **Royal Arabesque**, **Audio Studio Equalizer**, **Crystal Prism Hologram**) olmak üzere 12 stüdyo teması; her birinde zıt renkli hareketli gölgelere sahip **temaya özel koyu dinamik arka plan** + Ayarlarda canlı önizleme, düzenlenebilir satırlar (`3–15sn`), anlatım bitene kadar bekleyen **Sesli Okuyucu (TTS)** ve arka plan müziği veya yerel MP3 desteği.
* **📺 IPTV Akıllı Hata Kurtarma (`Sonraki Kanal` + 15sn) & Gizli 3× OK Hediye Kilidi**: Bir IPTV kanalı açılamadığında yalnızca **Sonraki Kanal** düğmesine odaklanan sade bir ekran ve otomatik yeniden deneme için **15 saniyelik geri sayım** gösterir. Ayrıca boş IPTV kartında `OK` tuşuna 3 kez basmak kutlama hediye animasyonuyla yerleşik listeleri açar.
* **🛒 Seçilmiş Salsa Store Kataloğu**: **Salsa Store**, 9 kategorilik kataloğunun en üstünde **Web Tarayıcıları** ve **Sosyal Medya** kategorilerini önceliklendirerek meşru Android TV araçlarını ve medya oynatıcılarını düzenli bir arayüzde sunar.
* **🎨 Canlı Arayüz Ayarları (`Live UI Settings`) — Doğrudan Saat Formatı Değiştirici**: Ana ekrandaki şeffaf panel artık Saat Boyutu ve Tarih Formatının hemen yanında doğrudan **Saat Formatı** (**`24s • 22:00`** / **`12s • AM/PM`**) seçicisi sunar; 4K duvar kağıtları, parlaklık, uygulama konumu, ızgara, cam saydamlığı, karşılama, hava durumu, gece filtresi, Material You ve hafif mod değişiklikleri anında canlı görünür.
* **🖥️ Panel Ekran Koruyucuları, Haber Sesli Okuyucusu & Birleştirilmiş Net Müzikler**: **Hava Durumu**, **Haberler**, **Ekonomi**, **Spor** veya **Hepsini Sırayla Göster**; Haberler ekran koruyucusu geçiş yapmadan önce 6 haberi de okuyan **Sesli Okuyucu (TTS)** sunar ve tüm bilgi panelleri Slayt Gösterisi ile aynı kristal netliğindeki müzikleri (**Bossa Nova**, **Smooth Jazz**, **Calm Ocean Waves**, **Classic Chillout**, ortam sesleri & MP3) paylaşır (konuşma sırasında otomatik ses kısma ile).
* **🌙 Varsayılan Ekran Koruyucu Süresi 10 Dakika**: Varsayılan hareketsizlik süresi **10 dakika** olarak güncellendi (2, 5, 10, 15, 30 dk veya Devre Dışı olarak ayarlanabilir).
* **🖱️ Kenardan Kenara Sanal Fare, Bağlama Duyarlı Menü Tuşu (`☰`) & Doğrulanmış OTA Güncellemeleri**: Web portalları ve HTML5 oyunlarındaki sanal imleç ekranın en üst ve en alt kenarlarına ulaşır; **Menü (`☰` Üç Çizgi)** tuşu Ana Ekranda **Ayarlar**'ı, IPTV'de **IPTV Ayarları**'nı açar ve Web Portalları/Oyunlarda **Sanal Fare**yi değiştirir; güvenilir uzun `OK` basışı; yeni **Salsa Store** simgesi; `v3.0` etiketi ve SHA-256 + imza doğrulamalı **GitHub OTA otomatik güncellemeleri**.
* **🌐 4 Canlı Bilgi Paneli, Web Portalları & 21 Dilde v3.0 Motoru**: **Hava Durumu**, **Haberler** (21 dil, 5 kategori), **Ekonomi ve Piyasalar** ve **10 Dallı Spor Merkezi (365Scores)** panelleri, varsayılan web portalları (**TechnoBaldy**, **YouTube TV**, **YouTube Kids TV**, **Google**, **CrazyGames**, **Poki**, **Playhop**, **EasyGames**), kırpılmayan üst çubuk ve 60 FPS v3.0 motoru.

### 🖥️ 1. Sinematik ve Dinamik Ana Ekran
* **Akıllı Odaklama ve Yakınlaştırma:** Kartlar üzerine gelindiğinde parlayan kenarlıklar, yumuşak gölgeler ve dinamik büyütme efektleriyle canlanır.
* **Akıllı Üst Bilgi ve Canlı Hava Durumu:** Günün saatine göre şiirsel karşılama mesajları, gerçek zamanlı saat (12s/24s), ağ durumu (Wi-Fi / Ethernet) ve anlık yerel hava durumu bilgilerini gösterir.
* **Favoriler ve Hızlı Sabitleme:** En sevdiğiniz uygulamaları hızlı erişim çubuğuna sabitleyin veya sıralamasını anında değiştirin.
* **21 Dil Desteği (LTR ve RTL):** Türkçe, İngilizce, Arapça, Almanca, Fransızca, İtalyanca, Rusça, İspanyolca, Portekizce, Lehçe, Felemenkçe, Yunanca, Endonezce, Vietnamca, Tayca, Çince, Japonca, Korece, Hintçe, Urduca ve Farsça dahil **21 dilde** tam yerelleştirme.

<div align="center">
  <img src="docs/screenshots/home_screen.png" alt="Home Screen" width="48%"/>
  <img src="docs/screenshots/wallpaper_grid.png" alt="Wallpaper and Grid" width="48%"/>
</div>

---

### 📺 2. Dahili IPTV ve Canlı TV Oynatıcısı
* **M3U / M3U8 Çalma Listesi Desteği:** Kendi IPTV listelerinizi ekleyin veya önceden yüklenmiş küresel kanalları keşfedin.
* **Yerleşik ExoPlayer (Media3) Motoru:** HLS ve DASH yayın desteği ile hızlı kanal geçişi.
* **Kategori Filtreleme ve Arama:** Kanalları Spor, Haber, Film, Çocuk kategorilerine göre filtreleyin veya anında arayın.
* **Favori Kanallar:** En çok izlediğiniz kanalları ana ekrandan tek tıkla açmak için favorilere kaydedin.

<div align="center">
  <img src="docs/screenshots/iptv_player.png" alt="IPTV Player" width="750"/>
</div>

---

### 🛍️ 3. Salsa Store (TV Uygulama Mağazası)
* **TV İçin Seçilmiş Katalog:** Google hesabına ihtiyaç duymadan TV için optimize edilmiş en iyi yayın uygulamalarını, medya oynatıcılarını, tarayıcıları ve araçları indirin.
* **Doğrudan İndirme ve Kurulum:** Gerçek zamanlı indirme çubuğu ve otomatik paket yükleyici başlatma.

<div align="center">
  <img src="docs/screenshots/aura_store.png" alt="Salsa Store" width="750"/>
</div>

---

### 🎮 4. Bulut Oyun Portalları ve Web Uygulamaları
* **Konsolsuz Oyun Deneyimi:** **Xbox Cloud Gaming**, **NVIDIA GeForce NOW**, **Amazon Luna** ve retro/web oyun portallarına tek tıkla doğrudan erişim.
* **Oyun Kolu (Gamepad) Uyumlu:** Bluetooth oyun kolunuzu bağlayın ve televizyonunuzu eksiksiz bir oyun merkezine dönüştürün.

<div align="center">
  <img src="docs/screenshots/gaming_portals.png" alt="Gaming Portals" width="750"/>
</div>

---

### 📥 5. Mini İndirici (Downloader) ve APK Yükleyici
* **URL veya Kısa Kod ile İndirme:** Kumanda dostu ekran klavyesini kullanarak herhangi bir doğrudan `.apk` bağlantısını veya kısa sayısal kodu girin.
* **İndirme Geçmişi:** Daha önce indirilen APK dosyalarını kolayca yeniden kurun veya silin.

<div align="center">
  <img src="docs/screenshots/mini_downloader.png" alt="İndirici (Downloader)" width="750"/>
</div>

---

### 🎨 6. Gelişmiş Özelleştirme ve Ebeveyn Kontrolü
* **4K Duvar Kağıtları ve Temalar:** Onlarca yüksek çözünürlüklü duvar kağıdı (Doğa, Uzay, Soyut, Cyberpunk, Minimal) arasından seçim yapın veya dahili depolama/USB'den özel bir resim belirleyin.
* **Üst Çubuk Simge Modu:** Ana ekranda **Hızlı Kontrol Merkezi** simgesini göstermeyi, Kontrol Merkezini atlayıp **Doğrudan Ayarlar** simgesini göstermeyi veya **Her İki Simgeyi Birlikte** göstermeyi seçin.
* **ABD ve Uluslararası Tarih Biçimleri:** ABD sayısal (`MM/dd/yyyy`), ABD uzun (`MMMM d, yyyy`), ABD tam (`EEEE, MMMM d, yyyy`), kısa (`EEE, MMM d`), Uluslararası (`dd/MM/yyyy`), ISO (`yyyy-MM-dd`), Avrupa (`dd.MM.yyyy`) veya gizli.
* **Arayüz Ölçekleme, Dinamik Renkler (Material You) ve Tüm Android Uygulamaları (Sideloaded APKs):** Sütun sayısını, kart şeffaflığını (%10–%100), **Material You Dinamik Renklerini** ayarlayın ve yalnızca TV uygulamalarını veya **tüm yüklü Android uygulamalarını (mobil APK'lar dahil)** gösterme arasında geçiş yapın.
* **Sinematik Ekran Koruyucu (`m.youtube.com`), Özel YouTube Videoları ve Fotoğraf Slayt Gösterisi (`Slideshow`):** Ekranda hiç yazı olmadan `m.youtube.com` üzerinden tam ekran videolar oynatır, kendi YouTube videolarınızı ekleyip **anında canlı önizleme** başlatabilirsiniz; veya cihaz/USB klasöründen ya da 4K galerilerden slayt gösterisi (`5sn`–`5dk`), **Ken Burns / Yumuşak Yakınlaştırma / Sabit** hareket, 6 geçiş, 7 atmosferik efekt (**Kar ❄️**, **Ateşböcekleri ✨**, **Yağmur 🌧️**, **Sonbahar Yaprakları 🍂**, **Sakura 🌸**, **Yıldızlar ⭐**, **Bokeh 🔮**), köşe saati ve net arka plan müzikleri (**Bossa Nova**, **Smooth Jazz**, **Calm Ocean Waves**, **Classic Chillout**) veya özel MP3 çalabilirsiniz.
* **Dahili Uygulama Depolama Yöneticisi ve 10 Hızlı Sistem Kısayolu (`Launcher Manager` dahil):** Yüklü tüm uygulamaları boyutlarına (`MB`) göre görüntüleyin, sistem bilgilerini açın veya yer açmak için **uygulamaları doğrudan kaldırın**; ayrıca 10 hızlı sistem kısayoluna (**Launcher Manager**, **Geliştirici Seçenekleri**, Wi-Fi, Ethernet, Ekran, Ses, Tarih/Saat, Tüm Ayarlar, Uygulama Bilgisi, Depolama Yöneticisi) tek tıkla erişin.
* **Çift Modlu DNS Kalkanı (AdBlock + Aile Koruması) ve PIN Kilidi:** **Reklam ve İzleyici Engelleme** veya **Aile Koruma Modu** (yetişkin sitelerini sistem genelinde engeller) arasında seçim yapın; uygulamaları ve IPTV kategorilerini 4 haneli PIN koduyla koruyun.
* **Evrensel Sesli Arama (`🎤`), Sistem Varsayılan Sesli Asistanı, Akıllı Web Yer İmleri ve Çoklu IPTV Listesi:** Kumandanın mikrofon tuşunu doğrudan kullanmak için **Salsa TV**'yi varsayılan sistem sesli asistanı yapın; **birden fazla M3U çalma listesi** yönetin; web yer imlerinde otomatik HD simge çekme ve **YouTube TV Leanback** modunu kullanın; son uygulamalar satırı ve GitHub OTA güncelleyici.

---

## 📱 Ekran Görüntüleri

<div align="center">

| Ayarlar ve TV Kısayolları | Ekran Koruyucu Modları |
| :---: | :---: |
| *![Ayarlar ve TV Kısayolları](docs/screenshots/settings_screen.png)* | *![Ekran Koruyucu Modları](docs/screenshots/screensaver_modes.jpg)* |

| Haber Merkezi | Canlı Spor Merkezi |
| :---: | :---: |
| *![Haber Merkezi](docs/screenshots/news_center.png)* | *![Canlı Spor Merkezi](docs/screenshots/sports_hub.png)* |

| Ekonomi Paneli | Canlı Hava Durumu |
| :---: | :---: |
| *![Ekonomi Paneli](docs/screenshots/economic_dashboard.png)* | *![Canlı Hava Durumu](docs/screenshots/weather_screen.png)* |

| Evrensel ve Sesli Arama |
| :---: |
| *![Evrensel ve Sesli Arama](docs/screenshots/voice_search.png)* |

</div>

---

## 🎮 Uzaktan Kumanda Kısayol Kılavuzu

Salsa TV Launcher, standart herhangi bir Android TV kumandasıyla zahmetsizce kontrol edilecek şekilde tasarlanmıştır:

| Kumanda Tuşu | Nerede Kullanılır | Yapılan İşlem |
| :--- | :--- | :--- |
| **OK / Seçim Tuşu (Kısa Basış)** | Herhangi bir uygulama veya kart | Seçili uygulamayı, kanalı veya portalı açar. |
| **OK / Seçim Tuşu (Uzun Basış)** | Bir uygulamanın veya kanalın üzerinde | **Hızlı Seçenekler Menüsünü** açar (Taşı, Gizle, PIN ile Kilitle, Oyun Kategorisi, Uygulama Bilgisi, Kaldır). |
| **Menü Tuşu (☰ Üç Çizgi)** | Ekrana göre değişir | **Ana Ekranda** **Ayarlar**'ı açar, **IPTV**'de (liste ve oynatıcı) **IPTV Ayarları**'nı açar (`INFO`/`GUIDE` bilgi çubuğunu açar/kapatır), **Web Portalları / Oyunlarda** ise **Sanal Fare**yi açıp kapatır. |
| **Ses / Google Asistan Tuşu (🎤)** | Başlatıcının herhangi bir yerinde | Uygulamaları, IPTV kanallarını aramak veya sesli komut çalıştırmak için **Evrensel Sesli Aramayı** açar. |
| **Yön Tuşları (D-Pad)** | Tüm uygulama genelinde | Kategoriler, uygulamalar, kanallar ve oynatıcı kontrolleri arasında akıcı geçiş yapar. |
| **0–9 Rakam Tuşları** | IPTV Kanal Listesi / Oynatıcı | Herhangi bir kanal numarasına anında atlamak için **Hızlı Sayısal Geçiş (Quick Zap)** özelliğini kullanır. |
| **Geri Tuşu (Back)** | Pencereler / oynatıcı içinde | Açık menüleri kapatır, tam ekran oynatıcıdan çıkar veya ana ekranın en üstüne döner. |
| **Çift Dokunma (`Double-tap • 2×`)** | Çocuk Modu • Ayarlar • Profiller • Menüler | İlk basışta 2 saniyelik sakin bir uyarı görünür; koruma PIN penceresini açmak için 2 saniye içinde iki kez (`Double-tap`) basın. |

> 💡 **İpucu:** Bu kılavuzun tamamına uygulama içinden **Ayarlar > Kumanda Kılavuzu** bölümünden de istediğiniz zaman ulaşabilirsiniz.

---

## 🔒 Güvenlik, Gizlilik ve İzin Şeffaflığı

* **Varsayılan HTTPS & WebView Güvenli Tarama:** Tüm ağ bağlantıları `network_security_config.xml` (`cleartextTrafficPermitted="false"`) üzerinden HTTPS öncelikli çalışır; dahili WebView'de **Safe Browsing** (`EnableSafeBrowsing=true`) etkinleştirilmiş ve telemetri (`MetricsOptOut=true`) devre dışı bırakılmıştır.
* **Doğrulanmış OTA Otomatik Güncellemeleri:** Kurulum başlatılmadan önce indirilen her APK; `version.json` içindeki **SHA-256 özeti**, paket adı ve **APK imza sertifikası** kontrol edilerek doğrulanır.
* **Geniş Tüm Dosyalara Erişim İzni Yok (`MANAGE_EXTERNAL_STORAGE` Kullanılmaz):** Hiçbir zaman `MANAGE_EXTERNAL_STORAGE` istemez; özel duvar kağıtları ve indirmeler için güvenli **SAF** seçicilerini ve **Ayarlar** ile **Kontrol Merkezi**'nden yönetilebilen isteğe bağlı medya/depolama izinlerini (`READ_MEDIA_IMAGES` / `VIDEO` / `AUDIO`, `READ_EXTERNAL_STORAGE` ≤ API 32, `WRITE_EXTERNAL_STORAGE` ≤ API 29) kullanır.
* **İzinlerin Açıklaması:**
  * `INTERNET` & `ACCESS_NETWORK_STATE`: Hava durumu, canlı bilgi panelleri, IPTV yayınları, web portalları ve OTA güncellemeleri için gereklidir.
  * `ACCESS_COARSE_LOCATION` *(İsteğe bağlı)*: Yalnızca otomatik yerel hava durumu konumu için kullanılır (manuel şehir seçimi de desteklenir).
  * `RECORD_AUDIO` *(İsteğe bağlı)*: Yalnızca kullanıcı Evrensel Sesli Arama özelliğini başlattığında kullanılır.
  * `REQUEST_INSTALL_PACKAGES` & `REQUEST_DELETE_PACKAGES`: Salsa Store, Mini İndirici, OTA güncellemeleri ve Uygulama Depolama Yöneticisi için gereklidir.
  * `BIND_VPN_SERVICE`: Yalnızca yerel DNS Kalkanı (AdBlock / Aile Koruması) için cihaz içi VPN tüneli oluşturur; hiçbir trafik harici sunucuya yönlendirilmez.
  * `RECEIVE_BOOT_COMPLETED`: Cihaz açıldığında seçilen DNS Kalkanını otomatik olarak geri yükler.
* **PIN Korumalı Aile Modu ve Başlatıcı Sınırlaması:** Aile Koruma Modundan veya Çocuk Profilinden çıkış **4 haneli PIN** gerektirir. *Not:* Tek başına bir Android başlatıcısı, çocukların başka bir uygulama veya sistemin **Home** tuşu üzerinden çıkmasını engelleyemez; en güçlü koruma için Salsa TV'yi **Varsayılan Ana Ekran Başlatıcısı** olarak ayarlayın ve **Sistem Ayarları**'nı PIN ile kilitleyin.
* **Platform Notu (Mobil / Küçük Dokunmatik Ekranlar):** Salsa TV Launcher öncelikle **Android TV ve Akıllı TV Kutuları** için tasarlanmıştır. Küçük telefon/dokunmatik ekran düzenleri şu anda **deneysel / aktif geliştirme aşamasındadır**.

---

## 🛠️ Mimari ve Teknolojiler

* **Dil:** %100 [Kotlin](https://kotlinlang.org/) (Coroutines ve StateFlow).
* **Arayüz (UI):** %100 [Jetpack Compose](https://developer.android.com/jetpack/compose) + TV uyumlu Material Design 3.
* **Mimari:** Temiz durum yönetimi (`UiState`) ile MVVM (Model-View-ViewModel).
* **Medya Oynatma:** HLS/M3U8 yayınları için [AndroidX Media3 / ExoPlayer](https://developer.android.com/guide/topics/media/media3).
* **Görsel Yükleme:** Optimize edilmiş disk ve bellek önbelleklemesi ile [Coil](https://coil-kt.github.io/coil/).
* **Ağ ve Hava Durumu:** API anahtarı gerektirmeyen doğru hava durumu verileri için OkHttp + Open-Meteo API.

---

## 📦 Kurulum

### Yöntem 1: Doğrudan APK İndirme (Önerilen)
1. Releases bölümünden [`salsa-tv-launcher.apk`](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk) dosyasını indirin.
   👉 **[Downloader Kısa Kodu / Doğrudan Bağlantı: aftv.news/8829018](http://aftv.news/8829018)**
2. USB bellek, *Send Files to TV* veya *Downloader* uygulaması aracılığıyla Android TV'nize aktarın.
3. APK dosyasını kurun ve istenen izinleri onaylayın.
4. Kumandanızdaki **Home (Ana Ekran)** tuşuna basın ve varsayılan başlatıcı olarak **Salsa TV Launcher**'ı (**"Her Zaman"**) seçin.

### Yöntem 2: ADB Üzerinden Kurulum
```bash
# Android TV IP adresinize bağlanın
adb connect <TV_IP_ADRESINIZ>:5555

# APK dosyasını kurun
adb install -r salsa-tv-launcher.apk
```

---

## 📄 Lisans ve Telif Hakkı

Bu depo yalnızca derlenmiş kurulum paketlerini (`salsa-tv-launcher.apk`), sürüm doğrulama meta verilerini (`version.json`) ve belgeleri dağıtır; kaynak kodu kamuya açık değildir.

**© Osama Salsa** tarafından tasarlandı ve geliştirildi. Tüm hakları saklıdır.
