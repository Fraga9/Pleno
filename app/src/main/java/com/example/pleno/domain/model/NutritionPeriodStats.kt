package com.example.pleno.domain.model

/**
 * Modelo de dominio para estadísticas de nutrición de un período
 * Contiene datos agregados y calculados
 */
data class NutritionPeriodStats(
    val dailyData: List<DailyNutritionSummary>,
    val averageCalories: Int,
    val averageProtein: Double,
    val daysOnTarget: Int,
    val daysOffTarget: Int,
    val highestDay: DailyNutritionSummary?,
    val lowestDay: DailyNutritionSummary?,
    val macroDistribution: MacroDistribution,
    val dynamicGoals: DynamicNutritionGoals,      // Metas calculadas desde InBody
    val caloricBalance: CaloricBalanceStats       // Balance acumulado del período
) {
    /**
     * Porcentaje de días que cumplieron la meta
     */
    val adherencePercent: Int
        get() = if (dailyData.isEmpty()) 0
                else ((daysOnTarget.toFloat() / dailyData.size) * 100).toInt()

    /**
     * Indica si hay suficientes datos para mostrar estadísticas
     */
    val hasSufficientData: Boolean
        get() = dailyData.isNotEmpty()
}

/**
 * Distribución de macronutrientes en porcentaje de calorías totales
 */
data class MacroDistribution(
    val proteinPercent: Double,  // % de calorías que vienen de proteína
    val carbsPercent: Double,    // % de calorías que vienen de carbohidratos
    val fatPercent: Double       // % de calorías que vienen de grasa
)

