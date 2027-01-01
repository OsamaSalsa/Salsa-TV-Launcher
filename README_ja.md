[English](README.md) | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | **日本語** | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa – TVランチャー (v6.15)

**IPTVプレーヤー、メディアセンター、Google TV対応を統合した、Android TV向けの広告なしホーム画面＆ランチャー。Androidスマートフォンおよびタブレットでも動作します。**

KotlinとJetpack Composeで構築。Android 8.0以上（Android TV、Google TV、TVボックス、スマートフォン、タブレット）に対応。

![Android TV上のSalsa TVランチャーのホーム画面](docs/screenshots/home_ja.jpg)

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

## 主な機能

多くのスマートTVのホーム画面は、広告バナー、動画の自動再生、スポンサー枠で煩雑になっています。Salsa TV Launcherは完全に広告なしのランチャーです。自社広告を一切表示せず、追跡や分析のSDKも含みません。TVとモバイルの日常的なツールを、軽量で高速な1つのハブにまとめます。

1. **お気に入り付きIPTVプレーヤー**: マルチM3UプレイリストとXMLTV EPG番組表に対応。ホーム画面からワンクリックでお気に入り登録、0〜9の数字キーによるチャンネル切り替え、スマートなエラー復旧（次のチャンネル＋15秒間の自動再試行）を搭載。空のIPTVカードでOKを3回押すと隠しプレゼントが開きます。
2. **YouTube for TV（TV＆モバイル）**: TVモードとモバイルモードの両方で本格的なYouTube TV Leanback体験を提供。SurfaceViewとH.264による安定動作、半透明オーバーレイ、33言語のタイトル表示に対応。モバイルモードでは再生中に右下の半透明D-Padと戻るオーバーレイが自動で非表示になり、画面下部15%を広告スキップボタンや操作バー用に空けます。
3. **ダウンローダー（Downloader）**: APKや一般的なファイルを高速ダウンロード。33言語に完全ローカライズされ、ワンクリックでのAPKインストールとダウンロードフォルダへの保存に対応しています。
4. **ライブストア（Live Store）**: 固定リストのないオンラインアプリカタログ。9つのカテゴリにわたり、Webブラウザ、ソーシャルメディア、メディアプレーヤー、各種ユーティリティを取り揃えています。
5. **4つのゲームポータルとWebブックマーク**: CrazyGames、Poki、Playhop、EasyGames（easy-games.io）で仮想マウス対応のHTML5ゲームをプレイ。ブックマークにはTechnoBaldy、YouTube Kids TV、Google、カスタムサイトが含まれ、高解像度アイコンの自動取得や入力欄でのキーボード自動起動に対応しています。
6. **AdGuard DNSシールド**: ローカルVPNベースのDNSフィルタリング。「広告＆トラッカーブロック」と「PIN保護されたファミリーモード」の2つのモードを搭載。（外部Webサイト、YouTube、ゲームポータルは独自のサードパーティ広告を表示する場合があります）。
7. **音声検索＆インテリジェントあいまい検索**: インストール済みアプリ、IPTVチャンネル、ストアアイテム、WebやYouTubeの検索クエリを、誤字・脱字に強い検索アルゴリズムで33言語同時に検索します。
8. **通知・リマインダー・Google カレンダーセンター**: トップバーのベルアイコンから開き、**月表示**・**1日表示（24時間）**・**今後のリマインダー**を切り替えられます。**アラーム連動**または**予定のみ**で予定を作成・編集し、プロフィールごとに独立した Google カレンダー（端末カレンダーまたは `.ics` URL）を同期、Google の宗教・国民の祝日を自動追加し、削除せずに非表示にできます。

> v3.1からv6.15までの全変更履歴は [CHANGELOG.md](CHANGELOG.md) および [GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases) をご覧ください。

### v6.15 の新機能

最新安定版：**v6.15**（Build 90 • コンパクト APK `8.17 MB` • SHA-256 検証済み）

