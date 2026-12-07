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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.SalsaTvApp
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.weather.WeatherPreferencesStore
import ps.salsa.tvlauncher.data.weather.WeatherRepository
import ps.salsa.tvlauncher.ui.theme.CairoFontFamily
import ps.salsa.tvlauncher.ui.theme.KidsLatinFontFamily
import ps.salsa.tvlauncher.ui.weather.WeatherConditionIcon
import ps.salsa.tvlauncher.util.LocaleHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal data class KidsClockPalette(
    val kidsThemeId: KidsThemeId,
    val bezelGradient: List<Color>,
    val bezelOutline: Color,
    val innerRimColor: Color,
    val topButtons: List<Color>,
    val feetColors: List<Color>,
    val screenGradient: List<Color>,
    val screenOutline: Color,
    val digitColors: List<Color>,
    val digitContourColor: Color,
    val digitStickerBorderColor: Color,
    val colonTopColor: Color,
    val colonBottomColor: Color,
    val sunBodyColor: Color,
    val sunRayColor: Color,
    val sunCheekColor: Color,
    val moonBodyColor: Color,
    val moonOutlineColor: Color,
    val cloudFillColor: Color,
    val cloudOutlineColor: Color,
    val balloonColors: List<Color>,
    val sparkleColors: List<Color>,
    val stickerColors: List<Color>,
    val footerBgColor: Color,
    val footerBorderColor: Color,
    val footerAccentColor: Color,
    val footerTextColor: Color,
    val centerAtmosphereTint: Color
)

internal fun resolveKidsThemeIdForClockTheme(
    clockThemeId: String,
    activeKidsThemeId: String
): KidsThemeId {
    return when (clockThemeId.trim().lowercase()) {
        "kids_unicorn", "clock_kids_unicorn" -> KidsThemeId.UNICORN
        "kids_garden", "clock_kids_garden" -> KidsThemeId.GARDEN
        "kids_space", "clock_kids_space" -> KidsThemeId.SPACE
        "kids_dino", "clock_kids_dino" -> KidsThemeId.DINO
        else -> KidsThemeId.fromId(activeKidsThemeId)
    }
}

