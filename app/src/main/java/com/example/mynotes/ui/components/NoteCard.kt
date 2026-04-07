package com.example.mynotes.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mynotes.data.mockdata.generateLorem
import com.example.mynotes.domain.model.Note
import com.example.mynotes.ui.preview.CustomScreenPreview
import com.example.mynotes.ui.theme.MyNotesTheme
import com.example.mynotes.ui.theme.brandColor
import com.example.mynotes.utils.rememberRelativeTimeDateText

@Composable
fun ItemCardView(
    noteItem: Note,
    isSelected: Boolean,
    onItemClick: (Int) -> Unit,
    onLongClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    val timeDateText = rememberRelativeTimeDateText(noteItem.timestamp)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentSize()
            .combinedClickable(
                onClick = { onItemClick(noteItem.id) },
                onLongClick = { onLongClick(noteItem.id) }
            ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        border = if (isSelected) BorderStroke(width = 2.dp, color = MaterialTheme.colorScheme.brandColor) else null,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)

                // Use heightIn to maintain size consistency without being rigid
                .heightIn(min = 60.dp, max = 100.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Metadata (Date) - smallest emphasis
            Text(
                text = timeDateText,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )

            // Title - high emphasis (if it exists)
            if (noteItem.title.isNotBlank()) {
                Text(
                    text = noteItem.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium, // Stronger weight
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Content - medium emphasis
            Text(
                text = noteItem.content,
                modifier = Modifier.weight(1f), // Fills remaining space within max height
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleSmall,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ItemGridView(
    noteItem: Note,
    isSelected: Boolean,
    onItemClick: (Int) -> Unit,
    onLongClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Optimization: Cache the formatted date so it doesn't recalculate every frame
    val timeDateText = rememberRelativeTimeDateText(noteItem.timestamp)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentSize()
            .combinedClickable(
                onClick = { onItemClick(noteItem.id) },
                onLongClick = { onLongClick(noteItem.id) }
            ),
//            .padding(4.dp), // Smaller outer padding for grid density
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        border = if (isSelected) BorderStroke(width = 2.dp, color = MaterialTheme.colorScheme.brandColor) else null,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp, max = 120.dp)
                .padding(12.dp), // Slightly tighter internal padding for grid
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (noteItem.title.isNotBlank()) {
                Text(
                    text = noteItem.title,
                    style = MaterialTheme.typography.titleSmall, // Smaller than list view
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = noteItem.content,
                modifier = Modifier.weight(1f, fill = false), // fill=false allows "short" cards
                style = MaterialTheme.typography.bodySmall,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = timeDateText,
                style = MaterialTheme.typography.labelSmall, // Custom tiny size or labelSmall
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}


@Composable
fun ItemListView(
    noteItem: Note,
    isSelected: Boolean,
    onLongClick: (Int) -> Unit,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Optimization: Cache the formatted date so it doesn't recalculate every frame
    val timeDateText = rememberRelativeTimeDateText(noteItem.timestamp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onItemClick(noteItem.id) },
                onLongClick = { onLongClick(noteItem.id) }
            )
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.brandColor else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (noteItem.title.isBlank()) {
            // Case: No Title - Content becomes the primary focus
            Text(
                text = noteItem.content,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = timeDateText,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        } else {
            // Case: Title exists
            Text(
                text = noteItem.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = timeDateText,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1
                )
                Text(
                    text = noteItem.content,
                    modifier = Modifier.weight(1f), // Horizontal weight is correct here
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            }
        }
    }
}


@CustomScreenPreview
@Composable
fun GridItemViews(modifier: Modifier = Modifier) {
    MyNotesTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            ItemGridView(
                noteItem = Note(
                    id = 1,
                    title = generateLorem(1),
                    content = generateLorem(10),
                    timestamp = 1738317600000L
                ),
                onItemClick = {},
                isSelected = true,
                onLongClick = {},
                modifier = Modifier
            )
        }
    }
}

@CustomScreenPreview
@Composable
fun CardItemViews(modifier: Modifier = Modifier) {
    MyNotesTheme {
        Surface(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)) {
            ItemCardView(
                noteItem = Note(
                    id = 1,
                    title = generateLorem(1),
                    content = generateLorem(10),
                    timestamp = System.currentTimeMillis()
                ),
                onItemClick = {},
                isSelected = true,
                onLongClick = {},
                modifier = Modifier
            )
        }
    }
}

@CustomScreenPreview
@Composable
fun ListItemViews(modifier: Modifier = Modifier) {
    MyNotesTheme {
        Surface {
            ItemListView(
                noteItem = Note(
                    id = 1,
                    title = generateLorem(1),
                    content = generateLorem(10),
                    timestamp = System.currentTimeMillis()
                ),
                onItemClick = {},
                isSelected = true,
                modifier = Modifier,
                onLongClick = { }
            )
        }
    }
}
