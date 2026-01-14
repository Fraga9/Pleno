package com.example.pleno.presentation.metrics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pleno.domain.usecase.metrics.GetInBodyHistoryUseCase
import com.example.pleno.domain.usecase.metrics.GetJournalEntryUseCase
import com.example.pleno.domain.usecase.metrics.GetWeightHistoryUseCase
import com.example.pleno.domain.usecase.metrics.SaveInBodyLogUseCase
import com.example.pleno.domain.usecase.metrics.SaveJournalEntryUseCase
import com.example.pleno.domain.usecase.metrics.SaveWeightLogUseCase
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

@HiltViewModel
class MetricsViewModel @Inject constructor(
    private val getWeightHistoryUseCase: GetWeightHistoryUseCase,
    private val saveWeightLogUseCase: SaveWeightLogUseCase,
    private val getJournalEntryUseCase: GetJournalEntryUseCase,
    private val saveJournalEntryUseCase: SaveJournalEntryUseCase,
    private val getInBodyHistoryUseCase: GetInBodyHistoryUseCase,
    private val saveInBodyLogUseCase: SaveInBodyLogUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MetricsState())
    val state: StateFlow<MetricsState> = _state.asStateFlow()

    private val today = LocalDate.now().toString()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                getWeightHistoryUseCase(limit = 30),
                getJournalEntryUseCase(today),
                getInBodyHistoryUseCase(limit = 12)
            ) { weights, journal, inBodyLogs ->
                Triple(weights, journal, inBodyLogs)
            }
                .catch { e ->
                    _state.update { it.copy(isLoading = false, error = "Error al cargar métricas: ${e.message}") }
                }
                .collect { (weights, journal, inBodyLogs) ->
                    // Encontrar peso de hoy si existe
                    val todayWeight = weights.find { it.date == today }?.weightKg
                    
                    _state.update { it.copy(
                        weightHistory = weights,
                        currentWeight = todayWeight,
                        journalEntry = journal,
                        recentInBodyLogs = inBodyLogs,
                        isLoading = false,
                        error = null
                    )}
                }
        }
    }

    fun saveWeight(weight: Double) {
        viewModelScope.launch {
            try {
                saveWeightLogUseCase(weight, today)
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al guardar peso: ${e.message}") }
            }
        }
    }

    fun saveJournal(content: String) {
        viewModelScope.launch {
            try {
                saveJournalEntryUseCase(today, content)
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al guardar diario: ${e.message}") }
            }
        }
    }

    fun saveInBody(
        weight: Double,
        muscle: Double,
        fatPercent: Double,
        waterLiters: Double,
        bmr: Int
    ) {
        viewModelScope.launch {
            try {
                saveInBodyLogUseCase(today, weight, muscle, fatPercent, waterLiters, bmr)
                dismissInBodyDialog()
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al guardar InBody: ${e.message}") }
            }
        }
    }

    fun showInBodyDialog() {
        _state.update { it.copy(showInBodyDialog = true) }
    }

    fun dismissInBodyDialog() {
        _state.update { it.copy(showInBodyDialog = false) }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
