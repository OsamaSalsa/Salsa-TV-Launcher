[English](README.md) | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | **Dansk** | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa – TV-launcher (v6.15)

**Annoncefri startskærm og app-starter til Android TV med integreret IPTV-afspiller, mediecenter og understøttelse af Google TV. Fungerer også på Android-telefoner og -tablets.**

Bygget med Kotlin og Jetpack Compose. Kompatibel med Android 8.0+ (Android TV, Google TV, TV-bokse samt telefoner og tablets).

![Salsa TV-launcher startskærm på Android TV](docs/screenshots/home_da.jpg)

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

## Funktioner

De fleste startskærme på Smart TV er overfyldte med reklamebannere, automatisk afspillede videoer og sponsorerede rækker. Salsa TV Launcher er fuldstændig annoncefri: den viser ingen egne annoncer og indeholder ingen sporings- eller analysebiblioteker. Den samler daglige TV- og mobilværktøjer i én let og lynhurtig hub.

1. **IPTV-afspiller med favoritter**: Understøttelse af flere M3U-playlister og XMLTV EPG-programguide med ét-kliks favoritter på startskærmen, numerisk kanalskift 0–9 og intelligent fejlhåndtering (næste kanal samt automatisk genforsøg i 15 sekunder). Tre tryk på OK på et tomt IPTV-kort åbner en skjult gave.
2. **YouTube til TV (TV og mobil)**: Fuld YouTube TV Leanback-oplevelse i både TV- og mobiltilstand, med SurfaceView- og H.264-stabilitet, gennemsigtige overlays og titler på 33 sprog. I mobiltilstand skjules det gennemsigtige D-Pad- og Tilbage-overlay nederst til højre under afspilning og efterlader 15% nederst fri til knappen Spring annonce over og betjeningselementer.
3. **Downloader**: Hurtig download af APK- og generelle filer, fuldt lokaliseret til 33 sprog, med ét-kliks installation af APK-pakker og lagring i mappen Downloads.
4. **Live Butik (Live Store)**: Online appkatalog uden foruddefinerede statiske lister. Indeholder webbrowsere, sociale medier, medieafspillere og værktøjer fordelt på 9 kategorier.
5. **Fire spilportaler og webbogmærker**: Spil HTML5-webspil med virtuel musestyring på CrazyGames, Poki, Playhop og EasyGames (easy-games.io). Webbogmærker inkluderer TechnoBaldy, YouTube Kids TV, Google og brugerdefinerede websteder med automatisk hentning af højopløselige ikoner og automatisk tastatur i inputfelter.
6. **AdGuard DNS-skjold**: Lokal VPN-baseret DNS-filtrering med to tilstande: Blokering af annoncer og trackere samt PIN-beskyttet familietilstand. (Eksterne websteder, YouTube og spilportaler kan fortsat vise deres egne tredjepartsannoncer).
7. **Stemmesøgning og smart fuzzy-søgning**: Søger samtidigt blandt installerede apps, IPTV-kanaler, butikselementer samt web- og YouTube-forespørgsler på tværs af 33 sprog med stavefejlstolerance.
8. **Center for Notifikationer, Påmindelser & Google Kalender**: Åbn fra klokkeikonet i toplinjen for at se **Hel måned**, **Hel dag (24t)** og **Kommende påmindelser**. Opret eller rediger begivenheder med **Tilknyttet alarm** eller **Kun begivenhed**, synkroniser hver profils egen Google Kalender (enhedens kalender eller `.ics`-feed), tilføj automatisk religiøse og nationale helligdage fra Google og skjul uden at slette.

> Se hele versionshistorikken fra v3.1 til v6.15 i [CHANGELOG.md](CHANGELOG.md) og på [GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases).

### Nyheder i v6.15

Seneste stabile version: **v6.15** (Build 90 • kompakt APK `8,17 MB` • SHA-256 verificeret)

