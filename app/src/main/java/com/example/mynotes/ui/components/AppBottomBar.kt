package com.example.mynotes.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.mynotes.R
import com.example.mynotes.ui.screens.noteAppNav.AppRoute
import com.example.mynotes.ui.theme.brandColor
import com.example.mynotes.utils.navigateBottomBar

@Composable
fun MainBottomBar(
    navController: NavHostController
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ""

    val isNoteSection =
        currentRoute == AppRoute.NoteHome.route ||
                currentRoute.startsWith("add_edit_note")

    val isTaskSection = currentRoute == AppRoute.TaskHome.route

    val noteItemColor by animateColorAsState(
        targetValue = if (isNoteSection) MaterialTheme.colorScheme.brandColor
        else MaterialTheme.colorScheme.onSurfaceVariant
    )

    val taskItemColor by animateColorAsState(
        targetValue = if (isTaskSection) MaterialTheme.colorScheme.brandColor
        else MaterialTheme.colorScheme.onSurfaceVariant
    )

    BottomAppBar {

        // Notes bottom bar navigation item
        NavigationBarItem(
            selected = isNoteSection,
            onClick = {
                navController.navigateBottomBar(AppRoute.NoteHome.route)
            },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.custom_note_icon),
                    contentDescription = stringResource(R.string.notes),
                    tint = noteItemColor
                )
            },
            label = { Text(text = stringResource(R.string.notes), color = noteItemColor) }
        )

        // Tasks bottom bar navigation item
        NavigationBarItem(
            selected = isTaskSection,
            onClick = {
                navController.navigateBottomBar(AppRoute.TaskHome.route)
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = stringResource(R.string.tasks),
                    tint = taskItemColor
                )
            },
            label = { Text(text = stringResource(R.string.tasks), color = taskItemColor) }
        )
    }
}
