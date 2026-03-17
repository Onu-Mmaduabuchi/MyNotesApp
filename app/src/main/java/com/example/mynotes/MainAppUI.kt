package com.example.mynotes

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.mynotes.ui.components.MainBottomBar
import com.example.mynotes.ui.screens.noteAppNav.AppNavHost
import kotlinx.coroutines.launch

@Composable
fun MainAppUI(modifier: Modifier = Modifier) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            MainBottomBar(navController = navController)
        },
        contentWindowInsets = WindowInsets.navigationBars
    ) { contentPadding ->

        AppNavHost(
            navController = navController,
            showMessage = showMessage,
            modifier = Modifier.padding(contentPadding)
        )
    }

}