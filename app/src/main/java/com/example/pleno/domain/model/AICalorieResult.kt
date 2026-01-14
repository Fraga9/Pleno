package com.example.pleno.domain.model

import kotlinx.serialization.Serializable

/**
 * Resultado del análisis de comida con IA
 *
 * Contiene información nutricional estimada por Gemini API
 */
data class AICalorieResult(
    val foodName: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val servingSize: Double?,
    val servingUnit: String?,
    val confidence: Float,  // 0.0-1.0
    val source: AISource
)

/**
 * Fuente del análisis de IA
 */
enum class AISource {
    TEXT,   // Análisis de texto ("2 huevos revueltos")
    PHOTO   // Análisis de foto (para Fase 3)
}
