[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | **Italiano** | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | [Türkçe](README_tr.md) | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![Schermata Home](docs/screenshots/home_it.jpg)

![Scegli la tua Modalità di Esperienza - TV o Mobile](docs/screenshots/mode_selection.png)

**Un launcher e media center moderno, personalizzabile, veloce e senza pubblicità per Android TV & Mobile realizzato con Jetpack Compose.**  
*La soluzione tutto-in-uno per TV e Mobile che riunisce app, IPTV dal vivo, portali web e dashboard informative.*

✅ **Compatibile con Android 8.0+ (Android TV, Google TV, TV Box e Smartphone/Tablet)**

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

## 🚀 Moduli Principali Integrati

Molte interfacce Smart TV sono piene di banner promozionali, anteprime video automatiche e contenuti sponsorizzati. **Salsa TV Launcher** è un launcher senza pubblicità (nessuna pubblicità dal launcher stesso e nessun SDK di analisi o tracciamento) che unisce TV e mobile in un unico hub leggero:

1. **📺 IPTV integrata & Riga Preferiti**: Player multi-playlist M3U / `XMLTV EPG` con preferiti in 1 clic nella Home, zapping numerico `0–9`, recupero errori (`Canale successivo` + 15s auto-riprova) e sblocco regalo **3× `OK`** sulla scheda IPTV vuota.
2. **🎥 YouTube TV localizzato**: Esperienza Leanback completa (`YouTube TV`) sia in Modalità TV che in Modalità Mobile con stabilità H.264 / `SurfaceView`, tastierino flottante trasparente **D-Pad + Indietro** su mobile (si nasconde durante la riproduzione e lascia libero il 15% inferiore per Skip Ad) e nomi tradotti in tutte le 21 lingue.
3. **📥 Downloader**: Downloader veloce per APK e file localizzato in 21 lingue con installazione APK in 1 clic e salvataggio in `Downloads`.
4. **🛒 Store dal vivo**: Catalogo online dinamico (nessuna lista statica precaricata) con **Browser Web**, **Social Media**, player e utility su 9 categorie.
5. **🕹️ 4 Portali di Giochi Istantanei**: Giochi HTML5 con mouse virtuale su **CrazyGames**, **Poki**, **Playhop** e **EasyGames** (`easy-games.io`), oltre ai segnalibri web (**TechnoBaldy**, **YouTube Kids TV**, **Google**, siti personalizzati) con icone HD automatiche e tastiera IME automatica nei campi di ricerca.
6. **🛡️ Scudo DNS AdGuard di Sistema**: Filtro DNS VPN locale per **Blocco Pubblicità e Tracker** o **Modalità Famiglia protetta da PIN** *(siti web esterni, YouTube o portali di gioco possono mostrare le proprie pubblicità di terze parti)*.
7. **🎙️ Ricerca Vocale Universale (`🎤`)**: Cerca simultaneamente tra app installate, canali IPTV, Store e ricerche web/YouTube nelle 21 lingue con tolleranza agli errori di battitura.

---

## 🆕 Novità (Ultime Versioni)

### Versione 5.30
* 🎥 **YouTube TV in Modalità Mobile & D-Pad flottante intelligente**: YouTube apre ora l'interfaccia **YouTube TV** anche in Modalità Mobile con un controllo flottante trasparente **D-Pad + Indietro** in basso a destra che si nasconde automaticamente all'avvio di video o pubblicità, riappare per 10 secondi toccando la parte superiore e lascia libero il 15% inferiore per toccare **Salta annuncio (Skip Ad)** senza ostacoli.
* 🛡️ **Photo Picker senza permessi & APK Compatto (5,19 MB)**: Rimossi i permessi estesi `READ_MEDIA_*` a favore di **Photo Picker** e **SAF** di Android senza permessi, corretto il mirroring delle frecce RTL e compilata una build compatta pulita da 5,19 MB.

### Versione 5.27
* 📱 **Icone mobili uniformi e Schede Info 2×2 in verticale**: In Modalità Mobile tutte le icone vengono mostrate come icone mobili quadrate senza banner TV rettangolari, mentre le schede info in verticale mostrano le prime 4 schede su 2 righe senza sovrapporsi alle icone e senza pillole superiori quando l'orologio si riduce.
* 🎛️ **Finestra singola Live UI in verticale e Centro di Controllo ottimizzato**: In verticale l'apertura di una finestra secondaria in Live UI nasconde automaticamente la finestra principale, con disposizione verticale del pannello Bluetooth ed evidenziazione precisa della scheda attiva nelle Impostazioni.

### Versione 5.26
* 📱 **Dock inferiore persistente in verticale su Mobile**: In orientamento verticale, la Dock di Accesso Rapido si trasforma in una barra orizzontale fissa in basso sopra le aree di sistema, con trascinamento orizzontale per riordinare.
* 📐 **Schermate verticali adattive & Impostazioni Mobile**: Layout verticale completo per **Impostazioni** (barra inferiore), **Meteo**, **Dashboard Economica**, **Hub Sportivo** e **Notizie**; l'opzione **App per riga** è stata spostata in **Impostazioni Mobile**.

> 📜 Consulta la cronologia completa dalla **v3.1 alla v5.30** in **[CHANGELOG.md](CHANGELOG.md)** e su **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)**.

