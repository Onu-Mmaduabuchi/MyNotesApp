package com.example.mynotes.ui.screens.add_edit

import com.example.mynotes.domain.model.Note

data class AddEditState(
    val currentNoteId: Int = -1,
    val editingNote: Note = note
    )

sealed interface AddEditEvent {
    object SaveNote : AddEditEvent
    object DeleteNote : AddEditEvent


    data class OnTitleQueryChanged(val value: String) : AddEditEvent
    data class OnContentQueryChanged(val value: String) : AddEditEvent

}

val note = Note(title = "", content = "", timestamp = 12L)