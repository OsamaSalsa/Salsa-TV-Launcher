package ps.salsa.tvlauncher.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun resolveCreativeBroadcastThemeSpec(themeId: String): BroadcastThemeSpec? {
    return when (themeId) {
        BroadcastThemeIds.AURORA_WAVE -> BroadcastThemeSpec(
            id = BroadcastThemeIds.AURORA_WAVE,
            primaryColor = Color(0xFFECFDF5),
            secondaryColor = Color(0xFF34F5C5),
            badgeAccentColor = Color(0xFF10B981),
            backdropTint = Color(0xFF021318),
            dimAlpha = 0.24f,
            glowPrimary = Color(0xFF2DD4BF),
            glowSecondary = Color(0xFFC084FC),
            motionStyle = BroadcastMotionStyle.AURORA_RIPPLE,
            layoutMode = BroadcastLayoutMode.AURORA_GLASS_CARD,
            frameStyle = BroadcastFrameStyle.AURORA_RIBBONS,
            backdropPalette = BroadcastBackdropPalette(
                baseTop = Color(0xFF02121A),
                baseBottom = Color(0xFF0B2239),
                shiftTop = Color(0xFF130B2E),
                shiftBottom = Color(0xFF062A2C),
                shadowColorPrimary = Color(0xFF0D9488),
                shadowColorContrast = Color(0xFF9333EA),
                vignetteTint = Color(0xFF01080E)
            )
        )

        BroadcastThemeIds.SYNTHWAVE_RETRO -> BroadcastThemeSpec(
            id = BroadcastThemeIds.SYNTHWAVE_RETRO,
            primaryColor = Color(0xFFFFF1F8),
            secondaryColor = Color(0xFFFF9E00),
            badgeAccentColor = Color(0xFFFF2A85),
            backdropTint = Color(0xFF130424),
            dimAlpha = 0.25f,
            glowPrimary = Color(0xFFFF2A85),
            glowSecondary = Color(0xFF22D3EE),
            motionStyle = BroadcastMotionStyle.SYNTH_SLAM_ZOOM,
            layoutMode = BroadcastLayoutMode.RETRO_HORIZON_STAGE,
            frameStyle = BroadcastFrameStyle.RETRO_SUN_GRID,
            backdropPalette = BroadcastBackdropPalette(
                baseTop = Color(0xFF140426),
                baseBottom = Color(0xFF2B093C),
                shiftTop = Color(0xFF24052B),
                shiftBottom = Color(0xFF0E1638),
                shadowColorPrimary = Color(0xFFDB2777),
                shadowColorContrast = Color(0xFF0891B2),
                vignetteTint = Color(0xFF090212)
            )
        )

        BroadcastThemeIds.COSMIC_ORBIT -> BroadcastThemeSpec(
            id = BroadcastThemeIds.COSMIC_ORBIT,
            primaryColor = Color(0xFFF0F9FF),
            secondaryColor = Color(0xFF38BDF8),
            badgeAccentColor = Color(0xFF0284C7),
            backdropTint = Color(0xFF030714),
            dimAlpha = 0.26f,
            glowPrimary = Color(0xFF38BDF8),
            glowSecondary = Color(0xFFFBBF24),
            motionStyle = BroadcastMotionStyle.ORBIT_SPIRAL_DRIFT,
            layoutMode = BroadcastLayoutMode.ORBITAL_HALO,
            frameStyle = BroadcastFrameStyle.STARFIELD_ORBIT,
            backdropPalette = BroadcastBackdropPalette(
                baseTop = Color(0xFF030716),
                baseBottom = Color(0xFF0A1633),
                shiftTop = Color(0xFF0E0926),
                shiftBottom = Color(0xFF04142B),
                shadowColorPrimary = Color(0xFF1D4ED8),
                shadowColorContrast = Color(0xFFD97706),
                vignetteTint = Color(0xFF01030A)
            )
        )

        BroadcastThemeIds.GOLD_ARABESQUE -> BroadcastThemeSpec(
            id = BroadcastThemeIds.GOLD_ARABESQUE,
            primaryColor = Color(0xFFFFF8EC),
            secondaryColor = Color(0xFFE5A93B),
            badgeAccentColor = Color(0xFFD97706),
            backdropTint = Color(0xFF140610),
            dimAlpha = 0.28f,
            glowPrimary = Color(0xFFF59E0B),
            glowSecondary = Color(0xFF2DD4BF),
            motionStyle = BroadcastMotionStyle.SILK_CURTAIN_BLOOM,
            layoutMode = BroadcastLayoutMode.ARABESQUE_ARCH,
            frameStyle = BroadcastFrameStyle.ARABESQUE_GEOMETRY,
            backdropPalette = BroadcastBackdropPalette(
                baseTop = Color(0xFF160711),
                baseBottom = Color(0xFF2A0E1D),
                shiftTop = Color(0xFF0C181C),
                shiftBottom = Color(0xFF1F1208),
                shadowColorPrimary = Color(0xFFB45309),
                shadowColorContrast = Color(0xFF0F766E),
                vignetteTint = Color(0xFF0A0308)
            )
        )

        BroadcastThemeIds.VINYL_EQUALIZER -> BroadcastThemeSpec(
            id = BroadcastThemeIds.VINYL_EQUALIZER,
            primaryColor = Color(0xFFFFFBEB),
            secondaryColor = Color(0xFFFB7185),
            badgeAccentColor = Color(0xFFF43F5E),
            backdropTint = Color(0xFF120808),
            dimAlpha = 0.27f,
            glowPrimary = Color(0xFFF43F5E),
            glowSecondary = Color(0xFFF97316),
            motionStyle = BroadcastMotionStyle.PULSE_CADENCE,
            layoutMode = BroadcastLayoutMode.STUDIO_SPECTRUM_DECK,
            frameStyle = BroadcastFrameStyle.SPECTRUM_WAVES,
            backdropPalette = BroadcastBackdropPalette(
                baseTop = Color(0xFF130807),
                baseBottom = Color(0xFF261014),
                shiftTop = Color(0xFF1C0C1A),
                shiftBottom = Color(0xFF241309),
                shadowColorPrimary = Color(0xFFE11D48),
                shadowColorContrast = Color(0xFFEA580C),
                vignetteTint = Color(0xFF090404)
            )
        )

        BroadcastThemeIds.PRISM_HOLOGRAM -> BroadcastThemeSpec(
            id = BroadcastThemeIds.PRISM_HOLOGRAM,
            primaryColor = Color(0xFFF8FAFC),
            secondaryColor = Color(0xFFA78BFA),
            badgeAccentColor = Color(0xFF8B5CF6),
            backdropTint = Color(0xFF080A18),
            dimAlpha = 0.24f,
            glowPrimary = Color(0xFFA78BFA),
            glowSecondary = Color(0xFF2DD4BF),
            motionStyle = BroadcastMotionStyle.PRISM_FACET_SHIFT,
            layoutMode = BroadcastLayoutMode.PRISM_GLASS_SLATE,
            frameStyle = BroadcastFrameStyle.PRISM_SHARDS,
            backdropPalette = BroadcastBackdropPalette(
                baseTop = Color(0xFF080B1A),
                baseBottom = Color(0xFF141834),
                shiftTop = Color(0xFF120D29),
                shiftBottom = Color(0xFF0B222E),
                shadowColorPrimary = Color(0xFF7C3AED),
                shadowColorContrast = Color(0xFF14B8A6),
                vignetteTint = Color(0xFF04050D)
            )
        )

        else -> null
    }
}

