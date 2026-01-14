package com.example.pleno.presentation.workout

import com.example.pleno.domain.model.ExerciseSet
import com.example.pleno.domain.model.GhostData

/**
 * Estado de la pantalla de Detalle de Ejercicio
 */
data class ExerciseDetailState(
    val exerciseId: Long = 0,
    val exerciseName: String = "",
    val ghostData: GhostData? = null,
    val todaySets: List<ExerciseSet> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)
