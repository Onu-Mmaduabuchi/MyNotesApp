package com.example.mynotes.ui.screens.noteAppNav

sealed class AppRoute(val route: String) {

    object NoteHome : AppRoute("note_home")

    object AddEditNote : AppRoute("add_edit_note?noteId={noteId}") {
        const val NOTE_ID_ARG = "noteId"

        fun createRoute(noteId: Int? = null): String {
            return noteId?.let {
                "add_edit_note?noteId=$it"
            } ?: "add_edit_note"
        }
    }

    object TaskHome : AppRoute("task_home")
}
