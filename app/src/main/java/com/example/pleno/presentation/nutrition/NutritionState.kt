package com.example.pleno.presentation.nutrition

import com.example.pleno.domain.model.FrequentMeal
import com.example.pleno.domain.model.MealLog
import com.example.pleno.domain.repository.DailyNutrition

/**
 * Estado de la pantalla de Nutrición
 */
data class NutritionState(
    // Lista de comidas frecuentes (catálogo personal)
    val frequentMeals: List<FrequentMeal> = emptyList(),

    // Logs de comidas del día actual
    val todayMealLogs: List<MealLog> = emptyList(),

    // Totales nutricionales del día
    val dailyNutrition: DailyNutrition = DailyNutrition(
        totalCalories = 0,
        totalProtein = 0.0,
        totalCarbs = 0.0,
        totalFat = 0.0
    ),

    // Estados UI
    val isLoading: Boolean = true,
    val showAddMealDialog: Boolean = false,
    val showExtraMealDialog: Boolean = false,
    val editingMeal: FrequentMeal? = null,
    val error: String? = null
)
