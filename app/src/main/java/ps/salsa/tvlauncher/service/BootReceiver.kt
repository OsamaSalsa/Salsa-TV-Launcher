package ps.salsa.tvlauncher.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.VpnService
import androidx.core.content.ContextCompat
import ps.salsa.tvlauncher.SalsaTvApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            val app = context.applicationContext as? SalsaTvApp ?: return
            val pendingResult = goAsync()
            app.applicationScope.launch(Dispatchers.IO) {
                try {
                    val dnsState = app.preferences.activeProfileDnsStateFlow.first()
                    val mode = if (dnsState.isKidsProfile) "family" else dnsState.dnsBlockerMode
                    if (mode != "off") {
                        val vpnIntent = VpnService.prepare(context)
                        if (vpnIntent == null) {
                            DnsBlockerService.startWithMode(context, mode)
                        }
                    }
                } catch (_: Exception) {
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
