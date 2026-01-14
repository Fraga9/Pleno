package com.example.pleno.domain.model

/**
 * Modelo de dominio para preferencias globales del usuario
 *
 * Single Source of Truth para:
 * - TDEE (Total Daily Energy Expenditure) - Adaptativo o calculado
 * - Metas nutricionales (calorías, proteína)
 * - Configuración de cálculo
 */
data class UserPreferences(
    // ========== TDEE Adaptativo ==========

    /**
     * TDEE actual del usuario (kcal/día)
     * Puede ser adaptativo (calculado desde datos reales) o clásico (BMR × factor)
     */
    val currentTdee: Int,

    /**
     * Timestamp de última actualización del TDEE
     */
    val tdeeCalculatedAt: Long,

    /**
     * Si true, el TDEE es adaptativo (calculado desde datos reales)
     * Si false, usa fórmula clásica (BMR × Activity Factor)
     */
    val isAdaptiveTdee: Boolean,

    /**
     * Margen de error del TDEE adaptativo (±kcal)
     * null si no es adaptativo
     */
    val tdeeErrorMargin: Int?,

    // ========== Metas Nutricionales ==========

    /**
     * Meta de calorías diarias (kcal/día)
     * Típicamente: TDEE + superávit (para bulking) o TDEE - déficit (para cutting)
     */
    val calorieGoal: Int,

    /**
     * Meta de proteína diaria (gramos)
     * Calculada típicamente como: peso_kg × proteinPerKg
     */
    val proteinGoal: Int,

    // ========== Configuración de Cálculo ==========

    /**
     * Factor de actividad para cálculo de TDEE clásico
     * - 1.2: Sedentario
     * - 1.375: Ligera actividad (1-3 días gym)
     * - 1.55: Actividad moderada (3-5 días gym)
     * - 1.725: Muy activo (6-7 días gym)
     * - 1.9: Extremadamente activo
     */
    val activityFactor: Double,

    /**
     * Superávit calórico deseado para bulking (kcal)
     * Típicamente 300-500 kcal
     */
    val bulkingSurplus: Int,

    /**
     * Ventana de días para regresión lineal del TDEE adaptativo
     * Default: 21 días (3 semanas)
     */
    val tdeeWindowDays: Int,

    /**
     * Multiplicador de proteína por kg de peso corporal
     * Rango típico: 1.6-2.5 g/kg
     */
    val proteinPerKg: Double,

    /**
     * Timestamp de última actualización
     */
    val updatedAt: Long
) {
    /**
     * Calcula el superávit/déficit actual vs TDEE
     * Positivo = superávit (bulking), Negativo = déficit (cutting)
     */
    val caloricBalance: Int
        get() = calorieGoal - currentTdee

    /**
     * Determina si está en fase de bulking (superávit > 0)
     */
    val isBulking: Boolean
        get() = caloricBalance > 0

    /**
     * Determina si está en fase de cutting (superávit < 0)
     */
    val isCutting: Boolean
        get() = caloricBalance < 0

    /**
     * Determina si está en mantenimiento (superávit cercano a 0)
     * Considera un rango de ±100 kcal como "mantenimiento"
     */
    val isMaintenance: Boolean
        get() = caloricBalance in -100..100

    /**
     * Calcula el porcentaje de superávit/déficit vs TDEE
     * Ejemplo: Si TDEE = 2800 y meta = 3300, retorna +17.9%
     */
    val caloricBalancePercent: Double
        get() = (caloricBalance.toDouble() / currentTdee) * 100.0

    /**
     * Retorna descripción textual del estado actual
     */
    fun getPhaseDescription(): String {
        return when {
            isBulking -> "Bulking (+${caloricBalance} kcal)"
            isCutting -> "Cutting (${caloricBalance} kcal)"
            else -> "Mantenimiento"
        }
    }

    /**
     * Verifica si el TDEE necesita recalcularse
     * Se recomienda recalcular cada X días (típicamente cada semana)
     */
    fun needsTdeeRecalculation(daysInterval: Int = 7): Boolean {
        if (!isAdaptiveTdee) return false
        val daysSinceCalculation = (System.currentTimeMillis() - tdeeCalculatedAt) / (1000 * 60 * 60 * 24)
        return daysSinceCalculation >= daysInterval
    }

    companion object {
        /**
         * Valores por defecto para ectomorfo en bulking
         */
        val DEFAULT = UserPreferences(
            currentTdee = 2800,
            tdeeCalculatedAt = System.currentTimeMillis(),
            isAdaptiveTdee = false,
            tdeeErrorMargin = null,
            calorieGoal = 3300,
            proteinGoal = 140,
            activityFactor = 1.55,
            bulkingSurplus = 500,
            tdeeWindowDays = 21,
            proteinPerKg = 2.5,
            updatedAt = System.currentTimeMillis()
        )
    }
}
