[English](README.md) | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | **中文** | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa – 电视启动器 (v6.15)

**专为 Android TV 打造的无广告桌面与启动器，集成 IPTV 播放器、媒体中心及 Google TV 支持。同样适用于 Android 手机与平板电脑。**

基于 Kotlin 和 Jetpack Compose 构建。兼容 Android 8.0+（Android TV、Google TV、电视盒子、手机与平板电脑）。

![Android TV 上的 Salsa 电视启动器主屏幕](docs/screenshots/home_zh.jpg)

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

## 主要功能

大多数智能电视的主屏幕充斥着广告横幅、自动播放视频和赞助商推荐栏。Salsa TV Launcher 是一款完全无广告的启动器：不展示任何自身广告，不包含任何追踪或分析 SDK。它将日常的电视和移动工具整合到一个轻量、飞速的中心中。

1. **支持收藏夹的 IPTV 播放器**: 支持多 M3U 播放列表和 XMLTV EPG 电子节目指南，主屏一键添加收藏，0–9 数字键快速切台，智能错误恢复（自动切至下一频道并在 15 秒内自动重试）。在空白 IPTV 卡片上按三次 OK 键可解锁隐藏彩蛋。
2. **YouTube TV（电视与手机双模式）**: 在电视和手机模式下均提供完整的 YouTube TV Leanback 体验，具备 SurfaceView 和 H.264 解码稳定性、半透明悬浮层以及 33 种语言的标题标识。在手机模式下，右下角的半透明方向键和返回键会在播放时自动隐藏，为跳过广告按钮和播放控制留出底部 15% 屏幕空间。
3. **极速下载器（Downloader）**: 快速下载 APK 和通用文件，完整本地化支持 33 种语言，支持一键安装 APK 并自动保存至“下载”文件夹。
4. **实时应用商店（Live Store）**: 无硬编码固定列表的在线应用目录。涵盖 9 大类别的网络浏览器、社交平台、媒体播放器和实用工具。
5. **四大游戏门户与网页书签**: 在 CrazyGames、Poki、Playhop 和 EasyGames（easy-games.io）上畅玩支持虚拟鼠标的 HTML5 网页游戏。网页书签包含 TechnoBaldy、YouTube Kids TV、Google 以及自定义网站，支持高清图标自动抓取并在输入框自动弹出键盘。
6. **AdGuard DNS 安全防护盾**: 基于本地 VPN 的 DNS 过滤，提供两种模式：广告与追踪拦截，以及受 PIN 码保护的家庭模式。（外部网站、YouTube 及游戏门户可能仍会展示其自身的第三方广告）。
7. **语音搜索与智能模糊搜索**: 同时跨 33 种语言搜索已安装应用、IPTV 频道、商店条目以及网页和 YouTube 查询，具备强大的拼写容错能力。
8. **通知、提醒与 Google 日历中心**：从顶部栏铃铛图标直接打开，可浏览**整月视图**、**全天视图（24小时）**和**即将到来的提醒**。创建或编辑日程时可选择**关联闹钟**或**仅作为日程**，为每个用户配置文件独立同步 Google 日历（设备日历或私有 `.ics` 订阅），自动按国家添加 Google 宗教及法定节假日，并支持在不删除的情况下隐藏条目。

> 查看从 v3.1 到 v6.15 的完整版本历史，请参阅 [CHANGELOG.md](CHANGELOG.md) 和 [GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)。

### v6.15 更新内容

最新稳定版本：**v6.15**（Build 90 • 精简 APK `8.17 MB` • 已通过 SHA-256 校验）

