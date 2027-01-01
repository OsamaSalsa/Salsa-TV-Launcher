[English](README.md) | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | **Polski** | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa – Launcher na telewizor (v6.15)

**Pozbawiony reklam launcher i ekran główny dla Android TV z wbudowanym odtwarzaczem IPTV, centrum multimedialnym i obsługą Google TV. Działa również na telefonach i tabletach z Androidem.**

Zbudowany w języku Kotlin i Jetpack Compose. Zgodny z Androidem 8.0+ (Android TV, Google TV, przystawki TV oraz telefony i tablety).

![Ekran główny Salsa TV Launcher na Android TV](docs/screenshots/home_pl.jpg)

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

## Funkcje

Większość ekranów głównych Smart TV jest przepełniona banerami promocyjnymi, automatycznymi zwiastunami i sponsorowanymi wierszami. Salsa TV Launcher to launcher całkowicie wolny od reklam: nie wyświetla własnych reklam i nie zawiera żadnych pakietów analitycznych ani śledzących. Łączy codzienne narzędzia telewizyjne i mobilne w jednym lekkim centrum.

1. **Odtwarzacz IPTV z ulubionymi**: Odtwarzacz obsługujący wiele list M3U i przewodnik XMLTV EPG z ulubionymi za 1 kliknięciem na ekranie głównym, przełączaniem numerycznym 0–9 i inteligentnym przywracaniem (Następny kanał oraz automatyczne ponowienie po 15 sekundach). Trzykrotne naciśnięcie OK na pustej karcie IPTV odblokowuje ukryty prezent.
2. **YouTube TV (TV i Mobilny)**: Pełne środowisko YouTube TV Leanback w trybie TV i Mobilnym, ze stabilnością SurfaceView i H.264, przezroczystymi nakładkami i nazwami w 33 językach. W trybie Mobilnym przezroczysta nakładka D-Pad i Wstecz w prawym dolnym rogu ukrywa się podczas odtwarzania, pozostawiając dolne 15% wolne dla przycisku Pomiń reklamę i elementów sterujących.
3. **Pobieracz (Downloader)**: Szybki pobieracz plików i aplikacji APK zlokalizowany w 33 językach (np. Downloader i داونلودر), z instalacją APK za 1 kliknięciem i bezpośrednim zapisem w folderze Pobrane.
4. **Sklep na żywo (Live Store)**: Dynamiczny katalog aplikacji online bez sztywno zakodowanych list. Obejmuje przeglądarki internetowe, media społecznościowe, odtwarzacze i narzędzia w 9 kategoriach.
5. **Cztery portale gier i zakładki internetowe**: Graj w gry internetowe HTML5 z obsługą wirtualnej myszy na CrazyGames, Poki, Playhop i EasyGames (easy-games.io). Zakładki internetowe obejmują TechnoBaldy, YouTube Kids TV, Google i własne witryny z automatycznym pobieraniem ikon HD i automatyczną klawiaturą w polach tekstowych.
6. **Tarcza AdGuard DNS**: Lokalny filtr DNS oparty na VPN z dwoma trybami: Blokowanie reklam i trackerów oraz Tryb rodzinny chroniony kodem PIN. (Zewnętrzne witryny, YouTube i portale z grami mogą nadal wyświetlać własne reklamy stron trzecich).
7. **Wyszukiwanie głosowe i inteligentne wyszukiwanie rozmyte**: Przeszukuje jednocześnie zainstalowane aplikacje, kanały IPTV, wpisy w Sklepie oraz zapytania w sieci lub YouTube w 33 językach z tolerancją na literówki.
8. **Centrum Powiadomień, Przypomnień i Kalendarza Google**: Otwórz z ikony dzwonka na górnym pasku, aby przeglądać widok **Miesiąca**, **Całego dnia (24h)** i **Nadchodzących przypomnień**. Twórz lub edytuj wydarzenia z **Powiązanym alarmem** lub jako **Tylko wydarzenie**, synchronizuj własny Kalendarz Google dla każdego profilu (kalendarz urządzenia lub link `.ics`), automatycznie dodawaj święta religijne i państwowe Google oraz ukrywaj wpisy bez usuwania.

