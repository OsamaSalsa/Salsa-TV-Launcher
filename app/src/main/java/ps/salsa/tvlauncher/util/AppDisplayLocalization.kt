package ps.salsa.tvlauncher.util

/**
 * Provides localized display names across all 21 supported languages for built-in portals
 * and ready-made web shortcuts whose titles adapt dynamically to the active app language.
 */
object AppDisplayLocalization {

    const val PKG_DOWNLOADER = "com.minidownloader.portal"
    const val PKG_SALSA_STORE = "ps.salsa.store.portal"
    const val PKG_YOUTUBE_BOOKMARK = "com.bookmark.preset_youtube.portal"
    const val PKG_TECHNOBALDY_BOOKMARK = "com.bookmark.preset_technobaldy.portal"
    const val PKG_FACEBOOK_BOOKMARK = "com.bookmark.preset_facebook.portal"
    const val PKG_GOOGLE_BOOKMARK = "com.bookmark.preset_google.portal"
    const val PKG_CRAZYGAMES_BOOKMARK = "com.bookmark.preset_crazygames.portal"
    const val PKG_POKI_BOOKMARK = "com.bookmark.preset_poki.portal"
    const val PKG_PLAYHOP_BOOKMARK = "com.bookmark.preset_playhop.portal"
    const val PKG_EASYGAMES_BOOKMARK = "com.bookmark.preset_easygames.portal"

    const val BOOKMARK_ID_YOUTUBE = "preset_youtube"
    const val BOOKMARK_ID_TECHNOBALDY = "preset_technobaldy"
    const val BOOKMARK_ID_FACEBOOK = "preset_facebook"
    const val BOOKMARK_ID_GOOGLE = "preset_google"
    const val BOOKMARK_ID_CRAZYGAMES = "preset_crazygames"
    const val BOOKMARK_ID_POKI = "preset_poki"
    const val BOOKMARK_ID_PLAYHOP = "preset_playhop"
    const val BOOKMARK_ID_EASYGAMES = "preset_easygames"

    private val downloaderByLang: Map<String, String> = mapOf(
        "en" to "Downloader",
        "ar" to "داونلودر",
        "de" to "Downloader",
        "el" to "Πρόγραμμα λήψης",
        "es" to "Descargador",
        "fa" to "دانلودر",
        "fr" to "Téléchargeur",
        "hi" to "डाउनलोडर",
        "id" to "Pengunduh",
        "in" to "Pengunduh",
        "it" to "Downloader",
        "ja" to "ダウンローダー",
        "ko" to "다운로더",
        "nl" to "Downloader",
        "pl" to "Pobieracz",
        "pt" to "Baixador",
        "ru" to "Загрузчик",
        "th" to "ตัวดาวน์โหลด",
        "tr" to "İndirici",
        "ur" to "ڈاؤن لوڈر",
        "vi" to "Trình tải xuống",
        "zh" to "下载器"
    )

    private val youtubeByLang: Map<String, String> = mapOf(
        "en" to "YouTube",
        "ar" to "يوتيوب",
        "de" to "YouTube",
        "el" to "ΓιουΤιούμπ",
        "es" to "YouTube",
        "fa" to "یوتیوب",
        "fr" to "YouTube",
        "hi" to "यूट्यूब",
        "id" to "YouTube",
        "in" to "YouTube",
        "it" to "YouTube",
        "ja" to "ユーチューブ",
        "ko" to "유튜브",
        "nl" to "YouTube",
        "pl" to "YouTube",
        "pt" to "YouTube",
        "ru" to "Ютуб",
        "th" to "ยูทูบ",
        "tr" to "YouTube",
        "ur" to "یوٹیوب",
        "vi" to "YouTube",
        "zh" to "油管 YouTube"
    )

    private val technoBaldyByLang: Map<String, String> = mapOf(
        "en" to "TechnoBaldy",
        "ar" to "تكنوبالدي",
        "de" to "TechnoBaldy",
        "el" to "ΤέκνοΜπάλντι",
        "es" to "TechnoBaldy",
        "fa" to "تکنوبالدی",
        "fr" to "TechnoBaldy",
        "hi" to "टेक्नोबाल्डी",
        "id" to "TechnoBaldy",
        "in" to "TechnoBaldy",
        "it" to "TechnoBaldy",
        "ja" to "テクノバルディ",
        "ko" to "테크노발디",
        "nl" to "TechnoBaldy",
        "pl" to "TechnoBaldy",
        "pt" to "TechnoBaldy",
        "ru" to "ТехноБалди",
        "th" to "เทคโนบัลดี",
        "tr" to "TechnoBaldy",
        "ur" to "ٹیکنو بالڈی",
        "vi" to "TechnoBaldy",
        "zh" to "科技秃叔 TechnoBaldy"
    )

