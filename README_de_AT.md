[English](README.md) | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | **Deutsch (Österreich)** | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![Startbildschirm](docs/screenshots/home_de_at.jpg)

![Modus wählen - TV oder Mobilgerät](docs/screenshots/mode_selection.png)

**Ein moderner, anpassbarer, schneller und werbefreier Launcher & Medienzentrale für Android TV & Mobilgeräte, entwickelt mit Jetpack Compose.**  
*Die All-in-One-Lösung für TV & Mobilgeräte, die Apps, Live-IPTV, Unterhaltungsportale und Info-Dashboards vereint.*

✅ **Kompatibel mit Android 8.0+ (Android TV, Google TV, TV-Boxen sowie Smartphones & Tablets)**

[![Android](https://img.shields.io/badge/Platform-Android%20TV%20%26%20Mobile-green.svg?style=for-the-badge&logo=android)](https://developer.android.com/tv)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-5.35-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/OsamaSalsa/Salsa-TV-Launcher/total?style=for-the-badge&logo=github&label=Downloads&color=FF0055)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)
[![Clean & Fast](https://img.shields.io/badge/Performance-Fast%20%26%20Lightweight-FFD700.svg?style=for-the-badge&logo=speedtest)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Ad-Free](https://img.shields.io/badge/Launcher-Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)

---

</div>

## 🚀 Integrierte Kernmodule

Viele Smart-TV-Oberflächen sind mit Werbebannern, automatischen Videovorschauen und gesponserten Empfehlungen überladen. **Salsa TV Launcher** ist ein werbefreier Launcher (keine Werbung durch den Launcher selbst und keine Analyse- oder Tracking-SDKs), der alltägliche TV- und Mobilfunktionen in einer schlanken Zentrale bündelt:

1. **📺 Integriertes IPTV & Favoritenzeile**: Multi-Playlist-Player (M3U & `XMLTV EPG`) mit automatischer Sprachlisten- & EPG-Zuordnung, 1-Klick-Favoriten direkt am Startbildschirm, Ziffernwahl (`0–9`), intelligenter Fehlerbehebung (`Nächster Sender` + 15s Auto-Wiederholung) und **3× `OK` Geschenk-Freischaltung** auf der leeren IPTV-Kachel.
2. **🎥 Lokalisiertes YouTube TV**: Vollständiges Leanback-Erlebnis (`YouTube TV`) im TV- und Mobile-Modus mit H.264 / `SurfaceView`-Stabilität, transparentem **D-Pad + Zurück**-Overlay im Mobile-Modus (blendet bei Videowiedergabe automatisch aus, hält die unteren 15 % für Skip Ad frei) und Benennung in allen 32 Sprachen.
3. **📥 Downloader**: Schneller Datei- und APK-Downloader in allen 32 Sprachen mit 1-Klick-Paketinstallation und Speicherung in `Downloads`.
4. **🛒 Live Store**: Dynamischer Online-Katalog (ohne hartcodierte App-Listen) mit **Webbrowsern**, **Social Media**, Playern und Werkzeugen in 9 Kategorien.
5. **🕹️ 4 Sofort-Spieleportale**: HTML5-Webspiele mit virtueller Maus auf **CrazyGames**, **Poki**, **Playhop** und **EasyGames** (`easy-games.io`) sowie Web-Lesezeichen (**TechnoBaldy**, **YouTube Kids TV**, **Google**, eigene Seiten) mit automatischer hochauflösender Icon-Erkennung und automatischer IME-Tastatur bei Eingabefeldern.
6. **🛡️ Systemweiter AdGuard DNS-Schutz**: Lokaler VPN-DNS-Filter für **Werbe- & Tracker-Blockierung** oder **PIN-geschützten Familienmodus** *(externe Webseiten, YouTube oder Spieleportale können eigene Drittanbieter-Werbung anzeigen)*.
7. **🎙️ Universelle Sprach- & Fuzzy-Suche (`🎤`)**: Durchsucht installierte Apps, IPTV-Sender, Store-Einträge sowie Web/YouTube gleichzeitig in allen 32 Schriftsystemen inklusive Tippfehler-Toleranz.

---

> 📜 Die vollständige Versionshistorie von **v3.1 bis v5.35** findest du in **[CHANGELOG.md](CHANGELOG.md)** und unter **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)**.

---

## 🏠 Startbildschirm, Anpassung & Mobile-Modus

* **Aufgeräumter Startbildschirm (Clean Home Screen)**: Startet mit sauberem unterem App-Raster (ohne störende Bearbeiten-Taste unten; Sortierung über **Langes Drücken von `OK`** am TV oder **Drag-and-Drop** im Mobile-Modus), ruhigem Fokus und einer großen Uhr, die beim Scrollen ab `240dp` automatisch schrumpft.
* **100 % flaches Design ohne Schatten**: Klare flache Rahmen und Fokus-Highlights auf allen Bildschirmen, Karten, Dialogen und Schaltflächen.
* **Layout-, Glas- & Farbsteuerung**: Anpassbare obere Leiste (**Kontrollzentrum**, **Direkte Einstellungen** oder **Beides**), optionale Beschriftungen (standardmäßig ausgeblendet), **Startposition der Apps** (6 Stufen, Standard `450`), **3–7 Apps pro Reihe**, Glas-Transparenz (10 %–100 %), **Material You**, **8 Profil-Akzentfarben** und **Live-UI-HUD**.
* **Uhr, Datum & Begrüßung in 32 Sprachen**: Vollständige Lokalisierung und Typografie (**Cairo**, **Playpen Sans Arabic** / **Comic Relief**), `12h/24h`-Format mit Sekunden & 3 Größen, US-/internationale Datumsformate (inkl. Jänner-Monatsformate für Österreich) und persönliche/stündliche Begrüßungen.
* **Mobile-Modus & Schnellzugriffs-Dock**: Ideal für Smartphones & Tablets — seitliches Wisch-Dock im Querformat (festes unteres Dock im Hochformat), optionale Handy-Apps ohne TV-Rahmen und Touch-Neuanordnung.
* **Live-Bottom-Ticker am Startbildschirm (Live-UI-Einstellungen)**: Optionaler, randloser Ticker am unteren Rand (standardmäßig aus, im Kindermodus ausgeblendet), der durch **Eilmeldungen**, **Wirtschaft** (Indizes, Devisen, Krypto/Rohstoffe & Wirtschaftskalender), **Sport** und **Wetter** (Bericht + 5-Tage-Vorschau) wechselt.

---

## ⚡ Leistung & Kompakte Architektur

* **Paralleles Vorladen von Icons**: App-Pakete, Icons und Banner werden beim Start parallel auf mehreren CPU-Kernen geladen.
* **GPU-beschleunigte 60fps-Übergänge**: Schnelle `graphicsLayer`-Fokusanimationen (110ms) und leichte radiale Hintergründe sorgen auch auf einfacher TV-Hardware für flüssiges Scrollen.
* **Kompakte APK (~5,2 MB)**: R8-Code-Minimierung und WebP-Optimierung ohne eingebettete Werbe-, Analyse- oder Tracking-Bibliotheken.

---

## 🌙 Intelligenter Bildschirmschoner & Ruhemodus

* **System-Übergabe (`Deaktiviert`)**: Hebt `FLAG_KEEP_SCREEN_ON` auf, sodass der System-Bildschirmschoner Ihres Android TVs normal starten kann.
* **Integrierter Ruhemodus (`Aktiviert`)**: Standardmäßig nach **10 Minuten** (`2`, `5`, `10`, `15`, `30` Min.) mit sofortiger **Live-Vorschau** und 5 Modi:
  * **Uhrenmodus (8 Designs)**: Klassisch Minimalistisch, **Smaragd-Aurora mit Spiegelung**, **Tech-Aktivitätsringe** (RAM/Speicher/CPU), **Königsgold-Chronograph** plus **4 Kawaii-Kinderwecker**.
  * **4K-Hintergrund & Info**: 45°-Eckenverlauf mit 4K-Motiven oder dynamischen Aurora-Farben (9 Paletten) samt Uhr, Datum und Begrüßung.
  * **Kinoreife Videos & Lokale/USB-Videos (`m.youtube.com` / `Media3`)**: 5 Video-Presets, eigene YouTube-URLs/IDs mit übersetzten Titeln oder lokale/USB-Videodateien per SAF.
  * **Foto-Diashow (`Slideshow`)**: Eigene Ordner, USB-Fotos oder 4K-Sammlungen mit **Ken Burns / Sanftem Zoom / Statisch**, 6 Übergängen, 7 Partikeleffekten, Musik/MP3 und Nachtabdunklung.
  * **Info-Dashboards & Broadcast-Text (12 Designs)**: Automatischer Wechsel zwischen Wetter / Nachrichten / Wirtschaft / Sport oder 12 animierte Text-Studio-Designs mit **Sprachausgabe (TTS)** und Hintergrundmusik.

---

## 🔒 Profile, Kindermodus, Datenschutz & Systemwerkzeuge

* **Mehrbenutzer-Profile & strikte Isolation**: Getrennte Einstellungen pro Profil (Akzentfarbe, Hintergrund, Bildschirmschoner, Sprache, IPTV-Listen & Favoriten, Wetterstadt/Einheit, Sportfavoriten sowie **Offen / PIN-gesperrt / Ausgeblendet**).
* **Kindermodus mit Pflicht-PIN (`4 Designs`)**: **Regenbogen-Einhorn**, **Zaubergarten**, **Weltraumforscher** und **Dino-Dschungel**, **Doppeltipp-Schutz (`2×`)**, Soundeffekte und gesperrter **Familien-DNS-Schutz**.
* **Maskierte PIN-Einrichtung & Admin-`Master-PIN`**: Doppelte Bestätigung bei PIN-Erstellung, optionaler **Profil-Eintrittsschutz**, passwortverschlüsseltes JSON-Backup und **`Main`-Admin-`Master-PIN`** zur Wiederherstellung.
* **App-Speichermanager & 10 System-Kurzbefehle**: Zeigt installierte Apps nach Größe (`MB`) mit direkter Deinstallation sowie Schnellzugriff auf WLAN, Ethernet, Display, Ton, Datum/Uhrzeit, Entwickleroptionen, Systemeinstellungen, App-Info, Speichermanager und **Launcher Manager (lokales ADB)**.

---

## 🌐 4 Integrierte Live-Dashboards

Direkt über die obere Leiste oder den Dashboard-Bildschirmschoner erreichbar:
* **🌤️ Live-Wetterzentrale**: Progressive 4-stufige Querformat-Ansicht mit animiertem Himmel, 7-Tage-Prognose, Stundendetails, Stadtsuche und GPS-Erkennung (`°C` / `°F`).
* **📰 Live-Nachrichtenzentrale**: Großformatige Artikelkarten in 5 deduplizierten Kategorien und 32 Sprachen (inkl. österreichischer Nachrichtenquellen) mit optionalem **Nachrichten-Vorleser (TTS)**.
* **💹 Wirtschafts-Dashboard**: Aktuelle Finanzindizes, Währungen und Marktindikatoren.
* **🏆 9-Sportarten-Live-Hub (365Scores)**: Live-Ergebnisse, Gewinnwahrscheinlichkeiten, Tabellen, Top-Spieler, Schlagzeilen und integrierte IPTV-Sportsender für **9 Kernsportarten**: **Fußball**, **Basketball**, **Tennis**, **Handball**, **Volleyball**, **American Football**, **Eishockey**, **Baseball** und **Rugby**.

---

## 🛡️ Sicherheit & Berechtigungstransparenz

| Berechtigung | Verwendungszweck |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Streaming von IPTV-Sendern, Wetter-/Nachrichten-/Wirtschafts-/Sportdaten, Store-Katalog und GitHub OTA-Updates. |
| `ACCESS_COARSE_LOCATION` | Optionale ungefähre Standortbestimmung auf Stadtebene für die lokale Wetteranzeige. |
| `RECORD_AUDIO` | Optional; wird ausschließlich für die **Sprachsuche (`🎤`)** verwendet. |
| `REQUEST_INSTALL_PACKAGES` | Wird nur beim expliziten Installieren einer APK über **Downloader**, **Store** oder **OTA-Updater** verwendet. |
| `REQUEST_DELETE_PACKAGES` | Wird nur beim expliziten Deinstallieren einer App im **App-Speichermanager** verwendet. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Wird nur bei aktiviertem lokalen **AdGuard DNS / Familienschutz** verwendet. |
| `RECEIVE_BOOT_COMPLETED` | Startet den Launcher und stellt den optionalen DNS-Schutz beim Geräteneustart wieder her. |

---

## 📱 Screenshots

<div align="center">

| Startbildschirm & Ambient-Glow | 4K-Hintergründe & Eigene Fotos |
| :---: | :---: |
| ![Startbildschirm](docs/screenshots/home_screen.png) | ![Hintergründe](docs/screenshots/wallpaper_grid.png) |

| Integrierter IPTV-Player | Store |
| :---: | :---: |
| ![IPTV Player](docs/screenshots/iptv_player.png) | ![Store](docs/screenshots/store_screen.png) |

| Spieleportale | Downloader |
| :---: | :---: |
| ![Spieleportale](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| Einstellungen & TV-Kurzbefehle | Ambient-Bildschirmschoner |
| :---: | :---: |
| ![Einstellungen](docs/screenshots/settings_screen.png) | ![Bildschirmschoner](docs/screenshots/screensaver_modes.jpg) |

| Nachrichtenzentrale | Live-Sport-Hub |
| :---: | :---: |
| ![Nachrichtenzentrale](docs/screenshots/news_center.png) | ![Sport-Hub](docs/screenshots/sports_hub.png) |

| Wirtschafts-Dashboard | Live-Wetter |
| :---: | :---: |
| ![Wirtschafts-Dashboard](docs/screenshots/economic_dashboard.png) | ![Live-Wetter](docs/screenshots/weather_screen.png) |

| Universelle & Sprachsuche | Modus wählen (TV / Mobil) |
| :---: | :---: |
| ![Suche](docs/screenshots/voice_search.png) | ![Modus wählen](docs/screenshots/mode_selection.png) |

| Live-Ticker am Startbildschirm |
| :---: |
| ![Live-Ticker](docs/screenshots/home_news_ticker.png) |

| Mobile-Modus-Einstellungen | Launcher im Mobile-Modus |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Mobile-Modus-Einstellungen" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Launcher im Mobile-Modus" /> |

</div>

---

## 📥 APK-Download & Installation

👉 **[Aktuelle Salsa TV Launcher APK herunterladen](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **Externer Downloader-Kurzlink (AFTVnews-Code `8829018`)**: **[https://aftv.news/8829018](https://aftv.news/8829018)**

```bash
adb connect <YOUR_TV_IP_ADDRESS>:5555
adb install -r salsa-tv-launcher.apk
```

---

## 🛠️ Tech Stack

* **Sprache**: [Kotlin](https://kotlinlang.org/)
* **UI-Framework**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Architektur**: MVVM + Coroutines & StateFlow
* **Bild-Engine**: [Coil](https://coil-kt.github.io/coil/)
* **Medienwiedergabe**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 Support & Kontakt

Salsa TV Launcher ist kostenlos und nützlich. Kontakt: 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## 📄 Lizenz & Urheberrecht

Entworfen und entwickelt von **© Osama Salsa**.  
Dieses Repository enthält die offizielle Release-APK, mehrsprachige Dokumentation, Changelog, Screenshots und signierte OTA-Manifeste (`version.json`).

<div align="center">
  <sub>Mit ❤️ gemacht für ein klares, schnelles und werbefreies Launcher-Erlebnis weltweit.</sub>
</div>
