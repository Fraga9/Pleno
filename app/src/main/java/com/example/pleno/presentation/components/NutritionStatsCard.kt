package com.example.pleno.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.pleno.core.theme.PlenaAlpha
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaElevation
import com.example.pleno.core.theme.PlenaSpacing

/**
 * Card para mostrar una estadística nutricional destacada
 *
 * Material Design 3 Mejoras:
 * - Usa secondaryContainer para consistencia con Dashboard
 * - Elevación tonal sutil (1dp) para profundidad
 */
@Composable
fun NutritionStatsCard(
    title: String,
    value: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(PlenaCorners.standard),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = PlenaAlpha.glass)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = PlenaElevation.small,
            pressedElevation = PlenaElevation.medium,
            hoveredElevation = PlenaElevation.medium
        )
    ) {
        Column(
            modifier = Modifier.padding(PlenaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(PlenaSpacing.sm)
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            subtitle?.let {
                Text(
                    text = it,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}
