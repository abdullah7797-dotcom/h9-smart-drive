package com.h9smartdrive.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class TirePressureStatusTest {
    @Test
    fun exactThresholdsUseWarningAndCriticalTones() {
        assertEquals(TirePressureTone.NORMAL, tirePressureTone(25.1))
        assertEquals(TirePressureTone.WARNING, tirePressureTone(25.0))
        assertEquals(TirePressureTone.WARNING, tirePressureTone(15.1))
        assertEquals(TirePressureTone.CRITICAL, tirePressureTone(15.0))
    }

    @Test
    fun missingPressureStaysNeutral() {
        assertEquals(TirePressureTone.UNAVAILABLE, tirePressureTone(null))
        assertEquals(TirePressureTone.UNAVAILABLE, tirePressureTone(Double.NaN))
    }
}
