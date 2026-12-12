[English](README.md) | [العربية](README_ar.md) | **Deutsch** | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | [Türkçe](README_tr.md) | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![Startbildschirm](docs/screenshots/home_de.jpg)

![Wählen Sie Ihren Modus - TV oder Mobilgerät](docs/screenshots/mode_selection.png)

**Ein moderner, anpassbarer, schneller und werbefreier Launcher & Medienzentrale für Android TV & Mobilgeräte, entwickelt mit Jetpack Compose.**  
*Die All-in-One-Lösung für TV & Mobilgeräte, die Apps, Live-IPTV, Unterhaltungsportale und Info-Dashboards vereint.*

✅ **Kompatibel mit Android 8.0+ (Android TV, Google TV, TV-Boxen sowie Smartphones & Tablets)**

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

## 🚀 Integrierte Kernmodule

Viele Smart-TV-Oberflächen sind mit Werbebannern, automatischen Videovorschauen und gesponserten Empfehlungen überladen. **Salsa TV Launcher** ist ein werbefreier Launcher (keine Werbung durch den Launcher selbst und keine Analyse- oder Tracking-SDKs), der alltägliche TV- und Mobilfunktionen in einer schlanken Zentrale bündelt:

1. **📺 Integriertes IPTV & Favoritenzeile**: Multi-Playlist-Player (M3U & `XMLTV EPG`) mit 1-Klick-Favoriten direkt auf dem Startbildschirm, Ziffernwahl (`0–9`), intelligenter Fehlerbehebung (`Nächster Sender` + 15s Auto-Wiederholung) und **3× `OK` Geschenk-Freischaltung** auf der leeren IPTV-Kachel.
2. **🎥 Lokalisiertes YouTube TV**: Vollständiges Leanback-Erlebnis (`YouTube TV`) im TV- und Mobile-Modus mit H.264 / `SurfaceView`-Stabilität, intelligentem transparenten **D-Pad + Zurück**-Overlay im Mobile-Modus (blendet bei Videowiedergabe automatisch aus, hält die unteren 15% für Skip Ad frei) und dynamischer Benennung in allen 21 Sprachen.
3. **📥 Downloader**: Schneller Datei- und APK-Downloader in allen 21 Sprachen mit 1-Klick-Paketinstallation und Speicherung in `Downloads`.
4. **🛒 Live Store**: Dynamischer Online-Katalog (ohne fest einprogrammierte App-Listen) mit **Webbrowsern**, **Social Media**, Playern und Tools in 9 Kategorien.
5. **🕹️ 4 Sofort-Spieleportale**: HTML5-Webspiele mit virtueller Maus auf **CrazyGames**, **Poki**, **Playhop** und **EasyGames** (`easy-games.io`) sowie Web-Lesezeichen (**TechnoBaldy**, **YouTube Kids TV**, **Google**, eigene Seiten) mit automatischer hochauflösender Icon-Erkennung und automatischer IME-Tastatur bei Eingabefeldern.
6. **🛡️ Systemweiter AdGuard DNS-Schutz**: Lokaler VPN-DNS-Filter für **Werbe- & Tracker-Blockierung** oder **PIN-geschützten Familienmodus** *(externe Webseiten, YouTube oder Spieleportale können eigene Drittanbieter-Werbung anzeigen)*.
7. **🎙️ Universelle Sprach- & Fuzzy-Suche (`🎤`)**: Durchsucht installierte Apps, IPTV-Sender, Store-Einträge sowie Web/YouTube gleichzeitig in allen 21 Schriftsystemen inklusive Tippfehler-Toleranz.

---

## 🆕 Neuigkeiten (Aktuelle Versionen)

