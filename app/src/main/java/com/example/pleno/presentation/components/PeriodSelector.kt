package com.example.pleno.presentation.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pleno.core.theme.PlenaSpacing
import com.example.pleno.presentation.nutrition.stats.NutritionPeriod

/**
 * Selector de período para estadísticas de nutrición
 * Muestra botones para 7, 30, 90 días y Todo
 *
 * Material Design 3 Mejoras:
 * - Animación de elevación suave (300ms) al seleccionar
 * - Motion Design: easing natural con tween
 * - Feedback visual mejorado para estado activo
 */
@Composable
fun PeriodSelector(
    selectedPeriod: NutritionPeriod,
    onPeriodSelected: (NutritionPeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.sm)
    ) {
        NutritionPeriod.entries.forEach { period ->
            val isSelected = period == selectedPeriod

            // Animación de elevación
            val elevation by animateDpAsState(
                targetValue = if (isSelected) 2.dp else 0.dp,
                animationSpec = tween(durationMillis = 300),
                label = "button_elevation_${period.label}"
            )

            if (isSelected) {
                Button(
                    onClick = { onPeriodSelected(period) },
                    modifier = Modifier.weight(1f),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = elevation
                    )
                ) {
                    Text(period.label)
                }
            } else {
                OutlinedButton(
                    onClick = { onPeriodSelected(period) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(period.label)
                }
            }
        }
    }
}
