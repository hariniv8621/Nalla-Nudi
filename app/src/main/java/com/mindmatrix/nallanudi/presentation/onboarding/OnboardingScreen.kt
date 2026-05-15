package com.mindmatrix.nallanudi.presentation.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.mindmatrix.nallanudi.domain.model.Subject
import com.mindmatrix.nallanudi.presentation.navigation.Route

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(navController: NavHostController, viewModel: OnboardingViewModel = hiltViewModel()) {
    var selected by remember { mutableStateOf(setOf(Subject.SCIENCE, Subject.MATHEMATICS, Subject.COMPUTER_SCIENCE)) }
    var language by remember { mutableStateOf("Kannada") }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
        Text("Set up your learning", style = MaterialTheme.typography.headlineMedium)
        Text("Choose subjects you want to see first. You can change this later in Settings.")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Subject.entries.forEach { subject ->
                FilterChip(
                    selected = subject in selected,
                    onClick = { selected = if (subject in selected) selected - subject else selected + subject },
                    label = { Text(subject.label) }
                )
            }
        }
        OutlinedTextField(value = language, onValueChange = { language = it }, label = { Text("Preferred language") }, modifier = Modifier.fillMaxWidth())
        Text("Features: offline dictionary, pronunciation, flashcards, cloud backup and Gemini AI explanations.", style = MaterialTheme.typography.bodyLarge)
        Button(
            onClick = {
                viewModel.finish(selected, language) {
                    navController.navigate(Route.Home.value) { popUpTo(Route.Onboarding.value) { inclusive = true } }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Start Learning")
        }
    }
}