internal fun resolveKidsClockPalette(themeId: KidsThemeId): KidsClockPalette {
    return when (themeId) {
        KidsThemeId.UNICORN -> KidsClockPalette(
            kidsThemeId = KidsThemeId.UNICORN,
            bezelGradient = listOf(
                Color(0xFF91F2E0),
                Color(0xFF9EB9FF),
                Color(0xFFE79FF5),
                Color(0xFFFF96CA)
            ),
            bezelOutline = Color(0xFF5D3A7A),
            innerRimColor = Color.White.copy(alpha = 0.72f),
            topButtons = listOf(Color(0xFF79C7FF), Color(0xFFFFDE63), Color(0xFFFF7A8C)),
            feetColors = listOf(Color(0xFF7AC8FF), Color(0xFFB596FF)),
            screenGradient = listOf(
                Color(0xE8ECE3FF),
                Color(0xE8DFEEFF),
                Color(0xE8FFE7F4)
            ),
            screenOutline = Color(0xFF6A4788),
            digitColors = listOf(
                Color(0xFF73C4FF),
                Color(0xFFFFDE59),
                Color(0xFFFF788A),
                Color(0xFF67E0C1)
            ),
            digitContourColor = Color(0xFF5E437D),
            digitStickerBorderColor = Color.White,
            colonTopColor = Color(0xFFFF788A),
            colonBottomColor = Color(0xFF67E0C1),
            sunBodyColor = Color(0xFFFFE56B),
            sunRayColor = Color(0xFFFFB84D),
            sunCheekColor = Color(0xFFFF8AA4),
            moonBodyColor = Color(0xFFFFF0A6),
            moonOutlineColor = Color(0xFF8C6B48),
            cloudFillColor = Color(0xF5FFFFFF),
            cloudOutlineColor = Color(0xFF8F7EC6),
            balloonColors = listOf(
                Color(0xFFFFDC64),
                Color(0xFF6FE0C2),
                Color(0xFFB991FF),
                Color(0xFFFF7E9D),
                Color(0xFF75C6FF)
            ),
            sparkleColors = listOf(Color(0xFFFFE469), Color(0xFFFF7DB4), Color(0xFF78C8FF)),
            stickerColors = listOf(
                Color(0xFFFFDE59),
                Color(0xFFFF7A8C),
                Color(0xFF75C6FF),
                Color(0xFF6FE0C2)
            ),
            footerBgColor = Color(0xBD3E2052),
            footerBorderColor = Color(0xA6FFFFFF),
            footerAccentColor = Color(0xFFFFE469),
            footerTextColor = Color.White,
            centerAtmosphereTint = Color(0x2836194D)
        )

        KidsThemeId.GARDEN -> KidsClockPalette(
            kidsThemeId = KidsThemeId.GARDEN,
            bezelGradient = listOf(
                Color(0xFFFFB796),
                Color(0xFFFF9CC3),
                Color(0xFFC59BFF),
                Color(0xFF7BE4BF)
            ),
            bezelOutline = Color(0xFF632B49),
            innerRimColor = Color(0xFFFFF7F2).copy(alpha = 0.72f),
            topButtons = listOf(Color(0xFFFF8D73), Color(0xFFFFD363), Color(0xFFB68BFF)),
            feetColors = listOf(Color(0xFFFF9F7D), Color(0xFFB48CF2)),
            screenGradient = listOf(
                Color(0xEBFFF0EA),
                Color(0xEBF5EAFF),
                Color(0xEBE8FAF3)
            ),
            screenOutline = Color(0xFF703654),
            digitColors = listOf(
                Color(0xFFFF75B1),
                Color(0xFFFFB556),
                Color(0xFFB487FF),
                Color(0xFF5AD5AA)
            ),
            digitContourColor = Color(0xFF632E4B),
            digitStickerBorderColor = Color(0xFFFFFBF8),
            colonTopColor = Color(0xFFFF8A6F),
            colonBottomColor = Color(0xFFB487FF),
            sunBodyColor = Color(0xFFFFDF63),
            sunRayColor = Color(0xFFFF9A54),
            sunCheekColor = Color(0xFFFF769B),
            moonBodyColor = Color(0xFFFFEEB6),
            moonOutlineColor = Color(0xFF885A4A),
            cloudFillColor = Color(0xF5FFF9F7),
            cloudOutlineColor = Color(0xFFA77BB2),
            balloonColors = listOf(
                Color(0xFFFF9A76),
                Color(0xFFFF75B1),
                Color(0xFFC192FF),
                Color(0xFF64D8B2),
                Color(0xFFFFD363)
            ),
            sparkleColors = listOf(Color(0xFFFFD466), Color(0xFFFF78B4), Color(0xFF7EE6C2)),
            stickerColors = listOf(
                Color(0xFFFFD363),
                Color(0xFFFF75B1),
                Color(0xFF64D8B2),
                Color(0xFFC192FF)
            ),
            footerBgColor = Color(0xC24C2137),
            footerBorderColor = Color(0xB3FFD469),
            footerAccentColor = Color(0xFFFFD469),
            footerTextColor = Color.White,
            centerAtmosphereTint = Color(0x2E3F1C2D)
        )

        KidsThemeId.SPACE -> KidsClockPalette(
            kidsThemeId = KidsThemeId.SPACE,
            bezelGradient = listOf(
                Color(0xFF14C8FF),
                Color(0xFF336BFF),
                Color(0xFF884CFF),
                Color(0xFF00D8FF)
            ),
            bezelOutline = Color(0xFF07113A),
            innerRimColor = Color(0xFF9DF4FF).copy(alpha = 0.78f),
            topButtons = listOf(Color(0xFF20E4FF), Color(0xFFFFD94A), Color(0xFFFF7547)),
            feetColors = listOf(Color(0xFF14BBE4), Color(0xFF7C3AED)),
            screenGradient = listOf(
                Color(0xEC0E2257),
                Color(0xEC181A55),
                Color(0xEC0A1842)
            ),
            screenOutline = Color(0xFF6BEBFF),
            digitColors = listOf(
                Color(0xFF26E8FF),
                Color(0xFFFFD94A),
                Color(0xFFFF7948),
                Color(0xFF43EFA8)
            ),
            digitContourColor = Color(0xFF09143E),
            digitStickerBorderColor = Color.White,
            colonTopColor = Color(0xFF26E8FF),
            colonBottomColor = Color(0xFFFF7948),
            sunBodyColor = Color(0xFFFFE15A),
            sunRayColor = Color(0xFFFF9436),
            sunCheekColor = Color(0xFFFF786C),
            moonBodyColor = Color(0xFFF6F0B2),
            moonOutlineColor = Color(0xFF4E6AC6),
            cloudFillColor = Color(0xE8D8EEFF),
            cloudOutlineColor = Color(0xFF477BE6),
            balloonColors = listOf(
                Color(0xFF22E4FF),
                Color(0xFFFFD84D),
                Color(0xFFFF7348),
                Color(0xFF43EFA8),
                Color(0xFFA78BFA)
            ),
            sparkleColors = listOf(Color(0xFFFFD84D), Color(0xFF22E4FF), Color(0xFFFF825C)),
            stickerColors = listOf(
                Color(0xFFFFD84D),
                Color(0xFF22E4FF),
                Color(0xFFFF7547),
                Color(0xFF43EFA8)
            ),
            footerBgColor = Color(0xCC091338),
            footerBorderColor = Color(0xA64CE6FF),
            footerAccentColor = Color(0xFF2AE8FF),
            footerTextColor = Color.White,
            centerAtmosphereTint = Color(0x36050A22)
        )

        KidsThemeId.DINO -> KidsClockPalette(
            kidsThemeId = KidsThemeId.DINO,
            bezelGradient = listOf(
                Color(0xFF45D4C6),
                Color(0xFF7BE254),
                Color(0xFFFFC54A),
                Color(0xFF49C6F5)
            ),
            bezelOutline = Color(0xFF153D24),
            innerRimColor = Color(0xFFFFFBE6).copy(alpha = 0.72f),
            topButtons = listOf(Color(0xFF4CC2FF), Color(0xFFFFD646), Color(0xFFFF7557)),
            feetColors = listOf(Color(0xFF45D4C6), Color(0xFF6ED44E)),
            screenGradient = listOf(
                Color(0xEBEDFBEB),
                Color(0xEBFFF8E2),
                Color(0xEBE2F7F4)
            ),
            screenOutline = Color(0xFF1F5632),
            digitColors = listOf(
                Color(0xFF42BFFF),
                Color(0xFFFFAD33),
                Color(0xFFFF6A5E),
                Color(0xFF6BD943)
            ),
            digitContourColor = Color(0xFF173D23),
            digitStickerBorderColor = Color.White,
            colonTopColor = Color(0xFF6BD943),
            colonBottomColor = Color(0xFFFF6A5E),
            sunBodyColor = Color(0xFFFFE45E),
            sunRayColor = Color(0xFFFF9D3B),
            sunCheekColor = Color(0xFFFF7E6E),
            moonBodyColor = Color(0xFFFFF2B2),
            moonOutlineColor = Color(0xFF4C7A52),
            cloudFillColor = Color(0xF5F4FFF8),
            cloudOutlineColor = Color(0xFF4D9A74),
            balloonColors = listOf(
                Color(0xFFFFAD33),
                Color(0xFF42BFFF),
                Color(0xFF6BD943),
                Color(0xFFFF6A5E),
                Color(0xFF45D4C6)
            ),
            sparkleColors = listOf(Color(0xFFFFE45E), Color(0xFF6BD943), Color(0xFF42BFFF)),
            stickerColors = listOf(
                Color(0xFFFFD646),
                Color(0xFFFF6A5E),
                Color(0xFF42BFFF),
                Color(0xFF6BD943)
            ),
            footerBgColor = Color(0xC40F3A26),
            footerBorderColor = Color(0xB3FFE042),
            footerAccentColor = Color(0xFFFFE042),
            footerTextColor = Color.White,
            centerAtmosphereTint = Color(0x280D3220)
        )
    }
}

/**
 * Playful Kawaii Alarm Clock screensaver with 4 theme-matched color palettes
 * paired 1-to-1 with the 4 Kids Mode backgrounds (Unicorn, Garden, Space, Dino).
 */
