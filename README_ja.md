[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | [Türkçe](README_tr.md) | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | **日本語** | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![ホーム画面](docs/screenshots/home_ja.jpg)

![使用モードの選択 - テレビまたはモバイル](docs/screenshots/mode_selection.png)

**Jetpack Compose で構築された、モダンでカスタマイズ可能な高速・広告なしの Android TV＆モバイル向けランチャー兼メディアセンター。**  
*アプリ、ライブ IPTV、エンタメポータル、情報ダッシュボードをひとつにまとめたオールインワン TV＆モバイルハブ。*

✅ **Android 8.0+ 対応（Android TV、Google TV、TV Box、スマートフォン・タブレット）**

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

## 🚀 主な統合モジュール

現在のスマート TV ランチャーの多くはプロモーションバナーや自動動画プレビュー、広告枠で混雑しています。**Salsa TV Launcher** はランチャー自体に広告がなく、分析・トラッキング SDK も一切含まない軽量なハブです：

1. **📺 統合 IPTV＆お気に入り行**: 複数の M3U / `XMLTV EPG` に対応し、ホームからワンクリック再生、数字キー `0–9` 選局、エラー自動復旧（`次のチャンネル` + 15秒自動リトライ）、空の IPTV カードでの **3回 `OK` ギフト解除** を備えています。
2. **🎥 ローカライズ済み YouTube TV**: TV モード・モバイルモード両対応の Leanback 体験（`YouTube TV`）。H.264 / `SurfaceView` の安定再生、モバイル用スマート半透明フローティング **D-Pad＋戻る**（再生中は自動非表示、下部15%は広告スキップ用に解放）、21言語での動的表示名に対応。
3. **📥 ダウンローダー (`Downloader`)**: 21言語対応の高速 APK・ファイルダウンローダー。ワンクリックインストールと `Downloads` 保存に対応。
4. **🛒 ライブストア (`Store`)**: APK 内に固定リストを持たない動的オンラインカタログ。**Web ブラウザ**、**SNS**、プレーヤー、ツールなど 9 カテゴリーを搭載。
5. **🕹️ 4つのインスタントゲームポータル**: 仮想マウス対応の HTML5 ゲーム（**CrazyGames**、**Poki**、**Playhop**、**EasyGames** `easy-games.io`）と、高解像度アイコン自動取得＆入力欄での自動 IME キーボード表示を備えた Web ブックマーク（**TechnoBaldy**、**YouTube Kids TV**、**Google**、カスタムサイト）。
6. **🛡️ システム全体の AdGuard DNS シールド**: ローカル VPN DNS フィルターにより **広告・トラッカーブロック** または **PIN 保護のファミリーモード** を提供 *（外部サイトや YouTube、ゲームポータル内の第三者広告は表示される場合があります）*。
7. **🎙️ ユニバーサル音声＆あいまい検索 (`🎤`)**: 21言語・タイポ許容でインストール済みアプリ、IPTV チャンネル、ストア、Web/YouTube を同時に検索。

---

## 🆕 新機能（最新リリース）

### バージョン 5.30
* 🎥 **モバイルモードの YouTube TV＆スマートフローティング D-Pad**：モバイルモードでも **YouTube TV** インターフェースを開き、右下に半透明の **D-Pad＋戻る** パッドを表示。動画や広告の再生開始と同時に自動非表示となり、画面上部タップで10秒間再表示、さらに画面下部15%は **広告をスキップ（Skip Ad）** を直接タップできるよう常に解放されます。
* 🛡️ **権限不要フォトピッカー＆コンパクトビルド（5.19 MB）**：広範な `READ_MEDIA_*` 権限を廃止して Android 標準の権限不要 **Photo Picker** と **SAF** に完全移行し、RTL 矢印アイコンを修正したクリーンな 5.19 MB コンパクト APK を構築しました。

### バージョン 5.27
* 📱 **統一されたモバイルアイコンと縦画面 2×2 情報カード**：モバイルモード有効時はすべてのアイコンが長方形のTVバナーなしのモバイルアイコンで表示され、縦画面の情報カードは最初の4項目を2行（各行2つ）でアイコンと重ならずに表示します。
* 🎛️ **縦画面 Live 設定の単一ウィンドウ表示とコントロールセンター改善**：縦画面で Live 設定のサブウィンドウを開くとメインウィンドウを自動的に隠して重なりを防ぎ、Bluetoothパネルの縦並び配置と設定タブのハイライト表示も修正しました。

### バージョン 5.26
* 📱 **縦向きモバイル用の常時表示ボトムドック**: 縦画面ではクイックアクセスドックがシステムバー上の下部に固定されたすりガラス調の水平バーになり、長押しドラッグで並べ替えられます。
* 📐 **縦画面対応＆モバイル設定の整理**: **設定**（下部ナビゲーションバー）、**天気**、**経済**、**スポーツハブ**、**ニュース** を縦画面に最適化し、**1行あたりのアプリ数** を **モバイル設定** 内に移動しました。

> 📜 **v3.1 から v5.30** までの全変更履歴は **[CHANGELOG.md](CHANGELOG.md)** および **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)** をご覧ください。

