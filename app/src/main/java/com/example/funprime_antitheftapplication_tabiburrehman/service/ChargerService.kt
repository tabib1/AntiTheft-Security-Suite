package com.example.funprime_antitheftapplication_tabiburrehman.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.example.funprime_antitheftapplication_tabiburrehman.R
import com.example.funprime_antitheftapplication_tabiburrehman.util.Constants
import dagger.hilt.android.AndroidEntryPoint

/**
 * Monitors power connection state via BroadcastReceiver.
 * Triggers alarm immediately upon [Intent.ACTION_POWER_DISCONNECTED].
 */

@AndroidEntryPoint
class ChargerService : BaseForegroundService() {

    private val powerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_POWER_DISCONNECTED) {
                triggerAlarm()
            }
        }
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, ChargerService::class.java)

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                // For Android 8+ (Oreo), using startForegroundService
                context.startForegroundService(intent)
            } else {
                // For Android 5, 6, 7, using the old startService
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, ChargerService::class.java))
        }
    }

    override fun getNotificationId() = Constants.NOTIFICATION_ID_CHARGER
    override fun getServiceTitle()  = getString(R.string.service_charger_title)

    override fun onServiceStarted() {
        val filter = IntentFilter(Intent.ACTION_POWER_DISCONNECTED)
        registerReceiver(powerReceiver, filter)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(powerReceiver)
    }
}