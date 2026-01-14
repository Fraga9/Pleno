package com.example.pleno.core.theme

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Sistema de espaciado de Pleno
 * Inspirado en Material You 3 Expressive con breathing room generoso
 */
object PlenaSpacing {
    val xs = 4.dp      // 4dp - micro spacing
    val sm = 8.dp      // 8dp - small
    val md = 12.dp     // 12dp - medium (excepción permitida)
    val lg = 16.dp     // 16dp - large
    val xl = 24.dp     // 24dp - extra large (corregido de 20dp)
    val xxl = 24.dp    // 24dp - alias para consistencia
    val xxxl = 32.dp   // 32dp
    val mega = 40.dp   // 40dp
    val ultra = 48.dp  // 48dp
}

/**
 * Sistema de esquinas hyper-rounded para organicidad
 * Inspirado en Google Pixel Weather y Android 16
 */
object PlenaCorners {
    val small = 16.dp
    val standard = 28.dp
    val prominent = 36.dp
    val hero = 44.dp
    val circle = 50  // Porcentaje para CircleShape
}

/**
 * Tamaños de texto expresivos
 * Números grandes para glanceability en dashboard
 */
object PlenaTextSize {
    // Display sizes (para números hero del dashboard)
    val displayHero = 96.sp       // Calorías, peso, números principales
    val displayLarge = 72.sp      // Números secundarios importantes
    val displayMedium = 48.sp     // Números de énfasis medio

    // Title sizes
    val heroTitle = 44.sp         // Títulos de pantalla principal
    val prominentTitle = 36.sp    // Subtítulos prominentes
    val standardTitle = 28.sp     // Títulos de cards
    val mediumTitle = 24.sp       // Subtítulos
    val smallTitle = 20.sp        // Títulos pequeños

    // Body sizes
    val bodyLarge = 18.sp
    val bodyMedium = 16.sp
    val bodySmall = 14.sp

    // Label sizes
    val labelLarge = 14.sp
    val labelMedium = 12.sp
    val labelSmall = 10.sp
}

/**
 * Sistema de alpha para profundidad y glass effects
 */
object PlenaAlpha {
    const val glass = 0.95f           // Glass effect en cards
    const val glassDim = 0.85f        // Glass effect más sutil
    const val border = 0.25f          // Borders sutiles
    const val borderStrong = 0.4f     // Borders más visibles
    const val disabled = 0.38f        // Elementos deshabilitados
    const val overlay = 0.7f          // Overlays y modals
    const val ghost = 0.6f            // Ghost data banner
}

/**
 * Elevaciones para Material 3
 */
object PlenaElevation {
    val none = 0.dp
    val small = 1.dp
    val medium = 3.dp
    val large = 6.dp
    val extraLarge = 12.dp
}

/**
 * Tamaños de iconos
 */
object PlenaIconSize {
    val small = 16.dp
    val medium = 24.dp
    val large = 32.dp
    val extraLarge = 48.dp
    val hero = 64.dp
}

/**
 * Anchos de bordes
 */
object PlenaBorderWidth {
    val thin = 0.5.dp
    val standard = 1.dp
    val thick = 2.dp
    val extraThick = 3.dp
}