---

## 🏠 ホーム画面・カスタマイズ・モバイルモード

* **クリーンなホーム画面 (Clean Home Screen)**: 下部の編集ボタンを廃したすっきりしたグリッド（TV では **`OK` 長押し**、モバイルモードでは **ドラッグ** で並べ替え）、控えめなカーソル、`240dp` スクロールで自動縮小するスマート時計を採用。
* **完全フラット＆シャドウレスデザイン**: すべての画面・カード・ボタンにドロップシャドウのない鮮明なフォーカス枠を採用。
* **レイアウト・ガラス質感・カラー設定**: 上部バー（**コントロールセンター**、**設定直行**、**両方表示**）、上部ラベル表示（初期非表示）、**アプリ開始位置**（6段階、初期値 `450`）、**3〜7個/行**、透明度（10%–100%）、**Material You**、**8種のプロフィール別カラー**、**Live UI HUD** を搭載。
* **21言語対応の時計・日付・挨拶**: 専用フォント（**Cairo**、**Playpen Sans Arabic** / **Comic Relief**）、`12時間/24時間` 表示（秒表示・3サイズ）、9種類の日付形式、カスタム挨拶に対応。
* **モバイルモード＆クイックアクセスドック**: Android スマホ・タブレットにも対応し、横向きスワイプドック（縦向き固定ボトムドック）、枠なしアイコン、タッチ並べ替えを利用可能。

---

## ⚡ パフォーマンス＆軽量設計

* **並列アイコン事前読み込み**: 起動時にマルチコア CPU でアプリアイコンやバナーを並列デコードし、待ち時間なく表示します。
* **GPU アクセラレーション 60fps 遷移**: `graphicsLayer`（110ms）と軽量な放射状グラデーションにより、エントリークラスの TV Box でも滑らかに動作。
* **コンパクトな APK（約 5.2 MB）**: R8 コード縮小と WebP 最適化により、広告やトラッキング SDK なしで軽量化を実現。

---

## 🌙 インテリジェント・スクリーンセーバー

