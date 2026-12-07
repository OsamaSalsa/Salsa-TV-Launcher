package ps.salsa.tvlauncher.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ps.salsa.tvlauncher.MainActivity
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.SalsaTvApp
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

internal data class ParsedUdpDnsPacket(
    val version: Int,
    val srcIp: ByteArray,
    val dstIp: ByteArray,
    val srcPort: Int,
    val dstPort: Int,
    val payload: ByteArray
)

internal object DnsPacketCodec {
    private const val PROTOCOL_UDP = 17
    private const val DNS_PORT = 53
    private const val MAX_UDP_PACKET_BYTES = 1500

    fun parseUdpDnsPacket(packet: ByteArray, length: Int): ParsedUdpDnsPacket? {
        if (length < 28 || length > packet.size) return null
        val version = (packet[0].toInt() ushr 4) and 0x0F
        return when (version) {
            4 -> parseIpv4Udp(packet, length)
            6 -> parseIpv6Udp(packet, length)
            else -> null
        }
    }

    private fun parseIpv4Udp(packet: ByteArray, length: Int): ParsedUdpDnsPacket? {
        val ihl = (packet[0].toInt() and 0x0F) * 4
        if (ihl < 20 || length < ihl + 8) return null
        val totalLen = u16(packet, 2)
        if (totalLen < ihl + 8 || totalLen > length) return null
        val protocol = packet[9].toInt() and 0xFF
        if (protocol != PROTOCOL_UDP) return null

        val udpStart = ihl
        val srcPort = u16(packet, udpStart)
        val dstPort = u16(packet, udpStart + 2)
        if (dstPort != DNS_PORT) return null
        val udpLen = u16(packet, udpStart + 4)
        if (udpLen <= 8 || udpStart + udpLen > totalLen) return null

        val srcIp = packet.copyOfRange(12, 16)
        val dstIp = packet.copyOfRange(16, 20)
        val payload = packet.copyOfRange(udpStart + 8, udpStart + udpLen)
        return ParsedUdpDnsPacket(
            version = 4,
            srcIp = srcIp,
            dstIp = dstIp,
            srcPort = srcPort,
            dstPort = dstPort,
            payload = payload
        )
    }

    private fun parseIpv6Udp(packet: ByteArray, length: Int): ParsedUdpDnsPacket? {
        if (length < 48) return null
        val payloadLen = u16(packet, 4)
        if (payloadLen <= 8 || 40 + payloadLen > length) return null
        val nextHeader = packet[6].toInt() and 0xFF
        if (nextHeader != PROTOCOL_UDP) return null

        val udpStart = 40
        val srcPort = u16(packet, udpStart)
        val dstPort = u16(packet, udpStart + 2)
        if (dstPort != DNS_PORT) return null
        val udpLen = u16(packet, udpStart + 4)
        if (udpLen <= 8 || udpLen > payloadLen) return null

        val srcIp = packet.copyOfRange(8, 24)
        val dstIp = packet.copyOfRange(24, 40)
        val payload = packet.copyOfRange(udpStart + 8, udpStart + udpLen)
        return ParsedUdpDnsPacket(
            version = 6,
            srcIp = srcIp,
            dstIp = dstIp,
            srcPort = srcPort,
            dstPort = dstPort,
            payload = payload
        )
    }

    fun buildUdpResponsePacket(request: ParsedUdpDnsPacket, responsePayload: ByteArray): ByteArray? {
        if (responsePayload.isEmpty()) return null
        return when (request.version) {
            4 -> buildIpv4UdpResponse(request, responsePayload)
            6 -> buildIpv6UdpResponse(request, responsePayload)
            else -> null
        }
    }

