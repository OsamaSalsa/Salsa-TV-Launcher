package ps.salsa.tvlauncher.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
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
import ps.salsa.tvlauncher.ui.common.SystemTechSnapshot
import ps.salsa.tvlauncher.ui.common.TechTelemetryCursor
import ps.salsa.tvlauncher.ui.common.readFullSystemTechSnapshot
import ps.salsa.tvlauncher.ui.theme.CairoFontFamily
import ps.salsa.tvlauncher.util.LocaleHelper
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private val GoldHighlight = Color(0xFFFFF0C4)
private val GoldBright = Color(0xFFE5C170)
private val GoldMid = Color(0xFFB88B3A)
private val GoldShadow = Color(0xFF5D4214)
private val DialNavyCenter = Color(0xFF153D73)
private val DialNavyMid = Color(0xFF0B2347)
private val DialNavyDark = Color(0xFF051126)
private val LuminousCream = Color(0xFFF7F1E1)
private val ChampagneDateColor = Color(0xFFEAD4B2)

private data class GoldenBokehSpeck(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val phaseOffset: Float,
    val baseAlpha: Float,
    val driftSpeed: Float
)

internal fun computeChronographSubDialAngleDeg(
    value: Float,
    minVal: Float,
    maxVal: Float
): Float {
    val span = (maxVal - minVal).coerceAtLeast(1f)
    val fraction = ((value - minVal) / span).coerceIn(0f, 1f)
    return -135f + fraction * 270f
}

/**
 * Luxury Royal Gold Fluted-Bezel Chronograph TV Screensaver:
 * - Dynamic golden stardust bokeh aura on deep obsidian floor with watch reflection.
 * - Sunburst navy dial with 72-tooth fluted gold bezel, applied luminous batons, and Salsa TV crest.
 * - Real-time sweeping analog hands (hour, minute, smooth second hand) + 3 real telemetry sub-dials:
 *   TEMP (Weather/CPU °C or °F), RAM (%), and DISK (%).
 */
