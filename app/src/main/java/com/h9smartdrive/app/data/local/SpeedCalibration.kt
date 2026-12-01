package com.h9smartdrive.app.data.local

import com.h9smartdrive.app.data.vehicle.DataSource

fun calibratedSpeedKph(rawSpeedKph: Double?, offsetKph: Int): Double? =
    rawSpeedKph?.let { raw ->
        if (raw <= STOPPED_SPEED_EPSILON_KPH) 0.0
        else raw.plus(offsetKph.coerceIn(-5, 5)).coerceAtLeast(0.0)
    }

/**
 * Applies a small user-selected display correction without altering the provider reading stored in
 * the vehicle snapshot. Diagnostics and safety gates continue using the unmodified source value.
 */
fun displaySpeedKph(rawSpeedKph: Double?, @Suppress("UNUSED_PARAMETER") source: DataSource, offsetKph: Int): Double? =
    calibratedSpeedKph(rawSpeedKph, offsetKph)

private const val STOPPED_SPEED_EPSILON_KPH = 0.5
