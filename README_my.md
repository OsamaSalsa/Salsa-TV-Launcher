[English](README.md) | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | **မြန်မာ** | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![ပင်မမျက်နှာပြင်](docs/screenshots/home_my.jpg)

![အသုံးပြုမည့်စနစ် ရွေးချယ်ပါ - TV သို့မဟုတ် မိုဘိုင်း](docs/screenshots/mode_selection.png)

**Jetpack Compose ဖြင့် တည်ဆောက်ထားသော ခေတ်မီ၊ စိတ်ကြိုက်ပြင်ဆင်နိုင်ပြီး မြန်ဆန်၍ ကြော်ငြာမပါသော Android TV နှင့် မိုဘိုင်း Launcher & Media Center။**  
*အက်ပ်များ၊ တိုက်ရိုက် IPTV၊ ဂိမ်းပေါ်တယ်များနှင့် တိုက်ရိုက်သတင်းအချက်အလက် ဒက်ရှ်ဘုတ်များကို တစ်နေရာတည်းတွင် စုစည်းပေးထားပါသည်။*

✅ **Android 8.0+ နှင့် ကိုက်ညီသည် (Android TV, Google TV, TV Box များနှင့် ဖုန်း/တက်ဘလက်များ)**

[![Android](https://img.shields.io/badge/Platform-Android%20TV%20%26%20Mobile-green.svg?style=for-the-badge&logo=android)](https://developer.android.com/tv)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-5.35-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/OsamaSalsa/Salsa-TV-Launcher/total?style=for-the-badge&logo=github&label=Downloads&color=FF0055)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)
[![Clean & Fast](https://img.shields.io/badge/Performance-Fast%20%26%20Lightweight-FFD700.svg?style=for-the-badge&logo=speedtest)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Ad-Free](https://img.shields.io/badge/Launcher-Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)

---

</div>

## 🚀 အဓိက ပါဝင်သော လုပ်ဆောင်ချက်များ

1. **📺 ပေါင်းစည်းထားသော IPTV နှင့် အကြိုက်ဆုံးလိုင်းများ**: ဘာသာစကားအလိုက် အလိုအလျောက်ရွေးချယ်သည့် M3U / `XMLTV EPG` ပလေယာ၊ ပင်မစာမျက်နှာမှ ၁-ချက်နှိပ် အကြိုက်ဆုံးလိုင်းများနှင့် ဂဏန်းခလုတ် `0–9` လိုင်းပြောင်းစနစ်။
2. **🎥 ဘာသာစကားစုံ YouTube TV (TV & Mobile)**: H.264 / `SurfaceView` တည်ငြိမ်မှုနှင့် ဘာသာစကား ၃၂ မျိုးဖြင့် အပြည့်အဝ အသုံးပြုနိုင်မှု။
3. **📥 Downloader**: ဘာသာစကား ၃၂ မျိုးဖြင့် APK နှင့် ဖိုင်များကို မြန်ဆန်စွာ ဒေါင်းလုဒ်လုပ်၍ `Downloads` သို့ သိမ်းဆည်းတပ်ဆင်နိုင်မှု။
4. **🛒 Live Store**: အမျိုးအစား ၉ ခုဖြင့် အွန်လိုင်းမှ အက်ပ်များ၊ **ဝဘ်ဘရောက်ဇာများ**နှင့် **ဆိုရှယ်မီဒီယာ** အက်ပ်များ။
5. **🕹️ ချက်ချင်းကစားနိုင်သော ဂိမ်းပေါ်တယ် ၄ ခု**: **CrazyGames**, **Poki**, **Playhop** နှင့် **EasyGames** တို့တွင် Virtual Mouse ဖြင့် HTML5 ဂိမ်းများ။
6. **🛡️ AdGuard DNS ကာကွယ်မှု**: **ကြော်ငြာနှင့် ခြေရာခံမှု ပိတ်ဆို့ခြင်း** သို့မဟုတ် **PIN ဖြင့် မိသားစုကာကွယ်ရေးစနစ်**။
7. **🎙️ အသံနှင့် စာသား ရှာဖွေမှု (`🎤`)**: ဘာသာစကား ၃၂ မျိုးဖြင့် အက်ပ်များ၊ IPTV လိုင်းများ၊ Store နှင့် ဝဘ်ကို တစ်ပြိုင်နက် ရှာဖွေနိုင်မှု။

---

> 📜 ဗားရှင်းမှတ်တမ်းအပြည့်အစုံကို **[CHANGELOG.md](CHANGELOG.md)** နှင့် **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)** တွင် ကြည့်ရှုပါ။

---

## 🏠 ပင်မမျက်နှာပြင်၊ စိတ်ကြိုက်ပြင်ဆင်မှုနှင့် မိုဘိုင်းစနစ်

* **သန့်ရှင်းသော Flat ဒီဇိုင်း**: အရိပ်မပါဘဲ ကြည်လင်ပြတ်သားသော ဘောင်များ၊ **`OK` ကို ဖိနှိပ်၍** သို့မဟုတ် **ဆွဲရွှေ့၍** စီစဉ်နိုင်မှု၊ **တစ်တန်းလျှင် ၃–၇ ခု**၊ ဖန်သားပွင့်လင်းမြင်သာမှု (10%–100%) နှင့် **Material You**။
* **ဘာသာစကား ၃၂ မျိုး နာရီ၊ ရက်စွဲနှင့် နှုတ်ခွန်းဆက်စကား** အပြင် **ပင်မစာမျက်နှာအောက်ခြေ တိုက်ရိုက်သတင်းဘား**။

---

## 🌙 စမတ် Screensaver စနစ်

* **စနစ် ၅ မျိုး**: **နာရီ (Theme ၈ မျိုး)**, **4K နောက်ခံပုံ**, **ဗီဒီယို & USB ဗီဒီယို**, **ဓာတ်ပုံ Slideshow** နှင့် **တိုက်ရိုက်သတင်း/စာသား (Theme ၁၂ မျိုး)** (အသံဖတ်စနစ် TTS ပါဝင်သည်)။

---

## 🔒 ပရိုဖိုင်များ၊ ကလေးစနစ်နှင့် စနစ်ကိရိယာများ

* **သီးခြားပရိုဖိုင်များ** (**ဖွင့် / PIN လော့ခ် / ဝှက်** ထိန်းချုပ်မှု), **ကလေးစနစ် (Theme ၄ မျိုး)**, ကုဒ်ဝှက်ထားသော JSON Backup, သိုလှောင်မှုမန်နေဂျာ နှင့် **Launcher Manager (Local ADB)**။

---

## 🌐 တိုက်ရိုက် ဒက်ရှ်ဘုတ် ၄ ခု

* **🌤️ မိုးလေဝသစင်တာ**: ၇ ရက်နှင့် နာရီအလိုက် ခန့်မှန်းချက်၊ မြို့ရှာဖွေမှုနှင့် GPS (`°C` / `°F`)။
* **📰 သတင်းစင်တာ**: မြန်မာသတင်းရင်းမြစ်များ အပါအဝင် ဘာသာစကား ၃၂ မျိုးဖြင့် ကဏ္ဍ ၅ ခု နှင့် **အသံဖတ်စနစ် (TTS)**။
* **💹 စီးပွားရေး ဒက်ရှ်ဘုတ်**: စတော့ညွှန်းကိန်းများ၊ ငွေလဲနှုန်း၊ ရွှေ/ရေနံ/ခရစ်ပတိုနှင့် စီးပွားရေးပြက္ခဒိန်။
* **🏆 အားကစား ၉ မျိုး စင်တာ (365Scores)**: တိုက်ရိုက်ရလဒ်များ၊ အဆင့်ဇယားများနှင့် IPTV အားကစားလိုင်းများ။

---

## 📥 APK ဒေါင်းလုဒ်နှင့် တပ်ဆင်ခြင်း

👉 **[နောက်ဆုံးထွက် Salsa TV Launcher APK ဒေါင်းလုဒ်လုပ်ရန်](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **Downloader ကုဒ်အတို (AFTVnews `8829018`)**: **[https://aftv.news/8829018](https://aftv.news/8829018)**

```bash
adb connect <YOUR_TV_IP_ADDRESS>:5555
adb install -r salsa-tv-launcher.apk
```

---

## 📬 ဆက်သွယ်ရန်

ဆက်သွယ်ရန်: 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com) — **© Osama Salsa**.

<div align="center">
  <sub>ကမ္ဘာတစ်ဝှမ်း မြန်ဆန်သန့်ရှင်းပြီး ကြော်ငြာမပါသော Launcher အတွေ့အကြုံအတွက် ❤️ ဖြင့် ဖန်တီးထားပါသည်။</sub>
</div>
