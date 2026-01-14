package com.example.pleno.data.repository

import com.example.pleno.data.local.dao.UserPreferencesDao
import com.example.pleno.data.mapper.toDomain
import com.example.pleno.data.mapper.toEntity
import com.example.pleno.domain.model.UserPreferences
import com.example.pleno.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implementación del repositorio de preferencias del usuario
 * Maneja la persistencia de TDEE adaptativo y metas nutricionales
 */
class UserPreferencesRepositoryImpl @Inject constructor(
    private val userPreferencesDao: UserPreferencesDao
) : UserPreferencesRepository {

    override fun getUserPreferences(): Flow<UserPreferences?> {
        return userPreferencesDao.getUserPreferences().map { it?.toDomain() }
    }

    override suspend fun getUserPreferencesOnce(): UserPreferences? {
        return userPreferencesDao.getUserPreferencesOnce()?.toDomain()
    }

    override suspend fun saveUserPreferences(preferences: UserPreferences) {
        userPreferencesDao.upsertUserPreferences(preferences.toEntity())
    }

    override suspend fun updateAdaptiveTdee(
        tdee: Int,
        calculatedAt: Long,
        isAdaptive: Boolean,
        errorMargin: Int?
    ) {
        userPreferencesDao.updateAdaptiveTdee(
            tdee = tdee,
            calculatedAt = calculatedAt,
            isAdaptive = isAdaptive,
            errorMargin = errorMargin,
            updatedAt = System.currentTimeMillis()
        )
    }

    override suspend fun updateNutritionGoals(
        calorieGoal: Int,
        proteinGoal: Int
    ) {
        userPreferencesDao.updateNutritionGoals(
            calorieGoal = calorieGoal,
            proteinGoal = proteinGoal,
            updatedAt = System.currentTimeMillis()
        )
    }

    override suspend fun updateCalculationSettings(
        activityFactor: Double,
        bulkingSurplus: Int,
        proteinPerKg: Double,
        tdeeWindowDays: Int
    ) {
        userPreferencesDao.updateCalculationSettings(
            activityFactor = activityFactor,
            bulkingSurplus = bulkingSurplus,
            proteinPerKg = proteinPerKg,
            tdeeWindowDays = tdeeWindowDays,
            updatedAt = System.currentTimeMillis()
        )
    }

    override suspend fun preferencesExist(): Boolean {
        return userPreferencesDao.preferencesExist()
    }

    override suspend fun initializeDefaultPreferences() {
        // Solo inicializar si no existen
        if (!preferencesExist()) {
            saveUserPreferences(UserPreferences.DEFAULT)
        }
    }
}
