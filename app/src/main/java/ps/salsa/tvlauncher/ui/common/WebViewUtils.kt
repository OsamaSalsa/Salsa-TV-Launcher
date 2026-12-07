package ps.salsa.tvlauncher.ui.common

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.PermissionRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File
import java.util.Collections
import java.util.WeakHashMap

const val YOUTUBE_TV_USER_AGENT =
    "Mozilla/5.0 (SMART-TV; Linux; Tizen 6.5) AppleWebKit/537.36 (KHTML, like Gecko) SamsungBrowser/5.0 Chrome/85.0.4183.93 TV Safari/537.36"

private val mainHandler by lazy { Handler(Looper.getMainLooper()) }
private val destroyedWebViews: MutableSet<WebView> =
    Collections.synchronizedSet(Collections.newSetFromMap(WeakHashMap()))

fun postOnMain(delayMs: Long = 0L, action: () -> Unit) {
    if (delayMs <= 0L) {
        mainHandler.post(action)
    } else {
        mainHandler.postDelayed(action, delayMs)
    }
}

/**
 * Unwraps localized/configuration ContextWrappers back to the hosting Activity context
 * so WebView receives a valid window-backed context.
 */
fun Context.findActivityContext(): Context {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return this
}

/**
 * Grants safe web permissions while blocking RESOURCE_PROTECTED_MEDIA_ID, RESOURCE_AUDIO_CAPTURE,
 * and RESOURCE_VIDEO_CAPTURE probes that trigger MediaDrm / AudioManagerAndroid device selection
 * errors on Android TV devices and emulators.
 */
fun grantSafeWebPermissions(request: PermissionRequest?) {
    if (request == null) return
    val allowed = request.resources
        .filter {
            it != PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID &&
                it != PermissionRequest.RESOURCE_AUDIO_CAPTURE &&
                it != PermissionRequest.RESOURCE_VIDEO_CAPTURE
        }
        .toTypedArray()
    try {
        if (allowed.isNotEmpty()) {
            request.grant(allowed)
        } else {
            request.deny()
        }
    } catch (_: Exception) {}
}

private val webViewCacheLock = Any()
@Volatile
private var webViewCachePrepared = false

/**
 * Validates cacheDir and cleans up any broken non-directory entries along Chromium's cache path
 * strictly before the first WebView initializes so SimpleBackendImpl never races or hits EACCES.
 */
fun ensureWebViewCacheDirs(context: Context) {
    if (webViewCachePrepared) return
    synchronized(webViewCacheLock) {
        if (webViewCachePrepared) return
        try {
            val cacheRoot = context.cacheDir ?: return
            if (!cacheRoot.exists()) {
                cacheRoot.mkdirs()
            }
            cacheRoot.setReadable(true, true)
            cacheRoot.setWritable(true, true)
            cacheRoot.setExecutable(true, true)

            val webViewRoot = File(cacheRoot, "WebView")
            if (webViewRoot.exists() && !webViewRoot.isDirectory) {
                webViewRoot.delete()
            }
            // If an interrupted run left an unreadable/unwritable Code Cache leaf, reset it cleanly before Chromium starts
            val codeCacheJs = File(cacheRoot, "WebView/Default/HTTP Cache/Code Cache/js")
            if (codeCacheJs.exists() && (!codeCacheJs.isDirectory || !codeCacheJs.canWrite() || !codeCacheJs.canRead())) {
                codeCacheJs.deleteRecursively()
            }
            val codeCacheWasm = File(cacheRoot, "WebView/Default/HTTP Cache/Code Cache/wasm")
            if (codeCacheWasm.exists() && (!codeCacheWasm.isDirectory || !codeCacheWasm.canWrite() || !codeCacheWasm.canRead())) {
                codeCacheWasm.deleteRecursively()
            }
            webViewCachePrepared = true
        } catch (_: Exception) {}
    }
}

fun isWebViewDestroyed(webView: WebView?): Boolean =
    webView == null || destroyedWebViews.contains(webView)

/**
 * Checks whether the underlying Android kernel exposes a DRM/Mesa GPU rendernode
 * (`/dev/dri/renderD128` or `/dev/dri/card0`). Cloud emulators and certain TV containers
 * without a DRM render node log `E/platform: Failed to open rendernode: No such file or directory`
 * whenever Chromium or HWUI tries to allocate a hardware-accelerated GL/WebGL render node.
 */
