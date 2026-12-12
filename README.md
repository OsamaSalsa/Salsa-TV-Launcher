**English** | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | [Türkçe](README_tr.md) | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![Home Screen](docs/screenshots/home.jpg)

![Choose Your Experience Mode - TV or Mobile](docs/screenshots/mode_selection.png)

**A modern, customizable, fast, ad-free Android TV & Mobile launcher & media center built with Jetpack Compose.**  
*The All-in-One TV & Mobile hub that brings apps, live IPTV, entertainment portals, and ambient dashboards together.*

✅ **Compatible with Android 8.0+ (Android TV, Google TV, TV Boxes & Mobile Phones/Tablets)**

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

## 🚀 Core Integrated Modules

Most smart TV interfaces are crowded with promotional banners, video auto-previews, and sponsored rows. **Salsa TV Launcher** is an ad-free launcher (no ads from the launcher itself, and no analytics or tracking SDKs) combining your everyday TV and mobile essentials in one lightweight hub:

1. **📺 Integrated IPTV & Favorites Row**: Multi-playlist M3U/XMLTV EPG player with 1-click favorites right on Home, numeric `0–9` channel zapping, smart error recovery (`Next Channel` + 15s auto-retry), and an Easter-egg **3× `OK` Gift Unlock** on the empty IPTV card.
2. **🎥 Localized YouTube TV (TV & Mobile)**: Full YouTube TV Leanback experience across both TV Mode and Mobile Mode (`SurfaceView` / H.264 stability, transparent overlays, 21-language naming), paired in Mobile Mode with a transparent bottom-right floating **D-Pad + Back** overlay that auto-hides during playback and leaves the bottom 15% clear for **Skip Ad** and player controls.
3. **📥 Downloader**: High-speed APK and file downloader localized in all 21 languages (e.g., **Downloader** / **داونلودر**) with 1-click APK installation and direct saving to `Downloads`.
4. **🛒 Live Store**: Dynamic online catalog (no hardcoded bundled app lists) featuring **Web Browsers**, **Social Media**, players, and utilities across 9 categories.
5. **🕹️ 4 Instant Gaming Portals**: Play HTML5 web games with virtual mouse support on **CrazyGames**, **Poki**, **Playhop**, and **EasyGames** (`easy-games.io`), plus web bookmarks (**TechnoBaldy**, **YouTube Kids TV**, **Google**, custom sites) with auto-fetched high-res icons and automatic IME keyboard triggers on inputs.
6. **🛡️ System-Wide AdGuard DNS Shield**: Local VPN DNS filter offering **Ads & Trackers Blocking** or **PIN-Protected Family Mode** (*external websites, YouTube, or gaming portals may still show their own third-party ads*).
7. **🎙️ Universal Voice & Fuzzy Search (`🎤`)**: Searches installed apps, IPTV channels, Store entries, and web/YouTube queries simultaneously across 21-language scripts and typo-tolerant matching.

---

## 🆕 What's New (Latest Releases)

### Version 5.30
* 🎥 **YouTube TV in Mobile Mode + Smart Floating D-Pad Overlay**: Opens the full **YouTube TV** interface in Mobile Mode too, paired with a compact transparent bottom-right **D-Pad + Back** overlay featuring non-blocking touch pass-through, navigation-bar safe padding, a **bottom 15% exclusion zone** so tapping **Skip Ad** never triggers the overlay, instant auto-hide as soon as a video or ad starts playing, and 10-second inactivity hide with tap-to-wake on the upper 85% of the screen.
* 🔒 **Zero-Permission Photo Picker & Scoped Storage (5.19 MB Build)**: Removed broad storage/media permissions (`READ_MEDIA_*`, `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`) in favor of Android's zero-permission **Photo Picker** and **Storage Access Framework (SAF)** with automatic app-private persistence, scoped downloads in **Store** and **Downloader**, cleaned translations/warnings, and a lighter **5.19 MB** compact APK.

