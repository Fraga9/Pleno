package com.example.pleno.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.example.pleno.data.local.entity.DailyCheckEntity
import com.example.pleno.data.local.entity.WaterLogEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO para el Dashboard
 * Maneja daily checks (creatina, sueño) y tracking de agua
 */
@Dao
interface DashboardDao {

    // ========== Daily Checks ==========

    /**
     * Obtener el checklist del día
     */
    @Query("SELECT * FROM daily_checks WHERE date = :date")
    fun getDailyCheck(date: String): Flow<DailyCheckEntity?>

    /**
     * Obtener el checklist del día (una sola vez, sin Flow)
     */
    @Query("SELECT * FROM daily_checks WHERE date = :date")
    suspend fun getDailyCheckOnce(date: String): DailyCheckEntity?

    /**
     * Insertar o actualizar daily check
     */
    @Upsert
    suspend fun upsertDailyCheck(check: DailyCheckEntity)

    // ========== Water Tracking ==========

    /**
     * Obtener total de agua consumida en un día
     */
    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_logs WHERE date = :date")
    fun getTotalWaterForDate(date: String): Flow<Int>

    /**
     * Agregar registro de agua (+250ml)
     */
    @Insert
    suspend fun insertWaterLog(log: WaterLogEntity)

    /**
     * Obtener todos los registros de agua de un día (para historial)
     */
    @Query("SELECT * FROM water_logs WHERE date = :date ORDER BY timestamp ASC")
    fun getWaterLogsForDate(date: String): Flow<List<WaterLogEntity>>

    /**
     * Eliminar último registro de agua (undo)
     */
    @Query("DELETE FROM water_logs WHERE id = (SELECT id FROM water_logs WHERE date = :date ORDER BY timestamp DESC LIMIT 1)")
    suspend fun deleteLastWaterLog(date: String)
}
