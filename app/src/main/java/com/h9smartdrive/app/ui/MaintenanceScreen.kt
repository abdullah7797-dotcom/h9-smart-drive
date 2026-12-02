package com.h9smartdrive.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TireRepair
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.h9smartdrive.app.data.local.MaintenanceEntity
import com.h9smartdrive.app.data.maintenance.MaintenanceCategory
import com.h9smartdrive.app.data.maintenance.MaintenanceStatus
import com.h9smartdrive.app.data.maintenance.MaintenanceTrigger
import com.h9smartdrive.app.data.maintenance.daysRemaining
import com.h9smartdrive.app.data.maintenance.isVisible
import com.h9smartdrive.app.data.maintenance.kilometersRemaining
import com.h9smartdrive.app.data.maintenance.status
import com.h9smartdrive.app.data.maintenance.urgencyScore
import com.h9smartdrive.app.data.vehicle.VehicleSnapshot
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

private enum class ReminderFilter { ACTIVE, COMPLETED }

@Composable
internal fun MaintenanceLandscape(
    vehicle: VehicleSnapshot,
    reminders: List<MaintenanceEntity>,
    arabic: Boolean,
    viewModel: H9ViewModel,
) {
    val now = System.currentTimeMillis()
    val odometerKm = vehicle.odometerKm.value?.roundToInt()
    val visibleReminders = remember(reminders, now / 60_000) { reminders.filter { it.isVisible(now) } }
    val activeReminders = visibleReminders
        .filterNot { it.completed }
        .sortedWith(compareBy<MaintenanceEntity> {
            if (it.status(now, odometerKm) == MaintenanceStatus.DUE) 0 else 1
        }.thenBy { it.urgencyScore(now, odometerKm) })
    val next = activeReminders.firstOrNull()
    var filterName by rememberSaveable { mutableStateOf(ReminderFilter.ACTIVE.name) }
    val filter = ReminderFilter.valueOf(filterName)
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editorItem by remember { mutableStateOf<MaintenanceEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<MaintenanceEntity?>(null) }

    val filtered = when (filter) {
        ReminderFilter.ACTIVE -> activeReminders
        ReminderFilter.COMPLETED -> visibleReminders.filter { it.completed }
            .sortedByDescending { it.completedAt ?: it.createdAt }
    }
    val selected = visibleReminders.firstOrNull { it.id == selectedId }
        ?: next
        ?: filtered.firstOrNull()

    LaunchedEffect(selected?.id) {
        if (selectedId == null && selected != null) selectedId = selected.id
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth >= 1040.dp) {
            Row(
                Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                NextReminderHero(
                    item = next,
                    now = now,
                    odometerKm = odometerKm,
                    arabic = arabic,
                    modifier = Modifier.weight(.82f).fillMaxHeight(),
                )
                ReminderTimeline(
                    reminders = filtered,
                    selectedId = selected?.id,
                    filter = filter,
                    now = now,
                    odometerKm = odometerKm,
                    arabic = arabic,
                    modifier = Modifier.weight(1.34f).fillMaxHeight(),
                    onFilter = { filterName = it.name },
                    onSelect = { selectedId = it.id },
                    onDelete = { pendingDelete = it },
                    onAdd = {
                        editorItem = null
                        showEditor = true
                    },
                )
                ReminderDetails(
                    item = selected,
                    arabic = arabic,
                    modifier = Modifier.weight(.72f).fillMaxHeight(),
                    onEdit = {
                        editorItem = it
                        showEditor = true
                    },
                    onComplete = viewModel::completeMaintenance,
                    onReopen = viewModel::reopenMaintenance,
                    onDelete = { pendingDelete = it },
                )
            }
        } else {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                NextReminderHero(next, now, odometerKm, arabic, Modifier.fillMaxWidth())
                ReminderTimeline(filtered, selected?.id, filter, now, odometerKm, arabic, Modifier.fillMaxWidth().heightIn(min = 420.dp), { filterName = it.name }, { selectedId = it.id }, { pendingDelete = it }, {
                    editorItem = null
                    showEditor = true
                })
                ReminderDetails(selected, arabic, Modifier.fillMaxWidth().heightIn(min = 360.dp), {
                    editorItem = it
                    showEditor = true
                }, viewModel::completeMaintenance, viewModel::reopenMaintenance, { pendingDelete = it })
            }
        }
    }

    if (showEditor) {
        MaintenanceEditorDialog(
            existing = editorItem,
            currentOdometerKm = odometerKm,
            arabic = arabic,
            onDismiss = { showEditor = false },
            onSave = {
                viewModel.saveMaintenance(it)
                selectedId = it.id.takeIf { id -> id != 0L }
                showEditor = false
            },
        )
    }
    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            icon = { Icon(Icons.Rounded.DeleteOutline, null) },
            title = { Text(if (arabic) "حذف الموعد؟" else "Delete appointment?") },
            text = { Text(if (arabic) "سيتم حذف «${item.title}» وإلغاء تنبيهه المجدول." else "${item.title} and its scheduled alert will be deleted.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteMaintenance(item.id)
                    if (selectedId == item.id) selectedId = null
                    pendingDelete = null
                }) { Text(if (arabic) "حذف" else "Delete") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text(if (arabic) "إلغاء" else "Cancel") } },
        )
    }
}

