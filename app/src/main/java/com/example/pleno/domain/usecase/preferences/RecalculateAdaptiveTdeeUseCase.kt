package com.example.pleno.domain.usecase.preferences

import com.example.pleno.domain.model.AdaptiveTdeeResult
import com.example.pleno.domain.repository.UserPreferencesRepository
import com.example.pleno.domain.usecase.nutrition.CalculateAdaptiveTdeeUseCase
import javax.inject.Inject

/**
 * Use case para recalcular el TDEE Adaptativo y actualizar las preferencias
 *
 * Workflow:
 * 1. Calcula el TDEE adaptativo desde datos reales (CalculateAdaptiveTdeeUseCase)
 * 2. Si el resultado es confiable, actualiza UserPreferences
 * 3. Recalcula la meta de calorías (TDEE + superávit)
 *
 * Se debe llamar:
 * - Manualmente por el usuario (botón "Recalcular TDEE")
 * - Automáticamente cada N días (típicamente cada semana)
 * - Después de agregar un registro InBody nuevo
 */
class RecalculateAdaptiveTdeeUseCase @Inject constructor(
    private val calculateAdaptiveTdeeUseCase: CalculateAdaptiveTdeeUseCase,
    private val userPreferencesRepository: UserPreferencesRepository
) {
    /**
     * Recalcula el TDEE adaptativo y actualiza las preferencias
     *
     * @param windowDays Ventana de días a analizar (default: usa el configurado en preferencias)
     * @return AdaptiveTdeeResult si se calculó exitosamente, null si no hay datos suficientes
     */
    suspend operator fun invoke(windowDays: Int? = null): AdaptiveTdeeResult? {
        // Obtener preferencias actuales para usar la ventana configurada
        val currentPreferences = userPreferencesRepository.getUserPreferencesOnce()
        val actualWindowDays = windowDays ?: currentPreferences?.tdeeWindowDays ?: 21

        // Calcular TDEE adaptativo
        val result = calculateAdaptiveTdeeUseCase(actualWindowDays) ?: return null

        // Si el resultado no es confiable, no actualizar
        if (!result.isReliable) {
            return result
        }

        // Actualizar TDEE en preferencias
        userPreferencesRepository.updateAdaptiveTdee(
            tdee = result.tdee,
            calculatedAt = result.calculatedAt,
            isAdaptive = true,
            errorMargin = result.errorMargin
        )

        // Recalcular meta de calorías basándose en el nuevo TDEE
        if (currentPreferences != null) {
            val newCalorieGoal = result.tdee + currentPreferences.bulkingSurplus
            userPreferencesRepository.updateNutritionGoals(
                calorieGoal = newCalorieGoal,
                proteinGoal = currentPreferences.proteinGoal
            )
        }

        return result
    }

    /**
     * Verifica si es necesario recalcular el TDEE
     * @param daysInterval Intervalo en días para recalcular (default: 7 días)
     * @return true si es necesario recalcular
     */
    suspend fun needsRecalculation(daysInterval: Int = 7): Boolean {
        val preferences = userPreferencesRepository.getUserPreferencesOnce() ?: return true
        return preferences.needsTdeeRecalculation(daysInterval)
    }
}