### Version 5.27
* 📱 **One-Time Startup Mode Selector, Drag-to-Dock & Top 4 Action Targets**: Choose **TV Mode** or **Mobile Mode** on a one-time full-screen startup screen before the Default Launcher prompt (with Mobile Mode defaulting to **Auto** orientation and **Left** dock); drag apps directly into the Quick Access Dock, drag apps or channels onto the top 4 action icons (**App Info, Hide, PIN Lock, Delete**), or long-press the empty Home desktop to open **Live UI Settings**.
* 📺 **Direct IPTV Channels & Uniform Mobile UI**: Open built-in IPTV channels directly without pressing 3 times, hide the virtual mouse pointer in Mobile Mode web portals, and enjoy uniform square mobile icons, 2×2 portrait Info Cards, and enlarged Live UI Settings that block background app taps.

### Version 5.26
* 📱 **Persistent Portrait Mobile Bottom Dock**: In portrait orientation, the Quick Access Dock turns into a frosted horizontal bar fixed at the bottom above system insets, with horizontal long-press drag-to-reorder.
* 📐 **Adaptive Portrait Layouts & Collapsible Mobile Settings**: Added responsive portrait layouts across **Settings** (bottom navigation bar), **Weather**, **Economic Dashboard**, **Sports Hub**, and **News Center**; moved **Apps Per Row** inside **Mobile Settings** so extra phone options appear only when Mobile Mode is active.

> 📜 See the full release history from **v3.1 to v5.30** in **[CHANGELOG.md](CHANGELOG.md)** and on **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)**.

---

## 🏠 Home Screen, Customization & Mobile Mode

* **Clean Home Screen**: Launches with a clean bottom grid (no cluttering Edit button at the bottom; reorder via **Long Press `OK`** on TV or **long-press drag** in Mobile Mode), an unobtrusive parked cursor on TV, and a smart hero clock that shrinks into a compact top bar once rows scroll within `240dp`.
* **100% Flat Shadowless Visual Design**: Crisp flat borders and focus highlights across every screen, card, dialog, and button without drop shadows or blur halos.
* **Layout, Glass & Color Controls**: Customize top bar icons (**Control Center**, **Direct Settings**, or **Both**), top menu section labels (hidden by default), **Apps Start Position** (6 named levels, default `450`), **3–7 icons per row**, glassmorphic opacity (10%–100%), **Material You** dynamic colors, **8 per-profile accent shades**, and **Live UI Settings HUD** on Home.
* **Multilingual Clock, Date & Greeting (21 Languages)**: Complete UI & typography (**Cairo** Arabic, **Playpen Sans Arabic** / **Comic Relief** Kids fonts) in 21 languages, `12h/24h` clock formats with optional seconds & 3 sizes, 9 US/International date formats, and custom/poetic hourly greetings.
* **Mobile Mode & Quick Access Dock**: Designed for Android phones and tablets alongside TVs—enables a swipe-in vertical Quick Access Dock in landscape (persistent bottom bar in portrait), optional sideloaded/phone apps with frameless icons, and direct touch drag-to-reorder.

---

## ⚡ Performance & Lightweight Engineering

* **Fast Parallel Preloading**: App packages, icons, and banners are decoded concurrently across multi-core CPUs at startup for responsive launch without UI stalls.
* **GPU-Accelerated 60fps Transitions**: Hardware `graphicsLayer` focus transitions (110ms) and lightweight radial ambient gradients maintain smooth scrolling even on entry-level TV boxes.
* **Compact Build (~5.2 MB)**: R8 code shrinking, WebP banner optimization, and zero unused assets keep the install footprint small with no background analytics or tracking services.

---

## 🌙 Intelligent Screensaver & Ambient Sleep Mode

