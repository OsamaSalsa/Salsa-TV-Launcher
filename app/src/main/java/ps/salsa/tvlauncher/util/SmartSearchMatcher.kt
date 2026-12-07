package ps.salsa.tvlauncher.util

import ps.salsa.tvlauncher.data.model.AppItem
import ps.salsa.tvlauncher.data.model.IptvChannel
import java.text.Normalizer
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

/**
 * Smart multilingual, cross-script, and typo-tolerant search matcher for Apps, Web Portals,
 * Built-in Tools, and IPTV Channels.
 */
object SmartSearchMatcher {

    private data class AliasGroup(
        val id: String,
        val terms: Set<String>
    )

    private val aliasGroups: List<AliasGroup> = listOf(
        AliasGroup(
            id = "youtube",
            terms = (AppDisplayLocalization.allYouTubeNames + setOf(
                "youtube", "youtube tv", "yt", "ytb", "minitube", "tube",
                "يوتيوب", "يوتوب", "يتوب", "يوتيو", "يوتيويب", "يو تيوب", "اليوتيوب", "اليوتوب",
                "یوتیوب", "یوٹیوب", "यूट्यूब", "ютуб", "ユーチューブ", "유튜브", "ยูทูบ", "油管",
                "γιουτιουμπ"
            )).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "downloader",
            terms = (AppDisplayLocalization.allDownloaderNames + setOf(
                "downloader", "mini downloader", "download", "downloads", "aftv", "apk downloader",
                "داونلودر", "دونلودر", "دنلودر", "داون لودر", "دون لودر", "ميني داونلودر",
                "الداونلودر", "تنزيل", "تحميل", "التنزيل", "التحميل", "التنزيلات", "المحمل",
                "telechargeur", "téléchargeur", "descargador", "indirici", "загрузчик",
                "pobieracz", "baixador", "pengunduh", "دانلودر", "ڈاؤن لوڈر", "डाउनलोडर",
                "ダウンローダー", "다운로더", "下载器", "ตัวดาวน์โหลด", "προγραμμα ληψης"
            )).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "salsa_store",
            terms = (AppDisplayLocalization.allSalsaStoreNames + setOf(
                "salsa store", "store", "app store", "market", "apps", "salsa",
                "متجر", "المتجر", "متجر صلصة", "متجر صلصه", "صلصة ستور", "صلصه ستور", "ستور", "سوق",
                "tienda", "boutique", "магазин", "mağaza", "magaza", "스토어", "ストア", "商店", "فروشگاه"
            )).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "facebook",
            terms = (AppDisplayLocalization.allFacebookNames + setOf(
                "facebook", "fb", "face book",
                "فيسبوك", "فيس بوك", "فاس بوك", "فس بوك", "الفيسبوك", "الفيس", "فيس",
                "فیسبوک", "فیس بک", "фейсбук", "페이스북", "フェイスブック", "फेसबुक"
            )).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "google",
            terms = (AppDisplayLocalization.allGoogleNames + setOf(
                "google", "search", "web",
                "جوجل", "قوقل", "غوغل", "جوجل بحث", "بحث",
                "گوگل", "गुगल", "グーグル", "구글", "гугл", "谷歌"
            )).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "technobaldy",
            terms = (AppDisplayLocalization.allTechnoBaldyNames + setOf(
                "technobaldy", "techno baldy", "تكنو بالدي", "تكنوبالدي", "تيكנו بالدي",
                "تيكنو بالدي", "تكنوبلدي", "تكنو بلدي"
            )).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "games",
            terms = (AppDisplayLocalization.allGamePortalNames + setOf(
                "games", "game", "gaming", "crazygames", "poki", "playhop", "easygames",
                "العاب", "ألعاب", "لعبة", "لعبه", "جيمز", "بوكي", "كريزي جيمز", "بلاي هوب", "ايزي جيمز",
                "jeux", "juegos", "spiele", "игры", "oyun", "oyunlar", "게임", "ゲーム", "游戏"
            )).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "netflix",
            terms = setOf(
                "netflix", "نتفلكس", "نتفليكس", "نيتفلكس", "нетфликс", "ネットフリックス", "넷플릭스"
            ).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "shahid",
            terms = setOf("shahid", "شاهد", "ام بي سي شاهد").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "spotify",
            terms = setOf("spotify", "سبوتيفاي", "سبوتفاي", "سبوتيفي").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "disney",
            terms = setOf("disney", "disney+", "ديزني", "ديزني بلس").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "prime_video",
            terms = setOf("prime video", "amazon prime", "برايم فيديو", "امازون برايم").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "kodi",
            terms = setOf("kodi", "كودي").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "vlc",
            terms = setOf("vlc", "في ال سي").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "plex",
            terms = setOf("plex", "بليكس", "بلكس").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "tiktok",
            terms = setOf("tiktok", "tik tok", "تيك توك", "تيكتوك").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "instagram",
            terms = setOf("instagram", "insta", "انستقرام", "انستغرام", "انستا").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "telegram",
            terms = setOf("telegram", "تليجرام", "تلغرام", "تليغرام").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "chrome",
            terms = setOf("chrome", "browser", "كروم", "جوجل كروم", "متصفح").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "mbc",
            terms = setOf("mbc", "ام بي سي", "إم بي سي").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "bein",
            terms = setOf("bein", "bein sports", "بي ان", "بين سبورت", "بي ان سبورت").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "jazeera",
            terms = setOf("jazeera", "al jazeera", "aljazeera", "الجزيرة", "جزيره", "الجزيره").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "arabiya",
            terms = setOf("arabiya", "al arabiya", "alarabiya", "العربية", "عربيه", "العربيه").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "rotana",
            terms = setOf("rotana", "روتانا").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "spacetoon",
            terms = setOf("spacetoon", "space toon", "سبيستون", "سبيس تون").map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "sports",
            terms = setOf(
                "sport", "sports", "football", "soccer",
                "رياضة", "رياضه", "الرياضة", "الرياضية", "الرياضيه", "سبورت", "كرة", "كورة"
            ).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "news",
            terms = setOf(
                "news", "akhbar", "أخبار", "اخبار", "الاخبار", "الإخبارية", "نيوز"
            ).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "kids",
            terms = setOf(
                "kids", "kid", "cartoon", "children", "anime",
                "أطفال", "اطفال", "الاطفال", "كرتون", "انمي", "كيدز"
            ).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "movies",
            terms = setOf(
                "movie", "movies", "cinema", "film", "films", "aflam",
                "أفلام", "افلام", "الأفلام", "موفيز", "سينما", "فيلم"
            ).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "quran",
            terms = setOf(
                "quran", "koran", "islamic", "religion", "sunnah", "almajd", "iqraa",
                "قرآن", "قران", "القرآن", "القران", "قران كريم", "القران الكريم", "ديني", "اسلامي", "إسلامية", "دينية", "المجد", "اقرأ", "السنة"
            ).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "documentary",
            terms = setOf(
                "documentary", "doc", "docs", "natgeo", "national geographic", "discovery", "history", "science",
                "وثائقي", "وثائقية", "الوثائقية", "ناشونال جيوغرافيك", "ديسكفري", "علوم", "طبيعة", "تاريخ"
            ).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "drama",
            terms = setOf(
                "drama", "series", "show", "shows",
                "دراما", "مسلسلات", "مسلسل", "حكايات"
            ).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "music",
            terms = setOf(
                "music", "musical", "songs", "song", "audio", "radio", "fm",
                "موسيقى", "موسيقيه", "اغاني", "أغاني", "مزيكا", "طرب", "راديو", "اذاعة"
            ).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "entertainment",
            terms = setOf(
                "entertainment", "general", "variety", "comedy", "fun",
                "ترفيه", "ترفيهي", "منوعات", "عامة", "كوميدي", "كوميديا", "وناسة"
            ).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "cooking",
            terms = setOf(
                "cooking", "cook", "food", "kitchen", "fatafeat", "chef",
                "طبخ", "مطبخ", "طعام", "أكل", "فتافيت", "شيف"
            ).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "weather",
            terms = setOf(
                "weather", "forecast", "climate", "طقس", "الطقس", "أحوال الطقس", "الأرصاد"
            ).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "broadcasters_news",
            terms = setOf(
                "bbc", "cnn", "sky news", "skynews", "france24", "france 24", "alhadath", "al hadath", "asharq", "alaraby",
                "بي بي سي", "سي ان ان", "سكاي نيوز", "فرانس 24", "الحدث", "الشرق", "العربي", "التلفزيون العربي"
            ).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "settings",
            terms = setOf(
                "settings", "setting", "config", "الاعدادات", "الإعدادات", "اعدادات", "إعدادات", "سيتينج", "ستينج",
                "paramètres", "parametres", "impostazioni", "ajustes", "настройки",
                "einstellungen", "设置", "設定", "설정", "सेटिंग्स",
                "configurações", "definições", "ayarlar", "pengaturan", "setelan",
                "ترتیبات", "تنظیمات", "ustawienia", "instellingen", "cài đặt", "การตั้งค่า", "ρυθμίσεις"
            ).map { normalizeBase(it) }.toSet()
        ),
        AliasGroup(
            id = "iptv",
            terms = setOf(
                "iptv", "tv", "live tv", "channels", "اي بي تي في",
                "تلفزيون", "التلفزيون", "تلفاز", "التلفاز", "بث مباشر", "قنوات", "القنوات",
                "fernsehen", "sender", "电视", "直播", "テレビ", "ライブ", "티비", "방송", "टीवी", "चैनल",
                "canais", "televisão", "canlı tv", "kanallar", "saluran tv",
                "ٹی وی", "چینلز", "تلویزیون", "کانال‌ها", "telewizja", "kanały", "zenders", "truyền hình", "ทีวี", "τηλεόραση", "κανάλια"
            ).map { normalizeBase(it) }.toSet()
        )
    )

