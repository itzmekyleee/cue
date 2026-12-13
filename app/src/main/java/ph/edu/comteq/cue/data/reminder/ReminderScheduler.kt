package ph.edu.comteq.cue.data.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

/**
 * Schedules one daily study reminder with AlarmManager. The receiver shows the
 * notification and then schedules the next day's reminder.
 */
class ReminderScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(hour: Int, minute: Int) {
        createChannel()

        val intent = Intent(context, ReviewReminderReceiver::class.java)
            .setAction(ACTION_SHOW_REMINDER)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // setAndAllowWhileIdle is not exact, but it does not require the
        // SCHEDULE_EXACT_ALARM permission and is precise enough for a study nudge.
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            ReminderTime.nextTrigger(hour, minute),
            pendingIntent
        )
    }

    fun cancel() {
        val intent = Intent(context, ReviewReminderReceiver::class.java)
            .setAction(ACTION_SHOW_REMINDER)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    companion object {
        const val CHANNEL_ID = "review_reminders"
        const val CHANNEL_NAME = "Study reminders"
        const val REMINDER_REQUEST_CODE = 4102
        const val ACTION_SHOW_REMINDER = "ph.edu.comteq.cue.action.SHOW_REMINDER"
        const val EXTRA_OPEN_REVIEW = "ph.edu.comteq.cue.extra.OPEN_REVIEW"
    }

    private fun createChannel() {
        createNotificationChannel(context)
    }
}

fun createNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(NotificationManager::class.java)
    val channel = NotificationChannel(
        ReminderScheduler.CHANNEL_ID,
        ReminderScheduler.CHANNEL_NAME,
        NotificationManager.IMPORTANCE_DEFAULT
    ).apply {
        description = "Daily reminders to review cards that are due"
    }
    manager.createNotificationChannel(channel)
}
