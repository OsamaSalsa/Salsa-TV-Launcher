package ps.salsa.tvlauncher.ui.iptv

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import ps.salsa.tvlauncher.util.LocaleHelper
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.ChannelEpgInfo
import ps.salsa.tvlauncher.data.model.IptvChannel
import ps.salsa.tvlauncher.data.model.IptvPlaylist
import ps.salsa.tvlauncher.ui.common.GlassSheenOverlay
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.common.TvTextField
import ps.salsa.tvlauncher.ui.home.AppLockPinDialog
import ps.salsa.tvlauncher.ui.home.AppLockPinSetupDialog
import ps.salsa.tvlauncher.ui.theme.TvAccentBlue
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentRed
import ps.salsa.tvlauncher.ui.theme.TvMidnightBackground
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary
import kotlinx.coroutines.delay

private val IptvGlassPanelBg = Color(0x940A101E)
private val IptvCardSurface = Color(0x8A0C1322)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun IptvScreen(
    viewModel: IptvViewModel,
    onOpenSettings: () -> Unit,
    onBackToHome: () -> Unit,
    auroraColors: ps.salsa.tvlauncher.ui.common.AuroraColors = ps.salsa.tvlauncher.ui.common.AuroraColors(),
    wallpaperMode: String = "animated_aurora",
    customWallpaperUrl: String = "",
    wallpaperVisibility: Int = 100,
    isKidsRestrictedMode: Boolean = false,
    isSettingsHidden: Boolean = false,
    isSettingsLocked: Boolean = false
) {
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val activePlaylist by viewModel.activePlaylist.collectAsStateWithLifecycle()
    val categories by viewModel.rawCategories.collectAsStateWithLifecycle()
    val channels by viewModel.channels.collectAsStateWithLifecycle()
    val favoriteChannels by viewModel.favoriteChannels.collectAsStateWithLifecycle()
    val recentChannels by viewModel.recentChannels.collectAsStateWithLifecycle()
    val currentPlayingChannel by viewModel.currentPlayingChannel.collectAsStateWithLifecycle()
    val playbackError by viewModel.playbackError.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val lockedCategories by viewModel.lockedCategories.collectAsStateWithLifecycle()
    val sessionUnlockedCategories by viewModel.sessionUnlockedCategories.collectAsStateWithLifecycle()
    val appLockPin by viewModel.appLockPin.collectAsStateWithLifecycle()
    val masterAppLockPin by viewModel.masterAppLockPin.collectAsStateWithLifecycle()
    val lastPlayedChannel by viewModel.lastPlayedChannel.collectAsStateWithLifecycle()
    val autoResumeLastChannel by viewModel.autoResumeLastChannel.collectAsStateWithLifecycle()
    val epgState by viewModel.epgState.collectAsStateWithLifecycle()
    val playlistError by viewModel.playlistError.collectAsStateWithLifecycle()

    var showIptvSettingsModal by remember { mutableStateOf(false) }
    var showIptvSettingsPinPrompt by remember { mutableStateOf(false) }
    var pendingUnlockCategory by remember { mutableStateOf<String?>(null) }
    var pendingToggleLockCategory by remember { mutableStateOf<String?>(null) }
    var autoResumedOnce by remember { mutableStateOf(false) }
    var secretOkPressCount by remember { mutableStateOf(0) }
    var lastSecretOkPressMs by remember { mutableStateOf(0L) }
    var showGiftRevealOverlay by remember { mutableStateOf(false) }
    val emptyIconScale = remember { Animatable(1f) }
    val emptyIconWiggle = remember { Animatable(0f) }

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val firstChannelFocusRequester = remember { FocusRequester() }
    val firstCategoryFocusRequester = remember { FocusRequester() }
    val emptyStateFocusRequester = remember { FocusRequester() }
    val channelsGridState = rememberLazyGridState()
    val categoriesListState = rememberLazyListState()
    val channelFocusRequesters = remember { mutableMapOf<Long, FocusRequester>() }
    val categoryFocusRequesters = remember { mutableMapOf<String, FocusRequester>() }
    var lastSelectedOrPlayedChannelId by remember { mutableStateOf<Long?>(null) }
    var wasPlayingOverlayOpen by remember { mutableStateOf(false) }
    var initialFocusAssigned by remember { mutableStateOf(false) }
    var numericZapBuffer by remember { mutableStateOf("") }
    var numericZapTick by remember { mutableLongStateOf(0L) }
    var zapToastMessage by remember { mutableStateOf<String?>(null) }

    val notFoundZapPrefix = stringResource(R.string.iptv_zap_not_found)

    fun commitIptvNumericZap() {
        val typed = numericZapBuffer
        if (typed.isEmpty()) return
        val res = resolveNumericChannelTarget(typed, channels)
        numericZapBuffer = ""
        val target = res?.channel
        if (target != null) {
            lastSelectedOrPlayedChannelId = target.id
            viewModel.playChannel(target)
        } else {
            val rangeNote = if (channels.isNotEmpty()) " (1–${channels.size})" else ""
            zapToastMessage = "$notFoundZapPrefix: #$typed$rangeNote"
        }
    }

    LaunchedEffect(currentPlayingChannel) {
        if (currentPlayingChannel != null) {
            numericZapBuffer = ""
        }
    }

    LaunchedEffect(numericZapBuffer, numericZapTick) {
        if (numericZapBuffer.isNotEmpty()) {
            delay(1250L)
            commitIptvNumericZap()
        }
    }

    LaunchedEffect(zapToastMessage) {
        if (zapToastMessage != null) {
            delay(2200L)
            zapToastMessage = null
        }
    }

    val screenContext = LocalContext.current
    val playlistErrorMessage = playlistError?.toLocalizedMessage(screenContext)

    LaunchedEffect(playlistError) {
        if (playlistError != null) {
            delay(4500L)
            viewModel.clearPlaylistError()
        }
    }

    fun handleSecretEmptyOkPress() {
        if (playlists.isNotEmpty() || showGiftRevealOverlay || isSyncing) return
        val now = System.currentTimeMillis()
        val nextCount = if (now - lastSecretOkPressMs <= 2_500L) {
            secretOkPressCount + 1
        } else {
            1
        }
        lastSecretOkPressMs = now
        if (nextCount >= 3) {
            secretOkPressCount = 0
            showGiftRevealOverlay = true
            viewModel.loadPresetPlaylists()
        } else {
            secretOkPressCount = nextCount
        }
    }

    LaunchedEffect(secretOkPressCount) {
        if (secretOkPressCount in 1..2) {
            val targetScale = if (secretOkPressCount == 1) 1.12f else 1.22f
            val targetRot = if (secretOkPressCount == 1) -7f else 9f
            emptyIconScale.animateTo(
                targetScale,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
            emptyIconWiggle.animateTo(
                targetRot,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
            emptyIconWiggle.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            emptyIconScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    LaunchedEffect(playlists.isEmpty()) {
        if (playlists.isNotEmpty()) {
            secretOkPressCount = 0
        }
    }

    LaunchedEffect(Unit) {
        viewModel.ensureEpgLoaded()
    }

    LaunchedEffect(autoResumeLastChannel, lastPlayedChannel, isKidsRestrictedMode) {
        val lastCh = lastPlayedChannel
        if (!isKidsRestrictedMode && autoResumeLastChannel && !autoResumedOnce && lastCh != null && currentPlayingChannel == null) {
            autoResumedOnce = true
            viewModel.playChannel(lastCh)
        }
    }

    LaunchedEffect(currentPlayingChannel?.id) {
        val activeCh = currentPlayingChannel
        if (activeCh != null) {
            lastSelectedOrPlayedChannelId = activeCh.id
            wasPlayingOverlayOpen = true
        }
    }

    LaunchedEffect(channels.isNotEmpty(), playlists.isEmpty(), currentPlayingChannel, showGiftRevealOverlay) {
        if (currentPlayingChannel == null && !showGiftRevealOverlay) {
            val returningFromPlayer = wasPlayingOverlayOpen
            if (!initialFocusAssigned || returningFromPlayer) {
                delay(120)
                try {
                    val targetId = if (returningFromPlayer) lastSelectedOrPlayedChannelId else null
                    val targetIdx = if (targetId != null) channels.indexOfFirst { it.id == targetId } else -1
                    when {
                        targetIdx >= 0 && targetId != null -> {
                            channelsGridState.scrollToItem(targetIdx)
                            delay(40)
                            (channelFocusRequesters[targetId] ?: firstChannelFocusRequester).requestFocus()
                        }
                        channels.isNotEmpty() -> firstChannelFocusRequester.requestFocus()
                        playlists.isEmpty() -> emptyStateFocusRequester.requestFocus()
                        else -> firstCategoryFocusRequester.requestFocus()
                    }
                    initialFocusAssigned = true
                    if (returningFromPlayer) {
                        wasPlayingOverlayOpen = false
                    }
                } catch (_: Exception) {}
            }
        }
    }

    BackHandler(enabled = numericZapBuffer.isNotEmpty()) {
        numericZapBuffer = ""
    }

    BackHandler {
        if (showIptvSettingsModal) {
            showIptvSettingsModal = false
        } else {
            onBackToHome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                val isBrowsingChannels = !isKidsRestrictedMode &&
                    currentPlayingChannel == null &&
                    !showIptvSettingsModal &&
                    pendingUnlockCategory == null &&
                    pendingToggleLockCategory == null

                if (isBrowsingChannels && channels.isNotEmpty()) {
                    val digitChar = extractRemoteDigitChar(native.keyCode)
                    if (digitChar != null) {
                        if (native.action == android.view.KeyEvent.ACTION_DOWN) {
                            if (numericZapBuffer.length < 4) {
                                numericZapBuffer += digitChar
                                numericZapTick = System.currentTimeMillis()
                            }
                        }
                        return@onPreviewKeyEvent true
                    }
                    if (numericZapBuffer.isNotEmpty()) {
                        if (isRemoteBackspaceKey(native.keyCode)) {
                            if (native.action == android.view.KeyEvent.ACTION_DOWN) {
                                numericZapBuffer = numericZapBuffer.dropLast(1)
                                numericZapTick = System.currentTimeMillis()
                            }
                            return@onPreviewKeyEvent true
                        }
                        if (isRemoteConfirmKey(native.keyCode)) {
                            if (native.action == android.view.KeyEvent.ACTION_DOWN) {
                                commitIptvNumericZap()
                            }
                            return@onPreviewKeyEvent true
                        }
                    }
                }
                false
            }
            .onKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                val isBrowsingChannels = !isKidsRestrictedMode &&
                    currentPlayingChannel == null &&
                    !showIptvSettingsModal &&
                    pendingUnlockCategory == null &&
                    pendingToggleLockCategory == null

                if (isBrowsingChannels &&
                    ps.salsa.tvlauncher.ui.common.isRemoteMenuKey(native.keyCode)
                ) {
                    if (native.action == android.view.KeyEvent.ACTION_DOWN && native.repeatCount == 0) {
                        showIptvSettingsModal = true
                    }
                    true
                } else {
                    false
                }
            }
    ) {
        if (currentPlayingChannel == null && isKidsRestrictedMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = TvAccentGold)
            }
        } else if (currentPlayingChannel == null) {
        ps.salsa.tvlauncher.ui.common.DimmedAmbientBackground(
            auroraColors = auroraColors,
            wallpaperMode = wallpaperMode,
            customWallpaperUrl = customWallpaperUrl,
            wallpaperVisibility = wallpaperVisibility
        ) {
        val allCategories = remember(categories, recentChannels.isNotEmpty()) {
            val topCats = if (recentChannels.isNotEmpty()) {
                listOf("Favorites", "Recent", "All")
            } else {
                listOf("Favorites", "All")
            }
            val reserved = setOf("favorites", "recent", "all")
            topCats + categories.filter { cat ->
                cat.isNotBlank() && cat.trim().lowercase() !in reserved
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            val isPortraitPhone = maxWidth < 600.dp
            val isCompactLandscape = !isPortraitPhone && (maxWidth < 900.dp || maxHeight < 500.dp)
            val showRemoteLegendBar = !isPortraitPhone && maxHeight >= 460.dp

            if (isPortraitPhone) {
                // Mobile Portrait Adaptive Layout (Single-Column)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Compact Top Header Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(IptvGlassPanelBg)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IptvHeaderIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            buttonSize = 36.dp,
                            iconSize = 18.dp,
                            onClick = onBackToHome
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.iptv_title),
                                color = TvTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activePlaylist?.name ?: stringResource(R.string.iptv_subtitle),
                                color = TvAccentGold,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (isSyncing) {
                            CircularProgressIndicator(
                                color = TvAccentGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IptvHeaderIconButton(
                            icon = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.settings_iptv_sync_button),
                            buttonSize = 36.dp,
                            iconSize = 18.dp,
                            onClick = { viewModel.refreshActivePlaylist() }
                        )

                        IptvHeaderIconButton(
                            icon = Icons.Default.Tune,
                            contentDescription = stringResource(R.string.settings_open_iptv_settings),
                            accentColor = TvAccentGold,
                            buttonSize = 36.dp,
                            iconSize = 18.dp,
                            onClick = { showIptvSettingsModal = true }
                        )
                    }

                    // Playlist Switcher Strip (if playlists exist)
                    if (playlists.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            items(playlists, key = { it.id }) { pl ->
                                val isActive = (pl.id == activePlaylist?.id)
                                TvFocusableCard(
                                    onClick = { viewModel.switchPlaylist(pl.id) },
                                    scaleUpRatio = 1.04f,
                                    elevation = 0.dp,
                                    cardBackgroundColor = Color.Transparent,
                                    useDefaultBorder = false,
                                    modifier = Modifier.height(34.dp)
                                ) { isFocused ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isFocused -> TvAccentGold
                                                    isActive -> TvAccentGold.copy(alpha = 0.22f)
                                                    else -> IptvGlassPanelBg
                                                }
                                            )
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (isActive) Icons.Default.CheckCircle else Icons.Default.LiveTv,
                                            contentDescription = null,
                                            tint = if (isFocused) Color.Black else if (isActive) TvAccentGold else TvTextSecondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = pl.name,
                                            color = if (isFocused) Color.Black else if (isActive) TvAccentGold else TvTextPrimary,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (isActive || isFocused) FontWeight.ExtraBold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        if (pl.channelCount > 0) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${pl.channelCount}",
                                                color = if (isFocused) Color.Black.copy(alpha = 0.75f) else TvTextSecondary,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Search Bar + Channel Count Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(IptvGlassPanelBg)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TvTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.onSearchQueryChanged(it) },
                            placeholder = stringResource(R.string.iptv_search_hint),
                            leadingIcon = Icons.Default.Search,
                            modifier = Modifier.weight(1f)
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(TvAccentGold.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = pluralStringResource(R.plurals.iptv_channels_plural, channels.size, channels.size),
                                color = TvAccentGold,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // Horizontal Category Chips Strip (+ Resume Last Chip)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        lastPlayedChannel?.let { lastCh ->
                            item(key = "resume_last_mobile") {
                                TvFocusableCard(
                                    onClick = { viewModel.resumeLastChannel() },
                                    scaleUpRatio = 1.04f,
                                    elevation = 0.dp,
                                    cardBackgroundColor = Color.Transparent,
                                    useDefaultBorder = false,
                                    modifier = Modifier.height(36.dp)
                                ) { isFocused ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(if (isFocused) TvAccentGold else Color(0xFF10B981).copy(alpha = 0.22f))
                                            .padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = stringResource(R.string.iptv_resume_last),
                                            tint = if (isFocused) Color.Black else Color(0xFF4ADE80),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = lastCh.name,
                                            color = if (isFocused) Color.Black else TvTextPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 120.dp)
                                        )
                                    }
                                }
                            }
                        }

                        items(allCategories, key = { it }) { category ->
                            val isSelected = (category == selectedCategory) && searchQuery.isBlank()
                            val isLocked = lockedCategories.contains(category)
                            val isSessionUnlocked = sessionUnlockedCategories.contains(category)
                            val isLockProtected = category != "All" && category != "Favorites" && category != "Recent"
                            val itemFr = if (category == "All") {
                                firstCategoryFocusRequester
                            } else {
                                categoryFocusRequesters.getOrPut(category) { FocusRequester() }
                            }
                            if (category == "All") {
                                categoryFocusRequesters["All"] = firstCategoryFocusRequester
                            }
                            TvFocusableCard(
                                onClick = {
                                    if (playlists.isEmpty() && category == "All") {
                                        handleSecretEmptyOkPress()
                                    } else if (isLocked && !isSessionUnlocked) {
                                        pendingUnlockCategory = category
                                    } else {
                                        viewModel.selectCategory(category)
                                    }
                                },
                                onLongClick = if (isLockProtected) {
                                    { pendingToggleLockCategory = category }
                                } else null,
                                focusRequester = itemFr,
                                scaleUpRatio = 1.03f,
                                elevation = 0.dp,
                                cardBackgroundColor = Color.Transparent,
                                useDefaultBorder = false,
                                modifier = Modifier.height(36.dp)
                            ) { isFocused ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(
                                            when {
                                                isFocused -> TvAccentGold
                                                isSelected -> TvAccentGold.copy(alpha = 0.22f)
                                                else -> IptvGlassPanelBg
                                            }
                                        )
                                        .padding(horizontal = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    when {
                                        category == "Favorites" -> Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = if (isFocused) Color.Black else TvAccentGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        category == "Recent" -> Icon(
                                            imageVector = Icons.Default.History,
                                            contentDescription = null,
                                            tint = if (isFocused) Color.Black else if (isSelected) TvAccentGold else TvAccentBlue,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        category == "All" -> Icon(
                                            imageVector = Icons.Default.LiveTv,
                                            contentDescription = null,
                                            tint = if (isFocused) Color.Black else if (isSelected) TvAccentGold else TvAccentBlue,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        isLocked -> Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = stringResource(R.string.iptv_category_locked),
                                            tint = if (isFocused) Color.Black else if (isSessionUnlocked) Color(0xFF4ADE80) else TvAccentGold,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Text(
                                        text = when (category) {
                                            "Favorites" -> stringResource(R.string.iptv_favorites)
                                            "Recent" -> stringResource(R.string.home_recent_apps)
                                            "All" -> stringResource(R.string.iptv_all_categories)
                                            else -> category
                                        },
                                        color = when {
                                            isFocused -> Color.Black
                                            isSelected -> TvAccentGold
                                            else -> TvTextPrimary
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected || isFocused) FontWeight.ExtraBold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    val catBadgeCount = when (category) {
                                        "Favorites" -> favoriteChannels.size
                                        "Recent" -> recentChannels.size
                                        else -> 0
                                    }
                                    if (catBadgeCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    if (isFocused) Color.Black.copy(alpha = 0.2f)
                                                    else TvAccentGold.copy(alpha = 0.2f)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "$catBadgeCount",
                                                color = if (isFocused) Color.Black else TvAccentGold,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Channels Grid or Empty State
                    if (channels.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(IptvGlassPanelBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(18.dp)
                            ) {
                                TvFocusableCard(
                                    onClick = {
                                        if (playlists.isEmpty()) {
                                            handleSecretEmptyOkPress()
                                        }
                                    },
                                    focusRequester = emptyStateFocusRequester,
                                    scaleUpRatio = 1.03f,
                                    elevation = 0.dp,
                                    cardBackgroundColor = Color.Transparent,
                                    useDefaultBorder = false,
                                    modifier = Modifier.testTag("iptv_empty_state_hero")
                                ) { isFocused ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(
                                                if (isFocused) TvAccentGold.copy(alpha = 0.12f)
                                                else Color.Transparent
                                            )
                                            .border(
                                                width = if (isFocused) 1.5.dp else 0.dp,
                                                color = if (isFocused) TvAccentGold.copy(alpha = 0.55f) else Color.Transparent,
                                                shape = RoundedCornerShape(18.dp)
                                            )
                                            .padding(horizontal = 18.dp, vertical = 14.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .graphicsLayer {
                                                    scaleX = emptyIconScale.value
                                                    scaleY = emptyIconScale.value
                                                    rotationZ = emptyIconWiggle.value
                                                }
                                                .clip(CircleShape)
                                                .background(
                                                    if (secretOkPressCount > 0) TvAccentGold.copy(alpha = 0.28f)
                                                    else TvAccentGold.copy(alpha = 0.14f)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LiveTv,
                                                contentDescription = null,
                                                tint = TvAccentGold,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = if (searchQuery.isNotBlank() || selectedCategory == "Favorites") {
                                                stringResource(R.string.iptv_empty)
                                            } else {
                                                stringResource(R.string.iptv_no_playlist)
                                            },
                                            color = TvTextPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                IptvEmptyStateButton(
                                    icon = Icons.Default.Tune,
                                    label = stringResource(R.string.settings_open_iptv_settings),
                                    accentColor = TvAccentBlue,
                                    compact = true,
                                    onClick = { showIptvSettingsModal = true }
                                )
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            state = channelsGridState,
                            columns = GridCells.Adaptive(minSize = 160.dp),
                            contentPadding = PaddingValues(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            itemsIndexed(channels, key = { _, ch -> ch.id }) { index, channel ->
                                val cardFr = channelFocusRequesters.getOrPut(channel.id) {
                                    if (index == 0) firstChannelFocusRequester else FocusRequester()
                                }
                                val epgInfo = remember(channel.id, channel.tvgId, epgState) {
                                    viewModel.getChannelEpg(channel, epgState)
                                }
                                ChannelGridCard(
                                    channel = channel,
                                    channelNumber = index + 1,
                                    epgInfo = epgInfo,
                                    focusRequester = if (index == 0 && lastSelectedOrPlayedChannelId == null) firstChannelFocusRequester else cardFr,
                                    compact = true,
                                    onClick = {
                                        lastSelectedOrPlayedChannelId = channel.id
                                        viewModel.playChannel(channel)
                                    },
                                    onToggleFavorite = { viewModel.toggleFavorite(channel) }
                                )
                            }
                        }
                    }
                }
            } else {
                // Landscape / Tablet / TV Two-Pane Layout (Adaptive for Compact Phone Landscape & Large TV)
                val outerPad = if (isCompactLandscape) 10.dp else 24.dp
                val paneGap = if (isCompactLandscape) 10.dp else 18.dp
                val sidebarWidth = if (isCompactLandscape) {
                    (maxWidth * 0.28f).coerceIn(190.dp, 224.dp)
                } else {
                    296.dp
                }

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(outerPad),
                    horizontalArrangement = Arrangement.spacedBy(paneGap)
                ) {
                    // Left Flat Translucent Sidebar: Header + Active Playlist Summary + Categories List
                    Column(
                        modifier = Modifier
                            .width(sidebarWidth)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(if (isCompactLandscape) 18.dp else 24.dp))
                            .background(IptvGlassPanelBg)
                            .padding(vertical = if (isCompactLandscape) 10.dp else 18.dp)
                    ) {
                        // Sidebar Top Header: Back + Title + Quick IPTV Settings Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (isCompactLandscape) 10.dp else 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(if (isCompactLandscape) 6.dp else 10.dp)
                        ) {
                            IptvHeaderIconButton(
                                icon = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                buttonSize = if (isCompactLandscape) 32.dp else 40.dp,
                                iconSize = if (isCompactLandscape) 16.dp else 19.dp,
                                onClick = onBackToHome
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.iptv_title),
                                    color = TvTextPrimary,
                                    fontSize = if (isCompactLandscape) 14.sp else 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = activePlaylist?.name ?: stringResource(R.string.iptv_subtitle),
                                    color = TvAccentGold,
                                    fontSize = if (isCompactLandscape) 10.sp else 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Sync Button
                            IptvHeaderIconButton(
                                icon = Icons.Default.Refresh,
                                contentDescription = stringResource(R.string.settings_iptv_sync_button),
                                buttonSize = if (isCompactLandscape) 32.dp else 40.dp,
                                iconSize = if (isCompactLandscape) 16.dp else 19.dp,
                                onClick = { viewModel.refreshActivePlaylist() }
                            )

                            // Open TV-Remote IPTV Settings Modal
                            IptvHeaderIconButton(
                                icon = Icons.Default.Tune,
                                contentDescription = stringResource(R.string.settings_open_iptv_settings),
                                accentColor = TvAccentGold,
                                buttonSize = if (isCompactLandscape) 32.dp else 40.dp,
                                iconSize = if (isCompactLandscape) 16.dp else 19.dp,
                                onClick = { showIptvSettingsModal = true }
                            )
                        }

                        Spacer(modifier = Modifier.height(if (isCompactLandscape) 8.dp else 14.dp))

                        // Playlist Switcher Strip (if playlists exist)
                        if (playlists.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(if (isCompactLandscape) 6.dp else 8.dp),
                                contentPadding = PaddingValues(
                                    horizontal = if (isCompactLandscape) 10.dp else 16.dp,
                                    vertical = 2.dp
                                )
                            ) {
                                items(playlists, key = { it.id }) { pl ->
                                    val isActive = (pl.id == activePlaylist?.id)
                                    TvFocusableCard(
                                        onClick = { viewModel.switchPlaylist(pl.id) },
                                        scaleUpRatio = 1.05f,
                                        elevation = 0.dp,
                                        cardBackgroundColor = Color.Transparent,
                                        useDefaultBorder = false,
                                        modifier = Modifier.height(if (isCompactLandscape) 32.dp else 38.dp)
                                    ) { isFocused ->
                                        val pillShape = RoundedCornerShape(if (isCompactLandscape) 10.dp else 12.dp)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(pillShape)
                                                .background(
                                                    when {
                                                        isFocused -> TvAccentGold
                                                        isActive -> TvAccentGold.copy(alpha = 0.22f)
                                                        else -> Color.White.copy(alpha = 0.07f)
                                                    }
                                                )
                                                .padding(
                                                    horizontal = if (isCompactLandscape) 9.dp else 12.dp,
                                                    vertical = if (isCompactLandscape) 4.dp else 6.dp
                                                ),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (isActive) Icons.Default.CheckCircle else Icons.Default.LiveTv,
                                                contentDescription = null,
                                                tint = if (isFocused) Color.Black else if (isActive) TvAccentGold else TvTextSecondary,
                                                modifier = Modifier.size(if (isCompactLandscape) 12.dp else 14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = pl.name,
                                                color = if (isFocused) Color.Black else if (isActive) TvAccentGold else TvTextPrimary,
                                                fontSize = if (isCompactLandscape) 11.sp else 12.sp,
                                                fontWeight = if (isActive || isFocused) FontWeight.ExtraBold else FontWeight.Medium,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            if (pl.channelCount > 0) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "${pl.channelCount}",
                                                    color = if (isFocused) Color.Black.copy(alpha = 0.75f) else TvTextSecondary,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(if (isCompactLandscape) 8.dp else 12.dp))
                        }

                        // Divider line
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (isCompactLandscape) 10.dp else 16.dp)
                                .height(1.dp)
                                .background(Color.White.copy(alpha = 0.08f))
                        )

                        Spacer(modifier = Modifier.height(if (isCompactLandscape) 6.dp else 10.dp))

                        val catFadeTop by remember { derivedStateOf { categoriesListState.canScrollBackward } }
                        val catFadeBottom by remember { derivedStateOf { categoriesListState.canScrollForward } }
                        LazyColumn(
                            state = categoriesListState,
                            modifier = Modifier
                                .weight(1f)
                                .verticalEdgeFade(fadeTop = catFadeTop, fadeBottom = catFadeBottom),
                            contentPadding = PaddingValues(
                                horizontal = if (isCompactLandscape) 10.dp else 14.dp,
                                vertical = 4.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(if (isCompactLandscape) 5.dp else 7.dp)
                        ) {
                            items(allCategories, key = { it }) { category ->
                                val isSelected = (category == selectedCategory) && searchQuery.isBlank()
                                val isLocked = lockedCategories.contains(category)
                                val isSessionUnlocked = sessionUnlockedCategories.contains(category)
                                val isLockProtected = category != "All" && category != "Favorites" && category != "Recent"
                                val itemFr = if (category == "All") {
                                    firstCategoryFocusRequester
                                } else {
                                    categoryFocusRequesters.getOrPut(category) { FocusRequester() }
                                }
                                if (category == "All") {
                                    categoryFocusRequesters["All"] = firstCategoryFocusRequester
                                }
                                TvFocusableCard(
                                    onClick = {
                                        if (playlists.isEmpty() && category == "All") {
                                            handleSecretEmptyOkPress()
                                        } else if (isLocked && !isSessionUnlocked) {
                                            pendingUnlockCategory = category
                                        } else {
                                            viewModel.selectCategory(category)
                                        }
                                    },
                                    onLongClick = if (isLockProtected) {
                                        { pendingToggleLockCategory = category }
                                    } else null,
                                    focusRequester = itemFr,
                                    scaleUpRatio = 1.03f,
                                    elevation = 0.dp,
                                    cardBackgroundColor = Color.Transparent,
                                    useDefaultBorder = false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (isCompactLandscape) 38.dp else 46.dp)
                                ) { isFocused ->
                                    val catShape = RoundedCornerShape(if (isCompactLandscape) 11.dp else 14.dp)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(catShape)
                                            .background(
                                                when {
                                                    isFocused -> TvAccentGold
                                                    isSelected -> TvAccentGold.copy(alpha = 0.18f)
                                                    else -> Color.White.copy(alpha = 0.03f)
                                                }
                                            )
                                            .padding(horizontal = if (isCompactLandscape) 10.dp else 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Active indicator bar or icon
                                        when {
                                            category == "Favorites" -> {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = if (isFocused) Color.Black else TvAccentGold,
                                                    modifier = Modifier.size(if (isCompactLandscape) 15.dp else 18.dp)
                                                )
                                            }
                                            category == "Recent" -> {
                                                Icon(
                                                    imageVector = Icons.Default.History,
                                                    contentDescription = null,
                                                    tint = if (isFocused) Color.Black else if (isSelected) TvAccentGold else TvAccentBlue,
                                                    modifier = Modifier.size(if (isCompactLandscape) 15.dp else 18.dp)
                                                )
                                            }
                                            category == "All" -> {
                                                Icon(
                                                    imageVector = Icons.Default.LiveTv,
                                                    contentDescription = null,
                                                    tint = if (isFocused) Color.Black else if (isSelected) TvAccentGold else TvAccentBlue,
                                                    modifier = Modifier.size(if (isCompactLandscape) 15.dp else 18.dp)
                                                )
                                            }
                                            isLocked -> {
                                                Icon(
                                                    imageVector = Icons.Default.Lock,
                                                    contentDescription = stringResource(R.string.iptv_category_locked),
                                                    tint = if (isFocused) Color.Black else if (isSessionUnlocked) Color(0xFF4ADE80) else TvAccentGold,
                                                    modifier = Modifier.size(if (isCompactLandscape) 14.dp else 16.dp)
                                                )
                                            }
                                            else -> {
                                                Box(
                                                    modifier = Modifier
                                                        .size(if (isCompactLandscape) 6.dp else 8.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isFocused) Color.Black
                                                            else if (isSelected) TvAccentGold
                                                            else TvTextSecondary.copy(alpha = 0.5f)
                                                        )
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(if (isCompactLandscape) 8.dp else 10.dp))

                                        Text(
                                            text = when (category) {
                                                "Favorites" -> stringResource(R.string.iptv_favorites)
                                                "Recent" -> stringResource(R.string.home_recent_apps)
                                                "All" -> stringResource(R.string.iptv_all_categories)
                                                else -> category
                                            },
                                            color = when {
                                                isFocused -> Color.Black
                                                isSelected -> TvAccentGold
                                                else -> TvTextPrimary
                                            },
                                            fontSize = if (isCompactLandscape) 12.sp else 13.5.sp,
                                            fontWeight = if (isSelected || isFocused) FontWeight.ExtraBold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )

                                        val catBadgeCount = when (category) {
                                            "Favorites" -> favoriteChannels.size
                                            "Recent" -> recentChannels.size
                                            else -> 0
                                        }
                                        if (catBadgeCount > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(
                                                        if (isFocused) Color.Black.copy(alpha = 0.2f)
                                                        else TvAccentGold.copy(alpha = 0.2f)
                                                    )
                                                    .padding(horizontal = 7.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = "$catBadgeCount",
                                                    color = if (isFocused) Color.Black else TvAccentGold,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(if (isCompactLandscape) 6.dp else 10.dp))

                        // Bottom Sidebar Button: Manage Playlists & IPTV Settings
                        Box(modifier = Modifier.padding(horizontal = if (isCompactLandscape) 10.dp else 14.dp)) {
                            TvFocusableCard(
                                onClick = { showIptvSettingsModal = true },
                                scaleUpRatio = 1.03f,
                                elevation = 0.dp,
                                cardBackgroundColor = Color.Transparent,
                                useDefaultBorder = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (isCompactLandscape) 38.dp else 46.dp)
                            ) { isFocused ->
                                val btnShape = RoundedCornerShape(if (isCompactLandscape) 11.dp else 14.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(btnShape)
                                        .background(
                                            if (isFocused) TvAccentGold else Color(0xFF152038).copy(alpha = 0.80f)
                                        )
                                        .padding(horizontal = if (isCompactLandscape) 10.dp else 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = null,
                                        tint = if (isFocused) Color.Black else TvAccentGold,
                                        modifier = Modifier.size(if (isCompactLandscape) 15.dp else 18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.settings_open_iptv_settings),
                                        color = if (isFocused) Color.Black else TvTextPrimary,
                                        fontSize = if (isCompactLandscape) 11.5.sp else 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Right Main Content Area: Top Control Bar + Channels Grid + Optional Bottom Remote Legend
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        // Top Search & Status Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(if (isCompactLandscape) 15.dp else 20.dp))
                                .background(IptvGlassPanelBg)
                                .padding(
                                    horizontal = if (isCompactLandscape) 10.dp else 16.dp,
                                    vertical = if (isCompactLandscape) 6.dp else 10.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(if (isCompactLandscape) 8.dp else 12.dp)
                        ) {
                            TvTextField(
                                value = searchQuery,
                                onValueChange = { viewModel.onSearchQueryChanged(it) },
                                placeholder = stringResource(R.string.iptv_search_hint),
                                leadingIcon = Icons.Default.Search,
                                modifier = Modifier.weight(1f)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(if (isCompactLandscape) 6.dp else 8.dp)
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        color = TvAccentGold,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                lastPlayedChannel?.let { lastCh ->
                                    TvFocusableCard(
                                        onClick = { viewModel.resumeLastChannel() },
                                        scaleUpRatio = 1.05f,
                                        elevation = 0.dp,
                                        cardBackgroundColor = Color.Transparent,
                                        useDefaultBorder = false,
                                        modifier = Modifier.height(if (isCompactLandscape) 34.dp else 38.dp)
                                    ) { isFocused ->
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(if (isCompactLandscape) 10.dp else 12.dp))
                                                .background(if (isFocused) TvAccentGold else Color(0xFF10B981).copy(alpha = 0.2f))
                                                .padding(
                                                    horizontal = if (isCompactLandscape) 9.dp else 12.dp,
                                                    vertical = if (isCompactLandscape) 5.dp else 7.dp
                                                ),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = stringResource(R.string.iptv_resume_last),
                                                tint = if (isFocused) Color.Black else Color(0xFF4ADE80),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (isCompactLandscape) lastCh.name else "${stringResource(R.string.iptv_resume_last)}: ${lastCh.name}",
                                                color = if (isFocused) Color.Black else TvTextPrimary,
                                                fontSize = if (isCompactLandscape) 11.sp else 11.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.widthIn(max = if (isCompactLandscape) 105.dp else 160.dp)
                                            )
                                        }
                                    }
                                }

                                // Active Category Badge (shown on full TV/tablet widths; sidebar already highlights it on compact phones)
                                if (!isCompactLandscape) {
                                    Box(
                                        modifier = Modifier
                                            .widthIn(max = 170.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(TvAccentBlue.copy(alpha = 0.16f))
                                            .padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = when (selectedCategory) {
                                                "Favorites" -> stringResource(R.string.iptv_favorites)
                                                "Recent" -> stringResource(R.string.home_recent_apps)
                                                "All" -> stringResource(R.string.iptv_all_categories)
                                                else -> selectedCategory
                                            },
                                            color = TvAccentBlue,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // Channel Count Pill (Flat)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(if (isCompactLandscape) 10.dp else 12.dp))
                                        .background(TvAccentGold.copy(alpha = 0.16f))
                                        .padding(
                                            horizontal = if (isCompactLandscape) 10.dp else 14.dp,
                                            vertical = if (isCompactLandscape) 6.dp else 7.dp
                                        )
                                ) {
                                    Text(
                                        text = pluralStringResource(R.plurals.iptv_channels_plural, channels.size, channels.size),
                                        color = TvAccentGold,
                                        fontSize = if (isCompactLandscape) 11.5.sp else 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(if (isCompactLandscape) 8.dp else 14.dp))

                        // Channels Grid or Empty State
                        if (channels.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clip(RoundedCornerShape(if (isCompactLandscape) 18.dp else 24.dp))
                                    .background(IptvGlassPanelBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .verticalScroll(rememberScrollState())
                                        .padding(if (isCompactLandscape) 12.dp else 36.dp)
                                ) {
                                    // Focusable empty-state hero card: when no playlists exist, pressing OK 3 times unlocks the hidden preset playlists with a gift animation
                                    TvFocusableCard(
                                        onClick = {
                                            if (playlists.isEmpty()) {
                                                handleSecretEmptyOkPress()
                                            }
                                        },
                                        focusRequester = emptyStateFocusRequester,
                                        scaleUpRatio = 1.03f,
                                        elevation = 0.dp,
                                        cardBackgroundColor = Color.Transparent,
                                        useDefaultBorder = false,
                                        modifier = Modifier.testTag("iptv_empty_state_hero")
                                    ) { isFocused ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(if (isCompactLandscape) 16.dp else 22.dp))
                                                .background(
                                                    if (isFocused) TvAccentGold.copy(alpha = 0.12f)
                                                    else Color.Transparent
                                                )
                                                .border(
                                                    width = if (isFocused) 1.5.dp else 0.dp,
                                                    color = if (isFocused) TvAccentGold.copy(alpha = 0.55f) else Color.Transparent,
                                                    shape = RoundedCornerShape(if (isCompactLandscape) 16.dp else 22.dp)
                                                )
                                                .padding(
                                                    horizontal = if (isCompactLandscape) 16.dp else 28.dp,
                                                    vertical = if (isCompactLandscape) 10.dp else 20.dp
                                                )
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(if (isCompactLandscape) 48.dp else 76.dp)
                                                    .graphicsLayer {
                                                        scaleX = emptyIconScale.value
                                                        scaleY = emptyIconScale.value
                                                        rotationZ = emptyIconWiggle.value
                                                    }
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (secretOkPressCount > 0) TvAccentGold.copy(alpha = 0.28f)
                                                        else TvAccentGold.copy(alpha = 0.14f)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.LiveTv,
                                                    contentDescription = null,
                                                    tint = TvAccentGold,
                                                    modifier = Modifier.size(if (isCompactLandscape) 24.dp else 38.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(if (isCompactLandscape) 8.dp else 16.dp))
                                            Text(
                                                text = if (searchQuery.isNotBlank() || selectedCategory == "Favorites") {
                                                    stringResource(R.string.iptv_empty)
                                                } else {
                                                    stringResource(R.string.iptv_no_playlist)
                                                },
                                                color = TvTextPrimary,
                                                fontSize = if (isCompactLandscape) 13.5.sp else 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(if (isCompactLandscape) 10.dp else 20.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        IptvEmptyStateButton(
                                            icon = Icons.Default.Tune,
                                            label = stringResource(R.string.settings_open_iptv_settings),
                                            accentColor = TvAccentBlue,
                                            compact = isCompactLandscape,
                                            onClick = { showIptvSettingsModal = true }
                                        )
                                    }
                                }
                            }
                        } else {
                            val gridFadeTop by remember { derivedStateOf { channelsGridState.canScrollBackward } }
                            val gridFadeBottom by remember { derivedStateOf { channelsGridState.canScrollForward } }
                            @Suppress("DEPRECATION")
                            LazyVerticalGrid(
                                state = channelsGridState,
                                columns = GridCells.Adaptive(minSize = if (isCompactLandscape) 185.dp else 225.dp),
                                contentPadding = PaddingValues(
                                    top = if (isCompactLandscape) 2.dp else 4.dp,
                                    bottom = if (isCompactLandscape) 6.dp else 14.dp
                                ),
                                horizontalArrangement = Arrangement.spacedBy(if (isCompactLandscape) 10.dp else 14.dp),
                                verticalArrangement = Arrangement.spacedBy(if (isCompactLandscape) 10.dp else 14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalEdgeFade(fadeTop = gridFadeTop, fadeBottom = gridFadeBottom)
                                    .focusProperties {
                                        exit = { direction ->
                                            val backDir = if (isRtl) FocusDirection.Right else FocusDirection.Left
                                            if (direction == backDir) {
                                                categoryFocusRequesters[selectedCategory]
                                                    ?: firstCategoryFocusRequester
                                            } else {
                                                FocusRequester.Default
                                            }
                                        }
                                    }
                            ) {
                                itemsIndexed(channels, key = { _, ch -> ch.id }) { index, channel ->
                                    val cardFr = channelFocusRequesters.getOrPut(channel.id) {
                                        if (index == 0) firstChannelFocusRequester else FocusRequester()
                                    }
                                    val epgInfo = remember(channel.id, channel.tvgId, epgState) {
                                        viewModel.getChannelEpg(channel, epgState)
                                    }
                                    ChannelGridCard(
                                        channel = channel,
                                        channelNumber = index + 1,
                                        epgInfo = epgInfo,
                                        focusRequester = if (index == 0 && lastSelectedOrPlayedChannelId == null) firstChannelFocusRequester else cardFr,
                                        compact = isCompactLandscape,
                                        onClick = {
                                            lastSelectedOrPlayedChannelId = channel.id
                                            viewModel.playChannel(channel)
                                        },
                                        onToggleFavorite = { viewModel.toggleFavorite(channel) }
                                    )
                                }
                            }
                        }

                        if (showRemoteLegendBar) {
                            Spacer(modifier = Modifier.height(10.dp))

                            // Bottom TV Remote D-Pad Legend Bar (horizontally scrollable so chips never wrap vertically)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(IptvGlassPanelBg)
                                    .padding(horizontal = 16.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IptvRemoteHintChip(keyText = "OK", actionText = stringResource(R.string.action_play))
                                    IptvRemoteHintChip(keyText = "0-9", actionText = stringResource(R.string.iptv_zap_hint))
                                    IptvRemoteHintChip(keyText = "OK ⏱ / MENU", actionText = stringResource(R.string.iptv_toggle_favorite))
                                    IptvRemoteHintChip(keyText = "◀ ▲ ▼ ▶", actionText = stringResource(R.string.iptv_all_categories))
                                }

                                val playlistSummary = activePlaylist?.let { "${it.name} • ${channels.size}" } ?: ""
                                if (playlistSummary.isNotBlank()) {
                                    Text(
                                        text = LocaleHelper.bidiIsolate(playlistSummary),
                                        color = TvTextSecondary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 200.dp)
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

        // Fullscreen ExoPlayer Overlay when channel is active
        currentPlayingChannel?.let { channel ->
            IptvPlayerOverlay(
                channel = channel,
                channels = if (isKidsRestrictedMode) favoriteChannels else channels,
                epgPrograms = epgState,
                playbackError = playbackError,
                isKidsRestrictedMode = isKidsRestrictedMode,
                onNextChannel = {
                    if (isKidsRestrictedMode) viewModel.nextFavoriteChannel()
                    else viewModel.nextChannel()
                },
                onPrevChannel = {
                    if (isKidsRestrictedMode) viewModel.prevFavoriteChannel()
                    else viewModel.prevChannel()
                },
                onSelectChannel = { selected ->
                    if (!isKidsRestrictedMode) viewModel.playChannel(selected)
                },
                onToggleFavorite = {
                    if (!isKidsRestrictedMode) viewModel.toggleFavorite(channel)
                },
                onRetry = { viewModel.retryPlayback() },
                onError = { err -> viewModel.setPlaybackError(err) },
                onOpenIptvSettings = if (isKidsRestrictedMode) {
                    null
                } else {
                    {
                        viewModel.closePlayer()
                        showIptvSettingsModal = true
                    }
                },
                onMinimizeToPiP = if (isKidsRestrictedMode) {
                    null
                } else {
                    {
                        viewModel.minimizeToPiP()
                        onBackToHome()
                    }
                },
                onClose = {
                    viewModel.closePlayer()
                    if (isKidsRestrictedMode) {
                        onBackToHome()
                    }
                }
            )
        }

        // Category Unlock PIN Dialog
        pendingUnlockCategory?.let { cat ->
            AppLockPinDialog(
                title = stringResource(R.string.iptv_category_locked),
                subtitle = cat,
                expectedPin = appLockPin,
                masterPin = masterAppLockPin,
                onPinVerified = {
                    pendingUnlockCategory = null
                    viewModel.unlockCategory(cat)
                    viewModel.selectCategory(cat)
                },
                onDismiss = { pendingUnlockCategory = null }
            )
        }

        // Toggle Category Lock/Unlock PIN Dialog (creates PIN first if none exists)
        pendingToggleLockCategory?.let { cat ->
            val willLock = !lockedCategories.contains(cat)
            if (appLockPin.isEmpty()) {
                AppLockPinSetupDialog(
                    title = stringResource(R.string.iptv_lock_category),
                    currentPin = "",
                    masterPin = masterAppLockPin,
                    isRemovalMode = false,
                    onPinSaved = { newPin ->
                        pendingToggleLockCategory = null
                        if (newPin.isNotEmpty()) {
                            viewModel.setAppLockPin(newPin)
                            viewModel.toggleCategoryLock(cat)
                        }
                    },
                    onDismiss = { pendingToggleLockCategory = null }
                )
            } else {
                AppLockPinDialog(
                    title = if (willLock) stringResource(R.string.iptv_lock_category) else stringResource(R.string.iptv_unlock_category),
                    subtitle = cat,
                    expectedPin = appLockPin,
                    masterPin = masterAppLockPin,
                    onPinVerified = {
                        pendingToggleLockCategory = null
                        viewModel.toggleCategoryLock(cat)
                    },
                    onDismiss = { pendingToggleLockCategory = null }
                )
            }
        }

        // Built-in TV-Remote-Optimized IPTV Settings & Playlist Manager Dialog
        if (showIptvSettingsModal) {
            IptvQuickSettingsDialog(
                playlists = playlists,
                activePlaylist = activePlaylist,
                isSyncing = isSyncing,
                playlistErrorMessage = playlistErrorMessage,
                onAddPlaylist = { name, url -> viewModel.addPlaylist(name, url) },
                onSwitchPlaylist = { id -> viewModel.switchPlaylist(id) },
                onRefreshActive = { viewModel.refreshActivePlaylist() },
                onDeletePlaylist = { id -> viewModel.deletePlaylist(id) },
                onDeleteAllPlaylists = { viewModel.deleteAllPlaylists() },
                onOpenFullSettings = if (isSettingsHidden) null else {
                    {
                        showIptvSettingsModal = false
                        if (isSettingsLocked && appLockPin.isNotEmpty()) {
                            showIptvSettingsPinPrompt = true
                        } else {
                            onOpenSettings()
                        }
                    }
                },
                onDismiss = { showIptvSettingsModal = false }
            )
        }

        if (showIptvSettingsPinPrompt) {
            AppLockPinDialog(
                title = stringResource(R.string.settings_title),
                subtitle = stringResource(R.string.profile_section_locked_subtitle),
                expectedPin = appLockPin,
                masterPin = masterAppLockPin,
                onPinVerified = {
                    showIptvSettingsPinPrompt = false
                    onOpenSettings()
                },
                onDismiss = { showIptvSettingsPinPrompt = false }
            )
        }

        // Celebratory Gift Reveal Overlay when secret 3x OK unlocks built-in IPTV playlists
        AnimatedVisibility(
            visible = showGiftRevealOverlay,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            IptvGiftRevealOverlay(
                isSyncing = isSyncing,
                unlockedPlaylistCount = playlists.size,
                onFinished = { showGiftRevealOverlay = false }
            )
        }

        if (currentPlayingChannel == null) {
            ChannelZappingOsdBadge(
                digits = numericZapBuffer,
                resolution = resolveNumericChannelTarget(numericZapBuffer, channels),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(horizontal = 32.dp, vertical = 26.dp)
            )
        }

        AnimatedVisibility(
            visible = zapToastMessage != null && currentPlayingChannel == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp)
        ) {
            zapToastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xE80A101E))
                        .border(1.dp, TvAccentRed.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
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

        AnimatedVisibility(
            visible = playlistErrorMessage != null &&
                zapToastMessage == null &&
                currentPlayingChannel == null &&
                !showIptvSettingsModal,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp)
        ) {
            playlistErrorMessage?.let { errMsg ->
                Box(
                    modifier = Modifier
                        .widthIn(max = 580.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xEE1F0B10))
                        .border(1.dp, TvAccentRed.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .testTag("iptv_playlist_error_banner")
                ) {
                    Text(
                        text = errMsg,
                        color = Color(0xFFFCA5A5),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun IptvHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    accentColor: Color = TvTextPrimary,
    buttonSize: androidx.compose.ui.unit.Dp = 40.dp,
    iconSize: androidx.compose.ui.unit.Dp = 19.dp,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        scaleUpRatio = 1.08f,
        elevation = 0.dp,
        cardBackgroundColor = Color.Transparent,
        useDefaultBorder = false,
        modifier = Modifier.size(buttonSize)
    ) { isFocused ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(11.dp))
                .background(
                    if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.08f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isFocused) Color.Black else accentColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
private fun IptvEmptyStateButton(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        scaleUpRatio = 1.05f,
        elevation = 0.dp,
        cardBackgroundColor = Color.Transparent,
        useDefaultBorder = false,
        modifier = Modifier.height(if (compact) 40.dp else 48.dp)
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .clip(RoundedCornerShape(if (compact) 12.dp else 14.dp))
                .background(if (isFocused) accentColor else accentColor.copy(alpha = 0.18f))
                .padding(horizontal = if (compact) 16.dp else 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isFocused) Color.Black else accentColor,
                modifier = Modifier.size(if (compact) 16.dp else 18.dp)
            )
            Text(
                text = label,
                color = if (isFocused) Color.Black else TvTextPrimary,
                fontSize = if (compact) 12.5.sp else 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun IptvRemoteHintChip(
    keyText: String,
    actionText: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(TvAccentGold.copy(alpha = 0.20f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = keyText,
                color = TvAccentGold,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false
            )
        }
        Text(
            text = actionText,
            color = TvTextSecondary,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false
        )
    }
}

private fun Modifier.verticalEdgeFade(
    fadeTop: Boolean,
    fadeBottom: Boolean,
    edgeFraction: Float = 0.06f
): Modifier = if (!fadeTop && !fadeBottom) {
    this
} else {
    this
        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        .drawWithContent {
            drawContent()
            val topStop = if (fadeTop) edgeFraction.coerceIn(0.01f, 0.25f) else 0f
            val bottomStop = if (fadeBottom) (1f - edgeFraction.coerceIn(0.01f, 0.25f)) else 1f
            val stops = buildList {
                if (fadeTop) {
                    add(0f to Color.Transparent)
                    add(topStop to Color.Black)
                } else {
                    add(0f to Color.Black)
                }
                if (fadeBottom) {
                    add(bottomStop to Color.Black)
                    add(1f to Color.Transparent)
                } else {
                    add(1f to Color.Black)
                }
            }.toTypedArray()
            drawRect(
                brush = Brush.verticalGradient(*stops),
                blendMode = BlendMode.DstIn
            )
        }
}

/**
 * Single-focus TV Channel Card (no nested focusable traps!) so D-Pad Left/Right/Up/Down
 * glides smoothly across the grid in 1 click.
 * - Single press OK: Play channel
 * - Long press OK or MENU button: Toggle favorite
 */
@Composable
private fun ChannelGridCard(
    channel: IptvChannel,
    channelNumber: Int,
    epgInfo: ChannelEpgInfo = ChannelEpgInfo(),
    focusRequester: FocusRequester,
    compact: Boolean = false,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val qualityBadge = remember(channel.name, channel.groupTitle) {
        extractChannelQualityBadge(channel.name, channel.groupTitle)
    }
    TvFocusableCard(
        onClick = onClick,
        onLongClick = onToggleFavorite,
        focusRequester = focusRequester,
        scaleUpRatio = 1.04f,
        elevation = 0.dp,
        cardBackgroundColor = Color.Transparent,
        useDefaultBorder = false,
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 94.dp else 120.dp)
    ) { isFocused ->
        val cardShape = RoundedCornerShape(if (compact) 14.dp else 18.dp)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(cardShape)
                .background(
                    if (isFocused) Color(0xFF19253D).copy(alpha = 0.90f)
                    else IptvCardSurface
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = if (compact) 10.dp else 14.dp,
                        vertical = if (compact) 8.dp else 12.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Channel Logo Container (Flat with Monogram Initials Fallback)
                Box(
                    modifier = Modifier
                        .size(if (compact) 44.dp else 58.dp)
                        .clip(RoundedCornerShape(if (compact) 11.dp else 14.dp))
                        .background(Color.White.copy(alpha = if (isFocused) 0.12f else 0.06f))
                        .padding(if (compact) 4.dp else 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    var logoFailed by remember(channel.logoUrl) { mutableStateOf(false) }
                    if (channel.logoUrl.isNotBlank() && !logoFailed) {
                        val ctx = LocalContext.current
                        val logoReq = remember(ctx, channel.logoUrl) {
                            coil.request.ImageRequest.Builder(ctx)
                                .data(channel.logoUrl)
                                .size(150)
                                .precision(coil.size.Precision.INEXACT)
                                .crossfade(false)
                                .build()
                        }
                        AsyncImage(
                            model = logoReq,
                            contentDescription = channel.name,
                            onError = { logoFailed = true },
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        val monogramColors = remember(channel.name) {
                            resolveChannelMonogramGradient(channel.name)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(if (compact) 8.dp else 10.dp))
                                .background(Brush.linearGradient(monogramColors)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = extractChannelMonogram(channel.name),
                                color = if (isFocused) TvAccentGold else TvTextPrimary,
                                fontSize = if (compact) 14.sp else 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(if (compact) 9.dp else 12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.72f)
                                )
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "#$channelNumber",
                                color = Color.Black,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        if (qualityBadge != null) {
                            val badgeColor = when (qualityBadge) {
                                "4K" -> TvAccentGold
                                "FHD" -> TvAccentBlue
                                "HD" -> Color(0xFF34D399)
                                else -> TvTextSecondary
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(badgeColor.copy(alpha = 0.20f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = qualityBadge,
                                    color = badgeColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        if (channel.groupTitle.isNotBlank()) {
                            Text(
                                text = LocaleHelper.bidiIsolate(channel.groupTitle),
                                color = if (isFocused) TvAccentGold else TvTextSecondary,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = LocaleHelper.bidiIsolate(channel.name),
                        color = TvTextPrimary,
                        fontSize = if (compact) 13.5.sp else 14.5.sp,
                        lineHeight = if (compact) 16.sp else 18.sp,
                        fontWeight = if (isFocused) FontWeight.ExtraBold else FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val nowProg = epgInfo.current
                    if (nowProg != null) {
                        Text(
                            text = LocaleHelper.bidiIsolate(nowProg.title),
                            color = if (isFocused) TvAccentGold else TvTextSecondary,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { epgInfo.progressFraction() },
                            color = TvAccentGold,
                            trackColor = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(2.dp))
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = if (isFocused) TvAccentGold else TvTextSecondary.copy(alpha = 0.7f),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (isFocused) "OK • LIVE" else "LIVE",
                                color = if (isFocused) TvAccentGold else TvTextSecondary.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Non-focusable visual Favorite Indicator (toggled via Long-Press OK / MENU)
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            if (channel.isFavorite) TvAccentGold.copy(alpha = 0.18f)
                            else Color.White.copy(alpha = 0.05f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (channel.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = stringResource(R.string.iptv_toggle_favorite),
                        tint = if (channel.isFavorite) TvAccentGold else TvTextSecondary.copy(alpha = 0.45f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            GlassSheenOverlay(isFocused = isFocused, shape = cardShape)
        }
    }
}

/**
 * Dedicated TV-Remote-Optimized IPTV Settings & Playlist Manager Dialog
 * Allows instant playlist switching, 1-click remote URL helpers, preset bouquet loading,
 * syncing, and deleting without leaving the IPTV screen.
 */
@Composable
fun IptvQuickSettingsDialog(
    playlists: List<IptvPlaylist>,
    activePlaylist: IptvPlaylist?,
    isSyncing: Boolean,
    playlistErrorMessage: String? = null,
    onAddPlaylist: (name: String, url: String) -> Unit,
    onSwitchPlaylist: (Long) -> Unit,
    onRefreshActive: () -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onDeleteAllPlaylists: () -> Unit,
    onOpenFullSettings: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var newName by remember { mutableStateOf("") }
    var newUrl by remember { mutableStateOf("") }
    val initialFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        delay(80)
        try { initialFocusRequester.requestFocus() } catch (_: Exception) {}
    }

    val dialogConfig = LocalConfiguration.current
    val dialogLayoutDir = LocalLayoutDirection.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        CompositionLocalProvider(
            LocalContext provides context,
            LocalConfiguration provides dialogConfig,
            LocalLayoutDirection provides dialogLayoutDir
        ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding(),
            contentAlignment = Alignment.Center
        ) {
            val isNarrowDialog = maxWidth < 600.dp
            val isCompactHeight = maxHeight < 500.dp
            val isCompactDialog = isNarrowDialog || isCompactHeight

            Surface(
                shape = RoundedCornerShape(if (isCompactDialog) 20.dp else 28.dp),
                color = Color(0xF20A101E),
                shadowElevation = 20.dp,
                modifier = Modifier
                    .fillMaxWidth(if (isCompactDialog) 0.96f else 0.88f)
                    .fillMaxHeight(if (isCompactDialog) 0.94f else 0.88f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal = if (isCompactDialog) 14.dp else 28.dp,
                            vertical = if (isCompactDialog) 12.dp else 22.dp
                        )
                ) {
                    // 1. Dialog Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(if (isCompactDialog) 10.dp else 12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (isCompactDialog) 34.dp else 44.dp)
                                    .clip(RoundedCornerShape(if (isCompactDialog) 10.dp else 14.dp))
                                    .background(TvAccentGold.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LiveTv,
                                    contentDescription = null,
                                    tint = TvAccentGold,
                                    modifier = Modifier.size(if (isCompactDialog) 18.dp else 24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_open_iptv_settings),
                                    color = TvTextPrimary,
                                    fontSize = if (isCompactDialog) 15.5.sp else 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = activePlaylist?.let {
                                        "${it.name} (${pluralStringResource(R.plurals.settings_iptv_channels_count, it.channelCount, it.channelCount)})"
                                    } ?: stringResource(R.string.iptv_no_playlist),
                                    color = TvAccentGold,
                                    fontSize = if (isCompactDialog) 10.5.sp else 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    color = TvAccentGold,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(if (isCompactDialog) 18.dp else 24.dp)
                                )
                            }

                            // Sync Active Playlist Button
                            if (isNarrowDialog) {
                                IptvHeaderIconButton(
                                    icon = Icons.Default.Refresh,
                                    contentDescription = stringResource(R.string.settings_iptv_sync_button),
                                    accentColor = TvAccentBlue,
                                    buttonSize = 36.dp,
                                    iconSize = 18.dp,
                                    onClick = onRefreshActive
                                )
                            } else {
                                IptvDialogTopActionPill(
                                    icon = Icons.Default.Refresh,
                                    label = stringResource(R.string.settings_iptv_sync_button),
                                    accentColor = TvAccentBlue,
                                    focusRequester = initialFocusRequester,
                                    compact = isCompactDialog,
                                    onClick = onRefreshActive
                                )
                            }

                            // Close Dialog Button
                            IptvHeaderIconButton(
                                icon = Icons.Default.Close,
                                contentDescription = stringResource(R.string.action_cancel),
                                accentColor = TvAccentRed,
                                buttonSize = if (isCompactDialog) 34.dp else 40.dp,
                                iconSize = if (isCompactDialog) 17.dp else 19.dp,
                                onClick = onDismiss
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(if (isCompactDialog) 10.dp else 16.dp))

                    if (!playlistErrorMessage.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(TvAccentRed.copy(alpha = 0.2f))
                                .border(1.dp, TvAccentRed.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                                .testTag("iptv_dialog_playlist_error_banner")
                        ) {
                            Text(
                                text = playlistErrorMessage,
                                color = Color(0xFFFCA5A5),
                                fontSize = if (isCompactDialog) 11.5.sp else 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(if (isCompactDialog) 8.dp else 12.dp))
                    }

                    // Reusable Add Playlist Form Panel
                    val addPlaylistPanel: @Composable (Modifier) -> Unit = { panelModifier ->
                        Column(
                            modifier = panelModifier
                                .clip(RoundedCornerShape(if (isCompactDialog) 16.dp else 20.dp))
                                .background(Color(0xFF10192E).copy(alpha = 0.85f))
                                .padding(if (isCompactDialog) 12.dp else 18.dp),
                            verticalArrangement = Arrangement.spacedBy(if (isCompactDialog) 8.dp else 10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_iptv_add_new),
                                color = TvAccentGold,
                                fontSize = if (isCompactDialog) 13.5.sp else 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            TvTextField(
                                value = newName,
                                onValueChange = { newName = it },
                                placeholder = stringResource(R.string.settings_iptv_name_placeholder),
                                modifier = Modifier.fillMaxWidth()
                            )

                            TvTextField(
                                value = newUrl,
                                onValueChange = { newUrl = it },
                                placeholder = stringResource(R.string.settings_iptv_url_placeholder),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Remote Quick-Insert Chips (horizontally scrollable with proper start padding)
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val quickTokens = listOf("https://", "http://", ".m3u", ".m3u8")
                                items(quickTokens, key = { it }) { token ->
                                    TvFocusableCard(
                                        onClick = {
                                            newUrl = if (token.startsWith("http")) {
                                                if (newUrl.startsWith("http")) newUrl else token + newUrl
                                            } else {
                                                if (newUrl.endsWith(token)) newUrl else newUrl + token
                                            }
                                        },
                                        scaleUpRatio = 1.06f,
                                        elevation = 0.dp,
                                        cardBackgroundColor = Color.Transparent,
                                        useDefaultBorder = false,
                                        modifier = Modifier.height(if (isCompactDialog) 30.dp else 32.dp)
                                    ) { isFocused ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.08f)
                                                )
                                                .padding(horizontal = if (isCompactDialog) 8.dp else 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = token,
                                                color = if (isFocused) Color.Black else TvAccentGold,
                                                fontSize = if (isCompactDialog) 10.5.sp else 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }

                                // Paste from Clipboard Chip
                                item {
                                    TvFocusableCard(
                                        onClick = {
                                            try {
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                val clipText = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()?.trim()
                                                if (!clipText.isNullOrBlank()) {
                                                    newUrl = clipText
                                                }
                                            } catch (_: Exception) {}
                                        },
                                        scaleUpRatio = 1.06f,
                                        elevation = 0.dp,
                                        cardBackgroundColor = Color.Transparent,
                                        useDefaultBorder = false,
                                        modifier = Modifier.height(if (isCompactDialog) 30.dp else 32.dp)
                                    ) { isFocused ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isFocused) TvAccentBlue else TvAccentBlue.copy(alpha = 0.18f)
                                                )
                                                .padding(horizontal = if (isCompactDialog) 8.dp else 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentPaste,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "Paste",
                                                color = Color.White,
                                                fontSize = if (isCompactDialog) 10.5.sp else 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }

                            // Add & Activate Playlist Button (Flat)
                            TvFocusableCard(
                                onClick = {
                                    if (newUrl.isNotBlank()) {
                                        onAddPlaylist(newName, newUrl)
                                        newName = ""
                                        newUrl = ""
                                    }
                                },
                                scaleUpRatio = 1.04f,
                                elevation = 0.dp,
                                cardBackgroundColor = Color.Transparent,
                                useDefaultBorder = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (isCompactDialog) 42.dp else 46.dp)
                            ) { isFocused ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(if (isCompactDialog) 12.dp else 14.dp))
                                        .background(
                                            if (isFocused) TvAccentGold else TvAccentGold.copy(alpha = 0.88f)
                                        ),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(if (isCompactDialog) 18.dp else 20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.settings_iptv_add_button),
                                        color = Color.Black,
                                        fontSize = if (isCompactDialog) 13.sp else 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            // Open Full Settings Button (Flat)
                            if (onOpenFullSettings != null) {
                                TvFocusableCard(
                                    onClick = onOpenFullSettings,
                                    scaleUpRatio = 1.03f,
                                    elevation = 0.dp,
                                    cardBackgroundColor = Color.Transparent,
                                    useDefaultBorder = false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (isCompactDialog) 38.dp else 42.dp)
                                ) { isFocused ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.07f)
                                            ),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Settings,
                                            contentDescription = null,
                                            tint = if (isFocused) Color.Black else TvTextSecondary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.settings_title),
                                            color = if (isFocused) Color.Black else TvTextPrimary,
                                            fontSize = if (isCompactDialog) 12.sp else 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Reusable Saved Playlist Item Row
                    val savedPlaylistItemRow: @Composable (IptvPlaylist) -> Unit = { pl ->
                        val isActive = (pl.id == activePlaylist?.id)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TvFocusableCard(
                                onClick = {
                                    if (isActive) onRefreshActive() else onSwitchPlaylist(pl.id)
                                },
                                scaleUpRatio = 1.02f,
                                elevation = 0.dp,
                                cardBackgroundColor = Color.Transparent,
                                useDefaultBorder = false,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(if (isCompactDialog) 56.dp else 64.dp)
                            ) { isFocused ->
                                val rowShape = RoundedCornerShape(if (isCompactDialog) 12.dp else 14.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(rowShape)
                                        .background(
                                            when {
                                                isFocused -> TvAccentGold.copy(alpha = 0.24f)
                                                isActive -> TvAccentGold.copy(alpha = 0.14f)
                                                else -> Color.White.copy(alpha = 0.05f)
                                            }
                                        )
                                        .padding(horizontal = if (isCompactDialog) 10.dp else 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isActive) Icons.Default.CheckCircle else Icons.Default.LiveTv,
                                        contentDescription = null,
                                        tint = if (isActive || isFocused) TvAccentGold else TvTextSecondary,
                                        modifier = Modifier.size(if (isCompactDialog) 18.dp else 22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(if (isCompactDialog) 8.dp else 12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = pl.name,
                                                color = TvTextPrimary,
                                                fontSize = if (isCompactDialog) 13.sp else 14.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (isActive) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(TvAccentGold)
                                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                                ) {
                                                    Text(
                                                        text = stringResource(R.string.settings_iptv_active_tag),
                                                        color = Color.Black,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${pluralStringResource(R.plurals.settings_iptv_channels_count, pl.channelCount, pl.channelCount)} • ${LocaleHelper.bidiIsolate(pl.url)}",
                                            color = TvTextSecondary,
                                            fontSize = if (isCompactDialog) 10.sp else 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.08f)
                                            )
                                            .padding(horizontal = if (isCompactDialog) 8.dp else 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isActive) stringResource(R.string.settings_iptv_sync_button)
                                            else stringResource(R.string.settings_iptv_activate_button),
                                            color = if (isFocused) Color.Black else TvAccentGold,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }

                            // Delete Playlist Button (Flat)
                            TvFocusableCard(
                                onClick = { onDeletePlaylist(pl.id) },
                                scaleUpRatio = 1.06f,
                                elevation = 0.dp,
                                cardBackgroundColor = Color.Transparent,
                                useDefaultBorder = false,
                                modifier = Modifier.size(if (isCompactDialog) 48.dp else 64.dp)
                            ) { isFocused ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(if (isCompactDialog) 12.dp else 14.dp))
                                        .background(
                                            if (isFocused) TvAccentRed else TvAccentRed.copy(alpha = 0.16f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = stringResource(R.string.action_delete),
                                        tint = Color.White,
                                        modifier = Modifier.size(if (isCompactDialog) 18.dp else 20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 2. Adaptive Body: Single Scrollable Column on Portrait Phone, Two-Column on Landscape/TV
                    if (isNarrowDialog) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            addPlaylistPanel(Modifier.fillMaxWidth())

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF10192E).copy(alpha = 0.85f))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_iptv_saved_header).format(playlists.size),
                                        color = TvTextPrimary,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (playlists.isNotEmpty()) {
                                        TvFocusableCard(
                                            onClick = onDeleteAllPlaylists,
                                            scaleUpRatio = 1.05f,
                                            elevation = 0.dp,
                                            cardBackgroundColor = Color.Transparent,
                                            useDefaultBorder = false,
                                            modifier = Modifier.height(30.dp)
                                        ) { isFocused ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        if (isFocused) TvAccentRed else TvAccentRed.copy(alpha = 0.2f)
                                                    )
                                                    .padding(horizontal = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = stringResource(R.string.settings_iptv_delete_all),
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                }

                                if (playlists.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.settings_iptv_no_saved),
                                        color = TvTextSecondary,
                                        fontSize = 12.5.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 14.dp)
                                    )
                                } else {
                                    playlists.forEach { pl ->
                                        savedPlaylistItemRow(pl)
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 12.dp else 20.dp)
                        ) {
                            // Left Column: Vertically scrollable so Add Playlist button is NEVER clipped on compact landscape phones
                            addPlaylistPanel(
                                (if (isCompactHeight) {
                                    Modifier.weight(1.05f)
                                } else {
                                    Modifier.width(340.dp)
                                })
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState())
                            )

                            // Right Column: Saved Playlists List (Flat)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(if (isCompactHeight) 16.dp else 20.dp))
                                    .background(Color(0xFF10192E).copy(alpha = 0.85f))
                                    .padding(if (isCompactHeight) 12.dp else 18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_iptv_saved_header).format(playlists.size),
                                        color = TvTextPrimary,
                                        fontSize = if (isCompactHeight) 13.5.sp else 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (playlists.isNotEmpty()) {
                                        TvFocusableCard(
                                            onClick = onDeleteAllPlaylists,
                                            scaleUpRatio = 1.05f,
                                            elevation = 0.dp,
                                            cardBackgroundColor = Color.Transparent,
                                            useDefaultBorder = false,
                                            modifier = Modifier.height(if (isCompactHeight) 30.dp else 34.dp)
                                        ) { isFocused ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(
                                                        if (isFocused) TvAccentRed else TvAccentRed.copy(alpha = 0.2f)
                                                    )
                                                    .padding(horizontal = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = stringResource(R.string.settings_iptv_delete_all),
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 12.dp))

                                if (playlists.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .weight(1f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.settings_iptv_no_saved),
                                            color = TvTextSecondary,
                                            fontSize = if (isCompactHeight) 12.5.sp else 14.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 10.dp)
                                    ) {
                                        items(playlists, key = { it.id }) { pl ->
                                            savedPlaylistItemRow(pl)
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
    }
}

@Composable
private fun IptvDialogTopActionPill(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    focusRequester: FocusRequester = remember { FocusRequester() },
    compact: Boolean = false
) {
    TvFocusableCard(
        onClick = onClick,
        focusRequester = focusRequester,
        scaleUpRatio = 1.06f,
        elevation = 0.dp,
        cardBackgroundColor = Color.Transparent,
        useDefaultBorder = false,
        modifier = Modifier.height(if (compact) 34.dp else 40.dp)
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .clip(RoundedCornerShape(if (compact) 10.dp else 12.dp))
                .background(if (isFocused) accentColor else accentColor.copy(alpha = 0.18f))
                .padding(horizontal = if (compact) 10.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isFocused) Color.Black else accentColor,
                modifier = Modifier.size(if (compact) 14.dp else 16.dp)
            )
            Text(
                text = label,
                color = if (isFocused) Color.Black else TvTextPrimary,
                fontSize = if (compact) 11.sp else 12.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
