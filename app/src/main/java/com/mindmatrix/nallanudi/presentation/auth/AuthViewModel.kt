package com.mindmatrix.nallanudi.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nallanudi.domain.repository.AuthRepository
import com.mindmatrix.nallanudi.domain.repository.DictionaryRepository
import com.mindmatrix.nallanudi.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val preferencesRepository: PreferencesRepository,
    private val dictionaryRepository: DictionaryRepository
) : ViewModel() {
    val startState = combine(authRepository.currentUser, preferencesRepository.preferences) { user, prefs ->
        StartState(user != null, prefs.onboardingComplete)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StartState(false, false))

    init {
        viewModelScope.launch { dictionaryRepository.seedIfNeeded() }
    }

    fun continueAsGuest() {
        viewModelScope.launch { authRepository.signInAsGuest() }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch { authRepository.signInWithGoogle(idToken) }
    }
}

data class StartState(val loggedIn: Boolean, val onboardingComplete: Boolean)
