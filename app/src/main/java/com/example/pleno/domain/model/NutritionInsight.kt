package com.example.pleno.domain.model

/**
 * Modelo de dominio para insights automáticos de nutrición
 * Usa el mismo InsightType que InBodyInsight para consistencia
 */
data class NutritionInsight(
    val title: String,
    val description: String,
    val type: InsightType
)
