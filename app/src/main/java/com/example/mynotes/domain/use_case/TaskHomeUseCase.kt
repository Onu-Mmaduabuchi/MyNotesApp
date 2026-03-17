package com.example.mynotes.domain.use_case

import com.example.mynotes.domain.use_case.components.DeleteTaskUseCase
import com.example.mynotes.domain.use_case.components.DeleteTasksByIDs
import com.example.mynotes.domain.use_case.components.GetAllTasksUseCase
import com.example.mynotes.domain.use_case.components.GetTaskByIdUseCase
import com.example.mynotes.domain.use_case.components.InsertTaskUseCase
import com.example.mynotes.domain.use_case.components.SearchTasksByContentUseCase
import com.example.mynotes.domain.use_case.components.UpdateTaskUseCase
import javax.inject.Inject

class TaskHomeUseCase @Inject constructor(
    val getTaskStream: GetAllTasksUseCase,
    val insertTask: InsertTaskUseCase,
    val updateTask: UpdateTaskUseCase,
    val getTaskById: GetTaskByIdUseCase,
    val deleteTask: DeleteTaskUseCase,
    val deleteTasksByIDs: DeleteTasksByIDs,
    val searchTaskByContent: SearchTasksByContentUseCase
)