val hasHardwareRenderNode: Boolean by lazy {
    try {
        File("/dev/dri/renderD128").exists() || File("/dev/dri/card0").exists()
    } catch (_: Exception) {
        false
    }
}

/**
 * Detects Android emulators / virtualized containers (ranchu, goldfish, cuttlefish, sdk_gphone, vsoc, etc.)
 * which may expose virtual `/dev/dri` render nodes backed by host software SwiftShader and strict LMK limits.
 */
val isEmulatorDevice: Boolean by lazy {
    val fp = Build.FINGERPRINT.orEmpty()
    val model = Build.MODEL.orEmpty()
    val manufacturer = Build.MANUFACTURER.orEmpty()
    val brand = Build.BRAND.orEmpty()
    val device = Build.DEVICE.orEmpty()
    val product = Build.PRODUCT.orEmpty()
    val hardware = Build.HARDWARE.orEmpty()
    val board = Build.BOARD.orEmpty()
    fp.startsWith("generic", ignoreCase = true) ||
        fp.startsWith("unknown", ignoreCase = true) ||
        fp.contains("emulator", ignoreCase = true) ||
        fp.contains("sdk_gphone", ignoreCase = true) ||
        fp.contains("cutf", ignoreCase = true) ||
        fp.contains("vsoc", ignoreCase = true) ||
        model.contains("google_sdk", ignoreCase = true) ||
        model.contains("Emulator", ignoreCase = true) ||
        model.contains("Android SDK built for", ignoreCase = true) ||
        model.contains("Cuttlefish", ignoreCase = true) ||
        manufacturer.contains("Genymotion", ignoreCase = true) ||
        (brand.startsWith("generic", ignoreCase = true) && device.startsWith("generic", ignoreCase = true)) ||
        product.contains("sdk_gphone", ignoreCase = true) ||
        product.contains("emulator", ignoreCase = true) ||
        product.contains("cutf", ignoreCase = true) ||
        product in setOf("sdk", "google_sdk", "sdk_x86", "vbox86p", "simulator") ||
        hardware.contains("goldfish", ignoreCase = true) ||
        hardware.contains("ranchu", ignoreCase = true) ||
        hardware.contains("cutf", ignoreCase = true) ||
        hardware.contains("vbox86", ignoreCase = true) ||
        board.contains("goldfish", ignoreCase = true) ||
        board.contains("ranchu", ignoreCase = true) ||
        board.contains("cutf", ignoreCase = true) ||
        board.contains("vsoc", ignoreCase = true)
}

/**
 * True on emulators or devices missing a hardware DRM render node where WebGL/WebGPU,
 * MediaDrm EME probes, and high-bitrate VP9/AV1 decoders frequently crash the renderer process.
 */
val shouldUseConservativeWebViewMode: Boolean by lazy {
    isEmulatorDevice || !hasHardwareRenderNode
}

/**
 * Protects active WebView renderers from OS LMK kills (code -1) and GPU rendernode crashes
 * on emulators/TV boxes without /dev/dri/renderD128 or hardware MediaDrm factories.
 */
fun hardenWebView(webView: WebView, disableWebGl: Boolean = false) {
    ensureWebViewCacheDirs(webView.context.applicationContext)
    val app = webView.context.applicationContext as? ps.salsa.tvlauncher.SalsaTvApp
    if (app != null) {
        // Free non-essential launcher image cache bitmaps before Chromium allocates renderer RAM
        app.trimNonEssentialMemoryForWebView()
    }
    try {
        webView.setLayerType(View.LAYER_TYPE_NONE, null)
    } catch (_: Exception) {}
    try {
        webView.onResume()
    } catch (_: Exception) {}
    try {
        // Keep foreground WebView renderer protected while attached/active (never waive on transient View visibility changes);
        // BindWebViewLifecycle explicitly waives priority when the Activity moves to ON_STOP.
        webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
    } catch (_: Exception) {}
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        try {
            webView.webViewRenderProcessClient = object : android.webkit.WebViewRenderProcessClient() {
                override fun onRenderProcessUnresponsive(
                    view: WebView,
                    renderer: android.webkit.WebViewRenderProcess?
                ) {
                    // Allow renderer a grace window to finish heavy JS/video work instead of failing
                }

                override fun onRenderProcessResponsive(
                    view: WebView,
                    renderer: android.webkit.WebViewRenderProcess?
                ) {
                    // Renderer recovered normally
                }
            }
        } catch (_: Exception) {}
    }
    try {
        webView.settings.offscreenPreRaster = false
    } catch (_: Exception) {}
    try {
        webView.settings.setGeolocationEnabled(false)
    } catch (_: Exception) {}
    try {
        injectWebViewStabilityShim(webView, disableWebGl = disableWebGl)
    } catch (_: Exception) {}
}

