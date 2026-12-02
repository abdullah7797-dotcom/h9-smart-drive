package com.h9smartdrive.app.ui

import android.content.ClipData
import android.content.BroadcastReceiver
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.drawable.PictureDrawable
import android.graphics.drawable.Drawable
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.TireRepair
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.activity.compose.LocalActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.content.ContextCompat
import com.caverock.androidsvg.SVG
import com.h9smartdrive.app.data.local.MaintenanceEntity
import com.h9smartdrive.app.data.maintenance.dashboardDueTasks
import com.h9smartdrive.app.data.apps.InstalledApplication
import com.h9smartdrive.app.data.apps.launchInstalledApplication
import com.h9smartdrive.app.data.apps.loadInstalledApplications
import com.h9smartdrive.app.data.vehicle.DataSource
import com.h9smartdrive.app.data.local.displaySpeedKph
import com.h9smartdrive.app.data.vehicle.DoorAction
import com.h9smartdrive.app.data.vehicle.DoorCommandPhase
import com.h9smartdrive.app.data.vehicle.DoorControlAvailability
import com.h9smartdrive.app.data.vehicle.DoorControlState
import com.h9smartdrive.app.data.vehicle.DoorGateReason
import com.h9smartdrive.app.data.vehicle.DoorSafetyPolicy
import com.h9smartdrive.app.data.update.AppUpdateState
import com.h9smartdrive.app.data.update.UpdatePhase
import com.h9smartdrive.app.data.vehicle.Reading
import com.h9smartdrive.app.data.vehicle.TireState
import com.h9smartdrive.app.data.vehicle.VehicleSnapshot
import com.h9smartdrive.app.data.weather.WeatherKind
import com.h9smartdrive.app.data.weather.WeatherState
import com.h9smartdrive.app.R
import com.h9smartdrive.app.MainActivity
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class CarScreen(
    val ar: String,
    val en: String,
    val icon: ImageVector,
) {
    HOME("الرئيسية", "Home", Icons.Rounded.Home),
    MAINTENANCE("المواعيد", "Appointments", Icons.Rounded.CalendarMonth),
    RADIO("الراديو", "Radio", Icons.Rounded.Radio),
    FOUR_BY_FOUR("4×4", "4×4", Icons.Rounded.Explore),
    APPS("التطبيقات", "Apps", Icons.Rounded.Apps),
    SETTINGS("الإعدادات", "Settings", Icons.Rounded.Settings),
}

@Composable
fun H9SmartDriveApp(viewModel: H9ViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val arabic = state.settings.language == "ar"
    var selected by remember { mutableStateOf(CarScreen.HOME) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    val activity = LocalActivity.current as? MainActivity
    LaunchedEffect(state.settings.fullscreenMode) {
        activity?.setFullscreenMode(state.settings.fullscreenMode)
    }

    H9AutomotiveTheme(darkTheme = state.settings.darkMode) {
        CompositionLocalProvider(
            LocalLayoutDirection provides if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr,
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = if (state.settings.fullscreenMode) {
                    WindowInsets(0, 0, 0, 0)
                } else {
                    WindowInsets.safeDrawing
                },
            ) { innerPadding ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = 36.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CarHeader(
                            screen = selected,
                            vehicle = state.vehicle,
                            update = state.update,
                            arabic = arabic,
                            use24HourClock = state.settings.use24HourClock,
                            fullscreenMode = state.settings.fullscreenMode,
                            darkMode = state.settings.darkMode,
                            onDarkModeChange = viewModel::setDarkMode,
                            onUpdateClick = { showUpdateDialog = true },
                        )
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        ) {
                            when (selected) {
                                CarScreen.HOME -> HomeLandscape(
                                    vehicle = state.vehicle,
                                    reminders = state.maintenance,
                                    weather = state.weather,
                                    arabic = arabic,
                                    use24HourClock = state.settings.use24HourClock,
                                    speedOffsetKph = state.settings.speedOffsetKph,
                                )
                                CarScreen.FOUR_BY_FOUR -> OffRoadLandscape(
                                    state.vehicle,
                                    arabic,
                                    state.settings.speedOffsetKph,
                                )
                                CarScreen.MAINTENANCE -> MaintenanceLandscape(
                                    vehicle = state.vehicle,
                                    reminders = state.maintenance,
                                    arabic = arabic,
                                    viewModel = viewModel,
                                )
                                CarScreen.RADIO -> LauncherLandscape(CarScreen.RADIO, arabic)
                                CarScreen.APPS -> AppsLandscape(arabic)
                                CarScreen.SETTINGS -> SettingsLandscape(state, arabic, viewModel)
                            }
                        }
                        CarNavigationBar(selected, arabic) { selected = it }
                    }
                }
            }
        }
        if (showUpdateDialog) {
            UpdateDialog(
                update = state.update,
                arabic = arabic,
                onDismiss = { showUpdateDialog = false },
                onDownload = viewModel::downloadUpdate,
                onInstall = viewModel::installUpdate,
                onRetry = viewModel::checkForUpdate,
            )
        }
    }
}

