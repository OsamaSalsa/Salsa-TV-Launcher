package ps.salsa.tvlauncher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.local.PinSecurity
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentRed
import ps.salsa.tvlauncher.ui.theme.TvMidnightBackground
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary

@Composable
fun AppLockPinDialog(
    title: String,
    subtitle: String,
    expectedPin: String,
    masterPin: String = "",
    onPinVerified: () -> Unit,
    onDismiss: () -> Unit
) {
    val cleanExpected = expectedPin.trim()
    val cleanMaster = masterPin.trim()
    // If neither a profile PIN nor a master PIN exists, proceed immediately
    LaunchedEffect(cleanExpected, cleanMaster) {
        if (cleanExpected.isEmpty() && cleanMaster.isEmpty()) {
            onPinVerified()
        }
    }

    val dialogContext = LocalContext.current
    val currentLayoutDirection = LocalLayoutDirection.current
    val currentConfiguration = LocalConfiguration.current

    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var lockoutStatus by remember(dialogContext) {
        mutableStateOf(PinSecurity.getLockoutStatus(dialogContext))
    }
    var remainingMs by remember(lockoutStatus.lockoutUntilMs) {
        mutableLongStateOf(lockoutStatus.remainingMs)
    }
    val isLockedOut = remainingMs > 0L

    LaunchedEffect(lockoutStatus.lockoutUntilMs) {
        if (lockoutStatus.lockoutUntilMs > 0L) {
            while (true) {
                val left = (lockoutStatus.lockoutUntilMs - System.currentTimeMillis()).coerceAtLeast(0L)
                remainingMs = left
                if (left <= 0L) {
                    lockoutStatus = PinSecurity.getLockoutStatus(dialogContext)
                    break
                }
                delay(250L)
            }
        } else {
            remainingMs = 0L
        }
    }

    val centerKeyFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        try {
            centerKeyFocusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    fun appendDigit(digit: String) {
        val currentLockout = PinSecurity.getLockoutStatus(dialogContext)
        if (currentLockout.isLockedOut) {
            lockoutStatus = currentLockout
            remainingMs = currentLockout.remainingMs
            enteredPin = ""
            return
        }
        if (enteredPin.length < 4) {
            isError = false
            val next = enteredPin + digit
            enteredPin = next
            if (next.length == 4) {
                val matchesOwn = cleanExpected.isNotEmpty() && PinSecurity.verifyPin(next, cleanExpected)
                val matchesMaster = cleanMaster.isNotEmpty() && PinSecurity.verifyPin(next, cleanMaster)
                if (matchesOwn || matchesMaster) {
                    PinSecurity.resetLockout(dialogContext)
                    onPinVerified()
                } else {
                    isError = true
                    val updated = PinSecurity.recordFailedAttempt(dialogContext)
                    lockoutStatus = updated
                    remainingMs = updated.remainingMs
                    enteredPin = ""
                }
            }
        }
    }

    val statusText = when {
        isLockedOut -> stringResource(
            R.string.pin_lockout_countdown,
            PinSecurity.formatLockoutCountdown(remainingMs)
        )
        isError -> stringResource(R.string.pin_wrong_error)
        else -> subtitle
    }

    Dialog(onDismissRequest = onDismiss) {
        androidx.compose.runtime.CompositionLocalProvider(
            LocalContext provides dialogContext,
            LocalConfiguration provides currentConfiguration,
            LocalLayoutDirection provides currentLayoutDirection
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = TvMidnightBackground.copy(alpha = 0.98f),
                shadowElevation = 24.dp,
                modifier = Modifier
                    .width(390.dp)
                    .padding(16.dp)
                    .onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            val code = event.nativeKeyEvent.keyCode
                            val digit = when (code) {
                                android.view.KeyEvent.KEYCODE_0, android.view.KeyEvent.KEYCODE_NUMPAD_0 -> "0"
                                android.view.KeyEvent.KEYCODE_1, android.view.KeyEvent.KEYCODE_NUMPAD_1 -> "1"
                                android.view.KeyEvent.KEYCODE_2, android.view.KeyEvent.KEYCODE_NUMPAD_2 -> "2"
                                android.view.KeyEvent.KEYCODE_3, android.view.KeyEvent.KEYCODE_NUMPAD_3 -> "3"
                                android.view.KeyEvent.KEYCODE_4, android.view.KeyEvent.KEYCODE_NUMPAD_4 -> "4"
                                android.view.KeyEvent.KEYCODE_5, android.view.KeyEvent.KEYCODE_NUMPAD_5 -> "5"
                                android.view.KeyEvent.KEYCODE_6, android.view.KeyEvent.KEYCODE_NUMPAD_6 -> "6"
                                android.view.KeyEvent.KEYCODE_7, android.view.KeyEvent.KEYCODE_NUMPAD_7 -> "7"
                                android.view.KeyEvent.KEYCODE_8, android.view.KeyEvent.KEYCODE_NUMPAD_8 -> "8"
                                android.view.KeyEvent.KEYCODE_9, android.view.KeyEvent.KEYCODE_NUMPAD_9 -> "9"
                                else -> null
                            }
                            if (digit != null) {
                                appendDigit(digit)
                                true
                            } else if (code == android.view.KeyEvent.KEYCODE_DEL) {
                                if (!isLockedOut && enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
                                true
                            } else false
                        } else false
                    }
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (isLockedOut) TvAccentRed.copy(alpha = 0.20f)
                                else TvAccentGold.copy(alpha = 0.18f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (isLockedOut) TvAccentRed else TvAccentGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = title,
                        color = TvTextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = statusText,
                        color = if (isLockedOut || isError) TvAccentRed else TvTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (isLockedOut) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag(if (isLockedOut) "pin_lockout_banner" else "pin_status_text")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 4 Masked Dots indicator (never reveals plain digits)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) { idx ->
                            val filled = idx < enteredPin.length
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (filled) TvAccentGold
                                        else if (isLockedOut || isError) TvAccentRed.copy(alpha = 0.45f)
                                        else Color.White.copy(alpha = 0.20f)
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    PinKeypadGrid(
                        centerKeyFocusRequester = centerKeyFocusRequester,
                        enabled = !isLockedOut,
                        onClear = {
                            if (!isLockedOut) {
                                enteredPin = ""
                                isError = false
                            }
                        },
                        onBackspace = {
                            if (!isLockedOut && enteredPin.isNotEmpty()) {
                                enteredPin = enteredPin.dropLast(1)
                            }
                        },
                        onDigit = { appendDigit(it) }
                    )
                }
            }
        }
    }
}

