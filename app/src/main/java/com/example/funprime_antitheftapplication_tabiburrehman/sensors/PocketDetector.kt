package com.example.funprime_antitheftapplication_tabiburrehman.sensors


import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import com.example.funprime_antitheftapplication_tabiburrehman.util.Constants
import javax.inject.Inject


/**
 * State machine for Pocket Detection.
 *
 * Logic:
 * 1. [isCovered] becomes true if Proximity is near (0.0).
 * 2. If [isCovered] remains true for [MIN_COVERED_TIME_MS], the sensor is "Armed".
 * 3. Once armed, any transition to "Far" triggers the callback.
 */
class PocketDetector @Inject constructor() : SensorEventListener {

    interface Callback {
        fun onPocketRemovalDetected()
    }

    var callback: Callback? = null
    private var isCovered = false
    private var lastCoveredTime: Long = 0
    private val MIN_COVERED_TIME_MS = Constants.POCKET_COVER_TIME_MS

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        if (event.sensor.type == Sensor.TYPE_PROXIMITY) {
            val distance = event.values[0]
            val maxRange = event.sensor.maximumRange

            // Standard check: Most sensors return 0.0 for near, or value < 5.0
            val isNear = distance < maxRange && distance < 1.0f

            if (isNear) {
                if (!isCovered) {
                    isCovered = true
                    lastCoveredTime = System.currentTimeMillis()
                }
            } else {
                // Sensor is FAR (removed from pocket)
                if (isCovered) {
                    // Checking if it was actually in pocket long enough to be valid
                    if (System.currentTimeMillis() - lastCoveredTime > MIN_COVERED_TIME_MS) {
                        callback?.onPocketRemovalDetected()
                    }
                    isCovered = false
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}