package com.example.pleno.domain.model

/**
 * Modelo de dominio para rutinas de entrenamiento
 */
data class WorkoutRoutine(
    val id: Long = 0,
    val name: String,  // "Día A: Full Body"
    val description: String? = null,
    val orderIndex: Int,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