/**
 * Pre-seeds YouTube's SOCS consent cookie before loading any YouTube URL so EU/UK regions
 * do not block WebView playback with the "Before you continue to YouTube" GDPR modal.
 */
fun ensureYouTubeConsentCookies(webView: WebView) {
    try {
        val cookieManager = android.webkit.CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)
        val socsCookie = "SOCS=CAESEwgDEgk0ODE3Nzk3MjQaAmVuIAEaBgiA_LyaBg; Path=/; Secure; SameSite=Lax"
        val consentCookie = "CONSENT=YES+cb.20210328-17-p0.en+FX+999; Path=/; Secure; SameSite=Lax"
        val domains = listOf(
            "https://www.youtube.com",
            "https://m.youtube.com",
            "https://www.youtube-nocookie.com",
            "https://consent.youtube.com",
            "https://www.google.com"
        )
        for (domain in domains) {
            cookieManager.setCookie(domain, socsCookie)
            cookieManager.setCookie(domain, consentCookie)
        }
        cookieManager.flush()
    } catch (_: Exception) {}
}

enum class WebViewCodecFilterMode {
    NONE,
    /** Rejects AV1, HEVC/Dolby Vision, and 10-bit/HDR VP9 profiles that frequently produce black video with audio on Android TV WebViews. */
    TV_SAFE,
    /** Forces universally decodable H.264 (avc1) up to 720p30 by also rejecting VP9/VP8 video streams. */
    STRICT_H264_720P
}

/**
 * Registers a document-start JavaScript shim when the device's WebView supports DOCUMENT_START_SCRIPT
 * so codec and stability patches run synchronously BEFORE m.youtube.com executes any page script.
 */
fun installDocumentStartShim(
    webView: WebView,
    script: String,
    allowedOrigins: Set<String> = setOf("https://m.youtube.com", "https://www.youtube.com")
): Boolean {
    return try {
        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT) && allowedOrigins.isNotEmpty()) {
            WebViewCompat.addDocumentStartJavaScript(webView, script, allowedOrigins)
            true
        } else {
            false
        }
    } catch (_: Throwable) {
        false
    }
}

/**
 * Extracts a normalized HTTPS origin (`https://host` or `https://host:port`) from a URL.
 * Rejects non-HTTPS schemes, blank/invalid hosts, and userinfo (`user@host`).
 */
fun extractHttpsOrigin(rawUrl: String?): String? {
    val trimmed = rawUrl?.trim().orEmpty()
    if (trimmed.isEmpty()) return null
    return try {
        val uri = java.net.URI(trimmed)
        if (!uri.scheme.equals("https", ignoreCase = true)) return null
        if (!uri.userInfo.isNullOrEmpty()) return null
        val host = uri.host?.lowercase()?.trim().orEmpty()
        if (host.isEmpty() || !host.matches(Regex("^[a-z0-9.-]+$"))) return null
        val port = uri.port
        if (port in 1..65535 && port != 443) "https://$host:$port" else "https://$host"
    } catch (_: Exception) {
        null
    }
}

/**
 * Builds an explicit HTTPS-only origin allowlist for WebViewCompat.addWebMessageListener.
 * Never returns `"*"` or cleartext `"http://"` origins.
 */
fun buildAllowedOriginRules(
    primaryUrl: String?,
    extraOrigins: Set<String> = emptySet()
): Set<String> {
    val origins = linkedSetOf<String>()
    extraOrigins.forEach { candidate ->
        val clean = candidate.trim().lowercase()
        if (clean.startsWith("https://") && !clean.contains("*://") && clean != "https://*") {
            origins.add(clean)
        }
    }
    extractHttpsOrigin(primaryUrl)?.let { exactOrigin ->
        origins.add(exactOrigin)
        val host = exactOrigin.removePrefix("https://").substringBefore(":")
        val labels = host.split(".").filter { it.isNotBlank() }
        // Allow same-site HTTPS subdomains (e.g. accounts.google.com, m.facebook.com) while excluding multi-part public suffixes
        if (labels.size >= 2) {
            val baseDomain = labels.takeLast(2).joinToString(".")
            if (baseDomain.length >= 4 && !baseDomain.startsWith("co.") && !baseDomain.startsWith("com.")) {
                origins.add("https://$baseDomain")
                origins.add("https://*.$baseDomain")
            }
        }
    }
    return origins
}

