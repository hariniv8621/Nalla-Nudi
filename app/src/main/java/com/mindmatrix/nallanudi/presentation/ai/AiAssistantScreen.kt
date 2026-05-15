package com.mindmatrix.nallanudi.presentation.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun AiAssistantScreen(viewModel: AiAssistantViewModel = hiltViewModel()) {
    val prompt = viewModel.prompt.collectAsState().value
    val response = viewModel.response.collectAsState().value
    val loading = viewModel.loading.collectAsState().value
    val error = viewModel.error.collectAsState().value
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("AI Learning Assistant", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(value = prompt, onValueChange = { viewModel.prompt.value = it }, modifier = Modifier.fillMaxWidth(), minLines = 4, label = { Text("Ask in English or Kannada") })
        Button(onClick = viewModel::ask, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.AutoAwesome, null)
            Text(if (loading) " Thinking..." else " Generate Learning Help")
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        response?.let {
            ElevatedCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Simplified explanation", style = MaterialTheme.typography.titleLarge)
                    Text(it.explanation)
                    Text("Tips", style = MaterialTheme.typography.titleMedium)
                    it.tips.forEach { tip -> Text("• $tip") }
                    Text("Related concepts", style = MaterialTheme.typography.titleMedium)
                    Text(it.relatedConcepts.joinToString(", "))
                }
            }
        }
    }
}
