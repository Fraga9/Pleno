package com.example.pleno.presentation.nutrition.stats

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.pleno.core.theme.PlenaSpacing
import com.example.pleno.presentation.components.CaloricBalanceCard
import com.example.pleno.presentation.components.InsightCard
import com.example.pleno.presentation.components.NutritionStatsCard
import com.example.pleno.presentation.components.PeriodSelector
import com.example.pleno.presentation.components.charts.CalorieTrendChart
import com.example.pleno.presentation.components.charts.MacroPieChart

/**
 * Pantalla de Estadísticas de Nutrición
 * Muestra análisis por período con gráficas, metas dinámicas y estadísticas
 * 
 * NOTA: Esta pantalla NO usa Scaffold propio para evitar doble padding
 * ya que MainActivity ya proporciona el padding necesario
 */
@Composable
fun NutritionStatsScreen(
    onBack: () -> Unit,
    viewModel: NutritionStatsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (state.stats?.hasSufficientData != true) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            ScreenHeader(
                title = "Estadísticas",
                onBack = onBack
            )
            
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay datos de nutrición en este período.\nRegistra tus comidas para ver estadísticas.",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    } else {
        val stats = state.stats!!

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header fijo
            ScreenHeader(
                title = "Estadísticas",
                onBack = onBack
            )
            
            // Selector de período fuera de la animación para respuesta inmediata
            Box(modifier = Modifier.padding(horizontal = PlenaSpacing.xl)) {
                PeriodSelector(
                    selectedPeriod = state.selectedPeriod,
                    onPeriodSelected = { viewModel.selectPeriod(it) }
                )
            }

            Spacer(modifier = Modifier.height(PlenaSpacing.lg))

            // Contenido scrolleable con animación
            AnimatedContent(
                targetState = stats,
                transitionSpec = {
                    fadeIn().togetherWith(fadeOut())
                },
                label = "StatsTransition"
            ) { currentStats ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PlenaSpacing.xl),
                    verticalArrangement = Arrangement.spacedBy(PlenaSpacing.xl)
                ) {
                    // Gráfica de tendencia de calorías
                    Text(
                        text = "Tendencia de Calorías",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    CalorieTrendChart(
                        dailyData = currentStats.dailyData,
                        targetCalories = currentStats.dynamicGoals.calorieTarget,
                        maintenanceCalories = currentStats.dynamicGoals.maintenanceCalories
                    )
                    
                    // Leyenda de la gráfica
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.lg)
                    ) {
                        LegendItem(
                            color = MaterialTheme.colorScheme.primary,
                            label = "Consumo"
                        )
                        LegendItem(
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f),
                            label = "Meta (${currentStats.dynamicGoals.calorieTarget} kcal)"
                        )
                        LegendItem(
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                            label = "TDEE (${currentStats.dynamicGoals.maintenanceCalories} kcal)"
                        )
                    }

                    // Balance calórico acumulado
                    Text(
                        text = "Balance del Período",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    CaloricBalanceCard(balance = currentStats.caloricBalance)

                    // Estadísticas principales
                    Text(
                        text = "Resumen",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.md)
                    ) {
                        NutritionStatsCard(
                            title = "Promedio Calorías",
                            value = "${currentStats.averageCalories}",
                            subtitle = "kcal/día",
                            modifier = Modifier.weight(1f)
                        )

                        NutritionStatsCard(
                            title = "Promedio Proteína",
                            value = "${currentStats.averageProtein.toInt()}g",
                            subtitle = "meta: ${currentStats.dynamicGoals.proteinTarget}g",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.md)
                    ) {
                        NutritionStatsCard(
                            title = "Días en Meta",
                            value = "${currentStats.daysOnTarget}/${currentStats.dailyData.size}",
                            subtitle = "${currentStats.adherencePercent}% adherencia",
                            modifier = Modifier.weight(1f)
                        )

                        NutritionStatsCard(
                            title = "Día Más Alto",
                            value = "${currentStats.highestDay?.totalCalories ?: 0}",
                            subtitle = "kcal",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Distribución de macros
                    Text(
                        text = "Distribución de Macros",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    MacroPieChart(distribution = currentStats.macroDistribution)

                    // Insights
                    if (state.insights.isNotEmpty()) {
                        Text(
                            text = "Insights",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        state.insights.forEach { insight ->
                            InsightCard(
                                title = insight.title,
                                description = insight.description,
                                type = insight.type
                            )
                        }
                    }

                    // Espaciado final
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

@Composable
private fun LegendItem(
    color: androidx.compose.ui.graphics.Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.sm)
    ) {
        androidx.compose.foundation.Canvas(
            modifier = Modifier.height(12.dp).width(12.dp)
        ) {
            drawCircle(color = color, radius = 6.dp.toPx())
        }
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Header reutilizable para pantallas secundarias
 */
@Composable
private fun ScreenHeader(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PlenaSpacing.md, vertical = PlenaSpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
