package com.example.pleno.core.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.pleno.R

/**
 * Google Sans Flex variable font
 * Expresivo y moderno para números grandes y glanceability
 */
@OptIn(ExperimentalTextApi::class)
private val GoogleSansFlexFontFamily: FontFamily = try {
    FontFamily(
        Font(
            R.font.google_sans_flex_variable,
            weight = FontWeight.Normal,
            variationSettings = FontVariation.Settings(
                FontVariation.weight(400),
                FontVariation.width(100f)
            )
        ),
        Font(
            R.font.google_sans_flex_variable,
            weight = FontWeight.Medium,
            variationSettings = FontVariation.Settings(
                FontVariation.weight(500),
                FontVariation.width(100f)
            )
        ),
        Font(
            R.font.google_sans_flex_variable,
            weight = FontWeight.SemiBold,
            variationSettings = FontVariation.Settings(
                FontVariation.weight(600),
                FontVariation.width(100f)
            )
        ),
        Font(
            R.font.google_sans_flex_variable,
            weight = FontWeight.Bold,
            variationSettings = FontVariation.Settings(
                FontVariation.weight(700),
                FontVariation.width(100f)
            )
        )
    )
} catch (e: Exception) {
    // Fallback a fuente del sistema si hay error
    FontFamily.Default
}

/**
 * Sistema de tipografía de Pleno
 * Expresivo con números grandes para glanceability
 * Inspirado en Google Pixel Weather y Material You 3
 */
val PlenaTypography = Typography(
    // Display styles - Para números hero del dashboard
    displayLarge = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = PlenaTextSize.displayLarge,      // 72sp
        lineHeight = 88.sp,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = PlenaTextSize.displayMedium,     // 48sp
        lineHeight = 56.sp,
        letterSpacing = 0.sp
    ),
    displaySmall = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    ),

    // Headline styles - Para títulos de pantallas y secciones
    headlineLarge = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = PlenaTextSize.heroTitle,         // 44sp
        lineHeight = 52.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = PlenaTextSize.prominentTitle,    // 36sp
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = PlenaTextSize.standardTitle,     // 28sp
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),

    // Title styles - Para títulos de cards y componentes
    titleLarge = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = PlenaTextSize.mediumTitle,       // 24sp
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = PlenaTextSize.smallTitle,        // 20sp
        lineHeight = 28.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = PlenaTextSize.bodyLarge,         // 18sp
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp
    ),

    // Body styles - Para texto de contenido
    bodyLarge = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = PlenaTextSize.bodyMedium,        // 16sp
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = PlenaTextSize.bodySmall,         // 14sp
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),

    // Label styles - Para labels de inputs, botones, tabs
    labelLarge = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = PlenaTextSize.labelLarge,        // 14sp
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = PlenaTextSize.labelMedium,       // 12sp
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = PlenaTextSize.labelSmall,        // 10sp
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp
    )
)
