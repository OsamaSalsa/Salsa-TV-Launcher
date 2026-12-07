package ps.salsa.tvlauncher.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.rememberAsyncImagePainter
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.model.IptvChannel
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.theme.TvAccentRed
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.onPreviewKeyEvent
import ps.salsa.tvlauncher.ui.common.isRemoteSelectKey
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvMidnightBackground
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary

@Composable
fun ChannelActionDialog(
    channel: IptvChannel,
    isReordering: Boolean = false,
    onDismiss: () -> Unit,
    onPlay: (() -> Unit)? = null,
    onMove: () -> Unit,
    onConfirmMove: () -> Unit,
    onRemoveFavorite: () -> Unit
) {
    val dialogContext = androidx.compose.ui.platform.LocalContext.current
    val currentLayoutDirection = androidx.compose.ui.platform.LocalLayoutDirection.current
    val currentConfiguration = androidx.compose.ui.platform.LocalConfiguration.current
    val firstActionFocusRequester = remember { FocusRequester() }
    val dialogOpenedAtUptimeMs = remember { SystemClock.uptimeMillis() }
    var sawFreshSelectKeyDown by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            firstActionFocusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    Dialog(onDismissRequest = onDismiss) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalContext provides dialogContext,
            androidx.compose.ui.platform.LocalConfiguration provides currentConfiguration,
            androidx.compose.ui.platform.LocalLayoutDirection provides currentLayoutDirection
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = TvMidnightBackground.copy(alpha = 0.96f),
                shadowElevation = 24.dp,
                modifier = Modifier
                    .width(440.dp)
                    .padding(16.dp)
                    .onPreviewKeyEvent { keyEvent ->
                        val native = keyEvent.nativeKeyEvent
                        if (isRemoteSelectKey(native.keyCode)) {
                            val startedBeforeDialog =
                                native.downTime > 0L && native.downTime < dialogOpenedAtUptimeMs
                            if (startedBeforeDialog) {
                                return@onPreviewKeyEvent true
                            }
                            if (native.action == KeyEvent.ACTION_DOWN) {
                                if (native.repeatCount == 0) {
                                    sawFreshSelectKeyDown = true
                                } else if (!sawFreshSelectKeyDown) {
                                    return@onPreviewKeyEvent true
                                }
                            } else if (native.action == KeyEvent.ACTION_UP) {
                                if (!sawFreshSelectKeyDown) {
                                    return@onPreviewKeyEvent true
                                }
                                sawFreshSelectKeyDown = false
                            }
                        }
                        false
                    }
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Channel Logo & Title
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (channel.logoUrl.isNotBlank()) {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            val logoReq = remember(context, channel.logoUrl) {
                                coil.request.ImageRequest.Builder(context)
                                    .data(channel.logoUrl)
                                    .size(160)
                                    .precision(coil.size.Precision.INEXACT)
                                    .crossfade(false)
                                    .build()
                            }
                            Image(
                                painter = rememberAsyncImagePainter(logoReq),
                                contentDescription = channel.name,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.1f)),
                                contentScale = androidx.compose.ui.layout.ContentScale.Fit
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Star, null, tint = TvAccentGold)
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = channel.name,
                                color = TvTextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = channel.groupTitle,
                                color = TvTextSecondary,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Actions List
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isReordering) {
                            ActionMenuItem(
                                icon = Icons.Default.Check,
                                title = stringResource(R.string.action_confirm_move),
                                focusRequester = firstActionFocusRequester,
                                onClick = onConfirmMove
                            )
                        } else {
                            if (onPlay != null) {
                                ActionMenuItem(
                                    icon = Icons.Default.PlayArrow,
                                    title = stringResource(R.string.action_play),
                                    focusRequester = firstActionFocusRequester,
                                    onClick = onPlay
                                )
                            }
                            ActionMenuItem(
                                icon = Icons.Default.OpenWith,
                                title = stringResource(R.string.action_move),
                                focusRequester = if (onPlay == null) firstActionFocusRequester else null,
                                onClick = onMove
                            )
                        }

                        ActionMenuItem(
                            icon = Icons.Default.Delete,
                            title = stringResource(R.string.iptv_toggle_favorite),
                            tint = TvAccentRed,
                            onClick = onRemoveFavorite
                        )

                        ActionMenuItem(
                            icon = Icons.Default.Close,
                            title = stringResource(R.string.action_cancel),
                            onClick = onDismiss
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    tint: androidx.compose.ui.graphics.Color = TvAccentGold,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit
) {
    val itemFocusRequester = focusRequester ?: remember { FocusRequester() }
    TvFocusableCard(
        onClick = onClick,
        focusRequester = itemFocusRequester,
        scaleUpRatio = 1.03f,
        useDefaultBorder = false,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isFocused) TvAccentGold.copy(alpha = 0.24f)
                    else Color(0xFF151F35).copy(alpha = 0.85f)
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isFocused) TvAccentGold else tint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                color = if (isFocused) TvTextPrimary else TvTextSecondary,
                fontSize = 15.sp,
                fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