### Version 5.30
* 🎥 **YouTube TV im Mobile-Modus & Intelligentes schwebendes D-Pad**: Öffnet **YouTube TV** nun auch im Mobile-Modus mit einem transparenten **D-Pad + Zurück**-Steuerkreuz unten rechts, das bei Video-/Werbungsstart automatisch verschwindet, bei Berührung des oberen Bereichs für 10 Sekunden erscheint und die unteren 15% für direktes Tippen auf **Überspringen (Skip Ad)** freihält.
* 🛡️ **Foto-Auswahl ohne Berechtigungen & Schlanker Build (5,19 MB)**: Breite `READ_MEDIA_*`-Berechtigungen wurden vollständig durch Androids **Photo Picker** und **SAF** ersetzt, RTL-Pfeilsymbole korrigiert und eine saubere, fehlerfreie 5,19-MB-Kompakt-APK erstellt.

### Version 5.27
* 📱 **Einheitliche Mobile-Icons & 2×2-Info-Karten im Hochformat**: Im Mobile-Modus werden alle Startbildschirm-Symbole als einheitliche quadratische Mobile-Icons ohne rechteckige TV-Banner dargestellt; Info-Karten zeigen im Hochformat die ersten 4 ausgewählten Karten in 2 Reihen ohne Überlappung und blenden obere Info-Pillen nach dem Verkleinern der Uhr aus.
* 🎛️ **Einzelfenster-Live-Einstellungen im Hochformat & Kontrollzentrum-Optimierung**: Im Hochformat wird das Hauptfenster der Live-UI-Einstellungen automatisch ausgeblendet, sobald ein sekundäres Optionsfenster geöffnet wird; dazu gestapelte Bluetooth-Elemente auf schmalen Displays und präzise aktive Tab-Markierung in den Einstellungen.

### Version 5.26
* 📱 **Dauerhaftes Hochformat-Dock für Mobilgeräte**: Im Hochformat verwandelt sich das Schnellzugriffs-Dock in eine feste, abgesetzte horizontale Leiste unten oberhalb der Systemleisten — inklusive horizontalem Drag-and-Drop per langem Druck.
* 📐 **Adaptive Hochformat-Ansichten & Mobile-Einstellungen**: Vollständige Hochformat-Layouts für **Einstellungen** (untere Navigationsleiste), **Wetter**, **Wirtschaft**, **Sport-Hub** und **Nachrichten**; **Apps pro Reihe** wurde in **Mobile-Einstellungen** verschoben, sodass Handy-Optionen nur bei aktivem Mobile-Modus erscheinen.

> 📜 Die vollständige Versionshistorie von **v3.1 bis v5.30** findest du in **[CHANGELOG.md](CHANGELOG.md)** und unter **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)**.

---

## 🏠 Startbildschirm, Anpassung & Mobile-Modus

* **Aufgeräumter Startbildschirm (Clean Home Screen)**: Startet mit sauberem unterem App-Raster (ohne störenden Bearbeiten-Button unten; Sortierung über **Langes Drücken von `OK`** am TV oder **Drag-and-Drop** im Mobile-Modus), unaufdringlichem Fokus und einer großen Uhr, die beim Scrollen ab `240dp` automatisch schrumpft.
* **Flaches Design ohne Schatten**: Klare flache Rahmen und Fokus-Highlights auf allen Bildschirmen, Karten, Dialogen und Schaltflächen.
* **Layout-, Glas- & Farbsteuerung**: Anpassbare obere Leiste (**Kontrollzentrum**, **Direkte Einstellungen** oder **Beides**), optionale Beschriftungen (standardmäßig ausgeblendet), **Startposition der Apps** (6 Stufen, Standard `450`), **3–7 Apps pro Reihe**, Glas-Transparenz (10%–100%), **Material You**, **8 Profil-Akzentfarben** und **Live-UI-HUD**.
* **Uhr, Datum & Begrüßung in 21 Sprachen**: Vollständige Lokalisierung und Typografie (**Cairo**, **Playpen Sans Arabic** / **Comic Relief**), `12h/24h`-Format mit Sekunden & 3 Größen, 9 Datumsformate und persönliche/stündliche Begrüßungen.
* **Mobile-Modus & Schnellzugriffs-Dock**: Ideal für Smartphones & Tablets — seitliches Wisch-Dock im Querformat (festes unteres Dock im Hochformat), optionale Handy-Apps ohne rechteckigen TV-Rahmen und Touch-Neuanordnung.

