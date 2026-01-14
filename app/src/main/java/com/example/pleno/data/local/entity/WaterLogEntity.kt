package com.example.pleno.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad para registros de consumo de agua
 * Cada entrada representa +250ml
 */
@Entity(
    tableName = "water_logs",
    indices = [Index(value = ["date"])]  // Índice para queries por fecha
)
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val date: String,  // Formato: "yyyy-MM-dd"
    val amountMl: Int = 250,  // Cantidad en mililitros (por defecto 250ml)
    val timestamp: Long = System.currentTimeMillis()
)
