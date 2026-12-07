package ps.salsa.tvlauncher.ui.weather

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import ps.salsa.tvlauncher.data.weather.DailyForecastItem
import ps.salsa.tvlauncher.data.weather.HourlyTempPoint
import ps.salsa.tvlauncher.data.weather.PressureTrend
import ps.salsa.tvlauncher.data.weather.WeatherAlert
import ps.salsa.tvlauncher.data.weather.WeatherConditionType
import ps.salsa.tvlauncher.data.weather.WeatherData
import ps.salsa.tvlauncher.data.weather.WeatherLocalizedStrings
import ps.salsa.tvlauncher.data.weather.WeatherRepository
import ps.salsa.tvlauncher.ui.home.AtmosphericParticleOverlay
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentGoldRadiant
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val WeatherGlassDayTop = Color(0xFF0C2754)
internal val WeatherGlassDayBottom = Color(0xFF071B3E)
internal val WeatherGlassNightTop = Color(0xFF0B1836)
internal val WeatherGlassNightBottom = Color(0xFF060E22)
internal val WeatherGlassFocusedTop = Color(0xFF173A72)
internal val WeatherGlassFocusedBottom = Color(0xFF0C224A)
internal val WeatherSkyCyan = Color(0xFF7DD3FC)
internal val WeatherSoftBlueText = Color(0xFFDCEBFF)
internal val WeatherMutedText = Color(0xFFC5DCF8)
internal val WeatherCleanTextStyle = TextStyle(
    platformStyle = PlatformTextStyle(includeFontPadding = false)
)

val LocalWeatherAtmosphereIsDay = androidx.compose.runtime.compositionLocalOf { true }

// ============================================================================
// FOCUSABLE FLAT BORDERLESS WEATHER CARD (Clean translucent flat fill + scale)
// ============================================================================

@Composable
fun WeatherFocusableGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    isSelected: Boolean = false,
    isLowEndDevice: Boolean = false,
    focusRequester: FocusRequester? = null,
    onFocused: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable (isFocused: Boolean) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val isDaySky = LocalWeatherAtmosphereIsDay.current

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.025f else 1f,
        animationSpec = tween(durationMillis = if (isLowEndDevice) 60 else 150, easing = FastOutSlowInEasing),
        label = "weather_card_scale"
    )

    val surfaceColor by animateColorAsState(
        targetValue = when {
            isFocused -> Color(0xFF1D4682).copy(alpha = if (isDaySky) 0.78f else 0.88f)
            isSelected -> Color(0xFF133363).copy(alpha = if (isDaySky) 0.56f else 0.72f)
            isDaySky -> Color(0xFF0A1D3A).copy(alpha = 0.30f)
            else -> Color(0xFF071329).copy(alpha = 0.46f)
        },
        animationSpec = tween(if (isLowEndDevice) 60 else 140),
        label = "weather_card_flat_surface"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isFocused -> TvAccentGoldRadiant.copy(alpha = 0.88f)
            isSelected -> TvAccentGold.copy(alpha = 0.50f)
            else -> Color.White.copy(alpha = if (isDaySky) 0.16f else 0.10f)
        },
        animationSpec = tween(if (isLowEndDevice) 60 else 140),
        label = "weather_card_border"
    )

    val shape = RoundedCornerShape(cornerRadius)

    val interactiveMod = Modifier
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        .onFocusChanged { state ->
            val nowFocused = state.isFocused
            if (isFocused != nowFocused) {
                isFocused = nowFocused
                if (nowFocused) onFocused?.invoke()
            }
        }
        .onKeyEvent { ev ->
            if (onClick != null && ev.type == KeyEventType.KeyUp &&
                (ev.key == Key.DirectionCenter || ev.key == Key.Enter || ev.key == Key.NumPadEnter)
            ) {
                onClick()
                true
            } else {
                false
            }
        }
        .focusable()
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
            } else {
                Modifier
            }
        )

    Box(
        modifier = modifier
            .zIndex(if (isFocused) 10f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(surfaceColor)
            .border(
                width = if (isFocused) 1.5.dp else 0.8.dp,
                color = borderColor,
                shape = shape
            )
            .then(interactiveMod)
    ) {
        content(isFocused)
    }
}

// ============================================================================
// APPLE WEATHER–INSPIRED LIVE ANIMATED ATMOSPHERIC SKY BACKGROUND
// ============================================================================

private data class WeatherSkySceneState(
    val condition: WeatherConditionType,
    val isDay: Boolean,
    val isGoldenHour: Boolean,
    val precipIntensity: Float,
    val windSpeedKmh: Int
)

private fun computePrecipitationIntensity(
    condition: WeatherConditionType,
    weatherCode: Int,
    rainChancePercent: Int
): Float {
    val codeBase = when (weatherCode) {
        // Drizzle: light (51), moderate (53, 56), dense (55, 57)
        51 -> 0.25f
        53, 56 -> 0.38f
        55, 57 -> 0.50f
        // Rain & Showers: slight (61, 80), moderate (63, 66, 81), heavy/violent (65, 67, 82)
        61, 80 -> 0.52f
        63, 66, 81 -> 0.76f
        65, 67, 82 -> 1.00f
        // Snow: slight (71, 77, 85), moderate (73), heavy (75, 86)
        71, 77, 85 -> 0.42f
        73 -> 0.72f
        75, 86 -> 1.00f
        // Thunderstorm: standard (95), with hail/heavy rain (96, 99)
        95 -> 0.88f
        96, 99 -> 1.00f
        else -> when (condition) {
            WeatherConditionType.DRIZZLE -> 0.34f
            WeatherConditionType.RAIN -> 0.72f
            WeatherConditionType.SNOW -> 0.70f
            WeatherConditionType.THUNDERSTORM -> 0.94f
            else -> 0f
        }
    }
    if (codeBase <= 0f) return 0f
    val probFactor = (rainChancePercent.coerceIn(0, 100) / 100f)
    // Blend WMO code severity (75%) with precipitation probability (25%) for smooth real-time scaling
    val blended = codeBase * 0.78f + probFactor * 0.22f
    // Quantize to 0.05 steps so Crossfade does not re-trigger on 1% probability jitter
    val quantized = (kotlin.math.round(blended * 20f) / 20f)
    return when (condition) {
        WeatherConditionType.DRIZZLE -> quantized.coerceIn(0.22f, 0.55f)
        WeatherConditionType.RAIN -> quantized.coerceIn(0.45f, 1.00f)
        WeatherConditionType.SNOW -> quantized.coerceIn(0.35f, 1.00f)
        WeatherConditionType.THUNDERSTORM -> quantized.coerceIn(0.82f, 1.00f)
        else -> 0f
    }
}

@Composable
fun WeatherDynamicBackground(
    condition: WeatherConditionType,
    isDay: Boolean = true,
    sunProgress: Float = 0.5f,
    weatherCode: Int = -1,
    rainChancePercent: Int = 60,
    windSpeedKmh: Int = 12,
    isLowEndDevice: Boolean = false,
    modifier: Modifier = Modifier
) {
    val effectiveIsDay = when (condition) {
        WeatherConditionType.CLEAR_DAY,
        WeatherConditionType.PARTLY_CLOUDY_DAY -> true
        WeatherConditionType.CLEAR_NIGHT,
        WeatherConditionType.PARTLY_CLOUDY_NIGHT -> false
        else -> isDay
    }
    val isGoldenHour = effectiveIsDay &&
        (sunProgress in 0.01f..0.13f || sunProgress in 0.87f..0.99f) &&
        (condition == WeatherConditionType.CLEAR_DAY || condition == WeatherConditionType.PARTLY_CLOUDY_DAY)

    val precipIntensity = remember(condition, weatherCode, rainChancePercent) {
        computePrecipitationIntensity(condition, weatherCode, rainChancePercent)
    }
    val quantizedWind = remember(windSpeedKmh) {
        ((windSpeedKmh.coerceIn(0, 90) / 5) * 5)
    }

    val sceneState = remember(condition, effectiveIsDay, isGoldenHour, precipIntensity, quantizedWind) {
        WeatherSkySceneState(
            condition = condition,
            isDay = effectiveIsDay,
            isGoldenHour = isGoldenHour,
            precipIntensity = precipIntensity,
            windSpeedKmh = quantizedWind
        )
    }

    Crossfade(
        targetState = sceneState,
        animationSpec = tween(durationMillis = if (isLowEndDevice) 240 else 750),
        label = "weather_apple_sky_crossfade",
        modifier = modifier.fillMaxSize()
    ) { activeScene ->
        val palette = remember(activeScene) { backgroundPaletteFor(activeScene) }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(palette))
        ) {
            WeatherLiveSkyScene(
                scene = activeScene,
                isLowEndDevice = isLowEndDevice
            )
        }
    }
}

