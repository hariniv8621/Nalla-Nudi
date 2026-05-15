package com.mindmatrix.nallanudi.presentation.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.mindmatrix.nallanudi.presentation.navigation.Route
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavHostController, viewModel: AuthViewModel = hiltViewModel()) {
    val state = viewModel.startState.collectAsState().value
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) { alpha.animateTo(1f, tween(700)) }
    LaunchedEffect(state) {
        delay(900)
        val target = when {
            !state.loggedIn -> Route.Login.value
            !state.onboardingComplete -> Route.Onboarding.value
            else -> Route.Home.value
        }
        navController.navigate(target) { popUpTo(Route.Splash.value) { inclusive = true } }
    }
    Column(
        modifier = Modifier.fillMaxSize().alpha(alpha.value),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Nalla-Nudi", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        Text("Kannada to English technical learning", style = MaterialTheme.typography.bodyLarge)
        CircularProgressIndicator()
    }
}
