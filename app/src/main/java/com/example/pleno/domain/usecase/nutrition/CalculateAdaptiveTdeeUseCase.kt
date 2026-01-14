package com.example.pleno.domain.usecase.nutrition

import com.example.pleno.domain.model.AdaptiveTdeeResult
import com.example.pleno.domain.repository.MealRepository
import com.example.pleno.domain.repository.MetricsRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Use case para calcular TDEE Adaptativo desde datos reales
 *
 * ALGORITMO:
 * 1. Obtener últimos N días de peso y calorías
 * 2. Aplicar regresión lineal:
 *    - Si el usuario come X kcal/día y gana/pierde Y kg
 *    - Y kg representan Y × 7700 kcal
 *    - Por lo tanto: TDEE = (Calorías consumidas - (Cambio peso × 7700)) / Días
 * 3. Calcular margen de error basado en varianza de datos
 * 4. Calcular confianza basado en cantidad y consistencia
 *
 * VENTAJA vs Fórmulas Clásicas (Harris-Benedict, etc.):
 * - Para ectomorfos, las fórmulas suelen SUBESTIMAR el TDEE real en 15-25%
 * - Este algoritmo aprende el metabolismo real del usuario
 * - Se ajusta automáticamente a cambios metabólicos (adaptación)
 */
class CalculateAdaptiveTdeeUseCase @Inject constructor(
    private val metricsRepository: MetricsRepository,
    private val mealRepository: MealRepository
) {
    companion object {
        private const val KCAL_PER_KG = 7700.0  // ~7700 kcal ≈ 1 kg de peso
        private const val DEFAULT_WINDOW_DAYS = 21  // 3 semanas (balance entre estabilidad y adaptación)
        private const val MIN_DAYS_FOR_CALCULATION = 7  // Mínimo 1 semana de datos
        private const val MIN_DAYS_FOR_RELIABILITY = 14  // 2 semanas para alta confianza
    }

    /**
     * Calcula el TDEE adaptativo del usuario
     *
     * @param windowDays Ventana de días a analizar (default: 21)
     * @return AdaptiveTdeeResult con TDEE calculado y metadata, o null si no hay datos suficientes
     */
    suspend operator fun invoke(windowDays: Int = DEFAULT_WINDOW_DAYS): AdaptiveTdeeResult? {
        // Calcular rango de fechas
        val endDate = LocalDate.now()
        val startDate = endDate.minusDays(windowDays.toLong())
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

        val startDateStr = startDate.format(formatter)
        val endDateStr = endDate.format(formatter)

        // Obtener datos de peso
        val weightLogs = metricsRepository.getAllWeightLogs().first()
            .filter { weightLog ->
                val logDate = LocalDate.parse(weightLog.date, formatter)
                !logDate.isBefore(startDate) && !logDate.isAfter(endDate)
            }
            .sortedBy { it.date }

        // Obtener datos de nutrición
        val nutritionSummaries = mealRepository.getDailyNutritionSummary(
            startDate = startDateStr,
            endDate = endDateStr
        ).first()

        // Validar datos mínimos
        if (weightLogs.size < 2) {
            return null // Necesitamos al menos 2 puntos de peso para calcular cambio
        }

        if (nutritionSummaries.isEmpty()) {
            return null // Necesitamos datos de calorías
        }

        // Calcular cambio de peso
        val firstWeight = weightLogs.first().weightKg
        val lastWeight = weightLogs.last().weightKg
        val totalWeightChange = lastWeight - firstWeight

        // Calcular días con datos completos (días con datos de calorías)
        val daysWithData = nutritionSummaries.size

        // Validar días mínimos
        if (daysWithData < MIN_DAYS_FOR_CALCULATION) {
            return null
        }

        // Calcular total de calorías consumidas
        val totalCaloriesConsumed = nutritionSummaries.sumOf { it.totalCalories }
        val averageCaloriesConsumed = (totalCaloriesConsumed.toDouble() / daysWithData).roundToInt()

        // Calcular días reales entre primer y último peso
        val firstWeightDate = LocalDate.parse(weightLogs.first().date, formatter)
        val lastWeightDate = LocalDate.parse(weightLogs.last().date, formatter)
        val actualDays = java.time.temporal.ChronoUnit.DAYS.between(firstWeightDate, lastWeightDate).toInt()
            .coerceAtLeast(1)

        // FÓRMULA PRINCIPAL: TDEE Adaptativo
        // TDEE = (Calorías consumidas totales - (Cambio peso × 7700 kcal/kg)) / Días
        val tdeeCalculated = (totalCaloriesConsumed - (totalWeightChange * KCAL_PER_KG)) / actualDays

        // Calcular margen de error basado en varianza del peso
        val weightVariance = calculateWeightVariance(weightLogs.map { it.weightKg })
        val errorMargin = (weightVariance * KCAL_PER_KG / 10).roundToInt()
            .coerceIn(50, 300) // Min 50 kcal, Max 300 kcal

        // Calcular confianza
        val confidence = calculateConfidence(
            daysWithData = daysWithData,
            weightDataPoints = weightLogs.size,
            weightVariance = weightVariance,
            windowDays = windowDays
        )

        return AdaptiveTdeeResult(
            tdee = tdeeCalculated.roundToInt(),
            errorMargin = errorMargin,
            daysAnalyzed = daysWithData,
            startDate = startDateStr,
            endDate = endDateStr,
            totalWeightChangeKg = totalWeightChange,
            averageCaloriesConsumed = averageCaloriesConsumed,
            confidence = confidence,
            calculatedAt = System.currentTimeMillis()
        )
    }

    /**
     * Calcula la varianza del peso para determinar inconsistencia
     * Mayor varianza = menos consistencia = menor confianza
     */
    private fun calculateWeightVariance(weights: List<Double>): Double {
        if (weights.size < 2) return 0.0

        val mean = weights.average()
        val squaredDiffs = weights.map { (it - mean) * (it - mean) }
        val variance = squaredDiffs.average()

        return sqrt(variance)  // Desviación estándar
    }

    /**
     * Calcula el coeficiente de confianza del cálculo (0.0 - 1.0)
     *
     * Factores:
     * 1. Cantidad de datos (más días = más confianza)
     * 2. Frecuencia de mediciones de peso
     * 3. Consistencia del peso (baja varianza = más confianza)
     * 4. Completitud de la ventana
     */
    private fun calculateConfidence(
        daysWithData: Int,
        weightDataPoints: Int,
        weightVariance: Double,
        windowDays: Int
    ): Double {
        // Factor 1: Cantidad de datos de calorías (0.0 - 0.4)
        val dataQuantityScore = (daysWithData.toDouble() / windowDays)
            .coerceIn(0.0, 1.0) * 0.4

        // Factor 2: Frecuencia de mediciones de peso (0.0 - 0.3)
        val weightFrequencyScore = (weightDataPoints.toDouble() / windowDays)
            .coerceIn(0.0, 1.0) * 0.3

        // Factor 3: Consistencia del peso (0.0 - 0.3)
        // Varianza baja (< 0.5 kg) = alta confianza
        // Varianza alta (> 2 kg) = baja confianza
        val consistencyScore = when {
            weightVariance < 0.5 -> 0.3
            weightVariance < 1.0 -> 0.25
            weightVariance < 1.5 -> 0.15
            weightVariance < 2.0 -> 0.1
            else -> 0.0
        }

        return (dataQuantityScore + weightFrequencyScore + consistencyScore)
            .coerceIn(0.0, 1.0)
    }
}
