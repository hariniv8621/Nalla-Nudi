package com.mindmatrix.nallanudi.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.mindmatrix.nallanudi.domain.model.AiLearningResponse
import com.mindmatrix.nallanudi.domain.model.SavedWord
import com.mindmatrix.nallanudi.domain.model.UserProfile
import com.mindmatrix.nallanudi.domain.repository.CloudRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : CloudRepository {
    private fun uid(): String = auth.currentUser?.uid ?: "guest"

    override suspend fun syncSavedWords(savedWords: List<SavedWord>): Result<Unit> = runCatching {
        firestore.collection("users").document(uid())
            .collection("backups").document("saved_words")
            .set(mapOf("items" to savedWords, "updatedAt" to System.currentTimeMillis()))
            .await()
    }

    override suspend fun syncProgress(profile: UserProfile): Result<Unit> = runCatching {
        firestore.collection("users").document(uid())
            .collection("progress").document("summary")
            .set(profile)
            .await()
    }

    override suspend fun saveAiHistory(prompt: String, response: AiLearningResponse): Result<Unit> = runCatching {
        firestore.collection("users").document(uid())
            .collection("ai_history")
            .add(mapOf("prompt" to prompt, "response" to response, "createdAt" to System.currentTimeMillis()))
            .await()
    }

    override suspend fun saveMessagingToken(token: String): Result<Unit> = runCatching {
        firestore.collection("users").document(uid())
            .collection("devices").document(token)
            .set(mapOf("token" to token, "updatedAt" to System.currentTimeMillis()))
            .await()
    }
}
