package com.example.mynotes.ui.screens.noteAppNav

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.mynotes.ui.screens.add_edit.AddEditScreen
import com.example.mynotes.ui.screens.note_home.NoteHomeScreen
import com.example.mynotes.ui.screens.task_home.TaskHomeScreen
import com.example.mynotes.utils.navigateBottomBar


@Composable
fun AppNavHost(
    navController: NavHostController,
    showMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    NavHost(
        navController = navController,
        startDestination = AppRoute.NoteHome.route,
        modifier = modifier
    ) {
        composable(
            route = AppRoute.NoteHome.route,
            enterTransition = {
                fadeIn(animationSpec = tween(500)) +
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.Right,
                            animationSpec = tween(500)
                        ) +
                        scaleIn(
                            initialScale = 0.95f,
                            animationSpec = tween(500)
                        )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(300)) +
                        slideOutOfContainer(
                            AnimatedContentTransitionScope.SlideDirection.Right,
                            animationSpec = tween(300)
                        )
            }
        ) {
            NoteHomeScreen(
                onFabClickNavigation = {
                    navController.navigate(
                        AppRoute.AddEditNote.createRoute()
                    ) {
                        popUpTo(AppRoute.NoteHome.route) { saveState = true }
                        launchSingleTop = true
                    }
                },
                onItemClickNavigation = {
                    navController.navigate(
                        AppRoute.AddEditNote.createRoute(it)
                    ) {
                        popUpTo(AppRoute.NoteHome.route) { saveState = true }
                        launchSingleTop = true
                    }
                },
                showMessage = showMessage,
                modifier = Modifier,
            )
        }

        composable(
            route = AppRoute.AddEditNote.route,
            arguments = listOf(
                navArgument(AppRoute.AddEditNote.NOTE_ID_ARG) {
                    type = NavType.IntType
                    defaultValue = -1
                }
            ),
            enterTransition = {
                fadeIn(animationSpec = tween(500)) +
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(500)
                        ) +
                        scaleIn(
                            initialScale = 0.95f,
                            animationSpec = tween(500)
                        )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(300)) +
                        slideOutOfContainer(
                            AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(300)
                        )
            }
        ) {
            AddEditScreen(
                showMessage = showMessage,
                onBack = { navController.popBackStack() },
                modifier = Modifier,
            )
        }

        composable(
            AppRoute.TaskHome.route,
            enterTransition = {
                fadeIn(animationSpec = tween(500)) +
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(500)
                        ) +
                        scaleIn(
                            initialScale = 0.95f,
                            animationSpec = tween(500)
                        )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(300)) +
                        slideOutOfContainer(
                            AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(300)
                        )
            }
        ) {
            TaskHomeScreen(
                showMessage = showMessage,
                systemBackPress = {
                    navController.navigateBottomBar(
                        AppRoute.NoteHome.route
                    )
                }
            )
        }
    }
}
