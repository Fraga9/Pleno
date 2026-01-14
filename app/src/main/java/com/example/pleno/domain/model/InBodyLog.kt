package com.example.pleno.domain.model

/**
 * Modelo de dominio para registros InBody
 * Actualizado para incluir BMR y Agua en Litros (más preciso para volumen)
 */
data class InBodyLog(
    val date: String,  // "yyyy-MM-dd"
    val weightKg: Double,
    val skeletalMuscleMassKg: Double,  // SMM: Músculo real (sin agua/órganos)
    val bodyFatPercent: Double,        // PBF: Semáforo de "calidad" de la ganancia
    val bodyWaterLiters: Double,       // TBW: Agua en Litros (ej. 32.5 L)
    val basalMetabolicRate: Int,       // BMR: Calorías quemadas en reposo (Vital para calcular superávit)
    val timestamp: Long = System.currentTimeMillis()
) {
    /**
     * Calcula la masa grasa en kg
     */
    val fatMassKg: Double
        get() = weightKg * (bodyFatPercent / 100.0)

    /**
     * Calcula la masa libre de grasa (LBM) en kg
     */
    val leanBodyMassKg: Double
        get() = weightKg - fatMassKg

    /**
     * Determina si el porcentaje de grasa está en rango saludable
     */
    fun isBodyFatHealthy(isMale: Boolean = true): Boolean {
        return if (isMale) {
            bodyFatPercent in 10.0..20.0
        } else {
            bodyFatPercent in 18.0..28.0
        }
    }
}