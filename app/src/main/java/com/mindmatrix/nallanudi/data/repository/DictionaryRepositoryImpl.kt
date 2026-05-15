package com.mindmatrix.nallanudi.data.repository

import com.mindmatrix.nallanudi.data.local.NallaNudiDao
import com.mindmatrix.nallanudi.data.local.SampleTerms
import com.mindmatrix.nallanudi.data.local.entities.SavedWordEntity
import com.mindmatrix.nallanudi.domain.model.SavedWord
import com.mindmatrix.nallanudi.domain.model.Subject
import com.mindmatrix.nallanudi.domain.model.TechnicalTerm
import com.mindmatrix.nallanudi.domain.repository.CloudRepository
import com.mindmatrix.nallanudi.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DictionaryRepositoryImpl @Inject constructor(
    private val dao: NallaNudiDao,
    private val cloudRepository: CloudRepository
) : DictionaryRepository {
    override fun observeTerms(): Flow<List<TechnicalTerm>> = dao.observeTerms().map { list -> list.map { it.toDomain() } }

    override fun observeSavedTerms(): Flow<List<TechnicalTerm>> = dao.observeSavedTerms().map { list -> list.map { it.toDomain() } }

    override fun observeRecentSearches(): Flow<List<TechnicalTerm>> = dao.observeRecentTerms().map { list -> list.map { it.toDomain() } }

    override suspend fun search(query: String, subject: Subject?): List<TechnicalTerm> =
        dao.search(query.trim(), subject?.label).map { it.toDomain() }

    override suspend fun getTerm(id: Long): TechnicalTerm? = dao.getTerm(id)?.toDomain()

    override suspend fun saveWord(termId: Long) {
        dao.saveWord(SavedWordEntity(termId = termId))
        cloudRepository.syncSavedWords(getSavedRecords())
    }

    override suspend fun removeSavedWord(termId: Long) {
        dao.removeSavedWord(termId)
        cloudRepository.syncSavedWords(getSavedRecords())
    }

    override suspend fun addRecentSearch(termId: Long) {
        dao.addRecentAndTrim(termId)
    }

    override suspend fun getSavedRecords(): List<SavedWord> = dao.getSavedRecords().map { it.toDomain() }

    override suspend fun markRevised(termId: Long, mastered: Boolean) {
        dao.markRevised(termId, mastered)
        cloudRepository.syncSavedWords(getSavedRecords())
    }

    override suspend fun seedIfNeeded() {
        if (dao.termCount() == 0) dao.insertTerms(SampleTerms.terms)
    }
}
