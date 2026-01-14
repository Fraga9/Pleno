package com.example.pleno.domain.usecase.preferences

import com.example.pleno.domain.repository.MetricsRepository
import com.example.pleno.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Use case para sincronizar las preferencias del usuario con el último InBody
 *
 * Útil para:
 * - Corregir valores después de migración (si ya tenía InBody)
 * - Actualizar TDEE/metas después de un nuevo registro de InBody
 * - Botón manual "Recalcular desde InBody"
 *
 * IMPORTANTE: Esto NO usa TDEE Adaptativo, usa el cálculo clásico (BMR × 1.55)
 * Para TDEE Adaptativo, usar RecalculateAdaptiveTdeeUseCase
 */
class SyncUserPreferencesWithInBodyUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val metricsRepository: MetricsRepository
) {
    companion object {
        private const val ACTIVITY_FACTOR = 1.55  // Actividad moderada
        private const val BULKING_SURPLUS = 500   // Superávit bulking
        private const val PROTEIN_PER_KG = 2.5    // g/kg para ectomorfo
    }

    /**
     * Sincroniza las preferencias con el último InBody
     *
     * @return true si se sincronizó correctamente, false si no existe InBody
     */
    suspend operator fun invoke(): Boolean {
        // Obtener último InBody
        val latestInBody = metricsRepository.getLatestInBodyLog().first()
            ?: return false  // No existe InBody

        // Obtener preferencias actuales para preservar configuración
        val currentPreferences = userPreferencesRepository.getUserPreferencesOnce()

        // Calcular desde InBody
        val bmr = latestInBody.basalMetabolicRate
        val weightKg = latestInBody.weightKg

        val tdee = (bmr * ACTIVITY_FACTOR).roundToInt()
        val bulkingSurplus = currentPreferences?.bulkingSurplus ?: BULKING_SURPLUS
        val calorieGoal = tdee + bulkingSurplus
        val proteinPerKg = currentPreferences?.proteinPerKg ?: PROTEIN_PER_KG
        val proteinGoal = (weightKg * proteinPerKg).roundToInt()

        // Actualizar TDEE (marcar como NO adaptativo, porque es cálculo clásico)
        userPreferencesRepository.updateAdaptiveTdee(
            tdee = tdee,
            calculatedAt = System.currentTimeMillis(),
            isAdaptive = false,  // Cálculo clásico, no adaptativo
            errorMargin = null
        )

        // Actualizar metas
        userPreferencesRepository.updateNutritionGoals(
            calorieGoal = calorieGoal,
            proteinGoal = proteinGoal
        )

        return true
    }
}
