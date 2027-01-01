[English](README.md) | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | **Suomi** | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa – TV-käynnistin (v6.15)

**Mainokseton aloitusnäyttö ja sovelluskäynnistin Android TV:lle integroidulla IPTV-soittimella, mediakeskuksella ja Google TV -tuella. Toimii myös Android-puhelimilla ja -tableteilla.**

Rakennettu Kotlinilla ja Jetpack Composella. Yhteensopiva Android 8.0+:n kanssa (Android TV, Google TV, TV-boksit sekä puhelimet ja tabletit).

![Salsa TV -käynnistimen aloitusnäyttö Android TV:ssä](docs/screenshots/home_fi.jpg)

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

## Ominaisuudet

Useimmat äly-TV:n aloitusnäytöt ovat täynnä mainosbannereita, automaattisesti toistuvia videoita ja sponsoroituja rivejä. Salsa TV Launcher on täysin mainokseton: se ei näytä omia mainoksia eikä sisällä seuranta- tai analytiikkakirjastoja. Se yhdistää päivittäiset TV- ja mobiilityökalut yhteen kevyeen ja salamannopeaan keskukseen.

1. **IPTV-soitin suosikeilla**: Monien M3U-soittolistojen ja XMLTV EPG -ohjelmaoppaan tuki yhdellä napsautuksella aloitusnäytöstä, numeropainikkeilla kanavanvaihto 0–9 ja älykäs virheidenhallinta (seuraava kanava sekä automaattinen uudelleenyritys 15 sekunnin ajan). Kolme OK-painallusta tyhjällä IPTV-kortilla avaa piilotetun lahjan.
2. **YouTube TV:lle (TV ja mobiili)**: Täysi YouTube TV Leanback -kokemus sekä TV- että mobiilitilassa, SurfaceView- ja H.264-vakaudella, läpinäkyvillä peittokuvilla ja otsikoilla 33 kielellä. Mobiilitilassa oikean alakulman läpinäkyvä D-Pad ja Takaisin -peittokuva piiloutuu toiston aikana ja jättää alareunan alimmat 15 % vapaaksi Ohita mainos -painikkeelle ja säätimille.
3. **Lataaja (Downloader)**: Nopea lataustyökalu APK- ja yleisille tiedostoille, täysin lokalisoitu 33 kielelle, yhdellä napsautuksella tapahtuvalla APK-asennuksella ja tallennuksella Lataukset-kansioon.
4. **Live-sovelluskauppa (Live Store)**: Online-sovelluskatalogi ilman kiinteitä luetteloita. Sisältää verkkoselaimia, sosiaalisen median sovelluksia, mediasoittimia ja apuohjelmia 9 kategoriassa.
5. **Neljä peliportaalia ja verkkokirjanmerkit**: Pelaa HTML5-verkkopelejä virtuaalihiiren tuella CrazyGames-, Poki-, Playhop- ja EasyGames-alustoilla (easy-games.io). Verkkokirjanmerkkeihin kuuluvat TechnoBaldy, YouTube Kids TV, Google ja omat verkkosivustot korkearesoluutioisten kuvakkeiden automaattisella haulla ja automaattisella näppäimistöllä tekstikentissä.
6. **AdGuard DNS -kilpi**: Paikallinen VPN-pohjainen DNS-suodatus kahdella tilalla: Mainosten ja seurannan esto sekä PIN-suojattu perhetila. (Ulkoiset verkkosivustot, YouTube ja peliportaalit voivat edelleen näyttää omia kolmansien osapuolien mainoksiaan).
7. **Äänihaku ja älykäs sumea haku**: Hakee samanaikaisesti asennetuista sovelluksista, IPTV-kanavista, sovelluskaupan kohteista sekä verkko- ja YouTube-hauista 33 kielellä sietäen kirjoitusvirheitä.
8. **Ilmoitus-, muistutus- & Google-kalenterikeskus**: Avaa yläpalkin kellokuvakkeesta nähdäksesi **Koko kuukausi**-, **Koko päivä (24h)**- ja **Tulevat muistutukset** -näkymät. Luo tai muokkaa tapahtumia **Linkitetty hälytys**- tai **Vain tapahtuma** -tilassa, synkronoi kunkin profiilin oma Google-kalenteri (laitteen kalenteri tai `.ics`-syöte), lisää Googlen uskonnolliset ja kansalliset pyhäpäivät automaattisesti ja piilota poistamatta.

