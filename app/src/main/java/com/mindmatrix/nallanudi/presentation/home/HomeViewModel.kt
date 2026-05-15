package com.mindmatrix.nallanudi.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nallanudi.domain.model.Subject
import com.mindmatrix.nallanudi.domain.model.TechnicalTerm
import com.mindmatrix.nallanudi.domain.repository.DictionaryRepository
import com.mindmatrix.nallanudi.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    dictionaryRepository: DictionaryRepository,
    preferencesRepository: PreferencesRepository
) : ViewModel() {
    val state = combine(
        dictionaryRepository.observeTerms(),
        dictionaryRepository.observeRecentSearches(),
        dictionaryRepository.observeSavedTerms(),
        preferencesRepository.preferences
    ) { terms, recent, saved, prefs ->
        HomeState(
            wordOfDay = terms.getOrNull((System.currentTimeMillis() / 86_400_000 % terms.size.coerceAtLeast(1)).toInt()),
            recent = recent,
            saved = saved.take(4),
            subjects = prefs.selectedSubjects.toList()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeState())
}

data class HomeState(
    val wordOfDay: TechnicalTerm? = null,
    val recent: List<TechnicalTerm> = emptyList(),
    val saved: List<TechnicalTerm> = emptyList(),
    val subjects: List<Subject> = emptyList()
)
