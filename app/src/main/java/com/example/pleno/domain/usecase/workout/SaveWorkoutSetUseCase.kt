package com.example.pleno.domain.usecase.workout

import com.example.pleno.domain.model.ExerciseSet
import com.example.pleno.domain.repository.WorkoutRepository
import java.time.LocalDate
import javax.inject.Inject

/**
 * Use Case para guardar un set de ejercicio
 * Calcula automáticamente el número de set si no se proporciona
 */
class SaveWorkoutSetUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository
) {
    /**
     * Guarda un set de ejercicio
     *
     * @param exerciseId ID del ejercicio
     * @param date Fecha del entrenamiento (por defecto hoy)
     * @param setNumber Número de set (si es null, se calcula automáticamente)
     * @param weightKg Peso en kilogramos
     * @param reps Repeticiones
     * @param rpe Rate of Perceived Exertion (1-10)
     * @param notes Notas opcionales
     */
    suspend operator fun invoke(
        exerciseId: Long,
        date: String = LocalDate.now().toString(),
        setNumber: Int? = null,
        weightKg: Double,
        reps: Int,
        rpe: Int,
        notes: String? = null
    ) {
        // Si no se proporciona setNumber, calcularlo basado en sets existentes del día
        val finalSetNumber = setNumber ?: run {
            // TODO: Implementar lógica para obtener el siguiente número de set
            // Por ahora, retornar 1
            1
        }

        val exerciseSet = ExerciseSet(
            exerciseId = exerciseId,
            date = date,
            setNumber = finalSetNumber,
            weightKg = weightKg,
            reps = reps,
            rpe = rpe.coerceIn(1, 10),  // Asegurar que RPE esté en rango 1-10
            notes = notes
        )

        workoutRepository.saveExerciseSet(exerciseSet)
    }
}
