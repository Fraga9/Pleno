package com.example.pleno.presentation.nutrition.stats

import com.example.pleno.domain.model.NutritionInsight
import com.example.pleno.domain.model.NutritionPeriodStats

/**
 * Estado de la pantalla de Estadísticas de Nutrición
 */
data class NutritionStatsState(
    val selectedPeriod: NutritionPeriod = NutritionPeriod.SEVEN_DAYS,
    val stats: NutritionPeriodStats? = null,
    val insights: List<NutritionInsight> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

/**
 * Períodos disponibles para análisis
 */
enum class NutritionPeriod(val days: Int, val label: String) {
    SEVEN_DAYS(7, "7 días"),
    THIRTY_DAYS(30, "30 días"),
    NINETY_DAYS(90, "90 días"),
    ALL(Int.MAX_VALUE, "Todo")
}