/**
 * Extracts an explicit `http://` or `https://` origin (`scheme://host[:port]`) for passive
 * document-start renderer stability shims (never used for native WebMessage bridges).
 */
fun extractHttpOrHttpsOrigin(rawUrl: String?): String? {
    val trimmed = rawUrl?.trim().orEmpty()
    if (trimmed.isEmpty()) return null
    return try {
        val uri = java.net.URI(trimmed)
        val scheme = uri.scheme?.lowercase().orEmpty()
        if (scheme != "https" && scheme != "http") return null
        if (!uri.userInfo.isNullOrEmpty()) return null
        val host = uri.host?.lowercase()?.trim().orEmpty()
        if (host.isEmpty() || !host.matches(Regex("^[a-z0-9.-]+$"))) return null
        val port = uri.port
        val defaultPort = if (scheme == "https") 443 else 80
        if (port in 1..65535 && port != defaultPort) "$scheme://$host:$port" else "$scheme://$host"
    } catch (_: Exception) {
        null
    }
}

/**
 * Builds an explicit origin allowlist (supporting both `https://` and explicit `http://` browser pages,
 * never `"*"`) strictly for passive renderer stability shims (`installDocumentStartShim`).
 */
fun buildDocumentStartOriginRules(
    primaryUrl: String?,
    extraOrigins: Set<String> = emptySet()
): Set<String> {
    val origins = linkedSetOf<String>()
    origins.addAll(buildAllowedOriginRules(primaryUrl, extraOrigins))
    extractHttpOrHttpsOrigin(primaryUrl)?.let { exactOrigin ->
        origins.add(exactOrigin)
        val scheme = exactOrigin.substringBefore("://")
        val host = exactOrigin.substringAfter("://").substringBefore(":")
        if (scheme == "http" && host != "localhost" && !host.matches(SAFE_IPV4_REGEX)) {
            val labels = host.split(".").filter { it.isNotBlank() }
            if (labels.size >= 2) {
                val baseDomain = labels.takeLast(2).joinToString(".")
                if (baseDomain.length >= 4 && !baseDomain.startsWith("co.") && !baseDomain.startsWith("com.")) {
                    origins.add("http://$baseDomain")
                    origins.add("http://*.$baseDomain")
                }
            }
        }
    }
    return origins
}

/**
 * Registers an origin-scoped, main-frame-only WebView JS bridge using WebViewCompat.addWebMessageListener.
 * - Rejects calls from any iframe (`!isMainFrame`).
 * - Rejects calls from non-HTTPS origins.
 * - Exposes the JS object ONLY to the explicitly allowlisted HTTPS origins (never `"*"`).
 */
fun registerOriginScopedWebMessageBridge(
    webView: WebView,
    jsObjectName: String,
    allowedOriginRules: Set<String>,
    onMessage: (payload: String, sourceOrigin: String) -> Unit
): Boolean {
    if (allowedOriginRules.isEmpty()) return false
    return try {
        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
            WebViewCompat.addWebMessageListener(
                webView,
                jsObjectName,
                allowedOriginRules
            ) { _, message, sourceOrigin, isMainFrame, _ ->
                if (!isMainFrame) return@addWebMessageListener
                val originStr = sourceOrigin.toString()
                if (!originStr.startsWith("https://", ignoreCase = true)) return@addWebMessageListener
                val payload = message.data ?: return@addWebMessageListener
                onMessage(payload, originStr)
            }
            true
        } else {
            false
        }
    } catch (_: Throwable) {
        false
    }
}

private val SAFE_SHORTCODE_REGEX = Regex("^[A-Za-z0-9_-]{1,32}$")
private val SAFE_HOSTNAME_REGEX = Regex("^(?:[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,63}$")
private val SAFE_IPV4_REGEX = Regex("^(?:(?:25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}(?:25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$")
private val BLOCKED_URL_SCHEMES = listOf(
    "javascript:", "file:", "content:", "data:", "blob:", "intent:", "vbscript:", "about:", "chrome:"
)

/**
 * Validates and normalizes user-entered Downloader codes or URLs:
 * - Empty input defaults to `https://aftv.news/`.
 * - Numeric or safe alphanumeric shortcodes build `https://aftv.news/<code>`.
 * - Rejects control chars, whitespace, path traversal (`..`), userinfo spoofing (`user@host`),
 *   and dangerous schemes (`javascript:`, `file:`, `content:`, `data:`, `intent:`).
 * - Preserves explicit `http://` and `https://` URLs (including LAN IPv4 addresses) for browser access,
 *   while scheme-less domains default to `https://` (or `http://` for scheme-less local IPv4/`localhost`).
 * Returns `null` when the input is invalid or unsafe.
 */
