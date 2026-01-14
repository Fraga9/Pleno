package com.example.pleno.domain.usecase.export

import com.example.pleno.domain.repository.ExportRepository
import javax.inject.Inject

/**
 * Use case para exportar la base de datos completa
 * Genera un JSON con todos los datos de la app
 */
class ExportDatabaseUseCase @Inject constructor(
    private val exportRepository: ExportRepository
) {
    /**
     * Exporta toda la base de datos a JSON
     */
    suspend fun exportAll(): String {
        return exportRepository.exportDatabaseToJson()
    }

    /**
     * Exporta solo comidas frecuentes
     */
    suspend fun exportMeals(): String {
        return exportRepository.exportMealsToJson()
    }

    /**
     * Exporta solo rutinas y ejercicios
     */
    suspend fun exportWorkouts(): String {
        return exportRepository.exportWorkoutsToJson()
    }

    /**
     * Exporta solo métricas
     */
    suspend fun exportMetrics(): String {
        return exportRepository.exportMetricsToJson()
    }
}
