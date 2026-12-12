[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | [Türkçe](README_tr.md) | [Polski](README_pl.md) | **Nederlands** | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![Startscherm](docs/screenshots/home_nl.jpg)

![Kies uw ervaringsmodus - TV of Mobiel](docs/screenshots/mode_selection.png)

**Een moderne, aanpasbare, snelle en reclamevrije Android TV & Mobiele launcher en mediacentrum gebouwd met Jetpack Compose.**  
*De alles-in-één TV & Mobiele hub die apps, live IPTV, entertainmentportalen en infodashboards samenbrengt.*

✅ **Compatibel met Android 8.0+ (Android TV, Google TV, TV-boxen en telefoons/tablets)**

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

## 🚀 Geïntegreerde Kernmodules

Veel smart-tv-interfaces staan vol reclamebanners, automatische videopreviews en gesponsorde rijen. **Salsa TV Launcher** is een reclamevrije launcher (geen advertenties vanuit de launcher zelf en geen analyse- of tracking-SDK's) die al uw dagelijkse functies bundelt:

1. **📺 Geïntegreerde IPTV & Favorietenrij**: Multi-playlist M3U / `XMLTV EPG`-speler met favorieten op het startscherm, numeriek zappen `0–9`, slim errorherstel (`Volgende zender` + 15s) en een geheime **3× `OK` verrassing** op de lege IPTV-kaart.
2. **🎥 Gelokaliseerde YouTube TV**: Volledige Leanback-ervaring (`YouTube TV`) in zowel TV-modus als Mobiele Modus met H.264 / `SurfaceView`-stabiliteit, slimme transparante zwevende **D-Pad + Terug**-overlay op mobiel (verbergt automatisch tijdens afspelen en houdt de onderste 15% vrij voor Skip Ad) en vertaalde namen in 21 talen.
3. **📥 Downloader**: Snelle APK- en bestandsdownloader in 21 talen met installatie in 1 klik en direct opslaan in `Downloads`.
4. **🛒 Live Store**: Dynamische online catalogus (geen vooraf opgeslagen lijsten) met **Webbrowsers**, **Sociale media**, spelers en tools in 9 categorieën.
5. **🕹️ 4 Directe Spelportalen**: HTML5-webgames met virtuele muis op **CrazyGames**, **Poki**, **Playhop** en **EasyGames** (`easy-games.io`), plus webbladwijzers (**TechnoBaldy**, **YouTube Kids TV**, **Google**, eigen sites) met HD-pictogrammen en automatisch IME-toetsenbord.
6. **🛡️ Systeembrede AdGuard DNS-schild**: Lokaal VPN-DNS-filter voor **Advertentie- & Trackerblokkering** of **PIN-beveiligde Gezinsmodus** *(externe websites, YouTube of spelportalen kunnen wel eigen advertenties van derden tonen)*.
7. **🎙️ Universeel Spraak- & Slim Zoeken (`🎤`)**: Zoekt tegelijk in geïnstalleerde apps, IPTV-zenders, Store en web/YouTube in 21 talen met typefouttolerantie.

---

## 🆕 Wat is nieuw (Laatste Versies)

### Versie 5.30
* 🎥 **YouTube TV in Mobiele Modus & Slimme zwevende D-Pad**: YouTube opent nu ook in Mobiele Modus de **YouTube TV**-interface met een transparante zwevende **D-Pad + Terug**-bediening rechtsonder die automatisch verdwijnt zodra een video of advertentie start, 10 seconden terugkeert bij aanraken van het bovenste deel en de onderste 15% volledig vrijhoudt om direct op **Advertentie overslaan (Skip Ad)** te tikken.
* 🛡️ **Toestemmingsvrije Photo Picker & Compacte APK (5,19 MB)**: Brede `READ_MEDIA_*`-rechten verwijderd en vervangen door Androids toestemmingsvrije **Photo Picker** en **SAF**, RTL-pijliconen gecorrigeerd en een schone compacte APK van 5,19 MB gebouwd.

### Versie 5.27
* 📱 **Uniforme mobiele iconen & 2×2 Info-kaarten in portretstand**: In Mobiele Modus worden alle pictogrammen als vierkante telefooniconen getoond zonder rechthoekige TV-banners, en toont de infokaart in portretstand de eerste 4 kaarten op 2 rijen zonder overlap.
* 🎛️ **Enkel venster voor Live UI in portretstand & Controlecentrum-verbeteringen**: In portretstand wordt het hoofdvenster van Live-instellingen automatisch verborgen zodra een subvenster opent, inclusief nette Bluetooth-uitlijning en juiste tabmarkering in Instellingen.

### Versie 5.26
* 📱 **Vaste portret-dock onderaan voor mobiel**: In portretstand wordt het Sneltoegangsdock een horizontale balk onderaan boven de systeemmarges, met slepen om te herschikken.
* 📐 **Adaptieve portretschermen & Mobiele Instellingen**: Volledige portretlay-outs voor **Instellingen** (onderste navigatiebalk), **Weer**, **Economie**, **Sport** en **Nieuws**; **Apps per rij** verplaatst naar **Mobiele Instellingen**.

> 📜 Bekijk het volledige versieoverzicht van **v3.1 t/m v5.30** in **[CHANGELOG.md](CHANGELOG.md)** en bij **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)**.

---

## 🏠 Startscherm, Aanpassing & Mobiele Modus

* **Schoon Startscherm (Clean Home Screen)**: Overzichtelijk onderste raster zonder overbodige Bewerk-knop (herschikken via **Lang indrukken `OK`** op TV of **slepen** in Mobiele Modus), rustige cursor en klok die krimpt bij `240dp` scrollen.
* **100% Plat Ontwerp zonder Schaduwen**: Strakke platte focusranden op alle schermen, kaarten en knoppen.
* **Lay-out, Glas & Kleuren**: Pas de bovenbalk aan (**Controlecentrum**, **Directe Instellingen** of **Beide**), knoplabels (standaard verborgen), **Startpositie apps** (6 niveaus, standaard `450`), **3–7 apps per rij**, glastransparantie (10%–100%), **Material You**, **8 profielkleuren** en **Live UI HUD**.
* **Klok, Datum & Begroeting in 21 Talen**: Volledige typografie (**Cairo**, **Playpen Sans Arabic** / **Comic Relief**), `12u/24u` met seconden en 3 groottes, 9 datumnotaties en persoonlijke begroetingen.
* **Mobiele Modus & Sneltoegangsdock**: Ook gebouwd voor Android-telefoons en tablets — zijwaarts veegdock in liggend (vaste onderbalk in staand), telefoon-apps zonder kader en touch-sortering.

---

## ⚡ Prestaties & Lichte Architectuur

* **Parallel Voorladen van Pictogrammen**: Pakketten, pictogrammen en banners worden parallel over meerdere CPU-kernen gedecodeerd bij opstarten.
* **GPU-versnelde 60fps-overgangen**: Hardwarematige `graphicsLayer`-animaties (110ms) en lichte radiale verlopen houden het scrollen soepel op elke TV-box.
* **Compacte APK (~5,2 MB)**: R8-optimalisatie en WebP-compressie zonder reclame- of trackingbibliotheken.

---

## 🌙 Slimme Screensaver & Slaapstand

* **Overdracht aan Systeem (`Uitgeschakeld`)**: Wist `FLAG_KEEP_SCREEN_ON` zodat de systeemscreensaver van Android TV normaal start.
* **Ingebouwde Slaapstand (`Ingeschakeld`)**: Standaard **10 minuten** (`2`, `5`, `10`, `15`, `30` min) met **Live Voorbeeld** en 5 modi:
  * **Klokmodus (8 Thema's)**: Klassiek Minimalistisch, **Smaragd Aurora met Reflectie**, **Tech Activiteitsringen** (RAM/Opslag/CPU), **Koninklijk Gouden Chronograaf** en **4 Kinder Kawaii-wekkers**.
  * **4K Achtergrond & Info**: 45°-hoekgradiënt met 4K-motieven of dynamische Aurora (9 paletten), tijd, datum en begroeting.
  * **Bioscoopvideo & Lokale USB (`m.youtube.com` / `Media3`)**: 5 videopresets, eigen YouTube-URL's met vertaalde titels of lokale/USB-video's via SAF.
  * **Fotodiashow (`Slideshow`)**: Eigen mappen/USB, foto's of 4K-sets met **Ken Burns / Zachte Zoom / Statisch**, 6 overgangen, 7 deeltjeseffecten (Sneeuw, Vuurvliegjes, Regen, Herfstbladeren, Sakura, Sterren, Bokeh), muziek/MP3 en nachtdimming.
  * **Infodashboards & Broadcast Tekst (12 Thema's)**: Automatisch wisselen tussen Weer / Nieuws / Economie / Sport of 12 geanimeerde tekstthema's met **Spraaklezer (TTS)** en rustige muziek.

---

## 🔒 Profielen, Kindermodus, Privacy & Systeemtools

* **Geïsoleerde Gebruikersprofielen**: Eigen voorkeuren per gebruiker (accentkleur, achtergrond, screensaver, taal, IPTV-lijsten/favorieten, weerlocatie, sportfavorieten en **Open / PIN-vergrendeld / Verborgen** voor **Apps, Games, Web, IPTV, Instellingen en Live UI**).
* **Kindermodus met Verplichte PIN (`4 Thema's`)**: **Regenboog Eenhoorn**, **Magische Tuin**, **Ruimteverkenner** en **Dino Jungle** (`1920×1080` via GitHub), **Dubbeltik (`2×`)** bescherming, geluidseffecten en vergrendelde **Gezins-DNS**.
* **Versleutelde PIN-codes & Admin `Master PIN`**: Geen standaard-PIN (`1234` verwijderd); dubbele invoer bij aanmaken, optionele profieltoegangslock, versleutelde JSON-back-up en **`Main` Admin `Master PIN`**.
* **App-opslagbeheer & 10 Systeemsnelkoppelingen**: Apps gesorteerd op grootte (`MB`) met direct verwijderen, plus Wi-Fi, Ethernet, Scherm, Geluid, Datum/Tijd, Ontwikkelaarsopties, Systeeminstellingen, App-info en **Launcher Manager (Lokaal ADB)**.

> ⚠️ **Belangrijke opmerking over Kinder- / Gezinsbeschermingsmodus**: Het verlaten van de Gezinsbescherming in de launcher is beveiligd met uw 4-cijferige PIN. **Een launcher alleen kan echter niet voorkomen dat een kind vertrekt via een andere geïnstalleerde app of de systeem-`Home`-knop**, tenzij **Salsa TV Launcher** is ingesteld als **Standaard Startscherm-app** en u ook **Systeeminstellingen** (en andere launchers/browsers) vergrendelt met een PIN.

---

## 🌐 4 Geïntegreerde Live Dashboards

Direct bereikbaar via de Bovenbalk of Dashboard Screensaver:
* **🌤️ Live Weer**: 3-staps weergave (geanimeerde weerscènes, 7-daagse verwachting, uurlijkse details), stadzoeken en GPS (`°C` / `°F`).
* **📰 Live Nieuws**: Volledige artikelkaarten in 5 secties en 21 talen met **Spraaklezer (TTS)**.
* **💹 Economisch Dashboard**: Financiële indexen, valuta's en marktindicatoren in realtime.
* **🏆 9-Sporten Live Hub (365Scores)**: Live standen, winkansen, ranglijsten, topspelers, nieuws en geanimeerde arena-achtergronden voor **9 kernsporten**: **Voetbal**, **Basketbal**, **Tennis**, **Handbal**, **Volleybal**, **American Football**, **IJshockey**, **Honkbal** en **Rugby**.

---

## 🛡️ Beveiliging & Transparantie van Rechten

Salsa TV Launcher bevat **geen analyse- of tracking-SDK's** en beschermt uw privacy lokaal:
* **Standaard HTTPS (`network_security_config.xml`)**: Onversleuteld HTTP-verkeer is globaal uitgeschakeld (`cleartextTrafficPermitted="false"`), behoudens strikte uitzonderingen voor oudere diensten.
* **WebView Safe Browsing**: Google Safe Browsing actief op alle WebViews (`EnableSafeBrowsing=true`, `MetricsOptOut=true`).
* **Geverifieerde OTA-updates**: `AppUpdateManager` controleert **SHA-256-hash** (`version.json`), **pakketnaam** en **APK-handtekeningcertificaat**.
* **Geen brede opslag-/mediarechten (`Geen MANAGE_EXTERNAL_STORAGE`, `Geen READ_MEDIA_*`)**: Gebruikt Androids toestemmingsvrije **Photo Picker** en **SAF**-kiezers plus app-gebonden downloads (gespiegeld naar `Downloads` via `MediaStore` op Android 10+).

| Machtiging | Waarom nodig |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | IPTV streamen, Weer/Nieuws/Economie/Sport, Store-catalogus en GitHub OTA-updates ophalen. |
| `ACCESS_COARSE_LOCATION` | Optionele globale locatie (stadsniveau, geen precieze GPS) voor lokaal weer. |
| `RECORD_AUDIO` | Optioneel; alleen gebruikt wanneer u **Spraakzoeken (`🎤`)** opent. |
| `REQUEST_INSTALL_PACKAGES` | Alleen wanneer u handmatig een APK installeert via **Downloader**, **Store** of **OTA Updater**. |
| `REQUEST_DELETE_PACKAGES` | Alleen wanneer u **Verwijderen** kiest in **App-opslagbeheer**. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Alleen wanneer u **AdGuard DNS / Gezinsbescherming** inschakelt om DNS lokaal te routeren. |
| `RECEIVE_BOOT_COMPLETED` | Start de launcher en herstelt het optionele DNS-schild bij opstarten. |

---

## 📱 Schermafbeeldingen

<div align="center">

| Startscherm & Omgevingslicht | 4K Achtergronden & Foto's |
| :---: | :---: |
| ![Startscherm](docs/screenshots/home_screen.png) | ![Achtergronden](docs/screenshots/wallpaper_grid.png) |

| Geïntegreerde IPTV-speler | Store |
| :---: | :---: |
| ![IPTV-speler](docs/screenshots/iptv_player.png) | ![Store](docs/screenshots/store_screen.png) |

| Spelportalen | Downloader |
| :---: | :---: |
| ![Spelportalen](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| Instellingen & TV-snelkoppelingen | Screensavermodi |
| :---: | :---: |
| ![Instellingen & TV-snelkoppelingen](docs/screenshots/settings_screen.png) | ![Screensavermodi](docs/screenshots/screensaver_modes.jpg) |

| Nieuwscentrum | Live Sporthub |
| :---: | :---: |
| ![Nieuwscentrum](docs/screenshots/news_center.png) | ![Live Sporthub](docs/screenshots/sports_hub.png) |

| Economisch Dashboard | Live Weer |
| :---: | :---: |
| ![Economisch Dashboard](docs/screenshots/economic_dashboard.png) | ![Live Weer](docs/screenshots/weather_screen.png) |

| Universeel & Spraakzoeken |
| :---: |
| ![Universeel & Spraakzoeken](docs/screenshots/voice_search.png) |

| Kies uw ervaringsmodus (TV / Mobiel) |
| :---: |
| ![Kies uw ervaringsmodus (TV / Mobiel)](docs/screenshots/mode_selection.png) |

| Mobiele Modus Instellingen | Launcher in Mobiele Modus |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Mobiele Modus Instellingen" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Launcher in Mobiele Modus" /> |

</div>

---

## 📥 APK Downloaden & Installeren

> ℹ️ **Platformopmerking**: Salsa TV Launcher draait native op **Android TV, Google TV en TV-boxen** (bediening met D-Pad-afstandsbediening) en ondersteunt **Android-smartphones en -tablets** via de ingebouwde **Mobiele Modus** (touch slepen-om-te-sorteren, Staand/Liggend/Auto, randloze telefooniconen en een vaste onderbalk in portret of zijdock in landschap). TV-tools zoals lokaal ADB `Launcher Manager` en afstandsbedieningssnelkoppelingen zijn bedoeld voor TV's; op telefoons stelt u de standaardlauncher in via Android Startinstellingen.

### Optie 1: Directe APK-download
Download de nieuwste gecompileerde release-APK rechtstreeks naar uw Android TV of telefoon:

👉 **[Download Nieuwste Salsa TV Launcher APK](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **Externe Downloader Korte Link (AFTVnews Code `8829018`)**: **[https://aftv.news/8829018](https://aftv.news/8829018)** *(externe URL-verkorter van derden)*

### Optie 2: Installatie via ADB
```bash
# Maak verbinding met het IP-adres van uw Android TV
adb connect <UW_TV_IP_ADRES>:5555

# Installeer de APK
adb install -r salsa-tv-launcher.apk
```

### Optie 3: Instellen als Standaard Launcher (`Launcher Manager` via Lokaal ADB)
1. Open **Instellingen > Systeem & TV-snelkoppelingen** en kies **Launcher Manager** (gebruik op telefoons de Android-startinstellingen).
2. Volg de 3-stappenwizard: schakel **Opties voor ontwikkelaars & Netwerkfoutopsporing** in, tik op **Verbinden** en **Instellen als HOME** (met veiligheidswaarschuwing en 1-klik herstel).

---

## 🎮 Snelkoppelingen Afstandsbediening

| Toets | Actie |
| :--- | :--- |
| **Pijltjestoetsen (D-Pad)** | Snelle navigatie tussen apps, zenders en instellingen. |
| **OK / Midden** | Opent de geselecteerde app of IPTV-zender. |
| **Lang Indrukken OK** | Opent het Beheermenu (Herschikken, PIN-slot, Verbergen, Games, App-info/Verwijderen). |
| **Cijfertoetsen (`0–9`)** | **Snel Zappen**: voer een zendernummer in vanaf Start, Zenderlijst of Speler (`OK` bevestigen, `Terug` aanpassen). |
| **Menu (`☰` Drie Lijnen)** | Contextgevoelig: opent **Instellingen** op Start, **IPTV-instellingen** in IPTV (`INFO`/`GUIDE` voor OSD) en **Virtuele Muis** in Web & Games. |
| **Spraak / Assistant (`🎤`)** | Opent Universeel Spraakzoeken. |
| **Instellingentoets** | Opent Snel Controlecentrum of Instellingen volgens uw voorkeur. |
| **Terugknop** | Keert terug of blijft veilig op het Startscherm. |
| **Dubbeltik (`Double-tap • 2×`)** | **Kindermodusbeveiliging**: 1e druk op Instellingen, Menu (`☰`), Profielen, IPTV of lang `OK` toont 2s melding; 2e druk opent PIN-venster. |

---

## 🛠️ Tech Stack

* **Taal**: [Kotlin](https://kotlinlang.org/)
* **UI-Framework**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Architectuur**: MVVM + Coroutines & StateFlow
* **Afbeeldingen**: [Coil](https://coil-kt.github.io/coil/)
* **Mediaweergave**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 Ondersteuning & Contact

Salsa TV Launcher is een gratis en handig hulpmiddel. Neem voor ondersteuning, vragen of suggesties contact met ons op via 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## 📄 Licentie & Auteursrecht

Ontworpen en ontwikkeld door **© Osama Salsa**.  
Deze repository bevat de officiële gecompileerde release-APK, meertalige documentatie, wijzigingslogboek, schermafbeeldingen en geverifieerde OTA-updatemanifesten (`version.json`).

<div align="center">
  <sub>Met ❤️ gemaakt voor een schone, snelle en reclamevrije launcherervaring wereldwijd.</sub>
</div>
