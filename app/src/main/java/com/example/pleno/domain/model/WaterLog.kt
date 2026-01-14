package com.example.pleno.domain.model

/**
 * Modelo de dominio para registros de agua
 */
data class WaterLog(
    val id: Long = 0,
    val date: String,  // "yyyy-MM-dd"
    val amountMl: Int = 250,
    val timestamp: Long = System.currentTimeMillis()
)
