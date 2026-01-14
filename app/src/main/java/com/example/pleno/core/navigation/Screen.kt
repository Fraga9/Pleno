package com.example.pleno.core.navigation

/**
 * Sealed class que define todas las rutas de navegación de la app
 *
 * Cada screen tiene su ruta única para Compose Navigation
 */
sealed class Screen(val route: String) {

    /**
     * Dashboard - Vista de águila del día
     * Ruta: "dashboard"
     */
    data object Dashboard : Screen("dashboard")

    /**
     * Nutrition - Gestión de comidas y nutrición
     * Ruta: "nutrition"
     */
    data object Nutrition : Screen("nutrition")

    /**
     * Workout - Entrenamiento y rutinas
     * Ruta: "workout"
     */
    data object Workout : Screen("workout")

    /**
     * Metrics - Peso, diario e InBody
     * Ruta: "metrics"
     */
    data object Metrics : Screen("metrics")

    /**
     * Export - Exportación de datos
     * Ruta: "export"
     */
    data object Export : Screen("export")

    /**
     * RoutineDetail - Detalle de rutina (lista de ejercicios)
     * Ruta: "routine_detail/{routineId}"
     */
    data object RoutineDetail : Screen("routine_detail/{routineId}") {
        fun createRoute(routineId: Long) = "routine_detail/$routineId"
    }

    /**
     * ExerciseDetail - Detalle de ejercicio (sets, ghost data)
     * Ruta: "exercise_detail/{exerciseId}"
     */
    data object ExerciseDetail : Screen("exercise_detail/{exerciseId}") {
        fun createRoute(exerciseId: Long) = "exercise_detail/$exerciseId"
    }

    /**
     * InBodyAnalysis - Análisis detallado de mediciones InBody
     * Ruta: "inbody_analysis"
     */
    data object InBodyAnalysis : Screen("inbody_analysis")

    /**
     * NutritionStats - Estadísticas de nutrición por período
     * Ruta: "nutrition_stats"
     */
    data object NutritionStats : Screen("nutrition_stats")

    companion object {
        /**
         * Lista de todas las rutas principales (para bottom navigation)
         */
        val mainScreens = listOf(
            Dashboard,
            Nutrition,
            Workout,
            Metrics,
            Export
        )
    }
}