* **システムへの引き継ぎ（`無効`）**: `FLAG_KEEP_SCREEN_ON` を解除し、Android TV 標準のスクリーンセーバーが正常に起動するようにします。
* **内蔵アンビエントスリープ（`有効`）**: デフォルト **10分**（`2 / 5 / 10 / 15 / 30` 分）で **ライブプレビュー** と 5つのモードを搭載：
  * **時計モード（8テーマ）**: クラシックミニマル、**エメラルドオーロラ反射**、**テックアクティビティリング**（RAM/ストレージ/CPU）、**ロイヤルゴールドクロノグラフ**、および **4種のキッズ Kawaii アラーム**。
  * **4K 壁紙＆情報**: 45° グラデーション付きの 4K 背景または動的オーロラ（9パレット）に時刻・日付・挨拶を表示。
  * **シネマティック動画＆ローカル USB（`m.youtube.com` / `Media3`）**: 5つのプリセット動画、多言語タイトル付きカスタム YouTube URL、または SAF 経由の端末/USB 動画。
  * **フォトスライドショー (`Slideshow`)**: 端末/USB フォルダ、選択写真、4K コレクションを **Ken Burns / 緩やかなズーム / 静止**、6種トランジション、7種パーティクル（雪・ホタル・雨・紅葉・桜・星・ボケ）、BGM/MP3、夜間減光付きで再生。
  * **情報ダッシュボード＆ブロードキャストテキスト（12テーマ）**: 天気・ニュース・経済・スポーツの自動ローテーション、または **音声読み上げ（TTS）**＆BGM 付きの12種類のアニメーションテキスト表示。

---

## 🔒 プロフィール・キッズモード・プライバシー

* **ユーザー別の完全分離**: アクセントカラー、壁紙、スクリーンセーバー、言語、IPTV リスト＆お気に入り、天気都市/単位、スポーツお気に入り、**アプリ・ゲーム・Web・IPTV・設定・Live UI** の **許可 / PIN ロック / 非表示** を個別に管理。
* **PIN 必須のキッズモード（`4テーマ`）**: **レインボーユニコーン**、**マジックガーデン**、**スペースエクスプローラー**、**ディノジャングル**（GitHub 配信 `1920×1080`）、**ダブルタップ（`2×`）誤操作防止**、効果音、**ファミリー保護 DNS** 固定を搭載。
* **暗号化 PIN＆管理者 `Master PIN`**: 初期 PIN（`1234`）を廃止し2回入力確認制を採用。プロフィール入室ロック、パスワード付き JSON バックアップ/復元、**`Main` プロフィールによる `Master PIN` 復旧** に対応。
* **アプリ容量マネージャー＆10種のシステムショートカット**: 容量順（`MB`）一覧と直接アンインストールに加え、Wi-Fi、イーサネット、ディスプレイ、サウンド、日付時刻、開発者オプション、システム設定、アプリ情報、**Launcher Manager（ローカル ADB）** へ素早くアクセス。

> ⚠️ **キッズ / ファミリー保護モードに関する重要なご注意**: ランチャー内でのファミリー保護解除は4桁の PIN で保護されています。ただし、**Salsa TV Launcher** を **デフォルトのホームアプリ** に設定し、**システム設定**（および他のランチャーやブラウザ）も PIN ロックしない限り、**ランチャー単体ではお子様が他のアプリやシステムの `ホーム` ボタンから抜けることを防げません**。

---

## 🌐 4つの統合ライブダッシュボード

上部バーまたはスクリーンセーバーからすぐに利用可能：
* **🌤️ ライブ天気**: 3段階スクロール（アニメーション背景、7日間予報、時間別詳細）、都市検索、GPS 自動検出（`°C` / `°F`）。
* **📰 ライブニュースセンター**: 21言語・5カテゴリーのフルカード記事表示と **音声ニュースリーダー（TTS）**。
* **💹 経済ダッシュボード**: 主要市場指数、為替レート、経済指標をリアルタイム表示。
* **🏆 9種目ライブスポーツハブ (365Scores)**: **サッカー**、**バスケットボール**、**テニス**、**ハンドボール**、**バレーボール**、**アメリカンフットボール**、**アイスホッケー**、**野球**、**ラグビー** の **主要9競技** についてライブスコア、勝率予測、順位表、トップ選手、ニュース、動的背景を提供。

---

## 🛡️ セキュリティと権限の透明性

