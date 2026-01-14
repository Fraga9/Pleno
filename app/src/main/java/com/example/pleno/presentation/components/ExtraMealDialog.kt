package com.example.pleno.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaSpacing

/**
 * Dialog para registrar comida "extra" con soporte de AI
 *
 * Features:
 * - Modo "Describir": Analiza texto con Gemini (ej. "2 huevos revueltos")
 * - Modo "Manual": Ingresa valores manualmente como antes
 * - Usuario siempre puede ajustar valores sugeridos por AI
 */
@Composable
fun ExtraMealDialog(
    onDismiss: () -> Unit,
    onLog: (name: String, calories: Int, protein: Double, carbs: Double, fat: Double, notes: String?, source: String, aiConfidence: Float?) -> Unit,
    viewModel: ExtraMealDialogViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(PlenaCorners.prominent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(PlenaSpacing.xxl),
                verticalArrangement = Arrangement.spacedBy(PlenaSpacing.md)
            ) {
                // Título
                Text(
                    text = "Registrar Comida Extra",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Mode toggle: Describir | Manual
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.sm)
                ) {
                    FilterChip(
                        selected = uiState.inputMode == InputMode.DESCRIBE,
                        onClick = { viewModel.setInputMode(InputMode.DESCRIBE) },
                        label = { Text("Describir") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = uiState.inputMode == InputMode.MANUAL,
                        onClick = { viewModel.setInputMode(InputMode.MANUAL) },
                        label = { Text("Manual") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(PlenaSpacing.sm))

                when (uiState.inputMode) {
                    InputMode.DESCRIBE -> {
                        // AI Text Input Mode - Solo muestra input y botón analizar inicialmente
                        OutlinedTextField(
                            value = uiState.description,
                            onValueChange = { viewModel.setDescription(it) },
                            label = { Text("Describe tu comida") },
                            placeholder = { Text("Ej: 2 huevos revueltos con queso") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3,
                            enabled = !uiState.isAnalyzing && !uiState.hasAIResults
                        )

                        // Botón analizar o estado de carga
                        if (!uiState.hasAIResults) {
                            Button(
                                onClick = { viewModel.analyzeWithAI() },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = uiState.description.isNotBlank() && !uiState.isAnalyzing
                            ) {
                                if (uiState.isAnalyzing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Analizando...")
                                } else {
                                    Text("Analizar con AI")
                                }
                            }
                        }

                        // Mostrar error si falla AI
                        if (uiState.aiError != null) {
                            Text(
                                text = uiState.aiError!!,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 14.sp
                            )
                        }

                        // Resultados AI - Solo se muestran después del análisis exitoso
                        if (uiState.hasAIResults) {
                            Spacer(modifier = Modifier.height(PlenaSpacing.sm))
                            Divider()
                            Spacer(modifier = Modifier.height(PlenaSpacing.sm))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Text(
                                    text = "Resultado AI (${((uiState.aiConfidence ?: 0f) * 100).toInt()}% confianza)",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(PlenaSpacing.md))
                            
                            // Campos de resultado - editables
                            OutlinedTextField(
                                value = uiState.name,
                                onValueChange = { viewModel.setName(it) },
                                label = { Text("Nombre") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = uiState.calories,
                                onValueChange = { viewModel.setCalories(it) },
                                label = { Text("Calorías (kcal)") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.sm)
                            ) {
                                OutlinedTextField(
                                    value = uiState.protein,
                                    onValueChange = { viewModel.setProtein(it) },
                                    label = { Text("Prot") },
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = uiState.carbs,
                                    onValueChange = { viewModel.setCarbs(it) },
                                    label = { Text("Carbs") },
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = uiState.fat,
                                    onValueChange = { viewModel.setFat(it) },
                                    label = { Text("Grasas") },
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true
                                )
                            }

                            OutlinedTextField(
                                value = uiState.notes,
                                onValueChange = { viewModel.setNotes(it) },
                                label = { Text("Notas (opcional)") },
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 2
                            )
                        }
                    }

                    InputMode.MANUAL -> {
                        // Modo manual - todos los campos visibles desde el inicio
                        OutlinedTextField(
                            value = uiState.name,
                            onValueChange = { viewModel.setName(it) },
                            label = { Text("Nombre") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = uiState.calories,
                            onValueChange = { viewModel.setCalories(it) },
                            label = { Text("Calorías (kcal)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.sm)
                        ) {
                            OutlinedTextField(
                                value = uiState.protein,
                                onValueChange = { viewModel.setProtein(it) },
                                label = { Text("Prot (g)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = uiState.carbs,
                                onValueChange = { viewModel.setCarbs(it) },
                                label = { Text("Carbs (g)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = uiState.fat,
                                onValueChange = { viewModel.setFat(it) },
                                label = { Text("Grasas (g)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = uiState.notes,
                            onValueChange = { viewModel.setNotes(it) },
                            label = { Text("Notas (opcional)") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 2
                        )
                    }
                }

                Spacer(modifier = Modifier.height(PlenaSpacing.md))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar")
                    }

                    Spacer(modifier = Modifier.width(PlenaSpacing.sm))

                    TextButton(
                        onClick = {
                            val cal = uiState.calories.toIntOrNull() ?: 0
                            val prot = uiState.protein.toDoubleOrNull() ?: 0.0
                            val carb = uiState.carbs.toDoubleOrNull() ?: 0.0
                            val fatVal = uiState.fat.toDoubleOrNull() ?: 0.0

                            if (uiState.name.isNotBlank() && cal > 0) {
                                onLog(
                                    uiState.name,
                                    cal,
                                    prot,
                                    carb,
                                    fatVal,
                                    uiState.notes.ifBlank { null },
                                    if (uiState.hasAIResults) "ai_text" else "manual",
                                    uiState.aiConfidence
                                )
                                viewModel.resetState()
                                onDismiss()
                            }
                        },
                        enabled = uiState.name.isNotBlank() &&
                                  uiState.calories.toIntOrNull() != null &&
                                  (uiState.calories.toIntOrNull() ?: 0) > 0 &&
                                  // En modo DESCRIBE, solo habilitar si ya hay resultados AI
                                  (uiState.inputMode == InputMode.MANUAL || uiState.hasAIResults)
                    ) {
                        Text("Registrar")
                    }
                }
            }
        }
    }
}
