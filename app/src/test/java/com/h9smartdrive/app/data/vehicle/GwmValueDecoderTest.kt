package com.h9smartdrive.app.data.vehicle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GwmValueDecoderTest {
    @Test
    fun decodesGwmCompassDegreesAndTenths() {
        assertEquals(322.0, GwmValueDecoder.compassDegrees("322")!!.toDouble(), 0.0)
        assertEquals(322.0, GwmValueDecoder.compassDegrees("3220")!!.toDouble(), 0.0)
        assertEquals(315.0, GwmValueDecoder.compassDegrees("heading=-45")!!.toDouble(), 0.0)
    }

    @Test
    fun rejectsInvalidCompassPayloads() {
        assertNull(GwmValueDecoder.compassDegrees(null))
        assertNull(GwmValueDecoder.compassDegrees("waiting"))
        assertNull(GwmValueDecoder.compassDegrees("99999"))
    }

    @Test
    fun decodesCardinalCompassDirectionsWhileStationary() {
        assertEquals(0.0, GwmValueDecoder.compassDegrees("NORTH")!!.toDouble(), 0.0)
        assertEquals(315.0, GwmValueDecoder.compassDegrees("direction=NW")!!.toDouble(), 0.0)
        assertEquals(225.0, GwmValueDecoder.compassDegrees("جنوب غرب")!!.toDouble(), 0.0)
    }

    @Test
    fun parsesObservedGwmTpmsPressureAndTemperaturePairs() {
        val result = GwmValueDecoder.parseTpms(
            "{2.48922,25.0,2.48922,24.0,2.2559,24.0,2.48922,24.0}",
        )

        assertEquals(36.1, result.pressurePsi[0]!!, 0.1)
        assertEquals(32.7, result.pressurePsi[2]!!, 0.1)
        assertEquals(25.0, result.temperatureC[0]!!, 0.0)
        assertEquals(24.0, result.temperatureC[3]!!, 0.0)
    }

    @Test
    fun rejectsIncompleteTpmsPayload() {
        val result = GwmValueDecoder.parseTpms("{2.4,25.0}")
        assertNull(result.pressurePsi[0])
        assertNull(result.temperatureC[0])
    }

    @Test
    fun preservesSmallAndLargeFiniteTpmsReadings() {
        val result = GwmValueDecoder.parseTpms(
            "{0.2,-60.0,700.0,180.0,6.5,24.0,80.0,25.0}",
        )

        assertEquals(2.9, result.pressurePsi[0]!!, 0.1)
        assertEquals(101.5, result.pressurePsi[1]!!, 0.1)
        assertEquals(6.5, result.pressurePsi[2]!!, 0.0)
        assertEquals(-60.0, result.temperatureC[0]!!, 0.0)
        assertEquals(180.0, result.temperatureC[1]!!, 0.0)
    }

    @Test
    fun decodesKnownDriveModesWithoutInventingUnknownLabels() {
        assertEquals("NORMAL", GwmValueDecoder.driveModeLabel("0"))
        assertEquals("SAND", GwmValueDecoder.driveModeLabel("4"))
        assertEquals("AWD", GwmValueDecoder.driveModeLabel("11"))
        assertEquals("27", GwmValueDecoder.driveModeLabel("27"))
    }
}