    private fun buildIpv4UdpResponse(request: ParsedUdpDnsPacket, payload: ByteArray): ByteArray? {
        if (request.srcIp.size != 4 || request.dstIp.size != 4) return null
        val udpLen = 8 + payload.size
        val totalLen = 20 + udpLen
        if (totalLen > MAX_UDP_PACKET_BYTES) return null

        val out = ByteArray(totalLen)
        // Swap source and destination
        val respSrcIp = request.dstIp
        val respDstIp = request.srcIp
        val respSrcPort = request.dstPort
        val respDstPort = request.srcPort

        // IPv4 Header (20 bytes)
        out[0] = 0x45.toByte()
        out[1] = 0x00
        writeU16(out, 2, totalLen)
        writeU16(out, 4, 0)
        writeU16(out, 6, 0x4000) // Don't Fragment
        out[8] = 64.toByte()     // TTL
        out[9] = PROTOCOL_UDP.toByte()
        writeU16(out, 10, 0)     // Header checksum placeholder
        System.arraycopy(respSrcIp, 0, out, 12, 4)
        System.arraycopy(respDstIp, 0, out, 16, 4)
        val ipChecksum = internetChecksum(0L, out, 0, 20)
        writeU16(out, 10, ipChecksum)

        // UDP Header (8 bytes) at offset 20
        writeU16(out, 20, respSrcPort)
        writeU16(out, 22, respDstPort)
        writeU16(out, 24, udpLen)
        writeU16(out, 26, 0)     // UDP checksum placeholder
        System.arraycopy(payload, 0, out, 28, payload.size)

        // IPv4 UDP Pseudo-header checksum
        var pseudoSum = sumBytes16(0L, respSrcIp, 0, 4)
        pseudoSum = sumBytes16(pseudoSum, respDstIp, 0, 4)
        pseudoSum += PROTOCOL_UDP.toLong()
        pseudoSum += udpLen.toLong()
        val rawUdpCs = internetChecksum(pseudoSum, out, 20, udpLen)
        val udpChecksum = if (rawUdpCs == 0) 0xFFFF else rawUdpCs
        writeU16(out, 26, udpChecksum)

        return out
    }

    private fun buildIpv6UdpResponse(request: ParsedUdpDnsPacket, payload: ByteArray): ByteArray? {
        if (request.srcIp.size != 16 || request.dstIp.size != 16) return null
        val udpLen = 8 + payload.size
        val totalLen = 40 + udpLen
        if (totalLen > MAX_UDP_PACKET_BYTES) return null

        val out = ByteArray(totalLen)
        val respSrcIp = request.dstIp
        val respDstIp = request.srcIp
        val respSrcPort = request.dstPort
        val respDstPort = request.srcPort

        // IPv6 Header (40 bytes)
        out[0] = 0x60.toByte()
        out[1] = 0x00
        out[2] = 0x00
        out[3] = 0x00
        writeU16(out, 4, udpLen)
        out[6] = PROTOCOL_UDP.toByte()
        out[7] = 64.toByte() // Hop limit
        System.arraycopy(respSrcIp, 0, out, 8, 16)
        System.arraycopy(respDstIp, 0, out, 24, 16)

        // UDP Header (8 bytes) at offset 40
        writeU16(out, 40, respSrcPort)
        writeU16(out, 42, respDstPort)
        writeU16(out, 44, udpLen)
        writeU16(out, 46, 0)
        System.arraycopy(payload, 0, out, 48, payload.size)

        // IPv6 UDP Pseudo-header checksum (mandatory non-zero in RFC 8200)
        var pseudoSum = sumBytes16(0L, respSrcIp, 0, 16)
        pseudoSum = sumBytes16(pseudoSum, respDstIp, 0, 16)
        pseudoSum += udpLen.toLong()
        pseudoSum += PROTOCOL_UDP.toLong()
        val rawUdpCs = internetChecksum(pseudoSum, out, 40, udpLen)
        val udpChecksum = if (rawUdpCs == 0) 0xFFFF else rawUdpCs
        writeU16(out, 46, udpChecksum)

        return out
    }

    private fun u16(buf: ByteArray, offset: Int): Int =
        ((buf[offset].toInt() and 0xFF) shl 8) or (buf[offset + 1].toInt() and 0xFF)

    private fun writeU16(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = ((value ushr 8) and 0xFF).toByte()
        buf[offset + 1] = (value and 0xFF).toByte()
    }

