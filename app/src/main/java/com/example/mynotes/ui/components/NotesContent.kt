package com.example.mynotes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.mynotes.domain.model.LayoutStyle
import com.example.mynotes.domain.model.Note


@Composable
fun NotesContent(
    notes: List<Note>,
    layoutStyle: LayoutStyle,
    selectedIds: Set<Int>,
    listState: LazyListState,
    staggeredGridState: LazyStaggeredGridState,
    onNoteClick: (Int) -> Unit,
    onNoteLongClick: (Int) -> Unit
) {
    when (layoutStyle) {
        LayoutStyle.LIST -> NotesList(
            notes, selectedIds, listState, onNoteClick, onNoteLongClick
        )

        LayoutStyle.CARD -> NotesCardList(
            notes, selectedIds, listState, onNoteClick, onNoteLongClick
        )

        LayoutStyle.GRID -> NotesGrid(
            notes, selectedIds, staggeredGridState, onNoteClick, onNoteLongClick
        )
    }
}


@Composable
private fun NotesCardList(
    notes: List<Note>,
    selectedIds: Set<Int>,
    listState: LazyListState,
    onClick: (Int) -> Unit,
    onLongClick: (Int) -> Unit
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        items(items = notes, key = { it.id }) { note ->
            ItemCardView(
                noteItem = note,
                isSelected = note.id in selectedIds,
                onItemClick = onClick,
                onLongClick = onLongClick
            )
        }
    }
}

@Composable
private fun NotesList(
    notes: List<Note>,
    selectedIds: Set<Int>,
    listState: LazyListState,
    onClick: (Int) -> Unit,
    onLongClick: (Int) -> Unit
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(notes, key = { it.id }) { note ->
            ItemListView(
                noteItem = note,
                isSelected = note.id in selectedIds,
                onItemClick = onClick,
                onLongClick = onLongClick
            )
        }
    }
}

@Composable
private fun NotesGrid(
    notes: List<Note>,
    selectedIds: Set<Int>,
    staggeredGridState: LazyStaggeredGridState,
    onClick: (Int) -> Unit,
    onLongClick: (Int) -> Unit
) {
    LazyVerticalStaggeredGrid(
        state = staggeredGridState,
        columns = StaggeredGridCells.Fixed(2),
        contentPadding = PaddingValues(8.dp),
        verticalItemSpacing = 8.dp,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = notes, key = { it.id }) { note ->
            ItemGridView(
                noteItem = note,
                isSelected = note.id in selectedIds,
                onItemClick = onClick,
                onLongClick = onLongClick
            )
        }
    }
}


