package com.example.pleno.core.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Local para proveer los colores semánticos a través del árbol de composición
 */
val LocalPlenaColors = staticCompositionLocalOf { PlenaSemanticColors }

/**
 * Tema principal de Pleno
 *
 * Dark-first design optimizado para modo oscuro premium
 * Inspirado en Google Pixel Weather, Material You 3 Expressive, y Android 16
 *
 * Características:
 * - Números grandes (72-96sp) para glanceability
 * - Corners hyper-rounded (28-44dp) para organicidad
 * - Breathing room con padding generoso (20-24dp)
 * - Glass effect con alpha (0.95f)
 * - Profundidad con borders sutiles
 * - Google Sans Flex variable font
 *
 * @param darkTheme Forzar modo oscuro (true por defecto para dark-first)
 * @param dynamicColor Habilitar colores dinámicos de Material You (Android 12+)
 * @param content Contenido de la app
 */
@Composable
fun PlenaTheme(
    darkTheme: Boolean = true,  // Dark-first: siempre oscuro por defecto
    dynamicColor: Boolean = false,  // Deshabilitado para mantener paleta custom
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // Dynamic color solo en Android 12+ si está habilitado
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        }
        // Por defecto usamos nuestra paleta custom dark
        else -> PlenaDarkColorScheme
    }

    // Configurar barra de estado y navegación
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window
            window?.let {
                WindowCompat.getInsetsController(it, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalPlenaColors provides PlenaSemanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PlenaTypography,
            shapes = PlenaShapes,
            content = content
        )
    }
}
