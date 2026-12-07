package ps.salsa.tvlauncher.ui.common

import android.app.ActivityManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.os.SystemClock
import android.view.WindowManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary
import java.io.File
import java.net.Inet4Address
import java.util.Locale

@Immutable
internal data class SystemTechSnapshot(
    val deviceLabel: String = "",
    val manufacturerLabel: String = "",
    val androidVersion: String = "",
    val androidLabel: String = "",
    val buildLabel: String = "",
    val resolutionLabel: String = "",
    val networkType: NetworkType = NetworkType.DISCONNECTED,
    val ipAddress: String = "",
    val downloadLabel: String = "",
    val uploadLabel: String = "",
    val downloadNormalized: Float = 0.08f,
    val uploadNormalized: Float = 0.05f,
    val ramUsedGb: Float = 0f,
    val ramTotalGb: Float = 0f,
    val ramUsagePercent: Int = 0,
    val storageUsedGb: Float = 0f,
    val storageFreeGb: Float = 0f,
    val storageTotalGb: Float = 0f,
    val storageSystemGb: Float = 0f,
    val storageUsagePercent: Int = 0,
    val cpuCores: Int = 4,
    val cpuArchLabel: String = "",
    val cpuUsagePercent: Int = 0,
    val temperatureC: Int? = null,
    val thermalLevel: Int = 0, // 0 = Normal, 1 = Warm, 2 = Hot
    val uptimeMillis: Long = 0L,
    val bluetoothEnabled: Boolean = false,
    val bluetoothPairedCount: Int? = null,
    val powerSource: String = "ac", // "ac", "usb", "battery"
    val batteryPercent: Int = 100,
    val voltageVolts: Float? = null,
    val powerHealthy: Boolean = true
)

internal data class CpuProcSample(
    val total: Long,
    val idle: Long
)

internal data class TechTelemetryCursor(
    val lastRxBytes: Long = -1L,
    val lastTxBytes: Long = -1L,
    val lastCpuSample: CpuProcSample? = null
)

/**
 * Pure sizing rule requested by the user:
 * - Max card width is strictly 1/4 of the row width (when 1..4 cards are visible, each stays full 1/4 width).
 * - When 5+ cards are visible, cards shrink proportionally so ALL cards fit cleanly on ONE single horizontal row.
 */
internal fun computeTechInfoCardWidthDp(
    availableWidthDp: Float,
    visibleCount: Int,
    spacingDp: Float
): Float {
    if (visibleCount <= 0 || availableWidthDp <= 0f) return 0f
    return if (visibleCount <= 4) {
        ((availableWidthDp - spacingDp * 3f) / 4f).coerceAtLeast(80f)
    } else {
        ((availableWidthDp - spacingDp * (visibleCount - 1)) / visibleCount.toFloat()).coerceAtLeast(64f)
    }
}

internal fun formatUptimeDuration(elapsedMillis: Long): String {
    val totalSec = (elapsedMillis.coerceAtLeast(0L)) / 1_000L
    val days = totalSec / 86_400L
    val hours = (totalSec % 86_400L) / 3_600L
    val minutes = (totalSec % 3_600L) / 60L
    val seconds = totalSec % 60L
    return String.format(Locale.US, "%02dd %02dh %02dm %02ds", days, hours, minutes, seconds)
}

private fun readProcStatCpuSample(): CpuProcSample? {
    return try {
        val firstLine = File("/proc/stat").bufferedReader().use { it.readLine() } ?: return null
        if (!firstLine.startsWith("cpu ")) return null
        val parts = firstLine.trim().split(Regex("\\s+")).drop(1).mapNotNull { it.toLongOrNull() }
        if (parts.size < 4) return null
        val idle = parts[3] + (parts.getOrNull(4) ?: 0L)
        val total = parts.sum()
        CpuProcSample(total = total, idle = idle)
    } catch (_: Exception) {
        null
    }
}

private fun readCpuFreqUsageFallback(): Int {
    return try {
        val cur = File("/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq").readText().trim().toLongOrNull()
        val max = File("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq").readText().trim().toLongOrNull()
        if (cur != null && max != null && max > 0L) {
            ((cur * 100L) / max).toInt().coerceIn(5, 100)
        } else {
            18
        }
    } catch (_: Exception) {
        18
    }
}

private fun readThermalCelsius(batteryTempTenths: Int?): Int? {
    try {
        val thermalDir = File("/sys/class/thermal")
        val zones = thermalDir.listFiles { f -> f.name.startsWith("thermal_zone") }
        if (!zones.isNullOrEmpty()) {
            val candidates = zones.mapNotNull { zone ->
                try {
                    val raw = File(zone, "temp").readText().trim().toDoubleOrNull() ?: return@mapNotNull null
                    val celsius = when {
                        raw > 1_000.0 -> raw / 1_000.0
                        raw > 150.0 -> raw / 10.0
                        else -> raw
                    }
                    if (celsius in 15.0..110.0) celsius.toInt() else null
                } catch (_: Exception) {
                    null
                }
            }
            if (candidates.isNotEmpty()) {
                return candidates.maxOrNull()
            }
        }
    } catch (_: Exception) {}
    if (batteryTempTenths != null && batteryTempTenths > 0) {
        val c = batteryTempTenths / 10
        if (c in 10..105) return c
    }
    return null
}

private fun formatRateLabel(bytesPerSec: Long, fallbackKbps: Int): Pair<String, Float> {
    return when {
        bytesPerSec >= 1_048_576L -> {
            val mbps = (bytesPerSec * 8f) / 1_000_000f
            String.format(Locale.US, "%.1f Mbps", mbps) to (mbps / 100f).coerceIn(0.18f, 1f)
        }
        bytesPerSec >= 1_024L -> {
            val kbps = bytesPerSec / 1_024L
            String.format(Locale.US, "%d KB/s", kbps) to (kbps / 1_500f).coerceIn(0.10f, 0.70f)
        }
        fallbackKbps >= 1_000 -> {
            val mbps = fallbackKbps / 1_000
            "$mbps Mbps" to (mbps / 100f).coerceIn(0.12f, 0.85f)
        }
        else -> "0 KB/s" to 0.06f
    }
}

