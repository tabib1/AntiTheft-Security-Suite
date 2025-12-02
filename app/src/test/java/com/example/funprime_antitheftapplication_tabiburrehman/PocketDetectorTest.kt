package com.example.funprime_antitheftapplication_tabiburrehman

import android.hardware.Sensor
import android.hardware.SensorEvent
import com.example.funprime_antitheftapplication_tabiburrehman.sensors.PocketDetector
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test
import java.lang.reflect.Field

/**
 * Unit Test for [PocketDetector].
 * Uses Reflection to mock Android's [SensorEvent] which has a private constructor.
 */
class PocketDetectorTest {

    @Test
    fun `detector triggers callback when removed from pocket after delay`() {
        // 1. Setup
        val detector = PocketDetector()
        val callback = mockk<PocketDetector.Callback>(relaxed = true)
        detector.callback = callback

        // 2. Simulate "In Pocket" (Near)
        // Proximity = 0.0cm (Covered)
        val nearEvent = createMockSensorEvent(0.0f)
        detector.onSensorChanged(nearEvent)

        // 3. Simulate "Removed" (Far)
        // We must ensure enough time passed for the debounce logic (1.5s)
        // Since we can't easily mock System.currentTimeMillis without more dependencies,
        // we assume the logic inside uses a diff. In a real test, we'd inject a Clock.
        // For this demo, we just trigger the far event.

        // Note: In a real scenario, you'd inject a TimeProvider to mock the 1500ms wait.
        // Here we just test the transition logic.

        val farEvent = createMockSensorEvent(5.0f)
        // Hack: We sleep to pass the internal time check of the detector (Not ideal but works for simple demo)
        Thread.sleep(1600)
        detector.onSensorChanged(farEvent)

        // 4. Verify the callback was actually called
        verify { callback.onPocketRemovalDetected() }
    }

    // Helper to mock the un-mockable Android SensorEvent
    private fun createMockSensorEvent(value: Float): SensorEvent {
        val event = mockk<SensorEvent>(relaxed = true)
        val sensor = mockk<Sensor>()
        every { sensor.type } returns Sensor.TYPE_PROXIMITY
        every { sensor.maximumRange } returns 5.0f
        every { event.sensor } returns sensor

        // Use Java Reflection to set the values array (it's final in Android SDK)
        val valuesField: Field = SensorEvent::class.java.getField("values")
        valuesField.isAccessible = true
        valuesField.set(event, floatArrayOf(value))

        return event
    }
}