fun buildSafeDownloaderUrl(rawInput: String): String? {
    val cleaned = rawInput.trim()
    if (cleaned.isEmpty()) return "https://aftv.news/"
    if (cleaned.any { it.isISOControl() || it.isWhitespace() }) return null

    val lower = cleaned.lowercase()
    if (BLOCKED_URL_SCHEMES.any { lower.startsWith(it) }) return null
    if (cleaned.contains("..") || cleaned.contains("\\") || cleaned.contains("@")) return null

    // Pure shortcode (e.g., "28907" or "salsatv") -> https://aftv.news/<code>
    if (!cleaned.contains(".") && !cleaned.contains("://") && !cleaned.contains("/")) {
        return if (cleaned.matches(SAFE_SHORTCODE_REGEX)) {
            "https://aftv.news/$cleaned"
        } else {
            null
        }
    }

    val withScheme = when {
        lower.startsWith("https://") -> cleaned
        lower.startsWith("http://") -> cleaned
        cleaned.contains("://") -> return null
        else -> {
            val bareHost = cleaned.substringBefore("/").substringBefore(":").lowercase()
            if (bareHost == "localhost" || bareHost.matches(SAFE_IPV4_REGEX)) {
                "http://$cleaned"
            } else {
                "https://$cleaned"
            }
        }
    }

    return try {
        val uri = java.net.URI(withScheme)
        val scheme = uri.scheme?.lowercase().orEmpty()
        val host = uri.host?.lowercase().orEmpty()
        if (scheme != "https" && scheme != "http") {
            return null
        }
        if (!uri.userInfo.isNullOrEmpty()) return null
        val isValidHost = host == "localhost" || host.matches(SAFE_IPV4_REGEX) || host.matches(SAFE_HOSTNAME_REGEX)
        if (!isValidHost) return null
        val port = uri.port
        if (port != -1 && port !in 1..65535) return null
        uri.toASCIIString()
    } catch (_: Exception) {
        null
    }
}

/**
 * Injects a defensive JS shim into WebView pages to:
 * 1. Stub navigator.requestMediaKeySystemAccess so Chromium never invokes native MediaDrm / DrmHalHidl.
 * 2. Stub navigator.serviceWorker.register so sites do not spawn background ServiceWorker processes.
 * 3. Filter out unsupported AV1 / HEVC / 10-bit HDR (and optionally VP9/VP8) video codecs in MediaSource
 *    & mediaCapabilities so YouTube always selects hardware-decodable streams with full video + audio.
 * 4. Disable WebGL/WebGPU when the device lacks a hardware DRM rendernode (/dev/dri/renderD128),
 *    or force low-power WebGL attributes on physical hardware.
 */
