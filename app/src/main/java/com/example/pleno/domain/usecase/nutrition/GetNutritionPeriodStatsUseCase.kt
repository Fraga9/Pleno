package com.example.pleno.domain.usecase.nutrition

import com.example.pleno.domain.model.CaloricBalanceStats
import com.example.pleno.domain.model.DynamicNutritionGoals
import com.example.pleno.domain.model.MacroDistribution
import com.example.pleno.domain.model.NutritionPeriodStats
import com.example.pleno.domain.repository.MealRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Use case para obtener estadísticas de nutrición de un período
 * Calcula promedios, días en meta, distribución de macros, balance calórico acumulado
 * Usa metas dinámicas desde InBody cuando están disponibles
 */
class GetNutritionPeriodStatsUseCase @Inject constructor(
    private val mealRepository: MealRepository,
    private val calculateDynamicGoalsUseCase: CalculateDynamicGoalsUseCase
) {
    companion object {
        private const val KCAL_PER_KG = 7700.0  // ~7700 kcal = 1 kg de peso
        private const val TARGET_TOLERANCE = 200  // ±200 kcal para "en meta"
    }

    /**
     * @param days Número de días del período (7, 30, 90, Int.MAX_VALUE para "Todo")
     */
    operator fun invoke(days: Int): Flow<NutritionPeriodStats> {
        val endDate = LocalDate.now().toString()
        val startDate = if (days == Int.MAX_VALUE) {
            "2000-01-01" // Fecha muy antigua para "Todo"
        } else {
            LocalDate.now().minusDays(days.toLong() - 1).toString()
        }

        return combine(
            mealRepository.getDailyNutritionSummary(startDate, endDate),
            calculateDynamicGoalsUseCase()
        ) { dailyData, goals ->
            if (dailyData.isEmpty()) {
                return@combine createEmptyStats(goals)
            }

            // Calcular promedios
            val avgCalories = dailyData.map { it.totalCalories }.average().toInt()
            val avgProtein = dailyData.map { it.totalProtein }.average()

            // Días en meta vs fuera (usando meta dinámica)
            val calorieTarget = goals.calorieTarget
            val onTarget = dailyData.count {
                it.totalCalories in (calorieTarget - TARGET_TOLERANCE)..(calorieTarget + TARGET_TOLERANCE)
            }
            val offTarget = dailyData.size - onTarget

            // Día más alto y más bajo
            val highest = dailyData.maxByOrNull { it.totalCalories }
            val lowest = dailyData.minByOrNull { it.totalCalories }

            // Distribución de macros
            val macroDistribution = calculateMacroDistribution(dailyData)

            // Balance calórico acumulado
            val caloricBalance = calculateCaloricBalance(dailyData, goals)

            NutritionPeriodStats(
                dailyData = dailyData,
                averageCalories = avgCalories,
                averageProtein = avgProtein,
                daysOnTarget = onTarget,
                daysOffTarget = offTarget,
                highestDay = highest,
                lowestDay = lowest,
                macroDistribution = macroDistribution,
                dynamicGoals = goals,
                caloricBalance = caloricBalance
            )
        }
    }

    private fun createEmptyStats(goals: DynamicNutritionGoals): NutritionPeriodStats {
        return NutritionPeriodStats(
            dailyData = emptyList(),
            averageCalories = 0,
            averageProtein = 0.0,
            daysOnTarget = 0,
            daysOffTarget = 0,
            highestDay = null,
            lowestDay = null,
            macroDistribution = MacroDistribution(0.0, 0.0, 0.0),
            dynamicGoals = goals,
            caloricBalance = CaloricBalanceStats(
                totalConsumed = 0,
                totalTarget = 0,
                totalMaintenance = 0,
                accumulatedBalance = 0,
                estimatedWeightChangeKg = 0.0,
                averageDailyBalance = 0,
                daysInPeriod = 0
            )
        )
    }

    private fun calculateMacroDistribution(dailyData: List<com.example.pleno.domain.model.DailyNutritionSummary>): MacroDistribution {
        val totalProteinCals = dailyData.sumOf { it.totalProtein * 4 }
        val totalCarbsCals = dailyData.sumOf { it.totalCarbs * 4 }
        val totalFatCals = dailyData.sumOf { it.totalFat * 9 }
        val totalCals = totalProteinCals + totalCarbsCals + totalFatCals

        return if (totalCals > 0) {
            MacroDistribution(
                proteinPercent = (totalProteinCals / totalCals) * 100,
                carbsPercent = (totalCarbsCals / totalCals) * 100,
                fatPercent = (totalFatCals / totalCals) * 100
            )
        } else {
            MacroDistribution(0.0, 0.0, 0.0)
        }
    }

    private fun calculateCaloricBalance(
        dailyData: List<com.example.pleno.domain.model.DailyNutritionSummary>,
        goals: DynamicNutritionGoals
    ): CaloricBalanceStats {
        val daysCount = dailyData.size
        val totalConsumed = dailyData.sumOf { it.totalCalories }
        
        // Meta total (objetivo del usuario, ej. bulking)
        val totalTarget = goals.calorieTarget * daysCount

        // Mantenimiento total (TDEE real)
        val totalMaintenance = goals.maintenanceCalories * daysCount
        
        // Balance acumulado respecto al MANTENIMIENTO (+ superávit real, - déficit real)
        val accumulatedBalance = totalConsumed - totalMaintenance
        
        // Estimación de cambio de peso: ~7700 kcal = 1 kg (siempre respecto al mantenimiento)
        val estimatedWeightChange = accumulatedBalance / KCAL_PER_KG
        
        // Promedio diario respecto al mantenimiento
        val avgDailyBalance = if (daysCount > 0) accumulatedBalance / daysCount else 0

        return CaloricBalanceStats(
            totalConsumed = totalConsumed,
            totalTarget = totalTarget,
            totalMaintenance = totalMaintenance,
            accumulatedBalance = accumulatedBalance,
            estimatedWeightChangeKg = (estimatedWeightChange * 100).roundToInt() / 100.0, // 2 decimales
            averageDailyBalance = avgDailyBalance,
            daysInPeriod = daysCount
        )
    }
}

