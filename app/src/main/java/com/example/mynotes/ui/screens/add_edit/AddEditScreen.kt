package com.example.mynotes.ui.screens.add_edit

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mynotes.domain.model.DeleteDialogMessage
import com.example.mynotes.ui.components.AddEditContent
import com.example.mynotes.ui.components.ConfirmDeleteDialog
import com.example.mynotes.ui.components.NoteAddEditTopBar
import com.example.mynotes.utils.isNoteSavable
import kotlinx.coroutines.launch

@Composable
fun AddEditScreen(
    showMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NoteAddEditViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val onEvent: (AddEditEvent) -> Unit = remember { viewModel::onEvent }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collect { message ->
            showMessage(message)
        }
    }

    Scaffold(
        topBar = {
            NoteAddEditTopBar(
                isNoteSavable = uiState.isNoteSavable,
                isNoteDeletable = uiState.currentNoteId != -1,
                onBackClick = onBack,
                onSaveClick = {
                    onEvent(AddEditEvent.SaveNote)
                    onBack()
                },
                onDeleteClick = {
                    showDeleteDialog = true
                },
                modifier = Modifier,
            )
        },
        contentWindowInsets = WindowInsets.statusBars
    ) { contentPadding ->
        Surface(
            modifier = modifier
                .fillMaxSize()
                .padding(contentPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            AddEditContent(
                title = uiState.editingNote.title,
                onTitleChange = { onEvent(AddEditEvent.OnTitleQueryChanged(it)) },
                content = uiState.editingNote.content,
                onContentChange = { onEvent(AddEditEvent.OnContentQueryChanged(it)) },
                modifier = Modifier
            )

            if (showDeleteDialog) {
                ConfirmDeleteDialog(
                    itemName = DeleteDialogMessage.note,
                    onConfirm = {
                        scope.launch {
                            showDeleteDialog = false
                            onEvent(AddEditEvent.DeleteNote)
                            onBack()
                        }
                    },
                    onDismiss = { showDeleteDialog = false }
                )
            }
        }
    }
}