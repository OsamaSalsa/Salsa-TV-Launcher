**English** | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa TV Launcher

**Ad-free Android TV launcher and home screen with a built-in IPTV player, media center, and Google TV support. Also works on Android phones and tablets.**

Built with Kotlin and Jetpack Compose. Compatible with Android 8.0+ (Android TV, Google TV, TV boxes, and mobile phones/tablets).

![Salsa TV Launcher home screen on Android TV](docs/screenshots/home.jpg)

[![Android](https://img.shields.io/badge/Platform-Android%20TV%20%26%20Mobile-green.svg?style=for-the-badge&logo=android)](https://developer.android.com/tv)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-6.07-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/OsamaSalsa/Salsa-TV-Launcher/total?style=for-the-badge&logo=github&label=Downloads&color=FF0055)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)
[![Clean & Fast](https://img.shields.io/badge/Performance-Fast%20%26%20Lightweight-FFD700.svg?style=for-the-badge&logo=speedtest)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Ad-Free](https://img.shields.io/badge/Launcher-Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)

</div>

---

## Features

Most smart TV home screens are crowded with promotional banners, video auto-previews, and sponsored rows. Salsa TV Launcher is an ad-free launcher: it shows no ads of its own and includes no analytics or tracking SDKs. It combines everyday TV and mobile tools in one lightweight hub.

1. **IPTV Player with Favorites**: Multi-playlist M3U and XMLTV EPG player with one-click favorites on Home, numeric `0–9` channel zapping, and smart error recovery (`Next Channel` plus 15-second auto-retry). Pressing `OK` three times on the empty IPTV card unlocks a hidden gift.
2. **YouTube TV (TV and Mobile)**: Full YouTube TV Leanback experience in both TV Mode and Mobile Mode, with `SurfaceView` and H.264 stability, transparent overlays, and names in 32 languages. In Mobile Mode, a transparent bottom-right D-Pad and Back overlay hides during playback and leaves the bottom 15% clear for **Skip Ad** and player controls.
3. **Downloader**: Fast APK and file downloader, localized in all 32 languages (for example **Downloader** and **داونلودر**), with one-click APK installation and saving to `Downloads`.
4. **Live Store**: Online app catalog with no hardcoded bundled app lists. It includes web browsers, social media, players, and utilities across 9 categories.
5. **Four Gaming Portals and Web Bookmarks**: Play HTML5 web games with virtual mouse support on CrazyGames, Poki, Playhop, and EasyGames (`easy-games.io`). Web bookmarks include TechnoBaldy, YouTube Kids TV, Google, and custom sites, with auto-fetched high-resolution icons and automatic keyboard triggers on input fields.
6. **AdGuard DNS Shield**: Local VPN-based DNS filter with two modes: **Ads & Trackers Blocking** and **PIN-Protected Family Mode**. External websites, YouTube, and gaming portals may still show their own third-party ads.
7. **Voice Search and Fuzzy Search**: Searches installed apps, IPTV channels, Store entries, and web or YouTube queries at the same time, across 32-language scripts, with typo-tolerant matching.
8. **Notifications, Reminders & Google Calendar Center**: Open directly from the Top Bar bell icon to browse Month, 24-hour Full Day, and Upcoming Reminders views. Create or edit events with an optional **Linked Alarm** (exact alarm notification and on-screen ringing banner) or save as **Event Only**, sync each user profile's own Google Calendar (via device Android Calendar or a private HTTPS `.ics` feed), auto-add missing Google Religious and National Holidays by country, and hide or restore holidays and categories without deleting them.

> See the full release history from v3.1 to v6.07 in [CHANGELOG.md](CHANGELOG.md) and on [GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases).

### What's New in v6.07

* **GitHub-Hosted Section Intro Music**: On-demand MP3 intros hosted on GitHub (keeping the compact ~7.8 MB APK size) with HTTPS & MP3 validation, local caching, and silent offline fallback when opening **Weather**, **News**, **Economy**, and **Sports**.
* **Mobile Leading Page & Screensaver Audio Coordination**: Intros now play cleanly when opening or revisiting any hub on the **Mobile Leading Page** and stop immediately when swiping away. In **Dashboard Screensaver** (standalone or All-Dashboards cycle) with background music enabled, each section intro plays **first** while ambient music waits, then background music resumes automatically once the intro finishes or fails (skipped when News Voice Reader is on).
* **Faster Startup & App/Channel Icons**: Streamlined splash hold timings, deferred initial IPTV preload by 1.5s, expanded Coil memory & disk caches across mild memory trims, switched channel/category flows to `WhileSubscribed`, and prioritized TV (Leanback) icons & banners in two-wave parallel warm-up.

---

## Home Screen and Customization

* **Clean Home Screen**: The bottom grid has no Edit button. Reorder apps with **Long Press OK** on TV, or with long-press drag in Mobile Mode. The TV cursor parks unobtrusively, and the hero clock shrinks into a compact top bar once rows scroll past `240dp`.
* **Flat Visual Design**: Flat borders and focus highlights on every screen, card, dialog, and button, with no drop shadows or blur halos.
* **Layout, Glass, and Color Controls**: Choose top bar icons (**Control Center**, **Direct Settings**, or **Both**) and show or hide top menu labels (hidden by default). Set **Apps Start Position** (6 named levels, default `450`), **3–7 icons per row**, and glassmorphic opacity from 10% to 100%. Also available: **Material You** dynamic colors, **8 per-profile accent shades**, and a **Live UI Settings HUD** on Home.
* **Multilingual Clock, Date, and Greeting**: The full UI and typography support 32 languages, including Cairo for Arabic and Playpen Sans Arabic and Comic Relief for Kids. Clock options are 12h or 24h, with optional seconds and 3 sizes. Date formats are US or International, plus Arabic Levant and Iraq month names. Greetings can be custom or poetic and change by hour.
* **Mobile Mode and Quick Access Dock**: Built for Android phones and tablets alongside TVs. Swipe in a vertical Quick Access Dock in landscape, or use a persistent bottom dock in portrait. Optional sideloaded and phone apps appear with frameless icons, and touch drag-to-reorder works directly.
* **Live Bottom News Ticker (optional)**: Off by default and hidden in Kids Mode. Enable it in Live UI Settings to show a smooth, edge-to-edge ticker on Home. It cycles through color-coded **Breaking News**, **Economy** (stock indices, 4 forex and 4 crypto or metals with green and red trend arrows, and economic calendar events with country flags), **Sports** (football headlines and the latest 3 matches per league with club crests), and **Weather** (bulletin and 5-day forecast with mini icons). D-pad and touch scrolling remain unobstructed.

---

## Performance

* **Fast Parallel Preloading**: App packages, icons, and banners are decoded concurrently across multi-core CPUs at startup, so the launch stays responsive.
* **Smooth 60fps Transitions**: Hardware `graphicsLayer` focus transitions take 110ms, and lightweight radial ambient gradients keep scrolling smooth even on entry-level TV boxes.
* **Compact Build (about ~7.8 MB)**: R8 code shrinking, WebP banner optimization, and no unused assets keep the install small. The app runs no background analytics or tracking services.

---

## Screensaver and Ambient Sleep Mode

* **External Handover (`Disabled`)**: Releases `FLAG_KEEP_SCREEN_ON` so your Android TV's system screensaver or an external ambient app takes over.
* **Built-In Ambient Sleep (`Enabled`)**: The default timeout is 10 minutes, with options of 2, 5, 10, 15, and 30 minutes and an instant Live Preview. Five modes are available:
  * **Clock Mode (8 themes)**: Classic Minimalist, Emerald Aurora Reflection (mirrored clock and weather pills), Tech Activity Rings (RAM, storage, and CPU telemetry), Royal Gold Chronograph (sweeping hands, telemetry sub-dials, and a translucent crown watermark), and 4 Kids Kawaii Alarm themes matched to the Kids Mode backgrounds.
  * **4K Wallpaper and Info**: A 45-degree corner gradient shows 4K nature or Aurora backdrops (9 Aurora palettes) with the clock, date, and greeting.
  * **Cinematic Video and Local USB Playback (`m.youtube.com` and `Media3`)**: 5 ambient video presets, custom YouTube URLs or IDs, cached official YouTube titles in the app language, and local or USB video files through the Storage Access Framework (SAF).
  * **Photo Slideshow**: Plays custom storage or USB folders, selected images, or 4K packs. Motion options are Ken Burns, Gentle Zoom, and Static. There are 6 transitions, 7 particle overlays (Snow, Fireflies, Rain, Autumn Leaves, Sakura, Stars, Bokeh), background music or MP3, and night dimming.
  * **Smart Info Dashboards and Broadcast Text (12 themes)**: Auto-cycles Weather, News, Economy, and Sports dashboards, or shows 12 animated Broadcast Text backdrops (Aurora Silk, Synthwave 80s, Cosmic Orbit, Royal Arabesque, Audio Equalizer, Crystal Prism, and 6 classics) with a TTS Voice Reader and calm music tracks.

---

## Profiles, Kids Mode, and Privacy Controls

* **Multi-User Profiles**: Each user has separate preferences for accent color, wallpaper, screensaver, language, IPTV playlists and favorites, weather city and units, and sports favorites. Each profile also sets Open, PIN-Locked, or Hidden access for Apps, Games, Web, IPTV, Notifications, Settings, and Live UI.
* **Kids Mode with Mandatory PIN**: Four themes are available: Rainbow Unicorn, Magic Garden, Space Explorer, and Dino Jungle (1920×1080 GitHub themes). A **Kids Double-Tap (`2×`)** guard protects restricted buttons, sound effects are playful, and Family Protection DNS locks automatically.
* **PINs and Admin Recovery**: There is no default PIN (the old `1234` was removed). Creating a PIN requires entering it twice. Optional settings include a Profile Entry Lock, encrypted JSON backup and restore (with password protection or PIN exclusion), and a `Main` Admin **Master PIN** for recovery.
* **App Storage Manager and 10 System Shortcuts**: View user apps sorted by APK size (MB), uninstall unused apps, and open Wi-Fi, Ethernet, Display, Sound, Date and Time, Developer Options, System Settings, App Info, Storage Manager, and **Launcher Manager (Local ADB)**.

> **Important note on Kids and Family Protection Mode**: Exiting Family Protection Mode inside the launcher requires your 4-digit PIN. However, a launcher alone cannot stop a child from leaving through another installed app or the system Home button. To prevent that, set Salsa TV Launcher as the device's **Default Home App** and also lock **System Settings** (or other launchers and browsers) with the App Lock PIN.

---

## Integrated Live Dashboards

Open these from the Top Bar or the Dashboard screensaver:

* **Live Weather**: A 4-stage landscape reveal starts with an animated sky, then swipe up to show forecast cards. Includes portrait mode, a 7-day forecast, hourly metrics, direct city search, and GPS city detection, with °C or °F.
* **Live News Center**: Full-card editorial layout across 5 deduplicated categories in 32 languages, with an optional News Voice Reader (TTS).
* **Economic Dashboard**: Live market indicators, currencies, and financial indices in a clean TV layout.
* **9-Sport Live Sports Hub (365Scores)**: Live scores, win probabilities, standings, top players, headlines, and dynamic arena backgrounds for Football, Basketball, Tennis, Handball, Volleyball, American Football, Ice Hockey, Baseball, and Rugby.
* **Notifications & Google Calendar**: Full Month, 24-hour Day, and Upcoming Reminders planner accessible from the Top Bar, supporting event-linked alarms, per-profile Google Calendar sync, automatic Google Religious & National Holidays, and non-destructive hiding from settings.

---

## Security and Permissions

Salsa TV Launcher contains **no analytics or tracking SDKs** and follows strict on-device privacy practices:

* **HTTPS by default** (`network_security_config.xml`): Cleartext HTTP is disabled globally (`cleartextTrafficPermitted="false"`), with only narrowly scoped legacy exceptions where needed.
* **WebView Safe Browsing**: Google Safe Browsing is active in embedded WebViews (`EnableSafeBrowsing=true`), with metrics opt-out (`MetricsOptOut=true`).
* **Verified OTA updates**: `AppUpdateManager` checks `version.json` and GitHub Releases. Before installing an update, it verifies the **SHA-256 checksum**, the **package name**, and the matching **APK signing certificate**.
* **No broad storage or media permissions** (no `MANAGE_EXTERNAL_STORAGE` and no `READ_MEDIA_*`): Wallpapers, slideshows, videos, and audio use Android's zero-permission **Photo Picker** and the **Storage Access Framework (SAF)**. Downloads are saved to `Downloads` through MediaStore on Android 10+.

| Permission | Why It Is Needed |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Streaming IPTV channels, loading Weather, News, Economy, and Sports dashboards, the Store catalog, and GitHub OTA updates. |
| `ACCESS_COARSE_LOCATION` | Optional city-level location for the local Weather widget and dashboard. No fine GPS tracking. |
| `RECORD_AUDIO` | Optional. Used only when you start **Voice Search** to search apps, IPTV channels, or the web by voice. |
| `REQUEST_INSTALL_PACKAGES` | Used only when you explicitly install an APK through the Downloader, the Store, or the GitHub OTA Updater. |
| `REQUEST_DELETE_PACKAGES` | Used only when you explicitly tap **Uninstall** in App Storage Manager or App Management. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Used only when you enable the local **AdGuard DNS / Family Protection Shield**, which routes DNS queries to AdGuard DNS without external servers. |
| `RECEIVE_BOOT_COMPLETED` | Starts the launcher and restores the optional DNS Shield after a device restart. |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, & `VIBRATE` | Optional. Used only when you attach a reminder alarm to a calendar event so alerts fire on time. |
| `READ_CALENDAR` & `WRITE_CALENDAR` | Optional. Used only when a user profile connects its own Android Google Calendar account to view, sync, or create events. |

---

## Screenshots

<div align="center">

| Home Screen and Ambient Glow | 4K Wallpaper and Custom Photos |
| :---: | :---: |
| ![Salsa TV Launcher home screen with ambient glow](docs/screenshots/home_screen.png) | ![4K wallpaper grid in Salsa TV Launcher](docs/screenshots/wallpaper_grid.png) |

| Integrated IPTV Player | App Store |
| :---: | :---: |
| ![IPTV player inside Salsa TV Launcher](docs/screenshots/iptv_player.png) | ![App Store screen in Salsa TV Launcher](docs/screenshots/store_screen.png) |

| Gaming Portals | Downloader |
| :---: | :---: |
| ![Web gaming portals in Salsa TV Launcher](docs/screenshots/gaming_portals.png) | ![Downloader screen in Salsa TV Launcher](docs/screenshots/mini_downloader.png) |

| Settings and TV Shortcuts | Ambient Screensavers |
| :---: | :---: |
| ![Settings and TV shortcuts screen](docs/screenshots/settings_screen.png) | ![Ambient screensaver modes](docs/screenshots/screensaver_modes.jpg) |

| News Center | Live Sports Hub |
| :---: | :---: |
| ![Live News Center in Salsa TV Launcher](docs/screenshots/news_center.png) | ![Live Sports Hub on Android TV](docs/screenshots/sports_hub.png) |

| Economic Dashboard | Live Weather |
| :---: | :---: |
| ![Economic dashboard on Android TV](docs/screenshots/economic_dashboard.png) | ![Live weather screen on Android TV](docs/screenshots/weather_screen.png) |

| Voice and Universal Search |
| :---: |
| ![Universal and voice search in Salsa TV Launcher](docs/screenshots/voice_search.png) |

| Live Bottom News Ticker |
| :---: |
| ![Live news ticker at the bottom of the Home screen](docs/screenshots/home_news_ticker.png) |

| Mobile Mode Settings | Launcher in Mobile Mode |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Mobile Mode settings in Salsa TV Launcher" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Salsa TV Launcher running in Mobile Mode on a phone" /> |

</div>

---

## Installation

> **Platform note**: Salsa TV Launcher runs natively on **Android TV, Google TV, and TV boxes** with D-pad remote navigation. It also supports **Android phones and tablets** through Mobile Mode, which offers touch drag-to-reorder, Portrait, Landscape, and Auto orientation, frameless mobile app icons, and a bottom dock (portrait) or swipe-in Quick Access Dock (landscape). TV-only tools, such as the local ADB `Launcher Manager` and remote-control shortcuts, are for TV devices. On phones and tablets, set the default launcher in the standard Android Home settings.

### Option 1: Direct APK download

Download the latest APK to your Android TV or mobile device:

👉 **[Download the latest Salsa TV Launcher APK](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Downloader short link (AFTVnews code `8829018`)**: [https://aftv.news/8829018](https://aftv.news/8829018) *(third-party Downloader URL shortener)*

### Option 2: Install via ADB

```bash
# Connect to your Android TV's IP address
adb connect <YOUR_TV_IP_ADDRESS>:5555

# Install the APK
adb install -r salsa-tv-launcher.apk
```

### Option 3: Set as the default home launcher

Use the built-in **Launcher Manager** over local ADB, without an external PC:

1. Open **Settings > System & TV Shortcuts** inside Salsa TV Launcher and select **Launcher Manager**. On mobile, use **Set / Change Default Launcher** in Android Home settings.
2. Follow the 3-step TV wizard: enable **Developer Options and USB/Network Debugging**, tap **Connect** (approve *"Always allow"* once on your TV), then tap **Set as HOME**.

The app shows a safety warning before it disables the stock launcher. You can restore the stock launcher at any time with one tap.

---

## Remote Control Shortcuts

| Remote Key | Action |
| :--- | :--- |
| **D-pad arrows** | Fast navigation across apps, channels, and settings. |
| **OK / D-pad center** | Launch the selected app or play an IPTV channel. |
| **Long Press OK** | Opens the App and Channel Management menu: reorder, PIN lock, hide, move to Games, App Info, and uninstall. |
| **Number keys (`0–9`)** | **Quick channel zap**: jump to any IPTV channel number from Home, the Channel Browser, or the Player. Press `OK` to confirm and `Back` to edit. |
| **Menu (`☰`)** | Context-aware: opens **Settings** on Home, **IPTV Settings** in IPTV (where `INFO` or `GUIDE` toggles the player overlay), and **Virtual Mouse Mode** in Web Portals and Games. |
| **Settings key (`KEYCODE_SETTINGS`)** | Opens the Quick Control Center or goes directly to Settings, depending on your Top Bar icon preference. |
| **Back** | Returns to the previous screen, or stays on Home without exiting to the OS. |
| **Double-tap (`2×`)** | **Kids Mode protection**: the first press on Settings, Menu, Profiles, IPTV, or Long-Press `OK` shows a 2-second hint. A second press within 2 seconds opens the PIN dialog. |

---

## Tech Stack

* **Language & Source Breakdown**: [Kotlin](https://kotlinlang.org/) (~71.8% Kotlin, ~28.1% Android XML resources, ~0.1% Gradle Kotlin DSL — no Python in the app itself; `scripts/` contains only offline Python helpers for generating translated README files)
* **UI framework**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Architecture**: MVVM with Coroutines and StateFlow
* **Image loading**: [Coil](https://coil-kt.github.io/coil/)
* **Media playback**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## Support and Contact

Salsa TV Launcher is free. For support, questions, or suggestions, email [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## License and Copyright

Designed and developed by **© Osama Salsa**. This repository hosts the official compiled release APK, multilingual documentation, the changelog, screenshots, and verified OTA auto-update manifests (`version.json`).

<div align="center">
  <sub>Made for a clean, fast, ad-free launcher experience worldwide.</sub>
</div>