> Katso koko versiohistoria v3.1:stä v6.15:een tiedostossa [CHANGELOG.md](CHANGELOG.md) ja [GitHub-julkaisuissa](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases).

### Uutta versiossa v6.15

Uusin vakaa versio: **v6.15** (Build 90 • kompakti APK `8,17 MB` • SHA-256 varmistettu)

* **Mobiilitelakan järjestäminen, GitHub-taustat & Inputs (v6.15)**: Järjestä mobiilitilan alatelakan kuvakkeet pitkällä painalluksella ja vedolla **ilman valikkoa** (profiilikohtainen, RTL/LTR); kaikki **202 taustakuvaa** siirretty GitHubiin pikkukuvineen ja otsikko-/tekijätietoineen diaesityksessä; suuremmat mobiilikuvakkeet 2 rivin nimillä ja uusi logo; kelluva **Inputs**-valikko Android TV -kuvakkeella ja kristillinen 4K-kategoria.
* **Live UI -korjaus & välitön kaukosäädin (v6.11)**: Korjattu D-pad Live UI Settings -näkymässä, poistettu päällekkäiset aurora-silmukat, estetty lapsitilan sulkeminen ja vapautettu kohdistus poistuttaessa.
* **Kohdistuksen palautus koko sovelluksessa (v6.09 & v6.11)**: Poistuttaessa Asetuksista, Säästä, Taloudesta, Urheilusta, Uutisista, Hälytyksistä, Verkosta, IPTV:stä, Hausta, Profiileista tai Live UI:sta kohdistus palaa suoraan lähtökuvakkeeseen; sisäänrakennetut työkaluvihjeet ilman `PopupWindow`:ta sekä korjattu näppäinjärjestys IPTV-soittimessa ja hälytyksissä.
* **Lyhyet valikkonimet & Cairo-fontti (v6.11)**: Lyhyemmät ylävalikon nimet **33 kielellä** tiiviisti kuvakkeen alla, arabiaksi **Cairo**-fontilla.
* **Ohjattu käyttöönotto (v6.08–v6.11)**: Dynaaminen tausta himmennetty **50 %**, läpikuultavat lohkot **80 % näkyvyydellä** (`alpha = 0.80f`), kompakti kielivalitsin, Launcher Manager tarvittaessa vaakasuunnassa ja 2-sarakkeinen suosikkivalinta.
* **4K-diaesitys, RSS & synkronointi (v6.08–v6.10)**: 4K-diaesitys 15 min välein pehmeillä siirtymillä, **80 %** taustan näkyvyys, mustat reunattomat kortit (`0dp`, `50 %`), **RSS/Atom-lähteiden hallinta**, `12H`-kynttilät, automaattinen Google Calendar -synkronointi 15 min välein, offline-käynnistysääni ja Play Protect -yhteensopivuus.

---

## Aloitusnäyttö ja mukauttaminen

