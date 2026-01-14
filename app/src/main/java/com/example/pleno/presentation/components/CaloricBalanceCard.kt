package com.example.pleno.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pleno.core.theme.LocalPlenaColors
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaSpacing
import com.example.pleno.domain.model.CaloricBalanceStats
import kotlin.math.abs

/**
 * Tarjeta que muestra el balance calórico acumulado del período
 *
 * @param balance Datos del balance (acumulado, si es superávit o déficit, estimación de peso)
 * @param modifier Modificador para el contenedor
 */
@Composable
fun CaloricBalanceCard(
    balance: CaloricBalanceStats,
    modifier: Modifier = Modifier
) {
    val plenaColors = LocalPlenaColors.current
    val isPositive = balance.isInSurplus
    val balanceColor = if (isPositive) plenaColors.ProgressWarning else plenaColors.ProgressSuccess
    val icon = if (isPositive) Icons.Default.TrendingUp else Icons.Default.TrendingDown

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(PlenaCorners.standard),
        border = BorderStroke(1.dp, balanceColor.copy(alpha = 0.25f)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(PlenaSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(PlenaSpacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPositive) "Superávit Acumulado" else "Déficit Acumulado",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = balanceColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    val balanceValue = if (isPositive) "+${balance.accumulatedBalance}" else "${abs(balance.accumulatedBalance)}"
                    Text(
                        text = balanceValue,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = balanceColor
                    )
                    Text(
                        text = "kcal acumuladas",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Estimación de peso
                Column(horizontalAlignment = Alignment.End) {
                    val weightAction = if (isPositive) "ganados" else "perdidos"
                    Text(
                        text = "${String.format("%.2f", abs(balance.estimatedWeightChangeKg))} kg",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "estimados $weightAction",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Detalles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DetailItem(
                    label = "Consumo",
                    value = "${balance.totalConsumed}"
                )
                DetailItem(
                    label = "Meta",
                    value = "${balance.totalTarget}"
                )
                DetailItem(
                    label = "TDEE",
                    value = "${balance.totalMaintenance}"
                )
                DetailItem(
                    label = "Prom./día",
                    value = "${if (balance.averageDailyBalance >= 0) "+" else ""}${balance.averageDailyBalance}"
                )
            }
        }
    }
}

@Composable
private fun DetailItem(
    label: String,
    value: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}
