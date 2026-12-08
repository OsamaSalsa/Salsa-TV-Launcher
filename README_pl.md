[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | [Türkçe](README_tr.md) | **Polski** | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher v5.18

**Odkryj przyszłość domowej rozrywki dzięki nowoczesnemu, ultraszybkiemu i kinowemu interfejsowi TV.**

[![Android](https://img.shields.io/badge/Platform-Android%20TV-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-5.18-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Kotlin-100%25-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Ad-Free](https://img.shields.io/badge/Experience-100%25%20Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Download APK](https://img.shields.io/badge/Download-APK%20Release-FF0055?style=for-the-badge&logo=github)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)

<br>

### 📥 [Kliknij tutaj, aby pobrać najnowszą wersję APK (Gotową do instalacji)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)

<br>

<img src="docs/screenshots/home.png" alt="Salsa TV Launcher Main Preview" width="800"/>

</div>

---

## ✨ Przegląd

**Salsa TV Launcher** to nie kolejny zwykły ekran główny — to kompletny ekosystem rozrywki zaprojektowany od podstaw dla **Android TV oraz przystawek Smart TV Box**. Stworzony w 100% w języku **Kotlin** z wykorzystaniem **Jetpack Compose**, Salsa łączy płynną, kinową estetykę „Glassmorphism” z potężnymi wbudowanymi narzędziami, takimi jak natywny odtwarzacz **IPTV / Telewizji na żywo**, **Centrum Gier w Chmurze**, **Sklep z aplikacjami Salsa Store** oraz **Pobieracz (Downloader)** do bezpośredniej instalacji pakietów APK.

Zaprojektowany specjalnie pod obsługę pilotem telewizyjnym (nawigacja D-Pad), każdy element fokusu, animacja i przejście działa płynnie w 60 FPS bez przycięć.

---

## 🚀 Główne Funkcje

### 🆕 Co nowego w wersji 5.18
* **📺 Niezawodne parsowanie IPTV M3U i zlokalizowane błędy**: Ręczna obsługa do 5 przekierowań HTTP/HTTPS i względnych, usuwanie UTF-8 BOM, zachowywanie przecinków w nazwach kanałów, obsługa `#EXTGRP:` i `#EXTVLCOPT` oraz komunikaty błędów we wszystkich 21 językach.
* **🧭 Stabilność cyklu życia i płynna zmiana języka**: ViewModele powiązane z Activity z prawidłowym czyszczeniem, zachowanie aktywnego ekranu i sekcji Ustawień po zmianie języka, jednokrotne sprawdzanie aktualizacji na proces oraz zweryfikowane przestawianie D-Pad.
* **📦 Wersja 5.18 gotowa do aktualizacji przez GitHub Releases**: Czysta dystrybucja OTA przez **GitHub Releases (`releases/latest/download/salsa-tv-launcher.apk`)** bez pliku APK w katalogu głównym.

### 🆕 Co nowego w wersji 5.13
* **🌍 Dynamiczne Nazwy i Kafelki w 21 Językach (YouTube, Pobieracz, TechnoBaldy)**: `Pobieracz (Downloader)` został oficjalnie przemianowany na **Pobieracz (Downloader)**, a **YouTube**, **Pobieracz**, **TechnoBaldy** i wbudowane portale automatycznie dostosowują się do wszystkich 21 języków.
* **🧠 Inteligentne Wyszukiwanie Wielojęzyczne z Tolerancją Błędów i Słowami Podobnymi**: Wyszukuje jednocześnie w 21 językach, rozpoznaje literówki (`yutube`, `downloder`) oraz podobne słowa w Aplikacjach, Wyszukiwaniu Głosowym, Sklepie Salsa i IPTV.
* **📦 Czysta Dystrybucja przez GitHub Releases**: Pobieranie APK i aktualizacje OTA odbywają się bezpośrednio z **GitHub Releases (`releases/latest/download/salsa-tv-launcher.apk`)**.

### 🆕 Co nowego w wersji 5.10
* **🏠 Czysty monit o Domyślny Launcher przy starcie (ADB wyłącznie w Ustawieniach)**: Przy pierwszym uruchomieniu aplikacja prosi wyłącznie o ustawienie jako **Domyślny Launcher** przez standardowe okna systemu Android — bez wyskakującego ADB na starcie. Lokalny **Menedżer Launchera (ADB)** znajduje się wyłącznie w **Ustawienia > System i skróty TV**.
* **🧸 Ochrona Trybu Dziecka przez Podwójne Kliknięcie (`Double-tap`) i Poradnik Pilota**: W Trybie Dziecka pojedyncze naciśnięcie Ustawień, Menu (`☰`), zmiany profilu, IPTV lub przytrzymanie `OK` pokazuje spokojny **2-sekundowy** komunikat; podwójne kliknięcie (`Double-tap`) w ciągu 2 sekund otwiera okno PIN — dodane do **Przewodnika po pilocie TV** we wszystkich 21 językach.
* **📁 Uprawnienia plików i pamięci, własne tapety i pobieranie plików**: Zarządzaj **Uprawnieniami plików i pamięci** oraz wybieraj **Własną tapetę** z pamięci urządzenia zarówno w **Ustawieniach**, jak i w **Szybkim Centrum Sterowania**, plus zapis ogólnych plików w folderze `Downloads` w **Pobieracz (Downloader)**.

### 🆕 Nowości w wersji 3.4
* **🎨 Nowa świecąca ikona mobilna SalsaTV oraz baner HD TV / ekran startowy**: Odświeżony wygląd z nową adaptacyjną ikoną SalsaTV dla urządzeń mobilnych oraz ostrym banerem 16:9 HD dla Android TV i ekranu startowego.
* **🧸 Pełna arabska czcionka Kids Mode (`Playpen Sans Arabic`) i regulowana pozycja startowa aplikacji**: Pełna zmienna czcionka **Playpen Sans Arabic** dla arabskiego Kids Mode, domyślny odstęp startowy aplikacji dopasowany do trybu standardowego (`450dp`) z płynnym zwijaniem górnego paska podczas przewijania oraz regulacja **Pozycji startowej aplikacji** na żywo w Kids Live UI.
* **🎛️ Kompaktowe Centrum Sterowania**: Usunięto długie wbudowane panele podrzędne kolorów i motywów, dzięki czemu Centrum Sterowania jest krótkie, przejrzyste i błyskawiczne przy zachowaniu szybkiej zmiany stylu tapety i wygaszacza.
* **🏆 Centrum Sportowe na żywo z 9 dyscyplinami**: Skoncentrowane na **9 głównych sportach** (Piłka nożna, Koszykówka, Tenis, Piłka ręczna, Siatkówka, Futbol amerykański, Hokej na lodzie, Baseball i Rugby).
* **⚡ Lżejszy plik APK (~5,4 MB), płynniejsze 60fps i wzmocnione bezpieczeństwo**: Zmniejszono rozmiar APK do **~5,4 MB** dzięki kompresji WebP i usunięciu ponad 2 100 nieużywanych napisów oraz zbędnego kodu; zoptymalizowano animacje wyszukiwania głosowego i listy, wzmocniono WebView, walidację kopii zapasowych (bez PIN-ów, limit 5 MB) oraz zgodność TV i mobile.

### 📦 Najważniejsze funkcje wersji 3.2
* **🕒 Zunifikowany Wygaszacz Zegara z 8 Motywami (w tym 4 Dziecięce Motywy Kawaii)**: Wszystkie zegary połączone w jednym trybie **Zegar**: **Klasyczny Minimalistyczny**, **Szmaragdowa Zorza z Odbiciem** (z **prawdziwym pionowym odbiciem lustrzanym na żywo cyfr godziny i sekund** wyrównanym tuż pod linią bazową, które zmienia się z czasem i płynnie zanika w dół), **Pierścienie Aktywności Tech** (wskaźniki RAM/Pamięci/CPU na żywo), **Królewski Złoty Chronograf** (płynne wskazówki analogowe, podtarcze TEMP/RAM/DISK na żywo oraz złoty **emblemat z koroną Salsa TV** na tarczy za wskazówkami i jako subtelny półprzezroczysty znak wodny 15% na całym ekranie) oraz **4 motywy budzika Kawaii dla dzieci** automatycznie dopasowane do tła Trybu Dziecka.
* **🔐 Uprawnienia Profilu dla Ustawień i Wyglądu na Żywo (`Live UI`)**: Niezależnie ustaw dla każdego profilu dostęp do **Ustawień i Centrum Sterowania** (Menu, górny pasek, Centrum Sterowania) oraz **Ustawień Wyglądu na Żywo** jako **Otwarte**, **Zablokowane PIN-em** lub **Ukryte**.
* **🎛️ Pełnoekranowe Centrum Sterowania i Domyślna Dynamiczna Zorza**: **Animowana dynamiczna zorza** oraz obie ikony (**Ustawienia + Centrum Sterowania**) są aktywne domyślnie; zawiera **przełącznik wejść TV (HDMI / Tuner / AV)**, **Bluetooth i sparowane urządzenia** oraz **Podstawowe ustawienia** w 21 językach.
* **👤 Pełna Izolacja Profili**: Każdy profil zachowuje własny **Wygaszacz**, **ręczne miasto i jednostkę °C/°F Pogody** oraz **ulubione ligi i kluby sportowe**.
* **⚡ Płynny Silnik 60fps, Wzmocnione WebView i Płynne `m.youtube.com`**: Wyeliminowane zbędne rekompozycje przy pełnej jakości dynamicznych tapet, płynne odtwarzanie `m.youtube.com`, blokada nieskończonych pętli przeładowania offline, ścisła weryfikacja domen YouTube, 100% tłumaczeń dla 21 języków i lżejszy plik APK (~5,6 MB).

### 📦 Najważniejsze funkcje wersji 3.15
* **🏆 Centrum Sportowe Multi-Sport na Żywo (10 Dyscyplin — 365Scores)**: Ekran piłki nożnej rozbudowano w pełne **Centrum 10 Dyscyplin**: **Piłka nożna** (domyślna strona główna), **Koszykówka** (NBA, EuroLeague), **Tenis** (ATP/WTA), **Piłka ręczna**, **Siatkówka**, **Futbol amerykański** (NFL), **Hokej na lodzie** (NHL), **Baseball** (MLB), **Rugby** i **Krykiet** — wyniki na żywo, prawdopodobieństwa, filtry lig, tabele, liderzy, wiadomości, **animowane dynamiczne tła stadionowe** oraz **Wygaszacz Sportowy**.
* **🌌 Animowane Tła Dynamiczne i 9 Palet Aurora**: Ulepszone tła **Dynamic Aurora Live** z **9 paletami kolorów** oraz dedykowane animowane tła na **Ekranie głównym**, w **Trybie Dziecka**, **Wiadomościach**, **Centrum Sportowym**, **Ekonomii** i **Ekranie Tekstowym**.
* **🧸 Dopracowany Tryb Dziecka (`Kids Mode`), Pastelowe Kafelki i Kompaktowe IPTV**: **Okrągła ikona Profilu** pozostaje widoczna podczas przewijania, kafelki ulubionych kanałów mają **wyraźne, jasne kolory pastelowe** dopasowane do ramki, uproszczono **Ustawienia Live UI dla Dzieci** i zastosowano **kompaktowe strzałki zmiany kanału** w dziecięcym odtwarzaczu IPTV.
* **📊 Pasek Informacji Technicznych na Żywo i Skrót w Górnym Pasku**: Szklany pasek parametrów (**Urządzenie, Sieć, RAM, Pamięć, CPU, Temperatura, Czas pracy, Bluetooth, Zasilanie**) oraz **kompaktowe podsumowanie 3–4 wskaźników** w górnym pasku po przewinięciu.
* **🌤️ 3-Etapowy Ekran Pogody i Czyste Wyszukiwanie Miast**: Płynny układ 3-etapowy (bieżąca pogoda, prognoza 7-dniowa, szczegóły godzinowe) z wyszukiwaniem i GPS bez zbędnych sugestii miast.
* **📰 Większe Karty Wiadomości i Lektor w Wygaszaczu**: Usunięto nachodzącą ramkę „Następny artykuł” i dolny pasek aktualizacji, powiększając zdjęcia i nagłówki; **Lektor Wiadomości (TTS)** działa w Centrum Wiadomości i wygaszaczu.
* **🎬 Oficjalne Tłumaczenia Tytułów YouTube i 5 Filmów Tła**: **5 wbudowanych strumieni** `m.youtube.com` (oraz lokalne wideo z USB/`Media3`) z automatycznym pobieraniem **oryginalnych tytułów** i **oficjalnych tłumaczeń YouTube** — bez tłumaczenia AI i bez kluczy API w APK.
* **🌐 Nowe Skróty Web (`TechnoBaldy`, `YouTube Kids TV`) i Brak Kluczy API**: Dodano **TechnoBaldy** i **YouTube Kids TV** oraz usunięto wszelkie pola `API_KEY` / `GEMINI_API_KEY` z `BuildConfig`.

### 📦 Najważniejsze funkcje wersji 3.1
* **🧸 Tryb Dzieci (`Kids Mode`) i 4 Motywy z GitHuba (`Tęczowy Jednorożec`, `Magiczny Ogród`, `Kosmiczny Odkrywca`, `Dżungla Dinozaurów`)**: Twórz profile dziecięce zabezpieczone **obowiązkowym 4-cyfrowym kodem PIN** (ustawianym przy tworzeniu) do otwierania Ustawień i menu edycji. Oferuje radosny układ z górnym paskiem zawierającym **tylko Ustawienia** (Zegar, Pogoda, Data i przycisk Ustawień), czcionkami **Playpen Sans Arabic** / **Comic Relief**, oryginalnymi ikonami aplikacji i banerami TV bez zmian, automatycznie włączoną **Ochroną Rodzinną DNS** oraz **4 motywami dziecięcymi**, których tapety `1920×1080` pobierają się bezpośrednio z GitHuba (`/kids_themes/`).
* **🛒 100% Katalog na Żywo w Salsa Store (Zero Zapisanych Nazw Aplikacji)**: Usunięto wszystkie lokalnie zapisane listy aplikacji — **Salsa Store** za każdym razem pobiera nazwy aplikacji, ikony, opisy i linki na żywo online, prezentując je w natywnym interfejsie kategorii TV: **Przeglądarki internetowe** na pierwszym miejscu, następnie **Media społecznościowe**, a potem pozostałe działy.
* **⌨️ Automatyczna Klawiatura Ekranowa dla Pól Tekstowych i Wyszukiwania na Stronach WWW (Poza YouTube)**: Kliknięcie dowolnego pola wyszukiwania lub wprowadzania tekstu (`<input>`, `<textarea>`, `contenteditable` lub pole szukania) na stronach i w aplikacjach webowych automatycznie otwiera natywny pasek wprowadzania oraz domyślną klawiaturę ekranową Android TV i wpisuje tekst bezpośrednio na stronie (z wyłączeniem **YouTube**, który zachowuje własną klawiaturę).
* **🔐 System PIN dla Każdego Profilu, Podwójne Potwierdzenie, Blokada Wejścia i `Master PIN` Administratora**: Usunięto domyślny kod PIN (`1234`). Przed zablokowaniem aplikacji lub sekcji należy utworzyć 4-cyfrowy PIN, **wpisując go dwukrotnie w celu potwierdzenia**. PIN jest zawsze ukryty (`••••`), zmiana lub usunięcie wymaga podania starego kodu, każdy profil posiada opcję **Zablokuj wejście do profilu kodem PIN**, a profil **`Main` jest nieusuwalnym Administratorem (`Admin`)**, którego kod działa jako **`Master PIN Code`** pozwalający wejść na każdy profil i zmienić jego ustawienia w razie zapomnienia kodu.
* **🎙️ Ulepszone Wyszukiwanie Głosowe Android TV**: Bezpośrednie połączenie z usługą rozpoznawania mowy Android TV (`katniss`) z dłuższym czasem nasłuchu mikrofonu pilota Bluetooth i automatycznym ponawianiem.
* **🏠 Wbudowany `Launcher Manager` (Domyślny HOME przez lokalne ADB — bez zewnętrznego PC ani telefonu)**: Ustaw Salsa TV Launcher jako stały domyślny ekran główny HOME bezpośrednio z aplikacji przez lokalne ADB (`127.0.0.1:5555`) z zapisanym kluczem RSA, 3-etapowym kreatorem (`cmd package set-home-activity` z zapasowym `pm`), natychmiastową weryfikacją, przywracaniem fabrycznego launchera w 1 kliknięcie oraz systemowym oknem wyboru (**Ustawienia > System i skróty TV > Launcher Manager**).
* **👤 Profile Wielu Użytkowników, Dynamiczny Kolor Akcentu Motywu i Izolacja Ustawień (`Profiles / Users`)**: Twórz niezależne profile dla domowników — każdy z własnym **Dynamicznym Kolorem Akcentu Motywu** (8 kontrastowych odcieni dopasowanych do TV, które dynamicznie zastępują żółty/złoty kolor w powitaniu, ikonach sekcji Ekranu Głównego [Aplikacje, Gry, Web, IPTV], Ustawieniach, IPTV i obramowaniach fokusu), własnym **Wyglądem i Tapetą**, **Wygaszaczem Ekranu**, **Językiem**, **Ulubionymi i Kolejnością IPTV**, **Kolejnością Aplikacji / Web / Gier**, opcjonalnym **4-cyfrowym PIN-em Profilu** oraz **kontrolą widoczności sekcji** (Pokaż, Zablokuj PIN-em lub Ukryj **IPTV**, **Aplikacje**, **Web** lub **Gry**).
* **🔢 Szybkie Przełączanie Kanałów Cyframi (`0–9`) i Kontrastowe Numery Kanałów**: Wpisz numer kanału z pilota na Ekranie Głównym, w liście IPTV lub w odtwarzaczu, aby natychmiast przełączyć kanał — wspierane czytelnymi, kontrastowymi plakietkami numerów (czarne cyfry na półprzezroczystym białym tle).
* **🎞️ Lokalny Wygaszacz Wideo z Urządzenia / USB (`Media3 / ExoPlayer`)**: Oprócz czystych strumieni pełnoekranowych `m.youtube.com` bez żadnych nakładek, wybierz dowolny lokalny plik wideo z pamięci TV lub pendrive'a USB przez bezpieczny selektor bez uprawnień (`SAF`) dla płynnego zapętlania na pełnym ekranie.
* **📡 Wygaszacz Tekstowy Broadcast (12 Animowanych Motywów, Ciemne Dynamiczne Tła i Lektor Głosowy)**: 12 motywów studyjnych — 6 klasycznych oraz 6 nowych motywów kreatywnych (**Aurora Silk**, **Synthwave 80s**, **Cosmic Orbit**, **Royal Arabesque**, **Audio Studio Equalizer**, **Crystal Prism Hologram**) — z unikalną animacją, układem oraz **dedykowanym ciemnym dynamicznym tłem z kontrastowymi cieniami** + podglądy na żywo w Ustawieniach, edytowalne wiersze (`3–15s`), **Lektor Głosowy (TTS)** czekający na zakończenie czytania przed zmianą oraz opcjonalna muzyka tła lub lokalny plik MP3.
* **📺 Inteligentne Odzyskiwanie Błędów IPTV (`Następny Kanał` + 15s) i Sekretny Prezent 3× OK**: Gdy kanał IPTV nie działa, wyświetla przejrzysty ekran z jednym przyciskiem (**Następny Kanał**) oraz **15-sekundowym odliczaniem**, które automatycznie ponawia próbę. Dodatkowo 3× `OK` na pustej karcie IPTV odblokowuje wbudowane listy z animacją prezentu.
* **🛒 Top Kategorie Salsa Store i Czysty Wygaszacz Wideo `m.youtube.com`**: **Salsa Store** umieszcza **Przeglądarki WWW** i **Media Społecznościowe** na początku katalogu 9 kategorii sprawdzonych narzędzi i odtwarzaczy Android TV (z trybem offline); wygaszacz wideo odtwarza płynnie na pełnym ekranie przez `m.youtube.com` bez żadnych napisów ani nakładek.
* **🎨 Ustawienia UI na Żywo (`Live UI Settings`) — Bezpośredni Wybór Formatu Zegara**: Pływający pasek na ekranie głównym zawiera teraz osobny przełącznik **Formatu Zegara** (**`24h • 22:00`** / **`12h • AM/PM`**) obok rozmiaru zegara i formatu daty, wraz z podglądem na żywo tapet 4K, jasności, położenia aplikacji, siatki, przezroczystości, powitań, pogody, trybu nocnego, Material You i trybu lekkiego.
* **🖥️ Wygaszacz Paneli, Lektor Wiadomości i Ujednolicona Czysta Muzyka**: Wyświetlaj **Pogodę**, **Wiadomości**, **Ekonomię**, **Piłkę nożną** lub **Automatyczną zmianę**; wygaszacz Wiadomości wspiera **Lektora (TTS)** czytającego wszystkie 6 wiadomości przed przełączeniem, a wszystkie panele korzystają z tych samych krystalicznie czystych utworów (**Bossa Nova**, **Smooth Jazz**, **Calm Ocean Waves**, **Classic Chillout**, ambient i MP3) z automatycznym ściszaniem podczas czytania.
* **🌙 Domyślny Czas Wygaszacza 10 Minut**: Domyślny czas bezczynności zmieniono na **10 minut** (konfigurowalny: 2, 5, 10, 15, 30 min lub Wyłączony).
* **🖱️ Wirtualna Mysz od Krawędzi do Krawędzi, Kontekstowy Przycisk Menu (`☰`) i Wersja na Ekranie Startowym**: Kursor w portalach webowych i grach HTML5 sięga samej górnej i dolnej krawędzi; przycisk **Menu (`☰` Trzy Linie)** otwiera **Ustawienia** na ekranie głównym, **Ustawienia IPTV** w IPTV i przełącza **Wirtualną Mysz** w portalach webowych/grach; niezawodne długie przytrzymanie `OK`; odświeżona ikona **Salsa Store**; napis `v3.0` i **automatyczne aktualizacje GitHub OTA**.
* **🌐 Centrum 4 Paneli na Żywo, Portale Web i Silnik v3.0 w 21 Językach**: **Pogoda**, **Wiadomości** (21 języków, 5 działów), **Ekonomia i Rynki**, **Centrum Piłkarskie (365Scores)**, domyślne portale (**TechnoBaldy**, **YouTube TV**, **YouTube Kids TV**, **Google**, **CrazyGames**, **Poki**, **Playhop**, **EasyGames**), elastyczny górny pasek i lekki silnik v3.0 60 FPS.

### 🖥️ 1. Kinowy i Dynamiczny Ekran Główny
* **Inteligentny Fokus i Powiększenie:** Karty ożywają po najechaniu dzięki świecącym obramowaniom, miękkim cieniom i dynamicznemu skalowaniu.
* **Kontekstowy Nagłówek i Pogoda na Żywo:** Wyświetla poetyckie powitania dopasowane do pory dnia, zegar czasu rzeczywistego (12h/24h), stan sieci (Wi-Fi / Ethernet) oraz aktualną lokalną pogodę.
* **Ulubione i Szybkie Przypinanie:** Przypinaj ulubione aplikacje do paska szybkiego dostępu lub błyskawicznie zmieniaj ich kolejność.
* **Obsługa 21 Języków (LTR i RTL):** Pełna lokalizacja w **21 językach**, w tym polskim, angielskim, arabskim, niemieckim, francuskim, włoskim, rosyjskim, hiszpańskim, portugalskim, tureckim, niderlandzkim, greckim, indonezyjskim, wietnamskim, tajskim, chińskim, japońskim, koreańskim, hindi, urdu oraz perskim.

<div align="center">
  <img src="docs/screenshots/home_screen.png" alt="Home Screen" width="48%"/>
  <img src="docs/screenshots/wallpaper_grid.png" alt="Wallpaper and Grid" width="48%"/>
</div>

---

### 📺 2. Wbudowany Odtwarzacz IPTV i Telewizji na Żywo
* **Obsługa List M3U / M3U8:** Dodawaj własne listy odtwarzania lub przeglądaj wstępnie załadowane kanały z całego świata.
* **Natywny Silnik ExoPlayer (Media3):** Błyskawiczne przełączanie kanałów ze wsparciem dla strumieni HLS i DASH.
* **Filtrowanie Kategorii i Wyszukiwanie:** Filtruj kanały według kategorii (Sport, Wiadomości, Filmy, Dla dzieci) lub wyszukuj je natychmiastowo.
* **Ulubione Kanały:** Zapisuj najczęściej oglądane kanały, aby uruchamiać je jednym kliknięciem z ekranu głównego.

<div align="center">
  <img src="docs/screenshots/iptv_player.png" alt="IPTV Player" width="750"/>
</div>

---

### 🛍️ 3. Salsa Store (Sklep z Aplikacjami na TV)
* **Wyselekcjonowany Katalog Android TV:** Pobieraj i instaluj najlepsze aplikacje streamingowe, odtwarzacze multimedialne, przeglądarki i narzędzia zoptymalizowane pod telewizor — bez konieczności logowania na konto Google.
* **Bezpośrednie Pobieranie i Instalacja:** Paski postępu w czasie rzeczywistym z automatycznym uruchamianiem systemowego instalatora pakietów.

<div align="center">
  <img src="docs/screenshots/aura_store.png" alt="Salsa Store" width="750"/>
</div>

---

### 🎮 4. Portale Gier w Chmurze i Aplikacje Webowe
* **Graj Bez Konsoli:** Bezpośredni dostęp jednym kliknięciem do **Xbox Cloud Gaming**, **NVIDIA GeForce NOW**, **Amazon Luna** oraz portali z grami retro.
* **Wsparcie dla Kontrolerów:** Podłącz kontroler Bluetooth i zamień swój telewizor w pełnoprawne centrum gier.

<div align="center">
  <img src="docs/screenshots/gaming_portals.png" alt="Gaming Portals" width="750"/>
</div>

---

### 📥 5. Pobieracz (Downloader) i Instalator APK z URL/Kodu
* **Pobieranie przez URL lub Krótki Kod:** Wpisz dowolny bezpośredni link do pliku `.apk` lub krótki kod numeryczny za pomocą wygodnej klawiatury ekranowej.
* **Historia Pobrań:** Zarządzaj, instaluj ponownie lub usuwaj wcześniej pobrane pliki APK.

<div align="center">
  <img src="docs/screenshots/mini_downloader.png" alt="Pobieracz (Downloader)" width="750"/>
</div>

---

### 🎨 6. Zaawansowana Personalizacja i Kontrola Rodzicielska
* **Tapety 4K i Motywy:** Wybieraj spośród dziesiątek tapet wysokiej rozdzielczości (Natura, Kosmos, Abstrakcja, Cyberpunk, Minimalizm) lub ustaw własny obraz z pamięci wewnętrznej/USB.
* **Tryb Ikony Górnego Paska:** Wybierz wyświetlanie ikony **Centrum Sterowania**, pominięcie Centrum Sterowania i wyświetlenie ikony **Bezpośrednich Ustawień**, lub **Wyświetlanie Obu Ikon Razem** na Ekranie Głównym.
* **Amerykańskie i Międzynarodowe Formaty Daty:** Format amerykański (`MM/dd/yyyy`, `MMMM d, yyyy`, `EEEE, MMMM d, yyyy`, `EEE, MMM d`), międzynarodowy (`dd/MM/yyyy`), ISO (`yyyy-MM-dd`), europejski (`dd.MM.yyyy`) lub ukryty.
* **Skalowanie Interfejsu, Dynamiczne Kolory (Material You) i Aplikacje Spoza TV (Sideloaded APKs):** Dostosuj liczbę kolumn, przezroczystość kart (10%–100%), włącz **Dynamiczne Kolory Material You** oraz przełączaj między wyświetlaniem tylko aplikacji TV a **wszystkimi zainstalowanymi aplikacjami Android (w tym mobilnymi APK)**.
* **Kinowy Wygaszacz Ekranu (`m.youtube.com`), Własne Filmy YouTube i Pokaz Slajdów (`Slideshow`):** Odtwarza wideo na pełnym ekranie przez `m.youtube.com` bez napisów ani nakładek, umożliwia dodawanie własnych filmów YouTube z **natychmiastowym podglądem**, lub wyświetlanie zdjęć z folderu (Pamięć/USB) bądź galerii 4K z regulowanym czasem (`5s`–`5m`), ruchem **Ken Burns / Łagodny Zoom / Statyczny**, 6 przejściami, 7 efektami cząsteczkowymi (**Śnieg ❄️**, **Świetliki ✨**, **Deszcz 🌧️**, **Jesienne Liście 🍂**, **Sakura 🌸**, **Gwiazdy ⭐**, **Bokeh 🔮**), zegarem w rogu oraz czystą muzyką w tle (**Bossa Nova**, **Smooth Jazz**, **Calm Ocean Waves**, **Classic Chillout**) lub własnym MP3.
* **Wbudowany Menedżer Pamięci Aplikacji i 10 Skrótów Systemowych (z `Launcher Manager`):** Przeglądaj zainstalowane aplikacje posortowane według rozmiaru (`MB`), otwieraj informacje systemowe lub **odinstalowuj aplikacje bezpośrednio**, aby zwolnić miejsce; korzystaj z 10 szybkich skrótów (**Launcher Manager**, **Opcje programisty**, Wi-Fi, Ethernet, Ekran, Dźwięk, Data i czas, Ustawienia, O aplikacji, Pamięć).
* **Dwutrybowy Filtr DNS (AdBlock + Ochrona Rodzinna z PIN) i Blokada PIN:** Wybierz między **blokowaniem reklam i elementów śledzących** a **Trybem Ochrony Rodzinnej** (**wyjście z Trybu Rodzinnego wymaga podania 4-cyfrowego kodu PIN**) i chroń aplikacje oraz kategorie IPTV kodem PIN.
* **Wyszukiwanie Głosowe (`🎤`), Inteligentne Zakładki Web i Multi-Lista IPTV:** Zintegrowane wyszukiwanie głosowe, zarządzanie **wieloma listami M3U**, zakładki webowe z ikonami HD i trybem **YouTube TV Leanback**, pasek ostatnich aplikacji oraz zweryfikowane aktualizacje OTA z GitHub.

> ⚠️ **Ważna Uwaga o Trybie Dziecięcym / Ochrony Rodzinnej:** Wyłączenie trybu w launcherze chroni kod PIN. **Sam launcher nie zapobiegnie jednak wyjściu dziecka przez inną aplikację lub przycisk `Home`**, o ile nie ustawisz **Salsa TV Launcher** jako **Domyślnego Ekranu Głównego** oraz nie zablokujesz **Ustawień Systemowych** kodem PIN.

---

## 📱 Zrzuty Ekranu

<div align="center">

| Ustawienia i Skróty TV | Tryby Wygaszacza Ekranu |
| :---: | :---: |
| *![Ustawienia i Skróty TV](docs/screenshots/settings_screen.png)* | *![Tryby Wygaszacza Ekranu](docs/screenshots/screensaver_modes.jpg)* |

| Centrum Wiadomości | Centrum Sportu na Żywo |
| :---: | :---: |
| *![Centrum Wiadomości](docs/screenshots/news_center.png)* | *![Centrum Sportu na Żywo](docs/screenshots/sports_hub.png)* |

| Panel Ekonomiczny | Pogoda na Żywo |
| :---: | :---: |
| *![Panel Ekonomiczny](docs/screenshots/economic_dashboard.png)* | *![Pogoda na Żywo](docs/screenshots/weather_screen.png)* |

| Wyszukiwanie Uniwersalne i Głosowe |
| :---: |
| *![Wyszukiwanie Uniwersalne i Głosowe](docs/screenshots/voice_search.png)* |

</div>

---

## 🛡️ Bezpieczeństwo i Przejrzystość Uprawnień

* **Domyślnie HTTPS (`network_security_config.xml`)**: Nieszyfrowany ruch HTTP jest globalnie wyłączony (`cleartextTrafficPermitted="false"`), z minimalnymi wyjątkami wyłącznie dla niezbędnych usług.
* **Aktywne Bezpieczne Przeglądanie WebView**: Włączona ochrona Google Safe Browsing (`EnableSafeBrowsing=true`) bez wysyłania telemetrii (`MetricsOptOut=true`).
* **Zweryfikowane Aktualizacje OTA**: Przed instalacją aktualizacji z GitHub `AppUpdateManager` weryfikuje sumę **SHA-256** (`version.json`), **nazwę pakietu** oraz **certyfikat podpisu APK**.
* **Brak szerokiego dostępu do wszystkich plików (`Brak MANAGE_EXTERNAL_STORAGE`)**: Nigdy nie prosi o `MANAGE_EXTERNAL_STORAGE`; korzysta z bezpiecznych okien **SAF** oraz opcjonalnych uprawnień mediów/pamięci (`READ_MEDIA_IMAGES` / `VIDEO` / `AUDIO`, `READ_EXTERNAL_STORAGE` ≤ API 32, `WRITE_EXTERNAL_STORAGE` ≤ API 29) dostępnych w **Ustawieniach** i **Centrum Sterowania** dla własnych tapet i pobrań.
* **Wyjaśnienie uprawnień**: `INTERNET`/`ACCESS_NETWORK_STATE` (IPTV, panele, Store, OTA), opcjonalne `ACCESS_COARSE_LOCATION` (przybliżona pogoda miasta), opcjonalne `RECORD_AUDIO` (tylko Wyszukiwanie Głosowe `🎤`), `REQUEST_INSTALL_PACKAGES`/`REQUEST_DELETE_PACKAGES` (wyłącznie na wyraźne polecenie użytkownika), `BIND_VPN_SERVICE` (lokalna tarcza AdGuard DNS) oraz `RECEIVE_BOOT_COMPLETED`.

---

## 🎮 Przewodnik po Przyciskach Pilota

Salsa TV Launcher został zaprojektowany do intuicyjnej obsługi dowolnym standardowym pilotem Android TV:

| Przycisk na Pilocie | Gdzie Użyć | Wykonywana Akcja |
| :--- | :--- | :--- |
| **Przycisk OK / Wybierz (Krótkie naciśnięcie)** | Dowolna aplikacja lub karta | Otwiera wybraną aplikację, kanał lub portal. |
| **Przycisk OK / Wybierz (Długie przytrzymanie)** | Na ikonie aplikacji lub kanału | Otwiera **Menu Szybkich Opcji** (Przenieś, Ukryj, Zablokuj PIN-em, Kategoria gier, Informacje, Odinstaluj). |
| **Klawisze Cyfrowe (`0–9`)** | Ekran Główny • Lista IPTV • Odtwarzacz | **Szybkie Przełączanie Kanałów**: wpisz numer kanału, aby przejść do niego bezpośrednio (`OK` zatwierdza, `Wstecz` poprawia). |
| **Przycisk Menu (☰ Trzy Linie)** | Zależnie od ekranu | Na **Ekranie Głównym** otwiera **Ustawienia**, w **IPTV** (lista i odtwarzacz) otwiera **Ustawienia IPTV** (`INFO`/`GUIDE` przełącza pasek informacji), a w **Portalach Web / Grach** przełącza **Wirtualną Mysz**. |
| **Przycisk Głosu / Asystent Google (🎤)** | W dowolnym miejscu Launchera | Otwiera **Uniwersalne Wyszukiwanie Głosowe** Salsa do szukania aplikacji, kanałów IPTV lub wydawania poleceń głosowych. |
| **Przyciski Kierunkowe (D-Pad)** | W całej aplikacji | Płynna nawigacja między kategoriami, aplikacjami, kanałami i elementami sterowania. |
| **Przycisk Wstecz (Back)** | W oknach / odtwarzaczu | Zamyka otwarte menu, wychodzi z pełnego ekranu lub wraca na górę ekranu głównego. |
| **Podwójne kliknięcie (`Double-tap • 2×`)** | Tryb Dziecka • Ustawienia • Profile • Menu | 1. naciśnięcie wyświetla spokojny 2-sekundowy komunikat; naciśnij drugi raz (`Double-tap`) w ciągu 2s, aby otworzyć kod PIN. |

> 💡 **Wskazówka:** Ten przewodnik jest zawsze dostępny bezpośrednio w aplikacji w sekcji **Ustawienia > Przewodnik po pilocie**.

---

## 🛠️ Architektura i Technologie

* **Język:** 100% [Kotlin](https://kotlinlang.org/) z Coroutines i StateFlow.
* **Interfejs (UI):** 100% [Jetpack Compose](https://developer.android.com/jetpack/compose) + Material Design 3 dla TV.
* **Architektura:** MVVM (Model-View-ViewModel) z czystym zarządzaniem stanem (`UiState`).
* **Odtwarzacz Multimediów:** [AndroidX Media3 / ExoPlayer](https://developer.android.com/guide/topics/media/media3) dla strumieni HLS/M3U8.
* **Ładowanie Obrazów:** [Coil](https://coil-kt.github.io/coil/) ze zoptymalizowaną pamięcią podręczną.
* **Sieć i Pogoda:** OkHttp + Open-Meteo API zapewniające dokładne dane pogodowe bez klucza API.

---

## 📦 Instalacja

> ℹ️ **Uwaga o Platformie**: Salsa TV Launcher jest zaprojektowany przede wszystkim dla **Android TV, Google TV i TV Boxów** z pilotem (`D-Pad`). *(Obsługa małych ekranów mobilnych/dotykowych ma obecnie status **eksperymentalny / w trakcie rozwoju**).*

### Metoda 1: Bezpośrednie Pobranie APK (Zalecane)
1. Pobierz plik [`salsa-tv-launcher.apk`](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk).
   👉 **[Krótki kod aplikacji Downloader / Bezpośredni link: aftv.news/8829018](http://aftv.news/8829018)**
2. Prześlij plik na swój telewizor Android TV za pomocą pamięci USB, aplikacji *Send Files to TV* lub *Downloader*.
3. Zainstaluj plik APK i przyznaj wymagane uprawnienia.
4. Naciśnij przycisk **Home** na pilocie i wybierz **Salsa TV Launcher** jako domyślny ekran główny (**„Zawsze”**).

### Metoda 2: Instalacja przez ADB
```bash
adb connect <ADRES_IP_TV>:5555
adb install -r salsa-tv-launcher.apk
```

---

## 📄 Licencja i Prawa Autorskie

Zaprojektowany i stworzony przez **© Osama Salsa**.  
To repozytorium zawiera oficjalnie skompilowany plik APK, wielojęzyczną dokumentację, zrzuty ekranu oraz zweryfikowane manifesty automatycznych aktualizacji OTA (`version.json`).
