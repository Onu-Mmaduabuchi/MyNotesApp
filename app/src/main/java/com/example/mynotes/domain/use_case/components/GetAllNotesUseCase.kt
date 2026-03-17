package com.example.mynotes.domain.use_case.components

import com.example.mynotes.data.local.NoteEntity
import com.example.mynotes.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllNotesUseCase @Inject constructor(
    private val repo: NoteRepository
) {
    operator fun invoke(): Flow<List<NoteEntity>> =
        repo.getAllNotes()
}