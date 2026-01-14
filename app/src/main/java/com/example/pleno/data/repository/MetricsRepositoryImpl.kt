package com.example.pleno.data.repository

import com.example.pleno.data.local.dao.MetricsDao
import com.example.pleno.data.mapper.toDomain
import com.example.pleno.data.mapper.toEntity
import com.example.pleno.domain.model.InBodyLog
import com.example.pleno.domain.model.JournalEntry
import com.example.pleno.domain.model.WeightLog
import com.example.pleno.domain.repository.MetricsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MetricsRepositoryImpl @Inject constructor(
    private val metricsDao: MetricsDao
) : MetricsRepository {

    // ========== Weight Logs ==========

    override fun getWeightForDate(date: String): Flow<WeightLog?> {
        return metricsDao.getWeightForDate(date).map { it?.toDomain() }
    }

    override fun getRecentWeightLogs(limit: Int): Flow<List<WeightLog>> {
        return metricsDao.getRecentWeightLogs(limit).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getAllWeightLogs(): Flow<List<WeightLog>> {
        return metricsDao.getAllWeightLogs().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveWeightLog(weightLog: WeightLog) {
        metricsDao.upsertWeightLog(weightLog.toEntity())
    }

    override suspend fun deleteWeightLog(date: String) {
        metricsDao.deleteWeightLog(date)
    }

    // ========== Journal Entries ==========

    override fun getJournalEntry(date: String): Flow<JournalEntry?> {
        return metricsDao.getJournalEntry(date).map { it?.toDomain() }
    }

    override fun getRecentJournalEntries(limit: Int): Flow<List<JournalEntry>> {
        return metricsDao.getRecentJournalEntries(limit).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveJournalEntry(entry: JournalEntry) {
        metricsDao.upsertJournalEntry(entry.toEntity())
    }

    override suspend fun deleteJournalEntry(date: String) {
        metricsDao.deleteJournalEntry(date)
    }

    override fun searchJournal(query: String): Flow<List<JournalEntry>> {
        return metricsDao.searchJournalEntries(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    // ========== InBody Logs ==========

    override fun getInBodyLog(date: String): Flow<InBodyLog?> {
        return metricsDao.getInBodyLog(date).map { it?.toDomain() }
    }

    override fun getRecentInBodyLogs(limit: Int): Flow<List<InBodyLog>> {
        return metricsDao.getRecentInBodyLogs(limit).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getAllInBodyLogs(): Flow<List<InBodyLog>> {
        return metricsDao.getAllInBodyLogs().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveInBodyLog(log: InBodyLog) {
        metricsDao.insertInBodyLog(log.toEntity())
    }

    override suspend fun deleteInBodyLog(date: String) {
        metricsDao.deleteInBodyLog(date)
    }

    override fun getLatestInBodyLog(): Flow<InBodyLog?> {
        return metricsDao.getLatestInBodyLog().map { it?.toDomain() }
    }
}