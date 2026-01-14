package com.example.pleno.domain.model

/**
 * ⭐ MODELO CRÍTICO - Ghost Data
 *
 * Representa los datos "fantasma" del último entrenamiento de un ejercicio
 * Usado para mostrar al usuario qué peso/reps hizo la última vez
 *
 * Ejemplo de uso en UI:
 * "Última vez: 2 días atrás"
 * "110kg × 10, 110kg × 8, 105kg × 9"
 */
data class GhostData(
    val lastDate: String,  // "yyyy-MM-dd" de la última sesión
    val daysAgo: String,   // "Hoy", "Ayer", "Hace 2 días", "Hace 1 semana", etc.
    val sets: List<GhostSet>  // Todos los sets de la última sesión
) {
    /**
     * Formatea los sets como string para mostrar en el banner
     * Ejemplo: "110kg × 10, 110kg × 8, 105kg × 9"
     */
    fun formatSetsForDisplay(): String {
        return sets.joinToString(" • ") { it.toDisplayString() }
    }

    /**
     * Determina si hay datos de ghost disponibles
     */
    val hasData: Boolean
        get() = sets.isNotEmpty()

    /**
     * Obtiene el set con mayor peso
     */
    val maxWeightSet: GhostSet?
        get() = sets.maxByOrNull { it.weightKg }

    /**
     * Obtiene el set con más repeticiones
     */
    val maxRepsSet: GhostSet?
        get() = sets.maxByOrNull { it.reps }
}

/**
 * Representa un set individual del último entrenamiento (Ghost)
 */
data class GhostSet(
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val rpe: Int
) {
    /**
     * Formatea el set como string
     * Ejemplo: "110kg × 10"
     */
    fun toDisplayString(): String {
        return "${weightKg.toInt()}kg × $reps"
    }

    /**
     * Formatea el set con RPE
     * Ejemplo: "110kg × 10 (RPE 7)"
     */
    fun toDisplayStringWithRpe(): String {
        return "${weightKg.toInt()}kg × $reps (RPE $rpe)"
    }
}