> Zobacz pełną historię wersji od v3.1 do v6.15 w pliku [CHANGELOG.md](CHANGELOG.md) oraz na stronie [Wydań GitHub](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases).

### Nowości w v6.15

Najnowsza stabilna wersja: **v6.15** (Build 90 • kompaktowe APK `8,17 MB` • zweryfikowane SHA-256)

* **Przeciąganie ikon docka, tapety na GitHub i Inputs (v6.15)**: Przytrzymaj i przeciągnij ikony dolnego docka w trybie mobilnym **bez menu** (zapisywane per profil, RTL/LTR); wszystkie **202 tapety** przeniesiono na GitHub z miniaturami i podpisem tytułu/autora w pokazie slajdów; większe ikony mobilne z 2-liniowymi podpisami i nowe logo; pływające menu **Inputs** ze standardową ikoną Android TV oraz kategoria chrześcijańska 4K.
* **Poprawka Live UI i natychmiastowa obsługa pilota (v6.11)**: Naprawiono D-pad w Live UI Settings, usunięto zduplikowane pętle zorzy, zapobieżono zamykaniu w trybie dziecięcym i zwolniono fokus przy wyjściu.
* **Pełne odzyskiwanie fokusu w całej aplikacji (v6.09 i v6.11)**: Po wyjściu z Ustawień, Pogody, Ekonomii, Sportu, Wiadomości, Alertów, Sieci, IPTV, Wyszukiwarki, Profili lub Live UI fokus wraca do źródłowej ikony; wbudowane podpowiedzi bez `PopupWindow` i poprawiona obsługa klawiszy w odtwarzaczu IPTV i alarmach.
* **Krótsze nazwy menu i czcionka Cairo (v6.11)**: Krótsze etykiety górnego menu w **33 językach** umieszczone tuż pod ikoną, z czcionką **Cairo** dla arabskiego.
* **Kreator konfiguracji (v6.08–v6.11)**: Aktywne dynamiczne tło przyciemnione o **50%** z półprzezroczystymi blokami o widoczności **80%** (`alpha = 0.80f`), zwinięty wybór języka, Launcher Manager w poziomie w razie potrzeby oraz 2-kolumnowy wybór ulubionych kanałów.
* **Pokaz slajdów 4K, RSS i synchronizacja (v6.08–v6.10)**: Pokaz slajdów 4K co 15 min z płynnym przejściem, **80%** widoczności tła, czarne bezramkowe karty (`0dp`, `50%`), **Menedżer źródeł RSS/Atom**, świece `12H` w Ekonomii, auto-sync Google Calendar co 15 min, dźwięk startowy offline i zgodność z Play Protect.

---

## Ekran główny i personalizacja