    private val salsaStoreByLang: Map<String, String> = mapOf(
        "en" to "Salsa Store",
        "ar" to "متجر صلصة",
        "de" to "Salsa Store",
        "el" to "Κατάστημα Salsa",
        "es" to "Tienda Salsa",
        "fa" to "فروشگاه سالسا",
        "fr" to "Salsa Store",
        "hi" to "साल्सा स्टोर",
        "id" to "Salsa Store",
        "in" to "Salsa Store",
        "it" to "Salsa Store",
        "ja" to "Salsa ストア",
        "ko" to "Salsa 스토어",
        "nl" to "Salsa Store",
        "pl" to "Sklep Salsa",
        "pt" to "Loja Salsa",
        "ru" to "Магазин Salsa",
        "th" to "ร้านค้า Salsa",
        "tr" to "Salsa Mağaza",
        "ur" to "سالسا اسٹور",
        "vi" to "Cửa hàng Salsa",
        "zh" to "Salsa 应用商店"
    )

    private val facebookByLang: Map<String, String> = mapOf(
        "en" to "Facebook",
        "ar" to "فيسبوك",
        "de" to "Facebook",
        "el" to "Φέισμπουκ",
        "es" to "Facebook",
        "fa" to "فیسبوک",
        "fr" to "Facebook",
        "hi" to "फेसबुक",
        "id" to "Facebook",
        "in" to "Facebook",
        "it" to "Facebook",
        "ja" to "フェイスブック",
        "ko" to "페이스북",
        "nl" to "Facebook",
        "pl" to "Facebook",
        "pt" to "Facebook",
        "ru" to "Фейсбук",
        "th" to "เฟซบุ๊ก",
        "tr" to "Facebook",
        "ur" to "فیس بک",
        "vi" to "Facebook",
        "zh" to "脸书 Facebook"
    )

    private val googleByLang: Map<String, String> = mapOf(
        "en" to "Google",
        "ar" to "جوجل",
        "de" to "Google",
        "el" to "Γκούγκλ",
        "es" to "Google",
        "fa" to "گوگل",
        "fr" to "Google",
        "hi" to "गूगल",
        "id" to "Google",
        "in" to "Google",
        "it" to "Google",
        "ja" to "グーグル",
        "ko" to "구글",
        "nl" to "Google",
        "pl" to "Google",
        "pt" to "Google",
        "ru" to "Гугл",
        "th" to "กูเกิล",
        "tr" to "Google",
        "ur" to "گوگل",
        "vi" to "Google",
        "zh" to "谷歌 Google"
    )

    private val crazyGamesByLang: Map<String, String> = mapOf(
        "en" to "CrazyGames",
        "ar" to "كريزي جيمز",
        "fa" to "کریزی گیمز",
        "ur" to "کریزی گیمز",
        "hi" to "क्रेज़ी गेम्स",
        "ru" to "CrazyGames",
        "ja" to "クレイジーゲームズ",
        "ko" to "크레이지게임즈",
        "th" to "เครซี่เกมส์",
        "el" to "CrazyGames",
        "zh" to "疯狂游戏 CrazyGames"
    )

    private val pokiByLang: Map<String, String> = mapOf(
        "en" to "Poki",
        "ar" to "بوكي",
        "fa" to "پوکی",
        "ur" to "پوکی",
        "hi" to "पोकी",
        "ru" to "Поки",
        "ja" to "ポキ",
        "ko" to "포키",
        "th" to "โปกิ",
        "el" to "Poki",
        "zh" to "Poki 小游戏"
    )

    private val playhopByLang: Map<String, String> = mapOf(
        "en" to "Playhop",
        "ar" to "بلاي هوب",
        "fa" to "پلی‌هاپ",
        "ur" to "پلے ہاپ",
        "hi" to "प्लेहॉप",
        "ru" to "Плейхоп",
        "ja" to "プレイホップ",
        "ko" to "플레이홉",
        "th" to "เพลย์ฮอป",
        "el" to "Playhop",
        "zh" to "Playhop 游戏"
    )

    private val easyGamesByLang: Map<String, String> = mapOf(
        "en" to "EasyGames",
        "ar" to "إيزي جيمز",
        "fa" to "ایزی گیمز",
        "ur" to "ایزی گیمز",
        "hi" to "ईज़ी गेम्स",
        "ru" to "EasyGames",
        "ja" to "イージーゲームズ",
        "ko" to "이지게임즈",
        "th" to "อีซี่เกมส์",
        "el" to "EasyGames",
        "zh" to "EasyGames 小游戏"
    )

    fun downloaderLabel(languageCode: String): String {
        val eff = LocaleHelper.getEffectiveLanguage(languageCode)
        return downloaderByLang[eff] ?: "Downloader"
    }

    fun youtubeLabel(languageCode: String): String {
        val eff = LocaleHelper.getEffectiveLanguage(languageCode)
        return youtubeByLang[eff] ?: "YouTube"
    }

    fun technoBaldyLabel(languageCode: String): String {
        val eff = LocaleHelper.getEffectiveLanguage(languageCode)
        return technoBaldyByLang[eff] ?: "TechnoBaldy"
    }

