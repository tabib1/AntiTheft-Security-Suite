package com.example.funprime_antitheftapplication_tabiburrehman.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.funprime_antitheftapplication_tabiburrehman.data.DataStoreManager
import com.example.funprime_antitheftapplication_tabiburrehman.service.ChargerService
import com.example.funprime_antitheftapplication_tabiburrehman.service.MotionService
import com.example.funprime_antitheftapplication_tabiburrehman.service.PocketService
import com.example.funprime_antitheftapplication_tabiburrehman.util.goAsync
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Resurrects active security services after a system reboot.
 * Requires [android.permission.RECEIVE_BOOT_COMPLETED].
 */

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var dataStoreManager: DataStoreManager

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {

                // Execute suspending DataStore operations safely using goAsync extension
            goAsync {
                // Check Pocket
                if (dataStoreManager.isPocketEnabled.first()) {
                    PocketService.start(context)
                }

                // Check Charger
                if (dataStoreManager.isChargerEnabled.first()) {
                    ChargerService.start(context)
                }

                // Check Motion
                if (dataStoreManager.isMotionEnabled.first()) {
                    MotionService.start(context)
                }
            }
        }
    }
}