package ps.salsa.tvlauncher.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.SalsaTvApp
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.weather.WeatherPreferencesStore
import ps.salsa.tvlauncher.data.weather.WeatherRepository
import ps.salsa.tvlauncher.ui.common.NetworkType
import ps.salsa.tvlauncher.ui.common.SystemTechSnapshot
import ps.salsa.tvlauncher.ui.common.TechTelemetryCursor
import ps.salsa.tvlauncher.ui.common.readFullSystemTechSnapshot
import ps.salsa.tvlauncher.ui.theme.CairoFontFamily
import ps.salsa.tvlauncher.ui.weather.WeatherConditionIcon
import ps.salsa.tvlauncher.util.LocaleHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val WatchRingMemory = Color(0xFFFF3366)
private val WatchRingStorage = Color(0xFF94FF1A)
private val WatchRingCpu = Color(0xFF00D4FF)
private val WatchOrangeAccent = Color(0xFFFF8F00)
private val WatchCardBg = Color(0xFF15181F)
private val WatchCardBorder = Color(0xFF252A35)
private val WatchUptimeGreen = Color(0xFF2FD85A)

internal fun formatCompactWatchUptime(elapsedMillis: Long): String {
    val totalSec = (elapsedMillis.coerceAtLeast(0L)) / 1_000L
    val days = totalSec / 86_400L
    val hours = (totalSec % 86_400L) / 3_600L
    val minutes = (totalSec % 3_600L) / 60L
    val seconds = totalSec % 60L
    return when {
        days > 0L -> "${days}d ${hours}h"
        hours > 0L -> "${hours}h ${minutes}m"
        else -> "${minutes}m ${seconds}s"
    }
}

/**
 * Smartwatch Activity-Rings & Live System Telemetry HUD TV Screensaver:
 * - Left: Animated concentric neon rings for live RAM, Storage & CPU + center processor glyph + legend.
 * - Right: Bold clock & seconds, vibrant orange date, and 2x2 real-time tiles (Weather, Network Speed, Thermal Gauge, Uptime).
 */
