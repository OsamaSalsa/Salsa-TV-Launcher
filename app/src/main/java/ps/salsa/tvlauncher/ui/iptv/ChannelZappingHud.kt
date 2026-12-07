package ps.salsa.tvlauncher.ui.iptv

import android.view.KeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.model.IptvChannel
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentRed
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary

data class NumericZapResolution(
    val typedNumber: Int,
    val channel: IptvChannel?,
    val matchedFromFallback: Boolean,
    val totalAvailable: Int
)

fun extractRemoteDigitChar(keyCode: Int): Char? = when (keyCode) {
    KeyEvent.KEYCODE_0, KeyEvent.KEYCODE_NUMPAD_0 -> '0'
    KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_NUMPAD_1 -> '1'
    KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_NUMPAD_2 -> '2'
    KeyEvent.KEYCODE_3, KeyEvent.KEYCODE_NUMPAD_3 -> '3'
    KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_NUMPAD_4 -> '4'
    KeyEvent.KEYCODE_5, KeyEvent.KEYCODE_NUMPAD_5 -> '5'
    KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_NUMPAD_6 -> '6'
    KeyEvent.KEYCODE_7, KeyEvent.KEYCODE_NUMPAD_7 -> '7'
    KeyEvent.KEYCODE_8, KeyEvent.KEYCODE_NUMPAD_8 -> '8'
    KeyEvent.KEYCODE_9, KeyEvent.KEYCODE_NUMPAD_9 -> '9'
    else -> null
}

fun isRemoteBackspaceKey(keyCode: Int): Boolean =
    keyCode == KeyEvent.KEYCODE_DEL ||
        keyCode == KeyEvent.KEYCODE_FORWARD_DEL ||
        keyCode == KeyEvent.KEYCODE_CLEAR

fun isRemoteConfirmKey(keyCode: Int): Boolean =
    keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
        keyCode == KeyEvent.KEYCODE_ENTER ||
        keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER

fun resolveNumericChannelTarget(
    digits: String,
    primaryChannels: List<IptvChannel>,
    fallbackAllChannels: List<IptvChannel> = emptyList()
): NumericZapResolution? {
    if (digits.isEmpty()) return null
    val totalAvailable = if (fallbackAllChannels.isNotEmpty()) {
        maxOf(primaryChannels.size, fallbackAllChannels.size)
    } else {
        primaryChannels.size
    }
    val number = digits.toIntOrNull()
    if (number == null || number <= 0) {
        return NumericZapResolution(
            typedNumber = number ?: 0,
            channel = null,
            matchedFromFallback = false,
            totalAvailable = totalAvailable
        )
    }
    val primaryMatch = primaryChannels.getOrNull(number - 1)
    if (primaryMatch != null) {
        return NumericZapResolution(
            typedNumber = number,
            channel = primaryMatch,
            matchedFromFallback = false,
            totalAvailable = totalAvailable
        )
    }
    val fallbackMatch = fallbackAllChannels.getOrNull(number - 1)
    if (fallbackMatch != null) {
        return NumericZapResolution(
            typedNumber = number,
            channel = fallbackMatch,
            matchedFromFallback = true,
            totalAvailable = totalAvailable
        )
    }
    return NumericZapResolution(
        typedNumber = number,
        channel = null,
        matchedFromFallback = false,
        totalAvailable = totalAvailable
    )
}

@Composable
fun ChannelZappingOsdBadge(
    digits: String,
    resolution: NumericZapResolution?,
    sourceHint: String? = null,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = digits.isNotEmpty(),
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        val matched = resolution?.channel
        val isMissing = resolution != null && matched == null
        val borderColor = if (isMissing) TvAccentRed.copy(alpha = 0.65f) else TvAccentGold.copy(alpha = 0.65f)

        Column(
            modifier = Modifier
                .widthIn(min = 176.dp, max = 320.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xE80A101E))
                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .testTag("numeric_zap_osd"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "CH $digits",
                    color = if (isMissing) TvAccentRed else TvAccentGold,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                if (matched != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(TvAccentGold.copy(alpha = 0.16f))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "OK ↵",
                            color = TvAccentGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            if (matched != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (matched.logoUrl.isNotBlank()) {
                            val ctx = androidx.compose.ui.platform.LocalContext.current
                            val logoReq = androidx.compose.runtime.remember(ctx, matched.logoUrl) {
                                coil.request.ImageRequest.Builder(ctx)
                                    .data(matched.logoUrl)
                                    .size(100)
                                    .precision(coil.size.Precision.INEXACT)
                                    .crossfade(false)
                                    .build()
                            }
                            AsyncImage(
                                model = logoReq,
                                contentDescription = matched.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(28.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.LiveTv,
                                contentDescription = null,
                                tint = TvAccentGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = matched.name,
                            color = TvTextPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitle = sourceHint?.takeIf { it.isNotBlank() } ?: matched.groupTitle
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                color = TvTextSecondary,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else if (isMissing) {
                Spacer(modifier = Modifier.height(6.dp))
                val rangeSuffix = if ((resolution?.totalAvailable ?: 0) > 0) " (1–${resolution?.totalAvailable})" else ""
                Text(
                    text = stringResource(R.string.iptv_zap_not_found) + rangeSuffix,
                    color = Color(0xFFFCA5A5),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
