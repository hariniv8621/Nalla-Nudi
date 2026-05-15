package com.mindmatrix.nallanudi.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mindmatrix.nallanudi.domain.model.Subject
import com.mindmatrix.nallanudi.domain.model.UserPreferences
import com.mindmatrix.nallanudi.domain.repository.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "nalla_nudi_preferences")

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PreferencesRepository {
    private object Keys {
        val onboarding = booleanPreferencesKey("onboarding")
        val subjects = stringPreferencesKey("subjects")
        val language = stringPreferencesKey("language")
        val darkMode = booleanPreferencesKey("dark_mode")
        val notifications = booleanPreferencesKey("notifications")
        val textScale = floatPreferencesKey("text_scale")
        val offlineSync = booleanPreferencesKey("offline_sync")
    }

    override val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val subjects = prefs[Keys.subjects]
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?.map { Subject.fromLabel(it) }
            ?.toSet()
            ?: Subject.entries.toSet()
        UserPreferences(
            selectedSubjects = subjects,
            preferredLanguage = prefs[Keys.language] ?: "Kannada",
            onboardingComplete = prefs[Keys.onboarding] ?: false,
            darkMode = prefs[Keys.darkMode] ?: false,
            notificationsEnabled = prefs[Keys.notifications] ?: true,
            textScale = prefs[Keys.textScale] ?: 1f,
            offlineSyncEnabled = prefs[Keys.offlineSync] ?: true
        )
    }

    override suspend fun setOnboarding(subjects: Set<Subject>, language: String) {
        context.dataStore.edit {
            it[Keys.subjects] = subjects.joinToString(",") { subject -> subject.label }
            it[Keys.language] = language
            it[Keys.onboarding] = true
        }
    }

    override suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.darkMode] = enabled }
    }

    override suspend fun setNotifications(enabled: Boolean) {
        context.dataStore.edit { it[Keys.notifications] = enabled }
    }

    override suspend fun setTextScale(scale: Float) {
        context.dataStore.edit { it[Keys.textScale] = scale.coerceIn(0.9f, 1.4f) }
    }

    override suspend fun setOfflineSync(enabled: Boolean) {
        context.dataStore.edit { it[Keys.offlineSync] = enabled }
    }
}
