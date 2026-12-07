package ps.salsa.tvlauncher.ui.weather

import android.Manifest
import android.app.Application
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.weather.WeatherConditionType
import ps.salsa.tvlauncher.data.weather.WeatherLocalizedStrings
import ps.salsa.tvlauncher.data.weather.WeatherRepository
import ps.salsa.tvlauncher.ui.theme.CairoFontFamily
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentGoldRadiant
import ps.salsa.tvlauncher.util.LocaleHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Volatile
private var hasRequestedWeatherGpsThisSession = false

@Composable
fun WeatherScreen(
    is24hFormat: Boolean = true,
    appLanguage: String = "en",
    isScreensaverMode: Boolean = false,
    onBackToHome: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val weatherViewModel: WeatherViewModel = viewModel(
        factory = remember(application) { WeatherViewModelFactory(application) }
    )
    val uiState by weatherViewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = !uiState.showCitySettings) {
        onBackToHome()
    }

    val prefs = remember { LauncherPreferences(context) }
    val initialLang = remember { prefs.getCachedLanguage() }
    val savedLang by prefs.languageFlow.collectAsStateWithLifecycle(initialValue = initialLang)
    val resolvedLang = remember(savedLang, appLanguage) {
        if (savedLang != "system") savedLang else appLanguage
    }
    val effectiveLang = remember(resolvedLang) {
        LocaleHelper.getEffectiveLanguage(resolvedLang)
    }
    val isRtl = remember(resolvedLang) {
        LocaleHelper.isRtlLanguage(resolvedLang)
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        weatherViewModel.enableAutoLocation()
    }

    fun selectAutoLocationWithPermission() {
        if (WeatherRepository.hasLocationPermission(context)) {
            weatherViewModel.enableAutoLocation()
        } else {
            hasRequestedWeatherGpsThisSession = true
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(effectiveLang) {
        weatherViewModel.setLanguage(effectiveLang)
        val isManual = WeatherRepository.isManualCityEnabled(context)
        val gpsWanted = WeatherRepository.isGpsPreferenceEnabled(context)
        if (!isManual && gpsWanted && !WeatherRepository.hasLocationPermission(context) && !hasRequestedWeatherGpsThisSession) {
            hasRequestedWeatherGpsThisSession = true
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            weatherViewModel.ensureInitialized(effectiveLang)
        }
    }

    val weather = uiState.weather
    val strings = remember(effectiveLang) {
        WeatherRepository.getLocalizedStrings(effectiveLang)
    }
    val displayCityName = remember(weather.cityName, weather.rawEnglishCity, effectiveLang) {
        WeatherRepository.getDisplayCityName(weather, effectiveLang)
    }
    val localizedSummary = remember(weather, uiState.isFahrenheit, effectiveLang) {
        WeatherRepository.getWeatherSummary(weather, uiState.isFahrenheit, effectiveLang)
    }
    val localizedAlert = remember(weather, effectiveLang) {
        WeatherRepository.getWeatherAlert(weather, effectiveLang)
    }
    val isArabicFont = remember(effectiveLang) {
        LocaleHelper.isArabicOrRtlLanguage(effectiveLang)
    }
    val textFont = if (isArabicFont) CairoFontFamily else FontFamily.Default
    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    var currentTimeString by remember { mutableStateOf("") }
    LaunchedEffect(is24hFormat, weather.timezoneId, weather.utcOffsetSeconds) {
        val pattern = if (is24hFormat) "HH:mm" else "hh:mm"
        val cityTimeZone = WeatherRepository.resolveCityTimeZone(
            timezoneId = weather.timezoneId,
            utcOffsetSeconds = weather.utcOffsetSeconds
        )
        val timeFormat = SimpleDateFormat(pattern, Locale.US).apply {
            timeZone = cityTimeZone
        }
        while (true) {
            val now = Calendar.getInstance(cityTimeZone)
            val rawTime = timeFormat.format(now.time)
            currentTimeString = rawTime.map { ch ->
                val digit = Character.getNumericValue(ch)
                if (digit in 0..9 && ch !in '0'..'9') digit.toString()[0] else ch
            }.joinToString("")
            delay(1000L)
        }
    }

    // 3-Stage progressive vertical reveal:
    // Stage 0 (Entry): Top area where Section 2 normally sits shows only the live sky background;
    //                  below it (at the bottom of the screen) only Section 2 appears.
    // Stage 1 (1st scroll down): Section 2 rises upward and Section 3 (5-Day Forecast) appears below it.
    // Stage 2 (2nd scroll down): Section 2 & 3 rise to the top and Section 4 (Extended Details) appears,
    //                            making the screen identical to the full 4-section layout.
    var weatherScrollStage by remember { mutableIntStateOf(0) }
    var activeFocusBand by remember { mutableIntStateOf(1) }
    val coroutineScope = rememberCoroutineScope()

    val cityFocusRequester = remember { FocusRequester() }
    val section2FocusRequester = remember { FocusRequester() }
    val section3FocusRequester = remember { FocusRequester() }
    val section4FocusRequester = remember { FocusRequester() }

    LaunchedEffect(uiState.showCitySettings) {
        if (!uiState.showCitySettings) {
            delay(90L)
            try {
                cityFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    val effectiveSkyIsDay = when (weather.conditionType) {
        WeatherConditionType.CLEAR_DAY,
        WeatherConditionType.PARTLY_CLOUDY_DAY -> true
        WeatherConditionType.CLEAR_NIGHT,
        WeatherConditionType.PARTLY_CLOUDY_NIGHT -> false
        else -> weather.isDay
    }

    val showSummaryInHeader = !uiState.isInitialSkeleton && !(weather.hasError && !weather.hasLoadedData)
    val isContentReady = !uiState.isInitialSkeleton && !(weather.hasError && !weather.hasLoadedData)

    LaunchedEffect(isScreensaverMode, isContentReady) {
        if (isScreensaverMode && isContentReady) {
            weatherScrollStage = 0
            delay(4500L)
            weatherScrollStage = 1
            delay(4500L)
            weatherScrollStage = 2
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalWeatherAtmosphereIsDay provides effectiveSkyIsDay
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isContentReady, uiState.showCitySettings) {
                    if (!isContentReady || uiState.showCitySettings) return@pointerInput
                    var accumulatedDragY = 0f
                    val stepThresholdPx = 56f
                    detectVerticalDragGestures(
                        onDragStart = { accumulatedDragY = 0f },
                        onVerticalDrag = { change, dragAmount ->
                            accumulatedDragY += dragAmount
                            if (accumulatedDragY <= -stepThresholdPx) {
                                // Swipe up -> scroll down (advance stage 0 -> 1 -> 2)
                                if (weatherScrollStage < 2) {
                                    weatherScrollStage += 1
                                }
                                accumulatedDragY = 0f
                                change.consume()
                            } else if (accumulatedDragY >= stepThresholdPx) {
                                // Swipe down -> scroll up (reverse stage 2 -> 1 -> 0)
                                if (weatherScrollStage > 0) {
                                    weatherScrollStage -= 1
                                }
                                accumulatedDragY = 0f
                                change.consume()
                            }
                        }
                    )
                }
                .onPreviewKeyEvent { event ->
                    if (!uiState.showCitySettings && isContentReady && event.type == KeyEventType.KeyDown) {
                        when (event.key) {
                            Key.DirectionDown -> {
                                when (weatherScrollStage) {
                                    0 -> {
                                        weatherScrollStage = 1
                                        val targetRequester = if (activeFocusBand <= 1) {
                                            section2FocusRequester
                                        } else {
                                            section3FocusRequester
                                        }
                                        coroutineScope.launch {
                                            delay(35L)
                                            try {
                                                targetRequester.requestFocus()
                                            } catch (_: Exception) {}
                                        }
                                        true
                                    }
                                    1 -> {
                                        weatherScrollStage = 2
                                        val targetRequester = when {
                                            activeFocusBand <= 1 -> section2FocusRequester
                                            activeFocusBand == 2 -> section3FocusRequester
                                            else -> section4FocusRequester
                                        }
                                        coroutineScope.launch {
                                            delay(35L)
                                            try {
                                                targetRequester.requestFocus()
                                            } catch (_: Exception) {}
                                        }
                                        true
                                    }
                                    else -> false
                                }
                            }
                            Key.DirectionUp -> {
                                when {
                                    activeFocusBand == 1 && weatherScrollStage > 0 -> {
                                        weatherScrollStage = (weatherScrollStage - 1).coerceAtLeast(0)
                                        true
                                    }
                                    activeFocusBand == 2 && weatherScrollStage == 1 -> {
                                        weatherScrollStage = 0
                                        coroutineScope.launch {
                                            delay(25L)
                                            try {
                                                cityFocusRequester.requestFocus()
                                            } catch (_: Exception) {}
                                        }
                                        true
                                    }
                                    else -> false
                                }
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                }
                .onKeyEvent { event ->
                    if (!uiState.showCitySettings && event.type == KeyEventType.KeyDown) {
                        when (event.key) {
                            Key.Back, Key.Escape -> {
                                onBackToHome()
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                }
                .testTag("weather_screen_root")
        ) {
            val selectedForecastDay = if (uiState.selectedDayIndex > 0) {
                weather.dailyForecasts.getOrNull(uiState.selectedDayIndex)
            } else {
                null
            }
            val activeSkyCondition = selectedForecastDay?.condition ?: weather.conditionType
            val activeWeatherCode = if (selectedForecastDay != null) -1 else weather.weatherCode
            val activeRainChancePercent = selectedForecastDay?.precipProbability ?: weather.rainChancePercent

            // Apple Weather–style live animated sky background (day/night + weather conditions + dynamic rain/snow intensity)
            WeatherDynamicBackground(
                condition = activeSkyCondition,
                isDay = effectiveSkyIsDay,
                sunProgress = weather.sunProgress,
                weatherCode = activeWeatherCode,
                rainChancePercent = activeRainChancePercent,
                windSpeedKmh = weather.windSpeedKmh,
                isLowEndDevice = uiState.isLowEndDevice
            )

            // Progressive 3-Stage Weather Dashboard
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                val isPortraitMobile = maxWidth < 600.dp
                val isTightHeight = maxHeight < 500.dp

                if (!isPortraitMobile) {
                    val bodyGap = if (isTightHeight) 6.dp else 8.dp
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                horizontal = 24.dp,
                                vertical = if (isTightHeight) 8.dp else 10.dp
                            ),
                        verticalArrangement = Arrangement.spacedBy(bodyGap)
                    ) {
                        // 1. UNIFIED HEADER BAR (Section 1: Top Menu — always visible at the top)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { if (it.hasFocus) activeFocusBand = 1 }
                        ) {
                            WeatherHeaderBar(
                                cityName = displayCityName,
                                summaryText = localizedSummary,
                                showSummaryPill = showSummaryInHeader,
                                isOffline = weather.isOffline,
                                lastUpdatedTime = weather.lastUpdatedTime,
                                isLoading = weather.isLoading,
                                isFahrenheit = uiState.isFahrenheit,
                                currentTimeString = currentTimeString,
                                strings = strings,
                                textFont = textFont,
                                isLowEndDevice = uiState.isLowEndDevice,
                                cityFocusRequester = cityFocusRequester,
                                onBackToHome = onBackToHome,
                                onOpenCitySettings = { weatherViewModel.openCitySettings() },
                                onManualRefresh = { weatherViewModel.manualRefresh() },
                                onToggleUnit = { weatherViewModel.toggleTemperatureUnit() }
                            )
                        }

                        // CONDITIONAL SEVERE ALERT BANNER (only shown when active)
                        if (showSummaryInHeader && localizedAlert != null) {
                            WeatherCompactAlertBanner(
                                alert = localizedAlert,
                                textFont = textFont
                            )
                        }

                        // 2-4. PROGRESSIVE STAGE BODY (Stage 0: Sky + Section 2 at bottom | Stage 1: + Section 3 | Stage 2: + Section 4)
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clipToBounds()
                        ) {
                            when {
                                uiState.isInitialSkeleton -> {
                                    WeatherLoadingSkeleton(
                                        isLowEndDevice = uiState.isLowEndDevice,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                weather.hasError && !weather.hasLoadedData -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        WeatherErrorCard(
                                            message = weather.errorMessage ?: strings.errorTitle,
                                            strings = strings,
                                            textFont = textFont,
                                            isLowEndDevice = uiState.isLowEndDevice,
                                            onRetry = { weatherViewModel.manualRefresh() },
                                            modifier = Modifier.widthIn(max = 560.dp)
                                        )
                                    }
                                }
                                else -> {
                                    val usableBodyH = (maxHeight - bodyGap * 2).coerceAtLeast(160.dp)
                                    val band2H = usableBodyH * 0.51f
                                    val band3H = usableBodyH * 0.265f
                                    val band4H = usableBodyH * 0.225f

                                    val targetTopSkyGap = when (weatherScrollStage) {
                                        0 -> band3H + band4H + bodyGap * 2
                                        1 -> band4H + bodyGap
                                        else -> 0.dp
                                    }
                                    val animatedTopSkyGap by animateDpAsState(
                                        targetValue = targetTopSkyGap,
                                        animationSpec = tween(
                                            durationMillis = if (uiState.isLowEndDevice) 180 else 380,
                                            easing = FastOutSlowInEasing
                                        ),
                                        label = "weather_top_sky_gap"
                                    )
                                    val band3Alpha by animateFloatAsState(
                                        targetValue = if (weatherScrollStage >= 1) 1f else 0f,
                                        animationSpec = tween(durationMillis = if (uiState.isLowEndDevice) 140 else 320),
                                        label = "weather_band3_alpha"
                                    )
                                    val band4Alpha by animateFloatAsState(
                                        targetValue = if (weatherScrollStage >= 2) 1f else 0f,
                                        animationSpec = tween(durationMillis = if (uiState.isLowEndDevice) 140 else 320),
                                        label = "weather_band4_alpha"
                                    )

                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .offset(y = animatedTopSkyGap),
                                        verticalArrangement = Arrangement.spacedBy(bodyGap)
                                    ) {
                                        // SECTION 2 (BAND A): Main Temp Gauge | 24h Temp & Rain Chart | 2x2 Core Metrics
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(0.51f)
                                                .onFocusChanged { if (it.hasFocus) activeFocusBand = 2 },
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            WeatherMainGaugeCard(
                                                weather = weather,
                                                isFahrenheit = uiState.isFahrenheit,
                                                effectiveLang = effectiveLang,
                                                strings = strings,
                                                textFont = textFont,
                                                isLowEndDevice = uiState.isLowEndDevice,
                                                onRefreshClick = { weatherViewModel.manualRefresh() },
                                                focusRequester = section2FocusRequester,
                                                modifier = Modifier
                                                    .weight(0.24f)
                                                    .fillMaxHeight()
                                            )

                                            WeatherHourlyChartCard(
                                                title = uiState.activeChartTitle(strings, effectiveLang),
                                                points = uiState.activeChartPoints,
                                                highIndex = uiState.activeChartHighIndex,
                                                lowIndex = uiState.activeChartLowIndex,
                                                isFahrenheit = uiState.isFahrenheit,
                                                effectiveLang = effectiveLang,
                                                strings = strings,
                                                textFont = textFont,
                                                isLowEndDevice = uiState.isLowEndDevice,
                                                is24hFormat = is24hFormat,
                                                modifier = Modifier
                                                    .weight(0.42f)
                                                    .fillMaxHeight()
                                            )

                                            WeatherSideMetricsColumn(
                                                weather = weather,
                                                isFahrenheit = uiState.isFahrenheit,
                                                effectiveLang = effectiveLang,
                                                strings = strings,
                                                textFont = textFont,
                                                isLowEndDevice = uiState.isLowEndDevice,
                                                modifier = Modifier
                                                    .weight(0.34f)
                                                    .fillMaxHeight()
                                            )
                                        }

                                        // SECTION 3 (BAND B): 5-Day Interactive Forecast Row (revealed at Stage >= 1)
                                        WeatherFiveDayRow(
                                            dailyForecasts = weather.dailyForecasts,
                                            selectedDayIndex = uiState.selectedDayIndex,
                                            isFahrenheit = uiState.isFahrenheit,
                                            effectiveLang = effectiveLang,
                                            strings = strings,
                                            textFont = textFont,
                                            isLowEndDevice = uiState.isLowEndDevice,
                                            onSelectDay = { dayIdx -> weatherViewModel.selectDay(dayIdx) },
                                            firstDayFocusRequester = section3FocusRequester,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(0.265f)
                                                .graphicsLayer { alpha = band3Alpha }
                                                .focusProperties { canFocus = weatherScrollStage >= 1 }
                                                .onFocusChanged { if (it.hasFocus) activeFocusBand = 3 }
                                        )

                                        // SECTION 4 (BAND C): Extended Atmospheric Details (revealed at Stage >= 2)
                                        WeatherExtendedDetailsRow(
                                            weather = weather,
                                            selectedDayIndex = uiState.selectedDayIndex,
                                            isFahrenheit = uiState.isFahrenheit,
                                            effectiveLang = effectiveLang,
                                            strings = strings,
                                            textFont = textFont,
                                            isLowEndDevice = uiState.isLowEndDevice,
                                            firstCardFocusRequester = section4FocusRequester,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(0.225f)
                                                .graphicsLayer { alpha = band4Alpha }
                                                .focusProperties { canFocus = weatherScrollStage >= 2 }
                                                .onFocusChanged { if (it.hasFocus) activeFocusBand = 4 }
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Compact Portrait Phone Adaptive Layout with the same 3-Stage progressive reveal
                    val portraitScrollMod = if (maxHeight < 660.dp && weatherScrollStage == 2) {
                        Modifier.verticalScroll(rememberScrollState())
                    } else {
                        Modifier
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(portraitScrollMod)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { if (it.hasFocus) activeFocusBand = 1 }
                        ) {
                            WeatherPortraitHeaderBar(
                                cityName = displayCityName,
                                lastUpdatedTime = weather.lastUpdatedTime,
                                isLoading = weather.isLoading,
                                isFahrenheit = uiState.isFahrenheit,
                                currentTimeString = currentTimeString,
                                strings = strings,
                                textFont = textFont,
                                isLowEndDevice = uiState.isLowEndDevice,
                                cityFocusRequester = cityFocusRequester,
                                onBackToHome = onBackToHome,
                                onOpenCitySettings = { weatherViewModel.openCitySettings() },
                                onManualRefresh = { weatherViewModel.manualRefresh() },
                                onToggleUnit = { weatherViewModel.toggleTemperatureUnit() }
                            )
                        }

                        if (showSummaryInHeader) {
                            WeatherSummaryAndAlertSection(
                                summaryText = localizedSummary,
                                alert = localizedAlert,
                                isOffline = weather.isOffline,
                                strings = strings,
                                textFont = textFont
                            )
                        }

                        when {
                            uiState.isInitialSkeleton -> {
                                WeatherLoadingSkeleton(
                                    isLowEndDevice = uiState.isLowEndDevice,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                )
                            }
                            weather.hasError && !weather.hasLoadedData -> {
                                WeatherErrorCard(
                                    message = weather.errorMessage ?: strings.errorTitle,
                                    strings = strings,
                                    textFont = textFont,
                                    isLowEndDevice = uiState.isLowEndDevice,
                                    onRetry = { weatherViewModel.manualRefresh() }
                                )
                            }
                            else -> {
                                val targetPortraitSkySpacer = when (weatherScrollStage) {
                                    0 -> 284.dp
                                    1 -> 176.dp
                                    else -> 0.dp
                                }
                                val animatedPortraitSkySpacer by animateDpAsState(
                                    targetValue = targetPortraitSkySpacer,
                                    animationSpec = tween(
                                        durationMillis = if (uiState.isLowEndDevice) 180 else 360,
                                        easing = FastOutSlowInEasing
                                    ),
                                    label = "portrait_weather_sky_spacer"
                                )
                                if (animatedPortraitSkySpacer > 0.dp) {
                                    Spacer(modifier = Modifier.height(animatedPortraitSkySpacer))
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(210.dp)
                                        .onFocusChanged { if (it.hasFocus) activeFocusBand = 2 },
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    WeatherMainGaugeCard(
                                        weather = weather,
                                        isFahrenheit = uiState.isFahrenheit,
                                        effectiveLang = effectiveLang,
                                        strings = strings,
                                        textFont = textFont,
                                        isLowEndDevice = uiState.isLowEndDevice,
                                        onRefreshClick = { weatherViewModel.manualRefresh() },
                                        focusRequester = section2FocusRequester,
                                        modifier = Modifier
                                            .weight(0.46f)
                                            .fillMaxHeight()
                                    )
                                    WeatherSideMetricsColumn(
                                        weather = weather,
                                        isFahrenheit = uiState.isFahrenheit,
                                        effectiveLang = effectiveLang,
                                        strings = strings,
                                        textFont = textFont,
                                        isLowEndDevice = uiState.isLowEndDevice,
                                        modifier = Modifier
                                            .weight(0.54f)
                                            .fillMaxHeight()
                                    )
                                }

                                WeatherHourlyChartCard(
                                    title = uiState.activeChartTitle(strings, effectiveLang),
                                    points = uiState.activeChartPoints,
                                    highIndex = uiState.activeChartHighIndex,
                                    lowIndex = uiState.activeChartLowIndex,
                                    isFahrenheit = uiState.isFahrenheit,
                                    effectiveLang = effectiveLang,
                                    strings = strings,
                                    textFont = textFont,
                                    isLowEndDevice = uiState.isLowEndDevice,
                                    is24hFormat = is24hFormat,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(176.dp)
                                        .onFocusChanged { if (it.hasFocus) activeFocusBand = 2 }
                                )

                                AnimatedVisibility(visible = weatherScrollStage >= 1) {
                                    WeatherFiveDayRow(
                                        dailyForecasts = weather.dailyForecasts,
                                        selectedDayIndex = uiState.selectedDayIndex,
                                        isFahrenheit = uiState.isFahrenheit,
                                        effectiveLang = effectiveLang,
                                        strings = strings,
                                        textFont = textFont,
                                        isLowEndDevice = uiState.isLowEndDevice,
                                        onSelectDay = { dayIdx -> weatherViewModel.selectDay(dayIdx) },
                                        firstDayFocusRequester = section3FocusRequester,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(108.dp)
                                            .onFocusChanged { if (it.hasFocus) activeFocusBand = 3 }
                                    )
                                }

                                AnimatedVisibility(visible = weatherScrollStage >= 2) {
                                    WeatherExtendedDetailsRow(
                                        weather = weather,
                                        selectedDayIndex = uiState.selectedDayIndex,
                                        isFahrenheit = uiState.isFahrenheit,
                                        effectiveLang = effectiveLang,
                                        strings = strings,
                                        textFont = textFont,
                                        isLowEndDevice = uiState.isLowEndDevice,
                                        twoByTwo = true,
                                        firstCardFocusRequester = section4FocusRequester,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(176.dp)
                                            .onFocusChanged { if (it.hasFocus) activeFocusBand = 4 }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // =================================================================
            // CITY SEARCH & GPS SETTINGS MODAL OVERLAY
            // =================================================================
            AnimatedVisibility(
                visible = uiState.showCitySettings,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(150))
            ) {
                WeatherCitySettingsDialog(
                    currentCityName = displayCityName,
                    currentRawCityName = weather.rawEnglishCity,
                    locationSource = weather.locationSource,
                    isGpsEnabled = uiState.isGpsEnabled,
                    isLowEndDevice = uiState.isLowEndDevice,
                    effectiveLang = effectiveLang,
                    strings = strings,
                    textFont = textFont,
                    onToggleGps = { enabled ->
                        if (enabled && !WeatherRepository.hasLocationPermission(context)) {
                            weatherViewModel.setGpsEnabled(true)
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        } else {
                            weatherViewModel.setGpsEnabled(enabled)
                        }
                    },
                    onSelectAutoLocation = { selectAutoLocationWithPermission() },
                    onSelectManualCity = { candidate ->
                        weatherViewModel.selectManualCity(candidate)
                    },
                    onDismiss = { weatherViewModel.closeCitySettings() }
                )
            }
        }
    }
}

@Composable
private fun WeatherHeaderBar(
    cityName: String,
    summaryText: String,
    showSummaryPill: Boolean,
    isOffline: Boolean,
    lastUpdatedTime: String,
    isLoading: Boolean,
    isFahrenheit: Boolean,
    currentTimeString: String,
    strings: WeatherLocalizedStrings,
    textFont: FontFamily,
    isLowEndDevice: Boolean,
    cityFocusRequester: FocusRequester,
    onBackToHome: () -> Unit,
    onOpenCitySettings: () -> Unit,
    onManualRefresh: () -> Unit,
    onToggleUnit: () -> Unit
) {
    val isLifecycleStarted = ps.salsa.tvlauncher.ui.common.rememberIsLifecycleStarted()
    val spinDegState = if (isLoading && !isLowEndDevice && isLifecycleStarted) {
        val infinite = rememberInfiniteTransition(label = "header_refresh_spin")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "header_refresh_deg"
        )
    } else {
        null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Start: Back + City Selector Pill
        WeatherFocusableGlassCard(
            modifier = Modifier
                .size(48.dp)
                .testTag("weather_back_btn"),
            cornerRadius = 24.dp,
            isLowEndDevice = isLowEndDevice,
            onClick = onBackToHome
        ) { isFocused ->
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.closeLabel,
                    tint = if (isFocused) TvAccentGoldRadiant else Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        WeatherFocusableGlassCard(
            modifier = Modifier
                .height(48.dp)
                .widthIn(max = 220.dp)
                .testTag("weather_city_selector_btn"),
            cornerRadius = 24.dp,
            isLowEndDevice = isLowEndDevice,
            focusRequester = cityFocusRequester,
            onClick = onOpenCitySettings
        ) { isFocused ->
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = strings.citySettingsButton,
                    tint = if (isFocused) TvAccentGoldRadiant else TvAccentGold,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = cityName,
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = textFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = WeatherCleanTextStyle
                )
            }
        }

        // Center: Live Weather Summary Pill (absorbs remaining horizontal space)
        if (showSummaryPill && summaryText.isNotBlank()) {
            WeatherInlineSummaryPill(
                summaryText = summaryText,
                isOffline = isOffline,
                strings = strings,
                textFont = textFont,
                modifier = Modifier.weight(1f)
            )
        } else {
            Box(modifier = Modifier.weight(1f))
        }

        // End: Compact Refresh + Last Updated Chip, °C/°F Switch, Local Clock
        WeatherFocusableGlassCard(
            modifier = Modifier
                .height(48.dp)
                .testTag("weather_footer_refresh_btn"),
            cornerRadius = 24.dp,
            isLowEndDevice = isLowEndDevice,
            onClick = onManualRefresh
        ) { isFocused ->
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = strings.refreshWeatherLabel,
                    tint = if (isFocused) TvAccentGoldRadiant else WeatherSkyCyan,
                    modifier = Modifier
                        .size(17.dp)
                        .graphicsLayer { rotationZ = spinDegState?.value ?: 0f }
                )
                if (lastUpdatedTime.isNotBlank()) {
                    Text(
                        text = lastUpdatedTime,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = textFont,
                        maxLines = 1,
                        style = WeatherCleanTextStyle
                    )
                }
            }
        }

        WeatherTemperatureUnitSwitch(
            isFahrenheit = isFahrenheit,
            isLowEndDevice = isLowEndDevice,
            textFont = textFont,
            onToggle = onToggleUnit
        )

        Text(
            text = currentTimeString,
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = textFont,
            style = WeatherCleanTextStyle,
            modifier = Modifier.testTag("weather_header_clock")
        )
    }
}

@Composable
private fun WeatherPortraitHeaderBar(
    cityName: String,
    lastUpdatedTime: String,
    isLoading: Boolean,
    isFahrenheit: Boolean,
    currentTimeString: String,
    strings: WeatherLocalizedStrings,
    textFont: FontFamily,
    isLowEndDevice: Boolean,
    cityFocusRequester: FocusRequester,
    onBackToHome: () -> Unit,
    onOpenCitySettings: () -> Unit,
    onManualRefresh: () -> Unit,
    onToggleUnit: () -> Unit
) {
    val isLifecycleStarted = ps.salsa.tvlauncher.ui.common.rememberIsLifecycleStarted()
    val spinDegState = if (isLoading && !isLowEndDevice && isLifecycleStarted) {
        val infinite = rememberInfiniteTransition(label = "portrait_refresh_spin")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "portrait_refresh_deg"
        )
    } else {
        null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WeatherFocusableGlassCard(
            modifier = Modifier
                .size(48.dp)
                .testTag("weather_back_btn"),
            cornerRadius = 24.dp,
            isLowEndDevice = isLowEndDevice,
            onClick = onBackToHome
        ) { isFocused ->
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.closeLabel,
                    tint = if (isFocused) TvAccentGoldRadiant else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        WeatherFocusableGlassCard(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("weather_city_selector_btn"),
            cornerRadius = 24.dp,
            isLowEndDevice = isLowEndDevice,
            focusRequester = cityFocusRequester,
            onClick = onOpenCitySettings
        ) { isFocused ->
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = strings.citySettingsButton,
                    tint = if (isFocused) TvAccentGoldRadiant else TvAccentGold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = cityName,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = textFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = WeatherCleanTextStyle
                )
            }
        }

        WeatherFocusableGlassCard(
            modifier = Modifier
                .size(48.dp)
                .testTag("weather_footer_refresh_btn"),
            cornerRadius = 24.dp,
            isLowEndDevice = isLowEndDevice,
            onClick = onManualRefresh
        ) { isFocused ->
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "${strings.refreshWeatherLabel} $lastUpdatedTime",
                    tint = if (isFocused) TvAccentGoldRadiant else WeatherSkyCyan,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = spinDegState?.value ?: 0f }
                )
            }
        }

        WeatherTemperatureUnitSwitch(
            isFahrenheit = isFahrenheit,
            isLowEndDevice = isLowEndDevice,
            textFont = textFont,
            onToggle = onToggleUnit
        )

        Text(
            text = currentTimeString,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = textFont,
            style = WeatherCleanTextStyle,
            modifier = Modifier.testTag("weather_header_clock")
        )
    }
}

/**
 * Public weather condition icon preserved for TvTopBar, KidsModeHomeContent, and WeatherScreen.
 * Backed by cached drawWithCache Canvas paths/brushes for zero per-frame allocations.
 */
@Composable
fun WeatherConditionIcon(
    condition: WeatherConditionType,
    modifier: Modifier = Modifier
) {
    WeatherConditionIconCanvas(
        condition = condition,
        modifier = modifier
    )
}