@Composable
private fun NextReminderHero(
    item: MaintenanceEntity?,
    now: Long,
    odometerKm: Int?,
    arabic: Boolean,
    modifier: Modifier,
) {
    val heroStatus = item?.status(now, odometerKm)
    Column(
        modifier.padding(horizontal = 14.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(
                Icons.Rounded.EventAvailable,
                null,
                tint = if (heroStatus == MaintenanceStatus.DUE) H9Theme.colors.warning else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp),
            )
            Text(
                when (heroStatus) {
                    MaintenanceStatus.DUE -> if (arabic) "موعد مستحق" else "Due appointment"
                    else -> if (arabic) "الموعد القادم" else "Next appointment"
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )
        }
        if (item == null) {
            Spacer(Modifier.weight(1f))
            Text(
                if (arabic) "لا توجد مواعيد قادمة" else "No upcoming appointments",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                if (arabic) "أضف أول تذكير للصيانة أو التأمين أو الفحص." else "Add your first maintenance, insurance, or inspection reminder.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            return@Column
        }

        Spacer(Modifier.height(8.dp))
        Icon(
            categoryIcon(item.category),
            null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(42.dp),
        )
        Text(item.title.toEnglishNumerals(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        Text(
            categoryTitle(item.category, arabic),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.weight(1f))
        val days = item.daysRemaining(now)
        val kilometers = item.kilometersRemaining(odometerKm)
        when {
            days != null -> {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(days.absoluteValue.toString(), fontSize = 84.sp, lineHeight = 88.sp, fontWeight = FontWeight.Medium)
                    Text(
                        if (days < 0) {
                            if (arabic) "يومًا متأخرًا" else "days overdue"
                        } else if (arabic) "يومًا" else "days",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }
            }
            kilometers != null -> {
                Text(formatNumber(kilometers.absoluteValue), fontSize = 66.sp, lineHeight = 72.sp, fontWeight = FontWeight.Medium)
                Text(if (arabic) "كم متبقي" else "km remaining", style = MaterialTheme.typography.titleLarge)
            }
        }
        val supporting = remainingText(item, now, odometerKm, arabic)
        Text(supporting, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LinearProgressIndicator(
            progress = { reminderProgress(item, now, odometerKm) },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = if (item.status(now, odometerKm) == MaintenanceStatus.DUE) H9Theme.colors.warning else MaterialTheme.colorScheme.primary,
            trackColor = H9Theme.colors.divider,
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ReminderTimeline(
    reminders: List<MaintenanceEntity>,
    selectedId: Long?,
    filter: ReminderFilter,
    now: Long,
    odometerKm: Int?,
    arabic: Boolean,
    modifier: Modifier,
    onFilter: (ReminderFilter) -> Unit,
    onSelect: (MaintenanceEntity) -> Unit,
    onDelete: (MaintenanceEntity) -> Unit,
    onAdd: () -> Unit,
) {
    Column(modifier.padding(horizontal = 8.dp, vertical = 16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                when (filter) {
                    ReminderFilter.ACTIVE -> if (arabic) "المواعيد والتذكيرات" else "Appointments & reminders"
                    ReminderFilter.COMPLETED -> if (arabic) "المواعيد المكتملة" else "Completed appointments"
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )
        }
        Spacer(Modifier.height(10.dp))
        ReminderFilters(filter, arabic, onFilter)
        Spacer(Modifier.height(12.dp))
        if (reminders.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    when (filter) {
                        ReminderFilter.ACTIVE -> if (arabic) "لا توجد مواعيد أو تذكيرات" else "No appointments or reminders"
                        ReminderFilter.COMPLETED -> if (arabic) "لا توجد مواعيد مكتملة" else "No completed appointments"
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        } else {
            LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                items(reminders, key = { it.id }) { item ->
                    ReminderTimelineRow(
                        item = item,
                        selected = item.id == selectedId,
                        now = now,
                        odometerKm = odometerKm,
                        arabic = arabic,
                        onClick = { onSelect(item) },
                        onDelete = { onDelete(item) },
                    )
                }
            }
        }
        Button(
            onClick = onAdd,
            modifier = Modifier.align(Alignment.CenterHorizontally).widthIn(min = 240.dp).heightIn(min = 76.dp),
            shape = RoundedCornerShape(22.dp),
        ) {
            Icon(Icons.Rounded.Add, null)
            Spacer(Modifier.width(8.dp))
            Text(if (arabic) "إضافة تذكير" else "Add reminder", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ReminderFilters(current: ReminderFilter, arabic: Boolean, onSelect: (ReminderFilter) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ReminderFilter.entries.forEach { item ->
            val selected = current == item
            Surface(
                modifier = Modifier.heightIn(min = 64.dp).clickable { onSelect(item) },
                shape = RoundedCornerShape(16.dp),
                color = if (selected) MaterialTheme.colorScheme.primary else H9Theme.colors.secondaryBackground,
                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            ) {
                Box(Modifier.padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
                    Text(
                        when (item) {
                            ReminderFilter.ACTIVE -> if (arabic) "الكل" else "All"
                            ReminderFilter.COMPLETED -> if (arabic) "المكتملة" else "Completed"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReminderTimelineRow(
    item: MaintenanceEntity,
    selected: Boolean,
    now: Long,
    odometerKm: Int?,
    arabic: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val status = item.status(now, odometerKm)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 82.dp)
            .clickable(onClick = onClick)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(item.title.toEnglishNumerals(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(dueText(item, arabic), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                statusText(item, now, odometerKm, arabic),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = when (status) {
                    MaintenanceStatus.DUE -> H9Theme.colors.warning
                    MaintenanceStatus.COMPLETED -> H9Theme.colors.success
                    MaintenanceStatus.UPCOMING -> MaterialTheme.colorScheme.onSurface
                },
            )
            item.kilometersRemaining(odometerKm)?.let {
                Text(
                    if (arabic) "${formatNumber(it.absoluteValue)} كم" else "${formatNumber(it.absoluteValue)} km",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(64.dp),
        ) {
            Icon(
                Icons.Rounded.DeleteOutline,
                if (arabic) "حذف ${item.title}" else "Delete ${item.title}",
                tint = MaterialTheme.colorScheme.error,
            )
        }
        Box(Modifier.width(34.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
            Box(Modifier.width(1.dp).fillMaxHeight().background(H9Theme.colors.divider))
            Surface(
                modifier = Modifier.size(30.dp),
                shape = CircleShape,
                color = when {
                    selected -> MaterialTheme.colorScheme.primary
                    status == MaintenanceStatus.DUE -> H9Theme.colors.warning
                    status == MaintenanceStatus.COMPLETED -> H9Theme.colors.success
                    else -> H9Theme.colors.secondaryBackground
                },
                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            ) {
                Box(contentAlignment = Alignment.Center) { Icon(categoryIcon(item.category), null, modifier = Modifier.size(17.dp)) }
            }
        }
    }
}

@Composable
private fun ReminderDetails(
    item: MaintenanceEntity?,
    arabic: Boolean,
    modifier: Modifier,
    onEdit: (MaintenanceEntity) -> Unit,
    onComplete: (Long) -> Unit,
    onReopen: (Long) -> Unit,
    onDelete: (MaintenanceEntity) -> Unit,
) {
    Column(modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            if (arabic) "تفاصيل الموعد" else "Appointment details",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { heading() },
        )
        if (item == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(if (arabic) "اختر موعدًا لعرض تفاصيله" else "Select an appointment to see its details", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return@Column
        }
        DetailRow(Icons.Rounded.CalendarMonth, if (arabic) "التاريخ" else "Date", item.dueAt?.let { formatDate(it, arabic) } ?: "—")
        DetailRow(Icons.Rounded.Speed, if (arabic) "قراءة العداد" else "Odometer", item.dueOdometerKm?.let { if (arabic) "${formatNumber(it)} كم" else "${formatNumber(it)} km" } ?: "—")
        DetailRow(Icons.Rounded.Notifications, if (arabic) "التذكير قبل" else "Remind before", reminderLeadText(item, arabic))
        DetailRow(Icons.Rounded.VisibilityOff, if (arabic) "يختفي بعد" else "Hide after", hideAfterText(item, arabic))
        Spacer(Modifier.height(4.dp))
        OutlinedButton(
            onClick = { onEdit(item) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
            shape = RoundedCornerShape(22.dp),
        ) {
            Icon(Icons.Rounded.Edit, null)
            Spacer(Modifier.width(8.dp))
            Text(if (arabic) "تعديل الموعد" else "Edit appointment")
        }
        TextButton(
            onClick = { onDelete(item) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        ) {
            Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.error)
            Spacer(Modifier.width(8.dp))
            Text(if (arabic) "حذف الموعد" else "Delete appointment", color = MaterialTheme.colorScheme.error)
        }
        OutlinedButton(
            onClick = { if (item.completed) onReopen(item.id) else onComplete(item.id) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
            shape = RoundedCornerShape(22.dp),
        ) {
            Icon(if (item.completed) Icons.Rounded.Replay else Icons.Rounded.CheckCircle, null)
            Spacer(Modifier.width(8.dp))
            Text(
                if (item.completed) {
                    if (arabic) "إعادة فتح الموعد" else "Reopen appointment"
                } else if (arabic) "تمت الصيانة" else "Mark completed",
            )
        }
    }
}

@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value.toEnglishNumerals(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun MaintenanceEditorDialog(
    existing: MaintenanceEntity?,
    currentOdometerKm: Int?,
    arabic: Boolean,
    onDismiss: () -> Unit,
    onSave: (MaintenanceEntity) -> Unit,
) {
    val defaultCategory = MaintenanceCategory.fromKey(existing?.category ?: MaintenanceCategory.OIL.key)
    var categoryKey by rememberSaveable(existing?.id) { mutableStateOf(defaultCategory.key) }
    var title by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.title ?: if (arabic) defaultCategory.titleAr else defaultCategory.titleEn)
    }
    var triggerKey by rememberSaveable(existing?.id) { mutableStateOf(existing?.triggerMode ?: MaintenanceTrigger.FIRST.key) }
    var dueDate by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.dueAt?.let(::formatInputDate) ?: defaultInputDate())
    }
    var dueOdometer by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.dueOdometerKm?.toString() ?: ((currentOdometerKm ?: 0) + 5_000).toString())
    }
    var beforeDays by rememberSaveable(existing?.id) { mutableStateOf((existing?.remindBeforeDays ?: 7).toString()) }
    var beforeKm by rememberSaveable(existing?.id) { mutableStateOf((existing?.remindBeforeKm ?: 500).toString()) }
    var hideAfterDays by rememberSaveable(existing?.id) { mutableStateOf((existing?.hideAfterDays ?: 30).toString()) }
    var validationMessage by rememberSaveable(existing?.id) { mutableStateOf<String?>(null) }
    val trigger = MaintenanceTrigger.fromKey(triggerKey)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(.88f).fillMaxHeight(.88f),
            shape = RoundedCornerShape(32.dp),
            color = H9Theme.colors.secondaryBackground,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Column(Modifier.fillMaxSize().padding(26.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(
                            if (existing == null) {
                                if (arabic) "إضافة تذكير" else "Add reminder"
                            } else if (arabic) "تعديل التذكير" else "Edit reminder",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            if (arabic) "اختر النوع ثم حدد موعد التنبيه" else "Choose a type, then set when to be reminded",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 64.dp)) {
                        Text(if (arabic) "إلغاء" else "Cancel")
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        Text(if (arabic) "نوع التذكير" else "Reminder type", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(12.dp))
                        MaintenanceCategory.entries.chunked(2).forEach { pair ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pair.forEach { category ->
                                    CategoryChoice(
                                        category = category,
                                        selected = category.key == categoryKey,
                                        arabic = arabic,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            val previousCategory = MaintenanceCategory.fromKey(categoryKey)
                                            val previousDefault = if (arabic) previousCategory.titleAr else previousCategory.titleEn
                                            categoryKey = category.key
                                            if (title.isBlank() || title == previousDefault) {
                                                title = if (arabic) category.titleAr else category.titleEn
                                            }
                                        },
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (arabic) "اسم التذكير" else "Reminder name") },
                            singleLine = true,
                        )
                    }
                    Box(Modifier.width(1.dp).fillMaxHeight().background(H9Theme.colors.divider))
                    Column(Modifier.weight(1.12f).fillMaxHeight().verticalScroll(rememberScrollState())) {
                        Text(if (arabic) "تفاصيل التذكير" else "Reminder details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(12.dp))
                        TriggerChoices(trigger, arabic) { triggerKey = it.key }
                        Spacer(Modifier.height(12.dp))
                        if (trigger != MaintenanceTrigger.ODOMETER) {
                            OutlinedTextField(
                                value = dueDate,
                                onValueChange = { dueDate = it.toEnglishNumerals() },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text(if (arabic) "التاريخ (YYYY-MM-DD)" else "Date (YYYY-MM-DD)") },
                                leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null) },
                                singleLine = true,
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                        if (trigger != MaintenanceTrigger.DATE) {
                            OutlinedTextField(
                                value = dueOdometer,
                                onValueChange = { dueOdometer = it.toEnglishNumerals().filter(Char::isDigit) },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text(if (arabic) "قراءة العداد المستهدفة (كم)" else "Target odometer (km)") },
                                leadingIcon = { Icon(Icons.Rounded.Speed, null) },
                                singleLine = true,
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (trigger != MaintenanceTrigger.ODOMETER) {
                                OutlinedTextField(
                                    value = beforeDays,
                                    onValueChange = { beforeDays = it.toEnglishNumerals().filter(Char::isDigit) },
                                    modifier = Modifier.weight(1f),
                                    label = { Text(if (arabic) "قبل (أيام)" else "Before (days)") },
                                    singleLine = true,
                                )
                            }
                            if (trigger != MaintenanceTrigger.DATE) {
                                OutlinedTextField(
                                    value = beforeKm,
                                    onValueChange = { beforeKm = it.toEnglishNumerals().filter(Char::isDigit) },
                                    modifier = Modifier.weight(1f),
                                    label = { Text(if (arabic) "قبل (كم)" else "Before (km)") },
                                    singleLine = true,
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = hideAfterDays,
                            onValueChange = { hideAfterDays = it.toEnglishNumerals().filter(Char::isDigit) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (arabic) "إخفاء بعد الإنجاز (أيام)" else "Hide after completion (days)") },
                            leadingIcon = { Icon(Icons.Rounded.VisibilityOff, null) },
                            singleLine = true,
                        )
                        validationMessage?.let {
                            Spacer(Modifier.height(8.dp))
                            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = {
                                val parsedDate = if (trigger == MaintenanceTrigger.ODOMETER) null else parseInputDate(dueDate)
                                val parsedOdometer = if (trigger == MaintenanceTrigger.DATE) null else dueOdometer.toIntOrNull()
                                validationMessage = when {
                                    title.isBlank() -> if (arabic) "اكتب اسم التذكير" else "Enter a reminder name"
                                    trigger != MaintenanceTrigger.ODOMETER && parsedDate == null -> if (arabic) "أدخل تاريخًا صحيحًا" else "Enter a valid date"
                                    trigger != MaintenanceTrigger.DATE && parsedOdometer == null -> if (arabic) "أدخل قراءة عداد صحيحة" else "Enter a valid odometer"
                                    else -> null
                                }
                                if (validationMessage == null) {
                                    onSave(
                                        (existing ?: MaintenanceEntity(title = title.trim(), dueOdometerKm = null, dueAt = null)).copy(
                                            title = title.trim(),
                                            category = categoryKey,
                                            dueAt = parsedDate,
                                            dueOdometerKm = parsedOdometer,
                                            triggerMode = trigger.key,
                                            remindBeforeDays = beforeDays.toIntOrNull(),
                                            remindBeforeKm = beforeKm.toIntOrNull(),
                                            hideAfterDays = hideAfterDays.toIntOrNull(),
                                            notifiedAt = null,
                                        ),
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp),
                            shape = RoundedCornerShape(22.dp),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (arabic) "حفظ التذكير" else "Save reminder", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryChoice(
    category: MaintenanceCategory,
    selected: Boolean,
    arabic: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier.heightIn(min = 68.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground,
    ) {
        Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(categoryIcon(category.key), null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Text(if (arabic) category.titleAr else category.titleEn, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun TriggerChoices(current: MaintenanceTrigger, arabic: Boolean, onSelect: (MaintenanceTrigger) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MaintenanceTrigger.entries.forEach { trigger ->
            val selected = trigger == current
            Surface(
                modifier = Modifier.weight(1f).heightIn(min = 64.dp).clickable { onSelect(trigger) },
                shape = RoundedCornerShape(16.dp),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        when (trigger) {
                            MaintenanceTrigger.DATE -> if (arabic) "التاريخ" else "Date"
                            MaintenanceTrigger.ODOMETER -> if (arabic) "العداد" else "Odometer"
                            MaintenanceTrigger.FIRST -> if (arabic) "أيهما أولًا" else "Whichever first"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

private fun categoryIcon(key: String): ImageVector = when (MaintenanceCategory.fromKey(key)) {
    MaintenanceCategory.OIL -> Icons.Rounded.WaterDrop
    MaintenanceCategory.SERVICE -> Icons.Rounded.DirectionsCar
    MaintenanceCategory.TIRES -> Icons.Rounded.TireRepair
    MaintenanceCategory.INSURANCE -> Icons.Rounded.Shield
    MaintenanceCategory.BATTERY -> Icons.Rounded.BatteryChargingFull
    MaintenanceCategory.INSPECTION -> Icons.AutoMirrored.Rounded.FactCheck
    MaintenanceCategory.REGISTRATION -> Icons.Rounded.Description
    MaintenanceCategory.OTHER -> Icons.Rounded.MoreHoriz
}

private fun categoryTitle(key: String, arabic: Boolean): String = MaintenanceCategory.fromKey(key).let {
    if (arabic) it.titleAr else it.titleEn
}

private fun dueText(item: MaintenanceEntity, arabic: Boolean): String = buildList {
    item.dueAt?.let { add(formatDate(it, arabic)) }
    item.dueOdometerKm?.let { add(if (arabic) "عند ${formatNumber(it)} كم" else "at ${formatNumber(it)} km") }
}.joinToString(if (arabic) " · " else " · ").ifBlank { "—" }.toEnglishNumerals()

private fun remainingText(item: MaintenanceEntity, now: Long, odometerKm: Int?, arabic: Boolean): String {
    val days = item.daysRemaining(now)
    val kilometers = item.kilometersRemaining(odometerKm)
    return when {
        days != null && kilometers != null -> if (arabic) {
            "${days.absoluteValue} يومًا أو ${formatNumber(kilometers.absoluteValue)} كم، أيهما أولًا"
        } else "${days.absoluteValue} days or ${formatNumber(kilometers.absoluteValue)} km, whichever comes first"
        days != null -> if (arabic) "${days.absoluteValue} يومًا" else "${days.absoluteValue} days"
        kilometers != null -> if (arabic) "${formatNumber(kilometers.absoluteValue)} كم" else "${formatNumber(kilometers.absoluteValue)} km"
        else -> "—"
    }.toEnglishNumerals()
}

private fun statusText(item: MaintenanceEntity, now: Long, odometerKm: Int?, arabic: Boolean): String = when (item.status(now, odometerKm)) {
    MaintenanceStatus.COMPLETED -> if (arabic) "مكتمل" else "Completed"
    MaintenanceStatus.DUE -> if (arabic) "مستحق الآن" else "Due now"
    MaintenanceStatus.UPCOMING -> item.daysRemaining(now)?.let {
        if (arabic) "بعد ${it.coerceAtLeast(0)} يومًا" else "In ${it.coerceAtLeast(0)} days"
    } ?: item.kilometersRemaining(odometerKm)?.let {
        if (arabic) "متبقي ${formatNumber(it.coerceAtLeast(0))} كم" else "${formatNumber(it.coerceAtLeast(0))} km left"
    } ?: "—"
}.toEnglishNumerals()

private fun reminderLeadText(item: MaintenanceEntity, arabic: Boolean): String {
    val parts = buildList {
        item.remindBeforeDays?.let { add(if (arabic) "$it أيام" else "$it days") }
        item.remindBeforeKm?.let { add(if (arabic) "${formatNumber(it)} كم" else "${formatNumber(it)} km") }
    }
    return parts.joinToString(if (arabic) " أو " else " or ").ifBlank { "—" }.toEnglishNumerals()
}

private fun hideAfterText(item: MaintenanceEntity, arabic: Boolean): String = item.hideAfterDays?.let {
    if (arabic) "$it يومًا من تأكيد الإنجاز" else "$it days after completion"
}?.toEnglishNumerals() ?: if (arabic) "لا يختفي تلقائيًا" else "Never hides automatically"

private fun reminderProgress(item: MaintenanceEntity, now: Long, odometerKm: Int?): Float {
    val days = item.daysRemaining(now)
    val kilometers = item.kilometersRemaining(odometerKm)
    val dayProgress = days?.let { (1f - it.coerceIn(0, 30) / 30f) }
    val kilometerProgress = kilometers?.let { (1f - it.coerceIn(0, 5_000) / 5_000f) }
    return listOfNotNull(dayProgress, kilometerProgress).maxOrNull()?.coerceIn(0.04f, 1f) ?: .04f
}

private fun formatDate(millis: Long, arabic: Boolean): String =
    SimpleDateFormat("dd MMMM yyyy", if (arabic) Locale.Builder().setLanguage("ar").build() else Locale.ENGLISH)
        .format(Date(millis))
        .toEnglishNumerals()

private fun formatInputDate(millis: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

private fun defaultInputDate(): String = Calendar.getInstance().apply { add(Calendar.MONTH, 1) }.time.let {
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(it)
}

private fun parseInputDate(value: String): Long? = runCatching {
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(value)?.time
}.getOrNull()

private fun formatNumber(value: Int): String = NumberFormat.getIntegerInstance(Locale.US).format(value)
