package ps.salsa.tvlauncher.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Localized, crisp TV tile banner for Downloader (officially localized across all 21 languages).
 * When [compact] is true, renders the crimson emblem centered for small search/action thumbnails.
 */
@Composable
fun LocalizedDownloaderTileBanner(
    label: String,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF4C0519),
            Color(0xFF9F1239),
            Color(0xFFE11D48),
            Color(0xFF881337)
        ),
        start = Offset.Zero,
        end = Offset(600f, 360f)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x44FB7185), Color.Transparent),
                    center = Offset(size.width * 0.25f, size.height * 0.25f),
                    radius = size.maxDimension * 0.72f
                ),
                center = Offset(size.width * 0.25f, size.height * 0.25f),
                radius = size.maxDimension * 0.72f
            )
        }

        if (compact) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.20f))
                    .border(1.dp, Color.White.copy(alpha = 0.40f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .border(1.5.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = label,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

/**
 * Localized, crisp TV tile banner for YouTube Web Portal (displays localized title in all 21 languages).
 * When [compact] is true, renders the signature YouTube play emblem centered for small thumbnails.
 */
@Composable
fun LocalizedYouTubeTileBanner(
    label: String,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF09090B),
            Color(0xFF1F070A),
            Color(0xFF2B080C),
            Color(0xFF111827)
        ),
        start = Offset.Zero,
        end = Offset(600f, 360f)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x40FF0000), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.42f),
                    radius = size.maxDimension * 0.65f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.42f),
                radius = size.maxDimension * 0.65f
            )
        }

        if (compact) {
            YouTubePlayEmblem(
                modifier = Modifier.size(width = 34.dp, height = 24.dp)
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    YouTubePlayEmblem(
                        modifier = Modifier.size(width = 48.dp, height = 34.dp)
                    )
                }
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun YouTubePlayEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val corner = size.height * 0.28f
        drawRoundRect(
            color = Color(0xFFFF0000),
            topLeft = Offset.Zero,
            size = Size(size.width, size.height),
            cornerRadius = CornerRadius(corner, corner)
        )
        val triLeft = size.width * 0.40f
        val triRight = size.width * 0.66f
        val triTop = size.height * 0.27f
        val triBottom = size.height * 0.73f
        val triMidY = size.height * 0.50f
        val path = Path().apply {
            moveTo(triLeft, triTop)
            lineTo(triRight, triMidY)
            lineTo(triLeft, triBottom)
            close()
        }
        drawPath(path = path, color = Color.White)
    }
}

/**
 * Localized, crisp TV tile banner fallback for TechnoBaldy (adapts title dynamically across all 21 languages).
 */
@Composable
fun LocalizedTechnoBaldyTileBanner(
    label: String,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF0B1120),
            Color(0xFF0F2942),
            Color(0xFF0369A1),
            Color(0xFF172554)
        ),
        start = Offset.Zero,
        end = Offset(600f, 360f)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x4038BDF8), Color.Transparent),
                    center = Offset(size.width * 0.30f, size.height * 0.28f),
                    radius = size.maxDimension * 0.70f
                ),
                center = Offset(size.width * 0.30f, size.height * 0.28f),
                radius = size.maxDimension * 0.70f
            )
        }

        if (compact) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF38BDF8).copy(alpha = 0.22f))
                    .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Public,
                    contentDescription = label,
                    tint = Color(0xFF7DD3FC),
                    modifier = Modifier.size(19.dp)
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF38BDF8).copy(alpha = 0.20f))
                        .border(1.5.dp, Color(0xFF7DD3FC).copy(alpha = 0.50f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = label,
                        tint = Color(0xFFBAE6FD),
                        modifier = Modifier.size(25.dp)
                    )
                }
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}
