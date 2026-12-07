package ps.salsa.tvlauncher.ui.games

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

const val SALSA_STORE_PRIMARY_URL = "https://703061.rafiqtech.com/"
const val SALSA_STORE_DB_URL = "https://auratv.freedev.app/index.html"
const val SALSA_STORE_URL = SALSA_STORE_PRIMARY_URL
const val SALSA_STORE_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
private const val LEGACY_CACHE_FILE_NAME = "salsa_store_db_cache.txt"

data class SalsaStoreAppItem(
    val id: String,
    val title: String,
    val logoUrl: String,
    val description: String,
    val downloadUrl: String,
    val categoryName: String
)

data class SalsaStoreCategory(
    val name: String,
    val apps: List<SalsaStoreAppItem>
)

object SalsaStoreRepository {

    private val APP_MATCH_ALIASES: Map<String, String> = mapOf(
        "genraltv" to "generaltv",
        "hdoboxtv" to "hdobox",
        "nuviotv" to "nuvio",
        "oscartv" to "oscartv",
        "اوسكارتيفي" to "oscartv",
        "اكشنtv" to "actiontv",
        "عالمالدراما" to "dramaworld"
    )

    private val PRIMARY_CATEGORY_BY_ID: Map<String, String> = mapOf(
        "channels" to "Live Channels",
        "movies" to "Movies & Series",
        "anime" to "Anime",
        "iptv" to "Media players",
        "tools" to "Tools & Utilities",
        "stores" to "App stores",
        "social" to "Social Media"
    )

