[English](README.md) | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | **Türkçe** | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa – TV Başlatıcı (v6.15)

**Dahili IPTV oynatıcı, medya merkezi ve Google TV desteği sunan, Android TV için reklamsız başlatıcı ve ana ekran. Android telefonlarda ve tabletlerde de çalışır.**

Kotlin ve Jetpack Compose ile geliştirildi. Android 8.0+ (Android TV, Google TV, TV kutuları ile akıllı telefon ve tabletler) ile uyumludur.

![Android TV'de Salsa TV Launcher ana ekranı](docs/screenshots/home_tr.jpg)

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

## Özellikler

Çoğu akıllı TV ana ekranı promosyon afişleri, otomatik video önizlemeleri ve sponsorlu satırlarla doludur. Salsa TV Launcher reklamsız bir başlatıcıdır: Kendi reklamlarını göstermez, analiz veya takip SDK'ları içermez. Günlük TV ve mobil araçlarınızı tek bir hafif merkezde birleştirir.

1. **Favorili IPTV Oynatıcı**: Birden çok M3U çalma listesi ve XMLTV EPG desteği, Ana Ekranda 1 tıkla favoriler, 0–9 sayısal kanal geçişi ve akıllı hata kurtarma (Sonraki Kanal ve 15 saniyelik otomatik yeniden deneme). Boş IPTV kartında üç kez OK tuşuna basmak gizli bir hediyeyi açar.
2. **YouTube TV (TV ve Mobil)**: Hem TV hem de Mobil Modda tam YouTube TV Leanback deneyimi; SurfaceView ve H.264 kararlılığı, şeffaf katmanlar ve 33 dilde başlıklar. Mobil Modda, sağ alttaki şeffaf D-Pad ve Geri katmanı oynatma sırasında gizlenerek alt %15'lik alanı Reklamı Atla ve kontroller için açık bırakır.
3. **İndirici (Downloader)**: 33 dilde yerelleştirilmiş hızlı APK ve dosya indirici (örneğin Downloader ve داونلودر); tek tıkla APK kurulumu ve İndirilenler klasörüne doğrudan kaydetme.
4. **Canlı Mağaza (Live Store)**: Sabit kodlanmış listeler içermeyen dinamik çevrimiçi uygulama kataloğu. 9 kategoride web tarayıcıları, sosyal medya, oynatıcılar ve yardımcı araçlar içerir.
5. **Dört Oyun Portalı ve Web Yer İmleri**: CrazyGames, Poki, Playhop ve EasyGames (easy-games.io) üzerinde sanal fare desteğiyle HTML5 web oyunları oynayın. Web yer imleri arasında TechnoBaldy, YouTube Kids TV, Google ve özel siteler yer alır; yüksek çözünürlüklü simgeler ve giriş alanlarında otomatik klavye açılışı sunar.
6. **AdGuard DNS Kalkanı**: İki moda sahip yerel VPN tabanlı DNS filtresi: Reklam ve Takipçi Engelleme ile PIN Korumalı Aile Modu. (Harici web siteleri, YouTube ve oyun portalları kendi üçüncü taraf reklamlarını göstermeye devam edebilir).
7. **Sesli Arama ve Akıllı Yaklaşık Arama**: Yüklü uygulamalar, IPTV kanalları, Mağaza kayıtları ve web/YouTube sorgularını 33 dilde yazım hatalarına toleranslı olarak aynı anda arar.
8. **Bildirimler, Hatırlatıcılar ve Google Takvim Merkezi**: Üst çubuktaki zil simgesinden açarak **Tam Ay**, **Tam Gün (24 saat)** ve **Yaklaşan Hatırlatıcılar** görünümlerine ulaşın. **Bağlı Alarm** veya **Yalnızca Etkinlik** seçeneğiyle etkinlik ekleyin/düzenleyin, her profil için ayrı Google Takvim hesabı (cihaz takvimi veya `.ics` akışı) eşitleyin, Google dini ve ulusal bayramlarını otomatik ekleyin ve silmeden gizleyin.

> v3.1'den v6.15'e kadar olan tüm sürüm geçmişini [CHANGELOG.md](CHANGELOG.md) dosyasında ve [GitHub Sürümleri](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases) sayfasında bulabilirsiniz.

### v6.15 Yenilikleri

En güncel kararlı sürüm: **v6.15** (Build 90 • `8,17 MB` kompakt APK • SHA-256 doğrulandı)

* **Mobil dock sürükle-bırak, GitHub duvar kağıtları ve Inputs (v6.15)**: Mobil Mod alt dock simgelerini **menü açmadan** uzun basıp sürükleyerek yeniden sıralama (profil bazlı kayıt, RTL/LTR); **202 duvar kağıdının** tamamı küçük resimler ve slayt gösterisinde başlık/yazar bilgisiyle GitHub'a taşındı; daha büyük mobil simgeler, 2 satırlı başlıklar ve yeni logo; Android TV simgeli yüzer **Inputs** menüsü ve Hristiyan 4K kategorisi eklendi.
* **Live UI ve anında kumanda tepkisi (v6.11)**: Live UI ayarlarında D-pad yönlendirmesi düzeltildi, yinelenen aurora döngüleri kaldırıldı, Çocuk Modu kapanma hatası giderildi ve çıkışta odak kilidi serbest bırakıldı.
* **Tüm uygulamada odak kurtarma (v6.09 & v6.11)**: Ayarlar, Hava Durumu, Ekonomi, Spor, Haberler, Uyarılar, Ağ, IPTV, Arama, Profiller veya Live UI'dan çıkınca odak doğrudan açılan simgeye döner; `PopupWindow` yerine dahili ipucu ve IPTV oynatıcı/alarm tuş sırası düzeltmesi eklendi.
* **Kısa menü adları ve Cairo fontu (v6.11)**: **33 dilde** daha kısa üst menü adları simgelerin hemen altına taşındı; Arapça ipuçları için **Cairo** yazı tipi kullanılıyor.
* **Kurulum Sihirbazı güncellemesi (v6.08–v6.11)**: Dinamik ana arka plan **%50 karartılmış**, yarı saydam bloklar **%80 görünürlükte** (`alpha = 0.80f`), daraltılmış dil seçici, gerektiğinde yatay modda Launcher Manager ve 2 sütunlu favori kanal seçici.
* **4K Slayt Arka Plan, RSS ve eşitleme (v6.08–v6.10)**: 15 dakikada bir yenilenen 4K slayt gösterisi, yumuşak geçişler, **%80** varsayılan arka plan görünürlüğü, çerçevesiz siyah kartlar (`0dp`, `%50`), **RSS/Atom haber kaynak yöneticisi**, Ekonomide `12H` mum grafiği, 15 dakikalık Google Takvim eşitleme, çevrimdışı açılış sesi ve Play Protect uyumluluğu.

---

## Ana Ekran ve Özelleştirme

* **Temiz Ana Ekran**: Alt ızgarada karmaşa yaratan bir düzenleme butonu bulunmaz. TV'de OK tuşuna uzun basarak veya Mobil Modda sürükleyerek uygulamaları yeniden sıralayın. TV imleci göze çarpmayacak şekilde park eder ve merkezi saat, satırlar 240dp kaydırıldığında kompakt bir üst çubuğa dönüşür.
* **Düz Görsel Tasarım**: Gölge veya bulanık haleler olmadan her ekranda, kartta, iletişim kutusunda ve düğmede düz kenarlıklar ve keskin odak vurguları.
* **Düzen, Cam ve Renk Kontrolleri**: Üst çubuk simgelerini seçin (Kontrol Merkezi, Doğrudan Ayarlar veya Her İkisi) ve üst menü etiketlerini gösterin veya gizleyin (varsayılan olarak gizlidir). Uygulamaların başlangıç konumunu (6 seviye, varsayılan 450), satır başına 3 ila 7 simge ve %10 ila %100 cam şeffaflığı olarak ayarlayın. Ayrıca: dinamik Material You renkleri, profil başına 8 vurgu tonu ve ana ekranda Canlı UI Ayarları HUD paneli.
* **Çok Dilli Saat, Tarih ve Selamlama**: Arapça için Cairo ve çocuklar için Playpen Sans Arabic / Comic Relief dahil 33 dilde tam arayüz ve tipografi. İsteğe bağlı saniyeli 12s veya 24s saat formatları ve 3 boyut. Uluslararası veya ABD tarih formatları ve saat başı değişen özel veya şiirsel selamlamalar.
* **Mobil Mod ve Hızlı Erişim Çekmecesi**: Televizyonların yanı sıra Android telefonlar ve tabletler için tasarlandı. Yatay modda dikey bir Hızlı Erişim Çekmecesini kaydırarak açın veya dikey modda sabit bir alt çubuk kullanın. Harici uygulamalar çerçevesiz simgelerle görünür ve doğrudan dokunmatik sıralamayı destekler.
* **Canlı Alt Haber Bandı (İsteğe Bağlı)**: Varsayılan olarak devre dışıdır ve Çocuk Modunda gizlidir. Ana ekranda uçtan uca akıcı bir bant göstermek için Live UI ayarlarından etkinleştirin. Renk kodlu Son Dakika Haberleri, Ekonomi (hisse senedi endeksleri, 4 forex ve yeşil/kırmızı trend oklarına sahip 4 kripto/metal ile ülke bayraklı ekonomik takvim olayları), Spor (futbol manşetleri ve kulüp armalarıyla lig başına son 3 maç) ve Hava Durumu (bülten ve mini simgelerle 5 günlük tahmin) arasında geçiş yapar. D-pad ve dokunmatik gezinme engellenmez.

---

## Performans

* **Hızlı Paralel Ön Yükleme**: Uygulama paketleri, simgeler ve afişler açılışta çok çekirdekli işlemcilerde eşzamanlı olarak çözülür, böylece başlatma gecikmesiz kalır.
* **60 fps Akıcı Geçişler**: Donanım tabanlı graphicsLayer odak geçişleri yalnızca 110 ms sürer ve hafif radyal gradyanlar temel seviye TV kutularında bile kaydırmayı pürüzsüz tutar.
* **Kompakt Boyut (yaklaşık ~8.17 MB)**: R8 kod küçültme, WebP afiş optimizasyonu ve kullanılmayan varlıkların kaldırılması kurulum boyutunu son derece küçük tutar. Uygulama arka planda hiçbir analiz veya takip hizmeti çalıştırmaz.

---

## Ekran Koruyucu ve Ortam Uyku Modu

* **Harici Sisteme Devretme (Devre Dışı)**: FLAG_KEEP_SCREEN_ON kilidini serbest bırakarak Android TV'nin sistem ekran koruyucusunun veya harici bir ortam uygulamasının devreye girmesini sağlar.
* **Dahili Ortam Uykusu (Etkin)**: Varsayılan zaman aşımı 10 dakikadır; 2, 5, 10, 15 ve 30 dakika seçenekleri ve anında Canlı Önizleme mevcuttur. Beş mod sunulur:
  * **Saat Modu (8 tema)**: Klasik Minimalist, Zümrüt Aurora Yansıması (aynı saat ve hava durumu hapları), Teknik Aktivite Halkaları (RAM, depolama ve CPU telemetrisi), Kraliyet Altın Kronografı (hareketli kollar, telemetri alt kadranları ve taç filigranı) ve Çocuk Modu arka planlarıyla eşleşen 4 sevimli kawaii çalar saat teması.
  * **4K Duvar Kağıtları ve Bilgi**: 45 derecelik köşe gradyanı; saat, tarih ve selamlama ile 4K doğa veya aurora arka planlarını (9 aurora paleti) gösterir.
  * **Sinematik Video ve Yerel USB Oynatma (m.youtube.com ve Media3)**: 5 ortam video ön ayarı, özel YouTube URL'leri veya kimlikleri, uygulama dilinde önbelleğe alınmış resmi YouTube başlıkları ve Storage Access Framework (SAF) üzerinden yerel veya USB video dosyaları.
  * **Fotoğraf Slayt Gösterisi**: Özel depolama veya USB klasörlerini, seçilen fotoğrafları veya 4K paketleri oynatır. Hareket seçenekleri: Ken Burns, yumuşak yakınlaştırma ve statik. 6 geçiş, 7 parçacık katmanı (kar, ateş böcekleri, yağmur, sonbahar yaprakları, sakura, yıldızlar, bokeh), arka plan müziği veya MP3 ve gece karartması.
  * **Akıllı Bilgi Panelleri ve Akan Metin (12 tema)**: Hava Durumu, Haberler, Ekonomi ve Spor panoları arasında otomatik geçiş yapar veya TTS sesli okuyucu ve sakin müzik parçaları eşliğinde 12 animasyonlu metin arka planı gösterir.

---

## Profiller, Çocuk Modu ve Gizlilik Kontrolleri

* **Çok Kullanıcılı Profiller**: Her kullanıcının vurgu rengi, duvar kağıdı, ekran koruyucu, dil, IPTV çalma listeleri ve favorileri, hava durumu şehri ve spor takımları için ayrı tercihleri vardır. Her profil ayrıca uygulamalar, oyunlar, web, IPTV, ayarlar ve Canlı UI için Açık, PIN Korumalı veya Gizli erişim belirler.
* **Zorunlu PIN'li Çocuk Modu**: Dört tema mevcuttur: Gökkuşağı Tekboynuz, Sihirli Bahçe, Uzay Kaşifi ve Dinozor Ormanı (GitHub'dan 1920×1080 temalar). Çift dokunma koruması (2×) kısıtlı düğmeleri korur, ses efektleri eğlencelidir ve AdGuard DNS aile koruması otomatik olarak kilitlenir.
* **PIN Kodları ve Yönetici Kurtarma**: Varsayılan PIN yoktur (eski 1234 kaldırılmıştır). PIN oluşturmak için iki kez girilmesi gerekir. İsteğe bağlı ayarlar arasında profil giriş kilidi, şifreli JSON yedekleme ve geri yükleme ile kurtarma için Ana Yönetici PIN'i yer alır.
* **Uygulama Depolama Yöneticisi ve 10 Sistem Kısayolu**: Kullanıcı uygulamalarını APK boyutuna (MB) göre sıralanmış olarak görüntüleyin, kullanılmayan uygulamaları kaldırın ve yerel ADB üzerinden Wi-Fi, Ethernet, Ekran, Ses, Tarih ve Saat, Geliştirici Seçenekleri, Sistem Ayarları, Uygulama Bilgisi, Depolama Yöneticisi ve Launcher Manager'ı açın.

