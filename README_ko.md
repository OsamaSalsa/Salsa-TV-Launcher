[English](README.md) | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | **한국어** | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa – TV 런처 (v6.15)

**내장 IPTV 플레이어, 미디어 센터 및 Google TV 지원을 갖춘 Android TV용 무광고 홈 화면 및 런처. Android 스마트폰 및 태블릿에서도 작동합니다.**

Kotlin 및 Jetpack Compose로 제작. Android 8.0 이상(Android TV, Google TV, TV 박스, 스마트폰 및 태블릿)과 호환됩니다.

![Android TV의 Salsa TV 런처 홈 화면](docs/screenshots/home_ko.jpg)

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

## 주요 기능

대부분의 스마트 TV 홈 화면은 광고 배너, 자동 재생 동영상 및 스폰서 행으로 어수선합니다. Salsa TV Launcher는 완전한 무광고 런처입니다. 자체 광고를 일절 표시하지 않으며 추적이나 분석 SDK도 포함되어 있지 않습니다. 일상적인 TV 및 모바일 도구를 가볍고 빠른 단 하나의 허브로 통합합니다.

1. **즐겨찾기가 포함된 IPTV 플레이어**: 멀티 M3U 재생목록 및 XMLTV EPG 프로그램 안내 지원. 홈 화면 원클릭 즐겨찾기, 0–9 숫자 키 채널 전환, 스마트 오류 복구(다음 채널 전환 및 15초 자동 재시도)를 탑재했습니다. 빈 IPTV 카드에서 OK를 세 번 누르면 숨겨진 선물이 열립니다.
2. **TV용 YouTube (TV 및 모바일)**: TV 및 모바일 모드 모두에서 완벽한 YouTube TV Leanback 환경을 제공합니다. SurfaceView 및 H.264 안정성, 반투명 오버레이, 33개 언어 타이틀 라벨을 지원합니다. 모바일 모드에서는 재생 중 우측 하단의 반투명 D-Pad 및 뒤로 가기 오버레이가 자동으로 숨겨져 하단 15%를 광고 건너뛰기 버튼 및 컨트롤 전용으로 확보합니다.
3. **다운로더 (Downloader)**: APK 및 일반 파일 초고속 다운로드 기능. 33개 언어로 완벽히 번역되었으며, 원클릭 APK 설치 및 다운로드 폴더 자동 저장을 지원합니다.
4. **라이브 스토어 (Live Store)**: 고정된 목록이 없는 온라인 앱 카탈로그. 9개 카테고리에 걸쳐 웹 브라우저, 소셜 미디어, 미디어 플레이어 및 유틸리티를 제공합니다.
5. **4개 게임 포털 및 웹 북마크**: CrazyGames, Poki, Playhop, EasyGames(easy-games.io)에서 가상 마우스 지원으로 HTML5 웹 게임을 즐길 수 있습니다. 웹 북마크에는 TechnoBaldy, YouTube Kids TV, Google 및 사용자 정의 사이트가 포함되며 고해상도 아이콘 자동 가져오기 및 텍스트 필드 자동 키보드 표시를 지원합니다.
6. **AdGuard DNS 쉴드**: 로컬 VPN 기반 DNS 필터링. '광고 및 트래커 차단'과 'PIN 보호 패밀리 모드'의 두 가지 모드를 지원합니다. (외부 웹사이트, YouTube 및 게임 포털은 자체 타사 광고를 계속 표시할 수 있습니다).
7. **음성 검색 및 지능형 퍼지 검색**: 설치된 앱, IPTV 채널, 스토어 항목, 웹 및 YouTube 검색 쿼리를 오타 교정 기능과 함께 33개 언어 전반에서 동시에 검색합니다.
8. **알림, 리마인더 및 Google 캘린더 센터**: 상단 바의 종 아이콘에서 열어 **월간 보기**, **하루 종일(24시간)**, **예정된 알림**을 확인할 수 있습니다. **알람 연결** 또는 **일정만** 옵션으로 일정을 추가/수정하고, 프로필별 Google 캘린더(기기 캘린더 또는 `.ics` 링크)를 개별 동기화하며, Google 종교 및 국가 공휴일을 자동 추가하고 삭제 없이 숨길 수 있습니다.

