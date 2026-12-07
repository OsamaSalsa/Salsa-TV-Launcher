package ps.salsa.tvlauncher.ui.home

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Handler
import android.view.LayoutInflater
import android.view.SurfaceView
import android.view.TextureView
import android.view.ViewGroup
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.drm.DrmSessionManager
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MergingMediaSource
import ps.salsa.tvlauncher.ui.common.LightweightVideoSurfaceView
import kotlinx.coroutines.delay
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.ui.common.AuroraColors
import ps.salsa.tvlauncher.ui.common.BindWebViewLifecycle
import ps.salsa.tvlauncher.ui.common.WebViewCodecFilterMode
import ps.salsa.tvlauncher.ui.common.buildWebViewStabilityShimScript
import ps.salsa.tvlauncher.ui.common.registerOriginScopedWebMessageBridge
import ps.salsa.tvlauncher.ui.common.ensureYouTubeConsentCookies
import ps.salsa.tvlauncher.ui.common.findActivityContext
import ps.salsa.tvlauncher.ui.common.grantSafeWebPermissions
import ps.salsa.tvlauncher.ui.common.hardenWebView
import ps.salsa.tvlauncher.ui.common.injectWebViewStabilityShim
import ps.salsa.tvlauncher.ui.common.installDocumentStartShim
import ps.salsa.tvlauncher.ui.common.isWebViewDestroyed
import ps.salsa.tvlauncher.ui.common.postOnMain
import ps.salsa.tvlauncher.ui.common.safeDestroyWebView
import ps.salsa.tvlauncher.ui.common.shouldUseConservativeWebViewMode
import java.util.Locale

data class ScreensaverPresetVideo(
    val id: String,
    val titleRes: Int,
    val subtitleRes: Int,
    val defaultTitle: String,
    val defaultSubtitle: String
)

val screensaverPresetVideos = listOf(
    ScreensaverPresetVideo(
        id = "EG_g7BFaL5s",
        titleRes = R.string.screensaver_video_rain_fireplace,
        subtitleRes = R.string.screensaver_video_rain_fireplace_sub,
        defaultTitle = "Cozy Fireplace 4K (8 Hours). Relaxing fireplace to sleep & unwind in peace",
        defaultSubtitle = "YouTube (EG_g7BFaL5s)"
    ),
    ScreensaverPresetVideo(
        id = "TtLeec_DR-Y",
        titleRes = R.string.screensaver_video_winter_cabin,
        subtitleRes = R.string.screensaver_video_winter_cabin_sub,
        defaultTitle = "Modern Oriental Café Music - Relaxing Instrumentals for Work, Study & Focus",
        defaultSubtitle = "YouTube (TtLeec_DR-Y)"
    ),
    ScreensaverPresetVideo(
        id = "8xXHeRnLwNQ",
        titleRes = R.string.screensaver_video_nature_waterfalls,
        subtitleRes = R.string.screensaver_video_nature_waterfalls_sub,
        defaultTitle = "Fireplace 4K - Crackling Fire Sounds (No Music) 8 Hours",
        defaultSubtitle = "YouTube (8xXHeRnLwNQ)"
    ),
    ScreensaverPresetVideo(
        id = "c7UpQJLhmnA",
        titleRes = R.string.screensaver_video_ambient_4,
        subtitleRes = R.string.screensaver_video_ambient_4_sub,
        defaultTitle = "YouTube (c7UpQJLhmnA)",
        defaultSubtitle = "YouTube • c7UpQJLhmnA"
    ),
    ScreensaverPresetVideo(
        id = "yoYD_3p5Ihg",
        titleRes = R.string.screensaver_video_ambient_5,
        subtitleRes = R.string.screensaver_video_ambient_5_sub,
        defaultTitle = "YouTube (yoYD_3p5Ihg)",
        defaultSubtitle = "YouTube • yoYD_3p5Ihg"
    )
)

fun extractYouTubeVideoId(input: String): String {
    val clean = input.trim()
    if (clean.isEmpty()) return "EG_g7BFaL5s"
    if (
        clean.startsWith("content://", ignoreCase = true) ||
        clean.startsWith("file://", ignoreCase = true) ||
        clean.startsWith("/")
    ) {
        return clean
    }
    val isHttpUrl = clean.startsWith("http://", ignoreCase = true) ||
        clean.startsWith("https://", ignoreCase = true)
    val isYouTubeHost = clean.contains("youtube.com", ignoreCase = true) ||
        clean.contains("youtu.be", ignoreCase = true) ||
        clean.contains("youtube-nocookie.com", ignoreCase = true)
    if (isHttpUrl && !isYouTubeHost) {
        return clean
    }
    if (clean.length in 8..15 && !clean.contains("/") && !clean.contains(".")) {
        return clean
    }
    val patterns = listOf(
        "(?<=[?&]v=)[^&#?\\s/]+",
        "(?<=youtu\\.be/)[^&#?\\s/]+",
        "(?<=embed/)[^&#?\\s/]+",
        "(?<=shorts/)[^&#?\\s/]+",
        "(?<=live/)[^&#?\\s/]+"
    )
    for (pattern in patterns) {
        val match = Regex(pattern).find(clean)
        if (match != null && match.value.isNotBlank()) {
            return match.value
        }
    }
    return clean
}

const val SCREENSAVER_YOUTUBE_VIDEO_ID = "EG_g7BFaL5s"

@Composable
fun AmbientScreensaverOverlay(
    is24hFormat: Boolean,
    auroraColors: AuroraColors,
    screensaverMode: String = "clock_date", // "clock_date", "wallpaper_info", "video_stream", etc.
    screensaverClockTheme: String = "classic", // "classic", "aurora_reflection", "smartwatch_rings", "luxury_chronograph", "kids_unicorn", "kids_garden", "kids_space", "kids_dino"
    screensaverVideoId: String = "EG_g7BFaL5s",
    wallpaperMode: String = "animated_aurora",
    customWallpaperUrl: String = "",
    isKidsProfile: Boolean = false,
    activeKidsThemeId: String = "unicorn",
    activeKidsWallpaperUri: String = "",
    onDismiss: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val hostView = LocalView.current

    DisposableEffect(hostView) {
        val prevKeepScreenOn = hostView.keepScreenOn
        hostView.keepScreenOn = true
        onDispose {
            hostView.keepScreenOn = prevKeepScreenOn
        }
    }

    BackHandler {
        onDismiss()
    }

    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    when (screensaverMode) {
        "video_stream" -> {
            // Mode 3: Fullscreen Video with Clock screensaver shown initially until video plays (and as fallback if playback fails)
            VideoScreensaver(
                rawVideoInput = screensaverVideoId,
                is24hFormat = is24hFormat,
                auroraColors = auroraColors,
                focusRequester = focusRequester,
                onDismiss = onDismiss
            )
        }
        "slideshow" -> {
            // Mode 4: Photo Slideshow with Ken Burns motion, transitions, background music & particle effects
            SlideshowScreensaver(
                is24hFormat = is24hFormat,
                focusRequester = focusRequester,
                onDismiss = onDismiss
            )
        }
        "weather_dashboard",
        "news_dashboard",
        "economic_dashboard",
        "football_dashboard",
        "all_dashboards_cycle" -> {
            DashboardScreensaver(
                screensaverMode = screensaverMode,
                is24hFormat = is24hFormat,
                focusRequester = focusRequester,
                onDismiss = onDismiss
            )
        }
        "broadcast_text" -> {
            // Mode: Broadcast / Media Text Showcase with 60%-dimmed dynamic wallpaper, alternating White/Yellow lines & background audio
            BroadcastTextScreensaver(
                is24hFormat = is24hFormat,
                auroraColors = auroraColors,
                focusRequester = focusRequester,
                onDismiss = onDismiss
            )
        }
        "wallpaper_info" -> {
            // Mode 2: App Wallpaper with clock and subtle info at bottom-right
            WallpaperInfoScreensaver(
                is24hFormat = is24hFormat,
                auroraColors = auroraColors,
                wallpaperMode = wallpaperMode,
                customWallpaperUrl = customWallpaperUrl,
                focusRequester = focusRequester,
                onDismiss = onDismiss
            )
        }
        "clock_aurora_reflection" -> {
            ClockReflectionScreensaver(
                is24hFormat = is24hFormat,
                focusRequester = focusRequester,
                onDismiss = onDismiss
            )
        }
        "clock_smartwatch_rings" -> {
            SmartwatchClockScreensaver(
                is24hFormat = is24hFormat,
                focusRequester = focusRequester,
                onDismiss = onDismiss
            )
        }
        "clock_luxury_chronograph" -> {
            LuxuryChronographScreensaver(
                is24hFormat = is24hFormat,
                focusRequester = focusRequester,
                onDismiss = onDismiss
            )
        }
        "clock_kids_unicorn",
        "clock_kids_garden",
        "clock_kids_space",
        "clock_kids_dino" -> {
            KidsClockScreensaver(
                clockThemeId = screensaverMode,
                activeKidsThemeId = activeKidsThemeId,
                activeKidsWallpaperUri = activeKidsWallpaperUri,
                isKidsProfileActive = isKidsProfile,
                is24hFormat = is24hFormat,
                focusRequester = focusRequester,
                onDismiss = onDismiss
            )
        }
        else -> {
            // Unified Clock option dispatches by the selected Clock Theme
            when (screensaverClockTheme) {
                "aurora_reflection" -> ClockReflectionScreensaver(
                    is24hFormat = is24hFormat,
                    focusRequester = focusRequester,
                    onDismiss = onDismiss
                )
                "smartwatch_rings" -> SmartwatchClockScreensaver(
                    is24hFormat = is24hFormat,
                    focusRequester = focusRequester,
                    onDismiss = onDismiss
                )
                "luxury_chronograph" -> LuxuryChronographScreensaver(
                    is24hFormat = is24hFormat,
                    focusRequester = focusRequester,
                    onDismiss = onDismiss
                )
                "kids_unicorn",
                "kids_garden",
                "kids_space",
                "kids_dino" -> KidsClockScreensaver(
                    clockThemeId = screensaverClockTheme,
                    activeKidsThemeId = activeKidsThemeId,
                    activeKidsWallpaperUri = activeKidsWallpaperUri,
                    isKidsProfileActive = isKidsProfile,
                    is24hFormat = is24hFormat,
                    focusRequester = focusRequester,
                    onDismiss = onDismiss
                )
                else -> ClockDateScreensaver(
                    is24hFormat = is24hFormat,
                    auroraColors = auroraColors,
                    focusRequester = focusRequester,
                    onDismiss = onDismiss
                )
            }
        }
    }
}

