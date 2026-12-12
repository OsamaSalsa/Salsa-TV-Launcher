[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | [Türkçe](README_tr.md) | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | **中文** | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![主屏幕](docs/screenshots/home_zh.jpg)

![选择您的体验模式 - 电视或移动设备](docs/screenshots/mode_selection.png)

**基于 Jetpack Compose 构建的现代、可定制、快速且无广告的 Android TV 与移动设备启动器及媒体中心。**  
*一体化的电视与移动中心，将应用、IPTV 直播、娱乐门户和信息看板融为一体。*

✅ **兼容 Android 8.0+（Android TV、Google TV、电视盒子及手机/平板电脑）**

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

## 🚀 核心集成模块

如今大多数智能电视桌面充斥着推广横幅、自动播放的视频预览和赞助推荐。**Salsa TV Launcher** 是一款无广告启动器（启动器本身不展示任何广告，也不包含任何分析或追踪 SDK），在一个轻量中心内满足电视与移动日常需求：

1. **📺 内置 IPTV 与收藏行**：支持多 M3U 播放列表 / `XMLTV EPG`，主页一键播放收藏频道、`0–9` 数字快捷换台、智能错误恢复（`下一频道` + 15 秒自动重试）以及空白 IPTV 卡片上连按 **3 次 `OK` 的彩蛋解锁**。
2. **🎥 本地化 YouTube TV**：在电视模式与移动模式下均提供完整 Leanback（`YouTube TV`）体验，支持 H.264 / `SurfaceView` 稳定渲染、移动模式智能透明悬浮 **方向键 (D-Pad) + 返回** 控制（播放时自动隐藏，底部 15% 留空便于直接点击跳过广告）及全部 21 种语言动态命名。
3. **📥 下载器 (`Downloader`)**：支持 21 种语言的高速 APK 与文件下载器，支持一键安装与直接保存至 `Downloads`。
4. **🛒 在线商店 (`Store`)**：动态在线应用目录（APK 内不捆绑静态应用列表），涵盖 **浏览器**、**社交媒体**、播放器和实用工具共 9 大分类。
5. **🕹️ 4 大即时游戏门户**：支持虚拟鼠标的 HTML5 网页游戏（**CrazyGames**、**Poki**、**Playhop**、**EasyGames** `easy-games.io`），以及自动获取高清图标并支持输入框自动弹出输入法的网页书签（**TechnoBaldy**、**YouTube Kids TV**、**Google** 及自定义网站）。
6. **🛡️ 系统级 AdGuard DNS 防护盾**：本地 VPN DNS 过滤器，提供 **广告与追踪器拦截** 或 **PIN 码保护的家庭模式** *（通过浏览器打开的外部网站、YouTube 或游戏门户仍可能展示其自身的第三方广告）*。
7. **🎙️ 全局语音与智能搜索 (`🎤`)**：支持 21 种语言字符集与拼写容错，同时搜索已安装应用、IPTV 频道、商店及网页/YouTube。

---

## 🆕 最新更新（近期版本）

### 版本 5.30
* 🎥 **移动模式 YouTube TV 与智能悬浮方向键**：现在移动模式下也默认以 **YouTube TV** 界面打开，右下角配有透明悬浮 **D-Pad + 返回** 控件——视频或广告一开始播放即自动隐藏，轻触屏幕上方可重新呼出 10 秒，同时屏幕底部 15% 保持完全无遮挡，方便直接点击 **跳过广告 (Skip Ad)**。
* 🛡️ **零权限照片选择器与紧凑构建（5.19 MB）**：彻底移除宽泛的 `READ_MEDIA_*` 权限并改用 Android 零权限 **Photo Picker** 与 **SAF** 选择器，修复 RTL 箭头镜像，产出干净无警告的 5.19 MB 紧凑版 APK。

### 版本 5.27
* 📱 **统一手机图标样式与竖屏 2×2 信息卡片**：开启手机模式后所有图标均以标准方形手机图标显示（无矩形电视横幅）；竖屏模式下信息卡片仅以两行显示前 4 项（每行 2 个），避免与抬高的图标重叠，并在时钟缩小后隐藏顶部信息摘要。
* 🎛️ **竖屏实时设置 (Live) 单窗口切换与控制中心优化**：竖屏下在实时设置中打开二级子窗口时自动隐藏主窗口以避免并排拥挤，同时优化了窄屏蓝牙面板排版及设置页底部当前标签的黄色高亮状态。

### 版本 5.26
* 📱 **竖屏移动模式常驻底部快捷栏**：在竖屏方向下，快速访问栏会变为固定在底部系统边距上方的磨砂水平栏，支持长按水平拖拽排序。
* 📐 **自适应竖屏页面与移动设置整理**：为 **设置**（底部导航栏）、**天气**、**经济看板**、**体育中心** 和 **新闻中心** 全面适配竖屏布局，并将 **每行应用数** 移入 **移动设置** 中按需显示。

> 📜 查看从 **v3.1 到 v5.30** 的完整更新记录，请参阅 **[CHANGELOG.md](CHANGELOG.md)** 及 **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)**。