@Composable
internal fun LuxuryChronographScreensaver(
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
    val isWeatherEnabled by prefs.isWeatherEnabledFlow.collectAsStateWithLifecycle(initialValue = true)

    val weatherPrefsStore = remember(context) { WeatherPreferencesStore(context) }
    val isFahrenheit by weatherPrefsStore.isFahrenheitFlow.collectAsStateWithLifecycle(initialValue = false)
    val weatherData by WeatherRepository.weatherState.collectAsStateWithLifecycle()

    val isArabic = LocaleHelper.isArabicOrRtlLanguage(lang)
    val uiFont = if (isArabic) CairoFontFamily else FontFamily.Default

    LaunchedEffect(lang, isWeatherEnabled) {
        if (isWeatherEnabled) {
            WeatherRepository.ensureInitialized(context, lang)
        }
    }

    // Smooth analog hand angles updated at 50ms cadence for authentic mechanical sweep (read in draw phase only)
    val hourAngleState = remember { mutableFloatStateOf(0f) }
    val minuteAngleState = remember { mutableFloatStateOf(0f) }
    val secondAngleState = remember { mutableFloatStateOf(0f) }
    var dateStr by remember { mutableStateOf("") }

    LaunchedEffect(lang, dateFormatStyle, is24hFormat) {
        val effectiveDateStyle = when (dateFormatStyle) {
            "hidden" -> "full_year"
            "full" -> "full_year"
            else -> dateFormatStyle
        }
        var lastHourKey = -1
        while (true) {
            val cal = Calendar.getInstance()
            val millis = cal.get(Calendar.MILLISECOND)
            val sec = cal.get(Calendar.SECOND) + millis / 1000f
            val min = cal.get(Calendar.MINUTE) + sec / 60f
            val hour12 = (cal.get(Calendar.HOUR) % 12) + min / 60f

            secondAngleState.floatValue = sec * 6f
            minuteAngleState.floatValue = min * 6f
            hourAngleState.floatValue = hour12 * 30f

            val hourKey = cal.get(Calendar.DAY_OF_YEAR) * 24 + cal.get(Calendar.HOUR_OF_DAY)
            if (hourKey != lastHourKey) {
                lastHourKey = hourKey
                dateStr = if (dateFormatStyle == "hidden") {
                    ""
                } else {
                    LocaleHelper.formatDate(cal.time, effectiveDateStyle, lang)
                }
            }
            delay(50L)
        }
    }

    // Live hardware telemetry polling (RAM %, Disk %, fallback Thermal Temp)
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

    val activeTempC = if (isWeatherEnabled) {
        weatherData.currentTempC
    } else {
        snapshot.temperatureC ?: weatherData.currentTempC
    }
    val displayTempNumber = WeatherRepository.convertTemp(activeTempC, isFahrenheit)
    val tempUnitSymbol = if (isFahrenheit) "°F" else "°C"
    val targetTempAngle = if (isFahrenheit) {
        computeChronographSubDialAngleDeg(displayTempNumber.toFloat(), 0f, 120f)
    } else {
        computeChronographSubDialAngleDeg(displayTempNumber.toFloat(), 0f, 50f)
    }
    val targetRamAngle = computeChronographSubDialAngleDeg(snapshot.ramUsagePercent.toFloat(), 0f, 100f)
    val targetDiskAngle = computeChronographSubDialAngleDeg(snapshot.storageUsagePercent.toFloat(), 0f, 100f)

    val animTempAngleState = animateFloatAsState(
        targetValue = targetTempAngle,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "chrono_temp_needle"
    )
    val animRamAngleState = animateFloatAsState(
        targetValue = targetRamAngle,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "chrono_ram_needle"
    )
    val animDiskAngleState = animateFloatAsState(
        targetValue = targetDiskAngle,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "chrono_disk_needle"
    )

    // Dynamic Golden Bokeh Aura Loops (read strictly inside Canvas draw scope)
    val shouldAnimateBokeh = ps.salsa.tvlauncher.ui.common.rememberShouldAnimateAmbient()
    val bokehPhaseState: State<Float>
    val haloBreathState: State<Float>
    if (shouldAnimateBokeh) {
        val infiniteTransition = rememberInfiniteTransition(label = "luxury_chrono_bg")
        bokehPhaseState = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 26_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bokeh_phase"
        )
        haloBreathState = infiniteTransition.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7_500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "halo_breath"
        )
    } else {
        bokehPhaseState = remember { mutableFloatStateOf(0f) }
        haloBreathState = remember { mutableFloatStateOf(1f) }
    }

    val bokehSpecks = remember {
        val rng = Random(29112026)
        List(58) { idx ->
            val sideBias = if (idx % 2 == 0) 0.14f + rng.nextFloat() * 0.28f else 0.58f + rng.nextFloat() * 0.28f
            GoldenBokehSpeck(
                xFrac = sideBias,
                yFrac = 0.14f + rng.nextFloat() * 0.56f,
                radiusDp = 1.2f + rng.nextFloat() * 4.2f,
                phaseOffset = rng.nextFloat() * 6.28f,
                baseAlpha = 0.14f + rng.nextFloat() * 0.36f,
                driftSpeed = 0.6f + rng.nextFloat() * 1.1f
            )
        }
    }

    val textMeasurer = rememberTextMeasurer()
    val dialLogo = ImageBitmap.imageResource(id = R.drawable.salsa_tv_dial_logo)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("luxury_chronograph_screensaver_root")
            .background(Color(0xFF040405))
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
        // Dynamic Golden Aura + Floating Bokeh Stardust Background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val bokehPhase = bokehPhaseState.value
            val haloBreath = haloBreathState.value
            val watchCenterY = h * 0.43f
            // Warm radial golden halo behind the watch
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.00f to Color(0xFFD6A449).copy(alpha = 0.30f * haloBreath),
                        0.38f to Color(0xFF8C6220).copy(alpha = 0.18f * haloBreath),
                        0.72f to Color(0xFF3E2B0D).copy(alpha = 0.06f),
                        1.00f to Color.Transparent
                    ),
                    center = Offset(w * 0.5f, watchCenterY),
                    radius = h * 0.52f * haloBreath
                ),
                center = Offset(w * 0.5f, watchCenterY),
                radius = h * 0.52f * haloBreath
            )

            // Secondary subtle horizontal gold horizon sheen at the dark table floor
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to Color.Transparent,
                        0.72f to Color.Transparent,
                        0.76f to Color(0xFF4F3814).copy(alpha = 0.14f),
                        1.00f to Color(0xFF020203)
                    )
                )
            )

            // Full-screen luxury transparent Salsa TV crest watermark behind the analog clock (15% opacity)
            val bgLogoAspect = if (dialLogo.height > 0) {
                dialLogo.width.toFloat() / dialLogo.height.toFloat()
            } else {
                1.4f
            }
            val maxLogoW = w * 0.92f
            val maxLogoH = h * 0.90f
            val (bgLogoW, bgLogoH) = if (maxLogoW / bgLogoAspect <= maxLogoH) {
                maxLogoW to (maxLogoW / bgLogoAspect)
            } else {
                (maxLogoH * bgLogoAspect) to maxLogoH
            }
            val bgLogoLeft = ((w - bgLogoW) * 0.5f).roundToInt()
            val bgLogoTop = ((h - bgLogoH) * 0.46f).roundToInt()
            drawImage(
                image = dialLogo,
                dstOffset = IntOffset(bgLogoLeft, bgLogoTop),
                dstSize = IntSize(bgLogoW.roundToInt().coerceAtLeast(1), bgLogoH.roundToInt().coerceAtLeast(1)),
                alpha = 0.15f,
                filterQuality = FilterQuality.High
            )

            // Floating & gently twinkling golden bokeh particles on left & right of watch
            bokehSpecks.forEach { speck ->
                val driftY = (speck.yFrac - 0.03f * sin(bokehPhase * speck.driftSpeed + speck.phaseOffset))
                val driftX = (speck.xFrac + 0.015f * cos(bokehPhase * speck.driftSpeed + speck.phaseOffset))
                val twinkle = 0.45f + 0.55f * ((sin(bokehPhase * 2.2f + speck.phaseOffset) + 1f) * 0.5f)
                val cx = driftX.coerceIn(0.02f, 0.98f) * w
                val cy = driftY.coerceIn(0.05f, 0.78f) * h
                val rPx = speck.radiusDp.dp.toPx()

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GoldHighlight.copy(alpha = speck.baseAlpha * twinkle),
                            GoldBright.copy(alpha = speck.baseAlpha * twinkle * 0.42f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = rPx * 2.6f
                    ),
                    radius = rPx * 2.6f,
                    center = Offset(cx, cy)
                )
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 18.dp)
        ) {
            val availH = maxHeight
            val availW = maxWidth
            val watchSize = minOf(availH * 0.64f, availW * 0.54f).coerceIn(220.dp, 380.dp)
            val dateFontSize = when {
                availW < 700.dp -> 24.sp
                availW < 920.dp -> 32.sp
                else -> 38.sp
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                // Main Luxury Watch Face
                ChronographWatchFace(
                    hourAngleState = hourAngleState,
                    minuteAngleState = minuteAngleState,
                    secondAngleState = secondAngleState,
                    tempAngleState = animTempAngleState,
                    tempText = "$displayTempNumber$tempUnitSymbol",
                    isFahrenheit = isFahrenheit,
                    ramAngleState = animRamAngleState,
                    ramPercent = snapshot.ramUsagePercent,
                    diskAngleState = animDiskAngleState,
                    diskPercent = snapshot.storageUsagePercent,
                    dialLogo = dialLogo,
                    textMeasurer = textMeasurer,
                    modifier = Modifier
                        .size(watchSize)
                        .testTag("luxury_chronograph_dial")
                )

                // Mirror Floor Reflection + Foreground Date Overlay
                Box(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier.height(106.dp)
                ) {
                    // Inverted faded reflection of the watch on the dark glass table
                    Box(
                        contentAlignment = Alignment.TopCenter,
                        modifier = Modifier
                            .size(width = watchSize, height = 96.dp)
                            .offset(y = (-4).dp)
                            .clipToBounds()
                            .graphicsLayer {
                                compositingStrategy = CompositingStrategy.Offscreen
                            }
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        0.00f to Color.Black.copy(alpha = 0.24f),
                                        0.55f to Color.Black.copy(alpha = 0.08f),
                                        1.00f to Color.Transparent
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            }
                    ) {
                        ChronographWatchFace(
                            hourAngleState = hourAngleState,
                            minuteAngleState = minuteAngleState,
                            secondAngleState = secondAngleState,
                            tempAngleState = animTempAngleState,
                            tempText = "$displayTempNumber$tempUnitSymbol",
                            isFahrenheit = isFahrenheit,
                            ramAngleState = animRamAngleState,
                            ramPercent = snapshot.ramUsagePercent,
                            diskAngleState = animDiskAngleState,
                            diskPercent = snapshot.storageUsagePercent,
                            dialLogo = dialLogo,
                            textMeasurer = textMeasurer,
                            modifier = Modifier
                                .size(watchSize)
                                .graphicsLayer {
                                    scaleY = -1f
                                    translationY = watchSize.toPx() * 0.72f
                                }
                        )
                    }

                    // Crisp Foreground Champagne-Gold Date Line
                    if (dateStr.isNotBlank()) {
                        Text(
                            text = dateStr,
                            color = ChampagneDateColor,
                            fontSize = dateFontSize,
                            fontWeight = FontWeight.Light,
                            fontFamily = uiFont,
                            letterSpacing = if (isArabic) 0.sp else 1.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                fontFamily = uiFont,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.85f),
                                    blurRadius = 14f,
                                    offset = Offset(0f, 3f)
                                )
                            ),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 14.dp)
                                .testTag("luxury_chronograph_date")
                        )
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
private fun ChronographWatchFace(
    hourAngleState: State<Float>,
    minuteAngleState: State<Float>,
    secondAngleState: State<Float>,
    tempAngleState: State<Float>,
    tempText: String,
    isFahrenheit: Boolean,
    ramAngleState: State<Float>,
    ramPercent: Int,
    diskAngleState: State<Float>,
    diskPercent: Int,
    dialLogo: ImageBitmap,
    textMeasurer: TextMeasurer,
    modifier: Modifier = Modifier
) {
    val scratchPath = remember { Path() }
    val percentLabels = remember { listOf("0", "20", "50", "80", "100") }
    val tempLabels = remember(isFahrenheit) {
        if (isFahrenheit) listOf("0", "30", "60", "90", "120") else listOf("0", "10", "25", "40", "50")
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val radius = minOf(w, h) / 2f
        val center = Offset(w / 2f, h / 2f)
        if (radius <= 10f) return@Canvas

        // 1. Outer Gold Case Rim & Fluted Bezel (72 chamfered radial teeth)
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(GoldHighlight, GoldMid, GoldShadow, GoldBright),
                start = Offset(center.x - radius, center.y - radius),
                end = Offset(center.x + radius, center.y + radius)
            ),
            radius = radius,
            center = center
        )

        val bezelOuter = radius * 0.99f
        val bezelInner = radius * 0.86f
        val teethCount = 72
        val toothWidth = (bezelOuter - bezelInner)
        for (i in 0 until teethCount) {
            val angleDeg = i * (360f / teethCount)
            val rad = Math.toRadians(angleDeg.toDouble())
            val lightFactor = (cos(rad - Math.toRadians(45.0)) + 1.0) / 2.0
            val toothColor = when {
                i % 2 == 0 && lightFactor > 0.55 -> GoldHighlight
                i % 2 == 0 -> GoldBright
                lightFactor < 0.35 -> GoldShadow
                else -> GoldMid
            }
            val a1 = Math.toRadians((angleDeg - 2.3f).toDouble())
            val a2 = Math.toRadians((angleDeg + 2.3f).toDouble())
            scratchPath.reset()
            scratchPath.moveTo(center.x + (bezelInner * cos(a1)).toFloat(), center.y + (bezelInner * sin(a1)).toFloat())
            scratchPath.lineTo(center.x + (bezelOuter * cos(a1)).toFloat(), center.y + (bezelOuter * sin(a1)).toFloat())
            scratchPath.lineTo(center.x + (bezelOuter * cos(a2)).toFloat(), center.y + (bezelOuter * sin(a2)).toFloat())
            scratchPath.lineTo(center.x + (bezelInner * cos(a2)).toFloat(), center.y + (bezelInner * sin(a2)).toFloat())
            scratchPath.close()
            drawPath(path = scratchPath, color = toothColor)
        }

        // Inner chamfered gold bezel step
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(GoldShadow, GoldBright, GoldHighlight, GoldMid, GoldShadow, GoldBright, GoldShadow),
                center = center
            ),
            radius = bezelInner,
            center = center,
            style = Stroke(width = radius * 0.032f)
        )
        // Dark metallic inner gasket seam
        drawCircle(
            color = Color(0xFF040A16),
            radius = bezelInner - radius * 0.015f,
            center = center,
            style = Stroke(width = toothWidth * 0.08f + 1.2f)
        )

        // 2. Deep Sunburst Navy Dial
        val dialR = radius * 0.842f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(DialNavyCenter, DialNavyMid, DialNavyDark),
                center = Offset(center.x - dialR * 0.14f, center.y - dialR * 0.18f),
                radius = dialR * 1.15f
            ),
            radius = dialR,
            center = center
        )

        // Diagonal subtle sunburst sheen across navy dial
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.09f),
                    Color.Transparent,
                    Color.White.copy(alpha = 0.05f),
                    Color.Transparent
                ),
                start = Offset(center.x - dialR, center.y - dialR),
                end = Offset(center.x + dialR, center.y + dialR)
            ),
            radius = dialR,
            center = center
        )

        // 3. Perimeter 60-Second Tick Ring
        val tickOuter = dialR * 0.965f
        for (i in 0 until 60) {
            val isFiveMin = i % 5 == 0
            val tickInner = dialR * (if (isFiveMin) 0.905f else 0.928f)
            val angle = i * 6f
            rotate(degrees = angle, pivot = center) {
                drawLine(
                    color = if (isFiveMin) GoldHighlight.copy(alpha = 0.92f) else GoldBright.copy(alpha = 0.65f),
                    start = Offset(center.x, center.y - tickOuter),
                    end = Offset(center.x, center.y - tickInner),
                    strokeWidth = (if (isFiveMin) 2.2f else 1.2f).coerceAtLeast(1f),
                    cap = StrokeCap.Round
                )
            }
        }

        // 4. 12 Applied Luminous Gold Hour Baton Markers (Double Baton at 12 o'clock)
        for (hIdx in 0 until 12) {
            val angle = hIdx * 30f
            rotate(degrees = angle, pivot = center) {
                val batonTop = center.y - dialR * 0.875f
                val batonH = dialR * 0.145f
                if (hIdx == 0) {
                    val singleW = dialR * 0.036f
                    val gap = dialR * 0.014f
                    drawAppliedBaton(
                        topLeft = Offset(center.x - gap / 2f - singleW, batonTop),
                        size = Size(singleW, batonH)
                    )
                    drawAppliedBaton(
                        topLeft = Offset(center.x + gap / 2f, batonTop),
                        size = Size(singleW, batonH)
                    )
                } else {
                    val singleW = dialR * 0.050f
                    drawAppliedBaton(
                        topLeft = Offset(center.x - singleW / 2f, batonTop),
                        size = Size(singleW, batonH)
                    )
                }
            }
        }

        // 5. Transparent Gold "Salsa TV" Crown Emblem on the Dial (behind the analog watch hands)
        val logoAspect = if (dialLogo.height > 0) {
            dialLogo.width.toFloat() / dialLogo.height.toFloat()
        } else {
            1.4f
        }
        val logoW = (dialR * 0.56f).roundToInt().coerceAtLeast(1)
        val logoH = (logoW / logoAspect).roundToInt().coerceAtLeast(1)
        val logoLeft = (center.x - logoW / 2f).roundToInt()
        val logoTop = (center.y - dialR * 0.665f).roundToInt()
        drawImage(
            image = dialLogo,
            dstOffset = IntOffset(logoLeft, logoTop),
            dstSize = IntSize(logoW, logoH),
            filterQuality = FilterQuality.High
        )

        // 6. Three Real-Data Chronograph Sub-Dials (TEMP at 9h, RAM at 3h, DISK at 6h)
        val subRadius = dialR * 0.235f
        drawTelemetrySubDial(
            center = Offset(center.x - dialR * 0.42f, center.y - dialR * 0.02f),
            subRadius = subRadius,
            title = "TEMP",
            valueText = tempText,
            scaleLabels = tempLabels,
            needleAngleDeg = tempAngleState.value,
            textMeasurer = textMeasurer
        )
        drawTelemetrySubDial(
            center = Offset(center.x + dialR * 0.42f, center.y - dialR * 0.02f),
            subRadius = subRadius,
            title = "RAM",
            valueText = "$ramPercent%",
            scaleLabels = percentLabels,
            needleAngleDeg = ramAngleState.value,
            textMeasurer = textMeasurer
        )
        drawTelemetrySubDial(
            center = Offset(center.x, center.y + dialR * 0.415f),
            subRadius = subRadius,
            title = "DISK",
            valueText = "$diskPercent%",
            scaleLabels = percentLabels,
            needleAngleDeg = diskAngleState.value,
            textMeasurer = textMeasurer
        )

        // 7. Analog Watch Hands (Hour, Minute, Smooth Second Hand)
        // Hour Hand
        rotate(degrees = hourAngleState.value, pivot = center) {
            drawMainWatchHand(
                center = center,
                length = dialR * 0.54f,
                width = dialR * 0.068f,
                lumeWidth = dialR * 0.026f,
                scratchPath = scratchPath
            )
        }
        // Minute Hand
        rotate(degrees = minuteAngleState.value, pivot = center) {
            drawMainWatchHand(
                center = center,
                length = dialR * 0.78f,
                width = dialR * 0.052f,
                lumeWidth = dialR * 0.020f,
                scratchPath = scratchPath
            )
        }
        // Smooth Second Hand with Gold Counterweight
        rotate(degrees = secondAngleState.value, pivot = center) {
            drawLine(
                color = Color.Black.copy(alpha = 0.45f),
                start = Offset(center.x + 2f, center.y + dialR * 0.19f + 2f),
                end = Offset(center.x + 2f, center.y - dialR * 0.84f + 2f),
                strokeWidth = (dialR * 0.012f).coerceAtLeast(1.5f),
                cap = StrokeCap.Round
            )
            drawLine(
                color = GoldHighlight,
                start = Offset(center.x, center.y + dialR * 0.18f),
                end = Offset(center.x, center.y - dialR * 0.84f),
                strokeWidth = (dialR * 0.011f).coerceAtLeast(1.5f),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = GoldBright,
                radius = dialR * 0.024f,
                center = Offset(center.x, center.y + dialR * 0.14f)
            )
        }

        // Center Gold Pinion Cap
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(GoldHighlight, GoldBright, GoldShadow),
                center = Offset(center.x - dialR * 0.012f, center.y - dialR * 0.012f),
                radius = dialR * 0.06f
            ),
            radius = dialR * 0.048f,
            center = center
        )
        drawCircle(
            color = GoldShadow,
            radius = dialR * 0.016f,
            center = center
        )

        // 8. Sapphire Glass Subtle Specular Glare Arc
        drawArc(
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
                start = Offset(center.x - dialR * 0.7f, center.y - dialR * 0.7f),
                end = Offset(center.x + dialR * 0.1f, center.y + dialR * 0.1f)
            ),
            startAngle = 195f,
            sweepAngle = 125f,
            useCenter = true,
            topLeft = Offset(center.x - dialR * 0.95f, center.y - dialR * 0.95f),
            size = Size(dialR * 1.90f, dialR * 1.90f)
        )
    }
}

