package com.example.pleno.domain.repository

import com.example.pleno.domain.model.FrequentMeal
import com.example.pleno.domain.model.MealLog
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio de Nutrición
 * Define las operaciones para comidas frecuentes y logs de comidas
 */
interface MealRepository {

    // ========== Frequent Meals (Catálogo) ==========

    /**
     * Obtiene todas las comidas frecuentes
     * Ordenadas por favoritas primero
     */
    fun getAllFrequentMeals(): Flow<List<FrequentMeal>>

    /**
     * Obtiene una comida frecuente por ID
     */
    suspend fun getFrequentMealById(id: Long): FrequentMeal?

    /**
     * Guarda una nueva comida frecuente
     */
    suspend fun saveFrequentMeal(meal: FrequentMeal): Long

    /**
     * Actualiza una comida frecuente
     */
    suspend fun updateFrequentMeal(meal: FrequentMeal)

    /**
     * Elimina una comida frecuente
     */
    suspend fun deleteFrequentMeal(meal: FrequentMeal)

    /**
     * Marca/desmarca como favorita
     */
    suspend fun toggleFavorite(id: Long, isFavorite: Boolean)

    // ========== Meal Logs ==========

    /**
     * Obtiene los logs de comidas de un día
     */
    fun getMealLogsForDate(date: String): Flow<List<MealLog>>

    /**
     * Registra una comida consumida
     * Puede estar vinculada a una comida frecuente o ser "extra"
     */
    suspend fun logMeal(mealLog: MealLog)

    /**
     * Registra una comida frecuente rápidamente (one-tap)
     */
    suspend fun logFrequentMeal(frequentMealId: Long, date: String)

    /**
     * Registra una comida "extra" (no vinculada a preset)
     */
    suspend fun logExtraMeal(
        date: String,
        name: String,
        calories: Int,
        protein: Double,
        carbs: Double,
        fat: Double,
        notes: String? = null
    )

    /**
     * Elimina un log de comida
     */
    suspend fun deleteMealLog(id: Long)

    // ========== Nutrition Totals ==========

    /**
     * Obtiene los totales de nutrición del día
     * Retorna (calories, protein, carbs, fat)
     */
    fun getDailyNutrition(date: String): Flow<DailyNutrition>

    /**
     * Obtiene resumen diario de nutrición para un rango de fechas
     * Para estadísticas y gráficas de múltiples días
     */
    fun getDailyNutritionSummary(
        startDate: String,
        endDate: String
    ): Flow<List<com.example.pleno.domain.model.DailyNutritionSummary>>
}

/**
 * Resultado de totales de nutrición diaria
 */
data class DailyNutrition(
    val totalCalories: Int,
    val totalProtein: Double,
    val totalCarbs: Double,
    val totalFat: Double
)
