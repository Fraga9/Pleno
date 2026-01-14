package com.example.pleno.domain.usecase.workout

import com.example.pleno.domain.model.ExerciseSet
import com.example.pleno.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use Case: Obtener historial de un ejercicio
 */
class GetWorkoutHistoryUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository
) {
    operator fun invoke(exerciseId: Long, limit: Int = 50): Flow<List<ExerciseSet>> {
        return workoutRepository.getExerciseHistory(exerciseId, limit)
    }
}
