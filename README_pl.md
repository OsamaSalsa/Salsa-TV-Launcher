[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | [Türkçe](README_tr.md) | **Polski** | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![Ekran główny](docs/screenshots/home_pl.jpg)

![Wybierz tryb działania - TV lub Telefon](docs/screenshots/mode_selection.png)

**Nowoczesny, konfigurowalny, szybki i wolny od reklam launcher oraz centrum multimedialne dla Android TV i urządzeń mobilnych w Jetpack Compose.**  
*Kompleksowe rozwiązanie dla TV i telefonów łączące aplikacje, IPTV na żywo, portale rozrywkowe i panele informacyjne.*

✅ **Kompatybilny z Android 8.0+ (Android TV, Google TV, TV Boxy oraz smartfony/tablety)**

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

## 🚀 Zintegrowane Moduły Główne

Większość interfejsów Smart TV jest przeładowana banerami promocyjnymi, automatycznymi podglądami wideo i sponsorowanymi wierszami. **Salsa TV Launcher** to launcher bez reklam (sam launcher nie wyświetla reklam ani nie zawiera pakietów SDK do analityki lub śledzenia):

1. **📺 Wbudowane IPTV i Pasek Ulubionych**: Odtwarzacz wielu list M3U / `XMLTV EPG` z ulubionymi na ekranie głównym, cyfrowym przełączaniem `0–9`, odzyskiwaniem po błędach (`Następny kanał` + 15s) i ukrytą niespodzianką **3× `OK`** na pustej karcie IPTV.
2. **🎥 Zlokalizowany YouTube TV**: Pełny interfejs Leanback (`YouTube TV`) w trybie TV i trybie mobilnym ze stabilnością H.264 / `SurfaceView`, inteligentną przezroczystą pływającą nakładką **D-Pad + Wstecz** na telefonie (ukrywa się podczas odtwarzania, zostawia wolne dolne 15% dla Pomiń reklamę) i tłumaczeniem nazw na 21 języków.
3. **📥 Downloader**: Szybki menedżer pobierania plików i APK w 21 językach z instalacją jednym kliknięciem i zapisem do `Downloads`.
4. **🛒 Sklep na żywo (`Store`)**: Dynamiczny katalog online (bez wbudowanych statycznych list) oferujący **Przeglądarki**, **Media społecznościowe**, odtwarzacze i narzędzia w 9 kategoriach.
5. **🕹️ 4 Portale Gier HTML5**: Gry przeglądarkowe z obsługą wirtualnej myszy na **CrazyGames**, **Poki**, **Playhop** i **EasyGames** (`easy-games.io`) oraz zakładki web (**TechnoBaldy**, **YouTube Kids TV**, **Google**, własne strony) z ikonami HD i automatyczną klawiaturą IME.
6. **🛡️ Systemowa Tarcza AdGuard DNS**: Lokalny filtr DNS VPN do **blokowania reklam i trackerów** lub **Trybu Rodzinnego z kodem PIN** *(zewnętrzne strony, YouTube lub portale gier mogą wyświetlać własne reklamy zewnętrzne)*.
7. **🎙️ Uniwersalne Wyszukiwanie Głosowe (`🎤`)**: Jednocześnie przeszukuje aplikacje, kanały IPTV, Store oraz internet/YouTube w 21 językach z tolerancją literówek.

---

## 🆕 Co nowego (ostatnie wydania)

### Wersja 5.30
* 🎥 **YouTube TV w Trybie Mobilnym i inteligentny pływający D-Pad**: YouTube otwiera teraz interfejs **YouTube TV** również w Trybie Mobilnym z przezroczystym pływającym kontrolerem **D-Pad + Wstecz** w prawym dolnym rogu, który automatycznie znika przy starcie wideo lub reklamy, pojawia się na 10 sekund po dotknięciu górnej części ekranu i pozostawia dolne 15% wolne dla przycisku **Pomiń reklamę (Skip Ad)**.
* 🛡️ **Selektor zdjęć bez uprawnień i Kompaktowy APK (5,19 MB)**: Usunięto szerokie uprawnienia `READ_MEDIA_*` na rzecz bezuprawnieniowego **Photo Pickera** i **SAF** systemu Android, poprawiono kierunek ikon strzałek RTL oraz zbudowano czysty kompaktowy plik APK o rozmiarze 5,19 MB.

### Wersja 5.27
* 📱 **Jednolite ikony mobilne i karty informacji 2×2 w pionie**: W trybie mobilnym wszystkie ikony wyświetlają się jako kwadratowe ikony telefonu bez prostokątnych banerów TV, a karty informacji w pionie pokazują pierwsze 4 pozycje w 2 wierszach bez nachodzenia na ikony.
* 🎛️ **Pojedyncze okno Live UI w pionie i poprawki Centrum sterowania**: W orientacji pionowej otwarcie okna dodatkowego w Live UI automatycznie ukrywa okno główne; poprawiono też układ panelu Bluetooth oraz podświetlenie aktywnej karty w Ustawieniach.

### Wersja 5.26
* 📱 **Stały dolny dok w pionowym trybie mobilnym**: W orientacji pionowej dok szybkiego dostępu zmienia się w nieruchomy poziomy pasek u dołu nad paskiem systemowym, z możliwością zmiany kolejności przez przytrzymanie i przeciągnięcie.
* 📐 **Adaptacyjne ekrany pionowe i Ustawienia mobilne**: Pełne układy pionowe w **Ustawieniach** (dolny pasek nawigacji), **Pogodzie**, **Ekonomii**, **Sporcie** i **Wiadomościach**; opcja **Aplikacji w rzędzie** przeniesiona do **Ustawień mobilnych**.

> 📜 Pełną historię zmian od **v3.1 do v5.30** znajdziesz w **[CHANGELOG.md](CHANGELOG.md)** oraz w **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)**.

