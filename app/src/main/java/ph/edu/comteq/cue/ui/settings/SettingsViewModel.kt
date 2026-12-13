package ph.edu.comteq.cue.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ph.edu.comteq.cue.data.datastore.SettingsDataStore
import ph.edu.comteq.cue.data.reminder.ReminderScheduler
import ph.edu.comteq.cue.data.repository.SubjectRepository

class SettingsViewModel(
    private val dataStore: SettingsDataStore,
    private val subjectRepository: SubjectRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        viewModelScope.launch {
            combine(
                dataStore.theme,
                dataStore.dailyGoal,
                dataStore.sortByTitle
            ) { _, _, _ -> Unit }.first()
            _isLoading.value = false
        }
    }

    val theme: StateFlow<String> = dataStore.theme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "system")

    val dailyGoal: StateFlow<Int> = dataStore.dailyGoal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 20)

    val sortByTitle: StateFlow<Boolean> = dataStore.sortByTitle
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val reminderEnabled: StateFlow<Boolean> = dataStore.reminderEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val reminderHour: StateFlow<Int> = dataStore.reminderHour
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            SettingsDataStore.DEFAULT_REMINDER_HOUR
        )

    val reminderMinute: StateFlow<Int> = dataStore.reminderMinute
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            SettingsDataStore.DEFAULT_REMINDER_MINUTE
        )

    fun setTheme(value: String) {
        viewModelScope.launch { dataStore.setTheme(value) }
    }

    fun setDailyGoal(value: Int) {
        viewModelScope.launch { dataStore.setDailyGoal(value) }
    }

    fun setSortByTitle(value: Boolean) {
        viewModelScope.launch { dataStore.setSortByTitle(value) }
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.setReminderEnabled(enabled)
            if (enabled) {
                reminderScheduler.schedule(
                    hour = dataStore.reminderHour.first(),
                    minute = dataStore.reminderMinute.first()
                )
            } else {
                reminderScheduler.cancel()
            }
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            dataStore.setReminderTime(hour, minute)
            if (dataStore.reminderEnabled.first()) {
                reminderScheduler.schedule(hour, minute)
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch { subjectRepository.clearAll() }
    }
}