    /**
     * Validates and resolves a remote store URL (app download URL or logo URL).
     * Allows only http/https schemes with a valid host and rejects userinfo spoofing or control chars.
     */
    fun resolveSafeStoreUrl(rawUrl: String?, baseUrl: String): String? {
        val cleaned = rawUrl?.trim().orEmpty()
        if (cleaned.isEmpty()) return null
        if (cleaned.any { it == '\r' || it == '\n' || it == '\u0000' }) return null
        val lower = cleaned.lowercase()
        if (lower.startsWith("javascript:") ||
            lower.startsWith("file:") ||
            lower.startsWith("content:") ||
            lower.startsWith("data:") ||
            lower.startsWith("intent:")
        ) {
            return null
        }

        return try {
            val resolved = if (lower.startsWith("http://") || lower.startsWith("https://")) {
                cleaned
            } else {
                URL(URL(baseUrl), cleaned).toString()
            }
            val parsed = URI(resolved)
            val scheme = parsed.scheme?.lowercase()
            val host = parsed.host?.lowercase()
            if ((scheme != "http" && scheme != "https") || host.isNullOrBlank()) {
                return null
            }
            if (!parsed.userInfo.isNullOrEmpty()) {
                return null
            }
            if (scheme == "http" && (host == "auratv.freedev.app" || host == "703061.rafiqtech.com")) {
                "https://" + resolved.removePrefix("http://")
            } else {
                resolved
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Maps primary source category IDs/Arabic titles to canonical category names
     * so they localize across all 21 languages and merge cleanly with matching secondary categories.
     */
    fun canonicalizePrimaryCategoryName(id: String, rawTitle: String): String {
        val normalizedId = id.trim().lowercase()
        PRIMARY_CATEGORY_BY_ID[normalizedId]?.let { return it }

        val title = rawTitle.trim()
        return when {
            title.contains("قنوات") || title.contains("بث مباشر") -> "Live Channels"
            title.contains("أفلام") || title.contains("افلام") || title.contains("مسلسلات") -> "Movies & Series"
            title.contains("أنمي") || title.contains("انمي") -> "Anime"
            title.contains("مشغلات") -> "Media players"
            title.contains("أدوات") || title.contains("ادوات") -> "Tools & Utilities"
            title.contains("متاجر") -> "App stores"
            title.contains("سوشل") || title.contains("تواصل") -> "Social Media"
            title.isNotEmpty() -> title
            else -> id.trim().ifEmpty { "Apps" }
        }
    }

    /**
     * Parses the primary store HTML from https://703061.rafiqtech.com/ (`const storeData = { ... };`),
     * with fallback to `rawData` format if present.
     */
    fun parsePrimaryStoreHtml(
        html: String,
        baseUrl: String = SALSA_STORE_PRIMARY_URL
    ): List<SalsaStoreCategory> {
        val storeDataBody = extractBalancedBlockAfterDeclaration(html, "storeData", '{', '}')
        if (storeDataBody != null) {
            val categories = parseStoreDataObjectBody(storeDataBody, baseUrl)
            if (categories.isNotEmpty()) {
                return categories
            }
        }

        val fallbackRaw = extractRawDataFromHtml(html)
        if (fallbackRaw != null) {
            return parseRawDataset(fallbackRaw)
        }
        return emptyList()
    }

    private fun parseStoreDataObjectBody(
        objectBody: String,
        baseUrl: String
    ): List<SalsaStoreCategory> {
        val categoriesByKey = linkedMapOf<String, Pair<String, MutableList<SalsaStoreAppItem>>>()
        val categoryBlocks = extractTopLevelBraceObjects(objectBody)

        for (catBlock in categoryBlocks) {
            val id = extractJsStringProperty(catBlock, "id").orEmpty()
            val title = extractJsStringProperty(catBlock, "title").orEmpty()
            val canonicalName = canonicalizePrimaryCategoryName(id, title)
            val appsArrayBody = extractBalancedBlockAfterProperty(catBlock, "apps", '[', ']')
                ?: continue

            val appObjects = extractTopLevelBraceObjects(appsArrayBody)
            if (appObjects.isEmpty()) continue

            val catKey = canonicalName.lowercase()
            val entry = categoriesByKey.getOrPut(catKey) { canonicalName to mutableListOf() }

            for (appBlock in appObjects) {
                val appTitle = extractJsStringProperty(appBlock, "name")?.trim().orEmpty()
                val rawDownloadUrl = extractJsStringProperty(appBlock, "url")
                val safeDownloadUrl = resolveSafeStoreUrl(rawDownloadUrl, baseUrl) ?: continue
                if (appTitle.isEmpty()) continue

                val rawIcon = extractJsStringProperty(appBlock, "icon")
                val safeLogoUrl = resolveSafeStoreUrl(rawIcon, baseUrl).orEmpty()
                val rawDesc = extractJsStringProperty(appBlock, "description")
                    ?: extractJsStringProperty(appBlock, "desc")
                    ?: ""

                val itemId = "${entry.first}_${appTitle}_${entry.second.size}"
                entry.second.add(
                    SalsaStoreAppItem(
                        id = itemId,
                        title = appTitle,
                        logoUrl = safeLogoUrl,
                        description = rawDesc.trim().ifBlank { entry.first },
                        downloadUrl = safeDownloadUrl,
                        categoryName = entry.first
                    )
                )
            }
        }

        return categoriesByKey.values
            .filter { it.second.isNotEmpty() }
            .map { (name, apps) -> SalsaStoreCategory(name = name, apps = apps.toList()) }
    }

    private fun extractBalancedBlockAfterDeclaration(
        source: String,
        varName: String,
        openChar: Char,
        closeChar: Char
    ): String? {
        val declRegex = Regex("""\b(?:const|let|var)\s+$varName\s*=\s*""")
        val match = declRegex.find(source) ?: return null
        val startIdx = source.indexOf(openChar, match.range.last + 1)
        if (startIdx == -1) return null
        return extractBalancedContent(source, startIdx, openChar, closeChar)
    }

    private fun extractBalancedBlockAfterProperty(
        source: String,
        propName: String,
        openChar: Char,
        closeChar: Char
    ): String? {
        val propRegex = Regex("""(?:^|[,{\s])$propName\s*:\s*""")
        val match = propRegex.find(source) ?: return null
        val startIdx = source.indexOf(openChar, match.range.last + 1)
        if (startIdx == -1) return null
        return extractBalancedContent(source, startIdx, openChar, closeChar)
    }

    private fun extractTopLevelBraceObjects(containerBody: String): List<String> {
        val result = mutableListOf<String>()
        var i = 0
        var quote: Char? = null
        while (i < containerBody.length) {
            val c = containerBody[i]
            if (quote != null) {
                if (c == '\\') {
                    i += 2
                    continue
                }
                if (c == quote) {
                    quote = null
                }
                i++
                continue
            }
            when (c) {
                '"', '\'', '`' -> quote = c
                '{' -> {
                    val endIdx = findBalancedEnd(containerBody, i, '{', '}')
                    if (endIdx != -1) {
                        result.add(containerBody.substring(i + 1, endIdx))
                        i = endIdx + 1
                        continue
                    }
                }
            }
            i++
        }
        return result
    }

    private fun extractBalancedContent(
        source: String,
        openIdx: Int,
        openChar: Char,
        closeChar: Char
    ): String? {
        val endIdx = findBalancedEnd(source, openIdx, openChar, closeChar)
        return if (endIdx > openIdx) source.substring(openIdx + 1, endIdx) else null
    }

    private fun findBalancedEnd(
        source: String,
        openIdx: Int,
        openChar: Char,
        closeChar: Char
    ): Int {
        var depth = 0
        var quote: Char? = null
        var i = openIdx
        while (i < source.length) {
            val c = source[i]
            if (quote != null) {
                if (c == '\\') {
                    i += 2
                    continue
                }
                if (c == quote) {
                    quote = null
                }
                i++
                continue
            }
            when (c) {
                '"', '\'', '`' -> quote = c
                openChar -> depth++
                closeChar -> {
                    depth--
                    if (depth == 0) return i
                }
            }
            i++
        }
        return -1
    }

    private fun extractJsStringProperty(block: String, propName: String): String? {
        val pattern = Regex(
            """(?:^|[,{\s])$propName\s*:\s*(?:"((?:\\.|[^"\\])*)"|'((?:\\.|[^'\\])*)'|`((?:\\.|[^`\\])*)`)""",
            RegexOption.MULTILINE
        )
        val match = pattern.find(block) ?: return null
        val raw = when {
            match.groups[1] != null -> match.groupValues[1]
            match.groups[2] != null -> match.groupValues[2]
            else -> match.groupValues[3]
        }
        return raw
            .replace("\\\"", "\"")
            .replace("\\'", "'")
            .replace("\\/", "/")
            .replace("\\\\", "\\")
            .trim()
    }

    /**
     * Produces normalized match keys for an app title so equivalent apps across both sources
     * (case, spacing, version tags like (v2.1), or mixed Arabic/Latin names) are matched reliably.
     */
    fun extractAppMatchKeys(title: String): Set<String> {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return emptySet()

        val keys = linkedSetOf<String>()
        val fullKey = normalizeCompactKey(trimmed)
        if (fullKey.isNotEmpty()) {
            keys.add(APP_MATCH_ALIASES[fullKey] ?: fullKey)
        }

        val hasLatin = trimmed.any { it in 'a'..'z' || it in 'A'..'Z' }
        val hasArabic = trimmed.any { it in '\u0621'..'\u064A' }
        if (hasLatin && hasArabic) {
            val latinOnly = normalizeCompactKey(trimmed.replace(Regex("[\u0600-\u06FF]+"), " "))
            if (latinOnly.length >= 4) {
                keys.add(APP_MATCH_ALIASES[latinOnly] ?: latinOnly)
            }
        }

        return keys
    }

    private fun normalizeCompactKey(raw: String): String {
        val withoutParens = raw.replace(Regex("""\([^)]*\)"""), " ").trim()
        val base = if (withoutParens.isNotEmpty()) withoutParens else raw
        val normalizedArabic = base
            .replace(Regex("[\u064B-\u065F\u0670]"), "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
        val sb = StringBuilder(normalizedArabic.length)
        for (ch in normalizedArabic.lowercase()) {
            if (ch in 'a'..'z' || ch in '0'..'9' || ch in '\u0621'..'\u064A') {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Merges [primaryCategories] (https://703061.rafiqtech.com/) with [secondaryCategories]
     * (https://auratv.freedev.app/index.html):
     * - Primary source acts as the primary catalog: if an app exists in both sources, its downloadUrl
     *   and logoUrl come from the primary source (with no duplicate card).
     * - Apps unique to the primary source are included in their primary categories.
     * - Apps not present in the primary source keep their existing entry (downloadUrl & logoUrl)
     *   from the secondary source.
     */
    fun mergeCatalogs(
        primaryCategories: List<SalsaStoreCategory>,
        secondaryCategories: List<SalsaStoreCategory>
    ): List<SalsaStoreCategory> {
        if (primaryCategories.isEmpty()) return prioritizeCategories(secondaryCategories)
        if (secondaryCategories.isEmpty()) return prioritizeCategories(primaryCategories)

        val secondaryByKey = hashMapOf<String, SalsaStoreAppItem>()
        for (cat in secondaryCategories) {
            for (app in cat.apps) {
                for (key in extractAppMatchKeys(app.title)) {
                    secondaryByKey.putIfAbsent(key, app)
                }
            }
        }

        val mergedByCatKey = linkedMapOf<String, Pair<String, MutableList<SalsaStoreAppItem>>>()
        val primaryAppKeys = hashSetOf<String>()

        for (cat in primaryCategories) {
            val catName = cat.name.trim()
            if (catName.isEmpty()) continue
            val catKey = catName.lowercase()
            val entry = mergedByCatKey.getOrPut(catKey) { catName to mutableListOf() }
            val seenInCat = hashSetOf<String>()

            for (pApp in cat.apps) {
                val keys = extractAppMatchKeys(pApp.title)
                if (keys.isNotEmpty() && keys.any { it in seenInCat }) continue

                val matchedSecondary = keys.firstNotNullOfOrNull { secondaryByKey[it] }
                val effectiveDesc = if (
                    pApp.description.isNotBlank() &&
                    !pApp.description.equals(pApp.categoryName, ignoreCase = true)
                ) {
                    pApp.description
                } else if (
                    matchedSecondary != null &&
                    matchedSecondary.description.isNotBlank() &&
                    !matchedSecondary.description.equals(matchedSecondary.categoryName, ignoreCase = true)
                ) {
                    matchedSecondary.description
                } else {
                    entry.first
                }

                val effectiveLogo = pApp.logoUrl.ifBlank { matchedSecondary?.logoUrl.orEmpty() }

                entry.second.add(
                    pApp.copy(
                        logoUrl = effectiveLogo,
                        description = effectiveDesc,
                        categoryName = entry.first
                    )
                )
                primaryAppKeys.addAll(keys)
                seenInCat.addAll(keys)
            }
        }

        for (cat in secondaryCategories) {
            val catName = cat.name.trim()
            if (catName.isEmpty()) continue
            val catKey = catName.lowercase()
            val entry = mergedByCatKey.getOrPut(catKey) { catName to mutableListOf() }
            val seenInCat = entry.second.flatMapTo(hashSetOf()) { extractAppMatchKeys(it.title) }

            for (sApp in cat.apps) {
                val keys = extractAppMatchKeys(sApp.title)
                if (keys.any { it in primaryAppKeys }) continue
                if (keys.isNotEmpty() && keys.any { it in seenInCat }) continue

                entry.second.add(sApp.copy(categoryName = entry.first))
                seenInCat.addAll(keys)
            }
        }

        val finalCategories = mergedByCatKey.values
            .filter { it.second.isNotEmpty() }
            .map { (catName, apps) ->
                val reindexed = apps.mapIndexed { idx, app ->
                    app.copy(id = "${catName}_${app.title}_$idx", categoryName = catName)
                }
                SalsaStoreCategory(name = catName, apps = reindexed)
            }

        return prioritizeCategories(finalCategories)
    }

    /**
     * Parses the raw line-based database format from https://auratv.freedev.app/index.html
     * Format:
     * # Category Name
     * App Title
     * Logo: https://...
     * Short Description / Tag
     * https://download.url/...
     */
    fun parseRawDataset(rawText: String): List<SalsaStoreCategory> {
        val lines = rawText
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()

        val categoriesByKey = linkedMapOf<String, Pair<String, MutableList<SalsaStoreAppItem>>>()
        var currentCategoryName: String? = null
        var currentApps: MutableList<SalsaStoreAppItem>? = null

        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            if (line.startsWith("#")) {
                val catName = line.removePrefix("#").trim()
                if (catName.isNotEmpty()) {
                    val key = catName.lowercase()
                    val entry = categoriesByKey.getOrPut(key) { catName to mutableListOf() }
                    currentCategoryName = entry.first
                    currentApps = entry.second
                }
                i++
            } else if (currentCategoryName != null && currentApps != null) {
                val title = line
                var logo = ""
                val descParts = mutableListOf<String>()
                var url = ""
                i++

                if (i < lines.size && lines[i].lowercase().startsWith("logo")) {
                    val rawLogo = lines[i].replace(Regex("""^logo\s*:\s*""", RegexOption.IGNORE_CASE), "").trim()
                    logo = resolveSafeStoreUrl(rawLogo, SALSA_STORE_DB_URL).orEmpty()
                    i++
                }

                while (i < lines.size &&
                    !lines[i].startsWith("http://", ignoreCase = true) &&
                    !lines[i].startsWith("https://", ignoreCase = true) &&
                    !lines[i].startsWith("#")
                ) {
                    // Stop if the next line looks like the start of a new app (followed by Logo:)
                    if (descParts.isNotEmpty() &&
                        i + 1 < lines.size &&
                        lines[i + 1].lowercase().startsWith("logo")
                    ) {
                        break
                    }
                    descParts.add(lines[i].trim())
                    i++
                }

                if (i < lines.size &&
                    (lines[i].startsWith("http://", ignoreCase = true) ||
                            lines[i].startsWith("https://", ignoreCase = true))
                ) {
                    url = resolveSafeStoreUrl(lines[i].trim(), SALSA_STORE_DB_URL).orEmpty()
                    i++
                }

                if (url.isNotEmpty()) {
                    val desc = descParts.joinToString(" ").trim()
                    val itemId = "${currentCategoryName}_${title}_${currentApps.size}"
                    currentApps.add(
                        SalsaStoreAppItem(
                            id = itemId,
                            title = title,
                            logoUrl = logo,
                            description = desc.ifBlank { currentCategoryName },
                            downloadUrl = url,
                            categoryName = currentCategoryName
                        )
                    )
                }
            } else {
                i++
            }
        }

        val parsed = categoriesByKey.values
            .filter { it.second.isNotEmpty() }
            .map { (name, apps) -> SalsaStoreCategory(name = name, apps = apps.toList()) }

        return prioritizeCategories(parsed)
    }

    fun isWebBrowsersCategory(categoryName: String): Boolean {
        val normalized = categoryName.trim().lowercase()
        return normalized == "web browsers" ||
            normalized.contains("web browser") ||
            normalized == "browsers" ||
            normalized.contains("متصفح")
    }

    fun isSocialMediaCategory(categoryName: String): Boolean {
        val normalized = categoryName.trim().lowercase()
        return normalized == "social media" ||
            normalized.contains("social") ||
            normalized.contains("تواصل") ||
            normalized.contains("سوشل")
    }

    private fun prioritizeCategories(categories: List<SalsaStoreCategory>): List<SalsaStoreCategory> {
        val browsers = mutableListOf<SalsaStoreCategory>()
        val social = mutableListOf<SalsaStoreCategory>()
        val others = mutableListOf<SalsaStoreCategory>()
        for (cat in categories) {
            when {
                isWebBrowsersCategory(cat.name) -> browsers.add(cat)
                isSocialMediaCategory(cat.name) -> social.add(cat)
                else -> others.add(cat)
            }
        }
        return browsers + social + others
    }

    /**
     * Extracts `const rawData = `...`;` from the index.html document,
     * or returns the body directly if it is already raw category text starting with `#`.
     */
    fun extractRawDataFromHtml(html: String): String? {
        val trimmed = html.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("#")) return trimmed

        val rawDataRegex = Regex(
            """(?:const|let|var)\s+rawData\s*=\s*`([\s\S]*?)`\s*;?""",
            RegexOption.IGNORE_CASE
        )
        val match = rawDataRegex.find(html)
        if (match != null) {
            val extracted = match.groupValues[1].trim()
            if (extracted.isNotEmpty()) return extracted
        }
        return null
    }

    /**
     * Solves InfinityFree's slowAES cookie challenge (`__test=<hex>`) when fetching
     * https://auratv.freedev.app/index.html directly via HttpURLConnection.
     */
    fun solveAesChallengeCookie(challengeHtml: String): Pair<String, String>? {
        if (!challengeHtml.contains("slowAES.decrypt", ignoreCase = true)) return null
        return try {
            val numsMatch = Regex(
                """a\s*=\s*toNumbers\(["']([0-9a-fA-F]{32})["']\)\s*,\s*b\s*=\s*toNumbers\(["']([0-9a-fA-F]{32})["']\)\s*,\s*c\s*=\s*toNumbers\(["']([0-9a-fA-F]{32})["']\)"""
            ).find(challengeHtml) ?: return null

            val keyBytes = hexToBytes(numsMatch.groupValues[1])
            val ivBytes = hexToBytes(numsMatch.groupValues[2])
            val cipherBytes = hexToBytes(numsMatch.groupValues[3])

            val cipher = Cipher.getInstance("AES/CBC/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE,
                SecretKeySpec(keyBytes, "AES"),
                IvParameterSpec(ivBytes)
            )
            val decrypted = cipher.doFinal(cipherBytes)
            val cookieValue = bytesToHex(decrypted)

            val nextUrlMatch = Regex("""location\.href\s*=\s*["']([^"']+)["']""")
                .find(challengeHtml)
            val rawTargetUrl = nextUrlMatch?.groupValues?.get(1)?.trim()
                ?.takeIf { it.startsWith("http", ignoreCase = true) }
                ?: "$SALSA_STORE_DB_URL?i=1"
            val normalizedUrl = if (rawTargetUrl.startsWith("http://auratv.freedev.app", ignoreCase = true)) {
                "https://" + rawTargetUrl.removePrefix("http://")
            } else {
                rawTargetUrl
            }
            val parsedHost = try { java.net.URI(normalizedUrl).host?.lowercase() } catch (_: Exception) { null }
            val targetUrl = if (normalizedUrl.startsWith("https://", ignoreCase = true) && parsedHost == "auratv.freedev.app") {
                normalizedUrl
            } else {
                "$SALSA_STORE_DB_URL?i=1"
            }

            "__test=$cookieValue" to targetUrl
        } catch (e: Exception) {
            android.util.Log.w("SalsaStoreRepository", "Failed to solve AES challenge", e)
            null
        }
    }

    private fun hexToBytes(hex: String): ByteArray {
        val clean = hex.trim()
        val len = clean.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(clean[i], 16) shl 4) +
                    Character.digit(clean[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val hexChars = "0123456789abcdef"
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            val v = b.toInt() and 0xFF
            sb.append(hexChars[v ushr 4])
            sb.append(hexChars[v and 0x0F])
        }
        return sb.toString()
    }

    /**
     * Deletes any legacy local cache file so app names and metadata are never stored inside the app.
     */
    fun clearLegacyStoredCache(context: Context) {
        try {
            val legacyFile = File(context.filesDir, LEGACY_CACHE_FILE_NAME)
            if (legacyFile.exists()) {
                legacyFile.delete()
            }
        } catch (_: Exception) {}
    }

    /**
     * Connects live to both https://703061.rafiqtech.com/ (primary) and
     * https://auratv.freedev.app/index.html (secondary), parses and merges them
     * (primary overrides downloadUrl & logoUrl for shared apps; secondary-only apps remain),
     * without storing app names locally on disk.
     */
    suspend fun fetchRemoteDatabase(context: Context): Result<List<SalsaStoreCategory>> =
        withContext(Dispatchers.IO) {
            clearLegacyStoredCache(context)
            try {
                coroutineScope {
                    val primaryDeferred = async {
                        runCatching { fetchPrimarySource() }
                    }
                    val secondaryDeferred = async {
                        runCatching { fetchSecondarySource() }
                    }

                    val primaryResult = primaryDeferred.await()
                    val secondaryResult = secondaryDeferred.await()

                    val primaryCategories = primaryResult.getOrNull().orEmpty()
                    val secondaryCategories = secondaryResult.getOrNull().orEmpty()

                    if (primaryCategories.isEmpty() && secondaryCategories.isEmpty()) {
                        val err = primaryResult.exceptionOrNull()
                            ?: secondaryResult.exceptionOrNull()
                            ?: IllegalStateException("Both remote store sources returned 0 categories")
                        throw err
                    }

                    val merged = mergeCatalogs(primaryCategories, secondaryCategories)
                    if (merged.isEmpty()) {
                        throw IllegalStateException("Merged store catalog produced 0 categories")
                    }
                    Result.success(merged)
                }
            } catch (e: Exception) {
                android.util.Log.w("SalsaStoreRepository", "Remote database sync failed", e)
                Result.failure(e)
            }
        }

    private fun fetchPrimarySource(): List<SalsaStoreCategory> {
        val html = executeGet(SALSA_STORE_PRIMARY_URL, cookie = null)
        val parsed = parsePrimaryStoreHtml(html, SALSA_STORE_PRIMARY_URL)
        if (parsed.isEmpty()) {
            throw IllegalStateException("Could not parse primary store source")
        }
        return parsed
    }

    private fun fetchSecondarySource(): List<SalsaStoreCategory> {
        val firstHtml = executeGet(SALSA_STORE_DB_URL, cookie = null)
        val finalHtml = if (firstHtml.contains("slowAES.decrypt", ignoreCase = true)) {
            val solved = solveAesChallengeCookie(firstHtml)
            if (solved != null) {
                executeGet(solved.second, cookie = solved.first)
            } else {
                firstHtml
            }
        } else {
            firstHtml
        }

        val rawData = extractRawDataFromHtml(finalHtml)
            ?: throw IllegalStateException("Could not extract rawData from secondary database")

        val parsedCategories = parseRawDataset(rawData)
        if (parsedCategories.isEmpty()) {
            throw IllegalStateException("Secondary database parsed 0 categories")
        }
        return parsedCategories
    }

    private fun executeGet(urlStr: String, cookie: String?): String {
        var currentUrl = urlStr
        var redirects = 0
        val refererOrigin = try {
            val u = URL(urlStr)
            "${u.protocol}://${u.host}/"
        } catch (_: Exception) {
            urlStr
        }
        while (redirects < 6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = 15000
                readTimeout = 20000
                setRequestProperty("User-Agent", SALSA_STORE_USER_AGENT)
                setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                setRequestProperty("Referer", refererOrigin)
                if (!cookie.isNullOrBlank()) {
                    setRequestProperty("Cookie", cookie)
                }
            }
            val code = conn.responseCode
            if (code in 300..399) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (loc.isNullOrBlank()) break
                val resolved = if (loc.startsWith("http", ignoreCase = true)) {
                    loc
                } else {
                    URL(URL(currentUrl), loc).toString()
                }
                currentUrl = if (resolved.startsWith("http://auratv.freedev.app", ignoreCase = true) ||
                    resolved.startsWith("http://703061.rafiqtech.com", ignoreCase = true)
                ) {
                    "https://" + resolved.removePrefix("http://")
                } else {
                    resolved
                }
                redirects++
            } else {
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                conn.disconnect()
                return body
            }
        }
        return ""
    }
}
