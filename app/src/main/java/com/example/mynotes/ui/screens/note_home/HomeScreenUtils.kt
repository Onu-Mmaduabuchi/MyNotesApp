package com.example.mynotes.ui.screens.note_home

import com.example.mynotes.domain.model.LayoutStyle
import com.example.mynotes.domain.model.Note

data class NoteHomeUiState(
    val notes: List<Note> = emptyList(),
    val noteSearchQuery: String = "",
    val layoutStyle: LayoutStyle = LayoutStyle.LIST,
    val selectedIds: Set<Int> = emptySet(),
    val selectedCount: Int = 0,
    val allNotesSelected: Boolean = false,
    val isEmpty: Boolean = true
)

sealed class NoteHomeEvent {

    data class OnSearchQueryChange(val query: String) : NoteHomeEvent()

    data class OnNoteClick(val id: Int) : NoteHomeEvent()

    data class OnNoteLongClick(val id: Int) : NoteHomeEvent()

    data class OnLayoutChange(val layoutStyle: LayoutStyle) : NoteHomeEvent()

    object ToggleAllSelection : NoteHomeEvent()

    object ClearSelection : NoteHomeEvent()

    object DeleteSelected : NoteHomeEvent()
}