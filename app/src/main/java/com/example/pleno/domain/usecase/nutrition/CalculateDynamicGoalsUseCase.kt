package com.example.pleno.domain.usecase.nutrition

import com.example.pleno.domain.model.DynamicNutritionGoals
import com.example.pleno.domain.repository.MetricsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Use case para calcular metas dinámicas de nutrición basadas en InBody
 * 
 * Fórmulas:
 * - Calorías: BMR × 1.55 (actividad moderada) + 500 (superávit bulking)
 * - Proteína: Peso × 2.5g/kg
 * 
 * Si no hay datos de InBody, usa valores por defecto (2800 kcal, 140g proteína)
 */
class CalculateDynamicGoalsUseCase @Inject constructor(
    private val metricsRepository: MetricsRepository
) {
    companion object {
        private const val ACTIVITY_FACTOR = 1.55    // Actividad moderada (gym 3-5 días)
        private const val BULKING_SURPLUS = 500     // Superávit para ganancia muscular
        private const val PROTEIN_PER_KG = 2.5      // Gramos de proteína por kg
    }

    /**
     * Calcula metas dinámicas basadas en el último registro InBody
     * @return Flow con las metas calculadas o valores por defecto
     */
    operator fun invoke(): Flow<DynamicNutritionGoals> {
        return metricsRepository.getLatestInBodyLog().map { inBodyLog ->
            if (inBodyLog == null) {
                DynamicNutritionGoals.DEFAULT
            } else {
                val bmr = inBodyLog.basalMetabolicRate
                val weightKg = inBodyLog.weightKg

                // TDEE = BMR × Factor de actividad
                val maintenanceCalories = (bmr * ACTIVITY_FACTOR).roundToInt()
                
                // Meta = TDEE + Superávit
                val calorieTarget = maintenanceCalories + BULKING_SURPLUS
                
                // Proteína = Peso × 2.5g/kg
                val proteinTarget = (weightKg * PROTEIN_PER_KG).roundToInt()

                DynamicNutritionGoals(
                    calorieTarget = calorieTarget,
                    proteinTarget = proteinTarget,
                    maintenanceCalories = maintenanceCalories,
                    bmr = bmr,
                    isFromInBody = true
                )
            }
        }
    }
}
