package com.ocrlens.ui.navigation

sealed class Screen(val route: String) {
    data object Camera : Screen("camera")
    data object Gallery : Screen("gallery")
    data object History : Screen("history")
    data object HistoryDetail : Screen("history_detail/{entryId}") {
        fun createRoute(entryId: Long) = "history_detail/$entryId"
    }
    data object Result : Screen("result/{entryId}") {
        fun createRoute(entryId: Long) = "result/$entryId"
    }
    data object Settings : Screen("settings")
    data object DebugLogs : Screen("debug_logs")
}
