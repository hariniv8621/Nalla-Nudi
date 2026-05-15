package com.mindmatrix.nallanudi.domain.repository

import com.google.firebase.auth.FirebaseUser
import com.mindmatrix.nallanudi.domain.model.AiLearningResponse
import com.mindmatrix.nallanudi.domain.model.RecentSearch
import com.mindmatrix.nallanudi.domain.model.SavedWord
import com.mindmatrix.nallanudi.domain.model.Subject
import com.mindmatrix.nallanudi.domain.model.TechnicalTerm
import com.mindmatrix.nallanudi.domain.model.UserPreferences
import com.mindmatrix.nallanudi.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<FirebaseUser?>
    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser>
    suspend fun signInAsGuest(): Result<FirebaseUser?>
    suspend fun logout()
}

interface DictionaryRepository {
    fun observeTerms(): Flow<List<TechnicalTerm>>
    fun observeSavedTerms(): Flow<List<TechnicalTerm>>
    fun observeRecentSearches(): Flow<List<TechnicalTerm>>
    suspend fun search(query: String, subject: Subject? = null): List<TechnicalTerm>
    suspend fun getTerm(id: Long): TechnicalTerm?
    suspend fun saveWord(termId: Long)
    suspend fun removeSavedWord(termId: Long)
    suspend fun addRecentSearch(termId: Long)
    suspend fun getSavedRecords(): List<SavedWord>
    suspend fun markRevised(termId: Long, mastered: Boolean)
    suspend fun seedIfNeeded()
}

interface PreferencesRepository {
    val preferences: Flow<UserPreferences>
    suspend fun setOnboarding(subjects: Set<Subject>, language: String)
    suspend fun setDarkMode(enabled: Boolean)
    suspend fun setNotifications(enabled: Boolean)
    suspend fun setTextScale(scale: Float)
    suspend fun setOfflineSync(enabled: Boolean)
}

interface CloudRepository {
    suspend fun syncSavedWords(savedWords: List<SavedWord>): Result<Unit>
    suspend fun syncProgress(profile: UserProfile): Result<Unit>
    suspend fun saveAiHistory(prompt: String, response: AiLearningResponse): Result<Unit>
    suspend fun saveMessagingToken(token: String): Result<Unit>
}

interface GeminiRepository {
    suspend fun explain(term: String, subject: String = "Science"): Result<AiLearningResponse>
}