---

## 🏠 Ekran Główny, Personalizacja i Tryb Mobilny

* **Czysty Ekran Główny (Clean Home Screen)**: Przejrzysta dolna siatka bez zbędnego przycisku Edycji na dole (sortowanie przez **przytrzymanie `OK`** na TV lub **przeciąganie** w Trybie mobilnym), dyskretny kursor oraz zegar zmniejszający się po przewinięciu `240dp`.
* **W pełni płaski design bez cieni**: Wyraźne płaskie ramki i podświetlenia fokusa na każdym ekranie, karcie i przycisku.
* **Układ, Szkło i Kolory**: Dostosuj górny pasek (**Centrum sterowania**, **Bezpośrednie ustawienia** lub **Oba**), etykiety ikon (domyślnie ukryte), **pozycję startową aplikacji** (6 poziomów, domyślnie `450`), **3–7 ikon w rzędzie**, przezroczystość (10%–100%), **Material You**, **8 kolorów profilu** i panel **Live UI HUD**.
* **Zegar, Data i Powitania w 21 Językach**: Pełna typografia (**Cairo**, **Playpen Sans Arabic** / **Comic Relief**), format `12h/24h` z sekundami i 3 rozmiarami, 9 formatów daty oraz spersonalizowane powitania.
* **Tryb Mobilny i Dok Szybkiego Dostępu**: Również na telefony i tablety Android — boczny dok w poziomie (stały dolny pasek w pionie), ikony bez ramek i sortowanie dotykowe.

---

## ⚡ Wydajność i Lekka Konstrukcja

* **Równoległe ładowanie ikon**: Pakiety, ikony i banery dekodują się współbieżnie na wielu rdzeniach CPU przy starcie.
* **Przejścia GPU 60fps**: Animacje `graphicsLayer` (110ms) i lekkie gradienty radialne zapewniają płynność nawet na podstawowych TV Boxach.
* **Kompaktowy APK (~5,2 MB)**: Optymalizacja R8 i banery WebP bez jakichkolwiek bibliotek reklamowych czy telemetrycznych.

---

## 🌙 Inteligentny Wygaszacz Ekranu i Tryb Uśpienia

