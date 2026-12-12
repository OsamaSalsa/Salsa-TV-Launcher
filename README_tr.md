[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | **Türkçe** | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![Ana Ekran](docs/screenshots/home_tr.jpg)

![Deneyim Modunuzu Seçin - TV veya Mobil](docs/screenshots/mode_selection.png)

**Jetpack Compose ile geliştirilmiş modern, özelleştirilebilir, hızlı ve reklamsız bir Android TV ve Mobil başlatıcı ve medya merkezi.**  
*Uygulamaları, canlı IPTV'yi, eğlence portallarını ve bilgi panolarını bir araya getiren hepsi bir arada TV ve Mobil çözümü.*

✅ **Android 8.0+ ile uyumlu (Android TV, Google TV, TV Box'lar ve Akıllı Telefon/Tabletler)**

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

## 🚀 Temel Entegre Modüller

Günümüzdeki akıllı TV arayüzlerinin çoğu tanıtım afişleri, otomatik video önizlemeleri ve sponsorlu satırlarla doludur. **Salsa TV Launcher**, kendi içinde reklam barındırmayan ve analiz ya da takip SDK'sı içermeyen hafif bir merkezdir:

1. **📺 Entegre IPTV ve Favoriler Satırı**: Çoklu M3U / `XMLTV EPG` oynatıcı, ana ekranda tek tıkla favoriler, `0–9` sayısal kanal geçişi, akıllı hata kurtarma (`Sonraki Kanal` + 15sn otomatik deneme) ve boş IPTV kartında **3× `OK` Hediye Kilidi**.
2. **🎥 Yerelleştirilmiş YouTube TV**: Hem TV Modunda hem de Mobil Modda H.264 / `SurfaceView` kararlılığı, mobilde akıllı şeffaf yüzen **D-Pad + Geri** kontrolü (video/reklam oynarken otomatik gizlenir ve Skip Ad için alt %15'i boş bırakır) ve 21 dilde dinamik adlandırma ile eksiksiz `YouTube TV` Leanback deneyimi.
3. **📥 İndirici (`Downloader`)**: 21 dilde yerelleştirilmiş hızlı APK/dosya indirici, tek tıkla kurulum ve `Downloads` klasörüne doğrudan kaydetme.
4. **🛒 Canlı Mağaza (`Store`)**: APK içine gömülü sabit listeler olmadan 9 kategoride **Web Tarayıcıları**, **Sosyal Medya**, oynatıcılar ve araçlar sunan dinamik çevrimiçi katalog.
5. **🕹️ 4 Anında Oyun Portalı**: Sanal fare destekli **CrazyGames**, **Poki**, **Playhop** ve **EasyGames** (`easy-games.io`) HTML5 oyunları ile otomatik HD simgeli ve akıllı klavye tetiklemeli web yer imleri (**TechnoBaldy**, **YouTube Kids TV**, **Google**, özel siteler).
6. **🛡️ Sistem Çapında AdGuard DNS Kalkanı**: **Reklam ve İzleyici Engelleme** veya **PIN Korumalı Aile Modu** sunan yerel VPN DNS filtresi *(harici web siteleri, YouTube veya oyun portalları kendi üçüncü taraf reklamlarını gösterebilir)*.
7. **🎙️ Evrensel Sesli ve Esnek Arama (`🎤`)**: Yüklü uygulamalar, IPTV kanalları, Mağaza ve web/YouTube içinde yazım hatalarını tolere ederek 21 dilde eşzamanlı arama yapar.

---

## 🆕 Yenilikler (Son Sürümler)

### Sürüm 5.30
* 🎥 **Mobil Modda YouTube TV ve Akıllı Yüzen D-Pad**: YouTube artık Mobil Modda da **YouTube TV** arayüzünü açar; sağ alttaki şeffaf yüzen **D-Pad + Geri** kumandası video veya reklam başladığında otomatik gizlenir, üst bölüme dokunulunca 10 saniyeliğine geri gelir ve **Reklamı Atla (Skip Ad)** tuşuna engelsiz basılabilmesi için ekranın alt %15'ini tamamen serbest bırakır.
* 🛡️ **İzinsiz Fotoğraf Seçici ve Kompakt APK (5,19 MB)**: Geniş `READ_MEDIA_*` izinleri kaldırılarak Android'in izin gerektirmeyen **Photo Picker** ve **SAF** araçlarına geçildi, RTL ok simgeleri düzeltildi ve temiz 5,19 MB kompakt APK oluşturuldu.

### Sürüm 5.27
* 📱 **Standart Mobil İkonlar ve Dikey 2×2 Bilgi Kartları**: Mobil Modda tüm simgeler dikdörtgen TV afişi olmadan kare mobil ikon olarak görünür; dikey modda Bilgi Kartı ilk 4 seçimi 2 satırda çakışmadan gösterir ve saat küçüldüğünde üst bilgi özetini gizler.
* 🎛️ **Dikey Live Ayarlarda Tek Pencere ve Kontrol Merkezi İyileştirmeleri**: Dikey modda Live ayarlarında ikincil pencere açıldığında ana pencere otomatik gizlenir; dar ekranlarda Bluetooth paneli dikey hizalanır ve Ayarlar sekme vurgusu seçili bölüme göre güncellenir.

### Sürüm 5.26
* 📱 **Dikey Mobil Modda Kalıcı Alt Dock**: Dikey yönde Hızlı Erişim Çubuğu, sistem boşluklarının üzerinde altta sabitlenen buzlu bir yatay çubuğa dönüşür ve uzun basıp sürükleyerek sıralamayı destekler.
* 📐 **Uyarlanabilir Dikey Ekranlar ve Mobil Ayarlar**: **Ayarlar** (alt gezinme çubuğu), **Hava Durumu**, **Ekonomi**, **Spor Merkezi** ve **Haberler** için tam dikey düzenler; **Satır Başına Uygulama** seçeneği **Mobil Ayarlar** içine taşındı.

> 📜 **v3.1'den v5.30'a** kadar tüm sürüm geçmişi için **[CHANGELOG.md](CHANGELOG.md)** ve **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)** sayfalarına göz atın.

---

## 🏠 Ana Ekran, Özelleştirme ve Mobil Mod

* **Temiz Ana Ekran (Clean Home Screen)**: Altta gereksiz Düzenle düğmesi olmayan sade alt ızgara (TV'de **`OK` Uzun Basma** veya Mobil Modda **sürükle-bırak** ile sıralayın), başlangıçta gizlenen imleç ve `240dp` kaydırıldığında küçülen akıllı saat.
* **Gölgesiz %100 Düz Tasarım**: Tüm ekranlarda, kartlarda ve düğmelerde keskin ve temiz odak çerçeveleri.
* **Düzen, Cam ve Renk Kontrolleri**: Üst çubuk simgeleri (**Kontrol Merkezi**, **Doğrudan Ayarlar** veya **Her İkisi**), üst menü etiketleri (varsayılan gizli), **Uygulama Başlangıç Konumu** (6 seviye, varsayılan `450`), **satırda 3–7 simge**, cam saydamlığı (%10–%100), **Material You**, **8 profil vurgu rengi** ve **Canlı Arayüz HUD'u**.
* **21 Dilde Saat, Tarih ve Karşılama**: Eksiksiz tipografi (**Cairo**, **Playpen Sans Arabic** / **Comic Relief**), saniyeli `12sa/24sa` saat ve 3 boyut, 9 tarih formatı ve özel karşılamalar.
* **Mobil Mod ve Hızlı Erişim**: Android telefonlar ve tabletler için yatayda kaydırılan yan çubuk (dikeyde sabit alt çubuk), çerçevesiz telefon simgeleri ve dokunmatik sıralama.

---

## ⚡ Performans ve Hafif Mimari

* **Paralel Simge Ön Yüklemesi**: Uygulama paketleri, simgeler ve afişler başlangıçta çoklu CPU çekirdeklerinde paralel olarak çözülür.
* **GPU Hızlandırmalı 60fps Geçişler**: Donanım `graphicsLayer` animasyonları (110ms) ve hafif radyal gradyanlar giriş seviyesi TV kutularında bile akıcılık sağlar.
* **Kompakt Boyut (~5,2 MB)**: R8 kod küçültme ve WebP optimizasyonu ile reklam veya izleme SDK'ları olmadan düşük kurulum boyutu.

---

## 🌙 Akıllı Ekran Koruyucu ve Uyku Modu

* **Sisteme Devir (`Devre Dışı`)**: `FLAG_KEEP_SCREEN_ON` kilidini kaldırarak Android TV sistem ekran koruyucusunun çalışmasına izin verir.
* **Dahili Uyku Modu (`Etkin`)**: Varsayılan **10 dakika** (`2`, `5`, `10`, `15`, `30` dk), anında **Canlı Önizleme** ve 5 mod:
  * **Saat Modu (8 Tema)**: Klasik Minimalist, **Yansımalı Zümrüt Aurora**, **Tekno Aktivite Halkaları** (RAM/Depolama/CPU), **Kraliyet Altını Kronograf** ve **4 Çocuk Kawaii Alarm Teması**.
  * **4K Duvar Kağıdı ve Bilgi**: Saat, tarih ve selamlama ile 45° açılı 4K duvar kağıtları veya dinamik Aurora (9 palet).
  * **Sinematik Video ve Yerel USB Video (`m.youtube.com` / `Media3`)**: 5 video şablonu, çevrilmiş başlıklı özel YouTube URL'leri veya SAF üzerinden cihaz/USB videoları.
  * **Fotoğraf Slayt Gösterisi (`Slideshow`)**: **Ken Burns / Yumuşak Yakınlaştırma / Sabit** hareket, 6 geçiş, 7 atmosferik efekt (Kar, Ateş Böceği, Yağmur, Sonbahar Yaprakları, Sakura, Yıldızlar, Bokeh), müzik/MP3 ve gece karartması.
  * **Akıllı Bilgi Panoları ve Yayın Metni (12 Tema)**: Hava / Haber / Ekonomi / Spor otomatik döngüsü veya **Sesli Okuyuculu (TTS)** 12 hareketli metin teması.

---

## 🔒 Profiller, Çocuk Modu, Gizlilik ve Sistem Araçları

* **Ayrıştırılmış Çoklu Kullanıcı Profilleri**: Kullanıcıya özel tercihler (vurgu rengi, duvar kağıdı, ekran koruyucu, dil, IPTV listeleri/favorileri, hava durumu şehri, spor favorileri ve **Uygulamalar, Oyunlar, Web, IPTV, Ayarlar ve Canlı Arayüz** için **Açık / PIN Kilitli / Gizli** izinleri).
* **Zorunlu PIN'li Çocuk Modu (`4 Tema`)**: **Gökkuşağı Tekboynuz**, **Sihirli Bahçe**, **Uzay Kaşifi** ve **Dino Ormanı** (GitHub `1920×1080`), **Çift Dokunma (`2×`)** koruması, ses efektleri ve kilitli **Aile DNS Koruması**.
* **Şifreli PIN Kurulumu ve Yönetici `Master PIN`**: Varsayılan PIN yok (`1234` kaldırıldı); çift giriş doğrulaması, isteğe bağlı profil giriş kilidi, şifreli JSON yedekleme ve **`Main` Yönetici `Master PIN`** kurtarma.
* **Depolama Yöneticisi ve 10 Sistem Kısayolu**: Boyuta (`MB`) göre uygulama listesi ve doğrudan kaldırma; Wi-Fi, Ethernet, Ekran, Ses, Tarih/Saat, Geliştirici Seçenekleri, Sistem Ayarları, Uygulama Bilgisi ve **Launcher Manager (Yerel ADB)**.

> ⚠️ **Çocuk / Aile Koruma Modu Hakkında Önemli Not**: Başlatıcı içinden Aile Koruma Modundan çıkmak 4 haneli PIN'inizle korunur. Ancak, **Salsa TV Launcher** cihazın **Varsayılan Ana Ekran Uygulaması** olarak ayarlanmadıkça ve **Sistem Ayarları** (ile diğer başlatıcılar/tarayıcılar) PIN ile kilitlenmedikçe **tek başına bir başlatıcı bir çocuğun başka bir uygulama veya sistem `Ana Ekran` (`Home`) tuşu üzerinden çıkmasını engelleyemez**.

---

## 🌐 4 Entegre Canlı Pano

Üst Çubuktan veya Pano Ekran Koruyucusundan doğrudan erişin:
* **🌤️ Canlı Hava Durumu**: 3 aşamalı görünüm (animasyonlu hava sahneleri, 7 günlük tahmin, saatlik detaylar), şehir arama ve GPS algılama (`°C` / `°F`).
* **📰 Canlı Haber Merkezi**: 21 dilde 5 tekrarsız bölümde tam kart haber düzeni ve **Haber Sesli Okuyucu (TTS)**.
* **💹 Ekonomi Panosu**: Canlı piyasa göstergeleri, döviz kurları ve finansal endeksler.
* **🏆 9 Sporlu Canlı Spor Merkezi (365Scores)**: **Futbol**, **Basketbol**, **Tenis**, **Hentbol**, **Voleybol**, **Amerikan Futbolu**, **Buz Hokeyi**, **Beyzbol** ve **Ragbi** olmak üzere **9 temel spor** için canlı skorlar, puan durumları, istatistikler ve dinamik arena arka planları.

---

## 🛡️ Güvenlik ve İzin Şeffaflığı

Salsa TV Launcher **hiçbir analiz veya takip SDK'sı içermez** ve cihaz içi gizliliği önceliklendirir:
* **Varsayılan HTTPS (`network_security_config.xml`)**: Şifresiz HTTP trafiği genel olarak kapalıdır (`cleartextTrafficPermitted="false"`), yalnızca gereken eski hizmetler için dar istisnalar tanınır.
* **WebView Güvenli Tarama**: Tüm gömülü WebView'lerde Google Safe Browsing etkindir (`EnableSafeBrowsing=true`, `MetricsOptOut=true`).
* **Doğrulanmış OTA Güncellemeleri**: `AppUpdateManager`, kurulumdan önce **SHA-256** özetini (`version.json`), **paket adını** ve **APK imza sertifikasını** doğrular.
* **Geniş Depolama/Medya İzni Yok (`MANAGE_EXTERNAL_STORAGE` Yok, `READ_MEDIA_*` Yok)**: Android'in izinsiz **Photo Picker** ve **SAF** seçicileri ile uygulama içi indirme alanını (Android 10+ üzerinde `MediaStore` ile `Downloads` klasörüne yansıtılır) kullanır.

| İzin | Kullanım Nedeni |
| :--- | :--- |
| `INTERNET` ve `ACCESS_NETWORK_STATE` | IPTV yayınları, Hava/Haber/Ekonomi/Spor panoları, Mağaza kataloğu ve GitHub OTA güncellemeleri. |
| `ACCESS_COARSE_LOCATION` | Yerel Hava Durumu için isteğe bağlı yaklaşık konum (şehir düzeyinde, hassas GPS yok). |
| `RECORD_AUDIO` | İsteğe bağlı; yalnızca **Sesli Arama (`🎤`)** açıldığında kullanılır. |
| `REQUEST_INSTALL_PACKAGES` | Yalnızca **Downloader**, **Mağaza** veya **OTA Güncelleyici** üzerinden APK kurduğunuzda kullanılır. |
| `REQUEST_DELETE_PACKAGES` | Yalnızca **Uygulama Depolama Yöneticisi** içinden **Kaldır** dediğinizde kullanılır. |
| `FOREGROUND_SERVICE` ve `BIND_VPN_SERVICE` | Yalnızca yerel **AdGuard DNS / Aile Koruma Kalkanı** etkinleştirildiğinde DNS'i yönlendirmek için kullanılır. |
| `RECEIVE_BOOT_COMPLETED` | Başlatıcıyı çalıştırır ve cihaz açılışında isteğe bağlı DNS korumasını geri yükler. |

---

## 📱 Ekran Görüntüleri

<div align="center">

| Ana Ekran ve Ortam Işığı | 4K Duvar Kağıtları ve Fotoğraflar |
| :---: | :---: |
| ![Ana Ekran](docs/screenshots/home_screen.png) | ![Duvar Kağıtları](docs/screenshots/wallpaper_grid.png) |

| Entegre IPTV Oynatıcı | Mağaza (`Store`) |
| :---: | :---: |
| ![IPTV Oynatıcı](docs/screenshots/iptv_player.png) | ![Mağaza](docs/screenshots/store_screen.png) |

| Oyun Portalları | Downloader |
| :---: | :---: |
| ![Oyun Portalları](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| Ayarlar ve TV Kısayolları | Ekran Koruyucu Modları |
| :---: | :---: |
| ![Ayarlar ve TV Kısayolları](docs/screenshots/settings_screen.png) | ![Ekran Koruyucu Modları](docs/screenshots/screensaver_modes.jpg) |

| Haber Merkezi | Canlı Spor Merkezi |
| :---: | :---: |
| ![Haber Merkezi](docs/screenshots/news_center.png) | ![Canlı Spor Merkezi](docs/screenshots/sports_hub.png) |

| Ekonomi Panosu | Canlı Hava Durumu |
| :---: | :---: |
| ![Ekonomi Panosu](docs/screenshots/economic_dashboard.png) | ![Canlı Hava Durumu](docs/screenshots/weather_screen.png) |

| Evrensel ve Sesli Arama |
| :---: |
| ![Evrensel ve Sesli Arama](docs/screenshots/voice_search.png) |

| Deneyim Modunuzu Seçin (TV / Mobil) |
| :---: |
| ![Deneyim Modunuzu Seçin (TV / Mobil)](docs/screenshots/mode_selection.png) |

| Mobil Mod Ayarları | Mobil Modda Başlatıcı |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Mobil Mod Ayarları" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Mobil Modda Başlatıcı" /> |

</div>

---

## 📥 APK İndirme ve Kurulum

> ℹ️ **Platform Notu**: Salsa TV Launcher, **Android TV, Google TV ve TV Box'larda** (D-Pad kumanda ile) yerel olarak çalışır ve yerleşik **Mobil Mod** sayesinde **Android akıllı telefon ve tabletleri** destekler (dokunmatik sürükleyip sıralama, Dikey/Yatay/Otomatik yön, çerçevesiz telefon simgeleri ve dikeyde sabit alt dock / yatayda yan dock). Yerel ADB `Launcher Manager` ve kumanda kısayolları TV'ler içindir; telefonlarda varsayılan başlatıcı Android Ana Ekran Ayarları üzerinden seçilir.

### Seçenek 1: Doğrudan APK İndirme
Derlenmiş en son sürüm APK'sını doğrudan Android TV veya mobil cihazınıza indirin:

👉 **[En Son Salsa TV Launcher APK İndir](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **Harici Downloader Kısa Bağlantısı (AFTVnews Kodu `8829018`)**: **[https://aftv.news/8829018](https://aftv.news/8829018)** *(üçüncü taraf URL kısaltma bağlantısı)*

### Seçenek 2: ADB ile Kurulum
```bash
# Android TV IP adresinize bağlanın
adb connect <TV_IP_ADRESINIZ>:5555

# APK'yı yükleyin
adb install -r salsa-tv-launcher.apk
```

### Seçenek 3: Varsayılan Başlatıcı Olarak Ayarlama (Yerel ADB ile `Launcher Manager`)
1. **Ayarlar > Sistem ve TV Kısayolları** bölümünden **Launcher Manager**'ı seçin (telefonlarda Android Ana Ekran ayarlarını kullanın).
2. 3 adımlı TV sihirbazını izleyin: **Geliştirici Seçenekleri ve Ağ Hata Ayıklama**'yı açın, **Bağlan** ve **HOME Olarak Ayarla**'ya dokunun (güvenlik uyarısı ve tek tıkla geri yükleme dahil).

---

## 🎮 Uzaktan Kumanda Kısayolları

| Kumanda Tuşu | İşlev |
| :--- | :--- |
| **Yön Tuşları (D-Pad)** | Uygulamalar, kanallar ve ayarlar arasında hızlı gezinme. |
| **OK / Orta** | Seçili uygulamayı açar veya IPTV kanalını oynatır. |
| **Uzun Basma OK** | Yönetim menüsünü açar (Sırala, PIN Kilidi, Gizle, Oyunlar, Uygulama Bilgisi/Kaldır). |
| **Rakam Tuşları (`0–9`)** | **Hızlı Kanal Geçişi**: Ana ekrandan, kanal listesinden veya oynatıcıdan kanal numarası girin (`OK` onayla, `Geri` düzenle). |
| **Menü (`☰` Üç Çizgi)** | Bağlama duyarlı: Ana ekranda **Ayarlar**, IPTV'de **IPTV Ayarları** (`INFO`/`GUIDE` OSD için) ve Web/Oyunlarda **Sanal Fare** açar. |
| **Ses / Asistan (`🎤`)** | Evrensel Sesli Arama'yı başlatır. |
| **Ayarlar Tuşu** | Tercihinize göre Hızlı Kontrol Merkezi'ni veya Ayarlar'ı açar. |
| **Geri Tuşu** | Önceki ekrana döner veya sistem masaüstüne çıkmadan Ana Ekranda kalır. |
| **Çift Dokunma (`Double-tap • 2×`)** | **Çocuk Modu Koruması**: Ayarlar, Menü (`☰`), Profiller, IPTV veya uzun `OK` basışında ilk basış 2sn uyarı gösterir; ikinci basış PIN penceresini açar. |

---

## 🛠️ Teknoloji Yığını

* **Dil**: [Kotlin](https://kotlinlang.org/)
* **Arayüz**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Mimari**: MVVM + Coroutines & StateFlow
* **Görsel Motoru**: [Coil](https://coil-kt.github.io/coil/)
* **Medya Oynatma**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 Destek ve İletişim

Salsa TV Launcher ücretsiz ve kullanışlı bir araçtır. Destek, sorular veya öneriler için 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com) adresinden bizimle iletişime geçin.

---

## 📄 Lisans ve Telif Hakkı

**© Osama Salsa** tarafından tasarlandı ve geliştirildi.  
Bu depo resmi derlenmiş APK sürümünü, çok dilli belgeleri, değişiklik günlüğünü, ekran görüntülerini ve doğrulanmış OTA bildirimlerini (`version.json`) barındırır.

<div align="center">
  <sub>Dünya çapında temiz, hızlı ve reklamsız bir başlatıcı deneyimi için ❤️ ile yapıldı.</sub>
</div>
