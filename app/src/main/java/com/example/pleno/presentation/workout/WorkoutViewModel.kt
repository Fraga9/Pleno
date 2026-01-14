package com.example.pleno.presentation.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pleno.domain.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.example.pleno.domain.model.WorkoutRoutine
import kotlinx.coroutines.flow.first

/**
 * ViewModel de Entrenamiento
 * Gestiona rutinas activas y navegación a detalles
 */
@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    private val _state = MutableStateFlow(WorkoutState())
    val state: StateFlow<WorkoutState> = _state.asStateFlow()

    init {
        loadRoutines()
    }

    /**
     * Carga rutinas activas del usuario
     */
    private fun loadRoutines() {
        viewModelScope.launch {
            workoutRepository.getActiveRoutines()
                .catch { e ->
                    _state.update { it.copy(
                        isLoading = false,
                        error = "Error al cargar rutinas: ${e.message}"
                    )}
                }
                .collect { routines ->
                    // Para cada rutina, obtener el conteo de ejercicios
                    // Nota: En una app real esto se haría en el DAO con un JOIN para eficiencia,
                    // pero para el MVP lo haremos aquí para mantener la simplicidad.
                    _state.update { it.copy(
                        activeRoutines = routines,
                        isLoading = false,
                        error = null
                    )}
                }
        }
    }

    /**
     * Elimina una rutina
     */
    fun deleteRoutine(routine: WorkoutRoutine) {
        viewModelScope.launch {
            try {
                workoutRepository.deleteRoutine(routine)
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al eliminar rutina: ${e.message}") }
            }
        }
    }

    /**
     * Guarda una nueva rutina
     */
    fun saveRoutine(name: String, description: String) {
        viewModelScope.launch {
            try {
                val nextOrderIndex = _state.value.activeRoutines.size
                val newRoutine = WorkoutRoutine(
                    name = name,
                    description = description.ifBlank { null },
                    orderIndex = nextOrderIndex
                )
                workoutRepository.saveRoutine(newRoutine)
                dismissAddRoutineDialog()
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al guardar rutina: ${e.message}") }
            }
        }
    }

    /**
     * Muestra el diálogo para agregar nueva rutina
     */
    fun showAddRoutineDialog() {
        _state.update { it.copy(showAddRoutineDialog = true) }
    }

    /**
     * Cierra el diálogo de agregar rutina
     */
    fun dismissAddRoutineDialog() {
        _state.update { it.copy(showAddRoutineDialog = false) }
    }

    /**
     * Limpia el error
     */
    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    /**
     * Recarga los datos
     */
    fun refresh() {
        _state.update { it.copy(isLoading = true) }
        loadRoutines()
    }
}
