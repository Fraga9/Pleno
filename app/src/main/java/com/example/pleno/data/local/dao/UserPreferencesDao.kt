package com.example.pleno.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.pleno.data.local.entity.UserPreferencesEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO para User Preferences (Singleton)
 *
 * Maneja preferencias globales del usuario:
 * - TDEE Adaptativo
 * - Metas nutricionales
 * - Configuración de cálculo
 */
@Dao
interface UserPreferencesDao {

    /**
     * Obtener preferencias del usuario (Singleton)
     * Siempre retorna el registro con id = 1
     */
    @Query("SELECT * FROM user_preferences WHERE id = 1 LIMIT 1")
    fun getUserPreferences(): Flow<UserPreferencesEntity?>

    /**
     * Obtener preferencias como suspend (sin Flow)
     * Útil para UseCases que necesitan leer una vez
     */
    @Query("SELECT * FROM user_preferences WHERE id = 1 LIMIT 1")
    suspend fun getUserPreferencesOnce(): UserPreferencesEntity?

    /**
     * Insertar o actualizar preferencias (Singleton)
     * Usa Upsert para manejar first-time setup
     */
    @Upsert
    suspend fun upsertUserPreferences(preferences: UserPreferencesEntity)

    // ========== Actualizaciones Específicas ==========

    /**
     * Actualizar TDEE adaptativo
     * Se llama cuando CalculateAdaptiveTdeeUseCase recalcula el TDEE
     */
    @Query("""
        UPDATE user_preferences
        SET currentTdee = :tdee,
            tdeeCalculatedAt = :calculatedAt,
            isAdaptiveTdee = :isAdaptive,
            tdeeErrorMargin = :errorMargin,
            updatedAt = :updatedAt
        WHERE id = 1
    """)
    suspend fun updateAdaptiveTdee(
        tdee: Int,
        calculatedAt: Long,
        isAdaptive: Boolean,
        errorMargin: Int?,
        updatedAt: Long = System.currentTimeMillis()
    )

    /**
     * Actualizar metas nutricionales
     * Se llama cuando el usuario cambia sus metas o el sistema las recalcula
     */
    @Query("""
        UPDATE user_preferences
        SET calorieGoal = :calorieGoal,
            proteinGoal = :proteinGoal,
            updatedAt = :updatedAt
        WHERE id = 1
    """)
    suspend fun updateNutritionGoals(
        calorieGoal: Int,
        proteinGoal: Int,
        updatedAt: Long = System.currentTimeMillis()
    )

    /**
     * Actualizar configuración de cálculo
     * Se llama cuando el usuario modifica factor de actividad, superávit, etc.
     */
    @Query("""
        UPDATE user_preferences
        SET activityFactor = :activityFactor,
            bulkingSurplus = :bulkingSurplus,
            proteinPerKg = :proteinPerKg,
            tdeeWindowDays = :tdeeWindowDays,
            updatedAt = :updatedAt
        WHERE id = 1
    """)
    suspend fun updateCalculationSettings(
        activityFactor: Double,
        bulkingSurplus: Int,
        proteinPerKg: Double,
        tdeeWindowDays: Int,
        updatedAt: Long = System.currentTimeMillis()
    )

    /**
     * Verificar si existen preferencias
     * Útil para detectar first-time setup
     */
    @Query("SELECT COUNT(*) FROM user_preferences WHERE id = 1")
    suspend fun preferencesExist(): Boolean
}
