package com.example.pleno.core.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Paleta de colores base para Pleno
 * Inspirada en Material You 3 con tonos expresivos y dark-first
 */

// Primary colors (Azul cielo para progreso y acciones principales)
private val PrimaryBlue = Color(0xFF90CAF9)
private val PrimaryBlueContainer = Color(0xFF004A77)
private val OnPrimary = Color(0xFF003258)
private val OnPrimaryContainer = Color(0xFFCAE6FF)

// Secondary colors (Gris azulado para elementos secundarios)
private val SecondaryGray = Color(0xFFB8C7DA)
private val SecondaryGrayContainer = Color(0xFF3D4857)
private val OnSecondary = Color(0xFF223240)
private val OnSecondaryContainer = Color(0xFFD4E3F6)

// Tertiary colors (Púrpura suave para Ghost feature y acentos especiales)
private val TertiaryPurple = Color(0xFFD0BDE4)
private val TertiaryPurpleContainer = Color(0xFF4A4458)
private val OnTertiary = Color(0xFF352946)
private val OnTertiaryContainer = Color(0xFFECDDFF)

// Background and Surface (Muy oscuro para dark-first premium)
private val Background = Color(0xFF101418)
private val OnBackground = Color(0xFFE1E2E5)
private val Surface = Color(0xFF1A1C1E)
private val OnSurface = Color(0xFFE1E2E5)
private val SurfaceVariant = Color(0xFF40484C)
private val OnSurfaceVariant = Color(0xFFC0C8CD)
private val SurfaceDim = Color(0xFF11131A)
private val SurfaceBright = Color(0xFF373A3D)

// Error colors (Rojo suave para dark mode)
private val Error = Color(0xFFFFB4AB)
private val ErrorContainer = Color(0xFF93000A)
private val OnError = Color(0xFF690005)
private val OnErrorContainer = Color(0xFFFFDAD6)

// Outline colors
private val Outline = Color(0xFF8A9297)
private val OutlineVariant = Color(0xFF40484C)

// Inversed colors
private val InverseSurface = Color(0xFFE1E2E5)
private val InverseOnSurface = Color(0xFF2E3133)
private val InversePrimary = Color(0xFF0060A0)

// Scrim (para overlays)
private val Scrim = Color(0xFF000000)

/**
 * Color scheme dark de Material 3 para Pleno
 * Optimizado para modo oscuro premium con alta legibilidad
 */
val PlenaDarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryBlueContainer,
    onPrimaryContainer = OnPrimaryContainer,

    secondary = SecondaryGray,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryGrayContainer,
    onSecondaryContainer = OnSecondaryContainer,

    tertiary = TertiaryPurple,
    onTertiary = OnTertiary,
    tertiaryContainer = TertiaryPurpleContainer,
    onTertiaryContainer = OnTertiaryContainer,

    error = Error,
    onError = OnError,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,

    background = Background,
    onBackground = OnBackground,

    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceDim = SurfaceDim,
    surfaceBright = SurfaceBright,

    outline = Outline,
    outlineVariant = OutlineVariant,

    inverseSurface = InverseSurface,
    inverseOnSurface = InverseOnSurface,
    inversePrimary = InversePrimary,

    scrim = Scrim
)

/**
 * Colores semánticos para uso específico en la app
 */
object PlenaSemanticColors {
    // Estados de progreso
    val ProgressSuccess = Color(0xFF4CAF50)      // Verde para meta alcanzada
    val ProgressWarning = Color(0xFFFF9800)      // Naranja para cerca de meta
    val ProgressDanger = Color(0xFFFF5252)       // Rojo para lejos de meta

    // Calorías y macros
    val CalorieRing = PrimaryBlue
    val ProteinColor = Color(0xFFE57373)         // Rojo suave para proteína
    val CarbsColor = Color(0xFF81C784)           // Verde suave para carbohidratos
    val FatColor = Color(0xFFFFD54F)             // Amarillo suave para grasas
    val WaterColor = Color(0xFF64B5F6)           // Azul agua

    // Ghost feature (tertiary colors)
    val GhostDataBackground = TertiaryPurpleContainer
    val GhostDataText = TertiaryPurple

    // RPE levels (Rate of Perceived Exertion)
    val RpeLow = Color(0xFF4CAF50)               // 1-3: Fácil
    val RpeMedium = Color(0xFFFFB74D)            // 4-7: Moderado
    val RpeHigh = Color(0xFFFF7043)              // 8-10: Difícil
}
