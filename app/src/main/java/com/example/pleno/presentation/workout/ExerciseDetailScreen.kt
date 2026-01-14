package com.example.pleno.presentation.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.pleno.core.theme.PlenaSpacing
import com.example.pleno.presentation.components.GhostDataBanner
import com.example.pleno.presentation.components.RestTimer
import com.example.pleno.presentation.components.SetInputRow
import com.example.pleno.presentation.components.SetItem

/**
 * Pantalla de Detalle de Ejercicio - Fase 8 (CRÍTICA)
 *
 * Funcionalidades clave:
 * - GhostDataBanner: Muestra última sesión
 * - Input de Sets: Peso, Reps, RPE
 * - Lista de Sets de hoy
 * - RestTimer: Temporizador de descanso
 */
@Composable
fun ExerciseDetailScreen(
    onBack: () -> Unit,
    viewModel: ExerciseDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Mostrar errores
    LaunchedEffect(state.error) {
        state.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp),
        floatingActionButton = {
            RestTimer()
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = PlenaSpacing.xl)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = PlenaSpacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                
                Spacer(modifier = Modifier.width(PlenaSpacing.sm))

                Text(
                    text = state.exerciseName,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(PlenaSpacing.lg)
                ) {
                    // 1. Ghost Data Banner (Si existe)
                    state.ghostData?.let { ghostData ->
                        item {
                            GhostDataBanner(ghostData = ghostData)
                        }
                    }

                    // 2. Input de Nuevo Set
                    item {
                        Text(
                            text = "Agregar Serie",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = PlenaSpacing.sm)
                        )
                        SetInputRow(
                            onSaveSet = { weight, reps, rpe, notes ->
                                viewModel.addSet(weight, reps, rpe, notes)
                            }
                        )
                    }

                    // 3. Separador
                    item {
                        Spacer(modifier = Modifier.height(PlenaSpacing.sm))
                        Text(
                            text = "Series de Hoy",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    // 4. Lista de Sets de Hoy
                    if (state.todaySets.isEmpty()) {
                        item {
                            Text(
                                text = "Aún no has registrado series hoy.",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = PlenaSpacing.md)
                            )
                        }
                    } else {
                        items(state.todaySets) { set ->
                            SetItem(
                                set = set,
                                onDelete = { viewModel.deleteSet(set.id) }
                            )
                        }
                    }

                    // Espaciado final para el FAB
                    item {
                        Spacer(modifier = Modifier.height(100.dp))
                    }
                }
            }
        }
    }
}
