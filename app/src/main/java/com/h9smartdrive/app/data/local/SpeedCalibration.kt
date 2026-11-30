package com.h9smartdrive.app.data.local

import com.h9smartdrive.app.data.vehicle.DataSource

fun calibratedSpeedKph(rawSpeedKph: Double?, offsetKph: Int): Double? =
    rawSpeedKph?.plus(offsetKph.coerceIn(-5, 5))?.coerceAtLeast(0.0)

/**
 * GWM already supplies the vehicle's own speed value. Manual display calibration is only useful
 * for fallback sources such as GPS, and must never alter a live factory reading.
 */
fun displaySpeedKph(rawSpeedKph: Double?, source: DataSource, fallbackOffsetKph: Int): Double? =
    if (source == DataSource.GWM) rawSpeedKph else calibratedSpeedKph(rawSpeedKph, fallbackOffsetKph)
