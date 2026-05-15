package com.mindmatrix.nallanudi.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nallanudi.domain.model.UserPreferences
import com.mindmatrix.nallanudi.domain.repository.AuthRepository
import com.mindmatrix.nallanudi.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: PreferencesRepository,
    private val auth: AuthRepository
) : ViewModel() {
    val settings = prefs.preferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())
    fun dark(enabled: Boolean) = viewModelScope.launch { prefs.setDarkMode(enabled) }
    fun notifications(enabled: Boolean) = viewModelScope.launch { prefs.setNotifications(enabled) }
    fun textScale(value: Float) = viewModelScope.launch { prefs.setTextScale(value) }
    fun offline(enabled: Boolean) = viewModelScope.launch { prefs.setOfflineSync(enabled) }
    fun logout() = viewModelScope.launch { auth.logout() }
}
