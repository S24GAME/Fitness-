package com.s24game.fitness.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.s24game.fitness.MainActivity
import com.s24game.fitness.R
import com.s24game.fitness.data.Reminder
import com.s24game.fitness.data.Store
import java.util.Calendar

object ReminderScheduler {
    const val CHANNEL_ID = "fitness_reminders"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                manager.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "Fitness Reminders", NotificationManager.IMPORTANCE_HIGH)
                        .apply { description = "Workout, meal, water and sleep reminders" }
                )
            }
        }
    }

    fun scheduleAll(context: Context) {
        ensureChannel(context)
        val store = Store(context)
        store.reminders().forEachIndexed { index, reminder ->
            if (reminder.enabled) schedule(context, index, reminder) else cancel(context, index)
        }
    }

    fun schedule(context: Context, index: Int, reminder: Reminder) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        val trigger = nextTriggerMillis(reminder.hour, reminder.minute)
        val pending = pendingIntent(context, index, reminder.label)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarm.canScheduleExactAlarms()) {
                alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
            } else {
                alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
            }
        } catch (e: SecurityException) {
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
        }
    }

    fun cancel(context: Context, index: Int) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        alarm.cancel(pendingIntent(context, index, ""))
    }

    private fun pendingIntent(context: Context, index: Int, label: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("label", label)
            putExtra("index", index)
        }
        return PendingIntent.getBroadcast(
            context, 1000 + index, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun nextTriggerMillis(hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1)
        return cal.timeInMillis
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val label = intent.getStringExtra("label") ?: "Fitness Reminder"
        ReminderScheduler.ensureChannel(context)
        val openIntent = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val message = when {
            label.contains("Workout", true) -> "Time for today's mission. Your streak is waiting!"
            label.contains("Meal", true) -> "Protein time. Hit your daily target, bro."
            label.contains("Water", true) -> "Drink water. Muscles grow when you hydrate."
            label.contains("Sleep", true) -> "Sleep time. Recovery builds the body."
            else -> "Stay consistent. Never give up!"
        }
        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(label)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()
        val manager = context.getSystemService(NotificationManager::class.java)
        try {
            manager.notify(2000 + (intent.getIntExtra("index", 0)), notification)
        } catch (e: SecurityException) {
            // Notification permission not granted yet.
        }
        // Reschedule for tomorrow.
        ReminderScheduler.scheduleAll(context)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.scheduleAll(context)
        }
    }
}
