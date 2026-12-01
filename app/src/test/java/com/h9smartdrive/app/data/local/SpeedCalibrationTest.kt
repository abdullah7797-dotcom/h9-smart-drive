package com.h9smartdrive.app.data.local

import com.h9smartdrive.app.data.vehicle.DataSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpeedCalibrationTest {
    @Test
    fun addsOrSubtractsDisplayOffset() {
        assertEquals(83.0, calibratedSpeedKph(80.0, 3)!!, 0.0)
        assertEquals(76.0, calibratedSpeedKph(80.0, -4)!!, 0.0)
    }

    @Test
    fun clampsOffsetAndNeverShowsNegativeSpeed() {
        assertEquals(85.0, calibratedSpeedKph(80.0, 9)!!, 0.0)
        assertEquals(0.0, calibratedSpeedKph(2.0, -5)!!, 0.0)
        assertNull(calibratedSpeedKph(null, 3))
    }

    @Test
    fun appliesDisplayCalibrationWithoutChangingTheRawGwmReading() {
        assertEquals(85.0, displaySpeedKph(80.0, DataSource.GWM, 5)!!, 0.0)
        assertEquals(75.0, displaySpeedKph(80.0, DataSource.GWM, -5)!!, 0.0)
    }

    @Test
    fun appliesCalibrationToFallbackSources() {
        assertEquals(83.0, displaySpeedKph(80.0, DataSource.GPS, 3)!!, 0.0)
        assertEquals(77.0, displaySpeedKph(80.0, DataSource.ANDROID_AUTOMOTIVE, -3)!!, 0.0)
    }

    @Test
    fun stoppedVehicleRemainsZeroWithPositiveOffset() {
        assertEquals(0.0, displaySpeedKph(0.0, DataSource.GWM, 5)!!, 0.0)
        assertEquals(0.0, displaySpeedKph(0.5, DataSource.GPS, 5)!!, 0.0)
    }
}