Salsa TV Launcher は **分析・トラッキング SDK を一切含まず**、端末内のプライバシーを重視しています：
* **HTTPS デフォルト（`network_security_config.xml`）**: 非暗号化 HTTP 通信を原則無効化（`cleartextTrafficPermitted="false"`）し、レガシーサービス向けの最小限の例外のみ許可。
* **WebView セーフブラウジング**: すべての WebView で Google Safe Browsing を有効化（`EnableSafeBrowsing=true`、`MetricsOptOut=true`）。
* **検証済み OTA 自動更新**: `AppUpdateManager` が `version.json` の **SHA-256 ハッシュ**、**パッケージ名**、**APK 署名証明書** を検証してから更新を起動。
* **広範なストレージ／メディア権限不要（`MANAGE_EXTERNAL_STORAGE`・`READ_MEDIA_*` なし）**: Android 標準の権限不要 **Photo Picker** と **SAF** ピッカー、およびアプリ専用ダウンロード領域（Android 10+ では `MediaStore` 経由で `Downloads` へ保存）を使用。

| 権限 | 必要な理由 |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | IPTV ストリーミング、天気/ニュース/経済/スポーツの取得、ストア、GitHub OTA 更新に使用。 |
| `ACCESS_COARSE_LOCATION` | ローカル天気用の任意の概算位置情報（都市レベル、精密な GPS 追跡なし）。 |
| `RECORD_AUDIO` | 任意；**音声検索（`🎤`）** を起動した時のみ使用。 |
| `REQUEST_INSTALL_PACKAGES` | **Downloader**、**Store**、**OTA アップデータ** から APK をインストールする時のみ使用。 |
| `REQUEST_DELETE_PACKAGES` | **アプリ容量マネージャー** から **アンインストール** を選択した時のみ使用。 |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | ローカル **AdGuard DNS / ファミリー保護シールド** を有効にした時のみ DNS をローカルルーティングするために使用。 |
| `RECEIVE_BOOT_COMPLETED` | 端末起動時にランチャーおよび任意の DNS シールドを自動復元。 |

---

## 📱 スクリーンショット

<div align="center">

| ホーム画面＆アンビエント発光 | 4K 壁紙＆カスタム写真 |
| :---: | :---: |
| ![ホーム画面](docs/screenshots/home_screen.png) | ![壁紙](docs/screenshots/wallpaper_grid.png) |

| 統合 IPTV プレーヤー | ストア (`Store`) |
| :---: | :---: |
| ![IPTV プレーヤー](docs/screenshots/iptv_player.png) | ![ストア](docs/screenshots/store_screen.png) |