@Composable
internal fun SmartwatchClockScreensaver(
    is24hFormat: Boolean,
    focusRequester: FocusRequester,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        (context.applicationContext as? SalsaTvApp)?.preferences ?: LauncherPreferences(context)
    }
    val lang by prefs.languageFlow.collectAsStateWithLifecycle(initialValue = "system")
    val dateFormatStyle by prefs.dateFormatStyleFlow.collectAsStateWithLifecycle(initialValue = "full")

    val weatherPrefsStore = remember(context) { WeatherPreferencesStore(context) }
    val isFahrenheit by weatherPrefsStore.isFahrenheitFlow.collectAsStateWithLifecycle(initialValue = false)
    val weatherData by WeatherRepository.weatherState.collectAsStateWithLifecycle()

    val effectiveLang = LocaleHelper.getEffectiveLanguage(lang)
    val isArabic = LocaleHelper.isArabicOrRtlLanguage(lang)
    val uiFont = if (isArabic) CairoFontFamily else FontFamily.Default

    LaunchedEffect(lang) {
        WeatherRepository.ensureInitialized(context, lang)
    }

    val formattedWeatherTemp = remember(weatherData.currentTempC, isFahrenheit, lang) {
        WeatherRepository.formatTempWithUnit(weatherData.currentTempC, isFahrenheit, lang)
    }
    val weatherCondLabel = remember(weatherData.conditionType, effectiveLang) {
        WeatherRepository.getConditionLabel(weatherData.conditionType, effectiveLang)
    }

    var timeStr by remember { mutableStateOf("") }
    var secondsStr by remember { mutableStateOf("") }
    var amPmStr by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf("") }

    LaunchedEffect(is24hFormat, lang, dateFormatStyle) {
        val pattern = if (is24hFormat) "HH:mm" else "hh:mm"
        val timeFmt = SimpleDateFormat(pattern, Locale.US)
        val secFmt = SimpleDateFormat("ss", Locale.US)
        val watchDateStyle = when (dateFormatStyle) {
            "hidden" -> "us_short"
            "full" -> "full_year"
            else -> dateFormatStyle
        }

        var lastHourKey = -1
        while (true) {
            val cal = Calendar.getInstance()
            timeStr = timeFmt.format(cal.time)
            secondsStr = secFmt.format(cal.time)
            val hourOfDay = cal.get(Calendar.HOUR_OF_DAY)
            val hourKey = cal.get(Calendar.DAY_OF_YEAR) * 24 + hourOfDay
            if (hourKey != lastHourKey) {
                lastHourKey = hourKey
                amPmStr = if (!is24hFormat) LocaleHelper.getAmPmString(hourOfDay, lang) else ""
                dateStr = if (dateFormatStyle == "full") {
                    val dateLocale = LocaleHelper.getLocale(lang)
                    LocaleHelper.sanitizeForCairoFont(
                        SimpleDateFormat("EEE d MMM yyyy", dateLocale).format(cal.time)
                    )
                } else {
                    LocaleHelper.formatDate(cal.time, watchDateStyle, lang)
                }
            }
            delay(1000L)
        }
    }

    // Live hardware telemetry polling (every 2 seconds off main thread)
    var snapshot by remember { mutableStateOf(SystemTechSnapshot()) }
    LaunchedEffect(context) {
        var cursor = TechTelemetryCursor()
        var lastTick = System.currentTimeMillis()
        while (true) {
            val now = System.currentTimeMillis()
            val elapsed = (now - lastTick).coerceAtLeast(500L)
            lastTick = now
            val (nextSnap, nextCursor) = withContext(Dispatchers.IO) {
                readFullSystemTechSnapshot(
                    context = context,
                    cursor = cursor,
                    elapsedMs = elapsed
                )
            }
            cursor = nextCursor
            snapshot = nextSnap
            delay(2_000L)
        }
    }

    val animRamFraction by animateFloatAsState(
        targetValue = (snapshot.ramUsagePercent / 100f).coerceIn(0.05f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "watch_ram_ring"
    )
    val animStorageFraction by animateFloatAsState(
        targetValue = (snapshot.storageUsagePercent / 100f).coerceIn(0.05f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "watch_storage_ring"
    )
    val animCpuFraction by animateFloatAsState(
        targetValue = (snapshot.cpuUsagePercent / 100f).coerceIn(0.05f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "watch_cpu_ring"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("smartwatch_screensaver_root")
            .background(Color(0xFF040507))
            .focusRequester(focusRequester)
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    onDismiss()
                    true
                } else false
            }
    ) {
        // Subtle ambient OLED halo behind the rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        WatchRingCpu.copy(alpha = 0.08f),
                        WatchRingMemory.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.27f, size.height * 0.50f),
                    radius = size.height * 0.60f
                ),
                center = Offset(size.width * 0.27f, size.height * 0.50f),
                radius = size.height * 0.60f
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 38.dp, vertical = 26.dp)
        ) {
            val availW = maxWidth
            val availH = maxHeight
            val ringSize = minOf(availH * 0.80f, availW * 0.38f).coerceIn(200.dp, 390.dp)
            val clockFontSize = when {
                availW < 760.dp -> 64.sp
                availW < 920.dp -> 82.sp
                else -> 98.sp
            }
            val dateFontSize = when {
                availW < 760.dp -> 18.sp
                availW < 920.dp -> 22.sp
                else -> 25.sp
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // LEFT SECTION: Activity Rings + Legend beside top-right of rings
                Box(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        SmartwatchActivityRings(
                            memoryFraction = animRamFraction,
                            storageFraction = animStorageFraction,
                            cpuFraction = animCpuFraction,
                            ringSize = ringSize
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        // Stacked Legend matching reference image (Memory, Storage, CPU)
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .testTag("smartwatch_rings_legend")
                        ) {
                            RingLegendEntry(
                                label = stringResource(R.string.tech_info_section_ram).substringBefore(" ("),
                                value = if (snapshot.ramTotalGb > 0f) {
                                    String.format(Locale.US, "%.1f/%.0f GB", snapshot.ramUsedGb, snapshot.ramTotalGb)
                                } else {
                                    "${snapshot.ramUsagePercent}%"
                                },
                                dotColor = WatchRingMemory,
                                fontFamily = uiFont
                            )
                            RingLegendEntry(
                                label = stringResource(R.string.tech_info_section_storage),
                                value = if (snapshot.storageTotalGb > 0f) {
                                    String.format(Locale.US, "%.1f/%.0f GB", snapshot.storageUsedGb, snapshot.storageTotalGb)
                                } else {
                                    "${snapshot.storageUsagePercent}%"
                                },
                                dotColor = WatchRingStorage,
                                fontFamily = uiFont
                            )
                            RingLegendEntry(
                                label = stringResource(R.string.tech_info_section_cpu),
                                value = "${snapshot.cpuUsagePercent}%",
                                dotColor = WatchRingCpu,
                                fontFamily = uiFont
                            )
                        }
                    }
                }

                // RIGHT SECTION: Giant Clock + Vibrant Orange Date + 2x2 Telemetry Grid
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Time + Seconds (strictly LTR)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = timeStr,
                                color = Color.White,
                                fontSize = clockFontSize,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Default,
                                letterSpacing = (-2).sp,
                                style = TextStyle(
                                    fontFeatureSettings = "tnum",
                                    lineHeight = clockFontSize,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(
                                horizontalAlignment = Alignment.Start,
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                if (!is24hFormat && amPmStr.isNotBlank()) {
                                    Text(
                                        text = amPmStr,
                                        color = Color.White.copy(alpha = 0.72f),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = uiFont
                                    )
                                }
                                Text(
                                    text = secondsStr,
                                    color = WatchOrangeAccent,
                                    fontSize = (clockFontSize.value * 0.30f).sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Default,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Vibrant Orange Date
                    if (dateStr.isNotBlank()) {
                        Text(
                            text = dateStr,
                            color = WatchOrangeAccent,
                            fontSize = dateFontSize,
                            fontWeight = FontWeight.Bold,
                            fontFamily = uiFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 2x2 Dark Rounded Telemetry Tiles
                    val cardHeight = ((availH * 0.25f).coerceIn(104.dp, 136.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Top Row: Weather + Network Speed
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            WatchWeatherTile(
                                conditionType = weatherData.conditionType,
                                tempText = formattedWeatherTemp,
                                conditionLabel = weatherCondLabel,
                                tempC = weatherData.currentTempC,
                                fontFamily = uiFont,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cardHeight)
                                    .testTag("smartwatch_tile_weather")
                            )
                            WatchNetworkTile(
                                snapshot = snapshot,
                                fontFamily = uiFont,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cardHeight)
                                    .testTag("smartwatch_tile_network")
                            )
                        }

                        // Bottom Row: Thermal Gauge + System Uptime
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            WatchThermalTile(
                                snapshot = snapshot,
                                isFahrenheit = isFahrenheit,
                                lang = lang,
                                fontFamily = uiFont,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cardHeight)
                                    .testTag("smartwatch_tile_thermal")
                            )
                            WatchUptimeTile(
                                uptimeMillis = snapshot.uptimeMillis,
                                fontFamily = uiFont,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cardHeight)
                                    .testTag("smartwatch_tile_uptime")
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = stringResource(R.string.ambient_press_any_key),
            color = Color.White.copy(alpha = 0.36f),
            fontSize = 12.5.sp,
            fontFamily = uiFont,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }
}

@Composable
private fun SmartwatchActivityRings(
    memoryFraction: Float,
    storageFraction: Float,
    cpuFraction: Float,
    ringSize: Dp
) {
    Box(
        modifier = Modifier
            .size(ringSize)
            .testTag("smartwatch_activity_rings"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = size.minDimension
            val strokePx = minDim * 0.088f
            val gapPx = minDim * 0.028f

            val rings = listOf(
                Triple(memoryFraction, WatchRingMemory, Color(0xFF280D15)),
                Triple(storageFraction, WatchRingStorage, Color(0xFF162809)),
                Triple(cpuFraction, WatchRingCpu, Color(0xFF07232C))
            )

            rings.forEachIndexed { index, (fraction, neonColor, trackColor) ->
                val inset = strokePx / 2f + index * (strokePx + gapPx)
                val diameter = (minDim - inset * 2f).coerceAtLeast(10f)
                val topLeft = Offset(inset, inset)
                val arcSize = Size(diameter, diameter)

                // Track ring
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                // Subtle outer neon glow halo
                val sweep = (fraction * 360f).coerceIn(16f, 355f)
                drawArc(
                    color = neonColor.copy(alpha = 0.20f),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx * 1.38f, cap = StrokeCap.Round)
                )

                // Main vivid neon activity arc
                drawArc(
                    color = neonColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            // Center glowing microchip icon matching the smartwatch design
            val chipCenter = Offset(size.width / 2f, size.height / 2f)
            val chipOuter = minDim * 0.088f
            val chipInner = minDim * 0.048f
            val pinLen = minDim * 0.030f
            val chipColor = Color(0xFF56E4FF)

            drawRoundRect(
                color = chipColor,
                topLeft = Offset(chipCenter.x - chipOuter, chipCenter.y - chipOuter),
                size = Size(chipOuter * 2f, chipOuter * 2f),
                cornerRadius = CornerRadius(minDim * 0.018f, minDim * 0.018f),
                style = Stroke(width = 2.4.dp.toPx())
            )
            drawRoundRect(
                color = chipColor.copy(alpha = 0.85f),
                topLeft = Offset(chipCenter.x - chipInner, chipCenter.y - chipInner),
                size = Size(chipInner * 2f, chipInner * 2f),
                cornerRadius = CornerRadius(minDim * 0.010f, minDim * 0.010f),
                style = Stroke(width = 2.0.dp.toPx())
            )
            for (i in -1..1) {
                val offset = i * (chipOuter * 0.52f)
                // Top & bottom pins
                drawLine(
                    color = chipColor,
                    start = Offset(chipCenter.x + offset, chipCenter.y - chipOuter),
                    end = Offset(chipCenter.x + offset, chipCenter.y - chipOuter - pinLen),
                    strokeWidth = 2.0.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = chipColor,
                    start = Offset(chipCenter.x + offset, chipCenter.y + chipOuter),
                    end = Offset(chipCenter.x + offset, chipCenter.y + chipOuter + pinLen),
                    strokeWidth = 2.0.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Left & right pins
                drawLine(
                    color = chipColor,
                    start = Offset(chipCenter.x - chipOuter, chipCenter.y + offset),
                    end = Offset(chipCenter.x - chipOuter - pinLen, chipCenter.y + offset),
                    strokeWidth = 2.0.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = chipColor,
                    start = Offset(chipCenter.x + chipOuter, chipCenter.y + offset),
                    end = Offset(chipCenter.x + chipOuter + pinLen, chipCenter.y + offset),
                    strokeWidth = 2.0.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun RingLegendEntry(
    label: String,
    value: String,
    dotColor: Color,
    fontFamily: FontFamily
) {
    Column(horizontalAlignment = Alignment.End) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                text = label,
                color = dotColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = fontFamily,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = value,
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Default
            )
        }
    }
}

@Composable
private fun WatchWeatherTile(
    conditionType: ps.salsa.tvlauncher.data.weather.WeatherConditionType,
    tempText: String,
    conditionLabel: String,
    tempC: Int,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    WatchTileSurface(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            WeatherConditionIcon(
                condition = conditionType,
                modifier = Modifier.size(28.dp)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = tempText,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Default,
                        maxLines = 1
                    )
                }
                Text(
                    text = conditionLabel,
                    color = Color(0xFF9AA2AF),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Rainbow temperature bar with live indicator dot
            val fraction = ((tempC + 5f) / 48f).coerceIn(0.08f, 0.92f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .height(8.dp)
            ) {
                val trackH = 4.dp.toPx()
                val topY = (size.height - trackH) / 2f
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color(0xFF38BDF8),
                            Color(0xFF4ADE80),
                            Color(0xFFFACC15),
                            Color(0xFFFB923C),
                            Color(0xFFF43F5E)
                        )
                    ),
                    topLeft = Offset(0f, topY),
                    size = Size(size.width, trackH),
                    cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
                )
                val markerX = size.width * fraction
                drawCircle(
                    color = Color.White,
                    radius = 3.5.dp.toPx(),
                    center = Offset(markerX, size.height / 2f)
                )
            }
        }
    }
}

@Composable
private fun WatchNetworkTile(
    snapshot: SystemTechSnapshot,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    val isConnected = snapshot.networkType == NetworkType.WIFI ||
        snapshot.networkType == NetworkType.ETHERNET ||
        snapshot.networkType == NetworkType.CELLULAR
    val netIcon = when (snapshot.networkType) {
        NetworkType.ETHERNET -> Icons.Default.SettingsEthernet
        NetworkType.CELLULAR -> Icons.Default.SignalCellularAlt
        NetworkType.WIFI_NO_INTERNET, NetworkType.DISCONNECTED -> Icons.Default.WifiOff
        NetworkType.WIFI -> Icons.Default.Wifi
    }
    val iconTint = if (isConnected) Color(0xFF22D3EE) else Color(0xFFF87171)
    val mainText = if (isConnected) {
        snapshot.downloadLabel.ifBlank {
            if (snapshot.networkType == NetworkType.CELLULAR) "4G/5G" else "Wi-Fi"
        }
    } else {
        stringResource(R.string.tech_info_offline)
    }
    val subText = if (isConnected) stringResource(R.string.tech_info_connected) else stringResource(R.string.tech_info_offline)

    WatchTileSurface(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = netIcon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = mainText,
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Default,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subText,
                color = Color(0xFF9AA2AF),
                fontSize = 12.5.sp,
                fontFamily = fontFamily,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WatchThermalTile(
    snapshot: SystemTechSnapshot,
    isFahrenheit: Boolean,
    lang: String,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    val tempValue = snapshot.temperatureC
    val tempLabel = if (tempValue != null) {
        WeatherRepository.formatTempWithUnit(tempValue, isFahrenheit, lang)
    } else {
        "OK"
    }
    val statusText = when (snapshot.thermalLevel) {
        2 -> stringResource(R.string.tech_info_status_hot)
        1 -> stringResource(R.string.tech_info_status_warm)
        else -> stringResource(R.string.tech_info_status_normal)
    }
    val gaugeFraction = ((tempValue ?: 38) / 85f).coerceIn(0.22f, 1f)

    WatchTileSurface(modifier = modifier) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(88.dp)) {
                val strokePx = 7.dp.toPx()
                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                val topLeft = Offset(strokePx / 2f, strokePx / 2f + 4.dp.toPx())
                drawArc(
                    color = Color(0xFF2B211E),
                    startAngle = 160f,
                    sweepAngle = 220f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color(0xFFFFB300),
                            Color(0xFFFF6D00),
                            Color(0xFFE11D48)
                        )
                    ),
                    startAngle = 160f,
                    sweepAngle = 220f * gaugeFraction,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 18.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = tempLabel,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Default,
                        maxLines = 1
                    )
                }
                Text(
                    text = statusText,
                    color = Color(0xFF9AA2AF),
                    fontSize = 12.5.sp,
                    fontFamily = fontFamily,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun WatchUptimeTile(
    uptimeMillis: Long,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    val uptimeText = remember(uptimeMillis / 1000L) {
        formatCompactWatchUptime(uptimeMillis)
    }

    WatchTileSurface(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = WatchUptimeGreen,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.Start) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = uptimeText,
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Default,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.tech_info_section_uptime),
                    color = Color(0xFF9AA2AF),
                    fontSize = 12.5.sp,
                    fontFamily = fontFamily,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun WatchTileSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(WatchCardBg)
            .border(1.dp, WatchCardBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