> **Çocuk Modu ve Aile Koruması Hakkında Önemli Not**: Başlatıcı içindeki aile koruma modundan çıkmak 4 haneli PIN kodunuzu gerektirir. Ancak tek başına bir başlatıcı, çocuğun yüklü başka bir uygulama veya kumandanın Ana Ekran düğmesiyle çıkmasını engelleyemez. Bunu önlemek için Salsa TV Launcher'ı cihazın varsayılan Ana Ekran uygulaması olarak ayarlayın ve Sistem Ayarlarını da Uygulama Kilidi PIN koduyla kilitleyin.

---

## Entegre Canlı Bilgi Panoları

Bunları Üst Çubuktan veya Pano ekran koruyucusundan açabilirsiniz:

* **Canlı Hava Durumu**: Animasyonlu gökyüzüyle başlayan 4 aşamalı yatay görünüm; tahmin kartlarını görmek için yukarı kaydırın. Dikey mod, 7 günlük tahmin, saatlik veriler, doğrudan şehir arama ve GPS algılama içerir (°C veya °F).
* **Canlı Haber Merkezi**: 33 dilde 5 yinelenmeyen kategoride tam kartlı editoryal düzen, isteğe bağlı sesli haber okuyucu (TTS).
* **Ekonomi Panosu**: TV için temiz bir arayüzde gerçek zamanlı piyasa göstergeleri, döviz kurları ve finansal endeksler.
* **9 Branşlı Canlı Spor Merkezi (365Scores)**: Futbol, basketbol, tenis, hentbol, voleybol, Amerikan futbolu, buz hokeyi, beyzbol ve ragbi için canlı skorlar, kazanma olasılıkları, puan durumları, gol kralları, manşetler ve dinamik stadyum arka planları.
* **Bildirimler ve Google Takvim**: Üst çubuktan erişilen aylık, 24 saatlik günlük ve hatırlatıcı planlayıcı; bağlı alarmlar, profile özel Google Takvim eşitleme, otomatik tatiller ve silmeden gizleme sunar.