> v3.1부터 v6.15까지의 전체 버전 내역은 [CHANGELOG.md](CHANGELOG.md) 및 [GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)에서 확인하세요.

### v6.15 새로운 기능

최신 안정 버전: **v6.15** (Build 90 • 경량 APK `8.17 MB` • SHA-256 검증 완료)

* **모바일 독 드래그 정렬·GitHub 배경화면·Inputs (v6.15)**: 모바일 모드 하단 독 아이콘을 길게 눌러 **메뉴 없이** 손가락으로 직접 순서 변경 가능(프로필별 저장, RTL/LTR 지원). 전체 **202개** 배경화면을 썸네일 및 슬라이드쇼 제목·작가 정보와 함께 GitHub로 이동하고, 더 큰 모바일 아이콘과 2줄 라벨·새 로고, Android TV 아이콘을 적용한 플로팅 **Inputs** 메뉴 및 기독교 4K 카테고리를 추가했습니다.
* **Live UI 수정 및 리모컨 즉시 반응 (v6.11)**: Live UI 설정의 방향키 처리를 수정하고 중복 오로라 루프를 제거했으며, 키즈 모드 종료 오류를 막고 닫힐 때 포커스를 즉시 해제합니다.
* **앱 전체 리모컨 포커스 복구 (v6.09 & v6.11)**: 설정, 날씨, 경제, 스포츠, 뉴스, 알림, 네트워크, IPTV, 검색, 프로필, Live UI에서 나갈 때 원래 아이콘으로 포커스가 바로 돌아옵니다. `PopupWindow` 없는 내장 툴팁과 IPTV 플레이어·알람 키 순서 수정 포함.
* **간결한 메뉴 이름과 Cairo 글꼴 (v6.11)**: **33개 언어**의 상단 메뉴 이름을 줄여 아이콘 바로 아래에 배치하고 아랍어에 **Cairo** 글꼴을 적용했습니다.
* **초기 설정 마법사 업데이트 (v6.08–v6.11)**: 동적 메인 배경을 **50% 어둡게** 표시하고 반투명 블록을 **80% 가시성**(`alpha = 0.80f`)으로 조정했으며, 접이식 언어 선택기, 가로 전용 Launcher Manager, 2열 즐겨찾기 채널 선택을 지원합니다.
* **4K 슬라이드쇼, RSS 관리 및 자동 동기화 (v6.08–v6.10)**: 15분마다 전환되는 4K 슬라이드쇼와 부드러운 크로스페이드, 기본 배경 **80%**, 테두리 없는 검은 카드(`0dp`, `50%`), **RSS/Atom 뉴스 소스 관리자**, 경제 `12H` 캔들 차트, Google 캘린더 15분 자동 동기화, 오프라인 시작음 및 Play Protect 강화.

---

## 홈 화면 및 맞춤 설정

