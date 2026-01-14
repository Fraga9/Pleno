package com.example.pleno.core.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.pleno.presentation.dashboard.DashboardScreen
import com.example.pleno.presentation.export.ExportScreen
import com.example.pleno.presentation.inbody.InBodyAnalysisScreen
import com.example.pleno.presentation.metrics.MetricsScreen
import com.example.pleno.presentation.nutrition.NutritionScreen
import com.example.pleno.presentation.nutrition.stats.NutritionStatsScreen
import com.example.pleno.presentation.workout.ExerciseDetailScreen
import com.example.pleno.presentation.workout.RoutineDetailScreen
import com.example.pleno.presentation.workout.WorkoutScreen

import androidx.compose.ui.Modifier
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxSize

/**
 * NavGraph de la aplicación
 *
 * Define todas las rutas y sus composables correspondientes
 * Usa Compose Navigation
 */
@Composable
fun PlenaNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Dashboard.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }) + fadeOut() },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -1000 }) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { 1000 }) + fadeOut() }
    ) {
        // Dashboard - Vista de águila del día
        composable(route = Screen.Dashboard.route) {
            DashboardScreen()
        }

        // Nutrition - Gestión de comidas
        composable(route = Screen.Nutrition.route) {
            NutritionScreen(navController = navController)
        }

        // Workout - Entrenamiento con Ghost feature
        composable(route = Screen.Workout.route) {
            WorkoutScreen(
                onRoutineClick = { routineId ->
                    navController.navigate(Screen.RoutineDetail.createRoute(routineId))
                }
            )
        }

        // Routine Detail - Detalle de rutina
        composable(
            route = Screen.RoutineDetail.route,
            arguments = listOf(navArgument("routineId") { type = NavType.LongType })
        ) {
            RoutineDetailScreen(
                onBack = { navController.popBackStack() },
                onExerciseClick = { exerciseId ->
                    navController.navigate(Screen.ExerciseDetail.createRoute(exerciseId))
                }
            )
        }

        // Exercise Detail - Detalle de ejercicio (Ghost Feature)
        composable(
            route = Screen.ExerciseDetail.route,
            arguments = listOf(navArgument("exerciseId") { type = NavType.LongType })
        ) {
            ExerciseDetailScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // Metrics - Peso, diario, InBody
        composable(route = Screen.Metrics.route) {
            MetricsScreen(navController = navController)
        }

        // Export - Exportación de datos
        composable(route = Screen.Export.route) {
            ExportScreen()
        }

        // InBody Analysis - Análisis detallado de InBody
        composable(route = Screen.InBodyAnalysis.route) {
            InBodyAnalysisScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // Nutrition Stats - Estadísticas de nutrición
        composable(route = Screen.NutritionStats.route) {
            NutritionStatsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