* **Przekazanie do systemu (`Wyłączony`)**: Zwalnia blokadę `FLAG_KEEP_SCREEN_ON`, pozwalając uruchomić systemowy wygaszacz Android TV.
* **Wbudowany wygaszacz (`Włączony`)**: Domyślnie po **10 minutach** (`2`, `5`, `10`, `15`, `30` min) z natychmiastowym **Podglądem na żywo** i 5 trybami:
  * **Tryb Zegara (8 motywów)**: Klasyczny Minimalistyczny, **Szmaragdowa Zorza z Odbiciem**, **Pierścienie Tech** (RAM/Pamięć/CPU), **Złoty Chronograf** oraz **4 motywy Kawaii dla Dzieci**.
  * **Tapety 4K i Info**: Kątowy gradient 45° z tłami 4K lub dynamiczną zorzą (9 palet), godziną, datą i powitaniem.
  * **Wideo Kinowe i Lokalne USB (`m.youtube.com` / `Media3`)**: 5 scen, własne linki YouTube z tłumaczonymi tytułami lub lokalne wideo/USB przez SAF.
  * **Pokaz Slajdów (`Slideshow`)**: Foldery lokalne/USB, wybrane zdjęcia lub pakiety 4K z ruchem **Ken Burns / Delikatny Zoom / Statyczny**, 6 przejściami, 7 efektami atmosferycznymi (Śnieg, Świetliki, Deszcz, Liście, Sakura, Gwiazdy, Bokeh), muzyką/MP3 i nocnym przyciemnieniem.
  * **Panele Info i Tekst Broadcast (12 motywów)**: Auto-cykl Pogoda / Wiadomości / Ekonomia / Sport lub 12 animowanych motywów tekstowych z **Lektorem (TTS)** i muzyką w tle.

---

## 🔒 Profile, Tryb Dzieci, Prywatność i Narzędzia Systemowe

* **Izolowane Profile Użytkowników**: Osobne ustawienia dla każdego profilu (kolor akcentu, tapeta, wygaszacz, język, listy/ulubione IPTV, miasto pogody, ulubione sporty i uprawnienia **Otwarte / Blokada PIN / Ukryte** dla **Aplikacji, Gier, Web, IPTV, Ustawień i Live UI**).
* **Tryb Dzieci z obowiązkowym PIN (`4 motywy`)**: **Tęczowy Jednorożec**, **Magiczny Ogród**, **Kosmiczny Odkrywca** i **Dżungla Dinozaurów** (`1920×1080` z GitHub), ochrona **Podwójnym kliknięciem (`2×`)**, efekty dźwiękowe i zablokowany **Rodzinny DNS**.
* **Szyfrowane Kody PIN i `Master PIN` Admina**: Brak domyślnego PIN-u (`1234` usunięto); podwójne potwierdzenie, opcjonalna blokada wejścia do profilu, szyfrowany JSON Backup/Restore i **`Master PIN` profilu `Main`**.
* **Menedżer Pamięci i 10 Skrótów Systemowych**: Lista aplikacji wg rozmiaru (`MB`) z bezpośrednim odinstalowaniem oraz Wi-Fi, Ethernet, Ekran, Dźwięk, Data/Czas, Opcje programisty, Ustawienia systemu, Info o aplikacji i **Launcher Manager (lokalny ADB)**.

> ⚠️ **Ważna uwaga o Trybie Dzieci / Ochronie Rodzinnej**: Wyjście z Ochrony Rodzinnej w launcherze chroni 4-cyfrowy kod PIN. Jednak **sam launcher nie może uniemożliwić dziecku wyjścia przez inną zainstalowaną aplikację ani systemowy przycisk `Home`**, dopóki **Salsa TV Launcher** nie zostanie ustawiony jako **Domyślna aplikacja ekranu głównego**, a **Ustawienia systemowe** (oraz inne launchery/przeglądarki) nie będą dodatkowo zablokowane kodem PIN.

---

## 🌐 4 Zintegrowane Panele na Żywo

Dostępne z Górnego Paska lub Wygaszacza Ekranu:
* **🌤️ Pogoda na żywo**: 3-etapowy widok (animowane sceny pogodowe, prognoza 7-dniowa, szczegóły godzinowe), wyszukiwanie miast i GPS (`°C` / `°F`).
* **📰 Centrum Wiadomości**: Pełnoekranowe karty artykułów w 5 sekcjach i 21 językach z **Lektorem (TTS)**.
* **💹 Panel Ekonomiczny**: Aktualne indeksy giełdowe, kursy walut i wskaźniki rynkowe.
* **🏆 Hub Sportowy 9 Dyscyplin (365Scores)**: Wyniki na żywo, prawdopodobieństwa, tabele, liderzy, wiadomości i dynamiczne tła aren dla **9 głównych dyscyplin**: **Piłka nożna**, **Koszykówka**, **Tenis**, **Piłka ręczna**, **Siatkówka**, **Futbol amerykański**, **Hokej na lodzie**, **Baseball** i **Rugby**.

---

## 🛡️ Bezpieczeństwo i Przejrzystość Uprawnień