    private val settingsAliases: Set<String> = aliasGroups.first { it.id == "settings" }.terms
    private val iptvAliases: Set<String> = aliasGroups.first { it.id == "iptv" }.terms

    /**
     * Normalizes Latin accents, Arabic/Persian/Urdu letter variants, tashkeel, numerals,
     * and punctuation for cross-script & forgiving search.
     */
    fun normalizeBase(raw: String): String {
        if (raw.isBlank()) return ""
        val decomposed = Normalizer.normalize(raw, Normalizer.Form.NFKD)
        val sb = StringBuilder(decomposed.length)
        var lastWasSpace = true
        for (ch in decomposed) {
            val type = Character.getType(ch)
            // Strip combining diacritics, Arabic harakat/tashkeel, and tatweel
            if (type == Character.NON_SPACING_MARK.toInt() ||
                type == Character.COMBINING_SPACING_MARK.toInt() ||
                type == Character.ENCLOSING_MARK.toInt() ||
                ch == '\u0640'
            ) {
                continue
            }
            val mapped = when (ch) {
                'أ', 'إ', 'آ', 'ٱ' -> 'ا'
                'ى', 'ی', 'ئ' -> 'ي'
                'ة' -> 'ه'
                'ؤ' -> 'و'
                'ک', 'ك' -> 'ك'
                'گ' -> 'ك'
                'پ' -> 'ب'
                'چ' -> 'ج'
                'ژ' -> 'ز'
                'ڤ' -> 'ف'
                'ڨ' -> 'ق'
                in '٠'..'٩' -> ('0'.code + (ch.code - '٠'.code)).toChar()
                in '۰'..'۹' -> ('0'.code + (ch.code - '۰'.code)).toChar()
                else -> ch.lowercaseChar()
            }
            val isWordChar = Character.isLetterOrDigit(mapped)
            if (isWordChar) {
                sb.append(mapped)
                lastWasSpace = false
            } else if (!lastWasSpace) {
                sb.append(' ')
                lastWasSpace = true
            }
        }
        return sb.toString().trim()
    }

