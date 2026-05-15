package com.mindmatrix.nallanudi.presentation.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Login
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.mindmatrix.nallanudi.R
import com.mindmatrix.nallanudi.presentation.navigation.Route

@Composable
fun LoginScreen(navController: NavHostController, viewModel: AuthViewModel = hiltViewModel()) {
    val state = viewModel.startState.collectAsState().value
    val context = LocalContext.current
    val googleClient = remember {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, options)
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        runCatching { task.result.idToken }.getOrNull()?.let(viewModel::signInWithGoogle)
    }
    LaunchedEffect(state.loggedIn) {
        if (state.loggedIn) {
            val target = if (state.onboardingComplete) Route.Home.value else Route.Onboarding.value
            navController.navigate(target) { popUpTo(Route.Login.value) { inclusive = true } }
        }
    }
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        Text("Nalla-Nudi", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        Text("A bilingual technical dictionary and AI learning assistant for Kannada-medium students.", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(32.dp))
        Button(onClick = viewModel::continueAsGuest, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Icon(Icons.Default.Login, contentDescription = null)
            Text(" Continue with Firebase Guest Login")
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = { launcher.launch(googleClient.signInIntent) }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Sign in with Google")
        }
    }
}
