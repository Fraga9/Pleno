package com.example.pleno.presentation.export

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pleno.domain.usecase.export.ExportDatabaseUseCase
import com.example.pleno.domain.usecase.export.ExportToCsvUseCase
import com.example.pleno.domain.usecase.export.GetDailySummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/**
 * ViewModel de la pantalla de Exportación
 * Gestiona la generación de resúmenes y exportación de datos
 */
@HiltViewModel
class ExportViewModel @Inject constructor(
    private val getDailySummaryUseCase: GetDailySummaryUseCase,
    private val exportDatabaseUseCase: ExportDatabaseUseCase,
    private val exportToCsvUseCase: ExportToCsvUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(ExportState())
    val state: StateFlow<ExportState> = _state.asStateFlow()

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val currentDate: String
        get() = LocalDate.now().format(dateFormatter)

    init {
        loadDailySummary()
    }

    /**
     * Carga el resumen del día actual
     */
    private fun loadDailySummary() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val summary = getDailySummaryUseCase(currentDate)
                _state.update { it.copy(
                    dailySummary = summary,
                    clipboardText = summary.toClipboardFormat(),
                    isLoading = false
                )}
            } catch (e: Exception) {
                _state.update { it.copy(
                    isLoading = false,
                    error = "Error al cargar resumen: ${e.message}"
                )}
            }
        }
    }

    /**
     * Copia el resumen del día al portapapeles
     */
    fun copyDailySummary() {
        val clipboardText = _state.value.clipboardText ?: return

        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Resumen del día", clipboardText)
        clipboard.setPrimaryClip(clip)

        _state.update { it.copy(successMessage = "✓ Resumen copiado al portapapeles") }
    }

    /**
     * Exporta toda la base de datos a JSON
     */
    fun exportAllToJson() {
        viewModelScope.launch {
            _state.update { it.copy(isExporting = true, exportProgress = "Exportando datos...") }
            try {
                val json = exportDatabaseUseCase.exportAll()
                val fileName = "pleno_backup_${currentDate}.json"
                saveToDownloads(fileName, json, "application/json")

                _state.update { it.copy(
                    isExporting = false,
                    exportProgress = null,
                    lastExportType = ExportType.ALL_JSON,
                    successMessage = "✓ Backup exportado a Descargas: $fileName"
                )}
            } catch (e: Exception) {
                _state.update { it.copy(
                    isExporting = false,
                    exportProgress = null,
                    error = "Error al exportar: ${e.message}"
                )}
            }
        }
    }

    /**
     * Exporta comidas frecuentes a JSON
     */
    fun exportMealsToJson() {
        viewModelScope.launch {
            _state.update { it.copy(isExporting = true, exportProgress = "Exportando comidas...") }
            try {
                val json = exportDatabaseUseCase.exportMeals()
                val fileName = "pleno_meals_${currentDate}.json"
                saveToDownloads(fileName, json, "application/json")

                _state.update { it.copy(
                    isExporting = false,
                    exportProgress = null,
                    lastExportType = ExportType.MEALS_JSON,
                    successMessage = "✓ Comidas exportadas a Descargas: $fileName"
                )}
            } catch (e: Exception) {
                _state.update { it.copy(
                    isExporting = false,
                    exportProgress = null,
                    error = "Error al exportar comidas: ${e.message}"
                )}
            }
        }
    }

    /**
     * Exporta rutinas y ejercicios a JSON
     */
    fun exportWorkoutsToJson() {
        viewModelScope.launch {
            _state.update { it.copy(isExporting = true, exportProgress = "Exportando rutinas...") }
            try {
                val json = exportDatabaseUseCase.exportWorkouts()
                val fileName = "pleno_workouts_${currentDate}.json"
                saveToDownloads(fileName, json, "application/json")

                _state.update { it.copy(
                    isExporting = false,
                    exportProgress = null,
                    lastExportType = ExportType.WORKOUTS_JSON,
                    successMessage = "✓ Rutinas exportadas a Descargas: $fileName"
                )}
            } catch (e: Exception) {
                _state.update { it.copy(
                    isExporting = false,
                    exportProgress = null,
                    error = "Error al exportar rutinas: ${e.message}"
                )}
            }
        }
    }

    /**
     * Exporta métricas a JSON
     */
    fun exportMetricsToJson() {
        viewModelScope.launch {
            _state.update { it.copy(isExporting = true, exportProgress = "Exportando métricas...") }
            try {
                val json = exportDatabaseUseCase.exportMetrics()
                val fileName = "pleno_metrics_${currentDate}.json"
                saveToDownloads(fileName, json, "application/json")

                _state.update { it.copy(
                    isExporting = false,
                    exportProgress = null,
                    lastExportType = ExportType.METRICS_JSON,
                    successMessage = "✓ Métricas exportadas a Descargas: $fileName"
                )}
            } catch (e: Exception) {
                _state.update { it.copy(
                    isExporting = false,
                    exportProgress = null,
                    error = "Error al exportar métricas: ${e.message}"
                )}
            }
        }
    }

    /**
     * Exporta nutrición a CSV (últimos 30 días)
     */
    fun exportNutritionToCsv() {
        viewModelScope.launch {
            _state.update { it.copy(isExporting = true, exportProgress = "Generando CSV de nutrición...") }
            try {
                val endDate = currentDate
                val startDate = LocalDate.now().minusDays(30).format(dateFormatter)

                val csv = exportToCsvUseCase.exportNutrition(startDate, endDate)
                val fileName = "pleno_nutrition_${currentDate}.csv"
                saveToDownloads(fileName, csv, "text/csv")

                _state.update { it.copy(
                    isExporting = false,
                    exportProgress = null,
                    lastExportType = ExportType.NUTRITION_CSV,
                    successMessage = "✓ Nutrición (30 días) exportada a Descargas: $fileName"
                )}
            } catch (e: Exception) {
                _state.update { it.copy(
                    isExporting = false,
                    exportProgress = null,
                    error = "Error al exportar nutrición: ${e.message}"
                )}
            }
        }
    }

    /**
     * Guarda un archivo en la carpeta de Descargas
     */
    private fun saveToDownloads(fileName: String, content: String, mimeType: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ usa MediaStore
            val contentValues = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }

            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)

            uri?.let {
                resolver.openOutputStream(it)?.use { outputStream ->
                    outputStream.write(content.toByteArray())
                }

                contentValues.clear()
                contentValues.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            }
        } else {
            // Android 9 y anteriores usa acceso directo
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadsDir, fileName)
            FileOutputStream(file).use { it.write(content.toByteArray()) }
        }
    }

    /**
     * Limpia el mensaje de éxito
     */
    fun clearSuccessMessage() {
        _state.update { it.copy(successMessage = null) }
    }

    /**
     * Limpia el error
     */
    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    /**
     * Refresca el resumen del día
     */
    fun refreshSummary() {
        loadDailySummary()
    }
}