* **手机底部栏拖拽排序、GitHub 壁纸库与 Inputs (v6.15)**：在手机模式下长按底部栏图标并直接用手指拖动即可重新排序，**不弹出任何菜单**（按账户保存、支持 RTL/LTR）；全部 **202 张壁纸**连同缩略图及幻灯片标题/作者信息迁至 GitHub；放大手机图标并支持双行标题与新图标；新增标准 Android TV 图标的浮动 **Inputs** 菜单及基督教 4K 壁纸分类。
* **Live UI 修复与遥控器即时响应 (v6.11)**：修复了 Live UI Settings 内的方向键响应，移除了重复的极光循环动画，防止儿童模式误关闭，并在退出时释放焦点，使方向键立即恢复可用。
* **全应用遥控器焦点恢复 (v6.09 & v6.11)**：从设置、天气、财经、体育、新闻、提醒、网络、IPTV、搜索、账户或 Live UI 返回首页时，焦点自动回到原图标；改用无 `PopupWindow` 的内置悬浮提示，并修复 IPTV 播放器与闹钟界面的按键响应顺序。
* **精简顶部菜单标签与 Cairo 字体 (v6.11)**：在全部 **33 种语言**中缩短顶部菜单名称，紧贴图标正下方显示，并为阿拉伯语标签启用 **Cairo** 字体。
* **首次安装向导升级 (v6.08–v6.11)**：采用主界面动态背景并调暗 **50%**，半透明窗口与控件可见度为 **80%**（`alpha = 0.80f`），内置折叠式语言选择器、按需显示的横屏 Launcher Manager 和双栏收藏频道选择器。
* **4K 幻灯片背景、RSS 管理与自动同步 (v6.08–v6.10)**：新增每 15 分钟轮换的 4K 幻灯片背景与柔和交叉淡入，默认壁纸可见度 **80%**、无边框黑色卡片（`0dp`、`50%`）、**RSS/Atom 新闻源管理器**、财经 `12H` K 线、Google 日历 15 分钟自动同步、内置离线启动音效及 Play Protect 安全加固。

---

## 主屏幕与个性化定制

* **清爽极简主屏**: 底部网格没有任何杂乱的编辑按钮。在电视上长按 OK 键，或在手机模式下触摸拖动即可重新排列应用。电视光标优雅自动隐藏，中央大时钟在滚动超过 240dp 后自动缩小为紧凑的顶栏。
* **纯粹扁平化视觉设计**: 所有屏幕、卡片、对话框和按钮均采用纯扁平边缘和聚焦框，绝无任何投影或模糊发光杂乱效果。
* **布局、毛玻璃与色彩控制**: 自选顶栏图标（控制中心、直达设置或两者兼备），可自由显示或隐藏顶部菜单文字标签（默认隐藏）。设置应用起始位置（6 档调节，默认 450），每行 3 至 7 个图标，毛玻璃不透明度 10% 至 100%。此外还支持 Material You 动态色彩、每用户专属的 8 种主题色调以及主屏 Live UI 实时调控栏。
* **多语言时钟、日期与问候语**: 界面与字体全面支持 33 种语言。12 小时制或 24 小时制时钟，可选显示秒数及 3 种字号大小。支持美式或国际日期格式及区域月份命名。问候语可自定义或随小时动态展示诗意短句。
* **手机模式与快速访问栏**: 除电视外，专为 Android 手机和平板电脑量身打造。横屏时滑动呼出垂直快捷栏，竖屏时使用固定底部栏。侧载应用与手机原生应用均以无边框图标展示，支持触控拖曳排序。
* **实时滚动资讯栏（可选）**: 默认关闭且在儿童模式下隐藏。在 Live UI 设置中开启后，将在主屏底部展示贯穿全屏的平滑走字栏。按序轮播彩色突发新闻、财经数据（股指、4 种外币汇率、带红绿涨跌箭头的 4 种加密货币/贵金属、带国旗的财经日历）、体育（足球头条及各联赛最近 3 场比赛与队标）以及天气（天气概况与 5 天迷你图标预报）。完全不影响遥控器或触控操作。

---

## 极致性能与效率