* **Træk-og-slip i mobil-dock, GitHub-baggrunde & Inputs (v6.15)**: Tryk længe og træk ikoner i den nederste dock i Mobiltilstand **uden menu** (gemmes pr. profil, RTL/LTR); alle **202 baggrunde** flyttet til GitHub med miniaturer og titel/forfatter i diasshowet; større mobilikoner med 2-linjers tekst og nyt logo; svævende **Inputs**-menu med Android TV-ikon samt kristen 4K-kategori.
* **Live UI-rettelse & øjeblikkelig fjernbetjening (v6.11)**: Rettet D-pad i Live UI Settings, fjernet duplikerede aurora-loops, forhindret utilsigtet lukning i børnetilstand og frigivet fokus ved lukning.
* **Fuld fokusgendannelse i hele appen (v6.09 & v6.11)**: Når du forlader Indstillinger, Vejr, Økonomi, Sport, Nyheder, Advarsler, Netværk, IPTV, Søgning, Profiler eller Live UI, vender fokus direkte tilbage til ikonet, med indbyggede tooltips og rettede taster i IPTV-afspiller og alarmer.
* **Korte menunavne & Cairo-skrifttype (v6.11)**: Kortere topmenunavne på **33 sprog** placeret tæt under ikonet med **Cairo** til arabisk.
* **Opsætningsguide (v6.08–v6.11)**: Dynamisk baggrund dæmpet **50%** med gennemsigtige blokke på **80% synlighed** (`alpha = 0.80f`), kompakt sprogvælger, Launcher Manager i landskab efter behov og 2-spaltet favoritliste.
* **4K-diasshow, RSS & synkronisering (v6.08–v6.10)**: 4K-diasshow hvert 15. min med bløde overgange, **80%** baggrundssynlighed, sorte kantløse kort (`0dp`, `50%`), **RSS/Atom-kildestyring**, `12H`-lys i Økonomi, auto-sync Google Calendar hvert 15. min, offline opstartslyd og Play Protect-hærdning.

---

## Startskærm og tilpasning

* **Ren startskærm**: Det nederste gitter har ingen forstyrrende redigeringsknap. Flyt rundt på apps med et langt tryk på OK på TV eller ved at trække i mobiltilstand. TV-markøren parkeres diskret, og det store ur i midten minimeres til en kompakt øverste bjælke ved rulning over 240dp.
* **Fladt visuelt design**: Helt flade kanter og fokusrammer på alle skærme, kort, dialoger og knapper, uden skygger eller slørede glorier.
* **Styring af layout, glas og farver**: Vælg ikoner på den øverste bjælke (Kontrolcenter, Direkte indstillinger eller Begge) med mulighed for at vise eller skjule menutekster (skjult som standard). Vælg startposition for apps (6 niveauer, standard 450), 3 til 7 ikoner pr. række og glasgennemsigtighed fra 10% til 100%. Desuden: dynamiske Material You-farver, 8 accentfarver pr. profil og en Live UI-indstillingsbjælke direkte på startskærmen.
* **Flersproget ur, dato og hilsner**: Brugerflade og skrifttyper understøtter 33 sprog fuldt ud. Valg mellem 12- eller 24-timers ur med valgfrie sekunder og 3 størrelser. Amerikansk eller internationalt datoformat samt månedsvarianter. Hilsnerne er enten tilpassede eller poetiske og skifter hver time.
* **Mobiltilstand og hurtigadgangsfelt**: Designet til Android-telefoner og -tablets ved siden af TV-enheder. Stryg et lodret hurtigadgangsfelt frem i liggende tilstand, eller brug en fast dock i stående tilstand. Sideloade apps og mobilapps vises med rammeløse ikoner med direkte touch-støtte til omarrangering.
* **Rullende nyheds- og informationsbånd (valgfrit)**: Deaktiveret som standard og skjult i børnetilstand. Slå til i Live UI-indstillingerne for at vise et flydende kant-til-kant-bånd nederst på startskærmen. Det skifter mellem farvekodede tophistorier, økonomi (børsindekser, 4 valutaer, 4 kryptoer eller metaller med grønne og røde retningspile samt kalenderbegivenheder med landeflag), sport (fodboldnyheder og de seneste 3 kampe pr. liga med klublogoer) og vejr (oversigt og 5-dages udsigt med mini-ikoner). Fuldstændig glat navigation med fjernbetjening eller touch.

