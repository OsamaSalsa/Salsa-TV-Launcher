package ps.salsa.tvlauncher.ui.home

import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.model.AppItem
import ps.salsa.tvlauncher.data.model.AppSection
import ps.salsa.tvlauncher.ui.common.BookmarkTileImage
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentRed
import ps.salsa.tvlauncher.ui.theme.TvMidnightBackground
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import ps.salsa.tvlauncher.ui.common.drawableToBitmapSafe
import ps.salsa.tvlauncher.ui.common.isRemoteSelectKey

@Composable
fun AppActionDialog(
    app: AppItem,
    isReordering: Boolean = false,
    onDismiss: () -> Unit,
    onOpen: (() -> Unit)? = null,
    onMove: () -> Unit,
    onConfirmMove: () -> Unit,
    onMoveToSection: (AppSection) -> Unit,
    onToggleLock: () -> Unit = {},
    onHide: () -> Unit,
    onDeleteBookmark: () -> Unit = {},
    onInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val dialogContext = androidx.compose.ui.platform.LocalContext.current
    val currentLayoutDirection = androidx.compose.ui.platform.LocalLayoutDirection.current
    val currentConfiguration = androidx.compose.ui.platform.LocalConfiguration.current
    val firstActionFocusRequester = remember { FocusRequester() }
    val dialogOpenedAtUptimeMs = remember { SystemClock.uptimeMillis() }
    var sawFreshSelectKeyDown by remember { mutableStateOf(false) }
    val isCustomBookmark = remember(app.bookmarkUrl) { app.bookmarkUrl != null }
    val isBuiltInPortal = remember(app.packageName, isCustomBookmark) {
        app.packageName.endsWith(".portal") && !isCustomBookmark
    }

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
                    modifier = Modifier
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // App Icon & Title
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val preDecodedBmp = app.bannerBitmap ?: app.iconBitmap
                        val fallbackBmp = if (preDecodedBmp == null) {
                            remember(app.banner, app.icon) {
                                (app.banner ?: app.icon)?.let { drawableToBitmapSafe(it).asImageBitmap() }
                            }
                        } else {
                            null
                        }
                        val displayBmp = preDecodedBmp ?: fallbackBmp
                        if (app.packageName == "com.minidownloader.portal") {
                            ps.salsa.tvlauncher.ui.common.LocalizedDownloaderTileBanner(
                                label = app.label,
                                compact = true,
                                modifier = Modifier
                                    .size(width = 68.dp, height = 42.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        } else if (app.packageName == "com.bookmark.preset_youtube.portal") {
                            ps.salsa.tvlauncher.ui.common.LocalizedYouTubeTileBanner(
                                label = app.label,
                                compact = true,
                                modifier = Modifier
                                    .size(width = 68.dp, height = 42.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        } else if (displayBmp != null) {
                            Image(
                                bitmap = displayBmp,
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(width = 68.dp, height = 48.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = androidx.compose.ui.layout.ContentScale.Fit
                            )
                        } else if (!app.bookmarkIconUrl.isNullOrBlank()) {
                            BookmarkTileImage(
                                iconUrl = app.bookmarkIconUrl,
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(width = 68.dp, height = 42.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                iconVerticalPadding = 3.dp,
                                iconHorizontalPadding = 4.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = app.label,
                                color = TvTextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = app.packageName,
                                color = TvTextSecondary,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Actions List
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isReordering) {
                            // Confirm Move
                            ActionMenuItem(
                                icon = Icons.Default.Check,
                                title = stringResource(R.string.action_confirm_move),
                                focusRequester = firstActionFocusRequester,
                                onClick = onConfirmMove
                            )
                        } else {
                            if (onOpen != null) {
                                ActionMenuItem(
                                    icon = Icons.Default.PlayArrow,
                                    title = stringResource(R.string.action_open),
                                    focusRequester = firstActionFocusRequester,
                                    onClick = onOpen
                                )
                            }
                            // Move
                            ActionMenuItem(
                                icon = Icons.Default.OpenWith,
                                title = stringResource(R.string.action_move),
                                focusRequester = if (onOpen == null) firstActionFocusRequester else null,
                                onClick = onMove
                            )
                        }

                        // Move between Apps / Web / Games sections
                        if (app.section != AppSection.APPS) {
                            ActionMenuItem(
                                icon = Icons.Default.Apps,
                                title = stringResource(R.string.action_move_to_apps),
                                onClick = { onMoveToSection(AppSection.APPS) }
                            )
                        }
                        if (app.section != AppSection.WEB) {
                            ActionMenuItem(
                                icon = Icons.Default.Language,
                                title = stringResource(R.string.action_move_to_web),
                                onClick = { onMoveToSection(AppSection.WEB) }
                            )
                        }
                        if (app.section != AppSection.GAMES) {
                            ActionMenuItem(
                                icon = Icons.Default.SportsEsports,
                                title = stringResource(R.string.action_move_to_games),
                                onClick = { onMoveToSection(AppSection.GAMES) }
                            )
                        }
                        // Lock / Unlock with PIN
                        ActionMenuItem(
                            icon = if (app.isLocked) Icons.Default.LockOpen else Icons.Default.Lock,
                            title = stringResource(if (app.isLocked) R.string.action_unlock_app else R.string.action_lock_app),
                            onClick = onToggleLock
                        )
                        // Hide
                        ActionMenuItem(
                            icon = Icons.Default.VisibilityOff,
                            title = stringResource(R.string.action_hide),
                            onClick = onHide
                        )
                        if (isCustomBookmark) {
                            ActionMenuItem(
                                icon = Icons.Default.Delete,
                                title = stringResource(R.string.action_delete),
                                tint = TvAccentRed,
                                onClick = onDeleteBookmark
                            )
                        } else if (!isBuiltInPortal) {
                            // App Info
                            ActionMenuItem(
                                icon = Icons.Default.Info,
                                title = stringResource(R.string.action_info),
                                onClick = onInfo
                            )
                            // Uninstall
                            ActionMenuItem(
                                icon = Icons.Default.Delete,
                                title = stringResource(R.string.action_uninstall),
                                tint = TvAccentRed,
                                onClick = onUninstall
                            )
                        }
                        // Cancel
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
            .height(44.dp)
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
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

