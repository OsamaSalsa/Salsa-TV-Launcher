# -*- coding: utf-8 -*-
"""
Common template generator for Salsa TV Launcher READMEs
"""

NAV_ITEMS = [
    ("en", "English", "README.md"),
    ("es", "Español", "README_es.md"),
    ("pt", "Português", "README_pt.md"),
    ("fr", "Français", "README_fr.md"),
    ("ar", "العربية", "README_ar.md"),
    ("de", "Deutsch", "README_de.md"),
    ("de_AT", "Deutsch (Österreich)", "README_de_AT.md"),
    ("it", "Italiano", "README_it.md"),
    ("tr", "Türkçe", "README_tr.md"),
    ("nl", "Nederlands", "README_nl.md"),
    ("nl_BE", "Nederlands (België)", "README_nl_BE.md"),
    ("pl", "Polski", "README_pl.md"),
    ("ru", "Русский", "README_ru.md"),
    ("uk", "Українська", "README_uk.md"),
    ("el", "Ελληνικά", "README_el.md"),
    ("id", "Bahasa Indonesia", "README_id.md"),
    ("th", "ไทย", "README_th.md"),
    ("vi", "Tiếng Việt", "README_vi.md"),
    ("my", "မြန်မာ", "README_my.md"),
    ("he", "עברית", "README_he.md"),
    ("da", "Dansk", "README_da.md"),
    ("fi", "Suomi", "README_fi.md"),
    ("nb", "Norsk", "README_nb.md"),
    ("ms", "Bahasa Melayu", "README_ms.md"),
    ("sv", "Svenska", "README_sv.md"),
    ("ja", "日本語", "README_ja.md"),
    ("ko", "한국어", "README_ko.md"),
    ("zh", "中文", "README_zh.md"),
    ("fil", "Filipino", "README_fil.md"),
    ("lo", "ລາວ", "README_lo.md"),
    ("hi", "हिन्दी", "README_hi.md"),
    ("ur", "اردو", "README_ur.md"),
    ("fa", "فارسی", "README_fa.md"),
]

def render_nav(current_lang):
    parts = []
    for code, label, filename in NAV_ITEMS:
        if code == current_lang:
            parts.append(f"**{label}**")
        else:
            parts.append(f"[{label}]({filename})")
    return " | ".join(parts)