private fun backgroundPaletteFor(scene: WeatherSkySceneState): List<Color> {
    if (scene.isGoldenHour) {
        return listOf(
            Color(0xFF1B3B78),
            Color(0xFF5D6A9A),
            Color(0xFFD17E5A),
            Color(0xFFE3A66B)
        )
    }
    return when (scene.condition) {
        WeatherConditionType.CLEAR_DAY -> listOf(
            Color(0xFF1362CC),
            Color(0xFF2D8BF0),
            Color(0xFF5FB5FA),
            Color(0xFF8BD0FF)
        )
        WeatherConditionType.CLEAR_NIGHT -> listOf(
            Color(0xFF030816),
            Color(0xFF091532),
            Color(0xFF12264E),
            Color(0xFF1A3363)
        )
        WeatherConditionType.PARTLY_CLOUDY_DAY -> listOf(
            Color(0xFF1F66C2),
            Color(0xFF428FDF),
            Color(0xFF72B1EC),
            Color(0xFF9AC9F2)
        )
        WeatherConditionType.PARTLY_CLOUDY_NIGHT -> listOf(
            Color(0xFF071024),
            Color(0xFF112142),
            Color(0xFF1C325C),
            Color(0xFF26406E)
        )
        WeatherConditionType.CLOUDY -> if (scene.isDay) {
            listOf(
                Color(0xFF4C6582),
                Color(0xFF68829E),
                Color(0xFF839DB8),
                Color(0xFF9CB2C9)
            )
        } else {
            listOf(
                Color(0xFF111B2E),
                Color(0xFF1D2B44),
                Color(0xFF283956),
                Color(0xFF324666)
            )
        }
        WeatherConditionType.FOG -> if (scene.isDay) {
            listOf(
                Color(0xFF5E748C),
                Color(0xFF7E94AA),
                Color(0xFF9EB0C2),
                Color(0xFFB5C4D4)
            )
        } else {
            listOf(
                Color(0xFF141E2E),
                Color(0xFF223045),
                Color(0xFF2F3F57),
                Color(0xFF3C4D66)
            )
        }
        WeatherConditionType.DRIZZLE, WeatherConditionType.RAIN -> if (scene.isDay) {
            if (scene.precipIntensity >= 0.80f) {
                listOf(
                    Color(0xFF1E3148),
                    Color(0xFF2E4663),
                    Color(0xFF415C7B),
                    Color(0xFF54708E)
                )
            } else {
                listOf(
                    Color(0xFF2B425E),
                    Color(0xFF3E597A),
                    Color(0xFF527091),
                    Color(0xFF6684A3)
                )
            }
        } else {
            listOf(
                Color(0xFF081221),
                Color(0xFF122138),
                Color(0xFF1B304D),
                Color(0xFF243D5E)
            )
        }
        WeatherConditionType.SNOW -> if (scene.isDay) {
            listOf(
                Color(0xFF4A709A),
                Color(0xFF6E94BD),
                Color(0xFF93B6D9),
                Color(0xFFB6D2EB)
            )
        } else {
            listOf(
                Color(0xFF0B1830),
                Color(0xFF162B4E),
                Color(0xFF213C69),
                Color(0xFF2D4C7D)
            )
        }
        WeatherConditionType.THUNDERSTORM -> if (scene.isDay) {
            listOf(
                Color(0xFF182238),
                Color(0xFF273552),
                Color(0xFF36486B),
                Color(0xFF45597D)
            )
        } else {
            listOf(
                Color(0xFF050914),
                Color(0xFF0E162B),
                Color(0xFF182340),
                Color(0xFF223052)
            )
        }
    }
}

private data class ParticleSeed(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val sizeDp: Float,
    val alpha: Float,
    val layer: Int
)

private data class CloudSeed(
    val startX: Float,
    val yFrac: Float,
    val widthFrac: Float,
    val speed: Float,
    val alpha: Float,
    val layer: Int
)

