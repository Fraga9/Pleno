package com.example.pleno.domain.usecase.preferences

import com.example.pleno.domain.repository.MetricsRepository
import com.example.pleno.domain.repository.UserPreferencesRepository
import com.example.pleno.domain.model.UserPreferences
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Use case para inicializar las preferencias del usuario (First-time setup)
 *
 * Intenta calcular valores iniciales inteligentes desde:
 * 1. Último registro InBody (si existe) → BMR × Activity Factor
 * 2. Valores por defecto optimizados para ectomorfo en bulking
 *
 * Se llama automáticamente la primera vez que el usuario abre la app
 */
class InitializeUserPreferencesUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val metricsRepository: MetricsRepository
) {
    companion object {
        private const val DEFAULT_ACTIVITY_FACTOR = 1.55  // Actividad moderada
        private const val DEFAULT_BULKING_SURPLUS = 500   // Superávit bulking
        private const val DEFAULT_PROTEIN_PER_KG = 2.5    // g/kg para ectomorfo
        private const val DEFAULT_TDEE_WINDOW_DAYS = 21   // 3 semanas
    }

    /**
     * Inicializa las preferencias si no existen
     * También corrige valores si detecta defaults incorrectos (post-migración)
     *
     * @return true si se inicializaron o corrigieron, false si ya existían y eran correctas
     */
    suspend operator fun invoke(): Boolean {
        val existingPreferences = userPreferencesRepository.getUserPreferencesOnce()

        // Caso 1: No existen preferencias → Inicializar
        if (existingPreferences == null) {
            return initializeFromInBody()
        }

        // Caso 2: Existen preferencias pero son defaults genéricos (3300 kcal) y hay InBody
        // Esto puede pasar si la migración se ejecutó antes de esta corrección
        val latestInBody = metricsRepository.getLatestInBodyLog().first()
        if (latestInBody != null && shouldRecalculateFromInBody(existingPreferences, latestInBody)) {
            // Recalcular desde InBody real
            return initializeFromInBody()
        }

        // Caso 3: Preferencias ya existen y son correctas
        return false
    }

    /**
     * Determina si se debe recalcular desde InBody
     * True si las preferencias actuales parecen ser defaults genéricos
     */
    private fun shouldRecalculateFromInBody(
        preferences: UserPreferences,
        inBody: com.example.pleno.domain.model.InBodyLog
    ): Boolean {
        // Si el TDEE actual es exactamente 2800 (default) pero el InBody da un BMR diferente
        val expectedTdee = (inBody.basalMetabolicRate * DEFAULT_ACTIVITY_FACTOR).roundToInt()
        val isUsingGenericDefault = preferences.currentTdee == 2800 || preferences.currentTdee == 2300
        val isDifferentFromInBody = kotlin.math.abs(preferences.currentTdee - expectedTdee) > 200

        return isUsingGenericDefault && isDifferentFromInBody
    }

    /**
     * Inicializa o actualiza las preferencias desde InBody o defaults
     */
    private suspend fun initializeFromInBody(): Boolean {
        val latestInBody = metricsRepository.getLatestInBodyLog().first()

        val initialPreferences = if (latestInBody != null) {
            // Calcular desde InBody
            val bmr = latestInBody.basalMetabolicRate
            val weightKg = latestInBody.weightKg
            val tdee = (bmr * DEFAULT_ACTIVITY_FACTOR).roundToInt()
            val calorieGoal = tdee + DEFAULT_BULKING_SURPLUS
            val proteinGoal = (weightKg * DEFAULT_PROTEIN_PER_KG).roundToInt()

            UserPreferences(
                currentTdee = tdee,
                tdeeCalculatedAt = System.currentTimeMillis(),
                isAdaptiveTdee = false,
                tdeeErrorMargin = null,
                calorieGoal = calorieGoal,
                proteinGoal = proteinGoal,
                activityFactor = DEFAULT_ACTIVITY_FACTOR,
                bulkingSurplus = DEFAULT_BULKING_SURPLUS,
                tdeeWindowDays = DEFAULT_TDEE_WINDOW_DAYS,
                proteinPerKg = DEFAULT_PROTEIN_PER_KG,
                updatedAt = System.currentTimeMillis()
            )
        } else {
            // Usar valores por defecto
            UserPreferences.DEFAULT
        }

        userPreferencesRepository.saveUserPreferences(initialPreferences)
        return true
    }
}
