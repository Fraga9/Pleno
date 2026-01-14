package com.example.pleno.domain.usecase.preferences

import com.example.pleno.domain.repository.UserPreferencesRepository
import javax.inject.Inject

/**
 * Use case para actualizar las metas nutricionales del usuario
 *
 * Actualiza:
 * - Meta de calorías diarias
 * - Meta de proteína diaria
 */
class UpdateUserGoalsUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) {
    /**
     * Actualiza las metas nutricionales
     *
     * @param calorieGoal Nueva meta de calorías (kcal/día)
     * @param proteinGoal Nueva meta de proteína (gramos/día)
     */
    suspend operator fun invoke(
        calorieGoal: Int,
        proteinGoal: Int
    ) {
        userPreferencesRepository.updateNutritionGoals(
            calorieGoal = calorieGoal,
            proteinGoal = proteinGoal
        )
    }
}