* **モバイルドックの並べ替え・GitHub壁紙・Inputs (v6.15)**：モバイルモードの下部ドックアイコンを長押しして指でドラッグし、**メニューを表示せず**直接並べ替え可能（プロフィール別保存・RTL/LTR対応）。全 **202枚** の壁紙をサムネイルとスライドショーのタイトル・作者クレジット付きで GitHub に移行。モバイルアイコンの拡大と2行ラベル・新ロゴ、Android TV アイコンのフローティング **Inputs** メニューとキリスト教 4K カテゴリを追加。
* **Live UI 修正とリモコンの即時応答 (v6.11)**：Live UI Settings の十字キー操作を修正し、重複したオーロラアニメーションを削除、キッズモードでの誤終了を防止し、終了時のフォーカス保持を解除しました。
* **アプリ全体のフォーカス復帰 (v6.09 & v6.11)**：設定、天気、経済、スポーツ、ニュース、通知、ネットワーク、IPTV、検索、プロフィール、Live UI から戻ると元のアイコンにフォーカスが自動復帰。`PopupWindow` なしの軽量ツールチップと IPTV プレーヤー・アラームのキー順修正を実施。
* **短いメニュー名と Cairo フォント (v6.11)**：**33 言語**で上部メニュー名を短縮しアイコン直下に配置、アラビア語ラベルに **Cairo** フォントを適用。
* **セットアップウィザード更新 (v6.08–v6.11)**：動的メイン背景を **50%** 暗くし、半透明ブロックを **80% 表示**（`alpha = 0.80f`）に調整。折りたたみ式言語選択、横向き専用の Launcher Manager 表示、2 列のお気に入りチャンネル選択に対応。
* **4K スライドショー・RSS 管理・自動同期 (v6.08–v6.10)**：15 分ごとに切り替わる 4K スライドショーと滑らかなクロスフェード、背景表示率 **80%**、枠なし黒カード（`0dp`・`50%`）、**RSS/Atom ニュースソース管理**、経済 `12H` ローソク足、Google カレンダー 15 分自動同期、オフライン起動音、Play Protect 対応強化。

---

## ホーム画面とカスタマイズ

* **クリーンなホーム画面**: 下部グリッドには邪魔な編集ボタンがありません。TVではOKボタンの長押し、モバイルモードではドラッグ＆ドロップでアプリを並べ替えます。TVカーソルは目立たない位置に格納され、中央の時計は240dp以上スクロールするとコンパクトなトップバーに自動縮小します。
* **フラットなビジュアルデザイン**: すべての画面、カード、ダイアログ、ボタンで完全なフラットボーダーとフォーカスフレームを採用。ドロップシャドウや不鮮明なグロー効果は一切排除されています。
* **レイアウト・すりガラス・カラーの調整**: トップバーのアイコン（コントロールセンター、ダイレクト設定、または両方）の選択や、トップメニューのラベル表示/非表示（デフォルトは非表示）を設定可能。アプリの開始位置（6段階、標準450）、1行あたり3〜7個のアイコン数、すりガラスの不透明度（10%〜100%）を自由に調整できます。さらに、Material Youの動的カラー、プロファイルごとの8つのアクセントパレット、ホーム画面上のLive UI設定バーも利用可能です。
* **多言語対応の時計・日付・挨拶**: UIとフォントは33言語に完全対応。12時間または24時間の時計表示、秒の表示切替、3段階のサイズ選択が可能。米国式または国際式の日付形式、月名の地域バリエーションに対応。挨拶メッセージはカスタム設定または時間ごとに変わる詩的な表現を選択できます。
* **モバイルモードとクイックアクセスバー**: TVに加えてAndroidスマートフォンやタブレット向けにも設計。横画面ではスワイプで垂直クイックアクセスバーを引き出し、縦画面では固定のボトムドックを使用します。サイドロードされたアプリやスマートフォンアプリはフレームレスアイコンで表示され、タッチによる並べ替えをサポートします。
* **ティッカーニュース＆ライブバー（オプション）**: デフォルトは無効、キッズモードでは非表示。Live UI設定で有効にすると、ホーム画面下部に流れるような帯状のティッカーが表示されます。色分けされた速報、経済（市場指数、4つの為替レート、緑と赤の矢印付き暗号資産/コモディティ、国旗付き経済指標カレンダー）、スポーツ（サッカーヘッドラインとクラブロゴ付き各リーグ直近3試合）、天気（天気概況とミニアイコン付き5日間予報）を順に切り替えます。リモコンやタッチ操作の邪魔になりません。

