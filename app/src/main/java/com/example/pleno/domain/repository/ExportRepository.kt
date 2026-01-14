package com.example.pleno.domain.repository

import com.example.pleno.domain.model.DailySummary
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio de Exportación
 * Define las operaciones para generar resúmenes y exportar datos
 */
interface ExportRepository {

    /**
     * Genera el resumen diario completo para una fecha
     * Combina datos de nutrición, entrenamiento, agua, checks y métricas
     */
    suspend fun getDailySummary(date: String): DailySummary

    /**
     * Obtiene resúmenes de un rango de fechas
     */
    suspend fun getDailySummaries(startDate: String, endDate: String): List<DailySummary>

    /**
     * Exporta toda la base de datos a JSON
     */
    suspend fun exportDatabaseToJson(): String

    /**
     * Exporta comidas frecuentes a JSON
     */
    suspend fun exportMealsToJson(): String

    /**
     * Exporta rutinas y ejercicios a JSON
     */
    suspend fun exportWorkoutsToJson(): String

    /**
     * Exporta métricas (peso, journal, InBody) a JSON
     */
    suspend fun exportMetricsToJson(): String

    /**
     * Exporta logs de nutrición de un rango de fechas a CSV
     */
    suspend fun exportNutritionToCsv(startDate: String, endDate: String): String

    /**
     * Exporta logs de entrenamiento de un rango de fechas a CSV
     */
    suspend fun exportWorkoutsToCsv(startDate: String, endDate: String): String
}