internal data class BroadcastCreativeStageParams(
    val themeSpec: BroadcastThemeSpec,
    val displayedText: String,
    val headlineColor: Color,
    val studioAccentColor: Color,
    val headlineFont: FontFamily,
    val headlineFontSize: TextUnit,
    val headlineLineHeight: TextUnit,
    val safeIndex: Int,
    val totalLines: Int,
    val textAlpha: Float,
    val textSlideX: Float,
    val textSlideY: Float,
    val textScale: Float,
    val textTiltDeg: Float,
    val accentBarScale: Float,
    val chromeReveal: Float,
    val lineProgress: Float,
    val studioPhase: Float,
    val livePulse: Float,
    val scanLineProgress: Float,
    val slideHorizontalPx: Float,
    val slideVerticalPx: Float,
    val horizontalSign: Float
)

internal fun DrawScope.drawCreativeBroadcastFrameBackdrop(
    themeSpec: BroadcastThemeSpec,
    studioPhase: Float,
    scanLineProgress: Float,
    livePulse: Float
) {
    val w = size.width
    val h = size.height

    when (themeSpec.frameStyle) {
        BroadcastFrameStyle.AURORA_RIBBONS -> {
            // Soft twinkling northern stars
            for (i in 0 until 26) {
                val sx = w * (((i * 73 + 19) % 97) / 97f)
                val sy = h * (((i * 41 + 11) % 72) / 100f)
                val twinkle = 0.25f + 0.55f * (0.5f + 0.5f * sin(studioPhase * 2f + i * 0.9f))
                drawCircle(
                    color = Color.White.copy(alpha = twinkle * 0.45f),
                    radius = (1.3f + (i % 3) * 0.7f),
                    center = Offset(sx, sy)
                )
            }

            // Three flowing Northern Lights curtains
            val bandColors = listOf(
                themeSpec.glowPrimary.copy(alpha = 0.22f),
                themeSpec.glowSecondary.copy(alpha = 0.18f),
                Color(0xFF67E8F9).copy(alpha = 0.14f)
            )
            bandColors.forEachIndexed { idx, col ->
                val baseY = h * (0.24f + idx * 0.13f)
                val amp = h * (0.06f + idx * 0.015f)
                val phaseOffset = idx * 1.35f
                val path = Path().apply {
                    moveTo(0f, baseY + amp * sin(studioPhase + phaseOffset))
                    val steps = 8
                    for (s in 1..steps) {
                        val x = w * (s.toFloat() / steps)
                        val y = baseY + amp * sin(studioPhase + phaseOffset + s * 0.85f)
                        lineTo(x, y)
                    }
                    lineTo(w, baseY + h * 0.24f)
                    lineTo(0f, baseY + h * 0.24f)
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, col, Color.Transparent),
                        startY = baseY - amp,
                        endY = baseY + h * 0.24f
                    )
                )
            }
        }

        BroadcastFrameStyle.RETRO_SUN_GRID -> {
            // Iconic sliced retro sunset sun
            val sunCenter = Offset(w * 0.5f, h * 0.44f)
            val sunRadius = minOf(w, h) * 0.24f
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFD166).copy(alpha = 0.42f),
                        Color(0xFFFF2A85).copy(alpha = 0.34f),
                        Color(0xFF7C3AED).copy(alpha = 0.08f)
                    ),
                    startY = sunCenter.y - sunRadius,
                    endY = sunCenter.y + sunRadius
                ),
                radius = sunRadius,
                center = sunCenter
            )
            // Horizontal scanline slices across bottom half of the sun
            for (slice in 0 until 5) {
                val sy = sunCenter.y + sunRadius * (0.14f + slice * 0.16f)
                val sh = (3f + slice * 2.2f)
                drawRect(
                    color = themeSpec.backdropPalette.baseBottom.copy(alpha = 0.85f),
                    topLeft = Offset(sunCenter.x - sunRadius, sy),
                    size = Size(sunRadius * 2f, sh)
                )
            }

            // 3D Perspective Neon Horizon Grid
            val horizonY = h * 0.62f
            val gridGlow = themeSpec.glowSecondary.copy(alpha = 0.24f)
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, themeSpec.glowPrimary.copy(alpha = 0.65f), Color.Transparent)
                ),
                start = Offset(0f, horizonY),
                end = Offset(w, horizonY),
                strokeWidth = 2.5f
            )
            for (lineIdx in -7..7) {
                val topX = w * 0.5f + lineIdx * (w * 0.045f)
                val botX = w * 0.5f + lineIdx * (w * 0.14f)
                drawLine(
                    color = gridGlow,
                    start = Offset(topX, horizonY),
                    end = Offset(botX, h),
                    strokeWidth = 1.4f
                )
            }
            for (row in 1..6) {
                val t = ((row / 6f) + scanLineProgress * (1f / 6f)) % 1f
                val curvedY = horizonY + (h - horizonY) * (t * t)
                drawLine(
                    color = themeSpec.glowPrimary.copy(alpha = 0.18f * t),
                    start = Offset(0f, curvedY),
                    end = Offset(w, curvedY),
                    strokeWidth = 1.5f
                )
            }
        }

        BroadcastFrameStyle.STARFIELD_ORBIT -> {
            // Multi-depth starfield
            for (i in 0 until 44) {
                val sx = w * (((i * 89 + 23) % 99) / 99f)
                val sy = h * (((i * 53 + 17) % 95) / 95f)
                val pulse = 0.30f + 0.70f * (0.5f + 0.5f * sin(studioPhase * 2f + i * 0.7f))
                val r = if (i % 5 == 0) 2.6f else 1.4f
                drawCircle(
                    color = Color.White.copy(alpha = pulse * 0.55f),
                    radius = r,
                    center = Offset(sx, sy)
                )
            }

            // Concentric celestial orbital rings + moving planetary satellites
            val center = Offset(w * 0.5f, h * 0.5f)
            val radii = listOf(minOf(w, h) * 0.30f, minOf(w, h) * 0.42f, minOf(w, h) * 0.55f)
            radii.forEachIndexed { idx, r ->
                drawCircle(
                    color = (if (idx % 2 == 0) themeSpec.glowPrimary else themeSpec.glowSecondary).copy(alpha = 0.14f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.5f)
                )
                val angle = studioPhase * (if (idx % 2 == 0) 1f else -0.75f) + idx * 2.1f
                val satPos = Offset(center.x + r * cos(angle), center.y + r * sin(angle))
                drawCircle(
                    color = (if (idx % 2 == 0) themeSpec.glowPrimary else themeSpec.glowSecondary).copy(alpha = 0.72f),
                    radius = (4.5f + idx * 1.2f),
                    center = satPos
                )
            }
        }

        BroadcastFrameStyle.ARABESQUE_GEOMETRY -> {
            // Subtle rotating 8-point geometric star medallions on left and right wings
            val medallionRadius = minOf(w, h) * 0.24f
            val wingCenters = listOf(
                Offset(w * 0.14f, h * 0.52f),
                Offset(w * 0.86f, h * 0.52f)
            )
            wingCenters.forEachIndexed { idx, center ->
                val rotDeg = (studioPhase * 180f / PI.toFloat()) * (if (idx == 0) 0.35f else -0.35f)
                rotate(degrees = rotDeg, pivot = center) {
                    val squareHalf = medallionRadius * 0.72f
                    val strokeColor = themeSpec.secondaryColor.copy(alpha = 0.15f)
                    drawRect(
                        color = strokeColor,
                        topLeft = Offset(center.x - squareHalf, center.y - squareHalf),
                        size = Size(squareHalf * 2f, squareHalf * 2f),
                        style = Stroke(width = 1.8f)
                    )
                    rotate(degrees = 45f, pivot = center) {
                        drawRect(
                            color = themeSpec.glowSecondary.copy(alpha = 0.13f),
                            topLeft = Offset(center.x - squareHalf, center.y - squareHalf),
                            size = Size(squareHalf * 2f, squareHalf * 2f),
                            style = Stroke(width = 1.8f)
                        )
                    }
                    drawCircle(
                        color = strokeColor,
                        radius = medallionRadius * 0.48f,
                        center = center,
                        style = Stroke(width = 1.4f)
                    )
                }
            }
            // Warm lantern bokeh particles
            for (i in 0 until 12) {
                val lx = w * (((i * 61 + 13) % 91) / 91f)
                val ly = h * (0.18f + ((i * 29) % 66) / 100f + 0.03f * sin(studioPhase + i))
                drawCircle(
                    color = themeSpec.glowPrimary.copy(alpha = 0.09f + 0.05f * livePulse),
                    radius = 12f + (i % 4) * 8f,
                    center = Offset(lx, ly)
                )
            }
        }

        BroadcastFrameStyle.SPECTRUM_WAVES -> {
            // Sweeping acoustic soundwaves + rhythmic studio equalizer columns
            val midY = h * 0.78f
            val wavePath = Path().apply {
                moveTo(0f, midY)
                val segments = 32
                for (s in 0..segments) {
                    val x = w * (s.toFloat() / segments)
                    val y = midY + h * 0.05f * sin(studioPhase * 3f + s * 0.45f) * cos(s * 0.2f + studioPhase)
                    lineTo(x, y)
                }
            }
            drawPath(
                path = wavePath,
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, themeSpec.glowPrimary.copy(alpha = 0.45f), themeSpec.glowSecondary.copy(alpha = 0.45f), Color.Transparent)
                ),
                style = Stroke(width = 3f)
            )

            val barCount = 28
            val barSpacing = w / (barCount + 4f)
            for (b in 0 until barCount) {
                val bx = barSpacing * (b + 2f)
                val norm = 0.25f + 0.75f * abs(sin(studioPhase * 4f + b * 0.55f))
                val bh = h * 0.14f * norm
                drawRoundRect(
                    color = (if (b % 2 == 0) themeSpec.glowPrimary else themeSpec.glowSecondary).copy(alpha = 0.16f),
                    topLeft = Offset(bx, h - bh - h * 0.08f),
                    size = Size(barSpacing * 0.45f, bh),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }

        BroadcastFrameStyle.PRISM_SHARDS -> {
            // Floating iridescent glass light shards
            val shardDrift = sin(studioPhase) * w * 0.04f
            for (i in 0 until 5) {
                val xStart = w * (0.10f + i * 0.20f) + shardDrift * (if (i % 2 == 0) 1f else -1f)
                val shardWidth = w * 0.09f
                val path = Path().apply {
                    moveTo(xStart, 0f)
                    lineTo(xStart + shardWidth, 0f)
                    lineTo(xStart + shardWidth * 2.2f, h)
                    lineTo(xStart + shardWidth * 1.2f, h)
                    close()
                }
                val col = if (i % 2 == 0) themeSpec.glowPrimary else themeSpec.glowSecondary
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, col.copy(alpha = 0.10f), Color.Transparent)
                    )
                )
            }
        }

        else -> {}
    }
}

