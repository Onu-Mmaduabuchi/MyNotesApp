package com.example.mynotes.domain.use_case.components

import com.example.mynotes.data.local.TaskEntity
import com.example.mynotes.domain.repository.NoteRepository
import javax.inject.Inject

class GetTaskByIdUseCase @Inject constructor(
    private val repo: NoteRepository
){
     suspend operator fun invoke(id: Int): TaskEntity?  = repo.getTaskById(id)
}