package com.example.pleno.domain.usecase.metrics

import com.example.pleno.domain.model.InBodyComparison
import com.example.pleno.domain.model.InBodyInsight
import com.example.pleno.domain.model.InsightType
import javax.inject.Inject
import kotlin.math.abs

/**
 * Use case para generar insights automáticos basados en comparación InBody
 * Analiza cambios y genera mensajes informativos/motivacionales
 */
class GenerateInBodyInsightsUseCase @Inject constructor() {

    operator fun invoke(comparison: InBodyComparison?): List<InBodyInsight> {
        if (comparison == null || comparison.previous == null) {
            return listOf(
                InBodyInsight(
                    title = "Primera medición",
                    description = "Registra más mediciones para ver tendencias y comparaciones.",
                    type = InsightType.NEUTRAL
                )
            )
        }

        val insights = mutableListOf<InBodyInsight>()

        // Insight de masa muscular
        when {
            comparison.muscleChange > 0.5 -> insights.add(
                InBodyInsight(
                    title = "Ganancia muscular excelente",
                    description = "Ganaste ${String.format("%.1f", comparison.muscleChange)} kg de músculo esquelético. ¡Sigue así!",
                    type = InsightType.POSITIVE
                )
            )
            comparison.muscleChange < -0.3 -> insights.add(
                InBodyInsight(
                    title = "Pérdida de masa muscular",
                    description = "Perdiste ${String.format("%.1f", abs(comparison.muscleChange))} kg de músculo. Considera aumentar proteína o volumen de entrenamiento.",
                    type = InsightType.WARNING
                )
            )
            else -> insights.add(
                InBodyInsight(
                    title = "Masa muscular estable",
                    description = "Tu músculo se mantiene relativamente estable (${String.format("%+.1f", comparison.muscleChange)} kg).",
                    type = InsightType.NEUTRAL
                )
            )
        }

        // Insight de grasa corporal
        when {
            comparison.fatPercentChange < -1.0 -> insights.add(
                InBodyInsight(
                    title = "Reducción de grasa exitosa",
                    description = "Redujiste ${String.format("%.1f", abs(comparison.fatPercentChange))}% de grasa corporal.",
                    type = InsightType.POSITIVE
                )
            )
            comparison.fatPercentChange > 1.5 -> insights.add(
                InBodyInsight(
                    title = "Aumento de grasa corporal",
                    description = "Tu grasa aumentó ${String.format("%.1f", comparison.fatPercentChange)}%. Revisa tu balance calórico.",
                    type = InsightType.WARNING
                )
            )
        }

        // Insight de BMR
        if (abs(comparison.bmrChange) > 50) {
            val direction = if (comparison.bmrChange > 0) "aumentó" else "disminuyó"
            insights.add(
                InBodyInsight(
                    title = "Cambio en metabolismo basal",
                    description = "Tu BMR $direction en ${abs(comparison.bmrChange)} kcal/día. Ajusta tu ingesta calórica si es necesario.",
                    type = InsightType.NEUTRAL
                )
            )
        }

        // Insight de salud general
        val latest = comparison.latest
        if (latest.isBodyFatHealthy()) {
            insights.add(
                InBodyInsight(
                    title = "Grasa corporal en rango saludable",
                    description = "Tu ${String.format("%.1f", latest.bodyFatPercent)}% está en el rango óptimo.",
                    type = InsightType.POSITIVE
                )
            )
        }

        return insights
    }
}
