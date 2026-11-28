package com.h9smartdrive.app.data.vehicle

import android.content.Context
import android.content.pm.PackageManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.lang.reflect.InvocationTargetException

enum class DoorAction { LOCK, UNLOCK }

enum class DoorControlAvailability {
    CHECKING,
    READY,
    NO_PERMISSION,
    CAR_API_UNAVAILABLE,
    PROPERTY_UNAVAILABLE,
    READ_ONLY,
    ERROR,
}

enum class DoorCommandPhase { IDLE, SENDING, SUCCEEDED, FAILED }

enum class DoorGateReason {
    CONTROL_UNAVAILABLE,
    COMMAND_IN_PROGRESS,
    DEMO_MODE,
    SPEED_UNAVAILABLE,
    SPEED_STALE,
    VEHICLE_MOVING,
    GEAR_UNAVAILABLE,
    GEAR_STALE,
    NOT_IN_PARK,
}

data class DoorControlState(
    val availability: DoorControlAvailability = DoorControlAvailability.CHECKING,
    val phase: DoorCommandPhase = DoorCommandPhase.IDLE,
    val locked: Boolean? = null,
    val areaCount: Int = 0,
    val lastAction: DoorAction? = null,
    val lastGateReason: DoorGateReason? = null,
    val detail: String? = null,
)

/**
 * Safety policy shared by the UI and the command executor.
 *
 * A door command is never sent from demo data, with missing/stale motion data, while moving, or
 * outside Park. The executor evaluates this again immediately before every explicit user command.
 */
object DoorSafetyPolicy {
    fun evaluate(
        vehicle: VehicleSnapshot,
        control: DoorControlState,
        nowMillis: Long = System.currentTimeMillis(),
    ): DoorGateReason? = when {
        control.phase == DoorCommandPhase.SENDING -> DoorGateReason.COMMAND_IN_PROGRESS
        control.availability != DoorControlAvailability.READY -> DoorGateReason.CONTROL_UNAVAILABLE
        vehicle.demoMode || vehicle.speedKph.source == DataSource.DEMO || vehicle.gear.source == DataSource.DEMO ->
            DoorGateReason.DEMO_MODE
        vehicle.speedKph.value == null -> DoorGateReason.SPEED_UNAVAILABLE
        vehicle.speedKph.isStale(nowMillis) -> DoorGateReason.SPEED_STALE
        vehicle.speedKph.value > MAX_COMMAND_SPEED_KPH -> DoorGateReason.VEHICLE_MOVING
        vehicle.gear.value.isNullOrBlank() -> DoorGateReason.GEAR_UNAVAILABLE
        vehicle.gear.isStale(nowMillis) -> DoorGateReason.GEAR_STALE
        vehicle.gear.value.trim().uppercase() != "P" -> DoorGateReason.NOT_IN_PARK
        else -> null
    }

    private const val MAX_COMMAND_SPEED_KPH = 0.5
}

/**
 * Capability-gated door control using only Android Automotive's official DOOR_LOCK property.
 *
 * The GWM Binder adapter deliberately remains read-only. We do not guess its write transaction,
 * use shell/root privileges, or bypass the OEM's signature/privileged permission boundary.
 */
