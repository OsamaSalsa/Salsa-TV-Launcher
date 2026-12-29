# 📜 Salsa TV Launcher — Changelog

[← Back to README](README.md) • [GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)

---

## Version 6.10
> **Note**: if the update fails, enter this Downloader code: 8829018.

- 🖼️ **4K Slideshow Background (15-Minute Auto-Refresh)**: Added a new **Slideshow Background** mode that rotates 4K wallpapers every 15 minutes from a selected category or **All** categories, complete with next-photo prefetching and manual **Next Photo** skip controls.
- ✨ **Smooth Preload-Then-Crossfade Wallpaper Transitions**: Updated manual wallpaper switches, mode switches, and **Slideshow Background** changes so the previous wallpaper remains fully visible while the next image downloads completely from the internet, then crossfades smoothly (`1.5s` main backdrop / `1.1s` dimmed overlays with eye-comfort `FastOutSlowInEasing`, reduced to `250ms` when Reduce Motion is enabled).
- 🔔 **Background Alarms Hardening & Clean Notifications**: Ensured background alarms fire reliably even when the app is closed, added `SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED` handling in `BootReceiver`, and retired the persistent background keep-alive notification.
- 🎨 **Home Top Bar, Black Channel Cards & 80% Wallpaper Visibility**: Styled Home top bar icons as borderless, shadowless white icons (inverting to a white background with black icon on focus) with smaller, closer tooltip labels; enabled plain white icon labels by default; switched app/channel tiles to sharp `0dp` borderless corners with black card backgrounds at `50%` default opacity and dynamic ambient glow intact; and set default wallpaper visibility to `80%`.
- 🌍 **Complete 33-Language Setup Wizard, Transparent Card & Calendar/Holidays Flow**: Completed full Setup Wizard translations across all 33 locales (strictly keeping Prayer/Adhan mentions inside Arabic, Persian, and Urdu only); rendered the Setup Wizard directly over the default launcher wallpaper at `40%` visibility with `80%` transparent window and inner control blocks; added a collapsed system-default language picker, enlarged 2-column Favorite Channels picker, and Google Calendar + GPS-based holiday defaults.
- 📦 **Compact Release APK (`8.35 MB`)**: Signed with the identical V2 release-compatible key (`dfc2da2b7e937ba592ae75b053a78f09d9e4e59193fa927385e42a538a8d8d1e`) for seamless in-place OTA updates, with regenerated SHA-256 checksum (`96cfdeaf2de6636f71baf97717b424f124d78f63c257c19139dab0e2501f62c4`) and verified 4-part base64 `update_apk` chunks.

## Version 6.09
> **Note**: if the update fails, enter this Downloader code: 8829018.

