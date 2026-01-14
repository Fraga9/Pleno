package com.example.pleno.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.pleno.data.local.entity.FrequentMealEntity
import com.example.pleno.data.local.entity.MealLogEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO para Nutrición
 * Maneja comidas frecuentes (catálogo) y logs de comidas consumidas
 */
@Dao
interface MealDao {

    // ========== Frequent Meals (Catálogo) ==========

    /**
     * Obtener todas las comidas frecuentes
     * Ordenadas por favoritas primero, luego alfabéticamente
     */
    @Query("SELECT * FROM frequent_meals ORDER BY isFavorite DESC, name ASC")
    fun getAllFrequentMeals(): Flow<List<FrequentMealEntity>>

    /**
     * Obtener comida frecuente por ID
     */
    @Query("SELECT * FROM frequent_meals WHERE id = :id")
    suspend fun getFrequentMealById(id: Long): FrequentMealEntity?

    /**
     * Insertar comida frecuente
     */
    @Insert
    suspend fun insertFrequentMeal(meal: FrequentMealEntity): Long

    /**
     * Actualizar comida frecuente
     */
    @Update
    suspend fun updateFrequentMeal(meal: FrequentMealEntity)

    /**
     * Eliminar comida frecuente
     */
    @Delete
    suspend fun deleteFrequentMeal(meal: FrequentMealEntity)

    /**
     * Marcar/desmarcar como favorita
     */
    @Query("UPDATE frequent_meals SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: Long, isFavorite: Boolean)

    // ========== Meal Logs ==========

    /**
     * Obtener logs de comidas de un día
     * Ordenados por timestamp descendente (más recientes primero)
     */
    @Query("SELECT * FROM meal_logs WHERE date = :date ORDER BY timestamp DESC")
    fun getMealLogsForDate(date: String): Flow<List<MealLogEntity>>

    /**
     * Insertar log de comida
     */
    @Insert
    suspend fun insertMealLog(log: MealLogEntity)

    /**
     * Eliminar log de comida
     */
    @Query("DELETE FROM meal_logs WHERE id = :id")
    suspend fun deleteMealLog(id: Long)

    /**
     * Obtener totales de macros para un día
     * Para mostrar en el dashboard
     */
    @Query("""
        SELECT
            COALESCE(SUM(calories), 0) as totalCalories,
            COALESCE(SUM(proteinGrams), 0) as totalProtein,
            COALESCE(SUM(carbsGrams), 0) as totalCarbs,
            COALESCE(SUM(fatGrams), 0) as totalFat
        FROM meal_logs
        WHERE date = :date
    """)
    fun getDailyNutrition(date: String): Flow<DailyNutritionResult>

    /**
     * Obtener resumen diario de nutrición para un rango de fechas
     * Agrupa por fecha y suma macros para estadísticas
     */
    @Query("""
        SELECT date,
               SUM(calories) as totalCalories,
               SUM(proteinGrams) as totalProtein,
               SUM(carbsGrams) as totalCarbs,
               SUM(fatGrams) as totalFat
        FROM meal_logs
        WHERE date BETWEEN :startDate AND :endDate
        GROUP BY date
        ORDER BY date DESC
    """)
    fun getDailyNutritionSummary(
        startDate: String,
        endDate: String
    ): Flow<List<DailyNutritionSummaryEntity>>
}

/**
 * Resultado de la query getDailyNutrition
 * Room mapea automáticamente los nombres de columnas a propiedades
 */
data class DailyNutritionResult(
    val totalCalories: Int,
    val totalProtein: Double,
    val totalCarbs: Double,
    val totalFat: Double
)

/**
 * Resultado de la query getDailyNutritionSummary
 * Incluye la fecha para poder agrupar y graficar
 */
data class DailyNutritionSummaryEntity(
    val date: String,
    val totalCalories: Int,
    val totalProtein: Double,
    val totalCarbs: Double,
    val totalFat: Double
)
