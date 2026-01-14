package com.example.pleno.presentation.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pleno.domain.model.FrequentMeal
import com.example.pleno.domain.repository.MealRepository
import com.example.pleno.domain.usecase.meal.LogMealUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/**
 * ViewModel de Nutrición
 * Gestiona comidas frecuentes y logs del día
 */
@HiltViewModel
class NutritionViewModel @Inject constructor(
    private val mealRepository: MealRepository,
    private val logMealUseCase: LogMealUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(NutritionState())
    val state: StateFlow<NutritionState> = _state.asStateFlow()

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val currentDate: String
        get() = LocalDate.now().format(dateFormatter)

    init {
        loadNutritionData()
    }

    /**
     * Carga datos de nutrición del día
     */
    private fun loadNutritionData() {
        viewModelScope.launch {
            combine(
                mealRepository.getAllFrequentMeals(),
                mealRepository.getMealLogsForDate(currentDate),
                mealRepository.getDailyNutrition(currentDate)
            ) { frequentMeals, mealLogs, nutrition ->
                Triple(frequentMeals, mealLogs, nutrition)
            }
                .catch { e ->
                    _state.update { it.copy(
                        isLoading = false,
                        error = "Error al cargar datos: ${e.message}"
                    )}
                }
                .collect { (frequentMeals, mealLogs, nutrition) ->
                    _state.update { it.copy(
                        frequentMeals = frequentMeals,
                        todayMealLogs = mealLogs,
                        dailyNutrition = nutrition,
                        isLoading = false,
                        error = null
                    )}
                }
        }
    }

    // ========== Frequent Meals CRUD ==========

    /**
     * Muestra el diálogo para agregar nueva comida frecuente
     */
    fun showAddMealDialog() {
        _state.update { it.copy(
            showAddMealDialog = true,
            editingMeal = null
        )}
    }

    /**
     * Muestra el diálogo para editar comida frecuente
     */
    fun showEditMealDialog(meal: FrequentMeal) {
        _state.update { it.copy(
            showAddMealDialog = true,
            editingMeal = meal
        )}
    }

    /**
     * Cierra el diálogo de agregar/editar comida
     */
    fun dismissAddMealDialog() {
        _state.update { it.copy(
            showAddMealDialog = false,
            editingMeal = null
        )}
    }

    /**
     * Guarda una comida frecuente (nueva o editada)
     */
    fun saveFrequentMeal(
        name: String,
        calories: Int,
        protein: Double,
        carbs: Double,
        fat: Double
    ) {
        viewModelScope.launch {
            try {
                val editingMeal = _state.value.editingMeal

                if (editingMeal != null) {
                    // Actualizar existente
                    mealRepository.updateFrequentMeal(
                        editingMeal.copy(
                            name = name,
                            calories = calories,
                            proteinGrams = protein,
                            carbsGrams = carbs,
                            fatGrams = fat
                        )
                    )
                } else {
                    // Crear nueva
                    mealRepository.saveFrequentMeal(
                        FrequentMeal(
                            id = 0,
                            name = name,
                            calories = calories,
                            proteinGrams = protein,
                            carbsGrams = carbs,
                            fatGrams = fat,
                            isFavorite = false,
                            createdAt = System.currentTimeMillis()
                        )
                    )
                }

                dismissAddMealDialog()
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al guardar comida: ${e.message}") }
            }
        }
    }

    /**
     * Elimina una comida frecuente
     */
    fun deleteFrequentMeal(meal: FrequentMeal) {
        viewModelScope.launch {
            try {
                mealRepository.deleteFrequentMeal(meal)
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al eliminar comida: ${e.message}") }
            }
        }
    }

    /**
     * Toggle favorito de comida frecuente
     */
    fun toggleFavorite(meal: FrequentMeal) {
        viewModelScope.launch {
            try {
                mealRepository.toggleFavorite(meal.id, !meal.isFavorite)
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al actualizar favorito: ${e.message}") }
            }
        }
    }

    // ========== Meal Logging ==========

    /**
     * Registra una comida frecuente con multiplicador de porción
     *
     * @param frequentMealId ID de la comida frecuente
     * @param multiplier Multiplicador de porción (0.5 = mitad, 1.0 = completa, 2.0 = doble)
     */
    fun logFrequentMeal(frequentMealId: Long, multiplier: Double = 1.0) {
        viewModelScope.launch {
            try {
                logMealUseCase.logFrequentMeal(
                    frequentMealId = frequentMealId,
                    date = currentDate,
                    servingMultiplier = multiplier
                )
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al registrar comida: ${e.message}") }
            }
        }
    }

    /**
     * Muestra el diálogo de comida extra
     */
    fun showExtraMealDialog() {
        _state.update { it.copy(showExtraMealDialog = true) }
    }

    /**
     * Cierra el diálogo de comida extra
     */
    fun dismissExtraMealDialog() {
        _state.update { it.copy(showExtraMealDialog = false) }
    }

    /**
     * Registra una comida "extra" (ad-hoc, sin guardar en frecuentes)
     *
     * @param name Nombre de la comida
     * @param calories Calorías totales
     * @param protein Gramos de proteína
     * @param carbs Gramos de carbohidratos
     * @param fat Gramos de grasa
     * @param notes Notas opcionales
     * @param source Fuente: "manual", "ai_text", "ai_photo"
     * @param aiConfidence Confianza AI (0.0-1.0) si es generado por IA
     */
    fun logExtraMeal(
        name: String,
        calories: Int,
        protein: Double,
        carbs: Double,
        fat: Double,
        notes: String?,
        source: String = "manual",
        aiConfidence: Float? = null
    ) {
        viewModelScope.launch {
            try {
                logMealUseCase.logExtraMeal(
                    name = name,
                    calories = calories,
                    protein = protein,
                    carbs = carbs,
                    fat = fat,
                    date = currentDate,
                    notes = notes,
                    source = source,
                    aiConfidence = aiConfidence
                )
                dismissExtraMealDialog()
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al registrar comida extra: ${e.message}") }
            }
        }
    }

    /**
     * Elimina un log de comida del día
     */
    fun deleteMealLog(logId: Long) {
        viewModelScope.launch {
            try {
                mealRepository.deleteMealLog(logId)
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al eliminar log: ${e.message}") }
            }
        }
    }

    /**
     * Limpia el error
     */
    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    /**
     * Recarga los datos (pull to refresh)
     */
    fun refresh() {
        _state.update { it.copy(isLoading = true) }
        loadNutritionData()
    }
}