---

## パフォーマンスと効率

* **高速な並列プリロード**: 起動時にマルチコアプロセッサを活用してアプリパッケージ、アイコン、バナーを並列にデコードし、常に機敏な起動速度を維持します。
* **60fpsの滑らかなアニメーション**: graphicsLayerによるハードウェアアクセラレーションを活用したフォーカス遷移はわずか110ms。軽量な放射状グラデーションにより、エントリークラスのTVボックスでも滑らかなスクロールを実現します。
* **コンパクトなアプリサイズ（約~8.17 MB）**: R8コード圧縮、WebPバナー最適化、不要リソースの徹底排除により、極めて軽量なインストールサイズを実現。バックグラウンドでの追跡や分析タスクは一切実行されません。

---

## スクリーンセーバーとアンビエントスリープ

* **外部引き渡し（無効化）**: FLAG_KEEP_SCREEN_ONを解除し、Android TVシステムの標準スクリーンセーバーまたは外部のアンビエントアプリに画面制御を委ねます。
* **内蔵アンビエントスリープ（有効）**: デフォルトのタイムアウトは10分（2、5、10、15、30分から選択可能）、即時プレビュー機能付き。以下の5つのモードを搭載しています：
  * **時計モード（8テーマ）**: クラシックミニマル、エメラルドオーロラリフレクション（ミラー時計＆天気ダイヤル）、テックアクティビティリング（RAM・ストレージ・CPUテレメトリ）、ロイヤルゴールドクロノグラフ（動く針・サブダイヤル・王冠透かし）、キッズモード背景に合わせた4つのカワイイ子供向け目覚まし時計テーマ。
  * **4K壁紙＆インフォ**: 45度アングルグラデーションで、時計、日付、挨拶とともに4K自然壁紙やオーロラ（9種類のパレット）を表示。
  * **シネマティックビデオ＆ローカルUSB再生（m.youtube.com＆Media3）**: 5つのアンビエントプリセットビデオ、カスタムYouTube URLやID、アプリ言語でキャッシュされた公式YouTubeタイトル、Storage Access Framework（SAF）を介したローカルやUSBストレージの動画ファイル再生。
  * **フォトスライドショー**: ローカルストレージやUSBのカスタムフォルダ、選択写真、4Kコレクションを表示。Ken Burns効果、ジェントルズーム、静止画のモーションに対応。6種のトランジション、7種のパーティクルオーバーレイ（雪、ホタル、雨、紅葉、桜、星、ボケ）、BGMやMP3再生、ナイトディミングを搭載。
  * **スマートダッシュボード＆テキストティッカー（12テーマ）**: 天気、ニュース、経済、スポーツのダッシュボードを自動循環表示。またはTTS音声読み上げと心地よいBGMを備えた12種のアニメーションテキスト背景（オーロラシルク、80sシンセウェーブ、コズミックオービット、ロイヤルアラベスク、イコライザー、クリスタルプリズム、クラシック6種）を表示。

---

## プロファイル、キッズモード、プライバシー管理

* **マルチユーザープロファイル**: ユーザーごとにアクセントカラー、壁紙、スクリーンセーバー、言語、IPTVプレイリストと個別のお気に入り、天気の地域と単位、お気に入りスポーツチームを個別に保存。さらにアプリ、ゲーム、Web、IPTV、設定、Live UIへのアクセス権限（オープン、PIN保護、非表示）をプロファイルごとに設定可能。
* **必須PIN付きキッズモード**: ユニコーン＆レインボー、魔法の庭、宇宙探検家、恐竜の森の4つのテーマ（GitHub提供の1920×1080テーマ）。制限されたボタンを保護する2タップシステム（2×）、楽しい効果音、AdGuard DNSファミリーモードへの自動ロックを装備。
* **PINコードと管理者復旧**: デフォルトPINはありません（旧デフォルト1234は廃止）。PIN作成時は2回入力による確認が必要。プロファイル起動時ロック、暗号化JSONバックアップ＆復元（パスワード保護またはPIN除外）、復旧用マスター管理者PINの設定が可能です。
* **アプリストレージマネージャーと10のシステムショートカット**: ユーザーアプリをAPKサイズ順（MB）に一覧表示し、不要なアプリを直接アンインストール。Wi-Fi、Ethernet、画面、音声、日時、開発者向けオプション、システム設定、アプリ情報、ストレージ管理、ローカルADBによるLauncher Managerへのショートカットを搭載。

