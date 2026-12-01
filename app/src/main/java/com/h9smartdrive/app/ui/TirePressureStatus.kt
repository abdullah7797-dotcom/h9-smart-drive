package com.h9smartdrive.app.ui

internal enum class TirePressureTone {
    NORMAL,
    WARNING,
    CRITICAL,
    UNAVAILABLE,
}

internal fun tirePressureTone(pressurePsi: Double?): TirePressureTone = when {
    pressurePsi == null || !pressurePsi.isFinite() -> TirePressureTone.UNAVAILABLE
    pressurePsi <= 15.0 -> TirePressureTone.CRITICAL
    pressurePsi <= 25.0 -> TirePressureTone.WARNING
    else -> TirePressureTone.NORMAL
}
