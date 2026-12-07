package ps.salsa.tvlauncher.ui.settings

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.net.VpnService
import android.os.Build
import android.util.Log
import android.provider.Settings
import androidx.core.net.toUri
import ps.salsa.tvlauncher.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ps.salsa.tvlauncher.data.AppRepository
import ps.salsa.tvlauncher.data.EpgManager
import ps.salsa.tvlauncher.data.IptvRepository
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.model.AppItem
import ps.salsa.tvlauncher.data.model.IptvPlaylist
import ps.salsa.tvlauncher.data.model.WebBookmark
import ps.salsa.tvlauncher.data.update.AppUpdateInfo
import ps.salsa.tvlauncher.data.update.AppUpdateManager
import ps.salsa.tvlauncher.data.update.UpdateCheckResult
import ps.salsa.tvlauncher.util.LocaleHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class StatusUiText {
    data class Resource(val resId: Int, val formatArgs: List<Any> = emptyList()) : StatusUiText()
    data class Plural(val resId: Int, val quantity: Int, val formatArgs: List<Any> = listOf(quantity)) : StatusUiText()
    data class DynamicString(val value: String) : StatusUiText()
    
    fun asString(context: Context): String {
        return when (this) {
            is Resource -> context.getString(resId, *formatArgs.toTypedArray())
            is Plural -> context.resources.getQuantityString(resId, quantity, *formatArgs.toTypedArray())
            is DynamicString -> value
        }
    }
}

