package com.example.pleno.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pleno.core.theme.ExpressiveShapes
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaSpacing
import com.example.pleno.domain.model.GhostData

/**
 * Banner de datos "Ghost" - Feature estrella
 *
 * Muestra el último registro de un ejercicio para referencia:
 * - Fecha o "días atrás"
 * - Series del último entrenamiento (peso × reps)
 *
 * Ejemplo: "Última vez: 2 días atrás | 110kg × 10, 110kg × 8, 105kg × 9"
 */
@Composable
fun GhostDataBanner(
    ghostData: GhostData,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(ExpressiveShapes.Arch) // Highlight banner with Arch shape
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(PlenaSpacing.lg)
    ) {
        // Título con fecha
        Text(
            text = "Última vez: ${ghostData.daysAgo}",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onTertiaryContainer
        )

        Spacer(modifier = Modifier.height(PlenaSpacing.sm))

        // Series del último entrenamiento
        if (ghostData.sets.isNotEmpty()) {
            val setsText = ghostData.sets.joinToString(", ") { set ->
                "${set.weightKg}kg × ${set.reps}"
            }
            Text(
                text = setsText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        } else {
            Text(
                text = "Sin datos de series anteriores",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}
