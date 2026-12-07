package ps.salsa.tvlauncher.util

import android.content.Context
import androidx.core.text.HtmlCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

data class YouTubeVideoMetadata(
    val videoId: String,
    val originalTitle: String,
    val localizedTitle: String,
    val authorName: String
) {
    fun hasYouTubeTranslation(): Boolean {
        return localizedTitle.isNotBlank() &&
            originalTitle.isNotBlank() &&
            !localizedTitle.equals(originalTitle, ignoreCase = true)
    }

    fun displayTitle(fallback: String = ""): String {
        return when {
            localizedTitle.isNotBlank() -> localizedTitle
            originalTitle.isNotBlank() -> originalTitle
            fallback.isNotBlank() -> fallback
            else -> "YouTube ($videoId)"
        }
    }

    fun displaySubtitle(fallback: String = ""): String {
        return when {
            hasYouTubeTranslation() -> {
                if (authorName.isNotBlank()) {
                    "$originalTitle • $authorName"
                } else {
                    originalTitle
                }
            }
            authorName.isNotBlank() -> "$authorName • YouTube ($videoId)"
            fallback.isNotBlank() -> fallback
            else -> "YouTube ($videoId)"
        }
    }
}

object YouTubeVideoMetadataHelper {

    private const val PREFS_NAME = "youtube_screensaver_metadata_cache"
    private val memoryCache = ConcurrentHashMap<String, YouTubeVideoMetadata>()

    fun isYouTubeVideoId(videoId: String): Boolean {
        val clean = videoId.trim()
        return clean.length in 8..15 && !clean.contains("/") && !clean.contains(":") && !clean.contains(".")
    }

    fun getCached(
        context: Context?,
        videoId: String,
        appLanguageCode: String
    ): YouTubeVideoMetadata? {
        val cleanId = videoId.trim()
        if (!isYouTubeVideoId(cleanId)) return null
        val lang = LocaleHelper.getEffectiveLanguage(appLanguageCode)
        val cacheKey = "$cleanId|$lang"

        memoryCache[cacheKey]?.let { return it }

        val prefs = context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) ?: return null
        val originalTitle = prefs.getString("orig_$cleanId", null)?.trim().orEmpty()
        val localizedTitle = prefs.getString("loc_${cleanId}_$lang", null)?.trim().orEmpty()
        val authorName = prefs.getString("author_$cleanId", null)?.trim().orEmpty()

