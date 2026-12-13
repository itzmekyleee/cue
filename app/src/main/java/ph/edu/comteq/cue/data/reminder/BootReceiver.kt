package ph.edu.comteq.cue.data.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ph.edu.comteq.cue.data.datastore.SettingsDataStore

/** Restores the daily reminder after a reboot or an app update. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = SettingsDataStore(context)
                if (settings.reminderEnabled.first()) {
                    ReminderScheduler(context).schedule(
                        hour = settings.reminderHour.first(),
                        minute = settings.reminderMinute.first()
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
