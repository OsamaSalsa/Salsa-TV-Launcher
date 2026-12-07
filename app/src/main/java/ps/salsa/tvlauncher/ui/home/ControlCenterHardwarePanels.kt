package ps.salsa.tvlauncher.ui.home

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.theme.TvAccentBlue
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentGoldRadiant
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary

data class TvInputItem(
    val id: String,
    val label: String,
    val type: Int,
    val state: Int,
    val isPassthrough: Boolean,
    val settingsIntent: Intent?
)

data class BluetoothDeviceEntry(
    val name: String,
    val address: String,
    val kind: String // "audio", "remote", "device"
)

data class BluetoothSnapshot(
    val isAvailable: Boolean = false,
    val isEnabled: Boolean = false,
    val hasConnectPermission: Boolean = true,
    val isAudioConnected: Boolean = false,
    val pairedDevices: List<BluetoothDeviceEntry> = emptyList()
)

fun hasBluetoothConnectPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

fun loadTvInputs(context: Context): List<TvInputItem> {
    return try {
        val mgr = context.getSystemService(Context.TV_INPUT_SERVICE) as? TvInputManager ?: return emptyList()
        mgr.tvInputList
            .filter { info ->
                try {
                    !info.isHidden(context)
                } catch (_: Exception) {
                    true
                }
            }
            .map { info ->
                val custom = try {
                    info.loadCustomLabel(context)?.toString()?.trim()
                } catch (_: Exception) {
                    null
                }
                val baseLabel = try {
                    info.loadLabel(context).toString().trim()
                } catch (_: Exception) {
                    ""
                }
                val resolvedLabel = custom?.takeIf { it.isNotEmpty() }
                    ?: baseLabel.takeIf { it.isNotEmpty() }
                    ?: when (info.type) {
                        TvInputInfo.TYPE_HDMI -> "HDMI"
                        TvInputInfo.TYPE_TUNER -> "Live TV"
                        TvInputInfo.TYPE_COMPOSITE -> "AV"
                        TvInputInfo.TYPE_COMPONENT -> "Component"
                        TvInputInfo.TYPE_DISPLAY_PORT -> "DisplayPort"
                        TvInputInfo.TYPE_VGA -> "VGA"
                        else -> "TV Input"
                    }
                val inputState = try {
                    mgr.getInputState(info.id)
                } catch (_: Exception) {
                    TvInputManager.INPUT_STATE_CONNECTED
                }
                @Suppress("DEPRECATION")
                val settingsIntent = try {
                    info.createSettingsIntent()
                } catch (_: Exception) {
                    null
                }
                TvInputItem(
                    id = info.id,
                    label = resolvedLabel,
                    type = info.type,
                    state = inputState,
                    isPassthrough = info.isPassthroughInput,
                    settingsIntent = settingsIntent
                )
            }
            .sortedWith(
                compareBy<TvInputItem>(
                    { it.state != TvInputManager.INPUT_STATE_CONNECTED },
                    { it.type != TvInputInfo.TYPE_HDMI },
                    { it.label.lowercase() }
                )
            )
    } catch (_: Exception) {
        emptyList()
    }
}

