package com.example.pleno.domain.model

/**
 * Modelo para estadísticas de balance calórico acumulado
 * Usado para mostrar déficit/superávit en un período
 */
data class CaloricBalanceStats(
    val totalConsumed: Int,           // Calorías totales consumidas en el período
    val totalTarget: Int,             // Calorías meta totales (Meta diaria × días)
    val totalMaintenance: Int,        // Calorías de mantenimiento totales (TDEE × días)
    val accumulatedBalance: Int,      // Diferencia respecto al mantenimiento (+/- kcal)
    val estimatedWeightChangeKg: Double, // ~7700 kcal = 1 kg respecto al mantenimiento
    val averageDailyBalance: Int,     // Promedio diario de superávit/déficit respecto al mantenimiento
    val daysInPeriod: Int             // Número de días con datos
) {
    /**
     * Indica si estamos en superávit (ganancia) o déficit (pérdida)
     */
    val isInSurplus: Boolean
        get() = accumulatedBalance > 0

    /**
     * Descripción del balance para UI
     */
    val balanceDescription: String
        get() = if (isInSurplus) {
            "+$accumulatedBalance kcal acumulados"
        } else {
            "${kotlin.math.abs(accumulatedBalance)} kcal de déficit"
        }
}
