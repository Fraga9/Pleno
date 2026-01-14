package com.example.pleno.domain.model

/**
 * Modelo de dominio para comparación entre mediciones InBody
 * Compara la última medición con la anterior
 */
data class InBodyComparison(
    val latest: InBodyLog,
    val previous: InBodyLog?,
    val muscleChange: Double,  // kg (latest - previous)
    val fatPercentChange: Double,  // % (latest - previous)
    val waterChange: Double,  // L (latest - previous)
    val bmrChange: Int  // kcal (latest - previous)
) {
    /**
     * Indica si hay datos para comparar
     */
    val hasComparison: Boolean
        get() = previous != null
}
