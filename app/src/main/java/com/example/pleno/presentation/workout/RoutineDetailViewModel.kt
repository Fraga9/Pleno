package com.example.pleno.presentation.workout

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pleno.domain.model.Exercise
import com.example.pleno.domain.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoutineDetailViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val routineId: Long = checkNotNull(savedStateHandle["routineId"])

    private val _state = MutableStateFlow(RoutineDetailState(routineId = routineId))
    val state: StateFlow<RoutineDetailState> = _state.asStateFlow()

    init {
        loadRoutineDetails()
    }

    private fun loadRoutineDetails() {
        viewModelScope.launch {
            // Cargar nombre de la rutina
            val routine = workoutRepository.getRoutineById(routineId)
            _state.update { it.copy(routineName = routine?.name ?: "Rutina desconocida") }

            // Cargar ejercicios
            workoutRepository.getExercisesForRoutine(routineId)
                .catch { e ->
                    _state.update { it.copy(
                        isLoading = false,
                        error = "Error al cargar ejercicios: ${e.message}"
                    )}
                }
                .collect { exercises ->
                    _state.update { it.copy(
                        exercises = exercises,
                        isLoading = false
                    )}
                }
        }
    }

    fun showAddExerciseDialog() {
        _state.update { it.copy(showAddExerciseDialog = true) }
    }

    fun dismissAddExerciseDialog() {
        _state.update { it.copy(showAddExerciseDialog = false) }
    }

    fun saveExercise(name: String, notes: String?) {
        viewModelScope.launch {
            try {
                val nextOrderIndex = _state.value.exercises.size
                val newExercise = Exercise(
                    routineId = routineId,
                    name = name,
                    orderIndex = nextOrderIndex,
                    notes = notes
                )
                workoutRepository.saveExercise(newExercise)
                dismissAddExerciseDialog()
            } catch (e: Exception) {
                _state.update { it.copy(error = "Error al guardar ejercicio: ${e.message}") }
            }
        }
    }
}
