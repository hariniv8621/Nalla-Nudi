package com.mindmatrix.nallanudi.presentation.dictionary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.mindmatrix.nallanudi.domain.model.Subject
import com.mindmatrix.nallanudi.presentation.common.TermCard
import com.mindmatrix.nallanudi.presentation.navigation.Route

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DictionarySearchScreen(navController: NavHostController, viewModel: DictionaryViewModel = hiltViewModel()) {
    val query = viewModel.query.collectAsState().value
    val results = viewModel.results.collectAsState().value
    val selected = viewModel.selectedSubject.collectAsState().value
    LaunchedEffect(Unit) { viewModel.search("") }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Technical Dictionary", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::search,
            leadingIcon = { Icon(Icons.Default.Search, null) },
            placeholder = { Text("Search English or Kannada") },
            modifier = Modifier.fillMaxWidth()
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = { viewModel.setSubject(null) }, label = { Text(if (selected == null) "All Subjects" else "All") })
            Subject.entries.forEach { subject ->
                AssistChip(onClick = { viewModel.setSubject(subject) }, label = { Text(subject.label) })
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(results.size) { index ->
                val term = results[index]
                TermCard(term, onClick = {
                    viewModel.openTerm(term.id)
                    navController.navigate(Route.WordDetail.create(term.id))
                })
            }
        }
    }
}