---

## ⚡ Leistung & Kompakte Architektur

* **Paralleles Vorladen von Icons**: App-Pakete, Icons und Banner werden beim Start parallel auf mehreren CPU-Kernen geladen, um Verzögerungen zu vermeiden.
* **GPU-beschleunigte 60fps-Übergänge**: Schnelle `graphicsLayer`-Fokusanimationen (110ms) und leichte radiale Hintergründe sorgen auch auf einfacher TV-Hardware für flüssiges Scrollen.
* **Kompakte APK (~5,2 MB)**: R8-Code-Minimierung und WebP-Optimierung ohne eingebettete Werbe-, Analyse- oder Tracking-Bibliotheken.

---

## 🌙 Intelligenter Bildschirmschoner & Ruhemodus

* **System-Übergabe (`Deaktiviert`)**: Hebt `FLAG_KEEP_SCREEN_ON` auf, sodass der System-Bildschirmschoner Ihres Android TVs normal starten kann.
* **Integrierter Ruhemodus (`Aktiviert`)**: Standardmäßig nach **10 Minuten** (`2`, `5`, `10`, `15`, `30` Min.) mit sofortiger **Live-Vorschau** und 5 Modi:
  * **Uhrenmodus (8 Designs)**: Klassisch Minimalistisch, **Smaragd-Aurora mit Spiegelung** (echte Live-Spiegelung & Wetter-Pills), **Tech-Aktivitätsringe** (RAM/Speicher/CPU), **Königsgold-Chronograph** (laufende Zeiger, Live-Subdials & Kronen-Wasserzeichen) plus **4 Kawaii-Kinderwecker**.
  * **4K-Hintergrund & Info**: 45°-Eckenverlauf mit 4K-Motiven oder dynamischen Aurora-Farben (9 Paletten) samt Uhr, Datum und Begrüßung.
  * **Kinoreife Videos & Lokale/USB-Videos (`m.youtube.com` / `Media3`)**: 5 Video-Presets, eigene YouTube-URLs/IDs mit übersetzten Titeln oder lokale/USB-Videodateien per SAF.
  * **Foto-Diashow (`Slideshow`)**: Eigene Ordner, USB-Fotos oder 4K-Sammlungen mit **Ken Burns / Sanftem Zoom / Statisch**, 6 Übergängen, 7 Partikeleffekten (Schnee, Glühwürmchen, Regen, Herbstlaub, Sakura, Sterne, Bokeh), Musik/MP3 und Nachtabdunklung.
  * **Info-Dashboards & Broadcast-Text (12 Designs)**: Automatischer Wechsel zwischen Wetter / Nachrichten / Wirtschaft / Sport oder 12 animierte Text-Studio-Designs mit **Sprachausgabe (TTS)** und Hintergrundmusik.

---

## 🔒 Profile, Kindermodus, Datenschutz & Systemwerkzeuge

* **Mehrbenutzer-Profile & strikte Isolation**: Getrennte Einstellungen pro Profil (Akzentfarbe, Hintergrund, Bildschirmschoner, Sprache, IPTV-Listen & Favoriten, Wetterstadt/Einheit, Sportfavoriten sowie **Offen / PIN-gesperrt / Ausgeblendet** für **Apps, Spiele, Web, IPTV, Einstellungen und Live-UI**).
* **Kindermodus mit Pflicht-PIN (`4 Designs`)**: Bietet **Regenbogen-Einhorn**, **Zaubergarten**, **Weltraumforscher** und **Dino-Dschungel** (`1920×1080` über GitHub), **Doppeltipp-Schutz (`2×`)**, Soundeffekte und gesperrten **Familien-DNS-Schutz**.
* **Maskierte PIN-Einrichtung & Admin-`Master-PIN`**: Kein Standard-PIN (`1234` entfernt); doppelte Eingabe zur Bestätigung, optionaler **Profil-Eintrittsschutz**, passwortverschlüsseltes JSON-Backup und **`Main`-Admin-`Master-PIN`** zur Wiederherstellung.
* **App-Speichermanager & 10 System-Kurzbefehle**: Zeigt installierte Apps nach Größe (`MB`) mit direkter Deinstallation sowie Schnellzugriff auf WLAN, Ethernet, Display, Ton, Datum/Uhrzeit, Entwickleroptionen, Systemeinstellungen, App-Info, Speichermanager und **Launcher Manager (lokales ADB)**.

