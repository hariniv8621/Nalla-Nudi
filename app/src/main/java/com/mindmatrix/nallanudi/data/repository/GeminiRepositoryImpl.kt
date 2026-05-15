package com.mindmatrix.nallanudi.data.repository

import com.mindmatrix.nallanudi.BuildConfig
import com.mindmatrix.nallanudi.data.remote.gemini.GeminiApiService
import com.mindmatrix.nallanudi.data.remote.gemini.GeminiContent
import com.mindmatrix.nallanudi.data.remote.gemini.GeminiPart
import com.mindmatrix.nallanudi.data.remote.gemini.GeminiRequest
import com.mindmatrix.nallanudi.domain.model.AiLearningResponse
import com.mindmatrix.nallanudi.domain.repository.CloudRepository
import com.mindmatrix.nallanudi.domain.repository.GeminiRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiRepositoryImpl @Inject constructor(
    private val apiService: GeminiApiService,
    private val cloudRepository: CloudRepository
) : GeminiRepository {
    override suspend fun explain(term: String, subject: String): Result<AiLearningResponse> = runCatching {
        val prompt = """
            Explain "$term" from $subject in very simple Kannada for a rural PU student.
            Return three short sections: Explanation, Learning Tips, Related Concepts.
            Use friendly Kannada with important English term in brackets.
        """.trimIndent()
        val key = BuildConfig.GEMINI_API_KEY
        val text = if (key.isBlank()) {
            fallback(term)
        } else {
            val response = apiService.generateContent(
                apiKey = key,
                request = GeminiRequest(listOf(GeminiContent(listOf(GeminiPart(prompt)))))
            )
            response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: fallback(term)
        }
        val result = parse(text, term)
        cloudRepository.saveAiHistory(prompt, result)
        result
    }

    private fun parse(text: String, term: String): AiLearningResponse {
        val lines = text.lines().map { it.trim('-', '*', ' ', '\t') }.filter { it.isNotBlank() }
        return AiLearningResponse(
            explanation = lines.firstOrNull() ?: fallback(term),
            tips = lines.drop(1).take(3).ifEmpty { listOf("ಪದವನ್ನು ಜೋರಾಗಿ ಓದಿ.", "ಉದಾಹರಣೆಯನ್ನು ನಿಮ್ಮ ಊರಿನ ಪರಿಸ್ಥಿತಿಗೆ ಸೇರಿಸಿ ನೋಡಿ.") },
            relatedConcepts = lines.takeLast(3).ifEmpty { listOf("Basic concept", "Example", "Revision") }
        )
    }

    private fun fallback(term: String) =
        "$term ಅನ್ನು ಸರಳವಾಗಿ ಅರ್ಥಮಾಡಿಕೊಳ್ಳಲು ಮೊದಲು ಅದರ ಕೆಲಸವನ್ನು ನೋಡಿ. ನಂತರ ಒಂದು ದಿನನಿತ್ಯದ ಉದಾಹರಣೆಗೆ ಹೋಲಿಸಿ ನೆನಪಿಟ್ಟುಕೊಳ್ಳಿ."
}