* **깔끔한 홈 화면**: 하단 그리드에 불필요한 편집 버튼이 없습니다. TV에서는 OK 버튼을 길게 누르고, 모바일 모드에서는 터치 드래그로 앱 순서를 변경할 수 있습니다. TV 커서는 눈에 띄지 않게 숨겨지며, 중앙 시계는 240dp 이상 스크롤 시 컴팩트한 상단 바로 자동 축소됩니다.
* **플랫 비주얼 디자인**: 모든 화면, 카드, 대화상자 및 버튼에 그림자나 흐릿한 후광이 없는 완전한 플랫 테두리와 포커스 프레임을 적용했습니다.
* **레이아웃, 반투명 효과 및 색상 제어**: 상단 바 아이콘(제어 센터, 직접 설정 또는 둘 다)을 선택하고 상단 메뉴 레이블 표시/숨김(기본값 숨김)을 설정할 수 있습니다. 앱 시작 위치(6단계, 기본값 450), 행당 3~7개의 아이콘 수, 10%~100% 반투명도를 조정할 수 있습니다. 또한 Material You 동적 색상, 프로필당 8가지 액센트 색상 팔레트, 홈 화면의 Live UI 설정 바도 지원합니다.
* **다국어 시계, 날짜 및 인사말**: UI 및 글꼴이 33개 언어를 완벽하게 지원합니다. 초 표시 선택이 가능한 12시간 또는 24시간 시계 및 3가지 크기를 제공합니다. 미국식 또는 국제식 날짜 형식과 월 명칭을 지원합니다. 인사말은 사용자 지정 또는 시간대별 감성 문구로 변경됩니다.
* **모바일 모드 및 빠른 실행 바**: TV뿐만 아니라 Android 스마트폰 및 태블릿을 위해 설계되었습니다. 가로 모드에서는 스와이프로 수직 빠른 실행 바를 열고, 세로 모드에서는 고정형 하단 도크를 사용합니다. 사이드로드 앱 및 모바일 앱은 프레임 없는 아이콘으로 표시되며 터치 드래그 정렬을 완벽히 지원합니다.
* **실시간 하단 뉴스 및 정보 티커 (선택 사항)**: 기본적으로 비활성화되어 있으며 키즈 모드에서는 숨겨집니다. Live UI 설정에서 활성화하면 홈 화면 하단에 부드럽게 흐르는 전폭 티커가 표시됩니다. 색상으로 구분된 속보, 경제(증시 지수, 4개 통화, 상승/하락 화살표가 있는 4개 암호화폐/원자재, 국가 국기가 있는 경제 캘린더), 스포츠(축구 헤드라인 및 클럽 엠블럼이 있는 리그별 최근 3경기), 날씨(날씨 요약 및 미니 아이콘이 있는 5일 예보)를 순환합니다. 리모컨 및 터치 탐색에 전혀 지장을 주지 않습니다.

---

## 성능 및 효율성

* **빠른 병렬 사전 로드**: 시작 시 멀티코어 프로세서를 활용하여 앱 패키지, 아이콘 및 배너를 병렬로 디코딩하므로 부팅 후 즉각적인 반응성을 유지합니다.
* **60fps의 부드러운 전환**: graphicsLayer 기반 하드웨어 가속 포커스 전환은 단 110ms만 소요되며, 가벼운 방사형 그라데이션으로 저사양 TV 박스에서도 부드러운 스크롤을 보장합니다.
* **컴팩트한 설치 용량 (약 ~8.17 MB)**: R8 코드 최적화, WebP 배너 압축 및 불필요한 리소스 완전 제거를 통해 초경량 설치 크기를 유지합니다. 백그라운드 추적이나 분석 프로세스는 일절 실행되지 않습니다.

---

## 화면 보호기 및 앰비언트 대기 모드

* **외부 시스템 인계 (비활성화)**: FLAG_KEEP_SCREEN_ON을 해제하여 Android TV 시스템 화면 보호기 또는 외부 앰비언트 앱이 화면을 제어하도록 넘깁니다.
* **내장 앰비언트 대기 모드 (활성화)**: 기본 대기 시간은 10분이며 2, 5, 10, 15, 30분 옵션 및 즉시 미리보기를 제공합니다. 5가지 모드를 지원합니다:
  * **시계 모드 (8가지 테마)**: 클래식 미니멀, 에메랄드 오로라 리플렉션(미러 시계 및 날씨 다이얼), 테크 액티비티 링(RAM, 저장공간, CPU 텔레메트리), 로열 골드 크로노그래프(움직이는 바늘, 서브 다이얼, 왕관 워터마크), 키즈 모드 배경과 어울리는 4가지 카와이 아동용 알람시계 테마.
  * **4K 배경화면 및 정보**: 시계, 날짜, 인사말과 함께 4K 자연 배경화면 또는 오로라(9가지 오로라 팔레트)를 표시하는 45도 앵글 그라데이션.
  * **시네마틱 비디오 및 로컬 USB 재생 (m.youtube.com 및 Media3)**: 5가지 앰비언트 프리셋 비디오, 사용자 지정 YouTube URL/ID, 앱 언어로 캐시된 공식 YouTube 제목, Storage Access Framework(SAF)를 통한 로컬 또는 USB 비디오 파일 재생.
  * **사진 슬라이드쇼**: 내부 저장소 또는 USB의 폴더, 선택한 사진, 4K 컬렉션을 표시합니다. Ken Burns 효과, 부드러운 줌, 고정 모션을 지원합니다. 6가지 전환 효과, 7가지 파티클 오버레이(눈, 반딧불이, 비, 낙엽, 벚꽃, 별, 보케), 배경 음악 또는 MP3 재생, 야간 디밍을 제공합니다.
  * **스마트 대시보드 및 텍스트 티커 (12가지 테마)**: 날씨, 뉴스, 경제, 스포츠 대시보드를 자동 순환 표시하거나, TTS 음성 읽기 및 편안한 배경 음악이 포함된 12가지 애니메이션 텍스트 배경(오로라 실크, 80년대 신스웨이브, 코스믹 오빗, 로열 아라베스크, 이퀄라이저, 크리스털 프리즘 및 클래식 6종)을 표시합니다.

