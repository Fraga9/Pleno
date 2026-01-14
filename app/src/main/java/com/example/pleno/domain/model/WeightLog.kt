package com.example.pleno.domain.model

/**
 * Modelo de dominio para registros de peso diario
 */
data class WeightLog(
    val date: String,  // "yyyy-MM-dd"
    val weightKg: Double,
    val timestamp: Long = System.currentTimeMillis()
)
