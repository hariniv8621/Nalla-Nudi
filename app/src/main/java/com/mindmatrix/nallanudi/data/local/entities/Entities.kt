package com.mindmatrix.nallanudi.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mindmatrix.nallanudi.domain.model.RecentSearch
import com.mindmatrix.nallanudi.domain.model.SavedWord
import com.mindmatrix.nallanudi.domain.model.Subject
import com.mindmatrix.nallanudi.domain.model.TechnicalTerm

@Entity(tableName = "technical_terms", indices = [Index("englishWord"), Index("subject")])
data class TechnicalTermEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val englishWord: String,
    val kannadaMeaning: String,
    val simplifiedExplanation: String,
    val pronunciation: String,
    val subject: String,
    val exampleUsage: String,
    val difficultyLevel: Int
) {
    fun toDomain() = TechnicalTerm(
        id = id,
        englishWord = englishWord,
        kannadaMeaning = kannadaMeaning,
        simplifiedExplanation = simplifiedExplanation,
        pronunciation = pronunciation,
        subject = Subject.fromLabel(subject),
        exampleUsage = exampleUsage,
        difficultyLevel = difficultyLevel
    )
}

@Entity(tableName = "saved_words", indices = [Index(value = ["termId"], unique = true)])
data class SavedWordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val termId: Long,
    val savedAt: Long = System.currentTimeMillis(),
    val revisionCount: Int = 0,
    val mastered: Boolean = false
) {
    fun toDomain() = SavedWord(id, termId, savedAt, revisionCount, mastered)
}

@Entity(tableName = "recent_searches", indices = [Index("termId"), Index("searchedAt")])
data class RecentSearchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val termId: Long,
    val searchedAt: Long = System.currentTimeMillis()
) {
    fun toDomain() = RecentSearch(id, termId, searchedAt)
}

@Entity(tableName = "user_preferences")
data class UserPreferenceEntity(
    @PrimaryKey val id: Int = 1,
    val selectedSubjects: String = "",
    val preferredLanguage: String = "Kannada"
)

fun TechnicalTerm.toEntity() = TechnicalTermEntity(
    id = id,
    englishWord = englishWord,
    kannadaMeaning = kannadaMeaning,
    simplifiedExplanation = simplifiedExplanation,
    pronunciation = pronunciation,
    subject = subject.label,
    exampleUsage = exampleUsage,
    difficultyLevel = difficultyLevel
)
