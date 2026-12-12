[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | **Français** | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | [Türkçe](README_tr.md) | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![Écran d'accueil](docs/screenshots/home_fr.jpg)

![Choisissez votre mode d'expérience - TV ou Mobile](docs/screenshots/mode_selection.png)

**Un lanceur et centre multimédia moderne, personnalisable, rapide et sans publicité pour Android TV & Mobile, conçu avec Jetpack Compose.**  
*La solution tout-en-un TV & Mobile réunissant applications, IPTV en direct, portails web et tableaux d'information.*

✅ **Compatible avec Android 8.0+ (Android TV, Google TV, TV Box et Smartphones/Tablettes)**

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

## 🚀 Modules Intégrés

La plupart des interfaces Smart TV sont encombrées de bannières promotionnelles, d'aperçus vidéo forcés et de recommandations sponsorisées. **Salsa TV Launcher** est un lanceur sans publicité (aucune pub provenant du lanceur lui-même et aucun SDK d'analyse ou de suivi) regroupant vos essentiels TV et mobiles :

1. **📺 IPTV intégré & Ligne de favoris**: Lecteur multi-playlists M3U / `XMLTV EPG` avec favoris en 1 clic sur l'accueil, zapping numérique `0–9`, récupération d'erreur (`Chaîne suivante` + réessai 15s) et déverrouillage cadeau **3× `OK`** sur la carte IPTV vide.
2. **🎥 YouTube TV localisé**: Expérience Leanback complète (`YouTube TV`) en Mode TV et Mode Mobile avec stabilité H.264 / `SurfaceView`, pavé flottant transparent **D-Pad + Retour** sur mobile (masquage automatique en lecture, 15% inférieurs libres pour Ignorer l'annonce) et noms traduits dans les 21 langues.
3. **📥 Downloader**: Téléchargeur rapide d'APK et de fichiers localisé en 21 langues (ex. **Téléchargeur**) avec installation APK en 1 clic et enregistrement dans `Downloads`.
4. **🛒 Store en direct**: Catalogue en ligne dynamique (aucune liste statique pré-enregistrée) avec **Navigateurs Web**, **Réseaux Sociaux**, lecteurs et utilitaires sur 9 catégories.
5. **🕹️ 4 Portails de Jeux Instantanés**: Jeux HTML5 avec souris virtuelle sur **CrazyGames**, **Poki**, **Playhop** et **EasyGames** (`easy-games.io`), plus favoris web (**TechnoBaldy**, **YouTube Kids TV**, **Google**, sites personnalisés) avec icônes HD automatiques et clavier IME automatique sur les champs de recherche.
6. **🛡️ Bouclier AdGuard DNS Système**: Filtre DNS VPN local offrant **Blocage des publicités et traceurs** ou **Mode Famille protégé par PIN** *(les sites externes, YouTube ou portails de jeux peuvent afficher leurs propres publicités tierces)*.
7. **🎙️ Recherche Vocale Universelle (`🎤`)**: Recherche simultanément parmi vos apps, chaînes IPTV, Store et requêtes web/YouTube dans les 21 langues avec tolérance aux fautes de frappe.

---

## 🆕 Nouveautés (Dernières Versions)

### Version 5.30
* 🎥 **YouTube TV en Mode Mobile & D-Pad flottant intelligent**: YouTube ouvre désormais l'expérience **YouTube TV** même en Mode Mobile avec un pavé flottant transparent **D-Pad + Retour** en bas à droite qui se masque automatiquement au début d'une vidéo ou publicité, réapparaît 10 secondes en touchant le haut de l'écran et laisse les 15% inférieurs totalement libres pour toucher **Ignorer l'annonce (Skip Ad)**.
* 🛡️ **Sélecteur de photos sans permission & APK Compact (5,19 Mo)**: Suppression des permissions étendues `READ_MEDIA_*` au profit du **Photo Picker** et du **SAF** Android sans permission, correction du miroir d'icônes RTL et compilation compacte propre de 5,19 Mo.

### Version 5.27
* 📱 **Icônes mobiles uniformes & Cartes Info 2×2 en portrait**: En Mode Mobile, toutes les icônes s'affichent au format mobile carré uniforme sans bannières TV rectangulaires, tandis que les cartes d'info en portrait affichent les 4 premières cartes sur 2 lignes sans chevauchement et masquent le résumé supérieur après réduction de l'horloge.
* 🎛️ **Fenêtre unique Live UI en portrait & Centre de contrôle amélioré**: En mode portrait, l'ouverture d'une fenêtre secondaire dans Live UI masque automatiquement la fenêtre principale, avec empilement vertical du panneau Bluetooth et surbrillance exacte de l'onglet actif dans les Paramètres.

### Version 5.26
* 📱 **Dock inférieur persistant en mode portrait mobile**: En orientation portrait, le Dock d'accès rapide devient une barre horizontale fixe en bas au-dessus des marges système, avec réorganisation tactile par appui long.
* 📐 **Écrans portrait adaptatifs & Paramètres mobiles**: Mise en page portrait complète pour **Paramètres** (barre de navigation inférieure), **Météo**, **Économie**, **Centre Sportif** et **Actualités** ; l'option **Apps par ligne** a été placée dans les **Paramètres mobiles**.

> 📜 Consultez l'historique complet de la **v3.1 à la v5.30** dans **[CHANGELOG.md](CHANGELOG.md)** et sur **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)**.

---

## 🏠 Écran d'Accueil, Personnalisation & Mode Mobile

* **Écran d'accueil épuré (Clean Home Screen)**: Grille inférieure dégagée sans bouton Modifier encombrant (réorganisez via **Appui long sur `OK`** sur TV ou **glisser-déposer** en Mode Mobile), curseur discret au démarrage et horloge intelligente qui rétrécit au défilement dès `240dp`.
* **Design 100% plat sans ombres**: Bordures et sélections nettes sur chaque écran, carte, boîte de dialogue et bouton.
* **Mise en page, Verre & Couleurs**: Personnalisez la barre supérieure (**Centre de contrôle**, **Paramètres directs**, ou **Les deux**), les étiquettes des boutons (masquées par défaut), la **position de départ des apps** (6 niveaux, défaut `450`), **3–7 icônes par ligne**, transparence (10%–100%), **Material You**, **8 couleurs d'accent par profil** et le HUD **Live UI**.
* **Horloge, Date & Accueil en 21 langues**: Typographie complète (**Cairo**, **Playpen Sans Arabic** / **Comic Relief**), formats `12h/24h` avec secondes et 3 tailles, 9 formats de date et messages d'accueil personnalisables.
* **Mode Mobile & Dock d'accès rapide**: Conçu aussi pour smartphones et tablettes Android — dock latéral en paysage (barre inférieure fixe en portrait), apps mobiles sans cadre et glisser-déposer tactile.

---

## ⚡ Performance & Légèreté

* **Préchargement parallèle des icônes**: Décodage simultané des paquets, icônes et bannières sur plusieurs cœurs CPU au démarrage.
* **Transitions GPU 60fps**: Animations `graphicsLayer` réactives (110ms) et dégradés radiaux légers pour une fluidité constante même sur TV Box d'entrée de gamme.
* **Format compact (~5,2 Mo)**: Réduction R8, compression WebP et absence totale de bibliothèques publicitaires ou de télémétrie.

---

## 🌙 Écran de Veille Intelligent & Mode Ambiant

* **Relais système (`Désactivé`)**: Libère `FLAG_KEEP_SCREEN_ON` pour laisser l'économiseur système d'Android TV prendre le relais.
* **Veille ambiante intégrée (`Activé`)**: Délai par défaut de **10 minutes** (`2`, `5`, `10`, `15`, `30` min) avec **Aperçu en direct** et 5 modes :
  * **Horloge (8 thèmes)**: Classique minimaliste, **Aurore Émeraude avec reflet** (reflet vertical aligné en temps réel + météo), **Anneaux Tech** (RAM/Stockage/CPU), **Chronographe Or Royal** (aiguilles fluides, sous-cadrans et filigrane couronne) et **4 réveils Kawaii Enfants**.
  * **Fond d'écran 4K & Infos**: Dégradé d'angle à 45° avec fonds 4K ou Aurores dynamiques (9 palettes), heure, date et salutations.
  * **Vidéo cinématique & USB locale (`m.youtube.com` / `Media3`)**: 5 vidéos intégrées, URL/ID YouTube personnalisés avec titres officiels traduits, ou fichiers vidéo locaux/USB via SAF.
  * **Diaporama photo (`Slideshow`)**: Dossiers USB/locaux, photos choisies ou packs 4K avec **Ken Burns / Zoom doux / Statique**, 6 transitions, 7 effets atmosphériques (Neige, Lucioles, Pluie, Feuilles d'automne, Sakura, Étoiles, Bokeh), musique/MP3 et atténuation nocturne.
  * **Tableaux intelligents & Texte diffusé (12 thèmes)**: Rotation Météo / Actus / Économie / Sport, ou 12 thèmes texte animés avec **Synthèse vocale (TTS)** et musique calme.

---

## 🔒 Profils, Mode Enfants, Confidentialité & Outils Système

* **Profils multi-utilisateurs isolés**: Préférences indépendantes par utilisateur (couleur d'accent, fond d'écran, veille, langue, playlists & favoris IPTV, ville/unité météo, favoris sportifs, et accès **Ouvert / Verrouillé par PIN / Masqué** pour **Apps, Jeux, Web, IPTV, Paramètres et Live UI**).
* **Mode Enfants avec PIN obligatoire (`4 thèmes`)**: Thèmes **Licorne Arc-en-ciel**, **Jardin Magique**, **Explorateur Spatial** et **Jungle Dino** (`1920×1080` via GitHub), protection **Double appui (`2×`)**, effets sonores et **DNS Protection Familiale** verrouillé.
* **Codes PIN chiffrés & `Master PIN` Admin**: Aucun PIN par défaut (`1234` supprimé) ; double saisie obligatoire, verrouillage optionnel à l'entrée du profil, sauvegarde/restauration JSON chiffrée et récupération via le **`Master PIN` du profil `Main`**.
* **Gestionnaire de stockage & 10 raccourcis système**: Tri des apps par taille (`Mo`) avec désinstallation directe, plus Wi-Fi, Ethernet, Affichage, Son, Date/Heure, Options développeur, Paramètres système, Infos appli, Stockage et **Launcher Manager (ADB local)**.

> ⚠️ **Note importante sur le Mode Enfants / Protection Familiale**: La sortie du mode Protection Familiale dans le lanceur est protégée par votre code PIN à 4 chiffres. Cependant, **un lanceur seul ne peut pas empêcher un enfant de quitter via une autre application installée ou le bouton système `Accueil` (`Home`)**, sauf si **Salsa TV Launcher** est défini comme **Application d'accueil par défaut** et si vous verrouillez également les **Paramètres système** (ainsi que d'autres lanceurs/navigateurs) avec le code PIN.

---

## 🌐 4 Tableaux de Bord en Direct

Accessibles depuis la barre supérieure ou l'économiseur d'écran :
* **🌤️ Météo en direct**: Vue progressive en 3 étapes (scènes météo animées, prévisions 7 jours, détails horaires), recherche de ville et détection GPS (`°C` / `°F`).
* **📰 Centre d'actualités**: Cartes éditoriales plein écran sur 5 rubriques dédupliquées en 21 langues avec **Lecture vocale (TTS)**.
* **💹 Tableau économique**: Indices financiers, devises et tendances boursières en temps réel.
* **🏆 Hub Sportif 9 Sports (365Scores)**: Scores en direct, probabilités, classements, meilleurs joueurs, actualités et fonds d'arène dynamiques pour **9 sports principaux** : **Football**, **Basket-ball**, **Tennis**, **Handball**, **Volley-ball**, **Football américain**, **Hockey sur glace**, **Baseball** et **Rugby**.

---

## 🛡️ Sécurité & Transparence des Permissions

Salsa TV Launcher ne contient **aucun SDK d'analyse ou de suivi** et privilégie la confidentialité locale :
* **HTTPS par défaut (`network_security_config.xml`)**: Le trafic HTTP en clair est désactivé globalement (`cleartextTrafficPermitted="false"`), hors exceptions strictement ciblées.
* **WebView Safe Browsing**: Protection Google Safe Browsing active (`EnableSafeBrowsing=true`, `MetricsOptOut=true`).
* **Mises à jour OTA vérifiées**: `AppUpdateManager` vérifie le **hash SHA-256** (`version.json`), le **nom du paquet** et le **certificat de signature APK** avant toute mise à jour.
* **Aucune permission étendue de stockage/médias (`Pas de MANAGE_EXTERNAL_STORAGE`, `Pas de READ_MEDIA_*`)**: Utilise le **Photo Picker** et les sélecteurs **SAF** d'Android sans permission, ainsi que des téléchargements isolés par l'application (copiés dans `Downloads` via `MediaStore` sous Android 10+).

| Permission | Raison d'utilisation |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Streaming IPTV, tableaux Météo/Actus/Économie/Sport, catalogue Store et mises à jour GitHub OTA. |
| `ACCESS_COARSE_LOCATION` | Localisation approximative optionnelle (niveau ville, sans GPS précis) pour la météo locale. |
| `RECORD_AUDIO` | Optionnelle ; utilisée uniquement lors du déclenchement de la **Recherche Vocale (`🎤`)**. |
| `REQUEST_INSTALL_PACKAGES` | Utilisée uniquement lorsque vous installez volontairement un APK via **Downloader**, **Store** ou **OTA Updater**. |
| `REQUEST_DELETE_PACKAGES` | Utilisée uniquement lorsque vous choisissez **Désinstaller** dans le **Gestionnaire de stockage**. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Utilisée uniquement lorsque le **Bouclier AdGuard DNS / Protection Familiale** est activé pour filtrer le DNS localement. |
| `RECEIVE_BOOT_COMPLETED` | Démarre proprement le lanceur et restaure le bouclier DNS optionnel au démarrage. |

---

## 📱 Captures d'écran

<div align="center">

| Écran d'accueil & Lueur ambiante | Fonds d'écran 4K & Photos |
| :---: | :---: |
| ![Écran d'accueil](docs/screenshots/home_screen.png) | ![Fonds d'écran](docs/screenshots/wallpaper_grid.png) |

| Lecteur IPTV intégré | Store |
| :---: | :---: |
| ![Lecteur IPTV](docs/screenshots/iptv_player.png) | ![Store](docs/screenshots/store_screen.png) |

| Portails de jeux | Downloader |
| :---: | :---: |
| ![Portails de jeux](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| Paramètres & Raccourcis TV | Écrans de veille ambiants |
| :---: | :---: |
| ![Paramètres & Raccourcis TV](docs/screenshots/settings_screen.png) | ![Écrans de veille ambiants](docs/screenshots/screensaver_modes.jpg) |

| Centre d'actualités | Hub Sportif |
| :---: | :---: |
| ![Centre d'actualités](docs/screenshots/news_center.png) | ![Hub Sportif](docs/screenshots/sports_hub.png) |

| Tableau économique | Météo en direct |
| :---: | :---: |
| ![Tableau économique](docs/screenshots/economic_dashboard.png) | ![Météo en direct](docs/screenshots/weather_screen.png) |

| Recherche universelle & vocale |
| :---: |
| ![Recherche universelle & vocale](docs/screenshots/voice_search.png) |

| Choisissez votre mode d'expérience (TV / Mobile) |
| :---: |
| ![Choisissez votre mode d'expérience (TV / Mobile)](docs/screenshots/mode_selection.png) |

| Paramètres Mode Mobile | Lanceur en Mode Mobile |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Paramètres Mode Mobile" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Lanceur en Mode Mobile" /> |

</div>

---

## 📥 Téléchargement & Installation APK

> ℹ️ **Note sur la plateforme**: Salsa TV Launcher fonctionne nativement sur **Android TV, Google TV et TV Box** (navigation télécommande D-Pad) et prend en charge les **smartphones et tablettes Android** grâce au **Mode Mobile** intégré (réorganisation tactile par glisser-déposer, orientation Portrait/Paysage/Auto, icônes mobiles sans cadre et Dock inférieur persistant en portrait ou latéral en paysage). Les outils TV comme `Launcher Manager` via ADB local et les raccourcis télécommande sont destinés aux téléviseurs, tandis que les téléphones utilisent les paramètres d'accueil Android standard.

### Option 1 : Téléchargement direct de l'APK
Téléchargez la dernière version APK directement sur votre Android TV ou appareil mobile :

👉 **[Télécharger la dernière APK Salsa TV Launcher](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **Lien court externe Downloader (Code AFTVnews `8829018`)** : **[https://aftv.news/8829018](https://aftv.news/8829018)** *(raccourci URL tiers externe)*

### Option 2 : Installation via ADB
```bash
# Connexion à l'adresse IP de votre Android TV
adb connect <ADRESSE_IP_TV>:5555

# Installer l'APK
adb install -r salsa-tv-launcher.apk
```

### Option 3 : Définir comme lanceur par défaut (`Launcher Manager` via ADB local)
1. Ouvrez **Paramètres > Système & Raccourcis TV** et sélectionnez **Launcher Manager** (ou utilisez les paramètres d'accueil Android sur mobile).
2. Suivez l'assistant TV en 3 étapes : activez les **Options développeur & Débogage réseau**, appuyez sur **Connecter** puis **Définir comme ACCUEIL**, avec avertissement de sécurité et restauration en 1 clic.

---

## 🎮 Raccourcis Télécommande

| Touche | Action |
| :--- | :--- |
| **Flèches (D-Pad)** | Navigation rapide entre applications, chaînes et paramètres. |
| **OK / Centre** | Lancer l'application ou lire la chaîne IPTV sélectionnée. |
| **Appui long OK** | Ouvre le menu de gestion (Réorganiser, Verrou PIN, Masquer, Jeux, Infos/Désinstaller). |
| **Touches numériques (`0–9`)** | **Zapping rapide**: tapez un numéro de chaîne depuis l'Accueil, le Navigateur IPTV ou le Lecteur (`OK` confirmer, `Retour` modifier). |
| **Menu (`☰` Trois lignes)** | Contextuel : ouvre **Paramètres** sur l'Accueil, **Paramètres IPTV** dans IPTV (`INFO`/`GUIDE` pour l'OSD) et **Souris Virtuelle** dans le Web/Jeux. |
| **Bouton Vocal / Assistant (`🎤`)** | Lance la recherche vocale universelle. |
| **Touche Paramètres** | Ouvre le Centre de contrôle ou les Paramètres selon votre réglage. |
| **Bouton Retour** | Revient à l'écran précédent ou reste sur l'Accueil sans quitter vers le système. |
| **Double-appui (`Double-tap • 2×`)** | **Protection Mode Enfants**: le 1er appui sur Paramètres, Menu (`☰`), Profils, IPTV ou appui long `OK` affiche un rappel de 2s ; le 2e appui ouvre la fenêtre PIN. |

---

## 🛠️ Technologies Utilisées

* **Langage**: [Kotlin](https://kotlinlang.org/)
* **Interface**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Architecture**: MVVM + Coroutines & StateFlow
* **Images**: [Coil](https://coil-kt.github.io/coil/)
* **Lecture média**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 Support & Contact

Salsa TV Launcher est un outil gratuit et utile. Pour toute assistance, question ou suggestion, contactez-nous à l'adresse 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## 📄 Licence & Droits d'Auteur

Conçu et développé par **© Osama Salsa**.  
Ce dépôt héberge l'APK officiel compilé, la documentation multilingue, le journal des modifications, les captures d'écran et les manifestes OTA vérifiés (`version.json`).

<div align="center">
  <sub>Conçu avec ❤️ pour une expérience de lanceur propre, rapide et sans publicité dans le monde entier.</sub>
</div>
