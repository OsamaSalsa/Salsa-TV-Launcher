[English](README.md) | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | **Deutsch** | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa – TV-Launcher (v6.15)

**Werbefreier Android TV-Launcher und Startbildschirm mit integriertem IPTV-Player, Mediencenter und Google TV-Unterstützung. Funktioniert auch auf Android-Smartphones und -Tablets.**

Entwickelt mit Kotlin und Jetpack Compose. Kompatibel mit Android 8.0+ (Android TV, Google TV, TV-Boxen sowie Smartphones und Tablets).

![Startbildschirm des Salsa TV-Launchers auf Android TV](docs/screenshots/home_de.jpg)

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

## Funktionen

Die meisten Smart-TV-Oberflächen sind überladen mit Werbebannern, automatischen Videovorschauen und gesponserten Zeilen. Salsa TV Launcher ist ein werbefreier Launcher: Er zeigt keine eigene Werbung an und enthält keinerlei Analyse- oder Tracking-SDKs. Er vereint Ihre täglichen TV- und Mobilwerkzeuge in einem einzigen leichten Hub.

1. **IPTV-Player mit Favoriten**: Player mit Unterstützung für mehrere M3U-Playlists und XMLTV EPG mit 1-Klick-Favoriten direkt auf dem Startbildschirm, numerischer Kanalwahl 0–9 und intelligenter Fehlerbehebung (Nächster Kanal plus automatischer Wiederholungsversuch nach 15 Sekunden). Dreimaliges Drücken von OK auf der leeren IPTV-Kachel schaltet ein verstecktes Geschenk frei.
2. **YouTube TV (TV und Mobil)**: Vollwertiges YouTube TV Leanback-Erlebnis im TV- und Mobilmodus mit SurfaceView- und H.264-Stabilität, transparenten Overlays und Titeln in 33 Sprachen. Im Mobilmodus wird ein transparentes D-Pad und eine Zurück-Schaltfläche unten rechts während der Wiedergabe ausgeblendet, sodass die unteren 15% für Werbung überspringen und Steuerelemente frei bleiben.
3. **Downloader**: Schneller APK- und Dateidownloader, lokalisiert in 33 Sprachen (z. B. Downloader und داونلودر), mit 1-Klick-APK-Installation und direktem Speichern im Ordner Downloads.
4. **Live-Store**: Dynamischer Online-App-Katalog ohne fest einprogrammierte statische Listen. Enthält Webbrowser, soziale Netzwerke, Player und Dienstprogramme in 9 Kategorien.
5. **Vier Spieleportale und Web-Lesezeichen**: Spielen Sie HTML5-Webspiele mit virtueller Mausunterstützung auf CrazyGames, Poki, Playhop und EasyGames (easy-games.io). Web-Lesezeichen umfassen TechnoBaldy, YouTube Kids TV, Google und benutzerdefinierte Websites mit automatischem Herunterladen hochauflösender Symbole und automatischer Tastaturaktivierung in Eingabefeldern.
6. **AdGuard DNS-Schutzschild**: Lokaler VPN-basierter DNS-Filter mit zwei Modi: Werbe- und Tracker-Blockierung sowie PIN-geschützter Familienmodus. (Externe Websites, YouTube und Spieleportale können weiterhin eigene Werbung von Drittanbietern anzeigen).
7. **Sprachsuche und intelligente Fuzzy-Suche**: Durchsucht gleichzeitig installierte Apps, IPTV-Kanäle, Store-Einträge und Web- oder YouTube-Suchanfragen in 33 Sprachen mit Tippfehlertoleranz.
8. **Benachrichtigungs-, Erinnerungs- & Google-Kalender-Zentrale**: Über das Glockensymbol in der oberen Leiste öffnen für **Monatsansicht**, **Ganztagesansicht (24 Std.)** und **Anstehende Erinnerungen**. Ereignisse mit **Verknüpftem Wecker** (genaue Benachrichtigung & Alarmbanner) oder **Nur Ereignis** erstellen/bearbeiten, pro Nutzerprofil ein eigenes Google-Kalender-Konto (Gerätekalender oder `.ics`-Feed) synchronisieren, religiöse und nationale Feiertage automatisch ergänzen und Einträge ohne Löschen ausblenden.

