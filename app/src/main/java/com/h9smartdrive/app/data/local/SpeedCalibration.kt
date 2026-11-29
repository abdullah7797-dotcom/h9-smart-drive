package com.h9smartdrive.app.data.local

fun calibratedSpeedKph(rawSpeedKph: Double?, offsetKph: Int): Double? =
    rawSpeedKph?.plus(offsetKph.coerceIn(-5, 5))?.coerceAtLeast(0.0)