> **キッズモードとファミリー保護に関する重要事項**: ランチャー内のファミリー保護モードを解除するには4桁のPINが必要です。ただし、ランチャー単独ではリモコンのホームボタンや他のインストール済みアプリを介した離脱を完全に防ぐことはできません。確実に保護するには、Salsa TV Launcherを端末のデフォルトランチャーに設定し、システム設定（および他のブラウザやランチャー）をアプリロックPINで制限してください。

---

## 統合ライブダッシュボード

トップバーまたはスクリーンセーバーから以下のダッシュボードにアクセスできます：

* **ライブ天気**: アニメーションする空から始まり、上スワイプで予報カードが表示される4ステージの水平ビュー。縦画面対応、7日間予報、時間別データ、都市の直接検索、GPSによる都市取得、摂氏・華氏の切り替えに対応。
* **ライブニュースセンター**: 33言語に対応した5つの厳選カテゴリによるフルカードエディトリアルレイアウト。オプションの音声読み上げ（TTS）付き。
* **経済＆市場ダッシュボード**: リアルタイムの市場指数、為替レート、金融指標を見やすく整理されたTVレイアウトで表示。
* **9種目のライブスポーツセンター（365Scores）**: サッカー、バスケットボール、テニス、ハンドボール、バレーボール、アメリカンフットボール、アイスホッケー、野球、ラグビーのリアルタイムスコア、勝率、順位表、得点王、ヘッドライン、動的スタジアム背景。
* **通知 & Google カレンダー**: トップバーから開ける月間・24時間日間・リマインダー管理機能。アラーム連動、プロフィール別 Google カレンダー同期、祝日自動追加、削除なしの非表示に対応。

---

## セキュリティと権限

Salsa TVランチャーは分析や追跡のライブラリを一切含まず、デバイス上で厳格なセキュリティ標準に準拠しています：

* **デフォルトでHTTPS通信** (`network_security_config.xml`): 平文HTTPはグローバルで無効化（cleartextTrafficPermitted="false"）。一部の古い配信URLに限り、厳格で限定的な例外のみを許可しています。
* **WebViewにおける安全なブラウジング**: 内蔵ブラウザでGoogle Safe Browsingが有効化（EnableSafeBrowsing=true）され、テレメトリ収集はオプトアウト（MetricsOptOut=true）されています。
* **署名検証済みOTAアップデート**: AppUpdateManagerがversion.jsonとGitHub Releasesを確認。アップデートのインストール前にSHA-256ハッシュ、パッケージ名、APK署名証明書の一致を検証します。
* **広範なストレージやメディア権限の不使用**: MANAGE_EXTERNAL_STORAGEやREAD_MEDIA_*は一切要求しません。壁紙、スライドショー、動画、音楽は権限不要のAndroidフォトピッカーおよびStorage Access Framework（SAF）を使用。ダウンロードはAndroid 10以上ではMediaStore経由でダウンロードフォルダに保存されます。