> Den vollständigen Versionsverlauf von v3.1 bis v6.15 finden Sie im [CHANGELOG.md](CHANGELOG.md) und in den [GitHub-Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases).

### Neu in v6.15

Neueste stabile Version: **v6.15** (Build 90 • kompakte APK `8,17 MB` • SHA-256 geprüft)

* **Mobiles Dock sortieren, GitHub-Hintergründe & Inputs (v6.15)**: Symbole im mobilen Bottom-Dock per langem Drücken und Ziehen **ohne Menü** direkt neu anordnen (profilbezogen gespeichert, RTL/LTR); alle **202 Hintergründe** mit Vorschaubildern und Titel-/Autor-Anzeige in der Diashow auf GitHub ausgelagert; größere mobile Symbole mit 2-zeiligen Titeln und neuem Logo; **Inputs** im schwebenden Menü mit Android-TV-Symbol sowie christliche 4K-Kategorie.
* **Live-UI-Fix & sofortige Fernbedienung (v6.11)**: D-Pad-Steuerung in den Live-UI-Einstellungen korrigiert, doppelte Aurora-Schleifen entfernt, versehentliches Schließen im Kindermodus verhindert und Fokus-Sperre beim Beenden aufgehoben.
* **App-weite Fokus-Wiederherstellung (v6.09 & v6.11)**: Nach dem Verlassen von Einstellungen, Wetter, Wirtschaft, Sport, Nachrichten, Alarmen, Netzwerk, IPTV, Suche, Profilen oder Live UI kehrt der Fokus direkt zum Ursprungs-Symbol zurück; integrierte Tooltips ohne `PopupWindow` und korrigierte Tastenreihenfolge im IPTV-Player und in Alarmen.
* **Kurze Menü-Labels & Cairo-Schrift (v6.11)**: Kürzere Top-Menü-Namen in **33 Sprachen**, direkt unter dem fokussierten Symbol positioniert, mit **Cairo** für arabische Tooltips.
* **Einrichtungsassistent (v6.08–v6.11)**: Aktiver dynamischer Hintergrund um **50 % abgedunkelt** mit durchscheinenden Blöcken bei **80 % Sichtbarkeit** (`alpha = 0.80f`), kompakte Sprachauswahl, Launcher Manager nur im Querformat bei Bedarf und 2-spaltige Favoritenauswahl.
* **4K-Diashow, RSS-Manager & Sync (v6.08–v6.10)**: 4K-Diashow alle 15 Min. mit sanftem Crossfade, **80 % Hintergrund-Sichtbarkeit**, rahmenlose schwarze Karten (`0dp`, `50 %`), **RSS/Atom-Quellenmanager**, `12H`-Kerzen in Wirtschaft, automatische Google-Calendar-Synchronisierung alle 15 Min., Offline-Startton und Play-Protect-Härtung.

---

## Startbildschirm und Personalisierung