* **Puhdas aloitusnäyttö**: Alaruudukossa ei ole häiritsevää muokkauspainiketta. Järjestä sovellukset painamalla pitkään OK-painiketta televisiossa tai vetämällä mobiilitilassa. TV-osoitin pysäköityy huomaamattomasti, ja keskikello kutistuu kompaktiksi yläpalkiksi rullattaessa yli 240dp.
* **Litteä visuaalinen muotoilu**: Täysin litteät reunat ja tarkennuskehykset jokaisessa näytössä, kortissa, valintaikkunassa ja painikkeessa ilman varjoja tai sumeita hehkuja.
* **Asettelun, lasin ja värien hallinta**: Valitse yläpalkin kuvakkeet (Ohjauskeskus, Suorat asetukset tai Molemmat) ja mahdollisuus näyttää tai piilottaa ylävalikon tekstit (oletuksena piilotettu). Määritä sovellusten aloituskohta (6 tasoa, oletus 450), 3–7 kuvaketta riville ja lasin läpikuultavuus 10–100 %. Lisäksi: dynaamiset Material You -värit, 8 korostusväripalettia profiilia kohti ja Live UI -asetuspalkki suoraan aloitusnäytössä.
* **Monikielinen kello, päivämäärä ja tervehdykset**: Koko käyttöliittymä ja typografia tukevat täysin 33 kieltä. 12 tai 24 tunnin kellovaihtoehdot valinnaisilla sekunneilla ja 3 koolla. Yhdysvaltalaiset tai kansainväliset päivämäärämuodot ja kuukausivaihtoehdot. Tervehdykset ovat joko mukautettavia tai runollisia ja vaihtuvat tunneittain.
* **Mobiilitila ja pikakäyttöpalkki**: Suunniteltu Android-puhelimille ja -tableteille televisioiden lisäksi. Pyyhkäise esiin pystysuora pikakäyttöpalkki vaakasuunnassa tai käytä kiinteää alatelaketta pystysuunnassa. Sivulta asennetut sovellukset ja puhelinsovellukset näkyvät kehyksettömillä kuvakkeilla kosketusjärjestelytuella.
* **Vierivä uutis- ja tietopalkki (valinnainen)**: Oletuksena poistettu käytöstä ja piilotettu lapsitilassa. Ota käyttöön Live UI -asetuksissa näyttääksesi tasaisen reunasta reunaan kulkevan palkin aloitusnäytön alareunassa. Se vaihtelee värikoodattujen tuoreiden uutisten, talouden (pörssi-indeksit, 4 valuuttaa, 4 kryptoa tai metallia vihreillä ja punaisilla nuolilla sekä talouskalenterin tapahtumat lippuineen), urheilun (jalkapallo-otsikot ja jokaisen liigan 3 viimeisintä ottelua seuralogoineen) ja sään (yhteenveto ja 5 päivän ennuste minikuvakkeilla) välillä. Navigointi kaukosäätimellä tai kosketuksella säilyy täysin sujuvana.

---

## Suorituskyky ja tehokkuus

* **Nopea rinnakkainen esilataus**: Sovelluspaketit, kuvakkeet ja bannerit puretaan rinnakkain moniydinsuorittimilla käynnistyksen yhteydessä, mikä pitää käynnistymisajan salamannopeana.
* **Sujuvat siirtymät 60 kuvaa/s**: Laitteistokiihdytetyt graphicsLayer-tarkennussiirtymät vievät vain 110 ms, ja kevyet säteittäiset liukuvärit pitävät vierityksen silkkisen pehmeänä jopa edullisissa TV-bokseissa.
* **Kompakti asennuskoko (n. 7,8 Mt)**: R8-koodinoptimointi, WebP-banneripakkaus ja nolla käyttämätöntä resurssia pitävät asennuksen erittäin kevyenä. Taustalla ei pyöri seuranta- tai analytiikkaprosesseja.

---

## Näytönsäästäjä ja lepotila

* **Ulkoinen luovutus (pois käytöstä)**: Vapauttaa FLAG_KEEP_SCREEN_ON -lukituksen, jolloin Android TV:n järjestelmän näytönsäästäjä tai ulkoinen sovellus voi ottaa näytön hallintaansa.
* **Sisäänrakennettu lepotila (käytössä)**: Oletusaikakatkaisu on 10 minuuttia vaihtoehdoilla 2, 5, 10, 15 ja 30 minuuttia sekä välitön esikatselu. Viisi tilaa on käytettävissä:
  * **Kellotila (8 teemaa)**: Klassinen minimalistinen, Smaragdrevontulien heijastus (peilattu kello ja sääkellotaulut), Tekninen aktiivisuusrengas (RAM-, tallennustila- ja suoritinmittarit), Kuninkaallinen kultakronografi (liikkuvat osoittimet, telemetriataulut ja kruunuvesileima) sekä 4 kawaii-herätyskelloa lapsille sovitettuna lapsitilan taustoihin.
  * **4K-taustakuvat ja tiedot**: 45 asteen kulmaliukuväri, joka näyttää 4K-luontotaustoja tai revontulia (9 revontulipaneelia) kellon, päivämäärän ja tervehdyksen kera.
  * **Elokuvamainen video ja paikallinen USB-toisto (m.youtube.com ja Media3)**: 5 tunnelmavideovalintaa, mukautetut YouTube-osoitteet tai -tunnukset, viralliset YouTube-otsikot välimuistissa sovelluksen kielellä sekä paikalliset videotiedostot tai USB-tiedostot Storage Access Frameworkin (SAF) kautta.
  * **Valokuvien diaesitys**: Näyttää kansioita sisäisestä tallennustilasta tai USB:ltä, valittuja kuvia tai 4K-paketteja. Liikevaihtoehtoihin kuuluvat Ken Burns, pehmeä zoom ja staattinen. 6 siirtymää, 7 hiukkaskerrosta (lumi, tulikärpäset, sade, syyslehdet, sakura, tähdet, bokeh), taustamusiikki tai MP3-tiedostot sekä yötummennus.
  * **Älykkäät tietotaulut ja tekstijuoksut (12 teemaa)**: Vaihtaa automaattisesti sään, uutisten, talouden ja urheilun tietotaulujen välillä tai näyttää 12 animoitua tekstitaustaa (Silkkirevontulet, 80-luvun Synthwave, Kosminen kiertorata, Kuninkaallinen arabeski, Taajuuskorjain, Kristalliprisma ja 6 klassista) TTS-ääniluennan ja rauhoittavan musiikin kera.