internal fun readSystemTechSnapshot(
    context: Context,
    previousRxBytes: Long,
    elapsedMs: Long
): Pair<SystemTechSnapshot, Long> {
    val (snap, nextCursor) = readFullSystemTechSnapshot(
        context = context,
        cursor = TechTelemetryCursor(lastRxBytes = previousRxBytes),
        elapsedMs = elapsedMs
    )
    return snap to nextCursor.lastRxBytes
}

internal fun readFullSystemTechSnapshot(
    context: Context,
    cursor: TechTelemetryCursor,
    elapsedMs: Long
): Pair<SystemTechSnapshot, TechTelemetryCursor> {
    // 1. Real Device & Display Info
    val manufacturer = Build.MANUFACTURER.orEmpty().trim()
        .replaceFirstChar { it.uppercase(Locale.US) }
    val model = Build.MODEL.orEmpty().trim()
    val cleanDevice = when {
        model.isBlank() -> manufacturer.ifBlank { "Android TV" }
        manufacturer.isBlank() -> model
        model.startsWith(manufacturer, ignoreCase = true) -> model
        else -> model
    }.take(24)
    val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
    val androidVersion = Build.VERSION.RELEASE.orEmpty().ifBlank { "${Build.VERSION.SDK_INT}" }
    val androidLabel = "Android $androidVersion • ${cores}C"
    val buildLabel = Build.ID.orEmpty().ifBlank { Build.DISPLAY.orEmpty() }.take(16)

    val dm = context.resources.displayMetrics
    val refreshHz = try {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        @Suppress("DEPRECATION")
        val rate = wm?.defaultDisplay?.refreshRate ?: 60f
        rate.toInt().coerceIn(24, 240)
    } catch (_: Exception) {
        60
    }
    val wPx = maxOf(dm.widthPixels, dm.heightPixels)
    val hPx = minOf(dm.widthPixels, dm.heightPixels)
    val resolutionLabel = "${wPx}×${hPx} @ ${refreshHz}Hz"

    // 2. Real Network & Live Throughput Info
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val activeNet = cm?.activeNetwork
    val caps = cm?.getNetworkCapabilities(activeNet)
    val netType = resolveActiveNetworkType(cm)

    val ipAddr = try {
        val linkProps = cm?.getLinkProperties(activeNet)
        linkProps?.linkAddresses
            ?.mapNotNull { it.address }
            ?.firstOrNull { it is Inet4Address && !it.isLoopbackAddress }
            ?.hostAddress
            .orEmpty()
    } catch (_: Exception) {
        ""
    }

    val currentRxBytes = try { TrafficStats.getTotalRxBytes() } catch (_: Exception) { TrafficStats.UNSUPPORTED.toLong() }
    val currentTxBytes = try { TrafficStats.getTotalTxBytes() } catch (_: Exception) { TrafficStats.UNSUPPORTED.toLong() }
    val downBps = if (netType != NetworkType.DISCONNECTED && currentRxBytes > 0L && cursor.lastRxBytes > 0L && elapsedMs > 0L && currentRxBytes >= cursor.lastRxBytes) {
        ((currentRxBytes - cursor.lastRxBytes) * 1000L) / elapsedMs
    } else 0L
    val upBps = if (netType != NetworkType.DISCONNECTED && currentTxBytes > 0L && cursor.lastTxBytes > 0L && elapsedMs > 0L && currentTxBytes >= cursor.lastTxBytes) {
        ((currentTxBytes - cursor.lastTxBytes) * 1000L) / elapsedMs
    } else 0L

    val (dlLabel, dlNorm) = if (netType == NetworkType.DISCONNECTED) {
        "0 KB/s" to 0.04f
    } else {
        formatRateLabel(downBps, caps?.linkDownstreamBandwidthKbps ?: 0)
    }
    val (ulLabel, ulNorm) = if (netType == NetworkType.DISCONNECTED) {
        "0 KB/s" to 0.04f
    } else {
        formatRateLabel(upBps, caps?.linkUpstreamBandwidthKbps ?: 0)
    }

    // 3. Real Memory (RAM) Info
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    var ramUsedGb = 0f
    var ramTotalGb = 0f
    var ramPct = 0
    if (am != null) {
        try {
            am.getMemoryInfo(memInfo)
            val totalBytes = memInfo.totalMem.coerceAtLeast(1L)
            val usedBytes = (totalBytes - memInfo.availMem).coerceAtLeast(0L)
            ramTotalGb = totalBytes / 1_073_741_824f
            ramUsedGb = usedBytes / 1_073_741_824f
            ramPct = ((usedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
        } catch (_: Exception) {}
    }

    // 4. Real Storage Info
    var storageFreeGb = 0f
    var storageTotalGb = 0f
    var storageUsedGb = 0f
    var storageSystemGb = 0f
    var storagePct = 0
    try {
        val dataStat = StatFs(Environment.getDataDirectory().path)
        val totalBytes = dataStat.totalBytes.coerceAtLeast(1L)
        val freeBytes = dataStat.availableBytes.coerceIn(0L, totalBytes)
        val usedBytes = (totalBytes - freeBytes).coerceAtLeast(0L)
        storageTotalGb = totalBytes / 1_073_741_824f
        storageFreeGb = freeBytes / 1_073_741_824f
        storageUsedGb = usedBytes / 1_073_741_824f
        storagePct = ((usedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
        try {
            val rootStat = StatFs(Environment.getRootDirectory().path)
            val rootUsed = (rootStat.totalBytes - rootStat.availableBytes).coerceAtLeast(0L)
            storageSystemGb = (rootUsed / 1_073_741_824f).coerceIn(0f, storageUsedGb * 0.55f)
        } catch (_: Exception) {
            storageSystemGb = storageUsedGb * 0.22f
        }
    } catch (_: Exception) {}

    // 5. Real CPU Info
    val primaryAbi = Build.SUPPORTED_ABIS?.firstOrNull().orEmpty()
    val cpuArchLabel = when {
        primaryAbi.contains("arm64", ignoreCase = true) -> "ARM64"
        primaryAbi.contains("armeabi", ignoreCase = true) -> "ARMv7"
        primaryAbi.contains("x86_64", ignoreCase = true) -> "x86_64"
        primaryAbi.contains("x86", ignoreCase = true) -> "x86"
        else -> Build.HARDWARE.orEmpty().uppercase(Locale.US).take(10).ifBlank { "ARM" }
    }
    val newCpuSample = readProcStatCpuSample()
    val cpuUsagePct = if (newCpuSample != null && cursor.lastCpuSample != null) {
        val deltaTotal = (newCpuSample.total - cursor.lastCpuSample.total).coerceAtLeast(0L)
        val deltaIdle = (newCpuSample.idle - cursor.lastCpuSample.idle).coerceAtLeast(0L)
        if (deltaTotal > 0L) {
            (((deltaTotal - deltaIdle) * 100L) / deltaTotal).toInt().coerceIn(1, 100)
        } else {
            readCpuFreqUsageFallback()
        }
    } else {
        readCpuFreqUsageFallback()
    }

    // 6. Real Power & Battery Sticky Broadcast
    val batteryIntent = try {
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    } catch (_: Exception) {
        null
    }
    val plugged = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
    val battLevel = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val battScale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val battPct = if (battLevel >= 0 && battScale > 0) ((battLevel * 100) / battScale).coerceIn(0, 100) else 100
    val voltageMv = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
    val voltageV = if (voltageMv > 100) voltageMv / 1000f else null
    val battTempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)?.takeIf { it > 0 }
    val battHealth = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
        ?: BatteryManager.BATTERY_HEALTH_GOOD
    val powerSource = when {
        plugged == BatteryManager.BATTERY_PLUGGED_AC -> "ac"
        plugged == BatteryManager.BATTERY_PLUGGED_USB -> "usb"
        plugged <= 0 && battLevel in 0..99 -> "battery"
        else -> "ac"
    }
    val powerHealthy = battHealth == BatteryManager.BATTERY_HEALTH_GOOD || battHealth == BatteryManager.BATTERY_HEALTH_UNKNOWN

    // 7. Real Temperature & Thermal Status
    val tempC = readThermalCelsius(battTempTenths)
    val pmThermal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.currentThermalStatus ?: PowerManager.THERMAL_STATUS_NONE
        } catch (_: Exception) {
            0
        }
    } else 0
    val thermalLevel = when {
        (tempC != null && tempC >= 75) || pmThermal >= PowerManager.THERMAL_STATUS_SEVERE -> 2
        (tempC != null && tempC >= 60) || pmThermal >= PowerManager.THERMAL_STATUS_MODERATE -> 1
        else -> 0
    }

    // 8. Real Uptime
    val uptimeMs = SystemClock.elapsedRealtime()

    // 9. Safe Bluetooth Status (never crashes or prompts runtime permissions on Android 12+)
    var btEnabled = false
    var btPaired: Int? = null
    try {
        val btMgr = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = btMgr?.adapter
        btEnabled = adapter?.isEnabled == true
        if (btEnabled) {
            btPaired = try {
                adapter?.bondedDevices?.size
            } catch (_: SecurityException) {
                null
            }
        }
    } catch (_: Exception) {}

    return SystemTechSnapshot(
        deviceLabel = cleanDevice,
        manufacturerLabel = manufacturer.ifBlank { "Android" },
        androidVersion = androidVersion,
        androidLabel = androidLabel,
        buildLabel = buildLabel,
        resolutionLabel = resolutionLabel,
        networkType = netType,
        ipAddress = ipAddr,
        downloadLabel = dlLabel,
        uploadLabel = ulLabel,
        downloadNormalized = dlNorm,
        uploadNormalized = ulNorm,
        ramUsedGb = ramUsedGb,
        ramTotalGb = ramTotalGb,
        ramUsagePercent = ramPct,
        storageUsedGb = storageUsedGb,
        storageFreeGb = storageFreeGb,
        storageTotalGb = storageTotalGb,
        storageSystemGb = storageSystemGb,
        storageUsagePercent = storagePct,
        cpuCores = cores,
        cpuArchLabel = cpuArchLabel,
        cpuUsagePercent = cpuUsagePct,
        temperatureC = tempC,
        thermalLevel = thermalLevel,
        uptimeMillis = uptimeMs,
        bluetoothEnabled = btEnabled,
        bluetoothPairedCount = btPaired,
        powerSource = powerSource,
        batteryPercent = battPct,
        voltageVolts = voltageV,
        powerHealthy = powerHealthy
    ) to TechTelemetryCursor(
        lastRxBytes = currentRxBytes,
        lastTxBytes = currentTxBytes,
        lastCpuSample = newCpuSample
    )
}

@Volatile
private var lastCachedTechSnapshot: SystemTechSnapshot? = null

private val DYNAMIC_COMPACT_TECH_SECTIONS = listOf(
    "network", "ram", "storage", "cpu", "temperature", "power", "bluetooth", "uptime"
)

/**
 * Single-row frosted glass Device Info Dashboard positioned directly below the Top Bar.
 * - Non-focusable (TV D-Pad cursor never enters these cards).
 * - Displays ONLY user-selected sections in canonical order on ONE single horizontal row.
 * - Max width per card is 1/4 of row width (1..4 cards stay full 1/4 width; 5+ cards scale down to fit full row).
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SystemTechInfoStrip(
    visibleSections: List<String> = LauncherPreferences.DEFAULT_TECH_INFO_SECTIONS,
    glassOpacity: Int = 75,
    accentColor: Color = TvAccentGold,
    modifier: Modifier = Modifier
) {
    val activeSections = remember(visibleSections) {
        LauncherPreferences.ALL_TECH_INFO_SECTION_IDS.filter { it in visibleSections }
    }
    if (activeSections.isEmpty()) return

    val context = LocalContext.current
    var snapshot by remember { mutableStateOf(lastCachedTechSnapshot) }
    var netDownHistory by remember { mutableStateOf(listOf(0.14f, 0.22f, 0.18f, 0.30f, 0.25f, 0.42f, 0.31f, 0.26f, 0.35f, 0.28f)) }
    var netUpHistory by remember { mutableStateOf(listOf(0.08f, 0.12f, 0.10f, 0.16f, 0.14f, 0.20f, 0.15f, 0.12f, 0.18f, 0.14f)) }
    var cpuHistory by remember { mutableStateOf(listOf(0.24f, 0.28f, 0.22f, 0.35f, 0.30f, 0.26f, 0.32f, 0.29f, 0.34f, 0.27f)) }

    LaunchedEffect(context) {
        var cursor = TechTelemetryCursor()
        var lastTimestamp = System.currentTimeMillis()
        while (true) {
            val now = System.currentTimeMillis()
            val elapsed = (now - lastTimestamp).coerceAtLeast(1L)
            val (nextSnapshot, nextCursor) = withContext(Dispatchers.IO) {
                readFullSystemTechSnapshot(context, cursor, elapsed)
            }
            lastCachedTechSnapshot = nextSnapshot
            snapshot = nextSnapshot
            cursor = nextCursor
            lastTimestamp = now
            netDownHistory = (netDownHistory.drop(1) + nextSnapshot.downloadNormalized.coerceIn(0.05f, 1f))
            netUpHistory = (netUpHistory.drop(1) + nextSnapshot.uploadNormalized.coerceIn(0.04f, 0.9f))
            cpuHistory = (cpuHistory.drop(1) + (nextSnapshot.cpuUsagePercent / 100f).coerceIn(0.06f, 1f))
            delay(2_000L)
        }
    }

    val data = snapshot ?: return
    val glassAlpha = (glassOpacity / 100f).coerceIn(0.38f, 0.90f) * 0.70f

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag("system_tech_info_strip")
            .focusProperties { canFocus = false }
    ) {
        val count = activeSections.size
        val spacing = when {
            count <= 4 -> 12.dp
            count <= 6 -> 9.dp
            else -> 6.dp
        }
        val cardWidthDp = computeTechInfoCardWidthDp(
            availableWidthDp = maxWidth.value,
            visibleCount = count,
            spacingDp = spacing.value
        ).dp
        val densityScale = if (count <= 4) {
            1f
        } else {
            (4f / count.toFloat()).coerceIn(0.56f, 0.88f)
        }
        val cardHeight = (146f * (0.76f + 0.24f * densityScale)).coerceIn(114f, 148f).dp

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .focusProperties { canFocus = false },
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            activeSections.forEach { sectionId ->
                GlassTechCard(
                    width = cardWidthDp,
                    height = cardHeight,
                    glassAlpha = glassAlpha,
                    densityScale = densityScale,
                    modifier = Modifier.testTag("tech_info_card_$sectionId")
                ) {
                    when (sectionId) {
                        "device" -> DeviceInfoCardContent(data = data, scale = densityScale)
                        "network" -> NetworkInfoCardContent(
                            data = data,
                            downHistory = netDownHistory,
                            upHistory = netUpHistory,
                            scale = densityScale
                        )
                        "ram" -> MemoryRamCardContent(data = data, scale = densityScale)
                        "storage" -> StorageInfoCardContent(data = data, scale = densityScale)
                        "cpu" -> CpuInfoCardContent(data = data, cpuHistory = cpuHistory, scale = densityScale)
                        "temperature" -> TemperatureInfoCardContent(data = data, scale = densityScale)
                        "uptime" -> UptimeInfoCardContent(data = data, scale = densityScale)
                        "bluetooth" -> BluetoothInfoCardContent(data = data, scale = densityScale)
                        "power" -> PowerStatusCardContent(data = data, scale = densityScale)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun GlassTechCard(
    width: Dp,
    height: Dp,
    glassAlpha: Float,
    densityScale: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val cornerRadius = (16f * (0.80f + 0.20f * densityScale)).dp
    val shape = RoundedCornerShape(cornerRadius)
    val padH = (14f * (0.68f + 0.32f * densityScale)).dp
    val padV = (11f * (0.72f + 0.28f * densityScale)).dp

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .focusProperties { canFocus = false }
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF28344B).copy(alpha = glassAlpha),
                        Color(0xFF151C2E).copy(alpha = (glassAlpha * 0.96f).coerceAtMost(0.88f))
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.36f),
                        Color.White.copy(alpha = 0.14f)
                    )
                ),
                shape = shape
            )
            .padding(horizontal = padH, vertical = padV)
    ) {
        content()
    }
}

@Composable
private fun CardHeaderRow(
    title: String,
    scale: Float,
    trailing: (@Composable () -> Unit)? = null
) {
    val titleSp = (14.5f * (0.72f + 0.28f * scale)).coerceIn(10.5f, 15f).sp
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = TvTextPrimary.copy(alpha = 0.94f),
            fontSize = titleSp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            Spacer(modifier = Modifier.width(4.dp))
            trailing()
        }
    }
}

@Composable
private fun DeviceInfoCardContent(data: SystemTechSnapshot, scale: Float) {
    val headlineSp = (15.5f * (0.68f + 0.32f * scale)).coerceIn(10.5f, 16f).sp
    val bodySp = (10.5f * (0.74f + 0.26f * scale)).coerceIn(8f, 11f).sp
    val iconSize = (18f * (0.75f + 0.25f * scale)).dp

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        CardHeaderRow(
            title = stringResource(R.string.tech_info_section_device),
            scale = scale,
            trailing = {
                Icon(
                    imageVector = Icons.Default.Devices,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.70f),
                    modifier = Modifier.size(iconSize)
                )
            }
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = data.deviceLabel,
                color = Color.White,
                fontSize = headlineSp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
            TechSpecLine("${stringResource(R.string.tech_info_manufacturer)}: ${data.manufacturerLabel}", bodySp)
            TechSpecLine("${stringResource(R.string.tech_info_android_version)}: ${data.androidVersion}", bodySp)
            TechSpecLine("${stringResource(R.string.tech_info_build)}: ${data.buildLabel}", bodySp)
            TechSpecLine("${stringResource(R.string.tech_info_resolution)}: ${data.resolutionLabel}", bodySp)
        }
    }
}

@Composable
private fun NetworkInfoCardContent(
    data: SystemTechSnapshot,
    downHistory: List<Float>,
    upHistory: List<Float>,
    scale: Float
) {
    val statusSp = (12f * (0.72f + 0.28f * scale)).coerceIn(9f, 12.5f).sp
    val bodySp = (10.2f * (0.74f + 0.26f * scale)).coerceIn(8f, 10.5f).sp
    val iconSize = (18f * (0.75f + 0.25f * scale)).dp

    val isOnline = data.networkType == NetworkType.WIFI ||
        data.networkType == NetworkType.ETHERNET ||
        data.networkType == NetworkType.CELLULAR
    val statusColor = when (data.networkType) {
        NetworkType.WIFI, NetworkType.ETHERNET, NetworkType.CELLULAR -> Color(0xFF34D399)
        NetworkType.WIFI_NO_INTERNET -> Color(0xFFF59E0B)
        NetworkType.DISCONNECTED -> Color(0xFFEF4444)
    }
    val netIcon = when (data.networkType) {
        NetworkType.ETHERNET -> Icons.Default.SettingsEthernet
        NetworkType.WIFI -> Icons.Default.Wifi
        NetworkType.CELLULAR -> Icons.Default.SignalCellularAlt
        NetworkType.WIFI_NO_INTERNET, NetworkType.DISCONNECTED -> Icons.Default.WifiOff
    }
    val connectedWord = stringResource(R.string.tech_info_connected)
    val offlineWord = stringResource(R.string.tech_info_offline)
    val statusLabel = when (data.networkType) {
        NetworkType.WIFI -> "Wi-Fi - $connectedWord"
        NetworkType.ETHERNET -> "LAN - $connectedWord"
        NetworkType.CELLULAR -> "4G / 5G - $connectedWord"
        NetworkType.WIFI_NO_INTERNET -> "Wi-Fi - $offlineWord"
        NetworkType.DISCONNECTED -> offlineWord
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        CardHeaderRow(
            title = stringResource(R.string.tech_info_section_network),
            scale = scale,
            trailing = {
                Icon(
                    imageVector = netIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(iconSize)
                )
            }
        )

        Text(
            text = statusLabel,
            color = statusColor,
            fontSize = statusSp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Column(verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
            if (data.ipAddress.isNotBlank()) {
                TechSpecLine("IP: ${data.ipAddress}", bodySp, forceLtr = true)
            }
            TechSpecLine(
                text = if (isOnline) "D: ${data.downloadLabel} / U: ${data.uploadLabel}" else offlineWord,
                fontSize = bodySp,
                forceLtr = isOnline
            )
        }

        // Live Dual-Line Sparkline Graph matching the reference screenshot
        DualSparklineCanvas(
            primary = downHistory,
            secondary = upHistory,
            primaryColor = Color(0xFF34D399),
            secondaryColor = Color(0xFFC084FC),
            modifier = Modifier
                .fillMaxWidth()
                .height((22f * (0.75f + 0.25f * scale)).dp)
        )
    }
}

@Composable
private fun MemoryRamCardContent(data: SystemTechSnapshot, scale: Float) {
    val ringSize = (72f * (0.70f + 0.30f * scale)).coerceIn(50f, 74f).dp
    val strokeDp = (7.5f * (0.75f + 0.25f * scale)).dp
    val pctSp = (18f * (0.68f + 0.32f * scale)).coerceIn(11.5f, 19f).sp
    val usedTagSp = (8.5f * (0.75f + 0.25f * scale)).coerceIn(6.5f, 9f).sp
    val footerSp = (10.5f * (0.74f + 0.26f * scale)).coerceIn(8f, 11f).sp

    val sweepColors = when {
        data.ramUsagePercent >= 85 -> listOf(Color(0xFFF59E0B), Color(0xFFEF4444))
        data.ramUsagePercent >= 70 -> listOf(Color(0xFF38BDF8), Color(0xFFF59E0B))
        else -> listOf(Color(0xFF38BDF8), Color(0xFF34D399))
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CardHeaderRow(
            title = stringResource(R.string.tech_info_section_ram),
            scale = scale
        )

        Box(
            modifier = Modifier.size(ringSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = strokeDp.toPx()
                val inset = strokePx / 2f
                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                drawArc(
                    color = Color.White.copy(alpha = 0.16f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                val sweep = (data.ramUsagePercent.coerceIn(0, 100) / 100f) * 360f
                if (sweep > 0f) {
                    drawArc(
                        brush = Brush.sweepGradient(sweepColors),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "${data.ramUsagePercent}%",
                        color = Color.White,
                        fontSize = pctSp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
                Text(
                    text = stringResource(R.string.tech_info_used),
                    color = TvTextSecondary,
                    fontSize = usedTagSp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = String.format(Locale.US, "%.1f GB / %.1f GB", data.ramUsedGb, data.ramTotalGb),
                color = TvTextPrimary.copy(alpha = 0.88f),
                fontSize = footerSp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
    }
}

@Composable
private fun StorageInfoCardContent(data: SystemTechSnapshot, scale: Float) {
    val statSp = (10.5f * (0.74f + 0.26f * scale)).coerceIn(8f, 11f).sp
    val legendSp = (9.5f * (0.74f + 0.26f * scale)).coerceIn(7.5f, 10f).sp
    val barHeight = (13f * (0.75f + 0.25f * scale)).dp

    val total = data.storageTotalGb.coerceAtLeast(0.1f)
    val usedFrac = (data.storageUsedGb / total).coerceIn(0f, 1f)
    val sysFrac = (data.storageSystemGb / total).coerceIn(0f, usedFrac * 0.45f)
    val appsFrac = ((usedFrac - sysFrac) * 0.65f).coerceAtLeast(0f)
    val mediaFrac = (usedFrac - sysFrac - appsFrac).coerceAtLeast(0f)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        CardHeaderRow(
            title = stringResource(R.string.tech_info_section_storage),
            scale = scale
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = String.format(
                        Locale.US,
                        "%.1f / %.0f GB %s",
                        data.storageUsedGb,
                        data.storageTotalGb,
                        stringResource(R.string.tech_info_used_lower)
                    ),
                    color = TvTextPrimary.copy(alpha = 0.90f),
                    fontSize = statSp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = "${data.storageUsagePercent}%",
                    color = Color.White,
                    fontSize = statSp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        // Segmented Multi-Color Storage Capsule matching the reference screenshot
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .clip(RoundedCornerShape(50))
        ) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = Color.White.copy(alpha = 0.24f),
                cornerRadius = CornerRadius(h / 2f, h / 2f)
            )
            var cursorX = 0f
            val segments = listOf(
                appsFrac to Color(0xFF38BDF8),
                mediaFrac to Color(0xFF34D399),
                sysFrac to Color(0xFFA855F7)
            )
            for ((frac, color) in segments) {
                val segW = (w * frac).coerceAtLeast(0f)
                if (segW > 0.5f) {
                    drawRect(
                        color = color,
                        topLeft = Offset(cursorX, 0f),
                        size = Size(segW, h)
                    )
                    cursorX += segW
                }
            }
        }

        // Compact Legend Dots Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy((8f * scale).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StorageLegendDot(color = Color(0xFF38BDF8), label = stringResource(R.string.tech_info_apps), fontSize = legendSp)
            StorageLegendDot(color = Color(0xFFA855F7), label = stringResource(R.string.tech_info_system), fontSize = legendSp)
            StorageLegendDot(color = Color.White.copy(alpha = 0.45f), label = stringResource(R.string.tech_info_free), fontSize = legendSp)
        }
    }
}

@Composable
private fun StorageLegendDot(
    color: Color,
    label: String,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text = label,
            color = TvTextSecondary,
            fontSize = fontSize,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CpuInfoCardContent(
    data: SystemTechSnapshot,
    cpuHistory: List<Float>,
    scale: Float
) {
    val archSp = (11.5f * (0.72f + 0.28f * scale)).coerceIn(8.5f, 12f).sp
    val usageSp = (12.5f * (0.72f + 0.28f * scale)).coerceIn(9f, 13f).sp

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        CardHeaderRow(
            title = stringResource(R.string.tech_info_section_cpu),
            scale = scale
        )

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = "${data.cpuCores}x ${data.cpuArchLabel}",
                    color = TvTextPrimary,
                    fontSize = archSp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "${data.cpuUsagePercent}% ${stringResource(R.string.tech_info_usage)}",
                color = Color(0xFF38BDF8),
                fontSize = usageSp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        DualSparklineCanvas(
            primary = cpuHistory,
            secondary = emptyList(),
            primaryColor = Color(0xFF38BDF8),
            secondaryColor = Color.Transparent,
            fillUnderPrimary = true,
            modifier = Modifier
                .fillMaxWidth()
                .height((28f * (0.75f + 0.25f * scale)).dp)
        )
    }
}

@Composable
private fun TemperatureInfoCardContent(data: SystemTechSnapshot, scale: Float) {
    val tempSp = (21f * (0.66f + 0.34f * scale)).coerceIn(13f, 22f).sp
    val statusSp = (11f * (0.75f + 0.25f * scale)).coerceIn(8.5f, 11.5f).sp
    val thermoHeight = (46f * (0.72f + 0.28f * scale)).dp
    val thermoWidth = (20f * (0.72f + 0.28f * scale)).dp

    val statusColor = when (data.thermalLevel) {
        2 -> Color(0xFFEF4444)
        1 -> Color(0xFFF59E0B)
        else -> Color(0xFF34D399)
    }
    val statusText = when (data.thermalLevel) {
        2 -> stringResource(R.string.tech_info_status_hot)
        1 -> stringResource(R.string.tech_info_status_warm)
        else -> stringResource(R.string.tech_info_status_normal)
    }
    val fillFrac = when {
        data.temperatureC != null -> ((data.temperatureC - 20f) / 70f).coerceIn(0.22f, 0.95f)
        data.thermalLevel == 2 -> 0.88f
        data.thermalLevel == 1 -> 0.62f
        else -> 0.38f
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        CardHeaderRow(
            title = stringResource(R.string.tech_info_section_temperature),
            scale = scale
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((10f * scale).dp)
        ) {
            // Custom Canvas Thermometer matching reference screenshot
            Canvas(modifier = Modifier.size(width = thermoWidth, height = thermoHeight)) {
                val bulbRadius = size.width * 0.42f
                val stemWidth = size.width * 0.36f
                val centerX = size.width / 2f
                val bulbCenterY = size.height - bulbRadius
                val stemTop = 2f
                val stemBottom = bulbCenterY

                // Outer silhouette
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.26f),
                    topLeft = Offset(centerX - stemWidth / 2f, stemTop),
                    size = Size(stemWidth, stemBottom - stemTop),
                    cornerRadius = CornerRadius(stemWidth / 2f, stemWidth / 2f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.26f),
                    radius = bulbRadius,
                    center = Offset(centerX, bulbCenterY)
                )
                // Mercury level
                val mercuryHeight = (stemBottom - stemTop - 4f) * fillFrac
                val mercuryW = stemWidth * 0.56f
                drawRoundRect(
                    color = statusColor,
                    topLeft = Offset(centerX - mercuryW / 2f, stemBottom - mercuryHeight),
                    size = Size(mercuryW, mercuryHeight),
                    cornerRadius = CornerRadius(mercuryW / 2f, mercuryW / 2f)
                )
                drawCircle(
                    color = statusColor,
                    radius = bulbRadius * 0.68f,
                    center = Offset(centerX, bulbCenterY)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = data.temperatureC?.let { "$it °C" } ?: statusText,
                        color = Color.White,
                        fontSize = if (data.temperatureC != null) tempSp else (tempSp.value * 0.72f).sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
                Text(
                    text = statusText,
                    color = statusColor,
                    fontSize = statusSp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun UptimeInfoCardContent(data: SystemTechSnapshot, scale: Float) {
    val uptimeSp = (14.5f * (0.68f + 0.32f * scale)).coerceIn(9.5f, 15.5f).sp
    val iconSize = (18f * (0.75f + 0.25f * scale)).dp

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        CardHeaderRow(
            title = stringResource(R.string.tech_info_section_uptime),
            scale = scale,
            trailing = {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(iconSize)
                )
            }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = formatUptimeDuration(data.uptimeMillis),
                    color = Color.White,
                    fontSize = uptimeSp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }
    }
}

@Composable
private fun BluetoothInfoCardContent(data: SystemTechSnapshot, scale: Float) {
    val statusSp = (16f * (0.70f + 0.30f * scale)).coerceIn(11f, 17f).sp
    val subSp = (10.5f * (0.75f + 0.25f * scale)).coerceIn(8f, 11f).sp
    val iconSize = (18f * (0.75f + 0.25f * scale)).dp
    val btTint = if (data.bluetoothEnabled) Color(0xFF60A5FA) else Color.White.copy(alpha = 0.45f)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        CardHeaderRow(
            title = stringResource(R.string.tech_info_section_bluetooth),
            scale = scale,
            trailing = {
                // Crisp Bluetooth Rune Vector drawn via Canvas
                Canvas(modifier = Modifier.size(iconSize)) {
                    val cx = size.width * 0.5f
                    val top = size.height * 0.12f
                    val mid = size.height * 0.50f
                    val bot = size.height * 0.88f
                    val right = size.width * 0.80f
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
                        color = btTint,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        )

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = if (data.bluetoothEnabled) stringResource(R.string.tech_info_on) else stringResource(R.string.tech_info_off),
                color = if (data.bluetoothEnabled) Color.White else TvTextSecondary,
                fontSize = statusSp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            val detail = when {
                !data.bluetoothEnabled -> stringResource(R.string.tech_info_off)
                data.bluetoothPairedCount != null -> stringResource(R.string.tech_info_bt_paired, data.bluetoothPairedCount)
                else -> stringResource(R.string.tech_info_bt_ready)
            }
            Text(
                text = detail,
                color = TvTextSecondary,
                fontSize = subSp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun PowerStatusCardContent(data: SystemTechSnapshot, scale: Float) {
    val mainSp = (13.5f * (0.70f + 0.30f * scale)).coerceIn(9.5f, 14f).sp
    val subSp = (10.5f * (0.75f + 0.25f * scale)).coerceIn(8f, 11f).sp
    val plugSize = (32f * (0.72f + 0.28f * scale)).dp

    val mainLabel = when (data.powerSource) {
        "usb" -> stringResource(R.string.tech_info_power_usb)
        "battery" -> "${stringResource(R.string.tech_info_power_battery)} ${data.batteryPercent}%"
        else -> stringResource(R.string.tech_info_power_ac)
    }
    val healthText = if (data.powerHealthy) stringResource(R.string.tech_info_status_normal) else stringResource(R.string.tech_info_status_warm)
    val subLabel = if (data.voltageVolts != null) {
        String.format(Locale.US, "%.1fV / %s", data.voltageVolts, healthText)
    } else {
        "5V / $healthText"
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        CardHeaderRow(
            title = stringResource(R.string.tech_info_section_power),
            scale = scale
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((10f * scale).dp)
        ) {
            // Custom AC Power Plug Vector matching the reference screenshot
            Canvas(modifier = Modifier.size(plugSize)) {
                val w = size.width
                val h = size.height
                val tint = Color.White.copy(alpha = 0.72f)
                // Two top prongs
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.28f, h * 0.08f),
                    size = Size(w * 0.13f, h * 0.28f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.59f, h * 0.08f),
                    size = Size(w * 0.13f, h * 0.28f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                // Plug body
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.16f, h * 0.34f),
                    size = Size(w * 0.68f, h * 0.34f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                )
                // Cord tail
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.43f, h * 0.66f),
                    size = Size(w * 0.14f, h * 0.26f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mainLabel,
                    color = Color.White,
                    fontSize = mainSp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subLabel,
                    color = TvTextSecondary,
                    fontSize = subSp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun DualSparklineCanvas(
    primary: List<Float>,
    secondary: List<Float>,
    primaryColor: Color,
    secondaryColor: Color,
    fillUnderPrimary: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (primary.size < 2) return@Canvas
        val w = size.width
        val h = size.height
        val padY = 2.dp.toPx()

        fun buildLinePath(values: List<Float>): Path {
            val stepX = w / (values.size - 1).coerceAtLeast(1)
            return Path().apply {
                values.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = h - padY - (v.coerceIn(0f, 1f) * (h - padY * 2f))
                    if (idx == 0) moveTo(x, y) else lineTo(x, y)
                }
            }
        }

        val primaryPath = buildLinePath(primary)
        if (fillUnderPrimary) {
            val fillPath = Path().apply {
                addPath(primaryPath)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    listOf(primaryColor.copy(alpha = 0.30f), Color.Transparent)
                )
            )
        }
        drawPath(
            path = primaryPath,
            color = primaryColor,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        if (secondary.size >= 2) {
            val secondaryPath = buildLinePath(secondary)
            drawPath(
                path = secondaryPath,
                color = secondaryColor,
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
private fun TechSpecLine(
    text: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    forceLtr: Boolean = false
) {
    if (forceLtr) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = text,
                color = TvTextPrimary.copy(alpha = 0.80f),
                fontSize = fontSize,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    } else {
        Text(
            text = text,
            color = TvTextPrimary.copy(alpha = 0.80f),
            fontSize = fontSize,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Compact inline telemetry summary shown in the Top Bar when the clock shrinks on scroll (`isScrolled == true`)
 * and `showTechInfoBar` is enabled.
 * - Excludes static unchanged properties such as device name (`"device"`).
 * - Displays up to 3 or 4 essential dynamic metrics depending on available top-bar width so texts never collide.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CompactTechInfoTopBarSummary(
    visibleSections: List<String>,
    maxItems: Int = 3,
    glassOpacity: Int = 75,
    modifier: Modifier = Modifier
) {
    val dynamicSections = remember(visibleSections, maxItems) {
        val filtered = DYNAMIC_COMPACT_TECH_SECTIONS.filter { it in visibleSections }
        val effective = if (filtered.isNotEmpty()) filtered else listOf("network", "ram", "storage", "cpu")
        effective.take(maxItems.coerceIn(1, 4))
    }
    if (dynamicSections.isEmpty()) return

    val context = LocalContext.current
    var snapshot by remember { mutableStateOf(lastCachedTechSnapshot) }

    LaunchedEffect(context) {
        var cursor = TechTelemetryCursor()
        var lastTimestamp = System.currentTimeMillis()
        while (true) {
            val now = System.currentTimeMillis()
            val elapsed = (now - lastTimestamp).coerceAtLeast(1L)
            val (nextSnapshot, nextCursor) = withContext(Dispatchers.IO) {
                readFullSystemTechSnapshot(context, cursor, elapsed)
            }
            lastCachedTechSnapshot = nextSnapshot
            snapshot = nextSnapshot
            cursor = nextCursor
            lastTimestamp = now
            delay(2_000L)
        }
    }

    val data = snapshot ?: return
    val showDetailedValues = dynamicSections.size <= 3
    val pillBgAlpha = ((glassOpacity / 100f).coerceIn(0.40f, 0.90f) * 0.72f).coerceIn(0.35f, 0.78f)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier
                .testTag("compact_tech_info_top_summary")
                .focusProperties { canFocus = false },
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            dynamicSections.forEach { sectionId ->
                when (sectionId) {
                    "network" -> {
                        val isConnected = data.networkType == NetworkType.WIFI ||
                            data.networkType == NetworkType.ETHERNET ||
                            data.networkType == NetworkType.CELLULAR
                        val netIcon = when (data.networkType) {
                            NetworkType.ETHERNET -> Icons.Default.SettingsEthernet
                            NetworkType.WIFI -> Icons.Default.Wifi
                            NetworkType.CELLULAR -> Icons.Default.SignalCellularAlt
                            else -> Icons.Default.WifiOff
                        }
                        val netDotColor = if (isConnected) Color(0xFF34D399) else Color(0xFFF87171)
                        val netTypeShort = when (data.networkType) {
                            NetworkType.ETHERNET -> "LAN"
                            NetworkType.WIFI -> "Wi-Fi"
                            NetworkType.CELLULAR -> "4G/5G"
                            else -> "Offline"
                        }
                        val netLabel = when {
                            !isConnected -> "Offline"
                            data.downloadLabel.isNotBlank() && data.downloadLabel != "0 KB/s" -> "↓ ${data.downloadLabel}"
                            else -> netTypeShort
                        }
                        CompactTechMetricPill(
                            label = netLabel,
                            accentColor = netDotColor,
                            pillBgAlpha = pillBgAlpha,
                            leadingIcon = netIcon
                        )
                    }
                    "ram" -> {
                        val ramColor = when {
                            data.ramUsagePercent >= 85 -> Color(0xFFF87171)
                            data.ramUsagePercent >= 70 -> Color(0xFFFBBF24)
                            else -> Color(0xFF38BDF8)
                        }
                        val ramText = if (showDetailedValues && data.ramTotalGb > 0f) {
                            String.format(Locale.US, "RAM %d%% • %.1fG", data.ramUsagePercent, data.ramUsedGb)
                        } else {
                            String.format(Locale.US, "RAM %d%%", data.ramUsagePercent)
                        }
                        CompactTechMetricPill(
                            label = ramText,
                            accentColor = ramColor,
                            pillBgAlpha = pillBgAlpha
                        )
                    }
                    "storage" -> {
                        val romColor = if (data.storageUsagePercent >= 88) Color(0xFFFBBF24) else Color(0xFFA78BFA)
                        val romText = if (showDetailedValues && data.storageTotalGb > 0f) {
                            String.format(Locale.US, "ROM %.1fG Free", data.storageFreeGb)
                        } else {
                            String.format(Locale.US, "ROM %d%%", data.storageUsagePercent)
                        }
                        CompactTechMetricPill(
                            label = romText,
                            accentColor = romColor,
                            pillBgAlpha = pillBgAlpha
                        )
                    }
                    "cpu" -> {
                        val cpuColor = when {
                            data.cpuUsagePercent >= 85 -> Color(0xFFF87171)
                            data.cpuUsagePercent >= 65 -> Color(0xFFFBBF24)
                            else -> Color(0xFFF5B942)
                        }
                        CompactTechMetricPill(
                            label = String.format(Locale.US, "CPU %d%%", data.cpuUsagePercent),
                            accentColor = cpuColor,
                            pillBgAlpha = pillBgAlpha
                        )
                    }
                    "temperature" -> {
                        val tempColor = when (data.thermalLevel) {
                            2 -> Color(0xFFF87171)
                            1 -> Color(0xFFFBBF24)
                            else -> Color(0xFF34D399)
                        }
                        val tempText = if (data.temperatureC != null) "${data.temperatureC}°C" else "TEMP OK"
                        CompactTechMetricPill(
                            label = tempText,
                            accentColor = tempColor,
                            pillBgAlpha = pillBgAlpha
                        )
                    }
                    "power" -> {
                        val pwrText = if (data.powerSource == "battery") {
                            "BAT ${data.batteryPercent}%"
                        } else {
                            "AC 100%"
                        }
                        CompactTechMetricPill(
                            label = pwrText,
                            accentColor = Color(0xFF34D399),
                            pillBgAlpha = pillBgAlpha
                        )
                    }
                    "bluetooth" -> {
                        val btColor = if (data.bluetoothEnabled) Color(0xFF60A5FA) else Color(0xFF94A3B8)
                        val btText = when {
                            !data.bluetoothEnabled -> "BT OFF"
                            (data.bluetoothPairedCount ?: 0) > 0 -> "BT (${data.bluetoothPairedCount})"
                            else -> "BT ON"
                        }
                        CompactTechMetricPill(
                            label = btText,
                            accentColor = btColor,
                            pillBgAlpha = pillBgAlpha
                        )
                    }
                    "uptime" -> {
                        val totalMin = (data.uptimeMillis.coerceAtLeast(0L)) / 60_000L
                        val hrs = totalMin / 60L
                        val mins = totalMin % 60L
                        CompactTechMetricPill(
                            label = String.format(Locale.US, "%02dh %02dm", hrs, mins),
                            accentColor = Color(0xFF38BDF8),
                            pillBgAlpha = pillBgAlpha
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactTechMetricPill(
    label: String,
    accentColor: Color,
    pillBgAlpha: Float,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Row(
        modifier = Modifier
            .height(26.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF0E1628).copy(alpha = pillBgAlpha))
            .border(
                width = 0.8.dp,
                color = accentColor.copy(alpha = 0.42f),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(12.5.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
        }
        Text(
            text = label,
            color = TvTextPrimary.copy(alpha = 0.94f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

