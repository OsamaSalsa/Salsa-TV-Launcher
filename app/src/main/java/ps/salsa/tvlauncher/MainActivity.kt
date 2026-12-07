package ps.salsa.tvlauncher

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import ps.salsa.tvlauncher.ui.home.HomeScreen
import ps.salsa.tvlauncher.ui.home.HomeViewModel
import ps.salsa.tvlauncher.ui.iptv.IptvScreen
import ps.salsa.tvlauncher.ui.iptv.IptvViewModel
import ps.salsa.tvlauncher.ui.settings.SettingsScreen
import ps.salsa.tvlauncher.ui.settings.SettingsViewModel
import ps.salsa.tvlauncher.ui.games.SalsaStoreScreen
import ps.salsa.tvlauncher.ui.games.CustomWebPortalScreen
import ps.salsa.tvlauncher.ui.downloader.MiniDownloaderScreen
import ps.salsa.tvlauncher.ui.theme.SalsaTvTheme
import ps.salsa.tvlauncher.ui.theme.TvMidnightBackground

import android.content.Intent
import android.net.VpnService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import ps.salsa.tvlauncher.util.LocaleHelper
import java.util.concurrent.atomic.AtomicBoolean

enum class LauncherScreen {
    HOME, IPTV, SETTINGS, MINI_DOWNLOADER, SALSA_STORE, CUSTOM_WEB_PORTAL, WEATHER, ECONOMIC, FOOTBALL, NEWS
}

private var hasShownIntroProcessFlag = false
private val hasCheckedAutoUpdateInProcess = AtomicBoolean(false)
private val processAutoUpdateCandidate = MutableStateFlow<ps.salsa.tvlauncher.data.update.AppUpdateInfo?>(null)

internal fun triggerAutoUpdateCheckOncePerProcess(
    app: SalsaTvApp,
    checkUpdates: suspend () -> ps.salsa.tvlauncher.data.update.UpdateCheckResult = {
        ps.salsa.tvlauncher.data.update.AppUpdateManager.checkForUpdates()
    },
    initialDelayMs: Long = 2500L
): kotlinx.coroutines.Job? {
    if (!hasCheckedAutoUpdateInProcess.compareAndSet(false, true)) return null
    return app.applicationScope.launch {
        if (initialDelayMs > 0L) {
            delay(initialDelayMs)
        }
        val shouldAutoCheck = try {
            app.preferences.autoCheckUpdatesFlow.first()
        } catch (_: Exception) {
            true
        }
        if (shouldAutoCheck) {
            when (val res = checkUpdates()) {
                is ps.salsa.tvlauncher.data.update.UpdateCheckResult.UpdateAvailable -> {
                    processAutoUpdateCandidate.value = res.info
                }
                else -> {}
            }
        }
    }
}

internal fun resetAutoUpdateProcessGuardForTest() {
    hasCheckedAutoUpdateInProcess.set(false)
    processAutoUpdateCandidate.value = null
}

