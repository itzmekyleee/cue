package ph.edu.comteq.cue.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ph.edu.comteq.cue.data.datastore.SettingsDataStore
import ph.edu.comteq.cue.data.local.entity.Note
import ph.edu.comteq.cue.data.repository.CardRepository
import ph.edu.comteq.cue.data.repository.NoteRepository
import kotlin.time.Duration.Companion.seconds

class NotesListViewModel(
    private val subjectId: Long,
    private val repository: NoteRepository,
    cardRepository: CardRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {
    private val searchText = MutableStateFlow("")
    private val selectedTag = MutableStateFlow("")
    private val sortByTitle = MutableStateFlow(false)
    private val pendingDeleteIds = MutableStateFlow<Set<Long>>(emptySet())

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        viewModelScope.launch {
            sortByTitle.value = settingsDataStore.sortByTitle.first()
        }
        viewModelScope.launch {
            repository.getNotes(subjectId).first()
            _isLoading.value = false
        }
    }

    val notes: StateFlow<List<Note>> = combine(
        searchText, selectedTag, sortByTitle
    ) { query, tag, byTitle -> Triple(query, tag, byTitle) }
        .flatMapLatest { (query, tag, byTitle) ->
            repository.getNotes(subjectId, query, tag, byTitle)
        }
        .combine(pendingDeleteIds) { notes, hiddenIds ->
            notes.filterNot { it.id in hiddenIds }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val tags: StateFlow<List<String>> = repository.getTags(subjectId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val dueCount: StateFlow<Int> = cardRepository.dueCount(subjectId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = 0
        )

    fun onSearchTextChange(text: String) {
        searchText.value = text
    }

    fun onSelectedTagChange(tag: String) {
        selectedTag.value = tag
    }

    fun onSortByTitle() {
        sortByTitle.value = !sortByTitle.value
    }

    fun onTagSelected(tag: String) {
        selectedTag.value = tag
    }

    fun onSortByTitle(byTitle: Boolean) {
        sortByTitle.value = byTitle
    }

    fun deleteNote(note: Note) {
        pendingDeleteIds.value += note.id
        viewModelScope.launch {
            delay(5.seconds)
            if (note.id in pendingDeleteIds.value) {
                repository.delete(note)
                pendingDeleteIds.value -= note.id
            }
        }
    }

    fun undoNoteDelete(note: Note) {
        pendingDeleteIds.value -= note.id
    }
}