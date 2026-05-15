package com.mindmatrix.nallanudi.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.mindmatrix.nallanudi.presentation.common.SectionTitle
import com.mindmatrix.nallanudi.presentation.common.TermCard
import com.mindmatrix.nallanudi.presentation.navigation.Route

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(navController: NavHostController, viewModel: HomeViewModel = hiltViewModel()) {
    val state = viewModel.state.collectAsState().value
    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Namaskara", style = MaterialTheme.typography.titleMedium)
                    Text("Learn technical English clearly", style = MaterialTheme.typography.headlineMedium)
                }
                Row {
                    IconButton(onClick = { navController.navigate(Route.Notifications.value) }) { Icon(Icons.Default.Notifications, null) }
                    IconButton(onClick = { navController.navigate(Route.Settings.value) }) { Icon(Icons.Default.Settings, null) }
                }
            }
        }
        item {
            OutlinedTextField(
                value = "",
                onValueChange = {},
                readOnly = true,
                leadingIcon = { Icon(Icons.Default.Search, null) },
                placeholder = { Text("Search Gravity, Photosynthesis, Algorithm...") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            )
            Button(onClick = { navController.navigate(Route.Search.value) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Open Dictionary Search") }
        }
        item {
            ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Daily streak", style = MaterialTheme.typography.titleMedium)
                    Text("1 day learning progress. Revise 3 saved words today.", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        state.wordOfDay?.let { term ->
            item {
                SectionTitle("Word of the Day")
                TermCard(term = term, onClick = { navController.navigate(Route.WordDetail.create(term.id)) })
            }
        }
        item {
            SectionTitle("Subjects")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.subjects.forEach { AssistChip(onClick = { navController.navigate(Route.Search.value) }, label = { Text(it.label) }) }
            }
        }
        item {
            SectionTitle("Continue Learning")
            Button(onClick = { navController.navigate(Route.AiAssistant.value) }, modifier = Modifier.fillMaxWidth()) {
                Text("Ask AI for a simple Kannada explanation")
            }
        }
        items(state.recent.size) { index ->
            if (index == 0) SectionTitle("Recently Searched")
            val term = state.recent[index]
            TermCard(term, onClick = { navController.navigate(Route.WordDetail.create(term.id)) })
        }
        items(state.saved.size) { index ->
            if (index == 0) SectionTitle("Saved Difficult Words")
            val term = state.saved[index]
            TermCard(term, onClick = { navController.navigate(Route.WordDetail.create(term.id)) })
        }
    }
}
