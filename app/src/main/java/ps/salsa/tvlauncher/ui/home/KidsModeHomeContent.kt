package ps.salsa.tvlauncher.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.model.AppItem
import ps.salsa.tvlauncher.data.model.AppSection
import ps.salsa.tvlauncher.data.model.IptvChannel
import ps.salsa.tvlauncher.data.model.UserProfile
import ps.salsa.tvlauncher.data.weather.WeatherRepository
import ps.salsa.tvlauncher.ui.common.BookmarkTileImage
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.common.drawableToBitmapSafe
import ps.salsa.tvlauncher.ui.theme.KidsLatinFontFamily
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.resolveKidsFontFamily
import ps.salsa.tvlauncher.ui.weather.WeatherConditionIcon
import ps.salsa.tvlauncher.util.LocaleHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KidsModeHomeContent(
    activeProfile: UserProfile,
    displayChannels: List<IptvChannel>,
    recentApps: List<AppItem>,
    showRecentApps: Boolean,
    regularApps: List<AppItem>,
    webApps: List<AppItem>,
    gameApps: List<AppItem>,
    appsPerRow: Int,
    appsTopOffset: Int = 450,
    isClock24h: Boolean,
    isClockSecondsEnabled: Boolean,
    dateFormatStyle: String,
    isIptvSectionLocked: Boolean,
    isAppsSectionLocked: Boolean,
    isWebSectionLocked: Boolean,
    isGamesSectionLocked: Boolean,
    isLiveUiHidden: Boolean = false,
    isLiveUiLocked: Boolean = false,
    reorderState: ReorderState?,
    channelReorderState: ChannelReorderState?,
    activeReorderPkg: String?,
    activeReorderChannelId: Long?,
    editingMode: EditingMode,
    isRtl: Boolean,
    listState: LazyListState,
    channelsRowState: LazyListState,
    focusRequesters: MutableMap<String, FocusRequester>,
    channelFocusRequesters: MutableMap<Long, FocusRequester>,
    firstItemFocusRequester: FocusRequester,
    topBarFocusRequester: FocusRequester,
    startupParkFocusRequester: FocusRequester,
    isStartupParked: Boolean,
    isReorderingActive: Boolean,
    isBlockingTopBarFocus: Boolean,
    gradualBringIntoViewSpec: BringIntoViewSpec,
    horizontalBringIntoViewSpec: BringIntoViewSpec,
    onExitStartupPark: () -> Unit,
    onFocusFirstContentItem: () -> Unit,
    onScrollHomeToTop: () -> Unit,
    onOpenSettingsWithPin: () -> Unit,
    onOpenLiveUiSettingsWithPin: () -> Unit,
    onOpenIptvWithPin: () -> Unit,
    onOpenProfilesWithPin: () -> Unit,
    onChannelClick: (IptvChannel) -> Unit,
    onChannelLongClick: (IptvChannel) -> Unit,
    onChannelMoveLeft: () -> Unit,
    onChannelMoveRight: () -> Unit,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
    onNonAppFocused: () -> Unit,
    onAppFocused: (AppItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = remember(activeProfile.kidsThemeId) {
        resolveKidsThemeSpec(activeProfile.kidsThemeId)
    }

    val density = androidx.compose.ui.platform.LocalDensity.current
    val shrinkThresholdPx = remember(density) { with(density) { 240.dp.toPx() } }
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

    val soundEnabled = activeProfile.isKidsProfile && activeProfile.kidsSoundsEnabled
    var soundReady by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(120)
        soundReady = true
    }
    val playFocusSound: () -> Unit = {
        if (soundReady && soundEnabled) {
            ps.salsa.tvlauncher.util.KidsSoundEffects.playFocusTick()
        }
    }
    val playMoveKeySound: () -> Unit = {
        if (soundEnabled) {
            ps.salsa.tvlauncher.util.KidsSoundEffects.playFocusTick()
        }
    }
    val playClickSound: () -> Unit = {
        if (soundEnabled) {
            ps.salsa.tvlauncher.util.KidsSoundEffects.playClickPop()
        }
    }
    val handleAppClick: (AppItem) -> Unit = { app ->
        playClickSound()
        onAppClick(app)
    }
    val handleAppLongClick: (AppItem) -> Unit = { app ->
        playClickSound()
        onAppLongClick(app)
    }
    val handleAppFocused: (AppItem) -> Unit = { app ->
        playFocusSound()
        onAppFocused(app)
    }

    val clampedAppsPerRow = appsPerRow.coerceIn(4, 7)
    val regularAppRows = remember(regularApps, clampedAppsPerRow) { regularApps.chunked(clampedAppsPerRow) }
    val webRows = remember(webApps, clampedAppsPerRow) { webApps.chunked(clampedAppsPerRow) }
    val gameRows = remember(gameApps, clampedAppsPerRow) { gameApps.chunked(clampedAppsPerRow) }

    val isRecentFirstSection = displayChannels.isEmpty() && showRecentApps && recentApps.isNotEmpty() && reorderState == null
    val isAppsFirstSection = displayChannels.isEmpty() && !isRecentFirstSection
    val isWebFirstSection = isAppsFirstSection && regularApps.isEmpty()
    val isGamesFirstSection = isAppsFirstSection && regularApps.isEmpty() && webApps.isEmpty()

    Box(
        modifier = modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionUp,
                        Key.DirectionDown,
                        Key.DirectionLeft,
                        Key.DirectionRight -> {
                            playMoveKeySound()
                        }
                        Key.DirectionCenter,
                        Key.Enter,
                        Key.NumPadEnter -> {
                            playClickSound()
                        }
                        else -> {}
                    }
                }
                false
            }
    ) {
        KidsThemeWallpaperBackdrop(
            spec = spec,
            customWallpaperUrl = activeProfile.kidsWallpaperUri
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val totalWidth = maxWidth
            val horizontalPadding = 44.dp * 2
            val itemSpacing = 18.dp
            val rowInnerPad = if (spec.useShelfContainers) 36.dp else 0.dp
            val cardHeight = ((totalWidth - horizontalPadding - rowInnerPad - (itemSpacing * (clampedAppsPerRow - 1))) / clampedAppsPerRow) * 0.58f
            val channelTileSize = cardHeight.coerceIn(106.dp, 134.dp)

            // Invisible parked focus anchor at startup (matches main launcher D-Pad startup behavior)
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
                                    playMoveKeySound()
                                    onFocusFirstContentItem()
                                    true
                                }
                                Key.DirectionUp,
                                Key.DirectionLeft,
                                Key.DirectionRight,
                                Key.DirectionCenter,
                                Key.Enter,
                                Key.NumPadEnter -> {
                                    playMoveKeySound()
                                    onExitStartupPark()
                                    try {
                                        topBarFocusRequester.requestFocus()
                                    } catch (_: Exception) {}
                                    true
                                }
                                else -> false
                            }
                        } else {
                            false
                        }
                    }
            )

            val topSpacerHeight = (appsTopOffset - 18).coerceAtLeast(94).dp

            CompositionLocalProvider(LocalBringIntoViewSpec provides gradualBringIntoViewSpec) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 0.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Permanent index-0 anchor spacer matching Standard Mode starting offset (default 450dp)
                    item(key = "kids_top_anchor_spacer", contentType = "spacer") {
                        Spacer(modifier = Modifier.height(topSpacerHeight))
                    }

                    // 1. Favorite Kids Channels Section
                    if (displayChannels.isNotEmpty()) {
                        item(key = "kids_channels_section", contentType = "channels") {
                            KidsSectionWrapper(
                                spec = spec,
                                title = stringResource(R.string.kids_section_channels),
                                icon = Icons.Default.LiveTv,
                                isLocked = isIptvSectionLocked
                            ) {
                                val currentChannelReorder = channelReorderState
                                CompositionLocalProvider(LocalBringIntoViewSpec provides horizontalBringIntoViewSpec) {
                                    LazyRow(
                                        state = channelsRowState,
                                        contentPadding = PaddingValues(
                                            horizontal = if (spec.useShelfContainers) 14.dp else 44.dp,
                                            vertical = 6.dp
                                        ),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        itemsIndexed(
                                            items = displayChannels,
                                            key = { _, ch -> ch.id },
                                            contentType = { _, _ -> "kids_channel" }
                                        ) { index, channel ->
                                            val isBeingReordered = channel.id == activeReorderChannelId
                                            val defaultFr = channelFocusRequesters.getOrPut(channel.id) { FocusRequester() }
                                            KidsChannelTile(
                                                channel = channel,
                                                channelNumber = index + 1,
                                                spec = spec,
                                                tileSize = channelTileSize,
                                                isHighlighted = isBeingReordered,
                                                focusRequester = defaultFr,
                                                modifier = if (index == 0 && activeReorderChannelId == null) {
                                                    Modifier.focusRequester(firstItemFocusRequester)
                                                } else {
                                                    Modifier
                                                },
                                                onClick = {
                                                    playClickSound()
                                                    onChannelClick(channel)
                                                },
                                                onLongClick = {
                                                    playClickSound()
                                                    onChannelLongClick(channel)
                                                },
                                                onFocused = {
                                                    onExitStartupPark()
                                                    playFocusSound()
                                                    onNonAppFocused()
                                                },
                                                onMoveLeft = onChannelMoveLeft,
                                                onMoveRight = onChannelMoveRight,
                                                onRequestFocusUp = if (!isReorderingActive) {
                                                    {
                                                        onScrollHomeToTop()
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

                    // 2. Recent Apps Row (when enabled)
                    if (showRecentApps && recentApps.isNotEmpty() && reorderState == null) {
                        item(key = "kids_recent_section", contentType = "recent") {
                            KidsSectionWrapper(
                                spec = spec,
                                title = stringResource(R.string.home_recent_apps),
                                icon = Icons.Default.History,
                                isLocked = false
                            ) {
                                CompositionLocalProvider(LocalBringIntoViewSpec provides horizontalBringIntoViewSpec) {
                                    LazyRow(
                                        contentPadding = PaddingValues(
                                            horizontal = if (spec.useShelfContainers) 14.dp else 44.dp,
                                            vertical = 6.dp
                                        ),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        itemsIndexed(
                                            items = recentApps,
                                            key = { _, app -> "kids_recent_${app.packageName}" },
                                            contentType = { _, _ -> "kids_recent_app" }
                                        ) { idx, app ->
                                            val recentFr = if (isRecentFirstSection && idx == 0) {
                                                firstItemFocusRequester
                                            } else {
                                                remember { FocusRequester() }
                                            }
                                            KidsAppTile(
                                                app = app,
                                                index = idx,
                                                spec = spec,
                                                isHighlighted = false,
                                                focusRequester = recentFr,
                                                onRequestFocusUp = if (isRecentFirstSection) {
                                                    {
                                                        onScrollHomeToTop()
                                                        try {
                                                            topBarFocusRequester.requestFocus()
                                                        } catch (_: Exception) {}
                                                    }
                                                } else null,
                                                modifier = Modifier.width(channelTileSize * 1.48f),
                                                onClick = {
                                                    playClickSound()
                                                    onAppClick(app)
                                                },
                                                onLongClick = {
                                                    playClickSound()
                                                    onAppLongClick(app)
                                                },
                                                onFocused = {
                                                    onExitStartupPark()
                                                    playFocusSound()
                                                    onAppFocused(app)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Apps Section
                    if (regularApps.isNotEmpty()) {
                        if (spec.useShelfContainers) {
                            item(key = "kids_apps_shelf", contentType = "apps_shelf") {
                                KidsSectionWrapper(
                                    spec = spec,
                                    title = stringResource(R.string.title_apps),
                                    icon = Icons.Default.Apps,
                                    isLocked = isAppsSectionLocked
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(16.dp),
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        regularAppRows.forEachIndexed { rowIndex, rowApps ->
                                            KidsAppGridRow(
                                                rowApps = rowApps,
                                                rowIndex = rowIndex,
                                                clampedAppsPerRow = clampedAppsPerRow,
                                                spec = spec,
                                                activeReorderPkg = activeReorderPkg,
                                                isFirstSection = isAppsFirstSection,
                                                isReorderingActive = isReorderingActive,
                                                focusRequesters = focusRequesters,
                                                firstItemFocusRequester = firstItemFocusRequester,
                                                topBarFocusRequester = topBarFocusRequester,
                                                onScrollHomeToTop = onScrollHomeToTop,
                                                onExitStartupPark = onExitStartupPark,
                                                onAppClick = handleAppClick,
                                                onAppLongClick = handleAppLongClick,
                                                onAppFocused = handleAppFocused,
                                                horizontalPadding = 0.dp
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            item(key = "kids_apps_header", contentType = "header") {
                                KidsSectionHeaderRow(
                                    spec = spec,
                                    title = stringResource(R.string.title_apps),
                                    icon = Icons.Default.Apps,
                                    isLocked = isAppsSectionLocked,
                                    modifier = Modifier.padding(horizontal = 44.dp)
                                )
                            }
                            itemsIndexed(
                                items = regularAppRows,
                                key = { rowIndex, _ -> "kids_app_row_$rowIndex" },
                                contentType = { _, _ -> "kids_app_row" }
                            ) { rowIndex, rowApps ->
                                KidsAppGridRow(
                                    rowApps = rowApps,
                                    rowIndex = rowIndex,
                                    clampedAppsPerRow = clampedAppsPerRow,
                                    spec = spec,
                                    activeReorderPkg = activeReorderPkg,
                                    isFirstSection = isAppsFirstSection,
                                    isReorderingActive = isReorderingActive,
                                    focusRequesters = focusRequesters,
                                    firstItemFocusRequester = firstItemFocusRequester,
                                    topBarFocusRequester = topBarFocusRequester,
                                    onScrollHomeToTop = onScrollHomeToTop,
                                    onExitStartupPark = onExitStartupPark,
                                    onAppClick = handleAppClick,
                                    onAppLongClick = handleAppLongClick,
                                    onAppFocused = handleAppFocused,
                                    horizontalPadding = 44.dp
                                )
                            }
                        }
                    }

                    // 4. Web Section
                    if (webApps.isNotEmpty()) {
                        if (spec.useShelfContainers) {
                            item(key = "kids_web_shelf", contentType = "web_shelf") {
                                KidsSectionWrapper(
                                    spec = spec,
                                    title = stringResource(R.string.title_web),
                                    icon = Icons.Default.Language,
                                    isLocked = isWebSectionLocked
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(16.dp),
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        webRows.forEachIndexed { rowIndex, rowWebApps ->
                                            KidsAppGridRow(
                                                rowApps = rowWebApps,
                                                rowIndex = rowIndex,
                                                clampedAppsPerRow = clampedAppsPerRow,
                                                spec = spec,
                                                activeReorderPkg = activeReorderPkg,
                                                isFirstSection = isWebFirstSection,
                                                isReorderingActive = isReorderingActive,
                                                focusRequesters = focusRequesters,
                                                firstItemFocusRequester = firstItemFocusRequester,
                                                topBarFocusRequester = topBarFocusRequester,
                                                onScrollHomeToTop = onScrollHomeToTop,
                                                onExitStartupPark = onExitStartupPark,
                                                onAppClick = handleAppClick,
                                                onAppLongClick = handleAppLongClick,
                                                onAppFocused = handleAppFocused,
                                                horizontalPadding = 0.dp
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            item(key = "kids_web_header", contentType = "header") {
                                KidsSectionHeaderRow(
                                    spec = spec,
                                    title = stringResource(R.string.title_web),
                                    icon = Icons.Default.Language,
                                    isLocked = isWebSectionLocked,
                                    modifier = Modifier.padding(horizontal = 44.dp)
                                )
                            }
                            itemsIndexed(
                                items = webRows,
                                key = { rowIndex, _ -> "kids_web_row_$rowIndex" },
                                contentType = { _, _ -> "kids_app_row" }
                            ) { rowIndex, rowWebApps ->
                                KidsAppGridRow(
                                    rowApps = rowWebApps,
                                    rowIndex = rowIndex,
                                    clampedAppsPerRow = clampedAppsPerRow,
                                    spec = spec,
                                    activeReorderPkg = activeReorderPkg,
                                    isFirstSection = isWebFirstSection,
                                    isReorderingActive = isReorderingActive,
                                    focusRequesters = focusRequesters,
                                    firstItemFocusRequester = firstItemFocusRequester,
                                    topBarFocusRequester = topBarFocusRequester,
                                    onScrollHomeToTop = onScrollHomeToTop,
                                    onExitStartupPark = onExitStartupPark,
                                    onAppClick = handleAppClick,
                                    onAppLongClick = handleAppLongClick,
                                    onAppFocused = handleAppFocused,
                                    horizontalPadding = 44.dp
                                )
                            }
                        }
                    }

                    // 5. Games Section
                    if (gameApps.isNotEmpty()) {
                        if (spec.useShelfContainers) {
                            item(key = "kids_games_shelf", contentType = "games_shelf") {
                                KidsSectionWrapper(
                                    spec = spec,
                                    title = stringResource(R.string.title_games),
                                    icon = Icons.Default.SportsEsports,
                                    isLocked = isGamesSectionLocked
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(16.dp),
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        gameRows.forEachIndexed { rowIndex, rowGames ->
                                            KidsAppGridRow(
                                                rowApps = rowGames,
                                                rowIndex = rowIndex,
                                                clampedAppsPerRow = clampedAppsPerRow,
                                                spec = spec,
                                                activeReorderPkg = activeReorderPkg,
                                                isFirstSection = isGamesFirstSection,
                                                isReorderingActive = isReorderingActive,
                                                focusRequesters = focusRequesters,
                                                firstItemFocusRequester = firstItemFocusRequester,
                                                topBarFocusRequester = topBarFocusRequester,
                                                onScrollHomeToTop = onScrollHomeToTop,
                                                onExitStartupPark = onExitStartupPark,
                                                onAppClick = handleAppClick,
                                                onAppLongClick = handleAppLongClick,
                                                onAppFocused = handleAppFocused,
                                                horizontalPadding = 0.dp
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            item(key = "kids_games_header", contentType = "header") {
                                KidsSectionHeaderRow(
                                    spec = spec,
                                    title = stringResource(R.string.title_games),
                                    icon = Icons.Default.SportsEsports,
                                    isLocked = isGamesSectionLocked,
                                    modifier = Modifier.padding(horizontal = 44.dp)
                                )
                            }
                            itemsIndexed(
                                items = gameRows,
                                key = { rowIndex, _ -> "kids_game_row_$rowIndex" },
                                contentType = { _, _ -> "kids_app_row" }
                            ) { rowIndex, rowGames ->
                                KidsAppGridRow(
                                    rowApps = rowGames,
                                    rowIndex = rowIndex,
                                    clampedAppsPerRow = clampedAppsPerRow,
                                    spec = spec,
                                    activeReorderPkg = activeReorderPkg,
                                    isFirstSection = isGamesFirstSection,
                                    isReorderingActive = isReorderingActive,
                                    focusRequesters = focusRequesters,
                                    firstItemFocusRequester = firstItemFocusRequester,
                                    topBarFocusRequester = topBarFocusRequester,
                                    onScrollHomeToTop = onScrollHomeToTop,
                                    onExitStartupPark = onExitStartupPark,
                                    onAppClick = handleAppClick,
                                    onAppLongClick = handleAppLongClick,
                                    onAppFocused = handleAppFocused,
                                    horizontalPadding = 44.dp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Kids Top Bar: Clock, Weather, Date (shrinking on scroll like main launcher) + Settings & Profile Buttons
        KidsTopBar(
            spec = spec,
            activeProfile = activeProfile,
            is24hFormat = isClock24h,
            showSeconds = isClockSecondsEnabled,
            dateFormatStyle = dateFormatStyle,
            isScrolled = isScrolled,
            isLiveUiHidden = isLiveUiHidden,
            isLiveUiLocked = isLiveUiLocked,
            canFocusSettings = !isBlockingTopBarFocus,
            settingsFocusRequester = topBarFocusRequester,
            onRequestFocusDown = onFocusFirstContentItem,
            onTopBarItemFocused = {
                onExitStartupPark()
                playFocusSound()
                onNonAppFocused()
                onScrollHomeToTop()
            },
            onOpenSettingsWithPin = {
                playClickSound()
                onOpenSettingsWithPin()
            },
            onOpenLiveUiSettingsWithPin = {
                playClickSound()
                onOpenLiveUiSettingsWithPin()
            },
            onOpenIptvWithPin = {
                playClickSound()
                onOpenIptvWithPin()
            },
            onOpenProfilesWithPin = {
                playClickSound()
                onOpenProfilesWithPin()
            },
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
fun KidsTopBar(
    spec: KidsThemeVisualSpec,
    activeProfile: UserProfile,
    is24hFormat: Boolean,
    showSeconds: Boolean,
    dateFormatStyle: String,
    isScrolled: Boolean,
    isLiveUiHidden: Boolean = false,
    isLiveUiLocked: Boolean = false,
    canFocusSettings: Boolean,
    settingsFocusRequester: FocusRequester,
    onRequestFocusDown: () -> Unit,
    onTopBarItemFocused: () -> Unit,
    onOpenSettingsWithPin: () -> Unit,
    onOpenLiveUiSettingsWithPin: () -> Unit,
    onOpenIptvWithPin: () -> Unit,
    onOpenProfilesWithPin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        (context.applicationContext as? ps.salsa.tvlauncher.SalsaTvApp)?.preferences
            ?: LauncherPreferences(context)
    }
    val initialLang = remember { prefs.getCachedLanguage() }
    val lang by prefs.languageFlow.collectAsStateWithLifecycle(initialValue = initialLang)
    val isWeatherEnabled by prefs.isWeatherEnabledFlow.collectAsStateWithLifecycle(initialValue = true)
    val weatherData by WeatherRepository.weatherState.collectAsStateWithLifecycle()
    val weatherPrefsStore = remember(context) {
        ps.salsa.tvlauncher.data.weather.WeatherPreferencesStore(context)
    }
    val isFahrenheit by weatherPrefsStore.isFahrenheitFlow.collectAsStateWithLifecycle(initialValue = false)
    val formattedWeatherTemp = remember(weatherData.currentTempC, isFahrenheit, lang) {
        WeatherRepository.formatTempWithUnit(
            tempC = weatherData.currentTempC,
            isFahrenheit = isFahrenheit,
            languageCode = lang
        )
    }

    LaunchedEffect(lang, isWeatherEnabled) {
        if (isWeatherEnabled) {
            WeatherRepository.ensureInitialized(context, lang)
        }
    }

    var timeString by remember { mutableStateOf("") }
    var amPmString by remember { mutableStateOf("") }
    var dateString by remember { mutableStateOf("") }

    LaunchedEffect(is24hFormat, showSeconds, dateFormatStyle, lang) {
        val pattern = when {
            is24hFormat && showSeconds -> "HH:mm:ss"
            is24hFormat -> "HH:mm"
            showSeconds -> "hh:mm:ss"
            else -> "hh:mm"
        }
        val formatter = SimpleDateFormat(pattern, Locale.US)
        while (true) {
            val nowMs = System.currentTimeMillis()
            val cal = Calendar.getInstance()
            val hour = cal.get(Calendar.HOUR_OF_DAY)
            timeString = formatter.format(Date(nowMs))
            amPmString = if (!is24hFormat) LocaleHelper.getAmPmString(hour, lang) else ""
            dateString = LocaleHelper.formatDate(cal.time, dateFormatStyle, lang)
            val delayMs = if (showSeconds) {
                (1005L - (nowMs % 1000L)).coerceIn(150L, 1005L)
            } else {
                (30_000L - (nowMs % 30_000L)).coerceIn(500L, 30_000L)
            }
            delay(delayMs)
        }
    }

    val topBarBgAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isScrolled) 0.88f else 0.0f,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "kids_topbar_bg_alpha"
    )
    val timeFontSize by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isScrolled) 24f else 50f,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "kids_time_font_size"
    )
    val amPmFontSize by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isScrolled) 12.5f else 17f,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "kids_ampm_font_size"
    )
    val weatherIconSize by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (isScrolled) 16.dp else 24.dp,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "kids_weather_icon_size"
    )
    val weatherTempSize by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isScrolled) 13.5f else 18f,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "kids_weather_temp_size"
    )
    val dateFontSize by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isScrolled) 13f else 17f,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "kids_date_font_size"
    )
    val topBarVertPad by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (isScrolled) 10.dp else 18.dp,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "kids_topbar_vpad"
    )
    val actionBtnSize by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (isScrolled) 48.dp else 52.dp,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "kids_action_btn_size"
    )

    val profileAccent = ps.salsa.tvlauncher.ui.theme.resolveProfileAccentPalette(activeProfile.accentColorHex).primary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF070B16).copy(alpha = topBarBgAlpha),
                        Color(0xFF070B16).copy(alpha = topBarBgAlpha * 0.72f),
                        Color.Transparent
                    )
                )
            )
            .padding(horizontal = 44.dp, vertical = topBarVertPad),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Start: Large Comic Outlined Clock + Weather & Date (shrinks cleanly to a compact single line when scrolled)
        Row(
            verticalAlignment = if (isScrolled) Alignment.CenterVertically else Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isScrolled) 10.dp else 14.dp),
            modifier = Modifier.weight(1f)
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(verticalAlignment = Alignment.Bottom) {
                    KidsOutlinedText(
                        text = timeString,
                        fontSize = timeFontSize.sp,
                        textColor = spec.clockColor,
                        outlineColor = spec.headerOutlineColor,
                        outlineWidthPx = if (isScrolled) 7f else 11f,
                        fontFamily = KidsLatinFontFamily
                    )
                    if (amPmString.isNotBlank()) {
                        Spacer(modifier = Modifier.width(if (isScrolled) 4.dp else 6.dp))
                        KidsOutlinedText(
                            text = amPmString,
                            fontSize = amPmFontSize.sp,
                            textColor = spec.focusHaloColor,
                            outlineColor = spec.headerOutlineColor,
                            outlineWidthPx = if (isScrolled) 5f else 7f,
                            modifier = Modifier.padding(bottom = if (isScrolled) 2.dp else 8.dp)
                        )
                    }
                }
            }

            if (isScrolled) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isWeatherEnabled) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            WeatherConditionIcon(
                                condition = weatherData.conditionType,
                                modifier = Modifier.size(weatherIconSize)
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                KidsOutlinedText(
                                    text = formattedWeatherTemp,
                                    fontSize = weatherTempSize.sp,
                                    textColor = spec.clockColor,
                                    outlineColor = spec.headerOutlineColor,
                                    outlineWidthPx = 5f,
                                    fontFamily = KidsLatinFontFamily
                                )
                            }
                        }
                    }
                    if (isWeatherEnabled && dateString.isNotBlank() && dateFormatStyle != "hidden") {
                        KidsOutlinedText(
                            text = "•",
                            fontSize = dateFontSize.sp,
                            textColor = spec.clockColor.copy(alpha = 0.8f),
                            outlineColor = spec.headerOutlineColor,
                            outlineWidthPx = 4f
                        )
                    }
                    if (dateString.isNotBlank() && dateFormatStyle != "hidden") {
                        KidsOutlinedText(
                            text = dateString,
                            fontSize = dateFontSize.sp,
                            textColor = spec.clockColor,
                            outlineColor = spec.headerOutlineColor,
                            outlineWidthPx = 5f
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (isWeatherEnabled) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WeatherConditionIcon(
                                condition = weatherData.conditionType,
                                modifier = Modifier.size(weatherIconSize)
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                KidsOutlinedText(
                                    text = formattedWeatherTemp,
                                    fontSize = weatherTempSize.sp,
                                    textColor = spec.clockColor,
                                    outlineColor = spec.headerOutlineColor,
                                    outlineWidthPx = 7f,
                                    fontFamily = KidsLatinFontFamily
                                )
                            }
                        }
                    }
                    if (dateString.isNotBlank() && dateFormatStyle != "hidden") {
                        KidsOutlinedText(
                            text = dateString,
                            fontSize = dateFontSize.sp,
                            textColor = spec.clockColor,
                            outlineColor = spec.headerOutlineColor,
                            outlineWidthPx = 7f
                        )
                    }
                }
            }
        }

        // End: PIN-Protected IPTV Manager Button + Profile Button — hidden when clock is shrunk during scrolling
        val effectiveCanFocusSettings = canFocusSettings && !isScrolled
        val kidsTopMenuAlpha by animateFloatAsState(
            targetValue = if (isScrolled) 0f else 1f,
            animationSpec = androidx.compose.animation.core.tween(if (isScrolled) 140 else 180),
            label = "kids_top_menu_scroll_alpha"
        )
        val avatarIcon = if (activeProfile.avatarId == "kids" || activeProfile.avatarId == "person") {
            Icons.Default.Face
        } else {
            getProfileAvatarIcon(activeProfile.avatarId)
        }
        val profileDisplayName = getProfileDisplayName(activeProfile)
        Row(
            horizontalArrangement = Arrangement.spacedBy(if (isScrolled) 0.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .then(if (isScrolled) Modifier.size(0.dp) else Modifier)
                    .graphicsLayer { alpha = kidsTopMenuAlpha }
            ) {
                // Live Appearance Settings Button (Respects per-profile Open / PIN-Lock / Hidden permission)
                if (!isLiveUiHidden) {
                    TvFocusableCard(
                        onClick = onOpenLiveUiSettingsWithPin,
                        onFocused = onTopBarItemFocused,
                        canFocus = effectiveCanFocusSettings,
                        shape = CircleShape,
                        scaleUpRatio = 1.12f,
                        useDefaultBorder = false,
                        elevation = 6.dp,
                        modifier = Modifier
                            .size(actionBtnSize)
                            .testTag("kids_live_ui_button")
                            .onKeyEvent { keyEvent ->
                                val native = keyEvent.nativeKeyEvent
                                if (native.action == android.view.KeyEvent.ACTION_DOWN &&
                                    (keyEvent.key == Key.DirectionDown || native.keyCode == android.view.KeyEvent.KEYCODE_DPAD_DOWN)
                                ) {
                                    onRequestFocusDown()
                                    true
                                } else {
                                    false
                                }
                            }
                    ) { isFocused ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (isFocused) {
                                        Modifier.shadow(14.dp, CircleShape, ambientColor = profileAccent, spotColor = profileAccent)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clip(CircleShape)
                                .background(
                                    if (isFocused) profileAccent else Color(0xCC0E1628)
                                )
                                .border(
                                    width = if (isFocused) 3.dp else 2.5.dp,
                                    color = if (isFocused) Color.White else profileAccent,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = stringResource(R.string.live_ui_settings_title),
                                tint = if (isFocused) Color(0xFF090D1A) else profileAccent,
                                modifier = Modifier.size(if (isScrolled) 22.dp else 25.dp)
                            )
                            if (isLiveUiLocked) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(if (isFocused) Color(0xFF090D1A) else TvAccentGold),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = if (isFocused) Color.White else Color(0xFF090D1A),
                                        modifier = Modifier.size(9.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                TvFocusableCard(
                    onClick = onOpenIptvWithPin,
                    onFocused = onTopBarItemFocused,
                    canFocus = effectiveCanFocusSettings,
                    shape = CircleShape,
                    scaleUpRatio = 1.12f,
                    useDefaultBorder = false,
                    elevation = 6.dp,
                    modifier = Modifier
                        .size(actionBtnSize)
                        .testTag("kids_iptv_button")
                        .onKeyEvent { keyEvent ->
                            val native = keyEvent.nativeKeyEvent
                            if (native.action == android.view.KeyEvent.ACTION_DOWN &&
                                (keyEvent.key == Key.DirectionDown || native.keyCode == android.view.KeyEvent.KEYCODE_DPAD_DOWN)
                            ) {
                                onRequestFocusDown()
                                true
                            } else {
                                false
                            }
                        }
                ) { isFocused ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (isFocused) {
                                    Modifier.shadow(14.dp, CircleShape, ambientColor = profileAccent, spotColor = profileAccent)
                                } else {
                                    Modifier
                                }
                            )
                            .clip(CircleShape)
                            .background(
                                if (isFocused) profileAccent else Color(0xCC0E1628)
                            )
                            .border(
                                width = if (isFocused) 3.dp else 2.5.dp,
                                color = if (isFocused) Color.White else profileAccent,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LiveTv,
                            contentDescription = stringResource(R.string.iptv_title),
                            tint = if (isFocused) Color(0xFF090D1A) else profileAccent,
                            modifier = Modifier.size(if (isScrolled) 22.dp else 25.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (isFocused) Color(0xFF090D1A) else TvAccentGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (isFocused) Color.White else Color(0xFF090D1A),
                                modifier = Modifier.size(9.dp)
                            )
                        }
                    }
                }
            }

            TvFocusableCard(
                onClick = onOpenProfilesWithPin,
                onFocused = onTopBarItemFocused,
                focusRequester = settingsFocusRequester,
                canFocus = canFocusSettings,
                shape = CircleShape,
                scaleUpRatio = 1.12f,
                useDefaultBorder = false,
                elevation = 6.dp,
                modifier = Modifier
                    .size(actionBtnSize)
                    .testTag("kids_profile_button")
                    .onKeyEvent { keyEvent ->
                        val native = keyEvent.nativeKeyEvent
                        if (native.action == android.view.KeyEvent.ACTION_DOWN &&
                            (keyEvent.key == Key.DirectionDown || native.keyCode == android.view.KeyEvent.KEYCODE_DPAD_DOWN)
                        ) {
                            onRequestFocusDown()
                            true
                        } else {
                            false
                        }
                    }
            ) { isFocused ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (isFocused) {
                                Modifier.shadow(14.dp, CircleShape, ambientColor = profileAccent, spotColor = profileAccent)
                            } else {
                                Modifier
                            }
                        )
                        .clip(CircleShape)
                        .background(
                            if (isFocused) profileAccent else Color(0xCC0E1628)
                        )
                        .border(
                            width = if (isFocused) 3.dp else 2.5.dp,
                            color = if (isFocused) Color.White else profileAccent,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = avatarIcon,
                        contentDescription = profileDisplayName,
                        tint = if (isFocused) Color(0xFF090D1A) else profileAccent,
                        modifier = Modifier.size(if (isScrolled) 23.dp else 26.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KidsSectionHeaderRow(
    spec: KidsThemeVisualSpec,
    title: String,
    icon: ImageVector,
    isLocked: Boolean,
    modifier: Modifier = Modifier
) {
    val effectiveTitle = if (spec.useUppercaseHeaders) title.uppercase(Locale.getDefault()) else title
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = spec.focusHaloColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        KidsOutlinedText(
            text = effectiveTitle,
            fontSize = 20.sp,
            textColor = spec.clockColor,
            outlineColor = spec.headerOutlineColor,
            outlineWidthPx = 8f
        )
        if (isLocked) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = TvAccentGold,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun KidsSectionWrapper(
    spec: KidsThemeVisualSpec,
    title: String,
    icon: ImageVector,
    isLocked: Boolean,
    content: @Composable () -> Unit
) {
    if (spec.useShelfContainers) {
        // Dino-style folder tab + deep forest translucent shelf
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 44.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                    .background(spec.shelfTabBgColor)
                    .padding(horizontal = 18.dp, vertical = 7.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = spec.focusHaloColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                KidsOutlinedText(
                    text = title,
                    fontSize = 18.sp,
                    textColor = Color.White,
                    outlineColor = spec.headerOutlineColor,
                    outlineWidthPx = 7f
                )
                if (isLocked) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = TvAccentGold,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(
                            topStart = 0.dp,
                            topEnd = 24.dp,
                            bottomStart = 24.dp,
                            bottomEnd = 24.dp
                        )
                    )
                    .background(spec.shelfBgColor)
                    .padding(vertical = 14.dp)
            ) {
                content()
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxWidth()) {
            KidsSectionHeaderRow(
                spec = spec,
                title = title,
                icon = icon,
                isLocked = isLocked,
                modifier = Modifier.padding(horizontal = 44.dp, vertical = 4.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            content()
        }
    }
}

@Composable
private fun KidsAppGridRow(
    rowApps: List<AppItem>,
    rowIndex: Int,
    clampedAppsPerRow: Int,
    spec: KidsThemeVisualSpec,
    activeReorderPkg: String?,
    isFirstSection: Boolean,
    isReorderingActive: Boolean,
    focusRequesters: MutableMap<String, FocusRequester>,
    firstItemFocusRequester: FocusRequester,
    topBarFocusRequester: FocusRequester,
    onScrollHomeToTop: () -> Unit,
    onExitStartupPark: () -> Unit,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
    onAppFocused: (AppItem) -> Unit,
    horizontalPadding: Dp
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        rowApps.forEachIndexed { colIndex, app ->
            androidx.compose.runtime.key(app.packageName) {
                val isBeingReordered = app.packageName == activeReorderPkg
                val defaultFr = focusRequesters.getOrPut(app.packageName) { FocusRequester() }
                val isFirstAppItem = isFirstSection && rowIndex == 0 && colIndex == 0
                KidsAppTile(
                    app = app,
                    index = (rowIndex * clampedAppsPerRow) + colIndex,
                    spec = spec,
                    isHighlighted = isBeingReordered,
                    focusRequester = defaultFr,
                    modifier = Modifier
                        .weight(1f)
                        .then(if (isFirstAppItem) Modifier.focusRequester(firstItemFocusRequester) else Modifier),
                    onRequestFocusUp = if (isFirstSection && rowIndex == 0 && !isReorderingActive) {
                        {
                            onScrollHomeToTop()
                            try {
                                topBarFocusRequester.requestFocus()
                            } catch (_: Exception) {}
                        }
                    } else null,
                    onClick = { onAppClick(app) },
                    onLongClick = { onAppLongClick(app) },
                    onFocused = {
                        onExitStartupPark()
                        onAppFocused(app)
                    }
                )
            }
        }
        if (rowApps.size < clampedAppsPerRow) {
            repeat(clampedAppsPerRow - rowApps.size) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun KidsAppTile(
    app: AppItem,
    index: Int,
    spec: KidsThemeVisualSpec,
    isHighlighted: Boolean,
    focusRequester: FocusRequester,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onFocused: () -> Unit,
    onRequestFocusUp: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(spec.cardCornerDp)
    val tileBg = spec.appTileBgPalette[index % spec.appTileBgPalette.size]
    val tileBorder = spec.appTileBorderPalette[index % spec.appTileBorderPalette.size]

    TvFocusableCard(
        onClick = onClick,
        onLongClick = onLongClick,
        onFocused = onFocused,
        focusRequester = focusRequester,
        scaleUpRatio = 1.07f,
        elevation = 8.dp,
        useDefaultBorder = false,
        cardBackgroundColor = Color.Transparent,
        modifier = modifier
            .aspectRatio(1.62f)
            .onKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                if (native.action == android.view.KeyEvent.ACTION_DOWN &&
                    keyEvent.type == KeyEventType.KeyDown &&
                    keyEvent.key == Key.DirectionUp
                ) {
                    if (onRequestFocusUp != null) {
                        onRequestFocusUp()
                        true
                    } else false
                } else false
            }
    ) { isFocused ->
        val showFocus = isFocused || isHighlighted
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (showFocus) {
                        Modifier.shadow(
                            elevation = 16.dp,
                            shape = cardShape,
                            ambientColor = spec.focusHaloColor,
                            spotColor = spec.focusHaloColor
                        )
                    } else Modifier
                )
                .clip(cardShape)
                .background(tileBg)
                .border(
                    width = if (showFocus) 4.dp else spec.cardBorderWidthDp,
                    color = if (showFocus) spec.focusHaloColor else tileBorder,
                    shape = cardShape
                )
        ) {
            // 1. Preserve original portal banners, real TV banners, real bookmark artwork, and original app icons
            if (app.packageName == "com.minidownloader.portal") {
                ps.salsa.tvlauncher.ui.common.LocalizedDownloaderTileBanner(
                    label = app.label,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (app.packageName == "com.bookmark.preset_youtube.portal") {
                ps.salsa.tvlauncher.ui.common.LocalizedYouTubeTileBanner(
                    label = app.label,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (app.packageName == "ps.salsa.store.portal") {
                Image(
                    painter = painterResource(R.drawable.ic_salsa_store_banner),
                    contentDescription = app.label,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                val bannerImageBitmap = app.bannerBitmap ?: remember(app.banner) {
                    app.banner?.let { drawableToBitmapSafe(it).asImageBitmap() }
                }
                val iconImageBitmap = app.iconBitmap ?: remember(app.icon) {
                    app.icon?.let { drawableToBitmapSafe(it).asImageBitmap() }
                }

                if (bannerImageBitmap != null) {
                    // Display Android TV banner as-is
                    Image(
                        bitmap = bannerImageBitmap,
                        contentDescription = app.label,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (!app.bookmarkIconUrl.isNullOrBlank()) {
                    BookmarkTileImage(
                        iconUrl = app.bookmarkIconUrl,
                        contentDescription = app.label,
                        modifier = Modifier.fillMaxSize(),
                        iconVerticalPadding = 8.dp,
                        iconHorizontalPadding = 12.dp,
                        loadingContent = {
                            if (app.packageName == ps.salsa.tvlauncher.util.AppDisplayLocalization.PKG_TECHNOBALDY_BOOKMARK) {
                                ps.salsa.tvlauncher.ui.common.LocalizedTechnoBaldyTileBanner(
                                    label = app.label,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                KidsIconTileInner(
                                    app = app,
                                    iconImageBitmap = iconImageBitmap,
                                    spec = spec
                                )
                            }
                        },
                        errorContent = {
                            if (app.packageName == ps.salsa.tvlauncher.util.AppDisplayLocalization.PKG_TECHNOBALDY_BOOKMARK) {
                                ps.salsa.tvlauncher.ui.common.LocalizedTechnoBaldyTileBanner(
                                    label = app.label,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                KidsIconTileInner(
                                    app = app,
                                    iconImageBitmap = iconImageBitmap,
                                    spec = spec
                                )
                            }
                        }
                    )
                } else if (app.packageName == ps.salsa.tvlauncher.util.AppDisplayLocalization.PKG_TECHNOBALDY_BOOKMARK) {
                    ps.salsa.tvlauncher.ui.common.LocalizedTechnoBaldyTileBanner(
                        label = app.label,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    KidsIconTileInner(
                        app = app,
                        iconImageBitmap = iconImageBitmap,
                        spec = spec
                    )
                }
            }

            // Optional inner white frame for Unicorn pastel sticker look
            if (spec.useInnerWhiteFrame) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                        .border(1.5.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape((spec.cardCornerDp.value - 3).dp))
                )
            }

            // Soft glossy sheen at top
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = spec.glossyHighlightAlpha),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Bottom subtle comic depth bar (for Dino theme)
            if (spec.hasComicBottomShadow) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(Color.Black.copy(alpha = 0.22f))
                )
            }

            if (showFocus) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(2.dp, spec.focusBorderColor, cardShape)
                )
            }

            if (app.isLocked) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = TvAccentGold,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KidsIconTileInner(
    app: AppItem,
    iconImageBitmap: androidx.compose.ui.graphics.ImageBitmap?,
    spec: KidsThemeVisualSpec
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        if (iconImageBitmap != null) {
            Image(
                bitmap = iconImageBitmap,
                contentDescription = app.label,
                modifier = Modifier
                    .size(50.dp)
                    .padding(bottom = 4.dp),
                contentScale = ContentScale.Fit
            )
        } else if (app.bookmarkUrl != null) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = app.label,
                tint = Color.White,
                modifier = Modifier
                    .size(40.dp)
                    .padding(bottom = 4.dp)
            )
        }
        KidsOutlinedText(
            text = app.label,
            fontSize = 13.sp,
            textColor = spec.cardTextColor,
            outlineColor = spec.cardTextOutlineColor,
            outlineWidthPx = 6f,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun KidsChannelTile(
    channel: IptvChannel,
    channelNumber: Int,
    spec: KidsThemeVisualSpec,
    tileSize: Dp,
    isHighlighted: Boolean,
    focusRequester: FocusRequester,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onFocused: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onRequestFocusUp: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val idx = (channelNumber - 1).coerceAtLeast(0)
    val tileBorder = spec.channelTileBorderPalette[idx % spec.channelTileBorderPalette.size]
    val lightBorderTint = remember(tileBorder) {
        val baseColor = tileBorder.copy(alpha = 1f)
        val whiteMix = if (baseColor.luminance() > 0.45f) 0.34f else 0.44f
        androidx.compose.ui.graphics.lerp(baseColor, Color.White, whiteMix)
    }
    val tileBg = remember(lightBorderTint) {
        lightBorderTint.copy(alpha = 0.84f)
    }
    val focusedTileBg = remember(lightBorderTint) {
        lightBorderTint.copy(alpha = 0.94f)
    }
    val cardShape = RoundedCornerShape(spec.cardCornerDp)
    val logoRequest = remember(context, channel.logoUrl) {
        if (channel.logoUrl.isNotBlank()) {
            ImageRequest.Builder(context)
                .data(channel.logoUrl)
                .size(160)
                .precision(coil.size.Precision.INEXACT)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
        } else null
    }

    TvFocusableCard(
        onClick = onClick,
        onLongClick = onLongClick,
        onFocused = onFocused,
        focusRequester = focusRequester,
        scaleUpRatio = if (isHighlighted) 1.10f else 1.08f,
        elevation = 8.dp,
        cardBackgroundColor = Color.Transparent,
        useDefaultBorder = false,
        modifier = modifier
            .width(tileSize * 1.18f)
            .height(tileSize)
            .onKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                if (native.action == android.view.KeyEvent.ACTION_DOWN &&
                    keyEvent.type == KeyEventType.KeyDown
                ) {
                    if (keyEvent.key == Key.DirectionUp && !isHighlighted) {
                        if (onRequestFocusUp != null) {
                            onRequestFocusUp()
                            true
                        } else false
                    } else if (isHighlighted) {
                        when (keyEvent.key) {
                            Key.DirectionLeft -> {
                                onMoveLeft()
                                true
                            }
                            Key.DirectionRight -> {
                                onMoveRight()
                                true
                            }
                            else -> false
                        }
                    } else false
                } else false
            }
    ) { isFocused ->
        val showFocus = isFocused || isHighlighted
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (showFocus) {
                        Modifier.shadow(
                            elevation = 16.dp,
                            shape = cardShape,
                            ambientColor = spec.focusHaloColor,
                            spotColor = spec.focusHaloColor
                        )
                    } else Modifier
                )
                .clip(cardShape)
                .background(if (showFocus) focusedTileBg else tileBg)
                .border(
                    width = if (showFocus) 4.dp else spec.cardBorderWidthDp,
                    color = if (showFocus) spec.focusHaloColor else tileBorder,
                    shape = cardShape
                )
        ) {
            if (spec.useInnerWhiteFrame) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                        .border(1.5.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape((spec.cardCornerDp.value - 3).dp))
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (logoRequest != null) {
                        AsyncImage(
                            model = logoRequest,
                            contentDescription = channel.name,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        KidsOutlinedText(
                            text = channel.name,
                            fontSize = 13.sp,
                            textColor = spec.cardTextColor,
                            outlineColor = spec.cardTextOutlineColor,
                            outlineWidthPx = 6f,
                            maxLines = 2,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Bottom CH X label for Unicorn & Dino themes
                if (!spec.useCircularTopChannelBadge && !spec.useBottomPillChannelBadge) {
                    Spacer(modifier = Modifier.height(2.dp))
                    KidsOutlinedText(
                        text = "CH $channelNumber",
                        fontSize = 12.5.sp,
                        textColor = spec.cardTextColor,
                        outlineColor = spec.cardTextOutlineColor,
                        outlineWidthPx = 6f,
                        fontFamily = KidsLatinFontFamily
                    )
                }
            }

            // Space Theme: Circular bright badge on top-end
            if (spec.useCircularTopChannelBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(tileBorder)
                        .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = channelNumber.toString(),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = KidsLatinFontFamily
                    )
                }
            }

            // Garden Theme: Dark pill badge on bottom-end
            if (spec.useBottomPillChannelBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xB81E1428))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = channelNumber.toString(),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = KidsLatinFontFamily
                    )
                }
            }

            if (isHighlighted) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 3.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.88f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = TvAccentGold,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_move),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = TvAccentGold,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }
        }
    }
}
