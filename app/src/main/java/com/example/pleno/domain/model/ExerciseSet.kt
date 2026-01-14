package com.example.pleno.domain.model

/**
 * Modelo de dominio para sets de ejercicios
 */
data class ExerciseSet(
    val id: Long = 0,
    val exerciseId: Long,
    val date: String,  // "yyyy-MM-dd"
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val rpe: Int,  // 1-10
    val notes: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) {
    /**
     * Formatea el set como string para mostrar
     * Ejemplo: "110kg × 10"
     */
    fun toDisplayString(): String {
        return "${weightKg.toInt()}kg × $reps"
    }

    /**
     * Determina el color del RPE basado en el nivel
     */
    val rpeLevel: RpeLevel
        get() = when (rpe) {
            in 1..3 -> RpeLevel.LOW      // Fácil
            in 4..7 -> RpeLevel.MEDIUM   // Moderado
            in 8..10 -> RpeLevel.HIGH    // Difícil
            else -> RpeLevel.MEDIUM
        }
}

/**
 * Niveles de RPE (Rate of Perceived Exertion)
 */
enum class RpeLevel {
    LOW,      // 1-3: Verde
    MEDIUM,   // 4-7: Naranja
    HIGH      // 8-10: Rojo
}
