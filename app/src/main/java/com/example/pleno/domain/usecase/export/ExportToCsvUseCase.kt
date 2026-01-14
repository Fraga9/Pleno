package com.example.pleno.domain.usecase.export

import com.example.pleno.domain.repository.ExportRepository
import javax.inject.Inject

/**
 * Use case para exportar datos a CSV
 * Útil para análisis en Excel/Python
 */
class ExportToCsvUseCase @Inject constructor(
    private val exportRepository: ExportRepository
) {
    /**
     * Exporta logs de nutrición a CSV
     */
    suspend fun exportNutrition(startDate: String, endDate: String): String {
        return exportRepository.exportNutritionToCsv(startDate, endDate)
    }

    /**
     * Exporta logs de entrenamiento a CSV
     */
    suspend fun exportWorkouts(startDate: String, endDate: String): String {
        return exportRepository.exportWorkoutsToCsv(startDate, endDate)
    }
}
