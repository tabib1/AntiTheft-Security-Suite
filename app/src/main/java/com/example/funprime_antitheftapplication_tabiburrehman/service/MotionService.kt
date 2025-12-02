package com.example.funprime_antitheftapplication_tabiburrehman.service


import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.lifecycleScope
import com.example.funprime_antitheftapplication_tabiburrehman.R
import com.example.funprime_antitheftapplication_tabiburrehman.sensors.MotionDetector
import com.example.funprime_antitheftapplication_tabiburrehman.util.Constants
import com.example.funprime_antitheftapplication_tabiburrehman.util.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject



import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Service responsible for monitoring device movement.
 * Implements a "Grace Period" to allow the user to place the device down safely.
 */

@AndroidEntryPoint
class MotionService : BaseForegroundService(), MotionDetector.Callback {

    @Inject lateinit var motionDetector: MotionDetector
    @Inject lateinit var sensorManager: SensorManager

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, MotionService::class.java)

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                // For Android 8+ (Oreo),using startForegroundService
                context.startForegroundService(intent)
            } else {
                // For Android 5, 6, 7, using the old startService
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, MotionService::class.java))
        }
    }

    override fun getNotificationId() = Constants.NOTIFICATION_ID_MOTION
    override fun getServiceTitle() = getString(R.string.service_motion_title)

    override fun onServiceStarted() {
        // UI Feedback for the user
        CoroutineScope(Dispatchers.Main).launch {
            applicationContext.toast(getString(R.string.toast_arming))
        }

        // Using lifecycleScope  to prevent memory leaks.
        // If service is stopped during the 3s delay, this block is cancelled instantly.
        lifecycleScope.launch(Dispatchers.Default) {
            delay(3000)
            motionDetector.callback = this@MotionService
            // Prefer Linear Acceleration (Gravity excluded) -> Fallback to Accelerometer
            val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
                ?: sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

            sensor?.let {
                sensorManager.registerListener(motionDetector, it, SensorManager.SENSOR_DELAY_UI)
            }
        }
    }

    override fun onMotionDetected() {
        triggerAlarm()
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(motionDetector)
    }
}