---

## Ydeevne og effektivitet

* **Hurtig parallel forudindlæsning**: App-pakker, ikoner og bannere afkodes samtidigt på flerkernede processorer under opstart, hvilket sikrer lynhurtig opstartstid.
* **Glatte overgange med 60 billeder/sek**: Hardwareaccelererede fokusovergange via graphicsLayer tager kun 110 ms, og lette radiale gradienter sikrer ultrablød rulning selv på budget-TV-bokse.
* **Kompakt installationsstørrelse (ca. 8,17 MB)**: R8-kodeoptimering, WebP-bannerkomprimering og nul ubrugte ressourcer holder installationen minimal. Ingen sporing eller analyse i baggrunden.

---

## Pauseskærm og dvaletilstand

* **Ekstern overdragelse (deaktiveret)**: Frigør FLAG_KEEP_SCREEN_ON, så Android TV-systemets pauseskærm eller en ekstern app kan overtage skærmen.
* **Indbygget omgivende pauseskærm (aktiveret)**: Standardtimeout er 10 minutter med valgmulighederne 2, 5, 10, 15 og 30 minutter samt øjeblikkelig forhåndsvisning. Fem tilstande er tilgængelige:
  * **Urtilstand (8 temaer)**: Klassisk minimalistisk, Smaragdnordlysrefleksion (spejlet ur og vejrikoner), Teknisk aktivitetsring (RAM, lager og CPU-telemetri), Kongelig guld-kronograf (bevægelige visere, telemetriskiver og kronevandmærke) samt 4 kawaii-vækkeure til børn afstemt med børnetilstandens baggrunde.
  * **4K-baggrunde og info**: 45-graders vinkeltoning, der viser 4K-naturbaggrunde eller nordlys (9 nordlysbilleder) med ur, dato og hilsen.
  * **Biovideo og lokal USB-afspilning (m.youtube.com og Media3)**: 5 forudindstillede stemningsvideoer, brugerdefinerede YouTube-adresser eller ID'er, officielle YouTube-titler gemt på appens sprog samt lokale videofiler eller USB-filer via Storage Access Framework (SAF).
  * **Billeddiasshow**: Viser mapper fra lokalt lager eller USB, udvalgte billeder eller 4K-pakker. Bevægelsesmuligheder inkluderer Ken Burns, blid zoom og statisk. 6 overgange, 7 partikeloverlejringer (sne, ildfluer, regn, efterårsblade, sakura, stjerner, bokeh), baggrundsmusik eller MP3-filer samt natdæmpning.
  * **Smarte dashboards og tekstbånd (12 temaer)**: Skifter automatisk mellem dashboards for vejr, nyheder, økonomi og sport, eller viser 12 animerede tekstbaggrunde (Silkenordlys, 80'er Synthwave, Kosmisk bane, Kongelig arabesk, Equalizer, Krystalprisme og 6 klassiske) med TTS-oplæsning og beroligende musik.

---

## Profiler, børnetilstand og privatlivsstyring

* **Flerbrugerprofiler**: Hver bruger har egne præferencer for accentfarve, baggrund, pauseskærm, sprog, IPTV-playlister og favoritter, vejrby og -enheder samt favoritsportshold. Hver profil angiver desuden adgangstilladelser (åben, PIN-låst eller skjult) for apps, spil, web, IPTV, indstillinger og Live UI.
* **Børnetilstand med obligatorisk PIN-kode**: Fire temaer er tilgængelige: Enhjørning & regnbue, Magisk have, Rumrejsende og Dinosaurskov (1920×1080-temaer fra GitHub). Et 2-tryks system (2×) beskytter begrænsede knapper med sjove lydeffekter og automatisk låsning af AdGuard DNS til familiesikring.
* **PIN-koder og administratorgendannelse**: Ingen standard-PIN (den gamle 1234 er fjernet). Oprettelse af kode kræver dobbeltindtastning. Valgfrie indstillinger inkluderer profillås ved opstart, krypteret JSON-sikkerhedskopiering og gendannelse (med adgangskodebeskyttelse eller PIN-udelukkelse) samt en administrator-PIN i hovedprofilen til nulstilling.
* **Lagerstyring af apps og 10 systemgenveje**: Vis brugerapps sorteret efter APK-størrelse i MB, afinstaller ubrugte apps og åbn indstillinger for Wi-Fi, Ethernet, skærm, lyd, dato og tid, udviklerindstillinger, systemindstillinger, appinfo, lagerstyring og Launcher Manager via lokal ADB.

> **Vigtig bemærkning om børnetilstand og familiesikring**: For at forlade familiesikringstilstanden i appen kræves en 4-cifret PIN-kode. Startprogrammet kan dog ikke alene forhindre et barn i at forlade appen via en anden installeret app eller via Hjem-knappen på fjernbetjeningen. For at forhindre dette skal du indstille Salsa TV Launcher som enhedens standardstartprogram og låse systemindstillinger (og andre browsere eller startprogrammer) med en app-PIN.

---

## Integrerede live-dashboards

Åbn disse dashboards fra den øverste bjælke eller fra pauseskærmen:

* **Live vejr**: 4-trins horisontal visning, der starter med en animeret himmel; stryg opad for prognosekort. Indeholder stående visning, 7-dages udsigt, timedata, direkte bysøgning og GPS-lokalisering med Celsius eller Fahrenheit.
* **Live nyhedscenter**: Redaktionelt fuldkortlayout fordelt på 5 udvalgte sektioner på 33 sprog med valgfri tekst-til-tale (TTS).
* **Økonomi- og markedsdashboard**: Realtidsmarkedsindekser, valutaer og finansielle indikatorer i et overskueligt TV-layout.
* **Live sportscenter for 9 sportsgrene (365Scores)**: Liveresultater, vinderchancer, stillinger, topscorere, overskrifter og dynamiske stadionbaggrunde for fodbold, basketball, tennis, håndbold, volleyball, amerikansk fodbold, ishockey, baseball og rugby.
* **Notifikationer & Google Kalender**: Måneds-, 24-timers dags- og påmindelsesplanlægger fra toplinjen med tilknyttede alarmer, profilsynkronisering, Google-helligdage og skjul uden sletning.

---

## Sikkerhed og tilladelser

Salsa TV-launcher indeholder ingen analyse- eller sporingsbiblioteker og overholder strenge sikkerhedsstandarder på selve enheden:

* **HTTPS som standard** (`network_security_config.xml`): Klartekst-HTTP er deaktiveret globalt (cleartextTrafficPermitted="false"), med meget begrænsede og præcise undtagelser kun ved behov for visse ældre streams.
* **Sikker browsing i WebView**: Googles Safe Browsing-beskyttelse er aktiveret i integrerede webbrowsere (EnableSafeBrowsing=true) med telemetriindsamling deaktiveret (MetricsOptOut=true).
* **Signerede OTA-opdateringer**: AppUpdateManager kontrollerer version.json og GitHub Releases. Før en opdatering installeres, verificeres SHA-256 hash, pakkenavn og APK-signeringscertifikat.
* **Ingen brede lager- eller medietilladelser**: Kræver hverken MANAGE_EXTERNAL_STORAGE eller READ_MEDIA_*. Baggrunde, diasshows, video og lyd bruger Androids tilladelsesfri fotovælger og Storage Access Framework (SAF). Downloads gemmes i mappen Downloads via MediaStore på Android 10 og nyere.

| Tilladelse | Hvorfor den behøves |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Streame IPTV-kanaler, hente dashboards for vejr, nyheder, økonomi og sport, appkatalog og OTA-opdateringer fra GitHub. |
| `ACCESS_COARSE_LOCATION` | Omtrentlig byplacering til lokal vejr-widget og -dashboard (valgfrit). Ingen præcis GPS-sporing. |
| `RECORD_AUDIO` | Valgfrit. Bruges kun ved aktivering af stemmesøgning for at søge efter apps, IPTV-kanaler eller webforespørgsler med stemmen. |
| `REQUEST_INSTALL_PACKAGES` | Bruges kun, når du udtrykkeligt installerer en APK via Downloader, butikken eller den automatiske opdatering. |
| `REQUEST_DELETE_PACKAGES` | Bruges kun, når du udtrykkeligt klikker på Afinstaller i lagerstyringen eller appadministrationen. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Bruges kun ved aktivering af lokal AdGuard DNS / familieskjold, som dirigerer DNS-forespørgsler til AdGuard DNS lokalt på enheden. |
| `RECEIVE_BOOT_COMPLETED` | Starte appen og genoprette det valgfrie DNS-skjold efter genstart af enheden. |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `VIBRATE` | Valgfri. Bruges kun, når du knytter en påmindelsesalarm til en kalenderbegivenhed. |
| `READ_CALENDAR` & `WRITE_CALENDAR` | Valgfri. Bruges kun, når en profil tilknytter sin egen Android Google Kalender-konto. |

---

## Skærmbilleder

<div align="center">

| Startskærm og omgivende glød | 4K-baggrunde og brugerdefinerede fotos |
| :---: | :---: |
| ![Salsa TV-launcher startskærm med omgivende glød](docs/screenshots/home_screen.png) | ![4K-baggrundsgitter i Salsa TV-launcher](docs/screenshots/wallpaper_grid.png) |

| Integreret IPTV-afspiller | Appbutik |
| :---: | :---: |
| ![IPTV-afspiller i Salsa TV-launcher](docs/screenshots/iptv_player.png) | ![Appbutik i Salsa TV-launcher](docs/screenshots/store_screen.png) |

| Spilportaler | Downloader |
| :---: | :---: |
| ![Webspilportaler i Salsa TV-launcher](docs/screenshots/gaming_portals.png) | ![Downloader-skærm i Salsa TV-launcher](docs/screenshots/mini_downloader.png) |

| Indstillinger og TV-genveje | Omgivende pauseskærme |
| :---: | :---: |
| ![Indstillinger og TV-genveje](docs/screenshots/settings_screen.png) | ![Omgivende pauseskærmstilstande](docs/screenshots/screensaver_modes.jpg) |

| Live nyhedscenter | Live sportscenter |
| :---: | :---: |
| ![Live nyhedscenter i Salsa TV-launcher](docs/screenshots/news_center.png) | ![Live sportscenter på Android TV](docs/screenshots/sports_hub.png) |

| Økonomi- og markedsdashboard | Live vejr |
| :---: | :---: |
| ![Økonomidashboard på Android TV](docs/screenshots/economic_dashboard.png) | ![Vejrskærm på Android TV](docs/screenshots/weather_screen.png) |

| Stemmesøgning og universel søgning |
| :---: |
| ![Universel søgning og stemmesøgning i Salsa TV-launcher](docs/screenshots/voice_search.png) |

| Rullende nyhedsbånd |
| :---: |
| ![Rullende nyhedsbånd nederst på startskærmen](docs/screenshots/home_news_ticker.png) |

| Indstillinger for mobiltilstand | Startprogrammet i mobiltilstand |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Indstillinger for mobiltilstand i Salsa TV-launcher" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Salsa TV-launcher i mobiltilstand på telefon" /> |

</div>

---

## Installation

> **Platformsbemærkning**: Salsa TV-launcher kører oprindeligt på Android TV, Google TV og TV-bokse med fuld understøttelse af D-pad-fjernbetjening. Den understøtter også Android-telefoner og -tablets via mobiltilstand, der tilbyder touch-sortering, stående og liggende orientering, rammeløse telefonikoner samt en fast dock eller et hurtigadgangsfelt, der kan stryges frem. TV-eksklusive værktøjer som Launcher Manager via lokal ADB og fjernbetjeningsgenveje er tilpasset TV. På telefoner og tablets indstiller du standardstartprogrammet i Androids systemindstillinger for standardapps.

### Mulighed 1: Direkte download af APK

Download den nyeste APK-fil til din Android TV- eller mobilenhed:

👉 **[Download nyeste APK til Salsa TV-launcher](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Kortlink til Downloader-appen (AFTVnews-kode 8829018)**: [https://aftv.news/8829018](https://aftv.news/8829018) *(ekstern genvej til Downloader)*

**SHA-256 checksum (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### Mulighed 2: Installer via ADB

```bash
# Opret forbindelse til dit Android TV's IP-adresse
adb connect <YOUR_TV_IP_ADDRESS>:5555

# Installer APK-filen
adb install -r salsa-tv-launcher.apk
```

### Mulighed 3: Indstil som standard startskærm

Brug det integrerede værktøj Launcher Manager via lokal ADB uden en pc:

1. Åbn Indstillinger > System- og TV-genveje i Salsa TV-launcher og vælg Launcher Manager. På mobil skal du bruge standardappindstillingerne i Android.
2. Følg TV-guiden i 3 trin: aktiver udviklerindstillinger og USB-/netværksfejlfinding, tryk på Forbind (godkend tillad altid én gang på TV'et), og tryk derefter på Vælg som Hjem (Set as HOME).

Appen viser en sikkerhedsadvarsel, før den deaktiverer enhedens oprindelige startprogram. Du kan til enhver tid gendanne det originale med ét klik.

---

## Genveje på fjernbetjeningen

| Fjernbetjeningsknap | Handling |
| :--- | :--- |
| **D-pad-pile** | Hurtig og jævn navigation mellem apps, kanaler og indstillinger. |
| **OK / Midten af D-pad** | Åbn valgte app eller afspil IPTV-kanal. |
| **Langt tryk på OK** | Åbn administrationsmenuen for app eller kanal: sorter, PIN-lås, skjul, flyt til spil, appinfo og afinstaller. |
| **Numeriske taster (0–9)** | Hurtigt numerisk skift: spring direkte til et hvilket som helst IPTV-kanalnummer fra startskærmen, kanallisten eller afspilleren. Tryk på OK for at bekræfte og Tilbage for at rette. |
| **Menuknap (☰)** | Kontekstafhængig: åbner indstillinger fra startskærmen, IPTV-indstillinger i afspilleren (hvor INFO eller GUIDE åbner afspilleroverlayet) samt virtuel mus i web- og spilportaler. |
| **Indstillingsknap (KEYCODE_SETTINGS)** | Åbner kontrolcentret eller går direkte til indstillinger afhængigt af dit ikonvalg på den øverste bjælke. |
| **Tilbage-knap (Back)** | Gå tilbage til forrige skærm eller bliv på startskærmen uden at afslutte til systemet. |
| **Dobbeltklik (2×)** | Beskyttelse i børnetilstand: det første tryk på Indstillinger, Menu, Profiler, IPTV eller langt tryk på OK viser et tip i 2 sekunder. Det andet tryk inden for 2 sekunder åbner PIN-dialogen. |

---

## Teknisk oversigt

* **Programmeringssprog**: [Kotlin](https://kotlinlang.org/)
* **Brugergrænseflade**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Arkitektur**: MVVM-arkitektur med Coroutines og StateFlow
* **Billedindlæsning**: [Coil](https://coil-kt.github.io/coil/)
* **Medieafspilning**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## Support og kontakt

Salsa TV-launcher er helt gratis. For support, spørgsmål eller forslag kan du kontakte os via e-mail: [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## Licens og ophavsret

Designet og udviklet af © Osama Salsa. Dette lager indeholder den officielle kompilerede APK, flersproget dokumentation, ændringslog, skærmbilleder og signerede opdateringsdata (version.json).

## Ofte stillede spørgsmål

### Hvad er den nyeste version af Salsa TV Launcher?
Den nyeste version er **v6.15** (Build 90, `8,17 MB`).

### Hvordan installerer jeg via Downloader?
Indtast koden **`8829018`** (eller `https://aftv.news/8829018`) i Downloader for at installere **v6.15**.

### Er den gratis, reklamefri og med IPTV?
Ja, gratis, reklamefri og uden sporing, med M3U/XMLTV EPG og **33 sprog**.

**Søgeord**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `downloader-8829018`, `4k-slideshow-wallpaper`, `salsa-tv-launcher`

*Reklamefri Android TV, Google TV & IPTV Launcher — Seneste version: v6.15 (8,17 MB).*

---
<div align="center">
  <sub>Skabt til at levere en ren, hurtig og annoncefri startskærmsoplevelse i hele verden.</sub>
</div>
