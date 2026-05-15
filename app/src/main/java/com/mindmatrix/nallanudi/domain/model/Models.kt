package com.mindmatrix.nallanudi.domain.model

data class TechnicalTerm(
    val id: Long = 0,
    val englishWord: String,
    val kannadaMeaning: String,
    val simplifiedExplanation: String,
    val pronunciation: String,
    val subject: Subject,
    val exampleUsage: String,
    val difficultyLevel: Int
)

data class SavedWord(
    val id: Long = 0,
    val termId: Long,
    val savedAt: Long = System.currentTimeMillis(),
    val revisionCount: Int = 0,
    val mastered: Boolean = false
)

data class RecentSearch(
    val id: Long = 0,
    val termId: Long,
    val searchedAt: Long = System.currentTimeMillis()
)

data class UserPreferences(
    val selectedSubjects: Set<Subject> = Subject.entries.toSet(),
    val preferredLanguage: String = "Kannada",
    val onboardingComplete: Boolean = false,
    val darkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val textScale: Float = 1f,
    val offlineSyncEnabled: Boolean = true
)

data class UserProfile(
    val uid: String = "",
    val name: String = "Student",
    val email: String = "",
    val learningStreak: Int = 0,
    val savedWordsCount: Int = 0,
    val revisionCount: Int = 0,
    val preferredSubjects: List<String> = emptyList()
)

data class AiLearningResponse(
    val explanation: String,
    val tips: List<String>,
    val relatedConcepts: List<String>
)

enum class Subject(val label: String) {
    SCIENCE("Science"),
    MATHEMATICS("Mathematics"),
    COMMERCE("Commerce"),
    PHYSICS("Physics"),
    CHEMISTRY("Chemistry"),
    BIOLOGY("Biology"),
    COMPUTER_SCIENCE("Computer Science");

    companion object {
        fun fromLabel(label: String): Subject = entries.firstOrNull { it.label == label || it.name == label } ?: SCIENCE
    }
}
