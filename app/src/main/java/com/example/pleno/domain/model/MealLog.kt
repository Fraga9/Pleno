package com.example.pleno.domain.model

/**
 * Modelo de dominio para logs de comidas consumidas
 */
data class MealLog(
    val id: Long = 0,
    val frequentMealId: Long? = null,  // NULL si es "extra"
    val date: String,  // "yyyy-MM-dd"
    val mealName: String,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val servingMultiplier: Double = 1.0,  // Multiplicador de porción
    val servingSize: Double? = null,       // Tamaño usado
    val servingUnit: String? = null,       // Unidad
    val source: String = "manual",         // "manual", "frequent", "ai_text", "ai_photo"
    val aiConfidence: Float? = null,       // Confianza AI (0.0-1.0)
    val notes: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) {
    /**
     * Determina si es una comida "extra" (no vinculada a preset)
     */
    val isExtra: Boolean
        get() = frequentMealId == null

    /**
     * Determina si fue generada por AI
     */
    val isAIGenerated: Boolean
        get() = source.startsWith("ai")
}
