package com.h9smartdrive.app.data.local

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
}