---

## 🏠 主屏幕、自定义与移动模式

* **清爽主屏幕 (Clean Home Screen)**：底部网格干净整洁，移除了多余的底部编辑按钮（电视端通过 **长按 `OK`** 排序，移动模式直接 **长按拖拽**），启动时光标静默停放，滚动超过 `240dp` 时顶部大时钟自动收缩。
* **100% 扁平无阴影设计**：所有屏幕、卡片、弹窗和按钮均采用清晰干练的扁平边框与焦点高亮。
* **布局、玻璃质感与色彩**：可配置顶部栏图标（**控制中心**、**直达设置** 或 **两者同显**）、顶部菜单标签（默认隐藏）、**应用起始位置**（6 档命名级别，默认 `450`）、**每行 3–7 图标**、毛玻璃透明度（10%–100%）、**Material You** 动态取色、**8 种用户专属强调色** 与主页 **Live UI 实时设置栏**。
* **21 种语言时钟、日期与问候语**：完整字库（**Cairo**、**Playpen Sans Arabic** / **Comic Relief**）、`12/24` 小时制与秒数显示（3 种字号）、9 种日期格式及个性化问候语。
* **移动模式与快速访问栏**：专为 Android 手机与平板协同打造——横屏边缘滑出快捷栏（竖屏常驻底栏）、无边框手机图标与触控排序。

---

## ⚡ 性能与轻量化设计

* **多线程并行预加载**：启动时在多核 CPU 上并发解码应用包、图标与横幅，避免界面卡顿。
* **GPU 加速 60fps 动效**：硬件级 `graphicsLayer` 焦点过渡（110ms）与轻量径向渐变确保入门级电视盒子也能流畅滚动。
* **紧凑安装包（约 5.2 MB）**：经过 R8 代码精简与 WebP 资源压缩，无任何广告或后台追踪库。

---

## 🌙 智能屏保与环境休眠模式

* **交接系统屏保（`已禁用`）**：清除 `FLAG_KEEP_SCREEN_ON`，让 Android TV 系统自带屏保自然触发。
* **内置环境屏保（`已启用`）**：默认无操作 **10 分钟** 启动（支持 `2/5/10/15/30` 分钟），支持设置内即时 **实时预览** 及 5 大模式：
  * **时钟模式（8 款主题）**：经典极简、**翡翠极光倒影**（实时基线对齐镜像时钟与天气）、**科技活力圆环**（RAM/存储/CPU 遥测）、**皇家金表计时器** 及 **4 款儿童卡通闹钟**。
  * **4K 壁纸与信息**：45° 角渐变搭配 4K 壁纸或动态极光（9 套配色方案），显示时间、日期与问候。
  * **电影视频与本地 USB 播放 (`m.youtube.com` / `Media3`)**：5 个精选环境视频、自定义 YouTube 链接（自动缓存对应语言官方标题）及通过 SAF 选取的本地/USB 视频。
  * **照片幻灯片 (`Slideshow`)**：支持本地/USB 文件夹、自选照片或 4K 图库，提供 **Ken Burns / 柔和缩放 / 静态** 动效、6 种转场、7 种氛围粒子（雪花、萤火虫、细雨、秋叶、樱花、星辰、散景）、背景音乐/MP3 与夜间调暗。
  * **智能信息看板与广播文本（12 款主题）**：自动轮播 天气 / 新闻 / 经济 / 体育 看板，或展示 12 款动态广播文本主题，支持 **TTS 语音朗读** 与舒缓背景音乐。

---

## 🔒 多用户、儿童模式、隐私与系统工具

* **多用户独立配置隔离**：每个用户拥有独立偏好（强调色、壁纸、屏保、语言、IPTV 列表与收藏、天气城市/单位、体育关注，以及针对 **应用、游戏、网页、IPTV、设置与 Live UI** 的 **开放 / PIN 锁定 / 隐藏** 权限）。
* **强制 PIN 保护的儿童模式（`4 款主题`）**：包含 **彩虹独角兽**、**魔法花园**、**太空探险家** 和 **恐龙丛林**（GitHub 托管 `1920×1080` 主题）、受限按键 **双击保护 (`2×`)**、趣味音效及强制锁定的 **家庭保护 DNS**。
* **双重确认加密 PIN 与管理员 `Master PIN`**：移除默认 PIN（不再有 `1234`）；创建需输入两次确认，支持 **进入配置文件锁**、密码加密的 JSON 备份与恢复，以及通过 **`Main` 主管理员 `Master PIN`** 解锁恢复任意账号。
* **应用存储管理与 10 大系统快捷方式**：按安装包大小（`MB`）排序并直接卸载应用，一键访问 Wi-Fi、以太网、显示、声音、日期时间、开发者选项、系统设置、应用信息及 **Launcher Manager（本地 ADB）**。