---

## Profiilit, lapsitila ja yksityisyyden hallinta

* **Monikäyttäjäprofiilit**: Jokaisella käyttäjällä on omat asetukset korostusvärille, taustakuvalle, näytönsäästäjälle, kielelle, IPTV-soittolistoille ja suosikeille, sääkaupungille ja yksiköille sekä urheilun suosikkijoukkueille. Kukin profiili määrittelee myös käyttöoikeudet (avoin, PIN-lukittu tai piilotettu) sovelluksille, peleille, verkkoon, IPTV:lle, asetuksille ja Live UI:lle.
* **Lapsitila pakollisella PIN-koodilla**: Neljä teemaa saatavilla: Yksisarvinen & sateenkaari, Taikametsä, Avaruustutkija ja Dinosaurusmetsä (1920×1080 teemoja GitHubista). Kaksinkertainen napautusjärjestelmä (2×) suojaa rajoitettuja painikkeita hauskoin äänitehostein ja lukitsee AdGuard DNS:n perhesuojaukseen automaattisesti.
* **PIN-koodit ja järjestelmänvalvojan palautus**: Ei oletus-PIN-koodia (vanha 1234 on poistettu). Koodin luominen edellyttää sen syöttämistä kahdesti. Valinnaisiin asetuksiin kuuluvat profiililukitus käynnistyksen yhteydessä, salattu JSON-varmuuskopiointi ja palautus (salasanasuojauksella tai PIN-poikkeuksella) sekä järjestelmänvalvojan pää-PIN pääprofiilissa palautusta varten.
* **Sovellusten tallennustilan hallinta ja 10 järjestelmäoikotietä**: Tarkastele käyttäjän sovelluksia järjestettynä APK-koon mukaan megatavuina, poista käyttämättömiä sovelluksia ja avaa Wi-Fi-, Ethernet-, näyttö-, ääni-, päivämäärä- ja aika-, kehittäjävaihtoehdot, järjestelmäasetukset, sovellustiedot, tallennustilanhallinnan ja Launcher Managerin asetukset paikallisen ADB:n kautta.

> **Tärkeä huomautus lapsitilasta ja perheen suojauksesta**: Perhesuojatusta tilasta poistuminen sovelluksen sisällä vaatii 4-numeroisen PIN-koodin. Aloitusohjelma ei kuitenkaan yksin voi estää lasta poistumasta toisen asennetun sovelluksen tai kaukosäätimen Koti-painikkeen kautta. Tämän estämiseksi aseta Salsa TV Launcher laitteen oletuskäynnistimeksi ja lukitse järjestelmäasetukset (ja muut selaimet tai käynnistimet) sovelluksen PIN-koodilla.

---

## Integroidut reaaliaikaiset tietotaulut

Avaa nämä tietotaulut yläpalkista tai näytönsäästäjästä:

* **Reaaliaikainen sää**: 4-vaiheinen vaakasuuntainen näkymä, joka alkaa animoidulla taivaalla; pyyhkäise ylös ennustekortteihin. Sisältää pystysuuntaisen tilan, 7 päivän ennusteen, tuntitiedot, suoran kaupunkihaun ja GPS-paikannuksen Celsiuksina tai Fahrenheiteina.
* **Reaaliaikainen uutiskeskus**: Toimituksellinen kokokorttiasettelu 5 kuratoidulla osiolla 33 kielellä, valinnaisella tekstistä puheeksi -lukijalla (TTS).
* **Talous- ja markkinatietotaulu**: Reaaliaikaiset markkinaindeksit, valuutat ja taloudelliset indikaattorit selkeässä TV-asettelussa.
* **Reaaliaikainen urheilukeskus 9 lajille (365Scores)**: Reaaliaikaiset tulokset, voittotodennäköisyydet, sarjataulukot, parhaat maalintekijät, otsikot ja dynaamiset stadiontaustat jalkapallolle, koripallolle, tennikselle, käsipallolle, lentopallolle, amerikkalaiselle jalkapallolle, jääkiekolle, baseballille ja rugbylle.
* **Ilmoitukset & Google-kalenteri**: Kuukausi-, 24h-päivä- ja muistutussuunnittelija yläpalkissa hälytyksillä, profiilikohtaisella synkronoinnilla, Google-pyhäpäivillä ja piilotuksella ilman poistoa.

---

## Turvallisuus ja käyttöoikeudet

Salsa TV -käynnistin ei sisällä analytiikka- tai seurankirjastoja ja noudattaa tiukkoja turvallisuusstandardeja suoraan laitteessa:

* **HTTPS oletuksena** (`network_security_config.xml`): Salaamaton HTTP on poistettu käytöstä maailmanlaajuisesti (cleartextTrafficPermitted="false"), hyvin rajoitetuilla ja tarkoilla poikkeuksilla vain tarvittaessa joillekin vanhoille suoratoistoille.
* **Turvallinen selaus WebViewissä**: Googlen Safe Browsing -suojaus on käytössä integroiduissa selaimissa (EnableSafeBrowsing=true) ja telemetriatietojen keruu on estetty (MetricsOptOut=true).
* **Allekirjoitetut OTA-päivitykset**: AppUpdateManager tarkistaa version.json-tiedoston ja GitHub-julkaisut. Ennen päivityksen asentamista varmistetaan SHA-256-tiiviste, paketin nimi ja APK-allekirjoitussertifikaatti.
* **Ei laajoja tallennus- tai mediakäyttöoikeuksia**: Ei vaadi MANAGE_EXTERNAL_STORAGE- tai READ_MEDIA_* -oikeuksia. Taustakuvat, diaesitykset, video ja ääni käyttävät Androidin luvatonta valokuvavalitsinta ja Storage Access Frameworkia (SAF). Lataukset tallennetaan Lataukset-kansioon MediaStoren kautta Android 10+:ssa.

| Käyttöoikeus | Miksi sitä tarvitaan |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | IPTV-kanavien suoratoisto, sää-, uutis-, talous- ja urheilupaneelien lataus, sovelluskauppa ja OTA-päivitykset GitHubista. |
| `ACCESS_COARSE_LOCATION` | Likimääräinen kaupungin sijainti paikallista sääwidgetiä ja -paneelia varten (valinnainen). Ei jatkuvaa GPS-seurantaa. |
| `RECORD_AUDIO` | Valinnainen. Käytetään vain äänihakua aktivoitaessa sovellusten, IPTV-kanavien tai verkkohakujen etsimiseen äänellä. |
| `REQUEST_INSTALL_PACKAGES` | Käytetään vain silloin, kun asennat erikseen APK-tiedoston Downloaderin, kaupan tai automaattisen päivittäjän kautta. |
| `REQUEST_DELETE_PACKAGES` | Käytetään vain silloin, kun napsautat erikseen Poista tallennustilanhallinnassa tai sovellusten hallinnassa. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Käytetään vain, kun aktivoit paikallisen AdGuard DNS / perhesuojan, joka reitittää DNS-pyynnöt laitteessa paikallisesti AdGuard DNS:ään. |
| `RECEIVE_BOOT_COMPLETED` | Sovelluksen käynnistäminen ja valinnaisen DNS-suojan palauttaminen laitteen uudelleenkäynnistyksen jälkeen. |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `VIBRATE` | Valinnainen. Käytetään vain, kun liität kalenteritapahtumaan muistutushälytyksen. |
| `READ_CALENDAR` & `WRITE_CALENDAR` | Valinnainen. Käytetään vain, kun profiili yhdistää oman Androidin Google-kalenteritilinsä. |

---

## Kuvankaappaukset

<div align="center">

