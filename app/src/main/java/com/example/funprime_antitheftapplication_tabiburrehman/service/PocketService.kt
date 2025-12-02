package com.example.funprime_antitheftapplication_tabiburrehman.service


import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import com.example.funprime_antitheftapplication_tabiburrehman.R
import com.example.funprime_antitheftapplication_tabiburrehman.sensors.PocketDetector
import com.example.funprime_antitheftapplication_tabiburrehman.util.Constants
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Service monitors the Proximity sensor to detect if the device is removed from a pocket or bag.
 */

@AndroidEntryPoint
class PocketService : BaseForegroundService(), PocketDetector.Callback {

    @Inject lateinit var pocketDetector: PocketDetector
    @Inject lateinit var sensorManager: SensorManager

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, PocketService::class.java)

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                // For Android 8+ (Oreo), using startForegroundService
                context.startForegroundService(intent)
            } else {
                // For Android 5, 6, 7, using the old startService
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, PocketService::class.java))
        }
    }

    override fun getNotificationId() = Constants.NOTIFICATION_ID_POCKET
    override fun getServiceTitle()  = getString(R.string.service_pocket_title)

    override fun onServiceStarted() {
        pocketDetector.callback = this
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        sensorManager.registerListener(pocketDetector, sensor, SensorManager.SENSOR_DELAY_NORMAL)
    }

    override fun onPocketRemovalDetected() {
        triggerAlarm()
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(pocketDetector)
    }
}