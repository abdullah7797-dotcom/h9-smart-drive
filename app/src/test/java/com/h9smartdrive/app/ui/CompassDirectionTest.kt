package com.h9smartdrive.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class CompassDirectionTest {
    @Test
    fun `maps the eight compass directions in Arabic`() {
        val directions = listOf(
            0f to "شمال",
            45f to "شمال شرق",
            90f to "شرق",
            135f to "جنوب شرق",
            180f to "جنوب",
            225f to "جنوب غرب",
            270f to "غرب",
            315f to "شمال غرب",
        )

        directions.forEach { (heading, expected) ->
            assertEquals(expected, directionName(heading, arabic = true))
        }
    }

    @Test
    fun `normalizes headings outside the standard range`() {
        assertEquals("شمال غرب", directionName(-45f, arabic = true))
        assertEquals("North-east", directionName(405f, arabic = false))
    }

    @Test
    fun `shows unavailable state when heading is missing`() {
        assertEquals("—", directionName(null, arabic = true))
    }
}