| 権限 | 必要な理由 |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | IPTVチャンネルのストリーミング、天気・ニュース・経済・スポーツダッシュボードの読み込み、ストアカタログ、GitHubからのOTAアップデート。 |
| `ACCESS_COARSE_LOCATION` | ローカル天気ウィジェットおよびダッシュボード用の都市の位置推定（任意）。精密な常時GPS追跡は行いません。 |
| `RECORD_AUDIO` | 任意。音声検索を起動してアプリ、IPTVチャンネル、Webクエリを音声で検索する場合にのみ使用されます。 |
| `REQUEST_INSTALL_PACKAGES` | Downloader、ストア、または自動アプデーターを通じてAPKのインストールを明示的に実行した場合にのみ使用されます。 |
| `REQUEST_DELETE_PACKAGES` | ストレージマネージャーやアプリ管理で明示的にアンインストールをクリックした場合にのみ使用されます。 |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | DNS要求を端末内でAdGuard DNSに安全にルーティングする、ローカルAdGuard DNS / ファミリー保護シールドを有効にした場合にのみ使用されます。 |
| `RECEIVE_BOOT_COMPLETED` | 端末の再起動後にランチャーを起動し、オプションのDNSシールドを自動復元するために使用されます。 |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `VIBRATE` | 任意。カレンダーの予定にリマインダーアラームを紐づけた場合のみ使用します。 |
| `READ_CALENDAR` & `WRITE_CALENDAR` | 任意。プロフィールが端末の Google カレンダーアカウントを連携した場合のみ使用します。 |

---

## スクリーンショット

<div align="center">

| ホーム画面とアンビエントグロー | 4K壁紙とカスタム写真 |
| :---: | :---: |
| ![アンビエントグローを施したSalsa TVランチャーのホーム画面](docs/screenshots/home_screen.png) | ![Salsa TVランチャーの4K壁紙グリッド](docs/screenshots/wallpaper_grid.png) |

| 統合IPTVプレーヤー | アプリストア |
| :---: | :---: |
| ![Salsa TVランチャー内のIPTVプレーヤー](docs/screenshots/iptv_player.png) | ![Salsa TVランチャーのアプリストア画面](docs/screenshots/store_screen.png) |

| ゲームポータル | ダウンローダー（Downloader） |
| :---: | :---: |
| ![Salsa TVランチャーのWebゲームポータル](docs/screenshots/gaming_portals.png) | ![Salsa TVランチャーのダウンローダー画面](docs/screenshots/mini_downloader.png) |

| 設定とTVショートカット | アンビエントスクリーンセーバー |
| :---: | :---: |
| ![設定画面とTVショートカット](docs/screenshots/settings_screen.png) | ![アンビエントスクリーンセーバーの各モード](docs/screenshots/screensaver_modes.jpg) |

| ライブニュースセンター | ライブスポーツセンター |
| :---: | :---: |
| ![Salsa TVランチャーのライブニュースセンター](docs/screenshots/news_center.png) | ![Android TV上のライブスポーツセンター](docs/screenshots/sports_hub.png) |

| 経済＆市場ダッシュボード | ライブ天気 |
| :---: | :---: |
| ![Android TV上の経済ダッシュボード](docs/screenshots/economic_dashboard.png) | ![Android TV上のライブ天気画面](docs/screenshots/weather_screen.png) |

| 音声検索＆ユニバーサル検索 |
| :---: |
| ![Salsa TVランチャーのユニバーサル検索＆音声検索](docs/screenshots/voice_search.png) |

| 下部ライブティッカー |
| :---: |
| ![ホーム画面下部のライブニュースティッカー](docs/screenshots/home_news_ticker.png) |

| モバイルモード設定 | モバイルモードのランチャー |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Salsa TVランチャーのモバイルモード設定" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="スマートフォン上のモバイルモードで動作するSalsa TVランチャー" /> |

</div>

---

## インストール

> **対応プラットフォームについて**: Salsa TVランチャーはAndroid TV、Google TV、TVボックスでネイティブに動作し、D-padリモコンを完全にサポートします。また、モバイルモードによりAndroidスマートフォンやタブレットにも対応しており、タッチドラッグによる並べ替え、縦向き・横向き・自動回転、フレームレスのスマホアプリ用アイコン、固定ドックやスワイプ式クイックアクセスバーを提供します。ローカルADBによるLauncher Managerやリモコンショートカットなど一部のTV専用ツールはTV向けに設計されています。スマートフォンやタブレットでは、Androidのデフォルトアプリ設定から標準ホームアプリとして指定してください。

### 方法1：直接APKダウンロード

最新のAPKファイルをAndroid TVまたはモバイル端末にダウンロードします:

