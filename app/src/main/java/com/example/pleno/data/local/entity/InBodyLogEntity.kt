package com.example.pleno.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad para datos de InBody mensuales
 * Ahora incluye BMR para cálculo inteligente de calorías
 */
@Entity(tableName = "inbody_logs")
data class InBodyLogEntity(
    @PrimaryKey
    val date: String,  // Formato: "yyyy-MM-dd"

    val weightKg: Double,
    val skeletalMuscleMassKg: Double,  // SMM
    val bodyFatPercent: Double,        // PBF
    val bodyWaterLiters: Double,       // TBW (Litros)
    val basalMetabolicRate: Int,       // BMR (Kcal)

    val timestamp: Long = System.currentTimeMillis()
)