* **Aufgeräumter Startbildschirm**: Das untere Raster enthält keine störende Bearbeiten-Schaltfläche. Ordnen Sie Apps durch langes Drücken von OK auf dem Fernseher oder durch Ziehen im Mobilmodus neu an. Der TV-Cursor parkt unaufdringlich und die große Uhr verkleinert sich zu einer kompakten oberen Leiste, sobald mehr als 240dp gescrollt wird.
* **Flaches visuelles Design**: Flache Rahmen und gestochen scharfe Fokus-Hervorhebungen auf jedem Bildschirm, jeder Karte, jedem Dialog und jedem Button, ganz ohne Schlagschatten oder weichgezeichnete Lichthöfe.
* **Layout-, Glas- und Farbsteuerung**: Wählen Sie die Symbole der oberen Leiste (Kontrollzentrum, Direkteinstellungen oder Beides) und blenden Sie Beschriftungen des oberen Menüs ein oder aus (standardmäßig ausgeblendet). Stellen Sie die Startposition von Apps ein (6 Stufen, Standard 450), 3 bis 7 Symbole pro Zeile und Glasopazität von 10% bis 100%. Ebenfalls verfügbar: dynamische Material You-Farben, 8 Akzenttöne pro Profil und ein Live-UI-Einstellungs-HUD direkt auf dem Startbildschirm.
* **Mehrsprachige Uhr, Datum und Begrüßung**: Vollständige Benutzeroberfläche und Typografie in 33 Sprachen, einschließlich Cairo für Arabisch und Playpen Sans Arabic / Comic Relief für Kinder. Uhrzeitformate in 12h oder 24h mit optionalen Sekunden und 3 Größen. Internationale oder US-Datumsformate und stündlich wechselnde Begrüßungen.
* **Mobilmodus und Schnellzugriffs-Dock**: Entwickelt für Android-Smartphones und -Tablets neben Fernsehgeräten. Wischen Sie im Querformat ein vertikales Schnellzugriffs-Dock ein oder nutzen Sie ein festes unteres Dock im Hochformat. Sideload- und Smartphone-Apps erscheinen mit rahmenlosen Symbolen und unterstützen direktes Sortieren per Touch.
* **Live-Nachrichtenticker am unteren Rand (optional)**: Standardmäßig deaktiviert und im Kindermodus ausgeblendet. Aktivieren Sie ihn in den Live-UI-Einstellungen für einen durchgehenden Ticker auf dem Startbildschirm. Er wechselt zwischen farbcodierten Eilmeldungen, Wirtschaft (Aktienindizes, 4 Devisenpaare und 4 Krypto/Metalle mit grünen und roten Trendpfeilen sowie Wirtschaftskalender-Ereignissen mit Länderflaggen), Sport (Fußballschlagzeilen und die letzten 3 Spiele pro Liga mit Vereinswappen) und Wetter (Bericht und 5-Tage-Vorhersage mit Mini-Symbolen). D-Pad- und Touch-Navigation bleiben völlig frei.

---

## Leistung

* **Schnelles paralleles Vorabladen**: App-Pakete, Symbole und Banner werden beim Start gleichzeitig auf mehreren CPU-Kernen dekodiert, sodass der Start reaktionsschnell bleibt.
* **Flüssige Übergänge mit 60 Bildern/s**: Hardwarebeschleunigte Fokus-Übergänge mit graphicsLayer dauern lediglich 110 ms, und leichte radiale Farbverläufe halten das Scrollen selbst auf Einsteiger-TV-Boxen flüssig.
* **Kompakte Dateigröße (ca. ~8.17 MB)**: R8-Code-Bereinigung, WebP-Banneroptimierung und der Verzicht auf ungenutzte Ressourcen halten die Installation extrem schlank. Die App führt im Hintergrund keine Analyse- oder Tracking-Dienste aus.

---

## Bildschirmschoner und Umgebungs-Ruhemodus

* **Externe Übergabe (deaktiviert)**: Gibt die Bildschirmsperre FLAG_KEEP_SCREEN_ON frei, damit der Android TV-Systembildschirmschoner oder eine externe Umgebungs-App übernimmt.
* **Integrierter Umgebungs-Ruhemodus (aktiviert)**: Das Standard-Timeout beträgt 10 Minuten mit Optionen von 2, 5, 10, 15 und 30 Minuten und einer sofortigen Live-Vorschau. Fünf Modi stehen bereit:
  * **Uhrmodus (8 Themen)**: Klassisch minimalistisch, Smaragd-Aurora-Reflexion (gespiegelte Uhr und Wetter-Pills), technische Aktivitätsringe (RAM-, Speicher- und CPU-Telemetrie), königlicher Gold-Chronograph (bewegliche Zeiger, Hilfszifferblätter und Kronen-Wasserzeichen) sowie 4 Kawaii-Weckerthemen abgestimmt auf den Kindermodus.
  * **4K-Hintergrundbilder und Info**: Ein 45-Grad-Eckgradient zeigt 4K-Natur- oder Aurora-Hintergründe (9 Aurora-Paletten) mit Uhr, Datum und Begrüßung.
  * **Kino-Video und lokale USB-Wiedergabe (m.youtube.com und Media3)**: 5 Umgebungs-Videovoreinstellungen, eigene YouTube-URLs oder -IDs, zwischengespeicherte offizielle YouTube-Titel in der App-Sprache sowie lokale oder USB-Videodateien über das Storage Access Framework (SAF).
  * **Foto-Diashow**: Spielt Ordner aus dem lokalen Speicher oder von USB, ausgewählte Bilder oder 4K-Pakete ab. Bewegungsoptionen: Ken Burns, sanfter Zoom und statisch. 6 Übergänge, 7 Partikel-Overlays (Schnee, Glühwürmchen, Regen, Herbstblätter, Sakura, Sterne, Bokeh), Hintergrundmusik oder MP3 und Nachtabdunklung.
  * **Intelligente Info-Dashboards und Lauftext (12 Themen)**: Wechselt automatisch zwischen Wetter-, Nachrichten-, Wirtschafts- und Sport-Dashboards oder zeigt 12 animierte Lauftext-Hintergründe mit TTS-Sprachausgabe und beruhigenden Musikstücken.