* **Czysty ekran główny**: Dolna siatka nie posiada zbędnego przycisku edycji. Zmieniaj kolejność aplikacji przez długie naciśnięcie OK na telewizorze lub przeciąganie w trybie Mobilnym. Kursor telewizora parkuje niewidocznie, a główny zegar zmniejsza się do kompaktowego górnego paska po przewinięciu powyżej 240dp.
* **Płaski design wizualny**: Płaskie ramki i wyraziste podświetlenia zaznaczenia na każdym ekranie, karcie, oknie dialogowym i przycisku, bez cieni i rozmytych poświat.
* **Układ, przezroczystość szkła i kolory**: Wybierz ikony górnego paska (Centrum sterowania, Bezpośrednie ustawienia lub Oba) oraz włączaj lub ukrywaj etykiety górnego menu (domyślnie ukryte). Dostosuj pozycję startową aplikacji (6 poziomów, domyślnie 450), od 3 do 7 ikon w wierszu oraz przezroczystość od 10% do 100%. Dostępne również: dynamiczne kolory Material You, 8 odcieni akcentu na profil oraz podręczne menu ustawień Live UI na ekranie głównym.
* **Wielojęzyczny zegar, data i powitania**: Pełny interfejs i typografia w 33 językach, w tym Cairo dla arabskiego i Playpen Sans Arabic / Comic Relief dla dzieci. Formaty zegara 12h lub 24h z opcjonalnymi sekundami i 3 rozmiarami. Międzynarodowe lub amerykańskie formaty daty oraz zmieniające się co godzinę powitania.
* **Tryb Mobilny i pasek szybkiego dostępu**: Zaprojektowany dla telefonów i tabletów z Androidem oprócz telewizorów. Wysuwaj pionowy pasek szybkiego dostępu w orientacji poziomej lub korzystaj ze stałego dolnego paska w pionie. Aplikacje zewnętrzne i mobilne pojawiają się z ikonami bez ramek i obsługują bezpośrednie sortowanie dotykiem.
* **Dolny pasek informacyjny na żywo (opcjonalny)**: Domyślnie wyłączony i ukryty w Trybie Dziecięcym. Włącz go w ustawieniach Live UI, aby wyświetlać płynny pasek na dole ekranu głównego. Przełącza się między wyróżnionymi kolorem Wiadomościami z ostatniej chwili, Gospodarką (indeksy giełdowe, 4 waluty i 4 kryptowaluty/metale z zielonymi i czerwonymi strzałkami oraz wydarzenia kalendarza ekonomicznego z flagami państw), Sportem (nagłówki piłkarskie i 3 ostatnie mecze w lidze z herbami klubów) i Pogodą (komunikat i prognoza na 5 dni z mini-ikonami). Nawigacja D-padem i dotykiem pozostaje w pełni swobodna.

---

## Wydajność

* **Szybkie równoległe wstępne ładowanie**: Pakiety aplikacji, ikony i banery są dekodowane jednocześnie na procesorach wielordzeniowych podczas uruchamiania, zapewniając błyskawiczną reakcję.
* **Płynne przejścia w 60 kl./s**: Sprzętowe przejścia zaznaczenia graphicsLayer trwają zaledwie 110 ms, a lekkie gradienty radialne zapewniają płynne przewijanie nawet na podstawowych przystawkach TV.
* **Niewielki rozmiar (około ~8.17 MB)**: Optymalizacja kodu R8, kompresja banerów WebP i brak zbędnych plików zapewniają niezwykle lekki rozmiar instalacji. Aplikacja nie uruchamia w tle żadnych usług analitycznych ani śledzących.

---

## Wygaszacz ekranu i tryb uśpienia otoczenia

* **Przekazanie na zewnątrz (wyłączone)**: Zwalnia blokadę FLAG_KEEP_SCREEN_ON, umożliwiając przejęcie kontroli przez wygaszacz ekranu Android TV lub zewnętrzną aplikację nastrojową.
* **Wbudowane uśpienie otoczenia (włączone)**: Domyślny czas bezczynności to 10 minut, z opcjami 2, 5, 10, 15 i 30 minut oraz natychmiastowym podglądem na żywo. Dostępnych jest pięć trybów:
  * **Tryb zegara (8 motywów)**: Klasyczny minimalistyczny, Szmaragdowa zorza polarna (lustrzany zegar i widżety pogody), Pierścienie aktywności technologicznej (RAM, pamięć i CPU), Królewski złoty chronograf (ruchome wskazówki, subtarcze i znak wodny korony) oraz 4 urocze budziki kawaii dopasowane do Trybu Dziecięcego.
  * **Tapety 4K i informacje**: Gradient pod kątem 45 stopni prezentuje krajobrazy 4K lub zorze polarne (9 palet) wraz z zegarem, datą i powitaniem.
  * **Wideo kinowe i lokalne odtwarzanie USB (m.youtube.com i Media3)**: 5 gotowych nastrojowych wideo, własne adresy URL lub identyfikatory YouTube, buforowane oficjalne tytuły YouTube w języku aplikacji oraz lokalne lub pamięciowe pliki wideo przez Storage Access Framework (SAF).
  * **Pokaz slajdów**: Odtwarza foldery z pamięci lokalnej lub USB, wybrane zdjęcia lub pakiety 4K. Opcje ruchu: Ken Burns, łagodny zoom i statyczny. 6 przejść, 7 nakładek cząsteczek (śnieg, świetliki, deszcz, jesienne liście, sakura, gwiazdy, bokeh), muzyka w tle lub MP3 i ściemnianie nocne.
  * **Inteligentne panele informacyjne i ruchomy tekst (12 motywów)**: Automatycznie przełącza panele Pogody, Wiadomości, Gospodarki i Sportu lub wyświetla 12 animowanych teł z tekstem, lektorem TTS i spokojną muzyką.