@Composable
private fun WeatherLiveSkyScene(
    scene: WeatherSkySceneState,
    isLowEndDevice: Boolean
) {
    // Keep State<Float> reference (do NOT read .value during composition -> zero recompositions/sec!)
    // Driven by elapsedRealtime so it animates smoothly even when system animator_duration_scale == 0
    val skyPhaseState = ps.salsa.tvlauncher.ui.common.rememberContinuousAnimationPhase(
        periodMillis = 16_000L,
        isActive = true,
        frameDelayMillis = if (isLowEndDevice) 26L else 18L
    )

    val seeds = remember(scene.condition, isLowEndDevice) {
        val baseCount = when (scene.condition) {
            WeatherConditionType.CLEAR_NIGHT, WeatherConditionType.PARTLY_CLOUDY_NIGHT -> 46
            WeatherConditionType.CLEAR_DAY, WeatherConditionType.PARTLY_CLOUDY_DAY -> 18
            WeatherConditionType.RAIN, WeatherConditionType.DRIZZLE, WeatherConditionType.THUNDERSTORM -> 28
            WeatherConditionType.SNOW -> 26
            else -> 12
        }
        val count = if (isLowEndDevice) (baseCount * 2 / 3).coerceAtLeast(12) else baseCount
        List(count) { i ->
            ParticleSeed(
                xFrac = ((i * 37 + 13) % 109) / 109f,
                yOffset = ((i * 53 + 7) % 103) / 103f,
                speed = 0.65f + ((i * 19) % 10) * 0.085f,
                sizeDp = 1.35f + ((i * 11) % 6) * 0.58f,
                alpha = 0.28f + ((i * 23) % 10) * 0.058f,
                layer = i % 3
            )
        }
    }

    val clouds = remember(scene.condition, scene.isDay, scene.precipIntensity, isLowEndDevice) {
        val intensityBoost = if (scene.precipIntensity >= 0.75f) 2 else if (scene.precipIntensity >= 0.45f) 1 else 0
        val cloudCount = when (scene.condition) {
            WeatherConditionType.CLOUDY, WeatherConditionType.THUNDERSTORM -> 9 + intensityBoost
            WeatherConditionType.RAIN, WeatherConditionType.DRIZZLE, WeatherConditionType.SNOW -> 7 + intensityBoost
            WeatherConditionType.PARTLY_CLOUDY_DAY, WeatherConditionType.PARTLY_CLOUDY_NIGHT -> 6
            WeatherConditionType.FOG -> 6
            WeatherConditionType.CLEAR_DAY -> 4
            WeatherConditionType.CLEAR_NIGHT -> 2
        }
        val effectiveCount = if (isLowEndDevice) (cloudCount * 2 / 3).coerceAtLeast(3) else cloudCount
        List(effectiveCount) { i ->
            CloudSeed(
                startX = ((i * 23 + 9) % 100) / 100f,
                yFrac = 0.05f + ((i * 17) % 46) / 100f,
                widthFrac = 0.26f + ((i * 13) % 26) / 100f,
                speed = 0.65f + (i % 3) * 0.35f,
                alpha = when (scene.condition) {
                    WeatherConditionType.CLEAR_DAY -> 0.24f
                    WeatherConditionType.CLEAR_NIGHT -> 0.14f
                    WeatherConditionType.PARTLY_CLOUDY_DAY -> 0.52f
                    WeatherConditionType.PARTLY_CLOUDY_NIGHT -> 0.30f
                    WeatherConditionType.CLOUDY -> if (scene.isDay) 0.62f else 0.36f
                    WeatherConditionType.FOG -> if (scene.isDay) 0.48f else 0.28f
                    else -> {
                        val baseAlpha = if (scene.isDay) 0.52f else 0.34f
                        (baseAlpha + scene.precipIntensity * 0.14f).coerceAtMost(0.74f)
                    }
                },
                layer = i % 2
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { }
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val intensity = scene.precipIntensity.coerceIn(0f, 1f)

                    // Pre-cache static radial gradients & reusable Path ONCE per layout/scene (ZERO per-frame GPU shader allocations)
                    val sunCenter = if (scene.isGoldenHour) Offset(w * 0.78f, h * 0.36f) else Offset(w * 0.82f, h * 0.16f)
                    val isBrightSun = scene.condition == WeatherConditionType.CLEAR_DAY ||
                        scene.condition == WeatherConditionType.PARTLY_CLOUDY_DAY ||
                        (scene.isDay && scene.condition == WeatherConditionType.CLOUDY)
                    val sunIntensity = when {
                        scene.condition == WeatherConditionType.CLEAR_DAY -> 1f
                        scene.condition == WeatherConditionType.PARTLY_CLOUDY_DAY -> 0.85f
                        scene.condition == WeatherConditionType.CLOUDY || scene.condition == WeatherConditionType.FOG -> 0.38f
                        else -> 0.22f
                    }
                    val sunOuterBrush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFF8DC).copy(alpha = 0.56f * sunIntensity),
                            Color(0xFFFFD875).copy(alpha = 0.26f * sunIntensity),
                            Color.Transparent
                        ),
                        center = sunCenter,
                        radius = (w * 0.48f).coerceAtLeast(1f)
                    )
                    val sunCoreBrush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFFFFF).copy(alpha = 0.96f * sunIntensity),
                            Color(0xFFFFF0A8).copy(alpha = 0.70f * sunIntensity),
                            Color.Transparent
                        ),
                        center = sunCenter,
                        radius = (w * 0.105f).coerceAtLeast(1f)
                    )
                    val starVisibility = when (scene.condition) {
                        WeatherConditionType.CLEAR_NIGHT -> 1f
                        WeatherConditionType.PARTLY_CLOUDY_NIGHT -> 0.78f
                        else -> 0.24f
                    }
                    val moonCenter = Offset(w * 0.84f, h * 0.16f)
                    val moonHaloBrush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFE0EEFF).copy(alpha = 0.38f * starVisibility),
                            Color(0xFF60A5FA).copy(alpha = 0.15f * starVisibility),
                            Color.Transparent
                        ),
                        center = moonCenter,
                        radius = (w * 0.25f).coerceAtLeast(1f)
                    )
                    val cloudTint = when {
                        scene.condition == WeatherConditionType.THUNDERSTORM -> if (scene.isDay) Color(0xFF334155) else Color(0xFF1E293B)
                        scene.condition == WeatherConditionType.RAIN || scene.condition == WeatherConditionType.DRIZZLE ->
                            if (scene.isDay) Color(0xFFD6E4F0) else Color(0xFF2D4263)
                        scene.condition == WeatherConditionType.SNOW ->
                            if (scene.isDay) Color(0xFFF0F7FF) else Color(0xFF435D87)
                        scene.condition == WeatherConditionType.FOG -> if (scene.isDay) Color(0xFFE6EEF6) else Color(0xFF475B75)
                        scene.isGoldenHour -> Color(0xFFFFDEC2)
                        scene.isDay -> Color(0xFFFFFFFF)
                        else -> Color(0xFF7B96BF)
                    }
                    // Upper-sky atmospheric mist / snow-haze canopy brush for heavy rain or snowfall
                    val skyPrecipCanopyBrush = Brush.verticalGradient(
                        colors = when (scene.condition) {
                            WeatherConditionType.SNOW -> listOf(
                                Color(0xFFE0F2FE).copy(alpha = (0.10f + intensity * 0.18f).coerceAtMost(0.30f)),
                                Color(0xFFBAE6FD).copy(alpha = 0.05f + intensity * 0.09f),
                                Color.Transparent
                            )
                            WeatherConditionType.RAIN, WeatherConditionType.DRIZZLE, WeatherConditionType.THUNDERSTORM -> listOf(
                                Color(0xFF0F172A).copy(alpha = (0.10f + intensity * 0.22f).coerceAtMost(0.34f)),
                                Color(0xFF334155).copy(alpha = 0.05f + intensity * 0.10f),
                                Color.Transparent
                            )
                            else -> listOf(Color.Transparent, Color.Transparent)
                        },
                        startY = 0f,
                        endY = h * 0.62f
                    )
                    val reusableBoltPath = Path()
                    val boltStroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val sunRayStrokeOuter = 24.dp.toPx()
                    val sunRayStrokeInner = 10.dp.toPx()
                    val cloudBobAmpPx = 7.dp.toPx()

                    onDrawBehind {
                        val skyPhase = skyPhaseState.value
                        val shimmer = 0.60f + 0.40f * ((sin(skyPhase * 4.0 * PI).toFloat() + 1f) * 0.5f)

                        // 1. CELESTIAL BODIES (Zero shader allocations!)
                        if (scene.isDay) {
                            drawCircle(
                                brush = sunOuterBrush,
                                radius = w * (0.44f + 0.05f * shimmer),
                                center = sunCenter,
                                alpha = 0.85f + 0.15f * shimmer
                            )
                            if (isBrightSun) {
                                val rayCount = if (isLowEndDevice) 8 else 10
                                val baseAngleDeg = skyPhase * 360f
                                val rayOuterColor = Color(0xFFFFF4C2).copy(alpha = 0.11f * sunIntensity * shimmer)
                                val rayInnerColor = Color(0xFFFFF8DC).copy(alpha = 0.16f * sunIntensity * shimmer)
                                for (r in 0 until rayCount) {
                                    val deg = baseAngleDeg + r * (360f / rayCount)
                                    val rad = deg * PI / 180.0
                                    val cosR = cos(rad).toFloat()
                                    val sinR = sin(rad).toFloat()
                                    val pulseStretch = 1f + 0.08f * sin((skyPhase * 2.0 * PI + r).toFloat())
                                    val innerR = w * 0.048f
                                    val outerR = w * (0.25f + (r % 2) * 0.11f) * pulseStretch
                                    val p0 = Offset(sunCenter.x + cosR * innerR, sunCenter.y + sinR * innerR)
                                    val p1 = Offset(sunCenter.x + cosR * outerR, sunCenter.y + sinR * outerR)
                                    drawLine(
                                        color = rayOuterColor,
                                        start = p0,
                                        end = p1,
                                        strokeWidth = sunRayStrokeOuter,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = rayInnerColor,
                                        start = p0,
                                        end = Offset(sunCenter.x + cosR * (outerR * 0.72f), sunCenter.y + sinR * (outerR * 0.72f)),
                                        strokeWidth = sunRayStrokeInner,
                                        cap = StrokeCap.Round
                                    )
                                }
                                drawCircle(
                                    brush = sunCoreBrush,
                                    radius = w * (0.092f + 0.012f * shimmer),
                                    center = sunCenter
                                )
                            }
                        } else if (starVisibility > 0.20f) {
                            drawCircle(
                                brush = moonHaloBrush,
                                radius = w * (0.23f + 0.03f * shimmer),
                                center = moonCenter
                            )
                            drawCircle(
                                color = Color(0xFFF1F5F9).copy(alpha = 0.86f * starVisibility),
                                radius = 21.dp.toPx(),
                                center = moonCenter
                            )
                            drawCircle(
                                color = Color(0xFF0A1633),
                                radius = 17.dp.toPx(),
                                center = Offset(moonCenter.x + 8.dp.toPx(), moonCenter.y - 5.dp.toPx())
                            )

                            seeds.forEachIndexed { idx, s ->
                                val twinkle = 0.35f + 0.65f * ((sin((skyPhase * 6.0 * PI + idx * 1.3).toFloat()) + 1f) * 0.5f)
                                val starAlpha = (s.alpha * twinkle * starVisibility).coerceIn(0.10f, 0.94f)
                                drawCircle(
                                    color = if (idx % 5 == 0) Color(0xFFFEF3C7).copy(alpha = starAlpha) else Color(0xFFE0F2FE).copy(alpha = starAlpha),
                                    radius = (s.sizeDp * (0.45f + 0.22f * twinkle)).dp.toPx(),
                                    center = Offset(s.xFrac * w, s.yOffset * h * 0.72f)
                                )
                            }

                            if (skyPhase in 0.20f..0.28f || skyPhase in 0.70f..0.78f) {
                                val localStart = if (skyPhase < 0.5f) 0.20f else 0.70f
                                val t = ((skyPhase - localStart) / 0.08f).coerceIn(0f, 1f)
                                val headX = w * (0.18f + t * 0.38f)
                                val headY = h * (0.07f + t * 0.17f)
                                val tailX = headX - 64.dp.toPx()
                                val tailY = headY - 28.dp.toPx()
                                val fade = sin(t * PI).toFloat()
                                drawLine(
                                    color = Color.White.copy(alpha = 0.62f * fade),
                                    start = Offset(tailX, tailY),
                                    end = Offset(headX, headY),
                                    strokeWidth = 2.2.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        // 2. ANIMATED DRIFTING VOLUMETRIC CLOUDS / MIST (Zero per-frame Brush allocations!)
                        if (clouds.isNotEmpty()) {
                            clouds.forEachIndexed { idx, c ->
                                val span = 1.60f
                                val xFrac = ((c.startX + skyPhase * c.speed) % span) - 0.30f
                                val bobY = sin((skyPhase * 2.0 * PI + idx * 1.1).toFloat()) * cloudBobAmpPx
                                val cx = xFrac * w
                                val cy = c.yFrac * h + bobY
                                val cw = c.widthFrac * w

                                if (scene.condition == WeatherConditionType.FOG) {
                                    drawOval(
                                        color = cloudTint.copy(alpha = c.alpha * 0.32f),
                                        topLeft = Offset(cx - cw * 0.95f, cy - cw * 0.16f),
                                        size = Size(cw * 1.9f, cw * 0.32f)
                                    )
                                    drawOval(
                                        color = cloudTint.copy(alpha = c.alpha * 0.46f),
                                        topLeft = Offset(cx - cw * 0.65f, cy - cw * 0.10f),
                                        size = Size(cw * 1.3f, cw * 0.20f)
                                    )
                                } else {
                                    drawSoftCloudPuff(cx - cw * 0.22f, cy + cw * 0.04f, cw * 0.30f, cloudTint, c.alpha * 0.78f)
                                    drawSoftCloudPuff(cx, cy - cw * 0.04f, cw * 0.38f, cloudTint, c.alpha * 0.92f)
                                    drawSoftCloudPuff(cx + cw * 0.24f, cy + cw * 0.05f, cw * 0.28f, cloudTint, c.alpha * 0.74f)
                                }
                            }
                        }

                        // 3. ATMOSPHERIC CANOPY, FOREGROUND RAIN/SNOW STREAKS, THUNDERBOLTS & SKY MOTES
                        when (scene.condition) {
                            WeatherConditionType.RAIN, WeatherConditionType.DRIZZLE, WeatherConditionType.THUNDERSTORM -> {
                                drawRect(brush = skyPrecipCanopyBrush)

                                // Foreground angled rain streaks for rich two-layer parallax rain motion
                                val dropSpeedMult = if (scene.condition == WeatherConditionType.DRIZZLE) 5f else 9f
                                val streakLenBase = (if (scene.condition == WeatherConditionType.DRIZZLE) 16.dp else 28.dp).toPx()
                                val windFactor = (scene.windSpeedKmh / 45f).coerceIn(0f, 1.5f)
                                val windSlantX = streakLenBase * (0.18f + windFactor * 0.20f)
                                seeds.forEach { s ->
                                    val yProg = ((s.yOffset + skyPhase * dropSpeedMult * s.speed) % 1f)
                                    val xProg = ((s.xFrac + yProg * 0.14f) % 1f)
                                    val sx = xProg * w
                                    val sy = yProg * h
                                    drawLine(
                                        color = Color(0xFFBAE6FD).copy(alpha = (s.alpha * 0.52f).coerceIn(0.14f, 0.55f)),
                                        start = Offset(sx, sy),
                                        end = Offset(sx + windSlantX, sy + streakLenBase * (0.75f + s.speed * 0.35f)),
                                        strokeWidth = (1.3f + (s.layer * 0.45f)).dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }

                                if (scene.condition == WeatherConditionType.THUNDERSTORM &&
                                    (skyPhase in 0.14f..0.165f || skyPhase in 0.42f..0.45f || skyPhase in 0.76f..0.79f)
                                ) {
                                    drawRect(color = Color(0xFFE0F2FE).copy(alpha = 0.20f + intensity * 0.08f))
                                    val boltX = when {
                                        skyPhase < 0.3f -> w * 0.52f
                                        skyPhase < 0.6f -> w * 0.74f
                                        else -> w * 0.26f
                                    }
                                    reusableBoltPath.reset()
                                    reusableBoltPath.moveTo(boltX, h * 0.03f)
                                    reusableBoltPath.lineTo(boltX - 24.dp.toPx(), h * 0.19f)
                                    reusableBoltPath.lineTo(boltX + 6.dp.toPx(), h * 0.21f)
                                    reusableBoltPath.lineTo(boltX - 32.dp.toPx(), h * 0.43f)
                                    drawPath(
                                        path = reusableBoltPath,
                                        color = Color(0xFFFEF9C3).copy(alpha = 0.92f),
                                        style = boltStroke
                                    )
                                }
                            }
                            WeatherConditionType.SNOW -> {
                                drawRect(brush = skyPrecipCanopyBrush)
                                seeds.forEachIndexed { idx, s ->
                                    val yProg = ((s.yOffset + skyPhase * 2.4f * s.speed) % 1f)
                                    val sway = sin((skyPhase * 4.0 * PI + idx).toFloat()) * 0.025f
                                    val xProg = ((s.xFrac + sway + 1f) % 1f)
                                    drawCircle(
                                        color = Color.White.copy(alpha = (s.alpha * 0.75f).coerceIn(0.20f, 0.85f)),
                                        radius = (s.sizeDp * 1.45f).dp.toPx(),
                                        center = Offset(xProg * w, yProg * h)
                                    )
                                }
                            }
                            WeatherConditionType.CLEAR_DAY, WeatherConditionType.PARTLY_CLOUDY_DAY -> {
                                seeds.forEach { s ->
                                    val x = ((s.xFrac + skyPhase * 0.26f * s.speed) % 1f) * w
                                    val y = ((s.yOffset - skyPhase * 0.16f * s.speed + 1f) % 1f) * h * 0.85f
                                    drawCircle(
                                        color = Color(0xFFFFFBEB).copy(alpha = s.alpha * 0.42f * shimmer),
                                        radius = (s.sizeDp * 1.5f).dp.toPx(),
                                        center = Offset(x, y)
                                    )
                                }
                            }
                            else -> Unit
                        }
                    }
                }
        )

        // Exact same snow & rain particle engine used in the Screensaver / Slideshow
        when (scene.condition) {
            WeatherConditionType.SNOW -> {
                AtmosphericParticleOverlay(
                    effect = "snow",
                    particleCountOverride = if (isLowEndDevice) 45 else null,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WeatherConditionType.RAIN, WeatherConditionType.THUNDERSTORM -> {
                AtmosphericParticleOverlay(
                    effect = "rain",
                    particleCountOverride = if (isLowEndDevice) 52 else null,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WeatherConditionType.DRIZZLE -> {
                AtmosphericParticleOverlay(
                    effect = "rain",
                    particleCountOverride = if (isLowEndDevice) 34 else 55,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> Unit
        }
    }
}

private fun DrawScope.drawSoftCloudPuff(
    cx: Float,
    cy: Float,
    radius: Float,
    tint: Color,
    alpha: Float
) {
    // 3 nested translucent circles produce a soft volumetric Apple-style cloud with ZERO GPU shader allocations per frame
    drawCircle(
        color = tint.copy(alpha = alpha * 0.18f),
        radius = radius,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = tint.copy(alpha = alpha * 0.28f),
        radius = radius * 0.72f,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = tint.copy(alpha = alpha * 0.38f),
        radius = radius * 0.45f,
        center = Offset(cx, cy)
    )
}

// ============================================================================
// ANIMATED CACHED WEATHER CONDITION ICONS (drawWithCache — zero per-frame allocations)
// ============================================================================

@Composable
fun WeatherConditionIconCanvas(
    condition: WeatherConditionType,
    modifier: Modifier = Modifier
) {
    val iconPhaseState = ps.salsa.tvlauncher.ui.common.rememberContinuousAnimationPhase(
        periodMillis = 5_600L,
        isActive = true,
        frameDelayMillis = 24L
    )

    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val sunGoldBrush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF3B0), Color(0xFFFBBF24), Color(0xFFD97706)),
                center = Offset(w * 0.45f, h * 0.42f),
                radius = (w * 0.36f).coerceAtLeast(1f)
            )
            val sunHaloBrush = Brush.radialGradient(
                colors = listOf(Color(0xFFFDE68A).copy(alpha = 0.48f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = (w * 0.5f).coerceAtLeast(1f)
            )
            val cloudBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFDBEAFE), Color(0xFF93C5FD)),
                startY = h * 0.32f,
                endY = h * 0.84f
            )
            val darkCloudBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFFCBD5E1), Color(0xFF64748B)),
                startY = h * 0.25f,
                endY = h * 0.78f
            )
            val moonBrush = Brush.radialGradient(
                colors = listOf(Color(0xFFF8FAFC), Color(0xFFBAE6FD), Color(0xFF60A5FA)),
                center = Offset(w * 0.45f, h * 0.45f),
                radius = (w * 0.36f).coerceAtLeast(1f)
            )
            val boltPath = Path().apply {
                moveTo(w * 0.54f, h * 0.58f)
                lineTo(w * 0.42f, h * 0.78f)
                lineTo(w * 0.52f, h * 0.78f)
                lineTo(w * 0.45f, h * 0.96f)
                lineTo(w * 0.65f, h * 0.72f)
                lineTo(w * 0.54f, h * 0.72f)
                close()
            }

            onDrawBehind {
                val phase = iconPhaseState.value
                val wave = sin(phase * 2.0 * PI).toFloat()
                val pulse = 0.85f + 0.15f * ((sin(phase * 4.0 * PI).toFloat() + 1f) * 0.5f)

                when (condition) {
                    WeatherConditionType.CLEAR_DAY -> {
                        val center = Offset(w * 0.5f, h * 0.5f)
                        drawCircle(sunHaloBrush, radius = w * 0.48f * pulse, center = center)
                        val rInner = w * 0.32f
                        val rOuter = w * (0.42f + 0.03f * wave)
                        val rotDeg = phase * 360f
                        for (step in 0 until 8) {
                            val deg = rotDeg + step * 45f
                            val rad = deg * PI / 180.0
                            drawLine(
                                color = Color(0xFFFDE047),
                                start = Offset(center.x + (cos(rad) * rInner).toFloat(), center.y + (sin(rad) * rInner).toFloat()),
                                end = Offset(center.x + (cos(rad) * rOuter).toFloat(), center.y + (sin(rad) * rOuter).toFloat()),
                                strokeWidth = (w * 0.06f).coerceAtLeast(1.8f),
                                cap = StrokeCap.Round
                            )
                        }
                        drawCircle(sunGoldBrush, radius = w * 0.27f, center = center)
                    }
                    WeatherConditionType.CLEAR_NIGHT -> {
                        val moonFloatY = wave * h * 0.03f
                        val center = Offset(w * 0.48f, h * 0.50f + moonFloatY)
                        drawCircle(moonBrush, radius = w * 0.29f, center = center)
                        drawCircle(Color(0xFF0B1C3D), radius = w * 0.24f, center = Offset(w * 0.60f, h * 0.40f + moonFloatY))
                        val star1Scale = 0.7f + 0.45f * ((wave + 1f) * 0.5f)
                        val star2Scale = 1.15f - 0.45f * ((wave + 1f) * 0.5f)
                        drawCircle(Color(0xFFFDE68A), radius = w * 0.048f * star1Scale, center = Offset(w * 0.78f, h * 0.26f))
                        drawCircle(Color(0xFFBAE6FD), radius = w * 0.036f * star2Scale, center = Offset(w * 0.22f, h * 0.28f))
                    }
                    WeatherConditionType.PARTLY_CLOUDY_DAY -> {
                        val sunC = Offset(w * 0.64f, h * 0.36f)
                        val rInner = w * 0.23f
                        val rOuter = w * 0.31f
                        val rotDeg = phase * 360f
                        for (step in 0 until 8) {
                            val rad = (rotDeg + step * 45f) * PI / 180.0
                            drawLine(
                                color = Color(0xFFFDE047).copy(alpha = 0.85f),
                                start = Offset(sunC.x + (cos(rad) * rInner).toFloat(), sunC.y + (sin(rad) * rInner).toFloat()),
                                end = Offset(sunC.x + (cos(rad) * rOuter).toFloat(), sunC.y + (sin(rad) * rOuter).toFloat()),
                                strokeWidth = (w * 0.045f).coerceAtLeast(1.4f),
                                cap = StrokeCap.Round
                            )
                        }
                        drawCircle(sunGoldBrush, radius = w * 0.21f, center = sunC)
                        drawCloudShape(
                            brush = cloudBrush,
                            offsetX = -w * 0.05f + wave * w * 0.045f,
                            offsetY = h * 0.14f,
                            scale = 0.88f
                        )
                    }
                    WeatherConditionType.PARTLY_CLOUDY_NIGHT -> {
                        drawCircle(moonBrush, radius = w * 0.21f, center = Offset(w * 0.66f, h * 0.34f))
                        drawCircle(Color(0xFF0E2142), radius = w * 0.17f, center = Offset(w * 0.74f, h * 0.28f))
                        drawCloudShape(
                            brush = cloudBrush,
                            offsetX = -w * 0.05f + wave * w * 0.045f,
                            offsetY = h * 0.16f,
                            scale = 0.88f
                        )
                    }
                    WeatherConditionType.CLOUDY -> {
                        drawCloudShape(
                            brush = darkCloudBrush,
                            offsetX = w * 0.08f - wave * w * 0.04f,
                            offsetY = -h * 0.04f,
                            scale = 0.78f
                        )
                        drawCloudShape(
                            brush = cloudBrush,
                            offsetX = -w * 0.04f + wave * w * 0.045f,
                            offsetY = h * 0.14f,
                            scale = 0.92f
                        )
                    }
                    WeatherConditionType.FOG -> {
                        drawCloudShape(
                            brush = cloudBrush,
                            offsetX = wave * w * 0.035f,
                            offsetY = -h * 0.04f,
                            scale = 0.82f
                        )
                        val fogW = (w * 0.065f).coerceAtLeast(2f)
                        val shift = wave * w * 0.05f
                        drawLine(Color(0xFFCBD5E1), Offset(w * 0.16f + shift, h * 0.74f), Offset(w * 0.84f + shift, h * 0.74f), fogW, StrokeCap.Round)
                        drawLine(Color(0xFF94A3B8), Offset(w * 0.24f - shift, h * 0.88f), Offset(w * 0.76f - shift, h * 0.88f), fogW, StrokeCap.Round)
                    }
                    WeatherConditionType.DRIZZLE, WeatherConditionType.RAIN -> {
                        drawCloudShape(
                            brush = cloudBrush,
                            offsetX = wave * w * 0.03f,
                            offsetY = -h * 0.07f,
                            scale = 0.86f
                        )
                        val dropStroke = (w * 0.058f).coerceAtLeast(1.8f)
                        val drops = if (condition == WeatherConditionType.DRIZZLE) listOf(0.35f, 0.62f) else listOf(0.28f, 0.50f, 0.72f)
                        drops.forEachIndexed { idx, xFrac ->
                            val dropProg = ((phase * 3.0f + idx * 0.33f) % 1f)
                            val topY = h * (0.60f + dropProg * 0.22f)
                            val alpha = (1f - dropProg * 0.45f).coerceIn(0.35f, 1f)
                            val startX = w * (xFrac - dropProg * 0.04f)
                            drawLine(
                                color = Color(0xFF38BDF8).copy(alpha = alpha),
                                start = Offset(startX, topY),
                                end = Offset(startX - w * 0.055f, topY + h * 0.16f),
                                strokeWidth = dropStroke,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    WeatherConditionType.SNOW -> {
                        drawCloudShape(
                            brush = cloudBrush,
                            offsetX = wave * w * 0.03f,
                            offsetY = -h * 0.07f,
                            scale = 0.86f
                        )
                        val r = (w * 0.055f).coerceAtLeast(2f)
                        val snowX = listOf(0.30f, 0.50f, 0.70f)
                        snowX.forEachIndexed { idx, xFrac ->
                            val flakeProg = ((phase * 2.0f + idx * 0.33f) % 1f)
                            val swayX = sin((phase * 4.0 * PI + idx).toFloat()) * w * 0.03f
                            val cy = h * (0.64f + flakeProg * 0.26f)
                            val flakeR = if (idx == 1) r * 1.15f else r
                            drawCircle(
                                color = if (idx == 1) Color.White else Color(0xFFE0F2FE),
                                radius = flakeR,
                                center = Offset(w * xFrac + swayX, cy)
                            )
                        }
                    }
                    WeatherConditionType.THUNDERSTORM -> {
                        drawCloudShape(
                            brush = darkCloudBrush,
                            offsetX = wave * w * 0.03f,
                            offsetY = -h * 0.08f,
                            scale = 0.88f
                        )
                        val flashAlpha = if (phase in 0.15f..0.28f || phase in 0.62f..0.76f) 1f else 0.72f
                        drawPath(boltPath, color = Color(0xFFFDE047).copy(alpha = flashAlpha))
                    }
                }
            }
        }
    )
}