---

## Profile, Kindermodus und Datenschutzkontrollen

* **Mehrbenutzer-Profile**: Jeder Benutzer hat eigene Einstellungen für Akzentfarbe, Hintergrundbild, Bildschirmschoner, Sprache, IPTV-Playlists und -Favoriten, Wetterstadt und Sportfavoriten. Jedes Profil legt zudem fest, ob Apps, Spiele, Web, IPTV, Einstellungen und Live-UI offen, PIN-gesperrt oder ausgeblendet sind.
* **Kindermodus mit obligatorischer PIN**: Vier Themen stehen zur Verfügung: Regenbogen-Einhorn, Zaubergarten, Weltraumforscher und Dino-Dschungel (1920×1080 Themen von GitHub). Ein Doppel-Tipp-Schutz (2×) sichert geschützte Tasten, Soundeffekte sind spielerisch und AdGuard DNS aktiviert automatisch die Familienschutz-Sperre.
* **PIN-Codes und Administrator-Wiederherstellung**: Keine Standard-PIN (der alte Code 1234 wurde entfernt). Die PIN-Erstellung erfordert eine doppelte Eingabe. Optionale Einstellungen umfassen Profil-Eingangssperre, verschlüsseltes JSON-Backup und -Wiederherstellung (mit Passwortschutz oder PIN-Ausschluss) sowie eine Master-PIN für die Administrator-Wiederherstellung.
* **App-Speichermanager und 10 System-Verknüpfungen**: Anzeige von Benutzer-Apps sortiert nach APK-Größe (MB), Deinstallation ungenutzter Apps und Direktzugriff auf WLAN, Ethernet, Display, Ton, Datum und Uhrzeit, Entwickleroptionen, Systemeinstellungen, App-Info, Speicherverwaltung und Launcher Manager über lokales ADB.

> **Wichtiger Hinweis zu Kindermodus und Familienschutz**: Das Verlassen des Familienschutzmodus innerhalb des Launchers erfordert Ihre 4-stellige PIN. Ein Launcher allein kann jedoch nicht verhindern, dass ein Kind das System über eine andere installierte App oder die Home-Taste der Fernbedienung verlässt. Um dies zu verhindern, richten Sie Salsa TV Launcher als Standard-Home-App des Geräts ein und sperren Sie auch die Systemeinstellungen mit der App-Sperr-PIN.

---

## Integrierte Live-Dashboards

Öffnen Sie diese über die obere Leiste oder über den Dashboard-Bildschirmschoner:

* **Live-Wetter**: Eine 4-stufige Querformat-Ansicht beginnt mit animiertem Himmel; wischen Sie nach oben für Vorhersagekarten. Enthält Hochformat-Modus, 7-Tage-Vorhersage, stündliche Kennzahlen, direkte Stadtsuche und GPS-Erkennung, in °C oder °F.
* **Live-Nachrichtenzentrale**: Redaktionelles Vollkarten-Layout in 5 bereinigten Kategorien in 33 Sprachen, mit optionaler Sprachausgabe für Nachrichten (TTS).
* **Wirtschafts-Dashboard**: Echtzeit-Marktindikatoren, Währungskurse und Finanzindizes in einem sauberen TV-Layout.
* **Live-Sport-Hub für 9 Sportarten (365Scores)**: Live-Ergebnisse, Siegchancen, Tabellen, Torschützen, Schlagzeilen und dynamische Stadionhintergründe für Fußball, Basketball, Tennis, Handball, Volleyball, American Football, Eishockey, Baseball und Rugby.
* **Benachrichtigungen & Google Kalender**: Monats-, 24h-Tages- und Erinnerungsplaner über die obere Leiste mit verknüpften Alarmen, Profil-Synchronisierung, automatischen Feiertagen und Ausblenden ohne Löschen.

---

## Sicherheit und Berechtigungen

Salsa TV Launcher enthält keinerlei Analyse- oder Tracking-SDKs und folgt strengen Datenschutzprinzipien auf dem Gerät:

* **Standardmäßig HTTPS** (`network_security_config.xml`): Unverschlüsselter HTTP-Datenverkehr ist global deaktiviert (cleartextTrafficPermitted="false"), mit streng begrenzten Ausnahmen nur dort, wo es für ältere Streams zwingend erforderlich ist.
* **Sicheres Surfen in WebViews**: Google Safe Browsing ist in eingebetteten WebViews aktiv (EnableSafeBrowsing=true) mit Opt-out für Telemetrie (MetricsOptOut=true).
* **Verifizierte OTA-Updates**: Der AppUpdateManager prüft version.json und GitHub-Releases. Vor der Installation wird die SHA-256-Prüfsumme, der Paketname und das übereinstimmende APK-Signaturzertifikat verifiziert.
* **Keine weitreichenden Speicher- oder Medienberechtigungen**: Fragt weder MANAGE_EXTERNAL_STORAGE noch READ_MEDIA_* ab. Hintergrundbilder, Diashows, Videos und Audios nutzen den berechtigungsfreien Android Photo Picker und das Storage Access Framework (SAF). Downloads werden unter Android 10+ über MediaStore in Downloads gespeichert.

| Berechtigung | Wofür sie benötigt wird |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Streaming von IPTV-Kanälen, Laden von Wetter, Nachrichten, Wirtschaft und Sport, Store-Katalog und GitHub-OTA-Updates. |
| `ACCESS_COARSE_LOCATION` | Ungefähre Standortbestimmung auf Stadtebene für lokales Wetter-Widget und Dashboard (optional). Kein kontinuierliches GPS-Tracking. |
| `RECORD_AUDIO` | Optional. Wird nur bei der Sprachsuche verwendet, um Apps, IPTV-Kanäle oder Webanfragen per Sprache zu suchen. |
| `REQUEST_INSTALL_PACKAGES` | Wird nur verwendet, wenn Sie explizit ein APK über den Downloader, den Store oder den Updater installieren. |
| `REQUEST_DELETE_PACKAGES` | Wird nur verwendet, wenn Sie explizit in der App-Speicherverwaltung oder App-Verwaltung auf Deinstallieren tippen. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Wird nur beim Aktivieren des lokalen AdGuard DNS / Familienschutz-Schilds verwendet, der DNS-Abfragen ohne externe Server an AdGuard DNS leitet. |
| `RECEIVE_BOOT_COMPLETED` | Startet den Launcher und stellt den optionalen DNS-Schutz nach einem Geräteneustart wieder her. |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `VIBRATE` | Optional. Wird nur verwendet, wenn ein Termin mit einem Erinnerungsalarm verknüpft wird. |
| `READ_CALENDAR` & `WRITE_CALENDAR` | Optional. Wird nur verwendet, wenn ein Profil sein eigenes Android-Google-Kalenderkonto verknüpft. |

---

## Screenshots

<div align="center">

