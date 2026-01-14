package com.example.pleno.domain.model

/**
 * Resultado del cálculo de TDEE Adaptativo
 *
 * Contiene el TDEE calculado desde datos reales (peso + calorías)
 * y metadata del cálculo para validación
 */
data class AdaptiveTdeeResult(
    /**
     * TDEE calculado (kcal/día)
     */
    val tdee: Int,

    /**
     * Margen de error estadístico (±kcal)
     * Basado en la varianza de los datos
     */
    val errorMargin: Int,

    /**
     * Número de días usados en el cálculo
     */
    val daysAnalyzed: Int,

    /**
     * Fecha del primer dato usado
     */
    val startDate: String,

    /**
     * Fecha del último dato usado
     */
    val endDate: String,

    /**
     * Cambio total de peso en el período (kg)
     * Positivo = ganancia, Negativo = pérdida
     */
    val totalWeightChangeKg: Double,

    /**
     * Promedio de calorías consumidas por día (kcal)
     */
    val averageCaloriesConsumed: Int,

    /**
     * Coeficiente de confianza del cálculo (0.0 - 1.0)
     * Basado en:
     * - Cantidad de datos disponibles
     * - Consistencia de los datos
     * - Varianza del peso
     *
     * > 0.8: Alta confianza
     * 0.5 - 0.8: Confianza moderada
     * < 0.5: Baja confianza (pocos datos o muy inconsistentes)
     */
    val confidence: Double,

    /**
     * Timestamp del cálculo
     */
    val calculatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Determina si el resultado es confiable para uso
     * Requiere al menos 14 días de datos y confianza > 0.5
     */
    val isReliable: Boolean
        get() = daysAnalyzed >= 14 && confidence > 0.5

    /**
     * Descripción del nivel de confianza
     */
    fun getConfidenceDescription(): String {
        return when {
            confidence >= 0.8 -> "Alta confianza"
            confidence >= 0.5 -> "Confianza moderada"
            else -> "Baja confianza (recopila más datos)"
        }
    }

    /**
     * Calcula el TDEE con el margen de error
     */
    fun getTdeeRange(): Pair<Int, Int> {
        return (tdee - errorMargin) to (tdee + errorMargin)
    }

    companion object {
        /**
         * Constantes para el cálculo
         */
        const val KCAL_PER_KG = 7700.0  // ~7700 kcal ≈ 1 kg de peso
        const val MIN_DAYS_FOR_RELIABILITY = 14
        const val MIN_CONFIDENCE_FOR_USE = 0.5
    }
}