* **External Handover (`Disabled` Mode)**: Clears `FLAG_KEEP_SCREEN_ON` so your Android TV's system screensaver or external ambient app takes over naturally.
* **Built-In Ambient Sleep (`Enabled`)**: Default **10-minute** timeout (`2`, `5`, `10`, `15`, `30` min) with instant **Live Preview** and 5 customizable modes:
  * **Clock Mode (8 Themes)**: Classic Minimalist, **Emerald Aurora Reflection** (live baseline-aligned mirrored clock & weather pills), **Tech Activity Rings** (RAM/Storage/CPU telemetry), **Royal Gold Chronograph** (sweeping hands, live telemetry sub-dials, translucent crown watermark), plus **4 Kids Kawaii Alarm** themes matched 1-to-1 with Kids Mode backgrounds.
  * **4K Wallpaper & Info**: 45-degree corner gradient showcasing 4K nature/Aurora backdrops (9 Aurora palettes) alongside clock, date, and greeting.
  * **Cinematic Video & Local USB Playback (`m.youtube.com` / `Media3`)**: 5 ambient video presets, custom YouTube URLs/IDs, cached official YouTube titles matching app language, or local/USB video files via SAF.
  * **Photo Slideshow**: Play custom storage/USB folders, selected images, or 4K packs with **Ken Burns / Gentle Zoom / Static** motion, 6 transitions, 7 atmospheric particle overlays (Snow, Fireflies, Rain, Autumn Leaves, Sakura, Stars, Bokeh), background music/MP3, and night dimming.
  * **Smart Info Dashboards & Broadcast Text (12 Themes)**: Auto-cycle Weather / News / Economy / Sports dashboards, or showcase 12 animated Broadcast Text studio backdrops (**Aurora Silk**, **Synthwave 80s**, **Cosmic Orbit**, **Royal Arabesque**, **Audio Equalizer**, **Crystal Prism**, and 6 classics) with **TTS Voice Reader** and calm music tracks.

---

## 🔒 Profiles, Kids Mode, Privacy & System Tools

* **Multi-User Profiles & Per-Profile Isolation**: Independent preferences per user (accent color, wallpaper, screensaver, language, IPTV playlists & favorites, weather city/unit, sports favorites, and granular **Open / PIN-Locked / Hidden** controls for **Apps, Games, Web, IPTV, Settings, and Live UI**).
* **Mandatory-PIN Kids Mode (`4 Themes`)**: Features **Rainbow Unicorn**, **Magic Garden**, **Space Explorer**, and **Dino Jungle** (`1920×1080` GitHub themes), **Kids Double-Tap (`2×`)** hint guard on restricted buttons, playful sound effects, and automatically locked **Family Protection DNS**.
* **Masked Double-Entry PINs & Admin `Master PIN`**: No hardcoded default PIN (`1234` removed); creating a PIN requires entering it twice, optional **Profile Entry Lock**, encrypted JSON Backup/Restore (with password protection or PIN exclusion), and **`Main` Admin `Master PIN`** recovery.
* **App Storage Manager & 10 System Shortcuts**: Inspect user apps sorted by APK size (`MB`), uninstall unused apps, and access Wi-Fi, Ethernet, Display, Sound, Date & Time, Developer Options, System Settings, App Info, Storage Manager, and **Launcher Manager (Local ADB)**.

> ⚠️ **Important Note on Kids / Family Protection Mode**: Exiting Family Protection Mode inside the launcher is protected by your 4-digit PIN. However, **a launcher alone cannot prevent a child from exiting via another installed app or the system `Home` button** unless **Salsa TV Launcher** is set as the device's **Default Home App** and you also lock **System Settings** (or other launchers/browsers) with the App Lock PIN.

---

## 🌐 4 Integrated Live Dashboards

Access directly from the Top Bar or Dashboard Screensaver:
* **🌤️ Live Weather Hub**: Progressive 3-stage screen (animated sun/cloud/rain/snow scenes, 7-day forecast, hourly metrics), direct city search, and GPS city auto-detection (`°C` / `°F`).
* **📰 Live News Center**: Full-card editorial layout across 5 deduplicated categories in 21 languages with optional **News Voice Reader (TTS)**.
* **💹 Economic Dashboard**: Live market indicators, currencies, and financial indices in a distraction-free TV layout.
* **🏆 9-Sport Live Sports Hub (365Scores)**: Live scores, win probabilities, standings, top players, headlines, and dynamic arena backgrounds for **9 core sports**: **Football**, **Basketball**, **Tennis**, **Handball**, **Volleyball**, **American Football**, **Ice Hockey**, **Baseball**, and **Rugby**.

