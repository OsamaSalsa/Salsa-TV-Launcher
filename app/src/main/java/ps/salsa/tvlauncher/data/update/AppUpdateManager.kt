package ps.salsa.tvlauncher.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import ps.salsa.tvlauncher.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val changelog: String,
    val mandatory: Boolean = false,
    val sha256: String? = null
)

sealed class UpdateCheckResult {
    data object UpToDate : UpdateCheckResult()
    data class UpdateAvailable(val info: AppUpdateInfo) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

sealed class UpdateDownloadState {
    data object Idle : UpdateDownloadState()
    data class Downloading(
        val progress: Float,
        val downloadedMb: Float,
        val totalMb: Float
    ) : UpdateDownloadState()
    data object PermissionRequired : UpdateDownloadState()
    data class ReadyToInstall(val apkFile: File) : UpdateDownloadState()
    data class Error(val message: String) : UpdateDownloadState()
}

enum class UpdateSecurityFailureReason {
    INVALID_APK,
    SHA256_MISMATCH,
    SIGNATURE_MISSING,
    SIGNATURE_MISMATCH
}

class UpdateVerificationException(
    val reason: UpdateSecurityFailureReason,
    message: String
) : SecurityException(message)

object AppUpdateManager {
    const val GITHUB_OWNER = "OsamaSalsa"
    const val GITHUB_REPO = "Salsa-TV-Launcher"
    const val GITHUB_BRANCH = "main"

    const val DEFAULT_VERSION_JSON_URL =
        "https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPO/$GITHUB_BRANCH/version.json"
    const val DEFAULT_BUILD_GRADLE_URL =
        "https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPO/$GITHUB_BRANCH/app/build.gradle.kts"
    const val DEFAULT_DIRECT_APK_URL =
        "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/raw/refs/heads/$GITHUB_BRANCH/salsa-tv-launcher.apk"
    const val DEFAULT_LATEST_RELEASE_APK_URL =
        "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases/latest/download/salsa-tv-launcher.apk"
    const val DEFAULT_RELEASES_API_URL =
        "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"

    fun normalizeDownloadUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        val httpsUrl = if (trimmed.startsWith("http://", ignoreCase = true)) {
            "https://${trimmed.substringAfter("://")}"
        } else {
            trimmed
        }
        // Convert GitHub web blob URL to raw download URL automatically
        val blobRegex = Regex("^https://github\\.com/([^/]+)/([^/]+)/blob/([^/]+)/(.+)$", RegexOption.IGNORE_CASE)
        val match = blobRegex.matchEntire(httpsUrl)
        if (match != null) {
            val (owner, repo, branch, path) = match.destructured
            return "https://raw.githubusercontent.com/$owner/$repo/$branch/$path"
        }
        return httpsUrl
    }

