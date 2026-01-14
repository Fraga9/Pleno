package com.example.pleno.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pleno.core.theme.PlenaSpacing

/**
 * Fila de input para agregar una nueva serie
 *
 * Campos:
 * - Peso (kg)
 * - Reps
 * - RPE (1-10, Rate of Perceived Exertion)
 * - Notas (opcional)
 */
@Composable
fun SetInputRow(
    onSaveSet: (weightKg: Double, reps: Int, rpe: Int?, notes: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }
    var rpe by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PlenaSpacing.md)
    ) {
        // Fila 1: Peso, Reps, RPE
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Peso
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("Peso (kg)") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            // Reps
            OutlinedTextField(
                value = reps,
                onValueChange = { reps = it },
                label = { Text("Reps") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            // RPE
            OutlinedTextField(
                value = rpe,
                onValueChange = { rpe = it },
                label = { Text("RPE") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
        }

        // Fila 2: Notas (opcional)
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notas (opcional)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Botón Guardar
        Button(
            onClick = {
                val weightVal = weight.toDoubleOrNull() ?: 0.0
                val repsVal = reps.toIntOrNull() ?: 0
                val rpeVal = rpe.toIntOrNull()
                val notesVal = notes.ifBlank { null }

                if (weightVal > 0 && repsVal > 0) {
                    onSaveSet(weightVal, repsVal, rpeVal, notesVal)
                    // Limpiar campos después de guardar
                    weight = ""
                    reps = ""
                    rpe = ""
                    notes = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = weight.toDoubleOrNull() != null &&
                      weight.toDoubleOrNull()!! > 0 &&
                      reps.toIntOrNull() != null &&
                      reps.toIntOrNull()!! > 0
        ) {
            Text("Agregar Serie")
        }
    }
}