---

## 프로필, 키즈 모드 및 개인정보 제어

* **다중 사용자 프로필**: 사용자마다 강조 색상, 배경화면, 화면 보호기, 언어, IPTV 재생목록 및 개별 즐겨찾기, 날씨 도시 및 단위, 선호 스포츠 팀을 별도로 저장합니다. 또한 앱, 게임, 웹, IPTV, 설정, Live UI에 대한 접근 권한(열림, PIN 잠금, 숨김)을 프로필별로 지정할 수 있습니다.
* **필수 PIN이 있는 키즈 모드**: 유니콘과 무지개, 마법의 정원, 우주 탐험가, 공룡 숲 등 4가지 테마(GitHub 제공 1920×1080 테마). 제한된 버튼을 보호하는 2회 탭 시스템(2×), 경쾌한 음향 효과, AdGuard DNS 패밀리 모드 자동 잠금을 지원합니다.
* **PIN 코드 및 관리자 복구**: 기본 PIN은 없습니다(기존 1234 제거됨). PIN 생성 시 2회 입력을 통한 확인이 필요합니다. 프로필 진입 잠금, 암호화된 JSON 백업 및 복구(비밀번호 보호 또는 PIN 제외 옵션), 복구용 마스터 관리자 PIN 설정이 가능합니다.
* **앱 저장공간 관리자 및 10가지 시스템 바로가기**: 사용자 앱을 APK 용량(MB) 순으로 확인하고 사용하지 않는 앱을 바로 삭제할 수 있습니다. Wi-Fi, 이더넷, 디스플레이, 사운드, 날짜 및 시간, 개발자 옵션, 시스템 설정, 앱 정보, 저장소 관리 및 로컬 ADB 기반 Launcher Manager 바로가기를 제공합니다.

> **키즈 모드 및 가족 보호 관련 중요 안내**: 런처 내에서 가족 보호 모드를 종료하려면 4자리 PIN이 필요합니다. 단, 런처 자체만으로는 다른 앱이나 리모컨의 홈 버튼을 통해 빠져나가는 것을 완전히 막을 수 없습니다. 이를 방지하려면 Salsa TV Launcher를 기기의 기본 홈 앱으로 설정하고, 시스템 설정(및 기타 브라우저나 런처)을 앱 잠금 PIN으로 제한하세요.

---

## 통합 실시간 대시보드

상단 바 또는 화면 보호기에서 다음 대시보드를 열 수 있습니다:

