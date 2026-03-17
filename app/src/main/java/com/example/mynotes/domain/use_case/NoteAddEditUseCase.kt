package com.example.mynotes.domain.use_case

import com.example.mynotes.domain.use_case.components.DeleteNoteUseCase
import com.example.mynotes.domain.use_case.components.GetNoteByIdUseCase
import com.example.mynotes.domain.use_case.components.InsertNoteUseCase
import javax.inject.Inject
//import com.example.mynotes.domain.use_case.components.UpdateNoteUseCase

class NoteAddEditUseCase @Inject constructor(
    val getNoteById: GetNoteByIdUseCase,
    val insertNote: InsertNoteUseCase,
    val deleteNote: DeleteNoteUseCase
)