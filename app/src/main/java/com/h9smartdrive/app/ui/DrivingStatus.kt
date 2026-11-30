package com.h9smartdrive.app.ui

internal enum class DrivingStatusTone { DEFAULT, SUCCESS, CRITICAL }

internal fun fuelStatusTone(percent: Int?): DrivingStatusTone = when {
    percent != null && percent <= 15 -> DrivingStatusTone.CRITICAL
    else -> DrivingStatusTone.DEFAULT
}

internal fun gearStatusTone(gear: String?): DrivingStatusTone = when (gear.normalized()) {
    "P" -> DrivingStatusTone.CRITICAL
    "N" -> DrivingStatusTone.SUCCESS
    else -> DrivingStatusTone.DEFAULT
}

internal fun driveModeStatusTone(mode: String?): DrivingStatusTone {
    val normalized = mode.normalized()
    return when {
        normalized.contains("SPORT") || normalized.contains("رياضي") -> DrivingStatusTone.CRITICAL
        normalized == "ECO" || normalized.startsWith("ECO ") ||
            normalized == "ECON" || normalized.startsWith("ECON ") ||
            normalized == "ECONOMY" || normalized.contains("اقتصادي") || normalized.contains("إيكو") ->
            DrivingStatusTone.SUCCESS
        else -> DrivingStatusTone.DEFAULT
    }
}

private fun String?.normalized(): String = this?.trim()?.uppercase().orEmpty()