fun switchTvInput(context: Context, item: TvInputItem): Boolean {
    val candidates = buildList {
        if (item.isPassthrough) {
            add(
                Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(item.id)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        } else {
            add(
                Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
        item.settingsIntent?.let { intent ->
            add(Intent(intent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        add(Intent("com.android.tv.action.VIEW_INPUTS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        add(Intent("android.media.tv.action.SETUP_INPUTS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
    for (intent in candidates) {
        try {
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                return true
            }
        } catch (_: Exception) {}
    }
    Toast.makeText(
        context,
        context.getString(R.string.control_center_tv_inputs_switch_error),
        Toast.LENGTH_SHORT
    ).show()
    openSystemSettingAction(context, Settings.ACTION_DISPLAY_SETTINGS)
    return false
}

@SuppressLint("MissingPermission")
fun readBluetoothSnapshot(context: Context): BluetoothSnapshot {
    val hasPerm = hasBluetoothConnectPermission(context)
    return try {
        val btMgr = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = btMgr?.adapter ?: return BluetoothSnapshot(
            isAvailable = false,
            hasConnectPermission = hasPerm
        )
        val enabled = try {
            adapter.isEnabled
        } catch (_: SecurityException) {
            false
        }
        if (!hasPerm) {
            return BluetoothSnapshot(
                isAvailable = true,
                isEnabled = enabled,
                hasConnectPermission = false
            )
        }
        val audioConnected = try {
            adapter.getProfileConnectionState(BluetoothProfile.A2DP) == BluetoothAdapter.STATE_CONNECTED ||
                adapter.getProfileConnectionState(BluetoothProfile.HEADSET) == BluetoothAdapter.STATE_CONNECTED
        } catch (_: SecurityException) {
            false
        }
        val paired = if (enabled) {
            try {
                adapter.bondedDevices
                    ?.map { device ->
                        val kind = when (device.bluetoothClass?.majorDeviceClass) {
                            BluetoothClass.Device.Major.AUDIO_VIDEO -> "audio"
                            BluetoothClass.Device.Major.PERIPHERAL -> "remote"
                            else -> "device"
                        }
                        val safeName = try {
                            device.name?.takeIf { it.isNotBlank() } ?: device.address
                        } catch (_: SecurityException) {
                            device.address
                        }
                        BluetoothDeviceEntry(
                            name = safeName ?: "Bluetooth Device",
                            address = device.address ?: "",
                            kind = kind
                        )
                    }
                    ?.sortedBy { it.name.lowercase() }
                    ?: emptyList()
            } catch (_: SecurityException) {
                emptyList()
            }
        } else {
            emptyList()
        }
        BluetoothSnapshot(
            isAvailable = true,
            isEnabled = enabled,
            hasConnectPermission = true,
            isAudioConnected = audioConnected,
            pairedDevices = paired
        )
    } catch (_: Exception) {
        BluetoothSnapshot(isAvailable = false, hasConnectPermission = hasPerm)
    }
}

fun openSystemSettingAction(context: Context, action: String) {
    try {
        context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {}
    }
}

fun openBluetoothSettings(context: Context) {
    openSystemSettingAction(context, Settings.ACTION_BLUETOOTH_SETTINGS)
}

@Composable
fun BluetoothRuneIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.50f
        val top = size.height * 0.12f
        val bot = size.height * 0.88f
        val right = size.width * 0.78f
        val left = size.width * 0.22f
        val path = Path().apply {
            moveTo(left, size.height * 0.30f)
            lineTo(right, size.height * 0.70f)
            lineTo(cx, bot)
            lineTo(cx, top)
            lineTo(right, size.height * 0.30f)
            lineTo(left, size.height * 0.70f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(
                width = (size.minDimension * 0.11f).coerceAtLeast(1.8.dp.toPx()),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
fun HdmiPortIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = (size.minDimension * 0.095f).coerceAtLeast(1.6.dp.toPx())
        val portPath = Path().apply {
            moveTo(w * 0.14f, h * 0.30f)
            lineTo(w * 0.86f, h * 0.30f)
            lineTo(w * 0.86f, h * 0.58f)
            lineTo(w * 0.73f, h * 0.74f)
            lineTo(w * 0.27f, h * 0.74f)
            lineTo(w * 0.14f, h * 0.58f)
            close()
        }
        drawPath(
            path = portPath,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.28f, h * 0.48f),
            size = Size(w * 0.44f, h * 0.09f),
            cornerRadius = CornerRadius(stroke, stroke)
        )
    }
}

@Composable
fun TvInputsPanel(
    inputs: List<TvInputItem>,
    onSelectInput: (TvInputItem) -> Unit,
    onRefreshInputs: () -> Unit,
    onOpenIptv: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onInspectFocus: (String, String) -> Unit,
    firstFocusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    val accentCyan = Color(0xFF38BDF8)
    val panelTitle = stringResource(R.string.control_center_tv_inputs_title)
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF0E1729).copy(alpha = 0.88f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        modifier = modifier.testTag("control_center_tv_inputs_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentCyan.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        HdmiPortIcon(tint = accentCyan, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(
                            text = panelTitle,
                            color = TvTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (inputs.isNotEmpty()) "${inputs.size}" else stringResource(R.string.iptv_title),
                            color = TvTextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }

                val displaySoundLabel = stringResource(R.string.control_center_display_sound)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PanelIconChip(
                        icon = Icons.Default.Refresh,
                        contentDescription = panelTitle,
                        tint = accentCyan,
                        testTag = "tv_inputs_refresh_btn",
                        onFocused = { onInspectFocus(panelTitle, "${inputs.size}") },
                        onClick = onRefreshInputs
                    )
                    PanelIconChip(
                        icon = Icons.Default.DisplaySettings,
                        contentDescription = displaySoundLabel,
                        tint = TvTextPrimary,
                        testTag = "tv_inputs_display_btn",
                        onFocused = { onInspectFocus(displaySoundLabel, "") },
                        onClick = onOpenDisplaySettings
                    )
                }
            }

            if (inputs.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(inputs, key = { it.id }) { item ->
                        val index = inputs.indexOf(item)
                        val stateLabel = when (item.state) {
                            TvInputManager.INPUT_STATE_CONNECTED -> stringResource(R.string.control_center_tv_input_connected)
                            TvInputManager.INPUT_STATE_CONNECTED_STANDBY -> stringResource(R.string.control_center_tv_input_standby)
                            else -> stringResource(R.string.control_center_tv_input_disconnected)
                        }
                        val stateColor = when (item.state) {
                            TvInputManager.INPUT_STATE_CONNECTED -> Color(0xFF34D399)
                            TvInputManager.INPUT_STATE_CONNECTED_STANDBY -> TvAccentGold
                            else -> Color(0xFF94A3B8)
                        }
                        val typeLabel = when (item.type) {
                            TvInputInfo.TYPE_HDMI -> stringResource(R.string.control_center_tv_input_hdmi)
                            TvInputInfo.TYPE_TUNER -> stringResource(R.string.control_center_tv_input_tuner)
                            TvInputInfo.TYPE_COMPOSITE,
                            TvInputInfo.TYPE_COMPONENT,
                            TvInputInfo.TYPE_SVIDEO,
                            TvInputInfo.TYPE_SCART -> stringResource(R.string.control_center_tv_input_av)
                            else -> "INPUT"
                        }
                        TvFocusableCard(
                            onClick = { onSelectInput(item) },
                            focusRequester = if (index == 0) firstFocusRequester else FocusRequester(),
                            scaleUpRatio = 1.04f,
                            shape = RoundedCornerShape(14.dp),
                            useDefaultBorder = false,
                            modifier = Modifier
                                .width(164.dp)
                                .heightIn(min = 78.dp)
                                .testTag("tv_input_item_${item.id}")
                                .onFocusChanged {
                                    if (it.isFocused) onInspectFocus(item.label, "$typeLabel • $stateLabel")
                                }
                        ) { isFocused ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 78.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isFocused) TvAccentGold
                                        else Color(0xFF16233B).copy(alpha = 0.85f)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = typeLabel,
                                            color = if (isFocused) Color.Black.copy(alpha = 0.72f) else accentCyan,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (isFocused) Color.Black else stateColor)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = item.label,
                                        color = if (isFocused) Color.Black else TvTextPrimary,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stateLabel,
                                        color = if (isFocused) Color.Black.copy(alpha = 0.75f) else stateColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF121D32).copy(alpha = 0.75f))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmartDisplay,
                            contentDescription = null,
                            tint = accentCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.control_center_tv_inputs_empty),
                            color = TvTextSecondary,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    HardwarePillButton(
                        icon = Icons.Default.LiveTv,
                        label = stringResource(R.string.iptv_title),
                        accent = accentCyan,
                        focusRequester = firstFocusRequester,
                        testTag = "tv_inputs_iptv_fallback_btn",
                        onFocused = { onInspectFocus(panelTitle, "") },
                        onClick = onOpenIptv
                    )
                }
            }
        }
    }
}

