package com.example.mynotes.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.mynotes.R
import com.example.mynotes.domain.model.LayoutStyle
import com.example.mynotes.domain.model.MenuIcon
import com.example.mynotes.ui.screens.task_home.TaskHomeEvent
import com.example.mynotes.ui.screens.task_home.TaskHomeUiState
import com.example.mynotes.ui.theme.brandColor


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreenTopAppBar(
    state: TaskHomeUiState,
    showDeleteDialog: () -> Unit,
    onEvent: (TaskHomeEvent) -> Unit
) {

    var isSearchFocused by remember { mutableStateOf(false) }

    Surface(
        shadowElevation = 3.dp,
        color = Color.Transparent,
        modifier = Modifier
            .wrapContentHeight()
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            if (state.isInSelectionMode) {
                TopAppBar(
                    title = {
                        AnimatedContent(
                            targetState = state.selectedCount,
                            transitionSpec = {
                                slideInVertically { it } + fadeIn() togetherWith
                                        slideOutVertically { -it } + fadeOut()
                            },
                            label = "SelectedCountAnimation"
                        ) { count ->
                            Text(
                                text = pluralStringResource(
                                    R.plurals.tasks_selected,
                                    count,
                                    count
                                )
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            onEvent(TaskHomeEvent.ClearSelection)
                        }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = stringResource(R.string.cancel_selection)
                            )
                        }
                    },
                    actions = {

                        IconButton(
                            onClick = showDeleteDialog
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = stringResource(R.string.delete)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        CustomCheckbox(
                            checked = state.allTasksSelected,
                            onCheckedChange = { onEvent(TaskHomeEvent.ToggleSelectAll) },
                            modifier = Modifier
                        )
                    }
                )
            } else {
                if (!isSearchFocused) {
                    TopAppBar(
                        title = {
                            Text(
                                text = stringResource(R.string.tasks),
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    )
                }
            }
            AnimatedVisibility(!state.isInSelectionMode) {
                TopArrowBackSearchBar(
                    query = state.searchQuery,
                    isSearchFocused = isSearchFocused,
                    onQueryChange = { onEvent(TaskHomeEvent.SearchQueryChanged(it)) },
                    onFocusChanged = { isSearchFocused = it },
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteScreenTopAppBar(
    noteSearchQuery: String,
    selectedCount: Int,
    allNotesSelected: Boolean,
    layoutStyle: LayoutStyle,
    toggleAllNotesSelected: () -> Unit,
    clearNoteSelection: () -> Unit,
    showDeleteDialog: () -> Unit,
    onLayoutChange: (LayoutStyle) -> Unit,
    onNoteQueryChange: (String) -> Unit
) {

    val isInSelectionMode = selectedCount > 0
    var isSearchFocused by remember { mutableStateOf(false) }

    Surface(
        shadowElevation = 3.dp,
        color = Color.Transparent,
        modifier = Modifier
            .wrapContentHeight()
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            if (isInSelectionMode) {
                // --- MODE 1: SELECTION MODE ---
                TopAppBar(
                    title = { Text("$selectedCount Selected") },
                    navigationIcon = {
                        IconButton(onClick = { clearNoteSelection() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cancel)
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = showDeleteDialog
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = stringResource(R.string.delete)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        CustomCheckbox(
                            checked = allNotesSelected,
                            onCheckedChange = { toggleAllNotesSelected() },
                            modifier = Modifier
                        )
                    }
                )
            } else {
                if (!isSearchFocused) {
                    TopAppBar(
                        title = {
                            Text(
                                text = stringResource(R.string.notes),
                                style = MaterialTheme.typography.headlineMedium
                            )
                        },
                        actions = {
                            var expanded by remember { mutableStateOf(false) }

                            Box {
                                // 1. The Main Toggle Button
                                IconButton(onClick = { expanded = true }) {

                                    when (layoutStyle) {

                                        LayoutStyle.LIST -> {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.List,
                                                contentDescription = stringResource(R.string.changeLayout)
                                            )
                                        }

                                        LayoutStyle.GRID -> {
                                            Icon(
                                                painter = painterResource(R.drawable.custom_grid_view_icon),
                                                contentDescription = stringResource(R.string.changeLayout)
                                            )
                                        }

                                        LayoutStyle.CARD -> {
                                            Icon(
                                                painter = painterResource(R.drawable.custom_card_view_icon),
                                                contentDescription = stringResource(R.string.changeLayout)
                                            )
                                        }
                                    }
                                }

                                val currentStyle = layoutStyle // From your ViewModel state

                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    // List of styles to iterate through for cleaner code
                                    val menuItems = listOf(
                                        Triple(
                                            "List View",
                                            MenuIcon.Vector(Icons.AutoMirrored.Filled.List),
                                            LayoutStyle.LIST
                                        ),
                                        Triple(
                                            "Card View",
                                            MenuIcon.Drawable(R.drawable.custom_card_view_icon),
                                            LayoutStyle.CARD
                                        ),
                                        Triple(
                                            "Grid View",
                                            MenuIcon.Drawable(R.drawable.custom_grid_view_icon),
                                            LayoutStyle.GRID
                                        )
                                    )

                                    menuItems.forEach { (label, icon, style) ->
                                        val isActive = currentStyle == style

                                        // Define the color based on selection
                                        val tintColor = if (isActive) {
                                            MaterialTheme.colorScheme.brandColor // Or MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }

                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = label,
                                                    color = tintColor // Set text color
                                                )
                                            },
                                            leadingIcon = {
                                                when (icon) {
                                                    is MenuIcon.Vector -> Icon(
                                                        imageVector = icon.icon,
                                                        contentDescription = null,
                                                        tint = tintColor
                                                    )

                                                    is MenuIcon.Drawable -> Icon(
                                                        painter = painterResource(icon.resId),
                                                        contentDescription = null,
                                                        tint = tintColor
                                                    )
                                                }
                                            },
                                            onClick = {
                                                onLayoutChange(style)
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }
            AnimatedVisibility(!isInSelectionMode) {
                TopArrowBackSearchBar(
                    query = noteSearchQuery,
                    isSearchFocused = isSearchFocused,
                    onQueryChange = onNoteQueryChange,
                    onFocusChanged = { isSearchFocused = it },
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteAddEditTopBar(
    isNoteSavable: Boolean,
    isNoteDeletable: Boolean,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keyBoardController = LocalSoftwareKeyboardController.current

    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.notes),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = modifier.weight(1f)
                )

                AnimatedVisibility(isNoteDeletable) {
                    IconButton(onClick = {
                        keyBoardController?.hide()
                        onDeleteClick()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.delete),
                            tint = Color.Red
                        )
                    }
                }

                AnimatedVisibility(isNoteSavable) {
                    IconButton(onClick = {
                        keyBoardController?.hide()
                        onSaveClick()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(R.string.save)
                        )
                    }
                }
            }
        },

        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.backArrowIcon)
                )
            }
        }
    )
}
