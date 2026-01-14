package com.example.pleno.domain.usecase.dashboard

import com.example.pleno.domain.model.DailyProgress
import com.example.pleno.domain.repository.DashboardRepository
import com.example.pleno.domain.repository.MealRepository
import com.example.pleno.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/**
 * Use Case para obtener el progreso diario completo
 * Combina datos de múltiples repositorios para el Dashboard
 *
 * ⭐ Ahora usa UserPreferences como Single Source of Truth para metas
 */
class GetDailyProgressUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository,
    private val mealRepository: MealRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) {
    /**
     * Obtiene el progreso completo del día
     * Combina checks, agua, nutrición y preferencias del usuario
     */
    operator fun invoke(date: String): Flow<DailyProgress> {
        return combine(
            dashboardRepository.getDailyCheck(date),
            dashboardRepository.getTotalWater(date),
            mealRepository.getDailyNutrition(date),
            userPreferencesRepository.getUserPreferences()
        ) { dailyCheck, waterMl, nutrition, preferences ->
            // Usar valores de preferencias o defaults si no existen (first-time setup)
            val calorieGoal = preferences?.calorieGoal ?: 2800
            val proteinGoal = preferences?.proteinGoal ?: 140

            DailyProgress(
                date = date,
                caloriesConsumed = nutrition.totalCalories,
                caloriesGoal = calorieGoal,  // ⭐ Ahora dinámico desde UserPreferences
                proteinGrams = nutrition.totalProtein,
                proteinGoal = proteinGoal.toDouble(),  // ⭐ Ahora dinámico desde UserPreferences
                carbsGrams = nutrition.totalCarbs,
                fatGrams = nutrition.totalFat,
                waterMl = waterMl,
                waterGoal = 3000,  // TODO: Hacer configurable (future feature)
                creatineChecked = dailyCheck?.creatineTaken ?: false,
                sleepChecked = dailyCheck?.sleepCompleted ?: false
            )
        }
    }
}
