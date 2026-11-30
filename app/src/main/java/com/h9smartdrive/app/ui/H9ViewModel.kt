package com.h9smartdrive.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.h9smartdrive.app.H9Application
import com.h9smartdrive.app.data.local.MaintenanceEntity
import com.h9smartdrive.app.data.local.UserPreferences
import com.h9smartdrive.app.data.local.UserSettings
import com.h9smartdrive.app.data.maintenance.MaintenanceReminderScheduler
import com.h9smartdrive.app.data.maintenance.shouldNotify
import com.h9smartdrive.app.data.update.AppUpdateManager
import com.h9smartdrive.app.data.update.AppUpdateState
import com.h9smartdrive.app.data.vehicle.DoorAction
import com.h9smartdrive.app.data.vehicle.DoorControlManager
import com.h9smartdrive.app.data.vehicle.DoorControlState
import com.h9smartdrive.app.data.vehicle.VehicleDataManager
import com.h9smartdrive.app.data.vehicle.VehicleSnapshot
import com.h9smartdrive.app.data.weather.WeatherRepository
import com.h9smartdrive.app.data.weather.WeatherState
import com.h9smartdrive.app.diagnostics.SystemDiagnostics
import com.h9smartdrive.app.diagnostics.VehicleSystemInspector
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.round

data class H9UiState(
    val vehicle: VehicleSnapshot = VehicleSnapshot(),
    val settings: UserSettings = UserSettings(),
    val diagnostics: SystemDiagnostics? = null,
    val update: AppUpdateState = AppUpdateState(),
    val doorControl: DoorControlState = DoorControlState(),
    val maintenance: List<MaintenanceEntity> = emptyList(),
    val weather: WeatherState = WeatherState(),
)

class H9ViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = UserPreferences(application)
    private val vehicleDataManager = VehicleDataManager(application, viewModelScope)
    private val inspector = VehicleSystemInspector(application)
    private val updateManager = AppUpdateManager(application)
    private val doorControlManager = DoorControlManager(application, viewModelScope)
    private val maintenanceDao = (application as H9Application).database.dao()
    private val maintenance = maintenanceDao.observeMaintenance()
    private val weatherRepository = WeatherRepository(application)

    private val baseUiState = combine(
        vehicleDataManager.snapshot,
        preferences.settings,
        updateManager.state,
        doorControlManager.state,
        maintenance,
    ) { vehicle, settings, update, doorControl, maintenanceItems ->
        vehicleDataManager.setDemoMode(settings.demoMode)
        H9UiState(
            vehicle = vehicle,
            settings = settings,
            diagnostics = inspector.inspect(),
            update = update,
            doorControl = doorControl,
            maintenance = maintenanceItems,
        )
    }

    val uiState: StateFlow<H9UiState> = combine(baseUiState, weatherRepository.state) { state, weather ->
        state.copy(weather = weather)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), H9UiState())

    init {
        doorControlManager.start()
        viewModelScope.launch {
            delay(1_500)
            while (isActive) {
                updateManager.checkForUpdate()
                delay(UPDATE_CHECK_INTERVAL_MS)
            }
        }
        viewModelScope.launch {
            combine(vehicleDataManager.snapshot, maintenance) { vehicle, items -> vehicle to items }
                .collectLatest { (vehicle, items) ->
                    val now = System.currentTimeMillis()
                    val odometer = vehicle.odometerKm.value?.toInt()
                    items.filter { it.shouldNotify(now, odometer) }.forEach { item ->
                        if (MaintenanceReminderScheduler.show(getApplication(), item.id, item.title)) {
                            maintenanceDao.markMaintenanceNotified(item.id, now)
                        }
                    }
                }
        }
        viewModelScope.launch {
            vehicleDataManager.snapshot
                .mapNotNull { vehicle ->
                    val latitude = vehicle.latitude.value ?: return@mapNotNull null
                    val longitude = vehicle.longitude.value ?: return@mapNotNull null
                    round(latitude * 10.0) / 10.0 to round(longitude * 10.0) / 10.0
                }
                .distinctUntilChanged()
                .collectLatest { (latitude, longitude) ->
                    while (isActive) {
                        weatherRepository.refresh(latitude, longitude)
                        delay(WEATHER_REFRESH_INTERVAL_MS)
                    }
                }
        }
    }

    fun setDemoMode(enabled: Boolean) = viewModelScope.launch { preferences.setDemoMode(enabled) }
    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { preferences.setDarkMode(enabled) }
    fun setLanguage(language: String) = viewModelScope.launch { preferences.setLanguage(language) }
    fun setDashboardStyle(style: String) = viewModelScope.launch { preferences.setStyle(style) }
    fun setUse24HourClock(enabled: Boolean) = viewModelScope.launch { preferences.setUse24HourClock(enabled) }
    fun setAutoStart(enabled: Boolean) = viewModelScope.launch { preferences.setAutoStart(enabled) }
    fun setSpeedOffsetKph(offset: Int) = viewModelScope.launch { preferences.setSpeedOffsetKph(offset) }
    fun setFullscreenMode(enabled: Boolean) = viewModelScope.launch { preferences.setFullscreenMode(enabled) }
    fun checkForUpdate() = viewModelScope.launch { updateManager.checkForUpdate(manual = true) }
    fun downloadUpdate() = viewModelScope.launch { updateManager.downloadUpdate() }
    fun installUpdate() = updateManager.installDownloadedUpdate()
    fun clearUpdateMessage() = updateManager.clearMessage()
    fun executeDoorAction(action: DoorAction) =
        doorControlManager.execute(action, vehicleDataManager.snapshot.value)

    fun saveMaintenance(item: MaintenanceEntity) = viewModelScope.launch {
        val saved = item.copy(notifiedAt = null)
        val id = if (saved.id == 0L) maintenanceDao.insertMaintenance(saved) else {
            maintenanceDao.updateMaintenance(saved)
            saved.id
        }
        MaintenanceReminderScheduler.schedule(getApplication(), saved.copy(id = id))
    }

    fun completeMaintenance(id: Long) = viewModelScope.launch {
        maintenanceDao.completeMaintenance(id, System.currentTimeMillis())
        MaintenanceReminderScheduler.cancel(getApplication(), id)
    }

    fun reopenMaintenance(id: Long) = viewModelScope.launch {
        maintenanceDao.reopenMaintenance(id)
        uiState.value.maintenance.firstOrNull { it.id == id }?.let {
            MaintenanceReminderScheduler.schedule(getApplication(), it.copy(completed = false, completedAt = null))
        }
    }

    fun deleteMaintenance(id: Long) = viewModelScope.launch {
        maintenanceDao.deleteMaintenance(id)
        MaintenanceReminderScheduler.cancel(getApplication(), id)
    }

    override fun onCleared() {
        doorControlManager.close()
        super.onCleared()
    }

    private companion object {
        const val UPDATE_CHECK_INTERVAL_MS = 6 * 60 * 60 * 1_000L
        const val WEATHER_REFRESH_INTERVAL_MS = 30 * 60 * 1_000L
    }

}
