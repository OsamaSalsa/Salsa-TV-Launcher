[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | [Türkçe](README_tr.md) | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | **한국어** | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![홈 화면](docs/screenshots/home_ko.jpg)

![사용 모드 선택 - TV 또는 모바일](docs/screenshots/mode_selection.png)

**Jetpack Compose로 구축된 모던하고 빠르며 커스터마이징 가능한 광고 없는 Android TV 및 모바일 런처 & 미디어 센터입니다.**  
*앱, 라이브 IPTV, 엔터테인먼트 포털, 앰비언트 대시보드를 하나로 모은 올인원 TV & 모바일 허브.*

✅ **Android 8.0+ 호환 (Android TV, Google TV, TV Box 및 스마트폰·태블릿 지원)**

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

## 🚀 핵심 통합 모듈

대부분의 스마트 TV 인터페이스는 프로모션 배너, 자동 재생 예고편, 스폰서 추천 목록으로 복잡합니다. **Salsa TV Launcher**는 런처 자체에 광고가 없고(분석 및 추적 SDK 미포함) TV와 모바일의 일상 필수 기능을 가벼운 하나의 허브로 통합한 런처입니다:

1. **📺 통합 IPTV 및 즐겨찾기 행**: 멀티 M3U/XMLTV EPG 플레이어를 통해 홈 화면에서 원클릭 즐겨찾기 재생, `0–9` 숫자 채널 재핑, 스마트 오류 복구(`다음 채널` + 15초 자동 재시도), 빈 IPTV 카드 **3× `OK` 선물 잠금 해제** 이스터 에그를 지원합니다.
2. **🎥 다국어 지원 YouTube TV**: TV 모드와 모바일 모드 모두에서 완전한 Leanback(`YouTube TV`) 환경을 제공하며 H.264 / `SurfaceView` 안정화, 모바일용 스마트 투명 플로팅 **D-Pad + 뒤로가기** 오버레이(재생 시 자동 숨김, 광고 건너뛰기용 하단 15% 터치 영역 보호), 21개 언어 자동 번역을 지원합니다.
3. **📥 Downloader**: APK 및 파일을 고속으로 다운로드하고 원클릭 APK 설치 및 `Downloads` 직접 저장을 지원하며 21개 언어로 로컬라이즈되었습니다(예: **Downloader** / **داونلودر**).
4. **🛒 라이브 스토어 (`Store`)**: 9개 카테고리에 걸쳐 **웹 브라우저**, **소셜 미디어**, 플레이어 및 유틸리티를 제공하는 실시간 온라인 카탈로그입니다(고정 번들 앱 목록 없음).
5. **🕹️ 4개 즉시 실행 게임 포털**: **CrazyGames**, **Poki**, **Playhop**, **EasyGames** (`easy-games.io`)에서 가상 마우스 지원으로 HTML5 웹 게임을 플레이할 수 있으며, 웹 북마크(**TechnoBaldy**, **YouTube Kids TV**, **Google**, 사용자 지정 사이트)에 고해상도 아이콘 자동 가져오기 및 입력 시 자동 IME 키보드 호출을 지원합니다.
6. **🛡️ 시스템 전체 AdGuard DNS 실드**: 로컬 VPN DNS 필터로 **광고 및 추적기 차단** 또는 **PIN 보호 가족 보호 모드**를 제공합니다(*외부 웹사이트, YouTube 및 게임 포털 자체의 서드파티 광고는 표시될 수 있습니다*).
7. **🎙️ 통합 음성 및 퍼지 검색 (`🎤`)**: 21개 언어 스크립트와 오타 허용 매칭으로 설치된 앱, IPTV 채널, 스토어 항목 및 웹/YouTube 검색을 동시에 수행합니다.

---

## 🆕 최신 릴리스 소식

### 버전 5.30
* 🎥 **모바일 모드 YouTube TV 및 스마트 플로팅 D-Pad**: 모바일 모드에서도 **YouTube TV** 인터페이스로 열리며, 우측 하단 투명 플로팅 **D-Pad + 뒤로가기** 컨트롤이 영상·광고 재생 시 자동으로 숨겨지고 상단 터치 시 10초간 다시 표시되며, 하단 15% 영역은 **광고 건너뛰기(Skip Ad)**를 막힘없이 탭할 수 있도록 비워둡니다.
* 🛡️ **권한 없는 포토 피커 및 콤팩트 빌드 (5.19 MB)**: 광범위한 `READ_MEDIA_*` 권한을 제거하고 Android 무권한 **Photo Picker**와 **SAF**로 전면 교체했으며, RTL 화살표 방향을 수정하고 깔끔한 5.19 MB 콤팩트 APK를 빌드했습니다.

### 버전 5.27
* 📱 **통일된 모바일 아이콘 및 세로 모드 2×2 정보 카드**: 모바일 모드 활성화 시 모든 아이콘이 직사각형 TV 배너 없는 정사각형 모바일 아이콘으로 표시되며, 세로 모드 정보 카드는 처음 4개 항목을 2줄(줄당 2개)로 아이콘과 겹치지 않게 표시합니다.
* 🎛️ **세로 모드 Live 설정 단일 창 전환 및 제어 센터 개선**: 세로 모드에서 Live 설정의 보조 창을 열면 메인 창이 자동으로 숨겨져 겹침을 방지하며, 블루투스 패널 정렬과 설정 탭의 노란색 활성 강조 표시를 수정했습니다.

### 버전 5.26
* 📱 **세로 모드 고정형 모바일 하단 독(Dock)**: 세로 화면 방향에서 빠른 실행 독이 시스템 인셋 위 하단에 고정된 반투명 가로 막대로 전환되며, 길게 눌러 가로 드래그로 순서를 변경할 수 있습니다.
* 📐 **세로 화면 반응형 레이아웃 및 모바일 설정 정리**: **설정**(하단 내비게이션 바), **날씨**, **경제 대시보드**, **스포츠 허브**, **뉴스 센터** 전반에 세로 반응형 레이아웃을 추가했으며, **행당 앱 수** 옵션을 **모바일 설정** 안으로 이동해 모바일 모드가 켜진 경우에만 표시되도록 정리했습니다.

> 📜 **v3.1부터 v5.30까지**의 전체 릴리스 기록은 **[CHANGELOG.md](CHANGELOG.md)** 및 **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)**에서 확인하세요.

