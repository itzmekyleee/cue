package ph.edu.comteq.cue.ui.subjects

import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import ph.edu.comteq.cue.data.local.entity.Subject
import ph.edu.comteq.cue.data.repository.CardRepository
import ph.edu.comteq.cue.data.repository.SubjectRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.seconds

class SubjectsViewModel(
    private val repository: SubjectRepository,
    cardRepository: CardRepository
) : ViewModel() {
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    init {
        viewModelScope.launch {
            repository.subjects.first()
            _isLoading.value = false
        }
    }

    val totalDueCount: StateFlow<Int> = cardRepository.totalDueCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )
    private val pendingDeleteIds = MutableStateFlow<Set<Long>>(emptySet())
    private val allSubjects: StateFlow<List<Subject>> = repository.subjects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val subjects: StateFlow<List<Subject>> = combine(
        allSubjects,
        pendingDeleteIds
    ) { subjects, hiddenIds ->
        subjects.filterNot { it.id in hiddenIds }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun addSubject(name: String, colorKey: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            if (repository.nameExists(name)) {
                _message.value = "A subject named \"${name.trim()}\" already exists"
            } else {
                repository.add(name, colorKey)
                _message.value = "Subject added"
            }
        }
    }

    fun renameSubject(subject: Subject, newName: String, colorKey: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            if (repository.nameExists(newName, excludeId = subject.id)) {
                _message.value = "A subject named \"${newName.trim()}\" already exists"
            } else {
                repository.rename(subject, newName, colorKey)
                _message.value = "Subject updated"
            }
        }
    }

    fun consumeMessage() {
        _message.value = null
    }

    fun deleteSubject(subject: Subject) {
        pendingDeleteIds.value += subject.id
        viewModelScope.launch {
            delay(5.seconds)
            if (subject.id in pendingDeleteIds.value) {
                repository.delete(subject)
                pendingDeleteIds.value -= subject.id
            }
        }
    }

    fun undoSubjectDelete(subject: Subject) {
        pendingDeleteIds.value -= subject.id
    }
}