fun buildWebViewStabilityShimScript(
    disableWebGl: Boolean = false,
    codecFilterMode: WebViewCodecFilterMode = if (shouldUseConservativeWebViewMode) WebViewCodecFilterMode.STRICT_H264_720P else WebViewCodecFilterMode.NONE
): String {
    val shouldDisableWebGl = disableWebGl || shouldUseConservativeWebViewMode
    val webGlPatch = if (shouldDisableWebGl) {
        """
        if (typeof HTMLCanvasElement !== 'undefined') {
            var origGetCtx = HTMLCanvasElement.prototype.getContext;
            HTMLCanvasElement.prototype.getContext = function(type, attrs) {
                if (type === 'webgl' || type === 'experimental-webgl' || type === 'webgl2' || type === 'webgpu') {
                    return null;
                }
                return origGetCtx.call(this, type, attrs);
            };
        }
        try {
            if (typeof window.OffscreenCanvas !== 'undefined') {
                var origOffCtx = window.OffscreenCanvas.prototype.getContext;
                window.OffscreenCanvas.prototype.getContext = function(type, attrs) {
                    if (type === 'webgl' || type === 'experimental-webgl' || type === 'webgl2' || type === 'webgpu') {
                        return null;
                    }
                    return origOffCtx.call(this, type, attrs);
                };
            }
        } catch (e) {}
        """.trimIndent()
    } else {
        """
        if (typeof HTMLCanvasElement !== 'undefined') {
            var origGetCtx = HTMLCanvasElement.prototype.getContext;
            HTMLCanvasElement.prototype.getContext = function(type, attrs) {
                if (type === 'webgl' || type === 'experimental-webgl' || type === 'webgl2') {
                    attrs = attrs || {};
                    attrs.failIfMajorPerformanceCaveat = false;
                    attrs.antialias = false;
                    attrs.powerPreference = 'low-power';
                    attrs.preserveDrawingBuffer = false;
                    attrs.desynchronized = false;
                }
                return origGetCtx.call(this, type, attrs);
            };
        }
        """.trimIndent()
    }

    val codecLevel = when (codecFilterMode) {
        WebViewCodecFilterMode.NONE -> 0
        WebViewCodecFilterMode.TV_SAFE -> 1
        WebViewCodecFilterMode.STRICT_H264_720P -> 2
    }

    val codecAndMediaPatch = if (codecLevel > 0) {
        val strictBlockVp9 = codecLevel >= 2
        val maxWidth = if (strictBlockVp9) 1280 else 1920
        val maxHeight = if (strictBlockVp9) 720 else 1080
        """
            window.__salsaCodecFilterLevel = Math.max(window.__salsaCodecFilterLevel || 0, $codecLevel);
            function isUnsupportedVideoCodec(typeStr) {
                if (!typeStr || typeof typeStr !== 'string') return false;
                var lower = typeStr.toLowerCase();
                // Never block audio-only streams (AAC / Opus)
                if (lower.indexOf('audio/') === 0) return false;
                // Always block AV1, HEVC, Dolby Vision, and 10-bit/HDR VP9 profiles that break TV WebView decoders
                if (lower.indexOf('av01') !== -1 ||
                    lower.indexOf('hev1') !== -1 ||
                    lower.indexOf('hvc1') !== -1 ||
                    lower.indexOf('dvh1') !== -1 ||
                    lower.indexOf('dvhe') !== -1 ||
                    lower.indexOf('vp09.02') !== -1 ||
                    lower.indexOf('vp09.03') !== -1) {
                    return true;
                }
                if ((window.__salsaCodecFilterLevel || 0) >= 2) {
                    if (lower.indexOf('vp09') !== -1 ||
                        lower.indexOf('vp9') !== -1 ||
                        lower.indexOf('vp08') !== -1 ||
                        lower.indexOf('vp8') !== -1 ||
                        (lower.indexOf('video/webm') !== -1 && lower.indexOf('avc1') === -1)) {
                        return true;
                    }
                }
                var maxW = (window.__salsaCodecFilterLevel || 0) >= 2 ? 1280 : $maxWidth;
                var maxH = (window.__salsaCodecFilterLevel || 0) >= 2 ? 720 : $maxHeight;
                var wMatch = lower.match(/width=(\d+)/);
                if (wMatch && parseInt(wMatch[1], 10) > maxW) return true;
                var hMatch = lower.match(/height=(\d+)/);
                if (hMatch && parseInt(hMatch[1], 10) > maxH) return true;
                var fpsMatch = lower.match(/framerate=(\d+)/);
                if (fpsMatch && parseInt(fpsMatch[1], 10) > 31) return true;
                return false;
            }
            if (!window.__salsaCodecHooksInstalled) {
                window.__salsaCodecHooksInstalled = true;
                try {
                    if (typeof HTMLMediaElement !== 'undefined' && HTMLMediaElement.prototype && typeof HTMLMediaElement.prototype.canPlayType === 'function') {
                        var origCanPlayType = HTMLMediaElement.prototype.canPlayType;
                        HTMLMediaElement.prototype.canPlayType = function(type) {
                            if (isUnsupportedVideoCodec(type)) return '';
                            return origCanPlayType.call(this, type);
                        };
                    }
                } catch (e) {}
                try {
                    if (typeof window.MediaSource !== 'undefined' && typeof window.MediaSource.isTypeSupported === 'function') {
                        var origIsTypeSupported = window.MediaSource.isTypeSupported.bind(window.MediaSource);
                        window.MediaSource.isTypeSupported = function(mimeType) {
                            if (isUnsupportedVideoCodec(mimeType)) return false;
                            return origIsTypeSupported(mimeType);
                        };
                    }
                } catch (e) {}
                try {
                    if (typeof navigator !== 'undefined' && navigator.mediaCapabilities && typeof navigator.mediaCapabilities.decodingInfo === 'function') {
                        var origDecodingInfo = navigator.mediaCapabilities.decodingInfo.bind(navigator.mediaCapabilities);
                        navigator.mediaCapabilities.decodingInfo = function(config) {
                            try {
                                if (config && config.video) {
                                    var v = config.video;
                                    var maxW = (window.__salsaCodecFilterLevel || 0) >= 2 ? 1280 : $maxWidth;
                                    var maxH = (window.__salsaCodecFilterLevel || 0) >= 2 ? 720 : $maxHeight;
                                    if (isUnsupportedVideoCodec(v.contentType) ||
                                        (v.width && v.width > maxW) ||
                                        (v.height && v.height > maxH) ||
                                        (v.framerate && v.framerate > 31) ||
                                        (v.transferFunction && v.transferFunction !== 'srgb')) {
                                        return Promise.resolve({ supported: false, smooth: false, powerEfficient: false });
                                    }
                                }
                            } catch (innerErr) {}
                            return origDecodingInfo(config);
                        };
                    }
                } catch (e) {}
            }
        """.trimIndent()
    } else {
        ""
    }

    return """
        (function() {
            $codecAndMediaPatch
            if (window.__salsaStabilityShimApplied) return;
            window.__salsaStabilityShimApplied = true;
            try {
                if (typeof navigator !== 'undefined') {
                    try {
                        Object.defineProperty(navigator, 'gpu', {
                            get: function() { return undefined; },
                            configurable: true
                        });
                    } catch (e) {}
                    if ($shouldUseConservativeWebViewMode) {
                        navigator.requestMediaKeySystemAccess = function() {
                            return Promise.reject(new DOMException('EME disabled on this device', 'NotSupportedError'));
                        };
                    }
                    if (navigator.serviceWorker) {
                        navigator.serviceWorker.register = function() {
                            return Promise.reject(new DOMException('ServiceWorker disabled', 'SecurityError'));
                        };
                    }
                    if (navigator.mediaDevices) {
                        navigator.mediaDevices.getUserMedia = function() {
                            return Promise.reject(new DOMException('Media capture disabled on TV', 'NotAllowedError'));
                        };
                        navigator.mediaDevices.enumerateDevices = function() {
                            return Promise.resolve([]);
                        };
                        if (typeof navigator.mediaDevices.selectAudioOutput === 'function') {
                            navigator.mediaDevices.selectAudioOutput = function() {
                                return Promise.reject(new DOMException('Audio output selection disabled on TV', 'NotSupportedError'));
                            };
                        }
                    }
                }
            } catch (e) {}
            try {
                if (typeof HTMLMediaElement !== 'undefined' && HTMLMediaElement.prototype) {
                    HTMLMediaElement.prototype.setSinkId = function() {
                        return Promise.resolve();
                    };
                }
                if (typeof AudioContext !== 'undefined' && AudioContext.prototype) {
                    AudioContext.prototype.setSinkId = function() {
                        return Promise.resolve();
                    };
                }
            } catch (e) {}
            try {
                $webGlPatch
            } catch (e) {}
        })();
    """.trimIndent()
}

