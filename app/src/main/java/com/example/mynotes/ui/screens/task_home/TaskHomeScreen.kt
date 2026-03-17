package com.example.mynotes.ui.screens.task_home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mynotes.R
import com.example.mynotes.domain.model.DeleteDialogMessage
import com.example.mynotes.ui.components.AddEditTaskSheet
import com.example.mynotes.ui.components.AddFab
import com.example.mynotes.ui.components.ConfirmDeleteDialog
import com.example.mynotes.ui.components.TaskCard
import com.example.mynotes.ui.components.TaskScreenTopAppBar
import com.example.mynotes.ui.preview.CustomScreenPreview
import com.example.mynotes.ui.theme.MyNotesTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskHomeScreen(
    showMessage: (String) -> Unit,
    systemBackPress: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TaskHomeViewModel = hiltViewModel()
) {

    var showDeleteDialog by remember { mutableStateOf(false) }
    val localManager = LocalFocusManager.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val onTaskContentEvent: (TaskHomeEvent) -> Unit = remember { viewModel::onEvent }


    BackHandler {
        if (uiState.isInSelectionMode) {
            onTaskContentEvent(TaskHomeEvent.ClearSelection)
        } else {
            systemBackPress()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collect { message ->
            showMessage(message)
        }
    }

    Scaffold(
        topBar = {
            TaskScreenTopAppBar(
                state = uiState,
                showDeleteDialog = { showDeleteDialog = true },
                onEvent = onTaskContentEvent
            )
        },

        floatingActionButton = {
            AddFab(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTaskContentEvent(TaskHomeEvent.ShowAddSheet)
                },
                modifier = modifier
            )
        },
        contentWindowInsets = WindowInsets.statusBars
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 8.dp)
        ) {
            if (uiState.tasks.isEmpty()) {
                EmptyStateIllustration()
            } else {
                TaskScreenContent(
                    uiState = uiState,
                    onEvent = onTaskContentEvent,
                )
            }
        }

        if (uiState.isAddEditSheetVisible) {
            val sheetText = viewModel.modalSheetContent.collectAsState()

            AddEditTaskSheet(
                text = sheetText.value,
                onContentChange = { viewModel.modalSheetContentChange(it) },
                onSave = {
                    scope.launch {
                        localManager.clearFocus()
                        sheetState.hide()
                    }.invokeOnCompletion { onTaskContentEvent(TaskHomeEvent.SaveTask) }
                },
                onDismiss = { onTaskContentEvent(TaskHomeEvent.HideAddEditSheet) },
                sheetState = sheetState
            )
        }

        if (showDeleteDialog) {
            val itemName = if (uiState.selectedCount == 1) DeleteDialogMessage.task
            else DeleteDialogMessage.tasks
            ConfirmDeleteDialog(
                itemName = itemName,
                onConfirm = {
                    scope.launch {
                        showDeleteDialog = false
                        viewModel.onEvent(TaskHomeEvent.DeleteSelected)
                    }
                },
                onDismiss = { showDeleteDialog = false }
            )
        }
    }

}

@Composable
fun TaskScreenContent(
    uiState: TaskHomeUiState,
    onEvent: (TaskHomeEvent) -> Unit,
) {
    var showCompleted by remember { mutableStateOf(false) }

    val activeTasks = remember(uiState.tasks) {
        uiState.tasks.filter { !it.completed }
    }
    val completedTasks = remember(uiState.tasks) {
        uiState.tasks.filter { it.completed }
    }
    val isInSelectionMode = uiState.isInSelectionMode

    LazyColumn(
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = activeTasks, key = { task -> task.id }) { task ->
            TaskCard(
                task = task,
                isSelected = task.id in uiState.selectedTaskIds,
                inSelectionMode = isInSelectionMode,
                onToggleComplete = {
                    if (isInSelectionMode) {
                        onEvent(TaskHomeEvent.ToggleTaskSelection(it))
                    } else
                        onEvent(TaskHomeEvent.ToggleComplete(it))
                },
                toggleTaskSelection = { onEvent(TaskHomeEvent.ToggleTaskSelection(it)) },
                onEditRequest = {
                    if (isInSelectionMode) {
                        onEvent(TaskHomeEvent.ToggleTaskSelection(it.id))
                    } else
                        onEvent(TaskHomeEvent.ShowEditSheet(task = it))
                },
                modifier = Modifier
            )
        }

        if (completedTasks.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCompleted = !showCompleted }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = pluralStringResource(
                            id = R.plurals.tasks_completed,
                            count = completedTasks.size,
                            completedTasks.size
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Icon(
                        imageVector = if (showCompleted)
                            Icons.Default.KeyboardArrowUp
                        else
                            Icons.Default.KeyboardArrowDown,
                        contentDescription = null
                    )
                }
            }
        }

        if (showCompleted) {
            items(items = completedTasks, key = { task -> task.id }) { task ->
                TaskCard(
                    task = task,
                    isSelected = task.id in uiState.selectedTaskIds,
                    inSelectionMode = uiState.isInSelectionMode,
                    onToggleComplete = { onEvent(TaskHomeEvent.ToggleComplete(it)) },
                    toggleTaskSelection = { onEvent(TaskHomeEvent.ToggleTaskSelection(it)) },
                    onEditRequest = { onEvent(TaskHomeEvent.ShowEditSheet(task = it)) },
                    modifier = Modifier
                )
            }
        }
    }
}

@Composable
fun EmptyStateIllustration() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("✨", fontSize = 60.sp)
        Text(
            "All caught up!",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text("Time to relax or smash a new goal.")
    }
}


@CustomScreenPreview
@Composable
fun TaskScreenPreview(modifier: Modifier = Modifier) {
    MyNotesTheme {
        val uiState = TaskHomeUiState()
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            fun nothing(value: TaskHomeEvent) {}
            TaskScreenContent(
                uiState = uiState,
                onEvent = { nothing(it) },
            )
        }
    }
}
