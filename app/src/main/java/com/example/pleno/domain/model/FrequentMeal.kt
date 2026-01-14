package com.example.pleno.domain.model

/**
 * Modelo de dominio para comidas frecuentes (presets)
 * Ejemplo: "Licuado Bomba" = 1100 kcal / 40g proteína
 */
data class FrequentMeal(
    val id: Long = 0,
    val name: String,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val servingSize: Double = 1.0,       // Tamaño de porción base
    val servingUnit: String = "porción",  // Unidad de medida
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
