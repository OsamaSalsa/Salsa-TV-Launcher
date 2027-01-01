[English](README.md) | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | **Filipino** | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa – TV Launcher (v6.15)

**Walang ad na Android TV launcher at home screen na may built-in na IPTV player, media center, at suporta sa Google TV. Gumagana rin sa mga Android phone at tablet.**

Binuo gamit ang Kotlin at Jetpack Compose. Tugma sa Android 8.0+ (Android TV, Google TV, TV boxes, at mga mobile phone/tablet).

![Home screen ng Salsa TV Launcher sa Android TV](docs/screenshots/home_fil.jpg)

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

## Mga Tampok

Karamihan sa mga home screen ng smart TV ay puno ng mga promotional banner, auto-preview ng video, at mga naka-sponsor na hanay. Ang Salsa TV Launcher ay isang launcher na walang ad: hindi ito nagpapakita ng sariling mga ad at walang kasamang analytics o tracking SDKs. Pinagsasama nito ang iyong pang-araw-araw na mga kagamitan sa TV at mobile sa isang magaan na hub.

1. **IPTV Player na may Mga Paborito**: Player na sumusuporta sa maramihang playlist ng M3U at gabay ng XMLTV EPG na may 1-click na mga paborito sa Home, numerong 0–9 na pagpapalit ng channel, at matalinong pagbawi sa error (Susunod na Channel at 15 segundong auto-retry). Ang pagpindot ng OK nang tatlong beses sa bakanteng IPTV card ay nagbubukas ng nakatagong regalo.
2. **YouTube TV (TV at Mobile)**: Buong karanasan sa YouTube TV Leanback sa parehong TV Mode at Mobile Mode, na may katatagan ng SurfaceView at H.264, transparent na overlays, at mga pamagat sa 33 wika. Sa Mobile Mode, ang transparent na D-Pad at Back sa ibabang kanan ay kusang nagtatago habang nagpe-play upang iwanang malinis ang ibabang 15% para sa Laktawan ang Ad at mga kontrol.
3. **Tagapag-download (Downloader)**: Mabilis na tagapag-download ng APK at file na naka-localize sa 33 wika (halimbawa Downloader at داونلودر), na may 1-click na pag-install ng APK at direktang pag-save sa Downloads.
4. **Live na Tindahan (Live Store)**: Online na katalogo ng app na walang naka-hardcode na mga listahan. Kabilang ang mga web browser, social media, mga player, at mga utility sa 9 na kategorya.
5. **Apat na Portal ng Laro at Mga Web Bookmark**: Maglaro ng mga HTML5 web game na may suporta sa virtual mouse sa CrazyGames, Poki, Playhop, at EasyGames (easy-games.io). Kasama sa mga web bookmark ang TechnoBaldy, YouTube Kids TV, Google, at mga pasadyang site, na may awtomatikong pagkuha ng icon at pagbubukas ng keyboard sa mga input field.
6. **Kalasag ng AdGuard DNS**: Lokal na VPN-based DNS filter na may dalawang mode: Pagharang sa Mga Ad at Tracker at Protektado ng PIN na Family Mode. (Ang mga panlabas na website, YouTube, at mga portal ng laro ay maaaring magpakita pa rin ng kanilang sariling mga third-party na ad).
7. **Paghahanap gamit ang Boses at Matalinong Fuzzy Search**: Sabay-sabay na naghahanap sa mga naka-install na app, channel ng IPTV, mga entry sa Store, at mga query sa web o YouTube sa 33 wika na may pagpaparaya sa maling baybay.
8. **Notifications, Reminders & Google Calendar Center**: Buksan mula sa bell icon sa Top Bar para sa view ng **Buong Buwan**, **Buong Araw (24h)**, at **Mga Paparating na Paalala**. Gumawa o mag-edit ng event na may **Naka-link na Alarm** o **Event Lang**, i-sync ang sariling Google Calendar ng bawat profile (device calendar o `.ics` link), awtomatikong magdagdag ng Google religious at national holidays, at magtago nang hindi binubura.