| Aloitusnäyttö ja ympäröivä hehku | 4K-taustakuvat ja omat valokuvat |
| :---: | :---: |
| ![Salsa TV -käynnistimen aloitusnäyttö ympäröivällä hehkulla](docs/screenshots/home_screen.png) | ![4K-taustakuvaruudukko Salsa TV -käynnistimessä](docs/screenshots/wallpaper_grid.png) |

| Integroitu IPTV-soitin | Sovelluskauppa |
| :---: | :---: |
| ![IPTV-soitin Salsa TV -käynnistimessä](docs/screenshots/iptv_player.png) | ![Sovelluskaupan näyttö Salsa TV -käynnistimessä](docs/screenshots/store_screen.png) |

| Peliportaalit | Lataaja (Downloader) |
| :---: | :---: |
| ![Verkkopeliportaalit Salsa TV -käynnistimessä](docs/screenshots/gaming_portals.png) | ![Latausnäyttö Salsa TV -käynnistimessä](docs/screenshots/mini_downloader.png) |

| Asetukset ja TV-pikavalinnat | Ympäröivät näytönsäästäjät |
| :---: | :---: |
| ![Asetusnäyttö ja TV-pikavalinnat](docs/screenshots/settings_screen.png) | ![Ympäröivät näytönsäästäjätilat](docs/screenshots/screensaver_modes.jpg) |

| Reaaliaikainen uutiskeskus | Reaaliaikainen urheilukeskus |
| :---: | :---: |
| ![Reaaliaikainen uutiskeskus Salsa TV -käynnistimessä](docs/screenshots/news_center.png) | ![Reaaliaikainen urheilukeskus Android TV:ssä](docs/screenshots/sports_hub.png) |

| Talous- ja markkinatietotaulu | Reaaliaikainen sää |
| :---: | :---: |
| ![Taloustietotaulu Android TV:ssä](docs/screenshots/economic_dashboard.png) | ![Säänäyttö Android TV:ssä](docs/screenshots/weather_screen.png) |

| Äänihaku ja universaali haku |
| :---: |
| ![Universaali haku ja äänihaku Salsa TV -käynnistimessä](docs/screenshots/voice_search.png) |

| Vierivä uutispalkki |
| :---: |
| ![Vierivä uutispalkki aloitusnäytön alareunassa](docs/screenshots/home_news_ticker.png) |

| Mobiilitilan asetukset | Käynnistin mobiilitilassa |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Mobiilitilan asetukset Salsa TV -käynnistimessä" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Salsa TV -käynnistin mobiilitilassa puhelimessa" /> |

</div>

---

## Asennus

> **Alustahuomautus**: Salsa TV -käynnistin toimii natiivisti Android TV:ssä, Google TV:ssä ja TV-bokseissa täydellä D-pad-kaukosäädintuella. Se tukee myös Android-puhelimia ja -tabletteja mobiilitilan kautta tarjoten kosketusjärjestelyn, pysty- ja vaaka-asennon, kehyksettömät puhelinsovelluskuvakkeet ja kiinteän alatelakan tai pyyhkäistävän pikakäyttöpalkin. Yksinomaan TV:lle suunnatut työkalut, kuten Launcher Manager paikallisen ADB:n kautta ja kaukosäätimen pikanäppäimet, on optimoitu televisiolle. Puhelimissa ja tableteissa oletuskäynnistin määritetään Androidin Oletussovellukset-asetuksissa.

### Vaihtoehto 1: Suora APK-lataus

Lataa uusin APK-tiedosto Android TV:hen tai mobiililaitteeseen:

