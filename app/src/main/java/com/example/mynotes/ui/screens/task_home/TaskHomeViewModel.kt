package com.example.mynotes.ui.screens.task_home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mynotes.domain.model.SnackBarMessage
import com.example.mynotes.domain.model.Task
import com.example.mynotes.domain.use_case.TaskHomeUseCase
import com.example.mynotes.utils.toTask
import com.example.mynotes.utils.toTaskEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class TaskHomeViewModel @Inject constructor(
    private val repo: TaskHomeUseCase
) : ViewModel() {

    private val _snackbarEvent = MutableSharedFlow<String>(
        replay = 0,
        extraBufferCapacity = 1
    )
    val snackbarEvent = _snackbarEvent.asSharedFlow()

    // Internal Mutable Sources
    private val _taskSearchQuery = MutableStateFlow("")
    private val _selectedTaskIds = MutableStateFlow<Set<Int>>(emptySet())
    private val _isAddEditSheetVisible = MutableStateFlow(false)
    private val _editingTask = MutableStateFlow<Task?>(null)
    private val _modalSheetContent = MutableStateFlow("")

    val modalSheetContent = _modalSheetContent.asStateFlow()

    // Tasks Flow (Reactive to search)
    @OptIn(ExperimentalCoroutinesApi::class)
    private val tasksFlow: Flow<List<Task>> =
        _taskSearchQuery
            .debounce(300)
            .distinctUntilChanged()
            .flatMapLatest { query ->
                val flowData =
                    if (query.isBlank())
                        repo.getTaskStream()
                    else
                        repo.searchTaskByContent(query)

                flowData.map { entities ->
                    entities.map { it.toTask() }
                }
                    .flowOn(Dispatchers.IO)
            }

    // Main UI State
    val uiState: StateFlow<TaskHomeUiState> =
        combine(
            tasksFlow,
            _taskSearchQuery,
            _selectedTaskIds,
            _isAddEditSheetVisible,
            _editingTask
        ) { tasks,
            searchQuery,
            selectedIds,
            isSheetVisible,
            editingTask ->

            val isInSelectionMode = selectedIds.isNotEmpty()
            val allTasksSelected =
                tasks.isNotEmpty() && selectedIds.size == tasks.size

            TaskHomeUiState(
                tasks = tasks,
                searchQuery = searchQuery,
                selectedTaskIds = selectedIds,
                selectedCount = selectedIds.size,
                isInSelectionMode = isInSelectionMode,
                allTasksSelected = allTasksSelected,
                isAddEditSheetVisible = isSheetVisible,
                editingTask = editingTask
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                TaskHomeUiState()
            )

    // Events
    fun onEvent(event: TaskHomeEvent) {
        when (event) {

            is TaskHomeEvent.SearchQueryChanged -> {
                viewModelScope.launch(Dispatchers.Main) {
                    _taskSearchQuery.value = event.query
                }
            }

            is TaskHomeEvent.StartSelection -> {
                    _selectedTaskIds.value = setOf(event.taskId)
            }

            is TaskHomeEvent.ToggleTaskSelection -> {
                _selectedTaskIds.value =
                    if (event.taskId in _selectedTaskIds.value)
                        _selectedTaskIds.value - event.taskId
                    else
                        _selectedTaskIds.value + event.taskId
            }

            TaskHomeEvent.ClearSelection -> {
                _selectedTaskIds.value = emptySet()
            }

            TaskHomeEvent.ToggleSelectAll -> {
                val tasks = uiState.value.tasks
                _selectedTaskIds.value =
                    if (uiState.value.allTasksSelected)
                        emptySet()
                    else
                        tasks.map { it.id }.toSet()
            }

            is TaskHomeEvent.ToggleComplete -> {
                viewModelScope.launch(Dispatchers.IO) {
                    val task = repo.getTaskById(event.taskId)
                    task?.let {
                        repo.updateTask(
                            it.copy(completed = !it.completed)
                        )
                    }
                }
            }

            is TaskHomeEvent.DeleteSingle -> {
                viewModelScope.launch(Dispatchers.IO) {
                    repo.deleteTask(event.task.toTaskEntity())
                    _snackbarEvent.emit(SnackBarMessage.taskDeleted)
                }
            }

            TaskHomeEvent.DeleteSelected -> {
                deleteSelectedTasks()
            }

            TaskHomeEvent.ShowAddSheet -> {
                _editingTask.value = null
                _modalSheetContent.value = ""
                _isAddEditSheetVisible.value = true
            }

            is TaskHomeEvent.ShowEditSheet -> {
                _editingTask.value = event.task
                _modalSheetContent.value = event.task.content
                _isAddEditSheetVisible.value = true
            }

            TaskHomeEvent.HideAddEditSheet -> {
                _isAddEditSheetVisible.value = false
                _editingTask.value = null
            }

            TaskHomeEvent.SaveTask -> {
                saveTask()
            }
        }
    }

    fun modalSheetContentChange(value: String) {
        _modalSheetContent.value = value
    }

    private fun deleteSelectedTasks() {
        viewModelScope.launch(Dispatchers.IO) {
            val ids = _selectedTaskIds.value
            if (ids.isNotEmpty()) {
                repo.deleteTasksByIDs(ids.toList())
                withContext(Dispatchers.Main) {
                    _selectedTaskIds.value = emptySet()
                    _snackbarEvent.emit(SnackBarMessage.taskDeleted)
                }
            }
        }
    }

    private fun saveTask() {
        viewModelScope.launch(Dispatchers.IO) {
            val content = _modalSheetContent.value
            val editingTask = _editingTask.value
            val timeStamp = System.currentTimeMillis()

            if (editingTask == null) {
                repo.insertTask(
                    Task(content = content, timestamp = timeStamp)
                        .toTaskEntity()
                )
                withContext(Dispatchers.Main) {
                    _snackbarEvent.emit(SnackBarMessage.taskAdded)
                }
            } else {
                repo.updateTask(
                    editingTask.copy(
                        content = content,
                        timestamp = timeStamp,
                    ).toTaskEntity()
                )
                withContext(Dispatchers.Main) {
                    _snackbarEvent.emit(SnackBarMessage.taskUpdated)
                }
            }

            withContext(Dispatchers.Main) {
                _isAddEditSheetVisible.value = false
                _editingTask.value = null
            }
        }
    }
}
