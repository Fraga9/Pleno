package com.example.pleno.data.repository

import com.example.pleno.data.local.dao.WorkoutDao
import com.example.pleno.data.mapper.toDomain
import com.example.pleno.data.mapper.toEntity
import com.example.pleno.data.mapper.toGhostSet
import com.example.pleno.domain.model.Exercise
import com.example.pleno.domain.model.ExerciseSet
import com.example.pleno.domain.model.GhostData
import com.example.pleno.domain.model.WorkoutRoutine
import com.example.pleno.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Implementación del repositorio de Entrenamiento
 * Incluye la funcionalidad crítica de "Ghost Data"
 */
class WorkoutRepositoryImpl @Inject constructor(
    private val workoutDao: WorkoutDao
) : WorkoutRepository {

    // ========== Workout Routines ==========

    override fun getActiveRoutines(): Flow<List<WorkoutRoutine>> {
        return workoutDao.getActiveRoutines().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getRoutineById(routineId: Long): WorkoutRoutine? {
        return workoutDao.getRoutineById(routineId)?.toDomain()
    }

    override suspend fun saveRoutine(routine: WorkoutRoutine): Long {
        return workoutDao.insertRoutine(routine.toEntity())
    }

    override suspend fun updateRoutine(routine: WorkoutRoutine) {
        workoutDao.updateRoutine(routine.toEntity())
    }

    override suspend fun deleteRoutine(routine: WorkoutRoutine) {
        workoutDao.deleteRoutine(routine.toEntity())
    }

    // ========== Exercises ==========

    override fun getExercisesForRoutine(routineId: Long): Flow<List<Exercise>> {
        return workoutDao.getExercisesForRoutine(routineId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getExerciseById(exerciseId: Long): Exercise? {
        return workoutDao.getExerciseById(exerciseId)?.toDomain()
    }

    override suspend fun saveExercise(exercise: Exercise): Long {
        return workoutDao.insertExercise(exercise.toEntity())
    }

    override suspend fun updateExercise(exercise: Exercise) {
        workoutDao.updateExercise(exercise.toEntity())
    }

    override suspend fun deleteExercise(exercise: Exercise) {
        workoutDao.deleteExercise(exercise.toEntity())
    }

    // ========== Exercise Sets ==========

    override suspend fun saveExerciseSet(set: ExerciseSet) {
        workoutDao.insertExerciseSet(set.toEntity())
    }

    override fun getSetsForExerciseOnDate(exerciseId: Long, date: String): Flow<List<ExerciseSet>> {
        return workoutDao.getSetsForExerciseOnDate(exerciseId, date).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun deleteSet(setId: Long) {
        workoutDao.deleteSet(setId)
    }

    // ========== GHOST FEATURE ⭐ ==========

    /**
     * ⭐ IMPLEMENTACIÓN CRÍTICA DEL GHOST FEATURE
     *
     * Obtiene los datos "fantasma" del último entrenamiento de un ejercicio
     * Esto es lo que se muestra en el GhostDataBanner
     *
     * Ejemplo de flujo:
     * 1. Usuario abre ejercicio "Leg Press"
     * 2. getGhostData(exerciseId) obtiene último entrenamiento
     * 3. Calcula "días atrás" (Hoy, Ayer, Hace 2 días, etc.)
     * 4. Formatea sets: "110kg × 10, 110kg × 8, 105kg × 9"
     * 5. GhostDataBanner muestra: "Última vez: 2 días atrás | 110kg × 10..."
     */
    override suspend fun getGhostData(exerciseId: Long): GhostData? {
        val lastSets = workoutDao.getLastSessionSets(exerciseId)
        if (lastSets.isEmpty()) return null

        val lastDate = lastSets.first().date
        val daysAgoText = calculateDaysAgo(lastDate)

        return GhostData(
            lastDate = lastDate,
            daysAgo = daysAgoText,
            sets = lastSets.map { it.toGhostSet() }
        )
    }

    override suspend fun getLastSet(exerciseId: Long): ExerciseSet? {
        return workoutDao.getLastSetForExercise(exerciseId)?.toDomain()
    }

    override suspend fun getLastSessionSets(exerciseId: Long): List<ExerciseSet> {
        return workoutDao.getLastSessionSets(exerciseId).map { it.toDomain() }
    }

    // ========== History ==========

    override fun getExerciseHistory(exerciseId: Long, limit: Int): Flow<List<ExerciseSet>> {
        return workoutDao.getExerciseHistory(exerciseId, limit).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getExerciseDates(exerciseId: Long): Flow<List<String>> {
        return workoutDao.getExerciseDates(exerciseId)
    }

    /**
     * Calcula el texto "Hace X días" de forma inteligente
     * Ejemplos: "Hoy", "Ayer", "Hace 3 días", "Hace 1 semana", "06 Ene"
     */
    private fun calculateDaysAgo(lastDateString: String): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val lastDate = LocalDate.parse(lastDateString, formatter)
        val today = LocalDate.now()
        val daysBetween = ChronoUnit.DAYS.between(lastDate, today)

        return when {
            daysBetween == 0L -> "Hoy"
            daysBetween == 1L -> "Ayer"
            daysBetween in 2..6 -> "Hace ${daysBetween} días"
            daysBetween in 7..13 -> "Hace 1 semana"
            daysBetween in 14..20 -> "Hace 2 semanas"
            daysBetween in 21..29 -> "Hace 3 semanas"
            daysBetween in 30..44 -> "Hace 1 mes"
            daysBetween in 45..74 -> "Hace 2 meses"
            daysBetween >= 90 -> {
                // Para fechas muy antiguas, mostrar "DD Mes"
                val monthFormatter = DateTimeFormatter.ofPattern("dd MMM")
                lastDate.format(monthFormatter)
            }
            else -> "Hace ${daysBetween} días"
        }
    }
}