👉 **[Salsa TVランチャーの最新APKをダウンロード](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Downloaderアプリ用短縮コード（AFTVnewsコード 8829018）**: [https://aftv.news/8829018](https://aftv.news/8829018) *(Downloader用外部リンク)*

**SHA-256 チェックサム (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### 方法2：ADB経由でインストール

```bash
# Android TVのIPアドレスに接続
adb connect <YOUR_TV_IP_ADDRESS>:5555

# APKファイルをインストール
adb install -r salsa-tv-launcher.apk
```

### 方法3：デフォルトホームアプリに設定

PC不要で内蔵のローカルADBツール「Launcher Manager」を使用します:

1. Salsa TVランチャー内の「設定 > システム＆TVショートカット」を開き、「Launcher Manager」を選択します。スマートフォンの場合は、Androidの「デフォルトアプリ」設定から設定してください。
2. 3ステップのTVウィザードに従います：開発者向けオプションとUSB/ネットワークデバッグを有効化し、「接続」を押して（TV上で「常に許可」を一度承認）、「ホームに設定（Set as HOME）」を押します。

純正ランチャーを無効化する前にセキュリティ警告が表示されます。ワンクリックでいつでも元の純正ランチャーに戻すことができます。

---

## リモコンショートカット一覧

| リモコンキー | 操作内容 |
| :--- | :--- |
| **D-pad 方向キー** | アプリ、チャンネル、設定間の素早く滑らかな移動。 |
| **OK / D-pad 中央** | 選択したアプリの起動、またはIPTVチャンネルの再生。 |
| **OKボタン長押し** | アプリまたはチャンネルの管理メニューを開く：並べ替え、PIN保護、非表示、ゲームへの移動、アプリ情報、アンインストール。 |
| **数字キー（0〜9）** | クイック数字選局：ホーム画面、チャンネル一覧、またはプレーヤーから直接IPTVチャンネル番号にジャンプ。OKで確定、Backで修正。 |
| **メニューボタン（☰）** | コンテキスト対応：ホーム画面からは設定を開き、IPTVプレーヤー内ではIPTV設定を開き（INFOやGUIDEはオーバーレイを開く）、Webやゲームポータルでは仮想マウスモードを切り替え。 |
| **設定キー（KEYCODE_SETTINGS）** | トップバーのアイコン設定に応じて、コントロールセンターを開くか直接設定画面に遷移。 |
| **戻るボタン（Back）** | 前の画面に戻る。またはOSに終了することなくホーム画面に留まる。 |
| **ダブルタップ（2×）** | キッズモード保護：設定、メニュー、プロファイル、IPTV、またはOK長押しの初回の押しで2秒間のヒントを表示。2秒以内の2回目の押しでPINダイアログを表示。 |

---

## 技術仕様

* **開発言語**: [Kotlin](https://kotlinlang.org/)
* **UIフレームワーク**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **アーキテクチャ**: MVVM（Coroutines ＆ StateFlow）
* **画像読み込み**: [Coil](https://coil-kt.github.io/coil/)
* **メディア再生**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## サポート＆お問い合わせ

Salsa TVランチャーは完全無料です。サポート、ご質問、ご提案は以下のメールアドレスまでお気軽にお寄せください： [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## ライセンスと著作権

設計・開発：© Osama Salsa。本リポジトリでは公式ビルド済みAPK、多言語ドキュメント、変更履歴、スクリーンショット、署名済み自動アップデートメタデータ（version.json）をホストしています。

## よくある質問

### Salsa TV Launcher の最新バージョンは？
最新安定版は **v6.15**（Build 90、`8.17 MB`）です。

### Downloader でインストールするには？
Downloader アプリでコード **`8829018`**（または `https://aftv.news/8829018`）を入力して **v6.15** をインストールしてください。

### 無料で広告なし、IPTV に対応していますか？
はい。無料・広告なし・トラッキングなしで、M3U/XMLTV EPG と **33 言語**に対応しています。

**キーワード**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `downloader-8829018`, `4k-slideshow-wallpaper`, `salsa-tv-launcher`

*広告なし Android TV / Google TV / IPTV ランチャー — 最新バージョン: v6.15 (8.17 MB).*

---
<div align="center">
  <sub>世界中のユーザーに向けて、清潔で高速、広告のないホーム画面体験を提供するために作られました。</sub>
</div>
