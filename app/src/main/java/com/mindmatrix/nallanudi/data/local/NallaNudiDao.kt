package com.mindmatrix.nallanudi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.mindmatrix.nallanudi.data.local.entities.RecentSearchEntity
import com.mindmatrix.nallanudi.data.local.entities.SavedWordEntity
import com.mindmatrix.nallanudi.data.local.entities.TechnicalTermEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NallaNudiDao {
    @Query("SELECT COUNT(*) FROM technical_terms")
    suspend fun termCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTerms(terms: List<TechnicalTermEntity>)

    @Query("SELECT * FROM technical_terms ORDER BY englishWord")
    fun observeTerms(): Flow<List<TechnicalTermEntity>>

    @Query("""
        SELECT * FROM technical_terms
        WHERE (:subject IS NULL OR subject = :subject)
        AND (englishWord LIKE '%' || :query || '%' OR kannadaMeaning LIKE '%' || :query || '%' OR simplifiedExplanation LIKE '%' || :query || '%')
        ORDER BY CASE WHEN englishWord LIKE :query || '%' THEN 0 ELSE 1 END, englishWord
        LIMIT 40
    """)
    suspend fun search(query: String, subject: String?): List<TechnicalTermEntity>

    @Query("SELECT * FROM technical_terms WHERE id = :id LIMIT 1")
    suspend fun getTerm(id: Long): TechnicalTermEntity?

    @Query("""
        SELECT technical_terms.* FROM technical_terms
        INNER JOIN saved_words ON saved_words.termId = technical_terms.id
        ORDER BY saved_words.savedAt DESC
    """)
    fun observeSavedTerms(): Flow<List<TechnicalTermEntity>>

    @Query("""
        SELECT technical_terms.* FROM technical_terms
        INNER JOIN recent_searches ON recent_searches.termId = technical_terms.id
        GROUP BY technical_terms.id
        ORDER BY MAX(recent_searches.searchedAt) DESC
        LIMIT 10
    """)
    fun observeRecentTerms(): Flow<List<TechnicalTermEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun saveWord(savedWord: SavedWordEntity)

    @Query("DELETE FROM saved_words WHERE termId = :termId")
    suspend fun removeSavedWord(termId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecent(recentSearch: RecentSearchEntity)

    @Query("DELETE FROM recent_searches WHERE id NOT IN (SELECT id FROM recent_searches ORDER BY searchedAt DESC LIMIT 30)")
    suspend fun trimRecent()

    @Query("SELECT * FROM saved_words ORDER BY savedAt DESC")
    suspend fun getSavedRecords(): List<SavedWordEntity>

    @Query("UPDATE saved_words SET revisionCount = revisionCount + 1, mastered = :mastered WHERE termId = :termId")
    suspend fun markRevised(termId: Long, mastered: Boolean)

    @Transaction
    suspend fun addRecentAndTrim(termId: Long) {
        insertRecent(RecentSearchEntity(termId = termId))
        trimRecent()
    }
}
