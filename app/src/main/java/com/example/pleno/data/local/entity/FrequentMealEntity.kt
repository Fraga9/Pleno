package com.example.pleno.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad para el catálogo de comidas frecuentes (presets personales)
 * Permite crear comidas predefinidas para registro rápido
 * Ejemplo: "Licuado Bomba" = 1100 kcal / 40g proteína
 */
@Entity(tableName = "frequent_meals")
data class FrequentMealEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,  // Nombre de la comida (ej. "Licuado Bomba", "Cena Huevos")

    // Macronutrientes POR PORCIÓN BASE
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,

    // Tamaño de porción base (para sistema de multiplicadores)
    val servingSize: Double = 1.0,        // Tamaño de porción (ej. 200.0)
    val servingUnit: String = "porción",  // Unidad ("g", "ml", "porción", "unidad", "taza")

    val isFavorite: Boolean = false,  // Para ordenar favoritos primero
    val createdAt: Long = System.currentTimeMillis()
)