Salsa TV Launcher **nie zawiera żadnych pakietów SDK analityki ani śledzenia** i stawia na prywatność lokalną:
* **Domyślnie HTTPS (`network_security_config.xml`)**: Nieszyfrowany ruch HTTP jest globalnie wyłączony (`cleartextTrafficPermitted="false"`), z wąskimi wyjątkami jedynie dla starszych usług.
* **WebView Safe Browsing**: Aktywna ochrona Google Safe Browsing (`EnableSafeBrowsing=true`, `MetricsOptOut=true`).
* **Zweryfikowane aktualizacje OTA**: `AppUpdateManager` sprawdza **sumę SHA-256** (`version.json`), **nazwę pakietu** i **certyfikat podpisu APK** przed instalacją.
* **Brak szerokich uprawnień pamięci/mediów (`Brak MANAGE_EXTERNAL_STORAGE`, `Brak READ_MEDIA_*`)**: Korzysta z bezuprawnieniowego **Photo Pickera** i okien **SAF** systemu Android oraz pobierania w przestrzeni aplikacji (zapisywanego do `Downloads` przez `MediaStore` w Androidzie 10+).

| Uprawnienie | Do czego jest potrzebne |
| :--- | :--- |
| `INTERNET` i `ACCESS_NETWORK_STATE` | Odtwarzanie IPTV, pobieranie paneli Pogody/Wiadomości/Ekonomii/Sportu, katalogu Store i aktualizacji GitHub OTA. |
| `ACCESS_COARSE_LOCATION` | Opcjonalna przybliżona lokalizacja (poziom miasta, bez dokładnego GPS) dla lokalnej pogody. |
| `RECORD_AUDIO` | Opcjonalne; używane wyłącznie po uruchomieniu **Wyszukiwania Głosowego (`🎤`)**. |
| `REQUEST_INSTALL_PACKAGES` | Używane tylko wtedy, gdy instalujesz APK przez **Downloader**, **Store** lub **OTA Updater**. |
| `REQUEST_DELETE_PACKAGES` | Używane tylko po wybraniu **Odinstaluj** w **Menedżerze pamięci**. |
| `FOREGROUND_SERVICE` i `BIND_VPN_SERVICE` | Używane wyłącznie po włączeniu lokalnej **Tarczy AdGuard DNS / Ochrony Rodzinnej**. |
| `RECEIVE_BOOT_COMPLETED` | Uruchamia launcher i przywraca opcjonalną ochronę DNS po starcie urządzenia. |

---

## 📱 Zrzuty Ekranu

<div align="center">

| Ekran główny i poświata | Tapety 4K i własne zdjęcia |
| :---: | :---: |
| ![Ekran główny](docs/screenshots/home_screen.png) | ![Tapety](docs/screenshots/wallpaper_grid.png) |

| Zintegrowany odtwarzacz IPTV | Sklep (`Store`) |
| :---: | :---: |
| ![Odtwarzacz IPTV](docs/screenshots/iptv_player.png) | ![Sklep](docs/screenshots/store_screen.png) |

