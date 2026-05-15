package com.mindmatrix.nallanudi.presentation.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import com.mindmatrix.nallanudi.domain.repository.DictionaryRepository
import com.mindmatrix.nallanudi.presentation.common.TermCard
import com.mindmatrix.nallanudi.presentation.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class SavedWordsViewModel @Inject constructor(repository: DictionaryRepository) : ViewModel() {
    val saved = repository.observeSavedTerms().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

@Composable
fun SavedWordsScreen(navController: NavHostController, viewModel: SavedWordsViewModel = hiltViewModel()) {
    val saved = viewModel.saved.collectAsState().value
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Saved Difficult Words", style = MaterialTheme.typography.headlineMedium)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(saved.size) { index ->
                val term = saved[index]
                TermCard(term, onClick = { navController.navigate(Route.WordDetail.create(term.id)) })
            }
        }
    }
}
