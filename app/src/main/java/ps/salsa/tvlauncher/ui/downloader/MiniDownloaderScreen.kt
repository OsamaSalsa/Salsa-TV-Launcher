package ps.salsa.tvlauncher.ui.downloader

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import ps.salsa.tvlauncher.util.LocaleHelper
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.ui.common.BindWebViewLifecycle
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.common.VirtualMouseDirection
import ps.salsa.tvlauncher.ui.common.clampVirtualMousePosition
import ps.salsa.tvlauncher.ui.common.dispatchVirtualMouseClick
import ps.salsa.tvlauncher.ui.common.dispatchVirtualMouseHover
import ps.salsa.tvlauncher.ui.common.findActivityContext
import ps.salsa.tvlauncher.ui.common.grantSafeWebPermissions
import ps.salsa.tvlauncher.ui.common.hardenWebView
import ps.salsa.tvlauncher.ui.common.injectWebViewStabilityShim
import ps.salsa.tvlauncher.ui.common.isWebViewDestroyed
import ps.salsa.tvlauncher.ui.common.postOnMain
import ps.salsa.tvlauncher.ui.common.resolveVirtualMouseScrollStepPx
import ps.salsa.tvlauncher.ui.common.resolveVirtualMouseStepPx
import ps.salsa.tvlauncher.ui.common.safeDestroyWebView
import ps.salsa.tvlauncher.ui.common.stepVirtualMouse
import androidx.compose.runtime.saveable.rememberSaveable
import ps.salsa.tvlauncher.ui.common.StoragePermissionPromptDialog
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvMidnightBackground
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary
import ps.salsa.tvlauncher.util.FilePermissionHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