private fun DrawScope.drawCloudShape(
    brush: Brush,
    offsetX: Float,
    offsetY: Float,
    scale: Float
) {
    val w = size.width * scale
    val h = size.height * scale
    val baseX = (size.width - w) * 0.5f + offsetX
    val baseY = (size.height - h) * 0.5f + offsetY
    drawRoundRect(
        brush = brush,
        topLeft = Offset(baseX + w * 0.10f, baseY + h * 0.44f),
        size = Size(w * 0.80f, h * 0.30f),
        cornerRadius = CornerRadius(h * 0.16f, h * 0.16f)
    )
    drawCircle(brush = brush, radius = w * 0.21f, center = Offset(baseX + w * 0.36f, baseY + h * 0.46f))
    drawCircle(brush = brush, radius = w * 0.26f, center = Offset(baseX + w * 0.57f, baseY + h * 0.40f))
    drawCircle(brush = brush, radius = w * 0.17f, center = Offset(baseX + w * 0.76f, baseY + h * 0.52f))
}

// ============================================================================
// CLEAR °C / °F SWITCH
// ============================================================================

@Composable
fun WeatherTemperatureUnitSwitch(
    isFahrenheit: Boolean,
    isLowEndDevice: Boolean,
    textFont: FontFamily,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    WeatherFocusableGlassCard(
        modifier = modifier
            .height(48.dp)
            .testTag("weather_unit_switch"),
        cornerRadius = 24.dp,
        isLowEndDevice = isLowEndDevice,
        onClick = onToggle
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            UnitSegmentChip(
                label = "°C",
                selected = !isFahrenheit,
                parentFocused = isFocused,
                textFont = textFont
            )
            UnitSegmentChip(
                label = "°F",
                selected = isFahrenheit,
                parentFocused = isFocused,
                textFont = textFont
            )
        }
    }
}

