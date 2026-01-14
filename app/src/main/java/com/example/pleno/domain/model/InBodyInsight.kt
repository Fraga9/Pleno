package com.example.pleno.domain.model

/**
 * Modelo de dominio para insights automáticos de InBody
 */
data class InBodyInsight(
    val title: String,
    val description: String,
    val type: InsightType
)

/**
 * Tipo de insight para determinar visualización y color
 */
enum class InsightType {
    POSITIVE,   // Verde - Cambio positivo o logro
    NEUTRAL,    // Azul/Gris - Información sin juicio de valor
    WARNING     // Naranja - Alerta o área de mejora
}
