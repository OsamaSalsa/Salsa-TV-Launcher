package ps.salsa.tvlauncher.ui.home

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.graphics.drawable.Drawable
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ps.salsa.tvlauncher.ui.common.BookmarkTileImage
import ps.salsa.tvlauncher.util.FilePermissionHelper
import ps.salsa.tvlauncher.util.KidsDoubleTapToastPill
import ps.salsa.tvlauncher.util.KidsModeDoubleTapGuard
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.model.AppItem
import ps.salsa.tvlauncher.data.model.AppSection
import ps.salsa.tvlauncher.data.model.IptvChannel
import ps.salsa.tvlauncher.ui.common.DynamicBackground
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.common.TvActionButton
import ps.salsa.tvlauncher.ui.common.TvTopBar
import ps.salsa.tvlauncher.ui.common.GlassSheenOverlay
import ps.salsa.tvlauncher.ui.common.drawableToBitmapSafe
import ps.salsa.tvlauncher.ui.theme.TvAccentBlue
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvDeepBlue
import ps.salsa.tvlauncher.ui.theme.TvMidnightBackground
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    voiceSearchTriggerTick: Int = 0,
    consumedVoiceSearchTick: Int = 0,
    onVoiceSearchConsumed: () -> Unit = {},
    liveUiSettingsTriggerTick: Int = 0,
    consumedLiveUiSettingsTick: Int = 0,
    onLiveUiSettingsConsumed: () -> Unit = {},
    userActivityFlow: kotlinx.coroutines.flow.SharedFlow<Long>? = null,
    homeMenuKeyEvents: kotlinx.coroutines.flow.SharedFlow<Int>? = null,
    isPlaybackActive: Boolean = false,
    onOpenIptv: (channelId: Long?) -> Unit,
    onOpenSalsaStore: () -> Unit,
    onOpenMiniDownloader: () -> Unit,
    onOpenWebBookmark: (title: String, url: String) -> Unit = { _, _ -> },
    onOpenWeather: () -> Unit = {},
    onOpenEconomic: () -> Unit = {},
    onOpenFootball: () -> Unit = {},
    onOpenNews: () -> Unit = {},
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
    }
    val isRtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val favoriteChannels by viewModel.favoriteChannels.collectAsStateWithLifecycle()
    val allChannels by viewModel.allChannels.collectAsStateWithLifecycle()
    val isDynamicBg by viewModel.isDynamicBgEnabled.collectAsStateWithLifecycle()
    val wallpaperMode by viewModel.wallpaperMode.collectAsStateWithLifecycle()
    val customWallpaperUrl by viewModel.customWallpaperUrl.collectAsStateWithLifecycle()
    val wallpaperVisibility by viewModel.wallpaperVisibility.collectAsStateWithLifecycle()
    val headerControlMode by viewModel.headerControlMode.collectAsStateWithLifecycle()
    val isClock24h by viewModel.isClock24h.collectAsStateWithLifecycle()
    val isClockSecondsEnabled by viewModel.isClockSecondsEnabled.collectAsStateWithLifecycle()
    val clockSize by viewModel.clockSize.collectAsStateWithLifecycle()
    val dateFormatStyle by viewModel.dateFormatStyle.collectAsStateWithLifecycle()
    val greetingMode by viewModel.greetingMode.collectAsStateWithLifecycle()
    val customGreetingText by viewModel.customGreetingText.collectAsStateWithLifecycle()
    val appsPerRow by viewModel.appsPerRow.collectAsStateWithLifecycle()
    val appsTopOffset by viewModel.appsTopOffset.collectAsStateWithLifecycle()
    val glassOpacity by viewModel.glassOpacity.collectAsStateWithLifecycle()
    val selectedAppForMenu by viewModel.selectedAppForMenu.collectAsStateWithLifecycle()
    val reorderState by viewModel.reorderState.collectAsStateWithLifecycle()
    val editingMode by viewModel.editingMode.collectAsStateWithLifecycle()
    val showLauncherPrompt by viewModel.showDefaultLauncherPrompt.collectAsStateWithLifecycle()
    val channelReorderState by viewModel.channelReorderState.collectAsStateWithLifecycle()
    val selectedChannelForMenu by viewModel.selectedChannelForMenu.collectAsStateWithLifecycle()
    val appLockPin by viewModel.appLockPin.collectAsStateWithLifecycle()
    val masterAppLockPin by viewModel.masterAppLockPin.collectAsStateWithLifecycle()
    val screensaverTimeout by viewModel.screensaverTimeout.collectAsStateWithLifecycle()
    val screensaverMode by viewModel.screensaverMode.collectAsStateWithLifecycle()
    val screensaverClockTheme by viewModel.screensaverClockTheme.collectAsStateWithLifecycle()
    val screensaverWallpaper by viewModel.screensaverWallpaper.collectAsStateWithLifecycle()
    val screensaverVideo by viewModel.screensaverVideo.collectAsStateWithLifecycle()
    val showRecentApps by viewModel.showRecentApps.collectAsStateWithLifecycle()
    val recentApps by viewModel.recentApps.collectAsStateWithLifecycle()
    val appFocusRestoreRequest by viewModel.appFocusRestoreRequest.collectAsStateWithLifecycle()
    val channelFocusRestoreRequest by viewModel.channelFocusRestoreRequest.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val hiddenHomeSections by viewModel.hiddenHomeSections.collectAsStateWithLifecycle()
    val lockedHomeSections by viewModel.lockedHomeSections.collectAsStateWithLifecycle()

    var showProfileSwitcher by rememberSaveable { mutableStateOf(false) }
    var profileSwitcherPreVerifiedProfileId by rememberSaveable { mutableStateOf<String?>(null) }
    var showKidsSettingsPinPrompt by remember { mutableStateOf(false) }
    var pendingKidsPinAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pendingPermissionPinRequest by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var pendingLockedIptvChannelId by remember { mutableStateOf<Long?>(null) }
    var showLockedIptvPinPrompt by remember { mutableStateOf(false) }
    var showUniversalSearch by rememberSaveable { mutableStateOf(false) }
    var autoStartVoiceInSearch by rememberSaveable { mutableStateOf(false) }
    var localVoiceTick by rememberSaveable { mutableStateOf(0) }
    var showControlCenter by rememberSaveable { mutableStateOf(false) }
    var showLiveUiSettings by rememberSaveable { mutableStateOf(false) }
    var showAmbientMode by rememberSaveable { mutableStateOf(false) }
    var pendingLockedAppForLaunch by remember { mutableStateOf<AppItem?>(null) }
    var pendingLockedAppForToggle by remember { mutableStateOf<AppItem?>(null) }
    var pendingResumeAppRestore by remember { mutableStateOf<Pair<String, String?>?>(null) }
    var numericZapBuffer by remember { mutableStateOf("") }
    var numericZapTick by remember { mutableLongStateOf(0L) }
    var homeZapToast by remember { mutableStateOf<String?>(null) }
    var lastKidsGuardTap by remember { mutableStateOf("" to 0L) }
    var kidsDoubleTapHintTick by remember { mutableIntStateOf(0) }
    var kidsDoubleTapHintVisible by remember { mutableStateOf(false) }
    val lastInteractionTime = remember { java.util.concurrent.atomic.AtomicLong(System.currentTimeMillis()) }
    var isActivityResumed by remember { mutableStateOf(true) }

    LaunchedEffect(kidsDoubleTapHintTick) {
        if (kidsDoubleTapHintTick > 0) {
            kidsDoubleTapHintVisible = true
            kotlinx.coroutines.delay(KidsModeDoubleTapGuard.HINT_DURATION_MS)
            kidsDoubleTapHintVisible = false
        }
    }

    LaunchedEffect(activeProfile.id, activeProfile.isKidsProfile) {
        lastKidsGuardTap = "" to 0L
        kidsDoubleTapHintVisible = false
    }

    val isSettingsHidden = hiddenHomeSections.contains("settings")
    val isSettingsLocked = !isSettingsHidden && lockedHomeSections.contains("settings")
    val isLiveUiHidden = hiddenHomeSections.contains("live_ui")
    val isLiveUiLocked = !isLiveUiHidden && lockedHomeSections.contains("live_ui")

    LaunchedEffect(activeProfile.id, activeProfile.isKidsProfile, isSettingsHidden, isLiveUiHidden) {
        if (activeProfile.isKidsProfile) {
            showControlCenter = false
            showUniversalSearch = false
            showLiveUiSettings = false
        }
        if (isSettingsHidden) {
            showControlCenter = false
        }
        if (isLiveUiHidden) {
            showLiveUiSettings = false
        }
    }

    LaunchedEffect(userActivityFlow) {
        userActivityFlow?.collect { ts ->
            lastInteractionTime.set(ts)
        }
    }

    LaunchedEffect(isPlaybackActive) {
        if (isPlaybackActive) {
            lastInteractionTime.set(System.currentTimeMillis())
            if (showAmbientMode) {
                showAmbientMode = false
            }
        }
    }

    // In-app inactivity sleep / screensaver timer
    val timeoutMinutes = remember(screensaverTimeout) {
        if (screensaverTimeout == "never") 0 else (screensaverTimeout.toIntOrNull() ?: 10)
    }

    LaunchedEffect(screensaverTimeout, timeoutMinutes, showAmbientMode, isPlaybackActive, isActivityResumed, showLiveUiSettings) {
        if (screensaverTimeout == "never" || timeoutMinutes <= 0) {
            showAmbientMode = false
        } else if (!showAmbientMode) {
            while (true) {
                kotlinx.coroutines.delay(4000)
                val isMediaOrVideoPlaying = isPlaybackActive || (audioManager?.isMusicActive == true) || !isActivityResumed || showLiveUiSettings
                if (isMediaOrVideoPlaying) {
                    lastInteractionTime.set(System.currentTimeMillis())
                } else {
                    val elapsed = System.currentTimeMillis() - lastInteractionTime.get()
                    val limitMs = timeoutMinutes * 60 * 1000L
                    if (elapsed >= limitMs && !showAmbientMode && !showControlCenter && !showLiveUiSettings && !showUniversalSearch && !showProfileSwitcher && pendingLockedAppForLaunch == null) {
                        showAmbientMode = true
                    }
                }
            }
        }
    }

    LaunchedEffect(voiceSearchTriggerTick, consumedVoiceSearchTick) {
        if (voiceSearchTriggerTick > consumedVoiceSearchTick) {
            onVoiceSearchConsumed()
            if (!activeProfile.isKidsProfile) {
                showAmbientMode = false
                showControlCenter = false
                showLiveUiSettings = false
                showProfileSwitcher = false
                profileSwitcherPreVerifiedProfileId = null
                viewModel.dismissAppMenu()
                viewModel.dismissChannelMenu()
                pendingLockedAppForLaunch = null
                pendingLockedAppForToggle = null
                autoStartVoiceInSearch = true
                localVoiceTick++
                showUniversalSearch = true
            }
        }
    }

    LaunchedEffect(liveUiSettingsTriggerTick, consumedLiveUiSettingsTick) {
        if (liveUiSettingsTriggerTick > consumedLiveUiSettingsTick) {
            onLiveUiSettingsConsumed()
            if (!isLiveUiHidden) {
                showAmbientMode = false
                showControlCenter = false
                showUniversalSearch = false
                showProfileSwitcher = false
                profileSwitcherPreVerifiedProfileId = null
                viewModel.dismissAppMenu()
                viewModel.dismissChannelMenu()
                showLiveUiSettings = true
            }
        }
    }

    fun executeAppOpen(app: AppItem) {
        viewModel.recordAppLaunch(app)
        when {
            app.bookmarkUrl != null -> onOpenWebBookmark(app.label, app.bookmarkUrl)
            app.packageName == "com.minidownloader.portal" -> onOpenMiniDownloader()
            app.packageName == "ps.salsa.store.portal" -> onOpenSalsaStore()
            else -> viewModel.launchApp(app)
        }
    }

    fun handleAppLaunchRequest(app: AppItem) {
        val sectionId = when (app.section) {
            AppSection.APPS -> "apps"
            AppSection.WEB -> "web"
            AppSection.GAMES -> "games"
        }
        val hasPin = activeProfile.pin.ifBlank { appLockPin }.isNotEmpty()
        if (hasPin && (app.isLocked || lockedHomeSections.contains(sectionId))) {
            pendingLockedAppForLaunch = app
        } else {
            executeAppOpen(app)
        }
    }

    fun handleIptvOpenRequest(channelId: Long?) {
        val hasPin = activeProfile.pin.ifBlank { appLockPin }.isNotEmpty()
        if (hasPin && lockedHomeSections.contains("iptv")) {
            pendingLockedIptvChannelId = channelId
            showLockedIptvPinPrompt = true
        } else {
            onOpenIptv(channelId)
        }
    }

    var isDefaultLauncherChecked by rememberSaveable { mutableStateOf(false) }
    var isDefaultLauncherCached by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(950L)
        val isDef = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            viewModel.isDefaultLauncher(context)
        }
        isDefaultLauncherCached = isDef
        isDefaultLauncherChecked = true
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isActivityResumed = true
                    lastInteractionTime.set(System.currentTimeMillis())
                    val nowDefault = viewModel.isDefaultLauncher(context)
                    if (isDefaultLauncherChecked) {
                        isDefaultLauncherCached = nowDefault
                        if (nowDefault && showLauncherPrompt) {
                            viewModel.onDefaultLauncherPromptDismissed()
                        }
                    }
                    pendingResumeAppRestore?.let { (primaryPkg, fallbackPkg) ->
                        pendingResumeAppRestore = null
                        viewModel.requestAppFocusRestore(primaryPackage = primaryPkg, fallbackPackage = fallbackPkg)
                    }
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    isActivityResumed = false
                    lastInteractionTime.set(System.currentTimeMillis())
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        val nowDefault = viewModel.isDefaultLauncher(context)
        isDefaultLauncherCached = nowDefault
        viewModel.onDefaultLauncherPromptDismissed()
    }

    val currentLayoutDir = androidx.compose.ui.platform.LocalLayoutDirection.current

    if (isDefaultLauncherChecked && showLauncherPrompt && !isDefaultLauncherCached) {
        Dialog(onDismissRequest = { viewModel.onDefaultLauncherPromptDismissed() }) {
            CompositionLocalProvider(
                LocalContext provides context,
                androidx.compose.ui.platform.LocalConfiguration provides context.resources.configuration,
                androidx.compose.ui.platform.LocalLayoutDirection provides currentLayoutDir
            ) {
                Surface(
                shape = RoundedCornerShape(24.dp),
                color = TvMidnightBackground.copy(alpha = 0.98f),
                shadowElevation = 24.dp,
                modifier = Modifier
                    .width(440.dp)
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        tint = TvAccentGold,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = stringResource(R.string.launcher_prompt_title),
                        color = TvTextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.launcher_prompt_desc),
                        color = TvTextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    TvFocusableCard(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= 29) {
                                try {
                                    val rm = context.getSystemService(RoleManager::class.java)
                                    if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                                        roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
                                        return@TvFocusableCard
                                    }
                                } catch (_: Exception) {}
                            }
                            val pm = context.packageManager
                            val homeSettingsIntent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            val defaultAppsIntent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            val directHomeIntent = Intent(Intent.ACTION_MAIN).apply {
                                addCategory(Intent.CATEGORY_HOME)
                                addCategory(Intent.CATEGORY_DEFAULT)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            val resolvedHomePkg = try {
                                pm.resolveActivity(directHomeIntent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
                            } catch (_: Exception) { null }

                            val launchedSystem = when {
                                homeSettingsIntent.resolveActivity(pm) != null -> {
                                    runCatching { context.startActivity(homeSettingsIntent) }.isSuccess
                                }
                                defaultAppsIntent.resolveActivity(pm) != null -> {
                                    runCatching { context.startActivity(defaultAppsIntent) }.isSuccess
                                }
                                resolvedHomePkg == "android" || resolvedHomePkg?.contains("Resolver", ignoreCase = true) == true -> {
                                    runCatching { context.startActivity(directHomeIntent) }.isSuccess
                                }
                                else -> {
                                    runCatching {
                                        context.startActivity(
                                            Intent.createChooser(
                                                directHomeIntent,
                                                context.getString(R.string.launcher_prompt_title)
                                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }.isSuccess || runCatching {
                                        context.startActivity(
                                            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }.isSuccess
                                }
                            }

                            viewModel.onDefaultLauncherPromptDismissed()
                        },
                        scaleUpRatio = 1.05f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("startup_set_default_launcher_btn")
                    ) { isFocused ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.action_set_default),
                                color = if (isFocused) Color.Black else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    
                    TvFocusableCard(
                        onClick = { viewModel.onDefaultLauncherPromptDismissed() },
                        scaleUpRatio = 1.04f,
                        elevation = 0.dp,
                        cardBackgroundColor = Color.Transparent,
                        useDefaultBorder = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("startup_launcher_later_btn")
                    ) { isFocused ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isFocused) Color.White.copy(alpha = 0.18f)
                                    else Color.White.copy(alpha = 0.08f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.action_later),
                                color = if (isFocused) TvAccentGold else TvTextSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

    val displayApps = reorderState?.items ?: installedApps
    val activeReorderPkg = reorderState?.selectedPackage

    val isIptvSectionHidden = hiddenHomeSections.contains("iptv")
    val isAppsSectionHidden = hiddenHomeSections.contains("apps")
    val isWebSectionHidden = hiddenHomeSections.contains("web")
    val isGamesSectionHidden = hiddenHomeSections.contains("games")

    val isIptvSectionLocked = lockedHomeSections.contains("iptv")
    val isAppsSectionLocked = lockedHomeSections.contains("apps")
    val isWebSectionLocked = lockedHomeSections.contains("web")
    val isGamesSectionLocked = lockedHomeSections.contains("games")
    
    val displayChannels = if (isIptvSectionHidden) emptyList() else (channelReorderState?.items ?: favoriteChannels)
    val activeReorderChannelId = channelReorderState?.selectedChannelId
    val isReorderingActive = reorderState != null || channelReorderState != null
    
    val focusRequesters = remember { mutableMapOf<String, androidx.compose.ui.focus.FocusRequester>() }
    val channelFocusRequesters = remember { mutableMapOf<Long, androidx.compose.ui.focus.FocusRequester>() }
    val channelsRowState = androidx.compose.foundation.lazy.rememberLazyListState()

    val clampedAppsPerRow = appsPerRow.coerceIn(4, 7)
    val regularApps = remember(displayApps, isAppsSectionHidden, isAppsSectionLocked) {
        if (isAppsSectionHidden) emptyList()
        else displayApps.filter { it.section == AppSection.APPS }.map {
            if (isAppsSectionLocked && !it.isLocked) it.copy(isLocked = true) else it
        }
    }
    val webApps = remember(displayApps, isWebSectionHidden, isWebSectionLocked) {
        if (isWebSectionHidden) emptyList()
        else displayApps.filter { it.section == AppSection.WEB }.map {
            if (isWebSectionLocked && !it.isLocked) it.copy(isLocked = true) else it
        }
    }
    val gameApps = remember(displayApps, isGamesSectionHidden, isGamesSectionLocked) {
        if (isGamesSectionHidden) emptyList()
        else displayApps.filter { it.section == AppSection.GAMES }.map {
            if (isGamesSectionLocked && !it.isLocked) it.copy(isLocked = true) else it
        }
    }
    val regularAppRows = remember(regularApps, clampedAppsPerRow) { regularApps.chunked(clampedAppsPerRow) }
    val webRows = remember(webApps, clampedAppsPerRow) { webApps.chunked(clampedAppsPerRow) }
    val gameRows = remember(gameApps, clampedAppsPerRow) { gameApps.chunked(clampedAppsPerRow) }

    val firstItemFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val topBarFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val startupParkFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    var isStartupParked by remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    val homeZapNotFoundPrefix = stringResource(R.string.iptv_zap_not_found)
    val homeZapAllLabel = stringResource(R.string.iptv_all_categories)
    val homeZapFavLabel = stringResource(R.string.iptv_favorites)

    fun commitHomeNumericZap() {
        val typed = numericZapBuffer
        if (typed.isEmpty()) return
        if (isIptvSectionHidden) {
            numericZapBuffer = ""
            return
        }
        val res = ps.salsa.tvlauncher.ui.iptv.resolveNumericChannelTarget(
            digits = typed,
            primaryChannels = favoriteChannels,
            fallbackAllChannels = allChannels
        )
        numericZapBuffer = ""
        val target = res?.channel
        if (target != null) {
            isStartupParked = false
            handleIptvOpenRequest(target.id)
        } else {
            val total = res?.totalAvailable ?: 0
            val rangeNote = if (total > 0) " (1–$total)" else ""
            homeZapToast = "$homeZapNotFoundPrefix: #$typed$rangeNote"
        }
    }

    LaunchedEffect(numericZapBuffer, numericZapTick) {
        if (numericZapBuffer.isNotEmpty()) {
            kotlinx.coroutines.delay(1100L)
            commitHomeNumericZap()
        }
    }

    LaunchedEffect(homeZapToast) {
        if (homeZapToast != null) {
            kotlinx.coroutines.delay(2200L)
            homeZapToast = null
        }
    }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val density = androidx.compose.ui.platform.LocalDensity.current

    val isAnyActionDialogOpen = selectedAppForMenu != null ||
        selectedChannelForMenu != null ||
        pendingLockedAppForLaunch != null ||
        pendingLockedAppForToggle != null ||
        showLockedIptvPinPrompt ||
        showKidsSettingsPinPrompt ||
        pendingKidsPinAction != null ||
        pendingPermissionPinRequest != null ||
        showProfileSwitcher
    val isRestoringFocus = appFocusRestoreRequest != null || channelFocusRestoreRequest != null
    val isBlockingTopBarFocus = isReorderingActive || isRestoringFocus || isAnyActionDialogOpen

    val settingsPermissionTitle = stringResource(R.string.settings_title)
    val controlCenterPermissionTitle = stringResource(R.string.control_center_title)
    val liveUiPermissionTitle = stringResource(R.string.live_ui_settings_title)

    fun runKidsDoubleTapProtected(actionKey: String, onConfirmed: () -> Unit) {
        if (!activeProfile.isKidsProfile) {
            onConfirmed()
            return
        }
        val eval = KidsModeDoubleTapGuard.evaluateTap(
            actionKey = actionKey,
            lastActionKey = lastKidsGuardTap.first,
            lastTapTimestampMs = lastKidsGuardTap.second,
            nowMs = System.currentTimeMillis()
        )
        lastKidsGuardTap = eval.lastActionKey to eval.lastTapTimestampMs
        if (eval.shouldProceed) {
            kidsDoubleTapHintVisible = false
            onConfirmed()
        } else {
            kidsDoubleTapHintTick++
        }
    }

    fun openSettingsDirectOrWithPin() {
        if (isSettingsHidden) return
        isStartupParked = false
        val effectivePin = activeProfile.pin.ifBlank { appLockPin }
        if (activeProfile.isKidsProfile) {
            if (effectivePin.isNotEmpty()) {
                showKidsSettingsPinPrompt = true
            } else {
                showLiveUiSettings = false
                onOpenSettings()
            }
            return
        }
        if (isSettingsLocked && effectivePin.isNotEmpty()) {
            pendingPermissionPinRequest = settingsPermissionTitle to {
                showLiveUiSettings = false
                onOpenSettings()
            }
        } else {
            showLiveUiSettings = false
            onOpenSettings()
        }
    }

    fun handleSettingsOpenRequest() {
        if (isSettingsHidden) return
        if (activeProfile.isKidsProfile) {
            runKidsDoubleTapProtected("kids_settings") {
                openSettingsDirectOrWithPin()
            }
        } else {
            openSettingsDirectOrWithPin()
        }
    }

    fun handleControlCenterOpenRequest() {
        if (isSettingsHidden) return
        isStartupParked = false
        val effectivePin = activeProfile.pin.ifBlank { appLockPin }
        if (isSettingsLocked && effectivePin.isNotEmpty()) {
            pendingPermissionPinRequest = controlCenterPermissionTitle to {
                showLiveUiSettings = false
                showControlCenter = true
            }
        } else {
            showLiveUiSettings = false
            showControlCenter = true
        }
    }

    fun handleLiveUiSettingsToggleRequest() {
        if (isLiveUiHidden) {
            showLiveUiSettings = false
            return
        }
        isStartupParked = false
        if (showLiveUiSettings) {
            showLiveUiSettings = false
            return
        }
        val effectivePin = activeProfile.pin.ifBlank { appLockPin }
        if (isLiveUiLocked && effectivePin.isNotEmpty()) {
            runKidsDoubleTapProtected("kids_live_ui") {
                pendingPermissionPinRequest = liveUiPermissionTitle to {
                    showLiveUiSettings = true
                }
            }
        } else {
            showLiveUiSettings = true
        }
    }

    val latestIsKidsProfile by androidx.compose.runtime.rememberUpdatedState(activeProfile.isKidsProfile)
    val latestHeaderControlMode by androidx.compose.runtime.rememberUpdatedState(headerControlMode)
    val latestIsSettingsHidden by androidx.compose.runtime.rememberUpdatedState(isSettingsHidden)
    val latestIsLiveUiHidden by androidx.compose.runtime.rememberUpdatedState(isLiveUiHidden)
    val latestHandleSettingsOpen by androidx.compose.runtime.rememberUpdatedState { handleSettingsOpenRequest() }
    val latestHandleControlCenterOpen by androidx.compose.runtime.rememberUpdatedState { handleControlCenterOpenRequest() }
    val latestHandleLiveUiToggle by androidx.compose.runtime.rememberUpdatedState { handleLiveUiSettingsToggleRequest() }
    val latestIsBlockedForMenuKey by androidx.compose.runtime.rememberUpdatedState(
        showAmbientMode || showLauncherPrompt || isAnyActionDialogOpen || showUniversalSearch || showControlCenter
    )
    LaunchedEffect(homeMenuKeyEvents) {
        homeMenuKeyEvents?.collect { keyCode ->
            if (latestIsBlockedForMenuKey) return@collect
            isStartupParked = false
            if (latestIsKidsProfile) {
                if (!latestIsSettingsHidden) {
                    latestHandleSettingsOpen()
                } else if (!latestIsLiveUiHidden) {
                    latestHandleLiveUiToggle()
                }
            } else if (keyCode == android.view.KeyEvent.KEYCODE_SETTINGS) {
                if (latestHeaderControlMode == "direct_settings") {
                    latestHandleSettingsOpen()
                } else {
                    latestHandleControlCenterOpen()
                }
            } else {
                latestHandleSettingsOpen()
            }
        }
    }

    fun findAppRowListIndex(pkg: String): Int? {
        var cursor = 1 // index 0 is top_anchor_spacer
        if (displayChannels.isNotEmpty()) cursor++
        if (showRecentApps && recentApps.isNotEmpty() && reorderState == null) cursor++
        if (regularApps.isNotEmpty()) {
            cursor++ // apps_header
            val rowIdx = regularAppRows.indexOfFirst { row -> row.any { it.packageName == pkg } }
            if (rowIdx != -1) return cursor + rowIdx
            cursor += regularAppRows.size
        }
        if (webApps.isNotEmpty()) {
            cursor++ // web_header
            val rowIdx = webRows.indexOfFirst { row -> row.any { it.packageName == pkg } }
            if (rowIdx != -1) return cursor + rowIdx
            cursor += webRows.size
        }
        if (gameApps.isNotEmpty()) {
            cursor++ // games_header
            val rowIdx = gameRows.indexOfFirst { row -> row.any { it.packageName == pkg } }
            if (rowIdx != -1) return cursor + rowIdx
        }
        return null
    }

    LaunchedEffect(activeReorderPkg, activeReorderChannelId, displayApps, displayChannels) {
        activeReorderPkg?.let { pkg ->
            isStartupParked = false
            val targetListIndex = findAppRowListIndex(pkg)

            if (targetListIndex != null) {
                val visibleItems = listState.layoutInfo.visibleItemsInfo
                val targetVisible = visibleItems.find { it.index == targetListIndex }
                val viewportEnd = listState.layoutInfo.viewportEndOffset
                val topClearancePx = with(density) { 96.dp.roundToPx() }
                val bottomClearancePx = with(density) { 56.dp.roundToPx() }
                if (targetVisible != null) {
                    val dy = when {
                        targetVisible.offset < topClearancePx -> (targetVisible.offset - topClearancePx).toFloat()
                        targetVisible.offset + targetVisible.size > viewportEnd - bottomClearancePx ->
                            (targetVisible.offset + targetVisible.size - (viewportEnd - bottomClearancePx)).toFloat()
                        else -> 0f
                    }
                    if (dy != 0f) {
                        try {
                            listState.animateScrollBy(dy)
                        } catch (_: Exception) {}
                    }
                } else {
                    try {
                        listState.scrollToItem(targetListIndex, 0)
                        listState.scrollBy(-topClearancePx.toFloat())
                    } catch (_: Exception) {}
                }
            }

            withFrameNanos { }
            try {
                focusRequesters[pkg]?.requestFocus()
            } catch (_: Exception) {}
            kotlinx.coroutines.delay(70)
            if (activeReorderPkg == pkg) {
                try {
                    focusRequesters[pkg]?.requestFocus()
                } catch (_: Exception) {}
            }
        }
        activeReorderChannelId?.let { id ->
            isStartupParked = false
            val idx = displayChannels.indexOfFirst { it.id == id }
            if (idx != -1) {
                try {
                    channelsRowState.scrollToItem((idx - 1).coerceAtLeast(0))
                } catch (_: Exception) {}
                withFrameNanos { }
                try {
                    channelFocusRequesters[id]?.requestFocus()
                } catch (_: Exception) {}
                kotlinx.coroutines.delay(70)
                if (activeReorderChannelId == id) {
                    try {
                        channelFocusRequesters[id]?.requestFocus()
                    } catch (_: Exception) {}
                }
            }
        }
    }

    LaunchedEffect(appFocusRestoreRequest, isAnyActionDialogOpen) {
        val req = appFocusRestoreRequest ?: return@LaunchedEffect
        if (isAnyActionDialogOpen) return@LaunchedEffect
        isStartupParked = false
        try {
            // Wait for layout & any dismissing Dialog window to settle
            withFrameNanos { }
            val currentVisibleApps = regularApps + webApps + gameApps
            val targetPkg = when {
                currentVisibleApps.any { it.packageName == req.primaryPackage } -> req.primaryPackage
                req.fallbackPackage != null && currentVisibleApps.any { it.packageName == req.fallbackPackage } -> req.fallbackPackage
                else -> currentVisibleApps.firstOrNull()?.packageName
            }

            if (targetPkg != null) {
                val targetListIndex = findAppRowListIndex(targetPkg)
                if (targetListIndex != null) {
                    val topClearancePx = with(density) { 96.dp.roundToPx() }
                    val bottomClearancePx = with(density) { 56.dp.roundToPx() }
                    val visibleItems = listState.layoutInfo.visibleItemsInfo
                    val targetVisible = visibleItems.find { it.index == targetListIndex }
                    val viewportEnd = listState.layoutInfo.viewportEndOffset
                    if (targetVisible != null) {
                        val dy = when {
                            targetVisible.offset < topClearancePx -> (targetVisible.offset - topClearancePx).toFloat()
                            targetVisible.offset + targetVisible.size > viewportEnd - bottomClearancePx ->
                                (targetVisible.offset + targetVisible.size - (viewportEnd - bottomClearancePx)).toFloat()
                            else -> 0f
                        }
                        if (dy != 0f) {
                            try {
                                listState.scrollBy(dy)
                            } catch (_: Exception) {}
                        }
                    } else {
                        try {
                            listState.scrollToItem(targetListIndex, 0)
                            listState.scrollBy(-topClearancePx.toFloat())
                        } catch (_: Exception) {}
                    }
                }

                withFrameNanos { }
                try {
                    focusRequesters[targetPkg]?.requestFocus()
                } catch (_: Exception) {}
                // Re-apply after Dialog window finishes returning window focus to MainActivity
                kotlinx.coroutines.delay(75)
                try {
                    focusRequesters[targetPkg]?.requestFocus()
                } catch (_: Exception) {}
                kotlinx.coroutines.delay(75)
                try {
                    focusRequesters[targetPkg]?.requestFocus()
                } catch (_: Exception) {}
            }
        } finally {
            viewModel.clearAppFocusRestore(req.requestId)
        }
    }

    LaunchedEffect(channelFocusRestoreRequest, isAnyActionDialogOpen) {
        val req = channelFocusRestoreRequest ?: return@LaunchedEffect
        if (isAnyActionDialogOpen) return@LaunchedEffect
        isStartupParked = false
        try {
            withFrameNanos { }
            val targetId = when {
                displayChannels.any { it.id == req.primaryChannelId } -> req.primaryChannelId
                req.fallbackChannelId != null && displayChannels.any { it.id == req.fallbackChannelId } -> req.fallbackChannelId
                else -> displayChannels.firstOrNull()?.id
            }
            if (targetId != null) {
                val idx = displayChannels.indexOfFirst { it.id == targetId }
                if (idx != -1) {
                    val isVisible = channelsRowState.layoutInfo.visibleItemsInfo.any { it.index == idx }
                    if (!isVisible) {
                        try {
                            channelsRowState.scrollToItem((idx - 1).coerceAtLeast(0))
                        } catch (_: Exception) {}
                    }
                }
                withFrameNanos { }
                try {
                    channelFocusRequesters[targetId]?.requestFocus()
                } catch (_: Exception) {}
                kotlinx.coroutines.delay(75)
                try {
                    channelFocusRequesters[targetId]?.requestFocus()
                } catch (_: Exception) {}
                kotlinx.coroutines.delay(75)
                try {
                    channelFocusRequesters[targetId]?.requestFocus()
                } catch (_: Exception) {}
            }
        } finally {
            viewModel.clearChannelFocusRestore(req.requestId)
        }
    }
    val shrinkThresholdPx = remember(density) { with(density) { 240.dp.toPx() } }
    // Shrink the clock as soon as the top of the first apps/channels section reaches <= 240dp from the top of the screen
    val isScrolled by remember(shrinkThresholdPx, appsTopOffset) {
        androidx.compose.runtime.derivedStateOf {
            if (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0) {
                false
            } else if (listState.firstVisibleItemIndex > 0) {
                true
            } else {
                val firstContentItem = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index >= 1 }
                if (firstContentItem != null) {
                    firstContentItem.offset <= shrinkThresholdPx
                } else {
                    val fallbackScrollPx = with(density) { (appsTopOffset - 240).coerceAtLeast(10).dp.toPx() }
                    listState.firstVisibleItemScrollOffset >= fallbackScrollPx
                }
            }
        }
    }
    val isAppsRaisedUp by remember {
        androidx.compose.runtime.derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 16
        }
    }

    fun scrollHomeToBottomIdle() {
        coroutineScope.launch {
            try {
                listState.animateScrollToItem(0, 0)
            } catch (_: Exception) {}
        }
    }

    @OptIn(ExperimentalFoundationApi::class)
    val gradualBringIntoViewSpec = remember(density) {
        object : BringIntoViewSpec {
            private val topSafePx = with(density) { 92.dp.toPx() }
            private val bottomSafePx = with(density) { 28.dp.toPx() }

            override fun calculateScrollDistance(
                offset: Float,
                size: Float,
                containerSize: Float
            ): Float {
                val maxTrailing = (containerSize - bottomSafePx).coerceAtLeast(size)
                val minLeading = topSafePx.coerceAtMost(maxTrailing - size).coerceAtLeast(0f)
                val trailingEdge = offset + size
                return when {
                    offset >= minLeading && trailingEdge <= maxTrailing -> 0f
                    offset < minLeading && trailingEdge > maxTrailing -> 0f
                    offset < minLeading -> offset - minLeading
                    else -> trailingEdge - maxTrailing
                }
            }
        }
    }

    @OptIn(ExperimentalFoundationApi::class)
    val horizontalBringIntoViewSpec = remember(density) {
        object : BringIntoViewSpec {
            private val edgePaddingPx = with(density) { 48.dp.toPx() }

            override fun calculateScrollDistance(
                offset: Float,
                size: Float,
                containerSize: Float
            ): Float {
                val maxTrailing = (containerSize - edgePaddingPx).coerceAtLeast(size)
                val minLeading = edgePaddingPx.coerceAtMost(maxTrailing - size).coerceAtLeast(0f)
                val trailingEdge = offset + size
                return when {
                    offset >= minLeading && trailingEdge <= maxTrailing -> 0f
                    offset < minLeading && trailingEdge > maxTrailing -> 0f
                    offset < minLeading -> offset - minLeading
                    else -> trailingEdge - maxTrailing
                }
            }
        }
    }

    fun focusFirstContentItem() {
        isStartupParked = false
        coroutineScope.launch {
            try {
                if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
                    listState.scrollToItem(0, 0)
                    kotlinx.coroutines.delay(45)
                }
                if (favoriteChannels.isNotEmpty()) {
                    channelsRowState.scrollToItem(0)
                    kotlinx.coroutines.delay(35)
                }
                try {
                    firstItemFocusRequester.requestFocus()
                } catch (_: Exception) {
                    val nudgePx = with(density) { 140.dp.roundToPx() }
                    try {
                        listState.animateScrollToItem(0, nudgePx)
                        kotlinx.coroutines.delay(50)
                        firstItemFocusRequester.requestFocus()
                    } catch (_: Exception) {
                        val firstChannelId = displayChannels.firstOrNull()?.id
                        val firstAppPkg = (regularApps + webApps + gameApps).firstOrNull()?.packageName ?: displayApps.firstOrNull()?.packageName
                        if (firstChannelId != null && channelFocusRequesters.containsKey(firstChannelId)) {
                            channelFocusRequesters[firstChannelId]?.requestFocus()
                        } else if (firstAppPkg != null && focusRequesters.containsKey(firstAppPkg)) {
                            focusRequesters[firstAppPkg]?.requestFocus()
                        } else {
                            focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down)
                        }
                    }
                }
            } catch (_: Exception) {
                try {
                    focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down)
                } catch (_: Exception) {}
            }
        }
    }

    val hideHomeUiForVideoScreensaver = showAmbientMode && screensaverMode == "video_stream"

    val canAcceptHomeNumericZap = !showUniversalSearch &&
        !showControlCenter &&
        !showLiveUiSettings &&
        !showAmbientMode &&
        !showLauncherPrompt &&
        !isReorderingActive &&
        selectedAppForMenu == null &&
        selectedChannelForMenu == null &&
        pendingLockedAppForLaunch == null &&
        pendingLockedAppForToggle == null &&
        (favoriteChannels.isNotEmpty() || allChannels.isNotEmpty())

    LaunchedEffect(canAcceptHomeNumericZap) {
        if (!canAcceptHomeNumericZap && numericZapBuffer.isNotEmpty()) {
            numericZapBuffer = ""
        }
    }

    BackHandler(enabled = numericZapBuffer.isNotEmpty()) {
        numericZapBuffer = ""
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!hideHomeUiForVideoScreensaver) {
        if (!activeProfile.isKidsProfile) {
            IsolatedHomeBackground(
                viewModel = viewModel,
                isDynamicBg = isDynamicBg,
                wallpaperMode = wallpaperMode,
                customWallpaperUrl = customWallpaperUrl,
                wallpaperVisibility = wallpaperVisibility,
                isActive = !showAmbientMode
            )
        }

        androidx.compose.foundation.layout.BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .onKeyEvent { keyEvent ->
                    val native = keyEvent.nativeKeyEvent
                    if (canAcceptHomeNumericZap && native.action == android.view.KeyEvent.ACTION_DOWN) {
                        val digitChar = ps.salsa.tvlauncher.ui.iptv.extractRemoteDigitChar(native.keyCode)
                        if (digitChar != null) {
                            if (numericZapBuffer.length < 4) {
                                numericZapBuffer += digitChar
                                numericZapTick = System.currentTimeMillis()
                            }
                            return@onKeyEvent true
                        }
                        if (ps.salsa.tvlauncher.ui.iptv.isRemoteBackspaceKey(native.keyCode) && numericZapBuffer.isNotEmpty()) {
                            numericZapBuffer = numericZapBuffer.dropLast(1)
                            numericZapTick = System.currentTimeMillis()
                            return@onKeyEvent true
                        }
                        if (ps.salsa.tvlauncher.ui.iptv.isRemoteConfirmKey(native.keyCode) && numericZapBuffer.isNotEmpty()) {
                            commitHomeNumericZap()
                            return@onKeyEvent true
                        }
                    }
                    if (native.keyCode == android.view.KeyEvent.KEYCODE_SETTINGS) {
                        if (native.action == android.view.KeyEvent.ACTION_DOWN && native.repeatCount == 0) {
                            isStartupParked = false
                            if (activeProfile.isKidsProfile) {
                                if (!isSettingsHidden) {
                                    handleSettingsOpenRequest()
                                } else if (!isLiveUiHidden) {
                                    handleLiveUiSettingsToggleRequest()
                                }
                            } else if (headerControlMode == "direct_settings") {
                                handleSettingsOpenRequest()
                            } else {
                                handleControlCenterOpenRequest()
                            }
                        }
                        return@onKeyEvent true
                    } else if (ps.salsa.tvlauncher.ui.common.isRemoteMenuKey(native.keyCode)) {
                        if (native.action == android.view.KeyEvent.ACTION_DOWN && native.repeatCount == 0) {
                            isStartupParked = false
                            if (activeProfile.isKidsProfile) {
                                if (!isSettingsHidden) {
                                    handleSettingsOpenRequest()
                                } else if (!isLiveUiHidden) {
                                    handleLiveUiSettingsToggleRequest()
                                }
                            } else {
                                handleSettingsOpenRequest()
                            }
                        }
                        return@onKeyEvent true
                    } else if (native.keyCode == android.view.KeyEvent.KEYCODE_SEARCH ||
                        native.keyCode == android.view.KeyEvent.KEYCODE_ASSIST ||
                        native.keyCode == android.view.KeyEvent.KEYCODE_VOICE_ASSIST
                    ) {
                        if (native.action == android.view.KeyEvent.ACTION_DOWN && native.repeatCount == 0) {
                            if (!activeProfile.isKidsProfile) {
                                isStartupParked = false
                                showAmbientMode = false
                                showControlCenter = false
                                autoStartVoiceInSearch = true
                                localVoiceTick++
                                showUniversalSearch = true
                            }
                        }
                        return@onKeyEvent true
                    }
                    false
                }
        ) {
            if (activeProfile.isKidsProfile) {
                LaunchedEffect(
                    isStartupParked,
                    appsTopOffset,
                    favoriteChannels.isNotEmpty(),
                    showRecentApps,
                    recentApps.isNotEmpty(),
                    showLauncherPrompt
                ) {
                    if (isStartupParked && !showLauncherPrompt) {
                        if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
                            try {
                                listState.scrollToItem(0, 0)
                            } catch (_: Exception) {}
                        }
                        kotlinx.coroutines.delay(50)
                        if (isStartupParked) {
                            try {
                                startupParkFocusRequester.requestFocus()
                            } catch (_: Exception) {}
                        }
                    }
                }

                KidsModeHomeContent(
                    activeProfile = activeProfile,
                    displayChannels = displayChannels,
                    recentApps = recentApps,
                    showRecentApps = showRecentApps,
                    regularApps = regularApps,
                    webApps = webApps,
                    gameApps = gameApps,
                    appsPerRow = clampedAppsPerRow,
                    appsTopOffset = appsTopOffset,
                    isClock24h = isClock24h,
                    isClockSecondsEnabled = isClockSecondsEnabled,
                    dateFormatStyle = dateFormatStyle,
                    isIptvSectionLocked = false,
                    isAppsSectionLocked = isAppsSectionLocked,
                    isWebSectionLocked = isWebSectionLocked,
                    isGamesSectionLocked = isGamesSectionLocked,
                    isLiveUiHidden = isLiveUiHidden,
                    isLiveUiLocked = isLiveUiLocked && activeProfile.pin.ifBlank { appLockPin }.isNotEmpty(),
                    reorderState = reorderState,
                    channelReorderState = channelReorderState,
                    activeReorderPkg = activeReorderPkg,
                    activeReorderChannelId = activeReorderChannelId,
                    editingMode = editingMode,
                    isRtl = isRtl,
                    listState = listState,
                    channelsRowState = channelsRowState,
                    focusRequesters = focusRequesters,
                    channelFocusRequesters = channelFocusRequesters,
                    firstItemFocusRequester = firstItemFocusRequester,
                    topBarFocusRequester = topBarFocusRequester,
                    startupParkFocusRequester = startupParkFocusRequester,
                    isStartupParked = isStartupParked,
                    isReorderingActive = isReorderingActive,
                    isBlockingTopBarFocus = isBlockingTopBarFocus,
                    gradualBringIntoViewSpec = gradualBringIntoViewSpec,
                    horizontalBringIntoViewSpec = horizontalBringIntoViewSpec,
                    onExitStartupPark = { isStartupParked = false },
                    onFocusFirstContentItem = { focusFirstContentItem() },
                    onScrollHomeToTop = { scrollHomeToBottomIdle() },
                    onOpenSettingsWithPin = { handleSettingsOpenRequest() },
                    onOpenLiveUiSettingsWithPin = { handleLiveUiSettingsToggleRequest() },
                    onOpenIptvWithPin = {
                        runKidsDoubleTapProtected("kids_iptv") {
                            pendingKidsPinAction = { onOpenIptv(null) }
                        }
                    },
                    onOpenProfilesWithPin = {
                        runKidsDoubleTapProtected("kids_profiles") {
                            pendingKidsPinAction = {
                                profileSwitcherPreVerifiedProfileId = activeProfile.id
                                showProfileSwitcher = true
                            }
                        }
                    },
                    onChannelClick = { channel ->
                        if (channelReorderState != null || editingMode == EditingMode.MOVE) {
                            viewModel.moveChannelToTarget(channel)
                        } else if (editingMode != EditingMode.NONE) {
                            viewModel.startChannelReorder(channel)
                        } else {
                            // Allowed channels on Kids Home Screen open directly without PIN in restricted playback mode
                            onOpenIptv(channel.id)
                        }
                    },
                    onChannelLongClick = { channel ->
                        if (channelReorderState != null) {
                            viewModel.showChannelMenu(channel)
                        } else {
                            runKidsDoubleTapProtected("kids_channel_menu_${channel.id}") {
                                pendingKidsPinAction = { viewModel.showChannelMenu(channel) }
                            }
                        }
                    },
                    onChannelMoveLeft = { if (isRtl) viewModel.moveChannelRight() else viewModel.moveChannelLeft() },
                    onChannelMoveRight = { if (isRtl) viewModel.moveChannelLeft() else viewModel.moveChannelRight() },
                    onAppClick = { app ->
                        when (editingMode) {
                            EditingMode.MOVE -> viewModel.moveAppToTarget(app)
                            EditingMode.OPTIONS -> viewModel.showAppMenu(app)
                            EditingMode.DELETE -> {
                                if (app.bookmarkUrl != null) {
                                    viewModel.deleteWebBookmark(app)
                                } else if (!app.packageName.endsWith(".portal")) {
                                    pendingResumeAppRestore = app.packageName to viewModel.findNeighborAppPackage(app.packageName)
                                    viewModel.uninstallApp(context, app)
                                }
                            }
                            EditingMode.HIDE -> viewModel.hideApp(app)
                            EditingMode.NONE -> {
                                if (reorderState != null) viewModel.moveAppToTarget(app)
                                else handleAppLaunchRequest(app)
                            }
                        }
                    },
                    onAppLongClick = { app ->
                        if (reorderState != null) {
                            viewModel.showAppMenu(app)
                        } else {
                            runKidsDoubleTapProtected("kids_app_menu_${app.packageName}") {
                                pendingKidsPinAction = { viewModel.showAppMenu(app) }
                            }
                        }
                    },
                    onNonAppFocused = { viewModel.onNonAppFocused() },
                    onAppFocused = { app ->
                        when (app.packageName) {
                            "com.minidownloader.portal" -> viewModel.onFocusColorChanged(0xFFE91E63.toInt())
                            "ps.salsa.store.portal" -> viewModel.onFocusColorChanged(0xFF8B5CF6.toInt())
                            else -> viewModel.onAppFocused(app)
                        }
                    }
                )
            } else {
            val totalWidth = maxWidth
            val horizontalPadding = 48.dp * 2
            val itemSpacing = 18.dp
            val cardHeight = (totalWidth - horizontalPadding - (itemSpacing * (appsPerRow - 1))) / appsPerRow * 0.5625f

            // Apply the user's selected starting offset (900, 700, 500, 300, 100 dp) directly via the top anchor spacer
            val topSpacerHeight = (appsTopOffset - 14).coerceAtLeast(0).dp

            // Invisible parked focus anchor at startup:
            // Keeps the cursor hidden ("لا يقف على أي مكان") at launch while routing the first D-Pad press
            // either Down to the bottom apps/channels row or Up/Left/Right/OK to the Top Bar.
            Box(
                modifier = Modifier
                    .size(1.dp)
                    .align(Alignment.TopCenter)
                    .focusRequester(startupParkFocusRequester)
                    .focusable(enabled = isStartupParked && !isReorderingActive)
                    .onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            when (event.key) {
                                Key.DirectionDown -> {
                                    focusFirstContentItem()
                                    true
                                }
                                Key.DirectionUp,
                                Key.DirectionLeft,
                                Key.DirectionRight -> {
                                    isStartupParked = false
                                    try {
                                        topBarFocusRequester.requestFocus()
                                    } catch (_: Exception) {}
                                    true
                                }
                                Key.DirectionCenter,
                                Key.Enter,
                                Key.NumPadEnter -> {
                                    if (numericZapBuffer.isNotEmpty()) {
                                        false
                                    } else {
                                        isStartupParked = false
                                        try {
                                            topBarFocusRequester.requestFocus()
                                        } catch (_: Exception) {}
                                        true
                                    }
                                }
                                else -> false
                            }
                        } else {
                            false
                        }
                    }
            )

            LaunchedEffect(
                isStartupParked,
                appsTopOffset,
                favoriteChannels.isNotEmpty(),
                showRecentApps,
                recentApps.isNotEmpty(),
                showLauncherPrompt
            ) {
                if (isStartupParked && !showLauncherPrompt) {
                    if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
                        try {
                            listState.scrollToItem(0, 0)
                        } catch (_: Exception) {}
                    }
                    kotlinx.coroutines.delay(50)
                    if (isStartupParked) {
                        try {
                            startupParkFocusRequester.requestFocus()
                        } catch (_: Exception) {}
                    }
                }
            }

            @OptIn(ExperimentalFoundationApi::class)
            CompositionLocalProvider(LocalBringIntoViewSpec provides gradualBringIntoViewSpec) {
                Column(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentPadding = PaddingValues(top = 0.dp, bottom = 36.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                    // Permanent index-0 anchor spacer so async loading of Favorite Channels or Recent Apps
                    // never shifts LazyColumn's firstVisibleItemIndex or shrinks the top clock.
                    item(key = "top_anchor_spacer", contentType = "spacer") {
                        Spacer(modifier = Modifier.height(topSpacerHeight))
                    }

                    if (displayChannels.isNotEmpty()) {
                        item(key = "fav_channels_section", contentType = "channels") {
                            Column(modifier = Modifier.padding(bottom = 12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 48.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.Star, null, tint = TvAccentGold, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.title_favorite_channels), color = TvTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    if (isIptvSectionLocked) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(Icons.Default.Lock, null, tint = TvAccentGold, modifier = Modifier.size(16.dp))
                                    }
                                }

                                val currentChannelReorder = channelReorderState
                                @OptIn(ExperimentalFoundationApi::class)
                                CompositionLocalProvider(LocalBringIntoViewSpec provides horizontalBringIntoViewSpec) {
                                    LazyRow(
                                        state = channelsRowState,
                                        contentPadding = PaddingValues(horizontal = 48.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        itemsIndexed(displayChannels, key = { _, channel -> channel.id }, contentType = { _, _ -> "fav_channel" }) { index, channel ->
                                            val isBeingReordered = channel.id == activeReorderChannelId
                                            val defaultFr = channelFocusRequesters.getOrPut(channel.id) { androidx.compose.ui.focus.FocusRequester() }
                                            
                                            FavoriteChannelCard(
                                                channel = channel,
                                                channelNumber = index + 1,
                                                cardSize = cardHeight.coerceAtLeast(100.dp),
                                                opacityPercent = glassOpacity,
                                                isHighlighted = isBeingReordered,
                                                focusRequester = defaultFr,
                                                modifier = if (index == 0 && activeReorderChannelId == null) {
                                                    Modifier.focusRequester(firstItemFocusRequester)
                                                } else {
                                                    Modifier
                                                },
                                                onClick = { 
                                                    if (currentChannelReorder != null || editingMode == EditingMode.MOVE) {
                                                        viewModel.moveChannelToTarget(channel)
                                                    } else if (editingMode != EditingMode.NONE) {
                                                        viewModel.startChannelReorder(channel)
                                                    } else {
                                                        handleIptvOpenRequest(channel.id)
                                                    }
                                                },
                                                onLongClick = {
                                                    viewModel.showChannelMenu(channel)
                                                },
                                                onFocused = {
                                                    isStartupParked = false
                                                    viewModel.onNonAppFocused()
                                                },
                                                onMoveLeft = { if (isRtl) viewModel.moveChannelRight() else viewModel.moveChannelLeft() },
                                                onMoveRight = { if (isRtl) viewModel.moveChannelLeft() else viewModel.moveChannelRight() },
                                                onRequestFocusUp = if (!isReorderingActive) {
                                                    {
                                                        scrollHomeToBottomIdle()
                                                        try {
                                                            topBarFocusRequester.requestFocus()
                                                        } catch (_: Exception) {}
                                                    }
                                                } else null
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val isRecentFirstSection = displayChannels.isEmpty() && showRecentApps && recentApps.isNotEmpty() && reorderState == null
                    if (showRecentApps && recentApps.isNotEmpty() && reorderState == null) {
                        item(key = "recent_apps_section", contentType = "recent") {
                            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 48.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.History, null, tint = TvAccentGold, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.home_recent_apps), color = TvTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }

                                @OptIn(ExperimentalFoundationApi::class)
                                CompositionLocalProvider(LocalBringIntoViewSpec provides horizontalBringIntoViewSpec) {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 48.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        itemsIndexed(recentApps, key = { _, app -> "recent_${app.packageName}" }, contentType = { _, _ -> "recent_app" }) { idx, app ->
                                            val recentFr = if (isRecentFirstSection && idx == 0) firstItemFocusRequester else remember { androidx.compose.ui.focus.FocusRequester() }
                                            AppItemCard(
                                                app = app,
                                                isHighlighted = false,
                                                focusRequester = recentFr,
                                                onRequestFocusUp = if (isRecentFirstSection) {
                                                    {
                                                        scrollHomeToBottomIdle()
                                                        try {
                                                            topBarFocusRequester.requestFocus()
                                                        } catch (_: Exception) {}
                                                    }
                                                } else null,
                                                opacityPercent = glassOpacity,
                                                modifier = Modifier.width((cardHeight.coerceAtLeast(100.dp)) * 1.77f),
                                                onClick = { handleAppLaunchRequest(app) },
                                                onLongClick = { viewModel.showAppMenu(app) },
                                                onFocused = {
                                                    isStartupParked = false
                                                    viewModel.onAppFocused(app)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val isAppsFirstSection = displayChannels.isEmpty() && !isRecentFirstSection
                    if (regularApps.isNotEmpty()) {
                        item(key = "apps_header", contentType = "header") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 48.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Default.Apps, null, tint = TvAccentGold, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.title_apps), color = TvTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                if (isAppsSectionLocked) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(Icons.Default.Lock, null, tint = TvAccentGold, modifier = Modifier.size(16.dp))
                                }
                                if (reorderState != null && reorderState?.items?.find { it.packageName == activeReorderPkg }?.section == AppSection.APPS) {
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(stringResource(R.string.reorder_mode_hint), color = TvAccentGold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    if (regularApps.isNotEmpty()) {

                        itemsIndexed(
                            items = regularAppRows,
                            key = { rowIndex, _ -> "app_row_$rowIndex" },
                            contentType = { _, _ -> "app_row" }
                        ) { rowIndex, rowApps ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 48.dp),
                                horizontalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                rowApps.forEachIndexed { colIndex, app ->
                                    androidx.compose.runtime.key(app.packageName) {
                                        val isBeingReordered = app.packageName == activeReorderPkg
                                        val defaultFr = focusRequesters.getOrPut(app.packageName) { androidx.compose.ui.focus.FocusRequester() }
                                        val isFirstAppItem = isAppsFirstSection && rowIndex == 0 && colIndex == 0
                                        AppItemCard(
                                            app = app,
                                            modifier = Modifier
                                                .weight(1f)
                                                .then(if (isFirstAppItem) Modifier.focusRequester(firstItemFocusRequester) else Modifier),
                                            isHighlighted = isBeingReordered,
                                            focusRequester = defaultFr,
                                            onRequestFocusUp = if (isAppsFirstSection && rowIndex == 0 && !isReorderingActive) {
                                                {
                                                    scrollHomeToBottomIdle()
                                                    try {
                                                        topBarFocusRequester.requestFocus()
                                                    } catch (_: Exception) {}
                                                }
                                            } else null,
                                            opacityPercent = glassOpacity,
                                            onClick = { 
                                                when (editingMode) {
                                                    EditingMode.MOVE -> viewModel.moveAppToTarget(app)
                                                    EditingMode.DELETE -> {
                                                        if (app.bookmarkUrl != null) {
                                                            viewModel.deleteWebBookmark(app)
                                                        } else if (!app.packageName.endsWith(".portal")) {
                                                            pendingResumeAppRestore = app.packageName to viewModel.findNeighborAppPackage(app.packageName)
                                                            viewModel.uninstallApp(context, app)
                                                        }
                                                    }
                                                    EditingMode.HIDE -> viewModel.hideApp(app)
                                                    EditingMode.OPTIONS -> viewModel.showAppMenu(app)
                                                    EditingMode.NONE -> {
                                                        if (reorderState != null) viewModel.moveAppToTarget(app)
                                                        else handleAppLaunchRequest(app)
                                                    }
                                                }
                                            },
                                            onLongClick = {
                                                viewModel.showAppMenu(app)
                                            },
                                            onMoveLeft = { if (isRtl) viewModel.moveAppRight() else viewModel.moveAppLeft() },
                                            onMoveRight = { if (isRtl) viewModel.moveAppLeft() else viewModel.moveAppRight() },
                                            onFocused = {
                                                isStartupParked = false
                                                when (app.packageName) {
                                                    "com.minidownloader.portal" -> viewModel.onFocusColorChanged(0xFFE91E63.toInt())
                                                    "ps.salsa.store.portal" -> viewModel.onFocusColorChanged(0xFF8B5CF6.toInt())
                                                    else -> viewModel.onAppFocused(app)
                                                }
                                            }
                                        )
                                    }
                                }
                                if (rowApps.size < clampedAppsPerRow) {
                                    repeat(clampedAppsPerRow - rowApps.size) { Spacer(modifier = Modifier.weight(1f)) }
                                }
                            }
                        }
                    }

                    if (webApps.isNotEmpty()) {
                        item(key = "web_header", contentType = "header") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(
                                    start = 48.dp,
                                    end = 48.dp,
                                    top = if (regularApps.isNotEmpty()) 14.dp else 2.dp,
                                    bottom = 2.dp
                                )
                            ) {
                                Icon(Icons.Default.Language, null, tint = TvAccentGold, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.title_web), color = TvTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                if (isWebSectionLocked) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(Icons.Default.Lock, null, tint = TvAccentGold, modifier = Modifier.size(16.dp))
                                }
                                if (reorderState != null && reorderState?.items?.find { it.packageName == activeReorderPkg }?.section == AppSection.WEB) {
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(stringResource(R.string.reorder_mode_hint), color = TvAccentGold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        val isWebFirstSection = isAppsFirstSection && regularApps.isEmpty()
                        itemsIndexed(
                            items = webRows,
                            key = { rowIndex, _ -> "web_row_$rowIndex" },
                            contentType = { _, _ -> "app_row" }
                        ) { rowIndex, rowWebApps ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 48.dp),
                                horizontalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                rowWebApps.forEachIndexed { colIndex, app ->
                                    androidx.compose.runtime.key(app.packageName) {
                                        val isBeingReordered = app.packageName == activeReorderPkg
                                        val defaultFr = focusRequesters.getOrPut(app.packageName) { androidx.compose.ui.focus.FocusRequester() }
                                        val isFirstWebItem = isWebFirstSection && rowIndex == 0 && colIndex == 0
                                        AppItemCard(
                                            app = app,
                                            modifier = Modifier
                                                .weight(1f)
                                                .then(if (isFirstWebItem) Modifier.focusRequester(firstItemFocusRequester) else Modifier),
                                            isHighlighted = isBeingReordered,
                                            focusRequester = defaultFr,
                                            onRequestFocusUp = if (isWebFirstSection && rowIndex == 0 && !isReorderingActive) {
                                                {
                                                    scrollHomeToBottomIdle()
                                                    try {
                                                        topBarFocusRequester.requestFocus()
                                                    } catch (_: Exception) {}
                                                }
                                            } else null,
                                            opacityPercent = glassOpacity,
                                            onClick = {
                                                when (editingMode) {
                                                    EditingMode.MOVE -> viewModel.moveAppToTarget(app)
                                                    EditingMode.DELETE -> {
                                                        if (app.bookmarkUrl != null) {
                                                            viewModel.deleteWebBookmark(app)
                                                        } else if (!app.packageName.endsWith(".portal")) {
                                                            pendingResumeAppRestore = app.packageName to viewModel.findNeighborAppPackage(app.packageName)
                                                            viewModel.uninstallApp(context, app)
                                                        }
                                                    }
                                                    EditingMode.HIDE -> viewModel.hideApp(app)
                                                    EditingMode.OPTIONS -> viewModel.showAppMenu(app)
                                                    EditingMode.NONE -> {
                                                        if (reorderState != null) viewModel.moveAppToTarget(app)
                                                        else handleAppLaunchRequest(app)
                                                    }
                                                }
                                            },
                                            onLongClick = {
                                                viewModel.showAppMenu(app)
                                            },
                                            onMoveLeft = { if (isRtl) viewModel.moveAppRight() else viewModel.moveAppLeft() },
                                            onMoveRight = { if (isRtl) viewModel.moveAppLeft() else viewModel.moveAppRight() },
                                            onFocused = {
                                                isStartupParked = false
                                                when (app.packageName) {
                                                    "com.minidownloader.portal" -> viewModel.onFocusColorChanged(0xFFE91E63.toInt())
                                                    "ps.salsa.store.portal" -> viewModel.onFocusColorChanged(0xFF8B5CF6.toInt())
                                                    else -> viewModel.onAppFocused(app)
                                                }
                                            }
                                        )
                                    }
                                }
                                if (rowWebApps.size < clampedAppsPerRow) {
                                    repeat(clampedAppsPerRow - rowWebApps.size) { Spacer(modifier = Modifier.weight(1f)) }
                                }
                            }
                        }
                    }

                    if (gameApps.isNotEmpty()) {
                        item(key = "games_header", contentType = "header") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(
                                    start = 48.dp,
                                    end = 48.dp,
                                    top = if (regularApps.isNotEmpty() || webApps.isNotEmpty()) 14.dp else 2.dp,
                                    bottom = 2.dp
                                )
                            ) {
                                Icon(Icons.Default.SportsEsports, null, tint = TvAccentGold, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.title_games), color = TvTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                if (isGamesSectionLocked) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(Icons.Default.Lock, null, tint = TvAccentGold, modifier = Modifier.size(16.dp))
                                }
                                if (reorderState != null && reorderState?.items?.find { it.packageName == activeReorderPkg }?.section == AppSection.GAMES) {
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(stringResource(R.string.reorder_mode_hint), color = TvAccentGold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        val isGamesFirstSection = isAppsFirstSection && regularApps.isEmpty() && webApps.isEmpty()
                        itemsIndexed(
                            items = gameRows,
                            key = { rowIndex, _ -> "game_row_$rowIndex" },
                            contentType = { _, _ -> "app_row" }
                        ) { rowIndex, rowGames ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 48.dp),
                                horizontalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                rowGames.forEachIndexed { colIndex, app ->
                                    androidx.compose.runtime.key(app.packageName) {
                                        val isBeingReordered = app.packageName == activeReorderPkg
                                        val defaultFr = focusRequesters.getOrPut(app.packageName) { androidx.compose.ui.focus.FocusRequester() }
                                        val isFirstGameItem = isGamesFirstSection && rowIndex == 0 && colIndex == 0
                                        AppItemCard(
                                            app = app,
                                            modifier = Modifier
                                                .weight(1f)
                                                .then(if (isFirstGameItem) Modifier.focusRequester(firstItemFocusRequester) else Modifier),
                                            isHighlighted = isBeingReordered,
                                            focusRequester = defaultFr,
                                            onRequestFocusUp = if (isGamesFirstSection && rowIndex == 0 && !isReorderingActive) {
                                                {
                                                    scrollHomeToBottomIdle()
                                                    try {
                                                        topBarFocusRequester.requestFocus()
                                                    } catch (_: Exception) {}
                                                }
                                            } else null,
                                            opacityPercent = glassOpacity,
                                            onClick = { 
                                                when (editingMode) {
                                                    EditingMode.MOVE -> viewModel.moveAppToTarget(app)
                                                    EditingMode.DELETE -> {
                                                        if (app.bookmarkUrl != null) {
                                                            viewModel.deleteWebBookmark(app)
                                                        } else if (!app.packageName.endsWith(".portal")) {
                                                            pendingResumeAppRestore = app.packageName to viewModel.findNeighborAppPackage(app.packageName)
                                                            viewModel.uninstallApp(context, app)
                                                        }
                                                    }
                                                    EditingMode.HIDE -> viewModel.hideApp(app)
                                                    EditingMode.OPTIONS -> viewModel.showAppMenu(app)
                                                    EditingMode.NONE -> {
                                                        if (reorderState != null) viewModel.moveAppToTarget(app)
                                                        else handleAppLaunchRequest(app)
                                                    }
                                                }
                                            },
                                            onLongClick = {
                                                viewModel.showAppMenu(app)
                                            },
                                            onMoveLeft = { if (isRtl) viewModel.moveAppRight() else viewModel.moveAppLeft() },
                                            onMoveRight = { if (isRtl) viewModel.moveAppLeft() else viewModel.moveAppRight() },
                                            onFocused = {
                                                isStartupParked = false
                                                when (app.packageName) {
                                                    "com.minidownloader.portal" -> viewModel.onFocusColorChanged(0xFFE91E63.toInt())
                                                    "ps.salsa.store.portal" -> viewModel.onFocusColorChanged(0xFF8B5CF6.toInt())
                                                    else -> viewModel.onAppFocused(app)
                                                }
                                            }
                                        )
                                    }
                                }
                                if (rowGames.size < clampedAppsPerRow) {
                                    repeat(clampedAppsPerRow - rowGames.size) { Spacer(modifier = Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }
            }
            }
            }

            if (showKidsSettingsPinPrompt) {
                val effectivePin = activeProfile.pin.ifBlank { appLockPin }
                AppLockPinDialog(
                    title = stringResource(R.string.settings_title),
                    subtitle = stringResource(R.string.kids_mode_settings_pin_subtitle),
                    expectedPin = effectivePin,
                    masterPin = masterAppLockPin,
                    onPinVerified = {
                        showKidsSettingsPinPrompt = false
                        onOpenSettings()
                    },
                    onDismiss = {
                        showKidsSettingsPinPrompt = false
                    }
                )
            }

            pendingKidsPinAction?.let { action ->
                val effectivePin = activeProfile.pin.ifBlank { appLockPin }
                AppLockPinDialog(
                    title = stringResource(R.string.profile_type_kids),
                    subtitle = stringResource(R.string.pin_enter_to_confirm),
                    expectedPin = effectivePin,
                    masterPin = masterAppLockPin,
                    onPinVerified = {
                        val runAction = action
                        pendingKidsPinAction = null
                        runAction()
                    },
                    onDismiss = {
                        pendingKidsPinAction = null
                    }
                )
            }

            pendingPermissionPinRequest?.let { (dialogTitle, action) ->
                val effectivePin = activeProfile.pin.ifBlank { appLockPin }
                AppLockPinDialog(
                    title = dialogTitle,
                    subtitle = stringResource(R.string.profile_section_locked_subtitle),
                    expectedPin = effectivePin,
                    masterPin = masterAppLockPin,
                    onPinVerified = {
                        val runAction = action
                        pendingPermissionPinRequest = null
                        runAction()
                    },
                    onDismiss = {
                        pendingPermissionPinRequest = null
                    }
                )
            }


            selectedAppForMenu?.let { app ->
                AppActionDialog(
                    app = app,
                    isReordering = reorderState != null,
                    onDismiss = { viewModel.dismissAppMenu(restoreFocus = true) },
                    onOpen = {
                        viewModel.dismissAppMenu(restoreFocus = false)
                        handleAppLaunchRequest(app)
                    },
                    onMove = { viewModel.startReorder(app) },
                    onConfirmMove = { viewModel.confirmReorder() },
                    onMoveToSection = { section -> viewModel.moveAppToSection(app, section) },
                    onToggleLock = {
                        viewModel.dismissAppMenu(restoreFocus = false)
                        pendingLockedAppForToggle = app
                    },
                    onHide = { viewModel.hideApp(app) },
                    onDeleteBookmark = { viewModel.deleteWebBookmark(app) },
                    onInfo = {
                        pendingResumeAppRestore = app.packageName to viewModel.findNeighborAppPackage(app.packageName)
                        viewModel.openAppInfo(context, app)
                    },
                    onUninstall = {
                        pendingResumeAppRestore = app.packageName to viewModel.findNeighborAppPackage(app.packageName)
                        viewModel.uninstallApp(context, app)
                    }
                )
            }

            selectedChannelForMenu?.let { channel ->
                ChannelActionDialog(
                    channel = channel,
                    isReordering = channelReorderState != null,
                    onDismiss = { viewModel.dismissChannelMenu(restoreFocus = true) },
                    onPlay = {
                        viewModel.dismissChannelMenu(restoreFocus = false)
                        handleIptvOpenRequest(channel.id)
                    },
                    onMove = { viewModel.startChannelReorder(channel) },
                    onConfirmMove = { viewModel.confirmChannelReorder() },
                    onRemoveFavorite = { viewModel.toggleFavorite(channel) }
                )
            }

            pendingLockedAppForLaunch?.let { lockedApp ->
                val effectivePin = activeProfile.pin.ifBlank { appLockPin }
                AppLockPinDialog(
                    title = lockedApp.label,
                    subtitle = stringResource(R.string.pin_enter_to_open),
                    expectedPin = effectivePin,
                    masterPin = masterAppLockPin,
                    onPinVerified = {
                        val target = lockedApp
                        pendingLockedAppForLaunch = null
                        executeAppOpen(target)
                    },
                    onDismiss = {
                        val pkg = lockedApp.packageName
                        pendingLockedAppForLaunch = null
                        viewModel.requestAppFocusRestore(primaryPackage = pkg)
                    }
                )
            }

            if (showLockedIptvPinPrompt) {
                val effectivePin = activeProfile.pin.ifBlank { appLockPin }
                AppLockPinDialog(
                    title = stringResource(R.string.iptv_title),
                    subtitle = stringResource(R.string.profile_section_locked_subtitle),
                    expectedPin = effectivePin,
                    masterPin = masterAppLockPin,
                    onPinVerified = {
                        val targetChId = pendingLockedIptvChannelId
                        showLockedIptvPinPrompt = false
                        pendingLockedIptvChannelId = null
                        onOpenIptv(targetChId)
                    },
                    onDismiss = {
                        showLockedIptvPinPrompt = false
                        pendingLockedIptvChannelId = null
                    }
                )
            }

            if (showProfileSwitcher) {
                ProfileSwitcherDialog(
                    preVerifiedProfileId = profileSwitcherPreVerifiedProfileId,
                    onDismiss = {
                        showProfileSwitcher = false
                        profileSwitcherPreVerifiedProfileId = null
                    }
                )
            }

            pendingLockedAppForToggle?.let { targetApp ->
                val effectivePin = activeProfile.pin.ifBlank { appLockPin }
                if (effectivePin.isEmpty()) {
                    AppLockPinSetupDialog(
                        title = stringResource(R.string.action_lock_app),
                        currentPin = "",
                        masterPin = masterAppLockPin,
                        isRemovalMode = false,
                        onPinSaved = { newPin ->
                            val appToToggle = targetApp
                            pendingLockedAppForToggle = null
                            if (newPin.isNotEmpty()) {
                                viewModel.setAppLockPin(newPin)
                                viewModel.toggleAppLock(appToToggle)
                            }
                        },
                        onDismiss = {
                            val pkg = targetApp.packageName
                            pendingLockedAppForToggle = null
                            viewModel.requestAppFocusRestore(primaryPackage = pkg)
                        }
                    )
                } else {
                    AppLockPinDialog(
                        title = stringResource(if (targetApp.isLocked) R.string.action_unlock_app else R.string.action_lock_app),
                        subtitle = stringResource(R.string.pin_enter_to_confirm),
                        expectedPin = effectivePin,
                        masterPin = masterAppLockPin,
                        onPinVerified = {
                            val appToToggle = targetApp
                            pendingLockedAppForToggle = null
                            viewModel.toggleAppLock(appToToggle)
                        },
                        onDismiss = {
                            val pkg = targetApp.packageName
                            pendingLockedAppForToggle = null
                            viewModel.requestAppFocusRestore(primaryPackage = pkg)
                        }
                    )
                }
            }

            if (showUniversalSearch) {
                val searchableChannels = remember(favoriteChannels, allChannels, isIptvSectionHidden) {
                    if (isIptvSectionHidden) emptyList()
                    else (favoriteChannels + allChannels).distinctBy { it.id }
                }
                UniversalSearchDialog(
                    apps = regularApps + webApps + gameApps,
                    channels = searchableChannels,
                    autoStartVoice = autoStartVoiceInSearch,
                    voiceTriggerTick = localVoiceTick,
                    onSelectApp = { app -> handleAppLaunchRequest(app) },
                    onSelectChannel = { ch -> handleIptvOpenRequest(ch.id) },
                    onOpenSettings = { handleSettingsOpenRequest() },
                    isSettingsAllowed = !isSettingsHidden,
                    onOpenIptv = { handleIptvOpenRequest(null) },
                    onDismiss = {
                        showUniversalSearch = false
                        autoStartVoiceInSearch = false
                    }
                )
            }

            if (showControlCenter && !isSettingsHidden) {
                QuickControlCenterDialog(
                    is24hFormat = isClock24h,
                    isDynamicBg = isDynamicBg,
                    onToggleClock24h = { viewModel.toggleClock24h() },
                    onToggleDynamicBg = { viewModel.toggleDynamicBg() },
                    onOpenAmbientMode = { showAmbientMode = true },
                    onOpenSearch = {
                        autoStartVoiceInSearch = true
                        localVoiceTick++
                        showUniversalSearch = true
                    },
                    onOpenSettings = onOpenSettings,
                    onOpenProfiles = {
                        profileSwitcherPreVerifiedProfileId = null
                        showProfileSwitcher = true
                    },
                    onOpenIptv = { handleIptvOpenRequest(null) },
                    onDismiss = { showControlCenter = false }
                )
            }

            // Top Bar Overlay (Standard / Admin Profiles Only — Kids Mode renders KidsTopBar inside KidsModeHomeContent)
            val isCurrentlyEditing = editingMode != EditingMode.NONE || reorderState != null || channelReorderState != null
            BackHandler(enabled = isCurrentlyEditing || !isStartupParked) {
                if (isCurrentlyEditing) {
                    if (reorderState != null) viewModel.confirmReorder()
                    if (channelReorderState != null) viewModel.confirmChannelReorder()
                    viewModel.setEditingMode(EditingMode.NONE)
                } else {
                    isStartupParked = true
                    viewModel.onNonAppFocused()
                    scrollHomeToBottomIdle()
                    try {
                        startupParkFocusRequester.requestFocus()
                    } catch (_: Exception) {}
                }
            }
            if (!activeProfile.isKidsProfile) {
                val hasActiveProfilePin = activeProfile.pin.ifBlank { appLockPin }.isNotEmpty()
                TvTopBar(
                    is24hFormat = isClock24h,
                    showSeconds = isClockSecondsEnabled,
                    clockSize = clockSize,
                    dateFormatStyle = dateFormatStyle,
                    greetingMode = greetingMode,
                    customGreetingText = customGreetingText,
                    onOpenSettings = { handleSettingsOpenRequest() },
                    onOpenIptv = { handleIptvOpenRequest(null) },
                    onOpenProfiles = {
                        profileSwitcherPreVerifiedProfileId = null
                        showProfileSwitcher = true
                    },
                    isIptvHidden = isIptvSectionHidden,
                    isSettingsHidden = isSettingsHidden,
                    isSettingsLocked = isSettingsLocked && hasActiveProfilePin,
                    isLiveUiLocked = isLiveUiLocked && hasActiveProfilePin,
                    onOpenSearch = {
                        autoStartVoiceInSearch = false
                        showUniversalSearch = true
                    },
                    onOpenControlCenter = if (isSettingsHidden) null else ({ handleControlCenterOpenRequest() }),
                    onOpenLiveUiSettings = if (isLiveUiHidden) null else ({ handleLiveUiSettingsToggleRequest() }),
                    onOpenWeather = onOpenWeather,
                    onOpenEconomic = onOpenEconomic,
                    onOpenFootball = onOpenFootball,
                    onOpenNews = onOpenNews,
                    isScrolled = isScrolled,
                    hideTechInfoBar = isScrolled || isAppsRaisedUp,
                    isEditingMode = isCurrentlyEditing,
                    onToggleEditMode = {
                        if (isCurrentlyEditing) {
                            if (reorderState != null) viewModel.confirmReorder()
                            if (channelReorderState != null) viewModel.confirmChannelReorder()
                            viewModel.setEditingMode(EditingMode.NONE)
                        } else {
                            viewModel.setEditingMode(EditingMode.MOVE)
                            focusFirstContentItem()
                        }
                    },
                    onNonAppFocused = {
                        if (!isBlockingTopBarFocus) {
                            viewModel.onNonAppFocused()
                            if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
                                scrollHomeToBottomIdle()
                            }
                        }
                    },
                    onRequestFocusDown = {
                        focusFirstContentItem()
                    },
                    focusRequester = topBarFocusRequester,
                    canFocusButtons = !isBlockingTopBarFocus && !showLiveUiSettings,
                    glassOpacity = glassOpacity,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }

            // Bottom Floating Edit / Reorder Mode Banner with Mobile Touch Reorder Controls
            AnimatedVisibility(
                visible = isCurrentlyEditing && !showLiveUiSettings,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFF0A0F1E).copy(alpha = 0.96f))
                        .border(1.2.dp, TvAccentGold.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenWith,
                        contentDescription = null,
                        tint = TvAccentGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (reorderState != null || channelReorderState != null) {
                            stringResource(R.string.reorder_mode_hint)
                        } else {
                            stringResource(R.string.edit_mode_move_hint)
                        },
                        color = TvTextPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (reorderState != null || channelReorderState != null) {
                        val isAppMove = reorderState != null
                        // Touch Left button
                        Box(
                            modifier = Modifier
                                .testTag("reorder_touch_left")
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                .clickable {
                                    if (isAppMove) {
                                        if (isRtl) viewModel.moveAppRight() else viewModel.moveAppLeft()
                                    } else {
                                        if (isRtl) viewModel.moveChannelRight() else viewModel.moveChannelLeft()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_move),
                                tint = TvAccentGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        if (isAppMove) {
                            // Touch Up button
                            Box(
                                modifier = Modifier
                                    .testTag("reorder_touch_up")
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                    .clickable { viewModel.moveAppUp() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = stringResource(R.string.action_move),
                                    tint = TvAccentGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Touch Down button
                            Box(
                                modifier = Modifier
                                    .testTag("reorder_touch_down")
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                    .clickable { viewModel.moveAppDown() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = stringResource(R.string.action_move),
                                    tint = TvAccentGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Touch Right button
                        Box(
                            modifier = Modifier
                                .testTag("reorder_touch_right")
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                .clickable {
                                    if (isAppMove) {
                                        if (isRtl) viewModel.moveAppLeft() else viewModel.moveAppRight()
                                    } else {
                                        if (isRtl) viewModel.moveChannelLeft() else viewModel.moveChannelRight()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = stringResource(R.string.action_move),
                                tint = TvAccentGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Touch Confirm / Save button
                        Row(
                            modifier = Modifier
                                .testTag("reorder_touch_confirm")
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFF16A34A))
                                .border(1.dp, Color(0xFF4ADE80), RoundedCornerShape(18.dp))
                                .clickable {
                                    if (isAppMove) viewModel.confirmReorder()
                                    else viewModel.confirmChannelReorder()
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = stringResource(R.string.action_confirm_move),
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.action_confirm_move),
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Bottom Floating Live UI Settings HUD
            AnimatedVisibility(
                visible = showLiveUiSettings && !isLiveUiHidden,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                LiveUiSettingsOverlay(
                    onEnsureTopVisible = {
                        if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
                            scrollHomeToBottomIdle()
                        }
                    },
                    onDismiss = {
                        showLiveUiSettings = false
                    },
                    onOpenWeather = onOpenWeather,
                    onOpenSettings = if (isSettingsHidden) null else ({ handleSettingsOpenRequest() })
                )
            }

            // Numeric Channel Zapping OSD Badge (0-9 from Home Screen)
            val homeZapResolution = if (numericZapBuffer.isNotEmpty()) {
                ps.salsa.tvlauncher.ui.iptv.resolveNumericChannelTarget(
                    digits = numericZapBuffer,
                    primaryChannels = favoriteChannels,
                    fallbackAllChannels = allChannels
                )
            } else {
                null
            }
            val homeZapSourceHint = when {
                homeZapResolution?.channel == null -> null
                favoriteChannels.isNotEmpty() && !homeZapResolution.matchedFromFallback -> homeZapFavLabel
                else -> homeZapAllLabel
            }
            ps.salsa.tvlauncher.ui.iptv.ChannelZappingOsdBadge(
                digits = numericZapBuffer,
                resolution = homeZapResolution,
                sourceHint = homeZapSourceHint,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(horizontal = 36.dp, vertical = 28.dp)
            )

            AnimatedVisibility(
                visible = homeZapToast != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 24.dp)
            ) {
                homeZapToast?.let { msg ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xE80A101E))
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = msg,
                            color = TvTextPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            KidsDoubleTapToastPill(
                visible = kidsDoubleTapHintVisible && activeProfile.isKidsProfile,
                message = stringResource(R.string.kids_mode_double_tap_hint),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 32.dp, vertical = 28.dp)
            )
        }
        }

        if (showAmbientMode) {
            AmbientScreensaverOverlay(
                is24hFormat = isClock24h,
                auroraColors = viewModel.defaultAuroraColors,
                screensaverMode = screensaverMode,
                screensaverClockTheme = screensaverClockTheme,
                screensaverVideoId = screensaverVideo,
                wallpaperMode = if (screensaverWallpaper == "current") wallpaperMode else "custom",
                customWallpaperUrl = if (screensaverWallpaper == "current") customWallpaperUrl else screensaverWallpaper,
                isKidsProfile = activeProfile.isKidsProfile,
                activeKidsThemeId = activeProfile.kidsThemeId,
                activeKidsWallpaperUri = activeProfile.kidsWallpaperUri,
                onDismiss = {
                    lastInteractionTime.set(System.currentTimeMillis())
                    showAmbientMode = false
                }
            )
        }
    }
}

@Composable
private fun IsolatedHomeBackground(
    viewModel: HomeViewModel,
    isDynamicBg: Boolean,
    wallpaperMode: String,
    customWallpaperUrl: String,
    wallpaperVisibility: Int,
    isActive: Boolean = true
) {
    val focusedColor by viewModel.focusedColor.collectAsStateWithLifecycle()
    val auroraColors by viewModel.auroraColors.collectAsStateWithLifecycle()

    DynamicBackground(
        targetColorInt = focusedColor,
        auroraColors = auroraColors,
        isEnabled = isDynamicBg,
        wallpaperMode = wallpaperMode,
        customWallpaperUrl = customWallpaperUrl,
        wallpaperVisibility = wallpaperVisibility,
        isActive = isActive
    ) {}
}
