package com.example.pleno.domain.usecase.nutrition

import com.example.pleno.domain.model.InsightType
import com.example.pleno.domain.model.NutritionInsight
import com.example.pleno.domain.model.NutritionPeriodStats
import javax.inject.Inject
import kotlin.math.abs

/**
 * Use case para generar insights automáticos basados en estadísticas de nutrición
 * Usa metas dinámicas desde InBody cuando están disponibles
 */
class GenerateNutritionInsightsUseCase @Inject constructor() {

    operator fun invoke(stats: NutritionPeriodStats?): List<NutritionInsight> {
        if (stats == null || stats.dailyData.isEmpty()) {
            return listOf(
                NutritionInsight(
                    title = "Sin datos",
                    description = "Registra tus comidas para ver estadísticas e insights.",
                    type = InsightType.NEUTRAL
                )
            )
        }

        val insights = mutableListOf<NutritionInsight>()
        val goals = stats.dynamicGoals
        val balance = stats.caloricBalance

        // Insight de fuente de metas
        if (goals.isFromInBody) {
            insights.add(
                NutritionInsight(
                    title = "Metas personalizadas",
                    description = "Meta calculada desde InBody: ${goals.calorieTarget} kcal (BMR ${goals.bmr} × 1.55 + 500)",
                    type = InsightType.POSITIVE
                )
            )
        }

        // Insight de consistencia
        val consistency = (stats.daysOnTarget.toFloat() / stats.dailyData.size) * 100
        when {
            consistency >= 80 -> insights.add(
                NutritionInsight(
                    title = "Consistencia excelente",
                    description = "${stats.daysOnTarget} de ${stats.dailyData.size} días en meta (${consistency.toInt()}%). ¡Increíble!",
                    type = InsightType.POSITIVE
                )
            )
            consistency >= 60 -> insights.add(
                NutritionInsight(
                    title = "Buena consistencia",
                    description = "${stats.daysOnTarget} de ${stats.dailyData.size} días en meta. Sigue mejorando.",
                    type = InsightType.NEUTRAL
                )
            )
            else -> insights.add(
                NutritionInsight(
                    title = "Baja consistencia",
                    description = "Solo ${stats.daysOnTarget} de ${stats.dailyData.size} días en meta. Intenta ser más consistente.",
                    type = InsightType.WARNING
                )
            )
        }

        // Insight de balance calórico acumulado
        val absBalance = abs(balance.accumulatedBalance)
        val weightChange = balance.estimatedWeightChangeKg
        val weightChangeAbs = abs(weightChange)
        
        if (balance.daysInPeriod >= 7) {  // Solo mostrar si hay suficientes días
            when {
                balance.isInSurplus && weightChange > 0.2 -> insights.add(
                    NutritionInsight(
                        title = "Superávit acumulado",
                        description = "+${absBalance} kcal en ${balance.daysInPeriod} días ≈ +${String.format("%.1f", weightChangeAbs)} kg teóricos. ¡Ideal para volumen!",
                        type = InsightType.POSITIVE
                    )
                )
                !balance.isInSurplus && weightChange < -0.2 -> insights.add(
                    NutritionInsight(
                        title = "Déficit acumulado",
                        description = "-${absBalance} kcal en ${balance.daysInPeriod} días ≈ -${String.format("%.1f", weightChangeAbs)} kg teóricos. Considera aumentar calorías.",
                        type = InsightType.WARNING
                    )
                )
                else -> insights.add(
                    NutritionInsight(
                        title = "Balance estable",
                        description = "Tu consumo se mantiene cerca de la meta. Promedio: ${balance.averageDailyBalance.let { if (it >= 0) "+$it" else "$it" }} kcal/día",
                        type = InsightType.NEUTRAL
                    )
                )
            }
        }

        // Insight de promedio calórico vs meta dinámica
        val avgDiff = stats.averageCalories - goals.calorieTarget
        when {
            avgDiff > 300 -> insights.add(
                NutritionInsight(
                    title = "Superávit alto",
                    description = "Promedio de ${stats.averageCalories} kcal/día (+${avgDiff} sobre meta de ${goals.calorieTarget}).",
                    type = InsightType.NEUTRAL
                )
            )
            avgDiff < -300 -> insights.add(
                NutritionInsight(
                    title = "Déficit calórico",
                    description = "Promedio de ${stats.averageCalories} kcal/día (${avgDiff} bajo meta de ${goals.calorieTarget}). Aumenta tu consumo.",
                    type = InsightType.WARNING
                )
            )
            else -> insights.add(
                NutritionInsight(
                    title = "Promedio en rango",
                    description = "Tu promedio de ${stats.averageCalories} kcal/día está cerca de tu meta de ${goals.calorieTarget}.",
                    type = InsightType.POSITIVE
                )
            )
        }

        // Insight de proteína vs meta dinámica
        val proteinTarget = goals.proteinTarget.toDouble()
        if (stats.averageProtein < proteinTarget * 0.8) {
            insights.add(
                NutritionInsight(
                    title = "Proteína baja",
                    description = "Promedio de ${stats.averageProtein.toInt()}g/día. Meta: ${goals.proteinTarget}g.",
                    type = InsightType.WARNING
                )
            )
        } else if (stats.averageProtein >= proteinTarget) {
            insights.add(
                NutritionInsight(
                    title = "Proteína óptima",
                    description = "Promedio de ${stats.averageProtein.toInt()}g/día. ¡Excelente para hipertrofia!",
                    type = InsightType.POSITIVE
                )
            )
        }

        // Insight de distribución de macros
        val distribution = stats.macroDistribution
        if (distribution.proteinPercent > 35) {
            insights.add(
                NutritionInsight(
                    title = "Alta distribución proteica",
                    description = "${distribution.proteinPercent.toInt()}% de calorías de proteína. Muy bueno para hipertrofia.",
                    type = InsightType.POSITIVE
                )
            )
        }

        // Insight de variabilidad
        stats.highestDay?.let { high ->
            stats.lowestDay?.let { low ->
                val difference = high.totalCalories - low.totalCalories
                if (difference > 1500) {
                    insights.add(
                        NutritionInsight(
                            title = "Alta variabilidad",
                            description = "Diferencia de ${difference} kcal entre tu día más alto y más bajo. Busca más consistencia.",
                            type = InsightType.WARNING
                        )
                    )
                }
            }
        }

        return insights
    }
}

