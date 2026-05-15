package com.mindmatrix.nallanudi.presentation.dictionary

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nallanudi.domain.model.AiLearningResponse
import com.mindmatrix.nallanudi.domain.model.Subject
import com.mindmatrix.nallanudi.domain.model.TechnicalTerm
import com.mindmatrix.nallanudi.domain.repository.DictionaryRepository
import com.mindmatrix.nallanudi.domain.repository.GeminiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class DictionaryViewModel @Inject constructor(
    private val dictionaryRepository: DictionaryRepository,
    private val geminiRepository: GeminiRepository,
    @ApplicationContext context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val terms = dictionaryRepository.observeTerms().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val query = MutableStateFlow("")
    val selectedSubject = MutableStateFlow<Subject?>(null)
    val results = MutableStateFlow<List<TechnicalTerm>>(emptyList())
    val term = MutableStateFlow<TechnicalTerm?>(null)
    val ai = MutableStateFlow<AiLearningResponse?>(null)
    val loadingAi = MutableStateFlow(false)
    private val tts = TextToSpeech(context) { }

    init {
        tts.language = Locale.US
        savedStateHandle.get<Long>("id")?.takeIf { it > 0 }?.let { id ->
            viewModelScope.launch {
                term.value = dictionaryRepository.getTerm(id)
            }
        }
    }

    fun search(value: String = query.value) {
        query.value = value
        viewModelScope.launch {
            results.value = if (value.isBlank()) terms.value.take(20) else dictionaryRepository.search(value, selectedSubject.value)
        }
    }

    fun setSubject(subject: Subject?) {
        selectedSubject.value = subject
        search()
    }

    fun openTerm(id: Long) {
        viewModelScope.launch { dictionaryRepository.addRecentSearch(id) }
    }

    fun saveWord() {
        term.value?.let { viewModelScope.launch { dictionaryRepository.saveWord(it.id) } }
    }

    fun generateAi() {
        val current = term.value ?: return
        viewModelScope.launch {
            loadingAi.value = true
            ai.value = geminiRepository.explain(current.englishWord, current.subject.label).getOrNull()
            loadingAi.value = false
        }
    }

    fun speak(speed: Float = 0.9f) {
        val word = term.value?.englishWord ?: return
        tts.setSpeechRate(speed)
        tts.speak(word, TextToSpeech.QUEUE_FLUSH, null, "term-$word")
    }

    override fun onCleared() {
        tts.shutdown()
        super.onCleared()
    }
}