@Composable
internal fun KidsClockScreensaver(
    clockThemeId: String,
    activeKidsThemeId: String = "unicorn",
    activeKidsWallpaperUri: String = "",
    isKidsProfileActive: Boolean = false,
    is24hFormat: Boolean,
    focusRequester: FocusRequester,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        (context.applicationContext as? SalsaTvApp)?.preferences ?: LauncherPreferences(context)
    }
    val lang by prefs.languageFlow.collectAsStateWithLifecycle(initialValue = "system")
    val isClockSecondsEnabled by prefs.isClockSecondsEnabled.collectAsStateWithLifecycle(initialValue = false)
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

    val targetKidsTheme = remember(clockThemeId, activeKidsThemeId) {
        resolveKidsThemeIdForClockTheme(clockThemeId, activeKidsThemeId)
    }
    val kidsSpec = remember(targetKidsTheme) { resolveKidsThemeSpec(targetKidsTheme.id) }
    val palette = remember(targetKidsTheme) { resolveKidsClockPalette(targetKidsTheme) }

    // Respect child's custom or dynamic wallpaper when active theme matches the selected clock theme
    val effectiveCustomWallpaper = remember(
        isKidsProfileActive,
        activeKidsThemeId,
        activeKidsWallpaperUri,
        targetKidsTheme
    ) {
        val activeTheme = KidsThemeId.fromId(activeKidsThemeId)
        if (isKidsProfileActive && activeTheme == targetKidsTheme && activeKidsWallpaperUri.isNotBlank()) {
            activeKidsWallpaperUri
        } else {
            ""
        }
    }

    val formattedWeatherTemp = remember(weatherData.currentTempC, isFahrenheit, lang) {
        WeatherRepository.formatTempWithUnit(weatherData.currentTempC, isFahrenheit, lang)
    }

    var timeStr by remember { mutableStateOf("10:45") }
    var secondsStr by remember { mutableStateOf("00") }
    var amPmStr by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf("") }

    val isArabic = LocaleHelper.isArabicOrRtlLanguage(lang) ||
        LocaleHelper.containsArabicScript(dateStr) ||
        LocaleHelper.containsArabicScript(weatherData.cityName)
    val uiFont = if (isArabic) CairoFontFamily else KidsLatinFontFamily

    LaunchedEffect(is24hFormat, lang, dateFormatStyle) {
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
            }
            delay(1000L)
        }
    }

    val shouldAnimateKidsClock = ps.salsa.tvlauncher.ui.common.rememberShouldAnimateAmbient()
    val floatPhaseState: State<Float>
    val twinklePhaseState: State<Float>
    if (shouldAnimateKidsClock) {
        val infiniteTransition = rememberInfiniteTransition(label = "kids_clock_motion")
        floatPhaseState = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 10_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "kids_clock_float_phase"
        )
        twinklePhaseState = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5_400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "kids_clock_twinkle_phase"
        )
    } else {
        floatPhaseState = remember { mutableFloatStateOf(0f) }
        twinklePhaseState = remember { mutableFloatStateOf(0.5f) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("kids_clock_screensaver_root_${targetKidsTheme.id}")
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
                } else {
                    false
                }
            }
    ) {
        // Layer 1: Authentic Kids Theme Wallpaper (or custom/dynamic Kids wallpaper if configured)
        KidsThemeWallpaperBackdrop(
            spec = kidsSpec,
            customWallpaperUrl = effectiveCustomWallpaper
        )

        // Subtle atmospheric radial tint so the cartoon alarm clock and sky elements stay vivid
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            palette.centerAtmosphereTint,
                            Color.Transparent
                        )
                    )
                )
        )

        // Layer 2: Animated Kawaii Sky Illustrations (Sun, Sleepy Moon, Clouds, Balloons, Stars, Hearts)
        KidsKawaiiSkyCanvas(
            palette = palette,
            floatPhaseState = floatPhaseState,
            twinklePhaseState = twinklePhaseState,
            modifier = Modifier.fillMaxSize()
        )

        // Layer 3: Centerpiece Kawaii Alarm Clock + Footer Date / Weather Pill
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            val baseScaleUnit = min(maxWidth.value, maxHeight.value * 1.62f)
            val clockWidth = (baseScaleUnit * 0.56f).coerceIn(280f, 700f).dp
            val clockHeight = clockWidth * 0.50f
            val digitFontSizeSp = (clockWidth.value * 0.21f).coerceIn(48f, 146f).sp

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                KidsAlarmClockCase(
                    palette = palette,
                    timeStr = timeStr,
                    secondsStr = secondsStr,
                    showSeconds = isClockSecondsEnabled,
                    clockWidth = clockWidth,
                    clockHeight = clockHeight,
                    digitFontSize = digitFontSizeSp,
                    modifier = Modifier.testTag("kids_alarm_clock_bezel_${targetKidsTheme.id}")
                )

                val showDateLine = dateStr.isNotBlank() || (!is24hFormat && amPmStr.isNotBlank())
                if (showDateLine || isWeatherEnabled) {
                    Spacer(modifier = Modifier.height((clockHeight * 0.08f).coerceIn(12.dp, 24.dp)))
                    KidsClockInfoPill(
                        palette = palette,
                        dateStr = dateStr,
                        amPmStr = amPmStr,
                        is24hFormat = is24hFormat,
                        isWeatherEnabled = isWeatherEnabled,
                        weatherData = weatherData,
                        formattedTemp = formattedWeatherTemp,
                        uiFont = uiFont
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(50))
                    .background(palette.footerBgColor)
                    .border(1.dp, palette.footerBorderColor.copy(alpha = 0.45f), RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 6.dp)
            ) {
                Text(
                    text = stringResource(R.string.ambient_press_any_key),
                    color = palette.footerTextColor.copy(alpha = 0.88f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = uiFont
                )
            }
        }
    }
}