---

## 🏠 홈 화면, 커스터마이징 & 모바일 모드

* **깔끔한 홈 화면 (Clean Home Screen)**: 하단에 불필요한 Edit 버튼 없이 깔끔한 그리드로 시작하며(TV에서는 **`OK` 길게 누르기**, 모바일 모드에서는 **길게 누른 후 드래그**로 정렬), TV 부팅 시 방해 없는 대기 커서와 `240dp` 스크롤 시 콤팩트 상단 바로 축소되는 스마트 히어로 시계를 제공합니다.
* **100% 플랫 섀도우리스(무그림자) 디자인**: 그림자나 번짐 없이 모든 화면, 카드, 대화상자 및 버튼에 선명한 플랫 테두리와 포커스 하이라이트를 적용했습니다.
* **레이아웃, 글래스 & 색상 제어**: 상단 바 아이콘(**제어 센터**, **바로 설정**, 또는 **둘 다**), 상단 메뉴 섹션 레이블(기본 숨김), **앱 시작 위치**(6단계 명칭, 기본 `450`), **행당 3–7개 아이콘**, 글래스 투명도(10%–100%), **Material You** 동적 색상, **프로필별 8가지 강조 색상**, 홈 화면 **실시간 UI 설정 HUD**를 지원합니다.
* **다국어 시계, 날짜 및 인사말 (21개 언어)**: 21개 언어 UI 및 전용 타이포그래피(**Cairo** 아랍어, **Playpen Sans Arabic** / **Comic Relief** 키즈 폰트), 초 표시 및 3가지 크기의 `12시간/24시간` 시계, 9가지 US/국제 날짜 형식, 시간대별 맞춤·감성 인사말을 제공합니다.
* **모바일 모드 & 빠른 실행 독**: Android TV뿐만 아니라 스마트폰과 태블릿을 위해 설계되어 가로 화면 스와이프 엣지 독(세로 화면에서는 하단 고정 바), 프레임 없는 일반 휴대폰 앱 표시, 터치 드래그 재정렬을 지원합니다.

