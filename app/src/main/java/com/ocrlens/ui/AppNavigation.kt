package com.ocrlens.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.ocrlens.ui.screens.MainViewModel
import com.ocrlens.ui.screens.camera.CameraScreen
import com.ocrlens.ui.screens.gallery.GalleryScreen
import com.ocrlens.ui.screens.history.HistoryScreen
import com.ocrlens.ui.screens.history.HistoryDetailScreen
import com.ocrlens.ui.screens.result.ResultScreen
import com.ocrlens.ui.screens.settings.SettingsScreen
import com.ocrlens.ui.screens.settings.DebugLogsScreen
import com.ocrlens.ui.navigation.Screen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box {
        NavHost(
            navController = navController,
            startDestination = Screen.Camera.route
        ) {
            composable(Screen.Camera.route) {
                CameraScreen(
                    viewModel = viewModel,
                    onNavigateToResult = { entryId ->
                        navController.navigate(Screen.Result.createRoute(entryId))
                    },
                    onNavigateToGallery = {
                        navController.navigate(Screen.Gallery.route)
                    },
                    onNavigateToHistory = {
                        navController.navigate(Screen.History.route)
                    }
                )
            }

            composable(Screen.Gallery.route) {
                GalleryScreen(
                    viewModel = viewModel,
                    onNavigateToResult = { entryId ->
                        navController.navigate(Screen.Result.createRoute(entryId))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    viewModel = viewModel,
                    onEntryClick = { entryId ->
                        navController.navigate(Screen.HistoryDetail.createRoute(entryId))
                    },
                    onNavigateToSettings = {
                        navController.navigate(Screen.Settings.route)
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.HistoryDetail.route,
                arguments = listOf(navArgument("entryId") { type = NavType.LongType })
            ) { backStackEntry ->
                val entryId = backStackEntry.arguments?.getLong("entryId") ?: return@composable
                HistoryDetailScreen(
                    entryId = entryId,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.Result.route,
                arguments = listOf(navArgument("entryId") { type = NavType.LongType })
            ) { backStackEntry ->
                val entryId = backStackEntry.arguments?.getLong("entryId") ?: return@composable
                ResultScreen(
                    entryId = entryId,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateHome = {
                        navController.popBackStack(Screen.Camera.route, false)
                    }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    viewModel = viewModel,
                    onNavigateToDebugLogs = {
                        navController.navigate(Screen.DebugLogs.route)
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.DebugLogs.route) {
                DebugLogsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = androidx.compose.ui.Modifier
                .align(androidx.compose.ui.Alignment.BottomCenter)
        )
    }
}