@Composable
fun BluetoothPanel(
    snapshot: BluetoothSnapshot,
    isRtl: Boolean,
    onToggleOrEnable: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onRequestPermission: () -> Unit,
    onInspectFocus: (String, String) -> Unit,
    primaryFocusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    val accentBt = Color(0xFF60A5FA)
    val panelTitle = stringResource(R.string.control_center_bt_title)
    val statusText = when {
        !snapshot.isAvailable -> stringResource(R.string.control_center_bt_unavailable)
        !snapshot.isEnabled -> stringResource(R.string.tech_info_off)
        snapshot.isAudioConnected -> stringResource(R.string.control_center_bt_connected)
        snapshot.hasConnectPermission && snapshot.pairedDevices.isNotEmpty() ->
            stringResource(R.string.tech_info_bt_paired, snapshot.pairedDevices.size)
        else -> stringResource(R.string.tech_info_on)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF0E1729).copy(alpha = 0.88f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        modifier = modifier.testTag("control_center_bluetooth_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (snapshot.isEnabled) accentBt.copy(alpha = 0.22f)
                                else Color.White.copy(alpha = 0.08f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        BluetoothRuneIcon(
                            tint = if (snapshot.isEnabled) accentBt else TvTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = panelTitle,
                            color = TvTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        Text(
                            text = statusText,
                            color = if (snapshot.isEnabled) accentBt else TvTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (snapshot.isAvailable && !snapshot.isEnabled) {
                        HardwarePillButton(
                            icon = Icons.Default.Refresh,
                            label = stringResource(R.string.control_center_bt_enable),
                            accent = accentBt,
                            focusRequester = primaryFocusRequester,
                            testTag = "bt_enable_btn",
                            onFocused = { onInspectFocus(panelTitle, statusText) },
                            onClick = onToggleOrEnable
                        )
                    }
                    HardwarePillButton(
                        icon = Icons.Default.Settings,
                        label = stringResource(R.string.control_center_bt_settings),
                        accent = if (snapshot.isEnabled) accentBt else TvAccentBlue,
                        focusRequester = if (!snapshot.isAvailable || snapshot.isEnabled) primaryFocusRequester else FocusRequester(),
                        testTag = "bt_settings_btn",
                        onFocused = { onInspectFocus(panelTitle, statusText) },
                        onClick = onOpenBluetoothSettings
                    )
                }
            }

            when {
                !snapshot.isAvailable -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF121D32).copy(alpha = 0.75f))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.control_center_bt_unavailable),
                            color = TvTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                !snapshot.hasConnectPermission -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF121D32).copy(alpha = 0.75f))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.control_center_bt_perm_hint),
                            color = TvTextSecondary,
                            fontSize = 11.5.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        HardwarePillButton(
                            icon = Icons.Default.SettingsRemote,
                            label = stringResource(R.string.control_center_bt_grant_perm),
                            accent = accentBt,
                            testTag = "bt_grant_permission_btn",
                            onFocused = { onInspectFocus(panelTitle, statusText) },
                            onClick = onRequestPermission
                        )
                    }
                }
                snapshot.pairedDevices.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF121D32).copy(alpha = 0.75f))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.control_center_bt_no_paired),
                            color = TvTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                else -> {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(snapshot.pairedDevices, key = { it.address.ifEmpty { it.name } }) { device ->
                            val devIcon = when (device.kind) {
                                "audio" -> Icons.Default.VolumeUp
                                "remote" -> Icons.Default.SettingsRemote
                                else -> Icons.Default.Settings
                            }
                            TvFocusableCard(
                                onClick = onOpenBluetoothSettings,
                                scaleUpRatio = 1.04f,
                                shape = RoundedCornerShape(14.dp),
                                useDefaultBorder = false,
                                modifier = Modifier
                                    .width(168.dp)
                                    .heightIn(min = 78.dp)
                                    .testTag("bt_device_item_${device.name}")
                                    .onFocusChanged {
                                        if (it.isFocused) onInspectFocus(device.name, statusText)
                                    }
                            ) { isFocused ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 78.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isFocused) TvAccentGold
                                            else Color(0xFF16233B).copy(alpha = 0.85f)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(
                                                if (isFocused) Color.Black.copy(alpha = 0.15f)
                                                else accentBt.copy(alpha = 0.18f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = devIcon,
                                            contentDescription = null,
                                            tint = if (isFocused) Color.Black else accentBt,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = device.name,
                                            color = if (isFocused) Color.Black else TvTextPrimary,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = stringResource(R.string.control_center_bt_paired_list),
                                            color = if (isFocused) Color.Black.copy(alpha = 0.7f) else TvTextSecondary,
                                            fontSize = 10.sp,
                                            maxLines = 1
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = if (isFocused) Color.Black else TvTextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelIconChip(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    testTag: String,
    onFocused: () -> Unit,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        scaleUpRatio = 1.06f,
        shape = RoundedCornerShape(12.dp),
        useDefaultBorder = false,
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
            .onFocusChanged { if (it.isFocused) onFocused() }
    ) { isFocused ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isFocused) TvAccentGold
                    else Color(0xFF17243C).copy(alpha = 0.85f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isFocused) Color.Black else tint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun HardwarePillButton(
    icon: ImageVector,
    label: String,
    accent: Color,
    testTag: String,
    onFocused: () -> Unit,
    onClick: () -> Unit,
    focusRequester: FocusRequester = FocusRequester()
) {
    TvFocusableCard(
        onClick = onClick,
        focusRequester = focusRequester,
        scaleUpRatio = 1.04f,
        shape = RoundedCornerShape(12.dp),
        useDefaultBorder = false,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
            .onFocusChanged { if (it.isFocused) onFocused() }
    ) { isFocused ->
        val bg by animateColorAsState(
            targetValue = if (isFocused) TvAccentGold else accent.copy(alpha = 0.18f),
            animationSpec = tween(140),
            label = "hw_pill_bg"
        )
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(bg)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isFocused) Color.Black else accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                color = if (isFocused) Color.Black else TvTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
