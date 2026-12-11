package com.example.laptopstatus

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

/** Restores the paired-device call watcher after reboot or app replacement. */
class MonitorBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED &&
            intent?.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val prefs = context.getSharedPreferences("connection", Context.MODE_PRIVATE)
        if (prefs.getString("address", "").isNullOrBlank() || prefs.getString("key", "").isNullOrBlank()) return
        runCatching {
            ContextCompat.startForegroundService(context, Intent(context, MonitorService::class.java))
        }
    }
}