---

## 🛡️ Security & Permissions Transparency

Salsa TV Launcher contains **no analytics or tracking SDKs** and follows strict on-device privacy practices:
* **HTTPS-By-Default (`network_security_config.xml`)**: Global cleartext HTTP traffic is disabled (`cleartextTrafficPermitted="false"`), allowing only narrowly scoped legacy exceptions where required.
* **WebView Safe Browsing Enabled**: Google Safe Browsing is active across embedded WebViews (`EnableSafeBrowsing=true`) with metrics opt-out (`MetricsOptOut=true`).
* **Verified OTA Auto-Updates**: `AppUpdateManager` checks `version.json` and GitHub Releases, verifying **SHA-256 checksum**, **package name**, and matching **APK signing certificate** before launching an update.
* **Zero Broad Storage/Media Permissions (`No MANAGE_EXTERNAL_STORAGE`, `No READ_MEDIA_*`)**: Uses Android's zero-permission **Photo Picker** and **Storage Access Framework (SAF)** for wallpapers, slideshows, videos, and audio, plus app-scoped downloads (mirrored to `Downloads` via MediaStore on Android 10+).

| Permission | Why It Is Needed |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Streaming IPTV channels, fetching Weather/News/Economy/Sports Hub dashboards, Store catalog, and GitHub OTA updates. |
| `ACCESS_COARSE_LOCATION` | Optional approximate (city-level) location fallback for the local Weather widget & dashboard (no fine GPS tracking). |
| `RECORD_AUDIO` | Optional; used exclusively when you trigger **Voice Search (`🎤`)** to search apps, IPTV channels, or the web by voice. |
| `REQUEST_INSTALL_PACKAGES` | Used only when you explicitly install an APK via **Downloader**, **Store**, or **GitHub OTA Updater**. |
| `REQUEST_DELETE_PACKAGES` | Used only when you explicitly tap **Uninstall** inside **App Storage Manager** or App Management. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Used only when you enable the local **AdGuard DNS / Family Protection Shield** to route DNS queries to AdGuard DNS without external servers. |
| `RECEIVE_BOOT_COMPLETED` | Starts the launcher and restores the optional DNS Shield cleanly on device boot. |

---

## 📱 Screenshots

<div align="center">

| Home Screen & Ambient Glow | 4K Wallpaper & Custom Photos |
| :---: | :---: |
| ![Home Screen](docs/screenshots/home_screen.png) | ![Wallpapers](docs/screenshots/wallpaper_grid.png) |

| Integrated IPTV Player | Store |
| :---: | :---: |
| ![IPTV Player](docs/screenshots/iptv_player.png) | ![Store](docs/screenshots/store_screen.png) |