def generate_readme(lang_code, is_rtl, home_img, data):
    nav = render_nav(lang_code)
    title = data["title"]
    subtitle = data["subtitle"]
    compatibility = data["compatibility"]
    home_alt = data["home_alt"]
    mode_alt = data["mode_alt"]
    
    rtl_open = "<div dir=\"rtl\">\n\n" if is_rtl else ""
    rtl_close = "</div>\n\n" if is_rtl else ""

    md = f"""{nav}

<div align="center">

# {title}

**{subtitle}**

{compatibility}

![{home_alt}](docs/screenshots/{home_img})

![{mode_alt}](docs/screenshots/mode_selection.png)

[![Android](https://img.shields.io/badge/Platform-Android%20TV%20%26%20Mobile-green.svg?style=for-the-badge&logo=android)](https://developer.android.com/tv)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-5.35-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/OsamaSalsa/Salsa-TV-Launcher/total?style=for-the-badge&logo=github&label=Downloads&color=FF0055)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)
[![Clean & Fast](https://img.shields.io/badge/Performance-Fast%20%26%20Lightweight-FFD700.svg?style=for-the-badge&logo=speedtest)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Ad-Free](https://img.shields.io/badge/Launcher-Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)

</div>

---

{rtl_open}## {data["sec_features_title"]}

{data["sec_features_intro"]}

1. **{data["feat_iptv_title"]}**: {data["feat_iptv_desc"]}
2. **{data["feat_youtube_title"]}**: {data["feat_youtube_desc"]}
3. **{data["feat_downloader_title"]}**: {data["feat_downloader_desc"]}
4. **{data["feat_store_title"]}**: {data["feat_store_desc"]}
5. **{data["feat_games_title"]}**: {data["feat_games_desc"]}
6. **{data["feat_dns_title"]}**: {data["feat_dns_desc"]}
7. **{data["feat_search_title"]}**: {data["feat_search_desc"]}

> {data["changelog_note"]}

---

## {data["sec_home_title"]}

* **{data["home_clean_title"]}**: {data["home_clean_desc"]}
* **{data["home_flat_title"]}**: {data["home_flat_desc"]}
* **{data["home_controls_title"]}**: {data["home_controls_desc"]}
* **{data["home_clock_title"]}**: {data["home_clock_desc"]}
* **{data["home_mobile_title"]}**: {data["home_mobile_desc"]}
* **{data["home_ticker_title"]}**: {data["home_ticker_desc"]}

---

## {data["sec_perf_title"]}

* **{data["perf_preload_title"]}**: {data["perf_preload_desc"]}
* **{data["perf_fps_title"]}**: {data["perf_fps_desc"]}
* **{data["perf_build_title"]}**: {data["perf_build_desc"]}

---

## {data["sec_screensaver_title"]}

* **{data["ss_external_title"]}**: {data["ss_external_desc"]}
* **{data["ss_internal_title"]}**: {data["ss_internal_desc"]}
  * **{data["ss_clock_title"]}**: {data["ss_clock_desc"]}
  * **{data["ss_wallpaper_title"]}**: {data["ss_wallpaper_desc"]}
  * **{data["ss_video_title"]}**: {data["ss_video_desc"]}
  * **{data["ss_photos_title"]}**: {data["ss_photos_desc"]}
  * **{data["ss_dashboards_title"]}**: {data["ss_dashboards_desc"]}

---

## {data["sec_profiles_title"]}

* **{data["prof_multi_title"]}**: {data["prof_multi_desc"]}
* **{data["prof_kids_title"]}**: {data["prof_kids_desc"]}
* **{data["prof_pins_title"]}**: {data["prof_pins_desc"]}
* **{data["prof_storage_title"]}**: {data["prof_storage_desc"]}

> **{data["kids_warning_title"]}**: {data["kids_warning_desc"]}

---

## {data["sec_dashboards_title"]}

{data["dashboards_intro"]}

* **{data["dash_weather_title"]}**: {data["dash_weather_desc"]}
* **{data["dash_news_title"]}**: {data["dash_news_desc"]}
* **{data["dash_economy_title"]}**: {data["dash_economy_desc"]}
* **{data["dash_sports_title"]}**: {data["dash_sports_desc"]}

---

## {data["sec_security_title"]}

{data["security_intro"]}

* **{data["sec_https_title"]}** (`network_security_config.xml`): {data["sec_https_desc"]}
* **{data["sec_webview_title"]}**: {data["sec_webview_desc"]}
* **{data["sec_ota_title"]}**: {data["sec_ota_desc"]}
* **{data["sec_storage_title"]}**: {data["sec_storage_desc"]}

| {data["th_permission"]} | {data["th_why_needed"]} |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | {data["perm_net_desc"]} |
| `ACCESS_COARSE_LOCATION` | {data["perm_loc_desc"]} |
| `RECORD_AUDIO` | {data["perm_audio_desc"]} |
| `REQUEST_INSTALL_PACKAGES` | {data["perm_install_desc"]} |
| `REQUEST_DELETE_PACKAGES` | {data["perm_delete_desc"]} |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | {data["perm_vpn_desc"]} |
| `RECEIVE_BOOT_COMPLETED` | {data["perm_boot_desc"]} |

---

## {data["sec_screenshots_title"]}

<div align="center">

| {data["sc_home_glow"]} | {data["sc_wallpaper_grid"]} |
| :---: | :---: |
| ![{data["sc_home_glow_alt"]}](docs/screenshots/home_screen.png) | ![{data["sc_wallpaper_grid_alt"]}](docs/screenshots/wallpaper_grid.png) |

| {data["sc_iptv"]} | {data["sc_store"]} |
| :---: | :---: |
| ![{data["sc_iptv_alt"]}](docs/screenshots/iptv_player.png) | ![{data["sc_store_alt"]}](docs/screenshots/store_screen.png) |

| {data["sc_gaming"]} | {data["sc_downloader"]} |
| :---: | :---: |
| ![{data["sc_gaming_alt"]}](docs/screenshots/gaming_portals.png) | ![{data["sc_downloader_alt"]}](docs/screenshots/mini_downloader.png) |

| {data["sc_settings"]} | {data["sc_screensavers"]} |
| :---: | :---: |
| ![{data["sc_settings_alt"]}](docs/screenshots/settings_screen.png) | ![{data["sc_screensavers_alt"]}](docs/screenshots/screensaver_modes.jpg) |

| {data["sc_news"]} | {data["sc_sports"]} |
| :---: | :---: |
| ![{data["sc_news_alt"]}](docs/screenshots/news_center.png) | ![{data["sc_sports_alt"]}](docs/screenshots/sports_hub.png) |

| {data["sc_economy"]} | {data["sc_weather"]} |
| :---: | :---: |
| ![{data["sc_economy_alt"]}](docs/screenshots/economic_dashboard.png) | ![{data["sc_weather_alt"]}](docs/screenshots/weather_screen.png) |

| {data["sc_search"]} | {data["sc_mode"]} |
| :---: | :---: |
| ![{data["sc_search_alt"]}](docs/screenshots/voice_search.png) | ![{data["sc_mode_alt"]}](docs/screenshots/mode_selection.png) |

| {data["sc_ticker"]} |
| :---: |
| ![{data["sc_ticker_alt"]}](docs/screenshots/home_news_ticker.png) |

| {data["sc_mobile_settings"]} | {data["sc_mobile_home"]} |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="{data["sc_mobile_settings_alt"]}" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="{data["sc_mobile_home_alt"]}" /> |

</div>

---

## {data["sec_install_title"]}

> **{data["install_platform_note_title"]}**: {data["install_platform_note_desc"]}

### {data["install_opt1_title"]}

{data["install_opt1_desc"]}:

👉 **[{data["install_download_apk_label"]}](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **{data["install_downloader_code_label"]}**: [https://aftv.news/8829018](https://aftv.news/8829018) *({data["install_downloader_note"]})*

### {data["install_opt2_title"]}

```bash
# {data["install_adb_comment1"]}
adb connect <YOUR_TV_IP_ADDRESS>:5555

# {data["install_adb_comment2"]}
adb install -r salsa-tv-launcher.apk
```

### {data["install_opt3_title"]}

{data["install_opt3_desc"]}:

1. {data["install_step1"]}
2. {data["install_step2"]}

{data["install_opt3_warning"]}

---

## {data["sec_shortcuts_title"]}

| {data["th_remote_key"]} | {data["th_action"]} |
| :--- | :--- |
| **{data["key_dpad_arrows"]}** | {data["act_dpad_arrows"]} |
| **{data["key_ok"]}** | {data["act_ok"]} |
| **{data["key_long_ok"]}** | {data["act_long_ok"]} |
| **{data["key_numbers"]}** | {data["act_numbers"]} |
| **{data["key_menu"]}** | {data["act_menu"]} |
| **{data["key_voice"]}** | {data["act_voice"]} |
| **{data["key_settings"]}** | {data["act_settings"]} |
| **{data["key_back"]}** | {data["act_back"]} |
| **{data["key_double_tap"]}** | {data["act_double_tap"]} |

---

## {data["sec_tech_title"]}

* **{data["tech_lang_label"]}**: [Kotlin](https://kotlinlang.org/)
* **{data["tech_ui_label"]}**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **{data["tech_arch_label"]}**: {data["tech_arch_val"]}
* **{data["tech_img_label"]}**: [Coil](https://coil-kt.github.io/coil/)
* **{data["tech_media_label"]}**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## {data["sec_support_title"]}

{data["support_desc"]} [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## {data["sec_license_title"]}

{data["license_desc"]}

<div align="center">
  <sub>{data["footer_tagline"]}</sub>
</div>
{rtl_close}"""
    return md