> ⚠️ **Wichtiger Hinweis zum Kinder-/Familienschutzmodus**: Das Verlassen des Familienschutzmodus innerhalb des Launchers ist durch Ihre 4-stellige PIN geschützt. **Ein Launcher allein kann jedoch nicht verhindern, dass ein Kind über eine andere installierte App oder die System-`Home`-Taste ausbricht**, sofern **Salsa TV Launcher** nicht als **Standard-Home-App** festgelegt ist und die **Systemeinstellungen** (sowie andere Launcher/Browser) zusätzlich per App-PIN gesperrt sind.

---

## 🌐 4 Integrierte Live-Dashboards

Direkt über die obere Leiste oder den Dashboard-Bildschirmschoner erreichbar:
* **🌤️ Live-Wetterzentrale**: 3-stufige Ansicht (animierte Wetterszenen, 7-Tage-Prognose, Stundendetails), direkte Stadtsuche und GPS-Erkennung (`°C` / `°F`).
* **📰 Live-Nachrichtenzentrale**: Großformatige Artikelkarten in 5 deduplizierten Kategorien und 21 Sprachen mit optionalem **Nachrichten-Vorleser (TTS)**.
* **💹 Wirtschafts-Dashboard**: Aktuelle Finanzindizes, Währungen und Marktindikatoren.
* **🏆 9-Sportarten-Live-Hub (365Scores)**: Live-Ergebnisse, Gewinnwahrscheinlichkeiten, Tabellen, Top-Spieler, Schlagzeilen und animierte Arenahintergründe für **9 Kernsportarten**: **Fußball**, **Basketball**, **Tennis**, **Handball**, **Volleyball**, **American Football**, **Eishockey**, **Baseball** und **Rugby**.

---

## 🛡️ Sicherheit & Berechtigungstransparenz

Salsa TV Launcher enthält **keine Analyse- oder Tracking-SDKs** und setzt konsequent auf geräteinterne Privatsphäre:
* **HTTPS als Standard (`network_security_config.xml`)**: Unverschlüsselter HTTP-Verkehr ist global deaktiviert (`cleartextTrafficPermitted="false"`), mit streng begrenzten Ausnahmen für alte Dienste ohne HTTPS.
* **WebView Safe Browsing**: Google Safe Browsing ist in allen WebViews aktiv (`EnableSafeBrowsing=true`, `MetricsOptOut=true`).
* **Verifizierte OTA-Updates**: `AppUpdateManager` prüft vor der Installation **SHA-256-Prüfsumme** (`version.json`), **Paketnamen** und **Signaturzertifikat**.
* **Keine breiten Speicher-/Medienberechtigungen (`Kein MANAGE_EXTERNAL_STORAGE`, `Kein READ_MEDIA_*`)**: Nutzt Androids berechtigungsfreien **Photo Picker** und **SAF**-Auswahldialoge sowie App-eigene Downloads (ab Android 10+ über `MediaStore` in `Downloads` gespiegelt).

