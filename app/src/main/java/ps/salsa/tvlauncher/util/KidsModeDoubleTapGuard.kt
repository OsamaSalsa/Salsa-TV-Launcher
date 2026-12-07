package ps.salsa.tvlauncher.util

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary

/**
 * Enforces double-tap protection inside Kids Mode before opening PIN prompts or switching accounts.
 * Single tap records the timestamp so the UI can display a calm 2-second system-style hint without
 * stealing focus or opening a modal dialog; a second tap on the same target within 2000ms proceeds.
 */
object KidsModeDoubleTapGuard {
    const val DOUBLE_TAP_WINDOW_MS = 2000L
    const val HINT_DURATION_MS = 2000L

    data class TapEvaluation(
        val shouldProceed: Boolean,
        val lastActionKey: String,
        val lastTapTimestampMs: Long
    )

    fun evaluateTap(
        actionKey: String,
        lastActionKey: String,
        lastTapTimestampMs: Long,
        nowMs: Long,
        windowMs: Long = DOUBLE_TAP_WINDOW_MS
    ): TapEvaluation {
        val elapsed = nowMs - lastTapTimestampMs
        val isSecondTap = actionKey.isNotEmpty() &&
            actionKey == lastActionKey &&
            lastTapTimestampMs > 0L &&
            elapsed in 0L..windowMs

        return if (isSecondTap) {
            TapEvaluation(
                shouldProceed = true,
                lastActionKey = "",
                lastTapTimestampMs = 0L
            )
        } else {
            TapEvaluation(
                shouldProceed = false,
                lastActionKey = actionKey,
                lastTapTimestampMs = nowMs
            )
        }
    }
}

/**
 * Calm, non-intrusive floating notification pill displayed for ~2 seconds on a single tap
 * inside Kids Mode. Never steals focus or interrupts a child's content with a modal window.
 */
@Composable
fun KidsDoubleTapToastPill(
    visible: Boolean,
    message: String,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(180)),
        exit = fadeOut(animationSpec = tween(240)),
        modifier = modifier
    ) {
        Surface(
            color = Color(0xEA0B1222),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, TvAccentGold.copy(alpha = 0.32f)),
            shadowElevation = 10.dp,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .focusProperties { canFocus = false }
                .testTag("kids_double_tap_toast_pill")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 11.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = TvAccentGold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = message,
                    color = TvTextPrimary.copy(alpha = 0.94f),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
