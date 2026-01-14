package com.example.pleno.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaSpacing
import com.example.pleno.domain.model.InBodyLog
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Tabla de historial completo de mediciones InBody
 * Muestra todas las mediciones en formato tabular
 */
@Composable
fun InBodyHistoryTable(
    logs: List<InBodyLog>,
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
            modifier = Modifier.padding(PlenaSpacing.lg)
        ) {
            Text(
                text = "Historial Completo",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = PlenaSpacing.md),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TableHeaderCell("Fecha", modifier = Modifier.weight(2f))
                TableHeaderCell("Peso", modifier = Modifier.weight(1.5f))
                TableHeaderCell("SMM", modifier = Modifier.weight(1.5f))
                TableHeaderCell("PBF%", modifier = Modifier.weight(1f))
                TableHeaderCell("BMR", modifier = Modifier.weight(1.5f))
            }

            HorizontalDivider()

            // Rows
            logs.sortedByDescending { it.date }.forEach { log ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = PlenaSpacing.sm),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val date = try {
                        LocalDate.parse(log.date).format(DateTimeFormatter.ofPattern("dd/MM/yy"))
                    } catch (e: Exception) {
                        log.date
                    }

                    TableCell(date, modifier = Modifier.weight(2f))
                    TableCell("${String.format("%.1f", log.weightKg)}", modifier = Modifier.weight(1.5f))
                    TableCell("${String.format("%.1f", log.skeletalMuscleMassKg)}", modifier = Modifier.weight(1.5f))
                    TableCell("${String.format("%.1f", log.bodyFatPercent)}", modifier = Modifier.weight(1f))
                    TableCell("${log.basalMetabolicRate}", modifier = Modifier.weight(1.5f))
                }

                if (log != logs.last()) {
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun TableHeaderCell(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
    )
}

@Composable
private fun TableCell(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}
