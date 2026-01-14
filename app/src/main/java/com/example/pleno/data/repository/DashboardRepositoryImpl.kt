package com.example.pleno.data.repository

import com.example.pleno.data.local.dao.DashboardDao
import com.example.pleno.data.local.dao.MealDao
import com.example.pleno.data.local.dao.UserPreferencesDao
import com.example.pleno.data.local.entity.DailyCheckEntity
import com.example.pleno.data.local.entity.WaterLogEntity
import com.example.pleno.data.mapper.toDomain
import com.example.pleno.data.mapper.toEntity
import com.example.pleno.domain.model.DailyCheck
import com.example.pleno.domain.model.DailyProgress
import com.example.pleno.domain.model.WaterLog
import com.example.pleno.domain.repository.DashboardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implementación del repositorio del Dashboard
 * ⭐ Ahora integrado con UserPreferences para metas dinámicas
 */
class DashboardRepositoryImpl @Inject constructor(
    private val dashboardDao: DashboardDao,
    private val mealDao: MealDao,  // Necesario para getDailyProgress
    private val userPreferencesDao: UserPreferencesDao  // ⭐ Para metas dinámicas
) : DashboardRepository {

    // ========== Daily Checks ==========

    override fun getDailyCheck(date: String): Flow<DailyCheck?> {
        return dashboardDao.getDailyCheck(date).map { it?.toDomain() }
    }

    override suspend fun updateDailyCheck(check: DailyCheck) {
        dashboardDao.upsertDailyCheck(check.toEntity())
    }

    override suspend fun updateCreatine(date: String, taken: Boolean) {
        // Obtener valor actual de sleep para mantenerlo
        val existingSleepCompleted = dashboardDao.getDailyCheckOnce(date)?.sleepCompleted ?: false
        val check = DailyCheckEntity(
            date = date,
            creatineTaken = taken,
            sleepCompleted = existingSleepCompleted,
            lastUpdated = System.currentTimeMillis()
        )
        dashboardDao.upsertDailyCheck(check)
    }

    override suspend fun updateSleep(date: String, completed: Boolean) {
        // Obtener valor actual de creatine para mantenerlo
        val existingCreatineTaken = dashboardDao.getDailyCheckOnce(date)?.creatineTaken ?: false
        val check = DailyCheckEntity(
            date = date,
            creatineTaken = existingCreatineTaken,
            sleepCompleted = completed,
            lastUpdated = System.currentTimeMillis()
        )
        dashboardDao.upsertDailyCheck(check)
    }

    // ========== Water Tracking ==========

    override fun getTotalWater(date: String): Flow<Int> {
        return dashboardDao.getTotalWaterForDate(date)
    }

    override suspend fun addWater(date: String, amountMl: Int) {
        val waterLog = WaterLogEntity(
            date = date,
            amountMl = amountMl,
            timestamp = System.currentTimeMillis()
        )
        dashboardDao.insertWaterLog(waterLog)
    }

    override suspend fun removeLastWater(date: String) {
        dashboardDao.deleteLastWaterLog(date)
    }

    override fun getWaterLogs(date: String): Flow<List<WaterLog>> {
        return dashboardDao.getWaterLogsForDate(date).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    // ========== Daily Progress ==========

    override fun getDailyProgress(date: String): Flow<DailyProgress> {
        return combine(
            getDailyCheck(date),
            getTotalWater(date),
            mealDao.getDailyNutrition(date),
            userPreferencesDao.getUserPreferences().map { it?.toDomain() }
        ) { dailyCheck, waterMl, nutrition, preferences ->
            // Usar valores de preferencias o defaults si no existen (first-time setup)
            val calorieGoal = preferences?.calorieGoal ?: 2800
            val proteinGoal = preferences?.proteinGoal ?: 140

            DailyProgress(
                date = date,
                caloriesConsumed = nutrition.totalCalories,
                caloriesGoal = calorieGoal,  // ⭐ Ahora dinámico desde UserPreferences
                proteinGrams = nutrition.totalProtein,
                proteinGoal = proteinGoal.toDouble(),  // ⭐ Ahora dinámico desde UserPreferences
                carbsGrams = nutrition.totalCarbs,
                fatGrams = nutrition.totalFat,
                waterMl = waterMl,
                waterGoal = 3000,  // TODO: Hacer configurable (future feature)
                creatineChecked = dailyCheck?.creatineTaken ?: false,
                sleepChecked = dailyCheck?.sleepCompleted ?: false
            )
        }
    }
}