---

## ⚡ 성능 및 경량화 설계

* **고속 병렬 프리로딩**: 시작 시 멀티 코어 CPU에서 앱 패키지, 아이콘, 배너를 병렬 디코딩하여 UI 끊김 없이 빠르게 실행됩니다.
* **GPU 가속 60fps 전환**: 하드웨어 `graphicsLayer` 포커스 전환(110ms)과 가벼운 방사형 배경 그라데이션으로 보급형 TV 박스에서도 부드러운 스크롤을 유지합니다.
* **콤팩트 빌드 (~5.2 MB)**: R8 코드 축소, WebP 배너 최적화, 불필요한 에셋 제거로 설치 용량을 작게 유지하며 백그라운드 분석이나 추적 서비스가 전혀 없습니다.

---

## 🌙 지능형 화면 보호기 & 앰비언트 절전 모드

* **외부 화면 보호기 전환 (`비활성화 / Disabled` 모드)**: `FLAG_KEEP_SCREEN_ON`을 해제하여 Android TV 기본 화면 보호기나 외부 앰비언트 앱이 자연스럽게 실행되도록 합니다.
* **내장 앰비언트 절전 모드 (`활성화 / Enabled`)**: 기본 **10분** 대기(`2`, `5`, `10`, `15`, `30`분), 즉시 **실시간 미리보기**, 5가지 맞춤 모드를 제공합니다:
  * **시계 모드 (8가지 테마)**: 클래식 미니멀리스트, **에메랄드 오로라 반사** (기준선 정렬 실시간 반사 시계 및 날씨 알약 배지), **테크 액티비티 링** (RAM/저장공간/CPU 텔레메트리), **로열 골드 크로노그래프** (회전 시침·분침, 실시간 서브 다이얼, 반투명 크라운 워터마크), 그리고 키즈 모드 배경과 1:1 매칭되는 **4가지 키즈 카와이 알람** 테마.
  * **4K 배경화면 & 정보**: 45도 코너 그라데이션과 함께 4K 자연/오로라 배경화면(9가지 오로라 팔레트), 시계, 날짜, 인사말을 표시합니다.
  * **시네마틱 영상 & 로컬 USB 재생 (`m.youtube.com` / `Media3`)**: 5가지 앰비언트 영상 프리셋, 사용자 지정 YouTube URL/ID(앱 언어에 맞는 공식 제목 캐싱), 또는 SAF를 통한 로컬/USB 동영상 파일 재생.
  * **사진 슬라이드쇼**: 로컬 폴더, USB, 또는 4K 팩의 사진을 **Ken Burns / 부드러운 줌 / 정지** 효과, 6가지 전환, 7가지 분위기 파티클(눈, 반딧불이, 비, 단풍잎, 벚꽃, 별, 보케), 배경 음악/MP3 및 야간 디밍과 함께 감상하세요.
  * **스마트 정보 대시보드 & 방송 텍스트 (12가지 테마)**: 날씨/뉴스/경제/스포츠 대시보드 자동 순환 또는 12가지 애니메이션 방송 텍스트 스튜디오 배경(**Aurora Silk**, **Synthwave 80s**, **Cosmic Orbit**, **Royal Arabesque**, **Audio Equalizer**, **Crystal Prism** 및 6가지 클래식)을 **TTS 음성 낭독** 및 잔잔한 음악과 함께 재생합니다.

---

## 🔒 프로필, 키즈 모드, 개인정보 보호 & 시스템 도구

