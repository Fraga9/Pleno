package com.example.pleno.domain.repository

import com.example.pleno.domain.model.Exercise
import com.example.pleno.domain.model.ExerciseSet
import com.example.pleno.domain.model.GhostData
import com.example.pleno.domain.model.WorkoutRoutine
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio de Entrenamiento
 * Define las operaciones para rutinas, ejercicios y sets
 * INCLUYE métodos para el Ghost feature
 */
interface WorkoutRepository {

    // ========== Workout Routines ==========

    /**
     * Obtiene todas las rutinas activas
     */
    fun getActiveRoutines(): Flow<List<WorkoutRoutine>>

    /**
     * Obtiene una rutina por ID
     */
    suspend fun getRoutineById(routineId: Long): WorkoutRoutine?

    /**
     * Guarda una nueva rutina
     */
    suspend fun saveRoutine(routine: WorkoutRoutine): Long

    /**
     * Actualiza una rutina
     */
    suspend fun updateRoutine(routine: WorkoutRoutine)

    /**
     * Elimina una rutina (cascade elimina ejercicios y sets)
     */
    suspend fun deleteRoutine(routine: WorkoutRoutine)

    // ========== Exercises ==========

    /**
     * Obtiene ejercicios de una rutina
     */
    fun getExercisesForRoutine(routineId: Long): Flow<List<Exercise>>

    /**
     * Obtiene un ejercicio por ID
     */
    suspend fun getExerciseById(exerciseId: Long): Exercise?

    /**
     * Guarda un nuevo ejercicio
     */
    suspend fun saveExercise(exercise: Exercise): Long

    /**
     * Actualiza un ejercicio
     */
    suspend fun updateExercise(exercise: Exercise)

    /**
     * Elimina un ejercicio
     */
    suspend fun deleteExercise(exercise: Exercise)

    // ========== Exercise Sets ==========

    /**
     * Guarda un set de ejercicio
     */
    suspend fun saveExerciseSet(set: ExerciseSet)

    /**
     * Obtiene los sets de un ejercicio en una fecha
     */
    fun getSetsForExerciseOnDate(exerciseId: Long, date: String): Flow<List<ExerciseSet>>

    /**
     * Elimina un set
     */
    suspend fun deleteSet(setId: Long)

    // ========== GHOST FEATURE ⭐ ==========

    /**
     * ⭐ Obtiene los datos "fantasma" del último entrenamiento de un ejercicio
     * Esto es lo que se muestra en el GhostDataBanner
     *
     * Retorna null si el ejercicio nunca se ha hecho
     */
    suspend fun getGhostData(exerciseId: Long): GhostData?

    /**
     * Obtiene el último set registrado de un ejercicio
     */
    suspend fun getLastSet(exerciseId: Long): ExerciseSet?

    /**
     * Obtiene todos los sets de la última sesión
     */
    suspend fun getLastSessionSets(exerciseId: Long): List<ExerciseSet>

    // ========== History ==========

    /**
     * Obtiene el historial de un ejercicio (últimas N sesiones)
     */
    fun getExerciseHistory(exerciseId: Long, limit: Int = 50): Flow<List<ExerciseSet>>

    /**
     * Obtiene todas las fechas en las que se hizo un ejercicio
     */
    fun getExerciseDates(exerciseId: Long): Flow<List<String>>
}
