package com.example.mynotes.domain.use_case.components

import com.example.mynotes.domain.repository.NoteRepository
import javax.inject.Inject

class DeleteNotesByIDs @Inject constructor(
    private val repo: NoteRepository
) {
    suspend operator fun invoke(noteIDs: List<Int>) {
        repo.deleteNoteByID(noteIDs)
    }
}