---

## Güvenlik ve İzinler

Salsa TV Launcher hiçbir analiz veya takip SDK'sı içermez ve cihaz üzerinde katı gizlilik kurallarına uyar:

* **Varsayılan Olarak HTTPS** (`network_security_config.xml`): Şifresiz HTTP trafiği genel olarak devre dışı bırakılmıştır (cleartextTrafficPermitted="false"); yalnızca eski yayınlar için kesin olarak sınırlandırılmış istisnalar hariçtir.
* **WebView Güvenli Tarama**: Gömülü WebView'larda telemetri devre dışı bırakılmış olarak Google Safe Browsing etkindir (EnableSafeBrowsing=true, MetricsOptOut=true).
* **Doğrulanmış OTA Güncellemeleri**: AppUpdateManager, version.json ve GitHub sürümlerini kontrol eder. Bir güncellemeyi yüklemeden önce SHA-256 doğrulama kodunu, paket adını ve eşleşen APK imza sertifikasını doğrular.
* **Geniş Kapsamlı Depolama veya Medya İzni Yok**: MANAGE_EXTERNAL_STORAGE veya READ_MEDIA_* izinlerini istemez. Duvar kağıtları, slayt gösterileri, videolar ve sesler Android'in izinsiz Photo Picker'ını ve Storage Access Framework'ünü (SAF) kullanır. İndirilenler Android 10+ üzerinde MediaStore aracılığıyla Downloads klasörüne kaydedilir.

