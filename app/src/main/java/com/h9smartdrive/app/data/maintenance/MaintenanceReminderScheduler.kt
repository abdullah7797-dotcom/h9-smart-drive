package com.h9smartdrive.app.data.maintenance

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.h9smartdrive.app.H9Application
import com.h9smartdrive.app.MainActivity
import com.h9smartdrive.app.data.local.MaintenanceEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object MaintenanceReminderScheduler {
    private const val CHANNEL_ID = "maintenance_reminders"
    private const val EXTRA_ID = "maintenance_id"
    private const val EXTRA_TITLE = "maintenance_title"
    private const val DAY_MILLIS = 24 * 60 * 60 * 1_000L

    fun schedule(context: Context, item: MaintenanceEntity) {
        cancel(context, item.id)
        val dueAt = item.dueAt ?: return
        if (item.completed || item.id <= 0) return
        val reminderAt = dueAt - (item.remindBeforeDays ?: 0).coerceAtLeast(0) * DAY_MILLIS
        if (reminderAt <= System.currentTimeMillis()) {
            show(context, item.id, item.title)
            return
        }
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            reminderAt,
            reminderPendingIntent(context, item.id, item.title),
        )
    }

    fun cancel(context: Context, id: Long) {
        if (id <= 0) return
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.cancel(reminderPendingIntent(context, id, ""))
        context.getSystemService(NotificationManager::class.java).cancel(id.toNotificationId())
    }

    fun show(context: Context, id: Long, title: String): Boolean {
        createChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return false

        val openApp = PendingIntent.getActivity(
            context,
            id.toNotificationId(),
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("H9 Smart Drive")
            .setContentText("موعد قريب: $title")
            .setStyle(NotificationCompat.BigTextStyle().bigText("موعد صيانة قريب لسيارتك: $title"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openApp)
            .build()
        context.getSystemService(NotificationManager::class.java).notify(id.toNotificationId(), notification)
        return true
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "مواعيد صيانة السيارة",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply { description = "تنبيهات الصيانة والتأمين والفحص والمواعيد المرتبطة بالعداد" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun reminderPendingIntent(context: Context, id: Long, title: String): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            id.toNotificationId(),
            Intent(context, MaintenanceReminderReceiver::class.java)
                .putExtra(EXTRA_ID, id)
                .putExtra(EXTRA_TITLE, title),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    internal fun receive(context: Context, intent: Intent): Long {
        val id = intent.getLongExtra(EXTRA_ID, 0L)
        val shown = show(
            context = context,
            id = id,
            title = intent.getStringExtra(EXTRA_TITLE).orEmpty(),
        )
        return if (shown) id else 0L
    }

    private fun Long.toNotificationId(): Int = (this xor (this ushr 32)).toInt()
}

class MaintenanceReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = MaintenanceReminderScheduler.receive(context, intent)
        if (id <= 0) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                (context.applicationContext as H9Application).database.dao()
                    .markMaintenanceNotified(id, System.currentTimeMillis())
            }
            pendingResult.finish()
        }
    }
}

class MaintenanceRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val reminders = (context.applicationContext as H9Application).database.dao()
                    .observeMaintenance()
                    .first()
                reminders.filterNot { it.completed }.forEach {
                    MaintenanceReminderScheduler.schedule(context, it)
                }
            }
            pendingResult.finish()
        }
    }
}
