package com.example.pleno.domain.model

/**
 * Metas dinámicas de nutrición calculadas desde InBody
 * Contiene las metas personalizadas de calorías y proteína
 */
data class DynamicNutritionGoals(
    val calorieTarget: Int,          // TDEE + superávit
    val proteinTarget: Int,          // gramos de proteína
    val maintenanceCalories: Int,    // Solo TDEE (sin superávit)
    val bmr: Int,                    // BMR base del InBody
    val isFromInBody: Boolean        // true si se calculó desde InBody, false si es fallback
) {
    companion object {
        /**
         * Valores por defecto cuando no hay datos de InBody
         */
        val DEFAULT = DynamicNutritionGoals(
            calorieTarget = 2800,
            proteinTarget = 140,
            maintenanceCalories = 2300,
            bmr = 1480,
            isFromInBody = false
        )
    }
}
