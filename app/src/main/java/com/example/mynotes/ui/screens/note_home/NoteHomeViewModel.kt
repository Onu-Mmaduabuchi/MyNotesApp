package com.example.mynotes.ui.screens.note_home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mynotes.domain.model.LayoutStyle
import com.example.mynotes.domain.model.Note
import com.example.mynotes.domain.use_case.NoteHomeUseCase
import com.example.mynotes.utils.toNote
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class NoteHomeViewModel @Inject constructor(
    private val repo: NoteHomeUseCase
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedIds = MutableStateFlow<Set<Int>>(emptySet())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val notesFlow: Flow<List<Note>> =
        searchQuery
            .debounce(300)
            .distinctUntilChanged()
            .flatMapLatest { query ->
                val source = if (query.isBlank()) {
                    repo.getNoteStream()
                } else {
                    repo.searchNoteByTitle(query)
                }

                source.map { entities -> entities.map { it.toNote() } }
                    .flowOn(Dispatchers.IO)
            }

    private val layoutFlow: Flow<LayoutStyle> =
        repo.userPrefSetting()
            .map { it.layoutStyle }
            .flowOn(Dispatchers.IO)

    val uiState: StateFlow<NoteHomeUiState> =
        combine(
            notesFlow,
            searchQuery,
            selectedIds,
            layoutFlow
        ) { notes, query, selected, layout ->

            val allSelected =
                notes.isNotEmpty() && selected.size == notes.size

            NoteHomeUiState(
                notes = notes,
                noteSearchQuery = query,
                layoutStyle = layout,
                selectedIds = selected,
                selectedCount = selected.size,
                allNotesSelected = allSelected,
                isEmpty = notes.isEmpty()
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = NoteHomeUiState()
            )


    fun onEvent(event: NoteHomeEvent) {
        when (event) {

            is NoteHomeEvent.OnSearchQueryChange -> {
                viewModelScope.launch(Dispatchers.Main) {
                    searchQuery.value = event.query
                }
            }

            is NoteHomeEvent.OnNoteClick -> {
                if (selectedIds.value.isEmpty()) {
                    // Navigation handled in UI
                } else {
                    toggleSelection(event.id)
                }
            }

            is NoteHomeEvent.OnNoteLongClick -> {
                toggleSelection(event.id)
            }

            is NoteHomeEvent.OnLayoutChange -> {
                viewModelScope.launch(Dispatchers.IO) {
                    repo.setLayoutStyle(event.layoutStyle)
                }
            }

            NoteHomeEvent.ToggleAllSelection -> {
                viewModelScope.launch(Dispatchers.Main) {
                    val currentNotes = uiState.value.notes
                    selectedIds.value =
                        if (uiState.value.allNotesSelected) {
                            emptySet()
                        } else {
                            currentNotes.map { it.id }.toSet()
                        }
                }
            }

            NoteHomeEvent.ClearSelection -> {
                selectedIds.value = emptySet()
            }

            NoteHomeEvent.DeleteSelected -> {
                deleteSelectedNotes()
            }
        }
    }

    private fun toggleSelection(id: Int) {
        viewModelScope.launch(Dispatchers.Main) {
            selectedIds.value =
                if (id in selectedIds.value) {
                    selectedIds.value - id
                } else {
                    selectedIds.value + id
                }
        }
    }

    private fun deleteSelectedNotes() {
        viewModelScope.launch(Dispatchers.IO) {
            val ids = selectedIds.value
            if (ids.isNotEmpty()) {
                repo.deleteNotesByIDs(ids.toList())
                withContext(Dispatchers.Main) {
                    selectedIds.value = emptySet()
                }
            }
        }
    }
}