> Tingnan ang buong kasaysayan ng bersyon mula v3.1 hanggang v6.15 sa [CHANGELOG.md](CHANGELOG.md) at sa [Mga Paglabas sa GitHub](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases).

### Mga Bago sa v6.15

Pinakabagong stable na bersyon: **v6.15** (Build 90 • `8.17 MB` compact APK • beripikadong SHA-256)

* **Pag-ayos ng mobile dock, wallpaper sa GitHub at Inputs (v6.15)**: Pindutin nang matagal at i-drag ang mga icon sa ibabang dock ng Mobile Mode **nang walang menu** (naka-save bawat profile, RTL/LTR); inilipat ang **202 wallpaper** sa GitHub na may thumbnail at pamagat/may-akda sa slideshow; mas malalaking mobile icon na may 2-linyang label at bagong logo; lumulutang na **Inputs** menu na may Android TV icon at kategoryang Kristiyano 4K.
* **Live UI fix at agarang tugon ng remote (v6.11)**: Inayos ang D-pad sa Live UI Settings, inalis ang dobleng aurora loop, pinigilan ang pagsasara sa Kids Mode, at binitawan ang focus pagkasara.
* **Buong app focus recovery (v6.09 & v6.11)**: Pagkalabas sa Settings, Weather, Economy, Sports, News, Alerts, Network, IPTV, Search, Profiles, o Live UI, babalik ang focus sa pinagmulang icon; built-in tooltips na walang `PopupWindow` at maayos na key handling sa IPTV player at alarm.
* **Maiikling label ng menu at Cairo font (v6.11)**: Mas maiikling pangalan sa top menu sa **33 wika** malapit sa ilalim ng icon, gamit ang **Cairo** para sa Arabic.
* **Setup Wizard update (v6.08–v6.11)**: Aktibong dynamic background na pinadilim ng **50%** at translucent blocks na **80% visible** (`alpha = 0.80f`), compact language picker, landscape-only Launcher Manager fallback, at 2-column favorite channels.
* **4K Slideshow, RSS manager at sync (v6.08–v6.10)**: 4K slideshow bawat 15 min na may smooth crossfade, **80%** wallpaper visibility, borderless black cards (`0dp`, `50%`), **RSS/Atom News Sources Manager**, `12H` candles, auto Google Calendar sync bawat 15 min, offline startup audio, at Play Protect hardening.

---

## Home Screen at Pagpapasadya

* **Malinis na Home Screen**: Ang ibabang grid ay walang magulong Edit button. Muling ayusin ang mga app gamit ang matagal na pagpindot sa OK sa TV o sa pamamagitan ng pag-drag sa Mobile Mode. Ang cursor ng TV ay maayos na pumarada at ang orasan ay lumiliit sa isang compact na top bar kapag nag-scroll nang lampas sa 240dp.
* **Patag na Visual Design**: Patag na mga border at malinaw na focus highlight sa bawat screen, card, dialog, at button, na walang drop shadow o malabong halo.
* **Mga Kontrol sa Layout, Salamin, at Kulay**: Pumili ng mga icon sa itaas na bar (Control Center, Direktang Mga Setting, o Pareho) at ipakita o itago ang mga label ng menu (nakatago bilang default). I-set ang posisyon ng pagsisimula ng apps (6 na antas, default 450), 3 hanggang 7 icon bawat hilera, at opacity ng salamin mula 10% hanggang 100%. Available din: dynamic na kulay ng Material You, 8 accent shade bawat profile, at Live UI HUD sa Home.
* **Multilingual na Orasan, Petsa, at Pagbati**: Kumpletong UI at typography sa 33 wika, kabilang ang Cairo para sa Arabic at Playpen Sans Arabic / Comic Relief para sa mga bata. Mga format ng orasan na 12h o 24h na may opsyonal na segundo at 3 sukat. Mga format ng petsa sa US o International, at mga pagbati na nagbabago bawat oras.
* **Mobile Mode at Quick Access Dock**: Binuo para sa mga Android phone at tablet kasama ng mga TV. I-swipe ang vertical na Quick Access Dock sa landscape o gumamit ng nakatakdang bottom dock sa portrait. Ang mga sideloaded app ay lumalabas na may frameless na icon at sumusuporta sa direktang pag-reorder sa pamamagitan ng touch.
* **Live na Ticker ng Balita sa Ibaba (Opsyonal)**: Naka-off bilang default at nakatago sa Kids Mode. I-on ito sa mga setting ng Live UI upang magpakita ng tuloy-tuloy na ticker sa Home. Nagpapakita ito ng Breaking News na may color-code, Ekonomiya (mga stock index, 4 forex at 4 crypto/metal na may berde at pulang arrow, at mga kaganapan sa kalendaryong pang-ekonomiya na may mga bandila), Palakasan (mga headline ng football at 3 pinakabagong laban bawat liga na may crest ng club), at Panahon (ulat at 5-araw na pagtataya na may mini icons). Ang pag-navigate gamit ang D-pad at touch ay nananatiling malaya.

