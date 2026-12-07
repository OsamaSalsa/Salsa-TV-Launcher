package ps.salsa.tvlauncher.data

import ps.salsa.tvlauncher.data.model.IptvChannel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.regex.Pattern

enum class RedirectFailureReason {
    TOO_MANY_REDIRECTS,
    MISSING_LOCATION
}

class PlaylistHttpException(
    val statusCode: Int,
    val statusMessage: String,
    url: String
) : IOException(
    if (statusMessage.isNotBlank()) "HTTP $statusCode ($statusMessage) while loading $url"
    else "HTTP $statusCode while loading $url"
)

class PlaylistRedirectException(
    val reason: RedirectFailureReason,
    url: String
) : IOException(
    when (reason) {
        RedirectFailureReason.TOO_MANY_REDIRECTS -> "Too many redirects while loading $url"
        RedirectFailureReason.MISSING_LOCATION -> "Redirect response missing Location header for $url"
    }
)

data class ParsedPlaylistResult(
    val channels: List<IptvChannel>,
    val epgUrl: String = ""
)

object IptvParser {

    private const val MAX_REDIRECTS = 5
    private const val USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

    private val GROUP_TITLE_PATTERN = Pattern.compile("group-title=\"([^\"]*)\"")
    private val TVG_LOGO_PATTERN = Pattern.compile("tvg-logo=\"([^\"]*)\"")
    private val TVG_NAME_PATTERN = Pattern.compile("tvg-name=\"([^\"]*)\"")
    private val TVG_ID_PATTERN = Pattern.compile("tvg-id=\"([^\"]*)\"")
    private val URL_TVG_PATTERN = Pattern.compile("(?:url-tvg|x-tvg-url)=\"([^\"]*)\"")

    suspend fun parseFromUrl(playlistUrl: String): List<IptvChannel> {
        return parsePlaylistFromUrl(playlistUrl).channels
    }

