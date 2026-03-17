package com.example.mynotes.data.repository

import com.example.mynotes.data.local.NoteAppDao
import com.example.mynotes.data.local.NoteEntity
import com.example.mynotes.data.local.TaskEntity
import com.example.mynotes.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow

class NoteRepositoryImpl(
    private val noteAppDao: NoteAppDao
) : NoteRepository {
    override fun getAllNotes(): Flow<List<NoteEntity>> = noteAppDao.getAllNotes()

    override suspend fun getNoteById(id: Int): NoteEntity? = noteAppDao.getNoteById(id = id)

    override fun searchNotesByTitle(title: String): Flow<List<NoteEntity>> =
        noteAppDao.searchNotesByTitle(title = title)

    override suspend fun insertNote(note: NoteEntity) = noteAppDao.insertNote(note = note)

//    override suspend fun updateNote(note: NoteEntity) = noteAppDao.updateNote(note = note)

    override suspend fun deleteNote(note: NoteEntity) = noteAppDao.deleteNote(note = note)

    override suspend fun deleteNoteByID(ids: List<Int>) {
        noteAppDao.deleteNotesByIds(noteIds = ids)
    }

    override fun getAllTasks(): Flow<List<TaskEntity>> = noteAppDao.getAllTasks()

    override suspend fun getTaskById(id: Int): TaskEntity? = noteAppDao.getTaskById(id = id)

    override fun searchTasksByContent(content: String): Flow<List<TaskEntity>> =
        noteAppDao.searchTasksByContent(content = content)

    override suspend fun insertTask(task: TaskEntity) = noteAppDao.insertTask(task = task)
    override suspend fun updateTask(task: TaskEntity) = noteAppDao.updateTask(task = task)

    override suspend fun deleteTask(task: TaskEntity) = noteAppDao.deleteTask(task = task)

    override suspend fun deleteTaskByID(ids: List<Int>) {
        noteAppDao.deleteTasksByIds(taskIds = ids)
    }


}