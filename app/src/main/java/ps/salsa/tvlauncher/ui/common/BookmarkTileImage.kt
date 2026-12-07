package ps.salsa.tvlauncher.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import java.io.File

/**
 * Renders a Web Bookmark's resolved visual:
 * - Wide social meta images (e.g. og:image, twitter:image with aspect >= 1.35) fill the full TV card with Crop.
 * - Square or vertical browser icons (favicon / apple-touch-icon) render with ContentScale.Fit over a subtle
 *   ambient backdrop so the full height of the icon is always visible without top/bottom cropping.
 */
@Composable
fun BookmarkTileImage(
    iconUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    iconVerticalPadding: Dp = 5.dp,
    iconHorizontalPadding: Dp = 8.dp,
    loadingContent: @Composable () -> Unit = {},
    errorContent: @Composable () -> Unit = {}
) {
    val context = LocalContext.current
    if (iconUrl.startsWith("res://")) {
        val resName = iconUrl.removePrefix("res://")
        val resId = remember(resName) {
            when (resName) {
                "ic_youtube_web_banner" -> ps.salsa.tvlauncher.R.drawable.ic_youtube_web_banner
                "ic_facebook_web_banner" -> ps.salsa.tvlauncher.R.drawable.ic_facebook_web_banner
                "ic_google_web_banner" -> ps.salsa.tvlauncher.R.drawable.ic_google_web_banner
                "ic_crazygames_banner" -> ps.salsa.tvlauncher.R.drawable.ic_crazygames_banner
                "ic_poki_banner" -> ps.salsa.tvlauncher.R.drawable.ic_poki_banner
                "ic_playhop_banner" -> ps.salsa.tvlauncher.R.drawable.ic_playhop_banner
                "ic_easygames_banner" -> ps.salsa.tvlauncher.R.drawable.ic_easygames_banner
                else -> 0
            }
        }
        if (resId != 0) {
            Image(
                painter = androidx.compose.ui.res.painterResource(resId),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
                    .fillMaxSize()
                    .then(
                        if (resName == "ic_youtube_web_banner" ||
                            resName == "ic_google_web_banner"
                        ) Modifier.background(Color.White)
                        else Modifier
                    )
            )
            return
        }
    }

    val imageData = remember(iconUrl) {
        if (iconUrl.startsWith("/")) File(iconUrl) else iconUrl
    }

    SubcomposeAsyncImage(
        model = remember(imageData) {
            ImageRequest.Builder(context)
                .data(imageData)
                .addHeader("User-Agent", ps.salsa.tvlauncher.ui.home.LAUNCHER_IMAGE_USER_AGENT)
                .size(240, 160)
                .precision(coil.size.Precision.INEXACT)
                .crossfade(false)
                .build()
        },
        contentDescription = contentDescription,
        modifier = modifier,
        loading = { loadingContent() },
        error = { errorContent() },
        success = { state ->
            val drawable = state.result.drawable
            val dw = drawable.intrinsicWidth.toFloat()
            val dh = drawable.intrinsicHeight.toFloat()
            val isWideBanner = dw > 0f && dh > 0f && (dw / dh) >= 1.35f

            if (isWideBanner) {
                Image(
                    painter = state.painter,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF131E36), Color(0xFF0A101E))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = state.painter,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.16f,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.15f),
                                        Color.Black.copy(alpha = 0.65f)
                                    )
                                )
                            )
                    )
                    Image(
                        painter = state.painter,
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = iconVerticalPadding, horizontal = iconHorizontalPadding)
                    )
                }
            }
        }
    )
}
