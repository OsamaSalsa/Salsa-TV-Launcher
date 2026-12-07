package ps.salsa.tvlauncher.ui.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.SalsaTvApp
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.weather.WeatherPreferencesStore
import ps.salsa.tvlauncher.data.weather.WeatherRepository
import ps.salsa.tvlauncher.ui.theme.CairoFontFamily
import ps.salsa.tvlauncher.ui.weather.WeatherConditionIcon
import ps.salsa.tvlauncher.util.GreetingHelper
import ps.salsa.tvlauncher.util.LocaleHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private val MintAccent = Color(0xFF7BE5B4)
private val MintGreetingText = Color(0xFF9AF2C8)
private val EmeraldRibbon = Color(0xFF0E9B81)
private val TealGlowDeep = Color(0xFF096E60)
private val AmberRibbon = Color(0xFFE0851E)
private val AmberGlowWarm = Color(0xFFAE5B12)

private data class StarDustSpec(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val phaseOffset: Float,
    val baseAlpha: Float
)

/**
 * Dynamic emerald/amber volumetric aurora + mirror-reflection glass clock screensaver.
 * Uses the configured Greeting (including Custom Greeting), Date Format, Weather visibility, and °C/°F unit.
 */
@Composable
internal fun ClockReflectionScreensaver(
    is24hFormat: Boolean,
    focusRequester: FocusRequester,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        (context.applicationContext as? SalsaTvApp)?.preferences ?: LauncherPreferences(context)
    }
    val lang by prefs.languageFlow.collectAsStateWithLifecycle(initialValue = "system")
    val greetingMode by prefs.greetingModeFlow.collectAsStateWithLifecycle(initialValue = "poetic")
    val customGreetingText by prefs.customGreetingTextFlow.collectAsStateWithLifecycle(initialValue = "")
    val dateFormatStyle by prefs.dateFormatStyleFlow.collectAsStateWithLifecycle(initialValue = "full")
    val isWeatherEnabled by prefs.isWeatherEnabledFlow.collectAsStateWithLifecycle(initialValue = true)

    val weatherPrefsStore = remember(context) { WeatherPreferencesStore(context) }
    val isFahrenheit by weatherPrefsStore.isFahrenheitFlow.collectAsStateWithLifecycle(initialValue = false)
    val weatherData by WeatherRepository.weatherState.collectAsStateWithLifecycle()

    LaunchedEffect(lang, isWeatherEnabled) {
        if (isWeatherEnabled) {
            WeatherRepository.ensureInitialized(context, lang)
        }
    }

    val formattedWeatherTemp = remember(weatherData.currentTempC, isFahrenheit, lang) {
        WeatherRepository.formatTempWithUnit(weatherData.currentTempC, isFahrenheit, lang)
    }

    var timeStr by remember { mutableStateOf("") }
    var secondsStr by remember { mutableStateOf("") }
    var amPmStr by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf("") }
    var shortDateStr by remember { mutableStateOf("") }
    var greetingStr by remember { mutableStateOf("") }

    val effectiveLang = LocaleHelper.getEffectiveLanguage(lang)
    val isArabic = LocaleHelper.isArabicOrRtlLanguage(lang) ||
        LocaleHelper.containsArabicScript(dateStr) ||
        LocaleHelper.containsArabicScript(greetingStr)
    val uiFont = if (isArabic) CairoFontFamily else FontFamily.Default

    LaunchedEffect(is24hFormat, lang, greetingMode, customGreetingText, dateFormatStyle) {
        val pattern = if (is24hFormat) "HH:mm" else "hh:mm"
        val timeFmt = SimpleDateFormat(pattern, Locale.US)
        val secFmt = SimpleDateFormat("ss", Locale.US)
        val effectiveDateStyle = if (dateFormatStyle == "full") "full_year" else dateFormatStyle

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
                dateStr = if (dateFormatStyle == "hidden") "" else LocaleHelper.formatDate(cal.time, effectiveDateStyle, lang)
                shortDateStr = LocaleHelper.formatDate(cal.time, "short_month_day", lang)
                greetingStr = if (greetingMode == "hidden") {
                    ""
                } else {
                    GreetingHelper.getGreeting(hourOfDay, effectiveLang, greetingMode, customGreetingText)
                }
            }
            delay(1000L)
        }
    }

    val shouldAnimateAurora = ps.salsa.tvlauncher.ui.common.rememberShouldAnimateAmbient()
    val driftPhaseState: androidx.compose.runtime.State<Float>
    val breathPulseState: androidx.compose.runtime.State<Float>
    if (shouldAnimateAurora) {
        val infiniteTransition = rememberInfiniteTransition(label = "reflection_aurora")
        driftPhaseState = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 28_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "aurora_drift_phase"
        )
        breathPulseState = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9_500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "aurora_breath_pulse"
        )
    } else {
        driftPhaseState = remember { mutableFloatStateOf(0.4f) }
        breathPulseState = remember { mutableFloatStateOf(0.5f) }
    }

    val dustSpecs = remember {
        val rng = Random(20261129)
        List(44) {
            StarDustSpec(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat(),
                radiusDp = 0.8f + rng.nextFloat() * 1.4f,
                phaseOffset = rng.nextFloat() * 6.28f,
                baseAlpha = 0.14f + rng.nextFloat() * 0.34f
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("clock_reflection_screensaver_root")
            .background(Color(0xFF020607))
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
        // Dynamic volumetric emerald & amber aurora background + drifting bokeh + stardust
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val driftPhase = driftPhaseState.value
            val breathPulse = breathPulseState.value
            val shiftX = w * 0.055f * sin(driftPhase)
            val shiftY = h * 0.045f * cos(driftPhase * 0.85f)
            val glowIntensity = 0.88f + 0.12f * breathPulse

            // 1. Deep void atmospheric base gradient
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF030B0B),
                        Color(0xFF040A0B),
                        Color(0xFF010304)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )

            // 2. Sweeping diagonal Emerald/Teal aurora ribbon from top-left toward center
            val tealCenter = Offset(w * 0.25f + shiftX, h * 0.34f + shiftY)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.00f to EmeraldRibbon.copy(alpha = 0.44f * glowIntensity),
                        0.36f to TealGlowDeep.copy(alpha = 0.28f * glowIntensity),
                        0.72f to TealGlowDeep.copy(alpha = 0.09f),
                        1.00f to Color.Transparent
                    ),
                    center = tealCenter,
                    radius = w * 0.44f
                ),
                center = tealCenter,
                radius = w * 0.44f
            )

            // Upper-left diagonal ribbon tail
            val tealUpper = Offset(w * 0.08f - shiftX * 0.6f, h * 0.10f + shiftY * 0.5f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        EmeraldRibbon.copy(alpha = 0.28f * glowIntensity),
                        TealGlowDeep.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = tealUpper,
                    radius = w * 0.30f
                ),
                center = tealUpper,
                radius = w * 0.30f
            )

            // 3. Diagonal Warm Amber / Gold ribbon hugging beside the emerald beam
            val amberMain = Offset(w * 0.36f - shiftX * 0.7f, h * 0.50f + shiftY * 0.8f)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.00f to AmberRibbon.copy(alpha = 0.40f * glowIntensity),
                        0.38f to AmberGlowWarm.copy(alpha = 0.24f * glowIntensity),
                        0.74f to AmberGlowWarm.copy(alpha = 0.07f),
                        1.00f to Color.Transparent
                    ),
                    center = amberMain,
                    radius = w * 0.34f
                ),
                center = amberMain,
                radius = w * 0.34f
            )

            // 4. Right-side counter-orbiting luminous bokeh spheres (Amber + Emerald)
            val rightAmberCenter = Offset(
                x = w * 0.68f + w * 0.04f * cos(driftPhase + 1.1f),
                y = h * 0.44f + h * 0.05f * sin(driftPhase + 1.1f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.00f to AmberRibbon.copy(alpha = 0.32f * glowIntensity),
                        0.45f to AmberGlowWarm.copy(alpha = 0.16f),
                        0.82f to AmberGlowWarm.copy(alpha = 0.04f),
                        1.00f to Color.Transparent
                    ),
                    center = rightAmberCenter,
                    radius = w * 0.25f
                ),
                center = rightAmberCenter,
                radius = w * 0.25f
            )

            val rightTealCenter = Offset(
                x = w * 0.73f - w * 0.035f * sin(driftPhase + 0.6f),
                y = h * 0.36f + h * 0.045f * cos(driftPhase + 0.6f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.00f to EmeraldRibbon.copy(alpha = 0.34f * glowIntensity),
                        0.44f to TealGlowDeep.copy(alpha = 0.18f),
                        0.84f to TealGlowDeep.copy(alpha = 0.04f),
                        1.00f to Color.Transparent
                    ),
                    center = rightTealCenter,
                    radius = w * 0.27f
                ),
                center = rightTealCenter,
                radius = w * 0.27f
            )

            // Lower-right subtle teal depth glow
            val lowerTeal = Offset(w * 0.64f + shiftX * 0.5f, h * 0.68f - shiftY * 0.5f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        TealGlowDeep.copy(alpha = 0.22f * glowIntensity),
                        Color.Transparent
                    ),
                    center = lowerTeal,
                    radius = w * 0.28f
                ),
                center = lowerTeal,
                radius = w * 0.28f
            )

            // 5. Fine drifting & softly twinkling stardust specks
            dustSpecs.forEach { star ->
                val twinkle = 0.45f + 0.55f * ((sin(driftPhase * 2.5f + star.phaseOffset) + 1f) * 0.5f)
                val sx = ((star.xFraction + 0.008f * sin(driftPhase + star.phaseOffset)) % 1f + 1f) % 1f * w
                val sy = ((star.yFraction + 0.006f * cos(driftPhase + star.phaseOffset)) % 1f + 1f) % 1f * h
                drawCircle(
                    color = Color.White.copy(alpha = star.baseAlpha * twinkle),
                    radius = star.radiusDp.dp.toPx(),
                    center = Offset(sx, sy)
                )
            }

            // 6. Soft obsidian perimeter vignette for high-contrast OLED/TV presentation
            drawRect(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.00f to Color.Transparent,
                        0.62f to Color.Black.copy(alpha = 0.18f),
                        1.00f to Color.Black.copy(alpha = 0.78f)
                    ),
                    center = Offset(w * 0.5f, h * 0.48f),
                    radius = w * 0.72f
                )
            )
        }

        // Centered Hero Stack: Greeting Pill -> Clock + Live Reflection -> Date -> Frosted Info Pills
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp)
        ) {
            if (greetingStr.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .testTag("clock_reflection_greeting_pill")
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.09f))
                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bedtime,
                        contentDescription = null,
                        tint = MintAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = greetingStr,
                        color = MintGreetingText,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = uiFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Sleek thin geometric Clock with true live vertical mirror reflection & mint seconds
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                val density = LocalDensity.current
                val textMeasurer = rememberTextMeasurer()
                val clockBaseStyle = remember {
                    TextStyle(
                        color = Color.White,
                        fontSize = 114.sp,
                        fontWeight = FontWeight.Light,
                        fontFamily = FontFamily.Default,
                        letterSpacing = 2.sp,
                        fontFeatureSettings = "tnum",
                        lineHeight = 112.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                }
                val mainClockStyle = remember(clockBaseStyle) {
                    clockBaseStyle.copy(
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.45f),
                            blurRadius = 18f,
                            offset = Offset(0f, 4f)
                        )
                    )
                }
                val secondsBaseStyle = remember {
                    TextStyle(
                        color = MintAccent,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Default,
                        fontFeatureSettings = "tnum",
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                }
                val reflectionSecondsStyle = remember(secondsBaseStyle) {
                    secondsBaseStyle.copy(color = MintAccent.copy(alpha = 0.82f))
                }

                val timeReflectionLayout = remember(timeStr, clockBaseStyle, density) {
                    if (timeStr.isEmpty()) {
                        null
                    } else {
                        textMeasurer.measure(
                            text = AnnotatedString(timeStr),
                            style = clockBaseStyle,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                val secondsReflectionLayout = remember(secondsStr, reflectionSecondsStyle, density) {
                    if (secondsStr.isEmpty()) {
                        null
                    } else {
                        textMeasurer.measure(
                            text = AnnotatedString(secondsStr),
                            style = reflectionSecondsStyle,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                val sideSlotWidth = 42.dp
                val secondsStartPadding = 8.dp
                val mainDescenderPx = remember(timeReflectionLayout) {
                    timeReflectionLayout?.let { (it.size.height - it.firstBaseline).coerceAtLeast(0f) } ?: 0f
                }
                val secondsDescenderPx = remember(secondsReflectionLayout) {
                    secondsReflectionLayout?.let { (it.size.height - it.firstBaseline).coerceAtLeast(0f) } ?: 0f
                }
                val secondsBottomAlignDp = with(density) {
                    (mainDescenderPx - secondsDescenderPx).coerceAtLeast(0f).toDp()
                }
                val reflectionWidthDp = with(density) {
                    val mainW = timeReflectionLayout?.size?.width ?: 0
                    mainW.toDp() + sideSlotWidth * 2
                }
                val reflectionShiftUpPx = with(density) {
                    (mainDescenderPx - 2.dp.toPx()).coerceAtLeast(0f).roundToInt()
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        // Symmetrical left spacer so the main clock digits stay strictly centered
                        Spacer(modifier = Modifier.width(sideSlotWidth))
                        Text(
                            text = timeStr,
                            style = mainClockStyle,
                            maxLines = 1,
                            softWrap = false
                        )
                        Box(
                            modifier = Modifier
                                .width(sideSlotWidth)
                                .padding(start = secondsStartPadding, bottom = secondsBottomAlignDp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Text(
                                text = secondsStr,
                                style = secondsBaseStyle,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // True vertically-mirrored live digit reflection fading smoothly beneath the baseline
                    Canvas(
                        modifier = Modifier
                            .testTag("clock_reflection_mirror")
                            .width(reflectionWidthDp)
                            .height(42.dp)
                            .offset { IntOffset(0, -reflectionShiftUpPx) }
                            .graphicsLayer {
                                compositingStrategy = CompositingStrategy.Offscreen
                                clip = true
                            }
                    ) {
                        val mainLayout = timeReflectionLayout ?: return@Canvas
                        val mainLeftPx = ((size.width - mainLayout.size.width) * 0.5f).coerceAtLeast(0f)
                        val mainMirrorOriginY = mainLayout.firstBaseline + 1.5.dp.toPx()

                        withTransform({
                            translate(left = mainLeftPx, top = mainMirrorOriginY)
                            scale(scaleX = 1f, scaleY = -1f, pivot = Offset.Zero)
                        }) {
                            drawText(
                                textLayoutResult = mainLayout,
                                topLeft = Offset.Zero
                            )
                        }

                        secondsReflectionLayout?.let { secLayout ->
                            val secLeftPx = mainLeftPx + mainLayout.size.width + secondsStartPadding.toPx()
                            val secMirrorOriginY = secLayout.firstBaseline + 1.dp.toPx()
                            withTransform({
                                translate(left = secLeftPx, top = secMirrorOriginY)
                                scale(scaleX = 1f, scaleY = -1f, pivot = Offset.Zero)
                            }) {
                                drawText(
                                    textLayoutResult = secLayout,
                                    topLeft = Offset.Zero
                                )
                            }
                        }

                        // Progressive vertical fade-out mask so only the visible upper slice fades smoothly to transparent
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.00f to Color.White.copy(alpha = 0.40f),
                                0.24f to Color.White.copy(alpha = 0.27f),
                                0.54f to Color.White.copy(alpha = 0.12f),
                                0.82f to Color.White.copy(alpha = 0.03f),
                                1.00f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                    }
                }
            }

            if (dateStr.isNotBlank() || (!is24hFormat && amPmStr.isNotBlank())) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.offset(y = (-6).dp)
                ) {
                    if (!is24hFormat && amPmStr.isNotBlank()) {
                        Text(
                            text = amPmStr,
                            color = MintAccent,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = uiFont
                        )
                        if (dateStr.isNotBlank()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "•",
                                color = Color.White.copy(alpha = 0.55f),
                                fontSize = 20.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                    }
                    if (dateStr.isNotBlank()) {
                        Text(
                            text = dateStr,
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Normal,
                            fontFamily = uiFont
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bottom Frosted Info Pills Row: Weather (if enabled on Home) • Short Date • City (if weather enabled)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isWeatherEnabled) {
                    EmeraldGlassInfoPill(modifier = Modifier.testTag("screensaver_reflection_weather_badge")) {
                        WeatherConditionIcon(
                            condition = weatherData.conditionType,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = formattedWeatherTemp,
                                color = Color.White.copy(alpha = 0.94f),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Default
                            )
                        }
                    }
                }

                if (shortDateStr.isNotBlank()) {
                    EmeraldGlassInfoPill {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.82f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = shortDateStr,
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = uiFont
                        )
                    }
                }

                if (isWeatherEnabled && weatherData.cityName.isNotBlank()) {
                    EmeraldGlassInfoPill {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.82f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = weatherData.cityName,
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = uiFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Text(
            text = stringResource(R.string.ambient_press_any_key),
            color = Color.White.copy(alpha = 0.45f),
            fontSize = 13.sp,
            fontFamily = uiFont,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        )
    }
}

@Composable
private fun EmeraldGlassInfoPill(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        content()
    }
}