private const val STREAM_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 13; Android TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

@OptIn(UnstableApi::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun VideoScreensaver(
    rawVideoInput: String,
    is24hFormat: Boolean,
    auroraColors: AuroraColors,
    focusRequester: FocusRequester,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cleanInput = rawVideoInput.trim()
    val isYouTubeUrl = cleanInput.contains("youtube.com", ignoreCase = true) ||
        cleanInput.contains("youtu.be", ignoreCase = true) ||
        cleanInput.contains("youtube-nocookie.com", ignoreCase = true)
    val isDirectStreamUrl = !isYouTubeUrl && (
        cleanInput.startsWith("http://", ignoreCase = true) ||
            cleanInput.startsWith("https://", ignoreCase = true) ||
            cleanInput.startsWith("content://", ignoreCase = true) ||
            cleanInput.startsWith("file://", ignoreCase = true) ||
            cleanInput.startsWith("/")
        )
    val videoId = remember(cleanInput) { extractYouTubeVideoId(cleanInput) }
    val hostView = LocalView.current
    val mountedAtMs = remember { System.currentTimeMillis() }

    var isVideoReady by remember(cleanInput) { mutableStateOf(false) }
    var playbackFailed by remember(cleanInput) { mutableStateOf(false) }
    var isExoSurfaceViewActive by remember(cleanInput) { mutableStateOf(true) }

    DisposableEffect(hostView) {
        val prevKeepScreenOn = hostView.keepScreenOn
        hostView.keepScreenOn = true
        onDispose {
            hostView.keepScreenOn = prevKeepScreenOn
        }
    }

    val useTransparentForSurfaceView = !playbackFailed && isDirectStreamUrl && isExoSurfaceViewActive

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (useTransparentForSurfaceView) Color.Transparent else Color.Black)
    ) {
        if (!playbackFailed) {
            if (isDirectStreamUrl) {
                DirectStreamExoPlayerScreensaver(
                    streamUrl = cleanInput,
                    stallTimeoutMs = 0L,
                    onSurfaceModeChanged = { isSurfaceView, _ ->
                        isExoSurfaceViewActive = isSurfaceView
                    },
                    onVideoActivelyPlaying = {
                        playbackFailed = false
                        isVideoReady = true
                    },
                    onStreamError = {
                        isVideoReady = false
                        playbackFailed = true
                    }
                )
            } else {
                androidx.compose.runtime.key(videoId) {
                    YouTubeWebScreensaver(
                        videoId = videoId,
                        onVideoReady = {
                            playbackFailed = false
                            isVideoReady = true
                        },
                        onStreamFailed = {
                            isVideoReady = false
                            playbackFailed = true
                        }
                    )
                }
            }
        }

        // Display the Clock & Date screensaver while the video loads (or if playback fails),
        // and remove it completely once the video starts so ZERO text or overlay appears over video.
        if (!isVideoReady) {
            Box(modifier = Modifier.fillMaxSize()) {
                ClockDateScreensaver(
                    is24hFormat = is24hFormat,
                    auroraColors = auroraColors,
                    focusRequester = null,
                    onDismiss = onDismiss
                )
            }
        }

        // Top-level invisible interaction catcher so pressing any key or clicking always dismisses the screensaver
        Box(
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(focusRequester)
                .focusable()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        if (System.currentTimeMillis() - mountedAtMs > 450L) {
                            onDismiss()
                        }
                    }
                )
                .onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && System.currentTimeMillis() - mountedAtMs > 500L) {
                        onDismiss()
                        true
                    } else false
                }
        )
    }
}

private val YOUTUBE_BRIDGE_ALLOWED_ORIGINS = setOf(
    "https://m.youtube.com",
    "https://www.youtube.com",
    "https://www.youtube-nocookie.com"
)

private fun synthesizeWebViewUserActivation(wv: WebView?) {
    if (wv == null || isWebViewDestroyed(wv)) return
    try {
        val now = android.os.SystemClock.uptimeMillis()
        val down = android.view.MotionEvent.obtain(now, now, android.view.MotionEvent.ACTION_DOWN, 4f, 4f, 0)
        val up = android.view.MotionEvent.obtain(now, now + 18L, android.view.MotionEvent.ACTION_UP, 4f, 4f, 0)
        wv.dispatchTouchEvent(down)
        wv.dispatchTouchEvent(up)
        down.recycle()
        up.recycle()
    } catch (_: Exception) {}
}

