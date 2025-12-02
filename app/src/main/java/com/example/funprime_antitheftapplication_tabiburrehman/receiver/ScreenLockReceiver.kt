package com.example.funprime_antitheftapplication_tabiburrehman.receiver


import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.funprime_antitheftapplication_tabiburrehman.audio.AlarmPlayer
import com.example.funprime_antitheftapplication_tabiburrehman.data.DataStoreManager
import com.example.funprime_antitheftapplication_tabiburrehman.service.ChargerService
import com.example.funprime_antitheftapplication_tabiburrehman.service.MotionService
import com.example.funprime_antitheftapplication_tabiburrehman.service.PocketService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ScreenLockReceiver @Inject constructor() : BroadcastReceiver() {

    @Inject lateinit var alarmPlayer: AlarmPlayer
    @Inject lateinit var dataStoreManager: DataStoreManager

    override fun onReceive(context: Context, intent: Intent) {
        // ACTION_USER_PRESENT is sent when the user unlocks the device
        if (intent.action == Intent.ACTION_USER_PRESENT) {

            // 1. Stop Audio
            alarmPlayer.stopAlarm()

            // 2. Stop Services (Reset state)
            PocketService.stop(context)
            ChargerService.stop(context)
            MotionService.stop(context)

            // 3. Update UI/Persistence
            CoroutineScope(Dispatchers.IO).launch {
                dataStoreManager.setAllServicesDisabled()
            }
        }
    }
}