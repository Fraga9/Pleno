package com.example.pleno.data.repository

import com.example.pleno.data.local.dao.MealDao
import com.example.pleno.data.local.entity.MealLogEntity
import com.example.pleno.data.mapper.toDomain
import com.example.pleno.data.mapper.toEntity
import com.example.pleno.domain.model.DailyNutritionSummary
import com.example.pleno.domain.model.FrequentMeal
import com.example.pleno.domain.model.MealLog
import com.example.pleno.domain.repository.DailyNutrition
import com.example.pleno.domain.repository.MealRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implementación del repositorio de Nutrición
 */
class MealRepositoryImpl @Inject constructor(
    private val mealDao: MealDao
) : MealRepository {

    // ========== Frequent Meals (Catálogo) ==========

    override fun getAllFrequentMeals(): Flow<List<FrequentMeal>> {
        return mealDao.getAllFrequentMeals().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getFrequentMealById(id: Long): FrequentMeal? {
        return mealDao.getFrequentMealById(id)?.toDomain()
    }

    override suspend fun saveFrequentMeal(meal: FrequentMeal): Long {
        return mealDao.insertFrequentMeal(meal.toEntity())
    }

    override suspend fun updateFrequentMeal(meal: FrequentMeal) {
        mealDao.updateFrequentMeal(meal.toEntity())
    }

    override suspend fun deleteFrequentMeal(meal: FrequentMeal) {
        mealDao.deleteFrequentMeal(meal.toEntity())
    }

    override suspend fun toggleFavorite(id: Long, isFavorite: Boolean) {
        mealDao.toggleFavorite(id, isFavorite)
    }

    // ========== Meal Logs ==========

    override fun getMealLogsForDate(date: String): Flow<List<MealLog>> {
        return mealDao.getMealLogsForDate(date).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun logMeal(mealLog: MealLog) {
        mealDao.insertMealLog(mealLog.toEntity())
    }

    override suspend fun logFrequentMeal(frequentMealId: Long, date: String) {
        // Obtener la comida frecuente
        val frequentMeal = mealDao.getFrequentMealById(frequentMealId)
            ?: throw IllegalArgumentException("FrequentMeal with id $frequentMealId not found")

        // Crear el log vinculado a la comida frecuente
        val mealLog = MealLogEntity(
            frequentMealId = frequentMealId,
            date = date,
            mealName = frequentMeal.name,
            calories = frequentMeal.calories,
            proteinGrams = frequentMeal.proteinGrams,
            carbsGrams = frequentMeal.carbsGrams,
            fatGrams = frequentMeal.fatGrams,
            servingMultiplier = 1.0,  // Default: porción completa
            servingSize = frequentMeal.servingSize,
            servingUnit = frequentMeal.servingUnit,
            source = "frequent",
            aiConfidence = null,
            timestamp = System.currentTimeMillis()
        )

        mealDao.insertMealLog(mealLog)
    }

    override suspend fun logExtraMeal(
        date: String,
        name: String,
        calories: Int,
        protein: Double,
        carbs: Double,
        fat: Double,
        notes: String?
    ) {
        // Crear log "extra" sin vinculación a comida frecuente (frequentMealId = null)
        val mealLog = MealLogEntity(
            frequentMealId = null,  // Extra meal
            date = date,
            mealName = name,
            calories = calories,
            proteinGrams = protein,
            carbsGrams = carbs,
            fatGrams = fat,
            servingMultiplier = 1.0,  // Default
            servingSize = null,
            servingUnit = null,
            source = "manual",
            aiConfidence = null,
            notes = notes,
            timestamp = System.currentTimeMillis()
        )

        mealDao.insertMealLog(mealLog)
    }

    override suspend fun deleteMealLog(id: Long) {
        mealDao.deleteMealLog(id)
    }

    // ========== Nutrition Totals ==========

    override fun getDailyNutrition(date: String): Flow<DailyNutrition> {
        return mealDao.getDailyNutrition(date).map { result ->
            DailyNutrition(
                totalCalories = result.totalCalories,
                totalProtein = result.totalProtein,
                totalCarbs = result.totalCarbs,
                totalFat = result.totalFat
            )
        }
    }

    override fun getDailyNutritionSummary(
        startDate: String,
        endDate: String
    ): Flow<List<DailyNutritionSummary>> {
        return mealDao.getDailyNutritionSummary(startDate, endDate).map { entities ->
            entities.toDomain()  // Usa el mapper de NutritionStatsMappers.kt
        }
    }
}
