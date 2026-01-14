package com.example.pleno.presentation.export

import com.example.pleno.domain.model.DailySummary

/**
 * Estado de la pantalla de Exportación
 */
data class ExportState(
    // Resumen del día actual
    val dailySummary: DailySummary? = null,
    val clipboardText: String? = null,

    // Estados de exportación
    val isLoading: Boolean = false,
    val isExporting: Boolean = false,
    val exportProgress: String? = null,

    // Resultado de la última exportación
    val lastExportPath: String? = null,
    val lastExportType: ExportType? = null,

    // Mensajes
    val successMessage: String? = null,
    val error: String? = null,

    // Diálogos
    val showDateRangeDialog: Boolean = false,
    val showExportOptionsDialog: Boolean = false,

    // Rango de fechas para export
    val startDate: String = "",
    val endDate: String = ""
)

/**
 * Tipos de exportación disponibles
 */
enum class ExportType {
    DAILY_SUMMARY,      // Resumen del día copiable
    ALL_JSON,           // Toda la base de datos en JSON
    MEALS_JSON,         // Solo comidas frecuentes
    WORKOUTS_JSON,      // Solo rutinas y ejercicios
    METRICS_JSON,       // Solo métricas (peso, journal, InBody)
    NUTRITION_CSV,      // Logs de nutrición en CSV
    WORKOUTS_CSV        // Logs de entrenamientos en CSV
}
