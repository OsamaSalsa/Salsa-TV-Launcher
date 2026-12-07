package ps.salsa.tvlauncher.ui.home

import android.view.KeyEvent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ps.salsa.tvlauncher.SalsaTvApp
import ps.salsa.tvlauncher.data.economic.EconomicRepository
import ps.salsa.tvlauncher.data.football.FootballRepository
import ps.salsa.tvlauncher.data.football.MultiSportRepository
import ps.salsa.tvlauncher.data.football.SportType
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.news.NewsRepository
import ps.salsa.tvlauncher.data.news.NewsSectionType
import ps.salsa.tvlauncher.data.weather.WeatherRepository
import ps.salsa.tvlauncher.ui.economic.EconomicScreen
import ps.salsa.tvlauncher.ui.football.FootballScreen
import ps.salsa.tvlauncher.ui.news.NewsScreen
import ps.salsa.tvlauncher.ui.theme.TvAccentBlue
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.weather.WeatherScreen
import ps.salsa.tvlauncher.util.LocaleHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Slides for the "All Dashboards" rotating screensaver mode.
 * Exact order & timings:
 * 1. News: 60 seconds (1 minute — enters the next news section & fresh headlines every time it returns from Football)
 * 2. Weather: 10 seconds
 * 3. Economy: 10 seconds
 * 4. Football: 10 seconds
 * Then repeats continuously from News with the next news section.
 */
internal enum class DashboardScreensaverSlide(val durationMs: Long) {
    NEWS(60_000L),
    WEATHER(10_000L),
    ECONOMIC(10_000L),
    SPORTS(10_000L)
}

internal const val NEWS_VOICE_CYCLE_STORY_TARGET = 6

internal fun shouldWaitForNewsVoiceCycle(
    isCycleMode: Boolean,
    activeSlide: DashboardScreensaverSlide,
    isVoiceEnabled: Boolean,
    cycleStoriesCompleted: Boolean
): Boolean {
    return isCycleMode &&
        activeSlide == DashboardScreensaverSlide.NEWS &&
        isVoiceEnabled &&
        !cycleStoriesCompleted
}

internal object DashboardScreensaverCycleTracker {
    @Volatile
    var persistentNewsCycleCount: Int = 0
        private set

    @Volatile
    var persistentSportCycleCount: Int = 0
        private set

    fun resolveNewsSectionForCycle(cycleCount: Int): NewsSectionType {
        val sections = NewsSectionType.entries
        val safeCycle = ((cycleCount % sections.size) + sections.size) % sections.size
        return sections[safeCycle]
    }

    fun resolveStoryOffsetForCycle(cycleCount: Int): Int {
        val sections = NewsSectionType.entries
        return ((cycleCount.coerceAtLeast(0)) / sections.size) * 2
    }

    fun resolveSportForCycle(cycleCount: Int): SportType {
        val sports = SportType.entries
        val safeCycle = ((cycleCount % sports.size) + sports.size) % sports.size
        return sports[safeCycle]
    }

    fun advanceNextNewsCycle(): Int {
        persistentNewsCycleCount += 1
        return persistentNewsCycleCount
    }

    fun advanceNextSportCycle(): Int {
        persistentSportCycleCount += 1
        return persistentSportCycleCount
    }

    fun resetForTest() {
        persistentNewsCycleCount = 0
        persistentSportCycleCount = 0
    }
}