* **멀티 유저 프로필 및 프로필별 격리**: 사용자별로 독립된 설정(강조 색상, 배경화면, 화면 보호기, 언어, IPTV 목록 및 즐겨찾기, 날씨 도시/단위, 스포츠 즐겨찾기, 그리고 **앱·게임·웹·IPTV·설정·Live UI**에 대한 **열림 / PIN 잠금 / 숨김** 제어)을 저장합니다.
* **필수 PIN 키즈 모드 (`4가지 테마`)**: **레인보우 유니콘**, **마법의 정원**, **우주 탐험가**, **공룡 정글** (`1920×1080` GitHub 테마), 제한 버튼의 **더블 탭 (`2×`)** 안내 가드, 귀여운 효과음, 자동 잠금 **가족 보호 DNS**를 포함합니다.
* **마스킹된 이중 입력 PIN 및 관리자 `Master PIN`**: 고정 기본 PIN(`1234`)을 제거하여 생성 시 두 번 입력을 요구하며, **프로필 진입 잠금**, 비밀번호 보호/PIN 제외 선택이 가능한 암호화 JSON 백업·복원, **`Main` 관리자 `Master PIN`** 복구를 지원합니다.
* **앱 저장소 관리자 및 10가지 시스템 바로가기**: APK 크기(`MB`) 순으로 앱을 확인·삭제하고, Wi-Fi, 이더넷, 디스플레이, 사운드, 날짜 및 시간, 개발자 옵션, 시스템 설정, 앱 정보, 저장소 관리자, **Launcher Manager (로컬 ADB)**에 바로 접근할 수 있습니다.

> ⚠️ **키즈 / 가족 보호 모드 중요 안내**: 런처 내부에서 가족 보호 모드를 종료하려면 4자리 PIN 입력이 필요합니다. 그러나 **Salsa TV Launcher**가 기기의 **기본 홈 앱**으로 설정되어 있고 **시스템 설정**(및 다른 런처/브라우저)도 앱 잠금 PIN으로 함께 잠그지 않으면, **런처 단독으로는 어린이가 다른 앱이나 시스템 `Home` 버튼을 통해 빠져나가는 것을 막을 수 없습니다**.

---

## 🌐 4개의 통합 라이브 대시보드

상단 바 또는 대시보드 화면 보호기에서 바로 이용할 수 있습니다:
* **🌤️ 라이브 날씨 허브**: 3단계 프로그레시브 화면(애니메이션 해/구름/비/눈 배경, 7일 예보, 시간별 수치), 직접 도시 검색, GPS 기반 도시 자동 감지(`°C` / `°F`).
* **📰 라이브 뉴스 센터**: 21개 언어로 중복 없이 5개 카테고리를 제공하는 풀 카드 에디토리얼 레이아웃과 **뉴스 음성 낭독(TTS)** 기능.
* **💹 경제 대시보드**: TV 환경에 방해 없이 어울리는 실시간 시장 지표, 환율 및 금융 지수.
* **🏆 9개 종목 라이브 스포츠 허브 (`365Scores`)**: **축구**, **농구**, **테니스**, **핸드볼**, **배구**, **미식축구**, **아이스하키**, **야구**, **럭비** 등 **9개 핵심 종목**의 실시간 스코어, 승리 확률, 순위표, 주요 선수, 헤드라인 및 경기장 배경을 제공합니다.

---

## 🛡️ 보안 및 권한 투명성

Salsa TV Launcher는 **분석 및 추적 SDK를 포함하지 않으며** 엄격한 온디바이스 개인정보 보호 기준을 준수합니다:
* **기본 HTTPS 적용 (`network_security_config.xml`)**: 전역 비암호화 HTTP 트래픽을 차단하고(`cleartextTrafficPermitted="false"`), 꼭 필요한 레거시 예외만 제한적으로 허용합니다.
* **WebView 세이프 브라우징 활성화**: 내장 WebView에서 Google 세이프 브라우징(`EnableSafeBrowsing=true`)을 켜고 측정 보고(`MetricsOptOut=true`)를 비활성화합니다.
* **검증된 OTA 자동 업데이트**: `AppUpdateManager`가 `version.json` 및 GitHub Releases를 확인하고 업데이트 실행 전 **SHA-256 체크섬**, **패키지 이름**, **APK 서명 인증서** 일치 여부를 검증합니다.
* **광범위한 저장소/미디어 권한 미사용 (`No MANAGE_EXTERNAL_STORAGE`, `No READ_MEDIA_*`)**: 권한이 필요 없는 Android **Photo Picker**와 **SAF** 선택기 및 앱 전용 다운로드 저장소(Android 10+에서는 `MediaStore`를 통해 `Downloads`에 미러링)를 사용합니다.