| Portale z grami | Downloader |
| :---: | :---: |
| ![Portale z grami](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| Ustawienia i skróty TV | Tryby wygaszacza |
| :---: | :---: |
| ![Ustawienia i skróty TV](docs/screenshots/settings_screen.png) | ![Tryby wygaszacza](docs/screenshots/screensaver_modes.jpg) |

| Centrum Wiadomości | Hub Sportowy |
| :---: | :---: |
| ![Centrum Wiadomości](docs/screenshots/news_center.png) | ![Hub Sportowy](docs/screenshots/sports_hub.png) |

| Panel Ekonomiczny | Pogoda na żywo |
| :---: | :---: |
| ![Panel Ekonomiczny](docs/screenshots/economic_dashboard.png) | ![Pogoda na żywo](docs/screenshots/weather_screen.png) |

| Wyszukiwanie uniwersalne i głosowe |
| :---: |
| ![Wyszukiwanie uniwersalne i głosowe](docs/screenshots/voice_search.png) |

| Wybierz tryb działania (TV / Telefon) |
| :---: |
| ![Wybierz tryb działania (TV / Telefon)](docs/screenshots/mode_selection.png) |

| Ustawienia Trybu Mobilnego | Launcher w Trybie Mobilnym |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Ustawienia Trybu Mobilnego" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Launcher w Trybie Mobilnym" /> |

</div>

---

## 📥 Pobieranie i Instalacja APK

> ℹ️ **Informacja o platformie**: Salsa TV Launcher działa natywnie na **Android TV, Google TV i TV Boxach** (obsługa pilotem D-Pad) oraz obsługuje **smartfony i tablety z Androidem** dzięki wbudowanemu **Trybowi mobilnemu** (sortowanie przez przeciągnięcie palcem, orientacja Pionowa/Pozioma/Auto, ikony bez ramek oraz stały dolny dok w pionie lub boczny w poziomie). Narzędzia TV takie jak lokalny ADB `Launcher Manager` i skróty pilota są przeznaczone dla telewizorów, natomiast na telefonach domyślny launcher ustawia się w standardowych ustawieniach systemu Android.

### Opcja 1: Bezpośrednie pobranie APK
Pobierz najnowszy skompilowany plik APK bezpośrednio na Android TV lub telefon:

👉 **[Pobierz najnowszy APK Salsa TV Launcher](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **Zewnętrzny krótki link Downloader (kod AFTVnews `8829018`)**: **[https://aftv.news/8829018](https://aftv.news/8829018)** *(zewnętrzny skracacz linków)*

### Opcja 2: Instalacja przez ADB
```bash
# Połącz się z adresem IP telewizora Android TV
adb connect <ADRES_IP_TV>:5555

# Zainstaluj APK
adb install -r salsa-tv-launcher.apk
```

### Opcja 3: Ustawienie jako domyślny launcher (`Launcher Manager` przez lokalny ADB)
1. Otwórz **Ustawienia > System i skróty TV** i wybierz **Launcher Manager** (na smartfonach użyj ustawień Ekranu głównego Androida).
2. Postępuj zgodnie z 3 krokami kreatora na TV: włącz **Opcje programisty i debugowanie sieciowe**, kliknij **Połącz**, a następnie **Ustaw jako HOME** (z ostrzeżeniem bezpieczeństwa i przywracaniem 1 kliknięciem).

---

## 🎮 Skróty Pilota

| Przycisk pilota | Działanie |
| :--- | :--- |
| **Strzałki (D-Pad)** | Szybka nawigacja między aplikacjami, kanałami i ustawieniami. |
| **OK / Środek** | Uruchamia wybraną aplikację lub odtwarza kanał IPTV. |
| **Długie naciśnięcie OK** | Otwiera menu zarządzania (Sortuj, PIN, Ukryj, Gry, Info/Odinstaluj). |
| **Klawisze numeryczne (`0–9`)** | **Szybki wybór kanału**: wpisz numer kanału na ekranie głównym, liście IPTV lub w odtwarzaczu (`OK` zatwierdza, `Wstecz` poprawia). |
| **Menu (`☰` Trzy kreski)** | Kontekstowe: otwiera **Ustawienia** na ekranie głównym, **Ustawienia IPTV** w IPTV (`INFO`/`GUIDE` dla OSD) oraz **Wirtualną Mysz** w Web/Grach. |
| **Głos / Asystent (`🎤`)** | Otwiera uniwersalne wyszukiwanie głosowe. |
| **Przycisk Ustawień** | Otwiera Centrum sterowania lub Ustawienia zgodnie z preferencją. |
| **Przycisk Wstecz** | Wraca do poprzedniego ekranu lub bezpiecznie pozostaje na ekranie głównym. |
| **Podwójne kliknięcie (`Double-tap • 2×`)** | **Ochrona Trybu Dzieci**: 1. kliknięcie na Ustawienia, Menu (`☰`), Profile, IPTV lub długie `OK` pokazuje 2-sekundową wskazówkę; 2. otwiera okno PIN. |

---

## 🛠️ Stos Technologiczny

* **Język**: [Kotlin](https://kotlinlang.org/)
* **Framework UI**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Architektura**: MVVM + Coroutines & StateFlow
* **Obrazy**: [Coil](https://coil-kt.github.io/coil/)
* **Odtwarzanie mediów**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 Wsparcie i Kontakt

Salsa TV Launcher to darmowe i przydatne narzędzie. W sprawie wsparcia, pytań lub sugestii skontaktuj się z nami pod adresem 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## 📄 Licencja i Prawa Autorskie

Zaprojektowano i stworzono przez **© Osama Salsa**.  
Repozytorium zawiera oficjalny skompilowany plik APK, dokumentację wielojęzyczną, dziennik zmian, zrzuty ekranu i zweryfikowane manifesty OTA (`version.json`).

<div align="center">
  <sub>Stworzone z ❤️ dla czystego, szybkiego i wolnego od reklam launchera na całym świecie.</sub>
</div>
