package com.example.pleno.domain.repository

import com.example.pleno.domain.model.InBodyLog
import com.example.pleno.domain.model.JournalEntry
import com.example.pleno.domain.model.WeightLog
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio de Métricas
 * Define las operaciones para peso, diario e InBody
 */
interface MetricsRepository {

    // ========== Weight Logs ==========

    /**
     * Obtiene el peso de un día específico
     */
    fun getWeightForDate(date: String): Flow<WeightLog?>

    /**
     * Obtiene el historial de peso reciente
     */
    fun getRecentWeightLogs(limit: Int = 30): Flow<List<WeightLog>>

    /**
     * Obtiene todo el historial de peso
     */
    fun getAllWeightLogs(): Flow<List<WeightLog>>

    /**
     * Guarda o actualiza el peso del día
     */
    suspend fun saveWeightLog(weightLog: WeightLog)

    /**
     * Elimina un registro de peso
     */
    suspend fun deleteWeightLog(date: String)

    // ========== Journal Entries ==========

    /**
     * Obtiene la entrada del diario de un día
     */
    fun getJournalEntry(date: String): Flow<JournalEntry?>

    /**
     * Obtiene las últimas entradas del diario
     */
    fun getRecentJournalEntries(limit: Int = 10): Flow<List<JournalEntry>>

    /**
     * Guarda o actualiza una entrada del diario
     */
    suspend fun saveJournalEntry(entry: JournalEntry)

    /**
     * Elimina una entrada del diario
     */
    suspend fun deleteJournalEntry(date: String)

    /**
     * Busca en el diario por texto
     */
    fun searchJournal(query: String): Flow<List<JournalEntry>>

    // ========== InBody Logs ==========

    /**
     * Obtiene un registro InBody de una fecha
     */
    fun getInBodyLog(date: String): Flow<InBodyLog?>

    /**
     * Obtiene el historial InBody (últimos 12 meses típicamente)
     */
    fun getRecentInBodyLogs(limit: Int = 12): Flow<List<InBodyLog>>

    /**
     * Obtiene todos los registros InBody
     */
    fun getAllInBodyLogs(): Flow<List<InBodyLog>>

    /**
     * Guarda un registro InBody
     */
    suspend fun saveInBodyLog(log: InBodyLog)

    /**
     * Elimina un registro InBody
     */
    suspend fun deleteInBodyLog(date: String)

    /**
     * Obtiene el último registro InBody
     */
    fun getLatestInBodyLog(): Flow<InBodyLog?>
}
