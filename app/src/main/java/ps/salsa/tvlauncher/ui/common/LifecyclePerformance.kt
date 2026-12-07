package ps.salsa.tvlauncher.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ps.salsa.tvlauncher.SalsaTvApp
import ps.salsa.tvlauncher.data.local.LauncherPreferences

@Composable
fun rememberIsLifecycleStarted(): Boolean {
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsStateWithLifecycle()
    return lifecycleState.isAtLeast(Lifecycle.State.STARTED)
}

@Composable
fun rememberReduceMotionEnabled(): Boolean {
    val context = LocalContext.current
    val app = context.applicationContext as? SalsaTvApp
    val prefs = remember(context) {
        app?.preferences ?: LauncherPreferences(context)
    }
    val lowRamPref by prefs.lowRamModeFlow.collectAsStateWithLifecycle(initialValue = false)
    return lowRamPref
}

@Composable
fun rememberShouldAnimateAmbient(isActive: Boolean = true): Boolean {
    val isStarted = rememberIsLifecycleStarted()
    val reduceMotion = rememberReduceMotionEnabled()
    return isActive && isStarted && !reduceMotion
}

/**
 * Provides a continuous [0f..1f) animation phase driven by real wall-clock time (`SystemClock.elapsedRealtime()`),
 * so atmospheric weather and particle animations keep moving smoothly even on Android TV boxes where
 * system `animator_duration_scale` is set to 0 in Developer Options.
 * Reading `.value` only inside `DrawScope` (`Canvas` / `onDrawBehind`) causes zero recompositions.
 */
@Composable
fun rememberContinuousAnimationPhase(
    periodMillis: Long,
    isActive: Boolean = true,
    frameDelayMillis: Long = 22L
): androidx.compose.runtime.State<Float> {
    val isStarted = rememberIsLifecycleStarted()
    val phaseState = remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    androidx.compose.runtime.LaunchedEffect(isStarted, isActive, periodMillis, frameDelayMillis) {
        if (!isStarted || !isActive || periodMillis <= 0L) return@LaunchedEffect
        val startTime = android.os.SystemClock.elapsedRealtime()
        while (true) {
            val elapsed = (android.os.SystemClock.elapsedRealtime() - startTime).coerceAtLeast(0L)
            phaseState.floatValue = ((elapsed % periodMillis).toFloat() / periodMillis.toFloat()).coerceIn(0f, 1f)
            kotlinx.coroutines.delay(frameDelayMillis)
        }
    }
    return phaseState
}