---

## Pagganap

* **Mabilis na Parallel Preloading**: Ang mga package ng app, icon, at banner ay sabay-sabay na nade-decode sa mga multi-core CPU sa pagsisimula, kaya nananatiling mabilis ang pagtugon.
* **Makinis na 60fps Transitions**: Ang hardware graphicsLayer focus transition ay tumatagal lamang ng 110 ms, at ang magaang radial gradient ay nagpapanatili ng maayos na pag-scroll kahit sa mga basic na TV box.
* **Magaan na Build (humigit-kumulang ~8.17 MB)**: Ang pagpapaliit ng code gamit ang R8, pag-optimize ng WebP banner, at pag-aalis ng mga hindi ginagamit na asset ay nagpapanatiling napakaliit ng pag-install. Walang background analytics o tracking services.

---

## Screensaver at Ambient Sleep Mode

* **Panlabas na Handover (Naka-disable)**: Inilalabas ang FLAG_KEEP_SCREEN_ON upang ang screensaver ng system ng Android TV o isang panlabas na app ang mamahala.
* **Built-In Ambient Sleep (Naka-enable)**: Ang default na timeout ay 10 minuto, na may mga opsyon na 2, 5, 10, 15, at 30 minuto at agarang Live Preview. Limang mode ang available:
  * **Mode ng Orasan (8 tema)**: Classic Minimalist, Emerald Aurora Reflection (nakasalaming orasan at panahon), Tech Activity Rings (RAM, storage, at CPU telemetry), Royal Gold Chronograph (umaandar na mga kamay, sub-dial, at korona), at 4 na kawaii alarm theme na tumutugma sa Kids Mode.
  * **4K Wallpaper at Impormasyon**: Ang 45-degree corner gradient ay nagpapakita ng 4K kalikasan o aurora backdrop (9 aurora palettes) kasama ang orasan, petsa, at pagbati.
  * **Cinematic Video at Lokal na USB Playback (m.youtube.com at Media3)**: 5 ambient video preset, pasadyang YouTube URL o ID, naka-cache na opisyal na pamagat ng YouTube sa wika ng app, at mga lokal o USB video file sa pamamagitan ng Storage Access Framework (SAF).
  * **Slideshow ng Larawan**: Nagpe-play mula sa lokal na storage o USB folder, mga napiling larawan, o 4K pack. Mga opsyon sa paggalaw: Ken Burns, banayad na zoom, at static. 6 na transition, 7 particle overlay (niyebe, alitaptap, ulan, dahon ng taglagas, sakura, bituin, bokeh), background music o MP3, at panggabing pagdilim.
  * **Mga Matalinong Dashboard at Running Text (12 tema)**: Awtomatikong nagpapalipat-lipat sa mga dashboard ng Panahon, Balita, Ekonomiya, at Palakasan, o nagpapakita ng 12 animated na backdrop na may TTS Voice Reader at mga nakakarelaks na tugtog.

