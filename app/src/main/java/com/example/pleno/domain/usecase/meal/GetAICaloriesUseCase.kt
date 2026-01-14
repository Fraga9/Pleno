package com.example.pleno.domain.usecase.meal

import com.example.pleno.domain.model.AICalorieResult
import com.example.pleno.domain.repository.AICalorieRepository
import javax.inject.Inject

/**
 * Use Case para obtener información nutricional usando IA (Gemini)
 *
 * Analiza descripción de texto en español y retorna calorías estimadas
 */
class GetAICaloriesUseCase @Inject constructor(
    private val aiCalorieRepository: AICalorieRepository
) {
    /**
     * Analiza descripción de comida y retorna valores nutricionales
     *
     * @param description Descripción en español (ej. "2 huevos revueltos con queso")
     * @return Result con AICalorieResult si tuvo éxito, o excepción si falló
     */
    suspend operator fun invoke(description: String): Result<AICalorieResult> {
        if (description.isBlank()) {
            return Result.failure(IllegalArgumentException("La descripción no puede estar vacía"))
        }

        return aiCalorieRepository.analyzeFoodText(description)
    }
}