    private fun sumBytes16(initialSum: Long, data: ByteArray, offset: Int, length: Int): Long {
        var sum = initialSum
        var i = offset
        val end = offset + length
        while (i + 1 < end) {
            sum += (((data[i].toInt() and 0xFF) shl 8) or (data[i + 1].toInt() and 0xFF)).toLong()
            i += 2
        }
        if (i < end) {
            sum += ((data[i].toInt() and 0xFF) shl 8).toLong()
        }
        return sum
    }

    private fun internetChecksum(initialSum: Long, data: ByteArray, offset: Int, length: Int): Int {
        var sum = sumBytes16(initialSum, data, offset, length)
        while ((sum ushr 16) != 0L) {
            sum = (sum and 0xFFFFL) + (sum ushr 16)
        }
        return (sum.inv() and 0xFFFFL).toInt()
    }
}

class DnsBlockerService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private var forwardExecutor: ExecutorService? = null
    private var readerThread: Thread? = null
    private val isRunning = AtomicBoolean(false)
    private val tunWriteLock = Any()

    @Volatile
    private var currentMode: String? = null

    companion object {
        private const val TAG = "DnsBlockerService"
        private const val CHANNEL_ID = "dns_blocker_channel"
        private const val NOTIFICATION_ID = 1001
        private const val DNS_TIMEOUT_MS = 4000

        const val ACTION_STOP = "ps.salsa.tvlauncher.action.STOP_DNS_BLOCKER"
        const val EXTRA_MODE = "blocker_mode"
        const val EXTRA_FROM_NOTIFICATION = "from_notification"
        const val MODE_ADS = "ads"
        const val MODE_FAMILY = "family"

        @Volatile
        private var activeInstanceRef: java.lang.ref.WeakReference<DnsBlockerService>? = null

        private val _isActiveFlow = MutableStateFlow(false)
        val isActiveFlow: StateFlow<Boolean> = _isActiveFlow.asStateFlow()

        fun isProtectionActive(context: Context): Boolean {
            if (_isActiveFlow.value && activeInstanceRef?.get()?.vpnInterface != null) {
                return true
            }
            return try {
                val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                    ?: return false
                val activeCaps = cm.getNetworkCapabilities(cm.activeNetwork)
                if (activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) {
                    return true
                }
                @Suppress("DEPRECATION")
                cm.allNetworks.any { network ->
                    cm.getNetworkCapabilities(network)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
                }
            } catch (_: Exception) {
                _isActiveFlow.value
            }
        }

        fun startWithMode(context: Context, mode: String) {
            val cleanMode = mode.trim()
            if (cleanMode.isEmpty() || cleanMode == "off") {
                stopImmediately(context)
                return
            }
            val appCtx = context.applicationContext
            val existing = activeInstanceRef?.get()
            if (existing != null && existing.currentMode == cleanMode && existing.vpnInterface != null && existing.isRunning.get()) {
                return
            }
            try {
                val intent = Intent(appCtx, DnsBlockerService::class.java).apply {
                    putExtra(EXTRA_MODE, cleanMode)
                }
                androidx.core.content.ContextCompat.startForegroundService(appCtx, intent)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start DNS Blocker service", e)
            }
        }

        fun stopImmediately(context: Context) {
            val appCtx = context.applicationContext
            try {
                activeInstanceRef?.get()?.requestImmediateStop()
            } catch (_: Exception) {}
            try {
                appCtx.stopService(Intent(appCtx, DnsBlockerService::class.java))
            } catch (_: Exception) {}
        }

        // AdGuard DNS Default (Ads & Trackers blocking)
        val ADS_DNS_SERVERS = listOf(
            "94.140.14.14",
            "94.140.15.15",
            "2a10:50c0::ad1:ff",
            "2a10:50c0::ad2:ff"
        )

        // AdGuard DNS Family Protection (Ads + Adult content + Safe Search)
        val FAMILY_DNS_SERVERS = listOf(
            "94.140.14.15",
            "94.140.15.16",
            "2a10:50c0::bad1:ff",
            "2a10:50c0::bad2:ff"
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        activeInstanceRef = java.lang.ref.WeakReference(this)
        if (intent?.action == ACTION_STOP) {
            if (!isRunning.get() && vpnInterface == null) {
                createNotificationChannel()
                val notification = createNotification(currentMode ?: MODE_ADS)
                val foregroundType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                } else {
                    0
                }
                ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, foregroundType)
            }
            val fromNotification = intent.getBooleanExtra(EXTRA_FROM_NOTIFICATION, false)
            if (fromNotification) {
                disableNonKidsDnsModeInPrefs()
            }
            requestImmediateStop()
            return START_NOT_STICKY
        }
        val mode = intent?.getStringExtra(EXTRA_MODE) ?: MODE_ADS
        if (mode == "off") {
            requestImmediateStop()
            return START_NOT_STICKY
        }
        startVpn(mode)
        return START_NOT_STICKY
    }

    private fun disableNonKidsDnsModeInPrefs() {
        val app = applicationContext as? SalsaTvApp ?: return
        app.applicationScope.launch(Dispatchers.IO) {
            try {
                val state = app.preferences.activeProfileDnsStateFlow.first()
                if (!state.isKidsProfile && state.dnsBlockerMode != "off") {
                    app.preferences.setDnsBlockerModeForProfile(state.profileId, "off")
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to update DNS mode preference on stop action", e)
            }
        }
    }

    override fun onRevoke() {
        stopVpn()
        stopSelf()
        super.onRevoke()
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }

    private fun requestImmediateStop() {
        stopVpn()
        stopSelf()
    }

    private fun startVpn(mode: String) {
        if (vpnInterface != null && currentMode == mode && isRunning.get()) {
            return
        }
        if (vpnInterface != null) {
            stopVpn()
        }

        activeInstanceRef = java.lang.ref.WeakReference(this)
        createNotificationChannel()
        val notification = createNotification(mode)
        val foregroundType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, foregroundType)

        try {
            if (prepare(this) != null) {
                Log.w(TAG, "VPN permission is not granted; stopping service")
                stopVpn()
                stopSelf()
                return
            }

            val builder = Builder()
                .setSession(
                    if (mode == MODE_FAMILY) {
                        getString(R.string.dns_blocker_notification_title_family)
                    } else {
                        getString(R.string.dns_blocker_notification_title_ads)
                    }
                )
                .setMtu(1500)
                .setBlocking(true)

            val servers = if (mode == MODE_FAMILY) FAMILY_DNS_SERVERS else ADS_DNS_SERVERS
            val ipv4Servers = servers.filter { !it.contains(':') }
            val ipv6Servers = servers.filter { it.contains(':') }

            // DNS-only IPv4 interface + /32 routes exclusively for AdGuard DNS server IPs
            builder.addAddress("10.0.0.2", 32)
            for (dns in ipv4Servers) {
                builder.addDnsServer(dns)
                builder.addRoute(dns, 32)
            }

            // DNS-only IPv6 interface + /128 routes exclusively for AdGuard IPv6 DNS servers
            if (ipv6Servers.isNotEmpty()) {
                try {
                    builder.addAddress("fd00:1::2", 128)
                    for (dns6 in ipv6Servers) {
                        builder.addDnsServer(dns6)
                        builder.addRoute(dns6, 128)
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "IPv6 DNS route setup skipped on this device", e)
                }
            }

            val established = builder.establish()
            if (established == null) {
                Log.w(TAG, "VPN interface returned null; stopping service")
                stopVpn()
                stopSelf()
                return
            }
            vpnInterface = established
            currentMode = mode
            startPacketForwardingLoop(established)
            _isActiveFlow.value = true
            Log.i(TAG, "DNS-only VPN established with mode: $mode")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to establish VPN", e)
            stopVpn()
            stopSelf()
        }
    }

    private fun startPacketForwardingLoop(pfd: ParcelFileDescriptor) {
        isRunning.set(true)
        val pool = Executors.newFixedThreadPool(6)
        forwardExecutor = pool

        val thread = Thread({
            val packetBuffer = ByteArray(1500)
            try {
                val inputStream = FileInputStream(pfd.fileDescriptor)
                val outputStream = FileOutputStream(pfd.fileDescriptor)

                while (isRunning.get() && !Thread.currentThread().isInterrupted) {
                    val bytesRead = try {
                        inputStream.read(packetBuffer)
                    } catch (e: Exception) {
                        if (isRunning.get()) {
                            Log.w(TAG, "TUN read ended", e)
                        }
                        break
                    }
                    if (bytesRead < 0) break
                    if (bytesRead == 0) continue

                    val parsed = DnsPacketCodec.parseUdpDnsPacket(packetBuffer, bytesRead) ?: continue
                    pool.execute {
                        forwardDnsQuery(parsed, outputStream)
                    }
                }
            } catch (e: Exception) {
                if (isRunning.get()) {
                    Log.e(TAG, "DNS VPN loop error", e)
                }
            } finally {
                isRunning.set(false)
                _isActiveFlow.value = false
            }
        }, "DnsBlockerVpnLoop").apply {
            isDaemon = true
            start()
        }
        readerThread = thread
    }

    private fun forwardDnsQuery(request: ParsedUdpDnsPacket, tunOut: FileOutputStream) {
        if (!isRunning.get()) return
        var socket: DatagramSocket? = null
        try {
            socket = DatagramSocket()
            if (!protect(socket)) {
                Log.w(TAG, "Failed to protect upstream DNS socket")
                return
            }
            socket.soTimeout = DNS_TIMEOUT_MS
            val upstreamAddr = InetAddress.getByAddress(request.dstIp)
            val upstreamPacket = DatagramPacket(
                request.payload,
                request.payload.size,
                upstreamAddr,
                request.dstPort
            )
            socket.send(upstreamPacket)

            val responseBuffer = ByteArray(1500)
            val responsePacket = DatagramPacket(responseBuffer, responseBuffer.size)
            socket.receive(responsePacket)

            val dnsResponsePayload = responseBuffer.copyOf(responsePacket.length)
            val tunReplyPacket = DnsPacketCodec.buildUdpResponsePacket(request, dnsResponsePayload)
                ?: return

            synchronized(tunWriteLock) {
                if (isRunning.get() && vpnInterface != null) {
                    tunOut.write(tunReplyPacket)
                }
            }
        } catch (e: Exception) {
            if (isRunning.get()) {
                Log.d(TAG, "DNS forward failed/timed out", e)
            }
        } finally {
            try {
                socket?.close()
            } catch (_: Exception) {}
        }
    }

    private fun stopVpn() {
        try {
            isRunning.set(false)
            currentMode = null
            _isActiveFlow.value = false
            if (activeInstanceRef?.get() === this) {
                activeInstanceRef = null
            }
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            try {
                vpnInterface?.close()
            } catch (e: Exception) {
                Log.w(TAG, "Error closing TUN fd", e)
            }
            vpnInterface = null

            readerThread?.interrupt()
            readerThread = null

            forwardExecutor?.shutdownNow()
            forwardExecutor = null

            Log.i(TAG, "VPN Interface closed")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping VPN service", e)
        }
    }

    private fun createNotificationChannel() {
        val name = getString(R.string.dns_blocker_channel_name)
        val descriptionText = getString(R.string.dns_blocker_channel_desc)
        val importance = NotificationManager.IMPORTANCE_LOW
        val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
            description = descriptionText
        }
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    private fun createNotification(mode: String): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = Intent(this, DnsBlockerService::class.java).apply {
            action = ACTION_STOP
            putExtra(EXTRA_FROM_NOTIFICATION, true)
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val title = if (mode == MODE_FAMILY) {
            getString(R.string.dns_blocker_notification_title_family)
        } else {
            getString(R.string.dns_blocker_notification_title_ads)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(getString(R.string.dns_blocker_notification_text))
            .setSmallIcon(R.drawable.ic_dns_shield)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setOngoing(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                R.drawable.ic_dns_shield,
                getString(R.string.dns_blocker_notification_stop),
                stopPendingIntent
            )
            .build()
    }
}
