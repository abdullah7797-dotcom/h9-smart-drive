package com.h9smartdrive.app.data.vehicle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DoorSafetyPolicyTest {
    private val ready = DoorControlState(availability = DoorControlAvailability.READY)

    @Test
    fun allowsFreshStoppedVehicleInPark() {
        val vehicle = vehicle(speed = 0.0, gear = "P")

        assertNull(DoorSafetyPolicy.evaluate(vehicle, ready, NOW))
    }

    @Test
    fun blocksMovingVehicle() {
        val vehicle = vehicle(speed = 1.0, gear = "P")

        assertEquals(DoorGateReason.VEHICLE_MOVING, DoorSafetyPolicy.evaluate(vehicle, ready, NOW))
    }

    @Test
    fun blocksVehicleOutsidePark() {
        val vehicle = vehicle(speed = 0.0, gear = "D")

        assertEquals(DoorGateReason.NOT_IN_PARK, DoorSafetyPolicy.evaluate(vehicle, ready, NOW))
    }

    @Test
    fun blocksStaleMotionData() {
        val vehicle = vehicle(speed = 0.0, gear = "P", updatedAt = NOW - 5_001)

        assertEquals(DoorGateReason.SPEED_STALE, DoorSafetyPolicy.evaluate(vehicle, ready, NOW))
    }

    @Test
    fun blocksDemoModeEvenWhenStopped() {
        val vehicle = vehicle(speed = 0.0, gear = "P").copy(demoMode = true)

        assertEquals(DoorGateReason.DEMO_MODE, DoorSafetyPolicy.evaluate(vehicle, ready, NOW))
    }

    @Test
    fun blocksWhenOfficialCapabilityIsUnavailable() {
        val unavailable = DoorControlState(availability = DoorControlAvailability.NO_PERMISSION)

        assertEquals(
            DoorGateReason.CONTROL_UNAVAILABLE,
            DoorSafetyPolicy.evaluate(vehicle(0.0, "P"), unavailable, NOW),
        )
    }

    private fun vehicle(
        speed: Double,
        gear: String,
        updatedAt: Long = NOW,
    ) = VehicleSnapshot(
        speedKph = Reading(speed, DataSource.GWM, updatedAt, STALE_AFTER),
        gear = Reading(gear, DataSource.GWM, updatedAt, STALE_AFTER),
    )

    private companion object {
        const val NOW = 100_000L
        const val STALE_AFTER = 5_000L
    }
}