private fun DrawScope.drawAppliedBaton(
    topLeft: Offset,
    size: Size
) {
    val corner = CornerRadius(size.width * 0.26f, size.width * 0.26f)
    // Soft metallic drop shadow
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(topLeft.x + 1.5f, topLeft.y + 2f),
        size = size,
        cornerRadius = corner
    )
    // Outer champagne gold frame
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(GoldHighlight, GoldBright, GoldMid),
            start = topLeft,
            end = Offset(topLeft.x + size.width, topLeft.y + size.height)
        ),
        topLeft = topLeft,
        size = size,
        cornerRadius = corner
    )
    // Luminous ivory center inlay
    val padX = size.width * 0.22f
    val padY = size.height * 0.10f
    drawRoundRect(
        color = LuminousCream,
        topLeft = Offset(topLeft.x + padX, topLeft.y + padY),
        size = Size((size.width - padX * 2f).coerceAtLeast(1f), (size.height - padY * 2f).coerceAtLeast(1f)),
        cornerRadius = CornerRadius(size.width * 0.14f, size.width * 0.14f)
    )
}

private fun DrawScope.drawMainWatchHand(
    center: Offset,
    length: Float,
    width: Float,
    lumeWidth: Float,
    scratchPath: Path
) {
    val tail = length * 0.14f
    val halfW = width / 2f
    val tipY = center.y - length
    val baseY = center.y + tail

    scratchPath.reset()
    scratchPath.moveTo(center.x + 2.5f, tipY + 3f)
    scratchPath.lineTo(center.x + halfW + 2.5f, center.y - length * 0.14f + 3f)
    scratchPath.lineTo(center.x + halfW * 0.65f + 2.5f, baseY + 3f)
    scratchPath.lineTo(center.x - halfW * 0.65f + 2.5f, baseY + 3f)
    scratchPath.lineTo(center.x - halfW + 2.5f, center.y - length * 0.14f + 3f)
    scratchPath.close()
    drawPath(path = scratchPath, color = Color.Black.copy(alpha = 0.45f))

    scratchPath.reset()
    scratchPath.moveTo(center.x, tipY)
    scratchPath.lineTo(center.x + halfW, center.y - length * 0.14f)
    scratchPath.lineTo(center.x + halfW * 0.65f, baseY)
    scratchPath.lineTo(center.x - halfW * 0.65f, baseY)
    scratchPath.lineTo(center.x - halfW, center.y - length * 0.14f)
    scratchPath.close()
    drawPath(
        path = scratchPath,
        brush = Brush.horizontalGradient(
            colors = listOf(GoldMid, GoldHighlight, GoldBright),
            startX = center.x - halfW,
            endX = center.x + halfW
        )
    )

    // Luminous center stripe
    drawLine(
        color = LuminousCream,
        start = Offset(center.x, center.y - length * 0.16f),
        end = Offset(center.x, center.y - length * 0.84f),
        strokeWidth = lumeWidth,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawTelemetrySubDial(
    center: Offset,
    subRadius: Float,
    title: String,
    valueText: String,
    scaleLabels: List<String>,
    needleAngleDeg: Float,
    textMeasurer: TextMeasurer
) {
    // Sub-dial recessed face & golden metallic ring
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF0A1D38), Color(0xFF061326)),
            center = center,
            radius = subRadius
        ),
        radius = subRadius,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.05f),
        radius = subRadius * 0.78f,
        center = center,
        style = Stroke(width = 1f)
    )
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(GoldHighlight, GoldMid, GoldBright),
            start = Offset(center.x - subRadius, center.y - subRadius),
            end = Offset(center.x + subRadius, center.y + subRadius)
        ),
        radius = subRadius,
        center = center,
        style = Stroke(width = (subRadius * 0.065f).coerceAtLeast(1.8f))
    )

    // 270-degree fine sub-dial tick marks (-135° to +135°)
    val tickCount = 24
    for (i in 0..tickCount) {
        val angle = -135f + (i / tickCount.toFloat()) * 270f
        val isMajor = i % 6 == 0
        rotate(degrees = angle, pivot = center) {
            drawLine(
                color = if (isMajor) GoldHighlight.copy(alpha = 0.90f) else GoldBright.copy(alpha = 0.45f),
                start = Offset(center.x, center.y - subRadius * 0.90f),
                end = Offset(center.x, center.y - subRadius * (if (isMajor) 0.78f else 0.83f)),
                strokeWidth = if (isMajor) 1.6f else 1.0f,
                cap = StrokeCap.Round
            )
        }
    }

    // Sub-dial scale labels around perimeter (-135, -67.5, 0, +67.5, +135)
    scaleLabels.forEachIndexed { idx, label ->
        val angle = -135f + (idx / (scaleLabels.size - 1).coerceAtLeast(1).toFloat()) * 270f
        val rad = Math.toRadians((angle - 90f).toDouble())
        val labelR = subRadius * 0.62f
        val lx = center.x + (labelR * cos(rad)).toFloat()
        val ly = center.y + (labelR * sin(rad)).toFloat()
        val res = textMeasurer.measure(
            text = label,
            style = TextStyle(
                color = GoldHighlight.copy(alpha = 0.85f),
                fontSize = (subRadius * 0.18f).toSp(),
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.SansSerif
            )
        )
        drawText(
            textLayoutResult = res,
            topLeft = Offset(lx - res.size.width / 2f, ly - res.size.height / 2f)
        )
    }

    // Sub-dial Title ("TEMP", "RAM", "DISK") above center
    val titleRes = textMeasurer.measure(
        text = title,
        style = TextStyle(
            color = GoldBright.copy(alpha = 0.92f),
            fontSize = (subRadius * 0.19f).toSp(),
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
    )
    drawText(
        textLayoutResult = titleRes,
        topLeft = Offset(center.x - titleRes.size.width / 2f, center.y - subRadius * 0.34f)
    )

    // Sub-dial Live Value readout at bottom open sector
    val valRes = textMeasurer.measure(
        text = valueText,
        style = TextStyle(
            color = LuminousCream,
            fontSize = (subRadius * 0.22f).toSp(),
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum"
        )
    )
    drawText(
        textLayoutResult = valRes,
        topLeft = Offset(center.x - valRes.size.width / 2f, center.y + subRadius * 0.44f)
    )

    // Animated Sub-dial Gold Indicator Needle
    rotate(degrees = needleAngleDeg, pivot = center) {
        drawLine(
            color = Color.Black.copy(alpha = 0.5f),
            start = Offset(center.x + 1f, center.y + subRadius * 0.16f + 1f),
            end = Offset(center.x + 1f, center.y - subRadius * 0.78f + 1f),
            strokeWidth = (subRadius * 0.055f).coerceAtLeast(1.8f),
            cap = StrokeCap.Round
        )
        drawLine(
            color = GoldHighlight,
            start = Offset(center.x, center.y + subRadius * 0.16f),
            end = Offset(center.x, center.y - subRadius * 0.78f),
            strokeWidth = (subRadius * 0.050f).coerceAtLeast(1.6f),
            cap = StrokeCap.Round
        )
    }
    drawCircle(
        color = GoldBright,
        radius = (subRadius * 0.095f).coerceAtLeast(3f),
        center = center
    )
}