* **多核并行极速预加载**: 启动时利用多核处理器并行解码应用包、图标和横幅，确保开机与启动始终秒级响应。
* **60 帧丝滑顺畅动画**: 基于 graphicsLayer 的硬件加速聚焦动效仅耗时 110ms，轻量级径向渐变即使在低配电视盒上也能保持极致丝滑的滚动体验。
* **精巧安装包（仅约 ~8.17 MB）**: 经过 R8 代码缩减、WebP 横幅深度压缩并彻底清理未引用资源，安装包轻巧玲珑。后台绝无任何跟踪或数据收集任务运行。

---

## 屏保与环境休眠模式

* **交由系统托管（关闭内建）**: 释放 FLAG_KEEP_SCREEN_ON 屏幕常亮锁，让 Android TV 系统屏保或第三方环境应用接管屏幕。
* **内建环境休眠（开启）**: 默认超时为 10 分钟，支持 2、5、10、15、30 分钟调节及即时预览。提供五种模式：
  * **时钟模式（8 种精美主题）**: 极简经典、翡翠极光倒影（镜像时钟与天气表盘）、科技动态圆环（内存、存储和 CPU 运行状态）、皇家金典精密计时码表（灵动指针、副表盘与王冠水印），以及 4 款与儿童模式壁纸完美契合的萌系闹钟主题。
  * **4K 壁纸与资讯**: 45度角优雅渐变，伴随优雅时钟、日期与问候语展示 4K 大自然风光或极光壁纸（9 款极光画卷）。
  * **影院级动态视频与本地 USB 播放（m.youtube.com 与 Media3）**: 5 款环境预设视频，支持自定义 YouTube 链接/ID，以应用语言缓存官方 YouTube 视频标题，并通过存储访问框架（SAF）播放本地或 USB 存储中的视频文件。
  * **精美照片幻灯片**: 轮播本地存储或 USB 自选相册、精选照片或 4K 图集。运动效果支持 Ken Burns 电影镜头、轻柔缩放和静态展示。包含 6 种转场动画、7 种粒子飘落特效（飞雪、萤火虫、细雨、落叶、樱花、星光、光斑）、背景音乐或本地 MP3 播放以及夜间柔和调光。
  * **智能仪表盘与动态文本走字（12 种主题）**: 自动轮播天气、新闻、财经和体育仪表盘，或展示 12 款带 TTS 语音播报与舒缓音乐的动态文本背景（极光丝绸、80年代合成波、宇宙轨道、皇家蔓藤纹、音频均衡器、水晶棱镜及 6 款经典样式）。

---

## 多用户配置、儿童模式与隐私安全

* **多用户独立档案**: 每位用户拥有独立的主题色彩、壁纸、屏保、语言、IPTV 播放列表与个人收藏、天气城市与温标、关注体育球队。各个配置档案还可单独设定应用、游戏、网页、IPTV、设置和 Live UI 的访问权限（开放、PIN 码加锁或完全隐藏）。
* **强制 PIN 码儿童安全模式**: 提供彩虹独角兽、魔法花园、太空探险家和恐龙森林 4 款趣味主题（来自 GitHub 的 1920×1080 官方主题）。双击确认系统（2×）有效防止误触受限按钮，伴有欢快音效，并自动将 AdGuard DNS 锁定为家庭安全防护。
* **PIN 码与管理员找回**: 无默认 PIN 码（旧版默认 1234 已彻底移除）。创建时需二次确认输入。可选功能包括进入档案锁、加密 JSON 备份与还原（支持密码保护或排除 PIN 码），并在主管理员档案中设置找回用超级 PIN 码。
* **应用存储管理器与 10 项系统快捷方式**: 按 APK 大小（MB）直观排列用户已装应用，一键卸载闲置软件。并可直接跳转 Wi-Fi、以太网、显示、声音、日期时间、开发者选项、系统设置、应用详情、存储管理以及基于本地 ADB 的 Launcher Manager 桌面管理器。

