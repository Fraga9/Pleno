package com.example.pleno.domain.model

/**
 * Modelo de dominio para ejercicios
 */
data class Exercise(
    val id: Long = 0,
    val routineId: Long,
    val name: String,  // "Sentadilla", "Leg Press"
    val orderIndex: Int,
    val notes: String? = null
)