        if (originalTitle.isNotBlank() && localizedTitle.isNotBlank()) {
            val metadata = YouTubeVideoMetadata(
                videoId = cleanId,
                originalTitle = originalTitle,
                localizedTitle = localizedTitle,
                authorName = authorName
            )
            memoryCache[cacheKey] = metadata
            return metadata
        }
        return null
    }

    suspend fun resolve(
        context: Context?,
        videoId: String,
        appLanguageCode: String
    ): YouTubeVideoMetadata? = withContext(Dispatchers.IO) {
        val cleanId = videoId.trim()
        if (!isYouTubeVideoId(cleanId)) return@withContext null
        val lang = LocaleHelper.getEffectiveLanguage(appLanguageCode)
        val cacheKey = "$cleanId|$lang"

        getCached(context, cleanId, lang)?.let { return@withContext it }

        val prefs = context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        var originalTitle = prefs?.getString("orig_$cleanId", null)?.trim().orEmpty()
        var authorName = prefs?.getString("author_$cleanId", null)?.trim().orEmpty()

        // 1. Fetch canonical original title & author from public YouTube oEmbed endpoint (no API key)
        if (originalTitle.isBlank() || authorName.isBlank()) {
            fetchFromOEmbed(cleanId)?.let { (oTitle, oAuthor) ->
                if (oTitle.isNotBlank()) originalTitle = oTitle
                if (oAuthor.isNotBlank()) authorName = oAuthor
            }
        }

        // 2. Fetch YouTube watch page metadata with hl=<lang> to get YouTube's built-in title translation if available
        var localizedTitle = ""
        fetchWatchPageLocalizedMetadata(cleanId, lang)?.let { (wTitle, wAuthor) ->
            if (wTitle.isNotBlank()) localizedTitle = wTitle
            if (authorName.isBlank() && wAuthor.isNotBlank()) authorName = wAuthor
            if (originalTitle.isBlank() && wTitle.isNotBlank()) originalTitle = wTitle
        }

        if (localizedTitle.isBlank()) {
            localizedTitle = originalTitle
        }

        if (originalTitle.isBlank() && localizedTitle.isBlank()) {
            return@withContext null
        }

        val resolved = YouTubeVideoMetadata(
            videoId = cleanId,
            originalTitle = originalTitle.ifBlank { localizedTitle },
            localizedTitle = localizedTitle.ifBlank { originalTitle },
            authorName = authorName
        )

        memoryCache[cacheKey] = resolved
        prefs?.edit()?.apply {
            if (resolved.originalTitle.isNotBlank()) {
                putString("orig_$cleanId", resolved.originalTitle)
            }
            if (resolved.localizedTitle.isNotBlank()) {
                putString("loc_${cleanId}_$lang", resolved.localizedTitle)
            }
            if (resolved.authorName.isNotBlank()) {
                putString("author_$cleanId", resolved.authorName)
            }
            apply()
        }

        resolved
    }

    private fun fetchFromOEmbed(videoId: String): Pair<String, String>? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=$videoId&format=json")
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 4500
                readTimeout = 4500
                requestMethod = "GET"
                setRequestProperty(
                    "User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                )
            }
            if (conn.responseCode in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val title = json.optString("title").trim()
                val author = json.optString("author_name").trim()
                if (title.isNotBlank()) title to author else null
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            try {
                conn?.disconnect()
            } catch (_: Exception) {}
        }
    }

    /**
     * Fetches the YouTube watch page `<head>` with `hl=<lang>` and `Accept-Language: <lang>`.
     * If the video creator added a title translation inside YouTube for `<lang>`, YouTube serves
     * that translated title in `<meta property="og:title">` / `<meta name="title">`.
     * Otherwise, YouTube serves the video's original title.
     */
    private fun fetchWatchPageLocalizedMetadata(videoId: String, lang: String): Pair<String, String>? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("https://www.youtube.com/watch?v=$videoId&hl=$lang")
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = "GET"
                setRequestProperty("Accept-Language", "$lang,$lang-*;q=0.9")
                setRequestProperty(
                    "Cookie",
                    "CONSENT=YES+cb.20240101-00-p0.$lang+FX+999; PREF=hl=$lang"
                )
                setRequestProperty(
                    "User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                )
            }
            if (conn.responseCode !in 200..299) return null

            val headSb = StringBuilder()
            conn.inputStream.bufferedReader().use { reader ->
                val buffer = CharArray(4096)
                var totalRead = 0
                while (totalRead < 180_000) {
                    val count = reader.read(buffer)
                    if (count <= 0) break
                    headSb.append(buffer, 0, count)
                    totalRead += count
                    if (headSb.contains("</head>", ignoreCase = true)) break
                }
            }

            val html = headSb.toString()
            val rawTitle = extractMetaContent(html, "property", "og:title")
                .ifBlank { extractMetaContent(html, "name", "title") }
                .ifBlank { extractHtmlTitleTag(html) }

            val rawAuthor = extractLinkItemPropName(html)

            val cleanTitle = decodeHtmlEntities(rawTitle)
                .removeSuffix("- YouTube")
                .trim()
            val cleanAuthor = decodeHtmlEntities(rawAuthor).trim()

            if (cleanTitle.isNotBlank() && !cleanTitle.equals("YouTube", ignoreCase = true)) {
                cleanTitle to cleanAuthor
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            try {
                conn?.disconnect()
            } catch (_: Exception) {}
        }
    }

    private fun extractMetaContent(html: String, attrName: String, attrValue: String): String {
        val pattern1 = Regex(
            """<meta\s+[^>]*$attrName=["']$attrValue["'][^>]*content=["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        pattern1.find(html)?.groupValues?.getOrNull(1)?.let { if (it.isNotBlank()) return it }

        val pattern2 = Regex(
            """<meta\s+[^>]*content=["']([^"']+)["'][^>]*$attrName=["']$attrValue["']""",
            RegexOption.IGNORE_CASE
        )
        pattern2.find(html)?.groupValues?.getOrNull(1)?.let { if (it.isNotBlank()) return it }
        return ""
    }

    private fun extractHtmlTitleTag(html: String): String {
        val pattern = Regex("""<title>([^<]+)</title>""", RegexOption.IGNORE_CASE)
        return pattern.find(html)?.groupValues?.getOrNull(1)?.trim().orEmpty()
    }

    private fun extractLinkItemPropName(html: String): String {
        val pattern = Regex(
            """<link\s+[^>]*itemprop=["']name["'][^>]*content=["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        return pattern.find(html)?.groupValues?.getOrNull(1)?.trim().orEmpty()
    }

    private fun decodeHtmlEntities(raw: String): String {
        if (raw.isBlank()) return ""
        return try {
            HtmlCompat.fromHtml(raw, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim()
        } catch (_: Exception) {
            raw.trim()
        }
    }
}
