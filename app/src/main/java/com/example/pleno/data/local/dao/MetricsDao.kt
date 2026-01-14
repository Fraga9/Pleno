package com.example.pleno.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.example.pleno.data.local.entity.InBodyLogEntity
import com.example.pleno.data.local.entity.JournalEntryEntity
import com.example.pleno.data.local.entity.WeightLogEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO para Métricas
 * Maneja peso diario, diario de sensaciones e importador InBody
 */
@Dao
interface MetricsDao {

    // ========== Weight Logs ==========

    /**
     * Obtener peso de un día específico
     */
    @Query("SELECT * FROM weight_logs WHERE date = :date")
    fun getWeightForDate(date: String): Flow<WeightLogEntity?>

    /**
     * Obtener historial de peso reciente (últimos N días)
     * Para graficar en Vico
     */
    @Query("SELECT * FROM weight_logs ORDER BY date DESC LIMIT :limit")
    fun getRecentWeightLogs(limit: Int = 30): Flow<List<WeightLogEntity>>

    /**
     * Obtener todo el historial de peso
     */
    @Query("SELECT * FROM weight_logs ORDER BY date DESC")
    fun getAllWeightLogs(): Flow<List<WeightLogEntity>>

    /**
     * Insertar o actualizar peso del día
     */
    @Upsert
    suspend fun upsertWeightLog(log: WeightLogEntity)

    /**
     * Eliminar registro de peso
     */
    @Query("DELETE FROM weight_logs WHERE date = :date")
    suspend fun deleteWeightLog(date: String)

    // ========== Journal Entries (Diario de Sensaciones) ==========

    /**
     * Obtener entrada del diario de un día
     */
    @Query("SELECT * FROM journal_entries WHERE date = :date")
    fun getJournalEntry(date: String): Flow<JournalEntryEntity?>

    /**
     * Obtener últimas entradas del diario
     */
    @Query("SELECT * FROM journal_entries ORDER BY date DESC LIMIT :limit")
    fun getRecentJournalEntries(limit: Int = 10): Flow<List<JournalEntryEntity>>

    /**
     * Insertar o actualizar entrada del diario
     */
    @Upsert
    suspend fun upsertJournalEntry(entry: JournalEntryEntity)

    /**
     * Eliminar entrada del diario
     */
    @Query("DELETE FROM journal_entries WHERE date = :date")
    suspend fun deleteJournalEntry(date: String)

    /**
     * Buscar en el diario por texto
     */
    @Query("SELECT * FROM journal_entries WHERE content LIKE '%' || :searchQuery || '%' ORDER BY date DESC")
    fun searchJournalEntries(searchQuery: String): Flow<List<JournalEntryEntity>>

    // ========== InBody Logs ==========

    /**
     * Obtener registro InBody de una fecha
     */
    @Query("SELECT * FROM inbody_logs WHERE date = :date")
    fun getInBodyLog(date: String): Flow<InBodyLogEntity?>

    /**
     * Obtener historial de InBody (últimos N registros)
     * Típicamente mensual, por lo que 12 = 1 año
     */
    @Query("SELECT * FROM inbody_logs ORDER BY date DESC LIMIT :limit")
    fun getRecentInBodyLogs(limit: Int = 12): Flow<List<InBodyLogEntity>>

    /**
     * Obtener todos los registros InBody
     */
    @Query("SELECT * FROM inbody_logs ORDER BY date DESC")
    fun getAllInBodyLogs(): Flow<List<InBodyLogEntity>>

    /**
     * Insertar registro InBody
     * Replace si ya existe para la misma fecha
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInBodyLog(log: InBodyLogEntity)

    /**
     * Eliminar registro InBody
     */
    @Query("DELETE FROM inbody_logs WHERE date = :date")
    suspend fun deleteInBodyLog(date: String)

    /**
     * Obtener último registro InBody
     * Para mostrar datos actuales
     */
    @Query("SELECT * FROM inbody_logs ORDER BY date DESC LIMIT 1")
    fun getLatestInBodyLog(): Flow<InBodyLogEntity?>
}