internal class SalsaViewModelFactory(
    private val app: SalsaTvApp
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(
                appRepository = app.appRepository,
                iptvRepository = app.iptvRepository,
                preferences = app.preferences
            ) as T
            modelClass.isAssignableFrom(IptvViewModel::class.java) -> IptvViewModel(
                iptvRepository = app.iptvRepository,
                preferences = app.preferences
            ) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(
                appRepository = app.appRepository,
                iptvRepository = app.iptvRepository,
                preferences = app.preferences
            ) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

class MainActivity : ComponentActivity() {

    companion object {
        const val ACTION_SALSA_VOICE_SEARCH = "ps.salsa.tvlauncher.ACTION_SALSA_VOICE_SEARCH"

        @Volatile
        private var activeInstanceRef: java.lang.ref.WeakReference<MainActivity>? = null

        @Volatile
        private var isForegroundResumed: Boolean = false

        fun triggerVoiceSearchIfForeground(): Boolean {
            val activity = activeInstanceRef?.get() ?: return false
            if (!isForegroundResumed || activity.isFinishing || activity.isDestroyed) return false
            activity.runOnUiThread {
                activity.requestVoiceSearch()
            }
            return true
        }
    }

    internal var homeVmRef: HomeViewModel? = null
    internal var isHomeScreenActive: Boolean = true
    internal var isRtlLayout: Boolean = false
    private var shouldKeepScreenOnFlag: Boolean = true
    private var sawVoiceKeyDown: Boolean = false
    private val _onHomePressed = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val onHomePressed: SharedFlow<Unit> = _onHomePressed.asSharedFlow()
    private val _voiceSearchRequestCount = MutableStateFlow(0)
    val voiceSearchRequestCount: StateFlow<Int> = _voiceSearchRequestCount.asStateFlow()
    private val _onUserActivity = MutableSharedFlow<Long>(extraBufferCapacity = 1)
    val onUserActivity: SharedFlow<Long> = _onUserActivity.asSharedFlow()
    private val _onHomeMenuKey = MutableSharedFlow<Int>(extraBufferCapacity = 4)
    val onHomeMenuKey: SharedFlow<Int> = _onHomeMenuKey.asSharedFlow()

    fun requestVoiceSearch() {
        _voiceSearchRequestCount.value = _voiceSearchRequestCount.value + 1
    }

    /**
     * Controls whether Salsa TV keeps the system screen awake to block external/system screensavers:
     * - When internal screensaver is ENABLED (or media is playing): keepAwake = true -> sets FLAG_KEEP_SCREEN_ON
     *   and decorView.keepScreenOn = true so the app acts as continuously active and external screensavers never trigger.
     * - When internal screensaver is DISABLED ("never" / timeoutMinutes == 0) and no media is playing: keepAwake = false -> clears
     *   FLAG_KEEP_SCREEN_ON and decorView.keepScreenOn = false so external/system screensavers have full permission to run.
     */
    fun updateScreenAwakePolicy(keepAwake: Boolean) {
        shouldKeepScreenOnFlag = keepAwake
        val applyPolicy: () -> Unit = {
            try {
                val flags = window.attributes?.flags ?: 0
                val hasKeepOnFlag = (flags and android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0
                if (keepAwake) {
                    if (!hasKeepOnFlag) {
                        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                } else {
                    if (hasKeepOnFlag) {
                        window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.d("MainActivity", "Failed updating FLAG_KEEP_SCREEN_ON", e)
            }
        }
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            applyPolicy()
        } else {
            runOnUiThread(applyPolicy)
        }
    }

    private fun isVoiceOrSearchIntent(intent: Intent?): Boolean {
        val action = intent?.action ?: return false
        return action == ACTION_SALSA_VOICE_SEARCH ||
                action == Intent.ACTION_ASSIST ||
                action == Intent.ACTION_VOICE_COMMAND ||
                action == "android.intent.action.VOICE_ASSIST" ||
                action == Intent.ACTION_SEARCH ||
                action == Intent.ACTION_SEARCH_LONG_PRESS ||
                action == "android.search.action.GLOBAL_SEARCH" ||
                action == "android.speech.action.WEB_SEARCH" ||
                action == "android.speech.action.VOICE_SEARCH_HANDS_FREE"
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        _onUserActivity.tryEmit(System.currentTimeMillis())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        installKeyInterceptionCallback()

        val app = application as SalsaTvApp

        // Read initial screensaver preference immediately so window flags match before first frame
        updateScreenAwakePolicy(true)

        // Defer hiding system bars until decorView is attached so initial wmsSync finishes cleanly
        window.decorView.post {
            if (!isFinishing && !isDestroyed) {
                hideSystemBars(force = true)
            }
        }

        if (isVoiceOrSearchIntent(intent)) {
            requestVoiceSearch()
        }

        // Initialize active profile accent color immediately before first frame to avoid any color flash
        ps.salsa.tvlauncher.ui.theme.setActiveProfileAccentColor(app.preferences.getCachedAccentColorHex())

        // Run auto-update check at most once per process (not per recomposition or config change)
        triggerAutoUpdateCheckOncePerProcess(app)

        setContent {
            val registryOwner = requireNotNull(androidx.activity.compose.LocalActivityResultRegistryOwner.current) {
                "No ActivityResultRegistryOwner was provided"
            }
            val initialLang = remember { app.preferences.getCachedLanguage() }
            val currentLang by app.preferences.languageFlow.collectAsStateWithLifecycle(initialValue = initialLang)
            val initialAccentHex = remember { app.preferences.getCachedAccentColorHex() }
            val activeProfile by app.preferences.activeProfileFlow.collectAsStateWithLifecycle(
                initialValue = ps.salsa.tvlauncher.data.model.UserProfile(
                    id = ps.salsa.tvlauncher.data.local.LauncherPreferences.DEFAULT_PROFILE_ID,
                    name = "Main",
                    accentColorHex = initialAccentHex
                )
            )
            val baseContext = LocalContext.current
            val localizedContext = remember(currentLang, baseContext) {
                LocaleHelper.setLocale(baseContext, currentLang)
            }

            val effectiveLang = remember(currentLang) {
                LocaleHelper.getEffectiveLanguage(currentLang)
            }
            val isRtl = LocaleHelper.isRtlLanguage(currentLang)
            val isArabic = effectiveLang in setOf("ar", "ur", "fa")
            isRtlLayout = isRtl

            LaunchedEffect(currentLang) {
                withFrameNanos { }
                LocaleHelper.applyLocaleToActivity(this@MainActivity, currentLang)
            }

            val useDynamicColor by app.preferences.useDynamicColorFlow.collectAsStateWithLifecycle(initialValue = false)
            CompositionLocalProvider(
                LocalContext provides localizedContext,
                androidx.compose.ui.platform.LocalConfiguration provides localizedContext.resources.configuration,
                androidx.compose.ui.platform.LocalLayoutDirection provides if (isRtl) androidx.compose.ui.unit.LayoutDirection.Rtl else androidx.compose.ui.unit.LayoutDirection.Ltr,
                androidx.activity.compose.LocalActivityResultRegistryOwner provides registryOwner
            ) {
                SalsaTvTheme(
                    isArabic = isArabic,
                    isKidsProfile = activeProfile.isKidsProfile,
                    useDynamicColor = useDynamicColor,
                    accentColorHex = activeProfile.accentColorHex
                ) {
                    var isLauncherContentMounted by remember { mutableStateOf(hasShownIntroProcessFlag) }
                    var showStartupSplash by remember { mutableStateOf(!hasShownIntroProcessFlag) }

                    LaunchedEffect(Unit) {
                        if (!isLauncherContentMounted) {
                            // Let the initial WMS SurfaceSyncGroup complete on the lightweight splash frame first
                            androidx.compose.runtime.withFrameNanos { }
                            androidx.compose.runtime.withFrameNanos { }
                            isLauncherContentMounted = true
                        }
                        if (showStartupSplash) {
                            delay(950L)
                            hasShownIntroProcessFlag = true
                            showStartupSplash = false
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = androidx.compose.ui.graphics.Color.Transparent
                    ) {
                        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
                            if (isLauncherContentMounted) {
                                var didSetBlackWindowBg by remember { mutableStateOf(false) }
                                LauncherNavigation(
                                    app = app,
                                    activityViewModelStoreOwner = this@MainActivity,
                                    onHomePressed = onHomePressed,
                                    voiceSearchRequestCount = voiceSearchRequestCount,
                                    onUserActivity = onUserActivity,
                                    onHomeMenuKey = onHomeMenuKey,
                                    onHomeScreenActiveChanged = { active ->
                                        isHomeScreenActive = active
                                    },
                                    onHomeViewModelCreated = { vm ->
                                        homeVmRef = vm
                                    },
                                    onUpdateScreenAwakePolicy = { keepAwake ->
                                        updateScreenAwakePolicy(keepAwake)
                                    },
                                    onResetWindowBackgroundBlack = {
                                        if (!didSetBlackWindowBg) {
                                            didSetBlackWindowBg = true
                                            try {
                                                window.setBackgroundDrawable(
                                                    android.graphics.Color.BLACK.toDrawable()
                                                )
                                            } catch (e: Exception) {
                                                android.util.Log.d("MainActivity", "Failed setting black window background", e)
                                            }
                                        }
                                    },
                                    appLanguage = effectiveLang
                                )
                            }

                            androidx.compose.animation.AnimatedVisibility(
                                visible = showStartupSplash,
                                enter = androidx.compose.animation.EnterTransition.None,
                                exit = fadeOut(animationSpec = androidx.compose.animation.core.tween(320)),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                StartupBlueSplashScreen()
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        activeInstanceRef = java.lang.ref.WeakReference(this)
        isForegroundResumed = true
        updateScreenAwakePolicy(shouldKeepScreenOnFlag)
    }

    override fun onPause() {
        isForegroundResumed = false
        super.onPause()
    }

    override fun onDestroy() {
        isForegroundResumed = false
        homeVmRef = null
        if (activeInstanceRef?.get() === this) {
            activeInstanceRef = null
        }
        super.onDestroy()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            window.decorView.post {
                if (!isFinishing && !isDestroyed) {
                    hideSystemBars(force = false)
                    updateScreenAwakePolicy(shouldKeepScreenOnFlag)
                }
            }
        }
    }

    private fun hideSystemBars(force: Boolean = false) {
        try {
            if (!force) {
                val rootInsets = androidx.core.view.ViewCompat.getRootWindowInsets(window.decorView)
                if (rootInsets != null && !rootInsets.isVisible(WindowInsetsCompat.Type.systemBars())) {
                    return
                }
            }
            val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
            windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
        } catch (e: Exception) {
            android.util.Log.d("MainActivity", "Failed hiding system bars", e)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (isVoiceOrSearchIntent(intent)) {
            requestVoiceSearch()
        } else {
            // When user presses remote Home button and launcher is re-invoked, return to Home screen
            _onHomePressed.tryEmit(Unit)
        }
    }

    override fun onSearchRequested(): Boolean {
        requestVoiceSearch()
        return true
    }

    override fun onSearchRequested(searchEvent: android.view.SearchEvent?): Boolean {
        requestVoiceSearch()
        return true
    }

    /**
     * Wraps Window.Callback so TV Remote D-pad reorder keys and Voice Search / Assist buttons
     * are intercepted before Compose focus traversal without overriding ComponentActivity.dispatchKeyEvent
     * (@RestrictTo) or intercepting KEYCODE_BACK (handled by OnBackPressedDispatcher / BackHandler).
     */
    private fun installKeyInterceptionCallback() {
        val baseCallback = window.callback ?: return
        window.callback = object : android.view.Window.Callback by baseCallback {
            override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                if (handleInterceptedKeyEvent(event)) {
                    return true
                }
                return baseCallback.dispatchKeyEvent(event)
            }
        }
    }

    private fun handleInterceptedKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            _onUserActivity.tryEmit(System.currentTimeMillis())
        }

        if (event.keyCode == KeyEvent.KEYCODE_VOICE_ASSIST ||
            event.keyCode == KeyEvent.KEYCODE_SEARCH ||
            event.keyCode == KeyEvent.KEYCODE_ASSIST
        ) {
            when (event.action) {
                KeyEvent.ACTION_DOWN -> {
                    if (event.repeatCount == 0) {
                        sawVoiceKeyDown = true
                        requestVoiceSearch()
                    }
                }
                KeyEvent.ACTION_UP -> {
                    val hadDown = sawVoiceKeyDown
                    sawVoiceKeyDown = false
                    if (!hadDown && !event.isCanceled) {
                        requestVoiceSearch()
                    }
                }
            }
            return true
        }

        if (isHomeScreenActive && ps.salsa.tvlauncher.ui.common.isRemoteMenuKey(event.keyCode)) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                _onHomeMenuKey.tryEmit(event.keyCode)
            }
            return true
        }

        val vm = homeVmRef ?: return false
        val appState = vm.reorderState.value
        val channelState = vm.channelReorderState.value

        if (isHomeScreenActive && (appState != null || channelState != null)) {
            val keyCode = event.keyCode
            if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
                keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ||
                keyCode == KeyEvent.KEYCODE_DPAD_UP ||
                keyCode == KeyEvent.KEYCODE_DPAD_DOWN ||
                keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
                keyCode == KeyEvent.KEYCODE_ENTER ||
                keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER
            ) {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    val isRtl = isRtlLayout
                    when (keyCode) {
                        KeyEvent.KEYCODE_DPAD_LEFT -> {
                            if (isRtl) {
                                if (appState != null) vm.moveAppRight() else vm.moveChannelRight()
                            } else {
                                if (appState != null) vm.moveAppLeft() else vm.moveChannelLeft()
                            }
                        }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            if (isRtl) {
                                if (appState != null) vm.moveAppLeft() else vm.moveChannelLeft()
                            } else {
                                if (appState != null) vm.moveAppRight() else vm.moveChannelRight()
                            }
                        }
                        KeyEvent.KEYCODE_DPAD_UP -> {
                            if (appState != null) vm.moveAppUp()
                        }
                        KeyEvent.KEYCODE_DPAD_DOWN -> {
                            if (appState != null) vm.moveAppDown()
                        }
                        KeyEvent.KEYCODE_DPAD_CENTER,
                        KeyEvent.KEYCODE_ENTER,
                        KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                            if (appState != null) vm.confirmReorder() else vm.confirmChannelReorder()
                        }
                    }
                }
                return true
            }
        }
        return false
    }
}

@Composable
fun LauncherNavigation(
    app: SalsaTvApp,
    activityViewModelStoreOwner: ViewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current) {
        "No ViewModelStoreOwner was provided"
    },
    onHomePressed: SharedFlow<Unit>,
    voiceSearchRequestCount: StateFlow<Int>,
    onUserActivity: SharedFlow<Long>,
    onHomeMenuKey: SharedFlow<Int>,
    onHomeScreenActiveChanged: (Boolean) -> Unit = {},
    onHomeViewModelCreated: (HomeViewModel) -> Unit,
    onUpdateScreenAwakePolicy: (Boolean) -> Unit = {},
    onResetWindowBackgroundBlack: () -> Unit = {},
    appLanguage: String = "en"
) {
    var currentScreen by rememberSaveable { mutableStateOf(LauncherScreen.HOME) }
    LaunchedEffect(currentScreen) {
        onHomeScreenActiveChanged(currentScreen == LauncherScreen.HOME)
    }
    var settingsInitialSection by rememberSaveable { mutableStateOf(ps.salsa.tvlauncher.ui.settings.SettingsSection.SYSTEM) }
    var settingsReturnScreen by rememberSaveable { mutableStateOf(LauncherScreen.HOME) }
    var selectedChannelIdToPlay by rememberSaveable { mutableStateOf<Long?>(null) }
    var isKidsRestrictedIptvSession by rememberSaveable { mutableStateOf(false) }
    var voiceSearchTriggerTick by remember { mutableStateOf(0) }
    var consumedVoiceSearchTick by remember { mutableStateOf(0) }
    var liveUiSettingsTriggerTick by remember { mutableStateOf(0) }
    var consumedLiveUiSettingsTick by remember { mutableStateOf(0) }
    var pendingUpdateInfo by remember { mutableStateOf<ps.salsa.tvlauncher.data.update.AppUpdateInfo?>(null) }
    var dismissedUpdateVersion by rememberSaveable { mutableStateOf<Int?>(null) }
    var activeBookmarkTitle by rememberSaveable { mutableStateOf("") }
    var activeBookmarkUrl by rememberSaveable { mutableStateOf("") }
    var storeWebDownloadUrl by rememberSaveable { mutableStateOf<String?>(null) }

    // ViewModels scoped to the Activity so onCleared() cancels stateIn collectors on destroy
    val viewModelFactory = remember(app) { SalsaViewModelFactory(app) }
    val homeViewModel: HomeViewModel = viewModel(
        viewModelStoreOwner = activityViewModelStoreOwner,
        factory = viewModelFactory
    )
    val iptvViewModel: IptvViewModel = viewModel(
        viewModelStoreOwner = activityViewModelStoreOwner,
        factory = viewModelFactory
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        viewModelStoreOwner = activityViewModelStoreOwner,
        factory = viewModelFactory
    )

    val context = LocalContext.current
    val audioManager = remember(context) {
        context.getSystemService(android.content.Context.AUDIO_SERVICE) as? android.media.AudioManager
    }

    val currentPlayingChannel by iptvViewModel.currentPlayingChannel.collectAsStateWithLifecycle()
    val miniPlayerChannel by iptvViewModel.miniPlayerChannel.collectAsStateWithLifecycle()
    val nightComfortMode by app.preferences.nightComfortModeFlow.collectAsStateWithLifecycle(initialValue = "off")
    val screensaverTimeout by homeViewModel.screensaverTimeout.collectAsStateWithLifecycle()
    val screensaverMode by homeViewModel.screensaverMode.collectAsStateWithLifecycle()
    val screensaverClockTheme by homeViewModel.screensaverClockTheme.collectAsStateWithLifecycle()
    val screensaverWallpaper by homeViewModel.screensaverWallpaper.collectAsStateWithLifecycle()
    val screensaverVideo by homeViewModel.screensaverVideo.collectAsStateWithLifecycle()
    val isClock24h by homeViewModel.isClock24h.collectAsStateWithLifecycle()
    val auroraColors by homeViewModel.auroraColors.collectAsStateWithLifecycle()
    val wallpaperMode by homeViewModel.wallpaperMode.collectAsStateWithLifecycle()
    val customWallpaperUrl by homeViewModel.customWallpaperUrl.collectAsStateWithLifecycle()
    val wallpaperVisibility by homeViewModel.wallpaperVisibility.collectAsStateWithLifecycle()

    val isYouTubeWebPortalActive = currentScreen == LauncherScreen.CUSTOM_WEB_PORTAL &&
            ps.salsa.tvlauncher.ui.common.WebPortalDownloadManager.isYoutubeHost(activeBookmarkUrl)
    val isPlaybackActive = isYouTubeWebPortalActive ||
            (currentPlayingChannel != null) ||
            (miniPlayerChannel != null)

    val lastGlobalInteractionTime = remember { java.util.concurrent.atomic.AtomicLong(System.currentTimeMillis()) }
    var showGlobalAmbientMode by remember { mutableStateOf(false) }

    LaunchedEffect(onUserActivity) {
        onUserActivity.collect { ts ->
            lastGlobalInteractionTime.set(ts)
        }
    }

    LaunchedEffect(isPlaybackActive) {
        if (isPlaybackActive) {
            onResetWindowBackgroundBlack()
        }
    }

    LaunchedEffect(currentScreen, isPlaybackActive) {
        lastGlobalInteractionTime.set(System.currentTimeMillis())
        if (isPlaybackActive && showGlobalAmbientMode) {
            showGlobalAmbientMode = false
        }
    }

    val timeoutMinutes = remember(screensaverTimeout) {
        if (screensaverTimeout == "never") 0 else (screensaverTimeout.toIntOrNull() ?: 10)
    }

    // If internal screensaver is ENABLED (timeoutMinutes > 0), keep window awake at all times so external/system screensavers NEVER run.
    // If internal screensaver is DISABLED ("never" / timeoutMinutes == 0), allow external/system screensavers to run (unless video playback is active).
    val keepWindowAwakeForScreensaver = (screensaverTimeout != "never" && timeoutMinutes > 0) || isPlaybackActive
    LaunchedEffect(keepWindowAwakeForScreensaver) {
        onUpdateScreenAwakePolicy(keepWindowAwakeForScreensaver)
    }

    // Global inactivity timer for non-Home screens (paused whenever YouTube is running, IPTV is playing, or any media/video is active)
    LaunchedEffect(screensaverTimeout, timeoutMinutes, currentScreen, isPlaybackActive, showGlobalAmbientMode) {
        if (screensaverTimeout == "never" || timeoutMinutes <= 0) {
            showGlobalAmbientMode = false
        } else if (currentScreen != LauncherScreen.HOME && !showGlobalAmbientMode) {
            while (true) {
                delay(4000)
                val anyMediaPlaying = isPlaybackActive || (audioManager?.isMusicActive == true)
                if (anyMediaPlaying) {
                    lastGlobalInteractionTime.set(System.currentTimeMillis())
                } else {
                    val elapsed = System.currentTimeMillis() - lastGlobalInteractionTime.get()
                    val limitMs = timeoutMinutes * 60 * 1000L
                    if (elapsed >= limitMs && !showGlobalAmbientMode) {
                        showGlobalAmbientMode = true
                    }
                }
            }
        } else if (currentScreen == LauncherScreen.HOME || isPlaybackActive) {
            showGlobalAmbientMode = false
        }
    }

    LaunchedEffect(homeViewModel) {
        onHomeViewModelCreated(homeViewModel)
    }

    val activeProfile by homeViewModel.activeProfile.collectAsStateWithLifecycle()
    val activeHiddenSections by homeViewModel.hiddenHomeSections.collectAsStateWithLifecycle()
    val activeLockedSections by homeViewModel.lockedHomeSections.collectAsStateWithLifecycle()
    val activeProfileLanguage by app.preferences.languageFlow.collectAsStateWithLifecycle(initialValue = app.preferences.getCachedLanguage())
    LaunchedEffect(activeProfile.id) {
        ps.salsa.tvlauncher.data.weather.WeatherRepository.onActiveProfileChanged(
            context = context,
            appLanguage = activeProfileLanguage
        )
    }
    val activeDnsState by app.preferences.activeProfileDnsStateFlow.collectAsStateWithLifecycle(
        initialValue = ps.salsa.tvlauncher.data.local.LauncherPreferences.ActiveProfileDnsState(
            profileId = activeProfile.id,
            isKidsProfile = activeProfile.isKidsProfile,
            dnsBlockerMode = "off"
        )
    )
    var promptedVpnConsentProfileId by remember { mutableStateOf<String?>(null) }

    val vpnConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        val vpnIntent = VpnService.prepare(app)
        if (vpnIntent == null) {
            val modeToStart = if (activeDnsState.isKidsProfile) "family" else activeDnsState.dnsBlockerMode
            if (modeToStart != "off") {
                ps.salsa.tvlauncher.service.DnsBlockerService.startWithMode(app, modeToStart)
            } else {
                ps.salsa.tvlauncher.service.DnsBlockerService.stopImmediately(app)
            }
        }
    }

    // Automatically synchronize DNS Protection strictly per active profile (never leaking Family mode into non-Kids profiles)
    LaunchedEffect(activeDnsState.profileId, activeDnsState.isKidsProfile, activeDnsState.dnsBlockerMode) {
        val state = activeDnsState
        if (state.isKidsProfile && state.dnsBlockerMode != "family") {
            app.preferences.setDnsBlockerModeForProfile(state.profileId, "family")
        }
        val effectiveMode = if (state.isKidsProfile) "family" else state.dnsBlockerMode
        if (effectiveMode == "off") {
            ps.salsa.tvlauncher.service.DnsBlockerService.stopImmediately(app)
        } else {
            delay(300L)
            val vpnIntent = VpnService.prepare(app)
            if (vpnIntent == null) {
                ps.salsa.tvlauncher.service.DnsBlockerService.startWithMode(app, effectiveMode)
            } else if (state.isKidsProfile && promptedVpnConsentProfileId != state.profileId) {
                promptedVpnConsentProfileId = state.profileId
                try {
                    vpnConsentLauncher.launch(vpnIntent)
                } catch (e: Exception) {
                    android.util.Log.w("MainActivity", "Failed launching VPN consent dialog", e)
                }
            }
        }
    }

    // Consume once-per-process auto-update check result without re-running checkForUpdates on recomposition/config change
    val autoUpdateCandidate by processAutoUpdateCandidate.collectAsStateWithLifecycle()
    LaunchedEffect(autoUpdateCandidate, dismissedUpdateVersion) {
        val candidate = autoUpdateCandidate ?: return@LaunchedEffect
        if (candidate.mandatory || dismissedUpdateVersion != candidate.versionCode) {
            pendingUpdateInfo = candidate
        }
    }

    // Remote Home button press handler: returns back to Launcher Home instantly
    LaunchedEffect(Unit) {
        onHomePressed.collect {
            iptvViewModel.closePlayer()
            currentScreen = LauncherScreen.HOME
            selectedChannelIdToPlay = null
            isKidsRestrictedIptvSession = false
        }
    }

    // Remote Voice / Google Assistant button handler: dismisses screensaver/players, returns to Home, and opens Voice Search
    val latestVoiceRequest by voiceSearchRequestCount.collectAsStateWithLifecycle()
    var lastHandledVoiceRequest by remember { mutableStateOf(0) }
    LaunchedEffect(latestVoiceRequest) {
        if (latestVoiceRequest > lastHandledVoiceRequest) {
            lastHandledVoiceRequest = latestVoiceRequest
            showGlobalAmbientMode = false
            lastGlobalInteractionTime.set(System.currentTimeMillis())
            iptvViewModel.closePlayer()
            currentScreen = LauncherScreen.HOME
            selectedChannelIdToPlay = null
            isKidsRestrictedIptvSession = false
            voiceSearchTriggerTick++
        }
    }

    // Critical Requirement: Back button must NEVER exit launcher from Home screen to OS
    BackHandler(enabled = true) {
        if (currentScreen != LauncherScreen.HOME) {
            iptvViewModel.closePlayer()
            currentScreen = LauncherScreen.HOME
            selectedChannelIdToPlay = null
            isKidsRestrictedIptvSession = false
        }
        // When currentScreen == HOME, BackHandler is active and consumes the back press so launcher NEVER exits to OS!
    }

    // When a channel is launched from Home (favorite click or numeric zap), open matching category and auto-play
    LaunchedEffect(selectedChannelIdToPlay, currentScreen) {
        val channelId = selectedChannelIdToPlay
        if (currentScreen == LauncherScreen.IPTV && channelId != null) {
            val favChannels = app.iptvRepository.favoriteChannelsFlow.first()
            val favTarget = favChannels.firstOrNull { it.id == channelId }
            if (favTarget != null) {
                iptvViewModel.selectCategory("Favorites")
                delay(80)
                iptvViewModel.playChannel(favTarget)
            } else if (isKidsRestrictedIptvSession) {
                // Kids restricted playback only permits approved favorite channels
                isKidsRestrictedIptvSession = false
                currentScreen = LauncherScreen.HOME
            } else {
                val allChannels = app.iptvRepository.getChannelsByCategory("All").first()
                val allTarget = allChannels.firstOrNull { it.id == channelId }
                if (allTarget != null) {
                    iptvViewModel.selectCategory("All")
                    delay(80)
                    iptvViewModel.playChannel(allTarget)
                }
            }
            selectedChannelIdToPlay = null
        }
    }

    val hideMainUiForVideoScreensaver =
        showGlobalAmbientMode && !isPlaybackActive && screensaverMode == "video_stream"

    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
        if (!hideMainUiForVideoScreensaver) {
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                val enter = when (targetState) {
                    LauncherScreen.MINI_DOWNLOADER,
                    LauncherScreen.CUSTOM_WEB_PORTAL -> EnterTransition.None
                    else -> fadeIn()
                }
                val exit = when {
                    targetState == LauncherScreen.MINI_DOWNLOADER ||
                        targetState == LauncherScreen.CUSTOM_WEB_PORTAL -> androidx.compose.animation.ExitTransition.None
                    initialState == LauncherScreen.IPTV ||
                        initialState == LauncherScreen.SALSA_STORE ||
                        initialState == LauncherScreen.MINI_DOWNLOADER ||
                        initialState == LauncherScreen.CUSTOM_WEB_PORTAL -> androidx.compose.animation.ExitTransition.None
                    else -> fadeOut()
                }
                enter togetherWith exit
            },
            label = "launcher_screen_transition"
        ) { screen ->
            when (screen) {
                LauncherScreen.HOME -> {
                    HomeScreen(
                        viewModel = homeViewModel,
                        voiceSearchTriggerTick = voiceSearchTriggerTick,
                        consumedVoiceSearchTick = consumedVoiceSearchTick,
                        onVoiceSearchConsumed = {
                            consumedVoiceSearchTick = voiceSearchTriggerTick
                        },
                        liveUiSettingsTriggerTick = liveUiSettingsTriggerTick,
                        consumedLiveUiSettingsTick = consumedLiveUiSettingsTick,
                        onLiveUiSettingsConsumed = {
                            consumedLiveUiSettingsTick = liveUiSettingsTriggerTick
                        },
                        userActivityFlow = onUserActivity,
                        homeMenuKeyEvents = onHomeMenuKey,
                        isPlaybackActive = isPlaybackActive,
                        onOpenIptv = { channelId ->
                            isKidsRestrictedIptvSession = activeProfile.isKidsProfile && channelId != null
                            selectedChannelIdToPlay = channelId
                            currentScreen = LauncherScreen.IPTV
                        },
                        onOpenSalsaStore = {
                            storeWebDownloadUrl = null
                            currentScreen = LauncherScreen.SALSA_STORE
                        },
                        onOpenMiniDownloader = {
                            storeWebDownloadUrl = null
                            currentScreen = LauncherScreen.MINI_DOWNLOADER
                        },
                        onOpenWebBookmark = { title, url ->
                            activeBookmarkTitle = title
                            activeBookmarkUrl = url
                            currentScreen = LauncherScreen.CUSTOM_WEB_PORTAL
                        },
                        onOpenWeather = {
                            currentScreen = LauncherScreen.WEATHER
                        },
                        onOpenEconomic = {
                            currentScreen = LauncherScreen.ECONOMIC
                        },
                        onOpenFootball = {
                            currentScreen = LauncherScreen.FOOTBALL
                        },
                        onOpenNews = {
                            currentScreen = LauncherScreen.NEWS
                        },
                        onOpenSettings = {
                            settingsInitialSection = ps.salsa.tvlauncher.ui.settings.SettingsSection.SYSTEM
                            settingsReturnScreen = LauncherScreen.HOME
                            currentScreen = LauncherScreen.SETTINGS
                        }
                    )
                }

                LauncherScreen.IPTV -> {
                    IptvScreen(
                        viewModel = iptvViewModel,
                        auroraColors = auroraColors,
                        wallpaperMode = wallpaperMode,
                        customWallpaperUrl = customWallpaperUrl,
                        wallpaperVisibility = wallpaperVisibility,
                        isKidsRestrictedMode = isKidsRestrictedIptvSession,
                        isSettingsHidden = activeHiddenSections.contains("settings"),
                        isSettingsLocked = !activeHiddenSections.contains("settings") && activeLockedSections.contains("settings"),
                        onOpenSettings = {
                            settingsInitialSection = ps.salsa.tvlauncher.ui.settings.SettingsSection.IPTV
                            settingsReturnScreen = LauncherScreen.IPTV
                            currentScreen = LauncherScreen.SETTINGS
                        },
                        onBackToHome = {
                            iptvViewModel.closePlayer()
                            currentScreen = LauncherScreen.HOME
                            selectedChannelIdToPlay = null
                            isKidsRestrictedIptvSession = false
                        }
                    )
                }

                LauncherScreen.SALSA_STORE -> {
                    SalsaStoreScreen(
                        onBackToHome = {
                            storeWebDownloadUrl = null
                            currentScreen = LauncherScreen.HOME
                        },
                        onOpenDownloadWebPage = { webUrl ->
                            storeWebDownloadUrl = webUrl
                            currentScreen = LauncherScreen.MINI_DOWNLOADER
                        },
                        appLanguage = appLanguage,
                        auroraColors = auroraColors,
                        wallpaperMode = wallpaperMode,
                        customWallpaperUrl = customWallpaperUrl,
                        wallpaperVisibility = wallpaperVisibility
                    )
                }

                LauncherScreen.MINI_DOWNLOADER -> {
                    MiniDownloaderScreen(
                        initialUrl = storeWebDownloadUrl,
                        onBackToHome = {
                            if (storeWebDownloadUrl != null) {
                                storeWebDownloadUrl = null
                                currentScreen = LauncherScreen.SALSA_STORE
                            } else {
                                currentScreen = LauncherScreen.HOME
                            }
                        }
                    )
                }

                LauncherScreen.CUSTOM_WEB_PORTAL -> {
                    CustomWebPortalScreen(
                        title = activeBookmarkTitle,
                        url = activeBookmarkUrl,
                        onBackToHome = {
                            currentScreen = LauncherScreen.HOME
                        }
                    )
                }

                LauncherScreen.SETTINGS -> {
                    SettingsScreen(
                        viewModel = settingsViewModel,
                        initialSection = settingsInitialSection,
                        onUpdateAvailable = { updateInfo ->
                            pendingUpdateInfo = updateInfo
                        },
                        onOpenLiveUiSettings = {
                            liveUiSettingsTriggerTick++
                            currentScreen = LauncherScreen.HOME
                        },
                        onBackToHome = {
                            currentScreen = settingsReturnScreen
                        }
                    )
                }

                LauncherScreen.WEATHER -> {
                    ps.salsa.tvlauncher.ui.weather.WeatherScreen(
                        is24hFormat = isClock24h,
                        appLanguage = appLanguage,
                        onBackToHome = {
                            currentScreen = LauncherScreen.HOME
                        }
                    )
                }

                LauncherScreen.ECONOMIC -> {
                    ps.salsa.tvlauncher.ui.economic.EconomicScreen(
                        is24hFormat = isClock24h,
                        appLanguage = appLanguage,
                        onBackToHome = {
                            currentScreen = LauncherScreen.HOME
                        }
                    )
                }

                LauncherScreen.FOOTBALL -> {
                    ps.salsa.tvlauncher.ui.football.FootballScreen(
                        is24hFormat = isClock24h,
                        appLanguage = appLanguage,
                        onBackToHome = {
                            currentScreen = LauncherScreen.HOME
                        }
                    )
                }

                LauncherScreen.NEWS -> {
                    ps.salsa.tvlauncher.ui.news.NewsScreen(
                        is24hFormat = isClock24h,
                        appLanguage = appLanguage,
                        onBackToHome = {
                            currentScreen = LauncherScreen.HOME
                        }
                    )
                }
            }
        }

        val activeMiniChannel = miniPlayerChannel
        if (activeMiniChannel != null && currentScreen != LauncherScreen.IPTV) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp)
            ) {
                ps.salsa.tvlauncher.ui.iptv.IptvMiniPlayerOverlay(
                    channel = activeMiniChannel,
                    onExpand = {
                        iptvViewModel.expandMiniPlayer()
                        currentScreen = LauncherScreen.IPTV
                    },
                    onNextChannel = {
                        iptvViewModel.nextMiniPlayerChannel()
                    },
                    onClose = {
                        iptvViewModel.closeMiniPlayer()
                    }
                )
            }
        }

        pendingUpdateInfo?.let { updateInfo ->
            ps.salsa.tvlauncher.ui.common.AppUpdateDialog(
                updateInfo = updateInfo,
                onDismiss = {
                    dismissedUpdateVersion = updateInfo.versionCode
                    pendingUpdateInfo = null
                    if (processAutoUpdateCandidate.value?.versionCode == updateInfo.versionCode) {
                        processAutoUpdateCandidate.value = null
                    }
                }
            )
        }

        }

        androidx.compose.animation.AnimatedVisibility(
            visible = showGlobalAmbientMode && !isPlaybackActive,
            enter = if (screensaverMode == "video_stream") androidx.compose.animation.EnterTransition.None else fadeIn(),
            exit = if (screensaverMode == "video_stream") androidx.compose.animation.ExitTransition.None else fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            ps.salsa.tvlauncher.ui.home.AmbientScreensaverOverlay(
                is24hFormat = isClock24h,
                auroraColors = auroraColors,
                screensaverMode = screensaverMode,
                screensaverClockTheme = screensaverClockTheme,
                screensaverVideoId = screensaverVideo,
                wallpaperMode = if (screensaverWallpaper == "current") wallpaperMode else "custom",
                customWallpaperUrl = if (screensaverWallpaper == "current") customWallpaperUrl else screensaverWallpaper,
                isKidsProfile = activeProfile.isKidsProfile,
                activeKidsThemeId = activeProfile.kidsThemeId,
                activeKidsWallpaperUri = activeProfile.kidsWallpaperUri,
                onDismiss = {
                    lastGlobalInteractionTime.set(System.currentTimeMillis())
                    showGlobalAmbientMode = false
                }
            )
        }

        // Night Eye-Comfort Warm Dim Filter ("always" or "auto" 22:00 - 06:00)
        var currentHour by remember {
            mutableStateOf(java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY))
        }
        LaunchedEffect(nightComfortMode) {
            if (nightComfortMode == "auto") {
                while (true) {
                    currentHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                    delay(60_000L)
                }
            }
        }
        val isNightDimActive = when (nightComfortMode) {
            "always" -> true
            "auto" -> currentHour >= 22 || currentHour < 6
            else -> false
        }
        if (isNightDimActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x381A0D00))
            )
        }
    }
}

@Composable
private fun StartupBlueSplashScreen(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0B0E2A),
                        Color(0xFF05071E),
                        Color(0xFF030414)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.tv_banner),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = "v${BuildConfig.VERSION_NAME}",
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 1.2.sp,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp)
                    .testTag("splash_version_text")
            )
        }
    }
}