@Composable
internal fun BroadcastCreativeThemeStage(params: BroadcastCreativeStageParams) {
    val themeSpec = params.themeSpec
    val headlineColor = params.headlineColor
    val studioAccentColor = params.studioAccentColor

    when (themeSpec.layoutMode) {
        BroadcastLayoutMode.AURORA_GLASS_CARD -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 72.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(min = 520.dp, max = 1040.dp)
                        .graphicsLayer {
                            alpha = params.textAlpha
                            translationY = params.textSlideY * params.slideVerticalPx +
                                (4f * sin(params.studioPhase * 2f))
                            scaleX = params.textScale
                            scaleY = params.textScale
                        }
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF041C24).copy(alpha = 0.72f),
                                    Color(0xFF0F102B).copy(alpha = 0.76f)
                                )
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.horizontalGradient(
                                listOf(
                                    themeSpec.glowPrimary.copy(alpha = 0.75f),
                                    themeSpec.glowSecondary.copy(alpha = 0.75f),
                                    themeSpec.glowPrimary.copy(alpha = 0.75f)
                                )
                            ),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .padding(horizontal = 46.dp, vertical = 34.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(3.dp)
                            .graphicsLayer { scaleX = params.accentBarScale }
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(themeSpec.glowPrimary, themeSpec.glowSecondary)
                                )
                            )
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    Text(
                        text = params.displayedText,
                        color = headlineColor,
                        fontSize = params.headlineFontSize,
                        lineHeight = params.headlineLineHeight,
                        fontWeight = FontWeight.Bold,
                        fontFamily = params.headlineFont,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontFamily = params.headlineFont,
                            shadow = Shadow(
                                color = themeSpec.glowPrimary.copy(alpha = 0.45f),
                                blurRadius = 24f,
                                offset = Offset(0f, 3f)
                            )
                        )
                    )
                    Spacer(modifier = Modifier.height(26.dp))
                    Box(
                        modifier = Modifier
                            .width(240.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(params.lineProgress.coerceIn(0f, 1f))
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(themeSpec.glowPrimary, themeSpec.glowSecondary)
                                    )
                                )
                        )
                    }
                }
            }
        }

        BroadcastLayoutMode.RETRO_HORIZON_STAGE -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 64.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(min = 500.dp, max = 1080.dp)
                        .graphicsLayer {
                            alpha = params.textAlpha
                            scaleX = params.textScale
                            scaleY = params.textScale
                            rotationZ = params.textTiltDeg
                            transformOrigin = TransformOrigin.Center
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(themeSpec.badgeAccentColor.copy(alpha = 0.24f))
                            .border(1.dp, themeSpec.secondaryColor.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = String.format(Locale.US, "SYNTH // CH-%02d", params.safeIndex + 1),
                            color = themeSpec.secondaryColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .graphicsLayer { scaleX = params.accentBarScale }
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, themeSpec.glowPrimary, themeSpec.glowSecondary, Color.Transparent)
                                )
                            )
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = params.displayedText,
                        color = headlineColor,
                        fontSize = params.headlineFontSize,
                        lineHeight = params.headlineLineHeight,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = params.headlineFont,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontFamily = params.headlineFont,
                            shadow = Shadow(
                                color = themeSpec.badgeAccentColor.copy(alpha = 0.72f),
                                blurRadius = 26f,
                                offset = Offset(0f, 4f)
                            )
                        )
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .graphicsLayer { scaleX = params.accentBarScale }
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, themeSpec.glowSecondary, themeSpec.glowPrimary, Color.Transparent)
                                )
                            )
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Box(
                        modifier = Modifier
                            .width(260.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(params.lineProgress.coerceIn(0f, 1f))
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(themeSpec.badgeAccentColor, themeSpec.secondaryColor)
                                    )
                                )
                        )
                    }
                }
            }
        }

        BroadcastLayoutMode.ORBITAL_HALO -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 84.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(max = 980.dp)
                        .graphicsLayer {
                            alpha = params.textAlpha
                            translationX = params.textSlideX * params.slideHorizontalPx * params.horizontalSign
                            translationY = params.textSlideY * params.slideVerticalPx
                            scaleX = params.textScale
                            scaleY = params.textScale
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(themeSpec.glowSecondary.copy(alpha = params.livePulse))
                        )
                        Text(
                            text = String.format(Locale.US, "ORBIT %02d / %02d", params.safeIndex + 1, params.totalLines.coerceAtLeast(1)),
                            color = themeSpec.secondaryColor,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                    Text(
                        text = params.displayedText,
                        color = headlineColor,
                        fontSize = params.headlineFontSize,
                        lineHeight = params.headlineLineHeight,
                        fontWeight = FontWeight.Bold,
                        fontFamily = params.headlineFont,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontFamily = params.headlineFont,
                            shadow = Shadow(
                                color = themeSpec.glowPrimary.copy(alpha = 0.50f),
                                blurRadius = 26f,
                                offset = Offset(0f, 2f)
                            )
                        )
                    )
                    Spacer(modifier = Modifier.height(28.dp))
                    Box(
                        modifier = Modifier
                            .width(240.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(params.lineProgress.coerceIn(0f, 1f))
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(themeSpec.glowPrimary, themeSpec.glowSecondary)
                                    )
                                )
                        )
                    }
                }
            }
        }

        BroadcastLayoutMode.ARABESQUE_ARCH -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 76.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(min = 520.dp, max = 1040.dp)
                        .graphicsLayer {
                            alpha = params.textAlpha
                            scaleX = params.textScale
                            scaleY = params.textScale
                        }
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF190813).copy(alpha = 0.72f))
                        .border(
                            width = 1.5.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    themeSpec.secondaryColor.copy(alpha = 0.75f),
                                    themeSpec.glowSecondary.copy(alpha = 0.45f),
                                    themeSpec.secondaryColor.copy(alpha = 0.75f)
                                )
                            ),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .padding(horizontal = 44.dp, vertical = 32.dp)
                ) {
                    // Ornate Golden Diamond Ornament Rule
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .width(280.dp)
                            .graphicsLayer { scaleX = params.accentBarScale }
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.5.dp)
                                .background(Brush.horizontalGradient(listOf(Color.Transparent, themeSpec.secondaryColor)))
                        )
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .graphicsLayer { rotationZ = 45f }
                                .background(themeSpec.secondaryColor)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.5.dp)
                                .background(Brush.horizontalGradient(listOf(themeSpec.secondaryColor, Color.Transparent)))
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = params.displayedText,
                        color = headlineColor,
                        fontSize = params.headlineFontSize,
                        lineHeight = params.headlineLineHeight,
                        fontWeight = FontWeight.Bold,
                        fontFamily = params.headlineFont,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontFamily = params.headlineFont,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.88f),
                                blurRadius = 24f,
                                offset = Offset(0f, 4f)
                            )
                        )
                    )

                    Spacer(modifier = Modifier.height(26.dp))

                    Box(
                        modifier = Modifier
                            .width(240.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(params.lineProgress.coerceIn(0f, 1f))
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(themeSpec.secondaryColor, themeSpec.glowSecondary)
                                    )
                                )
                        )
                    }
                }
            }
        }

        BroadcastLayoutMode.STUDIO_SPECTRUM_DECK -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 68.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .graphicsLayer {
                            alpha = params.textAlpha
                            translationY = params.textSlideY * params.slideVerticalPx
                            scaleX = params.textScale
                            scaleY = params.textScale
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF1A0A0D).copy(alpha = 0.72f))
                            .border(1.dp, themeSpec.secondaryColor.copy(alpha = 0.40f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 36.dp, vertical = 28.dp)
                    ) {
                        // Left animated mini equalizer bars
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.height(42.dp)
                        ) {
                            for (bar in 0 until 4) {
                                val hFrac = 0.35f + 0.65f * abs(sin(params.studioPhase * 4f + bar * 0.9f))
                                Box(
                                    modifier = Modifier
                                        .width(5.dp)
                                        .height((42f * hFrac).dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(if (bar % 2 == 0) themeSpec.glowPrimary else themeSpec.glowSecondary)
                                )
                            }
                        }

                        Text(
                            text = params.displayedText,
                            color = headlineColor,
                            fontSize = params.headlineFontSize,
                            lineHeight = params.headlineLineHeight,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = params.headlineFont,
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                fontFamily = params.headlineFont,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.85f),
                                    blurRadius = 22f,
                                    offset = Offset(0f, 4f)
                                )
                            ),
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        // Right animated mini equalizer bars
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.height(42.dp)
                        ) {
                            for (bar in 0 until 4) {
                                val hFrac = 0.35f + 0.65f * abs(cos(params.studioPhase * 4f + bar * 0.9f))
                                Box(
                                    modifier = Modifier
                                        .width(5.dp)
                                        .height((42f * hFrac).dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(if (bar % 2 == 0) themeSpec.glowSecondary else themeSpec.glowPrimary)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Box(
                        modifier = Modifier
                            .width(260.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(params.lineProgress.coerceIn(0f, 1f))
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(themeSpec.glowPrimary, themeSpec.glowSecondary)
                                    )
                                )
                        )
                    }
                }
            }
        }

        BroadcastLayoutMode.PRISM_GLASS_SLATE -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 72.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(min = 500.dp, max = 1040.dp)
                        .graphicsLayer {
                            alpha = params.textAlpha
                            translationX = params.textSlideX * params.slideHorizontalPx * params.horizontalSign
                            rotationZ = params.textTiltDeg
                            scaleX = params.textScale
                            scaleY = params.textScale
                        }
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF10142A).copy(alpha = 0.78f),
                                    Color(0xFF11212B).copy(alpha = 0.78f)
                                )
                            )
                        )
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    themeSpec.glowPrimary.copy(alpha = 0.82f),
                                    themeSpec.glowSecondary.copy(alpha = 0.82f),
                                    Color(0xFFF472B6).copy(alpha = 0.75f)
                                )
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(horizontal = 44.dp, vertical = 32.dp)
                ) {
                    Text(
                        text = params.displayedText,
                        color = headlineColor,
                        fontSize = params.headlineFontSize,
                        lineHeight = params.headlineLineHeight,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = params.headlineFont,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontFamily = params.headlineFont,
                            shadow = Shadow(
                                color = themeSpec.glowPrimary.copy(alpha = 0.48f),
                                blurRadius = 24f,
                                offset = Offset(0f, 3f)
                            )
                        )
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Box(
                        modifier = Modifier
                            .width(240.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(params.lineProgress.coerceIn(0f, 1f))
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(studioAccentColor, themeSpec.glowSecondary, Color(0xFFF472B6))
                                    )
                                )
                        )
                    }
                }
            }
        }

        else -> {}
    }
}