---

## Mga Profile, Kids Mode, at Privacy Control

* **Mga Profile ng Maramihang Gumagamit**: Bawat user ay may hiwalay na kagustuhan para sa accent color, wallpaper, screensaver, wika, mga playlist at paborito ng IPTV, lungsod ng panahon, at mga paboritong koponan. Ang bawat profile ay nagtatakda rin ng Bukas, Naka-lock sa PIN, o Nakatagong access para sa Apps, Laro, Web, IPTV, Mga Setting, at Live UI.
* **Kids Mode na may Mandatoryong PIN**: Apat na tema ang available: Rainbow Unicorn, Magic Garden, Space Explorer, at Dino Jungle (1920×1080 tema mula sa GitHub). Ang proteksyon ng double-tap (2×) ay nagpoprotekta sa mga restricted button, masaya ang mga sound effect, at ang AdGuard DNS family protection ay awtomatikong nagla-lock.
* **Mga PIN Code at Admin Recovery**: Walang default na PIN (ang lumang 1234 ay tinanggal na). Ang paggawa ng PIN ay nangangailangan ng dalawang beses na pag-type. Kasama sa mga opsyonal na setting ang profile entry lock, encrypted JSON backup at restore (may password o walang PIN), at Master PIN ng Admin para sa pagbawi.
* **App Storage Manager at 10 System Shortcut**: Tingnan ang mga app na nakaayos ayon sa laki ng APK (MB), mag-uninstall ng mga hindi ginagamit na app, at buksan ang Wi-Fi, Ethernet, Display, Tunog, Petsa at Oras, Developer Options, Mga Setting ng System, Impormasyon ng App, Storage Manager, at Launcher Manager sa pamamagitan ng lokal na ADB.

> **Mahalagang Paunawa Tungkol sa Kids Mode at Family Protection**: Ang paglabas sa family protection mode sa loob ng launcher ay nangangailangan ng iyong 4-digit na PIN. Gayunpaman, ang isang launcher lamang ay hindi makakapigil sa isang bata na lumabas sa pamamagitan ng isa pang naka-install na app o ng Home button ng remote. Upang maiwasan iyon, itakda ang Salsa TV Launcher bilang default na Home app ng device at i-lock din ang Mga Setting ng System gamit ang PIN ng lock ng app.

---

## Mga Pinagsamang Live Dashboard

Buksan ang mga ito mula sa Top Bar o mula sa screensaver ng dashboard:

* **Live na Panahon**: Isang 4-stage landscape reveal na nagsisimula sa animated na kalangitan; mag-swipe pataas upang ipakita ang mga forecast card. May kasamang portrait mode, 7-araw na pagtataya, data bawat oras, direktang paghahanap ng lungsod, at GPS detection, sa °C o °F.
* **Live News Center**: Full-card editorial layout sa 5 kategoryang walang duplicate sa 33 wika, na may opsyonal na News Voice Reader (TTS).
* **Dashboard ng Ekonomiya**: Mga real-time na indicator ng merkado, halaga ng palitan ng pera, at mga financial index sa isang maayos na layout ng TV.
* **Live Sports Hub para sa 9 na Palakasan (365Scores)**: Mga live score, probabilidad ng panalo, standings, top scorers, headline, at dynamic na arena background para sa Football, Basketball, Tennis, Handball, Volleyball, American Football, Ice Hockey, Baseball, at Rugby.
* **Notifications & Google Calendar**: Planner ng buwan, 24-oras na araw, at mga paalala mula sa Top Bar na may naka-link na alarm, sync bawat profile, awtomatikong holidays ng Google, at pagtatago nang hindi binubura.

---

## Seguridad at Mga Pahintulot