@Composable
internal fun DashboardScreensaver(
    screensaverMode: String,
    is24hFormat: Boolean,
    focusRequester: FocusRequester,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        (context.applicationContext as? SalsaTvApp)?.preferences ?: LauncherPreferences(context)
    }
    val initialLang = remember { prefs.getCachedLanguage() }
    val appLanguage by prefs.languageFlow.collectAsStateWithLifecycle(initialValue = initialLang)
    val effectiveLang = remember(appLanguage) {
        LocaleHelper.getEffectiveLanguage(appLanguage)
    }

    val isCycleMode = screensaverMode == "all_dashboards_cycle"
    val cycleSlides = remember { DashboardScreensaverSlide.entries }
    var currentSlideIndex by remember(screensaverMode) { mutableIntStateOf(0) }
    var newsCycleCount by remember(screensaverMode) {
        mutableIntStateOf(
            if (screensaverMode == "all_dashboards_cycle") DashboardScreensaverCycleTracker.persistentNewsCycleCount
            else 0
        )
    }
    var sportCycleCount by remember(screensaverMode) {
        mutableIntStateOf(
            if (screensaverMode == "all_dashboards_cycle") DashboardScreensaverCycleTracker.persistentSportCycleCount
            else 0
        )
    }
    var newsCycleStoriesDone by remember(screensaverMode, currentSlideIndex, newsCycleCount) {
        mutableStateOf(false)
    }
    val isVoiceReaderEnabled by prefs.newsVoiceEnabledFlow.collectAsStateWithLifecycle(initialValue = false)
    val dashboardSoundMode by prefs.dashboardSoundModeFlow.collectAsStateWithLifecycle(initialValue = "off")
    val dashboardCustomSoundUri by prefs.dashboardCustomSoundUriFlow.collectAsStateWithLifecycle(initialValue = "")
    val dashboardSoundVolume by prefs.dashboardSoundVolumeFlow.collectAsStateWithLifecycle(initialValue = 25)

    val latestVoiceEnabled by rememberUpdatedState(isVoiceReaderEnabled)
    val latestNewsCycleStoriesDone by rememberUpdatedState(newsCycleStoriesDone)

    var slideProgress by remember(screensaverMode) { mutableFloatStateOf(0f) }
    val mountedAtMs = remember { System.currentTimeMillis() }

    val activeSlide = remember(screensaverMode, currentSlideIndex) {
        when (screensaverMode) {
            "weather_dashboard" -> DashboardScreensaverSlide.WEATHER
            "news_dashboard" -> DashboardScreensaverSlide.NEWS
            "economic_dashboard" -> DashboardScreensaverSlide.ECONOMIC
            "sports_dashboard", "football_dashboard" -> DashboardScreensaverSlide.SPORTS
            else -> cycleSlides[currentSlideIndex % cycleSlides.size]
        }
    }

    // Continuous background music (shared with Photo Slideshow & Broadcast Text) with auto voice ducking
    ScreensaverAmbientAudioEffect(
        musicMode = dashboardSoundMode,
        customMusicUri = dashboardCustomSoundUri,
        volumePercent = dashboardSoundVolume,
        duckDuringSpeech = true
    )

    val cycleNewsSection = remember(newsCycleCount) {
        DashboardScreensaverCycleTracker.resolveNewsSectionForCycle(newsCycleCount)
    }
    val cycleNewsStoryOffset = remember(newsCycleCount) {
        DashboardScreensaverCycleTracker.resolveStoryOffsetForCycle(newsCycleCount)
    }
    val cycleSport = remember(sportCycleCount) {
        DashboardScreensaverCycleTracker.resolveSportForCycle(sportCycleCount)
    }

    // Pre-warm all dashboard repositories in cycle mode so transitions appear immediately
    LaunchedEffect(isCycleMode, effectiveLang) {
        if (!isCycleMode) return@LaunchedEffect
        launch(Dispatchers.IO) {
            NewsRepository.ensureInitialized(context, effectiveLang, forceRefresh = false)
        }
        launch(Dispatchers.IO) {
            WeatherRepository.ensureInitialized(context, effectiveLang)
        }
        launch(Dispatchers.IO) {
            EconomicRepository.ensureInitialized(context)
        }
        launch(Dispatchers.IO) {
            val leagues = try {
                prefs.footballLeaguesFlow.first()
            } catch (_: Exception) {
                listOf("premier_league", "la_liga", "serie_a", "champions_league")
            }
            val activeLeague = leagues.firstOrNull() ?: "premier_league"
            FootballRepository.ensureInitialized(
                context = context,
                appLanguage = effectiveLang,
                activeLeagueId = activeLeague,
                selectedLeagueIds = leagues,
                forceRefresh = false
            )
        }
    }

    // Pre-warm the next non-football sport page ahead of the Sports slide in cycle mode
    LaunchedEffect(isCycleMode, effectiveLang, cycleSport) {
        if (!isCycleMode || cycleSport == SportType.FOOTBALL) return@LaunchedEffect
        launch(Dispatchers.IO) {
            MultiSportRepository.ensureSportLoaded(
                sport = cycleSport,
                competitionId = 0,
                appLanguage = effectiveLang,
                forceRefresh = false
            )
        }
    }

    // Auto-cycle timer: News (60s / 1 min, holding until all 6 stories finish if Voice Reader is on) -> Weather (10s) -> Economy (10s) -> Sports (10s) -> repeat
    LaunchedEffect(isCycleMode, currentSlideIndex) {
        if (!isCycleMode) return@LaunchedEffect
        val slide = cycleSlides[currentSlideIndex % cycleSlides.size]
        val durationMs = slide.durationMs
        val stepMs = 100L
        var elapsed = 0L
        slideProgress = 0f
        while (elapsed < durationMs) {
            delay(stepMs)
            elapsed += stepMs
            slideProgress = (elapsed.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        }
        if (slide == DashboardScreensaverSlide.NEWS) {
            var extraWaitMs = 0L
            val maxExtraWaitMs = 240_000L
            while (
                shouldWaitForNewsVoiceCycle(
                    isCycleMode = true,
                    activeSlide = slide,
                    isVoiceEnabled = latestVoiceEnabled,
                    cycleStoriesCompleted = latestNewsCycleStoriesDone
                ) &&
                extraWaitMs < maxExtraWaitMs
            ) {
                delay(stepMs)
                extraWaitMs += stepMs
            }
            // Also ensure any trailing utterance finishes cleanly
            var trailingWaitMs = 0L
            while (latestVoiceEnabled && ps.salsa.tvlauncher.ui.news.NewsVoicePlaybackTracker.isSpeakingFlow.value && trailingWaitMs < 35_000L) {
                delay(stepMs)
                trailingWaitMs += stepMs
            }
        }
        if (slide == DashboardScreensaverSlide.SPORTS) {
            sportCycleCount = DashboardScreensaverCycleTracker.advanceNextSportCycle()
        }
        val nextSlideIndex = (currentSlideIndex + 1) % cycleSlides.size
        if (nextSlideIndex == 0) {
            newsCycleCount = DashboardScreensaverCycleTracker.advanceNextNewsCycle()
        }
        currentSlideIndex = nextSlideIndex
    }

    // Keep focus on the screensaver overlay so internal dashboard buttons never stay highlighted
    LaunchedEffect(activeSlide) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {}
        delay(180L)
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screensaver_root")
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    val keyCode = keyEvent.nativeKeyEvent.keyCode
                    val isBack = keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_ESCAPE
                    val elapsedSinceMount = System.currentTimeMillis() - mountedAtMs
                    if (isBack || elapsedSinceMount > 250L) {
                        onDismiss()
                        return@onPreviewKeyEvent true
                    }
                }
                false
            }
    ) {
        Crossfade(
            targetState = activeSlide,
            animationSpec = tween(durationMillis = 650),
            label = "dashboard_screensaver_crossfade"
        ) { slide ->
            when (slide) {
                DashboardScreensaverSlide.NEWS -> {
                    androidx.compose.runtime.key(cycleNewsSection, newsCycleCount, isCycleMode) {
                        NewsScreen(
                            is24hFormat = is24hFormat,
                            appLanguage = appLanguage,
                            onBackToHome = onDismiss,
                            // Standalone News auto-advances across sections every time a section completes.
                            // All-Dashboards stays in the designated section for the full 1-minute slot
                            // (or until all 6 stories finish reading when Voice News Reader is ON).
                            autoAdvanceSections = !isCycleMode,
                            initialSection = if (isCycleMode) cycleNewsSection else NewsSectionType.TOP_STORIES,
                            initialStoryIndex = if (isCycleMode) cycleNewsStoryOffset else 0,
                            cycleRefreshNonce = if (isCycleMode) newsCycleCount else 0,
                            isScreensaverMode = true,
                            holdAfterCycleStoriesWhenVoiceOn = isCycleMode,
                            onCycleStoriesCompleted = {
                                newsCycleStoriesDone = true
                            }
                        )
                    }
                }
                DashboardScreensaverSlide.WEATHER -> {
                    WeatherScreen(
                        is24hFormat = is24hFormat,
                        appLanguage = appLanguage,
                        isScreensaverMode = true,
                        onBackToHome = onDismiss
                    )
                }
                DashboardScreensaverSlide.ECONOMIC -> {
                    EconomicScreen(
                        is24hFormat = is24hFormat,
                        appLanguage = appLanguage,
                        onBackToHome = onDismiss
                    )
                }
                DashboardScreensaverSlide.SPORTS -> {
                    androidx.compose.runtime.key(cycleSport, sportCycleCount, isCycleMode) {
                        FootballScreen(
                            is24hFormat = is24hFormat,
                            appLanguage = appLanguage,
                            initialSport = if (isCycleMode) cycleSport else SportType.FOOTBALL,
                            isScreensaverMode = true,
                            onBackToHome = onDismiss
                        )
                    }
                }
            }
        }

        // Subtle bottom hairline progress indicator in auto-cycle mode (zero overlap with content)
        if (isCycleMode) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(3.dp)
            ) {
                val trackColor = Color.White.copy(alpha = 0.12f)
                drawRect(color = trackColor, size = size)
                val fillW = (size.width * slideProgress).coerceIn(0f, size.width)
                if (fillW > 0f) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                TvAccentGold.copy(alpha = 0.78f),
                                TvAccentBlue.copy(alpha = 0.85f)
                            ),
                            startX = 0f,
                            endX = fillW
                        ),
                        topLeft = Offset.Zero,
                        size = Size(fillW, size.height)
                    )
                }
            }
        }

        // Transparent input-capture layer so any click/tap or remote key dismisses cleanly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(focusRequester)
                .focusable()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        if (System.currentTimeMillis() - mountedAtMs > 300L) {
                            onDismiss()
                        }
                    }
                )
        )
    }
}
