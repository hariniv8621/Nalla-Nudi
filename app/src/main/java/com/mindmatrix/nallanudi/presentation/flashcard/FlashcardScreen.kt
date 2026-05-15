package com.mindmatrix.nallanudi.presentation.flashcard

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun FlashcardScreen(viewModel: FlashcardViewModel = hiltViewModel()) {
    val cards = viewModel.cards.collectAsState().value
    val index = viewModel.index.collectAsState().value
    val flipped = viewModel.flipped.collectAsState().value
    val revised = viewModel.revisedToday.collectAsState().value
    val card = cards.getOrNull(index)
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Flashcard Revision", style = MaterialTheme.typography.headlineMedium)
        Text("Daily revision counter: $revised")
        LinearProgressIndicator(progress = { if (cards.isEmpty()) 0f else (index + 1f) / cards.size }, modifier = Modifier.fillMaxWidth())
        if (card == null) {
            Text("Save difficult words to begin revision.", style = MaterialTheme.typography.bodyLarge)
        } else {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth().height(300.dp)
                    .pointerInput(card.id) {
                        detectHorizontalDragGestures { _, amount ->
                            if (amount > 24) viewModel.mark(true)
                            if (amount < -24) viewModel.mark(false)
                        }
                    }
                    .clickable { viewModel.flip() }
            ) {
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedContent(targetState = flipped, label = "flip") { isFlipped ->
                        Text(
                            text = if (isFlipped) "${card.kannadaMeaning}\n\n${card.simplifiedExplanation}" else card.englishWord,
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { viewModel.mark(false) }, modifier = Modifier.weight(1f)) { Text("Revise Again") }
                Button(onClick = { viewModel.mark(true) }, modifier = Modifier.weight(1f)) { Text("I Know This") }
            }
            Text("Quiz mode: tap the card to reveal meaning, then mark your answer.")
        }
    }
}
