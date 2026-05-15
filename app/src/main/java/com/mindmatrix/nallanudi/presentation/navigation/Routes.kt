package com.mindmatrix.nallanudi.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Style
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Route(val value: String) {
    data object Splash : Route("splash")
    data object Login : Route("login")
    data object Onboarding : Route("onboarding")
    data object Home : Route("home")
    data object Search : Route("search")
    data object WordDetail : Route("word/{id}") {
        fun create(id: Long) = "word/$id"
    }
    data object Revision : Route("revision")
    data object AiAssistant : Route("ai")
    data object Saved : Route("saved")
    data object Notifications : Route("notifications")
    data object Profile : Route("profile")
    data object Settings : Route("settings")
}

data class BottomTab(val route: Route, val label: String, val icon: ImageVector)

val bottomTabs = listOf(
    BottomTab(Route.Home, "Home", Icons.Default.Home),
    BottomTab(Route.Revision, "Revision", Icons.Default.Style),
    BottomTab(Route.AiAssistant, "AI", Icons.Default.Psychology),
    BottomTab(Route.Saved, "Saved", Icons.Default.Bookmarks),
    BottomTab(Route.Profile, "Profile", Icons.Default.Person)
)
