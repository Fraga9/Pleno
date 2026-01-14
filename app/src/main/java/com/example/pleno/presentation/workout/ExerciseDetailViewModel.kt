package com.example.pleno.presentation.workout

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pleno.domain.model.ExerciseSet
import com.example.pleno.domain.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class ExerciseDetailViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val exerciseId: Long = checkNotNull(savedStateHandle["exerciseId"])
    private val today = LocalDate.now().toString() // "yyyy-MM-dd"

    private val _state = MutableStateFlow(ExerciseDetailState(exerciseId = exerciseId))
    val state: StateFlow<ExerciseDetailState> = _state.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            // 1. Cargar nombre del ejercicio
            val exercise = workoutRepository.getExerciseById(exerciseId)
            val exerciseName = exercise?.name ?: "Ejercicio desconocido"
            
            _state.update { it.copy(exerciseName = exerciseName) }

            // 2. Cargar Ghost Data (último entrenamiento)
            try {
                val ghostData = workoutRepository.getGhostData(exerciseId)
                _state.update { it.copy(ghostData = ghostData) }
            } catch (e: Exception) {
                // Si falla el ghost data, no bloqueamos la UI, solo lo logueamos o ignoramos
                e.printStackTrace()
            }

            // 3. Suscribirse a los sets de hoy
            workoutRepository.getSetsForExerciseOnDate(exerciseId, today)
                .catch { e ->
                    _state.update { it.copy(
                        isLoading = false,
                        error = "Error al cargar sets: ${e.message}"
                    )}
                }
                .collect { sets ->
                    _state.update { it.copy(
                        todaySets = sets,
                        isLoading = false
                    )}
                }
        }
    }

    fun addSet(weightKg: Double, reps: Int, rpe: Int?, notes: String?) {
        viewModelScope.launch {
            try {
                // Calcular el siguiente setNumber
                val nextSetNumber = (_state.value.todaySets.maxOfOrNull { it.setNumber } ?: 0) + 1

                val newSet = ExerciseSet(
                    id = 0, // Auto-generated
                    exerciseId = exerciseId,
                    date = today,
                    timestamp = System.currentTimeMillis(),
                    setNumber = nextSetNumber,
                    weightKg = weightKg,
                    reps = reps,
                    rpe = rpe ?: 0,
                    notes = notes
                )

                workoutRepository.saveExerciseSet(newSet)
                // Flow se actualizará automáticamente
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al guardar set: ${e.message}") }
            }
        }
    }

    fun deleteSet(setId: Long) {
        viewModelScope.launch {
            try {
                workoutRepository.deleteSet(setId)
                // Flow se actualizará automáticamente
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al eliminar set: ${e.message}") }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
