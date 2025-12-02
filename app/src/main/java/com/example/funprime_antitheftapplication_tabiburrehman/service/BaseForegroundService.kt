package com.example.funprime_antitheftapplication_tabiburrehman.service


import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.funprime_antitheftapplication_tabiburrehman.audio.AlarmPlayer
import com.example.funprime_antitheftapplication_tabiburrehman.receiver.ScreenLockReceiver
import com.example.funprime_antitheftapplication_tabiburrehman.util.NotificationHelper
import javax.inject.Inject
import android.content.IntentFilter
import androidx.lifecycle.LifecycleService


/**
 * Abstract base class that standardizes the lifecycle and notification handling
 * for all detection services.
 *
 * Inherits from [LifecycleService] to ensure coroutines (lifecycleScope) are
 * automatically cancelled when the service stops, preventing memory leaks.
 */
abstract class BaseForegroundService : LifecycleService() {

    @Inject
    lateinit var notificationHelper: NotificationHelper

    @Inject
    lateinit var alarmPlayer: AlarmPlayer

    @Inject
    lateinit var screenLockReceiver: ScreenLockReceiver

    abstract fun getNotificationId(): Int
    abstract fun getServiceTitle(): String

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        // Start foreground immediately to comply with Android 14+ strict background policies
        val notification = notificationHelper.buildServiceNotification(
            title = getServiceTitle(), text = "Detector is active"
        )
        startForeground(getNotificationId(), notification)

        onServiceStarted()
        return START_STICKY
    }

    abstract fun onServiceStarted()

    /**
     * Triggers the alarm and registers the receiver to stop it upon authentication.
     * Uses [Intent.ACTION_USER_PRESENT] to detect when the device is unlocked.
     */
    protected fun triggerAlarm() {
        if (!alarmPlayer.isPlaying.value) {
            alarmPlayer.startAlarm()
            // Register receiver to stop alarm on unlock
            try {
                registerReceiver(screenLockReceiver, IntentFilter(Intent.ACTION_USER_PRESENT))
            } catch (e: Exception) {
                // Receiver might already be registered; safe to ignore.
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Ensure receiver is unregistered if service is killed while alarm is ringing
        try {
            unregisterReceiver(screenLockReceiver)
        } catch (e: Exception) {
             // Receiver might not be registered if alarm never triggered
        }
    }
}