fun injectWebViewStabilityShim(
    webView: WebView?,
    disableWebGl: Boolean = false,
    codecFilterMode: WebViewCodecFilterMode = if (shouldUseConservativeWebViewMode) WebViewCodecFilterMode.STRICT_H264_720P else WebViewCodecFilterMode.NONE
) {
    if (webView == null || isWebViewDestroyed(webView)) return
    val script = buildWebViewStabilityShimScript(
        disableWebGl = disableWebGl,
        codecFilterMode = codecFilterMode
    )
    try {
        webView.evaluateJavascript(script, null)
    } catch (_: Exception) {}
}

/**
 * Syncs WebView pause/resume state with the hosting Lifecycle so backgrounded renderers
 * suspend timers and active media codecs cleanly instead of being killed by LMK.
 */
@Composable
fun BindWebViewLifecycle(webView: WebView?) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, webView) {
        if (webView == null) return@DisposableEffect onDispose {}
        val observer = LifecycleEventObserver { _, event ->
            if (isWebViewDestroyed(webView)) return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    try {
                        webView.evaluateJavascript(
                            "try{document.querySelectorAll('video').forEach(function(v){if(!v.paused){v.dataset.salsaPaused='1';v.pause();}});}catch(e){}",
                            null
                        )
                    } catch (_: Exception) {}
                    try { webView.onPause() } catch (_: Exception) {}
                }
                Lifecycle.Event.ON_STOP -> {
                    try {
                        webView.evaluateJavascript(
                            "try{document.querySelectorAll('video').forEach(function(v){if(!v.paused){v.dataset.salsaPaused='1';v.pause();}});}catch(e){}",
                            null
                        )
                    } catch (_: Exception) {}
                    try { webView.onPause() } catch (_: Exception) {}
                    try {
                        // Keep renderer normally bound during transient ON_STOP (e.g., APK installer/system dialog)
                        // instead of WAIVED so Android LMK does not SIGKILL (code -1) the paused WebView renderer.
                        webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_BOUND, false)
                    } catch (_: Exception) {}
                }
                Lifecycle.Event.ON_RESUME -> {
                    try {
                        webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
                    } catch (_: Exception) {}
                    try { webView.onResume() } catch (_: Exception) {}
                    try {
                        webView.evaluateJavascript(
                            "try{document.querySelectorAll('video').forEach(function(v){if(v.dataset.salsaPaused==='1'){delete v.dataset.salsaPaused;v.play().catch(function(){});}});}catch(e){}",
                            null
                        )
                    } catch (_: Exception) {}
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}