private enum class PinSetupStage {
    VERIFY_CURRENT,
    ENTER_NEW,
    CONFIRM_NEW
}

/**
 * Masked 4-Digit PIN Setup / Change / Remove Dialog:
 * - If creating a PIN for the first time (or admin bypasses current PIN):
 *   Step 1: Enter new 4-digit PIN
 *   Step 2: Re-enter the same 4-digit PIN to confirm
 * - If changing an existing PIN (and requireOldPin == true):
 *   Step 0: Enter current PIN
 *   Step 1: Enter new 4-digit PIN
 *   Step 2: Re-enter the same 4-digit PIN to confirm
 * - If isRemovalOnly == true:
 *   Verifies current PIN then invokes onPinSaved("")
 */
@Composable
fun AppLockPinSetupDialog(
    title: String,
    currentPin: String,
    masterPin: String = "",
    requireCurrentPinVerification: Boolean = true,
    isRemovalMode: Boolean = false,
    onPinSaved: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val cleanCurrent = currentPin.trim()
    val cleanMaster = masterPin.trim()
    val needsVerificationFirst = requireCurrentPinVerification && cleanCurrent.isNotEmpty()

    var stage by remember(cleanCurrent, requireCurrentPinVerification, isRemovalMode) {
        mutableStateOf(
            when {
                isRemovalMode && needsVerificationFirst -> PinSetupStage.VERIFY_CURRENT
                isRemovalMode -> PinSetupStage.VERIFY_CURRENT
                needsVerificationFirst -> PinSetupStage.VERIFY_CURRENT
                else -> PinSetupStage.ENTER_NEW
            }
        )
    }

    LaunchedEffect(isRemovalMode, needsVerificationFirst) {
        if (isRemovalMode && !needsVerificationFirst) {
            onPinSaved("")
        }
    }

    val dialogContext = LocalContext.current
    val currentLayoutDirection = LocalLayoutDirection.current
    val currentConfiguration = LocalConfiguration.current

    var enteredPin by remember { mutableStateOf("") }
    var firstNewPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var lockoutStatus by remember(dialogContext) {
        mutableStateOf(PinSecurity.getLockoutStatus(dialogContext))
    }
    var remainingMs by remember(lockoutStatus.lockoutUntilMs) {
        mutableLongStateOf(lockoutStatus.remainingMs)
    }
    val isLockedOutInVerify = stage == PinSetupStage.VERIFY_CURRENT && remainingMs > 0L

    LaunchedEffect(stage, lockoutStatus.lockoutUntilMs) {
        if (stage == PinSetupStage.VERIFY_CURRENT && lockoutStatus.lockoutUntilMs > 0L) {
            while (true) {
                val left = (lockoutStatus.lockoutUntilMs - System.currentTimeMillis()).coerceAtLeast(0L)
                remainingMs = left
                if (left <= 0L) {
                    lockoutStatus = PinSecurity.getLockoutStatus(dialogContext)
                    break
                }
                delay(250L)
            }
        } else {
            remainingMs = 0L
        }
    }

    val centerKeyFocusRequester = remember { FocusRequester() }

    val wrongCurrentPinText = stringResource(R.string.pin_wrong_error)
    val mismatchPinText = stringResource(R.string.pin_setup_mismatch_error)

    LaunchedEffect(stage) {
        try {
            centerKeyFocusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    fun appendDigit(digit: String) {
        if (stage == PinSetupStage.VERIFY_CURRENT) {
            val currentLockout = PinSecurity.getLockoutStatus(dialogContext)
            if (currentLockout.isLockedOut) {
                lockoutStatus = currentLockout
                remainingMs = currentLockout.remainingMs
                enteredPin = ""
                return
            }
        }
        if (enteredPin.length < 4) {
            errorMessage = null
            val next = enteredPin + digit
            enteredPin = next
            if (next.length == 4) {
                when (stage) {
                    PinSetupStage.VERIFY_CURRENT -> {
                        val matchesCurrent = cleanCurrent.isNotEmpty() && PinSecurity.verifyPin(next, cleanCurrent)
                        val matchesMaster = cleanMaster.isNotEmpty() && PinSecurity.verifyPin(next, cleanMaster)
                        if (matchesCurrent || matchesMaster) {
                            PinSecurity.resetLockout(dialogContext)
                            enteredPin = ""
                            if (isRemovalMode) {
                                onPinSaved("")
                            } else {
                                stage = PinSetupStage.ENTER_NEW
                            }
                        } else {
                            errorMessage = wrongCurrentPinText
                            val updated = PinSecurity.recordFailedAttempt(dialogContext)
                            lockoutStatus = updated
                            remainingMs = updated.remainingMs
                            enteredPin = ""
                        }
                    }
                    PinSetupStage.ENTER_NEW -> {
                        firstNewPin = next
                        enteredPin = ""
                        stage = PinSetupStage.CONFIRM_NEW
                    }
                    PinSetupStage.CONFIRM_NEW -> {
                        if (next == firstNewPin) {
                            onPinSaved(next)
                        } else {
                            errorMessage = mismatchPinText
                            firstNewPin = ""
                            enteredPin = ""
                            stage = PinSetupStage.ENTER_NEW
                        }
                    }
                }
            }
        }
    }

    val stageSubtitle = when (stage) {
        PinSetupStage.VERIFY_CURRENT -> stringResource(R.string.pin_setup_enter_current)
        PinSetupStage.ENTER_NEW -> stringResource(R.string.pin_setup_enter_new)
        PinSetupStage.CONFIRM_NEW -> stringResource(R.string.pin_setup_confirm_new)
    }

    val stepBadgeText = when (stage) {
        PinSetupStage.VERIFY_CURRENT -> if (isRemovalMode) "1 / 1" else "1 / 3"
        PinSetupStage.ENTER_NEW -> if (needsVerificationFirst) "2 / 3" else "1 / 2"
        PinSetupStage.CONFIRM_NEW -> if (needsVerificationFirst) "3 / 3" else "2 / 2"
    }

    val statusText = when {
        isLockedOutInVerify -> stringResource(
            R.string.pin_lockout_countdown,
            PinSecurity.formatLockoutCountdown(remainingMs)
        )
        errorMessage != null -> errorMessage!!
        else -> stageSubtitle
    }

    Dialog(onDismissRequest = onDismiss) {
        androidx.compose.runtime.CompositionLocalProvider(
            LocalContext provides dialogContext,
            LocalConfiguration provides currentConfiguration,
            LocalLayoutDirection provides currentLayoutDirection
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = TvMidnightBackground.copy(alpha = 0.98f),
                shadowElevation = 24.dp,
                modifier = Modifier
                    .width(390.dp)
                    .padding(16.dp)
                    .onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            val code = event.nativeKeyEvent.keyCode
                            val digit = when (code) {
                                android.view.KeyEvent.KEYCODE_0, android.view.KeyEvent.KEYCODE_NUMPAD_0 -> "0"
                                android.view.KeyEvent.KEYCODE_1, android.view.KeyEvent.KEYCODE_NUMPAD_1 -> "1"
                                android.view.KeyEvent.KEYCODE_2, android.view.KeyEvent.KEYCODE_NUMPAD_2 -> "2"
                                android.view.KeyEvent.KEYCODE_3, android.view.KeyEvent.KEYCODE_NUMPAD_3 -> "3"
                                android.view.KeyEvent.KEYCODE_4, android.view.KeyEvent.KEYCODE_NUMPAD_4 -> "4"
                                android.view.KeyEvent.KEYCODE_5, android.view.KeyEvent.KEYCODE_NUMPAD_5 -> "5"
                                android.view.KeyEvent.KEYCODE_6, android.view.KeyEvent.KEYCODE_NUMPAD_6 -> "6"
                                android.view.KeyEvent.KEYCODE_7, android.view.KeyEvent.KEYCODE_NUMPAD_7 -> "7"
                                android.view.KeyEvent.KEYCODE_8, android.view.KeyEvent.KEYCODE_NUMPAD_8 -> "8"
                                android.view.KeyEvent.KEYCODE_9, android.view.KeyEvent.KEYCODE_NUMPAD_9 -> "9"
                                else -> null
                            }
                            if (digit != null) {
                                appendDigit(digit)
                                true
                            } else if (code == android.view.KeyEvent.KEYCODE_DEL) {
                                if (!isLockedOutInVerify && enteredPin.isNotEmpty()) {
                                    enteredPin = enteredPin.dropLast(1)
                                }
                                true
                            } else false
                        } else false
                    }
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isLockedOutInVerify) TvAccentRed.copy(alpha = 0.20f)
                                    else TvAccentGold.copy(alpha = 0.18f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (isLockedOutInVerify) TvAccentRed else TvAccentGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(TvAccentGold.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stepBadgeText,
                                color = TvAccentGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = title,
                        color = TvTextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = statusText,
                        color = if (isLockedOutInVerify || errorMessage != null) TvAccentRed else TvTextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 4 Masked Dots indicator
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) { idx ->
                            val filled = idx < enteredPin.length
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (filled) TvAccentGold
                                        else if (isLockedOutInVerify || errorMessage != null) TvAccentRed.copy(alpha = 0.45f)
                                        else Color.White.copy(alpha = 0.20f)
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    PinKeypadGrid(
                        centerKeyFocusRequester = centerKeyFocusRequester,
                        enabled = !isLockedOutInVerify,
                        onClear = {
                            if (!isLockedOutInVerify) {
                                enteredPin = ""
                                errorMessage = null
                            }
                        },
                        onBackspace = {
                            if (!isLockedOutInVerify && enteredPin.isNotEmpty()) {
                                enteredPin = enteredPin.dropLast(1)
                            }
                        },
                        onDigit = { appendDigit(it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PinKeypadGrid(
    centerKeyFocusRequester: FocusRequester,
    enabled: Boolean = true,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onDigit: (String) -> Unit
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("C", "0", "⌫")
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.alpha(if (enabled) 1f else 0.42f)
    ) {
        rows.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                row.forEach { key ->
                    TvFocusableCard(
                        onClick = {
                            if (!enabled) return@TvFocusableCard
                            when (key) {
                                "C" -> onClear()
                                "⌫" -> onBackspace()
                                else -> onDigit(key)
                            }
                        },
                        focusRequester = if (key == "5") centerKeyFocusRequester else remember { FocusRequester() },
                        scaleUpRatio = if (enabled) 1.06f else 1.0f,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) { isFocused ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    if (isFocused && enabled) TvAccentGold else Color(0xFF1E293B),
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (key == "⌫") {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                                    contentDescription = stringResource(R.string.action_delete),
                                    tint = if (isFocused && enabled) Color.Black else TvTextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Text(
                                    text = key,
                                    color = if (isFocused && enabled) Color.Black else TvTextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
