package com.h9smartdrive.app.data.vehicle

internal data class TpmsReadings(
    val pressurePsi: List<Double?> = List(4) { null },
    val temperatureC: List<Double?> = List(4) { null },
)

internal object GwmValueDecoder {
    fun compassDegrees(raw: String?): Float? {
        compassCardinalDegrees(raw)?.let { return it }
        val value = raw
            ?.let { COMPASS_NUMBER.find(it)?.value }
            ?.toDoubleOrNull()
            ?.takeIf { it.isFinite() }
            ?: return null
        val degrees = when {
            value in -360.0..360.0 -> value
            value in -3_600.0..3_600.0 -> value / 10.0
            else -> return null
        }
        return (((degrees % 360.0) + 360.0) % 360.0).toFloat()
    }

    private fun compassCardinalDegrees(raw: String?): Float? {
        val token = raw
            ?.trim()
            ?.substringAfterLast('=')
            ?.substringAfterLast(':')
            ?.trim()
            ?.uppercase()
            ?.replace('-', '_')
            ?.replace(' ', '_')
            ?: return null
        return when (token) {
            "N", "NORTH", "شمال" -> 0f
            "NE", "NORTH_EAST", "NORTHEAST", "شمال_شرق" -> 45f
            "E", "EAST", "شرق" -> 90f
            "SE", "SOUTH_EAST", "SOUTHEAST", "جنوب_شرق" -> 135f
            "S", "SOUTH", "جنوب" -> 180f
            "SW", "SOUTH_WEST", "SOUTHWEST", "جنوب_غرب" -> 225f
            "W", "WEST", "غرب" -> 270f
            "NW", "NORTH_WEST", "NORTHWEST", "شمال_غرب" -> 315f
            else -> null
        }
    }

    fun parseTpms(raw: String?): TpmsReadings {
        if (raw == null) return TpmsReadings()
        val values = raw.trim('{', '}', '[', ']').split(',').map { it.trim().toDoubleOrNull() }
        if (values.size < 8) return TpmsReadings()
        val pressure = MutableList<Double?>(4) { null }
        val temperature = MutableList<Double?>(4) { null }
        repeat(4) { wheel ->
            pressure[wheel] = values[wheel * 2]?.takeIf { it.isFinite() }?.let(::pressureToPsi)
            temperature[wheel] = values[wheel * 2 + 1]?.takeIf { it.isFinite() }
        }
        return TpmsReadings(pressure, temperature)
    }

    fun pressureToPsi(value: Double): Double = when {
        value in 0.0..6.0 -> value * 14.503_773_8
        value in 6.0..80.0 -> value
        value > 80.0 -> value * 0.145_037_738
        else -> value
    }

    fun driveModeLabel(raw: String): String = when (raw.toIntOrNull()) {
        0 -> "NORMAL"
        1 -> "SPORT"
        2 -> "ECO"
        3 -> "SNOW"
        4 -> "SAND"
        5 -> "MUD"
        11 -> "AWD"
        else -> raw
    }

    private val COMPASS_NUMBER = Regex("[-+]?\\d+(?:\\.\\d+)?")
}
