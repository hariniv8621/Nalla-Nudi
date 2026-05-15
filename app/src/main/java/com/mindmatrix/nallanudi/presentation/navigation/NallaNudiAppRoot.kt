package com.mindmatrix.nallanudi.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mindmatrix.nallanudi.presentation.ai.AiAssistantScreen
import com.mindmatrix.nallanudi.presentation.auth.LoginScreen
import com.mindmatrix.nallanudi.presentation.auth.SplashScreen
import com.mindmatrix.nallanudi.presentation.dictionary.DictionarySearchScreen
import com.mindmatrix.nallanudi.presentation.dictionary.WordDetailScreen
import com.mindmatrix.nallanudi.presentation.flashcard.FlashcardScreen
import com.mindmatrix.nallanudi.presentation.home.HomeScreen
import com.mindmatrix.nallanudi.presentation.notifications.NotificationsScreen
import com.mindmatrix.nallanudi.presentation.onboarding.OnboardingScreen
import com.mindmatrix.nallanudi.presentation.profile.ProfileScreen
import com.mindmatrix.nallanudi.presentation.saved.SavedWordsScreen
import com.mindmatrix.nallanudi.presentation.settings.SettingsScreen

@Composable
fun NallaNudiAppRoot() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination
    val showBottomBar = bottomTabs.any { tab -> current?.hierarchy?.any { it.route == tab.route.value } == true }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = current?.hierarchy?.any { it.route == tab.route.value } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route.value) {
                                    popUpTo(Route.Home.value) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Route.Splash.value,
            modifier = Modifier.padding(padding)
        ) {
            composable(Route.Splash.value) { SplashScreen(navController) }
            composable(Route.Login.value) { LoginScreen(navController) }
            composable(Route.Onboarding.value) { OnboardingScreen(navController) }
            composable(Route.Home.value) { HomeScreen(navController) }
            composable(Route.Search.value) { DictionarySearchScreen(navController) }
            composable(Route.Revision.value) { FlashcardScreen() }
            composable(Route.AiAssistant.value) { AiAssistantScreen() }
            composable(Route.Saved.value) { SavedWordsScreen(navController) }
            composable(Route.Notifications.value) { NotificationsScreen() }
            composable(Route.Profile.value) { ProfileScreen(navController) }
            composable(Route.Settings.value) { SettingsScreen(navController) }
            composable(
                Route.WordDetail.value,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                WordDetailScreen(
                    id = entry.arguments?.getLong("id") ?: 0L,
                    navController = navController
                )
            }
        }
    }
}