| 권한 | 필요한 이유 |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | IPTV 채널 스트리밍, 날씨/뉴스/경제/스포츠 허브 대시보드, 스토어 카탈로그 및 GitHub OTA 업데이트 수신. |
| `ACCESS_COARSE_LOCATION` | 로컬 날씨 위젯 및 대시보드를 위한 선택적 대략적 위치(도시 수준만, 정밀 GPS 추적 없음). |
| `RECORD_AUDIO` | 선택 사항; 사용자가 **음성 검색(`🎤`)**을 호출해 앱, IPTV 채널 또는 웹을 음성으로 검색할 때만 사용. |
| `REQUEST_INSTALL_PACKAGES` | 사용자가 **Downloader**, **Store** 또는 **GitHub OTA 업데이터**로 APK 설치를 요청할 때만 사용. |
| `REQUEST_DELETE_PACKAGES` | 사용자가 **앱 저장소 관리자** 또는 앱 관리에서 **제거**를 탭할 때만 사용. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | 사용자가 로컬 **AdGuard DNS / 가족 보호 실드**를 활성화해 외부 서버 없이 AdGuard DNS로 쿼리를 라우팅할 때만 사용. |
| `RECEIVE_BOOT_COMPLETED` | 기기 부팅 시 런처 시작 및 선택적 DNS 실드 복원. |

---

## 📱 스크린샷

<div align="center">

| 홈 화면 및 앰비언트 글로우 | 4K 배경화면 및 맞춤 사진 |
| :---: | :---: |
| ![홈 화면](docs/screenshots/home_screen.png) | ![배경화면](docs/screenshots/wallpaper_grid.png) |

| 통합 IPTV 플레이어 | 스토어 (`Store`) |
| :---: | :---: |
| ![IPTV 플레이어](docs/screenshots/iptv_player.png) | ![스토어](docs/screenshots/store_screen.png) |

