package com.example.mynotes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.mynotes.ui.screens.splash.SplashScreen

@Composable
fun NoteApp() {

    var showSplash by rememberSaveable { mutableStateOf(true) }

    if (!showSplash) {
        MainAppUI()
    } else {
        SplashScreen { showSplash = false }
    }
}