class DoorControlManager(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(DoorControlState())
    val state: StateFlow<DoorControlState> = _state.asStateFlow()
    private var bridge: AutomotiveDoorBridge? = null

    fun start() {
        if (_state.value.availability != DoorControlAvailability.CHECKING) return
        scope.launch {
            if (context.checkSelfPermission(CONTROL_CAR_DOORS_PERMISSION) != PackageManager.PERMISSION_GRANTED) {
                _state.value = DoorControlState(
                    availability = DoorControlAvailability.NO_PERMISSION,
                    detail = "Android Automotive لم يمنح التطبيق صلاحية التحكم بالأبواب",
                )
                return@launch
            }

            val candidate = AutomotiveDoorBridge(context)
            val probe = withContext(Dispatchers.IO) { candidate.connect() }
            if (!probe.ready) {
                candidate.close()
                _state.value = DoorControlState(
                    availability = probe.availability,
                    detail = probe.detail,
                )
                return@launch
            }

            bridge = candidate
            _state.value = DoorControlState(
                availability = DoorControlAvailability.READY,
                locked = probe.locked,
                areaCount = probe.areaCount,
                detail = "واجهة Android Automotive الرسمية جاهزة",
            )
        }
    }

    fun execute(action: DoorAction, vehicle: VehicleSnapshot) {
        scope.launch {
            val current = _state.value
            val blocked = DoorSafetyPolicy.evaluate(vehicle, current)
            if (blocked != null) {
                _state.value = current.copy(
                    phase = DoorCommandPhase.FAILED,
                    lastAction = action,
                    lastGateReason = blocked,
                )
                return@launch
            }

            val activeBridge = bridge
            if (activeBridge == null) {
                _state.value = current.copy(
                    availability = DoorControlAvailability.ERROR,
                    phase = DoorCommandPhase.FAILED,
                    lastAction = action,
                    detail = "انقطع اتصال Car Service",
                )
                return@launch
            }

            _state.value = current.copy(
                phase = DoorCommandPhase.SENDING,
                lastAction = action,
                lastGateReason = null,
                detail = null,
            )
            val requestedLocked = action == DoorAction.LOCK
            val result = withContext(Dispatchers.IO) { activeBridge.setLocked(requestedLocked) }
            _state.value = _state.value.copy(
                phase = if (result.success) DoorCommandPhase.SUCCEEDED else DoorCommandPhase.FAILED,
                locked = result.locked,
                lastAction = action,
                detail = result.detail,
            )
        }
    }

    fun close() {
        bridge?.close()
        bridge = null
    }

    private class AutomotiveDoorBridge(private val context: Context) {
        private var car: Any? = null
        private var manager: Any? = null
        private var setBooleanMethod: java.lang.reflect.Method? = null
        private var getBooleanMethod: java.lang.reflect.Method? = null
        private var areaIds: IntArray = intArrayOf()

        fun connect(): ProbeResult {
            return try {
            val carClass = Class.forName("android.car.Car")
            val candidateCar = createCar(carClass) ?: return ProbeResult(
                ready = false,
                availability = DoorControlAvailability.CAR_API_UNAVAILABLE,
                detail = "Car Service لم يُرجع اتصالاً",
            )
            ensureConnected(candidateCar)

            val propertyManager = candidateCar.javaClass
                .getMethod("getCarManager", String::class.java)
                .invoke(candidateCar, "property")
                ?: return ProbeResult(
                    ready = false,
                    availability = DoorControlAvailability.CAR_API_UNAVAILABLE,
                    detail = "CarPropertyManager غير متاح",
                )

            val configMethod = propertyManager.javaClass.methods.firstOrNull {
                it.name == "getCarPropertyConfig" && it.parameterTypes.size == 1
            } ?: return ProbeResult(
                ready = false,
                availability = DoorControlAvailability.PROPERTY_UNAVAILABLE,
                detail = "فحص خاصية قفل الأبواب غير مدعوم",
            )
            val config = configMethod.invoke(propertyManager, DOOR_LOCK_PROPERTY_ID)
                ?: return ProbeResult(
                    ready = false,
                    availability = DoorControlAvailability.PROPERTY_UNAVAILABLE,
                    detail = "السيارة لا تعلن خاصية DOOR_LOCK",
                )
            val access = config.javaClass.methods.firstOrNull {
                it.name == "getAccess" && it.parameterCount == 0
            }?.invoke(config) as? Int
            if (access != null && access != VEHICLE_PROPERTY_ACCESS_READ_WRITE) {
                return ProbeResult(
                    ready = false,
                    availability = DoorControlAvailability.READ_ONLY,
                    detail = "خاصية قفل الأبواب متاحة للقراءة فقط",
                )
            }
            val discoveredAreas = config.javaClass.methods.firstOrNull {
                it.name == "getAreaIds" && it.parameterCount == 0
            }?.invoke(config) as? IntArray
            if (discoveredAreas == null || discoveredAreas.isEmpty()) {
                return ProbeResult(
                    ready = false,
                    availability = DoorControlAvailability.PROPERTY_UNAVAILABLE,
                    detail = "لم يعلن النظام مناطق أبواب قابلة للتحكم",
                )
            }

            val setter = propertyManager.javaClass.methods.firstOrNull {
                it.name == "setBooleanProperty" && it.parameterTypes.contentEquals(
                    arrayOf(Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Boolean::class.javaPrimitiveType),
                )
            } ?: return ProbeResult(
                ready = false,
                availability = DoorControlAvailability.PROPERTY_UNAVAILABLE,
                detail = "واجهة كتابة DOOR_LOCK غير متاحة",
            )
            val getter = propertyManager.javaClass.methods.firstOrNull {
                it.name == "getBooleanProperty" && it.parameterTypes.contentEquals(
                    arrayOf(Int::class.javaPrimitiveType, Int::class.javaPrimitiveType),
                )
            } ?: return ProbeResult(
                ready = false,
                availability = DoorControlAvailability.PROPERTY_UNAVAILABLE,
                detail = "لا يمكن التحقق من نتيجة أمر الأبواب",
            )

            car = candidateCar
            manager = propertyManager
            setBooleanMethod = setter
            getBooleanMethod = getter
            areaIds = discoveredAreas.distinct().toIntArray()
            val values = areaIds.map(::readArea).filterNotNull()
            ProbeResult(
                ready = true,
                availability = DoorControlAvailability.READY,
                locked = values.takeIf { it.size == areaIds.size && it.distinct().size == 1 }?.firstOrNull(),
                areaCount = areaIds.size,
            )
            } catch (error: Throwable) {
                ProbeResult(
                    ready = false,
                    availability = DoorControlAvailability.ERROR,
                    detail = "تعذر تجهيز التحكم بالأبواب: ${error.rootCauseName()}",
                )
            }
        }

        fun setLocked(locked: Boolean): CommandResult {
            val propertyManager = manager
                ?: return CommandResult(false, null, "CarPropertyManager غير متصل")
            val setter = setBooleanMethod
                ?: return CommandResult(false, null, "واجهة الكتابة غير متاحة")
            if (areaIds.isEmpty()) return CommandResult(false, null, "لا توجد مناطق أبواب قابلة للتحكم")

            return try {
                // Exactly one explicit write per advertised door area. There are no automatic
                // retries; the loop below only reads the official property to confirm the result.
                areaIds.forEach { areaId ->
                    setter.invoke(propertyManager, DOOR_LOCK_PROPERTY_ID, areaId, locked)
                }
                repeat(VERIFY_ATTEMPTS) {
                    val values = areaIds.map(::readArea).filterNotNull()
                    if (values.size == areaIds.size && values.all { it == locked }) {
                        return CommandResult(true, locked, "أكد نظام السيارة تنفيذ الأمر")
                    }
                    Thread.sleep(VERIFY_INTERVAL_MS)
                }
                val finalValues = areaIds.map(::readArea).filterNotNull()
                val finalState = finalValues
                    .takeIf { it.size == areaIds.size && it.distinct().size == 1 }
                    ?.firstOrNull()
                CommandResult(false, finalState, "أُرسل الأمر لكن نظام السيارة لم يؤكد النتيجة")
            } catch (error: Throwable) {
                CommandResult(false, null, "رفض نظام السيارة الأمر: ${error.rootCauseName()}")
            }
        }

        fun close() {
            runCatching { car?.javaClass?.getMethod("disconnect")?.invoke(car) }
            car = null
            manager = null
            setBooleanMethod = null
            getBooleanMethod = null
            areaIds = intArrayOf()
        }

        private fun createCar(carClass: Class<*>): Any? {
            val synchronous = carClass.methods.firstOrNull {
                it.name == "createCar" && it.parameterTypes.size == 1 &&
                    Context::class.java.isAssignableFrom(it.parameterTypes[0])
            }
            if (synchronous != null) return synchronous.invoke(null, context)

            // Older AAOS releases create a disconnected object and require connect(). Passing a
            // null ServiceConnection is supported by that public API; readiness is polled below.
            val legacy = carClass.methods.firstOrNull {
                it.name == "createCar" && it.parameterTypes.size == 2 &&
                    Context::class.java.isAssignableFrom(it.parameterTypes[0])
            } ?: return null
            return legacy.invoke(null, context, null)
        }

        private fun ensureConnected(candidateCar: Any) {
            val isConnected = candidateCar.javaClass.methods.firstOrNull {
                it.name == "isConnected" && it.parameterCount == 0
            }
            fun connected(): Boolean = runCatching { isConnected?.invoke(candidateCar) as? Boolean }.getOrNull() == true
            if (connected()) return

            val connect = candidateCar.javaClass.methods.firstOrNull {
                it.name == "connect" && it.parameterCount == 0
            } ?: error("Car API غير متصل ولا يوفّر connect")
            runCatching { connect.invoke(candidateCar) }
            repeat(CONNECT_ATTEMPTS) {
                if (connected()) return
                Thread.sleep(CONNECT_INTERVAL_MS)
            }
            error("انتهت مهلة الاتصال بـ Car Service")
        }

        private fun readArea(areaId: Int): Boolean? = runCatching {
            getBooleanMethod?.invoke(manager, DOOR_LOCK_PROPERTY_ID, areaId) as? Boolean
        }.getOrNull()

        data class ProbeResult(
            val ready: Boolean,
            val availability: DoorControlAvailability,
            val locked: Boolean? = null,
            val areaCount: Int = 0,
            val detail: String? = null,
        )

        data class CommandResult(
            val success: Boolean,
            val locked: Boolean?,
            val detail: String,
        )

        private fun Throwable.rootCauseName(): String {
            var current = if (this is InvocationTargetException) targetException ?: this else this
            while (current.cause != null && current.cause !== current) current = current.cause!!
            val name = current.javaClass.simpleName.ifBlank { "UnknownError" }
            val message = current.message?.take(96)?.takeIf(String::isNotBlank)
            return if (message == null) name else "$name: $message"
        }

        private companion object {
            const val DOOR_LOCK_PROPERTY_ID = 371_198_722
            const val VEHICLE_PROPERTY_ACCESS_READ_WRITE = 3
            const val CONNECT_ATTEMPTS = 40
            const val CONNECT_INTERVAL_MS = 100L
            const val VERIFY_ATTEMPTS = 20
            const val VERIFY_INTERVAL_MS = 100L
        }
    }

    companion object {
        const val CONTROL_CAR_DOORS_PERMISSION = "android.car.permission.CONTROL_CAR_DOORS"
    }
}