Ang Salsa TV Launcher ay walang anumang analytics o tracking SDK at sumusunod sa mahigpit na mga kasanayan sa privacy sa device mismo:

* **HTTPS Bilang Default** (`network_security_config.xml`): Ang hindi naka-encrypt na HTTP traffic ay naka-disable sa buong mundo (cleartextTrafficPermitted="false"), na may mahigpit na limitadong mga pagbubukod lamang kung kinakailangan para sa mga lumang stream.
* **Ligtas na Pagba-browse sa WebView**: Aktibo ang Google Safe Browsing sa mga naka-embed na WebView (EnableSafeBrowsing=true) na may opt-out sa pangongolekta ng sukatan (MetricsOptOut=true).
* **Mga Na-verify na Update sa OTA**: Sinusuri ng AppUpdateManager ang version.json at mga release sa GitHub. Bago mag-install ng update, bini-verify nito ang SHA-256 checksum, pangalan ng package, at tumutugmang certificate ng pagpirma ng APK.
* **Walang Malawak na Pahintulot sa Storage o Media**: Hindi humihingi ng MANAGE_EXTERNAL_STORAGE o READ_MEDIA_*. Ang mga wallpaper, slideshow, video, at audio ay gumagamit ng native na Android Photo Picker nang walang pahintulot at ng Storage Access Framework (SAF). Ang mga pag-download ay nai-save sa Downloads sa pamamagitan ng MediaStore sa Android 10+.

| Pahintulot | Bakit Ito Kinakailangan |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Pag-stream ng mga channel ng IPTV, pag-load ng mga dashboard ng Panahon, Balita, Ekonomiya, at Palakasan, katalogo ng Tindahan, at mga update sa OTA sa GitHub. |
| `ACCESS_COARSE_LOCATION` | Tinatayang lokasyon sa antas ng lungsod para sa lokal na widget ng panahon at dashboard (opsyonal). Walang patuloy na pagsubaybay sa GPS. |
| `RECORD_AUDIO` | Opsyonal. Ginagamit lamang kapag nagsisimula ng Voice Search upang maghanap ng mga app, channel ng IPTV, o mga query sa web gamit ang boses. |
| `REQUEST_INSTALL_PACKAGES` | Ginagamit lamang kapag tahasang nag-i-install ng APK sa pamamagitan ng Downloader, Tindahan, o updater. |
| `REQUEST_DELETE_PACKAGES` | Ginagamit lamang kapag tahasang pinindot ang I-uninstall sa App Storage Manager o Pamamahala ng App. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Ginagamit lamang kapag pinapagana ang lokal na AdGuard DNS / kalasag ng Proteksyon sa Pamilya, na nagruruta ng mga query sa DNS sa AdGuard DNS nang walang panlabas na server. |
| `RECEIVE_BOOT_COMPLETED` | Sinisimulan ang launcher at ibinabalik ang opsyonal na kalasag ng DNS pagkatapos mag-restart ang device. |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `VIBRATE` | Opsyonal. Ginagamit lang kapag nagkabit ka ng reminder alarm sa isang calendar event. |
| `READ_CALENDAR` & `WRITE_CALENDAR` | Opsyonal. Ginagamit lang kapag ikinonekta ng profile ang sarili nitong Android Google Calendar account. |

---

## Mga Screenshot

<div align="center">

| Home Screen at Ambient Glow | 4K Wallpaper at Pasadyang Mga Larawan |
| :---: | :---: |
| ![Home screen ng Salsa TV Launcher na may ambient glow](docs/screenshots/home_screen.png) | ![Grid ng 4K wallpaper sa Salsa TV Launcher](docs/screenshots/wallpaper_grid.png) |

| Pinagsamang IPTV Player | Tindahan ng App |
| :---: | :---: |
| ![IPTV player sa loob ng Salsa TV Launcher](docs/screenshots/iptv_player.png) | ![Screen ng Tindahan sa Salsa TV Launcher](docs/screenshots/store_screen.png) |

