package com.example.mynotes.ui.screens.add_edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mynotes.domain.model.SnackBarMessage
import com.example.mynotes.domain.use_case.NoteAddEditUseCase
import com.example.mynotes.ui.screens.noteAppNav.AppRoute
import com.example.mynotes.utils.toNote
import com.example.mynotes.utils.toNoteEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject


@HiltViewModel
class NoteAddEditViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repo: NoteAddEditUseCase
) : ViewModel() {

    private val noteId: Int = savedStateHandle.get<Int>(AppRoute.AddEditNote.NOTE_ID_ARG) ?: -1

    private val _snackbarEvent = MutableSharedFlow<String>(
        replay = 0,
        extraBufferCapacity = 1
    )
    val snackbarEvent = _snackbarEvent.asSharedFlow()

    private val _uiState = MutableStateFlow(AddEditState())
    val uiState: StateFlow<AddEditState> = _uiState.asStateFlow()

    init {
        if (noteId != -1) {
            viewModelScope.launch(Dispatchers.IO) {
                val note = repo.getNoteById(noteId)?.toNote()
                note?.let {
                    withContext(Dispatchers.Main) {
                        _uiState.update { currentState ->
                            currentState.copy(
                                editingNote = note,
                                currentNoteId = noteId
                            )
                        }
                    }
                }
            }
        }
    }

    private fun emitSnackbar(message: String) {
        viewModelScope.launch(Dispatchers.Main) {
            _snackbarEvent.emit(message)
        }
    }

    fun onEvent(event: AddEditEvent) {
        when (event) {

            AddEditEvent.DeleteNote -> {
                viewModelScope.launch(Dispatchers.IO) {
                    if (noteId != -1) {
                        repo.deleteNote(_uiState.value.editingNote.toNoteEntity())
                        emitSnackbar(SnackBarMessage.noteDeleted)
                    }
                }
            }

            AddEditEvent.SaveNote -> {
                viewModelScope.launch(Dispatchers.IO) {
                    val newNote =
                        _uiState.value.editingNote.copy(timestamp = System.currentTimeMillis())
                    repo.insertNote(newNote.toNoteEntity())
                    if (noteId != -1) {
                        emitSnackbar(SnackBarMessage.noteUpdated)
                    } else {
                        emitSnackbar(SnackBarMessage.newNoteCreated)
                    }
                }
            }

            is AddEditEvent.OnContentQueryChanged -> {
                _uiState.update {
                    it.copy(
                        editingNote = it.editingNote.copy(content = event.value)
                    )
                }
            }

            is AddEditEvent.OnTitleQueryChanged -> {
                _uiState.update {
                    it.copy(
                        editingNote = it.editingNote.copy(title = event.value)
                    )
                }
            }
        }
    }
}