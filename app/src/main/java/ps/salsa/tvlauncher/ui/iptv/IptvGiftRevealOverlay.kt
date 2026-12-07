package ps.salsa.tvlauncher.ui.iptv

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.IptvRepository
import ps.salsa.tvlauncher.ui.theme.TvAccentBlue
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentGoldRadiant
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class GiftParticle(
    val angleRad: Float,
    val speed: Float,
    val sizeDp: Float,
    val color: Color,
    val spinSpeed: Float,
    val isStar: Boolean
)

/**
 * Celebratory gift-unwrapping overlay displayed when the user unlocks the hidden built-in
 * IPTV playlists by pressing OK 3 times while IPTV has no playlists.
 */
@Composable
fun IptvGiftRevealOverlay(
    isSyncing: Boolean,
    unlockedPlaylistCount: Int,
    onFinished: () -> Unit
) {
    val boxScale = remember { Animatable(0.25f) }
    val boxWobble = remember { Animatable(0f) }
    val lidProgress = remember { Animatable(0f) }
    val burstProgress = remember { Animatable(0f) }
    val haloPulse = remember { Animatable(0f) }
    var showCelebrationText by remember { mutableStateOf(false) }

    val particles = remember {
        val palette = listOf(
            Color(0xFFFFD166), // Radiant gold
            Color(0xFFF59E0B), // Amber gold
            Color(0xFF38BDF8), // Electric sky
            Color(0xFFF43F5E), // Festive rose
            Color(0xFF34D399), // Emerald
            Color(0xFFA78BFA), // Soft violet
            Color(0xFFFFFFFF)  // Crisp sparkle
        )
        List(38) { idx ->
            val angleDeg = (idx * (360f / 38f)) + ((idx * 17) % 13) - 6f
            GiftParticle(
                angleRad = (angleDeg * PI / 180.0).toFloat(),
                speed = 0.55f + ((idx * 31) % 100) / 115f,
                sizeDp = 5.5f + ((idx * 13) % 7),
                color = palette[idx % palette.size],
                spinSpeed = if (idx % 2 == 0) 240f else -210f,
                isStar = idx % 3 == 0
            )
        }
    }

    LaunchedEffect(Unit) {
        // Phase 1: Bouncy gift drop-in
        launch {
            boxScale.animateTo(
                targetValue = 1.06f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            boxScale.animateTo(1.0f, tween(140))
        }
        launch {
            haloPulse.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
        }

        // Excited gift shake before popping open
        delay(220L)
        val wobbleSequence = listOf(-8f, 8f, -6f, 6f, -3f, 0f)
        for (angle in wobbleSequence) {
            boxWobble.animateTo(angle, tween(55, easing = LinearEasing))
        }

        // Phase 2: Lid pops open + radiant confetti burst
        launch {
            lidProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.52f,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(1450, easing = FastOutSlowInEasing)
            )
        }

        delay(240L)
        showCelebrationText = true

        // Let user enjoy the celebration while playlists finish inserting
        delay(1950L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE6050914))
            .testTag("iptv_gift_reveal_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Fullscreen Confetti, Light Rays & Expanding Rings Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.43f)
            val maxRadius = size.minDimension * 0.56f
            val burst = burstProgress.value
            val lid = lidProgress.value

            // Ambient golden/sapphire aurora glow behind the gift
            val glowRadius = size.minDimension * (0.34f + 0.14f * haloPulse.value + 0.10f * lid)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        TvAccentGold.copy(alpha = (0.32f + 0.16f * lid).coerceIn(0f, 0.55f)),
                        TvAccentBlue.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = center
            )

            // Golden sunbeams radiating from inside the opened box
            if (lid > 0.08f) {
                val rayAlpha = (lid * (1f - burst * 0.45f)).coerceIn(0f, 0.42f)
                val rayCount = 12
                for (i in 0 until rayCount) {
                    val baseAngle = (i * 360f / rayCount) + burst * 28f
                    rotate(degrees = baseAngle, pivot = center) {
                        val rayLen = maxRadius * (0.45f + 0.45f * lid)
                        val rayPath = Path().apply {
                            moveTo(center.x, center.y)
                            lineTo(center.x - 16.dp.toPx(), center.y - rayLen)
                            lineTo(center.x + 16.dp.toPx(), center.y - rayLen)
                            close()
                        }
                        drawPath(
                            path = rayPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    TvAccentGoldRadiant.copy(alpha = rayAlpha),
                                    Color.Transparent
                                ),
                                startY = center.y,
                                endY = center.y - rayLen
                            )
                        )
                    }
                }
            }

            // Expanding celebratory shockwave rings
            if (burst > 0.01f) {
                val ringRadius = maxRadius * 0.12f + maxRadius * 0.72f * burst
                val ringAlpha = ((1f - burst) * 0.65f).coerceIn(0f, 1f)
                drawCircle(
                    color = TvAccentGold.copy(alpha = ringAlpha),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
                val ring2Radius = maxRadius * 0.08f + maxRadius * 0.52f * burst
                drawCircle(
                    color = TvAccentBlue.copy(alpha = ringAlpha * 0.7f),
                    radius = ring2Radius,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            // Confetti & golden star burst particles with subtle gravity arc
            if (burst > 0.02f) {
                val fadeOutAlpha = if (burst < 0.72f) 1f else ((1f - burst) / 0.28f).coerceIn(0f, 1f)
                val gravity = size.height * 0.16f * burst * burst
                particles.forEach { p ->
                    val dist = maxRadius * p.speed * burst
                    val px = center.x + cos(p.angleRad) * dist
                    val py = center.y + sin(p.angleRad) * dist + gravity
                    val pSize = p.sizeDp.dp.toPx() * (1f - burst * 0.22f)
                    val rot = p.spinSpeed * burst

                    rotate(degrees = rot, pivot = Offset(px, py)) {
                        if (p.isStar) {
                            val starPath = Path().apply {
                                moveTo(px, py - pSize)
                                lineTo(px + pSize * 0.35f, py - pSize * 0.35f)
                                lineTo(px + pSize, py)
                                lineTo(px + pSize * 0.35f, py + pSize * 0.35f)
                                lineTo(px, py + pSize)
                                lineTo(px - pSize * 0.35f, py + pSize * 0.35f)
                                lineTo(px - pSize, py)
                                lineTo(px - pSize * 0.35f, py - pSize * 0.35f)
                                close()
                            }
                            drawPath(
                                path = starPath,
                                color = p.color.copy(alpha = fadeOutAlpha)
                            )
                        } else {
                            drawRoundRect(
                                color = p.color.copy(alpha = fadeOutAlpha),
                                topLeft = Offset(px - pSize * 0.7f, py - pSize * 0.38f),
                                size = Size(pSize * 1.4f, pSize * 0.76f),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            )
                        }
                    }
                }
            }
        }

        // Foreground Animated Luxury Gift Box + Celebration Text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            // Custom Animated 3D-Styled Gift Box Canvas
            Canvas(
                modifier = Modifier
                    .size(188.dp)
                    .graphicsLayer {
                        scaleX = boxScale.value
                        scaleY = boxScale.value
                        rotationZ = boxWobble.value
                    }
            ) {
                val w = size.width
                val h = size.height
                val lid = lidProgress.value

                val boxWidth = w * 0.64f
                val boxHeight = h * 0.46f
                val boxLeft = (w - boxWidth) / 2f
                val boxTop = h * 0.46f

                // Inner golden glow pouring from inside the opened box
                if (lid > 0.05f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFF3C4).copy(alpha = 0.92f * lid),
                                TvAccentGold.copy(alpha = 0.55f * lid),
                                Color.Transparent
                            ),
                            center = Offset(w / 2f, boxTop + 6.dp.toPx()),
                            radius = boxWidth * 0.68f
                        ),
                        radius = boxWidth * 0.68f,
                        center = Offset(w / 2f, boxTop + 6.dp.toPx())
                    )
                }

                // Soft floor shadow
                drawOval(
                    color = Color.Black.copy(alpha = 0.42f),
                    topLeft = Offset(boxLeft - 8.dp.toPx(), boxTop + boxHeight - 6.dp.toPx()),
                    size = Size(boxWidth + 16.dp.toPx(), 16.dp.toPx())
                )

                // Gift Box Base Body (Rich Ruby-Crimson Gradient)
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFE11D48), Color(0xFF9F1239)),
                        start = Offset(boxLeft, boxTop),
                        end = Offset(boxLeft + boxWidth, boxTop + boxHeight)
                    ),
                    topLeft = Offset(boxLeft, boxTop),
                    size = Size(boxWidth, boxHeight),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                )

                // Gold vertical ribbon on body
                val ribbonW = boxWidth * 0.19f
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFE082), Color(0xFFF59E0B))
                    ),
                    topLeft = Offset((w - ribbonW) / 2f, boxTop),
                    size = Size(ribbonW, boxHeight)
                )

                // Subtle top shadow inside base rim
                drawRect(
                    color = Color.Black.copy(alpha = 0.22f),
                    topLeft = Offset(boxLeft, boxTop),
                    size = Size(boxWidth, 7.dp.toPx())
                )

                // Gift Box Lid (Flies upward & tilts smoothly when opened)
                val lidWidth = boxWidth * 1.10f
                val lidHeight = h * 0.155f
                val lidLeft = (w - lidWidth) / 2f
                val lidTop = boxTop - lidHeight + 4.dp.toPx() - (lid * h * 0.24f)
                val lidShiftX = lid * w * 0.11f
                val lidAngle = -lid * 24f

                rotate(
                    degrees = lidAngle,
                    pivot = Offset(lidLeft + lidWidth * 0.5f + lidShiftX, lidTop + lidHeight * 0.5f)
                ) {
                    // Lid body
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFF43F5E), Color(0xFFBE123C)),
                            start = Offset(lidLeft + lidShiftX, lidTop),
                            end = Offset(lidLeft + lidShiftX + lidWidth, lidTop + lidHeight)
                        ),
                        topLeft = Offset(lidLeft + lidShiftX, lidTop),
                        size = Size(lidWidth, lidHeight),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )

                    // Lid center gold ribbon
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFF3C4), Color(0xFFF59E0B))
                        ),
                        topLeft = Offset((w - ribbonW) / 2f + lidShiftX, lidTop),
                        size = Size(ribbonW, lidHeight)
                    )

                    // Golden Bow Loops on Top of Lid
                    val bowCenterX = w / 2f + lidShiftX
                    val bowBaseY = lidTop + 2.dp.toPx()
                    val loopStroke = Stroke(width = 7.dp.toPx())

                    // Left bow loop
                    val leftLoop = Path().apply {
                        moveTo(bowCenterX, bowBaseY)
                        cubicTo(
                            bowCenterX - 30.dp.toPx(), bowBaseY - 26.dp.toPx(),
                            bowCenterX - 38.dp.toPx(), bowBaseY + 2.dp.toPx(),
                            bowCenterX - 4.dp.toPx(), bowBaseY
                        )
                    }
                    drawPath(leftLoop, color = Color(0xFFFFD166), style = loopStroke)

                    // Right bow loop
                    val rightLoop = Path().apply {
                        moveTo(bowCenterX, bowBaseY)
                        cubicTo(
                            bowCenterX + 30.dp.toPx(), bowBaseY - 26.dp.toPx(),
                            bowCenterX + 38.dp.toPx(), bowBaseY + 2.dp.toPx(),
                            bowCenterX + 4.dp.toPx(), bowBaseY
                        )
                    }
                    drawPath(rightLoop, color = Color(0xFFFFD166), style = loopStroke)

                    // Center bow knot
                    drawCircle(
                        color = Color(0xFFFFF3C4),
                        radius = 7.5.dp.toPx(),
                        center = Offset(bowCenterX, bowBaseY - 1.dp.toPx())
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedVisibility(
                visible = showCelebrationText,
                enter = fadeIn(tween(320)) + scaleIn(
                    initialScale = 0.86f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ),
                exit = fadeOut(tween(200))
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = TvAccentGoldRadiant,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = stringResource(R.string.iptv_gift_title),
                            color = TvAccentGoldRadiant,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Text(
                        text = stringResource(R.string.iptv_gift_subtitle),
                        color = TvTextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val displayCount = if (unlockedPlaylistCount > 0) {
                        unlockedPlaylistCount
                    } else {
                        IptvRepository.PRESET_PLAYLISTS.size
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(TvAccentGold.copy(alpha = 0.16f))
                            .border(
                                width = 1.dp,
                                color = TvAccentGold.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(50)
                            )
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                color = TvAccentGoldRadiant,
                                strokeWidth = 2.2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.iptv_gift_badge_loading),
                                color = TvTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.PlaylistAddCheck,
                                contentDescription = null,
                                tint = TvAccentGoldRadiant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.iptv_gift_badge_unlocked, displayCount),
                                color = TvTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
