package com.example.pleno.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaSemanticColors
import com.example.pleno.core.theme.PlenaSpacing
import com.example.pleno.domain.model.InBodyComparison

/**
 * Card que muestra comparación entre última medición InBody y la anterior
 * Con deltas coloreados según mejora/retroceso
 */
@Composable
fun InBodyComparisonCard(
    comparison: InBodyComparison,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(PlenaCorners.standard),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(PlenaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(PlenaSpacing.md)
        ) {
            Text(
                text = "Última vs Anterior",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (comparison.previous != null) {
                // Masa Muscular
                ComparisonRow(
                    label = "Masa Muscular",
                    current = "${String.format("%.1f", comparison.latest.skeletalMuscleMassKg)} kg",
                    delta = comparison.muscleChange,
                    unit = "kg",
                    isPositiveGood = true
                )

                // Grasa Corporal
                ComparisonRow(
                    label = "Grasa Corporal",
                    current = "${String.format("%.1f", comparison.latest.bodyFatPercent)}%",
                    delta = comparison.fatPercentChange,
                    unit = "%",
                    isPositiveGood = false
                )

                // Agua Corporal
                ComparisonRow(
                    label = "Agua Corporal",
                    current = "${String.format("%.1f", comparison.latest.bodyWaterLiters)} L",
                    delta = comparison.waterChange,
                    unit = "L",
                    isPositiveGood = true
                )

                // BMR
                ComparisonRow(
                    label = "BMR",
                    current = "${comparison.latest.basalMetabolicRate} kcal",
                    delta = comparison.bmrChange.toDouble(),
                    unit = "kcal",
                    isPositiveGood = true
                )
            } else {
                Text(
                    text = "Registra otra medición para ver comparaciones",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

/**
 * Fila individual de comparación con valor actual y delta
 */
@Composable
private fun ComparisonRow(
    label: String,
    current: String,
    delta: Double,
    unit: String,
    isPositiveGood: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = label,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            Text(
                text = current,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Delta con color según mejora/retroceso
        val deltaColor = when {
            delta > 0 && isPositiveGood -> PlenaSemanticColors.ProgressSuccess
            delta > 0 && !isPositiveGood -> PlenaSemanticColors.ProgressDanger
            delta < 0 && isPositiveGood -> PlenaSemanticColors.ProgressDanger
            delta < 0 && !isPositiveGood -> PlenaSemanticColors.ProgressSuccess
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }

        val deltaText = if (delta > 0) {
            "+${String.format("%.1f", delta)} $unit"
        } else {
            "${String.format("%.1f", delta)} $unit"
        }

        Text(
            text = deltaText,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = deltaColor
        )
    }
}