| İzin | Neden Gereklidir |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | IPTV kanallarını akıtma, Hava Durumu, Haberler, Ekonomi ve Spor panolarını, Mağaza kataloğunu ve GitHub OTA güncellemelerini yükleme. |
| `ACCESS_COARSE_LOCATION` | Yerel hava durumu widget'ı ve panosu için şehir düzeyinde yaklaşık konum (isteğe bağlı). Kesintisiz GPS takibi yoktur. |
| `RECORD_AUDIO` | İsteğe bağlı. Yalnızca sesle uygulama, IPTV kanalı veya web araması yapmak için Sesli Arama'yı başlattığınızda kullanılır. |
| `REQUEST_INSTALL_PACKAGES` | Yalnızca İndirici, Mağaza veya güncelleyici üzerinden açıkça bir APK yüklediğinizde kullanılır. |
| `REQUEST_DELETE_PACKAGES` | Yalnızca Uygulama Depolama Yöneticisinde açıkça Kaldır'a dokunduğunuzda kullanılır. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Yalnızca DNS sorgularını harici sunucular olmadan AdGuard DNS'e yönlendiren yerel AdGuard DNS / Aile Korumasını etkinleştirdiğinizde kullanılır. |
| `RECEIVE_BOOT_COMPLETED` | Cihaz yeniden başlatıldıktan sonra başlatıcıyı çalıştırır ve isteğe bağlı DNS kalkanını geri yükler. |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `VIBRATE` | İsteğe bağlı. Yalnızca takvim etkinliklerine hatırlatma alarmı bağlandığında zamanında uyarı için kullanılır. |
| `READ_CALENDAR` & `WRITE_CALENDAR` | İsteğe bağlı. Yalnızca bir profil kendi Android Google Takvim hesabını bağladığında etkinlikleri eşitlemek veya eklemek için kullanılır. |

