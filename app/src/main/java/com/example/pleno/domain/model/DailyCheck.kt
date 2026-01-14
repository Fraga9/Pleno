package com.example.pleno.domain.model

/**
 * Modelo de dominio para el checklist diario
 * Versión limpia sin dependencias de Room
 */
data class DailyCheck(
    val date: String,  // "yyyy-MM-dd"
    val creatineTaken: Boolean = false,
    val sleepCompleted: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)
