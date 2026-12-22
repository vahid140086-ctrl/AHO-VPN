package com.aho.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import libv2ray.CoreCallbackHandler
import libv2ray.CoreController
import libv2ray.Libv2ray
import go.Seq

class AhoVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private var controller: CoreController? = null

    companion object {
        const val ACTION_START = "com.aho.vpn.START"
        const val ACTION_STOP = "com.aho.vpn.STOP"
        const val EXTRA_CONFIG = "xray_config"
        private const val CHANNEL_ID = "aho_vpn_channel"
        private const val NOTIFICATION_ID = 1001
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopVpn()
            return START_NOT_STICKY
        }

        val config = intent?.getStringExtra(EXTRA_CONFIG)
        if (config.isNullOrBlank()) {
            stopSelf()
            return START_NOT_STICKY
        }

        try {
            startForeground(NOTIFICATION_ID, createNotification())

            Seq.setContext(applicationContext)
            Libv2ray.initCoreEnv(filesDir.absolutePath, "")

            vpnInterface = Builder()
                .setSession("AHO VPN")
                .setMtu(1500)
                .addAddress("10.10.0.2", 32)
                .addRoute("0.0.0.0", 0)
                .addDnsServer("1.1.1.1")
                .establish()

            val tun = vpnInterface ?: error("ساخت رابط VPN ناموفق بود")

            val callback = object : CoreCallbackHandler {
                override fun startup(): Long = 0
                override fun shutdown(): Long = 0
                override fun onEmitStatus(status: Long, message: String): Long = 0
            }

            controller = Libv2ray.newCoreController(callback)
            controller?.startLoop(config, tun.fd)

        } catch (e: Exception) {
            stopVpn()
            android.util.Log.e("AHO-VPN", "VPN start failed", e)
            stopSelf()
        }

        return START_NOT_STICKY
    }

    private fun createNotification(): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "AHO VPN",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("AHO VPN")
                .setContentText("VPN service is running")
                .setSmallIcon(android.R.drawable.stat_sys_warning)
                .setOngoing(true)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("AHO VPN")
                .setContentText("VPN service is running")
                .setSmallIcon(android.R.drawable.stat_sys_warning)
                .setOngoing(true)
                .build()
        }
    }

    private fun stopVpn() {
        try {
            controller?.stopLoop()
        } catch (e: Exception) {
            android.util.Log.e("AHO-VPN", "Xray stop failed", e)
        }

        controller = null

        try {
            vpnInterface?.close()
        } catch (_: Exception) {
        }

        vpnInterface = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }
}
