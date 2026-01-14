package com.example.pleno.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad para el registro de comidas consumidas
 * Puede estar vinculada a una comida frecuente (frequentMealId) o ser una comida "extra" (NULL)
 */
@Entity(
    tableName = "meal_logs",
    foreignKeys = [
        ForeignKey(
            entity = FrequentMealEntity::class,
            parentColumns = ["id"],
            childColumns = ["frequentMealId"],
            onDelete = ForeignKey.SET_NULL  // Si se elimina la comida frecuente, el log se mantiene con FK null
        )
    ],
    indices = [
        Index(value = ["frequentMealId"]),
        Index(value = ["date"])  // Para queries rápidas por fecha
    ]
)
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val frequentMealId: Long? = null,  // NULL si es una comida "extra" ad-hoc

    val date: String,  // Formato: "yyyy-MM-dd"
    val mealName: String,  // Nombre de la comida (copiado o ingresado manualmente)

    // Macronutrientes CALCULADOS (base × servingMultiplier)
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,

    // Sistema de porciones
    val servingMultiplier: Double = 1.0,  // 0.5 = media porción, 2.0 = doble, etc.
    val servingSize: Double? = null,       // Tamaño usado (ej. 150.0)
    val servingUnit: String? = null,       // Unidad (ej. "g", "ml", "porción")

    // Metadata de fuente de datos
    val source: String = "manual",  // "manual", "frequent", "ai_text", "ai_photo"
    val aiConfidence: Float? = null,  // 0.0-1.0 si fue generado por AI

    val notes: String? = null,  // Notas adicionales opcionales
    val timestamp: Long = System.currentTimeMillis()
)
