package com.example.pleno.domain.repository

import com.example.pleno.domain.model.DailyCheck
import com.example.pleno.domain.model.DailyProgress
import com.example.pleno.domain.model.WaterLog
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio del Dashboard
 * Define las operaciones para checks diarios, agua y progreso general
 */
interface DashboardRepository {

    // ========== Daily Checks ==========

    /**
     * Obtiene el checklist del día
     */
    fun getDailyCheck(date: String): Flow<DailyCheck?>

    /**
     * Actualiza el checklist del día
     */
    suspend fun updateDailyCheck(check: DailyCheck)

    /**
     * Actualiza el estado de creatina
     */
    suspend fun updateCreatine(date: String, taken: Boolean)

    /**
     * Actualiza el estado de sueño
     */
    suspend fun updateSleep(date: String, completed: Boolean)

    // ========== Water Tracking ==========

    /**
     * Obtiene el total de agua consumida en un día (en ml)
     */
    fun getTotalWater(date: String): Flow<Int>

    /**
     * Agrega un registro de agua (+250ml típicamente)
     */
    suspend fun addWater(date: String, amountMl: Int = 250)

    /**
     * Elimina el último registro de agua (undo)
     */
    suspend fun removeLastWater(date: String)

    /**
     * Obtiene todos los registros de agua del día
     */
    fun getWaterLogs(date: String): Flow<List<WaterLog>>

    // ========== Daily Progress ==========

    /**
     * Obtiene el progreso completo del día
     * Combina calorías, macros, agua y checks
     */
    fun getDailyProgress(date: String): Flow<DailyProgress>
}