- 🎮 **Comprehensive TV Remote / D-Pad Smoothness Audit**: Eliminated `FocusRequester` recreation on recomposition in Settings controls (`SettingsClickableRow` & `SettingsActionButton`), removed `InputMode.Touch` guards blocking sidebar focus and arrow navigation in Settings, added RTL-aware Right/Left arrow entry directly from Settings category items into their details panel (without needing to press `OK`), added `enter = { FocusRequester.Default }` on Settings detail panels, and added startup-park arrow fallbacks on Home and Kids Mode so the remote responds immediately.
- 🔊 **Bundled Startup Intro Audio**: Bundled `startup_media/startup_intro.mp3` inside APK assets (and in the repository's `startup_media/` folder) with asset-first fallback in `RemoteIntroAudioCache` for instant offline playback on cold launch alongside the splash screen, letting the sound continue naturally to the end even after the splash screen fades out.
- 🧭 **Re-Open Setup Wizard from Settings**: Added a dedicated Setup Wizard row inside Settings (**Essentials**) to revisit language, default launcher, permissions, and favorite channels at any time.
- ⌨️ **Setup Wizard D-Pad Jumps & Launcher Manager Rules**: Added RTL-aware Right/Left D-pad jumps from every language row and Favorite Channels search/row straight to **Next / Finish** and **Back**. Updated **Launcher Manager** in the Default Launcher step so it stays hidden initially, appears only after trying the standard method while not yet default (persisted across re-opens), appears strictly in landscape orientation, and includes a hint to use it only if the standard method fails.
- 📦 **Compact Release APK (`8.05 MB`)**: Signed with the identical V2 release-compatible key (`dfc2da2b7e937ba592ae75b053a78f09d9e4e59193fa927385e42a538a8d8d1e`) for seamless in-place OTA updates, with regenerated SHA-256 checksum (`79030d8f523b9dcda4567b62a1904c1c83ead2df5fe9b465d4a63f69dbdab513`) and verified 4-part base64 `update_apk` chunks.

## Version 6.08
> **Note**: if the update fails, enter this Downloader code: 8829018.

- 🌍 **First-Install Setup Wizard Redesign & Favorite Channels Picker**: Updated the first-install assistant (strictly on fresh installs, never after updates) across all 33 supported languages with a dimmed dark dynamic background, borderless translucent Settings-matched surfaces, a scrollable language list as step 1, Default Launcher immediately after (revealing Launcher Manager alongside Allow only after an unsuccessful/pending traditional attempt), complete removal of `SYSTEM_ALERT_WINDOW` (Display Over Other Apps) and the legacy launcher prompt, and a final inline Favorite Channels search & star picker for the active language playlist that opens Live UI Settings on finish.
- 🔊 **App-Opening Startup Intro Audio**: Added a lightweight GitHub-hosted startup audio logo player (`startup_media/startup_intro.mp3`) triggered strictly on fresh app open without replaying on alarms, Adhan alerts, internal navigation, or returns from external apps.
- 📰 **News Sources Manager (Custom RSS, Suggestions & Arab Countries)**: Added a full News Sources manager accessible from both News themes (portrait and landscape) to toggle and rename default sources per language, localize Arabic feeds to a specific Arab country, add curated one-tap suggestions per language, and add/edit/delete external RSS/Atom feeds with URL validation and reset-to-default support.
- 📈 **Economy 12H Chart Fix**: Fixed the `12H` timeframe on the Economy chart by streaming universally supported `4H` bars from TradingView and aggregating them live into accurate `12H` OHLC candles across all instruments.
- 🔔 **Unified Alert Volume & Remote Dismissal**: Added an alert volume slider covering Calendar and Prayer Times alerts, simplified Notifications settings by removing unused Calendar alert toggles while preserving tone & volume settings, and ensured active alarms and Adhan alerts can be dismissed smoothly with remote Left/Right keys.
- 🕌 **Prayer Times Background Audio Player & Smooth Settings**: Transformed the Next Prayer card into an interactive background audio player when Adhan continues playing after hiding the overlay (with remote stop support restoring Next Prayer cleanly), and eliminated lag when opening Prayer Times settings by switching to lazy keyed scrolling with background alarm rescheduling.
- 🖥️ **System-Driven Screensaver & Silent Leading Pages**: Aligned Screensaver activation strictly with Android's system screensaver selection and timeout, silenced Leading Page intro audio while preserving intro audio on standalone main pages, removed unused legacy files (`DefaultLauncherDialog.kt`, `QuickAccessEdgeDock.kt`), and restored the TV Leanback banner.
- 📺 **TV Settings Labels, Full Default Calendar & Persistent Return State**: Widened the TV Settings side rail and refined multi-line labels to eliminate text truncation, scaled the default Month Calendar view to display all weeks cleanly on TV without clipping, preserved the active category tab, drawer, scroll position, page, and open screen across external app/game launches (opening Contacts only on cold startup), and removed Quick Access settings and legacy dock files.
- ↔️ **Calendar RTL Support, Arabic LTR/RTL Distinction & Play Protect Hardening**: Updated the Calendar screen and all event/alarm/country/sync dialogs to follow RTL layout direction cleanly when an RTL language is active, kept plain Arabic (`العربية`) in LTR while applying RTL exclusively to `العربية (RTL)` across the entire app and Setup Wizard (with full 33-language wizard translations restored), and hardened release builds for Play Protect compatibility by removing homoglyph obfuscation dictionaries, unused `USE_EXACT_ALARM`, and redundant cleartext manifest attributes.
- ✨ **Setup Wizard Welcome Step Restoration, Borderless Glass Styling & Mobile Live Wallpaper Exit Save**: Restored the Welcome screen immediately following language selection in the First-Install Setup Wizard, rendered the dimmed dynamic background through a borderless translucent glass card matching Settings design, removed manual wallpaper apply buttons in Mobile Live UI Settings so live browsing acts as a real-time preview and automatically applies to system/lock screen on sheet close, and reinforced Google Play Protect compliance by keeping restricted overlay permissions (`SYSTEM_ALERT_WINDOW`) completely omitted.
- 📦 **Compact Release APK**: Signed with the consistent V2 release-compatible key matching previous releases for seamless in-place OTA updates, with regenerated SHA-256 checksum (`2622b0a0a8082cdc99f4bc64ba2d8f91811a04fe5956c17efbe68f5034abf624`) and split `update_apk` chunks.

## Version 6.07
> **Note**: if the update fails, enter this Downloader code: 8829018.

- 🎵 **GitHub-Hosted Section Intro Audio (Prayer, News, Sports, Economy & Weather)**: Added lightweight on-demand MP3 intros hosted on GitHub (`prayer_media/ramadan_intro.mp3`, `news_media/news_intro.mp3`, `sports_media/sports_intro.mp3`, `economic_media/economic_intro.mp3`, and `weather_media/weather_intro.mp3`) with HTTPS validation, MP3 header checks, atomic local caching, and silent offline fallback — keeping the APK compact.
- 📱 **Leading Page Intro Audio Fix**: Enabled intro playback for all five intro-supported hubs inside the Mobile Home Leading Page (including Prayer Times), gated by active page visibility so intros play freshly when opening or revisiting the Leading Page and stop immediately when swiping away.
- 🖥️ **Screensaver Intro-First Audio Coordination**: When launching News, Weather, Economy, or Sports in Dashboard Screensaver (standalone or All-Dashboards cycle) with background music enabled, the section's intro now plays first while background music waits (including offline synth fallback and a 300ms startup gate for local MP3s), then background music starts automatically as soon as the intro ends or fails. Inactive intros stop cleanly on slide switch or exit, and News skips its intro when Voice Reader is on.
- 📅 **Automatic Background Google Calendar Sync**: Added automatic background synchronization across all connected user profiles every 15 minutes (plus live `CalendarContract.Events` observer triggers, network reconnect refresh, delayed startup warm-up, and on-open calendar refresh) for both `.ics` feeds and device Google Calendar accounts, with event diffing so unchanged polls never rewrite Room rows or reschedule alarms.
- ⚡ **Faster Cold Startup & App/Channel Icon Loading**: Streamlined splash hold timings, deferred initial IPTV playlist preload by 1.5s, expanded Coil memory/disk caches while preserving them across mild memory trims, switched `allChannels` and `rawCategories` to `WhileSubscribed(5000)`, and prioritized Leanback (TV) app icons & banners in Wave 1 warm-up before non-TV apps.
- 📦 **Compact Release APK (`7.8 MB`)**: Signed with the consistent V2 release-compatible key for seamless OTA updates, with regenerated SHA-256 checksum and split `update_apk` chunks.

## Version 6.06
> **Note**: if the update fails, enter this Downloader code: 8829018.

- 🕌 **Prayer Times, Adhan, Daily Adhkar & Ramadan Alerts (Arabic, Persian & Urdu)**: Dedicated Prayer Times screen keeping all five daily prayers visible even when muted, Hijri & Gregorian dates, weather/time-matched Emerald Mosque theme, Google Calendar Islamic occasions, a bottom strip of upcoming non-prayer daily alerts, 10 Muezzin voices plus offline chime, full-screen Adhan alert themes (Emerald/Navy), independent `Full Adhan` vs `Short Chime • 15s` and `Full Dua` vs `Short Chime • 15s` modes, Wake-Up Dua, Morning Adhkar (capped at Sunrise), Evening Adhkar (capped at Maghrib), Sleep Adhkar (default `22:30`), Ramadan Suhoor/Imsak/Iftar alerts, unified Calculation Method & Madhab picker (Auto or manual), and `±10` min per-prayer offsets.
- 🖥️ **System Screensaver Stability, Customize Shortcut & Default Picker**: Fixed `SalsaDreamService` crashes when launched as Android's default system screensaver (lifecycle/ViewTree/Back/WebView guards), wired Android's Screen saver **Customize** button directly to **Settings → Screensaver**, and added a **Default System Screensaver** row inside Screensaver settings with live status refresh.
- 🌍 **Complete 32-Language Audit & AR/FA/UR README Documentation**: Completed all missing non-prayer translations across all 32 supported locales (1,328/1,328 non-prayer strings; 189 Prayer Times strings strictly in Arabic, Persian, and Urdu with 1,517/1,517 total), added full Prayer Times documentation to `README_ar.md`, `README_fa.md`, and `README_ur.md`, and fixed short-chime auto-dismiss notification cleanup.
- 📦 **Compact Release APK (`7.8 MB`)**: Signed with the consistent V2 release-compatible key for seamless OTA updates, with regenerated SHA-256 checksum and split `update_apk` chunks.

## Version 6.05
> **Note**: if the update fails, enter this Downloader code: 8829018.

- ⚡ **Built-in Fast.com Speed Test Shortcut**: Added **Fast** (`https://fast.com`) as a built-in web shortcut with a crisp studio-white speedometer vector banner integrated across Home, Categories, Quick Access Dock, Settings, and Search (with brand red accent/aurora).
- 📺 **TV-Mode & Landscape Left Settings Rail**: Restored the compact side navigation rail on the left (and right/start in RTL) whenever in TV Mode or landscape orientation so vertical height is maximized for settings cards with full D-pad focus support, while preserving the 6-tab bottom bar on portrait tablets in Mobile/Auto mode.
- 🧩 **Crisp Vector Telegram QR Code**: Converted the `@usamasalsa` Telegram QR code in About settings into a resolution-independent vector drawable, keeping the APK smaller and consistently sharp across all screen densities.

## Version 6.04
> **Note**: if the update fails, enter this Downloader code: 8829018.

- 🌐 **Dedicated RTL Hubs, Arabic Typography & Keypad Order**: Built dedicated right-to-left layouts and typography across Economy, Weather, Sports, and News hubs with clean bidirectional isolation for match scores and market metrics, applied the Arabic `Cairo` typeface across the UI (keeping the default font for the clock), and enforced standard left-to-right numeric keypad ordering (`1 2 3 / 4 5 6 / 7 8 9 / 0`) in Downloader and PIN pads even in RTL locales.
- 📺 **TV-Mode IPTV Density & Economy Chart Polish**: Compacted the TV-mode IPTV header so significantly more live channels fit in view, and enlarged the TV-mode Economy TradingView chart with a right-aligned Y-axis and full visibility across commodities and currencies tables without clipping.
- 📊 **Portrait Economy, Sports & Smart News Auto-Browse**: Pinned the TradingView chart at the top of portrait Economy with an independently scrollable lower asset list; moved Latest News cleanly to the end of portrait Sports sections, translated all four match detail tabs (`Summary`, `Stats`, `Lineups`, `H2H` / `Standings`) across languages, and matched the article reader dialog to the hub theme; updated News auto-browse to scroll the bottom strip as selection advances past visible cards and pause 3 seconds before switching categories.
- 🎨 **Icon Shape & External Icon Pack Customization**: Added long-press Icon Settings and matching Mobile/TV Live UI controls supporting external icon packs alongside no-background, circular, and smooth squircle icon shapes.
- 🔎 **Home Gestures, Extra-Large TV Clock & Telegram Support**: Configured Mobile Home swipe-down to open Universal Search and swipe-up to open All Apps; added an extra-large Top Bar clock option for TV Mode (leaving the default size unchanged); and added `@usamasalsa` Telegram contact + QR card in About settings while hiding the TV-only ADB Launcher Manager in Mobile Mode.
- 📱 **Tablet Settings Bottom Bar & Full-Screen Splash**: Switched tablet (`Medium`) Settings navigation from the side rail to a mobile-style bottom bar showing all six sections cleanly alongside a unified top header, and updated the startup splash screen to fill the entire viewport in both portrait and landscape via proportional zoom (`Crop`) with centered unstretched cold-start launch art.

## Version 6.03
> **Note**: if the update fails, enter this Downloader code: 8829018.

- ☁️ **Weather Mobile Portrait Smooth Bottom-Anchored Lift**: Switched all three Weather themes in portrait mode to a bottom-anchored `reverseScrolling` viewport so the first card stays strictly flush at the bottom with zero empty space below at any point during entry, dragging, or stage expansion, rising gradually as each section unfolds. All dynamic sky animations, effects, backgrounds, and splash assets remain untouched.
- 📅 **Calendar OK-Gated Text Input Fields**: Updated all six text input fields in Calendar dialogs to use `TvTextField` so browsing with D-pad/focus never opens the soft keyboard or accepts typing; editing starts only after pressing OK/Enter (or tapping) and exits cleanly back to browsing on Back or Done.

## Version 6.02
> **Note**: if the update fails, enter this Downloader code: 8829018.

- 🌍 **Full Built-in Portal & App Localization + Mobile YouTube TV**: Web YouTube now displays as localized `YouTube TV` / `يوتيوب TV` in Mobile Mode across all supported languages (keeping its standard name in TV Mode), and all built-in portals and web games (Downloader, Store, YouTube, TechnoBaldy, Facebook, Google, CrazyGames, Poki, Playhop, EasyGames) dynamically match the selected app language everywhere.
- 🔔 **Built-in Fallback Alarm Tone for TV**: Bundled a compact OGG Vorbis marimba alarm sound used automatically on TV devices that lack system ringtones for both alarm playback/picker and notification channels.
- 🎯 **Notification-Only App & IPTV Channel Alarms**: Added trigger action options in the reminder/alarm editor to launch any installed app/portal or open a specific IPTV channel directly at the scheduled time—playing only a short notification chime without showing the full-screen ringing alarm UI (Room schema migrated seamlessly v8 → v9).
- 📰 **Mobile Mode Home News Ticker Toggle**: Added a toggle to show or hide the live News Ticker Bar on the Home screen inside Mobile Mode Live UI Settings (Layout tab).
- ☁️ **Weather Portrait Bottom Alignment Fix**: Measured viewport and card heights dynamically across all three Weather themes in portrait mode so cards remain anchored flush to the bottom and lift strictly by the height of newly revealed sections with no empty bottom space.
- 🎨 **Borderless TV Live UI Settings**: Removed all borders from TV Live UI Settings and aligned surfaces, corner radii, and monochrome icons with Mobile Mode's calm appearance while preserving the existing two-window layout and D-pad controls.
- 📦 **Safe APK Size Optimizations**: Compressed the built-in alarm tone from uncompressed WAV (~104 KB) to OGG Vorbis (~7.3 KB), removed 3,531 unused string entries and 3,025 redundant identical regional/English translation overrides across 33 locales (zero lost translations via Android fallback), and removed an unused icon definition—preserving full functionality, dynamic animations, Weather effects, backgrounds, and splash logo quality.
- ⭐ **Channel Reorder OK Fix**: Fixed confirming favorite channel reordering with the remote/on-screen OK button using an atomic Room transaction, resilient error handling so reorder mode never gets stuck, and fresh focus restoration when navigating back from the confirm button.

## Version 6.01
> **Note**: if the update fails, enter this Downloader code: 8829018.

- 📱 **Mobile Mode Long-Press App Uninstall & Animation**: Added a Delete / Uninstall option to the long-press menu in Mobile Mode (Home, categories, and Kids Home) with a smooth tilt-and-burst vanish animation on the app tile.
- ⬇️ **Real App Icon & Name During Downloads**: Updated Mobile Mode install overlays and Salsa Store downloads to display the downloading app's actual icon and clean title behind a crisp perimeter progress ring and compact percentage badge instead of generic download icons or placeholder `"downloading"` labels.
- ⏰ **TV Alarm Remote Control Polish**: Refined initial focus acquisition when the alarm rings so D-pad Right dismisses and D-pad Left snoozes for 5 minutes reliably with the TV remote.

## Version 6.0
> **Note**: if the update fails, enter this Downloader code: 8829018.

- 🔄 **First-Launch Auto Rotation & Adaptive Device Mode Popup**: Enabled automatic portrait/landscape rotation (`fullSensor`) on first launch before choosing TV or Mobile mode, and refined the TV/Mobile selector popup to fit cleanly in portrait, short phone landscape, and TV landscape without crowding.
- 📱 **Mobile Mode Install Progress & Unopened New-App Dots**: Added iOS-style faded icon overlays with a live download progress ring during Google Play or external installs (`PackageInstaller.SessionCallback`) strictly in Mobile Mode, plus a profile-colored unread dot on newly installed apps and their dock/category folders until first opened.
- ⚡ **Instant Startup & Smoothness**: Deduplicated concurrent cold-start package cache warm-ups and switched `allDeviceApps` and `allChannels` to eager cached startup streams so apps and channels display immediately on launch.
- 📺 **Settings-Styled EPG Manager & IPTV Screen**: Redesigned the EPG Manager dialog and aligned IPTV surfaces, focus borders, and typography with the Settings design system, plus remote D-pad OK reorder saving fixes.
- ⚙️ **Unified Settings (Control Center Removed)**: Removed Control Center, its top-bar button, and its Live UI toggle; moved Bluetooth & paired devices, TV inputs (HDMI/Tuner/AV), and Memory cleanup / RAM boost directly into **Settings → System**.
- 🗓️ **Tradition-Specific Calendar Holiday Symbols**: Religious holiday markers and the calendar legend now display a **green crescent** for Islamic, **red cross** for Christian, and **blue Star of David** for Jewish holidays, hiding all religious markers when none are enabled.
- ⏱️ **Event & Alarm Editor Improvements**: Added `-1m` / `+1m` minute controls and full portrait layout support in the Add Event or Alarm dialog.
- 💾 **Complete Backup & Restore (Schema v3)**: Now backs up and restores all reminders, alarms, calendar events, and holidays (cancelling stale pre-restore alarms and rescheduling enabled alarms), alert settings/history, calendar config, mobile home page order & leading feed, custom app categories/overrides, widget page count, and sports IPTV flags alongside all existing settings, wallpapers, profiles, and IPTV playlists/channels.
- ☁️ **Weather Leading Page Clipping Fix**: Clipped the animated Weather sky canvas and leading feed container to page bounds so drifting clouds and atmospheric effects never bleed into the Home page.
- ⏰ **Lock-Screen Alarm Wakeup, Continuous Ringtone & Animated Swipe Thumb**: Alarms now automatically wake locked phones (`setAlarmClock`, wake lock, and silent full-screen intent over the lock screen without intrusive popups while active), loop long alarm/ringtone audio with audio focus and multi-URI fallback, and animate the center swipe button with concentric pulse rings and gentle bell/nudge motion while ringing.
- 🪟 **Translucent Glass Blocks Over Dynamic Backgrounds**: Applied cohesive semi-transparent surfaces across dashboards, settings, calendar, IPTV, Store, profiles, search, and modal dialogs so live dynamic backgrounds shine cleanly behind UI cards and panels.
- 📆 **Tablet Portrait Full-Width Calendar Layout**: In tablet portrait mode, the Month calendar now spans the full page width with selected-day and upcoming appointments stacked neatly underneath.
- 🧹 **Cleanup**: Removed dead placeholder code and refreshed the splash screen drawable.

## Version 5.58
> **Note**: if the update fails, enter this Downloader code: 8829018.

- 📅 **Notifications, Reminders & Google Calendar Center**: Added a dedicated Notifications & Calendar hub accessible from the Top Bar bell icon with Month, 24-hour Full Day, and Upcoming Reminders views, create/edit support with optional **Linked Alarm** (`AlarmManager` notification + foreground ringing banner) or **Event Only**, independent per-user-profile Google Calendar sync (device Android Calendar or private `.ics` feed), auto-added Google Religious & National Holidays by country with non-destructive hide/show controls, and Open/PIN-Locked/Hidden profile access.
- ⚽ **Mobile Portrait Football Filter Side Menu**: Added a left-anchored side menu (`All`, leagues, and teams) in Mobile Mode portrait Football layout (staying on the physical left edge even in RTL) to filter displayed matches, standings, and headlines directly without opening Settings/Customize.
- 📱 **Mobile Mode UI Consistency**: Hid the **TV Apps Only** option in Mobile Mode inside both Live UI Settings (`More` tab) and Quick Control Center while keeping TV Mode unchanged, and removed unused `showOnlyTvApps` members from `SettingsViewModel`.
- 🇺🇸 **English EPG Ordering**: Prioritized United States (`us`) guides at the top of the Open-EPG list when the app language is English (`en`, `en-US`, `en-GB`).
- 🛡️ **WebView Stability & Crash-Loop Protection**: Added conservative GPU repaint handling, dynamic `documentStart` registration deduplication/capping, rolling renderer crash circuit breaker, async consent cookie flushing, and safe WebView teardown across portals, Mini Downloader, and Ambient overlay.
- 🧪 **Test Stability**: Eliminated an async DataStore emission race in the Glass Bento portrait Weather progressive reveal test (255/255 unit tests passing).

## Version 5.57
> **Note**: if the update fails, enter this Downloader code: 8829018.

- 📺 **Open-EPG Country Guides (106 Sources)**: Replaced the old `iptv-epg.org` presets with all 106 public `.xml.gz` guides from `open-epg.com` (legacy `iptv-epg.org` URLs automatically filtered out), kept disabled by default until manually enabled, and ordered strictly with countries matching the app's **primary** language first, then **secondary** language matches, then all remaining countries alphabetically.
- 🔍 **Reactive EPG Display & Global Search**: Live EPG updates now sync immediately across IPTV, Home Favorite Channels, Mobile Favorite Channels, and Mobile Kids Favorite Channels, with extended 24-program upcoming indexing across titles, subtitles, descriptions, and categories so Universal Search finds channels matching upcoming EPG keywords (e.g., league names).
- 📱 **Mobile Mode UI Polish**: Made the EPG Manager dialog responsive with full-width narrow actions and crisp single-line country code badges, fixed the User Profile Editor top bar so Save never collapses, wrapped quick presets/avatars/colors/section chips cleanly, and refined portrait Settings bottom bar labels.
- 🛡️ **Clean Update & Play Protect Compatibility**: Signed compact release `v5.57` (`versionCode 73`) with the consistent release-compatible V2 signing key, updated SHA-256 checksum & split `update_apk` chunks, and Play-compatible R8/manifest settings for seamless upgrades.

## Version 5.56
> **Note**: if the update fails, enter this Downloader code: 8829018.

- 🎮 **Full TV Remote Navigation**: Fixed D-Pad focus routing in both standard TV Mode and Kids TV Mode so pressing Up returns reliably to the Top Bar even when scrolled, Down/Up reaches the Portrait Quick Access Dock and bottom Live Ticker Bar, and Left/Right/OK navigates cleanly in and out of the Quick Access Edge Dock.
- 🧒 **Mobile Kids Mode Enhancements**: Added a swipeable Favorite Channels page beside Kids Home, a playful Kids Bottom Dock, orientation-aware apps per row (`+2` in landscape), and completely removed Widgets across Kids Mode.
- 🔄 **Seamless Upgrade Compatibility**: Signed compact release with the standard release key matching prior GitHub Releases so existing installations update cleanly without uninstalling, while retaining all Play Protect manifest and ProGuard fixes.

## Version 5.55
> **Note**: if the update fails, enter this Downloader code: 8829018.

- 🛡️ **Play Protect Compatibility Fixes**: Removed the unused privileged `BIND_APPWIDGET` manifest permission (app widgets already use the standard interactive `ACTION_APPWIDGET_BIND` flow), replaced aggressive packer-style ProGuard rules (`-repackageclasses ''`, `-overloadaggressively`, blank `-renamesourcefileattribute ""`) with standard Play-compatible R8 shrinking/optimization, and restored standard APK `dependenciesInfo` metadata.
- 📺 **Curated `iptv-epg.org` Country Guides**: Added 62 verified country XMLTV EPG guides from `iptv-epg.org` filtered strictly to countries whose primary/official language is supported by the app—disabled by default so nothing downloads until you enable it, with per-profile Enable/Disable and Delete controls and countries matching the current app language listed first.
- 📦 **Smaller APK & Unused Resource Cleanup**: Removed 1,956 orphaned string entries across 33 locales and deduplicated 1,476 identical entries from `de-rAT` and `nl-rBE` regional overlays (zero translations lost via Android fallback) while keeping all wallpapers, backgrounds, animations, and Weather effects at full quality.
- ⚡ **Speed & Allocation Optimizations**: Hoisted repeated `Regex` compilations out of hot polling/helper paths (`SystemTechInfoStrip`, `WebViewUtils`, `KidsModeTheme`, `AmbientScreensaverOverlay`) and verified clean TV Mode vs Mobile Mode settings separation.

## Version 5.52
> **Note**: If the update fails, enter this Downloader code: **8829018**.

- 📱 **Mobile Touch Drag-to-Reorder & Cross-Page Move**: Smooth touch drag-and-drop for apps in Mobile Mode category drawer and inline section—pick up apps by finger long-press with live animated slot swapping (`Modifier.animateItem()`), lifted floating preview, continuous gesture loop with edge-hold auto-flip (~450ms dwell to adjacent category in LTR and RTL), bottom category tab hover drop, and instant optimistic state commit.
- 🧩 **Mobile Widget Finger Drag & Persistent Placement**: Full touch drag-to-reorder for widgets with smooth lifted ghost tile following the finger, generous drop zone matching, persistent visibility (fixing the bug where widgets disappeared after reordering), and touch long-press options menu.
- 🔒 **PIN Code App Lock & Hide from Mobile App Icons**: Mobile Mode long-press on any app icon in the category drawer opens options to lock with PIN code, unlock, hide from the launcher, move category, open, or view app info.
- 📺 **Minimalist Logo-Only Favorite Channels (Mobile Mode)**: Refined the Favorite Channels page into a clean 1:1 square channel logo grid using the primary app typography, removing outer text cards and shadows, and featuring tabular channel number badges.
- 🎨 **Unified Primary App Typography & Centered Leading Switcher**: Unified fonts on Mobile Home pages (Favorite Channels and Leading Section selector) to use the primary app typography (`CairoFontFamily` in Arabic and default font system), and centered the section-switcher button at the top of the leading page.
- 🗂️ **Hidden "All Apps" Category by Default & "Other" Fallback**: Hidden the "All Apps" category tab by default (and hidden the toggle in Live UI Settings Layout tab), while ensuring uncategorized apps automatically fall into the localized **Other** ("أخرى") section.
- 📐 **Mobile Orientation-Aware Apps Per Row (+/- 2)**: Automatically adjusts apps per row by +/-2 when rotating between portrait and landscape (clamped between 3 and 7 apps per row) for optimal density.
- 🌤️ **Weather Progressive Reveal Fix**: Guaranteed the first forecast cards appear immediately on initial page load in Mobile Mode portrait.
- 📦 **Compact ~6.7 MB APK & Downloader Code 8829018**: Optimized APK size to ~6.7 MB with Downloader code `8829018` for direct TV/box installations.

## Version 5.50
- 📱 **Mobile Mode Multi-Page Home (LTR & RTL)**: Added full ordered Home pages in Mobile Mode—starting on the **Home** page (the only page displaying the bottom category dock), with a swipeable **Leading Section** page before Home (Weather, News, Economy, or Sports in full view), a **Favorite Channels** page right after Home, and expandable **Widget Pages** with long-press **Manage Pages** reordering.
- 🧒 **Mobile Kids Mode Themes**: Brought Kids Mode's themed wallpapers and playful palettes (`Unicorn`, `Garden`, `Space`, `Dino`) to Mobile Mode with circular app/portal icons.
- 🌐 **Dual Web Bookmark Icons & Dedicated Mobile Icons**: Automatically saves both a TV banner icon and a square Mobile app icon whenever adding websites, showing crisp Mobile icons in Mobile Mode while keeping TV icons intact on TV Mode, alongside custom circular icons for web portals, YouTube, Store, and Downloader.
- 🧩 **Smart Space-Aware Widgets & Enlarged Mobile Clock**: Restricted widgets strictly outside the Apps area, added real-time available space checks with smart compact width/height sizing so multiple widgets share the same screen cleanly, enlarged the Mobile Mode clock with a full unclipped top bar menu, and added a compact side options menu on widget long-press.

## Version 5.40
- 🎨 **Multi-Theme Dashboards (Economy, Sports, Weather & News)**: Added in-page Theme Pickers with 3 switchable layouts on every dashboard—including **Hero Spotlight** & **Terminal Grid** in Economy, **Dark Broadcast** & **Editorial Spotlight** in Sports (with unlimited football league selection), **Open Sky Horizon** & **Glass Bento Grid** over the live animated sky in Weather, and **Editorial Horizon** & **Split Headline Desk** in News—fully responsive in both Landscape and Portrait orientations.
- 🌐 **32-Language Localization & Language-Linked IPTV/EPG**: Expanded full UI, News (5 sections), and Sports sources across 11 new languages (**Deutsch (Österreich)**, **Nederlands (België)**, **မြန်မာ**, **עברית**, **Dansk**, **Suomi**, **Norsk**, **Bahasa Melayu**, **Svenska**, **Filipino**, **ລາວ**), added a 365Scores-ordered language selector with live remote flags, automatic **Sports** playlist activation from Sports Watch/IPTV actions, and language-matched `iptv-org` playlists paired with linked `open-epg.com` XMLTV guides.
- 🔝 **Restored Classic Top Bar, Scroll Shadow & Card Focus Glow**: Restored circular top bar buttons, the smooth dark fade behind the minimized top bar while scrolling, card focus zoom and glow effects, rounded corners, colorful Control Center icons, and the smooth Home ticker gradient.
- 📺 **Channel Logo Background Options**: Added Very Light Gray, Dark Slate, and Black channel logo background choices in Live UI Settings with full transparency control and balanced inner spacing around channel logos.
- ✨ **Cleaner User-Friendly Labels**: Removed technical color codes, measurement units, and raw identifiers from visible settings labels so every option reads clearly.

## Version 5.37
- 📺 **Channel Logo Cards Padding & Background Options**: Set channel logo inner padding to `10dp`, switched the default channel logo background to **Very Light Gray**, and added **Dark Slate (`#1C2230`)** as an optional color setting right alongside **Glass Opacity** in Live UI Settings—with both background tones obeying the selected glass opacity percentage across the launcher and IPTV views.

## Version 5.36
- 📈 **Economic Dashboard Index Hierarchy**: Elevated **S&P 500** as the large primary figure (`56sp`) with tabular numerals, paired with a clean single-row borderless strip for **Nasdaq**, **Dow Jones**, and **DXY** (`20sp`, no sparkline clutter).
- 🎨 **Flat Solid UI Elements & Neutral Icons**: Removed colored icon containers across the **Launcher Control Center** and **Economic Dashboard** in favor of clean neutral gray icons (`#8B949E`), replaced gradients inside UI controls, badges, top bars, and charts with flat solid colors, and preserved all wallpapers and animated backgrounds untouched.
- 📐 **Centralized Design Tokens & Flat 2dp Focus Borders**: Unified corner radii (`12dp` cards/panels, `6dp` buttons/chips/badges, `4dp` indicators), replaced card/button/chart shadows with `1dp` `#30363D` borders (retaining elevation only on floating popups and dialogs), and standardized focus states to a crisp `2dp` solid accent border with no scaling or shadow animations.

## Version 5.35
- 🌤️ **Bottom-Anchored Gradually Rising Weather Sheet (Mobile Mode Portrait)**: In Mobile Mode portrait orientation, the initial Weather cards now sit cleanly anchored at the bottom of the screen beneath a wide open animated sky with a subtle lift handle, responding immediately to finger pull gestures and gliding smoothly upward stage-by-stage as Hourly Forecast, Summary, 5-Day Forecast, and Extended Atmospheric Details unfold one step per swipe.
- ✍️ **Top-Docked Multi-Line Text Editor & High-Visibility Cursor**: Editing the multi-line Broadcast Text box now opens a distraction-free, full-width editor docked at the top of the screen above the keyboard (removing surrounding Settings panels and keeping Save/Cancel always accessible in the top header), complete with a glowing high-contrast blinking caret, luminous active-line highlight band, live line counter pill (`current / total`), automatic scroll-to-cursor tracking, plus top-docked single-line editing and upgraded cursor visibility across text fields.

## Version 5.34
- 📰 **Larger, More Readable News Ticker Spacing (Home & News)**: Increased the bottom live ticker and breaking badge typography by one step (`14.sp` body / `13.5.sp` badge, `36.dp` bar height) and doubled the horizontal separator spacing between consecutive headlines and ticker items across both the Home Screen and News Center.
- 🌤️ **Natural Blurred Sunbeams & Progressive Portrait Weather Reveal**: Refined sunny sky rays and floating motes with natural multi-stop soft blur gradients, tuned Weather Portrait progressive stage reveals (single-row entry in standard portrait, two-row entry in Mobile Mode portrait), and fixed sequential TV D-pad navigation across Gauge, Side Metrics, Hourly Chart, and 5-Day Forecast without skipping rows.
- 🎛️ **Broadcast Screensaver, Settings About & Cleaner UI Focus**: Fixed Screensaver Broadcast Text direct edit focus/remote responsiveness, fixed Settings **About** D-pad entry, refined ambient card focus glows so shadows track cleanly to the bottom/end of focused cards, and removed custom wallpaper picker clutter from Quick Control Center.
- 🛡️ **Codebase Audit, Remote Focus & Stability Hardening**: Removed obsolete/dead UI helpers and 200+ unused imports, eliminated all non-null `!!` assertions, prevented D-pad focus loss when clearing Salsa Store search or exiting screens, synchronized EPG channel alias lookups, and guarded SpeechRecognizer delayed callbacks on dialog dismissal.

## Version 5.33
- 📺 **Home Screen Live Bottom Ticker (`Live UI Settings`)**: Optional bottom ticker toggle inside **Live UI Settings** (off by default and completely hidden in Kids Mode) that smoothly cycles through 4 color-coded live categories with dark category-to-near-black gradients: **Breaking News** (Red, displaying all news sections except Top Stories), **Economy** (Dark Blue, Stock Indices + 4 Forex pairs + 4 Crypto & Metals with green `▲` / red `▼` percentage trend arrows + Economic Calendar results with circular country flags), **Sports** (Grass Green, Football-only showing latest football news headlines first followed by the last 3 matches per league with club crests and single non-repeated league headers), and **Weather** (Sky Blue, live text bulletin + 5-day forecast with high/low temperatures and vector weather thumbnails), non-focusable on D-pad so off-screen app rows below always scroll smoothly into view.
- 🌤️ **Weather Landscape Sky-First Swipe Reveal**: In landscape orientation, Weather launches in a clean text-free sky showcase view with summary banners, forecasts, and atmospheric detail cards tucked neatly below, progressively gliding up into view across 4 stages as you swipe up or navigate downward.
- 📰 **Unified Full-Bleed News & Home Ticker**: Matched the **News Center** breaking ticker to the Home Screen ticker in height, `52 dp/s` flicker-free `ImageBitmap` scroll smoothness, text-only category badges (no icons), darker category-matched gradients, and full-bleed `0dp` edge-to-edge backgrounds with compact safe-area text insets, guaranteeing Arabic `عاجل` badges and sidebars sit cleanly on the right across all Arabic modes.
- 🎛️ **Frosted Store-Style Control Center & Dedicated About Screen**: Styled the Quick Control Center background with the same translucent Store glass backdrop and replaced the static Settings footer with a localized **About** page featuring multilingual developer credits (**Osama Salsa** / **أسامة سلسع** / **Усама Сальса**) and project feedback/app suggestion links.
- 📅 **Levantine/Iraqi Arabic Month Date Formats**: Added dedicated Arabic calendar date formats using traditional Levant/Iraq month names (**كانون الثاني، شباط، آذار، نيسان، أيار، حزيران، تموز، آب، أيلول، تشرين الأول، تشرين الثاني، كانون الأول**) inside **Live UI Settings** across Home and all clock/slideshow screensavers.
- 🖥️ **Persistent Full-Screen Immersive Mode (Android 8–16+)**: Locked hidden system navigation and status bars across the main launcher, dialogs, and overlays on all supported Android versions by enforcing contrast suppression, edge-to-edge cutout modes, legacy sticky immersive flags for Android 8–10, and automatic re-hiding across focus changes and dialogs.

## Version 5.32
- 🎨 **Localized Ambient Color Spill (App-Wide Except Kids Mode)**: Replaced full-screen dynamic background color shifts with a smooth, localized ambient color spill radiating softly behind focused cards across all screens and pages (excluding Kids Mode) over every wallpaper type.
- 🌑 **10 Dark Velvet Wall Themes (Default Dark Theme)**: Added 10 curated dark velvet architectural wall presets integrated natively with the Default Dark Theme for an OLED-friendly cinematic backdrop.
- 📥 **Unified Shared Sequential Download Queue (Store & Downloader)**: Merged active and completed downloads into a single shared queue and file list across **Salsa Store** and **Downloader**, ensuring files that complete after leaving the screen remain reliably saved and visible when returning. Queue multiple files sequentially (auto-starting the next file after the active one finishes) with a manual **Start Now** override to prioritize any queued item immediately, plus improved TV D-pad focus inside download dialogs.
- 🎭 **Shared Dimmed Wallpaper in Store & Downloader**: Both **Salsa Store** and **Downloader** now share your selected wallpaper with a comfortable dimmed overlay, paired with toned-down rose accents in Downloader for balanced readability.
- ☁️ **High-Blur Volumetric Clouds & Soft-Blur Snow (Weather & Screensaver)**: Enhanced Weather clouds with high-blur volumetric softness and added subtle depth-of-field blur to snow particles across Weather and Screensaver scenes for a more realistic atmospheric look.
- 🛠️ **Profile Switch Header Fix & Economic Back Button**: Fixed a layout bug where switching user profiles prevented the Home top header and clock from collapsing when scrolling apps (eliminating app/clock overlap), and added a dedicated Back button to the Economic Dashboard.

## Version 5.30
- 🎥 **YouTube TV in Mobile Mode + Smart Floating D-Pad Overlay**: Opens the full **YouTube TV** interface in Mobile Mode too, paired with a compact, semi-transparent bottom-right D-Pad + Back overlay with non-blocking touch pass-through, navigation-bar safe padding, a **bottom 15% exclusion zone** so tapping **Skip Ad** or player controls never summons the overlay, instant auto-hide as soon as a video or ad starts playing, and automatic 10-second inactivity hide with tap-to-wake on the upper 85% of the screen.
- 🔒 **Zero-Permission Play-Compliant Media & Scoped Downloads**: Removed broad storage/media permissions (`READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `READ_MEDIA_AUDIO`, `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`), migrating wallpaper, slideshow, screensaver video, audio, and folder selection to Android's zero-permission **Photo Picker** and **Storage Access Framework (SAF)** with automatic app-private persistence, while **Store** and **Downloader** save cleanly to app-scoped storage (with MediaStore mirroring on Android 10+).
- ⚡ **Cleaner, More Stable 5.19 MB Compact Build & Modular Architecture**: Removed 100 orphaned localized string entries across 20 languages, resolved compiler/focus deprecations, extracted dedicated `WeatherModels` and `HomeScreenHelpers` modules, polished portrait Weather city search & top-aligned Downloader header, added full ISO-8601 offset timestamp parsing in Sports, hardened WebView renderer/codec memory limits, and built a **5.19 MB** compact R8 APK.

## Version 5.27
- 📱 **One-Time Full-Screen Device Mode Selector (TV vs Mobile)**: First launch presents a full-screen choice between **TV Mode** and **Mobile Mode** before the Default Launcher prompt, automatically setting Mobile Mode defaults to **Auto** orientation and **Left** Quick Access Dock side.
- 👆 **Mobile Drag-to-Dock & Top 4 Action Drop Targets**: In Mobile Mode, long-press any app icon to drag and drop it directly into the Quick Access Dock, or drag any app or channel onto the top 4 action targets (**App Info**, **Hide**, **PIN Lock**, **Delete**) to trigger that action on release, plus long-press empty Home desktop space to open **Live UI Settings**.
- 📺 **Direct IPTV Channels & Uniform Mobile UI**: Built-in IPTV channels open directly without pressing 3 times, web portals hide the virtual mouse pointer in Mobile Mode, all Mobile Mode home icons display as uniform square phone icons, portrait Info Cards render in a 2×2 grid, and enlarged Live UI Settings block background taps while open.

## Version 5.26
- 📱 **Persistent Portrait Mobile Bottom Dock**: In portrait orientation, the Quick Access Dock transforms into a sleek frosted mobile-style horizontal bar fixed at the bottom in its own non-overlapping region above system insets, with horizontal long-press drag-to-reorder.
- 📐 **Adaptive Portrait Screens & Collapsible Mobile Settings**: Added full responsive portrait layouts across **Settings** (with a bottom navigation bar), **Weather**, **Economic Dashboard**, **Sports Hub**, and **News Center**, moved **Apps Per Row** inside **Mobile Settings** so extra mobile controls appear only when Mobile Mode is enabled, and slightly expanded Home screen safe-area margins.

## Version 5.25
- 🔄 **Screen Orientation Control (Mobile Mode)**: When **Mobile Mode** is enabled, switch app orientation between **Landscape**, **Portrait**, or **Auto (Phone Sensor)** directly from **Settings**, with responsive portrait layouts across Home, Kids Mode, and Quick Access Dock.
- 📱 **3-Icons-Per-Row Layout Option**: Expanded the Home Grid density selector to **3–7 icons per row**, ideal for narrow smartphone portrait screens.

## Version 5.24
- 📱 **Unified Mobile Mode Switch + Touch Drag-to-Reorder**: Consolidated all mobile phone adaptations under a single **Mobile Mode** switch in a highlighted cyan-teal Mobile Settings card (enabling the Side Quick Access Dock, phone apps on Home, frameless phone icons, and direct touch long-press drag-to-reorder on both Quick Access Dock and Home grid icons).
- ↔️ **Movable Quick Access Dock (Right or Left Edge)**: Switch the Quick Access Dock between the **Right** and **Left** screen edges, automatically reversing the inward/outward swipe gesture and slide animation.

## Version 5.23
- 📱 **Right-Edge Vertical Quick Access Dock (Optional)**: Enable a sleek translucent vertical dock on the right edge in **Settings**. Hidden while browsing and revealed with an inward swipe from the right edge, featuring Phone, Messages, and customizable key mobile apps shown with native phone icons—long-press any icon to open, remove, or add/edit dock apps.
- 🧩 **Frameless Mobile App Icon Mode**: Optional setting to display non-TV mobile apps as clean frameless phone icons without the rectangular TV banner box, matching a native smartphone home screen look.
- 📐 **Ultra-Compact Safe-Area Edge Margins**: Tightened outer screen margins to the minimum safe clearance across all screens while preserving system cutout and focus-zoom safety, plus improved mobile Recents task retention.

## Version 5.22
- 🔄 **Smart Default Launcher Button (Set / Change)**: The **Set as Default Launcher** button automatically transforms into **Change Default Launcher** once Salsa TV Launcher is active, allowing you to switch to another installed launcher anytime via System Home Settings or the built-in Android TV launcher picker.
- ⚠️ **Stock Launcher Safety Warning (21 Languages)**: Added a clear warning dialog before disabling the stock system launcher via ADB so users never accidentally lock out their TV home screen without confirming.
- 📦 **Ultra-Compact Build & Android 8.0+ Compatibility**: Optimized release (~4.99 MB) fully compatible with **Android 8.0+** (Android TV, Google TV, and TV Boxes).

## Version 5.21
- 📦 **Compact 4.94 MB Release APK**: Comprehensive resource, WebP banner, font deduplication, and packaging audit that removed over 13 MB of unused assets and shrank the release APK to **4.94 MB**.
- 🕹️ **Updated EasyGames Portal (`easy-games.io`)**: Migrated the built-in EasyGames portal and existing profiles from `easygames.net` to `https://easy-games.io/`.
- 🎬 **Immediate YouTube Web H.264 & Scrim Fix**: Enforced immediate 720p H.264 / `SurfaceTexture` compatibility (`disableWebGl`, `decode-to-texture=false`, `tunnelmode=false`) and transparent YouTube TV Leanback overlay scrims from the very first frame.

## Version 5.20
- 🪟 **Flat Shadowless Design Across All Screens**: Removed drop shadows, elevation halos, text shadows, and focus glow blurs across every screen, card, dialog, and selected button for crisp, clean flat focus borders.
- 🔝 **Top Bar Labels Setting (Hidden by Default)**: Added an option in **Settings** and **Live UI Settings** to show or hide section/button label popups when focusing top-menu icons, defaulting to hidden.
- 🎬 **YouTube Web Video & Ad Black-Screen Fix**: Added automatic black-curtain removal, hardware compositor surface repaints, dynamic Android Chrome UA, and automatic H.264 / native `SurfaceView` fallback so both pre-roll ads and regular videos render properly with audio and video.

## Version 5.19
- 👤 **Strict Per-Profile Settings & IPTV Isolation + Compact R8 APK**: Every user profile keeps isolated launcher preferences (wallpaper, theme, clock, weather, shortcuts, Kids Mode, DNS shield, backup/restore) as well as separate IPTV playlists, channels, and favorites, while R8 code shrinking produces a compact **~5.9 MB** release APK.
- 📺 **More Reliable IPTV M3U Parsing & Localized Errors**: Follows up to 5 cross-protocol (`http`/`https`) and relative redirects manually, strips UTF-8 BOM headers, preserves commas inside channel names, supports `#EXTGRP:` and `#EXTVLCOPT`, and surfaces clear HTTP/playlist error messages in all 21 languages.
- 🧭 **Seamless Language Switching & Lifecycle Stability**: Activity-scoped ViewModels with proper cleanup, preserved active screen and Settings section when switching languages without resetting UI state, once-per-process auto-update check, and reliable D-pad reorder interception.
- 📦 **Updatable v5.19 Release via GitHub Releases**: Automatic OTA updates via **GitHub Releases (`releases/latest/download/salsa-tv-launcher.apk`)** without cluttering the repository root.

## Version 5.13
- 🌍 **Dynamic 21-Language Names & Banners for YouTube & Downloader**: Renamed `Mini Downloader` officially to **Downloader** (`داونلودر`, `Téléchargeur`, `Descargador`, `Загрузчик`, etc.), and localized both **YouTube** and **Downloader** names and home tiles dynamically according to the active language.
- 🧠 **Smarter Multilingual, Typo-Tolerant & Similar-Word Search**: Unified fuzzy search across Apps, Voice Search, Store, and IPTV channels understands all 21 language variants, cross-script transliterations, spelling typos (`yutube`, `downloder`, `يوتوب`, `دنلودر`), and related terms (`sporting` → `sports`, `مسلسلات` → `drama`, `ytb` → `YouTube`).
- 📦 **Clean GitHub Releases Distribution & Auto-Update**: APK downloads and OTA auto-updates fetch directly from **GitHub Releases (`releases/latest/download/salsa-tv-launcher.apk`)**.

## Version 5.12
- 🔢 **Smart Numeric Channel Zap (`0–9` on Home & IPTV)**: Press single or multi-digit channel numbers (e.g., `12`) directly from the Home Screen or inside IPTV with a smooth 1.1-second auto-commit window (or instant `OK`).
- 🌦️ **Live Animated Weather Scenes & Full Localization**: Restored continuous sun, cloud, rain, snow, and wind animations across the Weather hub and fully translated weather metrics/descriptions into Arabic and all supported languages.
- 🔄 **Verified GitHub Auto-Update (`releases/latest`)**: Built-in OTA updater checks `version.json` and GitHub Releases with SHA-256 and APK signature verification.

## Version 5.10
- 🏠 **Clean Default Launcher Startup Prompt (ADB Strictly in Settings)**: On first launch, Salsa TV asks to set it as your **Default Launcher** using standard Android system dialogs — with no ADB prompt on startup. The local ADB **Launcher Manager** remains dedicated strictly inside **Settings > System & TV Shortcuts**.
- 🧸 **Kids Mode Double-Tap (`2×`) Protection & Remote Guide Update**: Inside Kids Mode, a single press on Settings, Menu (`☰`), Account Switcher, IPTV, or Long-Press `OK` shows a calm **2-second** parental lock hint; double-tapping within 2 seconds opens the PIN prompt, and the **TV Remote Controls Guide** documents **Double-Tap (`2×`)** across all 21 languages.
- 📁 **File & Storage Permissions, Custom Wallpapers & General Downloads**: Manage **Files & Storage Permission** and pick a **Custom Wallpaper** from device files inside both **Settings** and **Quick Control Center**, plus expanded **Downloader** support for saving files to `Downloads`.

## Version 3.4
- 🎨 **New Glowing SalsaTV Mobile Icon & HD TV Banner / Splash**: Refreshed app branding with a glowing adaptive SalsaTV icon for mobile devices and a 16:9 HD banner used for both the Android TV Leanback tile and startup splash screen.
- 🧸 **Full Arabic Kids Mode Font (`Playpen Sans Arabic`) & Adjustable Apps Start Position**: Upgraded Kids Mode Arabic typography to the full variable-weight **Playpen Sans Arabic** font, aligned the default Kids Mode apps starting offset with Standard Mode (`450dp`) with smooth top-bar shrinking on scroll, and added live **Apps Start Position** control inside Kids Live UI Settings.
- 🎛️ **Compact Quick Control Center & Polished Selection Menus**: Streamlined Quick Control Center into a clean, compact single-screen layout without long inline color/theme sub-panels while keeping instant one-click Wallpaper Style and Screensaver Mode cycling.
- 🏆 **Focused 9-Sport Live Sports Hub**: Streamlined the live Sports Hub from 10 sports down to **9 core sports** (Football, Basketball, Tennis, Handball, Volleyball, American Football, Ice Hockey, Baseball, and Rugby; Cricket removed).
- ⚡ **Lighter ~5.4 MB APK, Smoother 60fps Engine & Security Hardening**: Shrunk the APK to **~5.4 MB** through WebP asset compression and removing 2,100+ unused strings and dead code; moved Voice Search animations to the draw phase and keyed lists for smooth scrolling; hardened WebViews, backup validation (PINs excluded unless password-encrypted, 5 MB limit), and installer checks.

## Version 3.2
- 🕒 **Unified Clock Screensaver with 8 Themes (Including 4 Kids Kawaii Alarm Themes)**: Classic Minimalist, Emerald Aurora Reflection (baseline-aligned vertically mirrored live reflection), Tech Activity Rings, Royal Gold Chronograph, and 4 Kids Kawaii Alarm Clock themes matched 1-to-1 with each Kids Mode background.
- 🔐 **Granular Per-Profile Settings & Live Appearance Permissions**: Independently configure **Settings & Control Center** and **Live Appearance Settings** per profile as **Open**, **PIN-Locked**, or **Hidden**.
- 🎛️ **Full-Screen Control Center & Default Animated Aurora**: Dynamic Animated Aurora and both Settings + Control Center top bar icons enabled by default; Control Center adds TV Inputs Switcher (HDMI / Tuner / AV), Bluetooth toggle & paired devices, and Essential App Settings across all 21 languages.
- 👤 **Complete Per-Profile Isolation**: Every profile preserves its own Screensaver, Weather manual city & °C/°F unit, and Sports favorite leagues & clubs.
- ⚡ **60fps Engine, Hardened WebViews & Smooth `m.youtube.com` Playback**: Eliminated recomposition leaks across screensavers, paused hidden Aurora layers when covered, reduced Chromium DOM overhead on `m.youtube.com`, prevented offline retry loops, and completed all 21 language translations (~5.6 MB APK).

## Version 3.15
- 🏆 **Multi-Sport Live Sports Hub (Initially 10 Sports — Powered by 365Scores)**: Expanded the single Football dashboard into a multi-sport hub (Football, Basketball, Tennis, Handball, Volleyball, American Football, Ice Hockey, Baseball, Rugby, plus Cricket — later streamlined to 9 core sports in v3.4) with live scores, standings, top players, headlines, per-sport animated backgrounds, and Sports Dashboard Screensaver support.
- 🌌 **Dynamic Animated Backgrounds & 9 Selectable Aurora Palettes**: Upgraded GPU-accelerated Dynamic Aurora backgrounds with 9 selectable color palettes across Home, Kids Mode, News, Sports Hub, Economy, and Broadcast Text.
- 🧸 **Kids Mode Polish, Pastel Channel Cards & Compact IPTV Controls**: Kept circular profile avatar visible on scroll, pastel-tinted favorite channel cards, streamlined Kids Live UI Settings, and arrow-only previous/next channel buttons in the Kids IPTV HUD.
- 📊 **Live System Tech Info Bar & Compact Scroll Top-Bar Summary**: Added customizable frosted-glass hardware telemetry strip and compact scroll summary in the top bar.
- 🌤️ **Progressive 3-Stage Weather Screen & Clean City Search**: 3-stage vertical Weather screen with live backdrop, 7-day forecast, hourly forecasts, direct city search, and GPS auto-detection.
- 📰 **Expanded Full-Card News Center & Screensaver Voice Reader**: Full-card editorial news layout with D-Pad navigation and News Voice Reader (TTS).
- 🎬 **YouTube Screensaver Official Localized Titles & 5 Ambient Presets**: 5 ambient video presets via `m.youtube.com` plus local USB/device video via Media3 / ExoPlayer with cached official YouTube titles.
- 🌐 **Expanded Web Presets & Zero-Key Security**: Added **TechnoBaldy** and **YouTube Kids TV** web presets alongside YouTube TV, Google, and 4 gaming portals, with no embedded API keys in `BuildConfig`.

## Version 3.1
- 🧸 **Kids Mode Profiles & 4 GitHub-Hosted Kids Themes**: Dedicated Kids Mode profiles with mandatory 4-digit PIN, Settings-only top bar, Playpen Sans Arabic / Comic Relief typography, locked Family Protection DNS, and 4 cached GitHub themes (`Rainbow Unicorn`, `Magic Garden`, `Space Explorer`, `Dino Jungle`).
- 🛒 **Live `Store` Catalog & Native TV Category Sidebar**: Fetches live app names, icons, descriptions, and download links online in a native Android TV categorized layout led by Web Browsers and Social Media.
- ⌨️ **Automatic Soft Keyboard for Web & App Inputs**: Native TV text bar & system IME trigger when clicking inputs inside websites/portals/Downloader while leaving YouTube's native keyboard intact.
- 🔐 **Per-Profile PIN System & Admin `Master PIN` Recovery**: Removed default `1234` PIN, added masked double-entry PIN setup, optional Profile Entry Lock, and `Main` Admin `Master PIN` recovery.
- 🎙️ **Enhanced Android TV Voice Search Reliability**: Direct `RecognitionService` binding (`katniss` / Google TV Speech Services) with extended Bluetooth mic silence thresholds and instant-retry fallback.
- 🏠 **Built-in `Launcher Manager` (Local ADB Default HOME Setup)**: Set Salsa TV Launcher as persistent default HOME launcher directly over local ADB (`127.0.0.1:5555`) inside **Settings > System & TV Shortcuts**.
- 👤 **Multi-User Profiles & Per-User Dynamic Accent Color**: 8 TV-tuned high-contrast accent shades, per-profile layouts, IPTV playlists/favorites, and Show/Lock/Hide section permissions.
- 🔢 **Quick Numeric Channel Zap (`0–9`) & High-Contrast Channel Badges**: Direct remote channel entry from Home, Channel Browser, and live Player.
- 🎞️ **Local Device / USB Video Screensaver (`Media3 / ExoPlayer`)**: Play local looping video files via Android's Storage Access Framework alongside clean fullscreen `m.youtube.com` streams.
- 📡 **Broadcast Text Showcase (12 Animated Themes & Voice Reader)**: 12 presentation themes with dynamic dark backdrops, custom lines, TTS narration, and ambient music.
- 📺 **IPTV Smart Error Recovery & Secret 3× OK Gift Unlock**: Next Channel overlay with 15-second auto-retry, plus pressing `OK` 3 times on the empty IPTV card to reveal curated built-in playlists.
- 🎨 **Live UI Settings HUD & Smart Dashboard Screensaver**: Direct 12h/24h Clock toggle in Live UI HUD, Smart Dashboard Screensaver auto-cycling News / Weather / Economy / Sports with TTS and background music, 10-minute default screensaver timeout, edge-to-edge virtual mouse, context-aware `☰` Menu button, and GitHub OTA auto-updates with SHA-256 and APK signature verification.
