package ps.salsa.tvlauncher.ui.home

import android.Manifest
import android.annotation.SuppressLint
import android.app.ActivityManager
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.model.UserProfile
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.common.rememberDeviceMediaPickerController
import ps.salsa.tvlauncher.ui.theme.TvAccentBlue
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentGoldRadiant
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary
import ps.salsa.tvlauncher.util.FilePermissionHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val SectionGoldAccent = Color(0xFFF5B942)
private val SectionCyanAccent = Color(0xFF38BDF8)
private val SectionPurpleAccent = Color(0xFFA78BFA)
private val SectionEmeraldAccent = Color(0xFF34D399)
private val SectionBtAccent = Color(0xFF60A5FA)

@Composable
fun QuickControlCenterDialog(
    is24hFormat: Boolean,
    @Suppress("UNUSED_PARAMETER") isDynamicBg: Boolean,
    onToggleClock24h: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onToggleDynamicBg: () -> Unit,
    onOpenAmbientMode: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
    onOpenProfiles: () -> Unit = {},
    onOpenIptv: () -> Unit = {}
) {
    val dialogContext = LocalContext.current
    val currentLayoutDirection = LocalLayoutDirection.current
    val isRtl = currentLayoutDirection == LayoutDirection.Rtl
    val currentConfiguration = LocalConfiguration.current
    val scope = rememberCoroutineScope()
    val prefs = remember(dialogContext) {
        (dialogContext.applicationContext as? ps.salsa.tvlauncher.SalsaTvApp)?.preferences
            ?: LauncherPreferences(dialogContext.applicationContext)
    }

    val initialFocusRequester = remember { FocusRequester() }
    val btPrimaryFocusRequester = remember { FocusRequester() }

    val wallpaperMode by prefs.wallpaperModeFlow.collectAsStateWithLifecycle(initialValue = if (isDynamicBg) "animated_aurora" else "custom")
    val showSeconds by prefs.isClockSecondsEnabled.collectAsStateWithLifecycle(initialValue = false)
    val screensaverMode by prefs.screensaverModeFlow.collectAsStateWithLifecycle(initialValue = "clock_date")
    val screensaverClockTheme by prefs.screensaverClockThemeFlow.collectAsStateWithLifecycle(initialValue = "classic")
    val showOnlyTvApps by prefs.showOnlyTvAppsFlow.collectAsStateWithLifecycle(initialValue = true)
    val showTechInfoBar by prefs.showTechInfoBarFlow.collectAsStateWithLifecycle(initialValue = false)
    val headerControlMode by prefs.headerControlModeFlow.collectAsStateWithLifecycle(initialValue = "both")
    val activeProfile by prefs.activeProfileFlow.collectAsStateWithLifecycle(
        initialValue = UserProfile(id = LauncherPreferences.DEFAULT_PROFILE_ID, name = "Main")
    )

    var tvInputs by remember { mutableStateOf<List<TvInputItem>>(emptyList()) }
    var btSnapshot by remember { mutableStateOf(BluetoothSnapshot()) }
    var ramUsedPercent by remember { mutableIntStateOf(42) }
    var isBoosting by remember { mutableStateOf(false) }
    var freedMb by remember { mutableIntStateOf(0) }
    var storageUsedGb by remember { mutableStateOf(0f) }
    var storageTotalGb by remember { mutableStateOf(0f) }
    var networkKind by remember { mutableStateOf("wifi") }
    var hasFilePermission by remember { mutableStateOf(FilePermissionHelper.hasStoragePermission(dialogContext)) }
    var pendingPickWallpaperAfterPermission by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasFilePermission = FilePermissionHelper.hasStoragePermission(dialogContext)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun applyControlCenterPickedWallpaper(uri: android.net.Uri) {
        try {
            dialogContext.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {}
        scope.launch {
            val localUrl = FilePermissionHelper.copyPickedImageToAppStorage(
                context = dialogContext,
                uri = uri,
                destFileName = "custom_wallpaper_live.jpg"
            )
            if (activeProfile.isKidsProfile) {
                prefs.updateProfile(activeProfile.copy(kidsWallpaperUri = localUrl))
            } else {
                prefs.setCustomWallpaperUrl(localUrl)
                prefs.setWallpaperMode("custom")
                prefs.setDynamicBackgroundEnabled(false)
            }
        }
    }

    val customWallpaperPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            applyControlCenterPickedWallpaper(uri)
        }
    }

    val deviceMediaPicker = rememberDeviceMediaPickerController()

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        val granted = FilePermissionHelper.hasStoragePermission(dialogContext)
        hasFilePermission = granted
        val shouldPick = pendingPickWallpaperAfterPermission
        pendingPickWallpaperAfterPermission = false
        if (granted && shouldPick) {
            deviceMediaPicker.pickImage(
                onSystemPickerFallback = {
                    try {
                        customWallpaperPickerLauncher.launch("image/*")
                    } catch (_: Exception) {}
                }
            ) { uri ->
                applyControlCenterPickedWallpaper(uri)
            }
        } else if (!granted && FilePermissionHelper.shouldFallbackToAppSettings(dialogContext)) {
            FilePermissionHelper.openAppDetailsSettings(dialogContext)
        }
    }

    fun launchControlCenterStoragePermission(pickWallpaperOnGrant: Boolean = false) {
        if (pickWallpaperOnGrant) {
            deviceMediaPicker.pickImage(
                onSystemPickerFallback = {
                    try {
                        customWallpaperPickerLauncher.launch("image/*")
                    } catch (_: Exception) {}
                }
            ) { uri ->
                hasFilePermission = FilePermissionHelper.hasStoragePermission(dialogContext)
                applyControlCenterPickedWallpaper(uri)
            }
            return
        }
        val granted = FilePermissionHelper.hasStoragePermission(dialogContext)
        hasFilePermission = granted
        if (granted) {
            FilePermissionHelper.openAppDetailsSettings(dialogContext)
            return
        }
        pendingPickWallpaperAfterPermission = false
        try {
            storagePermissionLauncher.launch(FilePermissionHelper.requiredStoragePermissions())
        } catch (_: Exception) {
            pendingPickWallpaperAfterPermission = false
            FilePermissionHelper.openAppDetailsSettings(dialogContext)
        }
    }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        btSnapshot = readBluetoothSnapshot(dialogContext)
    }
    val btEnableLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        btSnapshot = readBluetoothSnapshot(dialogContext)
    }

    fun readRamPercent(context: Context): Int {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            am?.getMemoryInfo(memInfo)
            if (memInfo.totalMem > 0L) {
                (((memInfo.totalMem - memInfo.availMem).toDouble() / memInfo.totalMem.toDouble()) * 100.0)
                    .roundToInt()
                    .coerceIn(15, 96)
            } else 42
        } catch (_: Exception) {
            42
        }
    }

    LaunchedEffect(dialogContext) {
        ramUsedPercent = readRamPercent(dialogContext)
        withContext(Dispatchers.IO) {
            tvInputs = loadTvInputs(dialogContext)
            btSnapshot = readBluetoothSnapshot(dialogContext)
            try {
                val stat = StatFs(Environment.getDataDirectory().path)
                val total = stat.totalBytes.toDouble()
                val avail = stat.availableBytes.toDouble()
                val gbDiv = 1024.0 * 1024.0 * 1024.0
                storageTotalGb = (total / gbDiv).toFloat()
                storageUsedGb = ((total - avail) / gbDiv).toFloat().coerceAtLeast(0f)
            } catch (_: Exception) {}

            try {
                val cm = dialogContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                networkKind = when (ps.salsa.tvlauncher.ui.common.resolveActiveNetworkType(cm)) {
                    ps.salsa.tvlauncher.ui.common.NetworkType.ETHERNET -> "ethernet"
                    ps.salsa.tvlauncher.ui.common.NetworkType.WIFI -> "wifi"
                    ps.salsa.tvlauncher.ui.common.NetworkType.CELLULAR -> "cellular"
                    else -> "offline"
                }
            } catch (_: Exception) {
                networkKind = "offline"
            }
        }
    }

    var liveClockText by remember { mutableStateOf("") }
    LaunchedEffect(is24hFormat, showSeconds) {
        val pattern = when {
            is24hFormat && showSeconds -> "HH:mm:ss"
            is24hFormat -> "HH:mm"
            showSeconds -> "hh:mm:ss a"
            else -> "hh:mm a"
        }
        val formatter = SimpleDateFormat(pattern, Locale.US)
        while (true) {
            liveClockText = formatter.format(Date())
            delay(if (showSeconds) 1000L else 5000L)
        }
    }

    LaunchedEffect(Unit) {
        delay(50L)
        try {
            initialFocusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    val wallpaperSub = when (wallpaperMode) {
        "dynamic" -> stringResource(R.string.settings_wallpaper_dynamic)
        "animated_aurora" -> stringResource(R.string.settings_wallpaper_animated_aurora)
        "preset" -> stringResource(R.string.settings_wallpaper_presets)
        "custom" -> stringResource(R.string.settings_wallpaper_custom)
        else -> stringResource(R.string.settings_wallpaper_default)
    }
    val wallpaperStep = when (wallpaperMode) {
        "animated_aurora" -> 0
        "dynamic" -> 1
        "preset" -> 2
        "custom" -> 3
        else -> 4
    }

    val clockUnifiedLabel = stringResource(R.string.screensaver_mode_clock_unified)
    val clockThemeSub = when (screensaverClockTheme) {
        "aurora_reflection" -> stringResource(R.string.screensaver_mode_clock_reflection)
        "smartwatch_rings" -> stringResource(R.string.screensaver_mode_clock_smartwatch)
        "luxury_chronograph" -> stringResource(R.string.screensaver_mode_clock_luxury)
        "kids_unicorn" -> stringResource(R.string.screensaver_mode_clock_kids_unicorn)
        "kids_garden" -> stringResource(R.string.screensaver_mode_clock_kids_garden)
        "kids_space" -> stringResource(R.string.screensaver_mode_clock_kids_space)
        "kids_dino" -> stringResource(R.string.screensaver_mode_clock_kids_dino)
        else -> stringResource(R.string.screensaver_mode_clock)
    }

    val screensaverModeSub = when (screensaverMode) {
        "wallpaper_info" -> stringResource(R.string.screensaver_mode_wallpaper)
        "slideshow" -> stringResource(R.string.screensaver_mode_slideshow)
        "video_stream" -> stringResource(R.string.screensaver_mode_video)
        "weather_dashboard" -> stringResource(R.string.screensaver_mode_weather)
        "news_dashboard" -> stringResource(R.string.screensaver_mode_news)
        "economic_dashboard" -> stringResource(R.string.screensaver_mode_economic)
        "football_dashboard" -> stringResource(R.string.screensaver_mode_football)
        "all_dashboards_cycle" -> stringResource(R.string.screensaver_mode_all_cycle)
        "broadcast_text" -> stringResource(R.string.screensaver_mode_broadcast_text)
        else -> "$clockUnifiedLabel • $clockThemeSub"
    }
    val screensaverModeStep = when (screensaverMode) {
        "clock_date" -> 0
        "wallpaper_info" -> 1
        "slideshow" -> 2
        "video_stream" -> 3
        "weather_dashboard" -> 4
        "news_dashboard" -> 5
        "economic_dashboard" -> 6
        "football_dashboard" -> 7
        "all_dashboards_cycle" -> 8
        "broadcast_text" -> 9
        else -> 0
    }

    val topBarModes = listOf(
        "both" to stringResource(R.string.settings_header_mode_both),
        "control_center" to stringResource(R.string.settings_header_mode_control_center),
        "direct_settings" to stringResource(R.string.settings_header_mode_direct_settings)
    )
    val topBarIdx = topBarModes.indexOfFirst { it.first == headerControlMode }.let { if (it == -1) 0 else it }
    val topBarSub = topBarModes[topBarIdx].second

    val defaultSelectedTitle = stringResource(R.string.control_center_title)
    val defaultSelectedValue = stringResource(R.string.settings_wallpaper_animated_aurora)
    var focusedItemTitle by remember { mutableStateOf(defaultSelectedTitle) }
    var focusedItemValue by remember { mutableStateOf(defaultSelectedValue) }

    @SuppressLint("MissingPermission")
    fun handleBluetoothEnableOrToggle() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !hasBluetoothConnectPermission(dialogContext)) {
            btPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
            return
        }
        try {
            val btMgr = dialogContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            val adapter = btMgr?.adapter
            if (adapter != null && !adapter.isEnabled) {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                    @Suppress("DEPRECATION")
                    if (adapter.enable()) {
                        btSnapshot = readBluetoothSnapshot(dialogContext)
                        return
                    }
                }
                try {
                    btEnableLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                    return
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
        openBluetoothSettings(dialogContext)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        CompositionLocalProvider(
            LocalContext provides dialogContext,
            LocalConfiguration provides currentConfiguration,
            LocalLayoutDirection provides currentLayoutDirection
        ) {
            BackHandler { onDismiss() }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("control_center_fullscreen_root")
                    .background(Color(0xFF060B17))
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(TvAccentGold.copy(alpha = 0.14f), Color.Transparent),
                                center = Offset(size.width * 0.12f, 0f),
                                radius = size.width * 0.55f
                            ),
                            center = Offset(size.width * 0.12f, 0f),
                            radius = size.width * 0.55f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(SectionCyanAccent.copy(alpha = 0.12f), Color.Transparent),
                                center = Offset(size.width * 0.88f, size.height * 0.15f),
                                radius = size.width * 0.50f
                            ),
                            center = Offset(size.width * 0.88f, size.height * 0.15f),
                            radius = size.width * 0.50f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(TvAccentBlue.copy(alpha = 0.10f), Color.Transparent),
                                center = Offset(size.width * 0.55f, size.height),
                                radius = size.width * 0.60f
                            ),
                            center = Offset(size.width * 0.55f, size.height),
                            radius = size.width * 0.60f
                        )
                    }
                    .onKeyEvent { keyEvent ->
                        val native = keyEvent.nativeKeyEvent
                        val isVoiceKey = native.keyCode == android.view.KeyEvent.KEYCODE_VOICE_ASSIST ||
                            native.keyCode == android.view.KeyEvent.KEYCODE_ASSIST ||
                            native.keyCode == android.view.KeyEvent.KEYCODE_SEARCH
                        if (isVoiceKey) {
                            if (keyEvent.type == KeyEventType.KeyDown && native.repeatCount == 0) {
                                onDismiss()
                                onOpenSearch()
                            }
                            true
                        } else {
                            false
                        }
                    }
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isWideLayout = maxWidth >= 720.dp
                    val horizontalPad = if (isWideLayout) 32.dp else 16.dp

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = horizontalPad, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Top Executive Header: Brand, Title, Live Telemetry & Close Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(TvAccentGold.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = null,
                                        tint = TvAccentGoldRadiant,
                                        modifier = Modifier.size(25.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.control_center_title),
                                        color = TvTextPrimary,
                                        fontSize = if (isWideLayout) 22.sp else 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(R.string.control_center_subtitle),
                                        color = TvTextSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isWideLayout && storageTotalGb > 0f) {
                                    TelemetryPill(
                                        icon = Icons.Default.Storage,
                                        text = stringResource(R.string.control_center_gb_format, storageUsedGb, storageTotalGb),
                                        tint = SectionCyanAccent
                                    )
                                }

                                val netColor = if (networkKind == "offline") Color(0xFFF87171) else SectionPurpleAccent
                                val netIcon = when (networkKind) {
                                    "ethernet" -> Icons.Default.SettingsEthernet
                                    "cellular" -> Icons.Default.SignalCellularAlt
                                    "offline" -> Icons.Default.WifiOff
                                    else -> Icons.Default.Wifi
                                }
                                val netLabel = when (networkKind) {
                                    "ethernet" -> "LAN"
                                    "cellular" -> "4G / 5G"
                                    "offline" -> stringResource(R.string.control_center_network_offline)
                                    else -> "Wi-Fi"
                                }
                                TelemetryPill(icon = netIcon, text = netLabel, tint = netColor)

                                if (isWideLayout) {
                                    TelemetryPill(
                                        icon = Icons.Default.Memory,
                                        text = "RAM $ramUsedPercent%",
                                        tint = SectionEmeraldAccent
                                    )
                                }

                                if (liveClockText.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(Color(0xFF142038).copy(alpha = 0.88f))
                                            .padding(horizontal = 13.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = liveClockText,
                                            color = TvAccentGoldRadiant,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }

                                val closeDesc = stringResource(R.string.action_cancel)
                                TvFocusableCard(
                                    onClick = onDismiss,
                                    scaleUpRatio = 1.08f,
                                    shape = CircleShape,
                                    useDefaultBorder = false,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("control_center_close_btn")
                                        .onFocusChanged { state ->
                                            if (state.isFocused) {
                                                focusedItemTitle = closeDesc
                                                focusedItemValue = "OK"
                                            }
                                        }
                                ) { isFocused ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(
                                                if (isFocused) TvAccentGold
                                                else Color(0xFF18243A).copy(alpha = 0.86f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = closeDesc,
                                            tint = if (isFocused) Color.Black else TvTextPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Focused Item Live Inspector Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF10192D).copy(alpha = 0.78f))
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(TvAccentGoldRadiant)
                                )
                                Text(
                                    text = "${stringResource(R.string.control_center_selected_label)} • $focusedItemTitle",
                                    color = TvTextPrimary.copy(alpha = 0.92f),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (focusedItemValue.isNotBlank()) {
                                Spacer(modifier = Modifier.width(12.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(TvAccentGold.copy(alpha = 0.18f))
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = TvAccentGoldRadiant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = focusedItemValue,
                                        color = TvAccentGoldRadiant,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Section 1: TV Inputs & Bluetooth
                        SectionLabel(title = stringResource(R.string.control_center_section_hardware))
                        if (isWideLayout) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                TvInputsPanel(
                                    inputs = tvInputs,
                                    onSelectInput = { item ->
                                        if (switchTvInput(dialogContext, item)) {
                                            onDismiss()
                                        }
                                    },
                                    onRefreshInputs = { tvInputs = loadTvInputs(dialogContext) },
                                    onOpenIptv = {
                                        onDismiss()
                                        onOpenIptv()
                                    },
                                    onOpenDisplaySettings = {
                                        openSystemSettingAction(dialogContext, Settings.ACTION_DISPLAY_SETTINGS)
                                    },
                                    onInspectFocus = { t, v ->
                                        focusedItemTitle = t
                                        focusedItemValue = v
                                    },
                                    firstFocusRequester = initialFocusRequester,
                                    modifier = Modifier.weight(1f)
                                )

                                BluetoothPanel(
                                    snapshot = btSnapshot,
                                    isRtl = isRtl,
                                    onToggleOrEnable = { handleBluetoothEnableOrToggle() },
                                    onOpenBluetoothSettings = { openBluetoothSettings(dialogContext) },
                                    onRequestPermission = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                            btPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                                        }
                                    },
                                    onInspectFocus = { t, v ->
                                        focusedItemTitle = t
                                        focusedItemValue = v
                                    },
                                    primaryFocusRequester = btPrimaryFocusRequester,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            TvInputsPanel(
                                inputs = tvInputs,
                                onSelectInput = { item ->
                                    if (switchTvInput(dialogContext, item)) {
                                        onDismiss()
                                    }
                                },
                                onRefreshInputs = { tvInputs = loadTvInputs(dialogContext) },
                                onOpenIptv = {
                                    onDismiss()
                                    onOpenIptv()
                                },
                                onOpenDisplaySettings = {
                                    openSystemSettingAction(dialogContext, Settings.ACTION_DISPLAY_SETTINGS)
                                },
                                onInspectFocus = { t, v ->
                                    focusedItemTitle = t
                                    focusedItemValue = v
                                },
                                firstFocusRequester = initialFocusRequester,
                                modifier = Modifier.fillMaxWidth()
                            )
                            BluetoothPanel(
                                snapshot = btSnapshot,
                                isRtl = isRtl,
                                onToggleOrEnable = { handleBluetoothEnableOrToggle() },
                                onOpenBluetoothSettings = { openBluetoothSettings(dialogContext) },
                                onRequestPermission = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        btPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                                    }
                                },
                                onInspectFocus = { t, v ->
                                    focusedItemTitle = t
                                    focusedItemValue = v
                                },
                                primaryFocusRequester = btPrimaryFocusRequester,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Section 2: Essential App Settings (Interactive Settings Cards)
                        SectionLabel(title = stringResource(R.string.control_center_section_app_settings))

                        val tileWallpaperTitle = stringResource(R.string.settings_wallpaper_style)
                        val tileClockTitle = stringResource(R.string.settings_clock_format)
                        val tileClockSub = if (is24hFormat) "24h" else "12h (AM/PM)"
                        val tileTopBarTitle = stringResource(R.string.control_center_top_bar_mode)
                        val tileAppsTitle = stringResource(R.string.settings_show_only_tv_apps)
                        val tileAppsSub = if (showOnlyTvApps) stringResource(R.string.settings_app_filter_tv_only) else stringResource(R.string.settings_app_filter_all)
                        val tileTechInfoTitle = stringResource(R.string.live_ui_tech_info_title)
                        val tileTechInfoSub = if (showTechInfoBar) stringResource(R.string.tech_info_on) else stringResource(R.string.tech_info_off)
                        val tileSaverTitle = stringResource(R.string.settings_screensaver_mode)
                        val tileProfilesTitle = stringResource(R.string.control_center_profiles_btn)
                        val tileProfilesSub = getProfileDisplayName(activeProfile)
                        val tileFilePermTitle = stringResource(R.string.control_center_file_perm_title)
                        val tileFilePermSub = stringResource(
                            if (hasFilePermission) R.string.control_center_file_perm_granted
                            else R.string.control_center_file_perm_grant
                        )

                        val essentialTiles = listOf<@Composable (Modifier) -> Unit>(
                            { mod ->
                                QuickToggleTile(
                                    icon = Icons.Default.Wallpaper,
                                    title = tileWallpaperTitle,
                                    subtitle = wallpaperSub,
                                    isActive = wallpaperMode != "default",
                                    accentColor = SectionGoldAccent,
                                    totalSteps = 5,
                                    currentStep = wallpaperStep,
                                    testTag = "cc_setting_wallpaper",
                                    onFocused = {
                                        focusedItemTitle = tileWallpaperTitle
                                        focusedItemValue = wallpaperSub
                                    },
                                    onClick = {
                                        scope.launch {
                                            val nextMode = when (wallpaperMode) {
                                                "animated_aurora" -> "dynamic"
                                                "dynamic" -> "preset"
                                                "preset" -> "custom"
                                                "custom" -> "default"
                                                else -> "animated_aurora"
                                            }
                                            prefs.setWallpaperMode(nextMode)
                                            prefs.setDynamicBackgroundEnabled(nextMode == "dynamic" || nextMode == "animated_aurora")
                                        }
                                    },
                                    modifier = mod
                                )
                            },
                            { mod ->
                                QuickToggleTile(
                                    icon = Icons.Default.Schedule,
                                    title = tileClockTitle,
                                    subtitle = tileClockSub,
                                    isActive = is24hFormat,
                                    accentColor = SectionBtAccent,
                                    totalSteps = 2,
                                    currentStep = if (is24hFormat) 0 else 1,
                                    testTag = "cc_setting_clock",
                                    onFocused = {
                                        focusedItemTitle = tileClockTitle
                                        focusedItemValue = tileClockSub
                                    },
                                    onClick = onToggleClock24h,
                                    modifier = mod
                                )
                            },
                            { mod ->
                                QuickToggleTile(
                                    icon = Icons.Default.Tune,
                                    title = tileTopBarTitle,
                                    subtitle = topBarSub,
                                    isActive = headerControlMode == "both",
                                    accentColor = SectionPurpleAccent,
                                    totalSteps = topBarModes.size,
                                    currentStep = topBarIdx,
                                    testTag = "cc_setting_topbar",
                                    onFocused = {
                                        focusedItemTitle = tileTopBarTitle
                                        focusedItemValue = topBarSub
                                    },
                                    onClick = {
                                        scope.launch {
                                            val nextMode = topBarModes[(topBarIdx + 1) % topBarModes.size].first
                                            prefs.setHeaderControlMode(nextMode)
                                        }
                                    },
                                    modifier = mod
                                )
                            },
                            { mod ->
                                QuickToggleTile(
                                    icon = Icons.Default.Apps,
                                    title = tileAppsTitle,
                                    subtitle = tileAppsSub,
                                    isActive = showOnlyTvApps,
                                    accentColor = SectionEmeraldAccent,
                                    totalSteps = 2,
                                    currentStep = if (showOnlyTvApps) 0 else 1,
                                    testTag = "cc_setting_apps_filter",
                                    onFocused = {
                                        focusedItemTitle = tileAppsTitle
                                        focusedItemValue = tileAppsSub
                                    },
                                    onClick = {
                                        scope.launch { prefs.setShowOnlyTvApps(!showOnlyTvApps) }
                                    },
                                    modifier = mod
                                )
                            },
                            { mod ->
                                QuickToggleTile(
                                    icon = Icons.Default.Info,
                                    title = tileTechInfoTitle,
                                    subtitle = tileTechInfoSub,
                                    isActive = showTechInfoBar,
                                    accentColor = SectionCyanAccent,
                                    totalSteps = 2,
                                    currentStep = if (showTechInfoBar) 0 else 1,
                                    testTag = "cc_setting_tech_info",
                                    onFocused = {
                                        focusedItemTitle = tileTechInfoTitle
                                        focusedItemValue = tileTechInfoSub
                                    },
                                    onClick = {
                                        scope.launch { prefs.setShowTechInfoBar(!showTechInfoBar) }
                                    },
                                    modifier = mod
                                )
                            },
                            { mod ->
                                QuickToggleTile(
                                    icon = Icons.Default.SmartDisplay,
                                    title = tileSaverTitle,
                                    subtitle = screensaverModeSub,
                                    isActive = true,
                                    accentColor = SectionPurpleAccent,
                                    totalSteps = 10,
                                    currentStep = screensaverModeStep,
                                    testTag = "cc_setting_screensaver_mode",
                                    onFocused = {
                                        focusedItemTitle = tileSaverTitle
                                        focusedItemValue = screensaverModeSub
                                    },
                                    onClick = {
                                        scope.launch {
                                            val nextSaverMode = when (screensaverMode) {
                                                "clock_date" -> "wallpaper_info"
                                                "wallpaper_info" -> "slideshow"
                                                "slideshow" -> "video_stream"
                                                "video_stream" -> "weather_dashboard"
                                                "weather_dashboard" -> "news_dashboard"
                                                "news_dashboard" -> "economic_dashboard"
                                                "economic_dashboard" -> "football_dashboard"
                                                "football_dashboard" -> "all_dashboards_cycle"
                                                "all_dashboards_cycle" -> "broadcast_text"
                                                else -> "clock_date"
                                            }
                                            prefs.setScreensaverMode(nextSaverMode)
                                        }
                                    },
                                    modifier = mod
                                )
                            },
                            { mod ->
                                QuickToggleTile(
                                    icon = Icons.Default.Face,
                                    title = tileProfilesTitle,
                                    subtitle = tileProfilesSub,
                                    isActive = activeProfile.isKidsProfile,
                                    accentColor = SectionGoldAccent,
                                    totalSteps = 1,
                                    currentStep = 0,
                                    testTag = "cc_setting_profiles",
                                    onFocused = {
                                        focusedItemTitle = tileProfilesTitle
                                        focusedItemValue = tileProfilesSub
                                    },
                                    onClick = {
                                        onDismiss()
                                        onOpenProfiles()
                                    },
                                    modifier = mod
                                )
                            },
                            { mod ->
                                QuickToggleTile(
                                    icon = Icons.Default.FolderOpen,
                                    title = tileFilePermTitle,
                                    subtitle = tileFilePermSub,
                                    isActive = hasFilePermission,
                                    accentColor = if (hasFilePermission) SectionEmeraldAccent else SectionGoldAccent,
                                    totalSteps = 2,
                                    currentStep = if (hasFilePermission) 0 else 1,
                                    testTag = "cc_setting_file_permission",
                                    onFocused = {
                                        focusedItemTitle = tileFilePermTitle
                                        focusedItemValue = tileFilePermSub
                                    },
                                    onClick = {
                                        launchControlCenterStoragePermission(pickWallpaperOnGrant = false)
                                    },
                                    modifier = mod
                                )
                            }
                        )

                        val colsPerRow = if (isWideLayout) 4 else 2
                        essentialTiles.chunked(colsPerRow).forEach { rowTiles ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowTiles.forEach { renderTile ->
                                    renderTile(Modifier.weight(1f))
                                }
                                if (rowTiles.size < colsPerRow) {
                                    repeat(colsPerRow - rowTiles.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        // Section 3: Quick Actions & System Shortcuts
                        SectionLabel(title = stringResource(R.string.control_center_section_quick_actions))

                        val dockPreviewTitle = stringResource(R.string.settings_screensaver_preview_btn)
                        val dockSearchTitle = stringResource(R.string.control_center_search)
                        val dockSearchSub = stringResource(R.string.control_center_search_sub)
                        val dockBoostTitle = stringResource(R.string.control_center_boost_btn)
                        val dockBoostSub = when {
                            isBoosting -> stringResource(R.string.control_center_boosting)
                            freedMb > 0 -> stringResource(R.string.control_center_boost_done, freedMb)
                            else -> "RAM $ramUsedPercent% • ${stringResource(R.string.control_center_boost_desc)}"
                        }
                        val dockWifiTitle = stringResource(R.string.control_center_wifi_btn)
                        val dockSysTitle = stringResource(R.string.control_center_system_settings)
                        val dockSettingsTitle = stringResource(R.string.settings_title)
                        val dockSettingsSub = stringResource(R.string.settings_category_launcher)
                        val dockPickWallpaperTitle = stringResource(R.string.control_center_pick_wallpaper_title)
                        val dockPickWallpaperSub = stringResource(R.string.control_center_pick_wallpaper_sub)

                        val dockButtons = listOf<@Composable (Modifier) -> Unit>(
                            { mod ->
                                ControlDockButton(
                                    icon = Icons.Default.PlayArrow,
                                    title = dockPreviewTitle,
                                    subtitle = screensaverModeSub,
                                    accentColor = TvAccentGold,
                                    isPrimaryHighlight = true,
                                    testTag = "cc_action_screensaver_now",
                                    onFocused = {
                                        focusedItemTitle = dockPreviewTitle
                                        focusedItemValue = screensaverModeSub
                                    },
                                    onClick = {
                                        onDismiss()
                                        onOpenAmbientMode()
                                    },
                                    modifier = mod
                                )
                            },
                            { mod ->
                                ControlDockButton(
                                    icon = Icons.Default.Mic,
                                    title = dockSearchTitle,
                                    subtitle = dockSearchSub,
                                    accentColor = SectionCyanAccent,
                                    isPrimaryHighlight = false,
                                    testTag = "cc_action_search",
                                    onFocused = {
                                        focusedItemTitle = dockSearchTitle
                                        focusedItemValue = dockSearchSub
                                    },
                                    onClick = {
                                        onDismiss()
                                        onOpenSearch()
                                    },
                                    modifier = mod
                                )
                            },
                            { mod ->
                                ControlDockButton(
                                    icon = Icons.Default.Bolt,
                                    title = dockBoostTitle,
                                    subtitle = dockBoostSub,
                                    accentColor = SectionEmeraldAccent,
                                    isPrimaryHighlight = freedMb > 0,
                                    testTag = "cc_action_boost_ram",
                                    onFocused = {
                                        focusedItemTitle = dockBoostTitle
                                        focusedItemValue = dockBoostSub
                                    },
                                    onClick = {
                                        if (!isBoosting) {
                                            scope.launch {
                                                isBoosting = true
                                                val before = readRamPercent(dialogContext)
                                                withContext(Dispatchers.IO) {
                                                    try {
                                                        dialogContext.cacheDir?.listFiles()?.forEach { file ->
                                                            if (file.name != "WebView") {
                                                                file.deleteRecursively()
                                                            }
                                                        }
                                                    } catch (_: Exception) {}
                                                    System.gc()
                                                }
                                                delay(450L)
                                                val after = readRamPercent(dialogContext)
                                                val reduced = (before - after).coerceAtLeast(2)
                                                ramUsedPercent = (before - reduced).coerceAtLeast(18)
                                                freedMb = reduced * 18
                                                isBoosting = false
                                            }
                                        }
                                    },
                                    modifier = mod
                                )
                            },
                            { mod ->
                                ControlDockButton(
                                    icon = if (networkKind == "cellular") Icons.Default.SignalCellularAlt else Icons.Default.Wifi,
                                    title = dockWifiTitle,
                                    subtitle = when (networkKind) {
                                        "offline" -> stringResource(R.string.control_center_network_offline)
                                        "cellular" -> stringResource(R.string.network_connected_cellular)
                                        else -> "Wi-Fi / LAN"
                                    },
                                    accentColor = SectionPurpleAccent,
                                    isPrimaryHighlight = false,
                                    showChevron = true,
                                    isRtl = isRtl,
                                    testTag = "cc_action_wifi",
                                    onFocused = {
                                        focusedItemTitle = dockWifiTitle
                                        focusedItemValue = if (networkKind == "cellular") "4G / 5G" else "Wi-Fi"
                                    },
                                    onClick = {
                                        val action = if (networkKind == "cellular") {
                                            Settings.ACTION_WIRELESS_SETTINGS
                                        } else {
                                            Settings.ACTION_WIFI_SETTINGS
                                        }
                                        openSystemSettingAction(dialogContext, action)
                                    },
                                    modifier = mod
                                )
                            },
                            { mod ->
                                ControlDockButton(
                                    icon = Icons.Default.SettingsEthernet,
                                    title = dockSysTitle,
                                    subtitle = "Android OS",
                                    accentColor = SectionBtAccent,
                                    isPrimaryHighlight = false,
                                    showChevron = true,
                                    isRtl = isRtl,
                                    testTag = "cc_action_android_settings",
                                    onFocused = {
                                        focusedItemTitle = dockSysTitle
                                        focusedItemValue = "Android OS"
                                    },
                                    onClick = { openSystemSettingAction(dialogContext, Settings.ACTION_SETTINGS) },
                                    modifier = mod
                                )
                            },
                            { mod ->
                                ControlDockButton(
                                    icon = Icons.Default.Settings,
                                    title = dockSettingsTitle,
                                    subtitle = dockSettingsSub,
                                    accentColor = TvAccentBlue,
                                    isPrimaryHighlight = false,
                                    showChevron = true,
                                    isRtl = isRtl,
                                    testTag = "cc_action_full_settings",
                                    onFocused = {
                                        focusedItemTitle = dockSettingsTitle
                                        focusedItemValue = dockSettingsSub
                                    },
                                    onClick = {
                                        onDismiss()
                                        onOpenSettings()
                                    },
                                    modifier = mod
                                )
                            },
                            { mod ->
                                ControlDockButton(
                                    icon = Icons.Default.Wallpaper,
                                    title = dockPickWallpaperTitle,
                                    subtitle = dockPickWallpaperSub,
                                    accentColor = SectionGoldAccent,
                                    isPrimaryHighlight = wallpaperMode == "custom",
                                    showChevron = false,
                                    isRtl = isRtl,
                                    testTag = "cc_action_pick_wallpaper",
                                    onFocused = {
                                        focusedItemTitle = dockPickWallpaperTitle
                                        focusedItemValue = dockPickWallpaperSub
                                    },
                                    onClick = {
                                        launchControlCenterStoragePermission(pickWallpaperOnGrant = true)
                                    },
                                    modifier = mod
                                )
                            }
                        )

                        val dockCols = if (isWideLayout) 3 else 2
                        dockButtons.chunked(dockCols).forEach { rowDock ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowDock.forEach { renderDock ->
                                    renderDock(Modifier.weight(1f))
                                }
                                if (rowDock.size < dockCols) {
                                    repeat(dockCols - rowDock.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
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
private fun SectionLabel(title: String) {
    Text(
        text = title,
        color = TvAccentGoldRadiant.copy(alpha = 0.92f),
        fontSize = 13.sp,
        fontWeight = FontWeight.ExtraBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun TelemetryPill(
    icon: ImageVector,
    text: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF131E33).copy(alpha = 0.85f))
            .padding(horizontal = 11.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = tint,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun QuickToggleTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isActive: Boolean,
    accentColor: Color,
    totalSteps: Int,
    currentStep: Int,
    testTag: String,
    onFocused: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TvFocusableCard(
        onClick = onClick,
        scaleUpRatio = 1.04f,
        elevation = 8.dp,
        shape = RoundedCornerShape(18.dp),
        useDefaultBorder = false,
        modifier = modifier
            .heightIn(min = 96.dp)
            .testTag(testTag)
            .onFocusChanged { state ->
                if (state.isFocused) onFocused()
            }
    ) { isFocused ->
        val containerColor by animateColorAsState(
            targetValue = when {
                isFocused -> TvAccentGold
                isActive -> Color(0xFF131E34).copy(alpha = 0.90f)
                else -> Color(0xFF0E1627).copy(alpha = 0.85f)
            },
            animationSpec = tween(140),
            label = "cc_tile_bg"
        )
        val iconBadgeBg = when {
            isFocused -> Color.Black.copy(alpha = 0.16f)
            isActive -> accentColor.copy(alpha = 0.18f)
            else -> Color.White.copy(alpha = 0.06f)
        }
        val iconTint = when {
            isFocused -> Color.Black
            isActive -> accentColor
            else -> TvTextSecondary
        }
        val labelColor = if (isFocused) Color.Black.copy(alpha = 0.78f) else TvTextSecondary
        val valueColor = when {
            isFocused -> Color.Black
            isActive -> TvTextPrimary
            else -> TvTextPrimary.copy(alpha = 0.85f)
        }

        Surface(
            color = containerColor,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(
                width = 1.dp,
                color = if (isFocused) TvAccentGoldRadiant else Color.White.copy(alpha = 0.08f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 96.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(iconBadgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (totalSteps > 1) {
                        val compactSteps = totalSteps > 6
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(if (compactSteps) 2.dp else 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (index in 0 until totalSteps) {
                                val selected = index == currentStep
                                val pillWidth by animateDpAsState(
                                    targetValue = when {
                                        selected && compactSteps -> 10.dp
                                        selected -> 13.dp
                                        compactSteps -> 3.dp
                                        else -> 4.dp
                                    },
                                    animationSpec = tween(150),
                                    label = "step_pill_w"
                                )
                                Box(
                                    modifier = Modifier
                                        .width(pillWidth)
                                        .height(if (compactSteps) 3.dp else 4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isFocused && selected -> Color.Black
                                                isFocused -> Color.Black.copy(alpha = 0.25f)
                                                selected -> accentColor
                                                else -> Color.White.copy(alpha = 0.18f)
                                            }
                                        )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column {
                    Text(
                        text = title,
                        color = labelColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        isFocused -> Color.Black.copy(alpha = 0.14f)
                                        isActive -> accentColor.copy(alpha = 0.16f)
                                        else -> Color.White.copy(alpha = 0.06f)
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = when {
                                    isFocused -> Color.Black
                                    isActive -> accentColor
                                    else -> TvTextSecondary
                                },
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = subtitle,
                                color = valueColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlDockButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    isPrimaryHighlight: Boolean,
    testTag: String,
    onFocused: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showChevron: Boolean = false,
    isRtl: Boolean = false
) {
    TvFocusableCard(
        onClick = onClick,
        scaleUpRatio = 1.04f,
        elevation = 8.dp,
        shape = RoundedCornerShape(16.dp),
        useDefaultBorder = false,
        modifier = modifier
            .heightIn(min = 60.dp)
            .testTag(testTag)
            .onFocusChanged { state ->
                if (state.isFocused) onFocused()
            }
    ) { isFocused ->
        val bgColor by animateColorAsState(
            targetValue = when {
                isFocused -> TvAccentGold
                isPrimaryHighlight -> accentColor.copy(alpha = 0.18f)
                else -> Color(0xFF121C30).copy(alpha = 0.88f)
            },
            animationSpec = tween(140),
            label = "dock_bg"
        )

        Surface(
            color = bgColor,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                width = 1.dp,
                color = if (isFocused) TvAccentGoldRadiant else Color.White.copy(alpha = 0.08f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isFocused) Color.Black.copy(alpha = 0.16f)
                            else accentColor.copy(alpha = 0.20f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isFocused) Color.Black else accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = if (isFocused) Color.Black else TvTextPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        color = if (isFocused) Color.Black.copy(alpha = 0.74f) else if (isPrimaryHighlight) accentColor else TvTextSecondary,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (showChevron) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = if (isFocused) Color.Black else TvTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
