package ps.salsa.tvlauncher.ui.common

import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val FastFocusTween = tween<Float>(durationMillis = 110, easing = FastOutSlowInEasing)
private const val REMOTE_LONG_PRESS_MS = 380L

fun isRemoteSelectKey(keyCode: Int): Boolean {
    return keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
        keyCode == KeyEvent.KEYCODE_ENTER ||
        keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER ||
        keyCode == KeyEvent.KEYCODE_BUTTON_A
}

fun isRemoteMenuKey(keyCode: Int): Boolean {
    return keyCode == KeyEvent.KEYCODE_MENU ||
        keyCode == KeyEvent.KEYCODE_TV_CONTENTS_MENU ||
        keyCode == KeyEvent.KEYCODE_TV_MEDIA_CONTEXT_MENU ||
        keyCode == KeyEvent.KEYCODE_SETTINGS ||
        keyCode == KeyEvent.KEYCODE_BOOKMARK ||
        keyCode == 82 ||
        keyCode == 174 ||
        keyCode == 176 ||
        keyCode == 256 ||
        keyCode == 257
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TvFocusableCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onFocused: (() -> Unit)? = null,
    focusRequester: androidx.compose.ui.focus.FocusRequester = remember { androidx.compose.ui.focus.FocusRequester() },
    shape: Shape = RoundedCornerShape(16.dp),
    scaleUpRatio: Float = 1.07f,
    elevation: Dp = 0.dp,
    cardBackgroundColor: Color? = null,
    useDefaultBorder: Boolean = true,
    focusBorderColor: Color = TvAccentGold,
    canFocus: Boolean = true,
    content: @Composable BoxScope.(isFocused: Boolean) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    var focusedAtUptimeMs by remember { mutableStateOf(0L) }
    var centerDownActive by remember { mutableStateOf(false) }
    var longClickTriggered by remember { mutableStateOf(false) }
    var longPressJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnLongClick by rememberUpdatedState(onLongClick)
    val interactionSource = remember { MutableInteractionSource() }

    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) scaleUpRatio else 1.0f,
        animationSpec = FastFocusTween,
        label = "tv_card_scale"
    )

    val currentBackgroundColor = when {
        isFocused && cardBackgroundColor != null -> cardBackgroundColor
        isFocused -> Color.Transparent
        else -> cardBackgroundColor ?: Color.Transparent
    }

    Box(
        modifier = modifier
            .zIndex(if (isFocused) 2f else 0f)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .onFocusChanged { focusState ->
                val nowFocused = focusState.isFocused
                if (isFocused != nowFocused) {
                    isFocused = nowFocused
                    if (!nowFocused) {
                        centerDownActive = false
                        longClickTriggered = false
                        longPressJob?.cancel()
                        longPressJob = null
                    } else {
                        focusedAtUptimeMs = SystemClock.uptimeMillis()
                        centerDownActive = false
                        longClickTriggered = false
                        onFocused?.invoke()
                    }
                }
            }
            .onPreviewKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                if (isFocused && isRemoteSelectKey(native.keyCode)) {
                    val longClickHandler = currentOnLongClick
                    val startedBeforeFocus =
                        native.downTime > 0L && native.downTime + 30L < focusedAtUptimeMs
                    if (native.action == KeyEvent.ACTION_DOWN) {
                        if (startedBeforeFocus) {
                            // Swallow residual repeat KeyDown events from a key already held before
                            // this card gained focus (e.g. long-pressing an icon to open a menu).
                            return@onPreviewKeyEvent true
                        }
                        if (native.repeatCount == 0 && !centerDownActive) {
                            centerDownActive = true
                            longClickTriggered = false
                            if (longClickHandler != null) {
                                longPressJob?.cancel()
                                longPressJob = scope.launch {
                                    delay(REMOTE_LONG_PRESS_MS)
                                    if (centerDownActive && !longClickTriggered) {
                                        longClickTriggered = true
                                        currentOnLongClick?.invoke()
                                    }
                                }
                            }
                        } else if (longClickHandler != null && (native.isLongPress || native.repeatCount >= 1) && centerDownActive && !longClickTriggered) {
                            longClickTriggered = true
                            longPressJob?.cancel()
                            longPressJob = null
                            longClickHandler()
                        }
                        // Intercept in preview phase BEFORE combinedClickable so it never steals ACTION_DOWN
                        // or misfires onClick when the user releases after a long press!
                        return@onPreviewKeyEvent true
                    } else if (native.action == KeyEvent.ACTION_UP) {
                        longPressJob?.cancel()
                        longPressJob = null
                        val wasDown = centerDownActive
                        val wasLong = longClickTriggered
                        centerDownActive = false
                        longClickTriggered = false
                        if (startedBeforeFocus) {
                            return@onPreviewKeyEvent true
                        }
                        val heldMs = if (native.downTime > 0L && native.eventTime >= native.downTime) {
                            native.eventTime - native.downTime
                        } else {
                            0L
                        }
                        if (wasDown && !wasLong && !native.isCanceled) {
                            if (longClickHandler != null && heldMs >= REMOTE_LONG_PRESS_MS) {
                                longClickHandler()
                            } else {
                                currentOnClick()
                            }
                        }
                        return@onPreviewKeyEvent true
                    }
                }
                false
            }
            .focusRequester(focusRequester)
            .focusProperties {
                this.canFocus = canFocus
            }
            .clip(shape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .background(currentBackgroundColor)
            .then(
                if (isFocused && useDefaultBorder) {
                    Modifier.border(
                        width = 2.dp,
                        color = focusBorderColor.copy(alpha = 0.90f),
                        shape = shape
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        content(isFocused)
    }
}