    suspend fun checkForUpdates(customManifestUrl: String = ""): UpdateCheckResult = withContext(Dispatchers.IO) {
        val currentCode = BuildConfig.VERSION_CODE
        val currentName = BuildConfig.VERSION_NAME
        var lastError: String? = null
        var primaryManifestSucceeded = false

        val manifestUrl = customManifestUrl.trim().ifBlank { DEFAULT_VERSION_JSON_URL }

        // 1. Primary check: version.json on main (or custom manifest URL)
        try {
            val jsonText = fetchTextWithNoCache(manifestUrl)
            val json = JSONObject(jsonText)
            val remoteCode = json.optInt("versionCode", 0)
            val remoteName = json.optString("versionName", "").trim().ifBlank { remoteCode.toString() }
            val rawApkUrl = json.optString("apkUrl", "").trim().ifBlank { DEFAULT_LATEST_RELEASE_APK_URL }
            val apkUrl = normalizeDownloadUrl(rawApkUrl)
            val changelog = json.optString("changelog", "").trim()
            val mandatory = json.optBoolean("mandatory", false)
            val sha256 = normalizeSha256(json.optString("sha256", ""))

            primaryManifestSucceeded = true
            if (isRemoteNewer(remoteCode, remoteName, currentCode, currentName)) {
                var resolvedVersionCode = remoteCode.coerceAtLeast(currentCode + 1)
                var resolvedVersionName = remoteName
                var resolvedApkUrl = apkUrl
                var resolvedChangelog = changelog
                var resolvedMandatory = mandatory
                var resolvedSha256 = sha256
                var abortAsNotPublishedYet = false

                if (customManifestUrl.isBlank() && apkUrl.equals(DEFAULT_LATEST_RELEASE_APK_URL, ignoreCase = true)) {
                    runCatching {
                        val releaseJson = JSONObject(fetchTextWithNoCache(DEFAULT_RELEASES_API_URL))
                        val tagName = releaseJson.optString("tag_name", "").trim()
                        val cleanTagVersion = tagName.removePrefix("v").removePrefix("V").trim()
                        val body = releaseJson.optString("body", "").trim()
                        val releaseBodySha256 = Regex("""SHA-256:\s*([0-9a-fA-F]{64})""", RegexOption.IGNORE_CASE)
                            .find(body)?.groupValues?.getOrNull(1)?.let { normalizeSha256(it) }
                        val assets = releaseJson.optJSONArray("assets")
                        var releaseAssetSha256: String? = null
                        if (assets != null) {
                            for (i in 0 until assets.length()) {
                                val asset = assets.optJSONObject(i) ?: continue
                                val name = asset.optString("name", "")
                                if (name.equals("salsa-tv-launcher.apk", ignoreCase = true) ||
                                    name.endsWith(".apk", ignoreCase = true)
                                ) {
                                    releaseAssetSha256 = normalizeSha256(asset.optString("digest", ""))
                                    if (name.equals("salsa-tv-launcher.apk", ignoreCase = true)) break
                                }
                            }
                        }
                        val actualReleaseSha = releaseAssetSha256 ?: releaseBodySha256
                        if (cleanTagVersion.isNotBlank()) {
                            val tagVsManifest = compareVersions(cleanTagVersion, remoteName)
                            if (tagVsManifest < 0) {
                                // GitHub Releases /latest has not been updated to remoteName yet
                                if (compareVersions(cleanTagVersion, currentName) > 0) {
                                    resolvedVersionCode = currentCode + 1
                                    resolvedVersionName = cleanTagVersion
                                    resolvedApkUrl = DEFAULT_LATEST_RELEASE_APK_URL
                                    resolvedChangelog = body.ifBlank { changelog }
                                    resolvedMandatory = false
                                    resolvedSha256 = actualReleaseSha
                                } else {
                                    abortAsNotPublishedYet = true
                                }
                            } else if (tagVsManifest == 0 && resolvedSha256 == null) {
                                resolvedSha256 = actualReleaseSha
                            }
                        }
                    }
                }

                if (!abortAsNotPublishedYet) {
                    return@withContext UpdateCheckResult.UpdateAvailable(
                        AppUpdateInfo(
                            versionCode = resolvedVersionCode,
                            versionName = resolvedVersionName,
                            apkUrl = resolvedApkUrl,
                            changelog = resolvedChangelog,
                            mandatory = resolvedMandatory,
                            sha256 = resolvedSha256
                        )
                    )
                }
                return@withContext UpdateCheckResult.UpToDate
            }
        } catch (e: Exception) {
            lastError = e.message
        }

        // Only run GitHub-specific fallbacks if using default repo or no custom URL override
        if (customManifestUrl.isBlank()) {
            // 2. Fallback check: GitHub Releases latest API (if repo publishes APK in Releases)
            try {
                val releaseJsonText = fetchTextWithNoCache(DEFAULT_RELEASES_API_URL)
                val releaseJson = JSONObject(releaseJsonText)
                val tagName = releaseJson.optString("tag_name", "").trim()
                val cleanTagVersion = tagName.removePrefix("v").removePrefix("V").trim()
                val body = releaseJson.optString("body", "").trim()
                val releaseBodySha256 = Regex("""SHA-256:\s*([0-9a-fA-F]{64})""", RegexOption.IGNORE_CASE)
                    .find(body)?.groupValues?.getOrNull(1)?.let { normalizeSha256(it) }
                val assets = releaseJson.optJSONArray("assets")
                var releaseApkUrl: String? = null
                var releaseAssetSha256: String? = null
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            releaseApkUrl = if (name.equals("salsa-tv-launcher.apk", ignoreCase = true)) {
                                DEFAULT_LATEST_RELEASE_APK_URL
                            } else {
                                asset.optString("browser_download_url", "").ifBlank { null }
                            }
                            releaseAssetSha256 = normalizeSha256(asset.optString("digest", ""))
                            if (name.equals("salsa-tv-launcher.apk", ignoreCase = true)) break
                        }
                    }
                }
                val releaseSha256 = releaseAssetSha256 ?: releaseBodySha256
                if (!releaseApkUrl.isNullOrBlank() && compareVersions(cleanTagVersion, currentName) > 0) {
                    return@withContext UpdateCheckResult.UpdateAvailable(
                        AppUpdateInfo(
                            versionCode = currentCode + 1,
                            versionName = cleanTagVersion.ifBlank { tagName },
                            apkUrl = releaseApkUrl,
                            changelog = body.ifBlank { "GitHub Release $tagName" },
                            mandatory = false,
                            sha256 = releaseSha256
                        )
                    )
                }
            } catch (_: Exception) {
                // Releases may not exist yet; continue cleanly
            }

            // 3. Fallback check: parse versionCode & versionName directly from app/build.gradle.kts on main
            try {
                val gradleText = fetchTextWithNoCache(DEFAULT_BUILD_GRADLE_URL)
                val codeMatch = Regex("""versionCode\s*=\s*(\d+)""").find(gradleText)
                val nameMatch = Regex("""versionName\s*=\s*"([^"]+)"""").find(gradleText)
                val remoteCode = codeMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
                val remoteName = nameMatch?.groupValues?.getOrNull(1)?.trim().orEmpty()
                if (isRemoteNewer(remoteCode, remoteName, currentCode, currentName)) {
                    return@withContext UpdateCheckResult.UpdateAvailable(
                        AppUpdateInfo(
                            versionCode = remoteCode,
                            versionName = remoteName.ifBlank { remoteCode.toString() },
                            apkUrl = DEFAULT_LATEST_RELEASE_APK_URL,
                            changelog = "",
                            mandatory = false
                        )
                    )
                }
                return@withContext UpdateCheckResult.UpToDate
            } catch (e: Exception) {
                if (!primaryManifestSucceeded && lastError == null) lastError = e.message
            }
        }

        if (!primaryManifestSucceeded && lastError != null) {
            return@withContext UpdateCheckResult.Error(lastError)
        }
        UpdateCheckResult.UpToDate
    }

    internal fun isRemoteNewer(
        remoteCode: Int,
        remoteName: String,
        currentCode: Int,
        currentName: String
    ): Boolean {
        if (remoteCode > currentCode) return true
        if (remoteCode in 1 until currentCode) return false
        return compareVersions(remoteName, currentName) > 0
    }

    internal fun normalizeSha256(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val stripped = if (trimmed.startsWith("sha256:", ignoreCase = true)) {
            trimmed.substring(7).trim()
        } else {
            trimmed
        }
        return stripped.lowercase(Locale.US).ifBlank { null }
    }

    fun compareVersions(v1: String, v2: String): Int {
        val clean1 = v1.removePrefix("v").removePrefix("V").trim()
        val clean2 = v2.removePrefix("v").removePrefix("V").trim()
        if (clean1.isBlank() || clean2.isBlank()) return 0
        val parts1 = clean1.split(Regex("[^0-9]+")).filter { it.isNotEmpty() }.map { it.toIntOrNull() ?: 0 }
        val parts2 = clean2.split(Regex("[^0-9]+")).filter { it.isNotEmpty() }.map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(parts1.size, parts2.size)
        for (i in 0 until maxLen) {
            val p1 = parts1.getOrElse(i) { 0 }
            val p2 = parts2.getOrElse(i) { 0 }
            if (p1 != p2) return p1.compareTo(p2)
        }
        return 0
    }

    private fun fetchTextWithNoCache(urlStr: String): String {
        val normalized = normalizeDownloadUrl(urlStr)
        require(normalized.startsWith("https://", ignoreCase = true)) {
            "Blocked non-HTTPS update manifest URL"
        }
        val separator = if (normalized.contains("?")) "&" else "?"
        val finalUrl = "$normalized${separator}_ts=${System.currentTimeMillis()}"
        var current = finalUrl
        repeat(5) {
            val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10000
                readTimeout = 12000
                instanceFollowRedirects = false
                useCaches = false
                setRequestProperty("Cache-Control", "no-cache, no-store")
                setRequestProperty("Pragma", "no-cache")
                setRequestProperty("User-Agent", "SalsaTV-Updater/${BuildConfig.VERSION_NAME}")
                setRequestProperty("Accept", "application/json, text/plain, */*")
            }
            try {
                val code = conn.responseCode
                if (code in 300..399) {
                    val location = conn.getHeaderField("Location")
                        ?: throw IllegalStateException("Redirect missing Location")
                    val resolved = URL(URL(current), location)
                    if (!resolved.protocol.equals("https", ignoreCase = true)) {
                        throw IllegalStateException("Blocked non-HTTPS update redirect")
                    }
                    current = resolved.toString()
                } else if (code in 200..299) {
                    return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                } else {
                    throw IllegalStateException("HTTP $code")
                }
            } finally {
                conn.disconnect()
            }
        }
        throw IllegalStateException("Too many redirects")
    }

    suspend fun downloadUpdateApk(
        context: Context,
        apkUrl: String,
        expectedSha256: String? = null,
        onProgress: (progress: Float, downloadedMb: Float, totalMb: Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val tempFile = File(updatesDir, "salsa-tv-update.apk.tmp")
        val targetFile = File(updatesDir, "salsa-tv-update.apk")
        tempFile.delete()

        try {
            val normalizedUrl = normalizeDownloadUrl(apkUrl)
            if (!normalizedUrl.startsWith("https://", ignoreCase = true)) {
                return@withContext Result.failure(IllegalStateException("Blocked non-HTTPS APK download URL"))
            }
            var currentUrl = if (
                normalizedUrl.startsWith("https://raw.githubusercontent.com/") &&
                !normalizedUrl.contains("_ts=")
            ) {
                val sep = if (normalizedUrl.contains("?")) "&" else "?"
                "${normalizedUrl}${sep}_ts=${System.currentTimeMillis()}"
            } else {
                normalizedUrl
            }
            var activeConn: HttpURLConnection? = null
            for (redirect in 0..6) {
                val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 30000
                    instanceFollowRedirects = false
                    useCaches = false
                    setRequestProperty("Cache-Control", "no-cache, no-store")
                    setRequestProperty("Pragma", "no-cache")
                    setRequestProperty("User-Agent", "SalsaTV-Updater/${BuildConfig.VERSION_NAME}")
                    setRequestProperty(
                        "Accept",
                        "application/vnd.android.package-archive, application/octet-stream, */*"
                    )
                }
                val code = conn.responseCode
                if (code in 300..399) {
                    val loc = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (loc.isNullOrBlank()) {
                        return@withContext Result.failure(IllegalStateException("Redirect missing Location"))
                    }
                    val resolved = URL(URL(currentUrl), loc)
                    if (!resolved.protocol.equals("https", ignoreCase = true)) {
                        return@withContext Result.failure(IllegalStateException("Blocked non-HTTPS APK redirect"))
                    }
                    currentUrl = resolved.toString()
                } else if (code in 200..299) {
                    activeConn = conn
                    break
                } else {
                    conn.disconnect()
                    return@withContext Result.failure(IllegalStateException("HTTP $code"))
                }
            }

            val conn = activeConn
                ?: return@withContext Result.failure(IllegalStateException("Too many redirects"))

            try {
                val totalBytes = conn.contentLengthLong.coerceAtLeast(-1L)
                val totalMb = if (totalBytes > 0) totalBytes / (1024f * 1024f) else 0f
                val digest = MessageDigest.getInstance("SHA-256")
                var downloadedBytes = 0L
                val buffer = ByteArray(16 * 1024)
                var lastEmitTime = 0L

                conn.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            downloadedBytes += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmitTime >= 80L) {
                                lastEmitTime = now
                                val dlMb = downloadedBytes / (1024f * 1024f)
                                val progress = if (totalBytes > 0) {
                                    (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                                } else -1f
                                withContext(Dispatchers.Main) {
                                    onProgress(progress, dlMb, totalMb)
                                }
                            }
                        }
                        output.flush()
                    }
                }

                val finalDlMb = downloadedBytes / (1024f * 1024f)
                withContext(Dispatchers.Main) {
                    onProgress(1f, finalDlMb, if (totalMb > 0f) totalMb else finalDlMb)
                }

                // Validate APK ZIP magic bytes ('P','K',0x03,0x04)
                if (!isValidApkFile(tempFile)) {
                    tempFile.delete()
                    return@withContext Result.failure(
                        UpdateVerificationException(
                            UpdateSecurityFailureReason.INVALID_APK,
                            "Downloaded file is not a valid APK package"
                        )
                    )
                }

                // Always verify SHA-256 digest when provided in version.json (delete file immediately on mismatch)
                val expectedNorm = normalizeSha256(expectedSha256)
                if (expectedNorm != null) {
                    val actualHash = digest.digest().joinToString("") { String.format(Locale.US, "%02x", it) }
                    if (!MessageDigest.isEqual(
                            actualHash.toByteArray(Charsets.US_ASCII),
                            expectedNorm.toByteArray(Charsets.US_ASCII)
                        )
                    ) {
                        tempFile.delete()
                        targetFile.delete()
                        return@withContext Result.failure(
                            UpdateVerificationException(
                                UpdateSecurityFailureReason.SHA256_MISMATCH,
                                "APK SHA-256 checksum mismatch"
                            )
                        )
                    }
                }

                // Verify APK package identity and signing certificate match before allowing installation (fail closed)
                val signatureCheck = verifyApkPackageAndSignature(context, tempFile)
                if (signatureCheck.isFailure) {
                    tempFile.delete()
                    return@withContext Result.failure(
                        signatureCheck.exceptionOrNull()
                            ?: UpdateVerificationException(
                                UpdateSecurityFailureReason.SIGNATURE_MISSING,
                                "APK signature verification failed"
                            )
                    )
                }

                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }
                Result.success(targetFile)
            } finally {
                conn.disconnect()
            }
        } catch (e: Exception) {
            tempFile.delete()
            Result.failure(e)
        }
    }

    fun computeFileSha256(file: File): String? {
        if (!file.exists() || !file.isFile) return null
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(16 * 1024)
            file.inputStream().use { input ->
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    digest.update(buffer, 0, read)
                }
            }
            digest.digest().joinToString("") { String.format(Locale.US, "%02x", it) }
        } catch (_: Exception) {
            null
        }
    }

    fun verifyApkSha256OrDelete(apkFile: File, expectedSha256: String?): Result<Unit> {
        val expectedNorm = normalizeSha256(expectedSha256) ?: return Result.success(Unit)
        val actualNorm = computeFileSha256(apkFile)?.lowercase(Locale.US)
        if (actualNorm == null || !MessageDigest.isEqual(
                actualNorm.toByteArray(Charsets.US_ASCII),
                expectedNorm.toByteArray(Charsets.US_ASCII)
            )
        ) {
            apkFile.delete()
            return Result.failure(
                UpdateVerificationException(
                    UpdateSecurityFailureReason.SHA256_MISMATCH,
                    "APK SHA-256 checksum mismatch"
                )
            )
        }
        return Result.success(Unit)
    }

    /**
     * Verifies that the downloaded APK archive belongs to the same packageName and is signed
     * with the same certificate as the currently installed app to prevent MITM or tampered updates.
     * Fails closed (returns Result.failure) if signatures cannot be extracted from either APK or app.
     */
    @Suppress("DEPRECATION")
    fun verifyApkPackageAndSignature(context: Context, apkFile: File): Result<Boolean> {
        return try {
            val pm = context.packageManager
            val archiveInfo = (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageArchiveInfo(
                    apkFile.absolutePath,
                    android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES or
                        android.content.pm.PackageManager.GET_SIGNATURES
                ) ?: pm.getPackageArchiveInfo(
                    apkFile.absolutePath,
                    android.content.pm.PackageManager.GET_SIGNATURES
                )
            } else {
                pm.getPackageArchiveInfo(
                    apkFile.absolutePath,
                    android.content.pm.PackageManager.GET_SIGNATURES
                )
            }) ?: return Result.failure(
                UpdateVerificationException(
                    UpdateSecurityFailureReason.INVALID_APK,
                    "Invalid APK package archive"
                )
            )

            if (archiveInfo.packageName != context.packageName) {
                return Result.failure(
                    UpdateVerificationException(
                        UpdateSecurityFailureReason.SIGNATURE_MISMATCH,
                        "APK package mismatch: expected ${context.packageName}, found ${archiveInfo.packageName}"
                    )
                )
            }

            val archiveDigests = extractSignatureSha256Set(archiveInfo)
            val installedDigests = buildSet {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    runCatching {
                        pm.getPackageInfo(
                            context.packageName,
                            android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
                        )
                    }.getOrNull()?.let { addAll(extractSignatureSha256Set(it)) }
                }
                runCatching {
                    pm.getPackageInfo(
                        context.packageName,
                        android.content.pm.PackageManager.GET_SIGNATURES
                    )
                }.getOrNull()?.let { addAll(extractSignatureSha256Set(it)) }
            }

            if (installedDigests.isEmpty()) {
                return Result.failure(
                    UpdateVerificationException(
                        UpdateSecurityFailureReason.SIGNATURE_MISSING,
                        "Installed application signing certificate could not be read"
                    )
                )
            }
            if (archiveDigests.isEmpty()) {
                return Result.failure(
                    UpdateVerificationException(
                        UpdateSecurityFailureReason.SIGNATURE_MISSING,
                        "Downloaded APK signing certificate could not be read"
                    )
                )
            }

            val hasMatchingCert = archiveDigests.any { it in installedDigests }
            if (!hasMatchingCert) {
                return Result.failure(
                    UpdateVerificationException(
                        UpdateSecurityFailureReason.SIGNATURE_MISMATCH,
                        "APK signing certificate does not match installed application signature"
                    )
                )
            }
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @Suppress("DEPRECATION")
    private fun extractSignatureSha256Set(packageInfo: android.content.pm.PackageInfo): Set<String> {
        val allSigs = mutableListOf<android.content.pm.Signature>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = packageInfo.signingInfo
            if (signingInfo != null) {
                signingInfo.apkContentsSigners?.let { allSigs.addAll(it) }
                signingInfo.signingCertificateHistory?.let { allSigs.addAll(it) }
            }
        }
        packageInfo.signatures?.let { allSigs.addAll(it) }
        if (allSigs.isEmpty()) return emptySet()

        return allSigs.mapNotNull { sig ->
            try {
                val digest = MessageDigest.getInstance("SHA-256").digest(sig.toByteArray())
                digest.joinToString("") { String.format(Locale.US, "%02x", it) }
            } catch (_: Exception) {
                null
            }
        }.toSet()
    }

    private fun isValidApkFile(file: File): Boolean {
        if (!file.exists() || file.length() < 1024L) return false
        return try {
            file.inputStream().use { input ->
                val header = ByteArray(4)
                val count = input.read(header)
                count == 4 &&
                    header[0] == 0x50.toByte() &&
                    header[1] == 0x4B.toByte() &&
                    header[2] == 0x03.toByte() &&
                    header[3] == 0x04.toByte()
            }
        } catch (_: Exception) {
            false
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return context.packageManager.canRequestPackageInstalls()
    }

    fun openUnknownSourcesSettings(context: Context): Boolean {
        return try {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                "package:${context.packageName}".toUri()
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun installApk(context: Context, apkFile: File, expectedSha256: String? = null): Boolean {
        return installApkWithResult(context, apkFile, expectedSha256).isSuccess
    }

    fun installApkWithResult(
        context: Context,
        apkFile: File,
        expectedSha256: String? = null
    ): Result<Unit> {
        if (!isValidApkFile(apkFile)) {
            apkFile.delete()
            return Result.failure(
                UpdateVerificationException(
                    UpdateSecurityFailureReason.INVALID_APK,
                    "Downloaded file is not a valid APK package"
                )
            )
        }

        // Re-hash the APK right before launching the installer (deletes file on mismatch)
        val shaCheck = verifyApkSha256OrDelete(apkFile, expectedSha256)
        if (shaCheck.isFailure) {
            return shaCheck
        }

        val sigCheck = verifyApkPackageAndSignature(context, apkFile)
        if (sigCheck.isFailure) {
            val err = sigCheck.exceptionOrNull()
            if (err is UpdateVerificationException && err.reason == UpdateSecurityFailureReason.SIGNATURE_MISMATCH) {
                apkFile.delete()
            }
            return Result.failure(
                err ?: UpdateVerificationException(
                    UpdateSecurityFailureReason.SIGNATURE_MISSING,
                    "APK signature verification failed"
                )
            )
        }

        return try {
            val apkUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (_: Exception) {
            try {
                val apkUri: Uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile
                )
                @Suppress("DEPRECATION")
                val fallback = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
                    data = apkUri
                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(fallback)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
