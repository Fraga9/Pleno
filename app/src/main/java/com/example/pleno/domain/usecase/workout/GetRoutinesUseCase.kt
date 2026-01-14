package com.example.pleno.domain.usecase.workout

import com.example.pleno.domain.model.WorkoutRoutine
import com.example.pleno.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use Case: Obtener rutinas activas
 */
class GetRoutinesUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository
) {
    operator fun invoke(): Flow<List<WorkoutRoutine>> {
        return workoutRepository.getActiveRoutines()
    }
}
