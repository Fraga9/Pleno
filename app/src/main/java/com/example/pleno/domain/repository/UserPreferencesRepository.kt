package com.example.pleno.domain.repository

import com.example.pleno.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio de Preferencias del Usuario (Singleton)
 *
 * Define operaciones para:
 * - TDEE Adaptativo
 * - Metas nutricionales globales
 * - Configuración de cálculo
 *
 * IMPORTANTE: Solo existe 1 registro de UserPreferences (id = 1)
 */
interface UserPreferencesRepository {

    /**
     * Obtiene las preferencias del usuario (Flow reactivo)
     * Retorna null si no existen (first-time setup)
     */
    fun getUserPreferences(): Flow<UserPreferences?>

    /**
     * Obtiene las preferencias del usuario (una vez)
     * Útil para UseCases que solo necesitan leer
     */
    suspend fun getUserPreferencesOnce(): UserPreferences?

    /**
     * Guarda o actualiza las preferencias completas
     */
    suspend fun saveUserPreferences(preferences: UserPreferences)

    // ========== Actualizaciones Específicas ==========

    /**
     * Actualiza el TDEE adaptativo
     * Llamado por CalculateAdaptiveTdeeUseCase
     */
    suspend fun updateAdaptiveTdee(
        tdee: Int,
        calculatedAt: Long,
        isAdaptive: Boolean,
        errorMargin: Int?
    )

    /**
     * Actualiza las metas nutricionales
     * Llamado cuando el usuario cambia sus metas
     */
    suspend fun updateNutritionGoals(
        calorieGoal: Int,
        proteinGoal: Int
    )

    /**
     * Actualiza la configuración de cálculo
     * Llamado cuando el usuario modifica factor de actividad, superávit, etc.
     */
    suspend fun updateCalculationSettings(
        activityFactor: Double,
        bulkingSurplus: Int,
        proteinPerKg: Double,
        tdeeWindowDays: Int
    )

    /**
     * Verifica si existen preferencias
     * Para detectar first-time setup
     */
    suspend fun preferencesExist(): Boolean

    /**
     * Inicializa las preferencias con valores por defecto
     * Se llama en first-time setup
     */
    suspend fun initializeDefaultPreferences()
}
