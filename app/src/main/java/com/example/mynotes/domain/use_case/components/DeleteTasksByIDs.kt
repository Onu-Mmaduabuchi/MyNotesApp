package com.example.mynotes.domain.use_case.components

import com.example.mynotes.domain.repository.NoteRepository
import javax.inject.Inject


class DeleteTasksByIDs @Inject constructor(
    private val repo: NoteRepository
) {
    suspend operator fun invoke(taskIDs: List<Int>) {
        repo.deleteTaskByID(taskIDs)
    }
}