---

## 🏠 Schermata Home, Personalizzazione & Modalità Mobile

* **Schermata Home Pulita (Clean Home Screen)**: Avvio con griglia inferiore ordinata senza pulsanti Modifica superflui (riordina con **Pressione Lunga `OK`** su TV o **trascinamento** in Modalità Mobile), cursore discreto e orologio che si riduce automaticamente oltre `240dp`.
* **Design 100% Piatto senza Ombre**: Bordi e indicatori di focus puliti su ogni schermata, scheda, finestra e pulsante.
* **Layout, Vetro & Colori**: Personalizza le icone in alto (**Centro di Controllo**, **Impostazioni Dirette**, o **Entrambe**), etichette superiori (nascoste di default), **Posizione iniziale app** (6 livelli, default `450`), **3–7 app per riga**, trasparenza (10%–100%), **Material You**, **8 colori per profilo** e **HUD Live UI**.
* **Orologio, Data & Saluti in 21 Lingue**: Tipografia completa (**Cairo**, **Playpen Sans Arabic** / **Comic Relief**), formati `12h/24h` con secondi e 3 dimensioni, 9 formati data e saluti orari o personalizzati.
* **Modalità Mobile & Dock di Accesso Rapido**: Pensata anche per smartphone e tablet Android — dock laterale in orizzontale (barra inferiore fissa in verticale), app mobile senza cornice e riordino touch.

---

## ⚡ Prestazioni & Architettura Leggera

* **Precaricamento Parallelo delle Icone**: Pacchetti, icone e banner vengono caricati in parallelo su più core CPU all'avvio.
* **Transizioni GPU a 60fps**: Animazioni di focus `graphicsLayer` da 110ms e gradienti radiali leggeri per uno scorrimento fluido su qualsiasi TV Box.
* **APK Compatto (~5,2 MB)**: Ottimizzazione R8 e banner WebP senza SDK pubblicitari o di telemetria.

---

## 🌙 Salvaschermo Intelligente & Modalità Riposo