| Berechtigung | Verwendungszweck |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Streaming von IPTV-Kanälen, Abruf von Wetter/Nachrichten/Wirtschaft/Sport, Store-Katalog und GitHub-OTA-Updates. |
| `ACCESS_COARSE_LOCATION` | Optionaler ungefährer Standort (Stadtebene, kein präzises GPS) für das Wetter-Widget & Dashboard. |
| `RECORD_AUDIO` | Optional; wird ausschließlich beim Öffnen der **Sprachsuche (`🎤`)** genutzt. |
| `REQUEST_INSTALL_PACKAGES` | Wird nur genutzt, wenn Sie aktiv eine APK über **Downloader**, **Store** oder **OTA-Updater** installieren. |
| `REQUEST_DELETE_PACKAGES` | Wird nur genutzt, wenn Sie im **App-Speichermanager** explizit **Deinstallieren** wählen. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Wird nur genutzt, wenn der lokale **AdGuard DNS / Familienschutz** aktiv ist, um DNS-Anfragen lokal ohne Fremdserver zu filtern. |
| `RECEIVE_BOOT_COMPLETED` | Startet den Launcher und stellt den optionalen DNS-Schutz beim Systemstart wieder her. |

---

## 📱 Screenshots

<div align="center">

| Startbildschirm & Umgebungslicht | 4K-Hintergründe & Eigene Fotos |
| :---: | :---: |
| ![Startbildschirm](docs/screenshots/home_screen.png) | ![Hintergründe](docs/screenshots/wallpaper_grid.png) |

| Integrierter IPTV-Player | Store |
| :---: | :---: |
| ![IPTV-Player](docs/screenshots/iptv_player.png) | ![Store](docs/screenshots/store_screen.png) |

