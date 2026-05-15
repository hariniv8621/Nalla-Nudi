package com.mindmatrix.nallanudi.presentation.flashcard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nallanudi.domain.model.TechnicalTerm
import com.mindmatrix.nallanudi.domain.repository.DictionaryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class FlashcardViewModel @Inject constructor(
    private val dictionaryRepository: DictionaryRepository
) : ViewModel() {
    val cards = dictionaryRepository.observeSavedTerms().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val index = MutableStateFlow(0)
    val flipped = MutableStateFlow(false)
    val revisedToday = MutableStateFlow(0)

    fun flip() { flipped.value = !flipped.value }
    fun mark(mastered: Boolean) {
        val term: TechnicalTerm = cards.value.getOrNull(index.value) ?: return
        viewModelScope.launch {
            dictionaryRepository.markRevised(term.id, mastered)
            revisedToday.value += 1
            flipped.value = false
            index.value = (index.value + 1).coerceAtMost(cards.value.lastIndex.coerceAtLeast(0))
        }
    }
}