* **실시간 날씨**: 애니메이션 하늘로 시작하여 위로 스와이프하면 예보 카드가 나타나는 4단계 가로 뷰. 세로 모드, 7일 예보, 시간별 데이터, 도시 직접 검색 및 GPS 위치 기반 도시 감지, 섭씨/화씨 전환을 지원합니다.
* **실시간 뉴스 센터**: 33개 언어로 큐레이션된 5개 섹션의 풀 카드 에디토리얼 레이아웃. 선택적 텍스트 음성 변환(TTS) 지원.
* **경제 및 시장 대시보드**: 실시간 시장 지수, 환율 및 주요 금융 지표를 깔끔한 TV 레이아웃으로 표시합니다.
* **9개 종목 실시간 스포츠 센터 (365Scores)**: 축구, 농구, 테니스, 핸드볼, 배구, 미식축구, 아이스하키, 야구, 럭비의 실시간 점수, 승리 확률, 순위표, 득점 순위, 헤드라인 및 동적 경기장 배경을 제공합니다.
* **알림 및 Google 캘린더**: 상단 바에서 여는 월간·24시간 일간·리마인더 플래너로, 알람 연결, 프로필별 Google 캘린더 동기화, Google 공휴일 자동 추가, 삭제 없는 숨김을 지원합니다.

---

## 보안 및 권한

Salsa TV 런처는 분석이나 추적 라이브러리를 포함하지 않으며 기기 내에서 엄격한 보안 표준을 준수합니다:

* **기본 HTTPS 적용** (`network_security_config.xml`): 일반 HTTP 통신은 전역적으로 비활성화(cleartextTrafficPermitted="false")되어 있으며, 일부 구형 스트림 재생에 필요한 경우에만 매우 엄격하고 명시적인 예외를 둡니다.
* **WebView 안전 브라우징**: 내장 브라우저에서 Google 세이프 브라우징이 활성화(EnableSafeBrowsing=true)되어 있으며 원격 측정 수집은 차단(MetricsOptOut=true)되어 있습니다.
* **서명 검증된 OTA 업데이트**: AppUpdateManager가 version.json과 GitHub Releases를 확인합니다. 업데이트 설치 전 SHA-256 해시, 패키지 이름 및 APK 서명 인증서 일치 여부를 검증합니다.
* **불필요한 광범위 저장소 및 미디어 권한 배제**: MANAGE_EXTERNAL_STORAGE 또는 READ_MEDIA_* 권한을 일절 요구하지 않습니다. 배경화면, 슬라이드쇼, 비디오 및 오디오는 무권한 Android 포토 피커 및 Storage Access Framework(SAF)를 사용합니다. 다운로드는 Android 10 이상에서 MediaStore를 통해 다운로드 폴더에 안전하게 저장됩니다.

| 권한 | 필요한 이유 |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | IPTV 채널 스트리밍, 날씨/뉴스/경제/스포츠 대시보드 로드, 스토어 카탈로그, GitHub OTA 업데이트. |
| `ACCESS_COARSE_LOCATION` | 로컬 날씨 위젯 및 대시보드를 위한 대략적인 도시 위치 확인(선택 사항). 지속적인 정밀 GPS 추적은 하지 않습니다. |
| `RECORD_AUDIO` | 선택 사항. 음성 검색을 실행하여 앱, IPTV 채널, 웹 검색을 음성으로 진행할 때만 사용됩니다. |
| `REQUEST_INSTALL_PACKAGES` | Downloader, 스토어 또는 자동 업데이터를 통해 APK 설치를 명시적으로 실행할 때만 사용됩니다. |
| `REQUEST_DELETE_PACKAGES` | 저장소 관리자나 앱 관리에서 명시적으로 앱 삭제를 클릭할 때만 사용됩니다. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | DNS 요청을 기기 내에서 AdGuard DNS로 안전하게 라우팅하는 로컬 AdGuard DNS / 가족 보호 쉴드를 활성화할 때만 사용됩니다. |
| `RECEIVE_BOOT_COMPLETED` | 기기 재부팅 후 런처를 실행하고 선택적 DNS 쉴드를 자동으로 복원하기 위해 사용됩니다. |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `VIBRATE` | 선택 사항. 캘린더 일정에 알림 알람을 연결할 때만 사용됩니다. |
| `READ_CALENDAR` & `WRITE_CALENDAR` | 선택 사항. 프로필이 기기의 Google 캘린더 계정을 연결해 동기화하거나 일정을 추가할 때만 사용됩니다. |

