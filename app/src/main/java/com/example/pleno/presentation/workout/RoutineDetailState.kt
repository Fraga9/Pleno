package com.example.pleno.presentation.workout

import com.example.pleno.domain.model.Exercise

/**
 * Estado de la pantalla de Detalle de Rutina
 */
data class RoutineDetailState(
    val routineId: Long = 0,
    val routineName: String = "",
    val exercises: List<Exercise> = emptyList(),
    val showAddExerciseDialog: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
)