| Gaming Portals | Downloader |
| :---: | :---: |
| ![Gaming Portals](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| Settings & TV Shortcuts | Ambient Screensavers |
| :---: | :---: |
| ![Settings & TV Shortcuts](docs/screenshots/settings_screen.png) | ![Ambient Screensavers](docs/screenshots/screensaver_modes.jpg) |

| News Center | Live Sports Hub |
| :---: | :---: |
| ![News Center](docs/screenshots/news_center.png) | ![Live Sports Hub](docs/screenshots/sports_hub.png) |

| Economic Dashboard | Live Weather |
| :---: | :---: |
| ![Economic Dashboard](docs/screenshots/economic_dashboard.png) | ![Live Weather](docs/screenshots/weather_screen.png) |

| Universal & Voice Search |
| :---: |
| ![Universal & Voice Search](docs/screenshots/voice_search.png) |

| Choose Your Experience Mode (TV / Mobile) |
| :---: |
| ![Choose Your Experience Mode (TV / Mobile)](docs/screenshots/mode_selection.png) |

| Mobile Mode Settings | Launcher in Mobile Mode |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Mobile Mode Settings" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Launcher in Mobile Mode" /> |

</div>

---

## 📥 APK Download & Installation

> ℹ️ **Platform Note**: Salsa TV Launcher runs natively on **Android TV, Google TV, and TV Boxes** (D-Pad remote navigation) and supports **Android smartphones and tablets** through its built-in **Mobile Mode** (touch drag-to-reorder, Portrait/Landscape/Auto orientation, frameless mobile app icons, and a persistent portrait bottom dock / swipe-in landscape Quick Access Dock). Note that TV-specific tools such as local ADB `Launcher Manager` and remote-control shortcuts are tailored for TV devices, while phones/tablets set their default launcher via standard Android Home Settings.

### Option 1: Direct APK Download
Download the latest compiled release APK directly to your Android TV or mobile device:

👉 **[Download Latest Salsa TV Launcher APK](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **External Downloader Short Link (AFTVnews Code `8829018`)**: **[https://aftv.news/8829018](https://aftv.news/8829018)** *(third-party Downloader URL shortener)*

### Option 2: Installation via ADB
```bash
# Connect to your Android TV IP address
adb connect <YOUR_TV_IP_ADDRESS>:5555

# Install the APK
adb install -r salsa-tv-launcher.apk
```

### Option 3: Setting as Default Home Launcher (Built-in `Launcher Manager` via Local ADB)
1. Open **Settings > System & TV Shortcuts** inside Salsa TV Launcher and select **Launcher Manager** (or use **Set / Change Default Launcher** via Android Home Settings on mobile).
2. Follow the 3-step TV wizard: enable **Developer Options & USB/Network Debugging**, tap **Connect** (approve *"Always allow"* once on your TV), and tap **Set as HOME** without needing an external PC (with a safety warning before disabling stock launcher and 1-click **Restore stock launcher** anytime).

---

## 🎮 Remote Control Shortcuts

| Remote Key | Action |
| :--- | :--- |
| **D-Pad Arrows** | Fast navigation across apps, channels, and settings. |
| **OK / D-Pad Center** | Launch selected app or play IPTV channel. |
| **Long Press OK** | Opens App/Channel Management Menu (Reorder, PIN Lock, Hide, Move to Games, App Info/Uninstall). |
| **Number Keys (`0–9`)** | **Quick Channel Zap**: jump directly to any IPTV channel number from Home, Channel Browser, or Player (`OK` to confirm, `Back` to edit). |
| **Menu (`☰` Three Lines)** | Context-aware: opens **Settings** on Home, **IPTV Settings** in IPTV (`INFO`/`GUIDE` toggle player OSD), and **Virtual Mouse Mode** in Web Portals & Games. |
| **Voice / Google Assistant (`🎤`)** | Opens Universal Voice Search across apps, IPTV channels, and web queries. |
| **Settings Key (`KEYCODE_SETTINGS`)** | Opens Quick Control Center or jumps directly to Settings (based on your Top Bar Icon preference). |
| **Back Button** | Returns to previous screen or safely stays on Home without exiting to OS. |
| **Double-Tap (`Double-tap • 2×`)** | **Kids Mode Protection**: 1st press on Settings, Menu (`☰`), Profiles, IPTV, or Long-Press `OK` shows a 2-second hint; 2nd press within 2s opens the PIN dialog. |

---

## 🛠️ Tech Stack

* **Language**: [Kotlin](https://kotlinlang.org/)
* **UI Framework**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Architecture**: MVVM + Coroutines & StateFlow
* **Image Engine**: [Coil](https://coil-kt.github.io/coil/)
* **Media Playback**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 Support & Contact

Salsa TV Launcher is a free and useful tool. For support, questions, or suggestions, contact us at 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## 📄 License & Copyright

Designed and developed by **© Osama Salsa**.  
This repository hosts the official compiled release APK, multilingual documentation, changelog, screenshots, and verified OTA auto-update manifests (`version.json`).

<div align="center">
  <sub>Made with ❤️ for a clean, fast, ad-free launcher experience worldwide.</sub>
</div>