---

## Ekran Görüntüleri

<div align="center">

| Ana Ekran ve Ortam Işığı | 4K Duvar Kağıtları ve Fotoğraflar |
| :---: | :---: |
| ![Ortam ışığıyla Salsa TV Launcher ana ekranı](docs/screenshots/home_screen.png) | ![Salsa TV Launcher'da 4K duvar kağıdı ızgarası](docs/screenshots/wallpaper_grid.png) |

| Entegre IPTV Oynatıcı | Uygulama Mağazası |
| :---: | :---: |
| ![Salsa TV Launcher içindeki IPTV oynatıcı](docs/screenshots/iptv_player.png) | ![Salsa TV Launcher'da Mağaza ekranı](docs/screenshots/store_screen.png) |

| Oyun Portalları | İndirici (Downloader) |
| :---: | :---: |
| ![Salsa TV Launcher'da web oyun portalları](docs/screenshots/gaming_portals.png) | ![Salsa TV Launcher'da İndirici ekranı](docs/screenshots/mini_downloader.png) |

| Ayarlar ve TV Kısayolları | Ortam Ekran Koruyucuları |
| :---: | :---: |
| ![Ayarlar ve TV kısayolları ekranı](docs/screenshots/settings_screen.png) | ![Ortam ekran koruyucu modları](docs/screenshots/screensaver_modes.jpg) |

| Haber Merkezi | Canlı Spor Merkezi |
| :---: | :---: |
| ![Salsa TV Launcher'da canlı haber merkezi](docs/screenshots/news_center.png) | ![Android TV'de Canlı Spor Merkezi](docs/screenshots/sports_hub.png) |

| Ekonomi Panosu | Canlı Hava Durumu |
| :---: | :---: |
| ![Android TV'de ekonomi panosu](docs/screenshots/economic_dashboard.png) | ![Android TV'de canlı hava durumu ekranı](docs/screenshots/weather_screen.png) |

| Sesli ve Evrensel Arama |
| :---: |
| ![Salsa TV Launcher'da evrensel ve sesli arama](docs/screenshots/voice_search.png) |

| Canlı Alt Haber Bandı |
| :---: |
| ![Ana ekranın altındaki canlı haber bandı](docs/screenshots/home_news_ticker.png) |

| Mobil Mod Ayarları | Mobil Modda Başlatıcı |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Salsa TV Launcher'da Mobil Mod ayarları" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Telefonda Mobil Modda çalışan Salsa TV Launcher" /> |

</div>

---

## Kurulum

> **Platform Hakkında Not**: Salsa TV Launcher, D-pad uzaktan kumanda navigasyonuyla Android TV, Google TV ve TV kutularında yerel olarak çalışır. Ayrıca dokunmatik sürükle-bırak sıralama, dikey, yatay ve otomatik yönlendirme, çerçevesiz simgeler ve alt dock (dikey) veya kaydırılabilir hızlı erişim çubuğu (yatay) sunan Mobil Mod ile Android telefonları ve tabletleri de destekler. Yerel ADB Launcher Manager ve kumanda kısayolları gibi yalnızca TV'ye özel araçlar televizyonlar içindir. Telefon ve tabletlerde varsayılan başlatıcıyı standart Android Ana Sayfa ayarlarından belirleyin.

### Seçenek 1: Doğrudan APK İndirme

Android TV'nize veya mobil cihazınıza en son APK'yı indirin:

👉 **[En son Salsa TV Launcher APK'sını indirin](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Downloader kısa bağlantısı (AFTVnews kodu 8829018)**: [https://aftv.news/8829018](https://aftv.news/8829018) *(üçüncü taraf Downloader bağlantı kısaltıcısı)*

**SHA-256 Sağlama Toplamı (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### Seçenek 2: ADB ile Kurulum

```bash
# Android TV'nizin IP adresine bağlanın
adb connect <YOUR_TV_IP_ADDRESS>:5555

# APK'yı yükleyin
adb install -r salsa-tv-launcher.apk
```

### Seçenek 3: Varsayılan Ana Ekran Başlatıcısı Olarak Ayarlama

Harici bir bilgisayara ihtiyaç duymadan yerel ADB üzerinden yerleşik Launcher Manager aracını kullanın:

1. Salsa TV Launcher içinde Ayarlar > Sistem ve TV Kısayolları'nı açın ve Launcher Manager'ı seçin. Mobilde Android ayarlarında Varsayılan Başlatıcıyı Değiştir'i kullanın.
2. 3 adımlı TV sihirbazını izleyin: Geliştirici Seçeneklerini ve USB/Ağ Hata Ayıklamasını açın, Bağlan'a dokunun (TV'nizde «Her zaman izin ver»i onaylayın) ve ardından «Set as HOME»a dokunun.

Uygulama, fabrika başlatıcısını devre dışı bırakmadan önce bir güvenlik uyarısı görüntüler. İstediğiniz zaman tek dokunuşla orijinal başlatıcıyı geri yükleyebilirsiniz.

---

## Uzaktan Kumanda Kısayolları

| Kumanda Tuşu | Eylem |
| :--- | :--- |
| **D-pad yön tuşları** | Uygulamalar, kanallar ve ayarlar arasında hızlı ve akıcı gezinme. |
| **OK / D-pad merkezi** | Seçili uygulamayı açar veya IPTV kanalını oynatır. |
| **OK tuşuna uzun basma** | Uygulama ve kanal yönetim menüsünü açar: yeniden sıralama, PIN kilidi, gizleme, Oyunlara taşıma, uygulama bilgisi ve kaldırma. |
| **Sayı tuşları (0–9)** | Hızlı kanal geçişi: Ana ekrandan, kanal listesinden veya oynatıcıdan doğrudan kanal numarasına atlayın. Onaylamak için OK'e, düzeltmek için Geri'ye basın. |
| **Menü tuşu (☰)** | Bağlama duyarlı: Ana ekranda Ayarları, oynatıcıda IPTV Ayarlarını (INFO veya GUIDE oynatıcı katmanını açar) ve web portalları ile oyunlarda Sanal Fare Modunu açar. |
| **Ayar tuşu (KEYCODE_SETTINGS)** | Üst çubuk tercihinize bağlı olarak Hızlı Kontrol Merkezini açar veya doğrudan Ayarlara gider. |
| **Geri (Back)** | Önceki ekrana döner veya işletim sistemine çıkmadan Ana Ekranda kalır. |
| **Çift dokunma (2×)** | Çocuk Modu koruması: Ayarlar, Menü, Profiller, IPTV veya uzun OK tuşuna ilk basışta 2 saniyelik bir ipucu gösterilir. 2 saniye içinde ikinci basış PIN iletişim kutusunu açar. |

---

## Teknoloji Yığını

* **Programlama Dili**: [Kotlin](https://kotlinlang.org/)
* **Kullanıcı Arayüzü Çerçevesi**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Mimari**: Coroutines ve StateFlow ile MVVM
* **Görsel Yükleme**: [Coil](https://coil-kt.github.io/coil/)
* **Medya Oynatma**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## Destek ve İletişim

Salsa TV Launcher tamamen ücretsizdir. Destek, sorular veya önerileriniz için şu e-posta adresine yazabilirsiniz: [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## Lisans ve Telif Hakkı

Tasarım ve geliştirme: © Osama Salsa. Bu depo resmi derlenmiş yayın APK'sını, çok dilli belgeleri, değişiklik günlüğünü, ekran görüntülerini ve doğrulanmış OTA güncelleme bildirimlerini (version.json) barındırır.

## Sık Sorulan Sorular

### Salsa TV Launcher'ın en son sürümü nedir?
En son sürüm **v6.15** (Build 90, `8,17 MB` kompakt APK).

### Downloader ile nasıl kurulur?
Downloader uygulamasında **`8829018`** kodunu (veya `https://aftv.news/8829018`) girerek **v6.15** sürümünü kurabilirsiniz.

### Ücretsiz, reklamsız ve IPTV destekli mi?
Evet, ücretsiz ve reklamsızdır; M3U/XMLTV EPG ve **33 dil** destekler.

**Anahtar kelimeler**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `downloader-8829018`, `4k-slideshow-wallpaper`, `salsa-tv-launcher`

*Reklamsız Android TV, Google TV ve IPTV Başlatıcı — Son sürüm: v6.15 (8,17 MB).*

---
<div align="center">
  <sub>Dünya çapında temiz, hızlı ve reklamsız bir televizyon deneyimi için tasarlandı.</sub>
</div>
