package com.example.pleno.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaSpacing

/**
 * Diálogo para importar datos de InBody
 * Actualizado con los 5 pilares: Peso, SMM, PBF, TBW (L) y BMR.
 */
@Composable
fun InBodyDialog(
    onDismiss: () -> Unit,
    onSave: (weight: Double, muscle: Double, fatPercent: Double, waterLiters: Double, bmr: Int) -> Unit
) {
    var weight by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf("") }
    var fatPercent by remember { mutableStateOf("") }
    var water by remember { mutableStateOf("") }
    var bmr by remember { mutableStateOf("") }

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
                Text(
                    text = "Registro InBody",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Peso
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Peso (kg)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                // Músculo
                OutlinedTextField(
                    value = muscle,
                    onValueChange = { muscle = it },
                    label = { Text("Masa M. Esquelética (kg)") }, // SMM
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                // Grasa %
                OutlinedTextField(
                    value = fatPercent,
                    onValueChange = { fatPercent = it },
                    label = { Text("Grasa Corporal (%)") }, // PBF
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                // Agua (L) y BMR
                Row(horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.sm)) {
                    OutlinedTextField(
                        value = water,
                        onValueChange = { water = it },
                        label = { Text("Agua (L)") }, // TBW
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = bmr,
                        onValueChange = { bmr = it },
                        label = { Text("BMR (kcal)") }, // BMR
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(PlenaSpacing.md))

                // Botones
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar")
                    }

                    TextButton(
                        onClick = {
                            val w = weight.toDoubleOrNull()
                            val m = muscle.toDoubleOrNull()
                            val f = fatPercent.toDoubleOrNull()
                            val wa = water.toDoubleOrNull() ?: 0.0
                            val b = bmr.toIntOrNull() ?: 0

                            if (w != null && m != null && f != null) {
                                onSave(w, m, f, wa, b)
                            }
                        },
                        enabled = weight.isNotBlank() && muscle.isNotBlank() && fatPercent.isNotBlank()
                    ) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}