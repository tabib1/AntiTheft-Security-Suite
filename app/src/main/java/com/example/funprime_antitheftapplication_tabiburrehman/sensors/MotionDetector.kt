package com.example.funprime_antitheftapplication_tabiburrehman.sensors


import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import com.example.funprime_antitheftapplication_tabiburrehman.util.Constants
import kotlin.math.sqrt
import javax.inject.Inject

class MotionDetector @Inject constructor() : SensorEventListener {

    interface Callback {
        fun onMotionDetected()
    }

    var callback: Callback? = null
    private var sensitivityThreshold = Constants.DEFAULT_MOTION_SENSITIVITY

    fun setSensitivity(value: Float) {
        sensitivityThreshold = value
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        if (event.sensor.type == Sensor.TYPE_LINEAR_ACCELERATION) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            // Calculate magnitude of movement independent of gravity
            val magnitude = sqrt(x * x + y * y + z * z)

            if (magnitude > sensitivityThreshold) {
                callback?.onMotionDetected()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}