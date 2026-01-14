package com.example.pleno.domain.usecase.workout

import com.example.pleno.domain.model.GhostData
import com.example.pleno.domain.model.GhostSet
import com.example.pleno.domain.repository.WorkoutRepository
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * ⭐ USE CASE CRÍTICO - Get Ghost Data
 *
 * Obtiene los datos "fantasma" del último entrenamiento de un ejercicio
 * Calcula cuántos días han pasado desde la última vez y formatea los datos
 *
 * Ejemplo de resultado:
 * GhostData(
 *   lastDate = "2026-01-06",
 *   daysAgo = "Hace 2 días",
 *   sets = [
 *     GhostSet(1, 110.0, 10, 7),
 *     GhostSet(2, 110.0, 8, 8),
 *     GhostSet(3, 105.0, 9, 7)
 *   ]
 * )
 */
class GetGhostDataUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository
) {
    /**
     * Obtiene los datos ghost de un ejercicio
     * Retorna null si el ejercicio nunca se ha hecho
     */
    suspend operator fun invoke(exerciseId: Long): GhostData? {
        // Obtener todos los sets de la última sesión
        val lastSets = workoutRepository.getLastSessionSets(exerciseId)

        if (lastSets.isEmpty()) {
            return null  // No hay datos históricos
        }

        // La fecha de todos los sets es la misma (son de la misma sesión)
        val lastDate = lastSets.first().date

        // Calcular días transcurridos
        val daysAgoText = calculateDaysAgo(lastDate)

        // Convertir a modelos de dominio Ghost
        val ghostSets = lastSets.map { set ->
            GhostSet(
                setNumber = set.setNumber,
                weightKg = set.weightKg,
                reps = set.reps,
                rpe = set.rpe
            )
        }

        return GhostData(
            lastDate = lastDate,
            daysAgo = daysAgoText,
            sets = ghostSets
        )
    }

    /**
     * Calcula el texto de "días atrás" para mostrar al usuario
     *
     * Ejemplos:
     * - Hoy mismo: "Hoy"
     * - Ayer: "Ayer"
     * - 2-6 días: "Hace 2 días", "Hace 3 días", etc.
     * - 7-13 días: "Hace 1 semana"
     * - 14-20 días: "Hace 2 semanas"
     * - 21-29 días: "Hace 3 semanas"
     * - 30+ días: Muestra la fecha directa
     */
    private fun calculateDaysAgo(lastDateString: String): String {
        try {
            val lastDate = LocalDate.parse(lastDateString)
            val today = LocalDate.now()
            val daysBetween = ChronoUnit.DAYS.between(lastDate, today)

            return when {
                daysBetween == 0L -> "Hoy"
                daysBetween == 1L -> "Ayer"
                daysBetween in 2..6 -> "Hace ${daysBetween} días"
                daysBetween in 7..13 -> "Hace 1 semana"
                daysBetween in 14..20 -> "Hace 2 semanas"
                daysBetween in 21..29 -> "Hace 3 semanas"
                daysBetween in 30..59 -> "Hace 1 mes"
                daysBetween in 60..89 -> "Hace 2 meses"
                daysBetween >= 90 -> {
                    // Formatear fecha como "06 Ene"
                    val day = lastDate.dayOfMonth
                    val month = getMonthAbbreviation(lastDate.monthValue)
                    "$day $month"
                }
                else -> lastDateString  // Fallback
            }
        } catch (e: Exception) {
            return lastDateString  // Fallback si hay error parseando fecha
        }
    }

    /**
     * Obtiene la abreviación del mes en español
     */
    private fun getMonthAbbreviation(month: Int): String {
        return when (month) {
            1 -> "Ene"
            2 -> "Feb"
            3 -> "Mar"
            4 -> "Abr"
            5 -> "May"
            6 -> "Jun"
            7 -> "Jul"
            8 -> "Ago"
            9 -> "Sep"
            10 -> "Oct"
            11 -> "Nov"
            12 -> "Dic"
            else -> "???"
        }
    }
}