    /**
     * Strips leading Arabic definite article "ال" from words (len > 3) to match e.g. "اليوتيوب" <-> "يوتيوب".
     */
    fun stripArabicDefiniteArticle(normalized: String): String {
        if (normalized.isBlank()) return ""
        return normalized.split(' ').joinToString(" ") { word ->
            if (word.startsWith("ال") && word.length > 3) word.substring(2) else word
        }
    }

    /**
     * Collapses consecutive duplicate letters (e.g. "يوتيوووب" -> "يوتيوب", "downlload" -> "download")
     * for forgiving spelling and voice elongation tolerance.
     */
    fun collapseRepeatedChars(text: String): String {
        if (text.length <= 1) return text
        val sb = StringBuilder(text.length)
        var prev = '\u0000'
        for (ch in text) {
            if (ch != prev) {
                sb.append(ch)
                prev = ch
            }
        }
        return sb.toString()
    }

    /**
     * Converts both Latin and Arabic/Persian/Urdu scripts into a shared phonetic skeleton so
     * cross-script queries like "يوتيوب" <-> "youtube", "داونلودر" <-> "downloader",
     * "الجزيرة" <-> "aljazeera", "بي ان سبورت" <-> "beinsports" match even when misspelled.
     */
    fun toPhoneticSkeleton(raw: String): String {
        val norm = stripArabicDefiniteArticle(normalizeBase(raw))
        if (norm.isBlank()) return ""
        val out = StringBuilder(norm.length)
        var i = 0
        while (i < norm.length) {
            val ch = norm[i]
            if (ch == ' ') {
                i++
                continue
            }
            if (ch.isDigit()) {
                out.append(ch)
                i++
                continue
            }
            // Handle common Latin digraphs
            if (i + 1 < norm.length) {
                val two = norm.substring(i, i + 2)
                when (two) {
                    "sh" -> {
                        out.append('S')
                        i += 2
                        continue
                    }
                    "ch" -> {
                        out.append('j')
                        i += 2
                        continue
                    }
                    "th" -> {
                        out.append('t')
                        i += 2
                        continue
                    }
                    "kh" -> {
                        out.append('k')
                        i += 2
                        continue
                    }
                    "ph" -> {
                        out.append('f')
                        i += 2
                        continue
                    }
                    "gh" -> {
                        out.append('g')
                        i += 2
                        continue
                    }
                    "oo", "ou" -> {
                        out.append('u')
                        i += 2
                        continue
                    }
                    "ee", "ea", "ie", "ei" -> {
                        out.append('i')
                        i += 2
                        continue
                    }
                }
            }
            when (ch) {
                // Vowels & soft glides
                'a', 'e', 'i', 'o', 'u', 'y', 'ا', 'و', 'ي', 'ع' -> {
                    // Preserve prominent 'y' at word start / standalone glide, ignore short interior vowels for typo tolerance
                    if (ch == 'y' || ch == 'ي' || ch == 'w' || ch == 'و') {
                        val mapped = if (ch == 'ي' || ch == 'y') 'y' else 'w'
                        if (out.isEmpty()) out.append(mapped)
                    }
                }
                'w' -> if (out.isEmpty()) out.append('w')
                'b', 'p', 'ب' -> out.append('b')
                'c', 'k', 'q', 'ك', 'ق' -> out.append('k')
                'd', 'د', 'ض', 'ذ' -> out.append('d')
                'f', 'v', 'ف' -> out.append('f')
                'g', 'غ' -> out.append('g')
                'h', 'ح', 'ه' -> out.append('h')
                'j', 'ج' -> out.append('j')
                'x', 'خ' -> out.append('k')
                'l', 'ل' -> out.append('l')
                'm', 'م' -> out.append('m')
                'n', 'ن' -> out.append('n')
                'r', 'ر' -> out.append('r')
                's', 'z', 'س', 'ص', 'ث', 'ز', 'ظ' -> out.append('s')
                't', 'ت', 'ط' -> out.append('t')
                'ش' -> out.append('S')
                else -> out.append(ch)
            }
            i++
        }
        return collapseRepeatedChars(out.toString())
    }

