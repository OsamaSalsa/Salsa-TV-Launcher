package ps.salsa.tvlauncher.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.model.AppItem
import ps.salsa.tvlauncher.data.model.IptvChannel
import ps.salsa.tvlauncher.ui.common.BookmarkTileImage
import ps.salsa.tvlauncher.ui.common.GlassSheenOverlay
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.common.drawableToBitmapSafe
import ps.salsa.tvlauncher.ui.theme.TvAccentBlue
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvDeepBlue

private val AppCardShape = RoundedCornerShape(16.dp)

@Composable
fun AppItemCard(
    app: AppItem,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier,
    focusRequester: androidx.compose.ui.focus.FocusRequester = remember { androidx.compose.ui.focus.FocusRequester() },
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onFocused: () -> Unit,
    onMoveLeft: (() -> Unit)? = null,
    onMoveRight: (() -> Unit)? = null,
    onRequestFocusUp: (() -> Unit)? = null,
    opacityPercent: Int = 75
) {
    TvFocusableCard(
        onClick = onClick,
        onLongClick = onLongClick,
        onFocused = onFocused,
        focusRequester = focusRequester,
        scaleUpRatio = 1.07f,
        elevation = 8.dp,
        useDefaultBorder = false,
        focusBorderColor = app.auroraColors?.glow ?: TvAccentGold,
        modifier = modifier
            .aspectRatio(1.77f)
            .onKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                if (native.action == android.view.KeyEvent.ACTION_DOWN &&
                    keyEvent.type == KeyEventType.KeyDown &&
                    keyEvent.key == Key.DirectionUp
                ) {
                    if (onRequestFocusUp != null) {
                        onRequestFocusUp()
                        true
                    } else false
                } else false
            }
    ) { isFocused ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(AppCardShape)
                .then(
                    if (isHighlighted) {
                        Modifier.border(2.5.dp, TvAccentGold, AppCardShape)
                    } else {
                        Modifier
                    }
                )
        ) {
            if (app.packageName == "com.minidownloader.portal") {
                ps.salsa.tvlauncher.ui.common.LocalizedDownloaderTileBanner(
                    label = app.label,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (app.packageName == "com.bookmark.preset_youtube.portal") {
                ps.salsa.tvlauncher.ui.common.LocalizedYouTubeTileBanner(
                    label = app.label,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (app.packageName == "ps.salsa.store.portal") {
                Image(painter = painterResource(R.drawable.ic_salsa_store_banner), "Salsa Store", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                val bannerImageBitmap = app.bannerBitmap ?: remember(app.banner) {
                    app.banner?.let { drawableToBitmapSafe(it).asImageBitmap() }
                }
                val iconImageBitmap = app.iconBitmap ?: remember(app.icon) {
                    app.icon?.let { drawableToBitmapSafe(it).asImageBitmap() }
                }

                if (bannerImageBitmap != null) {
                    Image(bitmap = bannerImageBitmap, app.label, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else if (!app.bookmarkIconUrl.isNullOrBlank()) {
                    BookmarkTileImage(
                        iconUrl = app.bookmarkIconUrl,
                        contentDescription = app.label,
                        modifier = Modifier.fillMaxSize(),
                        iconVerticalPadding = 5.dp,
                        iconHorizontalPadding = 10.dp,
                        loadingContent = {
                            if (app.packageName == ps.salsa.tvlauncher.util.AppDisplayLocalization.PKG_TECHNOBALDY_BOOKMARK) {
                                ps.salsa.tvlauncher.ui.common.LocalizedTechnoBaldyTileBanner(
                                    label = app.label,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                AppTileFallbackContent(app = app, iconImageBitmap = iconImageBitmap)
                            }
                        },
                        errorContent = {
                            if (app.packageName == ps.salsa.tvlauncher.util.AppDisplayLocalization.PKG_TECHNOBALDY_BOOKMARK) {
                                ps.salsa.tvlauncher.ui.common.LocalizedTechnoBaldyTileBanner(
                                    label = app.label,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                AppTileFallbackContent(app = app, iconImageBitmap = iconImageBitmap)
                            }
                        }
                    )
                } else if (app.packageName == ps.salsa.tvlauncher.util.AppDisplayLocalization.PKG_TECHNOBALDY_BOOKMARK) {
                    ps.salsa.tvlauncher.ui.common.LocalizedTechnoBaldyTileBanner(
                        label = app.label,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AppTileFallbackContent(app = app, iconImageBitmap = iconImageBitmap)
                }
            }

            if (app.isLocked) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.78f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = TvAccentGold,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            GlassSheenOverlay(isFocused = isFocused || isHighlighted, shape = AppCardShape)

            if (isHighlighted) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.90f))
                        .border(1.dp, TvAccentGold.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .then(
                                    if (onMoveLeft != null) Modifier.clickable { onMoveLeft() }
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = TvAccentGold,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.action_move),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .then(
                                    if (onMoveRight != null) Modifier.clickable { onMoveRight() }
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = TvAccentGold,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppTileFallbackContent(
    app: AppItem,
    iconImageBitmap: ImageBitmap?
) {
    val domColor = remember(app.dominantColor) { app.dominantColor?.let { Color(it) } ?: TvAccentBlue }
    val glowColor = TvAccentBlue
    val deepColor = TvDeepBlue
    val glassBg = Color(0x331E293B)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(glassBg),
        contentAlignment = Alignment.Center
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width.coerceAtLeast(1f)
                    val h = size.height.coerceAtLeast(1f)
                    val baseGlow = Brush.radialGradient(
                        0.0f to domColor.copy(alpha = 0.50f),
                        0.55f to deepColor.copy(alpha = 0.25f),
                        1.0f to Color.Transparent,
                        center = Offset(w * 0.5f, h * 0.5f),
                        radius = w * 0.85f
                    )
                    val topGlow = Brush.radialGradient(
                        0.0f to glowColor.copy(alpha = 0.35f),
                        0.55f to glowColor.copy(alpha = 0.12f),
                        1.0f to Color.Transparent,
                        center = Offset(w * 0.50f, h * 0.35f),
                        radius = w * 0.60f
                    )
                    val scrim = Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.12f),
                            Color.Black.copy(alpha = 0.42f)
                        ),
                        startY = 0f,
                        endY = h
                    )
                    onDrawBehind {
                        drawRect(brush = baseGlow)
                        drawCircle(brush = topGlow)
                        drawRect(brush = scrim)
                    }
                }
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            if (app.bookmarkUrl != null) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = app.label,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier
                        .size(38.dp)
                        .padding(bottom = 4.dp)
                )
            } else if (iconImageBitmap != null) {
                Image(
                    bitmap = iconImageBitmap,
                    contentDescription = app.label,
                    modifier = Modifier
                        .size(46.dp)
                        .padding(bottom = 4.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Text(
                text = app.label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FavoriteChannelCard(
    channel: IptvChannel,
    channelNumber: Int? = null,
    cardSize: Dp = 110.dp,
    opacityPercent: Int = 75,
    isHighlighted: Boolean = false,
    focusRequester: androidx.compose.ui.focus.FocusRequester = remember { androidx.compose.ui.focus.FocusRequester() },
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onFocused: () -> Unit,
    onMoveLeft: (() -> Unit)? = null,
    onMoveRight: (() -> Unit)? = null,
    onRequestFocusUp: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    TvFocusableCard(
        onClick = onClick,
        onLongClick = onLongClick,
        onFocused = onFocused,
        focusRequester = focusRequester,
        scaleUpRatio = if (isHighlighted) 1.10f else 1.08f,
        elevation = 0.dp,
        cardBackgroundColor = Color.Transparent,
        useDefaultBorder = false,
        modifier = modifier
            .size(cardSize)
            .onKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                if (native.action == android.view.KeyEvent.ACTION_DOWN &&
                    keyEvent.type == KeyEventType.KeyDown
                ) {
                    if (keyEvent.key == Key.DirectionUp && !isHighlighted) {
                        if (onRequestFocusUp != null) {
                            onRequestFocusUp()
                            true
                        } else false
                    } else if (isHighlighted) {
                        if (keyEvent.key == Key.DirectionLeft) {
                            onMoveLeft?.invoke()
                            true
                        } else if (keyEvent.key == Key.DirectionRight) {
                            onMoveRight?.invoke()
                            true
                        } else false
                    } else false
                } else false
            }
    ) { isFocused ->
        val glassAlpha = (opacityPercent.coerceIn(10, 100) / 100f)

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(AppCardShape)
                    .background(
                        if (isHighlighted || isFocused) Color.White.copy(alpha = (glassAlpha + 0.14f).coerceAtMost(0.95f))
                        else Color.White.copy(alpha = glassAlpha)
                    )
                    .then(
                        if (isHighlighted) Modifier.border(2.5.dp, TvAccentGold, AppCardShape)
                        else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (channel.logoUrl.isNotBlank()) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val logoReq = remember(context, channel.logoUrl) {
                        coil.request.ImageRequest.Builder(context)
                            .data(channel.logoUrl)
                            .size(180)
                            .precision(coil.size.Precision.INEXACT)
                            .crossfade(false)
                            .build()
                    }
                    AsyncImage(
                        model = logoReq,
                        contentDescription = channel.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                            .clip(AppCardShape),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text(
                        channel.name,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                GlassSheenOverlay(
                    isFocused = isFocused || isHighlighted,
                    shape = AppCardShape
                )

                if (channelNumber != null && channelNumber > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (isFocused || isHighlighted) TvAccentGold
                                else Color.White.copy(alpha = 0.72f)
                            )
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = channelNumber.toString(),
                            color = Color.Black,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            if (isHighlighted) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.90f))
                        .border(1.dp, TvAccentGold.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .then(
                                    if (onMoveLeft != null) Modifier.clickable { onMoveLeft() }
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = TvAccentGold,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.action_move),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .then(
                                    if (onMoveRight != null) Modifier.clickable { onMoveRight() }
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = TvAccentGold,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