---

## Profile, Tryb Dziecięcy i kontrola prywatności

* **Profile dla wielu użytkowników**: Każdy użytkownik posiada oddzielne preferencje koloru akcentu, tapety, wygaszacza ekranu, języka, list i ulubionych IPTV, miasta pogody oraz ulubionych drużyn. Każdy profil ustala również otwarty, chroniony kodem PIN lub ukryty dostęp do aplikacji, gier, stron www, IPTV, ustawień i Live UI.
* **Tryb Dziecięcy z obowiązkowym kodem PIN**: Dostępne cztery motywy: Tęczowy jednorożec, Magiczny ogród, Odkrywca kosmosu i Dżungla dinozaurów (motywy 1920×1080 z GitHub). Ochrona podwójnym dotknięciem (2×) zabezpiecza zastrzeżone przyciski, efekty dźwiękowe są radosne, a AdGuard DNS automatycznie blokuje treści rodzinne.
* **Kody PIN i odzyskiwanie administratora**: Brak domyślnego kodu PIN (stary kod 1234 został usunięty). Utworzenie kodu PIN wymaga jego dwukrotnego wpisania. Opcje obejmują blokadę wejścia do profilu, zaszyfrowaną kopię zapasową i przywracanie JSON (z hasłem lub wyłączeniem PIN) oraz Główny PIN Administratora do odzyskiwania dostępu.
* **Menedżer pamięci aplikacji i 10 skrótów systemowych**: Przeglądaj aplikacje posortowane według rozmiaru APK (MB), odinstalowuj nieużywane programy i uzyskaj bezpośredni dostęp do Wi-Fi, Ethernetu, Wyświetlacza, Dźwięku, Daty i godziny, Opcji programisty, Ustawień systemu, Informacji o aplikacji, Pamięci i Launcher Managera przez lokalne ADB.

> **Ważna uwaga dotycząca Trybu Dziecięcego i Ochrony Rodziny**: Wyjście z trybu ochrony rodziny wewnątrz launchera wymaga podania 4-cyfrowego kodu PIN. Sam launcher nie jest jednak w stanie powstrzymać dziecka przed wyjściem za pośrednictwem innej zainstalowanej aplikacji lub przycisku Home na pilocie. Aby temu zapobiec, ustaw Salsa TV Launcher jako domyślną aplikację ekranu głównego urządzenia i zablokuj również Ustawienia systemowe kodem PIN blokady aplikacji.

---

## Zintegrowane panele informacyjne na żywo

Otwórz je z górnego paska lub z wygaszacza ekranu z panelami:

* **Pogoda na żywo**: 4-etapowa prezentacja w układzie poziomym zaczyna się od animowanego nieba; przesuń w górę, aby zobaczyć karty prognozy. Zawiera tryb pionowy, prognozę 7-dniową, dane godzinowe, bezpośrednie wyszukiwanie miast i wykrywanie GPS, w °C lub °F.
* **Centrum wiadomości na żywo**: Układ redakcyjny z pełnymi kartami w 5 unikalnych kategoriach w 33 językach, z opcjonalnym lektorem głosowym (TTS).
* **Panel gospodarczy**: Wskaźniki rynkowe w czasie rzeczywistym, kursy walut i indeksy finansowe w przejrzystym układzie dla telewizora.
* **Centrum sportowe na żywo dla 9 dyscyplin (365Scores)**: Wyniki na żywo, szanse na zwycięstwo, tabele ligowe, najlepsi strzelcy, nagłówki i dynamiczne tła stadionów dla piłki nożnej, koszykówki, tenisa, piłki ręcznej, siatkówki, futbolu amerykańskiego, hokeja na lodzie, baseballu i rugby.
* **Powiadomienia i Kalendarz Google**: Planer miesięczny, 24-godzinny dzienny i przypomnień na górnym pasku z alarmami, synchronizacją dla każdego profilu, automatycznymi świętami Google i ukrywaniem bez usuwania.

