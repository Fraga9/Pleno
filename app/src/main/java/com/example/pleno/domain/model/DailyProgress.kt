package com.example.pleno.domain.model

/**
 * Modelo de dominio que agrupa todo el progreso diario
 * Usado en el Dashboard para mostrar resumen del día
 */
data class DailyProgress(
    val date: String,

    // Calorías y macros
    val caloriesConsumed: Int = 0,
    val caloriesGoal: Int = 2800,
    val proteinGrams: Double = 0.0,
    val proteinGoal: Double = 100.0,
    val carbsGrams: Double = 0.0,
    val fatGrams: Double = 0.0,

    // Agua
    val waterMl: Int = 0,
    val waterGoal: Int = 3000,

    // Checks
    val creatineChecked: Boolean = false,
    val sleepChecked: Boolean = false
) {
    /**
     * Calcula el porcentaje de calorías consumidas (0.0 - 1.0)
     */
    val calorieProgress: Float
        get() = (caloriesConsumed.toFloat() / caloriesGoal).coerceIn(0f, 1f)

    /**
     * Calcula el porcentaje de agua consumida (0.0 - 1.0)
     */
    val waterProgress: Float
        get() = (waterMl.toFloat() / waterGoal).coerceIn(0f, 1f)

    /**
     * Calcula el porcentaje de proteína consumida (0.0 - 1.0)
     */
    val proteinProgress: Float
        get() = (proteinGrams.toFloat() / proteinGoal.toFloat()).coerceIn(0f, 1f)

    /**
     * Determina si se alcanzó la meta de calorías
     */
    val calorieGoalReached: Boolean
        get() = caloriesConsumed >= caloriesGoal

    /**
     * Determina si se alcanzó la meta de agua
     */
    val waterGoalReached: Boolean
        get() = waterMl >= waterGoal

    /**
     * Determina si se alcanzó la meta de proteína
     */
    val proteinGoalReached: Boolean
        get() = proteinGrams >= proteinGoal
}
