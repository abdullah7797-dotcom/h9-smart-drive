package com.h9smartdrive.app.data.maintenance

import com.h9smartdrive.app.data.local.MaintenanceEntity
import kotlin.math.ceil
import kotlin.math.min

enum class MaintenanceCategory(val key: String, val titleAr: String, val titleEn: String) {
    OIL("OIL", "زيت المحرك", "Engine oil"),
    SERVICE("SERVICE", "صيانة دورية", "Scheduled service"),
    TIRES("TIRES", "الإطارات", "Tires"),
    INSURANCE("INSURANCE", "تأمين السيارة", "Vehicle insurance"),
    BATTERY("BATTERY", "البطارية", "Battery"),
    INSPECTION("INSPECTION", "الفحص الدوري", "Periodic inspection"),
    REGISTRATION("REGISTRATION", "الاستمارة", "Registration"),
    OTHER("OTHER", "أخرى", "Other");

    companion object {
        fun fromKey(key: String): MaintenanceCategory = entries.firstOrNull { it.key == key } ?: OTHER
    }
}

enum class MaintenanceTrigger(val key: String) {
    DATE("DATE"),
    ODOMETER("ODOMETER"),
    FIRST("FIRST");

    companion object {
        fun fromKey(key: String): MaintenanceTrigger = entries.firstOrNull { it.key == key } ?: FIRST
    }
}

enum class MaintenanceStatus { UPCOMING, DUE, COMPLETED }

private const val DAY_MILLIS = 24 * 60 * 60 * 1_000L

fun MaintenanceEntity.status(now: Long, odometerKm: Int?): MaintenanceStatus {
    if (completed) return MaintenanceStatus.COMPLETED
    val dateDue = dueAt?.let { it <= now } ?: false
    val distanceDue = dueOdometerKm?.let { target -> odometerKm?.let { it >= target } ?: false } ?: false
    return if (dateDue || distanceDue) MaintenanceStatus.DUE else MaintenanceStatus.UPCOMING
}

fun MaintenanceEntity.daysRemaining(now: Long): Int? = dueAt?.let {
    ceil((it - now).toDouble() / DAY_MILLIS).toInt()
}

fun MaintenanceEntity.kilometersRemaining(odometerKm: Int?): Int? =
    dueOdometerKm?.let { target -> odometerKm?.let { target - it } }

fun MaintenanceEntity.shouldNotify(now: Long, odometerKm: Int?): Boolean {
    if (completed || notifiedAt != null) return false
    val dateReady = dueAt?.let { due ->
        val before = (remindBeforeDays ?: 0).coerceAtLeast(0) * DAY_MILLIS
        now >= due - before
    } ?: false
    val odometerReady = dueOdometerKm?.let { due ->
        odometerKm?.let { current -> current >= due - (remindBeforeKm ?: 0).coerceAtLeast(0) }
    } ?: false
    return when (MaintenanceTrigger.fromKey(triggerMode)) {
        MaintenanceTrigger.DATE -> dateReady
        MaintenanceTrigger.ODOMETER -> odometerReady
        MaintenanceTrigger.FIRST -> dateReady || odometerReady
    }
}

fun MaintenanceEntity.isVisible(now: Long): Boolean {
    if (!completed) return true
    val completedTime = completedAt ?: return true
    val days = hideAfterDays ?: return true
    return now < completedTime + days.coerceAtLeast(0) * DAY_MILLIS
}

fun MaintenanceEntity.urgencyScore(now: Long, odometerKm: Int?): Double {
    if (completed) return Double.MAX_VALUE
    val dayScore = daysRemaining(now)?.toDouble() ?: Double.MAX_VALUE
    val kilometerScore = kilometersRemaining(odometerKm)?.div(100.0) ?: Double.MAX_VALUE
    return min(dayScore, kilometerScore)
}

fun List<MaintenanceEntity>.dashboardDueTasks(
    now: Long,
    odometerKm: Int?,
    limit: Int = 2,
): List<MaintenanceEntity> = asSequence()
    .filter { it.status(now, odometerKm) == MaintenanceStatus.DUE }
    .sortedBy { it.urgencyScore(now, odometerKm) }
    .take(limit.coerceAtLeast(0))
    .toList()