class SettingsViewModel(
    private val appRepository: AppRepository,
    private val iptvRepository: IptvRepository,
    val preferences: LauncherPreferences
) : ViewModel() {

    val isDynamicBgEnabled: StateFlow<Boolean> = preferences.isDynamicBackgroundEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val useDynamicColor: StateFlow<Boolean> = preferences.useDynamicColorFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setUseDynamicColor(enabled)
        }
    }

    val showRecentApps: StateFlow<Boolean> = preferences.showRecentAppsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setShowRecentApps(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setShowRecentApps(enabled)
        }
    }

    val lowRamMode: StateFlow<Boolean> = preferences.lowRamModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setLowRamMode(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setLowRamMode(enabled)
            _statusMessage.value = StatusUiText.DynamicString(
                if (enabled) "Lite / Low-RAM Mode Enabled" else "Lite / Low-RAM Mode Disabled"
            )
        }
    }

    val nightComfortMode: StateFlow<String> = preferences.nightComfortModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "off")

    fun setNightComfortMode(mode: String) {
        viewModelScope.launch {
            preferences.setNightComfortMode(mode)
        }
    }

    val newsVoiceEnabled: StateFlow<Boolean> = preferences.newsVoiceEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setNewsVoiceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setNewsVoiceEnabled(enabled)
        }
    }

    val dashboardSoundMode: StateFlow<String> = preferences.dashboardSoundModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "off")

    fun setDashboardSoundMode(mode: String) {
        viewModelScope.launch {
            preferences.setDashboardSoundMode(mode)
        }
    }

    val dashboardCustomSoundUri: StateFlow<String> = preferences.dashboardCustomSoundUriFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun setDashboardCustomSoundUri(uri: String) {
        viewModelScope.launch {
            preferences.setDashboardCustomSoundUri(uri)
            if (uri.isNotBlank()) {
                preferences.setDashboardSoundMode("custom_file")
            }
        }
    }

    val dashboardSoundVolume: StateFlow<Int> = preferences.dashboardSoundVolumeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 25)

    fun setDashboardSoundVolume(percent: Int) {
        viewModelScope.launch {
            preferences.setDashboardSoundVolume(percent)
        }
    }

    data class PendingEncryptedBackupRestore(
        val discovered: ps.salsa.tvlauncher.util.BackupRestoreManager.DiscoveredBackupFile? = null,
        val sourceUri: Uri? = null,
        val isWrongPassword: Boolean = false
    )

    private val _discoveredBackups = MutableStateFlow<List<ps.salsa.tvlauncher.util.BackupRestoreManager.DiscoveredBackupFile>>(emptyList())
    val discoveredBackups: StateFlow<List<ps.salsa.tvlauncher.util.BackupRestoreManager.DiscoveredBackupFile>> = _discoveredBackups.asStateFlow()

    private val _isBackupBusy = MutableStateFlow(false)
    val isBackupBusy: StateFlow<Boolean> = _isBackupBusy.asStateFlow()

    private val _lastBackupDialogFeedback = MutableStateFlow<Pair<Boolean, StatusUiText>?>(null)
    val lastBackupDialogFeedback: StateFlow<Pair<Boolean, StatusUiText>?> = _lastBackupDialogFeedback.asStateFlow()

    private val _pendingEncryptedBackupRestore = MutableStateFlow<PendingEncryptedBackupRestore?>(null)
    val pendingEncryptedBackupRestore: StateFlow<PendingEncryptedBackupRestore?> = _pendingEncryptedBackupRestore.asStateFlow()

    fun clearBackupDialogFeedback() {
        _lastBackupDialogFeedback.value = null
    }

    fun dismissEncryptedBackupRestorePrompt() {
        _pendingEncryptedBackupRestore.value = null
    }

    suspend fun hasAnyProfilePin(): Boolean = preferences.hasAnyProfilePin()

    fun refreshDiscoveredBackups(context: Context) {
        viewModelScope.launch {
            _discoveredBackups.value = ps.salsa.tvlauncher.util.BackupRestoreManager.discoverAvailableBackups(context)
        }
    }

    fun exportBackup(context: Context, targetUri: Uri? = null, backupPassword: String? = null) {
        viewModelScope.launch {
            _isBackupBusy.value = true
            _statusMessage.value = StatusUiText.Resource(R.string.backup_export_working)
            val result = ps.salsa.tvlauncher.util.BackupRestoreManager.exportBackupToFile(
                context = context,
                preferences = preferences,
                iptvRepository = iptvRepository,
                targetUri = targetUri,
                backupPassword = backupPassword
            )
            _isBackupBusy.value = false
            result.onSuccess { path ->
                val msg = StatusUiText.Resource(R.string.backup_save_success, listOf(LocaleHelper.bidiIsolate(path)))
                _statusMessage.value = msg
                _lastBackupDialogFeedback.value = true to msg
                _discoveredBackups.value = ps.salsa.tvlauncher.util.BackupRestoreManager.discoverAvailableBackups(context)
            }.onFailure { err ->
                val msg = StatusUiText.Resource(R.string.backup_save_error, listOf(LocaleHelper.bidiIsolate(err.message ?: "Error")))
                _statusMessage.value = msg
                _lastBackupDialogFeedback.value = false to msg
            }
        }
    }

    private fun finalizeSuccessfulRestore(path: String) {
        _pendingEncryptedBackupRestore.value = null
        appRepository.triggerReload()
        val msg = StatusUiText.Resource(R.string.backup_restore_success, listOf(LocaleHelper.bidiIsolate(path)))
        _statusMessage.value = msg
        _lastBackupDialogFeedback.value = true to msg
        viewModelScope.launch {
            try {
                iptvRepository.refreshActivePlaylistIfEmpty()
            } catch (_: Exception) {}
        }
    }

    private fun handleRestoreFailure(
        err: Throwable,
        discovered: ps.salsa.tvlauncher.util.BackupRestoreManager.DiscoveredBackupFile? = null,
        sourceUri: Uri? = null
    ) {
        when (err) {
            is ps.salsa.tvlauncher.data.local.BackupPasswordRequiredException -> {
                _statusMessage.value = null
                _pendingEncryptedBackupRestore.value = PendingEncryptedBackupRestore(
                    discovered = discovered,
                    sourceUri = sourceUri,
                    isWrongPassword = false
                )
            }
            is ps.salsa.tvlauncher.data.local.BackupWrongPasswordException -> {
                val msg = StatusUiText.Resource(R.string.backup_wrong_password_error)
                _statusMessage.value = msg
                _lastBackupDialogFeedback.value = false to msg
                _pendingEncryptedBackupRestore.value = PendingEncryptedBackupRestore(
                    discovered = discovered,
                    sourceUri = sourceUri,
                    isWrongPassword = true
                )
            }
            else -> {
                val msg = StatusUiText.Resource(
                    R.string.backup_restore_error,
                    listOf(LocaleHelper.bidiIsolate(err.message ?: "Error"))
                )
                _statusMessage.value = msg
                _lastBackupDialogFeedback.value = false to msg
            }
        }
    }

    fun submitEncryptedBackupRestorePassword(context: Context, password: String) {
        val pending = _pendingEncryptedBackupRestore.value ?: return
        when {
            pending.discovered != null -> importBackupFromDiscovered(
                context = context,
                backup = pending.discovered,
                backupPassword = password
            )
            pending.sourceUri != null -> importBackupFromUri(
                context = context,
                uri = pending.sourceUri,
                backupPassword = password
            )
            else -> importBackup(context = context, backupPassword = password)
        }
    }

    fun restoreEncryptedBackupWithoutPins(context: Context) {
        val pending = _pendingEncryptedBackupRestore.value ?: return
        _pendingEncryptedBackupRestore.value = null
        when {
            pending.discovered != null -> importBackupFromDiscovered(
                context = context,
                backup = pending.discovered,
                skipEncryptedPins = true
            )
            pending.sourceUri != null -> importBackupFromUri(
                context = context,
                uri = pending.sourceUri,
                skipEncryptedPins = true
            )
            else -> importBackup(context = context, skipEncryptedPins = true)
        }
    }

    fun importBackup(
        context: Context,
        backupPassword: String? = null,
        skipEncryptedPins: Boolean = false
    ) {
        viewModelScope.launch {
            _isBackupBusy.value = true
            _statusMessage.value = StatusUiText.Resource(R.string.backup_restore_working)
            val result = ps.salsa.tvlauncher.util.BackupRestoreManager.importBackupFromFile(
                context = context,
                preferences = preferences,
                iptvRepository = iptvRepository,
                backupPassword = backupPassword,
                skipEncryptedPins = skipEncryptedPins
            )
            _isBackupBusy.value = false
            result.onSuccess { path ->
                finalizeSuccessfulRestore(path)
            }.onFailure { err ->
                handleRestoreFailure(err)
            }
        }
    }

    fun importBackupFromDiscovered(
        context: Context,
        backup: ps.salsa.tvlauncher.util.BackupRestoreManager.DiscoveredBackupFile,
        backupPassword: String? = null,
        skipEncryptedPins: Boolean = false
    ) {
        viewModelScope.launch {
            _isBackupBusy.value = true
            _statusMessage.value = StatusUiText.Resource(R.string.backup_restore_working)
            val result = ps.salsa.tvlauncher.util.BackupRestoreManager.importBackupFromDiscovered(
                context = context,
                discovered = backup,
                preferences = preferences,
                iptvRepository = iptvRepository,
                backupPassword = backupPassword,
                skipEncryptedPins = skipEncryptedPins
            )
            _isBackupBusy.value = false
            result.onSuccess { path ->
                finalizeSuccessfulRestore(path)
            }.onFailure { err ->
                handleRestoreFailure(err, discovered = backup)
            }
        }
    }

    fun importBackupFromUri(
        context: Context,
        uri: Uri,
        backupPassword: String? = null,
        skipEncryptedPins: Boolean = false
    ) {
        viewModelScope.launch {
            _isBackupBusy.value = true
            _statusMessage.value = StatusUiText.Resource(R.string.backup_restore_working)
            val result = ps.salsa.tvlauncher.util.BackupRestoreManager.importBackupFromFile(
                context = context,
                preferences = preferences,
                iptvRepository = iptvRepository,
                sourceUri = uri,
                backupPassword = backupPassword,
                skipEncryptedPins = skipEncryptedPins
            )
            _isBackupBusy.value = false
            result.onSuccess { path ->
                finalizeSuccessfulRestore(path)
            }.onFailure { err ->
                handleRestoreFailure(err, sourceUri = uri)
            }
        }
    }

    val customWebBookmarks: StateFlow<List<WebBookmark>> = preferences.customWebBookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val presetWebBookmarks: StateFlow<List<WebBookmark>> = preferences.presetWebBookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LauncherPreferences.PRESET_WEB_BOOKMARKS)

    val deletedPresetWebBookmarks: StateFlow<Set<String>> = preferences.deletedPresetWebBookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun setPresetWebBookmarkEnabled(bookmark: WebBookmark, enabled: Boolean) {
        viewModelScope.launch {
            preferences.setPresetWebBookmarkEnabled(bookmark.id, enabled)
            appRepository.triggerReload()
            if (enabled && bookmark.iconUrl.isBlank()) {
                appRepository.resolveBookmarkIconAsync(bookmark.id, bookmark.url)
            }
            _statusMessage.value = StatusUiText.Resource(
                if (enabled) R.string.status_preset_bookmark_enabled
                else R.string.status_preset_bookmark_disabled
            )
        }
    }

    fun deletePresetWebBookmark(id: String) {
        viewModelScope.launch {
            preferences.deletePresetWebBookmark(id)
            appRepository.triggerReload()
            _statusMessage.value = StatusUiText.Resource(R.string.status_bookmark_removed)
        }
    }

    fun restoreDeletedPresetWebBookmarks() {
        viewModelScope.launch {
            preferences.restoreDeletedPresetWebBookmarks()
            appRepository.triggerReload()
            preloadPresetBookmarkIcons()
            _statusMessage.value = StatusUiText.Resource(R.string.status_preset_bookmarks_restored)
        }
    }

    fun preloadPresetBookmarkIcons() {
        viewModelScope.launch {
            val currentPresets = preferences.presetWebBookmarksFlow.first()
            appRepository.resolveMissingBookmarkIconsAsync(currentPresets)
        }
    }

    fun addCustomWebBookmark(title: String, url: String) {
        if (title.isBlank() || url.isBlank()) return
        viewModelScope.launch {
            val id = preferences.addCustomWebBookmark(title, url)
            appRepository.triggerReload()
            if (id.isNotBlank()) {
                appRepository.resolveBookmarkIconAsync(id, url)
            }
            _statusMessage.value = StatusUiText.Resource(R.string.status_bookmark_added)
        }
    }

    fun removeCustomWebBookmark(id: String) {
        viewModelScope.launch {
            preferences.removeCustomWebBookmark(id)
            appRepository.triggerReload()
            _statusMessage.value = StatusUiText.Resource(R.string.status_bookmark_removed)
        }
    }

    val autoResumeLastChannel: StateFlow<Boolean> = preferences.autoResumeLastChannelFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setAutoResumeLastChannel(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setAutoResumeLastChannel(enabled)
        }
    }

    val iptvPlaybackStability: StateFlow<String> = preferences.iptvPlaybackStabilityFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), preferences.getCachedIptvPlaybackStability())

    fun setIptvPlaybackStability(mode: String) {
        viewModelScope.launch {
            preferences.setIptvPlaybackStability(mode)
        }
    }

    val epgUrlOverride: StateFlow<String> = preferences.epgUrlOverrideFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun setEpgUrlOverride(url: String) {
        viewModelScope.launch {
            val trimmed = url.trim()
            preferences.setEpgUrlOverride(trimmed)
            val targetUrl = trimmed.ifBlank { activeIptvPlaylist.value?.epgUrl.orEmpty() }
            if (targetUrl.isNotBlank()) {
                EpgManager.loadEpgIfNeeded(targetUrl, force = true)
            }
            _statusMessage.value = StatusUiText.Resource(R.string.status_epg_refreshed)
        }
    }

    fun refreshEpg() {
        viewModelScope.launch {
            val targetUrl = epgUrlOverride.value.ifBlank { activeIptvPlaylist.value?.epgUrl.orEmpty() }
            if (targetUrl.isNotBlank()) {
                val res = EpgManager.loadEpgIfNeeded(targetUrl, force = true)
                _statusMessage.value = res.fold(
                    onSuccess = { StatusUiText.Resource(R.string.status_epg_refreshed) },
                    onFailure = { err -> StatusUiText.DynamicString("EPG: ${err.message}") }
                )
            }
        }
    }

    val isClock24h: StateFlow<Boolean> = preferences.isClock24h
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val isClockSecondsEnabled: StateFlow<Boolean> = preferences.isClockSecondsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setClockSecondsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setClockSecondsEnabled(enabled)
        }
    }

    val clockSize: StateFlow<String> = preferences.clockSizeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "large")

    fun setClockSize(size: String) {
        viewModelScope.launch {
            preferences.setClockSize(size)
        }
    }

    val dateFormatStyle: StateFlow<String> = preferences.dateFormatStyleFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "full")

    fun setDateFormatStyle(style: String) {
        viewModelScope.launch {
            preferences.setDateFormatStyle(style)
        }
    }

    val greetingMode: StateFlow<String> = preferences.greetingModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "poetic")

    fun setGreetingMode(mode: String) {
        viewModelScope.launch {
            preferences.setGreetingMode(mode)
        }
    }

    val customGreetingText: StateFlow<String> = preferences.customGreetingTextFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun setCustomGreetingText(text: String) {
        viewModelScope.launch {
            preferences.setCustomGreetingText(text)
        }
    }

    val appsPerRow: StateFlow<Int> = preferences.appsPerRowFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 5)

    val appsTopOffset: StateFlow<Int> = preferences.appsTopOffsetFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 450)

    fun setAppsTopOffset(offsetDp: Int) {
        viewModelScope.launch {
            preferences.setAppsTopOffset(offsetDp)
        }
    }

    val wallpaperMode: StateFlow<String> = preferences.wallpaperModeFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "animated_aurora")

    val customWallpaperUrl: StateFlow<String> = preferences.customWallpaperUrlFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    val wallpaperVisibility: StateFlow<Int> = preferences.wallpaperVisibilityFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, 100)

    fun setWallpaperVisibility(percent: Int) {
        viewModelScope.launch {
            preferences.setWallpaperVisibility(percent)
        }
    }

    val headerControlMode: StateFlow<String> = preferences.headerControlModeFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "both")

    fun setHeaderControlMode(mode: String) {
        viewModelScope.launch {
            preferences.setHeaderControlMode(mode)
        }
    }

    val iptvUrl: StateFlow<String> = preferences.iptvPlaylistUrlFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val language: StateFlow<String> = preferences.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "system")

    val dnsBlockerMode: StateFlow<String> = preferences.dnsBlockerModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "off")

    val appLockPin: StateFlow<String> = preferences.appLockPinFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val masterAppLockPin: StateFlow<String> = preferences.masterAppLockPinFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val activeProfile: StateFlow<ps.salsa.tvlauncher.data.model.UserProfile> = preferences.activeProfileFlow
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            ps.salsa.tvlauncher.data.model.UserProfile(
                id = LauncherPreferences.DEFAULT_PROFILE_ID,
                name = "Main"
            )
        )

    fun setAppLockPin(pin: String) {
        val clean = pin.trim()
        if (clean.isEmpty()) {
            viewModelScope.launch {
                preferences.setAppLockPin("")
                _statusMessage.value = StatusUiText.Resource(R.string.status_app_lock_pin_removed)
            }
        } else if (clean.length == 4 && clean.all { it.isDigit() }) {
            viewModelScope.launch {
                preferences.setAppLockPin(clean)
                _statusMessage.value = StatusUiText.Resource(R.string.status_app_lock_pin_saved)
            }
        } else {
            _statusMessage.value = StatusUiText.Resource(R.string.status_app_lock_pin_invalid)
        }
    }

    fun setActiveProfileKidsTheme(themeId: String) {
        viewModelScope.launch {
            preferences.setActiveProfileKidsTheme(themeId)
            _statusMessage.value = StatusUiText.Resource(R.string.status_wallpaper_style_updated)
        }
    }

    val autoCheckUpdates: StateFlow<Boolean> = preferences.autoCheckUpdatesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    private val _isCheckingUpdates = MutableStateFlow(false)
    val isCheckingUpdates: StateFlow<Boolean> = _isCheckingUpdates.asStateFlow()

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setAutoCheckUpdates(enabled)
        }
    }

    fun checkForUpdates(onUpdateAvailable: (AppUpdateInfo) -> Unit) {
        if (_isCheckingUpdates.value) return
        viewModelScope.launch {
            _isCheckingUpdates.value = true
            _statusMessage.value = StatusUiText.Resource(R.string.settings_updates_checking)
            when (val result = AppUpdateManager.checkForUpdates()) {
                is UpdateCheckResult.UpdateAvailable -> {
                    _statusMessage.value = null
                    onUpdateAvailable(result.info)
                }
                UpdateCheckResult.UpToDate -> {
                    _statusMessage.value = StatusUiText.Resource(
                        R.string.status_update_up_to_date,
                        listOf(LocaleHelper.bidiIsolate(ps.salsa.tvlauncher.BuildConfig.VERSION_NAME))
                    )
                }
                is UpdateCheckResult.Error -> {
                    _statusMessage.value = StatusUiText.Resource(
                        R.string.status_update_check_failed,
                        listOf(LocaleHelper.bidiIsolate(result.message))
                    )
                }
            }
            _isCheckingUpdates.value = false
        }
    }

    val glassOpacity: StateFlow<Int> = preferences.glassOpacityFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 75)

    fun setGlassOpacity(percent: Int) {
        viewModelScope.launch {
            preferences.setGlassOpacity(percent)
        }
    }

    val screensaverTimeout: StateFlow<String> = preferences.screensaverTimeoutFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "10")

    fun setScreensaverTimeout(timeout: String) {
        viewModelScope.launch {
            preferences.setScreensaverTimeout(timeout)
        }
    }

    val screensaverMode: StateFlow<String> = preferences.screensaverModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "clock_date")

    fun setScreensaverMode(mode: String) {
        viewModelScope.launch {
            preferences.setScreensaverMode(mode)
        }
    }

    val screensaverClockTheme: StateFlow<String> = preferences.screensaverClockThemeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "classic")

    fun setScreensaverClockTheme(themeId: String) {
        viewModelScope.launch {
            preferences.setScreensaverClockTheme(themeId)
        }
    }

    val screensaverWallpaper: StateFlow<String> = preferences.screensaverWallpaperFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "current")

    fun setScreensaverWallpaper(wallpaper: String) {
        viewModelScope.launch {
            preferences.setScreensaverWallpaper(wallpaper)
        }
    }

    val screensaverVideo: StateFlow<String> = preferences.screensaverVideoFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "EG_g7BFaL5s")

    val customScreensaverVideos: StateFlow<Set<String>> = preferences.customScreensaverVideosFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val deletedScreensaverPresets: StateFlow<Set<String>> = preferences.deletedScreensaverPresetsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun setScreensaverVideo(videoId: String) {
        viewModelScope.launch {
            preferences.setScreensaverVideo(videoId.trim())
            preferences.setScreensaverMode("video_stream")
        }
    }

    fun addCustomScreensaverVideo(videoInput: String, customTitle: String = "") {
        val extractedId = extractYouTubeId(videoInput)
        if (extractedId.isBlank()) return
        viewModelScope.launch {
            preferences.addCustomScreensaverVideo(extractedId, customTitle)
            preferences.setScreensaverMode("video_stream")
            _statusMessage.value = StatusUiText.Resource(R.string.status_screensaver_video_added)
            if (customTitle.isBlank() && ps.salsa.tvlauncher.util.YouTubeVideoMetadataHelper.isYouTubeVideoId(extractedId)) {
                val metadata = ps.salsa.tvlauncher.util.YouTubeVideoMetadataHelper.resolve(
                    context = null,
                    videoId = extractedId,
                    appLanguageCode = language.value
                )
                if (metadata != null && metadata.originalTitle.isNotBlank()) {
                    preferences.addCustomScreensaverVideo(extractedId, metadata.originalTitle)
                }
            }
        }
    }

    fun updateCustomScreensaverVideoTitle(videoId: String, originalTitle: String) {
        val cleanId = videoId.trim()
        val cleanTitle = originalTitle.trim()
        if (cleanId.isBlank() || cleanTitle.isBlank()) return
        viewModelScope.launch {
            val currentSet = customScreensaverVideos.value
            val existingEntry = currentSet.firstOrNull { it.substringBefore("|").trim() == cleanId }
            if (existingEntry != null) {
                val savedTitle = existingEntry.substringAfter("|", "").trim()
                if (savedTitle.isBlank() || savedTitle.contains(cleanId)) {
                    preferences.addCustomScreensaverVideo(cleanId, cleanTitle)
                }
            }
        }
    }

    fun deleteScreensaverVideo(videoId: String) {
        viewModelScope.launch {
            preferences.deleteScreensaverVideo(videoId)
            _statusMessage.value = StatusUiText.Resource(R.string.status_screensaver_video_removed)
        }
    }

    fun restoreDefaultScreensaverVideos() {
        viewModelScope.launch {
            preferences.restoreDefaultScreensaverVideos()
            _statusMessage.value = StatusUiText.Resource(R.string.status_screensaver_videos_restored)
        }
    }

    // --- Photo Slideshow Screensaver State & Actions ---

    val slideshowSource: StateFlow<String> = preferences.slideshowSourceFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "online_all")

    fun setSlideshowSource(source: String) {
        viewModelScope.launch {
            preferences.setSlideshowSource(source)
        }
    }

    val slideshowFolderUri: StateFlow<String> = preferences.slideshowFolderUriFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun setSlideshowFolderUri(uri: String) {
        viewModelScope.launch {
            preferences.setSlideshowFolderUri(uri)
            if (uri.isNotBlank()) {
                preferences.setSlideshowSource("folder")
            }
        }
    }

    val slideshowCustomPhotos: StateFlow<Set<String>> = preferences.slideshowCustomPhotosFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun addSlideshowCustomPhotos(uris: Collection<String>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            preferences.addSlideshowCustomPhotos(uris)
            preferences.setSlideshowSource("custom_photos")
        }
    }

    fun clearSlideshowCustomPhotos() {
        viewModelScope.launch {
            preferences.clearSlideshowCustomPhotos()
        }
    }

    val slideshowIntervalSec: StateFlow<Int> = preferences.slideshowIntervalSecFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 10)

    fun setSlideshowIntervalSec(seconds: Int) {
        viewModelScope.launch {
            preferences.setSlideshowIntervalSec(seconds)
        }
    }

    val slideshowMotion: StateFlow<String> = preferences.slideshowMotionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "ken_burns")

    fun setSlideshowMotion(motion: String) {
        viewModelScope.launch {
            preferences.setSlideshowMotion(motion)
        }
    }

    val slideshowTransition: StateFlow<String> = preferences.slideshowTransitionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "crossfade")

    fun setSlideshowTransition(transition: String) {
        viewModelScope.launch {
            preferences.setSlideshowTransition(transition)
        }
    }

    val slideshowEffect: StateFlow<String> = preferences.slideshowEffectFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "snow")

    fun setSlideshowEffect(effect: String) {
        viewModelScope.launch {
            preferences.setSlideshowEffect(effect)
        }
    }

    val slideshowClockMode: StateFlow<String> = preferences.slideshowClockModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "corner_full")

    fun setSlideshowClockMode(mode: String) {
        viewModelScope.launch {
            preferences.setSlideshowClockMode(mode)
        }
    }

    val slideshowMusicMode: StateFlow<String> = preferences.slideshowMusicModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "off")

    fun setSlideshowMusicMode(mode: String) {
        viewModelScope.launch {
            preferences.setSlideshowMusicMode(mode)
        }
    }

    val slideshowCustomMusicUri: StateFlow<String> = preferences.slideshowCustomMusicUriFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun setSlideshowCustomMusicUri(uri: String) {
        viewModelScope.launch {
            preferences.setSlideshowCustomMusicUri(uri)
            if (uri.isNotBlank()) {
                preferences.setSlideshowMusicMode("custom_file")
            }
        }
    }

    val slideshowMusicVolume: StateFlow<Int> = preferences.slideshowMusicVolumeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 50)

    fun setSlideshowMusicVolume(percent: Int) {
        viewModelScope.launch {
            preferences.setSlideshowMusicVolume(percent)
        }
    }

    val slideshowShuffle: StateFlow<Boolean> = preferences.slideshowShuffleFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun setSlideshowShuffle(shuffle: Boolean) {
        viewModelScope.launch {
            preferences.setSlideshowShuffle(shuffle)
        }
    }

    val slideshowDimLevel: StateFlow<Int> = preferences.slideshowDimLevelFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 20)

    fun setSlideshowDimLevel(percent: Int) {
        viewModelScope.launch {
            preferences.setSlideshowDimLevel(percent)
        }
    }

    val broadcastTextLines: StateFlow<String> = preferences.broadcastTextLinesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun setBroadcastTextLines(text: String) {
        viewModelScope.launch {
            preferences.setBroadcastTextLines(text)
        }
    }

    val broadcastLineDurationSec: StateFlow<Int> = preferences.broadcastLineDurationSecFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 5)

    fun setBroadcastLineDurationSec(seconds: Int) {
        viewModelScope.launch {
            preferences.setBroadcastLineDurationSec(seconds)
        }
    }

    val broadcastMusicMode: StateFlow<String> = preferences.broadcastMusicModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "off")

    fun setBroadcastMusicMode(mode: String) {
        viewModelScope.launch {
            preferences.setBroadcastMusicMode(mode)
        }
    }

    val broadcastCustomMusicUri: StateFlow<String> = preferences.broadcastCustomMusicUriFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun setBroadcastCustomMusicUri(uri: String) {
        viewModelScope.launch {
            preferences.setBroadcastCustomMusicUri(uri)
            if (uri.isNotBlank()) {
                preferences.setBroadcastMusicMode("custom_file")
            }
        }
    }

    val broadcastMusicVolume: StateFlow<Int> = preferences.broadcastMusicVolumeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 50)

    fun setBroadcastMusicVolume(percent: Int) {
        viewModelScope.launch {
            preferences.setBroadcastMusicVolume(percent)
        }
    }

    val broadcastTheme: StateFlow<String> = preferences.broadcastThemeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "studio_classic")

    fun setBroadcastTheme(themeId: String) {
        viewModelScope.launch {
            preferences.setBroadcastTheme(themeId)
        }
    }

    val broadcastVoiceEnabled: StateFlow<Boolean> = preferences.broadcastVoiceEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setBroadcastVoiceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setBroadcastVoiceEnabled(enabled)
        }
    }

    private fun extractYouTubeId(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""
        return ps.salsa.tvlauncher.ui.home.extractYouTubeVideoId(trimmed)
    }



    val showOnlyTvApps: StateFlow<Boolean> = preferences.showOnlyTvAppsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun setShowOnlyTvApps(tvOnly: Boolean) {
        viewModelScope.launch {
            preferences.setShowOnlyTvApps(tvOnly)
        }
    }

    val allApps: StateFlow<List<AppItem>> = appRepository.allAppsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _statusMessage = MutableStateFlow<StatusUiText?>(null)
    val statusMessage: StateFlow<StatusUiText?> = _statusMessage.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun setAppsPerRow(count: Int) {
        viewModelScope.launch {
            preferences.setAppsPerRow(count)
            _statusMessage.value = StatusUiText.Plural(R.plurals.status_apps_per_row_updated, count)
        }
    }

    fun setDynamicBgEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setDynamicBackgroundEnabled(enabled)
        }
    }

    fun setClock24h(is24h: Boolean) {
        viewModelScope.launch {
            preferences.setClock24h(is24h)
        }
    }

    fun setWallpaperMode(mode: String) {
        viewModelScope.launch {
            preferences.setWallpaperMode(mode)
            _statusMessage.value = StatusUiText.Resource(R.string.status_wallpaper_style_updated)
        }
    }

    fun setCustomWallpaperUrl(url: String) {
        viewModelScope.launch {
            preferences.setCustomWallpaperUrl(url)
            preferences.setWallpaperMode("custom")
            _statusMessage.value = StatusUiText.Resource(R.string.status_custom_wallpaper_applied)
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            preferences.setLanguage(lang)
            _statusMessage.value = StatusUiText.Resource(R.string.status_language_saved)
        }
    }

    fun setDnsBlockerMode(mode: String, context: Context) {
        viewModelScope.launch {
            val targetProfileId = preferences.activeProfileIdFlow.first()
            if (mode != "off") {
                val vpnIntent = VpnService.prepare(context)
                if (vpnIntent != null) {
                    _statusMessage.value = StatusUiText.Resource(R.string.status_vpn_permission_required)
                } else {
                    preferences.setDnsBlockerModeForProfile(targetProfileId, mode)
                    startAdsBlockerService(context, mode)
                    _statusMessage.value = StatusUiText.Resource(
                        if (mode == "family") R.string.status_family_protection_enabled else R.string.status_ads_blocker_enabled
                    )
                }
            } else {
                preferences.setDnsBlockerModeForProfile(targetProfileId, "off")
                stopAdsBlockerService(context)
                _statusMessage.value = StatusUiText.Resource(R.string.status_protection_disabled)
            }
        }
    }

    private fun startAdsBlockerService(context: Context, mode: String) {
        try {
            ps.salsa.tvlauncher.service.DnsBlockerService.startWithMode(context, mode)
        } catch (e: Exception) {
            Log.e("SettingsViewModel", "Failed to start DNS Blocker service", e)
        }
    }

    private fun stopAdsBlockerService(context: Context) {
        try {
            ps.salsa.tvlauncher.service.DnsBlockerService.stopImmediately(context)
        } catch (e: Exception) {
            Log.e("SettingsViewModel", "Failed to stop DNS Blocker service", e)
        }
    }

    fun unhideApp(packageName: String) {
        viewModelScope.launch {
            appRepository.unhideApp(packageName)
            _statusMessage.value = StatusUiText.Resource(R.string.status_app_unhidden)
        }
    }

    fun unhideAllApps() {
        viewModelScope.launch {
            appRepository.unhideAll()
            _statusMessage.value = StatusUiText.Resource(R.string.status_all_apps_restored)
        }
    }

    fun resetAppOrder() {
        viewModelScope.launch {
            appRepository.resetOrder()
            _statusMessage.value = StatusUiText.Resource(R.string.status_app_order_reset)
        }
    }

    val iptvPlaylists: StateFlow<List<IptvPlaylist>> = iptvRepository.playlistsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeIptvPlaylist: StateFlow<IptvPlaylist?> = iptvRepository.activePlaylistFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private fun playlistErrorToUiText(throwable: Throwable): StatusUiText {
        return when (val err = IptvRepository.mapError(throwable)) {
            is ps.salsa.tvlauncher.data.IptvPlaylistError.HttpError ->
                StatusUiText.Resource(R.string.iptv_playlist_error_http, listOf(err.statusCode))
            is ps.salsa.tvlauncher.data.IptvPlaylistError.RedirectError -> when (err.reason) {
                ps.salsa.tvlauncher.data.RedirectFailureReason.TOO_MANY_REDIRECTS ->
                    StatusUiText.Resource(R.string.iptv_playlist_error_too_many_redirects)
                ps.salsa.tvlauncher.data.RedirectFailureReason.MISSING_LOCATION ->
                    StatusUiText.Resource(R.string.iptv_playlist_error_invalid_redirect)
            }
            is ps.salsa.tvlauncher.data.IptvPlaylistError.NetworkError -> if (err.detail.isNotBlank()) {
                StatusUiText.Resource(
                    R.string.iptv_playlist_error_network_detail,
                    listOf(LocaleHelper.bidiIsolate(err.detail))
                )
            } else {
                StatusUiText.Resource(R.string.iptv_playlist_error_network)
            }
            ps.salsa.tvlauncher.data.IptvPlaylistError.EmptyPlaylist ->
                StatusUiText.Resource(R.string.iptv_playlist_error_empty_channels)
            ps.salsa.tvlauncher.data.IptvPlaylistError.EmptyUrl ->
                StatusUiText.Resource(R.string.iptv_playlist_error_empty_url)
            ps.salsa.tvlauncher.data.IptvPlaylistError.PlaylistNotFound ->
                StatusUiText.Resource(R.string.iptv_playlist_error_not_found)
            ps.salsa.tvlauncher.data.IptvPlaylistError.NoActivePlaylist ->
                StatusUiText.Resource(R.string.iptv_playlist_error_no_active)
        }
    }

    fun addIptvPlaylist(name: String, url: String) {
        viewModelScope.launch {
            val result = iptvRepository.addPlaylist(name, url, activateImmediately = true)
            result.onSuccess { count ->
                _statusMessage.value = StatusUiText.Plural(R.plurals.status_playlist_added, count)
            }.onFailure { err ->
                _statusMessage.value = playlistErrorToUiText(err)
            }
        }
    }

    fun switchIptvPlaylist(playlistId: Long) {
        viewModelScope.launch {
            val result = iptvRepository.switchActivePlaylist(playlistId)
            result.onSuccess { count ->
                _statusMessage.value = StatusUiText.Plural(R.plurals.status_playlist_switch_success, count)
            }.onFailure { err ->
                _statusMessage.value = playlistErrorToUiText(err)
            }
        }
    }

    fun refreshIptvPlaylist() {
        viewModelScope.launch {
            val result = iptvRepository.refreshActivePlaylist()
            result.onSuccess { count ->
                _statusMessage.value = StatusUiText.Plural(R.plurals.status_playlist_synced, count)
            }.onFailure { err ->
                _statusMessage.value = playlistErrorToUiText(err)
            }
        }
    }

    fun deleteIptvPlaylist(playlistId: Long) {
        viewModelScope.launch {
            iptvRepository.deletePlaylist(playlistId)
            _statusMessage.value = StatusUiText.Resource(R.string.status_playlist_removed)
        }
    }

    fun deleteAllIptvPlaylists() {
        viewModelScope.launch {
            iptvRepository.deleteAllPlaylists()
            _statusMessage.value = StatusUiText.Resource(R.string.status_all_playlists_removed)
        }
    }

    fun loadPresetPlaylists() {
        viewModelScope.launch {
            val result = iptvRepository.loadPresetPlaylists()
            result.onSuccess { count ->
                if (count > 0) {
                    _statusMessage.value = StatusUiText.Plural(R.plurals.status_presets_loaded, count)
                } else {
                    _statusMessage.value = StatusUiText.Resource(R.string.status_presets_already_loaded)
                }
            }.onFailure { err ->
                _statusMessage.value = playlistErrorToUiText(err)
            }
        }
    }

    fun loadDefaultIptvPlaylist() {
        loadPresetPlaylists()
    }

    fun launchSystemSetting(context: Context, action: String) {
        try {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Fallback to general settings
            try {
                val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            } catch (_: Exception) {}
        }
    }

    fun isDefaultLauncher(context: Context): Boolean {
        return ps.salsa.tvlauncher.util.AdbManager(context).isPackageDefaultHome(context)
    }

    fun promptSetDefaultLauncher(context: Context): Boolean {
        val pm = context.packageManager

        // Strategy 1: Android 10+ (API 29+) RoleManager system prompt
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                    if (!roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                        val roleIntent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                        roleIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(roleIntent)
                        _statusMessage.value = StatusUiText.Resource(R.string.status_select_default_launcher)
                        return true
                    } else {
                        _statusMessage.value = StatusUiText.Resource(R.string.status_already_default_launcher)
                        return true
                    }
                }
            } catch (_: Exception) {}
        }

        // Strategy 2: Open System Home Settings (only if supported by device Settings)
        val homeSettingsIntent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (homeSettingsIntent.resolveActivity(pm) != null) {
            try {
                context.startActivity(homeSettingsIntent)
                _statusMessage.value = StatusUiText.Resource(R.string.status_opening_home_settings)
                return true
            } catch (_: Exception) {}
        }

        // Strategy 3: Manage Default Apps (only if supported)
        val defaultAppsIntent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (defaultAppsIntent.resolveActivity(pm) != null) {
            try {
                context.startActivity(defaultAppsIntent)
                _statusMessage.value = StatusUiText.Resource(R.string.status_opening_default_apps)
                return true
            } catch (_: Exception) {}
        }

        // Strategy 4: Direct HOME ResolverActivity when no default launcher is locked yet ("Always / Just once")
        val directHomeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            addCategory(Intent.CATEGORY_DEFAULT)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val resolvedHomePkg = try {
            pm.resolveActivity(directHomeIntent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
        } catch (_: Exception) {
            null
        }
        if (resolvedHomePkg == "android" || resolvedHomePkg?.contains("Resolver", ignoreCase = true) == true) {
            try {
                context.startActivity(directHomeIntent)
                _statusMessage.value = StatusUiText.Resource(R.string.status_select_from_list)
                return true
            } catch (_: Exception) {}
        }

        _statusMessage.value = StatusUiText.Resource(R.string.status_opening_launcher_wizard)
        return false
    }

    fun resetAndPromptDefaultLauncher(context: Context) {
        promptSetDefaultLauncher(context)
    }

    fun openAppInfo(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = "package:${context.packageName}".toUri()
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            launchSystemSetting(context, Settings.ACTION_APPLICATION_SETTINGS)
        }
    }
}
