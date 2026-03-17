package com.example.mynotes.ui.screens.note_home

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mynotes.domain.model.DeleteDialogMessage
import com.example.mynotes.domain.model.SnackBarMessage
import com.example.mynotes.ui.components.AddFab
import com.example.mynotes.ui.components.ConfirmDeleteDialog
import com.example.mynotes.ui.components.NoteScreenTopAppBar
import com.example.mynotes.ui.components.NotesContent
import com.example.mynotes.ui.screens.task_home.EmptyStateIllustration
import kotlinx.coroutines.launch


@Composable
fun NoteHomeScreen(
    onFabClickNavigation: () -> Unit,
    onItemClickNavigation: (Int) -> Unit,
    showMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NoteHomeViewModel = hiltViewModel()
) {

    val activity = LocalActivity.current
    var backPressedTime by remember { mutableStateOf(0L) }
    val localManager = LocalFocusManager.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val listState = rememberSaveable(saver = LazyListState.Saver) {
        LazyListState()
    }

    val staggeredGridState =
        rememberSaveable(saver = LazyStaggeredGridState.Saver) {
            LazyStaggeredGridState()
        }

    BackHandler {
        if (uiState.selectedIds.isNotEmpty()) {
            viewModel.onEvent(NoteHomeEvent.ClearSelection)
        } else {
            val currentTime = System.currentTimeMillis()
            if (currentTime - backPressedTime < 2000) {
                // Exit activity
                activity?.finish()
            } else {
                backPressedTime = currentTime
                Toast.makeText(
                    activity,
                    "Press back again to exit",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Scaffold(
        topBar = {
            NoteScreenTopAppBar(
                noteSearchQuery = uiState.noteSearchQuery,
                selectedCount = uiState.selectedCount,
                allNotesSelected = uiState.allNotesSelected,
                layoutStyle = uiState.layoutStyle,
                toggleAllNotesSelected = {
                    viewModel.onEvent(NoteHomeEvent.ToggleAllSelection)
                },
                clearNoteSelection = {
                    viewModel.onEvent(NoteHomeEvent.ClearSelection)
                },
                showDeleteDialog = { showDeleteDialog = true },
                onLayoutChange = {
                    viewModel.onEvent(
                        NoteHomeEvent.OnLayoutChange(it)
                    )
                },
                onNoteQueryChange = {
                    viewModel.onEvent(
                        NoteHomeEvent.OnSearchQueryChange(it)
                    )
                }
            )
        },
        floatingActionButton = {
            AddFab(
                onClick = onFabClickNavigation,
                modifier = modifier
            )
        },
        contentWindowInsets = WindowInsets.statusBars
    ) { paddingValues ->

        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 8.dp)
        ) {

            if (uiState.isEmpty) {
                EmptyStateIllustration()
            } else {

                Crossfade(
                    targetState = uiState.layoutStyle,
                    label = "notes_layout"
                ) { style ->

                    NotesContent(
                        notes = uiState.notes,
                        layoutStyle = style,
                        selectedIds = uiState.selectedIds,
                        listState = listState,
                        staggeredGridState = staggeredGridState,
                        onNoteClick = { id ->
                            if (uiState.selectedIds.isEmpty()) {
                                localManager.clearFocus()
                                onItemClickNavigation(id)
                                viewModel.onEvent(
                                    NoteHomeEvent.OnSearchQueryChange("")
                                )
                            } else {
                                viewModel.onEvent(
                                    NoteHomeEvent.OnNoteClick(id)
                                )
                            }
                        },
                        onNoteLongClick = { id ->
                            viewModel.onEvent(
                                NoteHomeEvent.OnNoteLongClick(id)
                            )
                        }
                    )
                }

                if (showDeleteDialog) {
                    val itemName = if (uiState.selectedIds.size == 1) DeleteDialogMessage.note
                    else DeleteDialogMessage.notes
                    ConfirmDeleteDialog(
                        itemName = itemName,
                        onConfirm = {
                            scope.launch {
                                showDeleteDialog = false
                                viewModel.onEvent(NoteHomeEvent.DeleteSelected)
                                showMessage(
                                    if (uiState.selectedCount > 1) SnackBarMessage.notesDeleted
                                    else SnackBarMessage.noteDeleted
                                )
                            }
                        },
                        onDismiss = { showDeleteDialog = false }
                    )
                }
            }
        }
    }
}