    /**
     * Damerau-Levenshtein edit distance supporting adjacent character swaps as 1 edit.
     */
    fun damerauLevenshtein(a: String, b: String): Int {
        val lenA = a.length
        val lenB = b.length
        if (lenA == 0) return lenB
        if (lenB == 0) return lenA
        if (a == b) return 0

        val dp = Array(lenA + 1) { IntArray(lenB + 1) }
        for (i in 0..lenA) dp[i][0] = i
        for (j in 0..lenB) dp[0][j] = j

        for (i in 1..lenA) {
            for (j in 1..lenB) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                var best = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    best = min(best, dp[i - 2][j - 2] + 1)
                }
                dp[i][j] = best
            }
        }
        return dp[lenA][lenB]
    }

    private fun maxAllowedEdits(len: Int): Int = when {
        len <= 2 -> 0
        len <= 5 -> 1
        len <= 9 -> 2
        else -> 3
    }

    fun collectAppCandidates(app: AppItem): List<String> {
        val list = ArrayList<String>(16)
        list.add(app.label)
        list.add(app.packageName)
        when (app.packageName) {
            AppDisplayLocalization.PKG_YOUTUBE_BOOKMARK -> {
                list.addAll(AppDisplayLocalization.allYouTubeNames)
            }
            AppDisplayLocalization.PKG_DOWNLOADER -> {
                list.addAll(AppDisplayLocalization.allDownloaderNames)
            }
            AppDisplayLocalization.PKG_TECHNOBALDY_BOOKMARK -> {
                list.addAll(AppDisplayLocalization.allTechnoBaldyNames)
            }
            AppDisplayLocalization.PKG_SALSA_STORE -> {
                list.addAll(AppDisplayLocalization.allSalsaStoreNames)
            }
            AppDisplayLocalization.PKG_FACEBOOK_BOOKMARK -> {
                list.addAll(AppDisplayLocalization.allFacebookNames)
            }
            AppDisplayLocalization.PKG_GOOGLE_BOOKMARK -> {
                list.addAll(AppDisplayLocalization.allGoogleNames)
            }
            AppDisplayLocalization.PKG_CRAZYGAMES_BOOKMARK,
            AppDisplayLocalization.PKG_POKI_BOOKMARK,
            AppDisplayLocalization.PKG_PLAYHOP_BOOKMARK,
            AppDisplayLocalization.PKG_EASYGAMES_BOOKMARK -> {
                list.addAll(AppDisplayLocalization.allGamePortalNames)
            }
        }
        return list
    }

    fun scoreAppMatch(app: AppItem, rawQuery: String): Int {
        val queryNorm = normalizeBase(rawQuery)
        if (queryNorm.isEmpty()) return 100
        return scoreQueryAgainstCandidates(queryNorm, collectAppCandidates(app))
    }

    fun scoreChannelMatch(channel: IptvChannel, rawQuery: String): Int {
        val queryNorm = normalizeBase(rawQuery)
        if (queryNorm.isEmpty()) return 100
        return scoreQueryAgainstCandidates(
            queryNorm,
            listOf(channel.name, channel.groupTitle)
        )
    }

    fun isSettingsCommandQuery(rawQuery: String): Boolean {
        val q = normalizeBase(rawQuery)
        if (q.isBlank()) return false
        return matchesAliasSet(q, settingsAliases)
    }

    fun isIptvCommandQuery(rawQuery: String): Boolean {
        val q = normalizeBase(rawQuery)
        if (q.isBlank()) return false
        return matchesAliasSet(q, iptvAliases)
    }

    private fun matchesAliasSet(queryNorm: String, aliases: Set<String>): Boolean {
        val qStripped = stripArabicDefiniteArticle(queryNorm)
        val qCollapsed = collapseRepeatedChars(qStripped)
        for (alias in aliases) {
            val aStripped = stripArabicDefiniteArticle(alias)
            if (qStripped == aStripped || qCollapsed == aStripped) return true
            if (qStripped.length >= 4 && aStripped.length >= 4) {
                val maxDist = if (min(qStripped.length, aStripped.length) >= 6) 2 else 1
                if (abs(qStripped.length - aStripped.length) <= maxDist &&
                    damerauLevenshtein(qStripped, aStripped) <= maxDist
                ) {
                    return true
                }
            }
        }
        return false
    }

    fun scoreQueryAgainstCandidates(rawOrNormQuery: String, candidates: List<String>): Int {
        val queryNorm = normalizeBase(rawOrNormQuery)
        if (queryNorm.isEmpty()) return 100

        val qStripped = stripArabicDefiniteArticle(queryNorm)
        val qCompact = qStripped.replace(" ", "")
        val qCollapsed = collapseRepeatedChars(qCompact)
        val qTokens = qStripped.split(' ').filter { it.isNotEmpty() }
        val qSkeleton = toPhoneticSkeleton(qStripped)

        // Expand query via any matching semantic/multilingual alias groups
        val matchedAliasGroupTerms = collectMatchingAliasGroupTerms(qStripped, qCollapsed, qTokens)

        var bestScore = 0
        for (rawCandidate in candidates) {
            if (rawCandidate.isBlank()) continue
            val candNorm = normalizeBase(rawCandidate)
            if (candNorm.isEmpty()) continue
            val candStripped = stripArabicDefiniteArticle(candNorm)
            val candCompact = candStripped.replace(" ", "")
            val candCollapsed = collapseRepeatedChars(candCompact)

            // 1. Direct exact & prefix matches
            if (candNorm == queryNorm || candStripped == qStripped || candCompact == qCompact) {
                return 1000
            }
            if (candStripped.startsWith(qStripped) || candCompact.startsWith(qCompact)) {
                bestScore = maxOf(bestScore, 930)
                continue
            }
            if (candNorm.contains(queryNorm) || candStripped.contains(qStripped) || candCompact.contains(qCompact)) {
                bestScore = maxOf(bestScore, 880)
                continue
            }
            if (candCollapsed.contains(qCollapsed) && qCollapsed.length >= 3) {
                bestScore = maxOf(bestScore, 840)
            }

            // 2. All query tokens match (even out of order, with Arabic "ال" normalization)
            val candTokens = candStripped.split(' ').filter { it.isNotEmpty() }
            if (qTokens.size > 1 && candTokens.isNotEmpty()) {
                var allMatched = true
                var tokenScoreSum = 0
                for (qt in qTokens) {
                    val bestTok = candTokens.maxOfOrNull { ct -> scoreSingleToken(qt, ct) } ?: 0
                    if (bestTok <= 0) {
                        allMatched = false
                        break
                    }
                    tokenScoreSum += bestTok
                }
                if (allMatched) {
                    bestScore = maxOf(bestScore, (tokenScoreSum / qTokens.size).coerceAtLeast(720))
                }
            }

            // 3. Cross-language semantic alias expansion
            if (matchedAliasGroupTerms.isNotEmpty()) {
                for (term in matchedAliasGroupTerms) {
                    val termCompact = term.replace(" ", "")
                    if (candStripped == term || candCompact == termCompact) {
                        bestScore = maxOf(bestScore, 860)
                    } else if (candStripped.contains(term) || candCompact.contains(termCompact)) {
                        bestScore = maxOf(bestScore, 790)
                    }
                }
            }

            // 4. Single-token & multi-token fuzzy / typo edit distance matching
            for (qt in qTokens) {
                if (qt.length < 3 && qTokens.size == 1) continue
                for (ct in candTokens) {
                    val tokScore = scoreSingleToken(qt, ct)
                    if (tokScore > bestScore) {
                        bestScore = tokScore
                    }
                }
            }
            // Also compare full compact strings for merged/split typos (e.g. "you tube" vs "youtube", "داون لودر" vs "داونلودر")
            val fullFuzzy = scoreSingleToken(qCompact, candCompact)
            if (fullFuzzy > bestScore) {
                bestScore = fullFuzzy
            }

            // 5. Cross-script phonetic skeleton matching (e.g. "يوتيوب" <-> "youtube", "aljazeera" <-> "الجزيرة")
            if (qSkeleton.length >= 3) {
                val candSkeleton = toPhoneticSkeleton(candStripped)
                if (candSkeleton.isNotEmpty()) {
                    if (candSkeleton == qSkeleton) {
                        bestScore = maxOf(bestScore, 760)
                    } else if (candSkeleton.startsWith(qSkeleton) && qSkeleton.length >= 3) {
                        bestScore = maxOf(bestScore, 700)
                    } else if (candSkeleton.contains(qSkeleton) && qSkeleton.length >= 4) {
                        bestScore = maxOf(bestScore, 640)
                    } else if (abs(candSkeleton.length - qSkeleton.length) <= 2 && qSkeleton.length >= 4 && candSkeleton.length >= 4) {
                        val skDist = damerauLevenshtein(qSkeleton, candSkeleton)
                        val allowed = if (qSkeleton.length >= 6 && candSkeleton.length >= 6) 2 else 1
                        if (skDist <= allowed) {
                            bestScore = maxOf(bestScore, 560 - (skDist * 60))
                        }
                    }
                }
            }
        }
        return bestScore
    }

    private fun collectMatchingAliasGroupTerms(
        qStripped: String,
        qCollapsed: String,
        qTokens: List<String>
    ): Set<String> {
        val result = LinkedHashSet<String>()
        val queryLength = qCollapsed.length
        for (group in aliasGroups) {
            var groupMatched = false
            for (term in group.terms) {
                val termStripped = stripArabicDefiniteArticle(term)
                val termCompact = termStripped.replace(" ", "")
                if (termCompact == qCollapsed || termStripped == qStripped) {
                    groupMatched = true
                    break
                }
                if (queryLength >= 3 && (termCompact.startsWith(qCollapsed) || qCollapsed.contains(termCompact) && termCompact.length >= 4)) {
                    groupMatched = true
                    break
                }
                if (queryLength >= 4 && termCompact.length >= 4 &&
                    abs(queryLength - termCompact.length) <= maxAllowedEdits(min(queryLength, termCompact.length))
                ) {
                    val dist = damerauLevenshtein(qCollapsed, termCompact)
                    val allowed = maxAllowedEdits(min(queryLength, termCompact.length))
                    if (dist <= allowed) {
                        groupMatched = true
                        break
                    }
                }
                if (qTokens.size > 1) {
                    for (qt in qTokens) {
                        if (qt.length >= 3 && termCompact == qt) {
                            groupMatched = true
                            break
                        }
                    }
                    if (groupMatched) break
                }
            }
            if (groupMatched) {
                result.addAll(group.terms)
            }
        }
        return result
    }

    /**
     * Strips lightweight common suffixes so derived/plural forms match related root words
     * (e.g. "رياضية"/"رياضي"/"رياضة", "مسلسلات"/"مسلسل", "downloading"/"downloader"/"download").
     */
    private fun normalizeWordStem(word: String): String {
        if (word.length <= 4) return word
        return when {
            word.endsWith("ات") && word.length > 5 -> word.dropLast(2)
            word.endsWith("يه") && word.length > 5 -> word.dropLast(2)
            word.endsWith("ين") && word.length > 5 -> word.dropLast(2)
            word.endsWith("ون") && word.length > 5 -> word.dropLast(2)
            word.endsWith("ه") && word.length > 4 -> word.dropLast(1)
            word.endsWith("ي") && word.length > 4 -> word.dropLast(1)
            word.endsWith("ing") && word.length > 6 -> word.dropLast(3)
            word.endsWith("ers") && word.length > 6 -> word.dropLast(3)
            word.endsWith("er") && word.length > 5 -> word.dropLast(2)
            word.endsWith("es") && word.length > 5 -> word.dropLast(2)
            word.endsWith("s") && word.length > 4 -> word.dropLast(1)
            else -> word
        }
    }

    private fun isOrderedSubsequence(shorter: String, longer: String): Boolean {
        if (shorter.isEmpty() || shorter.length > longer.length) return false
        var si = 0
        for (ch in longer) {
            if (ch == shorter[si]) {
                si++
                if (si == shorter.length) return true
            }
        }
        return false
    }

    private fun bigramDiceSimilarity(a: String, b: String): Double {
        if (a.length < 2 || b.length < 2) return 0.0
        val bigramsA = HashMap<String, Int>(a.length)
        for (i in 0 until a.length - 1) {
            val bg = a.substring(i, i + 2)
            bigramsA[bg] = (bigramsA[bg] ?: 0) + 1
        }
        var overlap = 0
        var bCount = 0
        for (i in 0 until b.length - 1) {
            bCount++
            val bg = b.substring(i, i + 2)
            val rem = bigramsA[bg] ?: 0
            if (rem > 0) {
                overlap++
                bigramsA[bg] = rem - 1
            }
        }
        val aCount = a.length - 1
        return (2.0 * overlap) / (aCount + bCount)
    }

    private fun scoreSingleToken(qt: String, ct: String): Int {
        if (qt.isEmpty() || ct.isEmpty()) return 0
        if (ct == qt) return 900
        if (ct.startsWith(qt)) return 830
        if (ct.contains(qt)) return 760

        val qCol = collapseRepeatedChars(qt)
        val cCol = collapseRepeatedChars(ct)
        if (qCol == cCol) return 750
        if (qCol.length >= 3 && cCol.contains(qCol)) return 700

        // Related/similar derived word forms (stems & common prefixes)
        val qStem = normalizeWordStem(qCol)
        val cStem = normalizeWordStem(cCol)
        if (qStem.length >= 3 && cStem.length >= 3) {
            if (qStem == cStem) return 680
            if (cStem.startsWith(qStem) || qStem.startsWith(cStem)) return 620
        }

        val minLen = min(qCol.length, cCol.length)
        val allowed = maxAllowedEdits(minLen)
        if (allowed > 0) {
            if (abs(qCol.length - cCol.length) <= allowed) {
                val dist = damerauLevenshtein(qCol, cCol)
                if (dist <= allowed) {
                    return (660 - (dist * 110)).coerceAtLeast(320)
                }
            } else if (cCol.length > qCol.length && qCol.length >= 4) {
                // Fuzzy match inside longer merged token (e.g. "youtub" inside "youtubekids")
                val prefixLen = min(cCol.length, qCol.length + 1)
                val prefixDist = damerauLevenshtein(qCol, cCol.substring(0, prefixLen))
                if (prefixDist <= 1) return 540
            }
        }

        // Orthographic similar words via bigram Dice similarity (e.g. "sporting" <-> "sports", "cinemax" <-> "cinema")
        if (qCol.length >= 4 && cCol.length >= 4) {
            val sim = bigramDiceSimilarity(qCol, cCol)
            if (sim >= 0.50) {
                return (300 + (sim * 220)).toInt()
            }
        }

        // Ordered consonant/character subsequence match for dropped vowels or abbreviations (e.g. "ytb" -> "youtube")
        if (qCol.length >= 3 && qCol.length < cCol.length && isOrderedSubsequence(qCol, cCol)) {
            val density = qCol.length.toFloat() / cCol.length.toFloat()
            if (density >= 0.34f) {
                return 340
            }
        }

        return 0
    }
}
