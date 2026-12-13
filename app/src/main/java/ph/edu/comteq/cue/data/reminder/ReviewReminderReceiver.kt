package ph.edu.comteq.cue.data.reminder

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ph.edu.comteq.cue.MainActivity
import ph.edu.comteq.cue.R
import ph.edu.comteq.cue.data.datastore.SettingsDataStore
import ph.edu.comteq.cue.data.local.AppDatabase

class ReviewReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderScheduler.ACTION_SHOW_REMINDER) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = SettingsDataStore(context)
                if (!settings.reminderEnabled.first()) return@launch

                val hour = settings.reminderHour.first()
                val minute = settings.reminderMinute.first()
                val dueCount = AppDatabase.getInstance(context)
                    .cardDao()
                    .countDueNow(System.currentTimeMillis())

                if (dueCount > 0) {
                    showReminderNotification(context, dueCount)
                }

                // AlarmManager one-shot alarms do not repeat, so schedule tomorrow.
                ReminderScheduler(context).schedule(hour, minute)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

private fun showReminderNotification(context: Context, dueCount: Int) {
    createNotificationChannel(context)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    val openReviewIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(ReminderScheduler.EXTRA_OPEN_REVIEW, true)
    }
    val contentIntent = PendingIntent.getActivity(
        context,
        ReminderScheduler.REMINDER_REQUEST_CODE,
        openReviewIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val cardLabel = if (dueCount == 1) "card is" else "cards are"
    val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle("Time to review")
        .setContentText("$dueCount $cardLabel due. Keep your study streak going.")
        .setContentIntent(contentIntent)
        .setAutoCancel(true)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .build()

    NotificationManagerCompat.from(context).notify(REMINDER_NOTIFICATION_ID, notification)
}

private const val REMINDER_NOTIFICATION_ID = 4103
