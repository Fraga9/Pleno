package com.example.pleno.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pleno.core.theme.PlenaAlpha
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaSpacing
import com.example.pleno.domain.model.Exercise

/**
 * Card de ejercicio
 *
 * Características:
 * - Tap para abrir detalle del ejercicio
 * - Muestra nombre y descripción
 * - Botones de editar y eliminar
 */
@Composable
fun ExerciseCard(
    exercise: Exercise,
    onTap: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(PlenaCorners.standard))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = PlenaAlpha.glass))
            .clickable(onClick = onTap)
            .padding(PlenaSpacing.lg)
    ) {
        // Header: Nombre
        Text(
            text = exercise.name,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Notas opcionales
        if (!exercise.notes.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(PlenaSpacing.xs))
            Text(
                text = exercise.notes,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(PlenaSpacing.md))

        // Botones de acción
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.sm)
        ) {
            // Botón Editar
            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Editar ejercicio",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            // Botón Eliminar
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar ejercicio",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
