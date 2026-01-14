package com.example.pleno.presentation.dashboard

import com.example.pleno.domain.model.DailyProgress

/**
 * Estado del Dashboard
 * Contiene todos los datos necesarios para renderizar la pantalla
 */
data class DashboardState(
    val dailyProgress: DailyProgress = DailyProgress(
        date = "",
        caloriesConsumed = 0,
        caloriesGoal = 2800,
        proteinGrams = 0.0,
        proteinGoal = 100.0,
        carbsGrams = 0.0,
        fatGrams = 0.0,
        waterMl = 0,
        waterGoal = 3000,
        creatineChecked = false,
        sleepChecked = false
    ),
    val isLoading: Boolean = true,
    val error: String? = null
)
