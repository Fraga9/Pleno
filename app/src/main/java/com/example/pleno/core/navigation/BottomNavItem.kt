package com.example.pleno.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Data class para items de la barra de navegación inferior
 *
 * Cada item tiene:
 * - screen: La pantalla de destino
 * - label: Texto mostrado
 * - icon: Icono Material Icons
 */
data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

/**
 * Lista de items de navegación inferior
 * Orden: Dashboard, Nutrition, Workout, Metrics, Export
 */
val bottomNavItems = listOf(
    BottomNavItem(
        screen = Screen.Dashboard,
        label = "Dashboard",
        icon = Icons.Default.Home
    ),
    BottomNavItem(
        screen = Screen.Nutrition,
        label = "Nutrición",
        icon = Icons.Default.Add
    ),
    BottomNavItem(
        screen = Screen.Workout,
        label = "Gym",
        icon = Icons.Default.Settings
    ),
    BottomNavItem(
        screen = Screen.Metrics,
        label = "Métricas",
        icon = Icons.Default.Info
    ),
    BottomNavItem(
        screen = Screen.Export,
        label = "Export",
        icon = Icons.Default.Share
    )
)
