package com.example.pleno.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad para registro de peso diario
 * Un registro por día (morning weight)
 */
@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey
    val date: String,  // Formato: "yyyy-MM-dd" - PK para un registro por día

    val weightKg: Double,  // Peso en kilogramos
    val timestamp: Long = System.currentTimeMillis()
)