| ゲームポータル | ダウンローダー (`Downloader`) |
| :---: | :---: |
| ![ゲームポータル](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| 設定＆TV ショートカット | スクリーンセーバーモード |
| :---: | :---: |
| ![設定＆TV ショートカット](docs/screenshots/settings_screen.png) | ![スクリーンセーバー](docs/screenshots/screensaver_modes.jpg) |

| ニュースセンター | ライブスポーツハブ |
| :---: | :---: |
| ![ニュースセンター](docs/screenshots/news_center.png) | ![ライブスポーツハブ](docs/screenshots/sports_hub.png) |

| 経済ダッシュボード | ライブ天気 |
| :---: | :---: |
| ![経済ダッシュボード](docs/screenshots/economic_dashboard.png) | ![ライブ天気](docs/screenshots/weather_screen.png) |

| ユニバーサル＆音声検索 |
| :---: |
| ![ユニバーサル＆音声検索](docs/screenshots/voice_search.png) |

| 使用モードの選択（テレビ / モバイル） |
| :---: |
| ![使用モードの選択（テレビ / モバイル）](docs/screenshots/mode_selection.png) |

| モバイルモード設定 | モバイルモードのランチャー |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="モバイルモード設定" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="モバイルモードのランチャー" /> |

</div>

---

## 📥 APK のダウンロードとインストール

> ℹ️ **プラットフォームに関する注記**: Salsa TV Launcher は **Android TV、Google TV、TV Box**（D-Pad リモコン操作）でネイティブ動作し、内蔵の **モバイルモード**（タッチドラッグ並べ替え、縦/横/自動回転、枠なしアプリアイコン、縦画面下部固定ドック／横画面サイドドック）により **Android スマートフォンおよびタブレット** にも対応しています。ローカル ADB `Launcher Manager` やリモコンショートカットは TV 向け機能であり、スマートフォンでは標準の Android ホーム設定からデフォルトランチャーを設定します。

### 方法 1：APK を直接ダウンロード
最新のリリース版 APK を Android TV またはモバイル端末に直接ダウンロードできます：

👉 **[最新の Salsa TV Launcher APK をダウンロード](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **外部 Downloader 短縮リンク（AFTVnews コード `8829018`）**: **[https://aftv.news/8829018](https://aftv.news/8829018)** *（外部の第三者 URL 短縮サービス）*

### 方法 2：ADB 経由でインストール
```bash
# Android TV の IP アドレスに接続
adb connect <お使いのTVのIPアドレス>:5555

# APK をインストール
adb install -r salsa-tv-launcher.apk
```

### 方法 3：デフォルトランチャーに設定（ローカル ADB 版 `Launcher Manager`）
1. **設定 > システム＆TV ショートカット** から **Launcher Manager** を開きます（スマートフォンでは Android のホームアプリ設定を使用）。
2. TV 画面の 3 ステップウィザードに従い、**開発者向けオプションとネットワークデバッグ** を有効にして **接続** → **HOME に設定** を選択してください（安全警告およびワンクリック復元機能付き）。

---

## 🎮 リモコンショートカット

| リモコンキー | 動作 |
| :--- | :--- |
| **十字キー (D-Pad)** | アプリ、チャンネル、設定を高速移動。 |
| **OK / 中央キー** | 選択したアプリを起動または IPTV チャンネルを再生。 |
| **OK 長押し** | アプリ・チャンネル管理メニュー（並べ替え、PIN ロック、非表示、ゲーム分類、情報/アンインストール）。 |
| **数字キー (`0–9`)** | **クイック選局**: ホーム、チャンネル一覧、プレーヤー上でチャンネル番号を直接入力（`OK` で確定、`戻る` で訂正）。 |
| **メニュー (`☰` 三本線)** | 画面連動：ホームでは **設定**、IPTV では **IPTV 設定**（`INFO`/`GUIDE` で OSD 表示）、Web/ゲームでは **仮想マウス** を切り替え。 |
| **音声 / アシスタント (`🎤`)** | ユニバーサル音声検索を開きます。 |
| **設定キー** | 上部バー設定に応じてクイックコントロールセンターまたは設定を開きます。 |
| **戻るボタン** | 前の画面に戻るか、システムへ抜けずにホーム画面へ安全に留まります。 |
| **ダブルタップ (`Double-tap • 2×`)** | **キッズモード保護**: 設定、メニュー (`☰`)、プロフィール、IPTV、または `OK` 長押しの1回目は2秒間ヒントを表示し、2回目で PIN 画面を開きます。 |

---

## 🛠️ 技術スタック

* **言語**: [Kotlin](https://kotlinlang.org/)
* **UI フレームワーク**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **アーキテクチャ**: MVVM + Coroutines & StateFlow
* **画像読み込み**: [Coil](https://coil-kt.github.io/coil/)
* **メディア再生**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 サポートとお問い合わせ

Salsa TV Launcher は無料で便利なツールです。サポート、ご質問、ご提案については 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com) までご連絡ください。

---

## 📄 ライセンスと著作権

設計・開発：**© Osama Salsa**  
このリポジトリでは、公式ビルド済み APK、多言語ドキュメント、更新履歴、スクリーンショット、および検証済み OTA 更新マニフェスト（`version.json`）を提供しています。

<div align="center">
  <sub>世界中のユーザーにクリーンで高速、広告のないランチャー体験をお届けするために ❤️ を込めて制作。</sub>
</div>