| Startbildschirm und Umgebungsleuchten | 4K-Hintergrundbilder und Fotos |
| :---: | :---: |
| ![Salsa TV Launcher Startbildschirm mit Umgebungsleuchten](docs/screenshots/home_screen.png) | ![Raster mit 4K-Hintergrundbildern in Salsa TV Launcher](docs/screenshots/wallpaper_grid.png) |

| Integrierter IPTV-Player | App-Store |
| :---: | :---: |
| ![IPTV-Player in Salsa TV Launcher](docs/screenshots/iptv_player.png) | ![Store-Bildschirm in Salsa TV Launcher](docs/screenshots/store_screen.png) |

| Spieleportale | Downloader |
| :---: | :---: |
| ![Web-Spieleportale in Salsa TV Launcher](docs/screenshots/gaming_portals.png) | ![Downloader-Bildschirm in Salsa TV Launcher](docs/screenshots/mini_downloader.png) |

| Einstellungen und TV-Verknüpfungen | Umgebungs-Bildschirmschoner |
| :---: | :---: |
| ![Bildschirm mit Einstellungen und TV-Verknüpfungen](docs/screenshots/settings_screen.png) | ![Modi des Umgebungs-Bildschirmschoners](docs/screenshots/screensaver_modes.jpg) |

| Nachrichtenzentrale | Live-Sport-Hub |
| :---: | :---: |
| ![Live-Nachrichtenzentrale in Salsa TV Launcher](docs/screenshots/news_center.png) | ![Live-Sport-Hub auf Android TV](docs/screenshots/sports_hub.png) |

| Wirtschafts-Dashboard | Live-Wetter |
| :---: | :---: |
| ![Wirtschafts-Dashboard auf Android TV](docs/screenshots/economic_dashboard.png) | ![Live-Wetterbildschirm auf Android TV](docs/screenshots/weather_screen.png) |

| Sprach- und Universalsuche |
| :---: |
| ![Universal- und Sprachsuche in Salsa TV Launcher](docs/screenshots/voice_search.png) |

| Live-Nachrichtenticker am unteren Rand |
| :---: |
| ![Live-Nachrichtenticker am unteren Rand des Startbildschirms](docs/screenshots/home_news_ticker.png) |

| Einstellungen für den Mobilmodus | Launcher im Mobilmodus |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Mobilmodus-Einstellungen in Salsa TV Launcher" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Salsa TV Launcher läuft im Mobilmodus auf einem Smartphone" /> |

</div>

---

## Installation

> **Plattformhinweis**: Salsa TV Launcher läuft nativ auf Android TV, Google TV und TV-Boxen mit D-Pad-Fernbedienungsnavigation. Er unterstützt auch Android-Smartphones und -Tablets über den Mobilmodus, der Touch-Sortierung per Drag & Drop, Hoch-, Quer- und Auto-Ausrichtung, rahmenlose Symbole und ein unteres Dock (Hochformat) oder ein seitliches Schnellzugriffs-Dock (Querformat) bietet. Reine TV-Tools wie der Launcher Manager über lokales ADB und Fernbedienungs-Shortcuts sind für TV-Geräte gedacht. Legen Sie auf Smartphones und Tablets den Standard-Launcher in den Android-Home-Einstellungen fest.

### Option 1: Direkter APK-Download

Laden Sie das neueste APK auf Ihr Android TV- oder Mobilgerät herunter:

👉 **[Das neueste Salsa TV Launcher APK herunterladen](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Downloader-Kurzlink (AFTVnews-Code 8829018)**: [https://aftv.news/8829018](https://aftv.news/8829018) *(Drittanbieter-Downloader-URL-Kürzungsdienst)*

**SHA-256-Prüfsumme (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### Option 2: Installation über ADB

```bash
# Verbinden Sie sich mit der IP-Adresse Ihres Android TV
adb connect <YOUR_TV_IP_ADDRESS>:5555

# Installieren Sie das APK
adb install -r salsa-tv-launcher.apk
```

### Option 3: Als Standard-Home-Launcher festlegen

Nutzen Sie das integrierte Tool Launcher Manager über lokales ADB ohne externen PC:

1. Öffnen Sie Einstellungen > System- & TV-Verknüpfungen in Salsa TV Launcher und wählen Sie Launcher Manager. Nutzen Sie auf dem Smartphone Standard-Launcher festlegen in den Android-Einstellungen.
2. Folgen Sie dem 3-Schritte-TV-Assistenten: Aktivieren Sie Entwickleroptionen und USB-/Netzwerk-Debugging, tippen Sie auf Verbinden (bestätigen Sie «Immer zulassen» auf Ihrem TV) und tippen Sie dann auf «Set as HOME».

Die App zeigt eine Sicherheitswarnung an, bevor sie den Werkslauncher deaktiviert. Sie können den Standard-Launcher jederzeit mit einem Fingertipp wiederherstellen.

---

## Fernbedienungs-Tastenkombinationen

| Fernbedienungstaste | Aktion |
| :--- | :--- |
| **D-Pad-Richtungstasten** | Schnelle Navigation zwischen Apps, Kanälen und Einstellungen. |
| **OK / D-Pad-Mitte** | Startet die ausgewählte App oder spielt einen IPTV-Kanal ab. |
| **Langes Drücken von OK** | Öffnet das App- und Kanalverwaltungsmenü: Neu anordnen, PIN-Sperre, Ausblenden, Zu Spielen verschieben, App-Info und Deinstallieren. |
| **Zifferntasten (0–9)** | Schnelle Kanalwahl: Springen Sie von Start, Kanalliste oder Player direkt zu einer Kanalnummer. Drücken Sie OK zum Bestätigen oder Zurück zum Korrigieren. |
| **Menütaste (☰)** | Kontextabhängig: Öffnet Einstellungen auf der Startseite, IPTV-Einstellungen im Player (wo INFO oder GUIDE das Player-Overlay umschaltet) und virtuellen Mausmodus in Webportalen und Spielen. |
| **Einstellungstaste (KEYCODE_SETTINGS)** | Öffnet das Schnellkontrollzentrum oder führt direkt zu den Einstellungen, je nach oberer Leisteneinstellung. |
| **Zurück (Back)** | Kehrt zum vorherigen Bildschirm zurück oder bleibt auf dem Startbildschirm ohne das System zu verlassen. |
| **Doppel-Tippen (2×)** | Kindermodus-Schutz: Der erste Druck auf Einstellungen, Menü, Profile, IPTV oder langes OK zeigt einen 2-Sekunden-Hinweis. Ein zweiter Druck innerhalb von 2 Sekunden öffnet den PIN-Dialog. |

---

## Technologie-Stack

* **Sprache**: [Kotlin](https://kotlinlang.org/)
* **UI-Framework**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Architektur**: MVVM mit Coroutines und StateFlow
* **Bildverarbeitung**: [Coil](https://coil-kt.github.io/coil/)
* **Medienwiedergabe**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## Support und Kontakt

Salsa TV Launcher ist kostenlos. Für Support, Fragen oder Anregungen schreiben Sie an: [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## Lizenz und Urheberrecht

Entworfen und entwickelt von © Osama Salsa. Dieses Repository enthält das offizielle Release-APK, mehrsprachige Dokumentation, Changelog, Screenshots und verifizierte OTA-Update-Manifeste (version.json).

## Häufige Fragen

### Was ist die neueste Version von Salsa TV Launcher?
Die aktuelle Version ist **v6.15** (Build 90, `8,17 MB` APK).

### Wie installiere ich per Downloader-Code?
Gib im Downloader-Tool den Code **`8829018`** (oder `https://aftv.news/8829018`) ein, um **v6.15** zu installieren.

### Ist der Launcher werbefrei und IPTV-fähig?
Ja, kostenlos, ohne eigene Werbung oder Tracker, mit M3U/XMLTV-EPG und **33 Sprachen**.

**Schlüsselwörter**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `downloader-8829018`, `4k-slideshow-wallpaper`, `salsa-tv-launcher`

*Werbefreier Android TV, Google TV & IPTV Launcher — Neueste Version: v6.15 (8,17 MB).*

---
<div align="center">
  <sub>Entwickelt für ein sauberes, schnelles und werbefreies TV-Erlebnis weltweit.</sub>
</div>