> **关于儿童模式与家庭保护的重要说明**: 在启动器内退出家庭保护模式需要输入 4 位数字 PIN 码。然而，启动器本身无法阻止儿童通过其他已装应用或遥控器上的主页键切出。若要实现严密防护，请将 Salsa TV Launcher 设置为系统的默认桌面，并使用应用锁 PIN 码锁定系统设置（以及其他浏览器或启动器）。

---

## 全功能集成实时仪表盘

可从主屏顶栏或屏保中直接打开以下全屏仪表盘：

* **实时天气看板**: 以动态天空开始的 4 阶段横向画卷，向上滑动展开多维度预报卡片。支持竖屏展示、7 天趋势预报、逐小时数据、城市直接搜索与 GPS 自动定位，摄氏度与华氏度一键切换。
* **实时新闻资讯中心**: 精选 33 种语言的 5 大专题全卡片杂志版面，支持可选的文本语音朗读（TTS）。
* **财经与全球市场仪表盘**: 实时全球股指、主流汇率走势与核心金融指标，在大屏电视上清晰易读。
* **9 项主流运动实时体育中心（365Scores）**: 涵盖足球、篮球、网球、手球、排球、美式橄榄球、冰球、棒球和橄榄球的即时比分、胜率走势、积分榜、射手榜、新闻头条以及动态球场专属背景。
* **通知与 Google 日历**：顶部栏直达的月视图、24小时日视图与提醒计划中心，支持闹钟关联、分配置文件同步 Google 日历、自动节假日以及不删除隐藏。

---

## 安全性与系统权限

Salsa 电视启动器不含任何数据统计或追踪插件，在设备本地恪守严苛的安全性标准：

* **全站默认 HTTPS 安全传输** (`network_security_config.xml`): 全局禁用不安全的明文 HTTP 通信（cleartextTrafficPermitted="false"），仅在某些特定的老旧流媒体协议必需时保留极少数严格受控的白名单例外。
* **WebView 增强安全浏览**: 内嵌浏览器开启 Google Safe Browsing 安全浏览防护（EnableSafeBrowsing=true），并主动关闭遥测数据上报（MetricsOptOut=true）。
* **数字签名验证 OTA 在线更新**: AppUpdateManager 自动校验 version.json 与 GitHub Releases 发布。在安装任何升级前，严格对比 SHA-256 哈希值、包名及 APK 签名证书指纹。
* **严控权限，不索取宽泛存储权限**: 绝不索取 MANAGE_EXTERNAL_STORAGE 或 READ_MEDIA_* 敏感宽泛权限。壁纸、幻灯片、音视频均通过 Android 原生免权限照片选择器及存储访问框架（SAF）读取。在 Android 10+ 上通过 MediaStore 将文件规范保存至“下载”目录。

| 权限名称 | 申请原因与用途 |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | 用于播放 IPTV 频道流、加载天气/新闻/财经/体育资讯、应用商店目录拉取以及从 GitHub 获取 OTA 升级。 |
| `ACCESS_COARSE_LOCATION` | 获取城市大致位置以提供精准的本地天气组件与预报看板（可选）。绝不进行持续的高精度 GPS 后台追踪。 |
| `RECORD_AUDIO` | 可选权限。仅在您主动唤起语音搜索功能，通过语音查找应用、IPTV 频道或网页内容时使用。 |
| `REQUEST_INSTALL_PACKAGES` | 仅在您明确通过 Downloader、应用商店或自动更新组件主动下载并点击安装 APK 时调用。 |
| `REQUEST_DELETE_PACKAGES` | 仅在您于存储管理器或应用管理中主动点击卸载应用时调用系统卸载提示。 |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | 仅在您主动启用本地 AdGuard DNS / 家庭保护盾时调用，用于在设备本地将 DNS 请求安全分流至 AdGuard DNS，无任何外部服务器中转。 |
| `RECEIVE_BOOT_COMPLETED` | 开机自动加载启动器，并在设备重启后自动恢复您选择的 DNS 保护盾服务。 |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `VIBRATE` | 可选。仅在为日历日程关联提醒闹钟时用于准时响铃通知。 |
| `READ_CALENDAR` & `WRITE_CALENDAR` | 可选。仅在用户配置文件绑定其 Android Google 日历账户时用于同步或添加日程。 |

