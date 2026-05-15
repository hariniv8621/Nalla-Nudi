package com.mindmatrix.nallanudi.presentation.dictionary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController

@Composable
fun WordDetailScreen(id: Long, navController: NavHostController, viewModel: DictionaryViewModel = hiltViewModel()) {
    val term = viewModel.term.collectAsState().value
    val ai = viewModel.ai.collectAsState().value
    val loading = viewModel.loadingAi.collectAsState().value
    var speed by remember { mutableFloatStateOf(0.9f) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (term == null) {
            Text("Loading word...", style = MaterialTheme.typography.titleLarge)
        } else {
            Text(term.englishWord, style = MaterialTheme.typography.headlineLarge)
            Text(term.kannadaMeaning, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.secondary)
            AssistChip(onClick = {}, label = { Text(term.subject.label) })
            Text(term.simplifiedExplanation, style = MaterialTheme.typography.bodyLarge)
            ElevatedCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Example usage", style = MaterialTheme.typography.titleMedium)
                    Text(term.exampleUsage)
                    Text("Pronunciation: ${term.pronunciation}")
                }
            }
            Text("Pronunciation speed")
            Slider(value = speed, onValueChange = { speed = it }, valueRange = 0.6f..1.2f)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { viewModel.speak(speed) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.RecordVoiceOver, null)
                    Text(" Hear")
                }
                OutlinedButton(onClick = viewModel::saveWord, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.BookmarkAdd, null)
                    Text(" Save")
                }
            }
            Button(onClick = viewModel::generateAi, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Psychology, null)
                Text(if (loading) " Generating..." else " Generate Simple AI Explanation")
            }
            OutlinedButton(onClick = viewModel::saveWord, modifier = Modifier.fillMaxWidth()) { Text("Add to Flashcards") }
            ai?.let {
                ElevatedCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("AI Explanation", style = MaterialTheme.typography.titleLarge)
                        Text(it.explanation)
                        Text("Learning tips", style = MaterialTheme.typography.titleMedium)
                        it.tips.forEach { tip -> Text("• $tip") }
                        Text("Related concepts", style = MaterialTheme.typography.titleMedium)
                        Text(it.relatedConcepts.joinToString(", "))
                    }
                }
            }
        }
    }
}
