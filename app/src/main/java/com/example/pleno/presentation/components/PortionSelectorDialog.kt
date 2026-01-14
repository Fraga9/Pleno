package com.example.pleno.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaSpacing
import com.example.pleno.domain.model.FrequentMeal

/**
 * Dialog para seleccionar la cantidad/porción de una comida frecuente
 *
 * Features:
 * - Botones rápidos (0.5×, 1×, 1.5×, 2×)
 * - Input personalizado para decimales
 * - Preview de calorías calculadas
 */
@Composable
fun PortionSelectorDialog(
    meal: FrequentMeal,
    onDismiss: () -> Unit,
    onConfirm: (multiplier: Double) -> Unit
) {
    var selectedMultiplier by remember { mutableStateOf(1.0) }
    var customInput by remember { mutableStateOf("1.0") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(PlenaCorners.prominent),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(PlenaSpacing.xxl),
                verticalArrangement = Arrangement.spacedBy(PlenaSpacing.md)
            ) {
                // Título
                Text(
                    text = "¿Cuánto comiste?",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Nombre de la comida
                Text(
                    text = meal.name,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(PlenaSpacing.sm))

                // Etiqueta de botones rápidos
                Text(
                    text = "Porciones comunes:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Botones rápidos de porción
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.sm)
                ) {
                    PortionButton(
                        multiplier = 0.5,
                        label = "½",
                        isSelected = selectedMultiplier == 0.5,
                        onClick = {
                            selectedMultiplier = 0.5
                            customInput = "0.5"
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PortionButton(
                        multiplier = 1.0,
                        label = "1×",
                        isSelected = selectedMultiplier == 1.0,
                        onClick = {
                            selectedMultiplier = 1.0
                            customInput = "1.0"
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PortionButton(
                        multiplier = 1.5,
                        label = "1½",
                        isSelected = selectedMultiplier == 1.5,
                        onClick = {
                            selectedMultiplier = 1.5
                            customInput = "1.5"
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PortionButton(
                        multiplier = 2.0,
                        label = "2×",
                        isSelected = selectedMultiplier == 2.0,
                        onClick = {
                            selectedMultiplier = 2.0
                            customInput = "2.0"
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(PlenaSpacing.sm))

                // Input personalizado
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { newValue ->
                        customInput = newValue
                        // Intentar parsear y actualizar multiplier
                        newValue.toDoubleOrNull()?.let { parsed ->
                            if (parsed > 0 && parsed <= 10) {  // Límite razonable
                                selectedMultiplier = parsed
                            }
                        }
                    },
                    label = { Text("Porción personalizada") },
                    placeholder = { Text("Ej: 0.75, 1.25, 3.0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(PlenaSpacing.sm))

                // Preview de calorías calculadas
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "≈ ${(meal.calories * selectedMultiplier).toInt()} kcal",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${(meal.proteinGrams * selectedMultiplier).toInt()}g proteína",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(PlenaSpacing.md))

                // Botones de acción
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar")
                    }
                    Spacer(modifier = Modifier.width(PlenaSpacing.sm))
                    Button(
                        onClick = { onConfirm(selectedMultiplier) },
                        enabled = selectedMultiplier > 0
                    ) {
                        Text("Registrar")
                    }
                }
            }
        }
    }
}

/**
 * Botón individual para selección rápida de porción
 */
@Composable
private fun PortionButton(
    multiplier: Double,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isSelected) {
        Button(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(PlenaCorners.standard)
        ) {
            Text(
                text = label,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(PlenaCorners.standard)
        ) {
            Text(
                text = label,
                fontSize = 16.sp
            )
        }
    }
}
