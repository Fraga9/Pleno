package com.example.pleno.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.pleno.data.local.entity.ExerciseEntity
import com.example.pleno.data.local.entity.ExerciseSetEntity
import com.example.pleno.data.local.entity.WorkoutRoutineEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO para Entrenamiento
 * Maneja rutinas, ejercicios y sets
 * INCLUYE queries críticas para el feature "Ghost"
 */
@Dao
interface WorkoutDao {

    // ========== Workout Routines ==========

    /**
     * Obtener todas las rutinas activas
     */
    @Query("SELECT * FROM workout_routines WHERE isActive = 1 ORDER BY orderIndex ASC")
    fun getActiveRoutines(): Flow<List<WorkoutRoutineEntity>>

    /**
     * Obtener rutina por ID
     */
    @Query("SELECT * FROM workout_routines WHERE id = :routineId")
    suspend fun getRoutineById(routineId: Long): WorkoutRoutineEntity?

    /**
     * Insertar rutina
     */
    @Insert
    suspend fun insertRoutine(routine: WorkoutRoutineEntity): Long

    /**
     * Actualizar rutina
     */
    @Update
    suspend fun updateRoutine(routine: WorkoutRoutineEntity)

    /**
     * Eliminar rutina (cascade elimina ejercicios y sets)
     */
    @Delete
    suspend fun deleteRoutine(routine: WorkoutRoutineEntity)

    // ========== Exercises ==========

    /**
     * Obtener ejercicios de una rutina
     */
    @Query("SELECT * FROM exercises WHERE routineId = :routineId ORDER BY orderIndex ASC")
    fun getExercisesForRoutine(routineId: Long): Flow<List<ExerciseEntity>>

    /**
     * Obtener ejercicio por ID
     */
    @Query("SELECT * FROM exercises WHERE id = :exerciseId")
    suspend fun getExerciseById(exerciseId: Long): ExerciseEntity?

    /**
     * Insertar ejercicio
     */
    @Insert
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    /**
     * Actualizar ejercicio
     */
    @Update
    suspend fun updateExercise(exercise: ExerciseEntity)

    /**
     * Eliminar ejercicio
     */
    @Delete
    suspend fun deleteExercise(exercise: ExerciseEntity)

    // ========== Exercise Sets ==========

    /**
     * Insertar set de ejercicio
     */
    @Insert
    suspend fun insertExerciseSet(set: ExerciseSetEntity)

    /**
     * Obtener sets de un ejercicio en una fecha específica
     * Ordenados por setNumber (1, 2, 3...)
     */
    @Query("""
        SELECT * FROM exercise_sets
        WHERE exerciseId = :exerciseId AND date = :date
        ORDER BY setNumber ASC
    """)
    fun getSetsForExerciseOnDate(exerciseId: Long, date: String): Flow<List<ExerciseSetEntity>>

    /**
     * Eliminar set
     */
    @Query("DELETE FROM exercise_sets WHERE id = :setId")
    suspend fun deleteSet(setId: Long)

    // ========== GHOST FEATURE QUERIES ⭐ ==========

    /**
     * ⭐ GHOST FEATURE - Obtener el último set registrado de un ejercicio
     * Usado para mostrar "Última vez: 110kg x 10 reps"
     */
    @Query("""
        SELECT * FROM exercise_sets
        WHERE exerciseId = :exerciseId
        ORDER BY date DESC, timestamp DESC
        LIMIT 1
    """)
    suspend fun getLastSetForExercise(exerciseId: Long): ExerciseSetEntity?

    /**
     * ⭐ GHOST FEATURE - Obtener TODOS los sets de la última sesión de un ejercicio
     * Esta es la query CRÍTICA para mostrar el banner de Ghost Data
     *
     * Ejemplo de uso:
     * Usuario abre "Leg Press" → Query obtiene TODOS los sets de la última vez que hizo Leg Press
     * Resultado: [Set 1: 110kg x 10, Set 2: 110kg x 8, Set 3: 105kg x 9]
     */
    @Query("""
        SELECT * FROM exercise_sets
        WHERE exerciseId = :exerciseId
          AND date = (
            SELECT date FROM exercise_sets
            WHERE exerciseId = :exerciseId
            ORDER BY date DESC
            LIMIT 1
          )
        ORDER BY setNumber ASC
    """)
    suspend fun getLastSessionSets(exerciseId: Long): List<ExerciseSetEntity>

    /**
     * Obtener historial de un ejercicio (últimas N sesiones)
     * Para ver progresión a lo largo del tiempo
     */
    @Query("""
        SELECT * FROM exercise_sets
        WHERE exerciseId = :exerciseId
        ORDER BY date DESC, setNumber ASC
        LIMIT :limit
    """)
    fun getExerciseHistory(exerciseId: Long, limit: Int = 50): Flow<List<ExerciseSetEntity>>

    /**
     * Obtener todas las fechas únicas en las que se hizo un ejercicio
     * Para mostrar calendario de entrenamientos
     */
    @Query("""
        SELECT DISTINCT date FROM exercise_sets
        WHERE exerciseId = :exerciseId
        ORDER BY date DESC
    """)
    fun getExerciseDates(exerciseId: Long): Flow<List<String>>
}
