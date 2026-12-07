package ps.salsa.tvlauncher.ui.settings

import android.app.role.RoleManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.ui.common.AuroraColors
import ps.salsa.tvlauncher.ui.common.BookmarkTileImage
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.common.TvTextField
import ps.salsa.tvlauncher.ui.common.rememberDeviceMediaPickerController
import ps.salsa.tvlauncher.ui.home.AmbientScreensaverOverlay
import ps.salsa.tvlauncher.ui.home.extractYouTubeVideoId
import ps.salsa.tvlauncher.ui.home.screensaverPresetVideos
import ps.salsa.tvlauncher.ui.theme.TvAccentBlue
import ps.salsa.tvlauncher.ui.theme.TvAccentEmerald
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentGoldRadiant
import ps.salsa.tvlauncher.ui.theme.TvAccentRed
import ps.salsa.tvlauncher.ui.theme.TvMidnightBackground
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary
import ps.salsa.tvlauncher.util.FilePermissionHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SettingsSection {
    SYSTEM, WEB_SITES, SCREENSAVER, IPTV, REMOTE_CONTROLS
}

private data class SystemShortcutItem(
    val icon: ImageVector,
    val title: String,
    val desc: String,
    val onClick: () -> Unit
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    initialSection: SettingsSection = SettingsSection.SYSTEM,
    onUpdateAvailable: (ps.salsa.tvlauncher.data.update.AppUpdateInfo) -> Unit = {},
    onOpenLiveUiSettings: () -> Unit = {},
    onBackToHome: () -> Unit
) {
    val context = LocalContext.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var currentSection by androidx.compose.runtime.saveable.rememberSaveable(initialSection) {
        mutableStateOf(initialSection)
    }
    val sidebarFocusRequesters = remember {
        SettingsSection.entries.associateWith { FocusRequester() }
    }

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
    var customGreetingInput by remember(customGreetingText) { mutableStateOf(customGreetingText) }
    val appsPerRow by viewModel.appsPerRow.collectAsStateWithLifecycle()
    val appsTopOffset by viewModel.appsTopOffset.collectAsStateWithLifecycle()
    @Suppress("UNUSED_VARIABLE")
    val iptvUrl by viewModel.iptvUrl.collectAsStateWithLifecycle()
    val iptvPlaylists by viewModel.iptvPlaylists.collectAsStateWithLifecycle()
    val activeIptvPlaylist by viewModel.activeIptvPlaylist.collectAsStateWithLifecycle()
    val allApps by viewModel.allApps.collectAsStateWithLifecycle()
    val dnsBlockerMode by viewModel.dnsBlockerMode.collectAsStateWithLifecycle()
    val appLockPin by viewModel.appLockPin.collectAsStateWithLifecycle()
    val masterAppLockPin by viewModel.masterAppLockPin.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val autoCheckUpdates by viewModel.autoCheckUpdates.collectAsStateWithLifecycle()
    val isCheckingUpdates by viewModel.isCheckingUpdates.collectAsStateWithLifecycle()
    val glassOpacity by viewModel.glassOpacity.collectAsStateWithLifecycle()
    val showOnlyTvApps by viewModel.showOnlyTvApps.collectAsStateWithLifecycle()
    val useDynamicColor by viewModel.useDynamicColor.collectAsStateWithLifecycle()
    val showRecentApps by viewModel.showRecentApps.collectAsStateWithLifecycle()
    val lowRamMode by viewModel.lowRamMode.collectAsStateWithLifecycle()
    val nightComfortMode by viewModel.nightComfortMode.collectAsStateWithLifecycle()
    val newsVoiceEnabled by viewModel.newsVoiceEnabled.collectAsStateWithLifecycle()
    val dashboardSoundMode by viewModel.dashboardSoundMode.collectAsStateWithLifecycle()
    val dashboardCustomSoundUri by viewModel.dashboardCustomSoundUri.collectAsStateWithLifecycle()
    val dashboardSoundVolume by viewModel.dashboardSoundVolume.collectAsStateWithLifecycle()
    val customWebBookmarks by viewModel.customWebBookmarks.collectAsStateWithLifecycle()
    val presetWebBookmarks by viewModel.presetWebBookmarks.collectAsStateWithLifecycle()
    val deletedPresetWebBookmarks by viewModel.deletedPresetWebBookmarks.collectAsStateWithLifecycle()
    val autoResumeLastChannel by viewModel.autoResumeLastChannel.collectAsStateWithLifecycle()
    val iptvPlaybackStability by viewModel.iptvPlaybackStability.collectAsStateWithLifecycle()
    val epgUrlOverride by viewModel.epgUrlOverride.collectAsStateWithLifecycle()
    val appLanguage by viewModel.language.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val screensaverTimeout by viewModel.screensaverTimeout.collectAsStateWithLifecycle()
    val screensaverMode by viewModel.screensaverMode.collectAsStateWithLifecycle()
    val screensaverClockTheme by viewModel.screensaverClockTheme.collectAsStateWithLifecycle()
    val screensaverWallpaper by viewModel.screensaverWallpaper.collectAsStateWithLifecycle()
    val screensaverVideo by viewModel.screensaverVideo.collectAsStateWithLifecycle()
    val customScreensaverVideos by viewModel.customScreensaverVideos.collectAsStateWithLifecycle()
    val deletedScreensaverPresets by viewModel.deletedScreensaverPresets.collectAsStateWithLifecycle()
    val slideshowSource by viewModel.slideshowSource.collectAsStateWithLifecycle()
    val slideshowFolderUri by viewModel.slideshowFolderUri.collectAsStateWithLifecycle()
    val slideshowCustomPhotos by viewModel.slideshowCustomPhotos.collectAsStateWithLifecycle()
    val slideshowIntervalSec by viewModel.slideshowIntervalSec.collectAsStateWithLifecycle()
    val slideshowMotion by viewModel.slideshowMotion.collectAsStateWithLifecycle()
    val slideshowTransition by viewModel.slideshowTransition.collectAsStateWithLifecycle()
    val slideshowEffect by viewModel.slideshowEffect.collectAsStateWithLifecycle()
    val slideshowClockMode by viewModel.slideshowClockMode.collectAsStateWithLifecycle()
    val slideshowMusicMode by viewModel.slideshowMusicMode.collectAsStateWithLifecycle()
    val slideshowCustomMusicUri by viewModel.slideshowCustomMusicUri.collectAsStateWithLifecycle()
    val slideshowMusicVolume by viewModel.slideshowMusicVolume.collectAsStateWithLifecycle()
    val slideshowShuffle by viewModel.slideshowShuffle.collectAsStateWithLifecycle()
    val slideshowDimLevel by viewModel.slideshowDimLevel.collectAsStateWithLifecycle()
    val broadcastTextLines by viewModel.broadcastTextLines.collectAsStateWithLifecycle()
    val broadcastLineDurationSec by viewModel.broadcastLineDurationSec.collectAsStateWithLifecycle()
    val broadcastMusicMode by viewModel.broadcastMusicMode.collectAsStateWithLifecycle()
    val broadcastCustomMusicUri by viewModel.broadcastCustomMusicUri.collectAsStateWithLifecycle()
    val broadcastMusicVolume by viewModel.broadcastMusicVolume.collectAsStateWithLifecycle()
    val broadcastTheme by viewModel.broadcastTheme.collectAsStateWithLifecycle()
    val broadcastVoiceEnabled by viewModel.broadcastVoiceEnabled.collectAsStateWithLifecycle()
    val discoveredBackups by viewModel.discoveredBackups.collectAsStateWithLifecycle()
    val isBackupBusy by viewModel.isBackupBusy.collectAsStateWithLifecycle()
    val lastBackupDialogFeedback by viewModel.lastBackupDialogFeedback.collectAsStateWithLifecycle()
    val pendingEncryptedBackupRestore by viewModel.pendingEncryptedBackupRestore.collectAsStateWithLifecycle()
    var showPreviewScreensaver by remember { mutableStateOf(false) }
    var showRestoreBackupDialog by remember { mutableStateOf(false) }
    var showExportBackupPasswordDialog by remember { mutableStateOf(false) }
    var pendingSaveAsAfterPassword by remember { mutableStateOf(false) }
    var pendingSaveAsBackupPassword by remember { mutableStateOf<String?>(null) }
    var showStorageManagerDialog by remember { mutableStateOf(false) }
    var showProfileSwitcher by remember { mutableStateOf(false) }
    var showDefaultHomeWizard by remember { mutableStateOf(false) }
    var showTvFolderPickerDialog by remember { mutableStateOf(false) }
    var pendingFilePermissionAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pendingDnsModeAfterPin by remember { mutableStateOf<String?>(null) }
    var pendingDnsModeForVpn by remember { mutableStateOf("ads") }
    var pendingEnableFamilyAfterPinSetup by remember { mutableStateOf(false) }
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var isPinRemovalMode by remember { mutableStateOf(false) }

    var newBookmarkName by remember { mutableStateOf("") }
    var newBookmarkUrl by remember { mutableStateOf("") }
    @Suppress("UNUSED_VARIABLE")
    var customWallpaperInput by remember(customWallpaperUrl) { mutableStateOf(customWallpaperUrl) }

    val scope = rememberCoroutineScope()
    var isDefaultLauncher by remember { mutableStateOf(viewModel.isDefaultLauncher(context)) }
    var hasFilePermission by remember { mutableStateOf(FilePermissionHelper.hasStoragePermission(context)) }
    var pendingRuntimePermissionCallback by remember { mutableStateOf<(() -> Unit)?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(currentSection) {
        if (currentSection == SettingsSection.WEB_SITES) {
            viewModel.preloadPresetBookmarkIcons()
        }
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isDefaultLauncher = viewModel.isDefaultLauncher(context)
                val granted = FilePermissionHelper.hasStoragePermission(context)
                hasFilePermission = granted
                if (granted && pendingFilePermissionAction != null) {
                    val action = pendingFilePermissionAction
                    pendingFilePermissionAction = null
                    action?.invoke()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val deviceMediaPicker = rememberDeviceMediaPickerController()

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        val granted = FilePermissionHelper.hasStoragePermission(context)
        hasFilePermission = granted
        if (granted) {
            val queued = pendingRuntimePermissionCallback ?: pendingFilePermissionAction
            pendingRuntimePermissionCallback = null
            pendingFilePermissionAction = null
            queued?.invoke()
        } else if (FilePermissionHelper.shouldFallbackToAppSettings(context)) {
            val queued = pendingRuntimePermissionCallback
            pendingRuntimePermissionCallback = null
            if (queued != null && pendingFilePermissionAction == null) {
                pendingFilePermissionAction = queued
            } else {
                FilePermissionHelper.openAppDetailsSettings(context)
            }
        } else {
            pendingRuntimePermissionCallback = null
        }
    }

    fun launchFilePermissionRequest(onGranted: (() -> Unit)? = null) {
        if (FilePermissionHelper.hasStoragePermission(context)) {
            hasFilePermission = true
            pendingFilePermissionAction = null
            onGranted?.invoke()
            return
        }
        pendingRuntimePermissionCallback = onGranted
        try {
            storagePermissionLauncher.launch(FilePermissionHelper.requiredStoragePermissions())
        } catch (_: Exception) {
            FilePermissionHelper.openAppDetailsSettings(context)
        }
    }

    fun runWithFilePermissionIfNeeded(action: () -> Unit) {
        if (FilePermissionHelper.hasStoragePermission(context)) {
            hasFilePermission = true
            action()
        } else {
            launchFilePermissionRequest(onGranted = action)
        }
    }

    LaunchedEffect(initialSection) {
        try {
            (sidebarFocusRequesters[currentSection] ?: sidebarFocusRequesters[initialSection] ?: sidebarFocusRequesters.values.firstOrNull())?.requestFocus()
        } catch (_: Exception) {}
    }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        isDefaultLauncher = viewModel.isDefaultLauncher(context)
    }

    val vpnLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        viewModel.setDnsBlockerMode(pendingDnsModeForVpn, context)
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            scope.launch {
                val localUrl = FilePermissionHelper.copyPickedImageToAppStorage(
                    context = context,
                    uri = uri,
                    destFileName = "custom_wallpaper_settings.jpg"
                )
                viewModel.preferences.setDynamicBackgroundEnabled(false)
                viewModel.setWallpaperMode("custom")
                viewModel.setCustomWallpaperUrl(localUrl)
            }
        }
    }

    val folderTreePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            viewModel.setSlideshowFolderUri(uri.toString())
            showTvFolderPickerDialog = false
        }
    }

    val slideshowMultiPhotosLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            uris.forEach { uri ->
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {}
            }
            viewModel.addSlideshowCustomPhotos(uris.map { it.toString() })
        }
    }

    val slideshowMusicPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            viewModel.setSlideshowCustomMusicUri(uri.toString())
        }
    }

    val broadcastMusicPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            viewModel.setBroadcastCustomMusicUri(uri.toString())
        }
    }

    val dashboardSoundPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            viewModel.setDashboardCustomSoundUri(uri.toString())
        }
    }

    val screensaverVideoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            var displayName = ""
            try {
                context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) {
                            displayName = cursor.getString(idx)?.substringBeforeLast(".")?.trim().orEmpty()
                        }
                    }
                }
            } catch (_: Exception) {}
            viewModel.addCustomScreensaverVideo(uri.toString(), displayName)
        }
    }

    val backupRestoreDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importBackupFromUri(context, uri)
        }
    }

    val backupSaveAsDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val pw = pendingSaveAsBackupPassword
        pendingSaveAsBackupPassword = null
        if (uri != null) {
            viewModel.exportBackup(context, uri, backupPassword = pw)
        }
    }

    fun requestDefaultLauncher() {
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                val rm = context.getSystemService(RoleManager::class.java)
                if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                    roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
                    return
                }
            } catch (_: Exception) {}
        }
        val openedSystem = viewModel.promptSetDefaultLauncher(context)
        if (!openedSystem) {
            showDefaultHomeWizard = true
        }
    }

    BackHandler {
        onBackToHome()
    }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(3500)
            viewModel.clearStatusMessage()
        }
    }

    val navItems = listOf(
        Triple(SettingsSection.SYSTEM, stringResource(R.string.settings_category_system), Icons.Default.Settings),
        Triple(SettingsSection.WEB_SITES, stringResource(R.string.settings_category_web_sites), Icons.Default.Public),
        Triple(SettingsSection.SCREENSAVER, stringResource(R.string.settings_category_screensaver), Icons.Default.Bedtime),
        Triple(SettingsSection.IPTV, stringResource(R.string.settings_category_iptv), Icons.Default.LiveTv),
        Triple(SettingsSection.REMOTE_CONTROLS, stringResource(R.string.settings_category_remote), Icons.Default.SettingsRemote)
    )

    val activeNav = navItems.firstOrNull { it.first == currentSection } ?: navItems.first()

    Box(modifier = Modifier.fillMaxSize()) {
        if (!showPreviewScreensaver) {
            ps.salsa.tvlauncher.ui.common.DimmedAmbientBackground(
                wallpaperMode = wallpaperMode,
                customWallpaperUrl = customWallpaperUrl,
                wallpaperVisibility = wallpaperVisibility
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                ) {
            // Left Category Navigation Drawer (Sleek Flat Translucent Sidebar)
            Column(
                modifier = Modifier
                    .width(296.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF0A101E).copy(alpha = 0.65f))
                    .padding(start = 10.dp, top = 26.dp, bottom = 26.dp)
            ) {
                // Header with Sleek Flat Back Pill & Title
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvFocusableCard(
                        onClick = onBackToHome,
                        scaleUpRatio = 1.06f,
                        shape = RoundedCornerShape(12.dp),
                        useDefaultBorder = false,
                        modifier = Modifier.size(48.dp)
                    ) { isFocused ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isFocused) TvAccentGold
                                    else Color(0xFF151F35).copy(alpha = 0.72f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = if (isFocused) Color.Black else TvTextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Text(
                        text = stringResource(R.string.settings_title),
                        color = TvTextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Subtle separator below sidebar header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.06f))
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Navigation Items
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    navItems.forEachIndexed { index, (section, title, icon) ->
                        val isSelected = (section == currentSection)

                        TvFocusableCard(
                            onClick = { currentSection = section },
                            onFocused = { currentSection = section },
                            focusRequester = sidebarFocusRequesters.getValue(section),
                            scaleUpRatio = 1.02f,
                            shape = RoundedCornerShape(14.dp),
                            useDefaultBorder = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) { isFocused ->
                            val rowBg by animateColorAsState(
                                targetValue = when {
                                    isFocused -> TvAccentGold
                                    isSelected -> TvAccentGold.copy(alpha = 0.18f)
                                    else -> Color.White.copy(alpha = 0.03f)
                                },
                                animationSpec = tween(150),
                                label = "sidebar_bg"
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(rowBg)
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Active left pill indicator
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(24.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            when {
                                                isFocused -> Color.Black
                                                isSelected -> TvAccentGoldRadiant
                                                else -> Color.Transparent
                                            }
                                        )
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                isFocused -> Color.Black.copy(alpha = 0.14f)
                                                isSelected -> TvAccentGold.copy(alpha = 0.20f)
                                                else -> Color.White.copy(alpha = 0.05f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = when {
                                            isFocused -> Color.Black
                                            isSelected -> TvAccentGoldRadiant
                                            else -> TvTextSecondary
                                        },
                                        modifier = Modifier.size(19.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = title,
                                    color = when {
                                        isFocused -> Color.Black
                                        isSelected -> TvTextPrimary
                                        else -> TvTextSecondary
                                    },
                                    fontSize = 14.sp,
                                    lineHeight = 16.sp,
                                    fontWeight = if (isSelected || isFocused) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "© Osama Salsa",
                    color = TvAccentGold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )
            }

            // Sleek Vertical Glass Divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.12f),
                                TvAccentGold.copy(alpha = 0.18f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Right Panel: Section Content
            @Suppress("DEPRECATION")
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .focusProperties {
                        exit = { direction ->
                            val backDir = if (isRtl) FocusDirection.Right else FocusDirection.Left
                            if (direction == backDir) {
                                sidebarFocusRequesters[currentSection] ?: FocusRequester.Default
                            } else {
                                FocusRequester.Default
                            }
                        }
                    }
                    .padding(horizontal = 36.dp, vertical = 24.dp)
            ) {
                // Section Title & Animated Status Toast
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(TvAccentGold.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = activeNav.third,
                                contentDescription = null,
                                tint = TvAccentGoldRadiant,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = activeNav.second,
                            color = TvTextPrimary,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    AnimatedVisibility(
                        visible = statusMessage != null,
                        enter = fadeIn(tween(200)),
                        exit = fadeOut(tween(250))
                    ) {
                        statusMessage?.let { msg ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(TvAccentGold.copy(alpha = 0.18f))
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = TvAccentGoldRadiant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = msg.asString(context),
                                        color = TvAccentGoldRadiant,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    TvAccentGold.copy(alpha = 0.40f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Detail View
                when (currentSection) {
                    SettingsSection.SYSTEM -> {
                        val systemShortcuts = listOf(
                            SystemShortcutItem(
                                icon = Icons.Default.Wifi,
                                title = stringResource(R.string.settings_open_wifi),
                                desc = stringResource(R.string.settings_category_network),
                                onClick = { viewModel.launchSystemSetting(context, Settings.ACTION_WIFI_SETTINGS) }
                            ),
                            SystemShortcutItem(
                                icon = Icons.Default.Settings,
                                title = stringResource(R.string.settings_open_ethernet),
                                desc = stringResource(R.string.settings_category_network),
                                onClick = { viewModel.launchSystemSetting(context, Settings.ACTION_WIRELESS_SETTINGS) }
                            ),
                            SystemShortcutItem(
                                icon = Icons.Default.DisplaySettings,
                                title = stringResource(R.string.settings_open_display),
                                desc = stringResource(R.string.settings_open_display),
                                onClick = { viewModel.launchSystemSetting(context, Settings.ACTION_DISPLAY_SETTINGS) }
                            ),
                            SystemShortcutItem(
                                icon = Icons.Default.VolumeUp,
                                title = stringResource(R.string.settings_open_sound),
                                desc = stringResource(R.string.settings_open_sound),
                                onClick = { viewModel.launchSystemSetting(context, Settings.ACTION_SOUND_SETTINGS) }
                            ),
                            SystemShortcutItem(
                                icon = Icons.Default.Schedule,
                                title = stringResource(R.string.settings_open_datetime),
                                desc = stringResource(R.string.settings_open_datetime),
                                onClick = { viewModel.launchSystemSetting(context, Settings.ACTION_DATE_SETTINGS) }
                            ),
                            SystemShortcutItem(
                                icon = Icons.Default.Settings,
                                title = stringResource(R.string.settings_open_all_settings),
                                desc = stringResource(R.string.settings_open_all_settings),
                                onClick = { viewModel.launchSystemSetting(context, Settings.ACTION_SETTINGS) }
                            ),
                            SystemShortcutItem(
                                icon = Icons.Default.Home,
                                title = stringResource(R.string.settings_launcher_manager_title),
                                desc = stringResource(R.string.settings_launcher_manager_desc),
                                onClick = { showDefaultHomeWizard = true }
                            ),
                            SystemShortcutItem(
                                icon = Icons.Default.Security,
                                title = stringResource(R.string.settings_open_developer_options),
                                desc = stringResource(R.string.settings_open_developer_options_desc),
                                onClick = {
                                    try {
                                        context.startActivity(
                                            Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    } catch (_: Exception) {
                                        viewModel.launchSystemSetting(context, Settings.ACTION_DEVICE_INFO_SETTINGS)
                                    }
                                }
                            ),
                            SystemShortcutItem(
                                icon = Icons.Default.Info,
                                title = stringResource(R.string.settings_open_app_info),
                                desc = stringResource(R.string.settings_open_app_info_desc),
                                onClick = { viewModel.openAppInfo(context) }
                            ),
                            SystemShortcutItem(
                                icon = Icons.Default.Storage,
                                title = stringResource(R.string.settings_storage_manager_title),
                                desc = stringResource(R.string.settings_storage_manager_desc),
                                onClick = { showStorageManagerDialog = true }
                            )
                        )

                        val activeProfile by viewModel.preferences.activeProfileFlow.collectAsStateWithLifecycle(
                            initialValue = ps.salsa.tvlauncher.data.model.UserProfile("default", "")
                        )
                        val allProfiles by viewModel.preferences.profilesFlow.collectAsStateWithLifecycle(initialValue = emptyList())

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(bottom = 32.dp)
                        ) {
                            // Multi-User Profiles & Accounts Manager Card
                            item(key = "sys_profiles") {
                                SettingActionTile(
                                    icon = ps.salsa.tvlauncher.ui.home.getProfileAvatarIcon(activeProfile.avatarId),
                                    title = "${stringResource(R.string.settings_profiles_card_title)} • ${ps.salsa.tvlauncher.ui.home.getProfileDisplayName(activeProfile)} (${allProfiles.size.coerceAtLeast(1)})",
                                    desc = stringResource(R.string.settings_profiles_card_desc),
                                    onClick = { showProfileSwitcher = true },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // Language Selection Card
                            item(key = "sys_language") {
                                SettingsGlassCard {
                                    SettingsCardHeader(
                                        icon = Icons.Default.Language,
                                        title = stringResource(R.string.settings_language),
                                        subtitle = "Select application interface language / اختر لغة التطبيق"
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    TvSelectField(
                                        label = stringResource(R.string.settings_language),
                                        options = listOf(
                                            "system" to stringResource(R.string.settings_language_system),
                                            "ar" to "العربية",
                                            "ar_rtl" to "العربية (RTL)",
                                            "en" to "English",
                                            "de" to "Deutsch",
                                            "fr" to "Français",
                                            "it" to "Italiano",
                                            "es" to "Español",
                                            "pt" to "Português",
                                            "ru" to "Русский",
                                            "tr" to "Türkçe",
                                            "pl" to "Polski",
                                            "nl" to "Nederlands",
                                            "el" to "Ελληνικά",
                                            "id" to "Bahasa Indonesia",
                                            "vi" to "Tiếng Việt",
                                            "th" to "ไทย",
                                            "zh" to "中文",
                                            "ja" to "日本語",
                                            "ko" to "한국어",
                                            "hi" to "हिन्दी",
                                            "ur" to "اردو (RTL)",
                                            "fa" to "فارسی (RTL)"
                                        ),
                                        selectedOption = appLanguage,
                                        onOptionSelected = { viewModel.setLanguage(it) }
                                    )
                                }
                            }

                            // System Shortcuts in compact 2-column grid for quick TV D-Pad navigation
                            items(
                                items = systemShortcuts.chunked(2),
                                key = { row -> row.joinToString("_") { it.title } }
                            ) { rowShortcuts ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowShortcuts.forEach { shortcut ->
                                        SettingActionTile(
                                            icon = shortcut.icon,
                                            title = shortcut.title,
                                            desc = shortcut.desc,
                                            onClick = shortcut.onClick,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowShortcuts.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }

                            item(key = "sys_default_launcher") {
                                DefaultLauncherManagementCard(
                                    isDefault = isDefaultLauncher,
                                    onEnable = { requestDefaultLauncher() },
                                    onOpenAdbWizard = { showDefaultHomeWizard = true }
                                )
                            }

                            item(key = "sys_file_permission") {
                                FilePermissionManagementCard(
                                    hasPermission = hasFilePermission,
                                    onGrant = { launchFilePermissionRequest() },
                                    modifier = Modifier.testTag("settings_file_permission_card")
                                )
                            }

                            item(key = "sys_custom_wallpaper") {
                                SettingActionTile(
                                    icon = Icons.Default.Wallpaper,
                                    title = stringResource(R.string.settings_custom_wallpaper_card_title),
                                    desc = stringResource(R.string.settings_custom_wallpaper_card_desc),
                                    onClick = {
                                        deviceMediaPicker.pickImage(
                                            onSystemPickerFallback = {
                                                try {
                                                    imagePickerLauncher.launch("image/*")
                                                } catch (_: Exception) {}
                                            }
                                        ) { uri ->
                                            try {
                                                context.contentResolver.takePersistableUriPermission(
                                                    uri,
                                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                                                )
                                            } catch (_: Exception) {}
                                            scope.launch {
                                                val localUrl = FilePermissionHelper.copyPickedImageToAppStorage(
                                                    context = context,
                                                    uri = uri,
                                                    destFileName = "custom_wallpaper_settings.jpg"
                                                )
                                                viewModel.preferences.setDynamicBackgroundEnabled(false)
                                                viewModel.setWallpaperMode("custom")
                                                viewModel.setCustomWallpaperUrl(localUrl)
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_custom_wallpaper_btn")
                                )
                            }

                            item(key = "sys_privacy") {
                                SettingsGlassCard {
                                    SettingsCardHeader(
                                        icon = Icons.Default.Security,
                                        title = stringResource(R.string.settings_privacy_title),
                                        subtitle = stringResource(R.string.settings_privacy_desc)
                                    )
                                    if (dnsBlockerMode != "off") {
                                        val isDnsServiceActive by ps.salsa.tvlauncher.service.DnsBlockerService.isActiveFlow.collectAsStateWithLifecycle()
                                        val dnsTunnelActive = isDnsServiceActive ||
                                            ps.salsa.tvlauncher.service.DnsBlockerService.isProtectionActive(context)
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (dnsTunnelActive) TvAccentEmerald.copy(alpha = 0.16f)
                                                    else TvAccentGold.copy(alpha = 0.14f)
                                                )
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                                .testTag("dns_protection_status_badge")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(if (dnsTunnelActive) TvAccentEmerald else TvAccentGold)
                                            )
                                            Text(
                                                text = stringResource(
                                                    if (dnsTunnelActive) R.string.dns_protection_active_status
                                                    else R.string.dns_protection_inactive_status
                                                ),
                                                color = if (dnsTunnelActive) TvAccentEmerald else TvAccentGold,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                    TvSelectField(
                                        label = stringResource(R.string.settings_filter_mode),
                                        options = listOf(
                                            "off" to stringResource(R.string.settings_filter_off),
                                            "ads" to stringResource(R.string.settings_filter_ads),
                                            "family" to stringResource(R.string.settings_filter_family)
                                        ),
                                        selectedOption = dnsBlockerMode,
                                        onOptionSelected = { mode ->
                                            if (dnsBlockerMode == "family" && mode != "family") {
                                                // Exiting Family Protection Mode requires PIN verification if a PIN is set
                                                if (appLockPin.isNotEmpty()) {
                                                    pendingDnsModeAfterPin = mode
                                                } else if (mode == "off") {
                                                    viewModel.setDnsBlockerMode("off", context)
                                                } else {
                                                    viewModel.setDnsBlockerMode(mode, context)
                                                }
                                            } else if (mode == "family" && appLockPin.isEmpty()) {
                                                // Require creating a 4-digit PIN (entered twice) before enabling Family Mode
                                                pendingEnableFamilyAfterPinSetup = true
                                                isPinRemovalMode = false
                                                showPinSetupDialog = true
                                            } else if (mode == "off") {
                                                viewModel.setDnsBlockerMode("off", context)
                                            } else {
                                                val vpnIntent = VpnService.prepare(context)
                                                if (vpnIntent != null) {
                                                    pendingDnsModeForVpn = mode
                                                    vpnLauncher.launch(vpnIntent)
                                                } else {
                                                    viewModel.setDnsBlockerMode(mode, context)
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            // App Lock PIN Customization Card (Masked Status + Double-Entry Setup / Change / Remove)
                            item(key = "sys_pin") {
                                val isMainProfile = activeProfile.id == ps.salsa.tvlauncher.data.local.LauncherPreferences.DEFAULT_PROFILE_ID
                                SettingsGlassCard {
                                    SettingsCardHeader(
                                        icon = Icons.Default.Lock,
                                        title = stringResource(R.string.settings_app_lock_pin_title),
                                        subtitle = stringResource(R.string.settings_app_lock_pin_desc)
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.White.copy(alpha = 0.05f))
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (appLockPin.isNotEmpty()) {
                                                    stringResource(R.string.pin_status_active_masked)
                                                } else {
                                                    stringResource(R.string.pin_status_not_set)
                                                },
                                                color = if (appLockPin.isNotEmpty()) Color(0xFF10B981) else TvTextSecondary,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (isMainProfile) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = stringResource(R.string.profile_master_pin_note),
                                                    color = TvTextSecondary,
                                                    fontSize = 12.sp
                                                )
                                            } else if (activeProfile.isKidsProfile) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = stringResource(R.string.profile_kids_pin_required_note),
                                                    color = Color(0xFFFDE68A),
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            TvActionButton(
                                                text = stringResource(
                                                    if (appLockPin.isEmpty()) R.string.pin_action_set else R.string.pin_action_change
                                                ),
                                                icon = Icons.Default.Lock,
                                                onClick = {
                                                    pendingEnableFamilyAfterPinSetup = false
                                                    isPinRemovalMode = false
                                                    showPinSetupDialog = true
                                                },
                                                baseColor = TvAccentGold.copy(alpha = 0.88f),
                                                focusedColor = TvAccentGold,
                                                fillWidth = false,
                                                modifier = Modifier.height(48.dp)
                                            )

                                            if (appLockPin.isNotEmpty() && !activeProfile.isKidsProfile) {
                                                TvActionButton(
                                                    text = stringResource(R.string.pin_action_remove),
                                                    icon = Icons.Default.Delete,
                                                    onClick = {
                                                        pendingEnableFamilyAfterPinSetup = false
                                                        isPinRemovalMode = true
                                                        showPinSetupDialog = true
                                                    },
                                                    baseColor = Color(0xFFEF4444).copy(alpha = 0.28f),
                                                    focusedColor = Color(0xFFEF4444),
                                                    fillWidth = false,
                                                    modifier = Modifier.height(48.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // App Updates (GitHub Auto-Update) Card
                            item(key = "sys_updates") {
                                SettingsGlassCard {
                                    SettingsCardHeader(
                                        icon = Icons.Default.SystemUpdate,
                                        title = stringResource(R.string.settings_updates_title),
                                        subtitle = stringResource(
                                            R.string.settings_updates_desc,
                                            ps.salsa.tvlauncher.BuildConfig.VERSION_NAME,
                                            ps.salsa.tvlauncher.BuildConfig.VERSION_CODE
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    TvSelectField(
                                        label = stringResource(R.string.settings_updates_auto_check),
                                        options = listOf(
                                            true to stringResource(R.string.settings_seconds_enabled),
                                            false to stringResource(R.string.settings_seconds_disabled)
                                        ),
                                        selectedOption = autoCheckUpdates,
                                        onOptionSelected = { viewModel.setAutoCheckUpdates(it) }
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    TvActionButton(
                                        text = if (isCheckingUpdates) {
                                            stringResource(R.string.settings_updates_checking)
                                        } else {
                                            stringResource(R.string.settings_updates_check_now)
                                        },
                                        icon = Icons.Default.Refresh,
                                        onClick = { viewModel.checkForUpdates(onUpdateAvailable) },
                                        baseColor = TvAccentGold.copy(alpha = 0.88f),
                                        focusedColor = TvAccentGold,
                                        fillWidth = true,
                                        modifier = Modifier.testTag("settings_check_updates_btn")
                                    )
                                }
                            }

                            // Full Backup & Restore Card (moved to first settings page)
                            item(key = "sys_backup") {
                                BackupAndPerformanceSettingsCards(
                                    appLanguage = ps.salsa.tvlauncher.util.LocaleHelper.getEffectiveLanguage(appLanguage),
                                    isBackupBusy = isBackupBusy,
                                    backupFeedback = lastBackupDialogFeedback?.let { (ok, uiText) ->
                                        ok to uiText.asString(context)
                                    },
                                    onExportBackup = {
                                        val startDirectExport: (String?) -> Unit = { pw ->
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q || FilePermissionHelper.hasLegacyWritePermission(context)) {
                                                viewModel.exportBackup(context, backupPassword = pw)
                                            } else {
                                                runWithFilePermissionIfNeeded { viewModel.exportBackup(context, backupPassword = pw) }
                                            }
                                        }
                                        scope.launch {
                                            if (viewModel.hasAnyProfilePin()) {
                                                pendingSaveAsAfterPassword = false
                                                showExportBackupPasswordDialog = true
                                            } else {
                                                startDirectExport(null)
                                            }
                                        }
                                    },
                                    onSaveBackupAs = {
                                        val launchSaveAs: (String?) -> Unit = { pw ->
                                            pendingSaveAsBackupPassword = pw
                                            try {
                                                backupSaveAsDocumentLauncher.launch(ps.salsa.tvlauncher.util.BackupRestoreManager.BACKUP_FILE_NAME)
                                            } catch (_: Exception) {
                                                pendingSaveAsBackupPassword = null
                                                viewModel.exportBackup(context, backupPassword = pw)
                                            }
                                        }
                                        scope.launch {
                                            if (viewModel.hasAnyProfilePin()) {
                                                pendingSaveAsAfterPassword = true
                                                showExportBackupPasswordDialog = true
                                            } else {
                                                launchSaveAs(null)
                                            }
                                        }
                                    },
                                    onImportBackup = {
                                        viewModel.clearBackupDialogFeedback()
                                        viewModel.refreshDiscoveredBackups(context)
                                        showRestoreBackupDialog = true
                                    }
                                )
                            }

                            // Reset App Order (moved to first settings page)
                            item(key = "sys_reset_order") {
                                SettingActionTile(
                                    icon = Icons.Default.Restore,
                                    title = stringResource(R.string.settings_reset_order),
                                    desc = stringResource(R.string.settings_reset_order_desc),
                                    onClick = { viewModel.resetAppOrder() }
                                )
                            }

                            // Hidden Apps Section (moved to first settings page)
                            item(key = "sys_hidden_apps") {
                                val hiddenList = allApps.filter { it.isHidden }
                                SettingsGlassCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            SettingsCardHeader(
                                                icon = Icons.Default.VisibilityOff,
                                                title = stringResource(R.string.settings_hidden_apps),
                                                subtitle = if (hiddenList.isEmpty()) stringResource(R.string.settings_no_hidden_apps) else null
                                            )
                                        }

                                        if (hiddenList.isNotEmpty()) {
                                            Spacer(modifier = Modifier.width(12.dp))
                                            TvActionButton(
                                                text = stringResource(R.string.action_unhide),
                                                icon = Icons.Default.Visibility,
                                                onClick = { viewModel.unhideAllApps() },
                                                baseColor = TvAccentGold.copy(alpha = 0.88f),
                                                focusedColor = TvAccentGold
                                            )
                                        }
                                    }

                                    if (hiddenList.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            hiddenList.forEach { app ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(Color(0xFF0A101F).copy(alpha = 0.78f))
                                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = app.label,
                                                        color = TvTextPrimary,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        modifier = Modifier.weight(1f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    TvActionButton(
                                                        text = stringResource(R.string.action_unhide),
                                                        icon = Icons.Default.Visibility,
                                                        onClick = { viewModel.unhideApp(app.packageName) },
                                                        baseColor = Color(0xFF23304A),
                                                        focusedColor = TvAccentGold,
                                                        modifier = Modifier.height(38.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SettingsSection.WEB_SITES -> {
                        val allWebsites = customWebBookmarks + presetWebBookmarks.filter { !it.defaultIsGame }
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 32.dp)
                        ) {
                            // Unified Websites Card (Add Website + All Pre-Added & Manually Added Websites)
                            item(key = "web_bookmarks") {
                                SettingsGlassCard {
                                    SettingsCardHeader(
                                        icon = Icons.Default.Public,
                                        title = stringResource(R.string.settings_web_bookmarks_title),
                                        subtitle = stringResource(R.string.settings_web_bookmarks_desc)
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TvTextField(
                                            value = newBookmarkName,
                                            onValueChange = { newBookmarkName = it },
                                            placeholder = stringResource(R.string.settings_web_bookmark_name_hint),
                                            modifier = Modifier.weight(0.9f)
                                        )
                                        TvTextField(
                                            value = newBookmarkUrl,
                                            onValueChange = { newBookmarkUrl = it },
                                            placeholder = stringResource(R.string.settings_web_bookmark_url_hint),
                                            modifier = Modifier.weight(1.4f)
                                        )
                                        TvActionButton(
                                            text = stringResource(R.string.settings_web_bookmark_add),
                                            icon = Icons.Default.Add,
                                            onClick = {
                                                if (newBookmarkName.isNotBlank() && newBookmarkUrl.isNotBlank()) {
                                                    viewModel.addCustomWebBookmark(newBookmarkName, newBookmarkUrl)
                                                    newBookmarkName = ""
                                                    newBookmarkUrl = ""
                                                }
                                            },
                                            baseColor = TvAccentGold.copy(alpha = 0.88f),
                                            focusedColor = TvAccentGold,
                                            modifier = Modifier.height(52.dp)
                                        )
                                    }

                                    if (allWebsites.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            allWebsites.forEach { site ->
                                                val displayTitle = ps.salsa.tvlauncher.util.AppDisplayLocalization
                                                    .resolveLocalizedBookmarkTitle(site.id, site.title, appLanguage)
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(
                                                            if (site.isEnabled) Color(0xFF0E2235).copy(alpha = 0.88f)
                                                            else Color(0xFF0A101F).copy(alpha = 0.72f)
                                                        )
                                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(width = 52.dp, height = 34.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(Color(0xFF162238)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (site.id == ps.salsa.tvlauncher.util.AppDisplayLocalization.BOOKMARK_ID_YOUTUBE) {
                                                            ps.salsa.tvlauncher.ui.common.LocalizedYouTubeTileBanner(
                                                                label = displayTitle,
                                                                compact = true,
                                                                modifier = Modifier.fillMaxSize()
                                                            )
                                                        } else if (site.iconUrl.isNotBlank()) {
                                                            BookmarkTileImage(
                                                                iconUrl = site.iconUrl,
                                                                contentDescription = displayTitle,
                                                                modifier = Modifier.fillMaxSize(),
                                                                iconVerticalPadding = 2.dp,
                                                                iconHorizontalPadding = 3.dp
                                                            )
                                                        } else {
                                                            Icon(
                                                                imageVector = Icons.Default.Public,
                                                                contentDescription = null,
                                                                tint = if (site.isEnabled) TvAccentGold else TvAccentBlue,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = displayTitle,
                                                            color = TvTextPrimary,
                                                            fontSize = 14.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = site.url,
                                                            color = TvTextSecondary,
                                                            fontSize = 11.5.sp,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    TvActionButton(
                                                        text = stringResource(
                                                            if (site.isEnabled) R.string.action_enabled
                                                            else R.string.action_enable
                                                        ),
                                                        icon = if (site.isEnabled) Icons.Default.CheckCircle else Icons.Default.Add,
                                                        onClick = {
                                                            viewModel.setPresetWebBookmarkEnabled(site, !site.isEnabled)
                                                        },
                                                        baseColor = if (site.isEnabled) Color(0xFF16A34A).copy(alpha = 0.85f)
                                                        else Color.White.copy(alpha = 0.14f),
                                                        focusedColor = if (site.isEnabled) Color(0xFF22C55E) else TvAccentGold,
                                                        modifier = Modifier
                                                            .height(44.dp)
                                                            .testTag("toggle_preset_web_${site.id}")
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    TvActionButton(
                                                        text = stringResource(R.string.action_delete),
                                                        icon = Icons.Default.Delete,
                                                        onClick = {
                                                            viewModel.removeCustomWebBookmark(site.id)
                                                        },
                                                        baseColor = TvAccentRed.copy(alpha = 0.25f),
                                                        focusedColor = TvAccentRed,
                                                        modifier = Modifier
                                                            .height(44.dp)
                                                            .testTag("delete_preset_web_${site.id}")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Ready-Made Web Games (Separated from Websites — Enable / Disable / Delete)
                            val readyWebGames = presetWebBookmarks.filter { it.defaultIsGame }
                            if (readyWebGames.isNotEmpty()) {
                                item(key = "web_games") {
                                    SettingsGlassCard {
                                        SettingsCardHeader(
                                            icon = Icons.Default.SportsEsports,
                                            title = stringResource(R.string.settings_preset_web_games_title),
                                            subtitle = stringResource(R.string.settings_preset_web_games_desc)
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))

                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            readyWebGames.forEach { preset ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(
                                                            if (preset.isEnabled) Color(0xFF0E2235).copy(alpha = 0.88f)
                                                            else Color(0xFF0A101F).copy(alpha = 0.72f)
                                                        )
                                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(width = 52.dp, height = 34.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(Color(0xFF162238)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (preset.iconUrl.isNotBlank()) {
                                                            BookmarkTileImage(
                                                                iconUrl = preset.iconUrl,
                                                                contentDescription = preset.title,
                                                                modifier = Modifier.fillMaxSize(),
                                                                iconVerticalPadding = 2.dp,
                                                                iconHorizontalPadding = 3.dp
                                                            )
                                                        } else {
                                                            Icon(
                                                                imageVector = Icons.Default.SportsEsports,
                                                                contentDescription = null,
                                                                tint = if (preset.isEnabled) TvAccentGold else TvAccentBlue,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = preset.title,
                                                            color = TvTextPrimary,
                                                            fontSize = 14.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = preset.url,
                                                            color = TvTextSecondary,
                                                            fontSize = 11.5.sp,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    TvActionButton(
                                                        text = stringResource(
                                                            if (preset.isEnabled) R.string.action_enabled
                                                            else R.string.action_enable
                                                        ),
                                                        icon = if (preset.isEnabled) Icons.Default.CheckCircle else Icons.Default.Add,
                                                        onClick = {
                                                            viewModel.setPresetWebBookmarkEnabled(preset, !preset.isEnabled)
                                                        },
                                                        baseColor = if (preset.isEnabled) Color(0xFF16A34A).copy(alpha = 0.85f)
                                                        else Color.White.copy(alpha = 0.14f),
                                                        focusedColor = if (preset.isEnabled) Color(0xFF22C55E) else TvAccentGold,
                                                        modifier = Modifier
                                                            .height(44.dp)
                                                            .testTag("toggle_preset_game_${preset.id}")
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    TvActionButton(
                                                        text = stringResource(R.string.action_delete),
                                                        icon = Icons.Default.Delete,
                                                        onClick = {
                                                            viewModel.deletePresetWebBookmark(preset.id)
                                                        },
                                                        baseColor = TvAccentRed.copy(alpha = 0.25f),
                                                        focusedColor = TvAccentRed,
                                                        modifier = Modifier
                                                            .height(44.dp)
                                                            .testTag("delete_preset_game_${preset.id}")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (deletedPresetWebBookmarks.isNotEmpty()) {
                                item(key = "web_restore_deleted") {
                                    SettingActionTile(
                                        icon = Icons.Default.Restore,
                                        title = stringResource(R.string.settings_restore_deleted_web_presets),
                                        desc = stringResource(R.string.settings_web_section_subtitle),
                                        onClick = { viewModel.restoreDeletedPresetWebBookmarks() }
                                    )
                                }
                            }
                        }
                    }

                    SettingsSection.SCREENSAVER -> {
                        ScreensaverSettingsSection(
                            context = context,
                            viewModel = viewModel,
                            screensaverTimeout = screensaverTimeout,
                            screensaverMode = screensaverMode,
                            screensaverClockTheme = screensaverClockTheme,
                            newsVoiceEnabled = newsVoiceEnabled,
                            dashboardSoundMode = dashboardSoundMode,
                            dashboardCustomSoundUri = dashboardCustomSoundUri,
                            dashboardSoundVolume = dashboardSoundVolume,
                            screensaverVideo = screensaverVideo,
                            customScreensaverVideos = customScreensaverVideos,
                            deletedScreensaverPresets = deletedScreensaverPresets,
                            slideshowSource = slideshowSource,
                            slideshowFolderUri = slideshowFolderUri,
                            slideshowCustomPhotos = slideshowCustomPhotos,
                            slideshowIntervalSec = slideshowIntervalSec,
                            slideshowMotion = slideshowMotion,
                            slideshowTransition = slideshowTransition,
                            slideshowEffect = slideshowEffect,
                            slideshowClockMode = slideshowClockMode,
                            slideshowMusicMode = slideshowMusicMode,
                            slideshowCustomMusicUri = slideshowCustomMusicUri,
                            slideshowMusicVolume = slideshowMusicVolume,
                            slideshowShuffle = slideshowShuffle,
                            slideshowDimLevel = slideshowDimLevel,
                            broadcastTextLines = broadcastTextLines,
                            broadcastLineDurationSec = broadcastLineDurationSec,
                            broadcastMusicMode = broadcastMusicMode,
                            broadcastCustomMusicUri = broadcastCustomMusicUri,
                            broadcastMusicVolume = broadcastMusicVolume,
                            broadcastTheme = broadcastTheme,
                            broadcastVoiceEnabled = broadcastVoiceEnabled,
                            onShowTvFolderPicker = {
                                runWithFilePermissionIfNeeded { showTvFolderPickerDialog = true }
                            },
                            onLaunchMultiPhotosPicker = {
                                deviceMediaPicker.pickMultipleImages(
                                    onSystemPickerFallback = {
                                        try {
                                            slideshowMultiPhotosLauncher.launch(arrayOf("image/*"))
                                        } catch (_: Exception) {}
                                    }
                                ) { uris ->
                                    uris.forEach { uri ->
                                        try {
                                            context.contentResolver.takePersistableUriPermission(
                                                uri,
                                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                                            )
                                        } catch (_: Exception) {}
                                    }
                                    viewModel.addSlideshowCustomPhotos(uris.map { it.toString() })
                                }
                            },
                            onLaunchMusicPicker = {
                                deviceMediaPicker.pickAudio(
                                    onSystemPickerFallback = {
                                        try {
                                            slideshowMusicPickerLauncher.launch(arrayOf("audio/*"))
                                        } catch (_: Exception) {}
                                    }
                                ) { uri ->
                                    try {
                                        context.contentResolver.takePersistableUriPermission(
                                            uri,
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                                        )
                                    } catch (_: Exception) {}
                                    viewModel.setSlideshowCustomMusicUri(uri.toString())
                                }
                            },
                            onLaunchBroadcastMusicPicker = {
                                deviceMediaPicker.pickAudio(
                                    onSystemPickerFallback = {
                                        try {
                                            broadcastMusicPickerLauncher.launch(arrayOf("audio/*"))
                                        } catch (_: Exception) {}
                                    }
                                ) { uri ->
                                    try {
                                        context.contentResolver.takePersistableUriPermission(
                                            uri,
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                                        )
                                    } catch (_: Exception) {}
                                    viewModel.setBroadcastCustomMusicUri(uri.toString())
                                }
                            },
                            onLaunchDashboardMusicPicker = {
                                deviceMediaPicker.pickAudio(
                                    onSystemPickerFallback = {
                                        try {
                                            dashboardSoundPickerLauncher.launch(arrayOf("audio/*"))
                                        } catch (_: Exception) {}
                                    }
                                ) { uri ->
                                    try {
                                        context.contentResolver.takePersistableUriPermission(
                                            uri,
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                                        )
                                    } catch (_: Exception) {}
                                    viewModel.setDashboardCustomSoundUri(uri.toString())
                                }
                            },
                            onPickLocalScreensaverVideo = {
                                deviceMediaPicker.pickVideo(
                                    onSystemPickerFallback = {
                                        try {
                                            screensaverVideoPickerLauncher.launch(arrayOf("video/*"))
                                        } catch (_: Exception) {}
                                    }
                                ) { uri ->
                                    try {
                                        context.contentResolver.takePersistableUriPermission(
                                            uri,
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                                        )
                                    } catch (_: Exception) {}
                                    val displayName = FilePermissionHelper.queryDisplayName(context, uri)
                                    viewModel.addCustomScreensaverVideo(uri.toString(), displayName)
                                }
                            },
                            onPreviewScreensaver = { showPreviewScreensaver = true }
                        )
                    }

                    SettingsSection.IPTV -> {
                        IptvSettingsSection(
                            viewModel = viewModel,
                            iptvPlaylists = iptvPlaylists,
                            activeIptvPlaylist = activeIptvPlaylist,
                            autoResumeLastChannel = autoResumeLastChannel,
                            iptvPlaybackStability = iptvPlaybackStability,
                            epgUrlOverride = epgUrlOverride
                        )
                    }

                    SettingsSection.REMOTE_CONTROLS -> {
                        RemoteGuideSection()
                    }
                }
            }
        }
        }
        }

        if (showPreviewScreensaver) {
            AmbientScreensaverOverlay(
                is24hFormat = isClock24h,
                auroraColors = AuroraColors(),
                screensaverMode = screensaverMode,
                screensaverClockTheme = screensaverClockTheme,
                screensaverVideoId = screensaverVideo,
                wallpaperMode = if (screensaverWallpaper == "current") wallpaperMode else "custom",
                customWallpaperUrl = if (screensaverWallpaper == "current") customWallpaperUrl else screensaverWallpaper,
                isKidsProfile = activeProfile.isKidsProfile,
                activeKidsThemeId = activeProfile.kidsThemeId,
                activeKidsWallpaperUri = activeProfile.kidsWallpaperUri,
                onDismiss = { showPreviewScreensaver = false }
            )
        }

        if (showStorageManagerDialog) {
            AppStorageManagerDialog(
                onDismiss = { showStorageManagerDialog = false }
            )
        }

        if (showTvFolderPickerDialog) {
            ps.salsa.tvlauncher.ui.home.TvFolderPickerDialog(
                currentFolderUri = slideshowFolderUri,
                onFolderSelected = { pathOrUri ->
                    viewModel.setSlideshowFolderUri(pathOrUri)
                },
                onLaunchSystemPicker = {
                    try {
                        folderTreePickerLauncher.launch(null)
                    } catch (_: Exception) {}
                },
                onDismiss = { showTvFolderPickerDialog = false }
            )
        }

        pendingDnsModeAfterPin?.let { targetMode ->
            ps.salsa.tvlauncher.ui.home.AppLockPinDialog(
                title = stringResource(R.string.settings_filter_family),
                subtitle = stringResource(R.string.settings_app_lock_pin_desc),
                expectedPin = appLockPin,
                masterPin = masterAppLockPin,
                onPinVerified = {
                    pendingDnsModeAfterPin = null
                    if (targetMode == "off") {
                        viewModel.setDnsBlockerMode("off", context)
                    } else {
                        val vpnIntent = VpnService.prepare(context)
                        if (vpnIntent != null) {
                            pendingDnsModeForVpn = targetMode
                            vpnLauncher.launch(vpnIntent)
                        } else {
                            viewModel.setDnsBlockerMode(targetMode, context)
                        }
                    }
                },
                onDismiss = { pendingDnsModeAfterPin = null }
            )
        }

        if (showPinSetupDialog) {
            ps.salsa.tvlauncher.ui.home.AppLockPinSetupDialog(
                title = stringResource(
                    when {
                        isPinRemovalMode -> R.string.pin_action_remove
                        appLockPin.isEmpty() -> R.string.pin_action_set
                        else -> R.string.pin_action_change
                    }
                ),
                currentPin = appLockPin,
                masterPin = masterAppLockPin,
                isRemovalMode = isPinRemovalMode,
                onPinSaved = { updatedPin ->
                    viewModel.setAppLockPin(updatedPin)
                    val shouldEnableFamily = pendingEnableFamilyAfterPinSetup && updatedPin.isNotEmpty()
                    pendingEnableFamilyAfterPinSetup = false
                    isPinRemovalMode = false
                    showPinSetupDialog = false
                    if (shouldEnableFamily) {
                        val vpnIntent = VpnService.prepare(context)
                        if (vpnIntent != null) {
                            pendingDnsModeForVpn = "family"
                            vpnLauncher.launch(vpnIntent)
                        } else {
                            viewModel.setDnsBlockerMode("family", context)
                        }
                    }
                },
                onDismiss = {
                    pendingEnableFamilyAfterPinSetup = false
                    isPinRemovalMode = false
                    showPinSetupDialog = false
                }
            )
        }

        if (pendingFilePermissionAction != null) {
            val currentLayoutDir = androidx.compose.ui.platform.LocalLayoutDirection.current
            androidx.compose.ui.window.Dialog(
                onDismissRequest = { pendingFilePermissionAction = null }
            ) {
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalContext provides context,
                    androidx.compose.ui.platform.LocalConfiguration provides context.resources.configuration,
                    androidx.compose.ui.platform.LocalLayoutDirection provides currentLayoutDir
                ) {
                    androidx.compose.material3.Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = ps.salsa.tvlauncher.ui.theme.TvMidnightBackground.copy(alpha = 0.98f),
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
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = null,
                                tint = TvAccentGold,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = stringResource(R.string.file_permission_dialog_title),
                                color = TvTextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.file_permission_dialog_desc),
                                color = TvTextSecondary,
                                fontSize = 14.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                lineHeight = 20.sp
                            )
                            Spacer(modifier = Modifier.height(28.dp))

                            ps.salsa.tvlauncher.ui.common.TvFocusableCard(
                                onClick = {
                                    launchFilePermissionRequest()
                                },
                                scaleUpRatio = 1.05f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("dialog_grant_file_permission_btn")
                            ) { isFocused ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.1f),
                                            RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_grant_permission),
                                        color = if (isFocused) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            ps.salsa.tvlauncher.ui.common.TvFocusableCard(
                                onClick = { pendingFilePermissionAction = null },
                                scaleUpRatio = 1.04f,
                                elevation = 0.dp,
                                cardBackgroundColor = Color.Transparent,
                                useDefaultBorder = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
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

        if (showRestoreBackupDialog) {
            RestoreBackupChooserDialog(
                backups = discoveredBackups,
                isBusy = isBackupBusy,
                feedback = lastBackupDialogFeedback?.let { (ok, uiText) ->
                    ok to uiText.asString(context)
                },
                onBrowseSystemFile = {
                    try {
                        backupRestoreDocumentLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    } catch (_: Exception) {
                        viewModel.importBackup(context)
                    }
                },
                onRescan = {
                    viewModel.refreshDiscoveredBackups(context)
                },
                onSelectBackup = { item ->
                    viewModel.importBackupFromDiscovered(context, item)
                },
                onDismiss = {
                    showRestoreBackupDialog = false
                }
            )
        }

        if (showExportBackupPasswordDialog) {
            val proceedExport: (String?) -> Unit = { pw ->
                showExportBackupPasswordDialog = false
                val saveAs = pendingSaveAsAfterPassword
                pendingSaveAsAfterPassword = false
                if (saveAs) {
                    pendingSaveAsBackupPassword = pw
                    try {
                        backupSaveAsDocumentLauncher.launch(ps.salsa.tvlauncher.util.BackupRestoreManager.BACKUP_FILE_NAME)
                    } catch (_: Exception) {
                        pendingSaveAsBackupPassword = null
                        viewModel.exportBackup(context, backupPassword = pw)
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q || FilePermissionHelper.hasLegacyWritePermission(context)) {
                    viewModel.exportBackup(context, backupPassword = pw)
                } else {
                    runWithFilePermissionIfNeeded { viewModel.exportBackup(context, backupPassword = pw) }
                }
            }
            BackupPasswordDialog(
                isRestoreMode = false,
                onConfirmWithPassword = { pw -> proceedExport(pw) },
                onProceedWithoutPins = { proceedExport(null) },
                onDismiss = {
                    showExportBackupPasswordDialog = false
                    pendingSaveAsAfterPassword = false
                }
            )
        }

        pendingEncryptedBackupRestore?.let { pendingRestore ->
            BackupPasswordDialog(
                isRestoreMode = true,
                isWrongPassword = pendingRestore.isWrongPassword,
                onConfirmWithPassword = { pw ->
                    viewModel.submitEncryptedBackupRestorePassword(context, pw)
                },
                onProceedWithoutPins = {
                    viewModel.restoreEncryptedBackupWithoutPins(context)
                },
                onDismiss = {
                    viewModel.dismissEncryptedBackupRestorePrompt()
                }
            )
        }

        if (showProfileSwitcher) {
            ps.salsa.tvlauncher.ui.home.ProfileSwitcherDialog(
                onDismiss = { showProfileSwitcher = false }
            )
        }

        if (showDefaultHomeWizard) {
            DefaultHomeWizardScreen(
                onDismiss = {
                    showDefaultHomeWizard = false
                    isDefaultLauncher = viewModel.isDefaultLauncher(context)
                },
                onDefaultStatusChanged = { updated ->
                    isDefaultLauncher = updated
                }
            )
        }
    }
}
