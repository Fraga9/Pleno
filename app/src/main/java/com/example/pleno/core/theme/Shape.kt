package com.example.pleno.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Sistema de formas para Pleno
 * Hyper-rounded corners para organicidad y expresividad
 * Inspirado en Google Pixel Weather y Material You 3
 */
val PlenaShapes = Shapes(
    extraSmall = RoundedCornerShape(PlenaCorners.small),      // 16dp - Chips, tags
    small = RoundedCornerShape(PlenaCorners.standard),        // 28dp - Cards estándar
    medium = RoundedCornerShape(PlenaCorners.prominent),      // 36dp - Cards prominentes
    large = RoundedCornerShape(PlenaCorners.hero),            // 44dp - Cards hero, modals
    extraLarge = RoundedCornerShape(52.dp)                    // 52dp - Elementos especiales
)
