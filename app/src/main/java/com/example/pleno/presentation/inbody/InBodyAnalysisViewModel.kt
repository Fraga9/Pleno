package com.example.pleno.presentation.inbody

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pleno.domain.usecase.metrics.GenerateInBodyInsightsUseCase
import com.example.pleno.domain.usecase.metrics.GetInBodyComparisonUseCase
import com.example.pleno.domain.usecase.metrics.GetInBodyHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel para la pantalla de Análisis InBody
 * Combina historial completo, comparación e insights
 */
@HiltViewModel
class InBodyAnalysisViewModel @Inject constructor(
    private val getInBodyHistoryUseCase: GetInBodyHistoryUseCase,
    private val getInBodyComparisonUseCase: GetInBodyComparisonUseCase,
    private val generateInBodyInsightsUseCase: GenerateInBodyInsightsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(InBodyAnalysisState())
    val state: StateFlow<InBodyAnalysisState> = _state.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                getInBodyHistoryUseCase(limit = Int.MAX_VALUE), // Todos los registros
                getInBodyComparisonUseCase()
            ) { logs, comparison ->
                Pair(logs, comparison)
            }
                .catch { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Error al cargar datos: ${e.message}"
                        )
                    }
                }
                .collect { (logs, comparison) ->
                    val insights = generateInBodyInsightsUseCase(comparison)

                    _state.update {
                        it.copy(
                            allLogs = logs,
                            comparison = comparison,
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
