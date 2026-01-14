package com.example.pleno.presentation.workout

import com.example.pleno.domain.model.GhostData
import com.example.pleno.domain.model.WorkoutRoutine

/**
 * Estado de la pantalla de Entrenamiento
 */
data class WorkoutState(
    val activeRoutines: List<WorkoutRoutine> = emptyList(),
    val selectedRoutineId: Long? = null,
    val isLoading: Boolean = true,
    val showAddRoutineDialog: Boolean = false,
    val error: String? = null
)
