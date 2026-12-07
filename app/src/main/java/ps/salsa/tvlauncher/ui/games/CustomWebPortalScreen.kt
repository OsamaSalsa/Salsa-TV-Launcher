package ps.salsa.tvlauncher.ui.games

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.ui.common.BindWebViewLifecycle
import ps.salsa.tvlauncher.ui.common.DownloadUrlResolver
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.common.WebPortalDownloadDialog
import ps.salsa.tvlauncher.ui.common.WebPortalDownloadManager
import ps.salsa.tvlauncher.ui.common.WebPortalDownloadState
import ps.salsa.tvlauncher.ui.common.WebViewCodecFilterMode
import ps.salsa.tvlauncher.ui.common.buildAllowedOriginRules
import ps.salsa.tvlauncher.ui.common.buildDocumentStartOriginRules
import ps.salsa.tvlauncher.ui.common.buildWebViewStabilityShimScript
import ps.salsa.tvlauncher.ui.common.ensureYouTubeConsentCookies
import ps.salsa.tvlauncher.ui.common.VirtualMouseDirection
import ps.salsa.tvlauncher.ui.common.clampVirtualMousePosition
import ps.salsa.tvlauncher.ui.common.dispatchVirtualMouseClick
import ps.salsa.tvlauncher.ui.common.dispatchVirtualMouseHover
import ps.salsa.tvlauncher.ui.common.findActivityContext
import ps.salsa.tvlauncher.ui.common.grantSafeWebPermissions
import ps.salsa.tvlauncher.ui.common.hardenWebView
import ps.salsa.tvlauncher.ui.common.injectWebInputKeyboardShim
import ps.salsa.tvlauncher.ui.common.injectWebViewStabilityShim
import ps.salsa.tvlauncher.ui.common.installDocumentStartShim
import ps.salsa.tvlauncher.ui.common.isWebViewDestroyed
import ps.salsa.tvlauncher.ui.common.postOnMain
import ps.salsa.tvlauncher.ui.common.resolveVirtualMouseScrollStepPx
import ps.salsa.tvlauncher.ui.common.resolveVirtualMouseStepPx
import ps.salsa.tvlauncher.ui.common.safeDestroyWebView
import ps.salsa.tvlauncher.ui.common.shouldUseConservativeWebViewMode
import ps.salsa.tvlauncher.ui.common.stepVirtualMouse
import ps.salsa.tvlauncher.ui.downloader.VirtualMousePointer
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary
import ps.salsa.tvlauncher.ui.common.YOUTUBE_TV_USER_AGENT
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