@Composable
private fun KidsAlarmClockCase(
    palette: KidsClockPalette,
    timeStr: String,
    secondsStr: String,
    showSeconds: Boolean,
    clockWidth: Dp,
    clockHeight: Dp,
    digitFontSize: TextUnit,
    modifier: Modifier = Modifier
) {
    val cleanDigits = remember(timeStr) {
        val parts = timeStr.split(":")
        val left = parts.getOrNull(0)?.padStart(2, '0')?.take(2) ?: "10"
        val right = parts.getOrNull(1)?.padStart(2, '0')?.take(2) ?: "45"
        listOf(left[0].toString(), left[1].toString(), right[0].toString(), right[1].toString())
    }
    val outerBezelCorner = (clockHeight * 0.25f).coerceIn(28.dp, 76.dp)
    val innerBezelPadH = (clockWidth * 0.082f).coerceIn(18.dp, 54.dp)
    val innerBezelPadV = (clockHeight * 0.145f).coerceIn(16.dp, 48.dp)
    val screenCorner = (clockHeight * 0.18f).coerceIn(20.dp, 52.dp)
    val topButtonHeight = (clockHeight * 0.085f).coerceIn(12.dp, 26.dp)
    val footHeight = (clockHeight * 0.075f).coerceIn(10.dp, 22.dp)
    val bezelStroke = (clockWidth * 0.007f).coerceIn(2.5.dp, 5.dp)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top tactile alarm buttons (3 colorful pill caps sitting flush on bezel top)
        Row(
            modifier = Modifier.width(clockWidth * 0.64f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            KidsClockTopButton(
                color = palette.topButtons[0],
                outlineColor = palette.bezelOutline,
                width = clockWidth * 0.12f,
                height = topButtonHeight * 0.85f
            )
            KidsClockTopButton(
                color = palette.topButtons[1],
                outlineColor = palette.bezelOutline,
                width = clockWidth * 0.34f,
                height = topButtonHeight
            )
            KidsClockTopButton(
                color = palette.topButtons[2],
                outlineColor = palette.bezelOutline,
                width = clockWidth * 0.12f,
                height = topButtonHeight * 0.85f
            )
        }

        // Main chunky gradient bezel + corner stickers + inset display screen
        Box(
            modifier = Modifier
                .width(clockWidth)
                .height(clockHeight)
                .offset(y = (-3).dp)
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(outerBezelCorner),
                    ambientColor = palette.bezelOutline.copy(alpha = 0.55f),
                    spotColor = palette.bezelOutline.copy(alpha = 0.65f)
                )
                .clip(RoundedCornerShape(outerBezelCorner))
                .background(Brush.horizontalGradient(palette.bezelGradient))
                .border(bezelStroke, palette.bezelOutline, RoundedCornerShape(outerBezelCorner))
        ) {
            // Soft inner specular rim & glossy bezel sheen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bezelStroke)
                    .clip(RoundedCornerShape((outerBezelCorner - bezelStroke).coerceAtLeast(16.dp)))
                    .border(2.dp, palette.innerRimColor, RoundedCornerShape((outerBezelCorner - bezelStroke).coerceAtLeast(16.dp)))
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = 0.32f),
                            0.28f to Color.Transparent,
                            0.85f to Color.Black.copy(alpha = 0.08f),
                            1.0f to Color.Black.copy(alpha = 0.15f)
                        )
                    )
            )

            // Cute bezel corner stickers (stars & hearts matching reference artwork)
            KidsBezelStickersCanvas(
                palette = palette,
                modifier = Modifier.fillMaxSize()
            )

            // Inset rounded glass screen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = innerBezelPadH, vertical = innerBezelPadV)
                    .clip(RoundedCornerShape(screenCorner))
                    .background(Brush.verticalGradient(palette.screenGradient))
                    .border(
                        width = (bezelStroke * 0.85f).coerceAtLeast(2.dp),
                        color = palette.screenOutline,
                        shape = RoundedCornerShape(screenCorner)
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Top screen gloss highlight
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.09f),
                                0.14f to Color.White.copy(alpha = 0.22f),
                                0.5f to Color.Transparent
                            )
                        )
                )

                // Always keep digital clock digits left-to-right even in RTL Arabic UI
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp)
                    ) {
                        KidsBubblyDigit(
                            text = cleanDigits[0],
                            fontSize = digitFontSize,
                            fillColor = palette.digitColors[0],
                            stickerBorderColor = palette.digitStickerBorderColor,
                            contourColor = palette.digitContourColor
                        )
                        KidsBubblyDigit(
                            text = cleanDigits[1],
                            fontSize = digitFontSize,
                            fillColor = palette.digitColors[1],
                            stickerBorderColor = palette.digitStickerBorderColor,
                            contourColor = palette.digitContourColor
                        )

                        // Double colorful rounded colon dots
                        KidsClockColonDots(
                            topColor = palette.colonTopColor,
                            bottomColor = palette.colonBottomColor,
                            stickerBorderColor = palette.digitStickerBorderColor,
                            contourColor = palette.digitContourColor,
                            dotSize = (clockHeight * 0.115f).coerceIn(14.dp, 36.dp),
                            modifier = Modifier.padding(horizontal = (clockWidth * 0.014f).coerceIn(4.dp, 12.dp))
                        )

                        KidsBubblyDigit(
                            text = cleanDigits[2],
                            fontSize = digitFontSize,
                            fillColor = palette.digitColors[2],
                            stickerBorderColor = palette.digitStickerBorderColor,
                            contourColor = palette.digitContourColor
                        )
                        KidsBubblyDigit(
                            text = cleanDigits[3],
                            fontSize = digitFontSize,
                            fillColor = palette.digitColors[3],
                            stickerBorderColor = palette.digitStickerBorderColor,
                            contourColor = palette.digitContourColor
                        )
                    }
                }

                if (showSeconds) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 14.dp, bottom = 10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(palette.footerBgColor.copy(alpha = 0.85f))
                                .border(1.5.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(50))
                                .padding(horizontal = 9.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = secondsStr,
                                color = palette.footerAccentColor,
                                fontSize = (digitFontSize.value * 0.18f).coerceIn(12f, 24f).sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = KidsLatinFontFamily
                            )
                        }
                    }
                }
            }
        }

        // Bottom rounded clock feet
        Row(
            modifier = Modifier
                .width(clockWidth * 0.66f)
                .offset(y = (-6).dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            KidsClockFoot(
                color = palette.feetColors[0],
                outlineColor = palette.bezelOutline,
                width = clockWidth * 0.125f,
                height = footHeight
            )
            KidsClockFoot(
                color = palette.feetColors[1],
                outlineColor = palette.bezelOutline,
                width = clockWidth * 0.125f,
                height = footHeight
            )
        }
    }
}

@Composable
private fun KidsClockTopButton(
    color: Color,
    outlineColor: Color,
    width: Dp,
    height: Dp
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        color.copy(alpha = 0.92f),
                        color
                    )
                )
            )
            .border(
                width = 2.5.dp,
                color = outlineColor,
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 3.dp, bottomEnd = 3.dp)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((height * 0.36f).coerceAtLeast(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.48f))
        )
    }
}

@Composable
private fun KidsClockFoot(
    color: Color,
    outlineColor: Color,
    width: Dp,
    height: Dp
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 12.dp, bottomEnd = 12.dp))
            .background(color)
            .border(
                width = 2.5.dp,
                color = outlineColor,
                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 12.dp, bottomEnd = 12.dp)
            )
    )
}

@Composable
private fun KidsBubblyDigit(
    text: String,
    fontSize: TextUnit,
    fillColor: Color,
    stickerBorderColor: Color,
    contourColor: Color
) {
    val density = LocalDensity.current
    val outerStrokePx = with(density) { (fontSize.toDp() * 0.165f).toPx().coerceIn(8f, 28f) }
    val innerWhitePx = outerStrokePx * 0.72f
    val baseStyle = TextStyle(
        fontFamily = KidsLatinFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = fontSize,
        letterSpacing = (-2).sp
    )

    Box(contentAlignment = Alignment.Center) {
        // Layer 1: Dark/theme outer contour + drop shadow
        Text(
            text = text,
            color = contourColor,
            maxLines = 1,
            style = baseStyle.copy(
                drawStyle = Stroke(
                    width = outerStrokePx,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                ),
                shadow = Shadow(
                    color = contourColor.copy(alpha = 0.42f),
                    offset = Offset(0f, outerStrokePx * 0.25f),
                    blurRadius = outerStrokePx * 0.55f
                )
            )
        )
        // Layer 2: Puffy white sticker border
        Text(
            text = text,
            color = stickerBorderColor,
            maxLines = 1,
            style = baseStyle.copy(
                drawStyle = Stroke(
                    width = innerWhitePx,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                )
            )
        )
        // Layer 3: Candy digit fill
        Text(
            text = text,
            color = fillColor,
            maxLines = 1,
            style = baseStyle
        )
    }
}

