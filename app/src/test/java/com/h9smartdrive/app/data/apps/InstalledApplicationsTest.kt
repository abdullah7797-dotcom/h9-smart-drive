package com.h9smartdrive.app.data.apps

import org.junit.Assert.assertEquals
import org.junit.Test

class InstalledApplicationsTest {
    private val applications = listOf(
        InstalledApplication("Radio", "com.gwm.radio", isSystem = true, canLaunch = true),
        InstalledApplication("Weather", "com.example.weather", isSystem = false, canLaunch = true),
        InstalledApplication("Car service", "com.android.car", isSystem = true, canLaunch = false),
    )

    @Test
    fun filtersLaunchableAndSystemApplications() {
        assertEquals(
            listOf("com.gwm.radio", "com.example.weather"),
            filterInstalledApplications(applications, "", ApplicationFilter.LAUNCHABLE).map { it.packageName },
        )
        assertEquals(
            listOf("com.gwm.radio", "com.android.car"),
            filterInstalledApplications(applications, "", ApplicationFilter.SYSTEM).map { it.packageName },
        )
    }

    @Test
    fun searchesLabelsAndPackageNamesIgnoringCase() {
        assertEquals(
            listOf("com.example.weather"),
            filterInstalledApplications(applications, "WEATHER", ApplicationFilter.ALL).map { it.packageName },
        )
        assertEquals(
            listOf("com.android.car"),
            filterInstalledApplications(applications, "android.car", ApplicationFilter.ALL).map { it.packageName },
        )
    }
}