@Composable
private fun UnitSegmentChip(
    label: String,
    selected: Boolean,
    parentFocused: Boolean,
    textFont: FontFamily
) {
    val bg = when {
        selected -> TvAccentGold
        parentFocused -> Color.White.copy(alpha = 0.12f)
        else -> Color.Transparent
    }
    val textColor = if (selected) Color(0xFF0A1426) else Color.White.copy(alpha = 0.78f)
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = textFont,
            style = WeatherCleanTextStyle
        )
    }
}

// ============================================================================
// COMPACT INLINE SUMMARY PILL & CONDITIONAL ALERT BANNER
// ============================================================================

@Composable
fun WeatherInlineSummaryPill(
    summaryText: String,
    isOffline: Boolean,
    strings: WeatherLocalizedStrings,
    textFont: FontFamily,
    modifier: Modifier = Modifier
) {
    val isDaySky = LocalWeatherAtmosphereIsDay.current
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                (if (isDaySky) Color(0xFF0A1D3A) else Color(0xFF071329))
                    .copy(alpha = if (isDaySky) 0.30f else 0.46f)
            )
            .border(
                width = 0.8.dp,
                color = Color.White.copy(alpha = if (isDaySky) 0.16f else 0.10f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            tint = TvAccentGoldRadiant,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = summaryText,
            color = Color(0xFFEAF2FF),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = textFont,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = WeatherCleanTextStyle,
            modifier = Modifier
                .weight(1f)
                .testTag("weather_summary_text")
        )
        if (isOffline) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFF59E0B).copy(alpha = 0.28f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
                    .testTag("weather_offline_badge")
            ) {
                Text(
                    text = strings.offlineBadge,
                    color = Color(0xFFFEF08A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = textFont,
                    maxLines = 1,
                    style = WeatherCleanTextStyle
                )
            }
        }
    }
}

@Composable
fun WeatherCompactAlertBanner(
    alert: WeatherAlert?,
    textFont: FontFamily,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = alert != null,
        enter = fadeIn(tween(200)) + expandVertically(),
        exit = fadeOut(tween(160)) + shrinkVertically(),
        modifier = modifier
    ) {
        if (alert != null) {
            val bgTint = if (alert.isSevere) Color(0xFF52131E) else Color(0xFF47300A)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgTint.copy(alpha = 0.88f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .testTag("weather_alert_banner"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = alert.title,
                    tint = if (alert.isSevere) Color(0xFFFCA5A5) else Color(0xFFFDE047),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${alert.title}: ${alert.message}",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = textFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = WeatherCleanTextStyle,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun WeatherSummaryAndAlertSection(
    summaryText: String,
    alert: WeatherAlert?,
    isOffline: Boolean,
    strings: WeatherLocalizedStrings,
    textFont: FontFamily,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        WeatherInlineSummaryPill(
            summaryText = summaryText,
            isOffline = isOffline,
            strings = strings,
            textFont = textFont,
            modifier = Modifier.fillMaxWidth()
        )
        WeatherCompactAlertBanner(
            alert = alert,
            textFont = textFont
        )
    }
}

// ============================================================================
// MAIN TEMPERATURE GAUGE CARD (Gauge + Large Icon + Condition + High/Low + Rain %)
// ============================================================================

@Composable
fun WeatherMainGaugeCard(
    weather: WeatherData,
    isFahrenheit: Boolean,
    effectiveLang: String,
    strings: WeatherLocalizedStrings,
    textFont: FontFamily,
    isLowEndDevice: Boolean,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null
) {
    val currentNum = WeatherRepository.formatTempNumber(weather.currentTempC, isFahrenheit, effectiveLang)
    val feelsNum = WeatherRepository.formatTempNumber(weather.feelsLikeC, isFahrenheit, effectiveLang)
    val hiNum = WeatherRepository.formatTempNumber(weather.todayHighC, isFahrenheit, effectiveLang)
    val loNum = WeatherRepository.formatTempNumber(weather.todayLowC, isFahrenheit, effectiveLang)
    val unitSymbol = if (isFahrenheit) "°F" else "°C"
    val conditionText = WeatherRepository.getConditionLabel(weather.conditionType, effectiveLang)
    val tempFraction = ((weather.currentTempC - (-5f)) / 50f).coerceIn(0.08f, 1f)

    WeatherFocusableGlassCard(
        modifier = modifier.testTag("weather_main_gauge_card"),
        cornerRadius = 18.dp,
        isLowEndDevice = isLowEndDevice,
        focusRequester = focusRequester,
        onClick = onRefreshClick
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Adaptive Circular Temperature Arc Gauge (never clips at any height)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val gaugeSize = minOf(maxWidth, maxHeight).coerceIn(88.dp, 134.dp)
                val isCompactGauge = gaugeSize < 108.dp
                Box(
                    modifier = Modifier
                        .size(gaugeSize)
                        .drawWithCache {
                            val strokePx = (if (isCompactGauge) 7.dp else 8.5.dp).toPx()
                            val pad = strokePx * 0.7f
                            val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                            val topLeft = Offset(pad, pad)
                            val trackBrush = Brush.sweepGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.14f),
                                    Color.White.copy(alpha = 0.08f)
                                )
                            )
                            val activeBrush = Brush.sweepGradient(
                                colors = listOf(
                                    WeatherSkyCyan,
                                    TvAccentGold,
                                    TvAccentGoldRadiant,
                                    Color(0xFFFB923C)
                                )
                            )
                            onDrawBehind {
                                drawArc(
                                    brush = trackBrush,
                                    startAngle = 135f,
                                    sweepAngle = 270f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    brush = activeBrush,
                                    startAngle = 135f,
                                    sweepAngle = 270f * tempFraction,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                                val tipDeg = 135.0 + 270.0 * tempFraction
                                val rad = tipDeg * PI / 180.0
                                val radius = arcSize.width * 0.5f
                                val cx = size.width * 0.5f + (cos(rad) * radius).toFloat()
                                val cy = size.height * 0.5f + (sin(rad) * radius).toFloat()
                                drawCircle(
                                    color = TvAccentGoldRadiant.copy(alpha = 0.45f),
                                    radius = strokePx * 0.9f,
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = strokePx * 0.42f,
                                    center = Offset(cx, cy)
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = currentNum,
                                color = Color.White,
                                fontSize = if (isCompactGauge) 32.sp else 38.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = textFont,
                                style = WeatherCleanTextStyle
                            )
                            Text(
                                text = unitSymbol,
                                color = TvAccentGoldRadiant,
                                fontSize = if (isCompactGauge) 14.sp else 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = textFont,
                                style = WeatherCleanTextStyle,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        Text(
                            text = "${strings.feelsLikePrefix} $feelsNum°",
                            color = WeatherSoftBlueText,
                            fontSize = if (isCompactGauge) 11.sp else 12.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = textFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = WeatherCleanTextStyle
                        )
                    }
                }
            }

            // Weather Icon + Condition Label
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WeatherConditionIconCanvas(
                    condition = weather.conditionType,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = conditionText,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = textFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = WeatherCleanTextStyle
                )
            }

            // Today's High/Low & Rain Chance %
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${strings.highPrefix} $hiNum°",
                        color = TvAccentGoldRadiant,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = textFont,
                        maxLines = 1,
                        style = WeatherCleanTextStyle
                    )
                    Text(
                        text = "${strings.lowPrefix} $loNum°",
                        color = WeatherSkyCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = textFont,
                        maxLines = 1,
                        style = WeatherCleanTextStyle
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WaterDrop,
                        contentDescription = strings.rainChanceLabel,
                        tint = WeatherSkyCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${weather.rainChancePercent}%",
                        color = Color(0xFFE0F2FE),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = textFont,
                        maxLines = 1,
                        style = WeatherCleanTextStyle
                    )
                }
            }
        }
    }
}

// ============================================================================
// NEXT 24 HOURS TEMPERATURE & RAIN CHART CARD
// ============================================================================

