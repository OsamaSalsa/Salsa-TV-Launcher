package ps.salsa.tvlauncher.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.theme.TvAccentBlue
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentRed
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary
import ps.salsa.tvlauncher.util.AdbError
import ps.salsa.tvlauncher.util.AdbManager

private sealed class AdbConnectionUiState {
    data object Idle : AdbConnectionUiState()
    data object Connecting : AdbConnectionUiState()
    data class Connected(val info: String) : AdbConnectionUiState()
    data class Failed(val reason: String) : AdbConnectionUiState()
}

@Composable
fun DefaultHomeWizardScreen(
    onDismiss: () -> Unit,
    onDefaultStatusChanged: (Boolean) -> Unit = {}
) {
    val dialogContext = LocalContext.current
    val currentConfiguration = LocalConfiguration.current
    val currentLayoutDirection = LocalLayoutDirection.current
    val coroutineScope = rememberCoroutineScope()

    val adbManager = remember(dialogContext) {
        AdbManager(dialogContext)
    }

    var isDefaultHome by remember {
        mutableStateOf(adbManager.isDefaultHomeViaPackageManager())
    }
    var connectionState by remember {
        mutableStateOf<AdbConnectionUiState>(AdbConnectionUiState.Idle)
    }
    var isRunningAction by remember { mutableStateOf(false) }
    var actionResultBanner by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var commandLogOutput by remember { mutableStateOf("") }

    val primarySetHomeCommand = remember(adbManager) {
        adbManager.getPrimarySetHomeCommand()
    }
    val fallbackSetHomeCommand = remember(adbManager) {
        adbManager.getFallbackSetHomeCommand()
    }
    val verifyHomeCommand = remember(adbManager) {
        adbManager.getResolveHomeCommand()
    }

    val connectBtnFocusRequester = remember { FocusRequester() }
    val autoSetupFocusRequester = remember { FocusRequester() }

    val errRefusedText = stringResource(R.string.adb_home_err_refused)
    val errAuthText = stringResource(R.string.adb_home_err_auth)
    val errTimeoutText = stringResource(R.string.adb_home_err_timeout)
    val setSuccessFormat = stringResource(R.string.adb_home_set_success, "%1\$s")
    val setFailedFormat = stringResource(R.string.adb_home_set_failed, "%1\$s")
    val restoreSuccessFormat = stringResource(R.string.adb_home_restore_success, "%1\$s")
    val restoreFailedFormat = stringResource(R.string.adb_home_restore_failed, "%1\$s")
    val disableSuccessFormat = stringResource(R.string.adb_home_disable_success, "%1\$s")

    fun formatAdbError(err: Throwable): String {
        return when (err) {
            is AdbError.DebuggingDisabledOrRefused -> errRefusedText
            is AdbError.AuthRejectedOrPending -> errAuthText
            is AdbError.ConnectionTimeout -> errTimeoutText
            else -> err.message?.takeIf { it.isNotBlank() } ?: err.javaClass.simpleName
        }
    }

    fun runOneClickSetAsHome() {
        if (isRunningAction) return
        isRunningAction = true
        connectionState = AdbConnectionUiState.Connecting
        actionResultBanner = null
        coroutineScope.launch {
            val connRes = adbManager.connect()
            if (connRes.isFailure) {
                val err = connRes.exceptionOrNull() ?: IllegalStateException("ADB connect failed")
                val reason = formatAdbError(err)
                connectionState = AdbConnectionUiState.Failed(reason)
                actionResultBanner = false to setFailedFormat.replace("%1\$s", reason)
                commandLogOutput = reason
                isRunningAction = false
                return@launch
            }
            connectionState = AdbConnectionUiState.Connected(
                connRes.getOrDefault("${AdbManager.ADB_HOST}:${AdbManager.ADB_PORT}")
            )
            val setRes = adbManager.setAsHome()
            val verified = adbManager.isDefaultHome(useAdbIfConnected = true)
                .getOrDefault(adbManager.isDefaultHomeViaPackageManager())
            setRes.onSuccess { report ->
                val finalDefault = report.verifiedDefault || verified
                isDefaultHome = finalDefault
                onDefaultStatusChanged(finalDefault)
                actionResultBanner = true to setSuccessFormat.replace("%1\$s", report.componentName)
                commandLogOutput = buildString {
                    appendLine("$ ${report.executedCommand}")
                    appendLine(report.commandOutput)
                    if (!report.previousHomeLauncher.isNullOrBlank()) {
                        appendLine("Saved previous launcher: ${report.previousHomeLauncher}")
                    }
                }.trim()
            }.onFailure { err ->
                isDefaultHome = verified
                onDefaultStatusChanged(verified)
                val reason = formatAdbError(err)
                actionResultBanner = false to setFailedFormat.replace("%1\$s", reason)
                commandLogOutput = reason
            }
            isRunningAction = false
        }
    }

    LaunchedEffect(Unit) {
        val checked = adbManager.isDefaultHome(useAdbIfConnected = false).getOrDefault(false)
        isDefaultHome = checked
        onDefaultStatusChanged(checked)
        delay(80)
        try {
            autoSetupFocusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    DisposableEffect(Unit) {
        onDispose {
            adbManager.close()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        CompositionLocalProvider(
            LocalContext provides dialogContext,
            LocalConfiguration provides currentConfiguration,
            LocalLayoutDirection provides currentLayoutDirection
        ) {
            BackHandler(onBack = onDismiss)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xE6050811))
                    .padding(horizontal = 28.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 980.dp)
                        .fillMaxWidth()
                        .heightIn(max = 680.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(0xFF0E1526))
                        .padding(horizontal = 28.dp, vertical = 22.dp)
                ) {
                    // Top Bar: Title + Default Launcher Status Badge + Close Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(TvAccentGold.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Home,
                                    contentDescription = null,
                                    tint = TvAccentGold,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.adb_home_wizard_title),
                                    color = TvTextPrimary,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(R.string.adb_home_wizard_subtitle),
                                    color = TvTextSecondary,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Current Default Launcher Status Pill ("Default launcher: Yes/No")
                        val statusWord = if (isDefaultHome) {
                            stringResource(R.string.adb_home_status_yes)
                        } else {
                            stringResource(R.string.adb_home_status_no)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isDefaultHome) Color(0xFF065F46) else Color(0xFF334155)
                                )
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                                .testTag("adb_default_home_status_badge")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isDefaultHome) Color(0xFF34D399) else TvAccentGold)
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = stringResource(R.string.adb_home_status_label, statusWord),
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        TvFocusableCard(
                            onClick = onDismiss,
                            shape = CircleShape,
                            scaleUpRatio = 1.08f,
                            useDefaultBorder = false,
                            elevation = 0.dp,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("close_adb_home_wizard_btn")
                        ) { isFocused ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.08f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.action_cancel),
                                    tint = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    actionResultBanner?.let { (isOk, msg) ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isOk) Color(0xFF065F46).copy(alpha = 0.55f)
                                    else TvAccentRed.copy(alpha = 0.24f)
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("adb_top_result_banner")
                        ) {
                            Text(
                                text = msg,
                                color = if (isOk) Color(0xFFD1FAE5) else Color(0xFFFECACA),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        // 1-CLICK AUTO SETUP
                        item(key = "wizard_auto_setup") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(TvAccentGold.copy(alpha = 0.10f))
                                    .padding(16.dp)
                            ) {
                                TvActionButton(
                                    text = stringResource(R.string.adb_home_auto_setup_btn),
                                    icon = Icons.Default.CheckCircle,
                                    onClick = { runOneClickSetAsHome() },
                                    baseColor = TvAccentGold,
                                    focusedColor = TvAccentGold,
                                    fillWidth = true,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("adb_auto_setup_btn"),
                                    focusRequester = autoSetupFocusRequester
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.adb_home_auto_setup_desc),
                                    color = TvTextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // STEP 1: Developer Options & USB / Network Debugging
                        item(key = "wizard_step_1") {
                            WizardStepCard(
                                stepNumber = "1",
                                title = stringResource(R.string.adb_home_step1_title),
                                body = stringResource(R.string.adb_home_step1_body)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    TvActionButton(
                                        text = stringResource(R.string.adb_home_step1_open_dev_btn),
                                        icon = Icons.Default.Settings,
                                        onClick = {
                                            try {
                                                dialogContext.startActivity(
                                                    Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
                                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    }
                                                )
                                            } catch (_: Exception) {
                                                try {
                                                    dialogContext.startActivity(
                                                        Intent(Settings.ACTION_DEVICE_INFO_SETTINGS).apply {
                                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                        }
                                                    )
                                                } catch (_: Exception) {
                                                    try {
                                                        dialogContext.startActivity(
                                                            Intent(Settings.ACTION_SETTINGS).apply {
                                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                            }
                                                        )
                                                    } catch (_: Exception) {}
                                                }
                                            }
                                        },
                                        baseColor = Color(0xFF1D2942),
                                        focusedColor = TvAccentGold,
                                        fillWidth = false,
                                        modifier = Modifier.height(44.dp)
                                    )

                                    TvActionButton(
                                        text = stringResource(R.string.adb_home_step1_open_settings_btn),
                                        icon = Icons.Default.Settings,
                                        onClick = {
                                            try {
                                                dialogContext.startActivity(
                                                    Intent(Settings.ACTION_SETTINGS).apply {
                                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    }
                                                )
                                            } catch (_: Exception) {}
                                        },
                                        baseColor = Color(0xFF182238),
                                        focusedColor = TvAccentGold,
                                        fillWidth = false,
                                        modifier = Modifier.height(44.dp)
                                    )
                                }
                            }
                        }

                        // STEP 2: Connect to 127.0.0.1:5555
                        item(key = "wizard_step_2") {
                            WizardStepCard(
                                stepNumber = "2",
                                title = stringResource(R.string.adb_home_step2_title),
                                body = stringResource(R.string.adb_home_step2_body)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    TvFocusableCard(
                                        onClick = {
                                            if (connectionState is AdbConnectionUiState.Connecting) return@TvFocusableCard
                                            connectionState = AdbConnectionUiState.Connecting
                                            actionResultBanner = null
                                            coroutineScope.launch {
                                                val res = adbManager.connect()
                                                res.onSuccess { info ->
                                                    connectionState = AdbConnectionUiState.Connected(info)
                                                    val nowDefault = adbManager.isDefaultHome(useAdbIfConnected = true)
                                                        .getOrDefault(adbManager.isDefaultHomeViaPackageManager())
                                                    isDefaultHome = nowDefault
                                                    onDefaultStatusChanged(nowDefault)
                                                }.onFailure { err ->
                                                    connectionState = AdbConnectionUiState.Failed(formatAdbError(err))
                                                }
                                            }
                                        },
                                        focusRequester = connectBtnFocusRequester,
                                        shape = RoundedCornerShape(12.dp),
                                        scaleUpRatio = 1.04f,
                                        useDefaultBorder = false,
                                        elevation = 0.dp,
                                        modifier = Modifier
                                            .height(46.dp)
                                            .testTag("adb_connect_btn")
                                    ) { isFocused ->
                                        Row(
                                            modifier = Modifier
                                                .background(
                                                    if (isFocused) TvAccentGold else TvAccentBlue,
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .padding(horizontal = 20.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                tint = if (isFocused) Color.Black else Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = stringResource(R.string.adb_home_connect_btn),
                                                color = if (isFocused) Color.Black else Color.White,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    // Connection status display
                                    val (statusText, statusColor) = when (val st = connectionState) {
                                        is AdbConnectionUiState.Idle ->
                                            stringResource(R.string.adb_home_status_idle) to TvTextSecondary
                                        is AdbConnectionUiState.Connecting ->
                                            stringResource(R.string.adb_home_status_connecting) to TvAccentGold
                                        is AdbConnectionUiState.Connected ->
                                            stringResource(R.string.adb_home_status_connected, st.info) to Color(0xFF34D399)
                                        is AdbConnectionUiState.Failed ->
                                            stringResource(R.string.adb_home_status_failed, st.reason) to TvAccentRed
                                    }

                                    Text(
                                        text = statusText,
                                        color = statusColor,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("adb_connection_status_text")
                                    )
                                }
                            }
                        }

                        // STEP 3: Exact Command Preview + Set as HOME + Restore Stock Launcher
                        item(key = "wizard_step_3") {
                            WizardStepCard(
                                stepNumber = "3",
                                title = stringResource(R.string.adb_home_step3_title),
                                body = stringResource(R.string.adb_home_step3_body)
                            ) {
                                Text(
                                    text = stringResource(R.string.adb_home_exact_cmd_label),
                                    color = TvAccentGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                // Exact command preview box (shown before execution)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF070B14))
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("adb_exact_command_box")
                                ) {
                                    Text(
                                        text = "$ $primarySetHomeCommand",
                                        color = Color(0xFF38BDF8),
                                        fontSize = 12.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "# fallback: $fallbackSetHomeCommand",
                                        color = TvTextSecondary,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = "# verify:   $verifyHomeCommand",
                                        color = TvTextSecondary,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Button: "Set as HOME"
                                    TvActionButton(
                                        text = stringResource(R.string.adb_home_set_home_btn),
                                        icon = Icons.Default.CheckCircle,
                                        onClick = {
                                            if (isRunningAction) return@TvActionButton
                                            isRunningAction = true
                                            actionResultBanner = null
                                            coroutineScope.launch {
                                                val setRes = adbManager.setAsHome()
                                                val verified = adbManager.isDefaultHome(useAdbIfConnected = true)
                                                    .getOrDefault(adbManager.isDefaultHomeViaPackageManager())

                                                setRes.onSuccess { report ->
                                                    val finalDefault = report.verifiedDefault || verified
                                                    isDefaultHome = finalDefault
                                                    onDefaultStatusChanged(finalDefault)
                                                    connectionState = AdbConnectionUiState.Connected("${AdbManager.ADB_HOST}:${AdbManager.ADB_PORT}")
                                                    actionResultBanner = true to setSuccessFormat.replace("%1\$s", report.componentName)
                                                    commandLogOutput = buildString {
                                                        appendLine("$ ${report.executedCommand}")
                                                        appendLine(report.commandOutput)
                                                        if (!report.previousHomeLauncher.isNullOrBlank()) {
                                                            appendLine("Saved previous launcher: ${report.previousHomeLauncher}")
                                                        }
                                                    }.trim()
                                                }.onFailure { err ->
                                                    isDefaultHome = verified
                                                    onDefaultStatusChanged(verified)
                                                    val reason = formatAdbError(err)
                                                    actionResultBanner = false to setFailedFormat.replace("%1\$s", reason)
                                                    commandLogOutput = reason
                                                }
                                                isRunningAction = false
                                            }
                                        },
                                        baseColor = TvAccentGold,
                                        focusedColor = TvAccentGold,
                                        fillWidth = false,
                                        modifier = Modifier
                                            .height(46.dp)
                                            .testTag("adb_set_as_home_btn")
                                    )

                                    // Button: "Restore stock launcher"
                                    TvActionButton(
                                        text = stringResource(R.string.adb_home_restore_stock_btn),
                                        icon = Icons.Default.Restore,
                                        onClick = {
                                            if (isRunningAction) return@TvActionButton
                                            isRunningAction = true
                                            actionResultBanner = null
                                            coroutineScope.launch {
                                                val restoreRes = adbManager.restoreStockLauncher()
                                                val verified = adbManager.isDefaultHome(useAdbIfConnected = true)
                                                    .getOrDefault(false)
                                                isDefaultHome = verified
                                                onDefaultStatusChanged(verified)

                                                restoreRes.onSuccess { report ->
                                                    connectionState = AdbConnectionUiState.Connected("${AdbManager.ADB_HOST}:${AdbManager.ADB_PORT}")
                                                    actionResultBanner = true to restoreSuccessFormat.replace(
                                                        "%1\$s",
                                                        report.restoredStockComponent
                                                    )
                                                    commandLogOutput = report.executedCommands.joinToString("\n") { "$ $it" } +
                                                        if (report.commandOutput.isNotBlank()) "\n${report.commandOutput}" else ""
                                                }.onFailure { err ->
                                                    val reason = formatAdbError(err)
                                                    actionResultBanner = false to restoreFailedFormat.replace("%1\$s", reason)
                                                    commandLogOutput = reason
                                                }
                                                isRunningAction = false
                                            }
                                        },
                                        baseColor = Color(0xFF1E293B),
                                        focusedColor = TvAccentGold,
                                        fillWidth = false,
                                        modifier = Modifier
                                            .height(46.dp)
                                            .testTag("adb_restore_stock_btn")
                                    )

                                    // Button: "Test HOME Button" (runs input keyevent KEYCODE_HOME)
                                    TvActionButton(
                                        text = stringResource(R.string.adb_home_test_home_btn),
                                        icon = Icons.Default.Home,
                                        onClick = {
                                            if (isRunningAction) return@TvActionButton
                                            isRunningAction = true
                                            coroutineScope.launch {
                                                val testRes = adbManager.testHomeKey()
                                                testRes.onFailure { err ->
                                                    val reason = formatAdbError(err)
                                                    actionResultBanner = false to setFailedFormat.replace("%1\$s", reason)
                                                    commandLogOutput = reason
                                                }
                                                isRunningAction = false
                                            }
                                        },
                                        baseColor = Color(0xFF182238),
                                        focusedColor = TvAccentGold,
                                        fillWidth = false,
                                        modifier = Modifier
                                            .height(46.dp)
                                            .testTag("adb_test_home_key_btn")
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Strong Mode: Disable Stock Launcher for user 0 & set Salsa TV as HOME
                                TvActionButton(
                                    text = stringResource(R.string.adb_home_disable_stock_btn),
                                    icon = Icons.Default.Security,
                                    onClick = {
                                        if (isRunningAction) return@TvActionButton
                                        isRunningAction = true
                                        actionResultBanner = null
                                        coroutineScope.launch {
                                            val res = adbManager.disableStockLauncherIfNeeded()
                                            val verified = adbManager.isDefaultHome(useAdbIfConnected = true)
                                                .getOrDefault(adbManager.isDefaultHomeViaPackageManager())
                                            res.onSuccess { out ->
                                                connectionState = AdbConnectionUiState.Connected("${AdbManager.ADB_HOST}:${AdbManager.ADB_PORT}")
                                                isDefaultHome = true
                                                onDefaultStatusChanged(true)
                                                actionResultBanner = true to disableSuccessFormat.replace("%1\$s", out)
                                                commandLogOutput = out
                                            }.onFailure { err ->
                                                isDefaultHome = verified
                                                onDefaultStatusChanged(verified)
                                                val reason = formatAdbError(err)
                                                actionResultBanner = false to setFailedFormat.replace("%1\$s", reason)
                                                commandLogOutput = reason
                                            }
                                            isRunningAction = false
                                        }
                                    },
                                    baseColor = Color(0xFF172033),
                                    focusedColor = TvAccentGold,
                                    fillWidth = true,
                                    modifier = Modifier
                                        .height(42.dp)
                                        .testTag("adb_disable_stock_btn")
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.adb_home_disable_stock_desc),
                                    color = TvTextSecondary,
                                    fontSize = 11.5.sp
                                )

                                // Result banner + command output
                                actionResultBanner?.let { (isOk, msg) ->
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isOk) Color(0xFF065F46).copy(alpha = 0.45f)
                                                else TvAccentRed.copy(alpha = 0.22f)
                                            )
                                            .padding(12.dp)
                                            .testTag("adb_action_result_banner")
                                    ) {
                                        Column {
                                            Text(
                                                text = msg,
                                                color = if (isOk) Color(0xFFD1FAE5) else Color(0xFFFECACA),
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (commandLogOutput.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = commandLogOutput,
                                                    color = TvTextSecondary,
                                                    fontSize = 11.sp,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // FALLBACK SECTION (If Local ADB is unavailable on the device)
                        item(key = "wizard_fallback") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.04f))
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.adb_home_fallback_title),
                                    color = TvTextPrimary,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.adb_home_fallback_desc),
                                    color = TvTextSecondary,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                TvActionButton(
                                    text = stringResource(R.string.adb_home_fallback_btn),
                                    icon = Icons.Default.Refresh,
                                    onClick = {
                                        adbManager.openFallbackHomeSettingsOrChooser(dialogContext)
                                    },
                                    baseColor = Color(0xFF1E293B),
                                    focusedColor = TvAccentGold,
                                    fillWidth = false,
                                    modifier = Modifier
                                        .height(44.dp)
                                        .testTag("adb_fallback_home_btn")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WizardStepCard(
    stepNumber: String,
    title: String,
    body: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(TvAccentGold),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber,
                    color = Color(0xFF090D1A),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                color = TvTextPrimary,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = body,
            color = TvTextSecondary,
            fontSize = 12.5.sp,
            lineHeight = 18.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}
