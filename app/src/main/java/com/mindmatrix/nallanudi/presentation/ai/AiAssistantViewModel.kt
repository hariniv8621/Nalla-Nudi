package com.mindmatrix.nallanudi.presentation.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nallanudi.domain.model.AiLearningResponse
import com.mindmatrix.nallanudi.domain.repository.GeminiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AiAssistantViewModel @Inject constructor(
    private val geminiRepository: GeminiRepository
) : ViewModel() {
    val prompt = MutableStateFlow("Explain Photosynthesis in very simple Kannada for a rural PU student.")
    val response = MutableStateFlow<AiLearningResponse?>(null)
    val loading = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)

    fun ask() {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            geminiRepository.explain(prompt.value).fold(
                onSuccess = { response.value = it },
                onFailure = { error.value = it.message ?: "AI request failed. Check internet and API key." }
            )
            loading.value = false
        }
    }
}