| Mga Portal ng Laro | Tagapag-download (Downloader) |
| :---: | :---: |
| ![Mga portal ng laro sa web sa Salsa TV Launcher](docs/screenshots/gaming_portals.png) | ![Screen ng Downloader sa Salsa TV Launcher](docs/screenshots/mini_downloader.png) |

| Mga Setting at Shortcut sa TV | Mga Ambient Screensaver |
| :---: | :---: |
| ![Screen ng mga setting at shortcut sa TV](docs/screenshots/settings_screen.png) | ![Mga mode ng ambient screensaver](docs/screenshots/screensaver_modes.jpg) |

| Sentro ng Balita | Live Sports Hub |
| :---: | :---: |
| ![Live news center sa Salsa TV Launcher](docs/screenshots/news_center.png) | ![Live sports hub sa Android TV](docs/screenshots/sports_hub.png) |

| Dashboard ng Ekonomiya | Live na Panahon |
| :---: | :---: |
| ![Dashboard ng ekonomiya sa Android TV](docs/screenshots/economic_dashboard.png) | ![Screen ng live na panahon sa Android TV](docs/screenshots/weather_screen.png) |

| Paghahanap gamit ang Boses at Universal |
| :---: |
| ![Universal at voice search sa Salsa TV Launcher](docs/screenshots/voice_search.png) |

| Live na Ticker ng Balita sa Ibaba |
| :---: |
| ![Live news ticker sa ibaba ng home screen](docs/screenshots/home_news_ticker.png) |

| Mga Setting ng Mobile Mode | Launcher sa Mobile Mode |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Mga setting ng Mobile Mode sa Salsa TV Launcher" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Salsa TV Launcher na tumatakbo sa Mobile Mode sa isang telepono" /> |

</div>

---

## Pag-install

> **Paunawa sa Platform**: Ang Salsa TV Launcher ay katutubong tumatakbo sa Android TV, Google TV, at mga TV box na may nabigasyon sa remote control gamit ang D-pad. Sinusuportahan din nito ang mga Android phone at tablet sa pamamagitan ng Mobile Mode, na nag-aalok ng touch drag-to-reorder, portrait, landscape, at auto orientation, mga icon ng app na walang frame, at bottom dock (portrait) o swipe-in quick access dock (landscape). Ang mga tool na para lamang sa TV tulad ng lokal na ADB Launcher Manager at mga shortcut sa remote ay para sa mga telebisyon. Sa mga telepono at tablet, itakda ang default na launcher sa karaniwang mga setting ng Android Home.

### Opsyon 1: Direktang Pag-download ng APK

I-download ang pinakabagong APK sa iyong Android TV o mobile device:

