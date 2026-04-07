package com.example.mynotes.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mynotes.R
import com.example.mynotes.ui.preview.CustomScreenPreview
import com.example.mynotes.ui.theme.MyNotesTheme
import com.example.mynotes.ui.theme.brandColor

@Composable
fun AddEditContent(
    title: String,
    onTitleChange: (String) -> Unit,
    content: String,
    onContentChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Title Field
        BasicTextField(
            value = title,
            onValueChange = onTitleChange,
            singleLine = true,
            textStyle = TextStyle(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.brandColor),
            modifier = Modifier
                .fillMaxWidth(),
            decorationBox = { innerTextField ->
                if (title.isEmpty()) {
                    Text(
                        text = "Title",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                }
                innerTextField()
            }
        )

        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            thickness = 2.dp,
            color = Color.Gray
        )

        // 2. Note Content Field
        NoteEditor(
            text = content,
            onTextChange = onContentChange,
            modifier = Modifier.weight(1f) // Fills remaining space
        )
    }
}

@Composable
fun NoteEditor(
    text: String,
    onTextChange: (String) -> Unit,
//    onFocusChange: (Boolean) -> Unit,
    modifier: Modifier
) {
    val scrollState = rememberScrollState()

    BasicTextField(
        value = text,
        onValueChange = { onTextChange(it) },
        textStyle = TextStyle(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = MaterialTheme.colorScheme.onSurface
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.brandColor),
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopStart
            ) {
                if (text.isEmpty()) {
                    Text(
                        text = stringResource(R.string.writeDownYourThought),
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                }
                innerTextField()
            }
        }
    )
}


@CustomScreenPreview
@Composable
fun PreviewNoteEditor() {
    MyNotesTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            var textOne by remember { mutableStateOf("") }
            var focus by remember { mutableStateOf(false) }

            fun makeChange(value: String) {
                textOne = value
            }

            fun onFocusChange(value: Boolean) {
                focus = value
            }

            AddEditContent(
                title = textOne,
                onTitleChange = { makeChange(it) },
                content = textOne,
                onContentChange = { makeChange(it) },
                modifier = Modifier,
            )
        }
    }
}