    suspend fun parsePlaylistFromUrl(playlistUrl: String): ParsedPlaylistResult = withContext(Dispatchers.IO) {
        val trimmedUrl = playlistUrl.trim()
        if (trimmedUrl.isEmpty()) {
            throw IOException("Playlist URL is empty")
        }
        var currentUrl = URL(trimmedUrl)
        val initialProtocol = currentUrl.protocol.lowercase(Locale.ROOT)
        if (initialProtocol != "http" && initialProtocol != "https") {
            throw IOException("Unsupported playlist protocol: $initialProtocol")
        }
        var redirects = 0

        while (true) {
            val conn = (currentUrl.openConnection() as? HttpURLConnection)
                ?: throw IOException("Unsupported playlist connection for $currentUrl")
            conn.apply {
                connectTimeout = 15000
                readTimeout = 20000
                requestMethod = "GET"
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept", "*/*")
            }

            try {
                val statusCode = conn.responseCode
                if (isRedirectStatus(statusCode)) {
                    val location = conn.getHeaderField("Location")?.trim().orEmpty()
                    runCatching { conn.errorStream?.close() }
                    runCatching { conn.inputStream?.close() }
                    if (location.isBlank()) {
                        throw PlaylistRedirectException(
                            RedirectFailureReason.MISSING_LOCATION,
                            currentUrl.toString()
                        )
                    }
                    if (redirects >= MAX_REDIRECTS) {
                        throw PlaylistRedirectException(
                            RedirectFailureReason.TOO_MANY_REDIRECTS,
                            currentUrl.toString()
                        )
                    }
                    currentUrl = resolveRedirectUrl(currentUrl, location)
                    redirects++
                    continue
                }

                if (statusCode !in 200..299) {
                    val statusMessage = conn.responseMessage.orEmpty().trim()
                    runCatching { conn.errorStream?.close() }
                    throw PlaylistHttpException(statusCode, statusMessage, currentUrl.toString())
                }

                return@withContext BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { reader ->
                    parseReaderInternal(reader)
                }
            } finally {
                conn.disconnect()
            }
        }
        @Suppress("UNREACHABLE_CODE")
        error("Unreachable")
    }

    internal fun resolveRedirectUrl(currentUrl: URL, location: String): URL {
        val trimmedLocation = location.trim()
        val nextUrl = if (trimmedLocation.startsWith("?")) {
            val basePath = currentUrl.path.ifEmpty { "/" }
            URL(currentUrl.protocol, currentUrl.host, currentUrl.port, "$basePath$trimmedLocation")
        } else {
            try {
                currentUrl.toURI().resolve(trimmedLocation).toURL()
            } catch (_: IllegalArgumentException) {
                URL(currentUrl, trimmedLocation)
            } catch (_: java.net.URISyntaxException) {
                URL(currentUrl, trimmedLocation)
            }
        }
        val protocol = nextUrl.protocol.lowercase(Locale.ROOT)
        if (protocol != "http" && protocol != "https") {
            throw IOException("Unsupported redirect protocol: $protocol")
        }
        return nextUrl
    }

    fun parseFromContent(m3uContent: String): List<IptvChannel> {
        return BufferedReader(StringReader(m3uContent)).use { reader ->
            parseReaderInternal(reader).channels
        }
    }

    private fun isRedirectStatus(statusCode: Int): Boolean {
        return statusCode == HttpURLConnection.HTTP_MOVED_PERM ||
            statusCode == HttpURLConnection.HTTP_MOVED_TEMP ||
            statusCode == HttpURLConnection.HTTP_SEE_OTHER ||
            statusCode == 307 ||
            statusCode == 308
    }

    internal fun findFirstCommaOutsideQuotes(line: String): Int {
        var inQuotes = false
        for (i in line.indices) {
            val ch = line[i]
            if (ch == '"') {
                var backslashes = 0
                var j = i - 1
                while (j >= 0 && line[j] == '\\') {
                    backslashes++
                    j--
                }
                if (backslashes % 2 == 0) {
                    inQuotes = !inQuotes
                }
            } else if (ch == ',' && !inQuotes) {
                return i
            }
        }
        return -1
    }

    fun parseGroupTokens(rawGroupTitle: String): List<String> {
        if (rawGroupTitle.isBlank()) return listOf("General")
        val seen = LinkedHashMap<String, String>()
        for (part in rawGroupTitle.split(';')) {
            val cleaned = part.trim()
            if (cleaned.isNotEmpty()) {
                val key = cleaned.lowercase(Locale.ROOT)
                if (!seen.containsKey(key)) {
                    seen[key] = cleaned
                }
            }
        }
        return if (seen.isEmpty()) listOf("General") else seen.values.toList()
    }

    fun normalizeGroupTitle(rawGroupTitle: String): String {
        return parseGroupTokens(rawGroupTitle).joinToString("; ")
    }

    fun extractUniqueCategories(rawGroupTitles: Iterable<String>): List<String> {
        val seen = LinkedHashMap<String, String>()
        for (raw in rawGroupTitles) {
            if (raw.isBlank()) continue
            for (token in parseGroupTokens(raw)) {
                val key = token.lowercase(Locale.ROOT)
                if (!seen.containsKey(key)) {
                    seen[key] = token
                }
            }
        }
        return seen.values.sortedBy { it.lowercase(Locale.ROOT) }
    }

    fun channelMatchesCategory(channelGroupTitle: String, selectedCategory: String): Boolean {
        val target = selectedCategory.trim()
        if (target.isEmpty()) return true
        return parseGroupTokens(channelGroupTitle).any { it.equals(target, ignoreCase = true) }
    }

    private fun parseReaderInternal(reader: BufferedReader): ParsedPlaylistResult {
        val channels = mutableListOf<IptvChannel>()
        var epgUrl = ""
        var currentName = ""
        var currentLogo = ""
        var currentGroup = "General"
        var currentTvgId = ""
        var hasExplicitGroupTitle = false
        var order = 0
        var isFirstLine = true

        var line: String? = reader.readLine()
        while (line != null) {
            val normalizedLine = if (isFirstLine) {
                isFirstLine = false
                line.trimStart().removePrefix("\uFEFF")
            } else {
                line
            }
            val trimmed = normalizedLine.trim()
            if (trimmed.startsWith("#EXTM3U", ignoreCase = true)) {
                val epgMatcher = URL_TVG_PATTERN.matcher(trimmed)
                if (epgMatcher.find()) {
                    epgUrl = epgMatcher.group(1).orEmpty().substringBefore(",").trim()
                }
            } else if (trimmed.startsWith("#EXTINF:", ignoreCase = true)) {
                val groupMatcher = GROUP_TITLE_PATTERN.matcher(trimmed)
                val extractedGroup = if (groupMatcher.find()) groupMatcher.group(1).orEmpty().trim() else ""
                hasExplicitGroupTitle = extractedGroup.isNotEmpty()
                currentGroup = if (hasExplicitGroupTitle) extractedGroup else "General"

                val logoMatcher = TVG_LOGO_PATTERN.matcher(trimmed)
                currentLogo = if (logoMatcher.find()) logoMatcher.group(1).orEmpty().trim() else ""

                val idMatcher = TVG_ID_PATTERN.matcher(trimmed)
                currentTvgId = if (idMatcher.find()) idMatcher.group(1).orEmpty().trim() else ""

                val commaIndex = findFirstCommaOutsideQuotes(trimmed)
                val parsedTitle = if (commaIndex != -1 && commaIndex < trimmed.length - 1) {
                    trimmed.substring(commaIndex + 1).trim()
                } else ""

                currentName = if (parsedTitle.isNotEmpty()) {
                    parsedTitle
                } else {
                    val nameMatcher = TVG_NAME_PATTERN.matcher(trimmed)
                    val tvgName = if (nameMatcher.find()) nameMatcher.group(1).orEmpty().trim() else ""
                    if (tvgName.isNotEmpty()) tvgName else "Channel ${order + 1}"
                }
                if (currentTvgId.isBlank()) {
                    val nameMatcher = TVG_NAME_PATTERN.matcher(trimmed)
                    if (nameMatcher.find()) currentTvgId = nameMatcher.group(1).orEmpty().trim()
                }
            } else if (trimmed.startsWith("#EXTGRP:", ignoreCase = true)) {
                val extGrp = trimmed.substringAfter(':').trim()
                if (!hasExplicitGroupTitle && extGrp.isNotEmpty()) {
                    currentGroup = extGrp
                }
            } else if (trimmed.startsWith("#EXTVLCOPT", ignoreCase = true)) {
                // Ignore #EXTVLCOPT lines without breaking the pending channel association
            } else if (trimmed.isNotBlank() && !trimmed.startsWith("#")) {
                if (currentName.isBlank()) {
                    currentName = "Channel ${order + 1}"
                }
                order++
                channels.add(
                    IptvChannel(
                        name = currentName,
                        logoUrl = currentLogo,
                        groupTitle = normalizeGroupTitle(currentGroup),
                        streamUrl = trimmed,
                        isFavorite = false,
                        orderIndex = order,
                        tvgId = currentTvgId
                    )
                )
                currentName = ""
                currentLogo = ""
                currentGroup = "General"
                currentTvgId = ""
                hasExplicitGroupTitle = false
            }
            line = reader.readLine()
        }
        return ParsedPlaylistResult(channels = channels, epgUrl = epgUrl)
    }
}