👉 **[Lataa uusin APK Salsa TV -käynnistimelle](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Lyhytlinkki Downloader-sovellukselle (AFTVnews-koodi 8829018)**: [https://aftv.news/8829018](https://aftv.news/8829018) *(ulkoinen pikavalinta Downloaderille)*

**SHA-256-tarkistussumma (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### Vaihtoehto 2: Asennus ADB:n kautta

```bash
# Yhdistä Android TV:si IP-osoitteeseen
adb connect <YOUR_TV_IP_ADDRESS>:5555

# Asenna APK-tiedosto
adb install -r salsa-tv-launcher.apk
```

### Vaihtoehto 3: Aseta oletuskäynnistimeksi

Käytä sisäänrakennettua Launcher Manager -työkalua paikallisen ADB:n kautta ilman tietokonetta:

1. Avaa Asetukset > Järjestelmä- ja TV-pikavalinnat Salsa TV -käynnistimessä ja valitse Launcher Manager. Mobiilissa käytä Androidin Oletussovellukset-asetuksia.
2. Seuraa TV-ohjattua 3-vaiheista toimintoa: ota käyttöön kehittäjäasetukset ja USB-/verkkoselvitys, valitse Yhdistä (hyväksy salli aina kerran televisiossa) ja valitse sitten Aseta Kodiksi (Set as HOME).

Sovellus näyttää turvallisuusvaroituksen ennen laitteen alkuperäisen käynnistimen poistamista käytöstä. Voit palauttaa alkuperäisen milloin tahansa yhdellä napsautuksella.

---

## Kaukosäätimen pikanäppäimet

| Kaukosäätimen painike | Toiminto |
| :--- | :--- |
| **D-pad-nuolet** | Nopea ja sujuva navigointi sovellusten, kanavien ja asetusten välillä. |
| **OK / D-padin keskipainike** | Avaa valittu sovellus tai toista IPTV-kanava. |
| **Pitkä OK-painallus** | Avaa sovelluksen tai kanavan hallintavalikko: järjestä, PIN-lukitus, piilota, siirrä peleihin, sovellustiedot ja poista asennus. |
| **Numeropainikkeet (0–9)** | Nopea numeronvaihto: siirry suoraan mihin tahansa IPTV-kanavanumeroon aloitusnäytöstä, kanavaluettelosta tai soittimesta. Vahvista painamalla OK ja korjaa painamalla Takaisin. |
| **Valikkopainike (☰)** | Kontekstuaalinen: avaa asetukset aloitusnäytöstä, IPTV-asetukset soittimessa (jossa INFO tai GUIDE avaa soittimen peittokuvan) sekä virtuaalihiiren verkko- ja peliportaaleissa. |
| **Asetuspainike (KEYCODE_SETTINGS)** | Avaa pikavalintakeskuksen tai siirtyy suoraan asetuksiin yläpalkin kuvakevalinnasta riippuen. |
| **Takaisin-painike (Back)** | Palaa edelliseen näyttöön tai pysy aloitusnäytössä poistumatta järjestelmään. |
| **Kaksoisnapautus (2×)** | Suojaus lapsitilassa: ensimmäinen painallus Asetukset-, Valikko-, Profiilit- tai IPTV-painikkeeseen tai pitkä OK näyttää 2 sekunnin vihjeen. Toinen painallus 2 sekunnin sisällä avaa PIN-valintaikkunan. |

---

## Tekninen katsaus

* **Ohjelmointikieli**: [Kotlin](https://kotlinlang.org/)
* **Käyttöliittymäkehys**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Arkkitehtuuri**: MVVM-arkkitehtuuri Coroutines- ja StateFlow-tekniikoilla
* **Kuvien lataus**: [Coil](https://coil-kt.github.io/coil/)
* **Median toisto**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## Tuki ja yhteydenotot

Salsa TV -käynnistin on täysin ilmainen. Tukea, kysymyksiä tai ehdotuksia varten ota meihin yhteyttä sähköpostitse: [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## Lisenssi ja tekijänoikeudet

Suunnitellut ja kehittänyt © Osama Salsa. Tämä arkisto sisältää virallisen käännetyn APK-tiedoston, monikielisen dokumentaation, muutoslokin, kuvankaappaukset ja allekirjoitetut automaattisen päivityksen tiedot (version.json).

## Usein kysytyt kysymykset

### Mikä on Salsa TV Launcherin uusin versio?
Uusin versio on **v6.15** (Build 90, `8,17 MB`).

### Miten asennan Downloader-sovelluksella?
Syötä koodi **`8829018`** (tai `https://aftv.news/8829018`) Downloaderiin asentaaksesi **v6.15**.

### Onko se ilmainen, mainokseton ja IPTV-yhteensopiva?
Kyllä, ilmainen, ilman omia mainoksia tai seurantaa, M3U/XMLTV EPG ja **33 kieltä**.

**Avainsanat**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `downloader-8829018`, `4k-slideshow-wallpaper`, `salsa-tv-launcher`

*Mainokseton Android TV, Google TV & IPTV Launcher — Uusin versio: v6.15 (8,17 MB).*

---
<div align="center">
  <sub>Rakennettu tarjoamaan puhdas, nopea ja mainokseton aloitusnäyttökokemus maailmanlaajuisesti.</sub>
</div>
