package com.example.pleno.data.repository

import com.example.pleno.data.local.dao.DashboardDao
import com.example.pleno.data.local.dao.MealDao
import com.example.pleno.data.local.dao.MetricsDao
import com.example.pleno.data.local.dao.WorkoutDao
import com.example.pleno.domain.model.DailySummary
import com.example.pleno.domain.repository.ExportRepository
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/**
 * Implementación del repositorio de Exportación
 * Combina datos de todos los DAOs para generar resúmenes y exports
 */
class ExportRepositoryImpl @Inject constructor(
    private val dashboardDao: DashboardDao,
    private val mealDao: MealDao,
    private val workoutDao: WorkoutDao,
    private val metricsDao: MetricsDao
) : ExportRepository {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    override suspend fun getDailySummary(date: String): DailySummary {
        // Obtener datos de nutrición
        val nutrition = mealDao.getDailyNutrition(date).first()

        // Obtener checks del día
        val dailyCheck = dashboardDao.getDailyCheck(date).first()

        // Obtener agua total
        val waterMl = dashboardDao.getTotalWaterForDate(date).first()

        // Obtener peso del día
        val weightLog = metricsDao.getWeightForDate(date).first()

        // Obtener journal del día
        val journalEntry = metricsDao.getJournalEntry(date).first()

        // Verificar si hubo entrenamiento (simplificado - buscar si hay sets del día)
        val workoutCompleted = false // TODO: Implementar query para verificar sets del día
        val workoutSummary: String? = null

        return DailySummary(
            date = date,
            calories = nutrition.totalCalories,
            protein = nutrition.totalProtein,
            carbs = nutrition.totalCarbs,
            fat = nutrition.totalFat,
            waterLiters = waterMl / 1000.0,
            creatine = dailyCheck?.creatineTaken ?: false,
            sleep = dailyCheck?.sleepCompleted ?: false,
            workoutCompleted = workoutCompleted,
            workoutSummary = workoutSummary,
            weightKg = weightLog?.weightKg,
            journal = journalEntry?.content
        )
    }

    override suspend fun getDailySummaries(startDate: String, endDate: String): List<DailySummary> {
        val start = LocalDate.parse(startDate, dateFormatter)
        val end = LocalDate.parse(endDate, dateFormatter)
        val summaries = mutableListOf<DailySummary>()

        var current = start
        while (!current.isAfter(end)) {
            summaries.add(getDailySummary(current.format(dateFormatter)))
            current = current.plusDays(1)
        }

        return summaries
    }

    override suspend fun exportDatabaseToJson(): String {
        val json = JSONObject()

        // Frecuent Meals
        json.put("frequentMeals", exportMealsToJsonArray())

        // Routines y ejercicios
        json.put("workoutRoutines", exportRoutinesToJsonArray())

        // Peso logs
        json.put("weightLogs", exportWeightLogsToJsonArray())

        // Journal entries
        json.put("journalEntries", exportJournalToJsonArray())

        // InBody logs
        json.put("inBodyLogs", exportInBodyToJsonArray())

        // Metadata
        val metadata = JSONObject().apply {
            put("exportDate", LocalDate.now().format(dateFormatter))
            put("version", "1.0")
            put("app", "Pleno")
        }
        json.put("metadata", metadata)

        return json.toString(2)
    }

    override suspend fun exportMealsToJson(): String {
        val json = JSONObject()
        json.put("frequentMeals", exportMealsToJsonArray())
        return json.toString(2)
    }

    override suspend fun exportWorkoutsToJson(): String {
        val json = JSONObject()
        json.put("workoutRoutines", exportRoutinesToJsonArray())
        return json.toString(2)
    }

    override suspend fun exportMetricsToJson(): String {
        val json = JSONObject()
        json.put("weightLogs", exportWeightLogsToJsonArray())
        json.put("journalEntries", exportJournalToJsonArray())
        json.put("inBodyLogs", exportInBodyToJsonArray())
        return json.toString(2)
    }

    override suspend fun exportNutritionToCsv(startDate: String, endDate: String): String {
        val summaries = getDailySummaries(startDate, endDate)
        val csv = StringBuilder()

        // Header
        csv.appendLine("date,calories,protein,carbs,fat,water_liters,creatine,sleep")

        // Data rows
        summaries.forEach { summary ->
            csv.appendLine("${summary.date},${summary.calories},${summary.protein},${summary.carbs},${summary.fat},${summary.waterLiters},${summary.creatine},${summary.sleep}")
        }

        return csv.toString()
    }

    override suspend fun exportWorkoutsToCsv(startDate: String, endDate: String): String {
        // TODO: Implementar export de workout sets a CSV
        val csv = StringBuilder()
        csv.appendLine("date,exercise,set_number,weight_kg,reps,rpe,notes")
        // Data would be populated from exercise_sets table
        return csv.toString()
    }

    // ========== Private helpers ==========

    private suspend fun exportMealsToJsonArray(): JSONArray {
        val meals = mealDao.getAllFrequentMeals().first()
        val array = JSONArray()

        meals.forEach { meal ->
            val obj = JSONObject().apply {
                put("id", meal.id)
                put("name", meal.name)
                put("calories", meal.calories)
                put("protein", meal.proteinGrams)
                put("carbs", meal.carbsGrams)
                put("fat", meal.fatGrams)
                put("isFavorite", meal.isFavorite)
            }
            array.put(obj)
        }

        return array
    }

    private suspend fun exportRoutinesToJsonArray(): JSONArray {
        val routines = workoutDao.getActiveRoutines().first()
        val array = JSONArray()

        routines.forEach { routine ->
            val exercises = workoutDao.getExercisesForRoutine(routine.id).first()

            val exercisesArray = JSONArray()
            exercises.forEach { exercise ->
                val exerciseObj = JSONObject().apply {
                    put("id", exercise.id)
                    put("name", exercise.name)
                    put("notes", exercise.notes ?: "")
                    put("orderIndex", exercise.orderIndex)
                }
                exercisesArray.put(exerciseObj)
            }

            val routineObj = JSONObject().apply {
                put("id", routine.id)
                put("name", routine.name)
                put("description", routine.description ?: "")
                put("orderIndex", routine.orderIndex)
                put("isActive", routine.isActive)
                put("exercises", exercisesArray)
            }
            array.put(routineObj)
        }

        return array
    }

    private suspend fun exportWeightLogsToJsonArray(): JSONArray {
        val logs = metricsDao.getAllWeightLogs().first()
        val array = JSONArray()

        logs.forEach { log ->
            val obj = JSONObject().apply {
                put("date", log.date)
                put("weightKg", log.weightKg)
            }
            array.put(obj)
        }

        return array
    }

    private suspend fun exportJournalToJsonArray(): JSONArray {
        val entries = metricsDao.getRecentJournalEntries(1000).first()
        val array = JSONArray()

        entries.forEach { entry ->
            val obj = JSONObject().apply {
                put("date", entry.date)
                put("content", entry.content)
            }
            array.put(obj)
        }

        return array
    }

    private suspend fun exportInBodyToJsonArray(): JSONArray {
        val logs = metricsDao.getRecentInBodyLogs(100).first()
        val array = JSONArray()

        logs.forEach { log ->
            val obj = JSONObject().apply {
                put("date", log.date)
                put("weightKg", log.weightKg)
                put("skeletalMuscleMassKg", log.skeletalMuscleMassKg)
                put("bodyFatPercent", log.bodyFatPercent)
                put("bodyWaterLiters", log.bodyWaterLiters)
                put("basalMetabolicRate", log.basalMetabolicRate)
            }
            array.put(obj)
        }

        return array
    }
}