@Composable
fun WeatherHourlyChartCard(
    title: String,
    points: List<HourlyTempPoint>,
    highIndex: Int,
    lowIndex: Int,
    isFahrenheit: Boolean,
    effectiveLang: String,
    strings: WeatherLocalizedStrings,
    textFont: FontFamily,
    isLowEndDevice: Boolean,
    is24hFormat: Boolean,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    val pulsePhaseState = ps.salsa.tvlauncher.ui.common.rememberContinuousAnimationPhase(
        periodMillis = 2_800L,
        isActive = true,
        frameDelayMillis = 26L
    )
    val pulseAlphaState = remember(pulsePhaseState) {
        androidx.compose.runtime.derivedStateOf {
            0.45f + 0.55f * ((sin(pulsePhaseState.value * 2.0 * PI).toFloat() + 1f) * 0.5f)
        }
    }

    WeatherFocusableGlassCard(
        modifier = modifier.testTag("weather_hourly_chart_card"),
        cornerRadius = 18.dp,
        isLowEndDevice = isLowEndDevice
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 13.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Chart Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = textFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = WeatherCleanTextStyle,
                    modifier = Modifier.weight(1f)
                )
                if (points.isNotEmpty()) {
                    val safeHi = highIndex.coerceIn(0, points.lastIndex)
                    val safeLo = lowIndex.coerceIn(0, points.lastIndex)
                    val hiTxt = WeatherRepository.formatTempNumber(points[safeHi].tempC, isFahrenheit, effectiveLang)
                    val loTxt = WeatherRepository.formatTempNumber(points[safeLo].tempC, isFahrenheit, effectiveLang)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChartLegendBadge(
                            text = "${strings.highPrefix} $hiTxt°",
                            bgColor = TvAccentGold.copy(alpha = 0.22f),
                            textColor = TvAccentGoldRadiant,
                            textFont = textFont
                        )
                        ChartLegendBadge(
                            text = "${strings.lowPrefix} $loTxt°",
                            bgColor = WeatherSkyCyan.copy(alpha = 0.20f),
                            textColor = Color(0xFF7DD3FC),
                            textFont = textFont
                        )
                    }
                }
            }

            // Lightweight Canvas (Rain bars + Bezier temp curve + Temp labels + Now glow + High/Low badges)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 3.dp, bottom = 2.dp)
                ) {
                    if (points.size < 2) return@Canvas

                    val leftPad = 18.dp.toPx()
                    val rightPad = 18.dp.toPx()
                    val topPad = 26.dp.toPx()
                    val bottomPad = 19.dp.toPx()
                    val chartW = (size.width - leftPad - rightPad).coerceAtLeast(10f)
                    val chartH = (size.height - topPad - bottomPad).coerceAtLeast(10f)

                    val temps = points.map { WeatherRepository.convertTemp(it.tempC, isFahrenheit) }
                    val minT = (temps.minOrNull() ?: 0) - 2
                    val maxT = (temps.maxOrNull() ?: 30) + 2
                    val range = (maxT - minT).coerceAtLeast(4).toFloat()

                    val stepX = chartW / (points.size - 1).coerceAtLeast(1)
                    val coords = points.indices.map { i ->
                        val x = leftPad + i * stepX
                        val normY = ((temps[i] - minT) / range).coerceIn(0f, 1f)
                        val y = topPad + chartH * (1f - normY)
                        Offset(x, y)
                    }

                    // 1. Subtle horizontal gridlines
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 7f), 0f)
                    for (g in 0..2) {
                        val gy = topPad + chartH * (g / 2f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.08f),
                            start = Offset(leftPad, gy),
                            end = Offset(size.width - rightPad, gy),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashEffect
                        )
                    }

                    // 2. Rain-probability bar layer along the bottom
                    val maxRainBarH = chartH * 0.42f
                    val barWidth = (stepX * 0.34f).coerceIn(8.dp.toPx(), 18.dp.toPx())
                    val rainBaseY = topPad + chartH
                    points.forEachIndexed { idx, pt ->
                        if (pt.precipProbability > 0) {
                            val barH = (maxRainBarH * (pt.precipProbability / 100f)).coerceAtLeast(4.dp.toPx())
                            val bx = coords[idx].x - barWidth * 0.5f
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        WeatherSkyCyan.copy(alpha = 0.55f),
                                        Color(0xFF1D4ED8).copy(alpha = 0.22f)
                                    ),
                                    startY = rainBaseY - barH,
                                    endY = rainBaseY
                                ),
                                topLeft = Offset(bx, rainBaseY - barH),
                                size = Size(barWidth, barH),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                    }

                    // 3. Smooth Cubic Bezier curve + soft gradient area fill
                    val linePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 0 until coords.lastIndex) {
                            val p0 = coords[i]
                            val p1 = coords[i + 1]
                            val midX = (p0.x + p1.x) * 0.5f
                            cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                        }
                    }
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, rainBaseY)
                        lineTo(coords.first().x, rainBaseY)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                TvAccentGold.copy(alpha = 0.28f),
                                WeatherSkyCyan.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            startY = topPad,
                            endY = rainBaseY
                        )
                    )
                    drawPath(
                        path = linePath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(TvAccentGoldRadiant, Color(0xFFFBBF24), WeatherSkyCyan)
                        ),
                        style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // 4. Glowing "Now" marker + High/Low badges + 3-hourly temperature values
                    val safeHi = highIndex.coerceIn(0, points.lastIndex)
                    val safeLo = lowIndex.coerceIn(0, points.lastIndex)

                    points.forEachIndexed { idx, pt ->
                        val c = coords[idx]
                        val isHi = idx == safeHi
                        val isLo = idx == safeLo

                        if (pt.isNow) {
                            val pulseAlpha = pulseAlphaState.value
                            drawLine(
                                color = TvAccentGoldRadiant.copy(alpha = 0.65f * pulseAlpha),
                                start = Offset(c.x, topPad - 4.dp.toPx()),
                                end = Offset(c.x, rainBaseY),
                                strokeWidth = 1.6.dp.toPx(),
                                pathEffect = dashEffect
                            )
                            drawCircle(
                                color = TvAccentGoldRadiant.copy(alpha = 0.35f * pulseAlpha),
                                radius = 9.dp.toPx(),
                                center = c
                            )
                            val nowLayout = textMeasurer.measure(
                                text = strings.nowLabel,
                                style = TextStyle(
                                    color = Color(0xFF0A1426),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = textFont,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                            val pillW = nowLayout.size.width + 8.dp.toPx()
                            val pillH = nowLayout.size.height + 3.dp.toPx()
                            val pillLeft = (c.x - pillW * 0.5f).coerceIn(2f, size.width - pillW - 2f)
                            val pillTop = (rainBaseY + 2.dp.toPx()).coerceAtMost(size.height - pillH)
                            drawRoundRect(
                                color = TvAccentGoldRadiant,
                                topLeft = Offset(pillLeft, pillTop),
                                size = Size(pillW, pillH),
                                cornerRadius = CornerRadius(pillH * 0.5f, pillH * 0.5f)
                            )
                            drawText(
                                textLayoutResult = nowLayout,
                                topLeft = Offset(pillLeft + 4.dp.toPx(), pillTop + 1.5.dp.toPx())
                            )
                        }

                        val dotColor = when {
                            pt.isNow -> TvAccentGoldRadiant
                            isHi -> Color(0xFFFBBF24)
                            isLo -> WeatherSkyCyan
                            else -> Color.White
                        }
                        drawCircle(color = Color(0xFF0A1730), radius = 4.8.dp.toPx(), center = c)
                        drawCircle(color = dotColor, radius = 3.3.dp.toPx(), center = c)

                        val tempText = "${temps[idx]}°"
                        val tempLayout = textMeasurer.measure(
                            text = tempText,
                            style = TextStyle(
                                color = when {
                                    isHi -> Color(0xFF0A1426)
                                    isLo -> Color(0xFF061529)
                                    pt.isNow -> TvAccentGoldRadiant
                                    else -> Color.White
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = textFont,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            )
                        )
                        val labelW = tempLayout.size.width.toFloat()
                        val labelH = tempLayout.size.height.toFloat()
                        val lx = (c.x - labelW * 0.5f).coerceIn(2f, size.width - labelW - 2f)
                        val ly = (c.y - labelH - 8.dp.toPx()).coerceAtLeast(1f)

                        if (isHi || isLo) {
                            val badgeColor = if (isHi) TvAccentGoldRadiant else WeatherSkyCyan
                            val padX = 4.5.dp.toPx()
                            val padY = 1.5.dp.toPx()
                            drawRoundRect(
                                color = badgeColor,
                                topLeft = Offset((lx - padX).coerceAtLeast(0f), (ly - padY).coerceAtLeast(0f)),
                                size = Size(labelW + padX * 2f, labelH + padY * 2f),
                                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                            )
                        }
                        drawText(
                            textLayoutResult = tempLayout,
                            topLeft = Offset(lx, ly)
                        )
                    }
                }

                // Aligned Time Labels + Small Weather Icons underneath
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    points.forEach { pt ->
                        val shortHour = formatCompactChartHour(pt.timeLabel, is24hFormat, effectiveLang)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = shortHour,
                                color = if (pt.isNow) TvAccentGoldRadiant else WeatherSoftBlueText,
                                fontSize = 12.sp,
                                fontWeight = if (pt.isNow) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontFamily = textFont,
                                maxLines = 1,
                                textAlign = TextAlign.Center,
                                style = WeatherCleanTextStyle
                            )
                            WeatherConditionIconCanvas(
                                condition = pt.condition,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatCompactChartHour(rawHHmm: String, is24hFormat: Boolean, effectiveLang: String): String {
    val hour = rawHHmm.substringBefore(":").toIntOrNull() ?: return rawHHmm.take(2)
    return if (is24hFormat) {
        String.format(java.util.Locale.US, "%02d", hour)
    } else {
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val isAm = hour < 12
        val suffix = when (effectiveLang) {
            "ar" -> if (isAm) "ص" else "م"
            "fa", "ur" -> if (isAm) "ق.ظ" else "ب.ظ"
            else -> if (isAm) "a" else "p"
        }
        "$h12$suffix"
    }
}

@Composable
private fun ChartLegendBadge(
    text: String,
    bgColor: Color,
    textColor: Color,
    textFont: FontFamily
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = textFont,
            style = WeatherCleanTextStyle
        )
    }
}

// ============================================================================
// CORE SIDE METRIC CARDS (Humidity, Wind + Compass/Gusts, Pressure + Trend, UV + Scale Marker)
// ============================================================================

@Composable
fun WeatherSideMetricsColumn(
    weather: WeatherData,
    isFahrenheit: Boolean,
    effectiveLang: String,
    strings: WeatherLocalizedStrings,
    textFont: FontFamily,
    isLowEndDevice: Boolean,
    modifier: Modifier = Modifier
) {
    val (windVal, windUnit) = WeatherRepository.formatWindSpeed(weather.windSpeedKmh, isFahrenheit, effectiveLang)
    val (gustVal, _) = WeatherRepository.formatWindSpeed(weather.windGustsKmh, isFahrenheit, effectiveLang)
    val trendLabel = WeatherRepository.getPressureTrendLabel(weather.pressureTrend, effectiveLang)
    val trendColor = when (weather.pressureTrend) {
        PressureTrend.RISING -> Color(0xFF4ADE80)
        PressureTrend.FALLING -> Color(0xFFFCA5A5)
        PressureTrend.STEADY -> WeatherSkyCyan
    }
    val trendIcon = when (weather.pressureTrend) {
        PressureTrend.RISING -> Icons.Default.KeyboardArrowUp
        PressureTrend.FALLING -> Icons.Default.KeyboardArrowDown
        PressureTrend.STEADY -> Icons.AutoMirrored.Filled.ArrowForward
    }
    val uvLevelText = WeatherRepository.getUvCategoryLabel(weather.uvIndex, effectiveLang)

    // 2x2 Bento Grid of Core Metrics (Humidity, Wind, Pressure, UV)
    Column(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // TOP ROW: HUMIDITY + WIND
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. HUMIDITY TILE
            WeatherFocusableGlassCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("weather_humidity_card"),
                cornerRadius = 16.dp,
                isLowEndDevice = isLowEndDevice
            ) { _ ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = strings.humidity,
                            tint = WeatherSkyCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.humidity,
                            color = WeatherSoftBlueText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = textFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = WeatherCleanTextStyle
                        )
                    }
                    Text(
                        text = "${weather.humidityPercent}%",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = textFont,
                        maxLines = 1,
                        style = WeatherCleanTextStyle
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((weather.humidityPercent / 100f).coerceIn(0.05f, 1f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(3.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF7DD3FC))))
                        )
                    }
                }
            }

            // 2. WIND TILE (Speed + Compass Dial + Gusts)
            WeatherFocusableGlassCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("weather_wind_card"),
                cornerRadius = 16.dp,
                isLowEndDevice = isLowEndDevice
            ) { _ ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Air,
                            contentDescription = strings.wind,
                            tint = Color(0xFF7DD3FC),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.wind,
                            color = WeatherSoftBlueText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = textFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = WeatherCleanTextStyle
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = windVal,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = textFont,
                                maxLines = 1,
                                style = WeatherCleanTextStyle
                            )
                            Text(
                                text = windUnit,
                                color = WeatherMutedText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = textFont,
                                maxLines = 1,
                                style = WeatherCleanTextStyle,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                        WindCompassDial(
                            directionDeg = weather.windDirectionDeg,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    val windDirText = WeatherRepository.getWindDirectionLabel(weather.windDirectionDeg, effectiveLang)
                    Text(
                        text = "$windDirText • ${strings.gustsPrefix} $gustVal $windUnit",
                        color = TvAccentGoldRadiant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = textFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = WeatherCleanTextStyle
                    )
                }
            }
        }

        // BOTTOM ROW: PRESSURE + UV INDEX
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 3. PRESSURE TILE (hPa + Trend Arrow)
            WeatherFocusableGlassCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("weather_pressure_card"),
                cornerRadius = 16.dp,
                isLowEndDevice = isLowEndDevice
            ) { _ ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = strings.pressure,
                            tint = Color(0xFFA5B4FC),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.pressure,
                            color = WeatherSoftBlueText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = textFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = WeatherCleanTextStyle
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = weather.pressureHpa.toString(),
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = textFont,
                            maxLines = 1,
                            style = WeatherCleanTextStyle
                        )
                        Text(
                            text = strings.hpaUnit,
                            color = WeatherMutedText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = textFont,
                            maxLines = 1,
                            style = WeatherCleanTextStyle,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = trendIcon,
                            contentDescription = trendLabel,
                            tint = trendColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = trendLabel,
                            color = trendColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = textFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = WeatherCleanTextStyle
                        )
                    }
                }
            }

            // 4. UV INDEX TILE (Number + Category + Color Scale)
            WeatherFocusableGlassCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("weather_uv_card"),
                cornerRadius = 16.dp,
                isLowEndDevice = isLowEndDevice
            ) { _ ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WbSunny,
                            contentDescription = strings.uvIndex,
                            tint = TvAccentGoldRadiant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.uvIndex,
                            color = WeatherSoftBlueText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = textFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = WeatherCleanTextStyle
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = weather.uvIndex.toString(),
                            color = TvAccentGoldRadiant,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = textFont,
                            maxLines = 1,
                            style = WeatherCleanTextStyle
                        )
                        Text(
                            text = uvLevelText,
                            color = WeatherSoftBlueText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = textFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = WeatherCleanTextStyle,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                    UvColorScaleBar(
                        uvIndex = weather.uvIndex,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(11.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WindCompassDial(
    directionDeg: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = (size.minDimension * 0.5f) - 1.5.dp.toPx()

        drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = r,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.30f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )
        for (tick in 0 until 4) {
            val angleRad = (tick * 90.0 - 90.0) * PI / 180.0
            val tickColor = if (tick == 0) TvAccentGoldRadiant else Color.White.copy(alpha = 0.45f)
            drawLine(
                color = tickColor,
                start = Offset(cx + (cos(angleRad) * (r - 3.dp.toPx())).toFloat(), cy + (sin(angleRad) * (r - 3.dp.toPx())).toFloat()),
                end = Offset(cx + (cos(angleRad) * r).toFloat(), cy + (sin(angleRad) * r).toFloat()),
                strokeWidth = (if (tick == 0) 2.dp else 1.2.dp).toPx(),
                cap = StrokeCap.Round
            )
        }
        val rad = (directionDeg.toDouble() - 90.0) * PI / 180.0
        val tip = Offset(cx + (cos(rad) * (r * 0.78f)).toFloat(), cy + (sin(rad) * (r * 0.78f)).toFloat())
        val tail = Offset(cx - (cos(rad) * (r * 0.45f)).toFloat(), cy - (sin(rad) * (r * 0.45f)).toFloat())
        drawLine(
            color = TvAccentGoldRadiant,
            start = tail,
            end = tip,
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(color = TvAccentGoldRadiant, radius = 2.6.dp.toPx(), center = tip)
        drawCircle(color = Color.White, radius = 2.dp.toPx(), center = Offset(cx, cy))
    }
}

@Composable
private fun UvColorScaleBar(
    uvIndex: Int,
    modifier: Modifier = Modifier
) {
    val norm = (uvIndex / 11f).coerceIn(0f, 1f)
    Canvas(modifier = modifier) {
        val barH = 5.5.dp.toPx()
        val barTop = (size.height - barH) * 0.5f
        val barBrush = Brush.horizontalGradient(
            colors = listOf(
                Color(0xFF22C55E), // Low
                Color(0xFFEAB308), // Moderate
                Color(0xFFF97316), // High
                Color(0xFFEF4444), // Very High
                Color(0xFFA855F7)  // Extreme
            )
        )
        drawRoundRect(
            brush = barBrush,
            topLeft = Offset(0f, barTop),
            size = Size(size.width, barH),
            cornerRadius = CornerRadius(barH * 0.5f, barH * 0.5f)
        )
        val markerX = (norm * size.width).coerceIn(5.dp.toPx(), (size.width - 5.dp.toPx()).coerceAtLeast(5.dp.toPx()))
        val markerY = size.height * 0.5f
        drawCircle(color = Color(0xFF0A1730), radius = 5.2.dp.toPx(), center = Offset(markerX, markerY))
        drawCircle(color = Color.White, radius = 3.6.dp.toPx(), center = Offset(markerX, markerY))
    }
}

// ============================================================================
// 5-DAY FORECAST ROW (D-Pad Left/Right selects day & updates hourly chart live)
// ============================================================================

@Composable
fun WeatherFiveDayRow(
    dailyForecasts: List<DailyForecastItem>,
    selectedDayIndex: Int,
    isFahrenheit: Boolean,
    effectiveLang: String,
    strings: WeatherLocalizedStrings,
    textFont: FontFamily,
    isLowEndDevice: Boolean,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier,
    firstDayFocusRequester: FocusRequester? = null
) {
    val weekMin = remember(dailyForecasts) { dailyForecasts.minOfOrNull { it.minTempC } ?: 10 }
    val weekMax = remember(dailyForecasts) { dailyForecasts.maxOfOrNull { it.maxTempC } ?: 35 }
    val weekSpan = (weekMax - weekMin).coerceAtLeast(1).toFloat()
    val shownDays = remember(dailyForecasts) { dailyForecasts.take(5) }
    val targetFocusIdx = selectedDayIndex.coerceIn(0, (shownDays.size - 1).coerceAtLeast(0))

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("weather_five_day_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        shownDays.forEachIndexed { index, item ->
            val isSelected = index == selectedDayIndex
            val hiStr = WeatherRepository.formatTempNumber(item.maxTempC, isFahrenheit, effectiveLang)
            val loStr = WeatherRepository.formatTempNumber(item.minTempC, isFahrenheit, effectiveLang)
            val condText = WeatherRepository.getConditionLabel(item.condition, effectiveLang)
            val dayLabel = if (index == 0) {
                strings.todayLabel
            } else if (effectiveLang == "en" && item.dayLabel.isNotBlank()) {
                item.dayLabel
            } else {
                WeatherRepository.formatDayAndDate(item.dateMillis, effectiveLang)
            }

            WeatherFocusableGlassCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("weather_day_card_$index"),
                cornerRadius = 16.dp,
                isSelected = isSelected,
                isLowEndDevice = isLowEndDevice,
                focusRequester = if (index == targetFocusIdx) firstDayFocusRequester else null,
                onFocused = { onSelectDay(index) },
                onClick = { onSelectDay(index) }
            ) { _ ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top: Day Label + Rain Probability
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dayLabel,
                            color = if (isSelected) TvAccentGoldRadiant else Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = textFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = WeatherCleanTextStyle,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = strings.rainChanceLabel,
                                tint = WeatherSkyCyan,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${item.precipProbability}%",
                                color = Color(0xFFBAE6FD),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = textFont,
                                maxLines = 1,
                                style = WeatherCleanTextStyle
                            )
                        }
                    }

                    // Middle: Weather Icon + Condition Text
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WeatherConditionIconCanvas(
                            condition = item.condition,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = condText,
                            color = WeatherSoftBlueText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = textFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = WeatherCleanTextStyle,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Bottom: High / Low temps + proportional range bar
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$hiStr°",
                                color = TvAccentGoldRadiant,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = textFont,
                                style = WeatherCleanTextStyle
                            )
                            Text(
                                text = "$loStr°",
                                color = WeatherSkyCyan,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = textFont,
                                style = WeatherCleanTextStyle
                            )
                        }
                        val startFrac = ((item.minTempC - weekMin) / weekSpan).coerceIn(0f, 0.85f)
                        val endFrac = ((item.maxTempC - weekMin) / weekSpan).coerceIn(startFrac + 0.12f, 1f)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                        ) {
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.14f),
                                cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
                            )
                            drawRoundRect(
                                brush = Brush.horizontalGradient(listOf(WeatherSkyCyan, TvAccentGoldRadiant)),
                                topLeft = Offset(size.width * startFrac, 0f),
                                size = Size(size.width * (endFrac - startFrac), size.height),
                                cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// EXTENDED ATMOSPHERIC CARDS (Sunrise/Sunset Sun-Arc, Visibility, AQI Badge, Dew Point)
// ============================================================================

@Composable
fun WeatherExtendedDetailsRow(
    weather: WeatherData,
    selectedDayIndex: Int,
    isFahrenheit: Boolean,
    effectiveLang: String,
    strings: WeatherLocalizedStrings,
    textFont: FontFamily,
    isLowEndDevice: Boolean,
    twoByTwo: Boolean = false,
    modifier: Modifier = Modifier,
    firstCardFocusRequester: FocusRequester? = null
) {
    val activeDay = weather.dailyForecasts.getOrNull(selectedDayIndex)
    val sunrise = activeDay?.sunriseTime ?: weather.sunriseTime
    val sunset = activeDay?.sunsetTime ?: weather.sunsetTime
    val (visVal, visUnit) = WeatherRepository.formatVisibility(weather.visibilityKm, isFahrenheit, effectiveLang)
    val visDesc = WeatherRepository.getVisibilityLabel(weather.visibilityKm, effectiveLang)
    val aqiLabel = WeatherRepository.getAqiLabel(weather.aqiIndex, effectiveLang)
    val aqiColor = when {
        weather.aqiIndex <= 50 -> Color(0xFF4ADE80)
        weather.aqiIndex <= 100 -> Color(0xFFFACC15)
        weather.aqiIndex <= 150 -> Color(0xFFFB923C)
        weather.aqiIndex <= 200 -> Color(0xFFF87171)
        else -> Color(0xFFC084FC)
    }
    val dewNum = WeatherRepository.formatTempNumber(weather.dewPointC, isFahrenheit, effectiveLang)
    val dewDesc = WeatherRepository.getDewPointLabel(weather.dewPointC, effectiveLang)

    val sunCard: @Composable (Modifier) -> Unit = { cardModifier ->
        WeatherFocusableGlassCard(
            modifier = cardModifier.testTag("weather_sun_arc_card"),
            cornerRadius = 16.dp,
            isLowEndDevice = isLowEndDevice,
            focusRequester = firstCardFocusRequester
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = strings.sunriseLabel,
                        tint = TvAccentGoldRadiant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${strings.sunriseLabel} / ${strings.sunsetLabel}",
                        color = WeatherSoftBlueText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = textFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = WeatherCleanTextStyle
                    )
                }

                SunArcCanvas(
                    progress = weather.sunProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = sunrise,
                        color = TvAccentGoldRadiant,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = textFont,
                        style = WeatherCleanTextStyle
                    )
                    Text(
                        text = sunset,
                        color = Color(0xFFFDBA74),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = textFont,
                        style = WeatherCleanTextStyle
                    )
                }
            }
        }
    }

    val visibilityCard: @Composable (Modifier) -> Unit = { cardModifier ->
        WeatherFocusableGlassCard(
            modifier = cardModifier.testTag("weather_visibility_card"),
            cornerRadius = 16.dp,
            isLowEndDevice = isLowEndDevice
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = strings.visibilityLabel,
                        tint = WeatherSkyCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.visibilityLabel,
                        color = WeatherSoftBlueText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = textFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = WeatherCleanTextStyle
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = visVal,
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = textFont,
                            maxLines = 1,
                            style = WeatherCleanTextStyle
                        )
                        Text(
                            text = visUnit,
                            color = WeatherSkyCyan,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = textFont,
                            maxLines = 1,
                            style = WeatherCleanTextStyle,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }

                    Text(
                        text = visDesc,
                        color = Color(0xFFBAE6FD),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = textFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = WeatherCleanTextStyle,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
        }
    }

    val aqiCard: @Composable (Modifier) -> Unit = { cardModifier ->
        WeatherFocusableGlassCard(
            modifier = cardModifier.testTag("weather_aqi_card"),
            cornerRadius = 16.dp,
            isLowEndDevice = isLowEndDevice
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Air,
                        contentDescription = strings.airQualityLabel,
                        tint = aqiColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.airQualityLabel,
                        color = WeatherSoftBlueText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = textFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = WeatherCleanTextStyle
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = weather.aqiIndex.toString(),
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = textFont,
                        maxLines = 1,
                        style = WeatherCleanTextStyle
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(aqiColor.copy(alpha = 0.24f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = aqiLabel,
                            color = aqiColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = textFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = WeatherCleanTextStyle
                        )
                    }
                }
            }
        }
    }

    val dewCard: @Composable (Modifier) -> Unit = { cardModifier ->
        WeatherFocusableGlassCard(
            modifier = cardModifier.testTag("weather_dew_point_card"),
            cornerRadius = 16.dp,
            isLowEndDevice = isLowEndDevice
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Opacity,
                        contentDescription = strings.dewPointLabel,
                        tint = Color(0xFF67E8F9),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.dewPointLabel,
                        color = WeatherSoftBlueText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = textFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = WeatherCleanTextStyle
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "$dewNum°",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = textFont,
                        maxLines = 1,
                        style = WeatherCleanTextStyle
                    )

                    Text(
                        text = dewDesc,
                        color = Color(0xFFA5F3FC),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = textFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = WeatherCleanTextStyle,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
        }
    }

    if (twoByTwo) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .testTag("weather_extended_details_row"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sunCard(Modifier.weight(1f).fillMaxHeight())
                visibilityCard(Modifier.weight(1f).fillMaxHeight())
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                aqiCard(Modifier.weight(1f).fillMaxHeight())
                dewCard(Modifier.weight(1f).fillMaxHeight())
            }
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .testTag("weather_extended_details_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sunCard(Modifier.weight(1f).fillMaxHeight())
            visibilityCard(Modifier.weight(1f).fillMaxHeight())
            aqiCard(Modifier.weight(1f).fillMaxHeight())
            dewCard(Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun SunArcCanvas(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(modifier = modifier) {
        val padX = 12.dp.toPx()
        val horizonY = size.height - 5.dp.toPx()
        val arcW = (size.width - padX * 2f).coerceAtLeast(10f)
        val arcR = (arcW * 0.5f).coerceAtMost((size.height - 10.dp.toPx()).coerceAtLeast(8f))
        val cx = size.width * 0.5f

        drawLine(
            color = Color.White.copy(alpha = 0.25f),
            start = Offset(padX * 0.5f, horizonY),
            end = Offset(size.width - padX * 0.5f, horizonY),
            strokeWidth = 1.2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
        )

        val arcLeft = cx - arcR
        val arcTop = horizonY - arcR
        val arcSize = Size(arcR * 2f, arcR * 2f)

        drawArc(
            color = Color.White.copy(alpha = 0.22f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(arcLeft, arcTop),
            size = arcSize,
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
        )

        drawArc(
            brush = Brush.horizontalGradient(listOf(Color(0xFFF59E0B), TvAccentGoldRadiant)),
            startAngle = 180f,
            sweepAngle = 180f * clamped,
            useCenter = false,
            topLeft = Offset(arcLeft, arcTop),
            size = arcSize,
            style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
        )

        val angleRad = (180.0 + 180.0 * clamped) * PI / 180.0
        val sunX = cx + (cos(angleRad) * arcR).toFloat()
        val sunY = horizonY + (sin(angleRad) * arcR).toFloat()
        drawCircle(color = TvAccentGoldRadiant.copy(alpha = 0.35f), radius = 8.dp.toPx(), center = Offset(sunX, sunY))
        drawCircle(color = TvAccentGoldRadiant, radius = 4.6.dp.toPx(), center = Offset(sunX, sunY))
        drawCircle(color = Color.White, radius = 2.3.dp.toPx(), center = Offset(sunX, sunY))
    }
}

// ============================================================================
// LOADING SKELETON & ERROR STATE
// ============================================================================

@Composable
fun WeatherLoadingSkeleton(
    isLowEndDevice: Boolean,
    modifier: Modifier = Modifier
) {
    val shimmerAlpha = if (!isLowEndDevice) {
        val transition = rememberInfiniteTransition(label = "weather_skeleton")
        transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.60f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "shimmer_alpha"
        ).value
    } else {
        0.38f
    }

    val blockColor = Color(0xFF1E3A63).copy(alpha = shimmerAlpha)
    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("weather_loading_skeleton"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.51f),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(0.24f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(blockColor)
            )
            Box(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(blockColor)
            )
            Column(
                modifier = Modifier
                    .weight(0.34f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        repeat(2) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(blockColor)
                            )
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.265f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(5) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(blockColor)
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.225f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(4) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(blockColor)
                )
            }
        }
    }
}

@Composable
fun WeatherErrorCard(
    message: String,
    strings: WeatherLocalizedStrings,
    textFont: FontFamily,
    isLowEndDevice: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF281322).copy(alpha = 0.84f))
            .padding(28.dp)
            .testTag("weather_error_card"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = strings.errorTitle,
            tint = Color(0xFFFCA5A5),
            modifier = Modifier.size(48.dp)
        )
        Text(
            text = message,
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = textFont,
            textAlign = TextAlign.Center,
            style = WeatherCleanTextStyle
        )
        WeatherFocusableGlassCard(
            modifier = Modifier
                .heightIn(min = 52.dp)
                .testTag("weather_error_retry_btn"),
            cornerRadius = 16.dp,
            isLowEndDevice = isLowEndDevice,
            onClick = onRetry
        ) { _ ->
            Row(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = strings.retryLabel,
                    tint = TvAccentGoldRadiant,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = strings.retryLabel,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = textFont,
                    style = WeatherCleanTextStyle
                )
            }
        }
    }
}