---

## Bezpieczeństwo i uprawnienia

Salsa TV Launcher nie zawiera pakietów analitycznych ani śledzących i przestrzega ścisłych zasad prywatności na urządzeniu:

* **Domyślnie HTTPS** (`network_security_config.xml`): Niezaszyfrowany ruch HTTP jest globalnie wyłączony (cleartextTrafficPermitted="false"), z wyjątkiem ściśle określonych przypadków dla przestarzałych transmisji.
* **Bezpieczne przeglądanie w WebView**: Ochrona Google Safe Browsing jest włączona we wbudowanych modułach WebView (EnableSafeBrowsing=true) z wyłączeniem wysyłania telemetrii (MetricsOptOut=true).
* **Zweryfikowane aktualizacje OTA**: AppUpdateManager sprawdza version.json i wydania na GitHubie. Przed instalacją weryfikuje sumę kontrolną SHA-256, nazwę pakietu i zgodny certyfikat podpisu APK.
* **Brak inwazyjnych uprawnień do pamięci lub multimediów**: Nie wymaga MANAGE_EXTERNAL_STORAGE ani READ_MEDIA_*. Tapety, pokazy slajdów, wideo i audio korzystają z natywnego selektora zdjęć Androida bez uprawnień oraz Storage Access Framework (SAF). Pobrane pliki są zapisywane w folderze Pobrane za pośrednictwem MediaStore na Androidzie 10+.

| Uprawnienie | Dlaczego jest potrzebne |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Strumieniowanie kanałów IPTV, ładowanie pogody, wiadomości, gospodarki i sportu, katalogu Sklepu oraz aktualizacji OTA z GitHuba. |
| `ACCESS_COARSE_LOCATION` | Przybliżona lokalizacja na poziomie miasta dla lokalnego widżetu pogody i panelu (opcjonalnie). Brak stałego śledzenia GPS. |
| `RECORD_AUDIO` | Opcjonalne. Używane wyłącznie przy wyszukiwaniu głosowym do wyszukiwania aplikacji, kanałów IPTV lub zapytań w sieci. |
| `REQUEST_INSTALL_PACKAGES` | Używane wyłącznie po wyraźnym zainstalowaniu pliku APK przez Pobieracz, Sklep lub narzędzie do aktualizacji. |
| `REQUEST_DELETE_PACKAGES` | Używane wyłącznie po jawnym dotknięciu przycisku Odinstaluj w Menedżerze pamięci lub Zarządzaniu aplikacjami. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Używane tylko po włączeniu lokalnej tarczy AdGuard DNS / Ochrony Rodziny, która kieruje zapytania DNS do AdGuard DNS bez zewnętrznych serwerów. |
| `RECEIVE_BOOT_COMPLETED` | Uruchamia launcher i przywraca opcjonalną ochronę DNS po ponownym uruchomieniu urządzenia. |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `VIBRATE` | Opcjonalne. Używane wyłącznie po przypisaniu alarmu przypomnienia do wydarzenia w kalendarzu. |
| `READ_CALENDAR` & `WRITE_CALENDAR` | Opcjonalne. Używane wyłącznie po połączeniu przez profil własnego konta Kalendarza Google na urządzeniu. |

---

## Zrzuty ekranu

<div align="center">

| Ekran główny i poświata otoczenia | Tapety 4K i własne zdjęcia |
| :---: | :---: |
| ![Ekran główny Salsa TV Launcher z poświatą otoczenia](docs/screenshots/home_screen.png) | ![Siatka tapet 4K w Salsa TV Launcher](docs/screenshots/wallpaper_grid.png) |