* **Passaggio al Sistema (`Disabilitato`)**: Rilascia `FLAG_KEEP_SCREEN_ON` per lasciare agire liberamente il salvaschermo di sistema di Android TV.
* **Salvaschermo Integrato (`Abilitato`)**: Timeout predefinito di **10 minuti** (`2`, `5`, `10`, `15`, `30` min) con **Anteprima Live** e 5 modalità:
  * **Orologio (8 Temi)**: Classico Minimalista, **Aurora Smeraldo con Riflesso** (riflesso specchiato in tempo reale + meteo), **Anelli Tech** (RAM/Archiviazione/CPU), **Cronografo Oro Reale** (lancette fluide, quadranti live e filigrana corona) più **4 sveglie Kawaii per Bambini**.
  * **Sfondi 4K & Info**: Gradiente angolare a 45° con sfondi 4K o Aurora dinamica (9 palette), ora, data e saluto.
  * **Video Cinematici & USB Locale (`m.youtube.com` / `Media3`)**: 5 video preimpostati, URL/ID YouTube personalizzati con titoli tradotti o file video locali/USB tramite SAF.
  * **Presentazione Foto (`Slideshow`)**: Cartelle locali/USB, immagini scelte o raccolte 4K con movimento **Ken Burns / Zoom / Statico**, 6 transizioni, 7 effetti atmosferici (Neve, Lucciole, Pioggia, Foglie d'autunno, Sakura, Stelle, Bokeh), musica/MP3 e oscuramento notturno.
  * **Dashboard Informative & Testo Broadcast (12 Temi)**: Rotazione Meteo / Notizie / Economia / Sport o 12 temi testo animati con **Lettore Vocale (TTS)** e musica rilassante.

---

## 🔒 Profili, Modalità Bambini, Privacy & Strumenti di Sistema

* **Profili Multi-Utente Isolati**: Preferenze separate per utente (colore d'accento, sfondo, salvaschermo, lingua, playlist/preferiti IPTV, città/unità meteo, preferiti sportivi e permessi **Aperto / Bloccato da PIN / Nascosto** per **App, Giochi, Web, IPTV, Impostazioni e Live UI**).
* **Modalità Bambini con PIN Obbligatorio (`4 Temi`)**: **Unicorno Arcobaleno**, **Giardino Magico**, **Esploratore Spaziale** e **Giungla dei Dinosauri** (`1920×1080` da GitHub), protezione **Doppio tocco (`2×`)**, effetti sonori e **DNS Famiglia** bloccato.
* **Codici PIN Cifrati & `Master PIN` Admin**: Nessun PIN predefinito (`1234` rimosso); doppia conferma in creazione, blocco ingresso profilo opzionale, backup JSON cifrato e **`Master PIN` del profilo `Main`**.
* **Gestore Archiviazione & 10 Scorciatoie di Sistema**: App ordinate per dimensione (`MB`) con disinstallazione diretta, più Wi-Fi, Ethernet, Display, Audio, Data/Ora, Opzioni Sviluppatore, Impostazioni di sistema, Info App e **Launcher Manager (ADB locale)**.

> ⚠️ **Nota importante sulla Modalità Bambini / Protezione Famiglia**: L'uscita dalla Protezione Famiglia nel launcher è protetta dal PIN a 4 cifre. Tuttavia, **un launcher da solo non può impedire a un bambino di uscire tramite un'altra app installata o il tasto `Home` di sistema**, a meno che **Salsa TV Launcher** non sia impostato come **App Home Predefinita** e vengano bloccate anche le **Impostazioni di Sistema** (oltre ad altri launcher/browser) con il codice PIN.

---

## 🌐 4 Dashboard Live Integrate

Accessibili dalla Barra Superiore o dal Salvaschermo Dashboard:
* **🌤️ Meteo Live**: Schermata progressiva in 3 fasi (scene animate, previsioni 7 giorni, dettagli orari), ricerca città e rilevamento GPS (`°C` / `°F`).
* **📰 Centro Notizie**: Schede editoriali a schermo intero su 5 sezioni in 21 lingue con **Lettore Vocale (TTS)**.
* **💹 Dashboard Economica**: Indici finanziari, valute e indicatori di mercato dal vivo.
* **🏆 Hub Sportivo 9 Sport (365Scores)**: Risultati live, probabilità, classifiche, top player, notizie e sfondi animati per **9 sport principali**: **Calcio**, **Basket**, **Tennis**, **Pallamano**, **Pallavolo**, **Football Americano**, **Hockey su ghiaccio**, **Baseball** e **Rugby**.

---

## 🛡️ Sicurezza & Trasparenza dei Permessi

Salsa TV Launcher **non include SDK di analisi o tracciamento** e protegge la privacy sul dispositivo:
* **HTTPS Predefinito (`network_security_config.xml`)**: Traffico HTTP in chiaro disabilitato globalmente (`cleartextTrafficPermitted="false"`), salvo eccezioni mirate per servizi legacy.
* **WebView Safe Browsing**: Google Safe Browsing attivo su tutte le WebView (`EnableSafeBrowsing=true`, `MetricsOptOut=true`).
* **Aggiornamenti OTA Verificati**: `AppUpdateManager` controlla **hash SHA-256** (`version.json`), **nome pacchetto** e **certificato di firma APK** prima dell'installazione.
* **Nessun permesso esteso su file/media (`No MANAGE_EXTERNAL_STORAGE`, `No READ_MEDIA_*`)**: Usa **Photo Picker** e i selettori **SAF** di Android senza permessi, insieme a download isolati dell'app (salvati anche in `Downloads` tramite `MediaStore` su Android 10+).

| Permesso | Motivo d'uso |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Streaming IPTV, dashboard Meteo/Notizie/Economia/Sport, catalogo Store e aggiornamenti GitHub OTA. |
| `ACCESS_COARSE_LOCATION` | Posizione approssimativa opzionale (livello città, nessun GPS preciso) per widget e dashboard Meteo. |
| `RECORD_AUDIO` | Opzionale; usato esclusivamente quando attivi la **Ricerca Vocale (`🎤`)**. |
| `REQUEST_INSTALL_PACKAGES` | Usato solo quando scegli di installare un APK tramite **Downloader**, **Store** o **OTA Updater**. |
| `REQUEST_DELETE_PACKAGES` | Usato solo quando tocchi **Disinstalla** nel **Gestore Archiviazione**. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Usato solo quando abiliti lo **Scudo AdGuard DNS / Protezione Famiglia** per instradare il DNS localmente. |
| `RECEIVE_BOOT_COMPLETED` | Avvia il launcher e ripristina lo scudo DNS opzionale all'accensione. |

---

## 📱 Schermate

<div align="center">

| Schermata Home & Luce Ambientale | Sfondi 4K & Foto Personali |
| :---: | :---: |
| ![Schermata Home](docs/screenshots/home_screen.png) | ![Sfondi](docs/screenshots/wallpaper_grid.png) |

| Player IPTV Integrato | Store |
| :---: | :---: |
| ![Player IPTV](docs/screenshots/iptv_player.png) | ![Store](docs/screenshots/store_screen.png) |

| Portali Giochi | Downloader |
| :---: | :---: |
| ![Portali Giochi](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| Impostazioni & Scorciatoie TV | Salvaschermo Ambientali |
| :---: | :---: |
| ![Impostazioni & Scorciatoie TV](docs/screenshots/settings_screen.png) | ![Salvaschermo Ambientali](docs/screenshots/screensaver_modes.jpg) |

| Centro Notizie | Hub Sportivo Live |
| :---: | :---: |
| ![Centro Notizie](docs/screenshots/news_center.png) | ![Hub Sportivo Live](docs/screenshots/sports_hub.png) |

| Dashboard Economica | Meteo Live |
| :---: | :---: |
| ![Dashboard Economica](docs/screenshots/economic_dashboard.png) | ![Meteo Live](docs/screenshots/weather_screen.png) |

| Ricerca Universale & Vocale |
| :---: |
| ![Ricerca Universale & Vocale](docs/screenshots/voice_search.png) |

| Scegli la tua Modalità di Esperienza (TV / Mobile) |
| :---: |
| ![Scegli la tua Modalità di Esperienza (TV / Mobile)](docs/screenshots/mode_selection.png) |

| Impostazioni Modalità Mobile | Launcher in Modalità Mobile |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Impostazioni Modalità Mobile" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Launcher in Modalità Mobile" /> |

</div>

---

## 📥 Download & Installazione APK

> ℹ️ **Nota sulla piattaforma**: Salsa TV Launcher funziona nativamente su **Android TV, Google TV e TV Box** (controllo tramite telecomando D-Pad) e supporta **smartphone e tablet Android** grazie alla **Modalità Mobile** integrata (riordino touch tramite trascinamento, orientamento Verticale/Orizzontale/Auto, icone mobile senza cornice e Dock inferiore fissa in verticale o laterale in orizzontale). Strumenti TV come `Launcher Manager` via ADB locale e scorciatoie da telecomando sono pensati per TV, mentre i telefoni impostano il launcher tramite le impostazioni Home di Android.

### Opzione 1: Download Diretto APK
Scarica l'ultima APK compilata direttamente sul tuo Android TV o smartphone:

👉 **[Scarica l'ultima APK di Salsa TV Launcher](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **Link breve esterno Downloader (Codice AFTVnews `8829018`)**: **[https://aftv.news/8829018](https://aftv.news/8829018)** *(accorciatore URL esterno di terze parti)*

### Opzione 2: Installazione tramite ADB
```bash
# Connettiti all'IP della tua Android TV
adb connect <INDIRIZZO_IP_TV>:5555

# Installa l'APK
adb install -r salsa-tv-launcher.apk
```

### Opzione 3: Impostare come Launcher Predefinito (`Launcher Manager` via ADB locale)
1. Apri **Impostazioni > Sistema & Scorciatoie TV** e seleziona **Launcher Manager** (o usa le impostazioni Home di Android su smartphone).
2. Segui la procedura guidata TV in 3 passaggi: attiva **Opzioni Sviluppatore & Debug di rete**, tocca **Connetti** e **Imposta come HOME**, con avviso di sicurezza e ripristino in 1 clic.

---

## 🎮 Scorciatoie Telecomando

| Tasto | Azione |
| :--- | :--- |
| **Frecce D-Pad** | Navigazione rapida tra app, canali e impostazioni. |
| **OK / Centro** | Avvia l'app selezionata o riproduce il canale IPTV. |
| **Pressione Lunga OK** | Menu Gestione App/Canale (Riordina, PIN, Nascondi, Categoria Giochi, Info/Disinstalla). |
| **Tasti Numerici (`0–9`)** | **Zapping Rapido**: digita il numero del canale da Home, Elenco IPTV o Player (`OK` conferma, `Indietro` modifica). |
| **Menu (`☰` Tre Linee)** | Contestuale: apre **Impostazioni** su Home, **Impostazioni IPTV** in IPTV (`INFO`/`GUIDE` per OSD) e **Mouse Virtuale** su Web e Giochi. |
| **Voce / Assistant (`🎤`)** | Apre la Ricerca Vocale universale. |
| **Tasto Impostazioni** | Apre il Centro di Controllo o le Impostazioni in base alla preferenza. |
| **Tasto Indietro** | Torna alla schermata precedente o resta nella Home senza uscire al sistema. |
| **Doppio Tocco (`Double-tap • 2×`)** | **Protezione Modalità Bambini**: il 1° tocco su Impostazioni, Menu (`☰`), Profili, IPTV o lungo `OK` mostra un avviso di 2s; il 2° apre il PIN. |

---

## 🛠️ Stack Tecnologico

* **Linguaggio**: [Kotlin](https://kotlinlang.org/)
* **Framework UI**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Architettura**: MVVM + Coroutines & StateFlow
* **Immagini**: [Coil](https://coil-kt.github.io/coil/)
* **Riproduzione Media**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 Supporto e Contatti

Salsa TV Launcher è uno strumento gratuito e utile. Per supporto, domande o suggerimenti, contattaci a 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## 📄 Licenza & Copyright

Progettato e sviluppato da **© Osama Salsa**.  
Questo repository ospita la release APK ufficiale, documentazione multilingua, cronologia modifiche, schermate e manifest OTA verificati (`version.json`).

<div align="center">
  <sub>Realizzato con ❤️ per un'esperienza launcher pulita, veloce e senza pubblicità in tutto il mondo.</sub>
</div>
