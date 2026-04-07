package com.example.mynotes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.mynotes.R
import com.example.mynotes.ui.preview.CustomScreenPreview
import com.example.mynotes.ui.theme.MyNotesTheme
import com.example.mynotes.ui.theme.brandColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskSheet(
    text: String,
    onContentChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        AddEditTaskSheetContent(
            text = text,
            onContentChange = onContentChange,
            onCancel = onDismiss,
            onSave = onSave
        )
    }
}


@Composable
fun AddEditTaskSheetContent(
    text: String,
    onContentChange: (String) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(8.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        OutlinedTextField(
            value = text,
            onValueChange = onContentChange,
            label = {
                Text(stringResource(R.string.enter_task_prompt))
            },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 4
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            OutlinedButton(onClick = onCancel) {
                Text(stringResource(R.string.cancel))
            }

            Button(
                onClick = onSave,
                enabled = text.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.brandColor,
                    contentColor = Color.Black,
                    disabledContainerColor = MaterialTheme.colorScheme.brandColor.copy(alpha = 0.3f),
                    disabledContentColor = Color.Black.copy(alpha = 0.3f)
                ),
                modifier = Modifier.wrapContentSize()
            ) {
                Text(stringResource(R.string.save), color = Color.Black)
            }
        }
    }
}


@CustomScreenPreview
@Composable
fun BottomModalSheet(modifier: Modifier = Modifier) {
    MyNotesTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
//            AddEditTaskSheetContent(
//                text = "",
//                onContentChange = {},
//                onCancel = {},
//                onSave = {}
//            )
            Column {
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.brandColor.copy(alpha = 0.7f),          // background color
                        contentColor = Color.Black.copy(alpha = 0.7f),           // text/icon color
                        disabledContainerColor = MaterialTheme.colorScheme.brandColor.copy(alpha = 0.3f),  // background when disabled
                        disabledContentColor = Color.Black.copy(alpha = 0.3f) // text/icon when disabled
                    ),
                    modifier = Modifier.wrapContentSize()
                ) {
                    Text(stringResource(R.string.save))
                }

                Button(
                    onClick = {},
                    enabled = false,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.brandColor.copy(alpha = 0.7f),          // background color
                        contentColor = Color.Black.copy(alpha = 0.7f),           // text/icon color
                        disabledContainerColor = MaterialTheme.colorScheme.brandColor.copy(alpha = 0.3f),  // background when disabled
                        disabledContentColor = Color.Black.copy(alpha = 0.3f) // text/icon when disabled
                    ),
                    modifier = Modifier.wrapContentSize()
                ) {
                    Text(stringResource(R.string.save))
                }
            }
        }
    }
}