| Zintegrowany odtwarzacz IPTV | Sklep z aplikacjami |
| :---: | :---: |
| ![Odtwarzacz IPTV w Salsa TV Launcher](docs/screenshots/iptv_player.png) | ![Ekran Sklepu w Salsa TV Launcher](docs/screenshots/store_screen.png) |

| Portale z grami | Pobieracz (Downloader) |
| :---: | :---: |
| ![Portale z grami webowymi w Salsa TV Launcher](docs/screenshots/gaming_portals.png) | ![Ekran Pobieracza w Salsa TV Launcher](docs/screenshots/mini_downloader.png) |

| Ustawienia i skróty TV | Wygaszacze nastrojowe |
| :---: | :---: |
| ![Ekran ustawień i skrótów telewizyjnych](docs/screenshots/settings_screen.png) | ![Tryby nastrojowego wygaszacza ekranu](docs/screenshots/screensaver_modes.jpg) |

| Centrum wiadomości | Centrum sportowe na żywo |
| :---: | :---: |
| ![Centrum wiadomości na żywo w Salsa TV Launcher](docs/screenshots/news_center.png) | ![Centrum sportowe na żywo na Android TV](docs/screenshots/sports_hub.png) |

| Panel gospodarczy | Pogoda na żywo |
| :---: | :---: |
| ![Panel gospodarczy na Android TV](docs/screenshots/economic_dashboard.png) | ![Ekran pogody na żywo na Android TV](docs/screenshots/weather_screen.png) |

| Wyszukiwanie głosowe i uniwersalne |
| :---: |
| ![Wyszukiwanie uniwersalne i głosowe w Salsa TV Launcher](docs/screenshots/voice_search.png) |

| Dolny pasek informacyjny na żywo |
| :---: |
| ![Dolny pasek informacyjny na żywo na dole ekranu głównego](docs/screenshots/home_news_ticker.png) |

| Ustawienia trybu Mobilnego | Launcher w trybie Mobilnym |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Ustawienia trybu Mobilnego w Salsa TV Launcher" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Salsa TV Launcher działający w trybie Mobilnym na telefonie" /> |

</div>

---

## Instalacja

> **Uwaga dotycząca platformy**: Salsa TV Launcher działa natywnie na Android TV, Google TV i przystawkach TV z nawigacją pilotem D-pad. Obsługuje również telefony i tablety z Androidem w trybie Mobilnym z sortowaniem dotykowym, orientacją pionową, poziomą i automatyczną, bezramkowymi ikonami oraz dolnym dokiem (pion) lub wysuwanym paskiem bocznym (poziom). Narzędzia wyłącznie dla telewizorów, takie jak Launcher Manager przez lokalne ADB i skróty pilota, są przeznaczone dla odbiorników TV. Na telefonach i tabletach ustaw domyślny launcher w standardowych ustawieniach aplikacji domowej Androida.

### Opcja 1: Bezpośrednie pobranie APK

Pobierz najnowszy plik APK na swój telewizor z Android TV lub urządzenie mobilne:

👉 **[Pobierz najnowszy plik APK Salsa TV Launcher](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Krótki link Downloader (kod AFTVnews 8829018)**: [https://aftv.news/8829018](https://aftv.news/8829018) *(zewnętrzny skracacz linków Downloader)*

**Suma SHA-256 (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### Opcja 2: Instalacja przez ADB

```bash
# Połącz się z adresem IP swojego Android TV
adb connect <YOUR_TV_IP_ADDRESS>:5555

# Zainstaluj plik APK
adb install -r salsa-tv-launcher.apk
```

### Opcja 3: Ustawienie jako domyślny launcher ekranu głównego

Użyj wbudowanego narzędzia Launcher Manager przez lokalne ADB bez potrzeby korzystania z komputera:

1. Otwórz Ustawienia > Skróty systemowe i TV w Salsa TV Launcher i wybierz Launcher Manager. Na telefonie wybierz Ustaw domyślny launcher w ustawieniach Androida.
2. Postępuj zgodnie z 3-etapowym kreatorem na TV: włącz Opcje programisty i debugowanie USB/sieciowe, dotknij Połącz (zaznacz «Zawsze zezwalaj» na telewizorze), a następnie wybierz «Set as HOME».

Aplikacja wyświetla ostrzeżenie bezpieczeństwa przed wyłączeniem domyślnego launchera fabrycznego. W każdej chwili możesz przywrócić oryginalny launcher jednym dotknięciem.

---

## Skróty na pilocie zdalnego sterowania

| Przycisk pilota | Działanie |
| :--- | :--- |
| **Strzałki kierunkowe (D-pad)** | Szybka i płynna nawigacja między aplikacjami, kanałami i ustawieniami. |
| **OK / Środek D-pada** | Uruchamia wybraną aplikację lub włącza kanał IPTV. |
| **Długie naciśnięcie OK** | Otwiera menu zarządzania aplikacją i kanałem: zmiana kolejności, blokada PIN, ukrycie, przeniesienie do Gier, informacje o aplikacji i odinstalowanie. |
| **Klawisze numeryczne (0–9)** | Szybkie przełączanie: natychmiastowe przejście do numeru kanału IPTV z ekranu głównego, listy kanałów lub odtwarzacza. Naciśnij OK, aby potwierdzić, lub Wstecz, aby poprawić. |
| **Przycisk Menu (☰)** | Kontekstowy: otwiera Ustawienia na ekranie głównym, Ustawienia IPTV w odtwarzaczu (gdzie INFO lub GUIDE przełącza nakładkę odtwarzacza) oraz Tryb Wirtualnej Myszy na portalach www i w grach. |
| **Przycisk ustawień (KEYCODE_SETTINGS)** | Otwiera szybkie Centrum sterowania lub przechodzi bezpośrednio do Ustawień, zależnie od wybranej opcji górnego paska. |
| **Wstecz (Back)** | Wraca do poprzedniego ekranu lub zatrzymuje się na ekranie głównym bez wychodzenia do systemu. |
| **Podwójne dotknięcie (2×)** | Ochrona Trybu Dziecięcego: pierwsze naciśnięcie Ustawień, Menu, Profili, IPTV lub długie OK wyświetla 2-sekundową podpowiedź. Drugie naciśnięcie w ciągu 2 sekund otwiera okno wprowadzania kodu PIN. |

---

## Stos technologiczny

* **Język programowania**: [Kotlin](https://kotlinlang.org/)
* **Framework UI**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Architektura**: MVVM z Coroutines i StateFlow
* **Obsługa obrazów**: [Coil](https://coil-kt.github.io/coil/)
* **Odtwarzanie multimediów**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## Wsparcie i kontakt

Salsa TV Launcher jest całkowicie darmowy. W celu uzyskania pomocy, zadania pytań lub zgłoszenia sugestii napisz na adres: [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## Licencja i prawa autorskie

Projekt i realizacja: © Osama Salsa. To repozytorium zawiera oficjalny skompilowany plik APK, wielojęzyczną dokumentację, dziennik zmian, zrzuty ekranu oraz zweryfikowane manifesty aktualizacji OTA (version.json).

## Najczęstsze pytania

### Jaka jest najnowsza wersja Salsa TV Launcher?
Najnowsza wersja to **v6.15** (Build 90, `8,17 MB`).

### Jak zainstalować przez aplikację Downloader?
Wpisz kod **`8829018`** (lub `https://aftv.news/8829018`) w Downloaderze, aby pobrać **v6.15**.

### Czy aplikacja jest darmowa, bez reklam i obsługuje IPTV?
Tak, jest darmowa, bez reklam i trackerów, z M3U/XMLTV EPG oraz **33 językami**.

**Słowa kluczowe**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `downloader-8829018`, `4k-slideshow-wallpaper`, `salsa-tv-launcher`

*Launcher Android TV, Google TV i IPTV bez reklam — Najnowsza wersja: v6.15 (8,17 MB).*

---
<div align="center">
  <sub>Stworzony z myślą o czystym, szybkim i wolnym od reklam doświadczeniu telewizyjnym na całym świecie.</sub>
</div>
