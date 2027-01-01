[English](README.md) | [Español](README_es.md) | [Português](README_pt.md) | **Français** | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa – Lanceur pour TV (v6.15)

**Lanceur et écran d'accueil sans publicité pour Android TV avec lecteur IPTV intégré, centre multimédia et prise en charge de Google TV. Fonctionne également sur smartphones et tablettes Android.**

Conçu avec Kotlin et Jetpack Compose. Compatible avec Android 8.0+ (Android TV, Google TV, boîtiers TV et smartphones/tablettes).

![Écran d'accueil de Salsa TV Launcher sur Android TV](docs/screenshots/home_fr.jpg)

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

## Fonctionnalités

La plupart des écrans d'accueil de téléviseurs connectés sont saturés de bannières publicitaires, d'aperçus vidéo automatiques et de lignes sponsorisées. Salsa TV Launcher est un lanceur sans publicité : il n'affiche aucune publicité interne et n'inclut aucun SDK d'analyse ou de traçage. Il réunit vos outils quotidiens pour TV et mobile en un seul centre épuré et rapide.

1. **Lecteur IPTV avec favoris**: Lecteur prenant en charge plusieurs listes M3U et guides XMLTV EPG avec favoris en 1 clic sur l'écran d'accueil, zapping numérique 0–9 et récupération intelligente des erreurs (Chaîne suivante plus nouvelle tentative automatique après 15 secondes). Appuyer trois fois sur OK sur la carte IPTV vide débloque un cadeau secret.
2. **YouTube TV (TV et Mobile)**: Expérience complète de YouTube TV Leanback en mode TV et en mode Mobile, avec stabilité SurfaceView et H.264, calques transparents et libellés en 33 langues. En mode Mobile, une croix directionnelle et un bouton Retour transparents en bas à droite s'estompent pendant la lecture, laissant les 15% inférieurs libres pour Passer l'annonce et les commandes.
3. **Téléchargeur (Downloader)**: Téléchargeur rapide de fichiers et d'APK localisé en 33 langues (par exemple Downloader et داونلودر), avec installation d'APK en 1 clic et enregistrement direct dans Téléchargements.
4. **Magasin en direct (Live Store)**: Catalogue d'applications en ligne sans listes codées en dur. Comprend des navigateurs web, réseaux sociaux, lecteurs et utilitaires répartis en 9 catégories.
5. **Quatre portails de jeux et favoris web**: Jouez à des jeux web HTML5 avec souris virtuelle sur CrazyGames, Poki, Playhop et EasyGames (easy-games.io). Les favoris web incluent TechnoBaldy, YouTube Kids TV, Google et des sites personnalisés, avec récupération automatique des icônes HD et déclenchement automatique du clavier dans les champs de saisie.
6. **Bouclier AdGuard DNS**: Filtre DNS local via VPN avec deux modes : Blocage des publicités et des traqueurs et Mode Famille protégé par code PIN. (Les sites web externes, YouTube et les portails de jeux peuvent toujours afficher leurs propres publicités tierces).
7. **Recherche vocale et recherche approximative**: Recherche simultanément parmi les applications installées, les chaînes IPTV, le catalogue du Store et le web ou YouTube dans 33 langues avec tolérance aux fautes de frappe.
8. **Centre de Notifications, Rappels et Google Calendar**: Ouvrez-le depuis l'icône cloche de la barre supérieure pour afficher le **Mois complet**, la **Journée complète (24h)** et les **Rappels à venir**. Créez ou modifiez des événements avec **Alarme liée** (notification exacte et bannière à l'écran) ou **Événement seul**, synchronisez le Google Calendar propre à chaque profil (via le calendrier de l'appareil ou un flux `.ics`), ajoutez automatiquement les fêtes religieuses et nationales Google par pays et masquez des éléments sans les supprimer.

> Consultez l'historique complet des versions de la v3.1 à la v6.15 dans [CHANGELOG.md](CHANGELOG.md) et sur les [Versions GitHub](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases).

### Nouveautés de la v6.15

Dernière version stable : **v6.15** (Build 90 • APK compact de `8,17 Mo` • SHA-256 vérifié)

* **Réorganisation du dock mobile, fonds sur GitHub et Inputs (v6.15)** : Appui long et glissement direct des icônes du dock inférieur en Mode Mobile **sans menu** (sauvegardé par profil, RTL/LTR) ; **202 fonds d’écran** hébergés sur GitHub avec miniatures et crédits titre/auteur dans le diaporama ; icônes mobiles agrandies sur 2 lignes et nouveau logo ; **Inputs** dans un menu flottant avec l’icône Android TV et catégorie chrétienne 4K.
* **Live UI et réactivité immédiate de la télécommande (v6.11)** : Navigation D-pad corrigée dans Live UI Settings, boucles d'aurore dupliquées supprimées, fermeture parasite en Mode Enfants éliminée et libération du focus à la sortie.
* **Récupération globale du focus TV (v6.09 & v6.11)** : En quittant Paramètres, Météo, Économie, Sports, Actualités, Alertes, Réseau, IPTV, Recherche, Profils ou Live UI, le focus revient directement sur l'icône d'origine avec garde de secours, infobulles intégrées sans `PopupWindow` et touches corrigées dans le lecteur IPTV et les alarmes.
* **Libellés courts et police Cairo pour l'arabe (v6.11)** : Titres du menu supérieur raccourcis en **33 langues**, placés juste sous chaque icône focalisée avec la police **Cairo** en arabe.
* **Assistant de configuration initiale (v6.08–v6.11)** : Fond dynamique principal assombri à **50 %** avec blocs translucides à **80 % de visibilité** (`alpha = 0.80f`), sélecteur de langue compact, Launcher Manager en paysage si nécessaire et favoris IPTV sur 2 colonnes.
* **Diaporama 4K, flux RSS et synchronisation (v6.08–v6.10)** : Diaporama 4K toutes les 15 min avec fondu enchaîné fluide, visibilité du fond à **80 %**, cartes noires sans bordure (`0dp`, `50 %`), **Gestionnaire de sources RSS/Atom**, bougies `12H` en Économie, synchro Google Calendar toutes les 15 min, audio de démarrage hors ligne et durcissement Play Protect.

---

## Écran d'accueil et personnalisation

* **Écran d'accueil épuré**: La grille inférieure n'a aucun bouton d'édition superflu. Réorganisez les applications par un appui long sur OK sur TV ou par glisser-déposer en mode Mobile. Le curseur TV se gare discrètement et l'horloge centrale se transforme en barre supérieure compacte dès que le défilement dépasse 240dp.
* **Design visuel plat**: Bordures plates et surbrillances de mise au point nettes sur chaque écran, carte, dialogue et bouton, sans ombres portées ni halos flous.
* **Contrôles de disposition, verre et couleurs**: Choisissez les icônes de la barre supérieure (Centre de contrôle, Paramètres directs ou les Deux) et affichez ou masquez les libellés du menu supérieur (masqués par défaut). Réglez la position de départ des apps (6 niveaux, 450 par défaut), de 3 à 7 icônes par rangée et l'opacité du verre de 10% à 100%. Également disponibles : couleurs dynamiques Material You, 8 nuances d'accent par profil et interface HUD de réglages en direct sur l'accueil.
* **Horloge, date et salutations multilingues**: Interface et typographie intégrales en 33 langues, y compris Cairo pour l'arabe et Playpen Sans Arabic / Comic Relief pour les enfants. Horloge 12h ou 24h avec secondes facultatives et 3 tailles. Formats de date internationaux ou américains, et salutations personnalisées ou poétiques qui changent chaque heure.
* **Mode Mobile et dock d'accès rapide**: Conçu pour les smartphones et tablettes Android en plus des téléviseurs. Faites glisser un dock vertical d'accès rapide en mode paysage ou utilisez une barre inférieure fixe en mode portrait. Les applications externes et mobiles apparaissent avec des icônes sans cadre, avec réorganisation tactile directe.
* **Bandeau d'actualités inférieur en direct (optionnel)**: Désactivé par défaut et masqué en Mode Enfants. Activez-le dans les réglages Live UI pour afficher un bandeau fluide bord à bord sur l'accueil. Il fait défiler les Actualités urgentes avec code couleur, l'Économie (indices boursiers, 4 devises et 4 cryptos/métaux avec flèches de tendance vertes et rouges, et événements du calendrier économique avec drapeaux de pays), le Sport (titres du football et les 3 derniers matchs par ligue avec écussons des clubs) et la Météo (bulletin et prévisions sur 5 jours avec mini-icônes). La navigation par D-pad et par toucher reste totalement fluide.

---

## Performances

* **Préchargement parallèle ultra-rapide**: Les paquets d'applications, les icônes et les bannières sont décodés simultanément sur les processeurs multi-cœurs au démarrage, assurant un lancement instantané sans blocage.
* **Transitions fluides à 60 ips**: Les transitions matérielles de focus avec graphicsLayer ne prennent que 110 ms, et des dégradés radiaux légers préservent la fluidité du défilement même sur les boîtiers TV d'entrée de gamme.
* **Application compacte (environ ~7.8 Mo)**: La réduction de code via R8, l'optimisation des bannières en WebP et l'absence d'éléments inutiles maintiennent une taille d'installation minime. L'application n'exécute aucun service d'analyse ou de traçage en arrière-plan.

---

## Écran de veille et mode veille ambiante

* **Passage au système externe (désactivé)**: Libère le verrou FLAG_KEEP_SCREEN_ON pour que l'écran de veille d'Android TV ou une application ambiante externe prenne le relais.
* **Veille ambiante intégrée (activée)**: Le délai d'attente par défaut est de 10 minutes, avec des options de 2, 5, 10, 15 et 30 minutes ainsi qu'un aperçu instantané. Cinq modes sont proposés :
  * **Mode horloge (8 thèmes)**: Minimaliste classique, Reflet d'aurore émeraude (horloge et météo en miroir), Anneaux d'activité technologique (RAM, stockage et télémétrie CPU), Chronographe royal en or (aiguilles mobiles, cadrans secondaires et filigrane de couronne) et 4 thèmes de réveil kawaii assortis aux arrière-plans du Mode Enfants.
  * **Fonds d'écran 4K et informations**: Un dégradé d'angle à 45 degrés affiche des paysages 4K ou des aurores boréales (9 palettes) avec l'horloge, la date et la salutation.
  * **Vidéo cinématique et lecture USB locale (m.youtube.com et Media3)**: 5 préréglages de vidéos ambiantes, URL ou identifiants YouTube personnalisés, titres YouTube officiels mis en cache dans la langue de l'application et fichiers vidéo locaux ou USB via le Storage Access Framework (SAF).
  * **Diaporama de photos**: Lit des dossiers du stockage local ou USB, des photos sélectionnées ou des packs 4K. Options de mouvement : Ken Burns, zoom doux et fixe. 6 transitions, 7 calques de particules (neige, lucioles, pluie, feuilles d'automne, sakura, étoiles, bokeh), musique de fond ou MP3 et assombrissement nocturne.
  * **Tableaux de bord intelligents et texte défilant (12 thèmes)**: Alterne automatiquement entre les tableaux de bord Météo, Actualités, Économie et Sport, ou affiche 12 fonds animés de texte avec synthèse vocale TTS et pistes musicales apaisantes.

---

## Profils, Mode Enfants et confidentialité

* **Profils multi-utilisateurs**: Chaque utilisateur dispose de préférences distinctes pour la couleur d'accent, le fond d'écran, l'économiseur d'écran, la langue, les listes et favoris IPTV, la ville météo et les équipes sportives. Chaque profil configure également un accès ouvert, verrouillé par code PIN ou masqué pour les applications, jeux, le web, l'IPTV, les paramètres et l'interface Live UI.
* **Mode Enfants avec code PIN obligatoire**: Quatre thèmes disponibles : Licorne arc-en-ciel, Jardin magique, Explorateur de l'espace et Jungle des dinosaures (thèmes 1920×1080 depuis GitHub). La protection par double appui (2×) sécurise les boutons restreints, les effets sonores sont ludiques et le filtrage familial AdGuard DNS se verrouille automatiquement.
* **Codes PIN et récupération administrateur**: Aucun code PIN par défaut (l'ancien 1234 a été supprimé). La création d'un code PIN nécessite de le saisir deux fois. Les options incluent le verrouillage de profil, la sauvegarde et restauration chiffrée en JSON (avec mot de passe ou exclusion de code PIN) et un code PIN administrateur maître pour le profil principal.
* **Gestionnaire de stockage des apps et 10 raccourcis système**: Consultez les applications triées par taille d'APK (Mo), désinstallez les applications inutilisées et accédez à Wi-Fi, Ethernet, Affichage, Son, Date et heure, Options pour les développeurs, Paramètres système, Infos de l'application, Gestionnaire de stockage et Launcher Manager via ADB local.

> **Avertissement important sur le Mode Enfants et la Protection Familiale**: Quitter le mode de protection familiale nécessite votre code PIN à 4 chiffres. Cependant, un lanceur ne peut pas empêcher à lui seul un enfant de sortir via une autre application installée ou le bouton Accueil de l'appareil. Pour éviter cela, définissez Salsa TV Launcher comme application d'accueil par défaut du système et verrouillez également les Paramètres Système avec le code PIN de verrouillage d'application.

---

## Tableaux de bord d'informations en direct intégrés

Ouvrez-les depuis la barre supérieure ou depuis l'économiseur d'écran des tableaux de bord :

* **Météo en direct**: Révélation en 4 étapes en mode paysage débutant par un ciel animé ; glissez vers le haut pour découvrir les cartes de prévisions. Comprend un mode portrait, des prévisions sur 7 jours, des données heure par heure, la recherche directe de ville et la détection GPS, en °C ou °F.
* **Centre d'actualités en direct**: Mise en page éditoriale en cartes complètes dans 5 catégories dédupliquées en 33 langues, avec lecteur vocal d'actualités optionnel (TTS).
* **Tableau de bord économique**: Indicateurs de marché en direct, devises et indices financiers dans une interface claire et optimisée pour la TV.
* **Hub sportif en direct pour 9 disciplines (365Scores)**: Scores en direct, probabilités de victoire, classements, meilleurs buteurs, gros titres et arrière-plans dynamiques de stades pour le football, basketball, tennis, handball, volleyball, football américain, hockey sur glace, baseball et rugby.
* **Notifications et Google Calendar**: Agenda mensuel, journalier (24h) et rappels à venir accessible depuis la barre supérieure, avec alarmes liées, synchronisation par profil, jours fériés Google et masquage sans suppression.

---

## Sécurité et autorisations

Salsa TV Launcher ne contient aucun SDK d'analyse ou de traçage et respecte des règles strictes de confidentialité sur l'appareil :

* **HTTPS par défaut** (`network_security_config.xml`): Le protocole HTTP non chiffré est désactivé au niveau global (cleartextTrafficPermitted="false"), avec des exceptions rigoureusement ciblées uniquement pour les flux anciens.
* **Navigation sécurisée dans WebView**: Google Safe Browsing est actif dans les WebView intégrées (EnableSafeBrowsing=true) avec désactivation de la collecte de métriques (MetricsOptOut=true).
* **Mises à jour OTA vérifiées**: AppUpdateManager vérifie version.json et les versions GitHub. Avant d'installer une mise à jour, il valide l'empreinte SHA-256, le nom du package et le certificat de signature de l'APK.
* **Aucune autorisation d'accès étendu aux fichiers**: Ne demande ni MANAGE_EXTERNAL_STORAGE ni READ_MEDIA_*. Les fonds d'écran, diaporamas, vidéos et audios utilisent le sélecteur de photos natif d'Android sans autorisation et le Storage Access Framework (SAF). Les téléchargements sont enregistrés dans Téléchargements via MediaStore sur Android 10+.

| Autorisation | Pourquoi elle est nécessaire |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Diffusion des chaînes IPTV, chargement de la météo, des actualités, de l'économie et des sports, catalogue du Store et mises à jour OTA GitHub. |
| `ACCESS_COARSE_LOCATION` | Localisation approximative au niveau de la ville pour le widget et le tableau de bord météo local (optionnelle). Pas de suivi GPS continu. |
| `RECORD_AUDIO` | Optionnelle. Utilisée uniquement lors de la recherche vocale pour rechercher des apps, chaînes IPTV ou requêtes web à la voix. |
| `REQUEST_INSTALL_PACKAGES` | Utilisée uniquement lors de l'installation explicite d'un APK via le Téléchargeur, le Store ou le gestionnaire de mise à jour. |
| `REQUEST_DELETE_PACKAGES` | Utilisée uniquement lorsque vous appuyez explicitement sur Désinstaller dans le Gestionnaire de stockage ou la Gestion des apps. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Utilisée uniquement lors de l'activation du bouclier local AdGuard DNS / Protection Familiale, qui redirige les requêtes DNS vers AdGuard DNS sans passer par des serveurs externes. |
| `RECEIVE_BOOT_COMPLETED` | Démarre le lanceur et rétablit le bouclier DNS optionnel après le redémarrage de l'appareil. |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `VIBRATE` | Optionnelle. Utilisée uniquement lorsqu'une alarme de rappel est liée à un événement du calendrier. |
| `READ_CALENDAR` & `WRITE_CALENDAR` | Optionnelle. Utilisée uniquement lorsqu'un profil associe son propre compte Google Calendar Android pour synchroniser ou créer des événements. |

---

## Captures d'écran

<div align="center">

| Écran d'accueil et lueur ambiante | Fonds d'écran 4K et photos |
| :---: | :---: |
| ![Écran d'accueil de Salsa TV Launcher avec lueur ambiante](docs/screenshots/home_screen.png) | ![Grille de fonds d'écran 4K dans Salsa TV Launcher](docs/screenshots/wallpaper_grid.png) |

| Lecteur IPTV intégré | Magasin d'applications |
| :---: | :---: |
| ![Lecteur IPTV dans Salsa TV Launcher](docs/screenshots/iptv_player.png) | ![Écran du Store dans Salsa TV Launcher](docs/screenshots/store_screen.png) |

| Portails de jeux | Téléchargeur (Downloader) |
| :---: | :---: |
| ![Portails de jeux web dans Salsa TV Launcher](docs/screenshots/gaming_portals.png) | ![Écran du Téléchargeur dans Salsa TV Launcher](docs/screenshots/mini_downloader.png) |

| Paramètres et raccourcis TV | Écrans de veille ambiants |
| :---: | :---: |
| ![Écran des paramètres et raccourcis TV](docs/screenshots/settings_screen.png) | ![Modes d'écran de veille ambiant](docs/screenshots/screensaver_modes.jpg) |

| Centre d'actualités | Hub de sports en direct |
| :---: | :---: |
| ![Centre d'actualités en direct dans Salsa TV Launcher](docs/screenshots/news_center.png) | ![Hub de sports en direct sur Android TV](docs/screenshots/sports_hub.png) |

| Tableau de bord économique | Météo en direct |
| :---: | :---: |
| ![Tableau de bord économique sur Android TV](docs/screenshots/economic_dashboard.png) | ![Écran de météo en direct sur Android TV](docs/screenshots/weather_screen.png) |

| Recherche vocale et universelle |
| :---: |
| ![Recherche universelle et vocale dans Salsa TV Launcher](docs/screenshots/voice_search.png) |

| Bandeau d'actualités inférieur en direct |
| :---: |
| ![Bandeau d'actualités en direct au bas de l'écran d'accueil](docs/screenshots/home_news_ticker.png) |

| Paramètres du mode Mobile | Lanceur en mode Mobile |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Paramètres du mode Mobile dans Salsa TV Launcher" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Salsa TV Launcher s'exécutant en mode Mobile sur smartphone" /> |

</div>

---

## Installation

> **Remarque sur la plateforme**: Salsa TV Launcher fonctionne nativement sur Android TV, Google TV et boîtiers TV avec télécommande D-pad. Il est également compatible avec les smartphones et tablettes Android grâce au mode Mobile, proposant réorganisation tactile par glisser-déposer, orientation portrait, paysage et automatique, icônes sans cadre et dock inférieur (portrait) ou barre d'accès rapide coulissante (paysage). Les outils dédiés à la TV, comme Launcher Manager par ADB local et les raccourcis télécommande, sont réservés aux téléviseurs. Sur téléphones et tablettes, définissez le lanceur par défaut dans les paramètres Accueil d'Android.

### Option 1 : Téléchargement direct de l'APK

Téléchargez le dernier APK sur votre Android TV ou appareil mobile:

👉 **[Télécharger le dernier APK de Salsa TV Launcher](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Lien court Downloader (code AFTVnews 8829018)**: [https://aftv.news/8829018](https://aftv.news/8829018) *(raccourcisseur d'URL tiers de Downloader)*

**Empreinte SHA-256 (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### Option 2 : Installation via ADB

```bash
# Connectez-vous à l'adresse IP de votre Android TV
adb connect <YOUR_TV_IP_ADDRESS>:5555

# Installez l'APK
adb install -r salsa-tv-launcher.apk
```

### Option 3 : Définir comme lanceur d'accueil par défaut

Utilisez l'outil intégré Launcher Manager via ADB local, sans avoir besoin d'un PC:

1. Ouvrez Paramètres > Système et raccourcis TV dans Salsa TV Launcher et sélectionnez Launcher Manager. Sur mobile, utilisez Définir/Changer de lanceur par défaut dans les paramètres Android.
2. Suivez l'assistant TV en 3 étapes : activez les Options pour les développeurs et le débogage USB/réseau, appuyez sur Connecter (cochez « Toujours autoriser » sur votre TV), puis appuyez sur « Set as HOME ».

L'application affiche un avertissement de sécurité avant de désactiver le lanceur d'origine. Vous pouvez restaurer le lanceur d'origine à tout moment en un seul clic.

---

## Raccourcis de la télécommande

| Touche télécommande | Action |
| :--- | :--- |
| **Flèches directionnelles (D-pad)** | Navigation rapide et fluide entre applications, chaînes et paramètres. |
| **OK / Centre du D-pad** | Ouvre l'application sélectionnée ou lance la chaîne IPTV. |
| **Appui long sur OK** | Ouvre le menu de gestion de l'application ou de la chaîne : réorganiser, verrouiller par code PIN, masquer, déplacer dans Jeux, infos de l'app et désinstaller. |
| **Touches numériques (0–9)** | Zapping numérique direct : accédez directement au numéro de chaîne IPTV depuis l'accueil, la liste des chaînes ou le lecteur. Appuyez sur OK pour valider ou Retour pour corriger. |
| **Menu (☰)** | Contextuel : ouvre les Paramètres sur l'accueil, les Réglages IPTV dans le lecteur (où INFO ou GUIDE bascule l'interface du lecteur) et le Mode Souris Virtuelle dans les portails web et jeux. |
| **Touche paramètres (KEYCODE_SETTINGS)** | Ouvre le Centre de contrôle rapide ou mène directement aux Paramètres, selon votre réglage de la barre supérieure. |
| **Retour (Back)** | Revient à l'écran précédent, ou reste sur l'accueil sans quitter vers le système. |
| **Double appui (2×)** | Protection du Mode Enfants : le premier appui sur Paramètres, Menu, Profils, IPTV ou appui long sur OK affiche un rappel de 2 secondes. Un second appui dans les 2 secondes ouvre la boîte de dialogue du code PIN. |

---

## Technologies utilisées

* **Langage**: [Kotlin](https://kotlinlang.org/)
* **Framework d'interface**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Architecture**: MVVM avec Coroutines et StateFlow
* **Chargement des images**: [Coil](https://coil-kt.github.io/coil/)
* **Lecture multimédia**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## Support et contact

Salsa TV Launcher est gratuit. Pour toute question, assistance ou suggestion, écrivez à : [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## Licence et droits d'auteur

Conçu et développé par © Osama Salsa. Ce dépôt héberge l'APK officiel, la documentation multilingue, le journal des modifications, les captures d'écran et les manifestes de mise à jour OTA vérifiés (version.json).

## Foire aux questions

### Quelle est la dernière version de Salsa TV Launcher ?
La dernière version est la **v6.15** (Build 90, APK compact de `8,17 Mo`).

### Comment installer via Downloader ?
Entrez le code **`8829018`** (ou `https://aftv.news/8829018`) dans Downloader pour installer la **v6.15**.

### Est-ce gratuit, sans publicité et compatible IPTV ?
Oui, gratuit, sans pub ni traceur, avec lecteur M3U/XMLTV EPG et **33 langues**.

**Mots-clés**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `downloader-8829018`, `4k-slideshow-wallpaper`, `salsa-tv-launcher`

*Lanceur Android TV, Google TV et IPTV sans pub — Dernière version : v6.15 (8,17 MB).*

---
<div align="center">
  <sub>Créé pour offrir une expérience de lanceur TV épurée, rapide et sans publicité à travers le monde.</sub>
</div>
