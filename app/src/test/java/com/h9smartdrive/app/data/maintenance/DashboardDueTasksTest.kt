package com.h9smartdrive.app.data.maintenance

import com.h9smartdrive.app.data.local.MaintenanceEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardDueTasksTest {
    @Test
    fun `dashboard returns at most two due incomplete tasks`() {
        val now = 2_000_000L
        val tasks = listOf(
            MaintenanceEntity(title = "الأولى", dueAt = now - 10_000L, dueOdometerKm = null),
            MaintenanceEntity(title = "الثانية", dueAt = now - 5_000L, dueOdometerKm = null),
            MaintenanceEntity(title = "الثالثة", dueAt = now - 1_000L, dueOdometerKm = null),
            MaintenanceEntity(title = "مكتملة", dueAt = now - 20_000L, dueOdometerKm = null, completed = true),
        )

        val result = tasks.dashboardDueTasks(now, odometerKm = 10_000)

        assertEquals(2, result.size)
        assertEquals(listOf("الأولى", "الثانية"), result.map { it.title })
    }
}
