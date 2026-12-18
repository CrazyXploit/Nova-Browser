package com.nova.browser.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nova.browser.ui.bookmarks.BookmarksScreen
import com.nova.browser.ui.browser.BrowserScreen
import com.nova.browser.ui.downloads.DownloadsScreen
import com.nova.browser.ui.history.HistoryScreen

@Composable
fun NovaApp() {
    val nav = rememberNavController()

    NavHost(
        navController = nav,
        startDestination = "browser",
        enterTransition = { fadeIn(tween(180)) },
        exitTransition = { fadeOut(tween(140)) },
        popEnterTransition = { fadeIn(tween(180)) },
        popExitTransition = { fadeOut(tween(140)) },
    ) {
        composable("browser") {
            BrowserScreen(
                onOpenBookmarks = { nav.navigate("bookmarks") },
                onOpenDownloads = { nav.navigate("downloads") },
                onOpenHistory = { nav.navigate("history") },
            )
        }
        composable("bookmarks") {
            BookmarksScreen(
                onBack = { nav.popBackStack() },
                onOpenUrl = { },
            )
        }
        composable("downloads") {
            DownloadsScreen(
                onBack = { nav.popBackStack() },
            )
        }
        composable("history") {
            HistoryScreen(
                onBack = { nav.popBackStack() },
                onOpenUrl = { url -> nav.navigate("browser") },
            )
        }
    }
}