    fun salsaStoreLabel(languageCode: String): String {
        val eff = LocaleHelper.getEffectiveLanguage(languageCode)
        return salsaStoreByLang[eff] ?: "Salsa Store"
    }

    fun facebookLabel(languageCode: String): String {
        val eff = LocaleHelper.getEffectiveLanguage(languageCode)
        return facebookByLang[eff] ?: "Facebook"
    }

    fun googleLabel(languageCode: String): String {
        val eff = LocaleHelper.getEffectiveLanguage(languageCode)
        return googleByLang[eff] ?: "Google"
    }

    fun crazyGamesLabel(languageCode: String): String {
        val eff = LocaleHelper.getEffectiveLanguage(languageCode)
        return crazyGamesByLang[eff] ?: "CrazyGames"
    }

    fun pokiLabel(languageCode: String): String {
        val eff = LocaleHelper.getEffectiveLanguage(languageCode)
        return pokiByLang[eff] ?: "Poki"
    }

    fun playhopLabel(languageCode: String): String {
        val eff = LocaleHelper.getEffectiveLanguage(languageCode)
        return playhopByLang[eff] ?: "Playhop"
    }

    fun easyGamesLabel(languageCode: String): String {
        val eff = LocaleHelper.getEffectiveLanguage(languageCode)
        return easyGamesByLang[eff] ?: "EasyGames"
    }

    fun resolveLocalizedAppLabel(
        packageName: String,
        rawLabel: String,
        languageCode: String
    ): String {
        return when (packageName) {
            PKG_DOWNLOADER -> downloaderLabel(languageCode)
            PKG_SALSA_STORE -> salsaStoreLabel(languageCode)
            PKG_YOUTUBE_BOOKMARK -> youtubeLabel(languageCode)
            PKG_TECHNOBALDY_BOOKMARK -> technoBaldyLabel(languageCode)
            PKG_FACEBOOK_BOOKMARK -> facebookLabel(languageCode)
            PKG_GOOGLE_BOOKMARK -> googleLabel(languageCode)
            PKG_CRAZYGAMES_BOOKMARK -> crazyGamesLabel(languageCode)
            PKG_POKI_BOOKMARK -> pokiLabel(languageCode)
            PKG_PLAYHOP_BOOKMARK -> playhopLabel(languageCode)
            PKG_EASYGAMES_BOOKMARK -> easyGamesLabel(languageCode)
            else -> rawLabel
        }
    }

    fun resolveLocalizedBookmarkTitle(
        bookmarkId: String,
        rawTitle: String,
        languageCode: String
    ): String {
        return when (bookmarkId) {
            BOOKMARK_ID_YOUTUBE -> youtubeLabel(languageCode)
            BOOKMARK_ID_TECHNOBALDY -> technoBaldyLabel(languageCode)
            BOOKMARK_ID_FACEBOOK -> facebookLabel(languageCode)
            BOOKMARK_ID_GOOGLE -> googleLabel(languageCode)
            BOOKMARK_ID_CRAZYGAMES -> crazyGamesLabel(languageCode)
            BOOKMARK_ID_POKI -> pokiLabel(languageCode)
            BOOKMARK_ID_PLAYHOP -> playhopLabel(languageCode)
            BOOKMARK_ID_EASYGAMES -> easyGamesLabel(languageCode)
            else -> rawTitle
        }
    }

    val allDownloaderNames: Set<String> = (downloaderByLang.values + listOf(
        "Downloader", "Mini Downloader", "داونلودر", "دونلودر", "دنلودر", "ميني داونلودر", "تنزيل", "تحميل"
    )).toSet()

    val allYouTubeNames: Set<String> = (youtubeByLang.values + listOf(
        "YouTube", "YouTube TV", "MiniTube", "يوتيوب", "يوتوب", "يوتيوب تي في"
    )).toSet()

    val allTechnoBaldyNames: Set<String> = (technoBaldyByLang.values + listOf(
        "TechnoBaldy", "Techno Baldy", "تكنوبالدي", "تكنو بالدي", "تيكנו بالدي", "تيكنو بالدي", "تكنوبلدي", "تكنو بلدي"
    )).toSet()

    val allSalsaStoreNames: Set<String> = (salsaStoreByLang.values + listOf(
        "Salsa Store", "Store", "متجر صلصة", "متجر صلصه", "صلصة ستور", "صلصه ستور", "ستور", "سوق"
    )).toSet()

    val allFacebookNames: Set<String> = (facebookByLang.values + listOf(
        "Facebook", "FB", "فيسبوك", "فيس بوك", "فيس"
    )).toSet()

    val allGoogleNames: Set<String> = (googleByLang.values + listOf(
        "Google", "جوجل", "قوقل", "غوغل"
    )).toSet()

    val allGamePortalNames: Set<String> = (
        crazyGamesByLang.values +
            pokiByLang.values +
            playhopByLang.values +
            easyGamesByLang.values +
            listOf("CrazyGames", "Poki", "Playhop", "EasyGames")
    ).toSet()
}