---

## 精美实机截图

<div align="center">

| 主屏幕与环境流光 | 4K 壁纸与自定义照片 |
| :---: | :---: |
| ![带环境流光效果的 Salsa 电视启动器主屏幕](docs/screenshots/home_screen.png) | ![Salsa 电视启动器 4K 壁纸画廊](docs/screenshots/wallpaper_grid.png) |

| 集成 IPTV 播放器 | 应用商店 |
| :---: | :---: |
| ![Salsa 电视启动器内置 IPTV 播放器](docs/screenshots/iptv_player.png) | ![Salsa 电视启动器应用商店界面](docs/screenshots/store_screen.png) |

| 游戏门户 | 极速下载器（Downloader） |
| :---: | :---: |
| ![Salsa 电视启动器网页游戏门户](docs/screenshots/gaming_portals.png) | ![Salsa 电视启动器下载器界面](docs/screenshots/mini_downloader.png) |

| 设置与电视快捷方式 | 环境休眠屏保 |
| :---: | :---: |
| ![设置中心与电视快捷方式](docs/screenshots/settings_screen.png) | ![环境休眠屏保多种模式展示](docs/screenshots/screensaver_modes.jpg) |

| 实时新闻中心 | 实时体育中心 |
| :---: | :---: |
| ![Salsa 电视启动器实时新闻中心](docs/screenshots/news_center.png) | ![Android TV 实时体育中心](docs/screenshots/sports_hub.png) |

| 全球财经仪表盘 | 实时天气看板 |
| :---: | :---: |
| ![Android TV 全球财经仪表盘](docs/screenshots/economic_dashboard.png) | ![Android TV 实时天气大屏看板](docs/screenshots/weather_screen.png) |

| 语音搜索与全局搜索 |
| :---: |
| ![Salsa 电视启动器全局与语音搜索](docs/screenshots/voice_search.png) |

| 底部实时走字栏 |
| :---: |
| ![主屏底部全宽实时滚动资讯栏](docs/screenshots/home_news_ticker.png) |

| 手机模式设置 | 手机模式主界面 |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Salsa 电视启动器手机模式设置" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="在手机上以移动模式运行的 Salsa 电视启动器" /> |

</div>

---

## 安装与部署

> **平台适配说明**: Salsa 电视启动器原生运行于 Android TV、Google TV 及各类电视盒子上，对遥控器方向键提供完美支持。同时，它通过专属的“手机模式”深度适配 Android 手机和平板电脑，提供触控拖拽排序、横屏/竖屏/自动旋转自适应、无边框手机应用图标以及固定底栏或滑动快捷栏。部分专属电视工具（如基于本地 ADB 的 Launcher Manager 桌面管理器与遥控快捷键）专为大屏电视优化。在手机和平板上，只需在系统的“默认应用”设置中将 Salsa 设为默认桌面即可。

### 方式一：直接下载安装包（APK）

下载最新的 APK 文件至您的 Android TV、电视盒子或移动设备:

👉 **[下载 Salsa 电视启动器最新正式版 APK](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Downloader 电视下载短码（AFTVnews 代码 8829018）**: [https://aftv.news/8829018](https://aftv.news/8829018) *(Downloader 外部直连短链)*

**SHA-256 校验和 (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### 方式二：通过电脑 ADB 命令无线安装

```bash
# 连接到您的 Android TV 局域网 IP 地址
adb connect <YOUR_TV_IP_ADDRESS>:5555

# 安装 APK 安装包
adb install -r salsa-tv-launcher.apk
```

### 方式三：免电脑设为默认桌面

直接使用启动器内建的本地 ADB 工具 Launcher Manager，无需连接电脑:

1. 在 Salsa 电视启动器中打开“设置 > 系统与电视快捷方式”，选择 Launcher Manager。在手机上，请直接通过 Android 系统设置中的“默认主屏幕应用”进行更改。
2. 跟随电视向导的 3 步轻松搞定：开启开发者选项及网络/USB调试，点击“连接”（在电视弹窗中勾选“始终允许”并确认一次），然后点击“设为主桌面（Set as HOME）”。

在冻结设备原生桌面之前，应用会弹出安全性提示。您可以随时一键无缝还原为系统原厂默认桌面。

---

## 遥控器快捷操作指南

| 遥控器按键 | 功能与交互响应 |
| :--- | :--- |
| **方向键（上下左右）** | 在应用图标、频道列表和设置项目间快速丝滑地平移选框。 |
| **OK 确认键 / 方向键中心** | 打开当前选中的应用程序，或开始播放选中的 IPTV 频道。 |
| **长按 OK 确认键** | 呼出应用或频道管理菜单：自由重排位置、PIN 码加锁、隐藏图标、移动至游戏栏、查看应用详情及卸载。 |
| **数字键（0–9）** | 数字快速切台：在主屏幕、频道抽屉或播放器中直接输入数字跳至对应 IPTV 频道。按 OK 立即确认，按返回键退格修改。 |
| **菜单键（☰）** | 智能上下文响应：在主屏呼出设置菜单，在 IPTV 播放器内呼出播放设置（INFO 或 GUIDE 键呼出界面浮层），在网页与游戏门户中切换虚拟鼠标模式。 |
| **设置快捷键（KEYCODE_SETTINGS）** | 根据您在顶栏的图标配置，呼出快捷控制中心或直接跳转至完整设置界面。 |
| **返回键（Back）** | 返回上一层界面；在主屏幕时停留在当前位置，防止误退出桌面进入系统底层。 |
| **防误触双击机制（2×）** | 儿童模式专属安全防护：初次按设置、菜单、用户配置、IPTV 或长按 OK 时显示持续 2 秒的提示；在 2 秒内再次按下才会弹出 PIN 码输入框。 |

---

## 底层技术栈

* **开发语言**: [Kotlin](https://kotlinlang.org/)
* **UI 架构框架**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **软件设计架构**: MVVM 架构，结合 Coroutines 与 StateFlow 响应式状态流
* **图片加载引擎**: [Coil](https://coil-kt.github.io/coil/)
* **音视频多媒体内核**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 技术支持与联络

Salsa 电视启动器完全免费开源。如需技术支持、咨询疑问或提出功能建议，欢迎随时通过邮件联系开发者： [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## 版权与授权声明

设计与开发：© Osama Salsa。本官方代码仓库托管官方编译发布的 APK 安装包、多语言文档、更新日志、界面截图以及具备数字签名的在线更新元数据（version.json）。

## 常见问题

### Salsa TV Launcher 的最新版本是什么？
最新稳定版是 **v6.15**（Build 90，`8.17 MB`）。

### 如何通过 Downloader 安装？
在 Downloader 中输入代码 **`8829018`**（或 `https://aftv.news/8829018`）即可下载安装 **v6.15**。

### 是否免费、无广告且支持 IPTV？
是的，完全免费、无内置广告或追踪，支持 M3U/XMLTV EPG 和 **33 种语言**。

**关键词**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `downloader-8829018`, `4k-slideshow-wallpaper`, `salsa-tv-launcher`

*无广告 Android TV / Google TV / IPTV 启动器 — 最新版本：v6.15 (8.17 MB).*

---
<div align="center">
  <sub>致力于为全球用户打造纯净、飞速、无广告的卓越电视桌面体验。</sub>
</div>
