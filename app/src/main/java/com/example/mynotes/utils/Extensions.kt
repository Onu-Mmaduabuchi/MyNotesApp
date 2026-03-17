package com.example.mynotes.utils

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.example.mynotes.data.local.NoteEntity
import com.example.mynotes.data.local.TaskEntity
import com.example.mynotes.domain.model.Note
import com.example.mynotes.domain.model.Task
import com.example.mynotes.ui.screens.add_edit.AddEditState

fun NoteEntity.toNote(): Note {
    val note = Note(
        id = this.id,
        title = this.title,
        content = this.content,
        timestamp = this.timestamp
    )

    return note
}

fun Note.toNoteEntity(): NoteEntity {
    val noteEntity = NoteEntity(
        id = this.id,
        title = this.title,
        content = this.content,
        timestamp = this.timestamp
    )

    return noteEntity
}

fun TaskEntity.toTask(): Task {
    val task = Task(
        id = this.id,
        content = this.content,
        timestamp = this.timeStamp,
        completed = this.completed
    )

    return task
}

fun Task.toTaskEntity(): TaskEntity {
    val taskEntity = TaskEntity(
        id = this.id,
        content = this.content,
        completed = this.completed,
        timeStamp = this.timestamp
    )

    return taskEntity
}

val AddEditState.isNoteSavable: Boolean
    get() =
        editingNote.title.isNotBlank() ||
                editingNote.content.isNotBlank()


fun NavHostController.navigateBottomBar(route: String) {
    if (currentDestination?.route == route) return

    navigate(route) {
        launchSingleTop = true
        restoreState = true
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
    }
}