| Spieleportale | Downloader |
| :---: | :---: |
| ![Spieleportale](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| Einstellungen & TV-Kurzbefehle | Bildschirmschoner-Modi |
| :---: | :---: |
| ![Einstellungen & TV-Kurzbefehle](docs/screenshots/settings_screen.png) | ![Bildschirmschoner-Modi](docs/screenshots/screensaver_modes.jpg) |

| Nachrichtenzentrale | Live-Sport-Hub |
| :---: | :---: |
| ![Nachrichtenzentrale](docs/screenshots/news_center.png) | ![Live-Sport-Hub](docs/screenshots/sports_hub.png) |

| Wirtschafts-Dashboard | Live-Wetter |
| :---: | :---: |
| ![Wirtschafts-Dashboard](docs/screenshots/economic_dashboard.png) | ![Live-Wetter](docs/screenshots/weather_screen.png) |

| Universelle & Sprachsuche |
| :---: |
| ![Universelle & Sprachsuche](docs/screenshots/voice_search.png) |

| Wählen Sie Ihren Modus (TV / Mobilgerät) |
| :---: |
| ![Wählen Sie Ihren Modus (TV / Mobilgerät)](docs/screenshots/mode_selection.png) |

| Mobile-Modus-Einstellungen | Launcher im Mobile-Modus |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Mobile-Modus-Einstellungen" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Launcher im Mobile-Modus" /> |

</div>

---

## 📥 APK-Download & Installation

> ℹ️ **Plattform-Hinweis**: Salsa TV Launcher läuft nativ auf **Android TV, Google TV und TV-Boxen** (Steuerung per D-Pad-Fernbedienung) und unterstützt **Android-Smartphones und -Tablets** über den integrierten **Mobile-Modus** (Touch-Sortierung per Ziehen, Hoch-/Quer-/Auto-Ausrichtung, rahmenlose Handy-Icons sowie festes unteres Dock im Hochformat bzw. seitliches Dock im Querformat). TV-spezifische Werkzeuge wie der lokale ADB-`Launcher Manager` und Fernbedienungskürzel sind auf TVs zugeschnitten, während Smartphones den Standard-Launcher über die regulären Android-Systemeinstellungen festlegen.

### Option 1: Direkter APK-Download
Laden Sie die aktuelle Release-APK direkt auf Ihr Android TV- oder Mobilgerät herunter:

👉 **[Aktuelle Salsa TV Launcher APK herunterladen](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **Externer Downloader-Kurzlink (AFTVnews-Code `8829018`)**: **[https://aftv.news/8829018](https://aftv.news/8829018)** *(externer URL-Kurzlink eines Drittanbieters)*

### Option 2: Installation über ADB
```bash
# Mit der IP-Adresse Ihres Android TV verbinden
adb connect <IHRE_TV_IP_ADRESSE>:5555

# APK installieren
adb install -r salsa-tv-launcher.apk
```

### Option 3: Als Standard-Launcher festlegen (`Launcher Manager` per lokalem ADB)
1. Öffnen Sie **Einstellungen > System & TV-Kurzbefehle** und wählen Sie **Launcher Manager** (oder nutzen Sie auf Smartphones die Android-Home-Einstellungen).
2. Folgen Sie dem 3-Schritte-Assistenten am TV: **Entwickleroptionen & Netzwerk-Debugging** aktivieren, **Verbinden** tippen und **Als HOME festlegen** wählen — inklusive Sicherheitswarnung vor dem Deaktivieren des Werk-Launchers und 1-Klick-Wiederherstellung.

---

## 🎮 Fernbedienungs-Kurzbefehle

| Taste | Aktion |
| :--- | :--- |
| **Steuerkreuz (D-Pad)** | Schnelle Navigation durch Apps, Kanäle und Einstellungen. |
| **OK / Mitte** | Ausgewählte App starten oder IPTV-Sender abspielen. |
| **OK gedrückt halten** | Öffnet das App-/Sender-Menü (Sortieren, PIN-Sperre, Ausblenden, Spiele-Kategorie, App-Info/Deinstallieren). |
| **Zifferntasten (`0–9`)** | **Schnelle Kanalwahl**: Kanalnummer direkt auf Startbildschirm, Kanal-Browser oder Player eingeben (`OK` bestätigen, `Zurück` korrigieren). |
| **Menü (`☰` Drei Linien)** | Kontextabhängig: öffnet **Einstellungen** auf Start, **IPTV-Einstellungen** in IPTV (`INFO`/`GUIDE` für Player-OSD) und **Virtuelle Maus** in Web-Portalen & Spielen. |
| **Sprache / Assistant (`🎤`)** | Öffnet die universelle Sprachsuche für Apps, Kanäle und Web. |
| **Einstellungen-Taste** | Öffnet das Kontrollzentrum oder direkt die Einstellungen (je nach Leisten-Einstellung). |
| **Zurück-Taste** | Kehrt zum vorherigen Bildschirm zurück oder bleibt sicher auf dem Startbildschirm. |
| **Doppeltipp (`Double-tap • 2×`)** | **Kindermodus-Schutz**: Beim 1. Druck auf Einstellungen, Menü (`☰`), Profile, IPTV oder langes `OK` erscheint ein 2s-Hinweis; der 2. Druck öffnet das PIN-Feld. |

---

## 🛠️ Tech-Stack

* **Programmiersprache**: [Kotlin](https://kotlinlang.org/)
* **UI-Framework**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Architektur**: MVVM + Coroutines & StateFlow
* **Bildverarbeitung**: [Coil](https://coil-kt.github.io/coil/)
* **Medienwiedergabe**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 Support & Kontakt

Salsa TV Launcher ist ein kostenloses und nützliches Tool. Für Support, Fragen oder Vorschläge kontaktieren Sie uns unter 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## 📄 Lizenz & Urheberrecht

Entworfen und entwickelt von **© Osama Salsa**.  
Dieses Repository enthält die offizielle kompilierte Release-APK, mehrsprachige Dokumentation, das Änderungsprotokoll, Screenshots und verifizierte OTA-Update-Manifeste (`version.json`).

<div align="center">
  <sub>Mit ❤️ gemacht für ein sauberes, schnelles und werbefreies Launcher-Erlebnis weltweit.</sub>
</div>