private val rendererGoneWebViews: MutableSet<WebView> =
    Collections.synchronizedSet(Collections.newSetFromMap(WeakHashMap()))
private val pendingDestroyRunnables: MutableMap<WebView, Runnable> =
    Collections.synchronizedMap(WeakHashMap())

/**
 * WebViewClient used for parked/unloading WebViews so even an unexpected LMK kill of a backgrounded
 * parked renderer returns true cleanly instead of throwing an unhandled render process exception.
 */
private class SafeParkedWebViewClient : WebViewClient() {
    override fun onRenderProcessGone(
        view: WebView?,
        detail: android.webkit.RenderProcessGoneDetail?
    ): Boolean {
        if (view != null) {
            safeDestroyWebView(view, rendererGone = true)
        }
        return true
    }
}

fun createSafeParkedWebViewClient(): WebViewClient = SafeParkedWebViewClient()

fun destroyWebViewImmediately(webView: WebView?) {
    if (webView == null) return
    pendingDestroyRunnables.remove(webView)?.let { mainHandler.removeCallbacks(it) }
    destroyedWebViews.add(webView)
    try {
        (webView.parent as? ViewGroup)?.removeView(webView)
    } catch (_: Exception) {}
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        try {
            webView.webViewRenderProcessClient = null
        } catch (_: Exception) {}
    }
    try {
        webView.stopLoading()
    } catch (_: Exception) {}
    try {
        webView.webChromeClient = null
        webView.webViewClient = SafeParkedWebViewClient()
    } catch (_: Exception) {}
    try {
        webView.onPause()
    } catch (_: Exception) {}
    try {
        webView.removeAllViews()
    } catch (_: Exception) {}
    try {
        webView.destroy()
    } catch (_: Exception) {}
}

/**
 * Safely and idempotently tears down a WebView instance.
 */
fun safeDestroyWebView(webView: WebView?, rendererGone: Boolean = false) {
    if (webView == null) return

    if (rendererGone) {
        rendererGoneWebViews.add(webView)
        destroyedWebViews.add(webView)
        destroyWebViewImmediately(webView)
        return
    }

    if (!destroyedWebViews.add(webView)) return

    try {
        (webView.parent as? ViewGroup)?.removeView(webView)
    } catch (_: Exception) {}

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        try {
            webView.webViewRenderProcessClient = null
        } catch (_: Exception) {}
    }

    // Keep the renderer bound until destroy() executes synchronously on the next main-loop turn;
    // waiving priority before destroy() invites Android LMK to SIGKILL (code -1) the child process
    // while Chromium's AwBrowserTerminator is still observing it.
    try {
        webView.stopLoading()
    } catch (_: Exception) {}
    try {
        webView.onPause()
    } catch (_: Exception) {}
    try {
        webView.webChromeClient = null
        webView.webViewClient = SafeParkedWebViewClient()
    } catch (_: Exception) {}
    try {
        webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_BOUND, false)
    } catch (_: Exception) {}
    try {
        webView.clearHistory()
    } catch (_: Exception) {}

    val finalizeDestroy = Runnable {
        pendingDestroyRunnables.remove(webView)
        if (!rendererGoneWebViews.contains(webView)) {
            try { webView.removeAllViews() } catch (_: Exception) {}
            try { webView.destroy() } catch (_: Exception) {}
        }
    }
    pendingDestroyRunnables[webView] = finalizeDestroy
    mainHandler.post(finalizeDestroy)
}
