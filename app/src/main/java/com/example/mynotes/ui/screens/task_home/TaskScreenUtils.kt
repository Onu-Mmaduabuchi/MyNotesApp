package com.example.mynotes.ui.screens.task_home

import com.example.mynotes.domain.model.Task

data class TaskHomeUiState(
    var tasks: List<Task> = emptyList(),

    // Search
    val searchQuery: String = "",

    val selectedCount: Int = 0,

    val isInSelectionMode: Boolean = false,

    val allTasksSelected: Boolean = false,

    // Selection
    var selectedTaskIds: Set<Int> = mutableSetOf<Int>(),

    // Bottom Sheet
    val isAddEditSheetVisible: Boolean = false,
    val editingTask: Task? = null,
)

sealed interface TaskHomeEvent {

    // Search
    data class SearchQueryChanged(val query: String) : TaskHomeEvent

    // Selection
    data class StartSelection(val taskId: Int) : TaskHomeEvent
    data class ToggleTaskSelection(val taskId: Int) : TaskHomeEvent
    object ClearSelection : TaskHomeEvent
    object ToggleSelectAll : TaskHomeEvent

    // Task actions
    data class ToggleComplete(val taskId: Int) : TaskHomeEvent
    data class DeleteSingle(val task: Task) : TaskHomeEvent
    object DeleteSelected : TaskHomeEvent

    // Add / Edit
    object ShowAddSheet : TaskHomeEvent
    data class ShowEditSheet(val task: Task) : TaskHomeEvent
    object HideAddEditSheet : TaskHomeEvent
    object SaveTask : TaskHomeEvent
}

data class TaskTopAppBarState(
    val searchQuery: String = "",
    val selectedTasksCount: Int = 0,
    val isInSelectionMode: Boolean = false,
    val allTasksSelected: Boolean = false
)

sealed interface TaskTopAppBarEvent {
    data class SearchQueryChanged(val query: String) : TaskTopAppBarEvent
    object ClearSelection : TaskTopAppBarEvent
    object DeleteSelected : TaskTopAppBarEvent
    object ToggleSelectAll : TaskTopAppBarEvent
}