| 게임 포털 | Downloader |
| :---: | :---: |
| ![게임 포털](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| 설정 및 TV 바로가기 | 앰비언트 화면 보호기 |
| :---: | :---: |
| ![설정 및 TV 바로가기](docs/screenshots/settings_screen.png) | ![앰비언트 화면 보호기](docs/screenshots/screensaver_modes.jpg) |

| 뉴스 센터 | 라이브 스포츠 허브 |
| :---: | :---: |
| ![뉴스 센터](docs/screenshots/news_center.png) | ![라이브 스포츠 허브](docs/screenshots/sports_hub.png) |

| 경제 대시보드 | 실시간 날씨 |
| :---: | :---: |
| ![경제 대시보드](docs/screenshots/economic_dashboard.png) | ![실시간 날씨](docs/screenshots/weather_screen.png) |

| 통합 및 음성 검색 |
| :---: |
| ![통합 및 음성 검색](docs/screenshots/voice_search.png) |

| 사용 모드 선택 (TV / 모바일) |
| :---: |
| ![사용 모드 선택 (TV / 모바일)](docs/screenshots/mode_selection.png) |

| 모바일 모드 설정 | 모바일 모드 런처 |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="모바일 모드 설정" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="모바일 모드 런처" /> |

</div>

---

## 📥 APK 다운로드 및 설치

> ℹ️ **플랫폼 안내**: Salsa TV Launcher는 **Android TV, Google TV 및 TV 박스**에서 기본(D-Pad 리모컨 탐색)으로 실행되며, 내장된 **모바일 모드**(터치 드래그 재정렬, 세로/가로/자동 화면 회전, 프레임 없는 모바일 아이콘, 세로 하단 고정 독 / 가로 엣지 스와이프 빠른 실행 독)를 통해 **Android 스마트폰과 태블릿**도 완벽히 지원합니다. 로컬 ADB `Launcher Manager` 및 리모컨 단축키 같은 TV 전용 도구는 TV 기기용이며, 스마트폰·태블릿은 일반 Android 홈 설정에서 기본 런처를 지정합니다.

### 방법 1: 직접 APK 다운로드
최신 컴파일된 릴리스 APK를 Android TV 또는 모바일 기기에 직접 다운로드하세요:

👉 **[최신 Salsa TV Launcher APK 다운로드](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **외부 Downloader 단축 링크 (AFTVnews 코드 `8829018`)**: **[https://aftv.news/8829018](https://aftv.news/8829018)** *(서드파티 Downloader 단축 URL)*

### 방법 2: ADB를 통한 설치
```bash
# Android TV IP 주소에 연결
adb connect <YOUR_TV_IP_ADDRESS>:5555

# APK 설치
adb install -r salsa-tv-launcher.apk
```

### 방법 3: 기본 홈 런처로 설정 (로컬 ADB 내장 `Launcher Manager`)
1. Salsa TV Launcher에서 **설정 > 시스템 및 TV 바로가기**를 열고 **Launcher Manager**를 선택하세요(모바일에서는 Android 홈 설정의 **기본 런처 설정/변경** 사용).
2. TV의 3단계 마법사를 따르세요: **개발자 옵션 및 USB/네트워크 디버깅**을 활성화하고, **연결**을 탭(TV 팝업에서 *"항상 허용"* 승인)한 뒤 **HOME으로 설정**을 탭하면 PC 없이 바로 적용됩니다(기본 런처 비활성화 전 안전 경고 및 원클릭 **기본 런처 복원** 제공).

---

## 🎮 리모컨 단축키

| 리모컨 키 | 동작 |
| :--- | :--- |
| **방향키 (D-Pad)** | 앱, 채널 및 설정 전반을 빠르고 매끄럽게 탐색합니다. |
| **OK / 중앙 선택 버튼** | 선택한 앱을 실행하거나 IPTV 채널을 재생합니다. |
| **OK 길게 누르기** | 앱/채널 관리 메뉴 열기 (순서 변경, PIN 잠금, 숨기기, 게임으로 이동, 앱 정보/제거). |
| **숫자 키 (`0–9`)** | **빠른 채널 전환**: 홈, 채널 목록 또는 플레이어에서 번호 입력 시 즉시 이동(`OK`로 확정, `Back`으로 수정). |
| **메뉴 (`☰` 세 줄 버튼)** | 화면 맞춤 동작: 홈에서는 **설정**, IPTV에서는 **IPTV 설정**(`INFO`/`GUIDE`는 OSD 전환), 웹 포털 및 게임에서는 **가상 마우스 모드**를 엽니다. |
| **음성 / Google 어시스턴트 (`🎤`)** | 앱, IPTV 채널 및 웹 검색을 위한 통합 음성 검색을 엽니다. |
| **설정 키 (`KEYCODE_SETTINGS`)** | 상단 바 아이콘 설정에 따라 빠른 제어 센터 또는 설정 화면을 엽니다. |
| **뒤로 가기 (Back)** | 이전 화면으로 돌아가거나 OS로 나가지 않고 홈에 안전하게 머뭅니다. |
| **더블 탭 (`Double-tap • 2×`)** | **키즈 모드 보호**: 설정, 메뉴(`☰`), 프로필, IPTV 또는 `OK` 길게 누르기 첫 입력 시 2초 안내 배너가 나타나며, 2초 내 한 번 더 누르면 PIN 창이 열립니다. |

---

## 🛠️ 기술 스택

* **언어**: [Kotlin](https://kotlinlang.org/)
* **UI 프레임워크**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **아키텍처**: MVVM + Coroutines & StateFlow
* **이미지 엔진**: [Coil](https://coil-kt.github.io/coil/)
* **미디어 재생**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 지원 및 문의

Salsa TV Launcher는 무료이며 유용한 도구입니다. 지원, 질문 또는 제안 사항이 있으시면 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com) 으로 연락해 주세요.

---

## 📄 라이선스 및 저작권

설계 및 개발: **© Osama Salsa**.  
이 저장소는 공식 컴파일된 릴리스 APK, 다국어 문서, 변경 이력(Changelog), 스크린샷 및 검증된 OTA 자동 업데이트 매니페스트(`version.json`)를 호스팅합니다.

<div align="center">
  <sub>전 세계 사용자를 위해 깔끔하고 빠르며 광고 없는 런처 경험을 제공하고자 ❤️로 제작되었습니다.</sub>
</div>