@Composable
private fun KidsClockColonDots(
    topColor: Color,
    bottomColor: Color,
    stickerBorderColor: Color,
    contourColor: Color,
    dotSize: Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy((dotSize * 0.52f).coerceIn(6.dp, 20.dp)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        listOf(topColor, bottomColor).forEach { dotColor ->
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(contourColor)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(stickerBorderColor)
                    .padding((dotSize * 0.16f).coerceIn(2.dp, 5.dp))
                    .clip(CircleShape)
                    .background(dotColor),
                contentAlignment = Alignment.TopStart
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = (dotSize * 0.14f), top = (dotSize * 0.12f))
                        .size((dotSize * 0.22f).coerceIn(2.dp, 6.dp))
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.65f))
                )
            }
        }
    }
}

@Composable
private fun KidsClockInfoPill(
    palette: KidsClockPalette,
    dateStr: String,
    amPmStr: String,
    is24hFormat: Boolean,
    isWeatherEnabled: Boolean,
    weatherData: ps.salsa.tvlauncher.data.weather.WeatherData,
    formattedTemp: String,
    uiFont: FontFamily
) {
    Row(
        modifier = Modifier
            .testTag("kids_clock_info_pill")
            .clip(RoundedCornerShape(50))
            .background(palette.footerBgColor)
            .border(1.5.dp, palette.footerBorderColor, RoundedCornerShape(50))
            .padding(horizontal = 20.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!is24hFormat && amPmStr.isNotBlank()) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(palette.footerAccentColor.copy(alpha = 0.22f))
                    .border(1.dp, palette.footerAccentColor.copy(alpha = 0.6f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text(
                    text = amPmStr,
                    color = palette.footerAccentColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = uiFont
                )
            }
        }

        if (dateStr.isNotBlank()) {
            Text(
                text = dateStr,
                color = palette.footerTextColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = uiFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isWeatherEnabled) {
            if (dateStr.isNotBlank() || (!is24hFormat && amPmStr.isNotBlank())) {
                Box(
                    modifier = Modifier
                        .size(width = 1.5.dp, height = 18.dp)
                        .background(palette.footerTextColor.copy(alpha = 0.35f))
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.testTag("kids_clock_weather_badge")
            ) {
                WeatherConditionIcon(
                    condition = weatherData.conditionType,
                    modifier = Modifier.size(22.dp)
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = formattedTemp,
                        color = palette.footerAccentColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = KidsLatinFontFamily
                    )
                }
                if (weatherData.cityName.isNotBlank()) {
                    Text(
                        text = weatherData.cityName,
                        color = palette.footerTextColor.copy(alpha = 0.90f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = uiFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun KidsBezelStickersCanvas(
    palette: KidsClockPalette,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = min(w, h) * 0.044f
        // Top-left star & mini heart
        drawKawaiiStar(
            center = Offset(w * 0.048f, h * 0.16f),
            radius = s * 0.95f,
            fill = palette.stickerColors[0],
            outline = palette.bezelOutline
        )
        drawKawaiiHeart(
            center = Offset(w * 0.095f, h * 0.088f),
            sizePx = s * 0.92f,
            fill = palette.stickerColors[1],
            outline = palette.bezelOutline
        )
        // Top-right mini star & heart
        drawKawaiiStar(
            center = Offset(w * 0.90f, h * 0.088f),
            radius = s * 0.72f,
            fill = palette.stickerColors[0],
            outline = palette.bezelOutline
        )
        drawKawaiiHeart(
            center = Offset(w * 0.952f, h * 0.165f),
            sizePx = s * 1.05f,
            fill = palette.stickerColors[2],
            outline = palette.bezelOutline
        )
        // Bottom-left heart & mini star
        drawKawaiiHeart(
            center = Offset(w * 0.052f, h * 0.82f),
            sizePx = s * 1.05f,
            fill = palette.stickerColors[1],
            outline = palette.bezelOutline
        )
        drawKawaiiStar(
            center = Offset(w * 0.10f, h * 0.905f),
            radius = s * 0.75f,
            fill = palette.stickerColors[0],
            outline = palette.bezelOutline
        )
        // Bottom-right heart & mini star
        drawKawaiiHeart(
            center = Offset(w * 0.948f, h * 0.82f),
            sizePx = s * 1.05f,
            fill = palette.stickerColors[3],
            outline = palette.bezelOutline
        )
        drawKawaiiStar(
            center = Offset(w * 0.90f, h * 0.905f),
            radius = s * 0.72f,
            fill = palette.stickerColors[2],
            outline = palette.bezelOutline
        )
        // Small accent stars on left/right edges
        drawKawaiiStar(
            center = Offset(w * 0.036f, h * 0.56f),
            radius = s * 0.62f,
            fill = palette.stickerColors[2],
            outline = palette.bezelOutline
        )
        drawKawaiiStar(
            center = Offset(w * 0.964f, h * 0.34f),
            radius = s * 0.62f,
            fill = palette.stickerColors[1],
            outline = palette.bezelOutline
        )
    }
}

private val KIDS_SKY_STARS = arrayOf(
    floatArrayOf(0.27f, 0.075f, 0.019f),
    floatArrayOf(0.45f, 0.068f, 0.013f),
    floatArrayOf(0.15f, 0.37f, 0.016f),
    floatArrayOf(0.045f, 0.46f, 0.018f),
    floatArrayOf(0.84f, 0.38f, 0.018f),
    floatArrayOf(0.96f, 0.43f, 0.015f),
    floatArrayOf(0.18f, 0.81f, 0.014f),
    floatArrayOf(0.485f, 0.885f, 0.020f),
    floatArrayOf(0.655f, 0.895f, 0.015f),
    floatArrayOf(0.76f, 0.855f, 0.013f)
)

private val KIDS_SKY_HEARTS = arrayOf(
    floatArrayOf(0.385f, 0.135f, 0.018f),
    floatArrayOf(0.73f, 0.16f, 0.021f),
    floatArrayOf(0.145f, 0.56f, 0.018f),
    floatArrayOf(0.915f, 0.50f, 0.018f),
    floatArrayOf(0.235f, 0.895f, 0.020f),
    floatArrayOf(0.82f, 0.84f, 0.018f)
)

private val KIDS_SKY_SPARKLES = arrayOf(
    floatArrayOf(0.285f, 0.165f, 0.014f),
    floatArrayOf(0.79f, 0.08f, 0.016f),
    floatArrayOf(0.185f, 0.75f, 0.015f),
    floatArrayOf(0.815f, 0.61f, 0.015f)
)

@Composable
private fun KidsKawaiiSkyCanvas(
    palette: KidsClockPalette,
    floatPhaseState: State<Float>,
    twinklePhaseState: State<Float>,
    modifier: Modifier = Modifier
) {
    val scratchPath = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val unit = min(w, h)
        val floatPhase = floatPhaseState.value
        val twinklePhase = twinklePhaseState.value

        val slowBobY = sin(floatPhase) * unit * 0.016f
        val altBobY = cos(floatPhase) * unit * 0.015f
        val driftX = sin(floatPhase * 0.5f) * unit * 0.014f

        // Upper-center fluffy cloud + purple/theme balloon
        drawFluffyCloud(
            center = Offset(w * 0.59f + driftX * 0.6f, h * 0.12f + altBobY * 0.4f),
            widthPx = unit * 0.16f,
            fill = palette.cloudFillColor,
            outline = palette.cloudOutlineColor,
            scratchPath = scratchPath
        )
        drawKawaiiBalloon(
            center = Offset(w * 0.655f + driftX * 0.6f, h * 0.078f + slowBobY * 0.8f),
            radiusPx = unit * 0.036f,
            fill = palette.balloonColors[2],
            outline = palette.bezelOutline,
            scratchPath = scratchPath
        )

        // Top-left Smiling Sun + fluffy cloud overlapping edge
        val sunCenter = Offset(w * 0.145f, h * 0.195f + slowBobY * 0.55f)
        drawSmilingSun(
            center = sunCenter,
            radiusPx = unit * 0.072f,
            rotationDeg = sin(floatPhase) * 6f,
            palette = palette,
            scratchPath = scratchPath
        )
        drawFluffyCloud(
            center = Offset(w * 0.06f - driftX * 0.5f, h * 0.315f),
            widthPx = unit * 0.17f,
            fill = palette.cloudFillColor,
            outline = palette.cloudOutlineColor,
            scratchPath = scratchPath
        )

        // Top-right Sleepy Crescent Moon + cloud resting underneath
        val moonCenter = Offset(w * 0.86f, h * 0.185f + altBobY * 0.55f)
        drawSleepyMoon(
            center = moonCenter,
            radiusPx = unit * 0.072f,
            palette = palette,
            scratchPath = scratchPath
        )
        drawFluffyCloud(
            center = Offset(w * 0.955f + driftX * 0.4f, h * 0.275f),
            widthPx = unit * 0.165f,
            fill = palette.cloudFillColor,
            outline = palette.cloudOutlineColor,
            scratchPath = scratchPath
        )

        // Left side cloud + floating balloons
        drawFluffyCloud(
            center = Offset(w * 0.115f + driftX * 0.4f, h * 0.605f),
            widthPx = unit * 0.155f,
            fill = palette.cloudFillColor,
            outline = palette.cloudOutlineColor,
            scratchPath = scratchPath
        )
        drawKawaiiBalloon(
            center = Offset(w * 0.095f, h * 0.60f + slowBobY),
            radiusPx = unit * 0.042f,
            fill = palette.balloonColors[0],
            outline = palette.bezelOutline,
            scratchPath = scratchPath
        )
        drawKawaiiBalloon(
            center = Offset(w * 0.145f, h * 0.69f + altBobY),
            radiusPx = unit * 0.040f,
            fill = palette.balloonColors[1],
            outline = palette.bezelOutline,
            scratchPath = scratchPath
        )

        // Right side cloud + floating balloons
        drawFluffyCloud(
            center = Offset(w * 0.895f - driftX * 0.4f, h * 0.575f),
            widthPx = unit * 0.145f,
            fill = palette.cloudFillColor,
            outline = palette.cloudOutlineColor,
            scratchPath = scratchPath
        )
        drawKawaiiBalloon(
            center = Offset(w * 0.905f, h * 0.635f + slowBobY * 0.9f),
            radiusPx = unit * 0.044f,
            fill = palette.balloonColors[3],
            outline = palette.bezelOutline,
            scratchPath = scratchPath
        )
        drawKawaiiBalloon(
            center = Offset(w * 0.862f, h * 0.725f + altBobY * 0.9f),
            radiusPx = unit * 0.040f,
            fill = palette.balloonColors[4],
            outline = palette.bezelOutline,
            scratchPath = scratchPath
        )

        // Bottom fluffy corner clouds
        drawFluffyCloud(
            center = Offset(w * 0.10f, h * 0.93f),
            widthPx = unit * 0.27f,
            fill = palette.cloudFillColor,
            outline = palette.cloudOutlineColor,
            scratchPath = scratchPath
        )
        drawFluffyCloud(
            center = Offset(w * 0.90f, h * 0.92f),
            widthPx = unit * 0.26f,
            fill = palette.cloudFillColor,
            outline = palette.cloudOutlineColor,
            scratchPath = scratchPath
        )
        drawFluffyCloud(
            center = Offset(w * 0.335f + driftX * 0.4f, h * 0.90f),
            widthPx = unit * 0.105f,
            fill = palette.cloudFillColor,
            outline = palette.cloudOutlineColor,
            scratchPath = scratchPath
        )

        // Twinkling 4-point sparkles, outlined stars & hearts scattered cleanly in perimeter
        for (idx in KIDS_SKY_STARS.indices) {
            val s = KIDS_SKY_STARS[idx]
            val pulse = 0.72f + 0.28f * sin(twinklePhase + idx * 0.9f)
            drawKawaiiStar(
                center = Offset(w * s[0], h * s[1]),
                radius = unit * s[2] * pulse,
                fill = palette.sparkleColors[idx % palette.sparkleColors.size],
                outline = palette.bezelOutline,
                scratchPath = scratchPath
            )
        }

        for (idx in KIDS_SKY_HEARTS.indices) {
            val ht = KIDS_SKY_HEARTS[idx]
            drawKawaiiHeart(
                center = Offset(w * ht[0], h * ht[1]),
                sizePx = unit * ht[2],
                fill = palette.balloonColors[(idx + 1) % palette.balloonColors.size],
                outline = palette.bezelOutline,
                scratchPath = scratchPath
            )
        }

        for (idx in KIDS_SKY_SPARKLES.indices) {
            val sp = KIDS_SKY_SPARKLES[idx]
            val twinkleAlpha = 0.55f + 0.45f * cos(twinklePhase + idx * 1.4f)
            drawFourPointSparkle(
                center = Offset(w * sp[0], h * sp[1]),
                radius = unit * sp[2],
                color = palette.sparkleColors[idx % palette.sparkleColors.size].copy(alpha = twinkleAlpha),
                scratchPath = scratchPath
            )
        }
    }
}

private fun DrawScope.drawSmilingSun(
    center: Offset,
    radiusPx: Float,
    rotationDeg: Float,
    palette: KidsClockPalette,
    scratchPath: Path
) {
    val rayCount = 10
    val rayOuterR = radiusPx * 1.38f
    val rayInnerR = radiusPx * 0.94f
    rotate(degrees = rotationDeg, pivot = center) {
        scratchPath.reset()
        for (i in 0 until rayCount) {
            val aMid = (i * 2.0 * PI / rayCount).toFloat()
            val aLeft = aMid - (PI / rayCount * 0.52).toFloat()
            val aRight = aMid + (PI / rayCount * 0.52).toFloat()
            scratchPath.moveTo(center.x + cos(aLeft) * rayInnerR, center.y + sin(aLeft) * rayInnerR)
            scratchPath.lineTo(center.x + cos(aMid) * rayOuterR, center.y + sin(aMid) * rayOuterR)
            scratchPath.lineTo(center.x + cos(aRight) * rayInnerR, center.y + sin(aRight) * rayInnerR)
            scratchPath.close()
        }
        drawPath(path = scratchPath, color = palette.sunRayColor, style = Fill)
        drawPath(
            path = scratchPath,
            color = palette.bezelOutline.copy(alpha = 0.65f),
            style = Stroke(width = (radiusPx * 0.06f).coerceAtLeast(2f), join = StrokeJoin.Round)
        )
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFCE0), palette.sunBodyColor, palette.sunRayColor),
            center = Offset(center.x - radiusPx * 0.22f, center.y - radiusPx * 0.25f),
            radius = radiusPx * 1.3f
        ),
        radius = radiusPx,
        center = center
    )
    drawCircle(
        color = palette.bezelOutline.copy(alpha = 0.65f),
        radius = radiusPx,
        center = center,
        style = Stroke(width = (radiusPx * 0.06f).coerceAtLeast(2f))
    )

    // Rosy cheeks
    drawCircle(
        color = palette.sunCheekColor.copy(alpha = 0.72f),
        radius = radiusPx * 0.14f,
        center = Offset(center.x - radiusPx * 0.36f, center.y + radiusPx * 0.14f)
    )
    drawCircle(
        color = palette.sunCheekColor.copy(alpha = 0.72f),
        radius = radiusPx * 0.14f,
        center = Offset(center.x + radiusPx * 0.36f, center.y + radiusPx * 0.14f)
    )
    // Cute eyes + smile
    drawCircle(
        color = palette.bezelOutline,
        radius = radiusPx * 0.085f,
        center = Offset(center.x - radiusPx * 0.24f, center.y - radiusPx * 0.06f)
    )
    drawCircle(
        color = palette.bezelOutline,
        radius = radiusPx * 0.085f,
        center = Offset(center.x + radiusPx * 0.24f, center.y - radiusPx * 0.06f)
    )
    scratchPath.reset()
    scratchPath.moveTo(center.x - radiusPx * 0.14f, center.y + radiusPx * 0.14f)
    scratchPath.quadraticTo(center.x, center.y + radiusPx * 0.32f, center.x + radiusPx * 0.14f, center.y + radiusPx * 0.14f)
    drawPath(
        path = scratchPath,
        color = palette.bezelOutline,
        style = Stroke(width = (radiusPx * 0.065f).coerceAtLeast(2f), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawSleepyMoon(
    center: Offset,
    radiusPx: Float,
    palette: KidsClockPalette,
    scratchPath: Path
) {
    scratchPath.reset()
    val outer = Rect(
        left = center.x - radiusPx,
        top = center.y - radiusPx,
        right = center.x + radiusPx,
        bottom = center.y + radiusPx
    )
    scratchPath.arcTo(outer, startAngleDegrees = -78f, sweepAngleDegrees = 235f, forceMoveTo = true)
    val innerOffset = Offset(center.x - radiusPx * 0.42f, center.y - radiusPx * 0.12f)
    val innerR = radiusPx * 0.78f
    scratchPath.quadraticTo(
        innerOffset.x + innerR * 0.55f,
        innerOffset.y + innerR * 0.95f,
        center.x + cos(-78.0 * PI / 180.0).toFloat() * radiusPx,
        center.y + sin(-78.0 * PI / 180.0).toFloat() * radiusPx
    )
    scratchPath.close()
    drawPath(path = scratchPath, color = palette.moonBodyColor, style = Fill)
    drawPath(
        path = scratchPath,
        color = palette.moonOutlineColor,
        style = Stroke(width = (radiusPx * 0.065f).coerceAtLeast(2f), join = StrokeJoin.Round)
    )

    // Sleepy curved eyelids + rosy cheek + calm smile
    val faceX = center.x + radiusPx * 0.25f
    val faceY = center.y + radiusPx * 0.12f
    val strokeW = (radiusPx * 0.055f).coerceAtLeast(1.8f)
    val faceStroke = Stroke(width = strokeW, cap = StrokeCap.Round)

    scratchPath.reset()
    scratchPath.moveTo(faceX - radiusPx * 0.22f, faceY - radiusPx * 0.06f)
    scratchPath.quadraticTo(faceX - radiusPx * 0.12f, faceY + radiusPx * 0.05f, faceX - radiusPx * 0.02f, faceY - radiusPx * 0.06f)
    scratchPath.moveTo(faceX + radiusPx * 0.08f, faceY - radiusPx * 0.06f)
    scratchPath.quadraticTo(faceX + radiusPx * 0.18f, faceY + radiusPx * 0.05f, faceX + radiusPx * 0.28f, faceY - radiusPx * 0.06f)
    scratchPath.moveTo(faceX - radiusPx * 0.05f, faceY + radiusPx * 0.14f)
    scratchPath.quadraticTo(faceX + radiusPx * 0.04f, faceY + radiusPx * 0.23f, faceX + radiusPx * 0.13f, faceY + radiusPx * 0.14f)
    drawPath(scratchPath, palette.moonOutlineColor, style = faceStroke)
    drawCircle(
        color = palette.sunCheekColor.copy(alpha = 0.65f),
        radius = radiusPx * 0.10f,
        center = Offset(faceX + radiusPx * 0.22f, faceY + radiusPx * 0.12f)
    )
}

private fun DrawScope.drawFluffyCloud(
    center: Offset,
    widthPx: Float,
    fill: Color,
    outline: Color,
    scratchPath: Path
) {
    val h = widthPx * 0.44f
    scratchPath.reset()
    scratchPath.addRoundRect(
        RoundRect(
            left = center.x - widthPx * 0.46f,
            top = center.y - h * 0.16f,
            right = center.x + widthPx * 0.46f,
            bottom = center.y + h * 0.55f,
            cornerRadius = CornerRadius(h * 0.45f, h * 0.45f)
        )
    )
    scratchPath.addOval(
        Rect(
            center.x - widthPx * 0.36f,
            center.y - h * 0.52f,
            center.x - widthPx * 0.04f,
            center.y + h * 0.24f
        )
    )
    scratchPath.addOval(
        Rect(
            center.x - widthPx * 0.16f,
            center.y - h * 0.78f,
            center.x + widthPx * 0.24f,
            center.y + h * 0.22f
        )
    )
    scratchPath.addOval(
        Rect(
            center.x + widthPx * 0.10f,
            center.y - h * 0.46f,
            center.x + widthPx * 0.42f,
            center.y + h * 0.26f
        )
    )
    drawPath(
        path = scratchPath,
        color = outline.copy(alpha = 0.72f),
        style = Stroke(width = (widthPx * 0.036f).coerceAtLeast(2f), join = StrokeJoin.Round)
    )
    drawPath(path = scratchPath, color = fill, style = Fill)
}

private fun DrawScope.drawKawaiiBalloon(
    center: Offset,
    radiusPx: Float,
    fill: Color,
    outline: Color,
    scratchPath: Path
) {
    // Curved string
    scratchPath.reset()
    val top = center.y + radiusPx * 1.15f
    scratchPath.moveTo(center.x, top)
    scratchPath.cubicTo(
        center.x - radiusPx * 0.28f,
        top + radiusPx * 0.75f,
        center.x + radiusPx * 0.28f,
        top + radiusPx * 1.55f,
        center.x - radiusPx * 0.05f,
        top + radiusPx * 2.35f
    )
    drawPath(
        path = scratchPath,
        color = outline.copy(alpha = 0.60f),
        style = Stroke(width = (radiusPx * 0.08f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
    )

    // Knot triangle
    scratchPath.reset()
    scratchPath.moveTo(center.x, center.y + radiusPx * 1.04f)
    scratchPath.lineTo(center.x - radiusPx * 0.16f, center.y + radiusPx * 1.24f)
    scratchPath.lineTo(center.x + radiusPx * 0.16f, center.y + radiusPx * 1.24f)
    scratchPath.close()
    drawPath(path = scratchPath, color = fill, style = Fill)
    drawPath(
        path = scratchPath,
        color = outline.copy(alpha = 0.75f),
        style = Stroke(width = (radiusPx * 0.07f).coerceAtLeast(1.6f), join = StrokeJoin.Round)
    )

    // Balloon body oval + shine highlight
    val rect = Rect(
        left = center.x - radiusPx * 0.88f,
        top = center.y - radiusPx * 1.08f,
        right = center.x + radiusPx * 0.88f,
        bottom = center.y + radiusPx * 1.06f
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.45f), fill, fill),
            center = Offset(center.x - radiusPx * 0.25f, center.y - radiusPx * 0.35f),
            radius = radiusPx * 1.3f
        ),
        topLeft = rect.topLeft,
        size = rect.size
    )
    drawOval(
        color = outline.copy(alpha = 0.75f),
        topLeft = rect.topLeft,
        size = rect.size,
        style = Stroke(width = (radiusPx * 0.08f).coerceAtLeast(2f))
    )
    drawOval(
        color = Color.White.copy(alpha = 0.58f),
        topLeft = Offset(center.x - radiusPx * 0.46f, center.y - radiusPx * 0.72f),
        size = Size(radiusPx * 0.26f, radiusPx * 0.44f)
    )
}

private fun DrawScope.drawKawaiiStar(
    center: Offset,
    radius: Float,
    fill: Color,
    outline: Color,
    scratchPath: Path = Path()
) {
    if (radius <= 1f) return
    scratchPath.reset()
    val inner = radius * 0.46f
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else inner
        val angle = (-PI / 2.0) + i * PI / 5.0
        val x = center.x + cos(angle).toFloat() * r
        val y = center.y + sin(angle).toFloat() * r
        if (i == 0) scratchPath.moveTo(x, y) else scratchPath.lineTo(x, y)
    }
    scratchPath.close()
    drawPath(path = scratchPath, color = fill, style = Fill)
    drawPath(
        path = scratchPath,
        color = outline.copy(alpha = 0.72f),
        style = Stroke(width = (radius * 0.14f).coerceAtLeast(1.5f), join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawKawaiiHeart(
    center: Offset,
    sizePx: Float,
    fill: Color,
    outline: Color,
    scratchPath: Path = Path()
) {
    if (sizePx <= 1f) return
    val topY = center.y - sizePx * 0.22f
    scratchPath.reset()
    scratchPath.moveTo(center.x, center.y + sizePx * 0.62f)
    scratchPath.cubicTo(
        center.x - sizePx * 0.95f,
        center.y + sizePx * 0.08f,
        center.x - sizePx * 0.72f,
        topY - sizePx * 0.62f,
        center.x,
        topY
    )
    scratchPath.cubicTo(
        center.x + sizePx * 0.72f,
        topY - sizePx * 0.62f,
        center.x + sizePx * 0.95f,
        center.y + sizePx * 0.08f,
        center.x,
        center.y + sizePx * 0.62f
    )
    scratchPath.close()
    drawPath(path = scratchPath, color = fill, style = Fill)
    drawPath(
        path = scratchPath,
        color = outline.copy(alpha = 0.72f),
        style = Stroke(width = (sizePx * 0.12f).coerceAtLeast(1.5f), join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawFourPointSparkle(
    center: Offset,
    radius: Float,
    color: Color,
    scratchPath: Path
) {
    if (radius <= 1f) return
    val inner = radius * 0.24f
    scratchPath.reset()
    scratchPath.moveTo(center.x, center.y - radius)
    scratchPath.lineTo(center.x + inner, center.y - inner)
    scratchPath.lineTo(center.x + radius, center.y)
    scratchPath.lineTo(center.x + inner, center.y + inner)
    scratchPath.lineTo(center.x, center.y + radius)
    scratchPath.lineTo(center.x - inner, center.y + inner)
    scratchPath.lineTo(center.x - radius, center.y)
    scratchPath.lineTo(center.x - inner, center.y - inner)
    scratchPath.close()
    drawPath(path = scratchPath, color = color, style = Fill)
}