> ⚠️ **关于儿童 / 家庭保护模式的重要说明**：在启动器内退出家庭保护模式受您的 4 位 PIN 码保护。但是，除非将 **Salsa TV Launcher** 设为设备 **默认桌面应用** 并同时使用 PIN 码锁定 **系统设置**（以及其他桌面或浏览器），否则 **仅靠启动器本身无法阻止儿童通过其他已安装应用或系统 `Home` 主页键退出**。

---

## 🌐 4 大集成实时信息看板

可从顶部栏或看板屏保直接进入：
* **🌤️ 实时天气**：3 阶段渐进式界面（动态天气场景、7 天预报、逐小时详情）、城市直接搜索及 GPS 自动定位（`°C` / `°F`）。
* **📰 实时新闻中心**：21 种语言、5 个去重栏目的全卡片新闻阅读，支持 **新闻语音朗读 (TTS)**。
* **💹 经济与市场看板**：实时市场指数、汇率与金融指标展示。
* **🏆 9 大运动实时体育中心 (365Scores)**：提供实时比分、胜率、积分榜、球员榜、体育资讯及动态赛场背景，涵盖 **9 项核心运动**：**足球**、**篮球**、**网球**、**手球**、**排球**、**美式橄榄球**、**冰球**、**棒球** 和 **橄榄球**。

---

## 🛡️ 安全与权限透明说明

Salsa TV Launcher **不包含任何分析或追踪 SDK**，严格遵循本地隐私规范：
* **默认 HTTPS (`network_security_config.xml`)**：全局禁用明文 HTTP 流量（`cleartextTrafficPermitted="false"`），仅对极少数不支持 HTTPS 的旧服务保留受限例外。
* **WebView 安全浏览**：所有内置 WebView 均开启 Google Safe Browsing（`EnableSafeBrowsing=true`）并关闭指标上报（`MetricsOptOut=true`）。
* **经验证的 OTA 自动更新**：`AppUpdateManager` 在安装前校验 `version.json` 中的 **SHA-256 校验和**、**包名** 及匹配的 **APK 签名证书**。
* **无宽泛存储/媒体权限 (`无 MANAGE_EXTERNAL_STORAGE`、`无 READ_MEDIA_*`)**：采用 Android 零权限 **Photo Picker** 与 **SAF** 选择器以及应用专属下载存储（在 Android 10+ 上通过 `MediaStore` 同步至 `Downloads`）。

| 权限 | 用途说明 |
| :--- | :--- |
| `INTERNET` 与 `ACCESS_NETWORK_STATE` | 播放 IPTV 频道，获取天气/新闻/经济/体育数据、商店目录及 GitHub OTA 更新。 |
| `ACCESS_COARSE_LOCATION` | 可选的城市级粗略定位（无高精度 GPS 追踪），用于本地天气小部件与看板。 |
| `RECORD_AUDIO` | 可选；仅在您主动触发 **语音搜索 (`🎤`)** 对话框时使用。 |
| `REQUEST_INSTALL_PACKAGES` | 仅在您主动通过 **Downloader**、**Store** 或 **OTA 更新器** 安装 APK 时使用。 |
| `REQUEST_DELETE_PACKAGES` | 仅在您于 **应用存储管理** 中主动点击 **卸载** 时使用。 |
| `FOREGROUND_SERVICE` 与 `BIND_VPN_SERVICE` | 仅在您启用本地 **AdGuard DNS / 家庭防护盾** 时用于在本地路由 DNS 查询。 |
| `RECEIVE_BOOT_COMPLETED` | 设备开机时启动桌面并恢复可选的 DNS 防护。 |

---

## 📱 应用截图

<div align="center">

| 主屏幕与环境光效 | 4K 壁纸与本地照片 |
| :---: | :---: |
| ![主屏幕](docs/screenshots/home_screen.png) | ![壁纸](docs/screenshots/wallpaper_grid.png) |

| 内置 IPTV 播放器 | 应用商店 (`Store`) |
| :---: | :---: |
| ![IPTV 播放器](docs/screenshots/iptv_player.png) | ![应用商店](docs/screenshots/store_screen.png) |

