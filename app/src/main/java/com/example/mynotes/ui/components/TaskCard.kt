package com.example.mynotes.ui.components

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mynotes.domain.model.Task
import com.example.mynotes.ui.preview.CustomScreenPreview
import com.example.mynotes.ui.theme.MyNotesTheme
import com.example.mynotes.ui.theme.brandColor
import com.example.mynotes.utils.rememberRelativeTimeDateText

@Composable
fun TaskCard(
    task: Task,
    isSelected: Boolean,
    inSelectionMode: Boolean,
    onToggleComplete: (Int) -> Unit,
    toggleTaskSelection: (Int) -> Unit, // This basically add to selection container once in selection mode
    onEditRequest: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = when {
        task.completed -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        else -> MaterialTheme.colorScheme.onSurface
    }
    val timeDateText = rememberRelativeTimeDateText(task.timestamp)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .combinedClickable(
                onClick = {
                    if (inSelectionMode) {
                        toggleTaskSelection(task.id)
                    } else {
                        onEditRequest(task)
                    }
                },
                onLongClick = {
                    toggleTaskSelection(task.id)
                }
            ),
        border = if (isSelected) BorderStroke(width = 2.dp, color = MaterialTheme.colorScheme.brandColor) else null,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = modifier
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically

        ) {

            AnimatedVisibility(!inSelectionMode) {
                RadioButton(
                    selected = task.completed,
                    onClick = { onToggleComplete(task.id) },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = if (task.completed)
                            Color.Gray
                        else
                            MaterialTheme.colorScheme.outline,
                        unselectedColor = MaterialTheme.colorScheme.outline
                    )
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = task.content,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (task.completed)
                            TextDecoration.LineThrough
                        else
                            TextDecoration.None,
                        color = textColor
                    ),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = timeDateText,
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor,
                    maxLines = 1
                )
            }

            AnimatedVisibility(inSelectionMode) {
                CustomCheckbox(
                    checked = isSelected,
                    onCheckedChange = { toggleTaskSelection(task.id) },
                    modifier = Modifier
                )
            }

        }
    }
}

val task = Task(
    id = 12,
    content = "Alright let do this",
    completed = false,
    timestamp = 2895893L
)


@SuppressLint("UnrememberedMutableState")
@CustomScreenPreview
@Composable
fun NoteContentPreview(modifier: Modifier = Modifier) {

    var x by remember { mutableStateOf(task) }

    val selectedID = mutableStateSetOf<Int>()
    var checked by remember { mutableStateOf(false) }

    fun onToggleComplete(value: Int) {
        x = x.copy(completed = !x.completed)
    }

    fun onCheckedChange(value: Boolean) {
        checked = value
    }

    fun onClick(value: Int) {}
    fun onLongClick(value: Int) {
        if (value in selectedID) selectedID.remove(value) else selectedID.add(value)
    }

    fun onEditRequest(value: Task) {}

    MyNotesTheme {
        Surface(
            modifier = Modifier
                .fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.Top
            ) {
                TaskCard(
                    task = x,
                    isSelected = x.id in selectedID,
                    inSelectionMode = selectedID.isNotEmpty(),
                    onToggleComplete = { onToggleComplete(x.id) },
                    toggleTaskSelection = { onLongClick(x.id) },
                    onEditRequest = { onEditRequest(x) },
                    modifier = Modifier
                )
            }
        }
    }
}


