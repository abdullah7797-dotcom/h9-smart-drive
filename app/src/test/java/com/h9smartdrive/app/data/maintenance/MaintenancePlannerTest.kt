package com.h9smartdrive.app.data.maintenance

import com.h9smartdrive.app.data.local.MaintenanceEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MaintenancePlannerTest {
    private val day = 24 * 60 * 60 * 1_000L
    private val now = 2_000_000_000_000L

    @Test
    fun firstTriggerBecomesDueWhenEitherLimitIsReached() {
        val reminder = reminder(
            dueAt = now + day,
            dueOdometerKm = 40_000,
            triggerMode = MaintenanceTrigger.FIRST.key,
        )

        assertEquals(MaintenanceStatus.UPCOMING, reminder.status(now, 39_999))
        assertEquals(MaintenanceStatus.DUE, reminder.status(now, 40_000))
        assertEquals(MaintenanceStatus.DUE, reminder.status(now + day, 39_000))
    }

    @Test
    fun reminderUsesConfiguredLeadForDateOrOdometer() {
        val reminder = reminder(
            dueAt = now + 7 * day,
            dueOdometerKm = 40_000,
            triggerMode = MaintenanceTrigger.FIRST.key,
            remindBeforeDays = 7,
            remindBeforeKm = 500,
        )

        assertTrue(reminder.shouldNotify(now, 39_000))
        assertTrue(reminder.shouldNotify(now - day, 39_500))
        assertFalse(reminder.copy(notifiedAt = now).shouldNotify(now, 39_500))
    }

    @Test
    fun completedReminderHidesOnlyAfterConfiguredWindow() {
        val reminder = reminder(
            completed = true,
            completedAt = now,
            hideAfterDays = 30,
        )

        assertTrue(reminder.isVisible(now + 29 * day))
        assertFalse(reminder.isVisible(now + 30 * day))
    }

    private fun reminder(
        dueAt: Long? = null,
        dueOdometerKm: Int? = null,
        triggerMode: String = MaintenanceTrigger.FIRST.key,
        remindBeforeDays: Int? = 7,
        remindBeforeKm: Int? = 500,
        completed: Boolean = false,
        completedAt: Long? = null,
        hideAfterDays: Int? = 30,
    ) = MaintenanceEntity(
        id = 1,
        title = "Oil change",
        dueAt = dueAt,
        dueOdometerKm = dueOdometerKm,
        triggerMode = triggerMode,
        remindBeforeDays = remindBeforeDays,
        remindBeforeKm = remindBeforeKm,
        completed = completed,
        completedAt = completedAt,
        hideAfterDays = hideAfterDays,
    )
}