| 游戏门户 | 下载器 (`Downloader`) |
| :---: | :---: |
| ![游戏门户](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| 设置与电视快捷方式 | 屏保模式 |
| :---: | :---: |
| ![设置与电视快捷方式](docs/screenshots/settings_screen.png) | ![屏保模式](docs/screenshots/screensaver_modes.jpg) |

| 新闻中心 | 实时体育中心 |
| :---: | :---: |
| ![新闻中心](docs/screenshots/news_center.png) | ![实时体育中心](docs/screenshots/sports_hub.png) |

| 经济看板 | 实时天气 |
| :---: | :---: |
| ![经济看板](docs/screenshots/economic_dashboard.png) | ![实时天气](docs/screenshots/weather_screen.png) |

| 全局与语音搜索 |
| :---: |
| ![全局与语音搜索](docs/screenshots/voice_search.png) |

| 选择您的体验模式（电视 / 移动设备） |
| :---: |
| ![选择您的体验模式（电视 / 移动设备）](docs/screenshots/mode_selection.png) |

| 移动模式设置 | 移动模式下的启动器 |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="移动模式设置" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="移动模式下的启动器" /> |

</div>

---

## 📥 APK 下载与安装

> ℹ️ **平台说明**：Salsa TV Launcher 原生运行于 **Android TV、Google TV 和电视盒子**（方向键遥控器操作），并通过内置 **移动模式** 支持 **Android 手机与平板电脑**（触控长按拖拽排序、竖屏/横屏/自动旋转、无边框手机图标以及竖屏底部常驻栏 / 横屏侧边快捷栏）。本地 ADB `Launcher Manager` 与遥控器快捷键等工具主要面向电视设备，手机端可通过标准 Android 主屏幕设置选择默认启动器。

### 方式一：直接下载 APK
将最新编译的发行版 APK 直接下载至您的 Android TV 或移动设备：

👉 **[下载最新 Salsa TV Launcher APK](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **外部 Downloader 短链接（AFTVnews 代码 `8829018`）**：**[https://aftv.news/8829018](https://aftv.news/8829018)** *（第三方外部短链接服务）*

### 方式二：通过 ADB 安装
```bash
# 连接到您 Android TV 的 IP 地址
adb connect <您的电视IP地址>:5555

# 安装 APK
adb install -r salsa-tv-launcher.apk
```

### 方式三：设为默认桌面启动器（内置本地 ADB `Launcher Manager`）
1. 打开 **设置 > 系统与电视快捷方式** 并选择 **Launcher Manager**（手机端可使用系统主屏幕设置）。
2. 按电视端 3 步向导操作：开启 **开发者选项与网络调试**，点击 **连接** 并点击 **设为 HOME**（含禁用原桌面前安全警告与一键恢复原桌面）。

---

## 🎮 遥控器快捷键

| 遥控器按键 | 功能 |
| :--- | :--- |
| **方向键 (D-Pad)** | 在应用、频道与设置间高速导航。 |
| **OK / 确认键** | 打开选中应用或播放 IPTV 频道。 |
| **长按 OK** | 打开应用/频道管理菜单（排序、PIN 锁定、隐藏、移入游戏分类、应用信息/卸载）。 |
| **数字键 (`0–9`)** | **数字快捷换台**：在主页、频道列表或播放器中输入频道号直接跳转（`OK` 确认，`返回` 修改）。 |
| **菜单键 (`☰` 三横线)** | 情景感知：主页打开 **设置**，IPTV 内打开 **IPTV 设置**（`INFO`/`GUIDE` 开关信息栏），网页/游戏内切换 **虚拟鼠标**。 |
| **语音 / 助手键 (`🎤`)** | 打开全局语音搜索。 |
| **设置键 (`KEYCODE_SETTINGS`)** | 根据顶部栏图标设置打开快速控制中心或直达设置。 |
| **返回键** | 返回上一屏或安全留在主页而不退出至系统桌面。 |
| **双击 (`Double-tap • 2×`)** | **儿童模式保护**：首次按下设置、菜单 (`☰`)、个人资料、IPTV 或长按 `OK` 显示 2 秒提示；2 秒内再次按下弹出 PIN 输入框。 |

---

## 🛠️ 技术栈

* **语言**: [Kotlin](https://kotlinlang.org/)
* **UI 框架**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **架构**: MVVM + Coroutines & StateFlow
* **图像引擎**: [Coil](https://coil-kt.github.io/coil/)
* **媒体播放**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 支持与联系

Salsa TV Launcher 是一款免费且实用的工具。如需技术支持、咨询或建议，请通过电子邮件联系我们：📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com)。

---

## 📄 许可与版权

设计与开发：**© Osama Salsa**。  
本仓库托管官方编译的发行版 APK、多语言文档、更新日志、屏幕截图以及经验证的 OTA 更新清单（`version.json`）。

<div align="center">
  <sub>用 ❤️ 打造，为全球用户提供干净、快速、无广告的启动器体验。</sub>
</div>
