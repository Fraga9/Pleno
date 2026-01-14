package com.example.pleno.presentation.nutrition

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.navigation.NavController
import com.example.pleno.core.navigation.Screen
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaSpacing
import com.example.pleno.presentation.components.AddMealDialog
import com.example.pleno.presentation.components.ExtraMealDialog
import com.example.pleno.presentation.components.FrequentMealCard
import com.example.pleno.presentation.components.MealLogItem

@Composable
fun NutritionScreen(
    navController: NavController,
    viewModel: NutritionViewModel = hiltViewModel()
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

    // Diálogo: Agregar/Editar Comida Frecuente
    if (state.showAddMealDialog) {
        AddMealDialog(
            editingMeal = state.editingMeal,
            onDismiss = { viewModel.dismissAddMealDialog() },
            onSave = { name, calories, protein, carbs, fat ->
                viewModel.saveFrequentMeal(name, calories, protein, carbs, fat)
            }
        )
    }

    // Diálogo: Agregar Extra
    if (state.showExtraMealDialog) {
        ExtraMealDialog(
            onDismiss = { viewModel.dismissExtraMealDialog() },
            onLog = { name, calories, protein, carbs, fat, notes, source, aiConfidence ->
                viewModel.logExtraMeal(name, calories, protein, carbs, fat, notes, source, aiConfidence)
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showExtraMealDialog() },
                shape = RoundedCornerShape(PlenaCorners.standard)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Extra")
            }
        }
    ) { paddingValues ->
        if (state.isLoading) {
            // Loading state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = PlenaSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(PlenaSpacing.lg)
            ) {
                // Título y totales del día
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = PlenaSpacing.md)
                    ) {
                        // Título con botón de estadísticas
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Nutrición",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            TextButton(
                                onClick = { navController.navigate(Screen.NutritionStats.route) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BarChart,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Estadísticas")
                            }
                        }

                        Spacer(modifier = Modifier.height(PlenaSpacing.sm))

                        // Totales del día
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${state.dailyNutrition.totalCalories} kcal",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Text(
                                text = "${state.dailyNutrition.totalProtein.toInt()}g prot",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                // Logs del día
                if (state.todayMealLogs.isNotEmpty()) {
                    item {
                        Text(
                            text = "Hoy (${state.todayMealLogs.size})",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = PlenaSpacing.md)
                        )
                    }

                    items(state.todayMealLogs) { mealLog ->
                        MealLogItem(
                            mealLog = mealLog,
                            onDelete = { viewModel.deleteMealLog(mealLog.id) }
                        )
                    }
                }

                // Comidas frecuentes
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = PlenaSpacing.xxl),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Comidas Frecuentes",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        FloatingActionButton(
                            onClick = { viewModel.showAddMealDialog() },
                            modifier = Modifier.height(40.dp),
                            shape = RoundedCornerShape(PlenaCorners.small)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Agregar comida frecuente"
                            )
                        }
                    }
                }

                if (state.frequentMeals.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(PlenaSpacing.xxxl),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No hay comidas frecuentes.\nAgrega una para empezar.",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(state.frequentMeals) { meal ->
                        FrequentMealCard(
                            meal = meal,
                            onTap = { multiplier -> viewModel.logFrequentMeal(meal.id, multiplier) },
                            onEdit = { viewModel.showEditMealDialog(meal) },
                            onDelete = { viewModel.deleteFrequentMeal(meal) },
                            onToggleFavorite = { viewModel.toggleFavorite(meal) }
                        )
                    }
                }

                // Espaciado final para FAB
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}