/**
 * 100% Zero-Sign-In Fullscreen WebView Player (`m.youtube.com/watch?v=<id>`) with TV-safe codec filtering,
 * legacy-WebView-compatible fullscreen CSS, unmuted audio, and automatic audio-only black-screen recovery.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeWebScreensaver(
    videoId: String,
    onVideoReady: () -> Unit,
    onStreamFailed: () -> Unit = {}
) {
    val context = LocalContext.current
    val nativeAndroidUa = remember(context) {
        try {
            val defaultUa = WebSettings.getDefaultUserAgent(context)
            val chromeVersion = Regex("Chrome/([0-9.]+)").find(defaultUa)?.groupValues?.getOrNull(1)
                ?: "131.0.0.0"
            "Mozilla/5.0 (Linux; Android 11; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/$chromeVersion Mobile Safari/537.36"
        } catch (_: Exception) {
            "Mozilla/5.0 (Linux; Android 11; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
        }
    }
    val safeVideoId = remember(videoId) {
        videoId.replace(Regex("[^A-Za-z0-9_-]"), "").ifEmpty { SCREENSAVER_YOUTUBE_VIDEO_ID }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsStateWithLifecycle()
    var webViewRef by remember(safeVideoId) { mutableStateOf<WebView?>(null) }
    var crashCount by remember(safeVideoId) { mutableStateOf(0) }
    var pendingRendererRecovery by remember(safeVideoId) { mutableStateOf(false) }
    // Tier 0: TV_SAFE (blocks AV1/HEVC/HDR/VP9-10bit). Tier 1: STRICT_H264_720P (forces universal H.264/avc1 <= 720p30).
    var compatTier by remember(safeVideoId) {
        mutableStateOf(if (shouldUseConservativeWebViewMode) 1 else 0)
    }
    var hasVideoStarted by remember(safeVideoId) { mutableStateOf(false) }
    val mainHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }
    val defaultPosterBitmap = remember {
        android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888).apply {
            eraseColor(android.graphics.Color.BLACK)
        }
    }

    LaunchedEffect(pendingRendererRecovery, lifecycleState) {
        if (pendingRendererRecovery && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
            delay(1000L)
            (context.applicationContext as? ps.salsa.tvlauncher.SalsaTvApp)?.trimNonEssentialMemoryForWebView()
            hasVideoStarted = false
            compatTier = 1
            crashCount = 1
            pendingRendererRecovery = false
        }
    }

    val activeCodecFilterMode = if (compatTier >= 1) {
        WebViewCodecFilterMode.STRICT_H264_720P
    } else {
        WebViewCodecFilterMode.TV_SAFE
    }

    val markVideoStarted: () -> Unit = remember(safeVideoId) {
        {
            if (!hasVideoStarted) {
                hasVideoStarted = true
                onVideoReady()
            }
            // Force HWUI surface repaint after ClockDateScreensaver is uncovered on Android TV
            mainHandler.postDelayed({
                val wv = webViewRef
                if (wv != null && !isWebViewDestroyed(wv)) {
                    try {
                        wv.requestLayout()
                        wv.postInvalidate()
                    } catch (_: Exception) {}
                }
            }, 60L)
            Unit
        }
    }

    val handleStreamError = remember(safeVideoId) {
        {
            if (!hasVideoStarted) {
                onStreamFailed()
            }
        }
    }

    val handleAudioOnlyBlackScreen = remember(safeVideoId) {
        {
            if (compatTier == 0) {
                hasVideoStarted = false
                compatTier = 1
            }
        }
    }

    val mobileWatchUrl = remember(safeVideoId) {
        "https://m.youtube.com/watch?v=$safeVideoId"
    }

    fun loadMobileWatchInWebView(wv: WebView) {
        if (isWebViewDestroyed(wv)) return
        try {
            ensureYouTubeConsentCookies(wv)
            wv.stopLoading()
            wv.settings.userAgentString = nativeAndroidUa
            wv.loadUrl(mobileWatchUrl)
        } catch (_: Exception) {}
    }

    val cleanFullscreenScript = remember(safeVideoId, compatTier) {
        val isStrictCompat = compatTier >= 1
        val preferredQuality = if (isStrictCompat) "large" else "hd720"
        val maxQuality = "hd720"
        """
        (function() {
            window.__salsaCompatTier = ${compatTier};

            function seedUnmutedYouTubeVolumeStorage() {
                try {
                    var nowTs = Date.now();
                    var volPayload = JSON.stringify({
                        data: JSON.stringify({ volume: 100, muted: false }),
                        expiration: nowTs + 2592000000,
                        creation: nowTs
                    });
                    localStorage.setItem('yt-player-volume', volPayload);
                    sessionStorage.setItem('yt-player-volume', volPayload);
                } catch (e) {}
            }
            seedUnmutedYouTubeVolumeStorage();

            function markVideoAncestors(v) {
                try {
                    var cur = v ? v.parentElement : null;
                    while (cur && cur !== document.body && cur !== document.documentElement) {
                        if (cur.getAttribute('data-salsa-vpath') !== '1') {
                            cur.setAttribute('data-salsa-vpath', '1');
                        }
                        cur = cur.parentElement;
                    }
                } catch (e) {}
            }

            function normalizeVideoInlineStyle(v) {
                if (!v) return;
                try {
                    v.style.setProperty('position', 'absolute', 'important');
                    v.style.setProperty('top', '0px', 'important');
                    v.style.setProperty('left', '0px', 'important');
                    v.style.setProperty('right', '0px', 'important');
                    v.style.setProperty('bottom', '0px', 'important');
                    v.style.setProperty('width', '100%', 'important');
                    v.style.setProperty('height', '100%', 'important');
                    v.style.setProperty('min-width', '100%', 'important');
                    v.style.setProperty('min-height', '100%', 'important');
                    v.style.setProperty('max-width', 'none', 'important');
                    v.style.setProperty('max-height', 'none', 'important');
                    v.style.setProperty('object-fit', 'cover', 'important');
                    v.style.setProperty('background', 'transparent', 'important');
                    v.style.setProperty('opacity', '1', 'important');
                    v.style.setProperty('visibility', 'visible', 'important');
                    v.style.setProperty('display', 'block', 'important');
                    if (!window.__salsaNudgeActive) {
                        v.style.setProperty('transform', 'none', 'important');
                    }
                } catch (e) {}
            }

            function ensureCleanCss(isPlaying, v) {
                try {
                    if (v) markVideoAncestors(v);
                    var styleId = 'salsa-screensaver-css';
                    var st = document.getElementById(styleId);
                    if (!st) {
                        st = document.createElement('style');
                        st.id = styleId;
                        (document.head || document.documentElement).appendChild(st);
                    }
                    var baseCss =
                        'html, body { background: #000000 !important; margin: 0 !important; padding: 0 !important; overflow: hidden !important; width: 100% !important; height: 100% !important; }' +
                        ' ytm-mobile-topbar-renderer, .mobile-topbar-header, #header-bar, ytm-pivot-bar-renderer, ' +
                        ' ytm-single-column-watch-next-results-renderer, .related-chips-slot-wrapper, ' +
                        ' ytm-slim-video-metadata-section-renderer, ytm-item-section-renderer, ' +
                        ' ytm-watch-below-the-player, ytm-mealbar-promo-renderer, ytm-engagement-panel, ' +
                        ' .ytm-toast-container, tp-yt-paper-dialog, .ytm-autonav-overlay, .ytm-endscreen-overlay, ' +
                        ' .ytp-caption-window-container, .caption-window { display: none !important; opacity: 0 !important; visibility: hidden !important; }';
                    if (isPlaying) {
                        var hasPlayerRoot = Boolean(document.querySelector('#player-container-id, .player-container'));
                        baseCss +=
                            ' .player-controls-content, .player-controls-top, .player-controls-bottom, ' +
                            ' .player-controls-middle, .player-controls-background-container, #player-control-overlay, ' +
                            ' .ytp-unmute, .ytp-chrome-top, .ytp-chrome-bottom, .ytp-gradient-top, .ytp-gradient-bottom, ' +
                            ' .ytp-title, .ytp-watermark, .ytp-pause-overlay, .ytp-bezel, .ytp-bezel-text-wrapper, ' +
                            ' .ytp-large-play-button, .ytp-spinner, .ytp-paid-content-overlay, .ytp-ce-element, ' +
                            ' .ytp-cards-teaser, .ytp-show-cards-title, .ytp-cued-thumbnail-overlay, ' +
                            ' .ytp-impression-link, .ytp-ad-overlay-container, .ytp-ad-text-overlay, ' +
                            ' .ytp-ad-player-overlay-instream-info, #movie_player > *:not(.html5-video-container):not([data-salsa-vpath="1"]) ' +
                            ' { display: none !important; opacity: 0 !important; visibility: hidden !important; pointer-events: none !important; }';
                        if (hasPlayerRoot) {
                            baseCss +=
                                ' #player-container-id, .player-container ' +
                                ' { position: fixed !important; top: 0 !important; left: 0 !important; right: 0 !important; bottom: 0 !important; width: 100vw !important; height: 100vh !important; max-width: 100vw !important; max-height: 100vh !important; margin: 0 !important; padding: 0 !important; background: #000000 !important; overflow: hidden !important; z-index: 99990 !important; transform: none !important; }' +
                                ' #player, .html5-video-player, #movie_player, .html5-video-container ' +
                                ' { position: absolute !important; top: 0 !important; left: 0 !important; right: 0 !important; bottom: 0 !important; width: 100% !important; height: 100% !important; max-width: none !important; max-height: none !important; margin: 0 !important; padding: 0 !important; background: transparent !important; opacity: 1 !important; visibility: visible !important; overflow: visible !important; transform: none !important; clip: auto !important; clip-path: none !important; }' +
                                ' video ' +
                                ' { position: absolute !important; top: 0 !important; left: 0 !important; right: 0 !important; bottom: 0 !important; width: 100% !important; height: 100% !important; min-width: 100% !important; min-height: 100% !important; max-width: none !important; max-height: none !important; margin: 0 !important; padding: 0 !important; object-fit: cover !important; background: transparent !important; opacity: 1 !important; visibility: visible !important; display: block !important; transform: none !important; clip: auto !important; clip-path: none !important; z-index: 2 !important; }';
                        } else {
                            baseCss +=
                                ' video ' +
                                ' { position: fixed !important; top: 0 !important; left: 0 !important; right: 0 !important; bottom: 0 !important; width: 100vw !important; height: 100vh !important; margin: 0 !important; padding: 0 !important; object-fit: cover !important; background: transparent !important; opacity: 1 !important; visibility: visible !important; display: block !important; transform: none !important; z-index: 99995 !important; }';
                        }
                    }
                    if (st.textContent !== baseCss) {
                        st.textContent = baseCss;
                    }
                    if (isPlaying && v) {
                        normalizeVideoInlineStyle(v);
                    }
                } catch (e) {}
            }

            function getDecodedFrameCount(v) {
                try {
                    if (!v) return -1;
                    if (typeof v.getVideoPlaybackQuality === 'function') {
                        var q = v.getVideoPlaybackQuality();
                        if (q && typeof q.totalVideoFrames === 'number') {
                            return q.totalVideoFrames;
                        }
                    }
                    if (typeof v.webkitDecodedFrameCount === 'number') {
                        return v.webkitDecodedFrameCount;
                    }
                } catch (e) {}
                return -1;
            }

            function hasRealVideoOutput(v) {
                if (!v || v.videoWidth <= 0 || v.videoHeight <= 0) return false;
                var frames = getDecodedFrameCount(v);
                if (frames === 0 && v.currentTime > 0.35) return false;
                return true;
            }

            function isVideoRectHealthy(v) {
                try {
                    if (!v || typeof v.getBoundingClientRect !== 'function') return true;
                    var r = v.getBoundingClientRect();
                    return r.width >= 64 && r.height >= 64;
                } catch (e) {
                    return true;
                }
            }

            function isVideoActivelyPlaying(v, mp) {
                if (!v || v.paused || v.ended || v.readyState < 2) return false;
                if (!hasRealVideoOutput(v)) return false;
                var byVideo = Boolean(v.currentTime > 0.05 || (v.readyState >= 3 && v.videoWidth > 0));
                var byPlayer = Boolean(
                    mp && typeof mp.getPlayerState === 'function' && mp.getPlayerState() === 1 && v.currentTime > 0.01
                );
                return byVideo || byPlayer;
            }

            function handleAudioOnlyWatchdog(v, mp) {
                try {
                    if (!v || v.paused || v.ended || v.currentTime < 1.8) {
                        window.__salsaBlackSince = 0;
                        return;
                    }
                    var frames = getDecodedFrameCount(v);
                    var noFrames = (v.videoWidth === 0 || v.videoHeight === 0 || frames === 0);
                    var collapsed = !isVideoRectHealthy(v);
                    if (!noFrames && !collapsed) {
                        window.__salsaBlackSince = 0;
                        return;
                    }
                    var now = Date.now();
                    if (!window.__salsaBlackSince) {
                        window.__salsaBlackSince = now;
                        return;
                    }
                    var elapsed = now - window.__salsaBlackSince;

                    // Stage 1 (~1.2s): force clean layout, repaint WebView compositor, step down quality & flush keyframe
                    if (elapsed >= 1200 && !window.__salsaStage1Tried) {
                        window.__salsaStage1Tried = true;
                        ensureCleanCss(true, v);
                        normalizeVideoInlineStyle(v);
                        window.__salsaNudgeActive = true;
                        try {
                            v.style.setProperty('transform', 'translateZ(0)', 'important');
                            setTimeout(function() {
                                window.__salsaNudgeActive = false;
                                try { v.style.setProperty('transform', 'none', 'important'); } catch (e) {}
                            }, 80);
                        } catch (e) {
                            window.__salsaNudgeActive = false;
                        }
                        try { SalsaVideoBridge.postMessage('requestRepaint'); } catch (e) {}
                        if (mp) {
                            try {
                                if (typeof mp.setPlaybackQualityRange === 'function') {
                                    mp.setPlaybackQualityRange('medium', 'large');
                                }
                                if (typeof mp.setPlaybackQuality === 'function') {
                                    mp.setPlaybackQuality('large');
                                }
                            } catch (e) {}
                        }
                        try {
                            if (v.currentTime > 0.2) {
                                v.currentTime = Math.max(0, v.currentTime - 0.05);
                            }
                        } catch (e) {}
                    }

                    // Stage 2 (~3.8s in Tier 0): reload m.youtube.com in strict H.264-only (<=720p30) compatibility mode
                    if (elapsed >= 3800 && (window.__salsaCompatTier || 0) === 0 && !window.__salsaH264ReloadSent) {
                        window.__salsaH264ReloadSent = true;
                        try { SalsaVideoBridge.postMessage('onAudioOnlyBlackScreen'); } catch (e) {}
                        return;
                    }

                    // Stage 3 (~4.2s in Tier 1): promote <video> to WebView native SurfaceView via WebChromeClient.onShowCustomView
                    if (elapsed >= 4200 && (window.__salsaCompatTier || 0) >= 1 && !window.__salsaNativeFsTried) {
                        window.__salsaNativeFsTried = true;
                        try { SalsaVideoBridge.postMessage('requestUserActivation'); } catch (e) {}
                        setTimeout(function() {
                            try {
                                if (typeof v.requestFullscreen === 'function') {
                                    v.requestFullscreen().catch(function(){});
                                } else if (typeof v.webkitEnterFullscreen === 'function') {
                                    v.webkitEnterFullscreen();
                                } else if (mp && typeof mp.requestFullscreen === 'function') {
                                    mp.requestFullscreen().catch(function(){});
                                }
                            } catch (e) {}
                        }, 80);
                    }

                    // Final safety net: if Tier 1 has valid video dimensions & rect after 6s (OEM WebView with static frame counter), reveal cleanly
                    if (elapsed >= 6000 && (window.__salsaCompatTier || 0) >= 1 && v.videoWidth > 0 && v.videoHeight > 0 && isVideoRectHealthy(v) && !window.__salsaConsoleReadySent) {
                        ensureCleanCss(true, v);
                        try { SalsaVideoBridge.postMessage('requestRepaint'); } catch (e) {}
                        try { SalsaVideoBridge.postMessage('onVideoStarted'); } catch (e) {}
                        window.__salsaConsoleReadySent = true;
                    }
                } catch (e) {}
            }

            function hasBlockingErrorOrBotWall(v) {
                try {
                    if (v && !v.paused && v.currentTime > 0.05) return false;
                    var errEl = document.querySelector(
                        '.ytp-error, .ytp-error-content-wrap, .ytp-error-content-wrap-subreason, ' +
                        'yt-player-error-message-renderer, ytm-player-error-message-renderer'
                    );
                    if (errEl && errEl.offsetWidth > 0 && errEl.offsetHeight > 0) return true;
                    var txt = (document.body && document.body.innerText) ? document.body.innerText.toLowerCase() : '';
                    if (
                        txt.indexOf('not a bot') !== -1 ||
                        txt.indexOf('sign in to confirm') !== -1 ||
                        txt.indexOf('لست روبوت') !== -1 ||
                        txt.indexOf('تسجيل الدخول لتأكيد') !== -1 ||
                        txt.indexOf('error 153') !== -1 ||
                        txt.indexOf('error 152') !== -1 ||
                        txt.indexOf('error 150') !== -1 ||
                        txt.indexOf('error 101') !== -1 ||
                        txt.indexOf('video unavailable') !== -1 ||
                        txt.indexOf('playback on other websites has been disabled') !== -1 ||
                        txt.indexOf('the media could not be loaded') !== -1 ||
                        txt.indexOf('could not extract') !== -1 ||
                        txt.indexOf('no compatible source was found') !== -1
                    ) {
                        return true;
                    }
                } catch (e) {}
                return false;
            }

            function tryDismissOverlays() {
                try {
                    var bodyTxt = (document.body && document.body.innerText) ? document.body.innerText.toLowerCase() : '';
                    if (
                        (location.hostname && location.hostname.indexOf('consent.') !== -1) ||
                        bodyTxt.indexOf('before you continue to youtube') !== -1 ||
                        bodyTxt.indexOf('قبل المتابعة إلى youtube') !== -1
                    ) {
                        var btns = document.querySelectorAll('form button, button, [role="button"]');
                        for (var i = 0; i < btns.length; i++) {
                            var txt = (btns[i].innerText || btns[i].getAttribute('aria-label') || '').toLowerCase();
                            if (
                                txt.indexOf('reject all') !== -1 ||
                                txt.indexOf('accept all') !== -1 ||
                                txt.indexOf('رفض الكل') !== -1 ||
                                txt.indexOf('قبول الكل') !== -1 ||
                                txt.indexOf('reject') !== -1 ||
                                txt.indexOf('agree') !== -1
                            ) {
                                btns[i].click();
                                return true;
                            }
                        }
                    }
                } catch (e) {}
                return false;
            }

            function forceUnmutePlayback(v, mp) {
                try {
                    seedUnmutedYouTubeVolumeStorage();
                    var playerMuted = Boolean(mp && typeof mp.isMuted === 'function' && mp.isMuted());
                    var videoMuted = Boolean(v && (v.muted || v.volume < 0.9));
                    if (playerMuted || videoMuted || !window.__salsaInitialUnmuteApplied) {
                        window.__salsaInitialUnmuteApplied = true;
                        try { SalsaVideoBridge.postMessage('requestUserActivation'); } catch(e) {}
                        var unmuteBtn = document.querySelector(
                            '.ytp-unmute, .ytp-unmute-inner, .ytm-unmute-button, ' +
                            'button[aria-label*="Unmute" i], button[aria-label*="إلغاء كتم" i], ' +
                            'button[aria-label*="Tap to unmute" i]'
                        );
                        if (unmuteBtn && (playerMuted || videoMuted)) {
                            try { unmuteBtn.click(); } catch(e) {}
                        }
                        if (mp) {
                            try {
                                if (typeof mp.unMute === 'function') mp.unMute();
                                if (typeof mp.setVolume === 'function') mp.setVolume(100);
                            } catch(e) {}
                        }
                        if (v) {
                            v.muted = false;
                            v.volume = 1.0;
                            try { v.removeAttribute('muted'); } catch(e) {}
                        }
                    }
                } catch(e) {}
            }

            function notifyIfPlaying(v, mp) {
                if (isVideoActivelyPlaying(v, mp)) {
                    forceUnmutePlayback(v, mp);
                    ensureCleanCss(true, v);
                    if (!isVideoRectHealthy(v)) return;
                    try { SalsaVideoBridge.postMessage('onVideoStarted'); } catch(e) {}
                    if (!window.__salsaConsoleReadySent) {
                        window.__salsaConsoleReadySent = true;
                        try { console.log('SALSA_VIDEO_STARTED'); } catch(e) {}
                    }
                }
            }

            function applyCleanVideo() {
                try {
                    var v = document.querySelector('video');
                    var mp = document.getElementById('movie_player');
                    var playingNow = isVideoActivelyPlaying(v, mp);
                    // Only run expensive innerText / overlay checks before playback starts
                    if (!playingNow) {
                        tryDismissOverlays();
                        if (hasBlockingErrorOrBotWall(v)) {
                            if (!window.__salsaEmbedErrSent) {
                                window.__salsaEmbedErrSent = true;
                                try { SalsaVideoBridge.postMessage('onEmbedError'); } catch(e) {}
                                try { console.log('SALSA_EMBED_ERROR'); } catch(e) {}
                            }
                            return;
                        }
                    }
                    var skipBtn = document.querySelector('.ytp-ad-skip-button, .ytp-skip-ad-button, .ytp-ad-skip-button-modern');
                    if (skipBtn) {
                        try { skipBtn.click(); } catch(e) {}
                    }
                    ensureCleanCss(playingNow, v);
                    if (playingNow && mp && !window.__salsaHdRequested) {
                        window.__salsaHdRequested = true;
                        try {
                            if (typeof mp.setPlaybackQualityRange === 'function') {
                                mp.setPlaybackQualityRange('$preferredQuality', '$maxQuality');
                            }
                            if (typeof mp.setPlaybackQuality === 'function') {
                                mp.setPlaybackQuality('$preferredQuality');
                            }
                        } catch(e) {}
                    }
                    if (v) {
                        v.loop = true;
                        v.controls = false;
                        try {
                            if (v.textTracks) {
                                for (var t = 0; t < v.textTracks.length; t++) {
                                    if (v.textTracks[t].mode !== 'disabled') {
                                        v.textTracks[t].mode = 'disabled';
                                    }
                                }
                            }
                        } catch(e) {}
                        if (mp && mp.classList && mp.classList.contains('ad-showing') && isFinite(v.duration) && v.duration > 0) {
                            try { v.currentTime = v.duration; } catch(e) {}
                        }
                        if (!v.__salsaBound) {
                            v.__salsaBound = true;
                            v.addEventListener('loadeddata', function() { notifyIfPlaying(v, mp); });
                            v.addEventListener('playing', function() {
                                forceUnmutePlayback(v, mp);
                                notifyIfPlaying(v, mp);
                            });
                            v.addEventListener('volumechange', function() {
                                if (v.muted && !window.__salsaForceMutedFallback) {
                                    setTimeout(function() { forceUnmutePlayback(v, mp); }, 80);
                                }
                            });
                            v.addEventListener('timeupdate', function() {
                                if (!window.__salsaConsoleReadySent) notifyIfPlaying(v, mp);
                            });
                            v.addEventListener('ended', function() {
                                try {
                                    v.currentTime = 0;
                                    v.play().catch(function(){});
                                } catch(e) {}
                            });
                            v.addEventListener('error', function() {
                                if (!window.__salsaEmbedErrSent && (!v.currentTime || v.currentTime < 0.05)) {
                                    window.__salsaEmbedErrSent = true;
                                    try { SalsaVideoBridge.postMessage('onEmbedError'); } catch(e) {}
                                }
                            });
                        }
                        var now = Date.now();
                        if ((v.paused || v.ended) && (now - (window.__salsaLastPlayAttempt || 0) > 750)) {
                            window.__salsaLastPlayAttempt = now;
                            try { SalsaVideoBridge.postMessage('requestUserActivation'); } catch(e) {}
                            forceUnmutePlayback(v, mp);
                            if (mp && typeof mp.playVideo === 'function') {
                                try { mp.playVideo(); } catch(e) {}
                            }
                            var playBtnPre = document.querySelector('.ytp-large-play-button, .vjs-big-play-button, .ytp-play-button, button[aria-label*="Play" i]');
                            if (playBtnPre && v.readyState < 2) {
                                try { playBtnPre.click(); } catch(e) {}
                            }
                            var playPromise = v.play();
                            if (playPromise && typeof playPromise.then === 'function') {
                                playPromise.then(function() {
                                    forceUnmutePlayback(v, mp);
                                    notifyIfPlaying(v, mp);
                                }).catch(function() {
                                    try { SalsaVideoBridge.postMessage('requestUserActivation'); } catch(e) {}
                                    var playBtn = document.querySelector('.ytp-large-play-button, .vjs-big-play-button, .ytp-play-button, button[aria-label*="Play" i]');
                                    if (playBtn) { try { playBtn.click(); } catch(e) {} }
                                    setTimeout(function() {
                                        try {
                                            forceUnmutePlayback(v, mp);
                                            v.play().catch(function() {
                                                // If unmuted play still rejected before gesture settled, start and unmute 300ms later
                                                v.muted = true;
                                                v.play().then(function() {
                                                    setTimeout(function() { forceUnmutePlayback(v, mp); }, 300);
                                                }).catch(function(){});
                                            });
                                        } catch(e) {}
                                    }, 120);
                                });
                            }
                        } else if (!v.paused) {
                            forceUnmutePlayback(v, mp);
                        }
                        handleAudioOnlyWatchdog(v, mp);
                        notifyIfPlaying(v, mp);
                    } else {
                        var largePlay = document.querySelector('.ytp-large-play-button, .vjs-big-play-button, .ytp-play-button, button[aria-label*="Play" i]');
                        if (largePlay && (Date.now() - (window.__salsaLastBtnClick || 0) > 1000)) {
                            window.__salsaLastBtnClick = Date.now();
                            try { largePlay.click(); } catch(e) {}
                        }
                    }
                } catch (e) {}
            }
            window.__salsaApplyCleanVideo = applyCleanVideo;
            applyCleanVideo();
            // Adaptive lightweight watchdog: fast during startup, relaxed 2s maintenance once smoothly playing
            if (!window.__ambientCleanScheduled) {
                window.__ambientCleanScheduled = true;
                (function tick() {
                    if (window.__salsaStopped) return;
                    if (window.__salsaApplyCleanVideo) window.__salsaApplyCleanVideo();
                    var delayMs = window.__salsaConsoleReadySent ? 2000 : 380;
                    window.__ambientCleanTimer = setTimeout(tick, delayMs);
                })();
            }
        })();
        """.trimIndent()
    }

    val latestCleanScript by rememberUpdatedState(cleanFullscreenScript)
    val latestHasStarted by rememberUpdatedState(hasVideoStarted)
    val latestCodecFilterMode by rememberUpdatedState(activeCodecFilterMode)

    // Lightweight Kotlin startup polling: stops immediately once video frames are confirmed
    LaunchedEffect(webViewRef, safeVideoId, compatTier, pendingRendererRecovery) {
        val wv = webViewRef ?: return@LaunchedEffect
        while (!isWebViewDestroyed(wv) && !latestHasStarted) {
            if (pendingRendererRecovery || !lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
                delay(450L)
                continue
            }
            try {
                wv.evaluateJavascript(
                    """
                    (function(){
                        try {
                            if (window.__salsaApplyCleanVideo) {
                                window.__salsaApplyCleanVideo();
                            }
                            var v = document.querySelector('video');
                            var mp = document.getElementById('movie_player');
                            if (!v || v.paused || v.ended || v.readyState < 2) return false;
                            if (v.videoWidth <= 0 || v.videoHeight <= 0) return false;
                            var q = (typeof v.getVideoPlaybackQuality === 'function') ? v.getVideoPlaybackQuality() : null;
                            if (q && typeof q.totalVideoFrames === 'number' && q.totalVideoFrames === 0 && v.currentTime > 0.35) return false;
                            var r = (typeof v.getBoundingClientRect === 'function') ? v.getBoundingClientRect() : null;
                            if (r && (r.width < 64 || r.height < 64)) return false;
                            var byVideo = Boolean(v.currentTime > 0.05 || (v.readyState >= 3 && v.videoWidth > 0));
                            var byPlayer = Boolean(mp && typeof mp.getPlayerState === 'function' && mp.getPlayerState() === 1 && v.currentTime > 0.01);
                            return byVideo || byPlayer;
                        } catch(e) { return false; }
                    })()
                    """.trimIndent()
                ) { result ->
                    if (result?.trim() == "true") {
                        markVideoStarted()
                    }
                }
            } catch (_: Exception) {}
            delay(450L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (crashCount <= 1 && !pendingRendererRecovery) {
            androidx.compose.runtime.key(safeVideoId, crashCount, compatTier) {
                AndroidView(
                    factory = { ctx ->
                        ps.salsa.tvlauncher.ui.common.ensureWebViewCacheDirs(ctx.applicationContext)
                        (ctx.applicationContext as? ps.salsa.tvlauncher.SalsaTvApp)?.trimNonEssentialMemoryForWebView()
                        val activityCtx = ctx.findActivityContext()
                        val hostContainer = android.widget.FrameLayout(activityCtx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            setBackgroundColor(android.graphics.Color.BLACK)
                        }

                        val webView = WebView(activityCtx).apply {
                            layoutParams = android.widget.FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            setBackgroundColor(android.graphics.Color.BLACK)
                            keepScreenOn = true
                            isVerticalScrollBarEnabled = false
                            isHorizontalScrollBarEnabled = false
                            isFocusable = false
                            isFocusableInTouchMode = false

                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                mediaPlaybackRequiresUserGesture = false
                                loadWithOverviewMode = true
                                useWideViewPort = true
                                setSupportZoom(false)
                                builtInZoomControls = false
                                displayZoomControls = false
                                allowFileAccess = false
                                allowContentAccess = false
                                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                cacheMode = WebSettings.LOAD_DEFAULT
                                userAgentString = nativeAndroidUa
                                safeBrowsingEnabled = true
                            }

                            // Register codec + stability shim BEFORE m.youtube.com parses any <script>, scoped to YouTube HTTPS origins
                            installDocumentStartShim(
                                webView = this,
                                script = buildWebViewStabilityShimScript(
                                    disableWebGl = shouldUseConservativeWebViewMode,
                                    codecFilterMode = latestCodecFilterMode
                                ),
                                allowedOrigins = YOUTUBE_BRIDGE_ALLOWED_ORIGINS
                            )
                            hardenWebView(this, disableWebGl = shouldUseConservativeWebViewMode)
                            ensureYouTubeConsentCookies(this)

                            val webViewInstance = this

                            registerOriginScopedWebMessageBridge(
                                webView = this,
                                jsObjectName = "SalsaVideoBridge",
                                allowedOriginRules = YOUTUBE_BRIDGE_ALLOWED_ORIGINS
                            ) { payload, _ ->
                                mainHandler.post {
                                    when (payload) {
                                        "onVideoStarted" -> markVideoStarted()
                                        "onEmbedError" -> handleStreamError()
                                        "requestUserActivation" -> synthesizeWebViewUserActivation(webViewInstance)
                                        "onAudioOnlyBlackScreen" -> handleAudioOnlyBlackScreen()
                                        "requestRepaint" -> {
                                            if (!isWebViewDestroyed(webViewInstance)) {
                                                try {
                                                    webViewInstance.requestLayout()
                                                    webViewInstance.postInvalidate()
                                                } catch (_: Exception) {}
                                            }
                                        }
                                    }
                                }
                            }

                            var fullscreenCustomView: android.view.View? = null
                            var fullscreenCallback: WebChromeClient.CustomViewCallback? = null
                            var fullscreenContainer: android.widget.FrameLayout? = null

                            webChromeClient = object : WebChromeClient() {
                                override fun getDefaultVideoPoster(): android.graphics.Bitmap {
                                    return defaultPosterBitmap
                                }

                                override fun onPermissionRequest(request: PermissionRequest?) {
                                    grantSafeWebPermissions(request)
                                }

                                override fun onShowCustomView(view: android.view.View?, callback: CustomViewCallback?) {
                                    if (view == null) {
                                        callback?.onCustomViewHidden()
                                        return
                                    }
                                    if (fullscreenCustomView != null) {
                                        callback?.onCustomViewHidden()
                                        return
                                    }
                                    fullscreenCustomView = view
                                    fullscreenCallback = callback
                                    fullscreenContainer = android.widget.FrameLayout(activityCtx).apply {
                                        layoutParams = android.widget.FrameLayout.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT
                                        )
                                        setBackgroundColor(android.graphics.Color.BLACK)
                                        addView(
                                            view,
                                            android.widget.FrameLayout.LayoutParams(
                                                ViewGroup.LayoutParams.MATCH_PARENT,
                                                ViewGroup.LayoutParams.MATCH_PARENT
                                            )
                                        )
                                    }
                                    hostContainer.addView(fullscreenContainer)
                                    // Keep WebView visible behind opaque black fullscreenContainer so Android never waives renderer priority
                                    mainHandler.post { markVideoStarted() }
                                }

                                override fun onHideCustomView() {
                                    fullscreenContainer?.let { container ->
                                        container.removeAllViews()
                                        hostContainer.removeView(container)
                                    }
                                    fullscreenContainer = null
                                    fullscreenCustomView = null
                                    try {
                                        fullscreenCallback?.onCustomViewHidden()
                                    } catch (_: Exception) {}
                                    fullscreenCallback = null
                                    webViewInstance.visibility = android.view.View.VISIBLE
                                }

                                override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage?): Boolean {
                                    val msg = consoleMessage?.message() ?: ""
                                    if (msg.contains("SALSA_VIDEO_STARTED")) {
                                        mainHandler.post { markVideoStarted() }
                                    } else if (msg.contains("SALSA_EMBED_ERROR")) {
                                        mainHandler.post { handleStreamError() }
                                    }
                                    return super.onConsoleMessage(consoleMessage)
                                }
                            }

                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: android.webkit.WebResourceRequest?
                                ): Boolean {
                                    val uri = request?.url ?: return false
                                    val url = uri.toString()
                                    val host = uri.host?.lowercase() ?: ""
                                    if (url.contains("accounts.google.com", ignoreCase = true)) {
                                        mainHandler.post { handleStreamError() }
                                        return true
                                    }
                                    if (
                                        request.isForMainFrame &&
                                        (host == "www.youtube.com" || host == "youtube.com" || host == "youtu.be" || host == "www.youtube-nocookie.com" || host == "music.youtube.com")
                                    ) {
                                        val redirectedId = extractYouTubeVideoId(url)
                                            .replace(Regex("[^A-Za-z0-9_-]"), "")
                                            .ifEmpty { safeVideoId }
                                        view?.loadUrl("https://m.youtube.com/watch?v=$redirectedId")
                                        return true
                                    }
                                    return !url.startsWith("http://") && !url.startsWith("https://")
                                }

                                override fun onPageStarted(
                                    view: WebView?,
                                    url: String?,
                                    favicon: android.graphics.Bitmap?
                                ) {
                                    super.onPageStarted(view, url, favicon)
                                    if (!isWebViewDestroyed(view)) {
                                        injectWebViewStabilityShim(
                                            view,
                                            disableWebGl = shouldUseConservativeWebViewMode,
                                            codecFilterMode = latestCodecFilterMode
                                        )
                                    }
                                }

                                override fun onPageCommitVisible(view: WebView?, url: String?) {
                                    super.onPageCommitVisible(view, url)
                                    if (!isWebViewDestroyed(view)) {
                                        injectWebViewStabilityShim(
                                            view,
                                            disableWebGl = shouldUseConservativeWebViewMode,
                                            codecFilterMode = latestCodecFilterMode
                                        )
                                        synthesizeWebViewUserActivation(view)
                                        view?.evaluateJavascript(latestCleanScript, null)
                                    }
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    if (isWebViewDestroyed(view)) return
                                    injectWebViewStabilityShim(
                                        view,
                                        disableWebGl = shouldUseConservativeWebViewMode,
                                        codecFilterMode = latestCodecFilterMode
                                    )
                                    synthesizeWebViewUserActivation(view)
                                    view?.evaluateJavascript(latestCleanScript, null)
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: android.webkit.WebResourceRequest?,
                                    error: android.webkit.WebResourceError?
                                ) {
                                    super.onReceivedError(view, request, error)
                                    if (request?.isForMainFrame == true && !latestHasStarted) {
                                        mainHandler.post { handleStreamError() }
                                    }
                                }

                                override fun onReceivedHttpError(
                                    view: WebView?,
                                    request: android.webkit.WebResourceRequest?,
                                    errorResponse: android.webkit.WebResourceResponse?
                                ) {
                                    super.onReceivedHttpError(view, request, errorResponse)
                                    if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 200) >= 400 && !latestHasStarted) {
                                        mainHandler.post { handleStreamError() }
                                    }
                                }

                                override fun onRenderProcessGone(
                                    view: WebView?,
                                    detail: RenderProcessGoneDetail?
                                ): Boolean {
                                    android.util.Log.w(
                                        "YouTubeWebScreensaver",
                                        "WebView render process gone (didCrash=${detail?.didCrash()}, tier=$compatTier, crashCount=$crashCount)"
                                    )
                                    (ctx.applicationContext as? ps.salsa.tvlauncher.SalsaTvApp)?.trimNonEssentialMemoryForWebView()
                                    if (webViewRef === view) webViewRef = null
                                    safeDestroyWebView(view, rendererGone = true)
                                    postOnMain {
                                        hasVideoStarted = false
                                        if (crashCount >= 1) {
                                            pendingRendererRecovery = false
                                            onStreamFailed()
                                        } else {
                                            compatTier = 1
                                            pendingRendererRecovery = true
                                        }
                                    }
                                    return true
                                }
                            }

                            loadMobileWatchInWebView(this)
                        }

                        hostContainer.addView(webView)
                        webViewRef = webView
                        hostContainer
                    },
                    update = { hostContainer ->
                        val childWebView = (0 until hostContainer.childCount)
                            .map { hostContainer.getChildAt(it) }
                            .filterIsInstance<WebView>()
                            .firstOrNull()
                        if (childWebView != null) {
                            webViewRef = childWebView
                        }
                    },
                    onRelease = { hostContainer ->
                        val childWebView = (0 until hostContainer.childCount)
                            .map { hostContainer.getChildAt(it) }
                            .filterIsInstance<WebView>()
                            .firstOrNull()
                        if (childWebView != null) {
                            if (webViewRef === childWebView) webViewRef = null
                            safeDestroyWebView(childWebView)
                        }
                        hostContainer.removeAllViews()
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    BindWebViewLifecycle(webViewRef)

    DisposableEffect(Unit) {
        onDispose {
            safeDestroyWebView(webViewRef)
            webViewRef = null
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun DirectStreamExoPlayerScreensaver(
    streamUrl: String,
    audioUrl: String? = null,
    isHls: Boolean = false,
    userAgent: String = STREAM_USER_AGENT,
    stallTimeoutMs: Long = 0L,
    onSurfaceModeChanged: (isSurfaceView: Boolean, diagTag: String) -> Unit = { _, _ -> },
    onVideoActivelyPlaying: () -> Unit = {},
    onStreamError: (String) -> Unit
) {
    val context = LocalContext.current
    var stoppedByLifecycle by remember { mutableStateOf(false) }
    var retryCount by remember(streamUrl, audioUrl) { mutableStateOf(0) }
    var playerViewRef by remember { mutableStateOf<LightweightVideoSurfaceView?>(null) }
    var firstFrameRendered by remember(streamUrl, audioUrl) { mutableStateOf(false) }
    var activePlaybackConfirmed by remember(streamUrl, audioUrl) { mutableStateOf(false) }
    var stallReported by remember(streamUrl, audioUrl) { mutableStateOf(false) }

    // SurfaceView is primary for Android TV hardware decoders (Amlogic/Rockchip/Allwinner/MTK).
    // If audio plays without video frames rendering, automatically step through:
    // 0: SurfaceView + HW Decoder -> 1: TextureView + HW Decoder -> 2: TextureView + Software Decoder.
    var useTextureViewFallback by remember(streamUrl, audioUrl) { mutableStateOf(false) }
    var preferSoftwareVideoDecoder by remember(streamUrl, audioUrl) { mutableStateOf(false) }
    var blackScreenFallbackAttempt by remember(streamUrl, audioUrl) { mutableStateOf(0) }
    var resumePositionMs by remember(streamUrl, audioUrl) { mutableStateOf(0L) }
    var detectedResolutionTag by remember(streamUrl, audioUrl) { mutableStateOf("") }

    val latestOnSurfaceModeChanged by rememberUpdatedState(onSurfaceModeChanged)
    val latestOnVideoActivelyPlaying by rememberUpdatedState(onVideoActivelyPlaying)
    val latestOnStreamError by rememberUpdatedState(onStreamError)

    LaunchedEffect(useTextureViewFallback, preferSoftwareVideoDecoder, detectedResolutionTag) {
        val modeTag = when {
            preferSoftwareVideoDecoder -> "SW"
            useTextureViewFallback -> "TV"
            else -> "SV"
        }
        val combined = if (detectedResolutionTag.isNotBlank()) "$modeTag $detectedResolutionTag" else modeTag
        latestOnSurfaceModeChanged(!useTextureViewFallback, combined)
    }

    val mediaSourceFactory = remember(streamUrl, audioUrl, isHls, userAgent) {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(userAgent)
            .setDefaultRequestProperties(
                mapOf(
                    "Accept" to "*/*",
                    "Accept-Language" to "en-US,en;q=0.9"
                )
            )
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(20_000)
            .setReadTimeoutMs(25_000)

        val dataSourceFactory = DefaultDataSource.Factory(context, httpDataSourceFactory)
        DefaultMediaSourceFactory(context)
            .setDataSourceFactory(dataSourceFactory)
            .setDrmSessionManagerProvider { DrmSessionManager.DRM_UNSUPPORTED } to dataSourceFactory
    }

    val mainHandler = remember { Handler(android.os.Looper.getMainLooper()) }

    // Build ExoPlayer using the exact same resilient IPTV player engine (with safe audio renderer & HW/SW decoder fallback)
    val exoPlayer: ExoPlayer = remember(preferSoftwareVideoDecoder) {
        ps.salsa.tvlauncher.ui.iptv.buildResilientIptvExoPlayer(
            context = context,
            preferSoftwareVideoDecoder = preferSoftwareVideoDecoder,
            mainHandler = mainHandler,
            onUnsupportedAudioDetected = { player, _ ->
                player.trackSelectionParameters = player.trackSelectionParameters
                    .buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                    .build()
            }
        ).apply {
            videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
            repeatMode = Player.REPEAT_MODE_ONE
            volume = 1f
        }
    }

    // Bind PlayerView surface cleanly whenever surface fallback mode or ExoPlayer changes.
    LaunchedEffect(useTextureViewFallback, exoPlayer) {
        var waited = 0
        while (playerViewRef == null && waited < 600) {
            delay(20L)
            waited += 20
        }
        try {
            playerViewRef?.let { pv ->
                if (pv.player !== exoPlayer) {
                    pv.player = exoPlayer
                }
                when (val sv = pv.videoSurfaceView) {
                    is SurfaceView -> exoPlayer.setVideoSurfaceView(sv)
                    is TextureView -> exoPlayer.setVideoTextureView(sv)
                }
            }
        } catch (_: Exception) {}
    }

    // Prepare the media source AFTER the PlayerView & surface are attached to ExoPlayer.
    LaunchedEffect(exoPlayer, streamUrl, audioUrl, isHls, userAgent) {
        var waited = 0
        while (playerViewRef == null && waited < 600) {
            delay(20L)
            waited += 20
        }
        try {
            playerViewRef?.let { pv ->
                if (pv.player !== exoPlayer) {
                    pv.player = exoPlayer
                }
                when (val sv = pv.videoSurfaceView) {
                    is SurfaceView -> exoPlayer.setVideoSurfaceView(sv)
                    is TextureView -> exoPlayer.setVideoTextureView(sv)
                }
            }
        } catch (_: Exception) {}

        val (msFactory, dataSourceFactory) = mediaSourceFactory
        val primaryMediaItem = if (streamUrl.startsWith("/")) {
            MediaItem.fromUri(Uri.fromFile(java.io.File(streamUrl)))
        } else {
            MediaItem.fromUri(streamUrl)
        }
        val mediaSource = when {
            isHls || streamUrl.contains(".m3u8", ignoreCase = true) -> {
                HlsMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(primaryMediaItem)
            }
            !audioUrl.isNullOrBlank() -> {
                val videoSource = msFactory.createMediaSource(primaryMediaItem)
                val audioSource = msFactory.createMediaSource(MediaItem.fromUri(audioUrl))
                MergingMediaSource(true, true, videoSource, audioSource)
            }
            else -> {
                msFactory.createMediaSource(primaryMediaItem)
            }
        }

        try {
            exoPlayer.stop()
            exoPlayer.setMediaSource(mediaSource)
            if (resumePositionMs > 0L) {
                exoPlayer.seekTo(resumePositionMs)
            }
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
            exoPlayer.volume = 1f
        } catch (_: Exception) {}
    }

    // Automatic black-screen watchdog: if audio/timeline advances cleanly while zero video frames
    // render for 2.2s, step automatically through TextureView and Software Video Decoder fallbacks.
    LaunchedEffect(exoPlayer, firstFrameRendered, blackScreenFallbackAttempt, stoppedByLifecycle) {
        var lastPos = exoPlayer.currentPosition
        var audioWithoutVideoMs = 0L
        var stalledMs = 0L
        while (!firstFrameRendered && !stallReported) {
            delay(250L)
            if (stoppedByLifecycle) continue
            val currentPos = exoPlayer.currentPosition
            val isAdvancing = currentPos > lastPos ||
                (exoPlayer.isPlaying && exoPlayer.playbackState == Player.STATE_READY && currentPos > 50L)
            if (isAdvancing) {
                stalledMs = 0L
                audioWithoutVideoMs += 250L
                if (audioWithoutVideoMs >= 2_200L && !firstFrameRendered) {
                    resumePositionMs = currentPos.coerceAtLeast(0L)
                    when (blackScreenFallbackAttempt) {
                        0 -> {
                            blackScreenFallbackAttempt = 1
                            useTextureViewFallback = true
                            break
                        }
                        1 -> {
                            blackScreenFallbackAttempt = 2
                            useTextureViewFallback = true
                            preferSoftwareVideoDecoder = true
                            break
                        }
                        else -> {
                            stallReported = true
                            latestOnStreamError("NO-FRAME")
                            break
                        }
                    }
                }
            } else {
                stalledMs += 250L
                if (stallTimeoutMs > 0L && stalledMs >= stallTimeoutMs && !stallReported && !activePlaybackConfirmed) {
                    stallReported = true
                    latestOnStreamError("STALL")
                    break
                }
            }
            lastPos = currentPos
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    stoppedByLifecycle = true
                    try {
                        exoPlayer.playWhenReady = false
                        exoPlayer.stop()
                        exoPlayer.clearVideoSurface()
                    } catch (_: Exception) {}
                }
                Lifecycle.Event.ON_START -> {
                    if (stoppedByLifecycle) {
                        stoppedByLifecycle = false
                        try {
                            playerViewRef?.let { pv ->
                                if (pv.player !== exoPlayer) pv.player = exoPlayer
                                when (val sv = pv.videoSurfaceView) {
                                    is SurfaceView -> exoPlayer.setVideoSurfaceView(sv)
                                    is TextureView -> exoPlayer.setVideoTextureView(sv)
                                }
                            }
                        } catch (_: Exception) {}
                        try {
                            exoPlayer.prepare()
                            exoPlayer.playWhenReady = true
                        } catch (_: Exception) {}
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) {
                    retryCount = 0
                }
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.height > 0) {
                    val codecShort = exoPlayer.videoFormat?.codecs?.substringBefore('.')?.lowercase(Locale.US)
                        ?: exoPlayer.videoFormat?.sampleMimeType?.substringAfter('/')?.lowercase(Locale.US)
                        ?: ""
                    detectedResolutionTag = if (codecShort.isNotBlank()) {
                        "${videoSize.height}p $codecShort"
                    } else {
                        "${videoSize.height}p"
                    }
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                val fmt = exoPlayer.videoFormat
                if (fmt != null && fmt.height > 0) {
                    val codecShort = fmt.codecs?.substringBefore('.')?.lowercase(Locale.US)
                        ?: fmt.sampleMimeType?.substringAfter('/')?.lowercase(Locale.US)
                        ?: ""
                    detectedResolutionTag = if (codecShort.isNotBlank()) {
                        "${fmt.height}p $codecShort"
                    } else {
                        "${fmt.height}p"
                    }
                }
            }

            override fun onRenderedFirstFrame() {
                firstFrameRendered = true
                if (!activePlaybackConfirmed) {
                    activePlaybackConfirmed = true
                    latestOnVideoActivelyPlaying()
                }
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                val isUnrecoverableHttp =
                    error.errorCode == androidx.media3.common.PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS ||
                        error.errorCode == androidx.media3.common.PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND
                val isDecoderError =
                    error.errorCode == androidx.media3.common.PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ||
                        error.errorCode == androidx.media3.common.PlaybackException.ERROR_CODE_DECODING_FAILED ||
                        error.errorCode == androidx.media3.common.PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED
                if (isDecoderError && !preferSoftwareVideoDecoder) {
                    resumePositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                    blackScreenFallbackAttempt = 2
                    useTextureViewFallback = true
                    preferSoftwareVideoDecoder = true
                } else if (!stoppedByLifecycle && !isUnrecoverableHttp && retryCount < 1) {
                    retryCount++
                    postOnMain(300L) {
                        if (!stoppedByLifecycle) {
                            try {
                                exoPlayer.stop()
                                exoPlayer.prepare()
                                exoPlayer.playWhenReady = true
                            } catch (_: Exception) {}
                        }
                    }
                } else if (!stallReported) {
                    stallReported = true
                    latestOnStreamError("ERR:${error.errorCode}")
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            playerViewRef?.player = null
            playerViewRef = null
            try { exoPlayer.stop() } catch (_: Exception) {}
            try { exoPlayer.clearVideoSurface() } catch (_: Exception) {}
            try { exoPlayer.release() } catch (_: Exception) {}
        }
    }

    androidx.compose.runtime.key(useTextureViewFallback) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                LightweightVideoSurfaceView(ctx, useTextureView = useTextureViewFallback).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    keepScreenOn = true
                    isFocusable = false
                    isFocusableInTouchMode = false
                    resizeMode = LightweightVideoSurfaceView.RESIZE_MODE_ZOOM
                    player = exoPlayer
                    playerViewRef = this
                }
            },
            update = { view ->
                view.keepScreenOn = true
                view.isFocusable = false
                view.isFocusableInTouchMode = false
                if (view.player !== exoPlayer) {
                    view.player = exoPlayer
                }
                view.resizeMode = LightweightVideoSurfaceView.RESIZE_MODE_ZOOM
                playerViewRef = view
            },
            onRelease = { view ->
                view.player = null
                if (playerViewRef === view) playerViewRef = null
            }
        )
    }
}