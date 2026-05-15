package com.mindmatrix.nallanudi.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nallanudi.domain.model.Subject
import com.mindmatrix.nallanudi.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {
    fun finish(subjects: Set<Subject>, language: String, onDone: () -> Unit) {
        viewModelScope.launch {
            preferencesRepository.setOnboarding(subjects, language)
            onDone()
        }
    }
}