@SuppressLint("SetJavaScriptEnabled", "ViewConstructor")
class CustomBookmarkWebView(
    context: Context,
    initialUrl: String = "",
    var onBackAtRoot: (() -> Unit)? = null,
    var onToggleMouseMode: (() -> Unit)? = null,
    var onRendererCrashed: (() -> Unit)? = null,
    var onRequestDownload: ((url: String, userAgent: String?, contentDisposition: String?, mimeType: String?, referer: String?) -> Unit)? = null,
    var onBlobDownloaded: ((dataUri: String, fileName: String?, mimeType: String?) -> Unit)? = null,
    var onWebTextInputClicked: ((currentValue: String, placeholder: String, inputType: String) -> Unit)? = null
) : WebView(context) {

    private val isYoutubeHost = WebPortalDownloadManager.isYoutubeHost(initialUrl)
    private val isTvLeanbackYoutube = isYoutubeHost && initialUrl.contains("/tv", ignoreCase = true)
    private val shouldDisableWebGl = !isYoutubeHost || shouldUseConservativeWebViewMode
    private val portalCodecFilterMode = when {
        shouldUseConservativeWebViewMode -> WebViewCodecFilterMode.STRICT_H264_720P
        isYoutubeHost -> WebViewCodecFilterMode.TV_SAFE
        else -> WebViewCodecFilterMode.NONE
    }

    var onLoadingStateChanged: ((Boolean) -> Unit)? = null
    var onErrorChanged: ((String?) -> Unit)? = null
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var fullscreenContainer: FrameLayout? = null

    fun activeTouchView(): View = fullscreenContainer ?: customView ?: this

    init {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        isFocusable = true
        isFocusableInTouchMode = true
        isClickable = true
        descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS

        val isYoutube = WebPortalDownloadManager.isYoutubeHost(initialUrl)
        val resolvedUserAgent = if (isTvLeanbackYoutube) {
            YOUTUBE_TV_USER_AGENT
        } else {
            WebPortalDownloadManager.ANDROID_CHROME_USER_AGENT
        }

        if (isYoutube) {
            setBackgroundColor(android.graphics.Color.BLACK)
            keepScreenOn = true
        }

        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = !isYoutube
            userAgentString = resolvedUserAgent
            useWideViewPort = true
            loadWithOverviewMode = true
            setSupportZoom(!isYoutube)
            builtInZoomControls = false
            displayZoomControls = false
            allowFileAccess = false
            allowContentAccess = false
            setSupportMultipleWindows(false)
            javaScriptCanOpenWindowsAutomatically = !isYoutube
            mixedContentMode = if (isYoutube) {
                WebSettings.MIXED_CONTENT_NEVER_ALLOW
            } else {
                WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            }
            cacheMode = WebSettings.LOAD_DEFAULT
            safeBrowsingEnabled = true
        }

        val portalAllowedOrigins = if (isYoutube) {
            buildAllowedOriginRules(
                primaryUrl = initialUrl,
                extraOrigins = setOf(
                    "https://www.youtube.com",
                    "https://m.youtube.com",
                    "https://youtube.com",
                    "https://www.youtube-nocookie.com"
                )
            )
        } else {
            buildAllowedOriginRules(initialUrl)
        }

        if (!isYoutube) {
            ps.salsa.tvlauncher.ui.common.registerOriginScopedWebMessageBridge(
                webView = this,
                jsObjectName = "SalsaPortalDownloadBridge",
                allowedOriginRules = portalAllowedOrigins
            ) { payload, _ ->
                try {
                    val obj = JSONObject(payload)
                    val dataUri = obj.optString("dataUri", "")
                    if (dataUri.isBlank()) return@registerOriginScopedWebMessageBridge
                    val fileName = obj.optString("fileName", "").ifBlank { null }
                    val mimeType = obj.optString("mimeType", "").ifBlank { null }
                    postOnMain {
                        onBlobDownloaded?.invoke(dataUri, fileName, mimeType)
                    }
                } catch (_: Exception) {}
            }
            ps.salsa.tvlauncher.ui.common.registerOriginScopedWebMessageBridge(
                webView = this,
                jsObjectName = "SalsaWebInputBridge",
                allowedOriginRules = portalAllowedOrigins
            ) { payload, sourceOrigin ->
                if (isYoutubeHost || WebPortalDownloadManager.isYoutubeHost(sourceOrigin)) return@registerOriginScopedWebMessageBridge
                try {
                    val obj = JSONObject(payload)
                    val currentValue = obj.optString("value", "")
                    val placeholder = obj.optString("placeholder", "")
                    val inputType = obj.optString("inputType", "text").ifBlank { "text" }
                    postOnMain {
                        onWebTextInputClicked?.invoke(currentValue, placeholder, inputType)
                    }
                } catch (_: Exception) {}
            }
        }
        val documentStartOrigins = if (isYoutube) {
            portalAllowedOrigins
        } else {
            buildDocumentStartOriginRules(initialUrl)
        }
        installDocumentStartShim(
            webView = this,
            script = buildWebViewStabilityShimScript(
                disableWebGl = shouldDisableWebGl,
                codecFilterMode = portalCodecFilterMode
            ),
            allowedOrigins = documentStartOrigins
        )
        hardenWebView(this, disableWebGl = shouldDisableWebGl)
        if (isYoutube) {
            ensureYouTubeConsentCookies(this)
        } else {
            CookieManager.getInstance().apply {
                setAcceptCookie(true)
                setAcceptThirdPartyCookies(this@CustomBookmarkWebView, true)
            }
        }

        setDownloadListener { dUrl, userAgent, contentDisposition, mimeType, _ ->
            if (dUrl.isNullOrBlank()) return@setDownloadListener
            val effectiveUa = userAgent?.takeIf { it.isNotBlank() } ?: settings.userAgentString
            val refererUrl = this@CustomBookmarkWebView.url
            if (dUrl.startsWith("blob:", ignoreCase = true)) {
                val suggestedName = WebPortalDownloadManager.extractGeneralFileName(
                    url = dUrl,
                    contentDisposition = contentDisposition,
                    mimeType = mimeType
                )
                val jsUrl = JSONObject.quote(dUrl)
                val jsName = JSONObject.quote(suggestedName)
                val jsMime = JSONObject.quote(mimeType ?: "")
                evaluateJavascript(
                    """
                    (function() {
                        fetch($jsUrl).then(function(r) { return r.blob(); }).then(function(blob) {
                            var reader = new FileReader();
                            reader.onloadend = function() {
                                if (window === window.top && window.SalsaPortalDownloadBridge && typeof window.SalsaPortalDownloadBridge.postMessage === "function" && reader.result) {
                                    window.SalsaPortalDownloadBridge.postMessage(JSON.stringify({
                                        dataUri: reader.result,
                                        fileName: $jsName,
                                        mimeType: blob.type || $jsMime
                                    }));
                                }
                            };
                            reader.readAsDataURL(blob);
                        }).catch(function() {});
                    })();
                    """.trimIndent(),
                    null
                )
            } else {
                onRequestDownload?.invoke(dUrl, effectiveUa, contentDisposition, mimeType, refererUrl)
            }
        }

        webViewClient = object : WebViewClient() {
            override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                (context.applicationContext as? ps.salsa.tvlauncher.SalsaTvApp)?.trimNonEssentialMemoryForWebView()
                safeDestroyWebView(view, rendererGone = true)
                postOnMain { onRendererCrashed?.invoke() }
                return true
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                val rawUrl = uri.toString()
                val scheme = uri.scheme?.lowercase().orEmpty()
                if (scheme == "file" || scheme == "content") {
                    return true
                }
                if (isYoutube) {
                    if (scheme != "http" && scheme != "https") return true
                    val host = uri.host?.lowercase().orEmpty()
                    val isAllowedHost =
                        host == "youtube.com" || host.endsWith(".youtube.com") ||
                        host == "youtu.be" || host.endsWith(".youtu.be") ||
                        host == "googlevideo.com" || host.endsWith(".googlevideo.com") ||
                        host == "ytimg.com" || host.endsWith(".ytimg.com") ||
                        host == "gstatic.com" || host.endsWith(".gstatic.com") ||
                        Regex("^(?:[a-z0-9-]+\\.)*google\\.(?:com|co\\.[a-z]{2}|[a-z]{2})$").matches(host)
                    return !isAllowedHost
                }
                if (WebPortalDownloadManager.isDirectDownloadableUrl(rawUrl)) {
                    val effectiveUa = view?.settings?.userAgentString
                    val refererUrl = view?.url
                    onRequestDownload?.invoke(
                        DownloadUrlResolver.normalizeInitialDownloadUrl(rawUrl),
                        effectiveUa,
                        null,
                        if (rawUrl.contains(".apk", ignoreCase = true)) "application/vnd.android.package-archive" else null,
                        refererUrl
                    )
                    return true
                }
                if (rawUrl.startsWith("intent://", ignoreCase = true)) {
                    val unwrapped = DownloadUrlResolver.unwrapIntentUrl(rawUrl)
                    if (unwrapped != rawUrl &&
                        (unwrapped.startsWith("http://", ignoreCase = true) ||
                            unwrapped.startsWith("https://", ignoreCase = true))
                    ) {
                        view?.loadUrl(unwrapped)
                        return true
                    }
                    return true
                }
                return false
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                injectWebViewStabilityShim(
                    view,
                    disableWebGl = shouldDisableWebGl,
                    codecFilterMode = portalCodecFilterMode
                )
                if (!isYoutube && !WebPortalDownloadManager.isYoutubeHost(url.orEmpty())) {
                    DownloadUrlResolver.injectPopupAndBlankTargetShim(view)
                    injectWebInputKeyboardShim(view)
                }
                onErrorChanged?.invoke(null)
                onLoadingStateChanged?.invoke(true)
            }

            override fun onPageCommitVisible(view: WebView?, url: String?) {
                super.onPageCommitVisible(view, url)
                injectWebViewStabilityShim(
                    view,
                    disableWebGl = shouldDisableWebGl,
                    codecFilterMode = portalCodecFilterMode
                )
                if (!isYoutube && !WebPortalDownloadManager.isYoutubeHost(url.orEmpty())) {
                    DownloadUrlResolver.injectPopupAndBlankTargetShim(view)
                    injectWebInputKeyboardShim(view)
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                injectWebViewStabilityShim(
                    view,
                    disableWebGl = shouldDisableWebGl,
                    codecFilterMode = portalCodecFilterMode
                )
                if (!isYoutube && !WebPortalDownloadManager.isYoutubeHost(url.orEmpty())) {
                    DownloadUrlResolver.injectPopupAndBlankTargetShim(view)
                    injectWebInputKeyboardShim(view)
                }
                onLoadingStateChanged?.invoke(false)
                if (isTvLeanbackYoutube) {
                    view?.requestFocus()
                }
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) {
                    val failingUrl = request.url?.toString().orEmpty()
                    if (failingUrl.isNotBlank() && WebPortalDownloadManager.isDirectDownloadableUrl(failingUrl)) {
                        onLoadingStateChanged?.invoke(false)
                        onErrorChanged?.invoke(null)
                        onRequestDownload?.invoke(
                            DownloadUrlResolver.normalizeInitialDownloadUrl(failingUrl),
                            view?.settings?.userAgentString,
                            null,
                            if (failingUrl.contains(".apk", ignoreCase = true)) "application/vnd.android.package-archive" else null,
                            view?.url
                        )
                        return
                    }
                    onLoadingStateChanged?.invoke(false)
                    onErrorChanged?.invoke(error?.description?.toString() ?: "Page load error")
                }
            }
        }

        webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest?) {
                grantSafeWebPermissions(request)
            }

            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (customView != null) {
                    callback?.onCustomViewHidden()
                    return
                }
                customView = view
                customViewCallback = callback
                fullscreenContainer = FrameLayout(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(android.graphics.Color.BLACK)
                    addView(view)
                }
                (parent as? ViewGroup)?.addView(fullscreenContainer)
                // Keep WebView visible behind opaque black fullscreenContainer so Android never waives renderer priority
            }

            override fun onHideCustomView() {
                if (customView == null) return
                fullscreenContainer?.let { container ->
                    container.removeAllViews()
                    (container.parent as? ViewGroup)?.removeView(container)
                }
                fullscreenContainer = null
                customView = null
                customViewCallback?.onCustomViewHidden()
                visibility = View.VISIBLE
                requestFocus()
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (isTvLeanbackYoutube && event.keyCode == KeyEvent.KEYCODE_BUTTON_A) {
            val mapped = KeyEvent(
                event.downTime,
                event.eventTime,
                event.action,
                KeyEvent.KEYCODE_DPAD_CENTER,
                event.repeatCount,
                event.metaState,
                event.deviceId,
                event.scanCode,
                event.flags,
                event.source
            )
            return super.dispatchKeyEvent(mapped)
        }
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_SETTINGS -> {
                    if (!isTvLeanbackYoutube && onToggleMouseMode != null) {
                        onToggleMouseMode?.invoke()
                        return true
                    }
                }
                KeyEvent.KEYCODE_BACK -> {
                    if (customView != null) {
                        webChromeClient?.onHideCustomView()
                        return true
                    }
                    if (canGoBack()) {
                        goBack()
                        return true
                    } else {
                        onBackAtRoot?.invoke()
                        return true
                    }
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onDetachedFromWindow() {
        fullscreenContainer?.let { container ->
            container.removeAllViews()
            (container.parent as? ViewGroup)?.removeView(container)
        }
        fullscreenContainer = null
        customView = null
        customViewCallback = null
        super.onDetachedFromWindow()
    }
}

@Composable
fun CustomWebPortalScreen(
    title: String,
    url: String,
    onBackToHome: () -> Unit
) {
    val normalizedUrl = remember(url) {
        val trimmed = url.trim()
        if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsStateWithLifecycle()

    var crashCount by remember(normalizedUrl) { mutableStateOf(0) }
    var portalSessionKey by remember(normalizedUrl) { mutableStateOf(0) }
    var pendingRendererRecovery by remember(normalizedUrl) { mutableStateOf(false) }
    var rendererExhausted by remember(normalizedUrl) { mutableStateOf(false) }
    var isLoading by remember(normalizedUrl) { mutableStateOf(true) }
    var loadError by remember(normalizedUrl) { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<CustomBookmarkWebView?>(null) }

    LaunchedEffect(pendingRendererRecovery, lifecycleState) {
        if (pendingRendererRecovery && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
            delay(1200L)
            (context.applicationContext as? ps.salsa.tvlauncher.SalsaTvApp)?.trimNonEssentialMemoryForWebView()
            crashCount = 1
            pendingRendererRecovery = false
        }
    }

    var downloadState by remember { mutableStateOf<WebPortalDownloadState>(WebPortalDownloadState.Idle) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }

    fun startPortalDownload(
        downloadUrl: String,
        userAgent: String?,
        contentDisposition: String?,
        mimeType: String?,
        referer: String?
    ) {
        downloadJob?.cancel()
        downloadJob = scope.launch {
            WebPortalDownloadManager.downloadUrl(
                context = context,
                rawUrl = downloadUrl,
                userAgent = userAgent,
                contentDisposition = contentDisposition,
                mimeType = mimeType,
                referer = referer ?: normalizedUrl,
                onStateChanged = { state -> downloadState = state },
                onFallbackToWebView = { fallbackUrl ->
                    webViewRef?.let { wv ->
                        if (!isWebViewDestroyed(wv) && wv.url != fallbackUrl) {
                            wv.loadUrl(fallbackUrl)
                        }
                    }
                }
            )
        }
    }

    fun startBlobDownload(dataUri: String, fileName: String?, mimeType: String?) {
        downloadJob?.cancel()
        downloadJob = scope.launch {
            WebPortalDownloadManager.saveDataUri(
                context = context,
                dataUri = dataUri,
                contentDisposition = null,
                mimeType = mimeType,
                suggestedFileName = fileName,
                onStateChanged = { state -> downloadState = state }
            )
        }
    }

    val isYouTubePortal = remember(normalizedUrl) {
        WebPortalDownloadManager.isYoutubeHost(normalizedUrl)
    }
    val effectivePortalUrl = remember(normalizedUrl, crashCount, isYouTubePortal) {
        if (isYouTubePortal &&
            normalizedUrl.contains("/tv", ignoreCase = true) &&
            (ps.salsa.tvlauncher.ui.common.isEmulatorDevice || crashCount > 0)
        ) {
            "https://m.youtube.com/"
        } else {
            normalizedUrl
        }
    }
    val isTvLeanbackYoutube = remember(effectivePortalUrl) {
        WebPortalDownloadManager.isYoutubeHost(effectivePortalUrl) &&
            effectivePortalUrl.contains("/tv", ignoreCase = true)
    }
    var isMouseModeEnabled by remember(isTvLeanbackYoutube) { mutableStateOf(!isTvLeanbackYoutube) }
    var screenWidthPx by remember { mutableFloatStateOf(1920f) }
    var screenHeightPx by remember { mutableFloatStateOf(1080f) }
    var cursorX by remember { mutableFloatStateOf(960f) }
    var cursorY by remember { mutableFloatStateOf(540f) }
    var isCursorClicking by remember { mutableStateOf(false) }

    fun effectiveViewportSize(): Pair<Float, Float> {
        val w = webViewRef?.width?.takeIf { it > 0 }?.toFloat() ?: screenWidthPx
        val h = webViewRef?.height?.takeIf { it > 0 }?.toFloat() ?: screenHeightPx
        return w.coerceAtLeast(1f) to h.coerceAtLeast(1f)
    }

    LaunchedEffect(screenWidthPx, screenHeightPx, webViewRef) {
        val (vw, vh) = effectiveViewportSize()
        val (cx, cy) = clampVirtualMousePosition(cursorX, cursorY, vw, vh)
        cursorX = cx
        cursorY = cy
    }

    // Active Web Input Box State (for non-YouTube web pages & apps)
    var showWebInputModal by remember { mutableStateOf(false) }
    var webInputText by remember { mutableStateOf("") }
    var webInputPlaceholder by remember { mutableStateOf("") }
    var webInputType by remember { mutableStateOf("text") }

    fun dispatchClickAtCursor() {
        val touchTarget = webViewRef?.activeTouchView() ?: return
        isCursorClicking = true
        val dispatched = dispatchVirtualMouseClick(
            targetView = touchTarget,
            x = cursorX,
            y = cursorY,
            enableSoftKeyboardOnEditableInput = !isYouTubePortal
        ) {
            isCursorClicking = false
        }
        if (!dispatched) {
            isCursorClicking = false
        }
    }

    fun moveOrScrollCursor(direction: VirtualMouseDirection, repeatCount: Int = 0) {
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
        cursorX = stepResult.nextX
        cursorY = stepResult.nextY
        if (stepResult.scrollDx != 0 || stepResult.scrollDy != 0) {
            webView?.scrollBy(stepResult.scrollDx, stepResult.scrollDy)
        }
        dispatchVirtualMouseHover(webView?.activeTouchView(), cursorX, cursorY)
    }

    BackHandler {
        val webView = webViewRef
        if (webView != null && webView.canGoBack()) {
            webView.goBack()
        } else {
            onBackToHome()
        }
    }

    val portalFocusRequester = remember { FocusRequester() }
    LaunchedEffect(isMouseModeEnabled, isTvLeanbackYoutube, webViewRef) {
        if (!isTvLeanbackYoutube && isMouseModeEnabled) {
            try { portalFocusRequester.requestFocus() } catch (_: Exception) {}
        } else {
            try { webViewRef?.requestFocus() } catch (_: Exception) {}
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .then(
                if (!isTvLeanbackYoutube) {
                    Modifier
                        .focusRequester(portalFocusRequester)
                        .focusable(enabled = isMouseModeEnabled)
                        .onKeyEvent { keyEvent ->
                            val native = keyEvent.nativeKeyEvent
                            if (native.action == KeyEvent.ACTION_DOWN) {
                                if (native.keyCode == KeyEvent.KEYCODE_MENU || native.keyCode == KeyEvent.KEYCODE_SETTINGS) {
                                    isMouseModeEnabled = !isMouseModeEnabled
                                    true
                                } else if (isMouseModeEnabled && loadError == null) {
                                    when (native.keyCode) {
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
                            } else false
                        }
                } else {
                    Modifier
                }
            )
    ) {
        val density = LocalDensity.current
        screenWidthPx = with(density) { maxWidth.toPx() }
        screenHeightPx = with(density) { maxHeight.toPx() }

        if (!rendererExhausted && !pendingRendererRecovery) {
            key(crashCount, portalSessionKey, effectivePortalUrl) {
                AndroidView(
                    factory = { ctx ->
                        ps.salsa.tvlauncher.ui.common.ensureWebViewCacheDirs(ctx.applicationContext)
                        (ctx.applicationContext as? ps.salsa.tvlauncher.SalsaTvApp)?.trimNonEssentialMemoryForWebView()
                        CustomBookmarkWebView(
                            context = ctx.findActivityContext(),
                            initialUrl = effectivePortalUrl,
                            onBackAtRoot = { onBackToHome() },
                            onToggleMouseMode = {
                                if (!isTvLeanbackYoutube) {
                                    isMouseModeEnabled = !isMouseModeEnabled
                                }
                            },
                            onRendererCrashed = {
                                webViewRef = null
                                if (crashCount == 0) {
                                    isLoading = true
                                    loadError = null
                                    pendingRendererRecovery = true
                                } else {
                                    pendingRendererRecovery = false
                                    isLoading = false
                                    rendererExhausted = true
                                    loadError = context.getString(R.string.mini_downloader_browser_crash)
                                }
                            },
                            onRequestDownload = { dUrl, ua, disp, mime, ref ->
                                startPortalDownload(dUrl, ua, disp, mime, ref)
                            },
                            onBlobDownloaded = { dataUri, fileName, mime ->
                                startBlobDownload(dataUri, fileName, mime)
                            },
                            onWebTextInputClicked = { currentValue, placeholder, inputType ->
                                if (!isYouTubePortal) {
                                    webInputText = currentValue
                                    webInputPlaceholder = placeholder
                                    webInputType = inputType
                                    showWebInputModal = true
                                }
                            }
                        ).apply {
                            onLoadingStateChanged = { isLoading = it }
                            onErrorChanged = { loadError = it }
                            if (crashCount > 0) {
                                try { clearCache(false) } catch (_: Exception) {}
                            }
                            loadUrl(effectivePortalUrl)
                            webViewRef = this
                        }
                    },
                    update = { webView ->
                        webViewRef = webView
                        webView.isFocusable = true
                        webView.isFocusableInTouchMode = true
                        if (isTvLeanbackYoutube && !webView.hasFocus()) {
                            webView.requestFocus()
                        }
                    },
                    onRelease = { webView ->
                        if (webViewRef === webView) webViewRef = null
                        safeDestroyWebView(webView)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (!isTvLeanbackYoutube && isMouseModeEnabled) {
            VirtualMousePointer(
                x = cursorX,
                y = cursorY,
                isClicking = isCursorClicking
            )
        }

        if (isLoading) {
            CircularProgressIndicator(
                color = TvAccentGold,
                strokeWidth = 3.dp,
                modifier = Modifier
                    .size(42.dp)
                    .align(Alignment.Center)
            )
        } else if (loadError != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF0B1120).copy(alpha = 0.94f))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = loadError ?: "",
                    color = TvTextSecondary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvFocusableCard(
                        onClick = {
                            loadError = null
                            isLoading = true
                            if (rendererExhausted || webViewRef == null) {
                                rendererExhausted = false
                                pendingRendererRecovery = false
                                crashCount = 0
                                portalSessionKey++
                            } else {
                                webViewRef?.loadUrl(effectivePortalUrl)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        cardBackgroundColor = TvAccentGold.copy(alpha = 0.18f),
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.action_retry),
                            color = TvTextPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                    TvFocusableCard(
                        onClick = { onBackToHome() },
                        shape = RoundedCornerShape(12.dp),
                        cardBackgroundColor = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.action_cancel),
                            color = TvTextSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }

    WebPortalDownloadDialog(
        state = downloadState,
        onCancelDownload = {
            downloadJob?.cancel()
            downloadState = WebPortalDownloadState.Idle
        },
        onOpenOrInstall = { completed ->
            WebPortalDownloadManager.openOrInstallCompleted(context, completed)
        },
        onDeleteFile = { completed ->
            val deleted = WebPortalDownloadManager.deleteCompleted(context, completed)
            if (deleted) {
                Toast.makeText(
                    context,
                    context.getString(R.string.mini_downloader_file_deleted),
                    Toast.LENGTH_SHORT
                ).show()
            }
            downloadState = WebPortalDownloadState.Idle
        },
        onDismiss = {
            downloadState = WebPortalDownloadState.Idle
        }
    )

    if (!isYouTubePortal && showWebInputModal) {
        ps.salsa.tvlauncher.ui.common.WebInputKeyboardDialog(
            initialText = webInputText,
            placeholder = webInputPlaceholder,
            inputType = webInputType,
            onDismiss = {
                showWebInputModal = false
                try {
                    if (isMouseModeEnabled) {
                        portalFocusRequester.requestFocus()
                    } else {
                        webViewRef?.requestFocus()
                    }
                } catch (_: Exception) {}
            },
            onSubmit = { submittedText, triggerEnterSubmit ->
                showWebInputModal = false
                ps.salsa.tvlauncher.ui.common.applyTextToActiveWebInput(
                    webView = webViewRef,
                    text = submittedText,
                    submitForm = triggerEnterSubmit
                )
                try {
                    if (isMouseModeEnabled) {
                        portalFocusRequester.requestFocus()
                    } else {
                        webViewRef?.requestFocus()
                    }
                } catch (_: Exception) {}
            }
        )
    }

    BindWebViewLifecycle(webViewRef)

    DisposableEffect(Unit) {
        onDispose {
            downloadJob?.cancel()
            safeDestroyWebView(webViewRef)
            webViewRef = null
        }
    }
}
