package com.example.pleno.domain.usecase.meal

import com.example.pleno.domain.model.MealLog
import com.example.pleno.domain.repository.MealRepository
import java.time.LocalDate
import javax.inject.Inject

/**
 * Use Case para registrar una comida consumida
 * Puede registrar desde una comida frecuente o una comida "extra"
 */
class LogMealUseCase @Inject constructor(
    private val mealRepository: MealRepository
) {
    /**
     * Registra una comida frecuente con multiplicador de porción
     *
     * @param frequentMealId ID de la comida frecuente
     * @param date Fecha del log (formato yyyy-MM-dd)
     * @param servingMultiplier Multiplicador de porción (0.5 = mitad, 1.0 = completa, 2.0 = doble)
     */
    suspend fun logFrequentMeal(
        frequentMealId: Long,
        date: String = LocalDate.now().toString(),
        servingMultiplier: Double = 1.0
    ) {
        // Obtener la comida frecuente
        val frequentMeal = mealRepository.getFrequentMealById(frequentMealId)
            ?: throw IllegalArgumentException("FrequentMeal with id $frequentMealId not found")

        // Crear el log con macros calculados según el multiplicador
        val mealLog = MealLog(
            id = 0,
            frequentMealId = frequentMealId,
            date = date,
            mealName = frequentMeal.name,

            // Calcular macros con multiplicador
            calories = (frequentMeal.calories * servingMultiplier).toInt(),
            proteinGrams = frequentMeal.proteinGrams * servingMultiplier,
            carbsGrams = frequentMeal.carbsGrams * servingMultiplier,
            fatGrams = frequentMeal.fatGrams * servingMultiplier,

            // Metadata de porción
            servingMultiplier = servingMultiplier,
            servingSize = frequentMeal.servingSize * servingMultiplier,
            servingUnit = frequentMeal.servingUnit,

            // Metadata de fuente
            source = "frequent",
            aiConfidence = null,

            // Notas opcionales
            notes = if (servingMultiplier != 1.0) {
                "${servingMultiplier}× porción"
            } else null,

            timestamp = System.currentTimeMillis()
        )

        mealRepository.logMeal(mealLog)
    }

    /**
     * Registra una comida "extra" (no vinculada a preset)
     *
     * @param name Nombre de la comida
     * @param calories Calorías totales
     * @param protein Gramos de proteína
     * @param carbs Gramos de carbohidratos
     * @param fat Gramos de grasa
     * @param date Fecha del log
     * @param notes Notas opcionales
     * @param source Fuente del dato: "manual", "ai_text", "ai_photo"
     * @param aiConfidence Confianza de AI (0.0-1.0) si source es ai_*
     */
    suspend fun logExtraMeal(
        name: String,
        calories: Int,
        protein: Double,
        carbs: Double,
        fat: Double,
        date: String = LocalDate.now().toString(),
        notes: String? = null,
        source: String = "manual",
        aiConfidence: Float? = null
    ) {
        val mealLog = MealLog(
            id = 0,
            frequentMealId = null,  // Extra meal = sin FK
            date = date,
            mealName = name,
            calories = calories,
            proteinGrams = protein,
            carbsGrams = carbs,
            fatGrams = fat,
            servingMultiplier = 1.0,
            servingSize = null,
            servingUnit = null,
            source = source,
            aiConfidence = aiConfidence,
            notes = notes,
            timestamp = System.currentTimeMillis()
        )

        mealRepository.logMeal(mealLog)
    }

    /**
     * Registra una comida completa (MealLog completo)
     */
    suspend fun logMeal(mealLog: MealLog) {
        mealRepository.logMeal(mealLog)
    }
}
