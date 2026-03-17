package com.example.mynotes.domain.repository

import com.example.mynotes.data.local.NoteEntity
import com.example.mynotes.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow

interface NoteRepository {

    // ---------- Notes ----------

    // Get all the available notes in the database
    fun getAllNotes(): Flow<List<NoteEntity>>

    // Get a note by the provided id
    suspend fun getNoteById(id: Int): NoteEntity?

    // Get stream of notes that match the provided title
    fun searchNotesByTitle(title: String): Flow<List<NoteEntity>>

    // Insert a new note
    suspend fun insertNote(note: NoteEntity)

//    // Update an existing note
//    suspend fun updateNote(note: NoteEntity)

    // Delete a note
    suspend fun deleteNote(note: NoteEntity)

    // Delete notes by IDs
    suspend fun deleteNoteByID(ids: List<Int>)


    // ---------- Tasks ----------

    // Get all the available tasks in the database
    fun getAllTasks(): Flow<List<TaskEntity>>

    // Get a task by the provided id
    suspend fun getTaskById(id: Int): TaskEntity?

    // Get stream of tasks that match the provided title
    fun searchTasksByContent(content: String): Flow<List<TaskEntity>>

    // Insert a new task
    suspend fun insertTask(task: TaskEntity)

    // Update an existing task
    suspend fun updateTask(task: TaskEntity)

    // Delete a task
    suspend fun deleteTask(task: TaskEntity)

    // Delete tasks by IDs
    suspend fun deleteTaskByID(ids: List<Int>)
}
