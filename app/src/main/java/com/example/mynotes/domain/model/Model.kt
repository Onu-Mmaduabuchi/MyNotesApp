package com.example.mynotes.domain.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.vector.ImageVector

sealed class MenuIcon {
    data class Vector(val icon: ImageVector) : MenuIcon()
    data class Drawable(@DrawableRes val resId: Int) : MenuIcon()
}