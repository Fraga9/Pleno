package com.example.pleno.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pleno.domain.repository.DashboardRepository
import com.example.pleno.domain.usecase.dashboard.GetDailyProgressUseCase
import com.example.pleno.domain.usecase.preferences.InitializeUserPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/**
 * ViewModel del Dashboard
 * Gestiona el estado y las acciones del usuario
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getDailyProgressUseCase: GetDailyProgressUseCase,
    private val dashboardRepository: DashboardRepository,
    private val initializeUserPreferencesUseCase: InitializeUserPreferencesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val currentDate: String
        get() = LocalDate.now().format(dateFormatter)

    init {
        // Inicializar/sincronizar preferencias del usuario antes de cargar datos
        initializeUserPreferences()
        loadDashboardData()
    }

    /**
     * Inicializa o sincroniza las preferencias del usuario
     * Se ejecuta automáticamente al abrir la app
     */
    private fun initializeUserPreferences() {
        viewModelScope.launch {
            try {
                initializeUserPreferencesUseCase()
                // Si se inicializaron/corrigieron, no mostramos mensaje al usuario
                // Se hace silenciosamente en background
            } catch (e: Exception) {
                // Error silencioso - no afecta la experiencia del usuario
                // Las preferencias usarán defaults si hay algún problema
            }
        }
    }

    /**
     * Carga los datos del dashboard
     */
    private fun loadDashboardData() {
        viewModelScope.launch {
            getDailyProgressUseCase(currentDate)
                .catch { e ->
                    _state.update { it.copy(
                        isLoading = false,
                        error = "Error al cargar datos: ${e.message}"
                    )}
                }
                .collect { dailyProgress ->
                    _state.update { it.copy(
                        dailyProgress = dailyProgress,
                        isLoading = false,
                        error = null
                    )}
                }
        }
    }

    // ========== Water Actions ==========

    /**
     * Agrega 250ml de agua
     */
    fun addWater() {
        viewModelScope.launch {
            try {
                dashboardRepository.addWater(currentDate, 250)
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al agregar agua: ${e.message}") }
            }
        }
    }

    /**
     * Elimina el último registro de agua (undo)
     */
    fun removeLastWater() {
        viewModelScope.launch {
            try {
                dashboardRepository.removeLastWater(currentDate)
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al eliminar agua: ${e.message}") }
            }
        }
    }

    // ========== Checklist Actions ==========

    /**
     * Toggle creatina
     */
    fun toggleCreatine() {
        val currentValue = _state.value.dailyProgress.creatineChecked
        viewModelScope.launch {
            try {
                dashboardRepository.updateCreatine(currentDate, !currentValue)
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al actualizar creatina: ${e.message}") }
            }
        }
    }

    /**
     * Toggle sueño
     */
    fun toggleSleep() {
        val currentValue = _state.value.dailyProgress.sleepChecked
        viewModelScope.launch {
            try {
                dashboardRepository.updateSleep(currentDate, !currentValue)
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al actualizar sueño: ${e.message}") }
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
        loadDashboardData()
    }
}
