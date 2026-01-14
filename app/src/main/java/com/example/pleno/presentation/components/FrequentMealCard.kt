package com.example.pleno.presentation.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pleno.core.theme.ExpressiveShapes
import com.example.pleno.core.theme.PlenaAlpha
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaSpacing
import com.example.pleno.domain.model.FrequentMeal

/**
 * Card de comida frecuente
 *
 * Características:
 * - Tap rápido para registrar 1× porción
 * - Long press para seleccionar porción (0.5×, 1×, 1.5×, 2×, custom)
 * - Botones de editar y eliminar
 * - Toggle de favorito
 * - Muestra macros (kcal, proteína) por porción base
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FrequentMealCard(
    meal: FrequentMeal,
    onTap: (multiplier: Double) -> Unit,  // Ahora recibe multiplier
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPortionSelector by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(ExpressiveShapes.Slanted) // Asymmetrical Expressive Shape
            .background(MaterialTheme.colorScheme.surface.copy(alpha = PlenaAlpha.glass))
            .combinedClickable(
                onClick = { onTap(1.0) },  // Quick tap = full portion
                onLongClick = { showPortionSelector = true }  // Long press = choose portion
            )
            .padding(PlenaSpacing.lg)
    ) {
        // Header: Nombre + Favorito
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = meal.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            // Botón de favorito
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (meal.isFavorite) Icons.Filled.Star else Icons.Outlined.Star,
                    contentDescription = if (meal.isFavorite) "Quitar de favoritos" else "Agregar a favoritos",
                    tint = if (meal.isFavorite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(PlenaSpacing.sm))

        // Macros
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.lg)
        ) {
            // Calorías
            MacroChip(
                label = "Cal",
                value = "${meal.calories} kcal",
                subtitle = "por ${meal.servingSize}${meal.servingUnit}",
                modifier = Modifier.weight(1f)
            )

            // Proteína
            MacroChip(
                label = "Prot",
                value = "${meal.proteinGrams.toInt()}g",
                modifier = Modifier.weight(1f)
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
                    contentDescription = "Editar comida",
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
                    contentDescription = "Eliminar comida",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    // Dialog de selección de porción
    if (showPortionSelector) {
        PortionSelectorDialog(
            meal = meal,
            onDismiss = { showPortionSelector = false },
            onConfirm = { multiplier ->
                onTap(multiplier)
                showPortionSelector = false
            }
        )
    }
}

/**
 * Chip de macro nutriente
 */
@Composable
private fun MacroChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Column(
        modifier = modifier
            .clip(ExpressiveShapes.Arch) // Expressive Arch shape for chips
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
            .padding(horizontal = PlenaSpacing.md, vertical = PlenaSpacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.6f)
            )
        }
    }
}