@Composable
fun MiniDownloaderScreen(
    onBackToHome: () -> Unit,
    initialUrl: String? = null
) {
    val context = LocalContext.current
    val startInBrowser = !initialUrl.isNullOrBlank()
    var currentSubScreen by remember(initialUrl) {
        mutableStateOf(if (startInBrowser) DownloaderSubScreen.BROWSER else DownloaderSubScreen.KEYPAD)
    }
    var previousSubScreen by remember(initialUrl) {
        mutableStateOf(if (startInBrowser) DownloaderSubScreen.BROWSER else DownloaderSubScreen.KEYPAD)
    }
    var inputCode by remember { mutableStateOf("") }
    var activeUrlToLoad by remember(initialUrl) {
        mutableStateOf(initialUrl?.takeIf { it.isNotBlank() } ?: "https://aftv.news/")
    }

    val prefs = remember { context.getSharedPreferences("mini_downloader_history", Context.MODE_PRIVATE) }
    var downloadedFiles by remember { mutableStateOf<List<MiniDownloadedItem>>(emptyList()) }

    fun refreshDownloadedFiles() {
        val downloadDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.cacheDir
        if (downloadDir.exists()) {
            val list = downloadDir.listFiles { f ->
                f.isFile && !f.name.startsWith(".")
            }?.map { file ->
                MiniDownloadedItem(
                    file = file,
                    fileName = file.name,
                    fileSize = file.length(),
                    lastModified = file.lastModified(),
                    sourceUrl = prefs.getString("url_${file.name}", null)
                )
            }?.sortedByDescending { it.lastModified } ?: emptyList()
            downloadedFiles = list
        } else {
            downloadedFiles = emptyList()
        }
    }

    LaunchedEffect(Unit) {
        refreshDownloadedFiles()
    }

    var downloadState by remember { mutableStateOf<DownloadState>(DownloadState.Idle) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()

    data class PendingDownloadArgs(
        val downloadUrl: String,
        val userAgent: String?,
        val contentDisposition: String?,
        val mimeType: String?,
        val referer: String?
    )
    var pendingDownloadArgs by remember { mutableStateOf<PendingDownloadArgs?>(null) }
    var hasPromptedEntryPermission by rememberSaveable { mutableStateOf(false) }
    var showPermissionFallbackDialog by remember { mutableStateOf(false) }

    fun executeLaunchDownload(
        downloadUrl: String,
        userAgent: String?,
        contentDisposition: String?,
        mimeType: String?,
        referer: String?
    ) {
        downloadJob?.cancel()
        downloadJob = scope.launch(Dispatchers.IO) {
            var currentUrl = ps.salsa.tvlauncher.ui.common.DownloadUrlResolver.normalizeInitialDownloadUrl(downloadUrl)
            var currentReferer = referer ?: "https://aftv.news/"
            var discoveredHtmlFileName: String? = null
            val sessionCookies = linkedMapOf<String, String>()
            val baseUserAgent = if (!userAgent.isNullOrBlank()) {
                userAgent
            } else {
                "Mozilla/5.0 (Linux; Android 10; TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36 Downloader/1.4.3"
            }

            withContext(Dispatchers.Main) {
                downloadState = DownloadState.Downloading(
                    context.getString(R.string.mini_downloader_connecting),
                    0L,
                    -1L,
                    -1
                )
            }

            try {
                var connection: HttpURLConnection? = null
                var redirects = 0
                val maxRedirects = 14

                while (redirects < maxRedirects) {
                    val urlObj = URL(currentUrl)
                    val effectiveUa = ps.salsa.tvlauncher.ui.common.DownloadUrlResolver.resolveUserAgentForUrl(currentUrl, baseUserAgent)
                    val conn = (urlObj.openConnection() as HttpURLConnection).apply {
                        instanceFollowRedirects = false
                        connectTimeout = 20000
                        readTimeout = 30000
                        setRequestProperty("User-Agent", effectiveUa)
                        setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,application/vnd.android.package-archive,application/octet-stream,*/*;q=0.8")
                        setRequestProperty("Accept-Language", "en-US,en;q=0.9,ar;q=0.8")
                        setRequestProperty("Referer", currentReferer)
                        setRequestProperty("Connection", "keep-alive")

                        val webViewCookies = CookieManager.getInstance().getCookie(currentUrl)
                        val mergedCookies = buildString {
                            if (!webViewCookies.isNullOrBlank()) {
                                append(webViewCookies.trim().trimEnd(';'))
                            }
                            if (sessionCookies.isNotEmpty()) {
                                if (isNotEmpty()) append("; ")
                                append(sessionCookies.entries.joinToString("; ") { "${it.key}=${it.value}" })
                            }
                        }
                        if (mergedCookies.isNotBlank()) {
                            setRequestProperty("Cookie", mergedCookies)
                        }
                    }

                    val code = conn.responseCode

                    conn.headerFields["Set-Cookie"]?.forEach { cookieHeader ->
                        CookieManager.getInstance().setCookie(currentUrl, cookieHeader)
                        val pair = cookieHeader.substringBefore(";").trim()
                        val k = pair.substringBefore("=", "").trim()
                        val v = pair.substringAfter("=", "").trim()
                        if (k.isNotEmpty()) {
                            sessionCookies[k] = v
                        }
                    }

                    if (code in 300..399) {
                        val newLoc = conn.getHeaderField("Location")
                        conn.disconnect()
                        if (newLoc.isNullOrBlank()) {
                            break
                        }
                        currentReferer = currentUrl
                        val resolvedLoc = if (newLoc.startsWith("http://", ignoreCase = true) || newLoc.startsWith("https://", ignoreCase = true)) {
                            newLoc
                        } else {
                            URL(urlObj, newLoc).toString()
                        }
                        currentUrl = ps.salsa.tvlauncher.ui.common.DownloadUrlResolver.unwrapIntentUrl(resolvedLoc)
                        redirects++
                    } else if (code in 200..299) {
                        val contentType = conn.contentType
                        val finalDisposition = conn.getHeaderField("Content-Disposition")
                        val isApkDirect = currentUrl.endsWith(".apk", ignoreCase = true) ||
                                finalDisposition?.contains("attachment", ignoreCase = true) == true ||
                                finalDisposition?.contains(".apk", ignoreCase = true) == true ||
                                contentType?.contains("vnd.android.package-archive", ignoreCase = true) == true ||
                                contentType?.contains("octet-stream", ignoreCase = true) == true ||
                                contentType?.contains("application/x-apk", ignoreCase = true) == true

                        if (!isApkDirect && contentType?.startsWith("text/html", ignoreCase = true) == true) {
                            val htmlBody = try {
                                conn.inputStream.bufferedReader().use { it.readText() }
                            } catch (e: Exception) {
                                ""
                            }
                            conn.disconnect()

                            val htmlResult = ps.salsa.tvlauncher.ui.common.DownloadUrlResolver.parseHtmlDownloadPage(currentUrl, htmlBody)
                            if (!htmlResult.discoveredFileName.isNullOrBlank()) {
                                discoveredHtmlFileName = htmlResult.discoveredFileName
                            }
                            val targetLink = htmlResult.nextUrl

                            if (!targetLink.isNullOrBlank()) {
                                currentReferer = currentUrl
                                currentUrl = targetLink
                                redirects++
                                continue
                            } else {
                                withContext(Dispatchers.Main) {
                                    activeUrlToLoad = currentUrl
                                    currentSubScreen = DownloaderSubScreen.BROWSER
                                    downloadState = DownloadState.Idle
                                }
                                return@launch
                            }
                        } else {
                            connection = conn
                            break
                        }
                    } else {
                        connection = conn
                        break
                    }
                }

                val conn = connection ?: throw Exception("Failed to establish connection to $downloadUrl")
                val responseCode = conn.responseCode

                if (responseCode !in 200..299) {
                    conn.disconnect()
                    withContext(Dispatchers.Main) {
                        activeUrlToLoad = currentUrl
                        currentSubScreen = DownloaderSubScreen.BROWSER
                        downloadState = DownloadState.Idle
                    }
                    return@launch
                }

                val contentType = conn.contentType ?: mimeType
                val finalDisposition = conn.getHeaderField("Content-Disposition") ?: contentDisposition

                val guessedName = ps.salsa.tvlauncher.ui.common.WebPortalDownloadManager.extractGeneralFileName(
                    url = currentUrl,
                    contentDisposition = finalDisposition,
                    mimeType = contentType,
                    discoveredName = discoveredHtmlFileName
                )
                val resolvedMime = ps.salsa.tvlauncher.ui.common.WebPortalDownloadManager.resolveMimeType(
                    fileName = guessedName,
                    serverMimeType = contentType
                )
                val isApk = ps.salsa.tvlauncher.ui.common.WebPortalDownloadManager.isApkFile(guessedName, resolvedMime)
                val downloadDir = if (!isApk && Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    @Suppress("DEPRECATION")
                    val publicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    if (publicDir != null && (publicDir.exists() || publicDir.mkdirs()) && publicDir.canWrite()) {
                        publicDir
                    } else {
                        context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.cacheDir
                    }
                } else {
                    context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.cacheDir
                }
                if (!downloadDir.exists()) downloadDir.mkdirs()
                val outputFile = File(downloadDir, guessedName)

                val contentLength = conn.contentLength.toLong()
                var downloadedBytes = 0L

                withContext(Dispatchers.Main) {
                    downloadState = DownloadState.Downloading(guessedName, 0L, contentLength, 0)
                }

                conn.inputStream.use { inputStream ->
                    FileOutputStream(outputFile).use { outputStream ->
                        val buffer = ByteArray(64 * 1024)
                        var bytesRead: Int
                        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                            outputStream.write(buffer, 0, bytesRead)
                            downloadedBytes += bytesRead
                            val percent = if (contentLength > 0) {
                                ((downloadedBytes * 100) / contentLength).toInt().coerceIn(0, 100)
                            } else -1
                            withContext(Dispatchers.Main) {
                                downloadState = DownloadState.Downloading(guessedName, downloadedBytes, contentLength, percent)
                            }
                        }
                        outputStream.flush()
                    }
                }
                conn.disconnect()

                // Mirror non-APK downloads to Android 10+ MediaStore Downloads so user can find images/files outside app dir
                if (!isApk && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    try {
                        val values = android.content.ContentValues().apply {
                            put(android.provider.MediaStore.Downloads.DISPLAY_NAME, outputFile.name)
                            put(android.provider.MediaStore.Downloads.MIME_TYPE, resolvedMime)
                            put(android.provider.MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                            put(android.provider.MediaStore.Downloads.IS_PENDING, 1)
                        }
                        val inserted = context.contentResolver.insert(
                            android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                            values
                        )
                        if (inserted != null) {
                            context.contentResolver.openOutputStream(inserted)?.use { out ->
                                outputFile.inputStream().use { inp -> inp.copyTo(out) }
                            }
                            values.clear()
                            values.put(android.provider.MediaStore.Downloads.IS_PENDING, 0)
                            context.contentResolver.update(inserted, values, null, null)
                        }
                    } catch (_: Exception) {}
                }

                withContext(Dispatchers.Main) {
                    try {
                        prefs.edit { putString("url_${outputFile.name}", currentUrl) }
                    } catch (e: Exception) {
                        android.util.Log.w("MiniDownloaderScreen", "Failed to persist download source URL", e)
                    }
                    refreshDownloadedFiles()
                    downloadState = DownloadState.Completed(outputFile, guessedName, outputFile.length(), isApk = isApk)
                    if (isApk) {
                        installApk(context, outputFile)
                    } else {
                        Toast.makeText(
                            context,
                            context.getString(R.string.mini_downloader_file_saved, guessedName),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("MiniDownloaderScreen", "Direct download failed, falling back to browser", e)
                withContext(Dispatchers.Main) {
                    if (currentUrl.isNotBlank()) {
                        activeUrlToLoad = currentUrl
                        currentSubScreen = DownloaderSubScreen.BROWSER
                    }
                    downloadState = DownloadState.Idle
                }
            }
        }
    }

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        val granted = FilePermissionHelper.hasStoragePermission(context)
        val args = pendingDownloadArgs
        if (granted) {
            pendingDownloadArgs = null
            showPermissionFallbackDialog = false
            if (args != null) {
                executeLaunchDownload(args.downloadUrl, args.userAgent, args.contentDisposition, args.mimeType, args.referer)
            }
        } else {
            if (args != null || FilePermissionHelper.shouldFallbackToAppSettings(context)) {
                showPermissionFallbackDialog = true
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasPromptedEntryPermission && !FilePermissionHelper.hasStoragePermission(context)) {
            hasPromptedEntryPermission = true
            try {
                storagePermissionLauncher.launch(FilePermissionHelper.requiredStoragePermissions())
            } catch (_: Exception) {
                showPermissionFallbackDialog = true
            }
        }
    }

    fun launchDownload(
        downloadUrl: String,
        userAgent: String?,
        contentDisposition: String?,
        mimeType: String?,
        referer: String?
    ) {
        if (!FilePermissionHelper.hasStoragePermission(context)) {
            pendingDownloadArgs = PendingDownloadArgs(downloadUrl, userAgent, contentDisposition, mimeType, referer)
            if (FilePermissionHelper.shouldFallbackToAppSettings(context)) {
                showPermissionFallbackDialog = true
                return
            }
            try {
                storagePermissionLauncher.launch(FilePermissionHelper.requiredStoragePermissions())
                return
            } catch (_: Exception) {
                showPermissionFallbackDialog = true
                return
            }
        }
        executeLaunchDownload(downloadUrl, userAgent, contentDisposition, mimeType, referer)
    }

    fun submitCodeAndOpenBrowser(code: String) {
        val finalUrl = ps.salsa.tvlauncher.ui.common.buildSafeDownloaderUrl(code)
        if (finalUrl == null) {
            Toast.makeText(context, context.getString(R.string.error_invalid_url), Toast.LENGTH_SHORT).show()
            return
        }

        if (ps.salsa.tvlauncher.ui.common.DownloadUrlResolver.shouldInterceptAsDownload(finalUrl)) {
            launchDownload(
                ps.salsa.tvlauncher.ui.common.DownloadUrlResolver.normalizeInitialDownloadUrl(finalUrl),
                null,
                null,
                "application/vnd.android.package-archive",
                finalUrl
            )
            return
        }

        downloadState = DownloadState.Idle
        activeUrlToLoad = finalUrl
        currentSubScreen = DownloaderSubScreen.BROWSER
    }

    when (currentSubScreen) {
        DownloaderSubScreen.KEYPAD -> {
            BackHandler {
                onBackToHome()
            }

            KeypadScreen(
                inputCode = inputCode,
                onCodeChanged = { inputCode = it },
                onSubmit = { submitCodeAndOpenBrowser(inputCode) },
                onBackToHome = onBackToHome,
                downloadedFilesCount = downloadedFiles.size,
                onOpenDownloads = {
                    refreshDownloadedFiles()
                    previousSubScreen = DownloaderSubScreen.KEYPAD
                    currentSubScreen = DownloaderSubScreen.DOWNLOADS
                }
            )
        }

        DownloaderSubScreen.BROWSER -> {
            BackHandler {
                if (startInBrowser) {
                    onBackToHome()
                } else {
                    currentSubScreen = DownloaderSubScreen.KEYPAD
                }
            }

            BrowserScreen(
                url = activeUrlToLoad,
                onGoToKeypad = { currentSubScreen = DownloaderSubScreen.KEYPAD },
                onCloseToHome = onBackToHome,
                onRequestDownload = { dUrl, ua, disp, mime, ref ->
                    launchDownload(dUrl, ua, disp, mime, ref)
                },
                downloadedFilesCount = downloadedFiles.size,
                onOpenDownloads = {
                    refreshDownloadedFiles()
                    previousSubScreen = DownloaderSubScreen.BROWSER
                    currentSubScreen = DownloaderSubScreen.DOWNLOADS
                }
            )
        }

        DownloaderSubScreen.DOWNLOADS -> {
            BackHandler {
                currentSubScreen = previousSubScreen
            }

            MiniDownloadsManagerScreen(
                files = downloadedFiles,
                onInstallFile = { item -> openOrInstallDownloadedFile(context, item.file) },
                onRedownloadFile = { item ->
                    val url = item.sourceUrl
                    if (!url.isNullOrBlank()) {
                        Toast.makeText(context, context.getString(R.string.mini_downloader_redownloading), Toast.LENGTH_SHORT).show()
                        launchDownload(url, null, null, null, null)
                    } else {
                        Toast.makeText(context, "الرابط الأصلي غير متوفر لهذا الملف، يمكنك فتح المتصفح لتنزيله", Toast.LENGTH_LONG).show()
                    }
                },
                onDeleteFile = { item ->
                    try {
                        if (item.file.exists()) item.file.delete()
                        refreshDownloadedFiles()
                        Toast.makeText(context, context.getString(R.string.mini_downloader_file_deleted), Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        android.util.Log.w("MiniDownloaderScreen", "Failed to delete file", e)
                    }
                },
                onClearAllFiles = {
                    try {
                        downloadedFiles.forEach { if (it.file.exists()) it.file.delete() }
                        refreshDownloadedFiles()
                        Toast.makeText(context, context.getString(R.string.mini_downloader_all_cleared), Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        android.util.Log.w("MiniDownloaderScreen", "Failed to clear all downloads", e)
                    }
                },
                onBackToPrevious = {
                    currentSubScreen = previousSubScreen
                }
            )
        }
    }

    if (showPermissionFallbackDialog) {
        StoragePermissionPromptDialog(
            onGrantClick = {
                showPermissionFallbackDialog = false
                if (FilePermissionHelper.shouldFallbackToAppSettings(context)) {
                    FilePermissionHelper.openAppDetailsSettings(context)
                } else {
                    try {
                        storagePermissionLauncher.launch(FilePermissionHelper.requiredStoragePermissions())
                    } catch (_: Exception) {
                        FilePermissionHelper.openAppDetailsSettings(context)
                    }
                }
            },
            onDismiss = {
                showPermissionFallbackDialog = false
                val args = pendingDownloadArgs
                pendingDownloadArgs = null
                if (args != null && FilePermissionHelper.hasLegacyWritePermission(context)) {
                    executeLaunchDownload(args.downloadUrl, args.userAgent, args.contentDisposition, args.mimeType, args.referer)
                }
            }
        )
    }

    // Download Dialog & Delete Confirmation Dialog
    val dialogConfig = LocalConfiguration.current
    val dialogLayoutDir = LocalLayoutDirection.current

    when (val state = downloadState) {
        is DownloadState.Downloading -> {
            Dialog(onDismissRequest = { /* Prevent accidental dismissal during download */ }) {
                CompositionLocalProvider(
                    LocalContext provides context,
                    LocalConfiguration provides dialogConfig,
                    LocalLayoutDirection provides dialogLayoutDir
                ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF1E293B),
                    shadowElevation = 16.dp,
                    modifier = Modifier.width(440.dp).padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = TvAccentGold,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.mini_downloader_downloading),
                            color = TvTextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = LocaleHelper.bidiIsolate(state.fileName),
                            color = TvAccentGold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(18.dp))

                        if (state.percent >= 0) {
                            LinearProgressIndicator(
                                progress = { state.percent / 100f },
                                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                                color = TvAccentGold,
                                trackColor = Color.White.copy(alpha = 0.15f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val downloadedMb = state.downloadedBytes / (1024f * 1024f)
                            val totalMb = state.totalBytes / (1024f * 1024f)
                            Text(
                                text = stringResource(R.string.mini_downloader_status_format).format(state.percent, downloadedMb, totalMb),
                                color = TvTextSecondary,
                                fontSize = 13.sp
                            )
                        } else {
                            CircularProgressIndicator(
                                color = TvAccentGold,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val downloadedMb = state.downloadedBytes / (1024f * 1024f)
                            Text(
                                text = stringResource(R.string.mini_downloader_downloaded_mb).format(downloadedMb),
                                color = TvTextSecondary,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        TvFocusableCard(
                            onClick = {
                                downloadJob?.cancel()
                                downloadState = DownloadState.Idle
                            },
                            modifier = Modifier.height(42.dp).fillMaxWidth(0.6f)
                        ) { isFocused ->
                            Box(
                                modifier = Modifier.fillMaxSize().background(
                                    if (isFocused) Color.Red.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.12f),
                                    RoundedCornerShape(12.dp)
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(stringResource(R.string.action_cancel), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                }
            }
        }

        is DownloadState.Completed -> {
            Dialog(onDismissRequest = { downloadState = DownloadState.Idle }) {
                CompositionLocalProvider(
                    LocalContext provides context,
                    LocalConfiguration provides dialogConfig,
                    LocalLayoutDirection provides dialogLayoutDir
                ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF1E293B),
                    shadowElevation = 18.dp,
                    modifier = Modifier.width(460.dp).padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.mini_downloader_delete_prompt_title),
                            color = TvTextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${LocaleHelper.bidiIsolate(state.fileName)} (${stringResource(R.string.mini_downloader_downloaded_mb).format(state.fileSize / (1024f * 1024f))})",
                            color = TvAccentGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.mini_downloader_delete_prompt_desc),
                            color = TvTextSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Delete button (Requested by user: يسال عن حذف الملف بعد التنزيل)
                            TvFocusableCard(
                                onClick = {
                                    try {
                                        if (state.file.exists()) state.file.delete()
                                        refreshDownloadedFiles()
                                        Toast.makeText(context, context.getString(R.string.mini_downloader_file_deleted), Toast.LENGTH_SHORT).show()
                                    } catch (e: Exception) {
                                        android.util.Log.w("MiniDownloaderScreen", "Failed to delete completed file", e)
                                    }
                                    downloadState = DownloadState.Idle
                                },
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) { isFocused ->
                                Box(
                                    modifier = Modifier.fillMaxSize().background(
                                        if (isFocused) Color(0xFFEF4444) else Color(0xFFEF4444).copy(alpha = 0.35f),
                                        RoundedCornerShape(12.dp)
                                    ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.mini_downloader_delete_file),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            // Keep file button
                            TvFocusableCard(
                                onClick = { downloadState = DownloadState.Idle },
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) { isFocused ->
                                Box(
                                    modifier = Modifier.fillMaxSize().background(
                                        if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.12f),
                                        RoundedCornerShape(12.dp)
                                    ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.mini_downloader_keep_file),
                                        color = if (isFocused) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            // Re-install or Open file button
                            TvFocusableCard(
                                onClick = { openOrInstallDownloadedFile(context, state.file) },
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) { isFocused ->
                                Box(
                                    modifier = Modifier.fillMaxSize().background(
                                        if (isFocused) TvAccentGold else Color(0xFF334155),
                                        RoundedCornerShape(12.dp)
                                    ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(
                                            if (state.isApk) R.string.mini_downloader_install_again
                                            else R.string.web_portal_open_file
                                        ),
                                        color = if (isFocused) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            // View All Downloads button
                            TvFocusableCard(
                                onClick = {
                                    downloadState = DownloadState.Idle
                                    previousSubScreen = currentSubScreen
                                    currentSubScreen = DownloaderSubScreen.DOWNLOADS
                                    refreshDownloadedFiles()
                                },
                                modifier = Modifier.weight(1.1f).height(46.dp)
                            ) { isFocused ->
                                Box(
                                    modifier = Modifier.fillMaxSize().background(
                                        if (isFocused) TvAccentGold else Color(0xFFE11D48).copy(alpha = 0.35f),
                                        RoundedCornerShape(12.dp)
                                    ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.mini_downloader_view_downloads),
                                        color = if (isFocused) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
        }

        is DownloadState.Error -> {
            Dialog(onDismissRequest = { downloadState = DownloadState.Idle }) {
                CompositionLocalProvider(
                    LocalContext provides context,
                    LocalConfiguration provides dialogConfig,
                    LocalLayoutDirection provides dialogLayoutDir
                ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF1E293B),
                    shadowElevation = 16.dp,
                    modifier = Modifier.width(440.dp).padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = stringResource(R.string.mini_downloader_download_error), color = TvTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = LocaleHelper.bidiIsolate(state.message), color = TvTextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!state.url.isNullOrBlank()) {
                                TvFocusableCard(
                                    onClick = {
                                        activeUrlToLoad = state.url
                                        currentSubScreen = DownloaderSubScreen.BROWSER
                                        downloadState = DownloadState.Idle
                                    },
                                    modifier = Modifier.weight(1f).height(42.dp)
                                ) { isFocused ->
                                    Box(
                                        modifier = Modifier.fillMaxSize().background(
                                            if (isFocused) TvAccentGold else Color(0xFF334155),
                                            RoundedCornerShape(12.dp)
                                        ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.mini_downloader_open_in_browser),
                                            color = if (isFocused) Color.Black else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                            TvFocusableCard(
                                onClick = { downloadState = DownloadState.Idle },
                                modifier = Modifier.weight(if (!state.url.isNullOrBlank()) 0.6f else 1f).height(42.dp)
                            ) { isFocused ->
                                Box(
                                    modifier = Modifier.fillMaxSize().background(
                                        if (isFocused) Color.White else Color.White.copy(alpha = 0.12f),
                                        RoundedCornerShape(12.dp)
                                    ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "OK", color = if (isFocused) Color.Black else Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                }
            }
        }

        else -> {}
    }
}

private fun openOrInstallDownloadedFile(context: Context, file: File) {
    if (file.name.endsWith(".apk", ignoreCase = true)) {
        installApk(context, file)
        return
    }
    try {
        val fileUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val mime = ps.salsa.tvlauncher.ui.common.WebPortalDownloadManager.resolveMimeType(file.name, null)
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(fileUri, mime)
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(viewIntent)
    } catch (_: android.content.ActivityNotFoundException) {
        Toast.makeText(
            context,
            context.getString(R.string.web_portal_no_viewer_app),
            Toast.LENGTH_LONG
        ).show()
    } catch (e: Exception) {
        Toast.makeText(
            context,
            context.getString(R.string.mini_downloader_error_installer).format(e.localizedMessage ?: ""),
            Toast.LENGTH_LONG
        ).show()
    }
}

private fun installApk(context: Context, file: File) {
    try {
        if (!context.packageManager.canRequestPackageInstalls()) {
            Toast.makeText(
                context,
                context.getString(R.string.web_portal_allow_unknown_apps),
                Toast.LENGTH_LONG
            ).show()
            try {
                val settingsIntent = Intent(
                    android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(settingsIntent)
            } catch (_: Exception) {}
            return
        }
        val apkUri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(installIntent)
    } catch (e: Exception) {
        android.util.Log.w("MiniDownloaderScreen", "Failed to open APK installer", e)
        Toast.makeText(
            context,
            context.getString(R.string.mini_downloader_error_installer).format(e.localizedMessage ?: ""),
            Toast.LENGTH_LONG
        ).show()
    }
}

/**
 * Screen 1: Calculator-like numeric entry screen (Fits at least 7 digits)
 * 7 8 9
 * 4 5 6
 * 1 2 3
 *   0 OK / Enter
 */
@Composable
fun KeypadScreen(
    inputCode: String,
    onCodeChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onBackToHome: () -> Unit,
    downloadedFilesCount: Int = 0,
    onOpenDownloads: () -> Unit = {}
) {
    fun appendDigit(d: String) {
        if (inputCode.length < 24) {
            onCodeChanged(inputCode + d)
        }
    }

    fun removeDigit() {
        if (inputCode.isNotEmpty()) {
            onCodeChanged(inputCode.dropLast(1))
        }
    }

    fun clearAll() {
        onCodeChanged("")
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF881337), // Crimson/Rose deep tone matching Downloader
                        TvMidnightBackground,
                        Color(0xFF020617)
                    )
                )
            )
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .onKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                if (native.action == KeyEvent.ACTION_DOWN) {
                    when (native.keyCode) {
                        KeyEvent.KEYCODE_0, KeyEvent.KEYCODE_NUMPAD_0 -> { appendDigit("0"); true }
                        KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_NUMPAD_1 -> { appendDigit("1"); true }
                        KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_NUMPAD_2 -> { appendDigit("2"); true }
                        KeyEvent.KEYCODE_3, KeyEvent.KEYCODE_NUMPAD_3 -> { appendDigit("3"); true }
                        KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_NUMPAD_4 -> { appendDigit("4"); true }
                        KeyEvent.KEYCODE_5, KeyEvent.KEYCODE_NUMPAD_5 -> { appendDigit("5"); true }
                        KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_NUMPAD_6 -> { appendDigit("6"); true }
                        KeyEvent.KEYCODE_7, KeyEvent.KEYCODE_NUMPAD_7 -> { appendDigit("7"); true }
                        KeyEvent.KEYCODE_8, KeyEvent.KEYCODE_NUMPAD_8 -> { appendDigit("8"); true }
                        KeyEvent.KEYCODE_9, KeyEvent.KEYCODE_NUMPAD_9 -> { appendDigit("9"); true }
                        KeyEvent.KEYCODE_DEL -> { removeDigit(); true }
                        KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> { onSubmit(); true }
                        else -> false
                    }
                } else false
            }
    ) {
        val isLandscape = maxWidth >= 580.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TvFocusableCard(
                        onClick = onBackToHome,
                        modifier = Modifier.size(40.dp)
                    ) { isFocused ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Home", tint = if (isFocused) Color.Black else Color.White, modifier = Modifier.size(20.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFE11D48)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = stringResource(R.string.mini_downloader_title),
                            color = TvTextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = stringResource(R.string.mini_downloader_subtitle),
                            color = TvTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Downloads Library button with Count Badge
                    TvFocusableCard(
                        onClick = onOpenDownloads,
                        modifier = Modifier.height(38.dp)
                    ) { isFocused ->
                        Row(
                            modifier = Modifier
                                .fillMaxHeight()
                                .background(
                                    if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.12f),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = "Downloads",
                                tint = if (isFocused) Color.Black else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.mini_downloader_downloads_btn),
                                color = if (isFocused) Color.Black else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (downloadedFilesCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (isFocused) Color.Black else Color(0xFFE11D48))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "$downloadedFilesCount",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    // Instruction badge (Clean, neutral)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.mini_downloader_quick_title),
                            color = TvAccentGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (isLandscape) {
                // Landscape Side-by-Side: Display + GO on Left, Keypad on Right
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Column: Display Box + Prominent GO Button + Hint
                    Column(
                        modifier = Modifier.width(340.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Display Box: ONLY Numbers!
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF0A1120))
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (inputCode.isEmpty()) "123456" else inputCode,
                                color = if (inputCode.isEmpty()) Color.White.copy(alpha = 0.25f) else Color.White,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 2.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // GO Button (Width matches Display Box)
                        TvFocusableCard(
                            onClick = onSubmit,
                            scaleUpRatio = 1.05f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) { isFocused ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (isFocused) Brush.horizontalGradient(listOf(Color(0xFFE11D48), TvAccentGold))
                                        else Brush.horizontalGradient(listOf(Color(0xFFBE123C), Color(0xFF9F1239))),
                                        RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.mini_downloader_go),
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Helpful Hint pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.mini_downloader_hint_code),
                                color = TvTextSecondary,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(36.dp))

                    // Right Column: Keypad
                    val buttonWidth = 76.dp
                    val buttonHeight = 44.dp

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Row 1: 7 8 9
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KeypadNumberButton("7", buttonWidth, buttonHeight) { appendDigit("7") }
                            KeypadNumberButton("8", buttonWidth, buttonHeight) { appendDigit("8") }
                            KeypadNumberButton("9", buttonWidth, buttonHeight) { appendDigit("9") }
                        }

                        // Row 2: 4 5 6
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KeypadNumberButton("4", buttonWidth, buttonHeight) { appendDigit("4") }
                            KeypadNumberButton("5", buttonWidth, buttonHeight) { appendDigit("5") }
                            KeypadNumberButton("6", buttonWidth, buttonHeight) { appendDigit("6") }
                        }

                        // Row 3: 1 2 3
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KeypadNumberButton("1", buttonWidth, buttonHeight) { appendDigit("1") }
                            KeypadNumberButton("2", buttonWidth, buttonHeight) { appendDigit("2") }
                            KeypadNumberButton("3", buttonWidth, buttonHeight) { appendDigit("3") }
                        }

                        // Row 4: Clear (C), 0, Backspace (⌫)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KeypadActionButton("C", Color(0xFFEF4444), buttonWidth, buttonHeight) { clearAll() }
                            KeypadNumberButton("0", buttonWidth, buttonHeight) { appendDigit("0") }
                            KeypadActionButton("⌫", Color(0xFFF59E0B), buttonWidth, buttonHeight) { removeDigit() }
                        }
                    }
                }
            } else {
                // Portrait Layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Display Box: ONLY Numbers
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0A1120))
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (inputCode.isEmpty()) "123456" else inputCode,
                            color = if (inputCode.isEmpty()) Color.White.copy(alpha = 0.25f) else Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 2.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val pBtnWidth = 84.dp
                    val pBtnHeight = 46.dp

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KeypadNumberButton("7", pBtnWidth, pBtnHeight) { appendDigit("7") }
                            KeypadNumberButton("8", pBtnWidth, pBtnHeight) { appendDigit("8") }
                            KeypadNumberButton("9", pBtnWidth, pBtnHeight) { appendDigit("9") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KeypadNumberButton("4", pBtnWidth, pBtnHeight) { appendDigit("4") }
                            KeypadNumberButton("5", pBtnWidth, pBtnHeight) { appendDigit("5") }
                            KeypadNumberButton("6", pBtnWidth, pBtnHeight) { appendDigit("6") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KeypadNumberButton("1", pBtnWidth, pBtnHeight) { appendDigit("1") }
                            KeypadNumberButton("2", pBtnWidth, pBtnHeight) { appendDigit("2") }
                            KeypadNumberButton("3", pBtnWidth, pBtnHeight) { appendDigit("3") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KeypadActionButton("C", Color(0xFFEF4444), pBtnWidth, pBtnHeight) { clearAll() }
                            KeypadNumberButton("0", pBtnWidth, pBtnHeight) { appendDigit("0") }
                            KeypadActionButton("⌫", Color(0xFFF59E0B), pBtnWidth, pBtnHeight) { removeDigit() }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        TvFocusableCard(
                            onClick = onSubmit,
                            scaleUpRatio = 1.05f,
                            modifier = Modifier
                                .width(268.dp)
                                .height(50.dp)
                        ) { isFocused ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (isFocused) Brush.horizontalGradient(listOf(Color(0xFFE11D48), TvAccentGold))
                                        else Brush.horizontalGradient(listOf(Color(0xFFBE123C), Color(0xFF9F1239))),
                                        RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.mini_downloader_go),
                                        color = Color.White,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KeypadNumberButton(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        scaleUpRatio = 1.1f,
        modifier = Modifier.size(width, height)
    ) { isFocused ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isFocused) TvAccentGold else Color(0xFF151F35),
                    RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (isFocused) Color.Black else Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun KeypadActionButton(
    text: String,
    accentColor: Color,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        scaleUpRatio = 1.1f,
        modifier = Modifier.size(width, height)
    ) { isFocused ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isFocused) accentColor else accentColor.copy(alpha = 0.25f),
                    RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (isFocused) Color.Black else Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Screen 2: Full-screen Web Browser with Virtual Mouse Cursor & Top Corner '#' Button
 */
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun BrowserScreen(
    url: String,
    onGoToKeypad: () -> Unit,
    onCloseToHome: () -> Unit,
    onRequestDownload: (url: String, userAgent: String?, contentDisposition: String?, mimeType: String?, referer: String?) -> Unit,
    downloadedFilesCount: Int = 0,
    onOpenDownloads: () -> Unit = {}
) {
    val browserContext = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var crashCount by remember { mutableStateOf(0) }
    var currentDisplayUrl by remember { mutableStateOf(url) }
    var editableUrlText by remember(url) { mutableStateOf(url) }
    var isLoading by remember { mutableStateOf(true) }
    var lastLoadedUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentDisplayUrl) {
        if (currentDisplayUrl.isNotBlank()) {
            editableUrlText = currentDisplayUrl
        }
    }

    fun navigateToEditableUrl() {
        val target = ps.salsa.tvlauncher.ui.common.buildSafeDownloaderUrl(editableUrlText)
        if (target == null) {
            Toast.makeText(browserContext, browserContext.getString(R.string.error_invalid_url), Toast.LENGTH_SHORT).show()
            return
        }
        currentDisplayUrl = target
        lastLoadedUrl = target
        webViewRef?.loadUrl(target)
    }

    // Viewport dimensions and Virtual Mouse position (matched 1:1 to WebView box)
    var viewportWidthPx by remember { mutableFloatStateOf(1920f) }
    var viewportHeightPx by remember { mutableFloatStateOf(1000f) }
    var cursorX by remember { mutableFloatStateOf(960f) }
    var cursorY by remember { mutableFloatStateOf(500f) }
    var isCursorClicking by remember { mutableStateOf(false) }

    val browserViewportFocusRequester = remember { FocusRequester() }
    val topBarFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        try { browserViewportFocusRequester.requestFocus() } catch (_: Exception) {}
    }

    fun effectiveViewportSize(): Pair<Float, Float> {
        val w = webViewRef?.width?.takeIf { it > 0 }?.toFloat() ?: viewportWidthPx
        val h = webViewRef?.height?.takeIf { it > 0 }?.toFloat() ?: viewportHeightPx
        return w.coerceAtLeast(1f) to h.coerceAtLeast(1f)
    }

    LaunchedEffect(viewportWidthPx, viewportHeightPx, webViewRef) {
        val (vw, vh) = effectiveViewportSize()
        val (cx, cy) = clampVirtualMousePosition(cursorX, cursorY, vw, vh)
        cursorX = cx
        cursorY = cy
    }

    // Active Web Input Box State (for non-YouTube web pages)
    var showWebInputModal by remember { mutableStateOf(false) }
    var webInputText by remember { mutableStateOf("") }
    var webInputPlaceholder by remember { mutableStateOf("") }
    var webInputType by remember { mutableStateOf("text") }

    fun dispatchClickAtCursor() {
        val webView = webViewRef ?: return
        val isYt = ps.salsa.tvlauncher.ui.common.WebPortalDownloadManager.isYoutubeHost(currentDisplayUrl)
        isCursorClicking = true
        val dispatched = dispatchVirtualMouseClick(
            targetView = webView,
            x = cursorX,
            y = cursorY,
            enableSoftKeyboardOnEditableInput = !isYt
        ) {
            isCursorClicking = false
        }
        if (!dispatched) {
            isCursorClicking = false
        }
    }

    fun moveOrScrollCursor(direction: VirtualMouseDirection, repeatCount: Int) {
        val webView = webViewRef
        val (vw, vh) = effectiveViewportSize()
        val canScroll = when (direction) {
            VirtualMouseDirection.LEFT -> webView?.canScrollHorizontally(-1) == true
            VirtualMouseDirection.RIGHT -> webView?.canScrollHorizontally(1) == true
            VirtualMouseDirection.UP -> webView?.canScrollVertically(-1) == true
            VirtualMouseDirection.DOWN -> webView?.canScrollVertically(1) == true
        }
        val stepResult = stepVirtualMouse(
            currentX = cursorX,
            currentY = cursorY,
            viewportWidth = vw,
            viewportHeight = vh,
            direction = direction,
            stepPx = resolveVirtualMouseStepPx(vw, vh, repeatCount),
            scrollStepPx = resolveVirtualMouseScrollStepPx(vh),
            canScrollInDirection = canScroll
        )
        if (direction == VirtualMouseDirection.UP &&
            stepResult.reachedEdgeBeyondLimit &&
            repeatCount == 0
        ) {
            try { topBarFocusRequester.requestFocus() } catch (_: Exception) {}
            return
        }
        cursorX = stepResult.nextX
        cursorY = stepResult.nextY
        if (stepResult.scrollDx != 0 || stepResult.scrollDy != 0) {
            webView?.scrollBy(stepResult.scrollDx, stepResult.scrollDy)
        }
        dispatchVirtualMouseHover(webView, cursorX, cursorY)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                if (native.action == KeyEvent.ACTION_DOWN) {
                    when (native.keyCode) {
                        KeyEvent.KEYCODE_POUND -> {
                            onGoToKeypad()
                            true
                        }
                        KeyEvent.KEYCODE_BACK -> {
                            val wv = webViewRef
                            if (wv != null && wv.canGoBack()) {
                                wv.goBack()
                                true
                            } else {
                                onGoToKeypad()
                                true
                            }
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        // Top Browser Bar docked cleanly ABOVE the WebView so top web page menus remain unobstructed
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A0F1E))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Small "#" Badge button to return to keypad (اشارة # صغيرة)
            TvFocusableCard(
                onClick = onGoToKeypad,
                modifier = Modifier
                    .size(38.dp)
                    .focusRequester(topBarFocusRequester)
            ) { isFocused ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isFocused) TvAccentGold else Color(0xFFE11D48),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#",
                        color = if (isFocused) Color.Black else Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Large Editable URL Input Container (requires pressing OK before opening keyboard)
            ps.salsa.tvlauncher.ui.common.TvTextField(
                value = editableUrlText,
                onValueChange = { editableUrlText = it },
                placeholder = "https://...",
                leadingIcon = Icons.Default.Language,
                imeAction = ImeAction.Go,
                onImeAction = { navigateToEditableUrl() },
                modifier = Modifier.weight(1f)
            )

            // Prominent "انتقال" (GO) Button to load page (زر انتقال لفتح الصفحة)
            TvFocusableCard(
                onClick = {
                    navigateToEditableUrl()
                    try { browserViewportFocusRequester.requestFocus() } catch (_: Exception) {}
                },
                scaleUpRatio = 1.05f,
                modifier = Modifier.height(48.dp)
            ) { isFocused ->
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .background(
                            if (isFocused) TvAccentGold else Color(0xFF2563EB),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = stringResource(R.string.mini_downloader_go),
                        tint = if (isFocused) Color.Black else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.mini_downloader_go),
                        color = if (isFocused) Color.Black else Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Refresh button
            TvFocusableCard(
                onClick = { webViewRef?.reload() },
                modifier = Modifier.size(38.dp)
            ) { isFocused ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.14f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reload",
                        tint = if (isFocused) Color.Black else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Downloads Library button in Browser
            TvFocusableCard(
                onClick = onOpenDownloads,
                modifier = Modifier.height(38.dp)
            ) { isFocused ->
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .background(
                            if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = "Downloads",
                        tint = if (isFocused) Color.Black else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    if (downloadedFilesCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isFocused) Color.Black else Color(0xFFE11D48))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "$downloadedFilesCount",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Close to Launcher button
            TvFocusableCard(
                onClick = onCloseToHome,
                modifier = Modifier.size(38.dp)
            ) { isFocused ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isFocused) Color(0xFFEF4444) else Color.White.copy(alpha = 0.14f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Dedicated WebView + Virtual Mouse Viewport (full unobstructed 0..maxX, 0..maxY reach)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .focusRequester(browserViewportFocusRequester)
                .focusable()
                .onKeyEvent { keyEvent ->
                    val native = keyEvent.nativeKeyEvent
                    if (native.action == KeyEvent.ACTION_DOWN) {
                        when (native.keyCode) {
                            KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_SETTINGS -> {
                                try { topBarFocusRequester.requestFocus() } catch (_: Exception) {}
                                true
                            }
                            KeyEvent.KEYCODE_DPAD_LEFT -> {
                                moveOrScrollCursor(VirtualMouseDirection.LEFT, native.repeatCount)
                                true
                            }
                            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                moveOrScrollCursor(VirtualMouseDirection.RIGHT, native.repeatCount)
                                true
                            }
                            KeyEvent.KEYCODE_DPAD_UP -> {
                                moveOrScrollCursor(VirtualMouseDirection.UP, native.repeatCount)
                                true
                            }
                            KeyEvent.KEYCODE_DPAD_DOWN -> {
                                moveOrScrollCursor(VirtualMouseDirection.DOWN, native.repeatCount)
                                true
                            }
                            KeyEvent.KEYCODE_DPAD_CENTER,
                            KeyEvent.KEYCODE_ENTER,
                            KeyEvent.KEYCODE_NUMPAD_ENTER,
                            KeyEvent.KEYCODE_BUTTON_A -> {
                                dispatchClickAtCursor()
                                true
                            }
                            else -> false
                        }
                    } else false
                }
        ) {
            val density = androidx.compose.ui.platform.LocalDensity.current
            viewportWidthPx = with(density) { maxWidth.toPx() }
            viewportHeightPx = with(density) { maxHeight.toPx() }

            // WebView
            androidx.compose.runtime.key(crashCount) {
                val downloaderCodecFilterMode = if (ps.salsa.tvlauncher.ui.common.shouldUseConservativeWebViewMode) {
                    ps.salsa.tvlauncher.ui.common.WebViewCodecFilterMode.STRICT_H264_720P
                } else {
                    ps.salsa.tvlauncher.ui.common.WebViewCodecFilterMode.NONE
                }
                AndroidView(
                    factory = { ctx ->
                        ps.salsa.tvlauncher.ui.common.ensureWebViewCacheDirs(ctx.applicationContext)
                        (ctx.applicationContext as? ps.salsa.tvlauncher.SalsaTvApp)?.trimNonEssentialMemoryForWebView()
                        WebView(ctx.findActivityContext()).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            isFocusable = false
                            isFocusableInTouchMode = false
                            isClickable = true

                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                mediaPlaybackRequiresUserGesture = true
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                setSupportZoom(true)
                                builtInZoomControls = true
                                displayZoomControls = false
                                allowFileAccess = false
                                allowContentAccess = false
                                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                userAgentString = "Mozilla/5.0 (Linux; Android 10; TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36 Downloader/1.4.3"
                                safeBrowsingEnabled = true
                            }

                            CookieManager.getInstance().let { cm ->
                                cm.setAcceptCookie(true)
                                cm.setAcceptThirdPartyCookies(this, true)
                            }

                            val downloaderAllowedOrigins = ps.salsa.tvlauncher.ui.common.buildAllowedOriginRules(
                                primaryUrl = url,
                                extraOrigins = setOf(
                                    "https://aftv.news",
                                    "https://go.aftvnews.com",
                                    "https://*.aftvnews.com"
                                )
                            )
                            val downloaderDocumentStartOrigins = ps.salsa.tvlauncher.ui.common.buildDocumentStartOriginRules(
                                primaryUrl = url,
                                extraOrigins = setOf(
                                    "https://aftv.news",
                                    "https://go.aftvnews.com",
                                    "https://*.aftvnews.com"
                                )
                            )
                            ps.salsa.tvlauncher.ui.common.installDocumentStartShim(
                                webView = this,
                                script = ps.salsa.tvlauncher.ui.common.buildWebViewStabilityShimScript(
                                    disableWebGl = true,
                                    codecFilterMode = downloaderCodecFilterMode
                                ),
                                allowedOrigins = downloaderDocumentStartOrigins
                            )
                            hardenWebView(this, disableWebGl = true)
                            ps.salsa.tvlauncher.ui.common.registerOriginScopedWebMessageBridge(
                                webView = this,
                                jsObjectName = "SalsaWebInputBridge",
                                allowedOriginRules = downloaderAllowedOrigins
                            ) { payload, sourceOrigin ->
                                if (ps.salsa.tvlauncher.ui.common.WebPortalDownloadManager.isYoutubeHost(sourceOrigin)) {
                                    return@registerOriginScopedWebMessageBridge
                                }
                                try {
                                    val obj = org.json.JSONObject(payload)
                                    val value = obj.optString("value", "")
                                    val placeholder = obj.optString("placeholder", "")
                                    val inputType = obj.optString("inputType", "text").ifBlank { "text" }
                                    postOnMain {
                                        webInputText = value
                                        webInputPlaceholder = placeholder
                                        webInputType = inputType
                                        showWebInputModal = true
                                    }
                                } catch (_: Exception) {}
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onPermissionRequest(request: PermissionRequest?) {
                                    grantSafeWebPermissions(request)
                                }
                            }

                            webViewClient = object : WebViewClient() {
                                private val retriedProtocolUrls = mutableSetOf<String>()

                                override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                                    android.util.Log.w(
                                        "MiniDownloader",
                                        "WebView render process gone (didCrash=${detail?.didCrash()})"
                                    )
                                    (ctx.applicationContext as? ps.salsa.tvlauncher.SalsaTvApp)?.trimNonEssentialMemoryForWebView()
                                    if (webViewRef === view) webViewRef = null
                                    safeDestroyWebView(view, rendererGone = true)
                                    postOnMain(350L) {
                                        try {
                                            Toast.makeText(ctx, ctx.getString(R.string.mini_downloader_browser_crash), Toast.LENGTH_SHORT).show()
                                        } catch (_: Exception) {}
                                        onGoToKeypad()
                                    }
                                    return true
                                }

                                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                    val rawUrl = request?.url?.toString() ?: return false
                                    if (rawUrl.startsWith("file://", ignoreCase = true) ||
                                        rawUrl.startsWith("content://", ignoreCase = true)
                                    ) {
                                        return true
                                    }
                                    if (ps.salsa.tvlauncher.ui.common.DownloadUrlResolver.shouldInterceptAsDownload(rawUrl)) {
                                        onRequestDownload(
                                            ps.salsa.tvlauncher.ui.common.DownloadUrlResolver.normalizeInitialDownloadUrl(rawUrl),
                                            view?.settings?.userAgentString,
                                            null,
                                            "application/vnd.android.package-archive",
                                            currentDisplayUrl
                                        )
                                        return true
                                    }
                                    if (rawUrl.startsWith("intent://", ignoreCase = true)) {
                                        val unwrapped = ps.salsa.tvlauncher.ui.common.DownloadUrlResolver.unwrapIntentUrl(rawUrl)
                                        if (unwrapped != rawUrl && (unwrapped.startsWith("http://", ignoreCase = true) || unwrapped.startsWith("https://", ignoreCase = true))) {
                                            view?.loadUrl(unwrapped)
                                            return true
                                        }
                                        return true
                                    }
                                    return false
                                }

                                override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: android.webkit.WebResourceError?) {
                                    super.onReceivedError(view, request, error)
                                    if (request?.isForMainFrame == true) {
                                        val failingUrl = request.url?.toString() ?: ""
                                        if (ps.salsa.tvlauncher.ui.common.DownloadUrlResolver.shouldInterceptAsDownload(failingUrl)) {
                                            onRequestDownload(
                                                ps.salsa.tvlauncher.ui.common.DownloadUrlResolver.normalizeInitialDownloadUrl(failingUrl),
                                                view?.settings?.userAgentString,
                                                null,
                                                "application/vnd.android.package-archive",
                                                currentDisplayUrl
                                            )
                                        } else if (failingUrl.startsWith("http://", ignoreCase = true)) {
                                            val normalizedKey = failingUrl.substringAfter("://").lowercase()
                                            if (retriedProtocolUrls.add(normalizedKey)) {
                                                val upgradedUrl = failingUrl.replaceFirst("http://", "https://", ignoreCase = true)
                                                view?.loadUrl(upgradedUrl)
                                            }
                                        }
                                    }
                                }

                                override fun onPageStarted(view: WebView?, startedUrl: String?, favicon: Bitmap?) {
                                    super.onPageStarted(view, startedUrl, favicon)
                                    injectWebViewStabilityShim(
                                        view,
                                        disableWebGl = true,
                                        codecFilterMode = downloaderCodecFilterMode
                                    )
                                    ps.salsa.tvlauncher.ui.common.DownloadUrlResolver.injectPopupAndBlankTargetShim(view)
                                    if (!ps.salsa.tvlauncher.ui.common.WebPortalDownloadManager.isYoutubeHost(startedUrl.orEmpty())) {
                                        ps.salsa.tvlauncher.ui.common.injectWebInputKeyboardShim(view)
                                    }
                                    isLoading = true
                                    startedUrl?.let { currentDisplayUrl = it }
                                }

                                override fun onPageCommitVisible(view: WebView?, commitUrl: String?) {
                                    super.onPageCommitVisible(view, commitUrl)
                                    injectWebViewStabilityShim(
                                        view,
                                        disableWebGl = true,
                                        codecFilterMode = downloaderCodecFilterMode
                                    )
                                }

                                override fun onPageFinished(view: WebView?, finishedUrl: String?) {
                                    super.onPageFinished(view, finishedUrl)
                                    injectWebViewStabilityShim(
                                        view,
                                        disableWebGl = true,
                                        codecFilterMode = downloaderCodecFilterMode
                                    )
                                    ps.salsa.tvlauncher.ui.common.DownloadUrlResolver.injectPopupAndBlankTargetShim(view)
                                    if (!ps.salsa.tvlauncher.ui.common.WebPortalDownloadManager.isYoutubeHost(finishedUrl.orEmpty())) {
                                        ps.salsa.tvlauncher.ui.common.injectWebInputKeyboardShim(view)
                                    }
                                    isLoading = false
                                    finishedUrl?.let { currentDisplayUrl = it }

                                    // Auto-fast-forward aftvnews countdown and prevent pausing
                                    if (finishedUrl?.contains("aftvnews.com", ignoreCase = true) == true ||
                                        finishedUrl?.contains("aftv.news", ignoreCase = true) == true
                                    ) {
                                        view?.evaluateJavascript(
                                            """
                                            (function() {
                                                try {
                                                    if (typeof seconds !== 'undefined') {
                                                        seconds = 0;
                                                    }
                                                    if (typeof paused !== 'undefined') {
                                                        paused = false;
                                                    }
                                                    var link = document.querySelector('#redirect_message a') || document.querySelector('#redirect_noscript a');
                                                    if (link && link.href) {
                                                        window.location.href = link.href;
                                                    }
                                                } catch(e) {}
                                            })();
                                            """.trimIndent(),
                                            null
                                        )
                                    }
                                }
                            }

                            setDownloadListener { dUrl, userAgent, contentDisposition, mimetype, _ ->
                                val effectiveUa = if (!userAgent.isNullOrBlank()) userAgent else settings.userAgentString
                                onRequestDownload(dUrl, effectiveUa, contentDisposition, mimetype, currentDisplayUrl)
                            }

                            val targetUrl = currentDisplayUrl.ifBlank { url }
                            loadUrl(targetUrl)
                            lastLoadedUrl = targetUrl
                            webViewRef = this
                        }
                    },
                    update = { webView ->
                        webViewRef = webView
                        webView.isFocusable = false
                        webView.isFocusableInTouchMode = false
                    },
                    onRelease = { webView ->
                        if (webViewRef === webView) webViewRef = null
                        safeDestroyWebView(webView)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            LaunchedEffect(url) {
                if (url.isNotBlank() && url != lastLoadedUrl) {
                    lastLoadedUrl = url
                    webViewRef?.loadUrl(url)
                }
            }

            // Virtual Mouse Cursor (مؤشر الماوس)
            VirtualMousePointer(
                x = cursorX,
                y = cursorY,
                isClicking = isCursorClicking
            )
        }
    }

    if (showWebInputModal && !ps.salsa.tvlauncher.ui.common.WebPortalDownloadManager.isYoutubeHost(currentDisplayUrl)) {
        ps.salsa.tvlauncher.ui.common.WebInputKeyboardDialog(
            initialText = webInputText,
            placeholder = webInputPlaceholder,
            inputType = webInputType,
            onDismiss = {
                showWebInputModal = false
                try { browserViewportFocusRequester.requestFocus() } catch (_: Exception) {}
            },
            onSubmit = { submittedText, triggerEnterSubmit ->
                showWebInputModal = false
                ps.salsa.tvlauncher.ui.common.applyTextToActiveWebInput(
                    webView = webViewRef,
                    text = submittedText,
                    submitForm = triggerEnterSubmit
                )
                try { browserViewportFocusRequester.requestFocus() } catch (_: Exception) {}
            }
        )
    }

    BindWebViewLifecycle(webViewRef)

    DisposableEffect(Unit) {
        onDispose {
            safeDestroyWebView(webViewRef)
            webViewRef = null
        }
    }
}