@Composable
private fun CarNavigationBar(current: CarScreen, arabic: Boolean, onSelect: (CarScreen) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(88.dp),
        shape = RoundedCornerShape(22.dp),
        color = H9Theme.colors.secondaryBackground,
        tonalElevation = 0.dp,
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CarScreen.entries.forEach { item ->
                val active = item == current
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelect(item) },
                    shape = RoundedCornerShape(18.dp),
                    color = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    contentColor = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            item.icon,
                            contentDescription = if (arabic) item.ar else item.en,
                            modifier = Modifier.size(28.dp),
                        )
                        Text(
                            if (arabic) item.ar else item.en,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CarHeader(
    screen: CarScreen,
    vehicle: VehicleSnapshot,
    update: AppUpdateState,
    arabic: Boolean,
    use24HourClock: Boolean,
    fullscreenMode: Boolean,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onUpdateClick: () -> Unit,
) {
    val time = rememberClockTime(use24HourClock, arabic)
    val connectivity = rememberSystemConnectivityState()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            Modifier.fillMaxWidth().height(76.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (screen == CarScreen.HOME) {
                Spacer(Modifier.weight(1f))
            } else {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (arabic) screen.ar else screen.en,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.semantics { heading() },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (screen == CarScreen.HOME || fullscreenMode) {
                    HeaderChip(Icons.Rounded.Thermostat, temperature(vehicle, arabic))
                    ConnectivityStatusIcon(
                        state = connectivity.wifi,
                        connectedIcon = Icons.Rounded.Wifi,
                        enabledIcon = Icons.Rounded.Wifi,
                        disabledIcon = Icons.Rounded.WifiOff,
                        connectedDescription = if (arabic) "الواي فاي متصل" else "Wi-Fi connected",
                        enabledDescription = if (arabic) "الواي فاي يعمل وغير متصل" else "Wi-Fi on, not connected",
                        disabledDescription = if (arabic) "الواي فاي متوقف" else "Wi-Fi off",
                    )
                    ConnectivityStatusIcon(
                        state = connectivity.bluetooth,
                        connectedIcon = Icons.Rounded.BluetoothConnected,
                        enabledIcon = Icons.Rounded.Bluetooth,
                        disabledIcon = Icons.Rounded.BluetoothDisabled,
                        connectedDescription = if (arabic) "البلوتوث متصل" else "Bluetooth connected",
                        enabledDescription = if (arabic) "البلوتوث يعمل وغير متصل" else "Bluetooth on, not connected",
                        disabledDescription = if (arabic) "البلوتوث متوقف" else "Bluetooth off",
                    )
                    Surface(
                        modifier = Modifier.size(76.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                    ) {
                        IconButton(onClick = {}) {
                            Icon(Icons.Rounded.Notifications, if (arabic) "التنبيهات" else "Notifications")
                        }
                    }
                    Text(time, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                }
                if (update.showUpdateIcon) {
                    Surface(
                        modifier = Modifier.size(76.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) {
                        IconButton(onClick = onUpdateClick) {
                            Icon(
                                Icons.Rounded.SystemUpdate,
                                if (arabic) "تحديث التطبيق متاح" else "App update available",
                            )
                        }
                    }
                }
                ThemeModeButton(
                    darkMode = darkMode,
                    arabic = arabic,
                    onClick = { onDarkModeChange(!darkMode) },
                )
            }
        }
    }
}

@Composable
private fun ThemeModeButton(darkMode: Boolean, arabic: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.size(76.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = if (darkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = if (darkMode) {
                    if (arabic) "تفعيل الوضع النهاري" else "Use light mode"
                } else {
                    if (arabic) "تفعيل الوضع الليلي" else "Use dark mode"
                },
            )
        }
    }
}

@Composable
private fun HeaderChip(icon: ImageVector, label: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Row(
            Modifier.heightIn(min = 48.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(icon, null, modifier = Modifier.size(22.dp))
            Text(label.toEnglishNumerals(), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ConnectivityStatusIcon(
    state: ConnectionState,
    connectedIcon: ImageVector,
    enabledIcon: ImageVector,
    disabledIcon: ImageVector,
    connectedDescription: String,
    enabledDescription: String,
    disabledDescription: String,
) {
    val connected = state == ConnectionState.CONNECTED
    val icon = when (state) {
        ConnectionState.CONNECTED -> connectedIcon
        ConnectionState.ENABLED -> enabledIcon
        ConnectionState.DISABLED,
        ConnectionState.UNAVAILABLE -> disabledIcon
    }
    val description = when (state) {
        ConnectionState.CONNECTED -> connectedDescription
        ConnectionState.ENABLED -> enabledDescription
        ConnectionState.DISABLED,
        ConnectionState.UNAVAILABLE -> disabledDescription
    }
    Surface(
        modifier = Modifier.size(48.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (connected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        contentColor = if (connected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, description, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun UpdateDialog(
    update: AppUpdateState,
    arabic: Boolean,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
    onInstall: () -> Unit,
    onRetry: () -> Unit,
) {
    val info = update.info
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.SystemUpdate, null) },
        title = {
            Text(
                if (arabic) "تحديث H9 Smart Drive" else "Update H9 Smart Drive",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (info != null) {
                    Text(
                        (if (arabic) "الإصدار ${info.versionName} · ${fileSize(info.sizeBytes, arabic)}"
                        else "Version ${info.versionName} · ${fileSize(info.sizeBytes, arabic)}").toEnglishNumerals(),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (info.releaseNotes.isNotBlank()) {
                        Text(
                            info.releaseNotes.take(900).toEnglishNumerals(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 9,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                when (update.phase) {
                    UpdatePhase.DOWNLOADING -> {
                        LinearProgressIndicator(
                            progress = { update.progressPercent / 100f },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            if (arabic) "جارٍ التنزيل والتحقق… ${update.progressPercent}%"
                            else "Downloading and verifying… ${update.progressPercent}%",
                        )
                    }
                    UpdatePhase.READY_TO_INSTALL -> Text(
                        if (arabic) "اكتمل التنزيل وتطابقت بصمة الملف والتوقيع."
                        else "Download, checksum, and signature verification passed.",
                    )
                    UpdatePhase.INSTALL_PERMISSION_REQUIRED -> Text(
                        (update.message ?: if (arabic) "اسمح بالتثبيت ثم حاول مرة أخرى" else "Allow installation, then try again").toEnglishNumerals(),
                        color = MaterialTheme.colorScheme.error,
                    )
                    UpdatePhase.FAILED -> Text(
                        (update.message ?: if (arabic) "تعذر إكمال التحديث" else "The update could not be completed").toEnglishNumerals(),
                        color = MaterialTheme.colorScheme.error,
                    )
                    UpdatePhase.CHECKING -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(Modifier.size(28.dp))
                        Text(if (arabic) "جارٍ فحص GitHub…" else "Checking GitHub…")
                    }
                    else -> Unit
                }
            }
        },
        confirmButton = {
            when (update.phase) {
                UpdatePhase.AVAILABLE -> Button(onClick = onDownload) {
                    Icon(Icons.Rounded.Download, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (arabic) "تنزيل التحديث" else "Download update")
                }
                UpdatePhase.READY_TO_INSTALL,
                UpdatePhase.INSTALL_PERMISSION_REQUIRED -> Button(onClick = onInstall) {
                    Icon(Icons.Rounded.SystemUpdate, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (arabic) "تثبيت" else "Install")
                }
                UpdatePhase.FAILED -> Button(onClick = onRetry) {
                    Text(if (arabic) "إعادة المحاولة" else "Try again")
                }
                else -> Unit
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (arabic) "لاحقاً" else "Later")
            }
        },
    )
}

@Composable
private fun HomeLandscape(
    vehicle: VehicleSnapshot,
    reminders: List<MaintenanceEntity>,
    weather: WeatherState,
    arabic: Boolean,
    use24HourClock: Boolean,
    speedOffsetKph: Int,
) {
    Column(Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                Modifier.fillMaxWidth().weight(1f).padding(end = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                    SpeedCluster(vehicle, arabic, speedOffsetKph, Modifier.weight(.25f))
                }
                VehicleStage(vehicle, arabic, Modifier.weight(.50f))
                CompositionLocalProvider(LocalLayoutDirection provides if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                    TimePrayerCluster(
                        vehicle = vehicle,
                        reminders = reminders,
                        weather = weather,
                        arabic = arabic,
                        use24HourClock = use24HourClock,
                        modifier = Modifier.weight(.25f),
                    )
                }
            }
        }
        OperationalMetrics(vehicle, arabic)
    }
}

@Composable
private fun SpeedCluster(
    vehicle: VehicleSnapshot,
    arabic: Boolean,
    speedOffsetKph: Int,
    modifier: Modifier = Modifier,
) {
    val gear = vehicle.gear.value ?: "—"
    val driveMode = vehicle.driveMode.value ?: "—"
    Column(
        modifier
            .fillMaxHeight()
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            if (arabic) "السرعة الحالية" else "CURRENT SPEED",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = if (arabic) 0.sp else 1.5.sp,
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                number(displaySpeedKph(vehicle.speedKph.value, vehicle.speedKph.source, speedOffsetKph), arabic),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 104.sp,
                    lineHeight = 108.sp,
                    fontWeight = FontWeight.Light,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                    fontFeatureSettings = "tnum",
                ),
            )
            Text(
                if (arabic) "كم/س" else "km/h",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 14.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        FuelReadout(vehicle, arabic)
        Spacer(Modifier.height(22.dp))
        Row(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .widthIn(max = 310.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            CompactDrivingStat(
                gear,
                if (arabic) "الناقل" else "Gear",
                gearStatusTone(gear).statusColor(),
            )
            CompactDrivingStat(
                driveMode,
                if (arabic) "الوضع" else "Mode",
                driveModeStatusTone(driveMode).statusColor(),
            )
            CompactDrivingStat(rpmThousands(vehicle.rpm.value), "RPM")
        }
    }
}

@Composable
private fun FuelReadout(vehicle: VehicleSnapshot, arabic: Boolean) {
    val fuelTone = fuelStatusTone(vehicle.fuelPercent.value)
    val fuelColor = fuelTone.statusColor()
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalGasStation,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (fuelTone == DrivingStatusTone.CRITICAL) {
                    fuelColor
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Text(
                if (arabic) "الوقود والمدى" else "FUEL & RANGE",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = if (arabic) 0.sp else 1.2.sp,
            )
        }
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                number(vehicle.fuelPercent.value, arabic),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 50.sp,
                    lineHeight = 54.sp,
                    fontWeight = FontWeight.Light,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                    fontFeatureSettings = "tnum",
                ),
                color = fuelColor,
            )
            Text(
                "%",
                style = MaterialTheme.typography.titleMedium,
                color = fuelColor,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
        Text(
            if (arabic) "المدى المتوقع ${valueWithUnit(vehicle.rangeKm, " كم", arabic)}" else "Estimated range ${valueWithUnit(vehicle.rangeKm, " km", arabic)}",
            style = MaterialTheme.typography.bodyMedium,
            color = if (fuelTone == DrivingStatusTone.CRITICAL) fuelColor else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun rpmThousands(rpm: Int?): String = rpm?.let {
    String.format(Locale.US, "%.1f", it / 1_000.0)
} ?: "—"

@Composable
private fun CompactDrivingStat(
    value: String,
    label: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            value.toEnglishNumerals(),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                fontFeatureSettings = "tnum",
            ),
            color = valueColor,
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DrivingStatusTone.statusColor(): Color = when (this) {
    DrivingStatusTone.DEFAULT -> MaterialTheme.colorScheme.onSurface
    DrivingStatusTone.SUCCESS -> H9Theme.colors.success
    DrivingStatusTone.CRITICAL -> H9Theme.colors.critical
}

@Composable
private fun TirePressureTone.color(): Color = when (this) {
    TirePressureTone.WARNING -> H9Theme.colors.warning
    TirePressureTone.CRITICAL -> H9Theme.colors.critical
    TirePressureTone.NORMAL -> MaterialTheme.colorScheme.onSurface
    TirePressureTone.UNAVAILABLE -> MaterialTheme.colorScheme.onSurfaceVariant
}

private fun TirePressureTone.label(arabic: Boolean): String? = when (this) {
    TirePressureTone.WARNING -> if (arabic) "ضغط منخفض" else "Low pressure"
    TirePressureTone.CRITICAL -> if (arabic) "ضغط حرج" else "Critical pressure"
    TirePressureTone.NORMAL -> if (arabic) "ضغط طبيعي" else "Normal pressure"
    TirePressureTone.UNAVAILABLE -> null
}

@Composable
private fun VehicleStage(vehicle: VehicleSnapshot, arabic: Boolean, modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier
                .fillMaxHeight()
                .clip(RoundedCornerShape(34.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            H9Theme.colors.ambient.copy(alpha = .72f),
                            H9Theme.colors.ambient.copy(alpha = .22f),
                            Color.Transparent,
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.h9_vehicle_hero),
                contentDescription = if (arabic) "سيارة Haval H9 بيضاء" else "White Haval H9 vehicle",
                modifier = Modifier.fillMaxWidth(.94f).aspectRatio(1.70f),
                contentScale = ContentScale.Fit,
            )
            CompassOverlay(
                heading = vehicle.headingDegrees.value,
                arabic = arabic,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = maxHeight * .02f),
            )
            TireFloatingLabel(
                position = if (arabic) "الأمامي الأيمن" else "Front right",
                pressure = vehicle.tires.frontRightPsi,
                temperature = vehicle.tires.frontRightTempC,
                arabic = arabic,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .width(128.dp)
                    .offset(x = maxWidth * .00f, y = maxHeight * .66f),
            )
            TireFloatingLabel(
                position = if (arabic) "الأمامي الأيسر" else "Front left",
                pressure = vehicle.tires.frontLeftPsi,
                temperature = vehicle.tires.frontLeftTempC,
                arabic = arabic,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .width(128.dp)
                    .offset(x = maxWidth * .38f, y = maxHeight * .78f),
            )
            TireFloatingLabel(
                position = if (arabic) "الخلفي الأيمن" else "Rear right",
                pressure = vehicle.tires.rearRightPsi,
                temperature = vehicle.tires.rearRightTempC,
                arabic = arabic,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .width(128.dp)
                    .offset(x = maxWidth * .62f, y = maxHeight * .66f),
            )
            TireFloatingLabel(
                position = if (arabic) "الخلفي الأيسر" else "Rear left",
                pressure = vehicle.tires.rearLeftPsi,
                temperature = vehicle.tires.rearLeftTempC,
                arabic = arabic,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .width(128.dp)
                    .offset(x = maxWidth * .82f, y = maxHeight * .56f),
            )
        }
    }
}

@Composable
private fun CompassOverlay(
    heading: Float?,
    arabic: Boolean,
    modifier: Modifier = Modifier,
) {
    val northRotation = animatedNorthRotation(heading)
    val direction = directionName(heading, arabic)
    val degree = heading?.let { "${number(normalizeHeading(it), arabic, 0)}°" } ?: "—"
    Column(
        modifier
            .width(136.dp)
            .semantics {
                contentDescription = if (arabic) {
                    "البوصلة، $degree، $direction"
                } else {
                    "Compass, $degree, $direction"
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Navigation,
            contentDescription = null,
            modifier = Modifier
                .size(34.dp)
                .rotate(northRotation),
            tint = if (heading == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
        )
        Text(
            degree,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
        )
        Text(
            direction,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun animatedNorthRotation(heading: Float?): Float {
    val normalizedHeading = heading?.let(::normalizeHeading)
    var continuousHeading by remember {
        mutableFloatStateOf(normalizedHeading ?: 0f)
    }
    LaunchedEffect(normalizedHeading) {
        if (normalizedHeading != null) {
            continuousHeading += shortestHeadingDelta(continuousHeading, normalizedHeading)
        }
    }
    return animateFloatAsState(
        targetValue = -continuousHeading,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
            visibilityThreshold = .5f,
        ),
        label = "north indicator",
    ).value
}

private fun normalizeHeading(heading: Float): Float = ((heading % 360f) + 360f) % 360f

private fun shortestHeadingDelta(from: Float, to: Float): Float {
    val normalizedFrom = normalizeHeading(from)
    return ((to - normalizedFrom + 540f) % 360f) - 180f
}

@Composable
private fun TireFloatingLabel(
    position: String,
    pressure: Reading<Double>,
    temperature: Reading<Double>,
    arabic: Boolean,
    modifier: Modifier = Modifier,
) {
    val pressureTone = tirePressureTone(pressure.value)
    val pressureColor = pressureTone.color()
    val stateDescription = pressureTone.label(arabic)
    Column(
        modifier.semantics {
            contentDescription = buildString {
                append(position)
                append("، ")
                append(number(pressure.value, arabic, 1))
                append(" PSI")
                stateDescription?.let {
                    append("، ")
                    append(it)
                }
            }
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Text(
            position,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Medium,
                lineHeight = 16.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                number(pressure.value, arabic, 1),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.SemiBold,
                ),
                color = pressureColor,
            )
            Text("psi", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 3.dp))
        }
        Text(
            valueWithUnit(temperature, "°C", arabic),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun TimePrayerCluster(
    vehicle: VehicleSnapshot,
    reminders: List<MaintenanceEntity>,
    weather: WeatherState,
    arabic: Boolean,
    use24HourClock: Boolean,
    modifier: Modifier = Modifier,
) {
    val prayer = rememberPrayerStatus(vehicle, arabic)
    val nowMillis = rememberCurrentTimeMillis()
    val time = rememberClockTime(use24HourClock, arabic)
    val hour = remember(nowMillis / 60_000L) {
        java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }.get(java.util.Calendar.HOUR_OF_DAY)
    }
    val odometerKm = vehicle.odometerKm.value?.toInt()
    val dueTasks = remember(reminders, nowMillis / 60_000L, odometerKm) {
        reminders.dashboardDueTasks(nowMillis, odometerKm)
    }
    Column(
        modifier
            .fillMaxHeight()
            .padding(start = 8.dp, end = 18.dp, top = 20.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            when {
                arabic && hour < 12 -> "صباح الخير"
                arabic -> "مساء الخير"
                hour < 12 -> "Good morning"
                else -> "Good evening"
            },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            time,
            style = MaterialTheme.typography.displayMedium.copy(
                fontSize = 70.sp,
                lineHeight = 72.sp,
                fontWeight = FontWeight.Light,
                fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                fontFeatureSettings = "tnum",
            ),
        )
        Text(
            prayer.hijriDate,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            prayer.gregorianDate,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Spacer(Modifier.height(18.dp))
        Text(
            weatherCity(weather, arabic),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(5.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                prayer.prayerName ?: prayer.headline,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (prayer.isPostAdhan) H9Theme.colors.warning else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            prayer.prayerTime?.let { prayerTime ->
                Text(
                    prayerTime,
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Text(
            prayer.timingText ?: prayer.supporting,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(16.dp))
        WeatherTemperature(vehicle, weather, arabic)
        Spacer(Modifier.height(16.dp))
        DueTasksSummary(dueTasks, arabic)
    }
}

@Composable
private fun WeatherTemperature(vehicle: VehicleSnapshot, weather: WeatherState, arabic: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            vehicle.outsideTempC.value?.let { "${number(it, arabic, 0)}°" } ?: "—°",
            style = MaterialTheme.typography.displayMedium.copy(
                fontSize = 68.sp,
                lineHeight = 70.sp,
                fontWeight = FontWeight.Light,
                fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                fontFeatureSettings = "tnum",
            ),
        )
        Spacer(Modifier.width(8.dp))
        Meteocon(
            weather = weather,
            arabic = arabic,
            modifier = Modifier.size(74.dp),
        )
    }
}

@Composable
private fun Meteocon(weather: WeatherState, arabic: Boolean, modifier: Modifier = Modifier) {
    if (weather.kind == WeatherKind.UNKNOWN) {
        Icon(
            imageVector = Icons.Rounded.Cloud,
            contentDescription = weatherDescription(weather.kind, arabic),
            modifier = modifier.padding(12.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    val context = LocalContext.current
    val resource = weatherIconResource(weather.kind, weather.isDay)
    val drawable = remember(resource) {
        PictureDrawable(SVG.getFromResource(context, resource).renderToPicture())
    }
    AndroidView(
        modifier = modifier.semantics {
            contentDescription = weatherDescription(weather.kind, arabic)
        },
        factory = { imageContext ->
            ImageView(imageContext).apply {
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            }
        },
        update = { imageView -> imageView.setImageDrawable(drawable) },
    )
}

@Composable
private fun DueTasksSummary(tasks: List<MaintenanceEntity>, arabic: Boolean) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            if (arabic) "مهامي" else "My tasks",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        if (tasks.isEmpty()) {
            Text(
                if (arabic) "لا توجد مهام مستحقة" else "No tasks due",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            tasks.forEach { task ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("•", color = H9Theme.colors.warning, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        task.title,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun weatherCity(weather: WeatherState, arabic: Boolean): String = if (arabic) {
    weather.cityAr.ifBlank { "بانتظار تحديد المدينة" }
} else {
    weather.cityEn.ifBlank { "Locating city" }
}

private fun weatherDescription(kind: WeatherKind, arabic: Boolean): String = when (kind) {
    WeatherKind.CLEAR -> if (arabic) "الطقس صافٍ" else "Clear weather"
    WeatherKind.MOSTLY_CLEAR -> if (arabic) "الطقس غالبًا صافٍ" else "Mostly clear"
    WeatherKind.PARTLY_CLOUDY -> if (arabic) "غائم جزئيًا" else "Partly cloudy"
    WeatherKind.OVERCAST -> if (arabic) "غائم" else "Overcast"
    WeatherKind.FOG -> if (arabic) "ضباب" else "Fog"
    WeatherKind.DRIZZLE -> if (arabic) "رذاذ" else "Drizzle"
    WeatherKind.RAIN -> if (arabic) "أمطار" else "Rain"
    WeatherKind.SLEET -> if (arabic) "مطر متجمد" else "Sleet"
    WeatherKind.SNOW -> if (arabic) "ثلوج" else "Snow"
    WeatherKind.THUNDERSTORM -> if (arabic) "عاصفة رعدية" else "Thunderstorm"
    WeatherKind.UNKNOWN -> if (arabic) "حالة الطقس غير متاحة" else "Weather unavailable"
}

private fun weatherIconResource(kind: WeatherKind, isDay: Boolean): Int = when (kind) {
    WeatherKind.CLEAR -> if (isDay) R.raw.meteocon_clear_day else R.raw.meteocon_clear_night
    WeatherKind.MOSTLY_CLEAR -> if (isDay) R.raw.meteocon_mostly_clear_day else R.raw.meteocon_mostly_clear_night
    WeatherKind.PARTLY_CLOUDY -> if (isDay) R.raw.meteocon_partly_cloudy_day else R.raw.meteocon_partly_cloudy_night
    WeatherKind.OVERCAST -> if (isDay) R.raw.meteocon_overcast_day else R.raw.meteocon_overcast_night
    WeatherKind.FOG -> if (isDay) R.raw.meteocon_fog_day else R.raw.meteocon_fog_night
    WeatherKind.DRIZZLE -> R.raw.meteocon_drizzle
    WeatherKind.RAIN -> R.raw.meteocon_rain
    WeatherKind.SLEET -> R.raw.meteocon_sleet
    WeatherKind.SNOW -> R.raw.meteocon_snow
    WeatherKind.THUNDERSTORM -> if (isDay) R.raw.meteocon_thunderstorms_day else R.raw.meteocon_thunderstorms_night
    WeatherKind.UNKNOWN -> R.raw.meteocon_not_available
}

@Composable
private fun OperationalMetrics(vehicle: VehicleSnapshot, arabic: Boolean) {
    Box(
        modifier = Modifier.fillMaxWidth().height(84.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier
                .widthIn(max = 1160.dp)
                .fillMaxWidth()
                .height(84.dp)
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OperationalMetric(Icons.Rounded.Route, if (arabic) "مسافة الرحلة" else "Trip", valueWithUnit(vehicle.currentTripKm, if (arabic) " كم" else " km", arabic, 1), Modifier.weight(1f))
            VerticalDivider()
            OperationalMetric(Icons.Rounded.LocalGasStation, if (arabic) "متوسط الاستهلاك" else "Average", valueWithUnit(vehicle.averageFuelConsumptionL100Km, if (arabic) " ل/100كم" else " L/100km", arabic, 1), Modifier.weight(1f))
            VerticalDivider()
            OperationalMetric(Icons.Rounded.Thermostat, if (arabic) "حرارة المحرك" else "Engine temp", valueWithUnit(vehicle.engineTempC, "°C", arabic), Modifier.weight(1f))
            VerticalDivider()
            OperationalMetric(Icons.Rounded.BatteryChargingFull, if (arabic) "البطارية" else "Battery", valueWithUnit(vehicle.batteryVoltage, " V", arabic, 1), Modifier.weight(1f))
            VerticalDivider()
            OperationalMetric(Icons.Rounded.Speed, if (arabic) "المسافة المقطوعة الكلية" else "Total distance", valueWithUnit(vehicle.odometerKm, if (arabic) " كم" else " km", arabic, 0), Modifier.weight(1f))
        }
    }
}

@Composable
private fun OperationalMetric(icon: ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Icon(icon, null, modifier = Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value.toEnglishNumerals(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                    fontFeatureSettings = "tnum",
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun VerticalDivider() {
    Box(Modifier.width(1.dp).height(38.dp).background(H9Theme.colors.divider))
}

@Composable
private fun SpeedHero(vehicle: VehicleSnapshot, arabic: Boolean, modifier: Modifier = Modifier) {
    val prayer = rememberPrayerStatus(vehicle, arabic)
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (arabic) "السرعة" else "Speed", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                Text(sourceName(vehicle.speedKph.source, arabic), style = MaterialTheme.typography.labelLarge)
            }
            Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.Bottom) {
                Text(
                    number(vehicle.speedKph.value, arabic),
                    fontSize = 112.sp,
                    lineHeight = 112.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(if (arabic) "كم/س" else "km/h", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 14.dp))
            }
            PrayerSummary(prayer)
            LinearProgressIndicator(
                progress = { ((vehicle.speedKph.value ?: 0.0) / 200.0).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(12.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                HeroStat(vehicle.gear.value ?: "—", if (arabic) "الناقل" else "Gear")
                HeroStat(number(vehicle.rpm.value, arabic), if (arabic) "دورة/د" else "RPM")
                HeroStat(vehicle.driveMode.value ?: "—", if (arabic) "الوضع" else "Mode")
            }
        }
    }
}

@Composable
private fun PrayerSummary(prayer: PrayerStatusUi) {
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(H9Theme.colors.divider))
        Spacer(Modifier.height(6.dp))
        Text(
            prayer.hijriDate,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            prayer.gregorianDate,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            prayer.headline,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (prayer.isPostAdhan) H9Theme.colors.warning else MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            prayer.supporting,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun VehicleStatusPane(
    vehicle: VehicleSnapshot,
    doorControl: DoorControlState,
    arabic: Boolean,
    onDoorAction: (DoorAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    InfoPane(modifier, if (arabic) "حالة المركبة" else "Vehicle status") {
        MetricRow(Icons.Rounded.LocalGasStation, if (arabic) "الوقود" else "Fuel", valueWithUnit(vehicle.fuelPercent, "%", arabic), valueWithUnit(vehicle.rangeKm, if (arabic) " كم" else " km", arabic))
        MetricRow(Icons.Rounded.Thermostat, if (arabic) "المحرك" else "Engine", valueWithUnit(vehicle.engineTempC, "°", arabic), if (arabic) "طبيعي" else "Normal")
        MetricRow(Icons.Rounded.BatteryChargingFull, if (arabic) "البطارية" else "Battery", valueWithUnit(vehicle.batteryVoltage, "V", arabic, 1), if (arabic) "مستقرة" else "Stable")
        MetricRow(Icons.Rounded.TireRepair, if (arabic) "الإطارات" else "Tires", averageTire(vehicle.tires, arabic), if (arabic) "متوازنة" else "Balanced")
        Spacer(Modifier.weight(1f))
        DoorControlCard(vehicle, doorControl, arabic, onDoorAction)
    }
}

@Composable
private fun DoorControlCard(
    vehicle: VehicleSnapshot,
    control: DoorControlState,
    arabic: Boolean,
    onAction: (DoorAction) -> Unit,
) {
    val blocked = DoorSafetyPolicy.evaluate(vehicle, control)
    val enabled = blocked == null
    val status = when (control.locked) {
        true -> if (arabic) "الأبواب مقفلة" else "Doors locked"
        false -> if (arabic) "الأبواب غير مقفلة" else "Doors unlocked"
        null -> if (arabic) "التحكم بالأبواب" else "Door control"
    }
    val detail = when (control.phase) {
        DoorCommandPhase.SENDING -> if (arabic) "جارٍ انتظار تأكيد السيارة…" else "Waiting for vehicle confirmation…"
        DoorCommandPhase.SUCCEEDED -> if (arabic) "أكد نظام السيارة تنفيذ الأمر" else "Vehicle confirmed the command"
        DoorCommandPhase.FAILED -> control.lastGateReason?.let { doorGateText(it, arabic) }
            ?: control.detail
            ?: if (arabic) "تعذر تنفيذ الأمر" else "Command failed"
        DoorCommandPhase.IDLE -> blocked?.let { doorGateText(it, arabic, control.availability) }
            ?: if (arabic) "متاح فقط عند التوقف ووضع P" else "Available only while stopped in Park"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = H9Theme.colors.secondaryBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(status, fontWeight = FontWeight.SemiBold)
                    Text(
                vehicle.doorStatus.value?.toEnglishNumerals()?.let {
                            if (arabic) "حالة السيارة: $it" else "Vehicle status: $it"
                        } ?: detail.toEnglishNumerals(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (control.phase == DoorCommandPhase.SENDING) {
                    CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
                } else {
                    Icon(if (control.locked == false) Icons.Rounded.LockOpen else Icons.Rounded.Lock, null)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onAction(DoorAction.LOCK) },
                    enabled = enabled,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                ) {
                    Icon(Icons.Rounded.Lock, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (arabic) "قفل" else "Lock")
                }
                FilledTonalButton(
                    onClick = { onAction(DoorAction.UNLOCK) },
                    enabled = enabled,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                ) {
                    Icon(Icons.Rounded.LockOpen, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (arabic) "فتح" else "Unlock")
                }
            }
            if (vehicle.doorStatus.value != null) {
                Text(
                    detail.toEnglishNumerals(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun DoorActionConfirmationDialog(
    action: DoorAction,
    arabic: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val locking = action == DoorAction.LOCK
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(if (locking) Icons.Rounded.Lock else Icons.Rounded.LockOpen, null) },
        title = {
            Text(
                if (arabic) {
                    if (locking) "تأكيد قفل الأبواب" else "تأكيد فتح الأبواب"
                } else if (locking) "Confirm door lock" else "Confirm door unlock",
            )
        },
        text = {
            Text(
                if (arabic) {
                    if (locking) {
                        "سيُرسل أمر القفل مرة واحدة إلى نظام السيارة الرسمي. تأكد أن السيارة متوقفة وفي وضع P."
                    } else {
                        "سيؤدي ذلك إلى فتح أقفال جميع الأبواب. تأكد من أمان محيط السيارة وأنها متوقفة وفي وضع P."
                    }
                } else if (locking) {
                    "One lock command will be sent through the official vehicle API. Confirm the vehicle is stopped and in Park."
                } else {
                    "This will unlock all doors. Check the vehicle surroundings and confirm it is stopped and in Park."
                },
            )
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text(if (arabic) "تأكيد" else "Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (arabic) "إلغاء" else "Cancel")
            }
        },
    )
}

private fun doorGateText(
    reason: DoorGateReason,
    arabic: Boolean,
    availability: DoorControlAvailability? = null,
): String = if (arabic) {
    when (reason) {
        DoorGateReason.CONTROL_UNAVAILABLE -> when (availability) {
            DoorControlAvailability.CHECKING -> "جارٍ فحص واجهة التحكم الرسمية"
            DoorControlAvailability.NO_PERMISSION -> "يتطلب تفويض GWM لصلاحية التحكم بالأبواب"
            DoorControlAvailability.READ_ONLY -> "نظام السيارة يتيح حالة الأبواب للقراءة فقط"
            DoorControlAvailability.PROPERTY_UNAVAILABLE -> "خاصية قفل الأبواب غير متاحة على هذا النظام"
            else -> "واجهة التحكم الرسمية غير متاحة"
        }
        DoorGateReason.COMMAND_IN_PROGRESS -> "يوجد أمر قيد التنفيذ"
        DoorGateReason.DEMO_MODE -> "التحكم معطل في الوضع التجريبي"
        DoorGateReason.SPEED_UNAVAILABLE -> "بانتظار قراءة سرعة موثوقة"
        DoorGateReason.SPEED_STALE -> "قراءة السرعة قديمة؛ انتظر تحديث البيانات"
        DoorGateReason.VEHICLE_MOVING -> "يتطلب توقف السيارة بالكامل"
        DoorGateReason.GEAR_UNAVAILABLE -> "بانتظار قراءة ناقل الحركة"
        DoorGateReason.GEAR_STALE -> "قراءة ناقل الحركة قديمة؛ انتظر تحديث البيانات"
        DoorGateReason.NOT_IN_PARK -> "ضع ناقل الحركة على P أولاً"
    }
} else {
    when (reason) {
        DoorGateReason.CONTROL_UNAVAILABLE -> when (availability) {
            DoorControlAvailability.CHECKING -> "Checking the official control interface"
            DoorControlAvailability.NO_PERMISSION -> "GWM authorization for door control is required"
            DoorControlAvailability.READ_ONLY -> "The vehicle exposes door status as read-only"
            DoorControlAvailability.PROPERTY_UNAVAILABLE -> "Door lock control is unavailable on this system"
            else -> "The official control interface is unavailable"
        }
        DoorGateReason.COMMAND_IN_PROGRESS -> "A command is already in progress"
        DoorGateReason.DEMO_MODE -> "Control is disabled in demo mode"
        DoorGateReason.SPEED_UNAVAILABLE -> "Waiting for a trusted speed reading"
        DoorGateReason.SPEED_STALE -> "Speed data is stale; wait for an update"
        DoorGateReason.VEHICLE_MOVING -> "The vehicle must be fully stopped"
        DoorGateReason.GEAR_UNAVAILABLE -> "Waiting for a gear reading"
        DoorGateReason.GEAR_STALE -> "Gear data is stale; wait for an update"
        DoorGateReason.NOT_IN_PARK -> "Shift to Park first"
    }
}

@Composable
private fun OffRoadLandscape(vehicle: VehicleSnapshot, arabic: Boolean, speedOffsetKph: Int) {
    val textDirection = LocalLayoutDirection.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            val chassisModifier = Modifier.weight(1.2f)
            val telemetryModifier = Modifier.weight(.8f)
            CompositionLocalProvider(LocalLayoutDirection provides textDirection) {
                DrivetrainPane(vehicle, arabic, chassisModifier)
            }
            CompositionLocalProvider(LocalLayoutDirection provides textDirection) {
                OffRoadTelemetryPane(vehicle, arabic, speedOffsetKph, telemetryModifier)
            }
        }
    }
}

@Composable
private fun CompassHero(
    vehicle: VehicleSnapshot,
    arabic: Boolean,
    speedOffsetKph: Int,
    modifier: Modifier = Modifier,
) {
    val northRotation = animatedNorthRotation(vehicle.headingDegrees.value)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(32.dp),
        color = H9Theme.colors.secondaryBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                if (arabic) "البوصلة" else "Compass",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth().semantics { heading() },
            )
            Surface(
                modifier = Modifier.size(220.dp),
                shape = RoundedCornerShape(48.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        Icons.Rounded.Navigation,
                        null,
                        modifier = Modifier.size(58.dp).rotate(northRotation),
                    )
                    Text(
                        vehicle.headingDegrees.value?.let { "${number(normalizeHeading(it), arabic)}°" } ?: "—",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(directionName(vehicle.headingDegrees.value, arabic), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        sourceName(vehicle.headingDegrees.source, arabic),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                HeroStat(valueWithUnit(vehicle.altitudeMeters, if (arabic) " م" else " m", arabic), if (arabic) "الارتفاع" else "Altitude")
                HeroStat(
                    displaySpeedKph(vehicle.speedKph.value, vehicle.speedKph.source, speedOffsetKph)?.let {
                        "${number(it, arabic)}${if (arabic) " كم/س" else " km/h"}"
                    } ?: "—",
                    if (arabic) "السرعة" else "Speed",
                )
                HeroStat(vehicle.fourWheelDrive.value ?: "—", if (arabic) "الدفع" else "Drive")
            }
        }
    }
}

@Composable
private fun ReadinessPane(vehicle: VehicleSnapshot, arabic: Boolean, modifier: Modifier = Modifier) {
    InfoPane(modifier, if (arabic) "جاهزية المركبة" else "Vehicle readiness") {
        MetricRow(Icons.Rounded.TireRepair, if (arabic) "الإطارات" else "Tires", averageTire(vehicle.tires, arabic), if (arabic) "مناسبة" else "Ready")
        MetricRow(Icons.Rounded.Speed, if (arabic) "الميلان" else "Tilt", "—° / —°", if (arabic) "بانتظار المستشعر" else "Sensor pending")
        MetricRow(Icons.Rounded.LocalGasStation, if (arabic) "الوقود" else "Fuel", valueWithUnit(vehicle.fuelPercent, "%", arabic), valueWithUnit(vehicle.rangeKm, if (arabic) " كم" else " km", arabic))
        MetricRow(Icons.Rounded.DirectionsCar, if (arabic) "الدفع" else "Drive", vehicle.fourWheelDrive.value ?: "—", if (arabic) "مفعّل" else "Active")
        Spacer(Modifier.weight(1f))
        Text(
            if (arabic) "معلومات مختصرة لتقليل التشتيت أثناء الحركة" else "Short, glanceable information reduces distraction",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun WaypointsPane(arabic: Boolean, modifier: Modifier = Modifier) {
    InfoPane(modifier, if (arabic) "نقاط المسار" else "Waypoints") {
        Waypoint(Icons.Rounded.Flag, if (arabic) "البداية" else "Start", if (arabic) "0.0 كم" else "0.0 km")
        Waypoint(Icons.Rounded.LocationOn, if (arabic) "المخيم" else "Camp", if (arabic) "12.4 كم" else "12.4 km")
        Waypoint(Icons.Rounded.WaterDrop, if (arabic) "الماء" else "Water", if (arabic) "21.8 كم" else "21.8 km")
        Spacer(Modifier.weight(1f))
        PrimaryAction(Icons.Rounded.Route, if (arabic) "بدء المسار" else "Start trail") {}
    }
}

@Composable
private fun DrivetrainPane(
    vehicle: VehicleSnapshot,
    arabic: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(32.dp),
        color = H9Theme.colors.secondaryBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 18.dp)) {
            Text(
                if (arabic) "منظومة الدفع" else "Drivetrain",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.TopStart).semantics { heading() },
            )
            Text(
                if (arabic) "عرض حي للقراءة فقط" else "Live read-only status",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.TopEnd),
            )

            val imageHeightFraction = if (maxHeight < 660.dp) .84f else .90f
            val grayscale = remember { ColorMatrix().apply { setToSaturation(0f) } }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                BoxWithConstraints(
                    Modifier
                        .fillMaxHeight(imageHeightFraction)
                        .aspectRatio(745f / 1425f)
                        .align(Alignment.BottomCenter),
                ) {
                    Image(
                        painter = painterResource(R.drawable.h9_drivetrain_chassis),
                        contentDescription = if (arabic) "مخطط شاصي ونظام دفع رباعي" else "Four-wheel-drive chassis diagram",
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.colorMatrix(grayscale),
                        modifier = Modifier.fillMaxSize(),
                    )

                    SteeringAngleGauge(
                        reading = vehicle.steeringAngleDeg,
                        arabic = arabic,
                        modifier = Modifier
                            .width(238.dp)
                            .height(128.dp)
                            .offset(x = maxWidth * .50f - 119.dp, y = maxHeight * .065f - 48.dp),
                    )

                    DifferentialStatusIndicator(
                        label = if (arabic) "أمامي" else "Front",
                        reading = vehicle.frontDifferentialLocked,
                        arabic = arabic,
                        modifier = drivetrainAnchor(maxWidth, maxHeight, .50f, .21f, 86.dp, 64.dp),
                    )
                    DifferentialStatusIndicator(
                        label = if (arabic) "أوسط" else "Center",
                        reading = vehicle.centerDifferentialLocked,
                        arabic = arabic,
                        modifier = drivetrainAnchor(maxWidth, maxHeight, .54f, .47f, 86.dp, 64.dp),
                    )
                    DifferentialStatusIndicator(
                        label = if (arabic) "خلفي" else "Rear",
                        reading = vehicle.rearDifferentialLocked,
                        arabic = arabic,
                        modifier = drivetrainAnchor(maxWidth, maxHeight, .52f, .82f, 86.dp, 64.dp),
                    )

                    TirePressureOverlay(
                        if (arabic) "أمامي يسار" else "Front left",
                        vehicle.tires.frontLeftPsi,
                        arabic,
                        drivetrainAnchor(maxWidth, maxHeight, .10f, .23f, 94.dp, 48.dp),
                    )
                    TirePressureOverlay(
                        if (arabic) "أمامي يمين" else "Front right",
                        vehicle.tires.frontRightPsi,
                        arabic,
                        drivetrainAnchor(maxWidth, maxHeight, .90f, .23f, 94.dp, 48.dp),
                    )
                    TirePressureOverlay(
                        if (arabic) "خلفي يسار" else "Rear left",
                        vehicle.tires.rearLeftPsi,
                        arabic,
                        drivetrainAnchor(maxWidth, maxHeight, .10f, .82f, 94.dp, 48.dp),
                    )
                    TirePressureOverlay(
                        if (arabic) "خلفي يمين" else "Rear right",
                        vehicle.tires.rearRightPsi,
                        arabic,
                        drivetrainAnchor(maxWidth, maxHeight, .90f, .82f, 94.dp, 48.dp),
                    )
                }
            }
        }
    }
}

private fun drivetrainAnchor(
    maxWidth: androidx.compose.ui.unit.Dp,
    maxHeight: androidx.compose.ui.unit.Dp,
    xFraction: Float,
    yFraction: Float,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
): Modifier = Modifier
    .width(width)
    .height(height)
    .offset(x = maxWidth * xFraction - width / 2, y = maxHeight * yFraction - height / 2)

@Composable
private fun DifferentialStatusIndicator(
    label: String,
    reading: Reading<Boolean>,
    arabic: Boolean,
    modifier: Modifier = Modifier,
) {
    val stateColor = when (reading.value) {
        true -> H9Theme.colors.success
        false -> MaterialTheme.colorScheme.onSurfaceVariant
        null -> MaterialTheme.colorScheme.outline
    }
    val stateText = when (reading.value) {
        true -> if (arabic) "مقفل" else "Locked"
        false -> if (arabic) "مفتوح" else "Open"
        null -> if (arabic) "غير متاح" else "Unavailable"
    }
    val icon = when (reading.value) {
        true -> Icons.Rounded.Lock
        false -> Icons.Rounded.LockOpen
        null -> Icons.Rounded.Remove
    }
    Surface(
        modifier = modifier.border(1.dp, stateColor, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = H9Theme.colors.secondaryBackground,
        contentColor = stateColor,
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(icon, null, modifier = Modifier.size(18.dp))
                Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }
            Text(stateText, style = MaterialTheme.typography.labelSmall, color = stateColor, maxLines = 1)
        }
    }
}

@Composable
private fun TirePressureOverlay(
    label: String,
    pressure: Reading<Double>,
    arabic: Boolean,
    modifier: Modifier = Modifier,
) {
    val color = tirePressureTone(pressure.value).color()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = H9Theme.colors.secondaryBackground,
        contentColor = color,
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                pressure.value?.let { "${number(it, arabic, 1)} PSI" } ?: "—",
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                color = color,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SteeringAngleGauge(
    reading: Reading<Double>,
    arabic: Boolean,
    modifier: Modifier = Modifier,
) {
    val value = reading.value
    val target = value?.coerceIn(-1_080.0, 1_080.0)?.toFloat() ?: 0f
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "offRoadSteering",
    )
    val indicatorColor = if (value == null) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary
    val dividerColor = H9Theme.colors.divider
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant
    Surface(modifier = modifier, shape = RoundedCornerShape(22.dp), color = H9Theme.colors.secondaryBackground) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                if (arabic) "زاوية المقود" else "Steering wheel angle",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Canvas(Modifier.fillMaxWidth().height(57.dp)) {
                val center = Offset(size.width / 2f, size.height * .92f)
                val radius = minOf(size.width * .38f, size.height * .82f)
                drawArc(
                    color = dividerColor,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
                listOf(-70f, -35f, 0f, 35f, 70f).forEach { tick ->
                    val radians = (270f + tick) * PI.toFloat() / 180f
                    val outer = Offset(center.x + cos(radians) * radius, center.y + sin(radians) * radius)
                    val inner = Offset(center.x + cos(radians) * (radius - 8.dp.toPx()), center.y + sin(radians) * (radius - 8.dp.toPx()))
                    drawLine(tickColor, inner, outer, 1.5.dp.toPx(), StrokeCap.Round)
                }
                if (value != null) {
                    val radians = (270f + (animated / 1_080f) * 70f) * PI.toFloat() / 180f
                    val end = Offset(center.x + cos(radians) * (radius - 5.dp.toPx()), center.y + sin(radians) * (radius - 5.dp.toPx()))
                    drawLine(indicatorColor, center, end, 3.dp.toPx(), StrokeCap.Round)
                    drawCircle(indicatorColor, 4.dp.toPx(), center)
                }
            }
            Text(
                value?.let { String.format(Locale.US, "%+.0f°", it).toEnglishNumerals() } ?: "—",
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = indicatorColor,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun OffRoadTelemetryPane(
    vehicle: VehicleSnapshot,
    arabic: Boolean,
    speedOffsetKph: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(32.dp),
        color = H9Theme.colors.secondaryBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 18.dp)) {
            val compact = maxHeight < 690.dp
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
            ) {
                Text(
                    if (arabic) "بيانات الطرق الوعرة" else "Off-road data",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() },
                )
                OffRoadCompass(vehicle, arabic, compact)
                Spacer(Modifier.fillMaxWidth().height(1.dp).background(H9Theme.colors.divider))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OffRoadAngleReadout(
                        if (arabic) "الميل الطولي" else "Pitch",
                        vehicle.pitchAngleDeg,
                        arabic,
                        Modifier.weight(1f),
                    )
                    OffRoadAngleReadout(
                        if (arabic) "الميل الجانبي" else "Roll",
                        vehicle.rollAngleDeg,
                        arabic,
                        Modifier.weight(1f),
                    )
                }
                OffRoadMetricRow(
                    Icons.Rounded.Navigation,
                    if (arabic) "الارتفاع" else "Altitude",
                    valueWithUnit(vehicle.altitudeMeters, if (arabic) " م" else " m", arabic),
                    sourceName(vehicle.altitudeMeters.source, arabic),
                )
                OffRoadBooleanRow(
                    Icons.Rounded.Speed,
                    if (arabic) "مثبت الطرق الوعرة" else "Off-road cruise",
                    vehicle.offRoadCruiseActive,
                    arabic,
                )
                OffRoadBooleanRow(
                    Icons.Rounded.Explore,
                    if (arabic) "انعطاف الدبابة" else "Tank turn",
                    vehicle.tankTurnActive,
                    arabic,
                )
                val displayedSpeed = displaySpeedKph(vehicle.speedKph.value, vehicle.speedKph.source, speedOffsetKph)
                OffRoadMetricRow(
                    Icons.Rounded.DirectionsCar,
                    if (arabic) "حالة الدفع" else "Drive state",
                    vehicle.fourWheelDrive.value ?: "—",
                    displayedSpeed?.let { "${number(it, arabic)} ${if (arabic) "كم/س" else "km/h"}" }
                        ?: sourceName(vehicle.fourWheelDrive.source, arabic),
                )
                Spacer(Modifier.weight(1f))
                CoordinatesReadout(vehicle, arabic)
            }
        }
    }
}

@Composable
private fun OffRoadCompass(vehicle: VehicleSnapshot, arabic: Boolean, compact: Boolean) {
    val northRotation = animatedNorthRotation(vehicle.headingDegrees.value)
    val heading = vehicle.headingDegrees.value
    Row(
        Modifier.fillMaxWidth().height(if (compact) 112.dp else 142.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Surface(
            modifier = Modifier.size(if (compact) 104.dp else 132.dp),
            shape = RoundedCornerShape(if (compact) 28.dp else 36.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Rounded.Navigation,
                    null,
                    modifier = Modifier.size(if (compact) 52.dp else 66.dp).rotate(northRotation),
                )
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                heading?.let { "${number(normalizeHeading(it), arabic)}°" } ?: "—",
                fontSize = if (compact) 40.sp else 52.sp,
                lineHeight = if (compact) 44.sp else 56.sp,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
            )
            Text(
                directionName(heading, arabic),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium,
            )
            Text(
                sourceName(vehicle.headingDegrees.source, arabic),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OffRoadAngleReadout(
    label: String,
    reading: Reading<Double>,
    arabic: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .border(1.dp, H9Theme.colors.divider, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            reading.value?.let { String.format(Locale.US, "%+.1f°", it).toEnglishNumerals() } ?: "—",
            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
            color = if (reading.value == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
        if (reading.value == null) {
            Text(
                if (arabic) "غير متاح" else "Unavailable",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OffRoadBooleanRow(
    icon: ImageVector,
    label: String,
    reading: Reading<Boolean>,
    arabic: Boolean,
) {
    val color = when (reading.value) {
        true -> H9Theme.colors.success
        false -> MaterialTheme.colorScheme.onSurfaceVariant
        null -> MaterialTheme.colorScheme.outline
    }
    val value = when (reading.value) {
        true -> if (arabic) "نشط" else "Active"
        false -> if (arabic) "غير نشط" else "Inactive"
        null -> if (arabic) "غير متاح" else "Unavailable"
    }
    OffRoadMetricRow(icon, label, value, sourceName(reading.source, arabic), color)
}

@Composable
private fun OffRoadMetricRow(
    icon: ImageVector,
    label: String,
    value: String,
    detail: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 58.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, null, modifier = Modifier.size(24.dp), tint = valueColor)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                detail,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Text(
            value.toEnglishNumerals(),
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            color = valueColor,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            maxLines = 1,
        )
    }
}

@Composable
private fun CoordinatesReadout(vehicle: VehicleSnapshot, arabic: Boolean) {
    val coordinates = if (vehicle.latitude.value != null && vehicle.longitude.value != null) {
        String.format(Locale.US, "%.4f, %.4f", vehicle.latitude.value, vehicle.longitude.value).toEnglishNumerals()
    } else {
        "—"
    }
    Row(
        Modifier.fillMaxWidth().padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(Icons.Rounded.LocationOn, null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(
                if (arabic) "الإحداثيات" else "Coordinates",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                coordinates,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFeatureSettings = "tnum",
                    textDirection = TextDirection.Ltr,
                ),
                maxLines = 1,
            )
        }
        Text(
            sourceName(vehicle.latitude.source, arabic),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LauncherLandscape(screen: CarScreen, arabic: Boolean) {
    val context = LocalContext.current
    Surface(
        Modifier.fillMaxSize(),
        shape = RoundedCornerShape(28.dp),
        color = H9Theme.colors.secondaryBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 64.dp, vertical = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(48.dp),
        ) {
            Surface(
                modifier = Modifier.size(216.dp),
                shape = RoundedCornerShape(48.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) { Box(contentAlignment = Alignment.Center) { Icon(screen.icon, null, modifier = Modifier.size(112.dp)) } }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Column(
                    Modifier.widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Text(if (arabic) screen.ar else screen.en, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (arabic) "افتح تطبيق السيارة الأصلي المتوافق للتحكم الآمن دون تجاوز صلاحيات النظام."
                        else "Open the compatible native car app for safe control without bypassing system permissions.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.widthIn(max = 620.dp),
                    )
                    PrimaryAction(Icons.AutoMirrored.Rounded.OpenInNew, if (arabic) "فتح التطبيق" else "Open app") {
                        launchMedia(context, arabic)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppsLandscape(arabic: Boolean) {
    val context = LocalContext.current
    var refreshKey by remember { mutableIntStateOf(0) }
    var applications by remember { mutableStateOf<List<InstalledApplication>?>(null) }
    LaunchedEffect(context, refreshKey) {
        applications = withContext(Dispatchers.IO) { loadInstalledApplications(context) }
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                refreshKey += 1
            }
        }
        val intentFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            intentFilter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(
            if (arabic) "التطبيقات المتاحة" else "Available applications",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { heading() },
        )
        when {
            applications == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            applications.isNullOrEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (arabic) "لا توجد تطبيقات قابلة للفتح" else "No launchable applications",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 184.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(applications.orEmpty(), key = InstalledApplication::packageName) { application ->
                    InstalledApplicationTile(application) {
                        if (!launchInstalledApplication(context, application.packageName)) {
                            Toast.makeText(
                                context,
                                if (arabic) "لا توجد واجهة تشغيل لهذا التطبيق" else "This app has no launchable interface",
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InstalledApplicationTile(
    application: InstalledApplication,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    var icon by remember(application.packageName) { mutableStateOf<Drawable?>(null) }
    LaunchedEffect(context, application.packageName) {
        icon = withContext(Dispatchers.IO) {
            runCatching { context.packageManager.getApplicationIcon(application.packageName) }.getOrNull()
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 166.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = H9Theme.colors.secondaryBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            Modifier.fillMaxSize().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                modifier = Modifier.size(82.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.background,
            ) {
                if (icon != null) {
                    AndroidView(
                        factory = { imageContext ->
                            ImageView(imageContext).apply {
                                scaleType = ImageView.ScaleType.CENTER_INSIDE
                                contentDescription = application.label
                                setPadding(7, 7, 7, 7)
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        update = { it.setImageDrawable(icon) },
                    )
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Apps, null, modifier = Modifier.size(36.dp))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                application.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SettingsLandscape(state: H9UiState, arabic: Boolean, viewModel: H9ViewModel) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth >= 900.dp) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                DiagnosticPane(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    title = if (arabic) "العرض والتشغيل" else "Display & startup",
                    scrollable = true,
                ) { DisplaySettingsContent(state, arabic, viewModel) }
                DiagnosticPane(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    title = if (arabic) "القيادة والتطبيق" else "Driving & app",
                    scrollable = true,
                ) { DrivingSettingsContent(state, arabic, viewModel) }
            }
        } else {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                DiagnosticPane(
                    modifier = Modifier.fillMaxWidth(),
                    title = if (arabic) "العرض والتشغيل" else "Display & startup",
                    scrollable = false,
                ) { DisplaySettingsContent(state, arabic, viewModel) }
                DiagnosticPane(
                    modifier = Modifier.fillMaxWidth(),
                    title = if (arabic) "القيادة والتطبيق" else "Driving & app",
                    scrollable = false,
                ) { DrivingSettingsContent(state, arabic, viewModel) }
            }
        }
    }
}

@Composable
private fun DisplaySettingsContent(state: H9UiState, arabic: Boolean, viewModel: H9ViewModel) {
    ClockFormatSetting(
        use24HourClock = state.settings.use24HourClock,
        arabic = arabic,
        onUse24HourClockChange = viewModel::setUse24HourClock,
    )
    ToggleSetting(
        Icons.Rounded.DirectionsCar,
        if (arabic) "التشغيل مع السيارة" else "Start with vehicle",
        if (arabic) "فتح التطبيق تلقائيًا بعد تشغيل الشاشة" else "Open automatically when the head unit starts",
        state.settings.autoStart,
        viewModel::setAutoStart,
    )
    ToggleSetting(
        Icons.Rounded.Fullscreen,
        if (arabic) "ملء الشاشة" else "Fullscreen",
        if (arabic) "استخدام كامل المساحة إذا سمحت شاشة GWM" else "Use the full display when the GWM system allows it",
        state.settings.fullscreenMode,
        viewModel::setFullscreenMode,
    )
    ToggleSetting(
        Icons.Rounded.DarkMode,
        if (arabic) "الوضع الليلي" else "Dark mode",
        if (arabic) "واجهة منخفضة السطوع للقيادة الليلية" else "A lower-glare interface for night driving",
        state.settings.darkMode,
        viewModel::setDarkMode,
    )
    ToggleSetting(
        Icons.Rounded.Language,
        if (arabic) "اللغة العربية" else "Arabic language",
        if (arabic) "اتجاه واجهة من اليمين إلى اليسار" else "Right-to-left interface",
        arabic,
    ) { viewModel.setLanguage(if (it) "ar" else "en") }
}

@Composable
private fun DrivingSettingsContent(state: H9UiState, arabic: Boolean, viewModel: H9ViewModel) {
    val connected = state.vehicle.providerStatus.entries.firstOrNull { it.value.connected }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (connected != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                when {
                    state.vehicle.demoMode -> if (arabic) "الوضع التجريبي يعمل" else "Demo mode active"
                    connected != null -> if (arabic) "متصل عبر ${connected.key.labelAr}" else "Connected through ${connected.key.labelEn}"
                    else -> if (arabic) "بانتظار اتصال السيارة" else "Waiting for vehicle connection"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                connected?.value?.detail ?: if (arabic) "ستظهر بيانات GWM عند منح النظام صلاحية القراءة" else "GWM data appears when read access is granted",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    ToggleSetting(
        Icons.Rounded.Sensors,
        if (arabic) "الوضع التجريبي" else "Demo mode",
        if (arabic) "أوقفه لعرض أرقام السيارة الفعلية" else "Turn off to show live vehicle readings",
        state.settings.demoMode,
        viewModel::setDemoMode,
    )
    SpeedCalibrationSetting(state.settings.speedOffsetKph, arabic, viewModel::setSpeedOffsetKph)
    FilledTonalButton(
        onClick = viewModel::checkForUpdate,
        enabled = state.update.phase != UpdatePhase.CHECKING && state.update.phase != UpdatePhase.DOWNLOADING,
        modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp),
        shape = RoundedCornerShape(20.dp),
    ) {
        if (state.update.phase == UpdatePhase.CHECKING) {
            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
        } else {
            Icon(Icons.Rounded.SystemUpdate, null)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            when {
                state.update.showUpdateIcon -> if (arabic) "يوجد تحديث متاح" else "Update available"
                state.update.phase == UpdatePhase.UP_TO_DATE -> if (arabic) "التطبيق محدّث" else "App is up to date"
                else -> if (arabic) "فحص تحديث التطبيق" else "Check for app update"
            },
        )
    }
}

@Composable
private fun ConnectionSettingsContent(state: H9UiState, arabic: Boolean, viewModel: H9ViewModel) {
    val connected = state.vehicle.providerStatus.entries.firstOrNull { it.value.connected }
    val statusTitle = when {
        state.vehicle.demoMode -> if (arabic) "الوضع التجريبي يعمل" else "Demo mode active"
        connected != null -> if (arabic) "متصل عبر ${connected.key.labelAr}" else "Connected through ${connected.key.labelEn}"
        else -> if (arabic) "بانتظار سماح نظام السيارة" else "Waiting for vehicle access"
    }
    val statusDetail = connected?.value?.detail ?: state.vehicle.providerStatus.values
        .firstOrNull { it.available }?.detail ?: if (arabic) "شغّل التقرير لمعرفة منصة الشاشة" else "Use the report to identify the head unit"
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (connected != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
        contentColor = if (connected != null) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onBackground,
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(statusTitle.toEnglishNumerals(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(statusDetail.toEnglishNumerals(), style = MaterialTheme.typography.bodyMedium)
        }
    }

    val context = LocalContext.current
    val report = state.diagnostics?.asJson(state.vehicle.providerStatus, state.vehicle, state.doorControl)
    Button(
        onClick = {
            if (report != null) {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("H9 Smart Drive compatibility", report))
                Toast.makeText(context, if (arabic) "تم نسخ تقرير التوافق" else "Compatibility report copied", Toast.LENGTH_SHORT).show()
            }
        },
        enabled = report != null,
        modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp),
        shape = RoundedCornerShape(22.dp),
    ) {
        Icon(Icons.Rounded.ContentCopy, null)
        Spacer(Modifier.width(8.dp))
        Text(if (arabic) "نسخ تقرير التوافق" else "Copy compatibility report", fontWeight = FontWeight.SemiBold)
    }
    FilledTonalButton(
        onClick = {
            if (report != null) {
                val intent = Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_SUBJECT, "H9 Smart Drive 2025 compatibility")
                    .putExtra(Intent.EXTRA_TEXT, report)
                runCatching { context.startActivity(Intent.createChooser(intent, null)) }
                    .onFailure { Toast.makeText(context, if (arabic) "لا يوجد تطبيق مشاركة متاح" else "No sharing app is available", Toast.LENGTH_SHORT).show() }
            }
        },
        enabled = report != null,
        modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp),
        shape = RoundedCornerShape(20.dp),
    ) {
        Icon(Icons.Rounded.Share, null)
        Spacer(Modifier.width(8.dp))
        Text(if (arabic) "مشاركة التقرير" else "Share report")
    }

    ToggleSetting(Icons.Rounded.Sensors, if (arabic) "الوضع التجريبي" else "Demo mode", if (arabic) "أوقفه لاختبار أرقام السيارة" else "Turn off to test vehicle data", state.settings.demoMode, viewModel::setDemoMode)
    DataSource.entries.filter { it != DataSource.UNAVAILABLE && it != DataSource.DEMO }.forEach { source ->
        val status = state.vehicle.providerStatus[source]
        MetricRow(
            Icons.Rounded.Sensors,
            if (arabic) source.labelAr else source.labelEn,
            when {
                status?.connected == true -> if (arabic) "متصل" else "Connected"
                status?.available == true -> if (arabic) "موجود" else "Detected"
                else -> if (arabic) "غير موجود" else "Not found"
            },
            status?.detail ?: "—",
        )
    }
    SettingsSectionHeading(if (arabic) "التشغيل والعرض" else "Startup & display")
    ClockFormatSetting(
        use24HourClock = state.settings.use24HourClock,
        arabic = arabic,
        onUse24HourClockChange = viewModel::setUse24HourClock,
    )
    ToggleSetting(
        Icons.Rounded.DirectionsCar,
        if (arabic) "التشغيل مع السيارة" else "Start with vehicle",
        if (arabic) "فتح التطبيق تلقائيًا بعد تشغيل الشاشة" else "Open the app when the head unit starts",
        state.settings.autoStart,
        viewModel::setAutoStart,
    )
    ToggleSetting(
        Icons.Rounded.Fullscreen,
        if (arabic) "ملء الشاشة" else "Fullscreen",
        if (arabic) "إخفاء أشرطة النظام إذا سمحت شاشة GWM" else "Hide system bars when the GWM head unit allows it",
        state.settings.fullscreenMode,
        viewModel::setFullscreenMode,
    )
    SpeedCalibrationSetting(
        offsetKph = state.settings.speedOffsetKph,
        arabic = arabic,
        onOffsetChange = viewModel::setSpeedOffsetKph,
    )
    SettingsSectionHeading(if (arabic) "المظهر واللغة" else "Appearance & language")
    ToggleSetting(Icons.Rounded.Settings, if (arabic) "الوضع الليلي" else "Dark mode", if (arabic) "ألوان أقل سطوعًا" else "Lower-glare palette", state.settings.darkMode, viewModel::setDarkMode)
    ToggleSetting(Icons.Rounded.Language, if (arabic) "اللغة العربية" else "Arabic language", if (arabic) "اتجاه واجهة RTL" else "RTL interface", arabic) { viewModel.setLanguage(if (it) "ar" else "en") }
    FilledTonalButton(
        onClick = viewModel::checkForUpdate,
        enabled = state.update.phase != UpdatePhase.CHECKING && state.update.phase != UpdatePhase.DOWNLOADING,
        modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp),
        shape = RoundedCornerShape(20.dp),
    ) {
        if (state.update.phase == UpdatePhase.CHECKING) {
            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
        } else {
            Icon(Icons.Rounded.SystemUpdate, null)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            when {
                state.update.showUpdateIcon -> if (arabic) "يوجد تحديث متاح" else "Update available"
                state.update.phase == UpdatePhase.UP_TO_DATE -> if (arabic) "التطبيق محدّث" else "App is up to date"
                else -> if (arabic) "فحص تحديث التطبيق" else "Check for app update"
            },
        )
    }
}

@Composable
private fun SettingsSectionHeading(title: String) {
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { heading() },
        )
        Box(Modifier.weight(1f).height(1.dp).background(H9Theme.colors.divider))
    }
}

@Composable
private fun ClockFormatSetting(
    use24HourClock: Boolean,
    arabic: Boolean,
    onUse24HourClockChange: (Boolean) -> Unit,
) {
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.background) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 82.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Schedule, null)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (arabic) "نمط الساعة" else "Clock format",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    if (arabic) "اختر عرض الوقت" else "Choose how time is shown",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ClockFormatOption("12", selected = !use24HourClock) {
                        onUse24HourClockChange(false)
                    }
                    ClockFormatOption("24", selected = use24HourClock) {
                        onUse24HourClockChange(true)
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockFormatOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.size(width = 76.dp, height = 60.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SpeedCalibrationSetting(
    offsetKph: Int,
    arabic: Boolean,
    onOffsetChange: (Int) -> Unit,
) {
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.background) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 86.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Speed, null)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (arabic) "معايرة السرعة" else "Speed calibration",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    if (arabic) "يضبط الرقم المعروض فقط؛ تبقى قراءة GWM الخام دون تغيير" else "Adjusts the displayed number only; the raw GWM reading stays unchanged",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onOffsetChange(offsetKph - 1) },
                        enabled = offsetKph > -5,
                    ) {
                        Icon(Icons.Rounded.Remove, if (arabic) "إنقاص المعايرة" else "Decrease calibration")
                    }
                    Text(
                        String.format(Locale.US, "%+d", offsetKph),
                        modifier = Modifier.width(58.dp),
                        style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.SemiBold,
                    )
                    IconButton(
                        onClick = { onOffsetChange(offsetKph + 1) },
                        enabled = offsetKph < 5,
                    ) {
                        Icon(Icons.Rounded.Add, if (arabic) "زيادة المعايرة" else "Increase calibration")
                    }
                }
            }
        }
    }
}

@Composable
private fun SystemReportContent(state: H9UiState, arabic: Boolean) {
    val d = state.diagnostics
    MetricRow(Icons.Rounded.Apps, "Android", d?.androidVersion ?: "—", "SDK ${d?.sdk ?: "—"} · ${d?.buildDisplay ?: "—"}")
    MetricRow(Icons.Rounded.DirectionsCar, if (arabic) "وحدة الشاشة" else "Head unit", d?.model ?: "—", "${d?.manufacturer ?: "—"} · ${d?.product ?: "—"}")
    MetricRow(Icons.Rounded.Apps, if (arabic) "الشاشة" else "Display", d?.screen ?: "—", d?.device ?: "—")
    MetricRow(Icons.Rounded.DirectionsCar, "Android Automotive", yesNo(d?.carApiAvailable == true, arabic), if (arabic) "ميزة Automotive: ${yesNo(d?.automotive == true, arabic)}" else "Automotive feature: ${yesNo(d?.automotive == true, arabic)}")
    MetricRow(Icons.Rounded.LocationOn, "GPS", yesNo(d?.gps == true, arabic), if (arabic) "إذن الموقع: ${yesNo(d?.locationPermission == true, arabic)}" else "Location permission: ${yesNo(d?.locationPermission == true, arabic)}")
    MetricRow(
        Icons.Rounded.CheckCircle,
        if (arabic) "صلاحيات السيارة" else "Vehicle permissions",
        "${d?.grantedVehiclePermissionCount ?: 0}/${d?.vehiclePermissions?.size ?: 0}",
        if (arabic) "تختلف حسب برمجة الوكيل" else "Depends on the OEM firmware",
    )
    Text(if (arabic) "خدمات GWM المكتشفة" else "Detected GWM services", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    val packages = d?.knownPackages.orEmpty()
    packages.forEach { pkg ->
        MetricRow(
            Icons.Rounded.Apps,
            pkg.roleAr,
            if (pkg.installed) if (arabic) "موجود" else "Found" else if (arabic) "غير موجود" else "Missing",
            if (pkg.installed) "${pkg.packageName} · ${pkg.versionName ?: "?"}" else pkg.packageName,
        )
        if (pkg.installed && pkg.services.isNotEmpty()) {
            Text(
                pkg.services.take(3).joinToString("\n") { service ->
                    "• ${service.name.substringAfterLast('.')}" + (service.permission?.let { " · ${it.substringAfterLast('.')}" } ?: "")
                }.toEnglishNumerals(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Text(
        if (arabic) "التقرير لا يتضمن VIN أو الإحداثيات أو الحسابات الشخصية. انسخه وأرسله لي بعد إيقاف الوضع التجريبي والسيارة متوقفة على P." else "The report excludes VIN, coordinates, and account data. Copy it while parked with demo mode off.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun DiagnosticPane(
    modifier: Modifier,
    title: String,
    scrollable: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = H9Theme.colors.secondaryBackground,
    ) {
        val base = if (scrollable) Modifier.fillMaxSize().verticalScroll(rememberScrollState()) else Modifier.fillMaxWidth()
        Column(
            base.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
            content()
        }
    }
}

@Composable
private fun InfoPane(
    modifier: Modifier,
    title: String,
    compact: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = H9Theme.colors.secondaryBackground,
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .then(if (compact) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(if (compact) 16.dp else 22.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 13.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
            content()
        }
    }
}

@Composable
private fun MetricRow(
    icon: ImageVector,
    label: String,
    value: String,
    note: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(Modifier.fillMaxWidth().heightIn(min = 68.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(46.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) { Box(contentAlignment = Alignment.Center) { Icon(icon, null, modifier = Modifier.size(23.dp)) } }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(note.toEnglishNumerals(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(
            value.toEnglishNumerals(),
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
        )
    }
}

@Composable
private fun HeroStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toEnglishNumerals(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Waypoint(icon: ImageVector, label: String, distance: String) {
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.background) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, null)
            Spacer(Modifier.width(10.dp))
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Text(distance.toEnglishNumerals(), fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun PrimaryAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp),
        shape = RoundedCornerShape(22.dp),
        contentPadding = ButtonDefaults.ContentPadding,
    ) {
        Icon(icon, null)
        Spacer(Modifier.width(8.dp))
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun TireMetric(label: String, pressure: Reading<Double>, temperature: Reading<Double>, arabic: Boolean) {
    MetricRow(
        Icons.Rounded.TireRepair,
        label,
        valueWithUnit(pressure, " PSI", arabic, 1),
        valueWithUnit(temperature, "°C", arabic, 0),
        tirePressureTone(pressure.value).color(),
    )
}

@Composable
private fun LargeValue(value: String, label: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(value.toEnglishNumerals(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ToggleSetting(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.background) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 74.dp)
                .clickable { onCheckedChange(!checked) }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, null)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = null)
        }
    }
}

private fun sourceName(source: DataSource, arabic: Boolean): String = if (arabic) source.labelAr else source.labelEn

private fun connectionLabel(vehicle: VehicleSnapshot, arabic: Boolean): String {
    if (vehicle.demoMode) return if (arabic) "تجريبي" else "Demo"
    val live = vehicle.providerStatus.entries.firstOrNull { it.value.connected }?.key
    return if (live != null) {
        if (arabic) "متصل · ${live.labelAr}" else "Connected · ${live.labelEn}"
    } else {
        if (arabic) "غير متصل" else "Offline"
    }
}

private fun number(value: Number?, @Suppress("UNUSED_PARAMETER") arabic: Boolean, decimals: Int = 0): String {
    if (value == null) return "—"
    return NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = decimals
        maximumFractionDigits = decimals
    }.format(value).toEnglishNumerals()
}

private fun fileSize(bytes: Long, arabic: Boolean): String {
    if (bytes <= 0L) return "—"
    return number(bytes / (1024.0 * 1024.0), arabic, 1) + " MB"
}

private fun <T : Number> valueWithUnit(reading: Reading<T>, unit: String, arabic: Boolean, decimals: Int = 0): String =
    reading.value?.let { number(it, arabic, decimals) + unit } ?: "—"

private fun averageTire(tires: TireState, arabic: Boolean): String {
    val values = listOf(tires.frontLeftPsi.value, tires.frontRightPsi.value, tires.rearLeftPsi.value, tires.rearRightPsi.value).filterNotNull()
    return if (values.isEmpty()) "—" else number(values.average(), arabic, 1) + " PSI"
}

private fun wheelSpeedSummary(vehicle: VehicleSnapshot, arabic: Boolean): String {
    val values = listOf(
        vehicle.wheelFrontLeftKph.value,
        vehicle.wheelFrontRightKph.value,
        vehicle.wheelRearLeftKph.value,
        vehicle.wheelRearRightKph.value,
    )
    return if (values.all { it == null }) "—" else values.joinToString(" / ") { number(it, arabic, 0) }
}

private fun differentialSummary(vehicle: VehicleSnapshot, arabic: Boolean): String {
    val front = vehicle.frontDifferentialLocked.value
    val rear = vehicle.rearDifferentialLocked.value
    if (front == null && rear == null) return sourceName(vehicle.fourWheelDrive.source, arabic)
    val frontText = if (front == true) if (arabic) "أمامي مقفل" else "Front locked" else if (arabic) "أمامي مفتوح" else "Front open"
    val rearText = if (rear == true) if (arabic) "خلفي مقفل" else "Rear locked" else if (arabic) "خلفي مفتوح" else "Rear open"
    return "$frontText · $rearText"
}

private fun temperature(vehicle: VehicleSnapshot, arabic: Boolean): String =
    vehicle.outsideTempC.value?.let { number(it, arabic) + "°" } ?: "—°"

internal fun directionName(heading: Float?, arabic: Boolean): String {
    if (heading == null) return "—"
    val normalized = ((heading % 360f) + 360f) % 360f
    return when {
        normalized < 22.5f || normalized >= 337.5f -> if (arabic) "شمال" else "North"
        normalized < 67.5f -> if (arabic) "شمال شرق" else "North-east"
        normalized < 112.5f -> if (arabic) "شرق" else "East"
        normalized < 157.5f -> if (arabic) "جنوب شرق" else "South-east"
        normalized < 202.5f -> if (arabic) "جنوب" else "South"
        normalized < 247.5f -> if (arabic) "جنوب غرب" else "South-west"
        normalized < 292.5f -> if (arabic) "غرب" else "West"
        else -> if (arabic) "شمال غرب" else "North-west"
    }
}

private fun yesNo(value: Boolean, arabic: Boolean): String =
    if (value) if (arabic) "نعم" else "Yes" else if (arabic) "لا" else "No"

private fun launchMedia(context: Context, arabic: Boolean) {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (intent.resolveActivity(context.packageManager) != null) context.startActivity(intent) else unavailable(context, arabic)
}

private fun unavailable(context: Context, arabic: Boolean) {
    Toast.makeText(context, if (arabic) "لم يُعثر على تطبيق متوافق" else "No compatible app found", Toast.LENGTH_SHORT).show()
}