internal fun DrawScope.drawCreativeBroadcastMiniPreview(spec: BroadcastThemeSpec) {
    val w = size.width
    val h = size.height
    val p = spec.primaryColor
    val s = spec.secondaryColor

    when (spec.layoutMode) {
        BroadcastLayoutMode.AURORA_GLASS_CARD -> {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(spec.glowPrimary.copy(alpha = 0.45f), spec.glowSecondary.copy(alpha = 0.45f))),
                topLeft = Offset(w * 0.12f, h * 0.22f),
                size = Size(w * 0.76f, h * 0.56f),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 2f)
            )
            drawLine(p, Offset(w * 0.24f, h * 0.50f), Offset(w * 0.76f, h * 0.50f), strokeWidth = 3f, cap = StrokeCap.Round)
        }

        BroadcastLayoutMode.RETRO_HORIZON_STAGE -> {
            drawCircle(s.copy(alpha = 0.78f), radius = h * 0.22f, center = Offset(w * 0.50f, h * 0.40f))
            drawLine(spec.glowSecondary, Offset(0f, h * 0.62f), Offset(w, h * 0.62f), strokeWidth = 1.8f)
            drawLine(p, Offset(w * 0.20f, h * 0.48f), Offset(w * 0.80f, h * 0.48f), strokeWidth = 3f, cap = StrokeCap.Round)
        }

        BroadcastLayoutMode.ORBITAL_HALO -> {
            drawCircle(s.copy(alpha = 0.55f), radius = h * 0.36f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(width = 1.5f))
            drawCircle(spec.glowSecondary, radius = 2.5f, center = Offset(w * 0.74f, h * 0.26f))
            drawLine(p, Offset(w * 0.24f, h * 0.50f), Offset(w * 0.76f, h * 0.50f), strokeWidth = 3f, cap = StrokeCap.Round)
        }

        BroadcastLayoutMode.ARABESQUE_ARCH -> {
            drawRoundRect(
                color = s.copy(alpha = 0.75f),
                topLeft = Offset(w * 0.14f, h * 0.18f),
                size = Size(w * 0.72f, h * 0.64f),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 1.8f)
            )
            rotate(degrees = 45f, pivot = Offset(w * 0.50f, h * 0.26f)) {
                drawRect(s, topLeft = Offset(w * 0.50f - 2.5f, h * 0.26f - 2.5f), size = Size(5f, 5f))
            }
            drawLine(p, Offset(w * 0.26f, h * 0.56f), Offset(w * 0.74f, h * 0.56f), strokeWidth = 3f, cap = StrokeCap.Round)
        }

        BroadcastLayoutMode.STUDIO_SPECTRUM_DECK -> {
            drawLine(s, Offset(w * 0.18f, h * 0.68f), Offset(w * 0.18f, h * 0.34f), strokeWidth = 2.5f, cap = StrokeCap.Round)
            drawLine(spec.glowSecondary, Offset(w * 0.25f, h * 0.68f), Offset(w * 0.25f, h * 0.44f), strokeWidth = 2.5f, cap = StrokeCap.Round)
            drawLine(s, Offset(w * 0.82f, h * 0.68f), Offset(w * 0.82f, h * 0.34f), strokeWidth = 2.5f, cap = StrokeCap.Round)
            drawLine(p, Offset(w * 0.34f, h * 0.50f), Offset(w * 0.72f, h * 0.50f), strokeWidth = 3f, cap = StrokeCap.Round)
        }

        BroadcastLayoutMode.PRISM_GLASS_SLATE -> {
            drawRoundRect(
                brush = Brush.linearGradient(listOf(spec.glowPrimary, spec.glowSecondary)),
                topLeft = Offset(w * 0.14f, h * 0.20f),
                size = Size(w * 0.72f, h * 0.60f),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 2f)
            )
            drawLine(p, Offset(w * 0.26f, h * 0.50f), Offset(w * 0.74f, h * 0.50f), strokeWidth = 3f, cap = StrokeCap.Round)
        }

        else -> {}
    }
}
