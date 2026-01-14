package com.example.pleno.presentation.components

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pleno.domain.usecase.meal.GetAICaloriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Modo de entrada para ExtraMealDialog
 */
enum class InputMode {
    DESCRIBE,  // Modo AI: Describe en texto natural
    MANUAL     // Modo Manual: Ingresa valores manualmente
}

/**
 * Estado del diálogo de Extra Meal
 */
data class ExtraMealDialogState(
    val inputMode: InputMode = InputMode.DESCRIBE,
    val description: String = "",
    val name: String = "",
    val calories: String = "",
    val protein: String = "",
    val carbs: String = "",
    val fat: String = "",
    val notes: String = "",
    val isAnalyzing: Boolean = false,
    val aiError: String? = null,
    val aiConfidence: Float? = null,
    val hasAIResults: Boolean = false
)

/**
 * ViewModel para ExtraMealDialog
 * Maneja análisis con IA y entrada manual
 */
@HiltViewModel
class ExtraMealDialogViewModel @Inject constructor(
    private val getAICaloriesUseCase: GetAICaloriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExtraMealDialogState())
    val uiState: StateFlow<ExtraMealDialogState> = _uiState.asStateFlow()

    fun setInputMode(mode: InputMode) {
        _uiState.update { it.copy(inputMode = mode) }
    }

    fun setDescription(value: String) {
        _uiState.update { it.copy(description = value) }
    }

    fun setName(value: String) {
        _uiState.update { it.copy(name = value) }
    }

    fun setCalories(value: String) {
        _uiState.update { it.copy(calories = value) }
    }

    fun setProtein(value: String) {
        _uiState.update { it.copy(protein = value) }
    }

    fun setCarbs(value: String) {
        _uiState.update { it.copy(carbs = value) }
    }

    fun setFat(value: String) {
        _uiState.update { it.copy(fat = value) }
    }

    fun setNotes(value: String) {
        _uiState.update { it.copy(notes = value) }
    }

    /**
     * Resetea el estado del diálogo a valores iniciales
     */
    fun resetState() {
        _uiState.value = ExtraMealDialogState()
    }

    /**
     * Analiza la descripción con Gemini AI
     */
    fun analyzeWithAI() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true, aiError = null) }

            getAICaloriesUseCase(uiState.value.description)
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            isAnalyzing = false,
                            name = result.foodName,
                            calories = result.calories.toString(),
                            protein = result.protein.toString(),
                            carbs = result.carbs.toString(),
                            fat = result.fat.toString(),
                            notes = "Porción: ${result.servingSize}${result.servingUnit}",
                            aiConfidence = result.confidence,
                            hasAIResults = true,
                            aiError = null
                        )
                    }
                }
                .onFailure { error ->
                    // Log detallado del error para debugging
                    android.util.Log.e("ExtraMealDialog", "Error en análisis AI", error)

                    val errorMessage = when {
                        error.message?.contains("API key") == true ->
                            "API key inválida. Verifica tu configuración en local.properties"
                        error.message?.contains("network") == true || error.message?.contains("Unable to resolve host") == true ->
                            "Sin conexión a internet. Verifica tu red"
                        error.message?.contains("JSON") == true ->
                            "Error parseando respuesta de AI. Intenta reformular tu descripción"
                        error.message?.contains("400") == true ->
                            "Solicitud inválida. Verifica que Generative AI API esté habilitada"
                        error.message?.contains("403") == true ->
                            "API key sin permisos. Habilita Generative AI API en Google Cloud Console"
                        else ->
                            "Error: ${error.message ?: "Desconocido"}. Intenta modo manual"
                    }

                    _uiState.update {
                        it.copy(
                            isAnalyzing = false,
                            aiError = errorMessage
                        )
                    }
                }
        }
    }
}
