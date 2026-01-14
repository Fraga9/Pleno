package com.example.pleno.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad para el checklist diario del Dashboard
 * Almacena el estado de tareas binarias: creatina y sueño
 */
@Entity(tableName = "daily_checks")
data class DailyCheckEntity(
    @PrimaryKey
    val date: String,  // Formato: "yyyy-MM-dd"

    val creatineTaken: Boolean = false,
    val sleepCompleted: Boolean = false,  // 7-8 horas
    val lastUpdated: Long = System.currentTimeMillis()
)
