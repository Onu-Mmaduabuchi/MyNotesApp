package com.example.mynotes.domain.use_case

import com.example.mynotes.domain.use_case.components.DeleteNoteUseCase
import com.example.mynotes.domain.use_case.components.DeleteNotesByIDs
import com.example.mynotes.domain.use_case.components.GetAllNotesUseCase
import com.example.mynotes.domain.use_case.components.SearchNoteByTitleUseCase
import com.example.mynotes.domain.use_case.components.SetLayoutUseCase
import com.example.mynotes.domain.use_case.components.UserPrefStateUseCase
import javax.inject.Inject

class NoteHomeUseCase @Inject constructor(
    val userPrefSetting: UserPrefStateUseCase,
    val setLayoutStyle: SetLayoutUseCase,
    val getNoteStream: GetAllNotesUseCase,
    val deleteNote: DeleteNoteUseCase,
    val deleteNotesByIDs: DeleteNotesByIDs,
    val searchNoteByTitle: SearchNoteByTitleUseCase,
)