---

## 스크린샷

<div align="center">

| 홈 화면 및 앰비언트 글로우 | 4K 배경화면 및 사용자 사진 |
| :---: | :---: |
| ![앰비언트 글로우가 적용된 Salsa TV 런처 홈 화면](docs/screenshots/home_screen.png) | ![Salsa TV 런처 4K 배경화면 그리드](docs/screenshots/wallpaper_grid.png) |

| 내장 IPTV 플레이어 | 앱 스토어 |
| :---: | :---: |
| ![Salsa TV 런처 내 IPTV 플레이어](docs/screenshots/iptv_player.png) | ![Salsa TV 런처 앱 스토어 화면](docs/screenshots/store_screen.png) |

| 게임 포털 | 다운로더 (Downloader) |
| :---: | :---: |
| ![Salsa TV 런처 웹 게임 포털](docs/screenshots/gaming_portals.png) | ![Salsa TV 런처 다운로더 화면](docs/screenshots/mini_downloader.png) |

| 설정 및 TV 바로가기 | 앰비언트 화면 보호기 |
| :---: | :---: |
| ![설정 화면 및 TV 바로가기](docs/screenshots/settings_screen.png) | ![앰비언트 화면 보호기 모드](docs/screenshots/screensaver_modes.jpg) |

| 실시간 뉴스 센터 | 실시간 스포츠 센터 |
| :---: | :---: |
| ![Salsa TV 런처 실시간 뉴스 센터](docs/screenshots/news_center.png) | ![Android TV 실시간 스포츠 센터](docs/screenshots/sports_hub.png) |

| 경제 및 시장 대시보드 | 실시간 날씨 |
| :---: | :---: |
| ![Android TV 경제 대시보드](docs/screenshots/economic_dashboard.png) | ![Android TV 실시간 날씨 화면](docs/screenshots/weather_screen.png) |

| 음성 검색 및 통합 검색 |
| :---: |
| ![Salsa TV 런처 통합 검색 및 음성 검색](docs/screenshots/voice_search.png) |

| 실시간 하단 뉴스 티커 |
| :---: |
| ![홈 화면 하단 실시간 뉴스 티커](docs/screenshots/home_news_ticker.png) |

| 모바일 모드 설정 | 모바일 모드 런처 |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Salsa TV 런처 모바일 모드 설정" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="스마트폰에서 모바일 모드로 실행 중인 Salsa TV 런처" /> |

</div>

---

## 설치 방법

> **플랫폼 안내**: Salsa TV 런처는 Android TV, Google TV, TV 박스에서 리모컨 D-pad를 완벽히 지원하며 기본 작동합니다. 또한 모바일 모드를 통해 Android 스마트폰 및 태블릿도 지원하며, 터치 드래그 정렬, 세로/가로/자동 회전, 프레임 없는 모바일 앱 아이콘, 고정 독 또는 스와이프 방식 빠른 실행 바를 제공합니다. 로컬 ADB를 통한 Launcher Manager나 리모컨 단축키 같은 TV 전용 기능은 TV 환경에 맞춤 설계되어 있습니다. 스마트폰과 태블릿에서는 Android '기본 앱' 설정에서 기본 홈 앱으로 지정하세요.

### 방법 1: 직접 APK 다운로드

최신 APK 파일을 Android TV 또는 모바일 기기에 직접 다운로드합니다:

👉 **[Salsa TV 런처 최신 APK 다운로드](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Downloader 앱용 단축 링크 (AFTVnews 코드 8829018)**: [https://aftv.news/8829018](https://aftv.news/8829018) *(Downloader용 외부 단축 링크)*

**SHA-256 체크섬 (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### 방법 2: ADB를 통한 설치

```bash
# Android TV의 IP 주소에 연결
adb connect <YOUR_TV_IP_ADDRESS>:5555

# APK 파일 설치
adb install -r salsa-tv-launcher.apk
```

### 방법 3: 기본 홈 앱으로 설정

PC 없이 기기 내장 로컬 ADB 도구인 Launcher Manager를 사용합니다:

1. Salsa TV 런처 내 '설정 > 시스템 및 TV 바로가기'에서 Launcher Manager를 선택합니다. 스마트폰에서는 Android 시스템의 기본 앱 설정을 사용하세요.
2. 3단계 TV 안내를 따릅니다: 개발자 옵션 및 USB/네트워크 디버깅을 활성화하고, 연결을 누른 후(TV 화면에서 '항상 허용' 승인), 홈으로 설정(Set as HOME)을 누릅니다.

기기 원래의 런처를 비활성화하기 전에 보안 경고가 표시됩니다. 언제든지 클릭 한 번으로 기본 런처로 복원할 수 있습니다.

---

## 리모컨 단축키 안내

| 리모컨 키 | 동작 |
| :--- | :--- |
| **D-pad 방향키** | 앱, 채널, 설정 간 빠르고 부드러운 이동. |
| **OK / D-pad 중앙** | 선택한 앱 실행 또는 IPTV 채널 재생. |
| **OK 길게 누르기** | 앱 또는 채널 관리 메뉴 열기: 정렬, PIN 잠금, 숨김, 게임으로 이동, 앱 정보, 삭제. |
| **숫자 키 (0–9)** | 빠른 숫자 채널 전환: 홈 화면, 채널 목록 또는 플레이어에서 직접 IPTV 채널 번호로 이동. OK로 확정, Back으로 수정. |
| **메뉴 버튼 (☰)** | 컨텍스트 메뉴: 홈 화면에서는 설정 열기, IPTV 플레이어 내에서는 IPTV 설정 열기(INFO나 GUIDE는 오버레이 표시), 웹 및 게임 포털에서는 가상 마우스 전환. |
| **설정 키 (KEYCODE_SETTINGS)** | 상단 바 설정에 따라 제어 센터를 열거나 설정 화면으로 바로 이동. |
| **뒤로 가기 (Back)** | 이전 화면으로 돌아가기 또는 시스템 종료 없이 홈 화면 유지. |
| **더블 탭 (2×)** | 키즈 모드 보호: 설정, 메뉴, 프로필, IPTV 또는 OK 길게 누르기의 첫 번째 입력 시 2초간 힌트 표시. 2초 내 두 번째 입력 시 PIN 대화상자 표시. |

---

## 기술 사양

* **개발 언어**: [Kotlin](https://kotlinlang.org/)
* **UI 프레임워크**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **아키텍처**: Coroutines 및 StateFlow 기반 MVVM
* **이미지 로딩**: [Coil](https://coil-kt.github.io/coil/)
* **미디어 재생**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 지원 및 문의

Salsa TV 런처는 완전 무료입니다. 지원, 질문 또는 제안 사항이 있으시면 언제든지 이메일로 문의해 주세요: [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## 라이선스 및 저작권

기획 및 개발: © Osama Salsa. 이 저장소는 공식 빌드 APK, 다국어 문서, 변경 내역, 스크린샷 및 서명된 자동 업데이트 메타데이터(version.json)를 호스팅합니다.

## 자주 묻는 질문

### Salsa TV Launcher의 최신 버전은?
최신 버전은 **v6.15** (Build 90, `8.17 MB`)입니다.

### Downloader 코드로 설치하려면?
Downloader 앱에서 **`8829018`** (또는 `https://aftv.news/8829018`)을 입력해 **v6.15**을 설치하세요.

### 무료이고 광고 없이 IPTV를 지원하나요?
네, 무료·무광고·무추적이며 M3U/XMLTV EPG와 **33개 언어**를 지원합니다.

**키워드**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `downloader-8829018`, `4k-slideshow-wallpaper`, `salsa-tv-launcher`

*광고 없는 Android TV, Google TV, IPTV 런처 — 최신 버전: v6.15 (8.17 MB).*

---
<div align="center">
  <sub>전 세계 사용자에게 깔끔하고 빠르며 광고 없는 홈 화면 환경을 제공하기 위해 제작되었습니다.</sub>
</div>