👉 **[I-download ang pinakabagong Salsa TV Launcher APK](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Maikling link ng Downloader (AFTVnews code 8829018)**: [https://aftv.news/8829018](https://aftv.news/8829018) *(third-party na tagapagpaikli ng link ng Downloader)*

**SHA-256 checksum (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### Opsyon 2: Pag-install sa pamamagitan ng ADB

```bash
# Kumonekta sa IP address ng iyong Android TV
adb connect <YOUR_TV_IP_ADDRESS>:5555

# I-install ang APK
adb install -r salsa-tv-launcher.apk
```

### Opsyon 3: Itakda bilang Default na Home Launcher

Gamitin ang built-in na tool na Launcher Manager sa pamamagitan ng lokal na ADB nang hindi nangangailangan ng panlabas na PC:

1. Buksan ang Mga Setting > Mga Shortcut sa System at TV sa Salsa TV Launcher at piliin ang Launcher Manager. Sa mobile, gamitin ang Itakda ang Default na Launcher sa mga setting ng Android.
2. Sundin ang 3-hakbang na wizard sa TV: paganahin ang Developer Options at USB/Network Debugging, i-tap ang Kumonekta (kumpirmahin ang «Palaging payagan» sa iyong TV), at pagkatapos ay i-tap ang «Set as HOME».

Nagpapakita ang app ng babala sa kaligtasan bago i-disable ang stock launcher ng pabrika. Maaari mong ibalik ang orihinal na launcher anumang oras sa isang pag-tap.

---

## Mga Shortcut sa Remote Control

| Pindutan sa Remote | Aksyon |
| :--- | :--- |
| **Mga arrow ng D-pad** | Mabilis at maayos na pag-navigate sa pagitan ng mga app, channel, at setting. |
| **OK / Gitna ng D-pad** | Binubuksan ang napiling app o pinapatugtog ang channel ng IPTV. |
| **Matagal na pindot sa OK** | Binubuksan ang menu ng pamamahala ng app at channel: muling ayusin, i-lock sa PIN, itago, ilipat sa Mga Laro, impormasyon ng app, at i-uninstall. |
| **Mga pindutan ng numero (0–9)** | Mabilis na pagpapalit ng channel: direktang tumalon sa numero ng channel ng IPTV mula sa Home, listahan ng channel, o player. Pindutin ang OK upang kumpirmahin o Bumalik upang iwasto. |
| **Pindutan ng Menu (☰)** | Kontekstuwal: binubuksan ang Mga Setting sa Home, Mga Setting ng IPTV sa player (kung saan binubuksan ng INFO o GUIDE ang overlay), at Virtual Mouse Mode sa mga web portal at laro. |
| **Pindutan ng mga setting (KEYCODE_SETTINGS)** | Binubuksan ang Quick Control Center o direktang pumupunta sa Mga Setting, depende sa iyong kagustuhan para sa itaas na bar. |
| **Bumalik (Back)** | Bumabalik sa nakaraang screen o nananatili sa Home nang hindi lumalabas sa operating system. |
| **Double-tap (2×)** | Proteksyon sa Kids Mode: ang unang pindot sa Mga Setting, Menu, Profile, IPTV, o matagal na OK ay nagpapakita ng 2-segundong paalala. Ang pangalawang pindot sa loob ng 2 segundo ay nagbubukas ng dialog ng PIN. |

---

## Teknolohiya na Ginamit

* **Wika ng Programa**: [Kotlin](https://kotlinlang.org/)
* **Framework ng UI**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Arkitektura**: MVVM na may Coroutines at StateFlow
* **Pag-load ng Larawan**: [Coil](https://coil-kt.github.io/coil/)
* **Pag-playback ng Media**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## Suporta at Pakikipag-ugnayan

Ang Salsa TV Launcher ay ganap na libre. Para sa tulong, mga tanong, o mungkahi, mag-email sa: [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## Lisensya at Karapatang-ari

Idinisenyo at binuo ni © Osama Salsa. Ang repositoryong ito ay naglalaman ng opisyal na release APK, multilingual na dokumentasyon, changelog, mga screenshot, at na-verify na OTA update manifest (version.json).

## Mga Madalas Itanong

### Ano ang pinakabagong bersyon ng Salsa TV Launcher?
Ang pinakabago ay **v6.15** (Build 90, `8.17 MB`).

### Paano i-install gamit ang Downloader?
Ilagay ang code **`8829018`** (o `https://aftv.news/8829018`) sa Downloader para makuha ang **v6.15**.

### Libre ba ito, walang ads, at may IPTV?
Oo, libre, walang sariling ads o tracker, may M3U/XMLTV EPG at **33 wika**.

**Mga keyword**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `downloader-8829018`, `4k-slideshow-wallpaper`, `salsa-tv-launcher`

*Ad-free Android TV, Google TV at IPTV Launcher — Pinakabagong bersyon: v6.15 (8.17 MB).*

---
<div align="center">
  <sub>Ginawa upang magbigay ng malinis, mabilis, at walang ad na karanasan sa TV sa buong mundo.</sub>
</div>
