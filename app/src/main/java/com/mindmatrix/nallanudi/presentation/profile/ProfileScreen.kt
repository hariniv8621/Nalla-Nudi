package com.mindmatrix.nallanudi.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.mindmatrix.nallanudi.domain.repository.AuthRepository
import com.mindmatrix.nallanudi.domain.repository.DictionaryRepository
import com.mindmatrix.nallanudi.domain.repository.PreferencesRepository
import com.mindmatrix.nallanudi.presentation.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class ProfileViewModel @Inject constructor(
    auth: AuthRepository,
    dictionary: DictionaryRepository,
    prefs: PreferencesRepository
) : ViewModel() {
    val state = combine(auth.currentUser, dictionary.observeSavedTerms(), prefs.preferences) { user, saved, preferences ->
        ProfileState(user?.displayName ?: "Nalla-Nudi Student", user?.email ?: "Guest learner", saved.size, preferences.selectedSubjects.map { it.label })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileState())
}

data class ProfileState(val name: String = "Student", val email: String = "", val savedCount: Int = 0, val subjects: List<String> = emptyList())

@Composable
fun ProfileScreen(navController: NavHostController, viewModel: ProfileViewModel = hiltViewModel()) {
    val state = viewModel.state.collectAsState().value
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Profile", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = { navController.navigate(Route.Settings.value) }) {
                Icon(Icons.Default.Settings, null)
                Text(" Settings")
            }
        }
        ElevatedCard { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(state.name, style = MaterialTheme.typography.titleLarge)
            Text(state.email)
        } }
        ElevatedCard { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Learning streak: 1 day")
            Text("Saved words: ${state.savedCount}")
            Text("Revision statistics: steady beginner")
            Text("Preferred subjects: ${state.subjects.joinToString(", ")}")
        } }
    }
}
