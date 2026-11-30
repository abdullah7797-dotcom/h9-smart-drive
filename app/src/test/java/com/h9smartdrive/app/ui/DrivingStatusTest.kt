package com.h9smartdrive.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class DrivingStatusTest {
    @Test
    fun `fuel is critical at fifteen percent and below`() {
        assertEquals(DrivingStatusTone.DEFAULT, fuelStatusTone(16))
        assertEquals(DrivingStatusTone.CRITICAL, fuelStatusTone(15))
        assertEquals(DrivingStatusTone.CRITICAL, fuelStatusTone(0))
    }

    @Test
    fun `park and neutral use the requested tones`() {
        assertEquals(DrivingStatusTone.CRITICAL, gearStatusTone("P"))
        assertEquals(DrivingStatusTone.SUCCESS, gearStatusTone("n"))
        assertEquals(DrivingStatusTone.DEFAULT, gearStatusTone("D6"))
    }

    @Test
    fun `economy and sport modes use the requested tones`() {
        assertEquals(DrivingStatusTone.SUCCESS, driveModeStatusTone("ECO"))
        assertEquals(DrivingStatusTone.SUCCESS, driveModeStatusTone("ECONOMY"))
        assertEquals(DrivingStatusTone.CRITICAL, driveModeStatusTone("SPORT"))
        assertEquals(DrivingStatusTone.CRITICAL, driveModeStatusTone("SPORT+"))
        assertEquals(DrivingStatusTone.DEFAULT, driveModeStatusTone("NORMAL"))
    }
}
