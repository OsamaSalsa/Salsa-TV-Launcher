**English** | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa TV Launcher (v6.15) — Ad-Free Android TV, Google TV & IPTV Launcher

**Fast, lightweight, ad-free Android TV & Google TV home screen launcher with a built-in M3U/XMLTV IPTV player, 4K slideshow wallpapers, live dashboards, Google Calendar sync, and 33 languages. Also works on Android phones, tablets, and TV boxes.**

Latest version: **v6.15** (Build 90 • `8.17 MB` compact APK) • Built with Kotlin and Jetpack Compose for Android 8.0+ • Downloader Code: **`8829018`**

![Salsa TV Launcher v6.15 home screen on Android TV](docs/screenshots/home.jpg)

[![Android](https://img.shields.io/badge/Platform-Android%20TV%20%26%20Mobile-green.svg?style=for-the-badge&logo=android)](https://developer.android.com/tv)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-6.15-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest)
[![APK Size](https://img.shields.io/badge/APK-8.17%20MB-0284C7.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)
[![Downloads](https://img.shields.io/github/downloads/OsamaSalsa/Salsa-TV-Launcher/total?style=for-the-badge&logo=github&label=Downloads&color=FF0055)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)
[![Clean & Fast](https://img.shields.io/badge/Performance-Fast%20%26%20Lightweight-FFD700.svg?style=for-the-badge&logo=speedtest)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Ad-Free](https://img.shields.io/badge/Launcher-Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)

[Download APK v6.15](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk) • [Features](#features) • [What's New in v6.15](#whats-new-in-v615) • [Installation](#installation) • [Screenshots](#screenshots) • [FAQ](#frequently-asked-questions) • [Changelog](CHANGELOG.md)

</div>

---

## Features

Most smart TV home screens are crowded with promotional banners, video auto-previews, and sponsored rows. **Salsa TV Launcher** is a clean, **ad-free Android TV and Google TV launcher** with zero analytics or tracking SDKs. It combines everyday TV, IPTV, streaming, gaming, and mobile tools in one fast, lightweight hub (**`8.17 MB`**).

1. **IPTV Player with Favorites & EPG**: Multi-playlist M3U and XMLTV EPG player with one-click favorites on Home, numeric `0–9` channel zapping, and smart error recovery (`Next Channel` plus 15-second auto-retry). Pressing `OK` three times on the empty IPTV card unlocks a hidden gift.
2. **YouTube TV (TV and Mobile)**: Full YouTube TV Leanback experience in both TV Mode and Mobile Mode, with `SurfaceView` and H.264 stability, transparent overlays, and localized labels across **33 languages**. In Mobile Mode, a transparent bottom-right D-Pad and Back overlay hides during playback and leaves the bottom 15% clear for **Skip Ad** and player controls.
3. **Built-in APK Downloader**: Fast APK and file downloader localized in all **33 languages** (for example **Downloader** and **داونلودر**), with one-click APK installation and saving to `Downloads`.
4. **Live App Store**: Online app catalog with no hardcoded bundled app lists. Includes web browsers, social media, media players, and utilities across 9 categories.
5. **Four Web Gaming Portals & Bookmarks**: Play HTML5 web games with virtual mouse support on CrazyGames, Poki, Playhop, and EasyGames (`easy-games.io`). Web bookmarks include TechnoBaldy, YouTube Kids TV, Google, and custom sites, with auto-fetched high-resolution icons and automatic keyboard triggers on input fields.
6. **AdGuard DNS Shield**: Local VPN-based DNS filter with two modes: **Ads & Trackers Blocking** and **PIN-Protected Family Mode**. External websites, YouTube, and gaming portals may still show their own third-party ads.
7. **Voice Search & Fuzzy Universal Search**: Searches installed apps, IPTV channels, Store entries, and web or YouTube queries simultaneously across **33-language** scripts with typo-tolerant matching.
8. **Notifications, Reminders & Auto Google Calendar Sync**: Open directly from the Top Bar bell icon to browse full-screen Month, 24-hour Day, and Upcoming Reminders views with full RTL support. Create or edit events with an optional **Linked Alarm** (exact alarm notification, ringing banner, unified alert volume slider, and remote Left/Right dismissal) or save as **Event Only**. Automatically syncs each profile's Google Calendar every 15 minutes (via device Android Calendar or private HTTPS `.ics` feed), auto-adds Google Religious and National Holidays by country, and supports hiding or restoring categories without deleting them.
9. **Custom News Sources Manager (RSS / Atom)**: Manage per-language news feeds directly from the News Center—toggle or rename defaults, add one-tap curated suggestions, localize regional feeds, or add/edit/delete custom RSS/Atom sources with URL validation and one-tap reset.
10. **First-Install Setup Wizard (33 Languages)**: Guided onboarding on fresh installs (and re-openable anytime from **Settings > Essentials**) displaying the active dynamic main background dimmed by **50%** with translucent window and inner control blocks at **80% visibility**, collapsed system-default language picker, Default Launcher step with landscape-only **Launcher Manager** reveal fallback, inline 2-column Favorite Channels picker, and Google Calendar/holiday defaults.

> See the full release history from v3.1 to **v6.15** in [CHANGELOG.md](CHANGELOG.md) and on [GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases).

---

### What's New in v6.15

**Latest release: v6.15 (versionCode 90 • `8.17 MB` compact APK • SHA-256 verified)**

* **Mobile Dock Drag-and-Drop Reordering (v6.15)**: Long-press any icon on the Mobile Mode bottom dock and drag it left or right with your finger to reorder directly—with haptic feedback, smooth edge auto-scroll, persistent per-profile order, RTL/LTR accuracy, and **no popup menu**.
* **GitHub Wallpapers Catalog, Larger Mobile Icons & TV Inputs (v6.15)**: Moved all **202 wallpapers** (including Islamic & Prayer backgrounds) to GitHub (`wallpapers_media/`) with thumbnails and `catalog.json` metadata showing photo title and author beneath the clock during slideshow screensavers; removed bundled wallpapers from the APK; enlarged Mobile Mode icons responsively with 2-line labels and exact multi-density mobile launcher icons; moved **TV Inputs** into a floating two-pane Home top bar menu using the standard Android TV Inputs icon; and added a Christian 4K wallpaper category.
* **Live UI Settings D-Pad Fix & Exit Focus Release (v6.11)**: Fixed D-pad routing inside `LiveUiSettingsOverlay` so UP/DOWN/LEFT/RIGHT/OK respond immediately, removed duplicate animated aurora loops inside the HUD windows, prevented Kids Mode profile-state re-emissions from closing the overlay, and disabled focus retention during exit animations so remote arrows work immediately after closing Live UI Settings.
* **Full-App TV Remote Focus Recovery & Smooth Navigation (v6.09 & v6.11)**: Returning to Home from **Settings, Weather, Economy, Sports, News, Alerts, Network, IPTV, Universal Search, Profile Switcher, or Live UI Settings** now restores D-pad focus straight to the originating top-bar icon, backed by an instant arrow-key recovery guard on Home. Added RTL-aware Left/Right jumps in Settings, eliminated `FocusRequester` churn, tightened exit transitions, replaced native `PopupWindow` tooltips with a single RTL/LTR-accurate in-tree tooltip, and fixed key-listener ordering in **IPTV Player** and **Alarm** overlays.
* **Concise Top Menu Labels & Cairo Arabic Tooltips (v6.11)**: Shortened Home top menu labels and tooltips across all **33 languages** (e.g., *Weather*, *Economy*, *Sports*, *News*, *Alerts*, *TV*, *Live UI*, *Settings*), anchored tooltips tightly directly beneath each focused icon regardless of header height, and applied the **Cairo** font for Arabic tooltip labels.
* **Setup Wizard Backdrop & Opacity Update (v6.08–v6.11)**: Updated the 33-language Setup Wizard to display the active dynamic main background dimmed by **50%** with translucent window and inner control blocks set to **80% visibility** (`alpha = 0.80f`), complete with a collapsed system-default language picker, landscape-only **Launcher Manager** reveal, and an enlarged 2-column Favorite Channels picker.
* **4K Slideshow Background & Preload-Then-Crossfade Transitions (v6.10)**: Added a **15-minute auto-rotating 4K Slideshow Background** (by category or All) with next-photo prefetch and manual **Next Photo** skip, smooth preload-then-crossfade transitions (`1.5s` main backdrop / `1.1s` dimmed overlays, `250ms` with Reduce Motion), default wallpaper visibility at **80%**, sharp `0dp` borderless black channel/app cards at **50% opacity** with ambient glow, and borderless white Top Bar icons inverting on focus.
* **Bundled Offline Startup Intro Audio & Section Intros (v6.07–v6.09)**: Bundled `startup_intro.mp3` inside the APK for instant offline launch audio alongside the splash screen (never replaying on alarms or external app returns), paired with on-demand GitHub-hosted MP3 intros for **Weather, News, Economy, and Sports** and intro-first **Screensaver** audio coordination.
* **News Sources Manager, Economy 12H Candles & Hardened Alarms (v6.08 & v6.10)**: Added custom RSS/Atom feed management in News, live-aggregated **12H OHLC candlestick charts** in Economy, automatic **15-minute background Google Calendar sync**, unified alert volume with remote Left/Right dismissal, hardened background alarms (`SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED`), retired persistent keep-alive notifications, system-driven screensaver timing, and Play Protect release hardening.

---

## Home Screen and Customization

* **Clean Home Screen**: The bottom grid has no Edit button. Reorder apps with **Long Press OK** on TV, or with long-press drag in Mobile Mode. The TV cursor parks unobtrusively, and the hero clock shrinks into a compact top bar once rows scroll past `240dp`.
* **Flat Visual Design & Sharp Cards**: Flat borders and focus highlights on every screen, card, dialog, and button with no drop shadows or blur halos. App and channel cards default to sharp `0dp` borderless corners with black card backgrounds at `50%` opacity and dynamic ambient glow.
* **Layout, Glass, Wallpaper Slideshow & Color Controls**: Borderless white Top Bar icons invert cleanly to white background with black icon on focus, with concise labels positioned tightly underneath. Choose Top Bar icons (**Control Center**, **Direct Settings**, or **Both**), **Apps Start Position** (6 levels, default `450`), **3–7 icons per row**, glassmorphic opacity (`10%–100%`), **4K Slideshow Background** (15-min rotation + manual skip), default **80% wallpaper visibility**, **Material You** dynamic colors, **8 per-profile accent shades**, and the **Live UI Settings HUD**.
* **Multilingual Clock, Date, and Greeting (33 Languages)**: Full UI and typography across **33 languages**, including **Cairo** for Arabic (supporting both LTR Arabic and RTL Arabic) and **Playpen Sans Arabic** / **Comic Relief** for Kids. Clock options are 12h or 24h with optional seconds and 3 sizes; date formats are US or International plus Levant/Iraq month names; greetings change by hour or stay custom.
* **Mobile Mode and Quick Access Dock**: Built for Android phones and tablets alongside TVs. Swipe in a vertical Quick Access Dock in landscape, or use a persistent bottom dock in portrait. Optional sideloaded and phone apps appear with frameless icons and direct touch drag-to-reorder.
* **Live Bottom News Ticker (optional)**: Off by default and hidden in Kids Mode. Enable it in Live UI Settings to show a smooth edge-to-edge ticker cycling through **Breaking News**, **Economy** (stock indices, 4 forex, 4 crypto/metals with trend arrows, and economic calendar events with flags), **Sports** (football headlines and latest 3 matches per league with club crests), and **Weather** (bulletin and 5-day forecast).

---

## Performance

* **Fast Parallel Preloading**: App packages, icons, and banners are decoded concurrently across multi-core CPUs at startup, prioritizing Leanback TV icons/banners in Wave 1 while deferring initial IPTV preload for instant Home responsiveness.
* **Smooth 60fps Transitions**: Hardware `graphicsLayer` focus transitions, tightened page exits, in-tree Top Bar tooltips, and lightweight radial ambient gradients keep scrolling fluid even on budget TV boxes.
* **Compact Build (`8.17 MB`)**: R8 code shrinking, WebP banner optimization, and zero unused assets keep the APK tiny with no background analytics or tracking services.

---

## Screensaver and Ambient Sleep Mode

* **System-Driven Screensaver (`Disabled` / External Handover)**: Aligns cleanly with Android TV's system screensaver selection and timeout by releasing `FLAG_KEEP_SCREEN_ON`.
* **Built-In Ambient Sleep (`Enabled`)**: Default timeout is 10 minutes (options: 2, 5, 10, 15, 30 min) with instant Live Preview. Five modes are available:
  * **Clock Mode (8 themes)**: Classic Minimalist, Emerald Aurora Reflection, Tech Activity Rings (RAM/storage/CPU telemetry), Royal Gold Chronograph, and 4 Kids Kawaii Alarm themes matched to Kids Mode backgrounds.
  * **4K Wallpaper and Info**: 45-degree corner gradient showcasing 4K nature or Aurora backdrops (9 palettes) with preload-then-crossfade transitions, clock, date, and greeting.
  * **Cinematic Video and Local USB Playback (`m.youtube.com` & `Media3`)**: 5 ambient video presets, custom YouTube URLs/IDs, localized cached YouTube titles, and local/USB videos via Storage Access Framework (SAF).
  * **Photo Slideshow**: Custom storage/USB folders, selected images, or 4K packs with Ken Burns, Gentle Zoom, or Static motion, 6 transitions, 7 particle overlays (Snow, Fireflies, Rain, Autumn Leaves, Sakura, Stars, Bokeh), background music/MP3, and night dimming.
  * **Smart Info Dashboards & Broadcast Text (12 themes)**: Auto-cycles Weather, News, Economy, and Sports dashboards (intro-first audio coordination), or displays 12 animated Broadcast Text backdrops with TTS Voice Reader and calm music tracks.

---

## Profiles, Kids Mode, and Privacy Controls

* **Multi-User Profiles**: Separate preferences per profile for accent color, wallpaper/slideshow, screensaver, language, IPTV playlists & favorites, weather city & units, Google Calendar sync, and sports favorites. Control Open, PIN-Locked, or Hidden access per section (Apps, Games, Web, IPTV, Notifications, Settings, Live UI).
* **Kids Mode with Mandatory PIN**: Four 1920×1080 GitHub themes (Rainbow Unicorn, Magic Garden, Space Explorer, Dino Jungle), **Kids Double-Tap (`2×`)** protection, playful sound effects, and automatic Family Protection DNS lock.
* **PINs and Admin Recovery**: No default PIN. Creating a PIN requires double entry. Includes optional Profile Entry Lock, encrypted JSON backup/restore, and a `Main` Admin **Master PIN** for recovery.
* **App Storage Manager & 10 System Shortcuts**: User apps sorted by APK size (MB), one-tap uninstall, plus direct shortcuts to Wi-Fi, Ethernet, Display, Sound, Date & Time, Developer Options, System Settings, App Info, Storage Manager, and **Launcher Manager (Local ADB)**.

> **Important note on Kids and Family Protection Mode**: Exiting Family Protection Mode inside the launcher requires your 4-digit PIN. To prevent children from leaving through another app or the system Home button, set Salsa TV Launcher as the device's **Default Home App** and lock **System Settings** (or other launchers/browsers) with the App Lock PIN.

---

## Integrated Live Dashboards

Open these from the Top Bar (with concise labels and instant focus recovery on exit) or from the Dashboard Screensaver:

* **Live Weather**: 4-stage landscape reveal starting with an animated sky, swipe up for forecast cards, portrait mode, 7-day forecast, hourly metrics, direct city search, GPS city detection, and °C/°F.
* **Live News Center**: Full-card editorial layout across 5 deduplicated categories in **33 languages**, built-in **News Sources Manager** (custom RSS/Atom feeds, suggestions, regional localization), and optional TTS Voice Reader.
* **Economic Dashboard**: Live market indicators, currencies, financial indices, and real-time aggregated **12H OHLC candlestick charts** from 4H bars in a clean TV layout.
* **9-Sport Live Sports Hub (365Scores)**: Live scores, win probabilities, standings, top players, headlines, and dynamic arena backgrounds for Football, Basketball, Tennis, Handball, Volleyball, American Football, Ice Hockey, Baseball, and Rugby.
* **Notifications & Google Calendar**: Full Month (scaled cleanly for TV), 24-hour Day, and Upcoming Reminders planner with full RTL support, event-linked alarms, automatic **15-minute background Google Calendar sync**, Google Religious & National Holidays, and non-destructive hiding.

---

## Security and Permissions

Salsa TV Launcher contains **no analytics or tracking SDKs**, is hardened for Google Play Protect compatibility, and enforces strict on-device privacy:

* **HTTPS by default** (`network_security_config.xml`): Cleartext HTTP is disabled globally (`cleartextTrafficPermitted="false"`).
* **WebView Safe Browsing**: Enabled inside embedded WebViews (`EnableSafeBrowsing=true`) with metrics opt-out (`MetricsOptOut=true`).
* **Verified OTA updates**: `AppUpdateManager` checks `version.json` and GitHub Releases, verifying **SHA-256 checksum**, **package name**, and matching **APK signing certificate** before installing.
* **Minimal permissions**: No `MANAGE_EXTERNAL_STORAGE`, no `READ_MEDIA_*`, no `SYSTEM_ALERT_WINDOW`, and no `USE_EXACT_ALARM`. Media selection uses Android's zero-permission **Photo Picker** and **Storage Access Framework (SAF)**; downloads save to `Downloads` via MediaStore on Android 10+.

| Permission | Why It Is Needed |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Streaming IPTV channels, loading Weather, News, Economy, and Sports dashboards, the Store catalog, and GitHub OTA updates. |
| `ACCESS_COARSE_LOCATION` | Optional city-level location for local Weather and region-aware defaults. No fine GPS tracking. |
| `RECORD_AUDIO` | Optional. Used only when starting **Voice Search** for apps, IPTV channels, or the web. |
| `REQUEST_INSTALL_PACKAGES` | Used only when explicitly installing an APK via Downloader, Store, or GitHub OTA Updater. |
| `REQUEST_DELETE_PACKAGES` | Used only when explicitly tapping **Uninstall** in App Storage Manager or App Management. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Used only when enabling the local **AdGuard DNS / Family Protection Shield**, routing DNS locally to AdGuard DNS. |
| `RECEIVE_BOOT_COMPLETED` | Starts the launcher, restores the optional DNS Shield, and reschedules event alarms after device reboot. |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, & `VIBRATE` | Optional. Used only when attaching a reminder alarm to a calendar event so alerts fire reliably on time. |
| `READ_CALENDAR` & `WRITE_CALENDAR` | Optional. Used only when a profile connects its Android Google Calendar account to view, sync, or create events. |

---

## Screenshots

<div align="center">

| Home Screen and Ambient Glow | 4K Wallpaper and Custom Photos |
| :---: | :---: |
| ![Salsa TV Launcher v6.15 home screen with ambient glow](docs/screenshots/home_screen.png) | ![4K wallpaper grid in Salsa TV Launcher](docs/screenshots/wallpaper_grid.png) |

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

> **Platform note**: Salsa TV Launcher runs natively on **Android TV, Google TV, and TV boxes** with smooth D-pad remote navigation. It also supports **Android phones and tablets** through Mobile Mode (touch drag-to-reorder, Portrait/Landscape/Auto orientation, frameless icons, bottom dock, and swipe-in Quick Access Dock).

### Option 1: Direct APK download (v6.15)

Download the latest compact release APK (**`v6.15`**, `8.17 MB`):

👉 **[Download Salsa TV Launcher v6.15 APK](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Downloader short link (AFTVnews code `8829018`)**: [https://aftv.news/8829018](https://aftv.news/8829018) *(third-party Downloader URL shortener)*

**SHA-256 Checksum (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### Option 2: Install via ADB

```bash
# Connect to your Android TV's IP address
adb connect <YOUR_TV_IP_ADDRESS>:5555

# Install the APK
adb install -r salsa-tv-launcher.apk
```

### Option 3: Set as the default home launcher

Use the built-in **Launcher Manager** over local ADB, without an external PC:

1. Open **Settings > System & TV Shortcuts** and select **Launcher Manager** (on mobile, use **Set / Change Default Launcher** in Android Home settings).
2. Follow the 3-step TV wizard: enable **Developer Options and USB/Network Debugging**, tap **Connect** (approve *"Always allow"* once on your TV), then tap **Set as HOME**.

The app shows a safety warning before disabling the stock launcher, and you can restore it anytime with one tap.

---

## Remote Control Shortcuts

| Remote Key | Action |
| :--- | :--- |
| **D-pad arrows** | Instant, smooth navigation with automatic focus recovery after exiting any screen or overlay. |
| **OK / D-pad center** | Launch the selected app or play an IPTV channel. |
| **Long Press OK** | Opens App and Channel Management: reorder, PIN lock, hide, move to Games, App Info, and uninstall. |
| **Number keys (`0–9`)** | **Quick channel zap**: jump to any IPTV channel number from Home, Channel Browser, or Player (`OK` confirms, `Back` edits). |
| **Menu (`☰`)** | Context-aware: opens **Settings** on Home, **IPTV Settings** in IPTV (`INFO`/`GUIDE` toggles player overlay), and **Virtual Mouse Mode** in Web Portals and Games. |
| **Settings key (`KEYCODE_SETTINGS`)** | Opens Quick Control Center or goes directly to Settings, depending on your Top Bar icon preference. |
| **Back** | Returns to the previous screen (restoring focus to the originating icon), or stays on Home without exiting to the OS. |
| **Double-tap (`2×`)** | **Kids Mode protection**: first press on restricted actions shows a 2-second hint; second press within 2 seconds opens the PIN dialog. |

---

## Frequently Asked Questions

### What is the latest version of Salsa TV Launcher?
The latest stable release is **v6.15** (Build 90, `8.17 MB` compact APK), featuring full-app remote focus recovery, Live UI Settings D-pad fixes, concise top menu labels with Cairo Arabic tooltips, a 50%-dimmed Setup Wizard with 80%-visible blocks, and 4K Slideshow backgrounds.

### Is Salsa TV Launcher completely free and ad-free?
Yes. Salsa TV Launcher is free, shows no ads of its own, and includes zero analytics or tracking SDKs. It also offers an optional local **AdGuard DNS Shield** for system-wide ad/tracker blocking and Family Mode.

### Does Salsa TV Launcher support IPTV (M3U & XMLTV EPG)?
Yes. It includes a built-in multi-playlist M3U player with XMLTV EPG, one-click Home favorites, `0–9` numeric channel zapping, and smart 15-second auto-retry error recovery.

### How do I install Salsa TV Launcher on Android TV or Google TV using Downloader?
Install the Downloader app on your TV, enter code **`8829018`** (or open `https://aftv.news/8829018`), and install **Salsa TV Launcher v6.15**. You can also download the APK directly from [GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest) or install it via ADB.

### Does it work on Android phones and tablets as well as TV boxes?
Yes. **Mobile Mode** adapts the layout with touch drag-to-reorder, Portrait/Landscape/Auto orientation, frameless icons, a bottom dock in portrait, and a swipe-in Quick Access Dock in landscape.

### How many languages are supported?
Salsa TV Launcher supports **33 languages** with localized UI, voice/fuzzy search, News feeds, Setup Wizard, and documentation, including both LTR Arabic and RTL Arabic with Cairo typography.

---

## Tech Stack

* **Language**: [Kotlin](https://kotlinlang.org/) (Android XML resources + Gradle Kotlin DSL; offline Python scripts in `scripts/` are used only for docs generation)
* **UI framework**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Architecture**: MVVM with Coroutines and StateFlow
* **Image loading**: [Coil](https://coil-kt.github.io/coil/)
* **Media playback**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## Support and Contact

Salsa TV Launcher is free. For support, questions, or suggestions, email [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## License and Copyright

Designed and developed by **© Osama Salsa**. This repository hosts the official compiled release APK (`v6.15`), multilingual documentation across 33 languages, changelog, screenshots, and verified OTA auto-update manifests (`version.json`).

**Keywords**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `android-tv-box`, `downloader-8829018`, `4k-slideshow-wallpaper`, `kotlin`, `jetpack-compose`, `kids-mode`, `adguard-dns`, `salsa-tv-launcher`

<div align="center">
  <sub>Made for a clean, fast, ad-free Android TV & mobile launcher experience worldwide — Latest release: v6.15.</sub>
</div>
