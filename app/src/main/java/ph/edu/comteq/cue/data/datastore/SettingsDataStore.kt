package ph.edu.comteq.cue.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "cue_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val SORT_BY_TITLE = booleanPreferencesKey("sort_by_title")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    }

    val theme: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.THEME] ?: "system"
    }

    val dailyGoal: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.DAILY_GOAL] ?: 20
    }

    val sortByTitle: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.SORT_BY_TITLE] ?: false
    }

    val reminderEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.REMINDER_ENABLED] ?: false
    }

    val reminderHour: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.REMINDER_HOUR] ?: DEFAULT_REMINDER_HOUR
    }

    val reminderMinute: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.REMINDER_MINUTE] ?: DEFAULT_REMINDER_MINUTE
    }

    suspend fun setTheme(value: String) {
        context.dataStore.edit { prefs -> prefs[Keys.THEME] = value }
    }

    suspend fun setDailyGoal(value: Int) {
        context.dataStore.edit { prefs -> prefs[Keys.DAILY_GOAL] = value }
    }

    suspend fun setSortByTitle(value: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.SORT_BY_TITLE] = value }
    }

    suspend fun setReminderEnabled(value: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.REMINDER_ENABLED] = value }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REMINDER_HOUR] = hour
            prefs[Keys.REMINDER_MINUTE] = minute
        }
    }

    companion object {
        const val DEFAULT_REMINDER_HOUR = 20
        const val DEFAULT_REMINDER_MINUTE = 0
    }
}