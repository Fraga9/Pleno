package com.example.pleno.domain.model

/**
 * Modelo de dominio para el resumen diario de nutrición
 * Usado para estadísticas y gráficas de múltiples días
 */
data class DailyNutritionSummary(
    val date: String,  // "yyyy-MM-dd"
    val totalCalories: Int,
    val totalProtein: Double,
    val totalCarbs: Double,
    val totalFat: Double
)
