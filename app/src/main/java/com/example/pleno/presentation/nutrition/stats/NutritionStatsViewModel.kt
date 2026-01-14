package com.example.pleno.presentation.nutrition.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pleno.domain.usecase.nutrition.GenerateNutritionInsightsUseCase
import com.example.pleno.domain.usecase.nutrition.GetNutritionPeriodStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel para la pantalla de Estadísticas de Nutrición
 * Gestiona período seleccionado, estadísticas e insights
 */
@HiltViewModel
class NutritionStatsViewModel @Inject constructor(
    private val getNutritionPeriodStatsUseCase: GetNutritionPeriodStatsUseCase,
    private val generateNutritionInsightsUseCase: GenerateNutritionInsightsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(NutritionStatsState())
    val state: StateFlow<NutritionStatsState> = _state.asStateFlow()

    init {
        loadStats()
    }

    fun selectPeriod(period: NutritionPeriod) {
        _state.update { it.copy(selectedPeriod = period, isLoading = true) }
        loadStats()
    }

    private fun loadStats() {
        viewModelScope.launch {
            val period = _state.value.selectedPeriod

            getNutritionPeriodStatsUseCase(days = period.days)
                .catch { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Error al cargar estadísticas: ${e.message}"
                        )
                    }
                }
                .collect { stats ->
                    val insights = generateNutritionInsightsUseCase(stats)

                    _state.update {
                        it.copy(
                            stats = stats,
                            insights = insights,
                            isLoading = false,
                            error = null
                        )
                    }
                }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
