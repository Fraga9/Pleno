package com.example.pleno.presentation.inbody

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
import com.example.pleno.presentation.components.InBodyComparisonCard
import com.example.pleno.presentation.components.InBodyHistoryTable
import com.example.pleno.presentation.components.InsightCard
import com.example.pleno.presentation.components.charts.InBodyLineChart
import com.example.pleno.presentation.components.charts.InBodyMetric

/**
 * Pantalla de Análisis InBody
 * Muestra gráficas de tendencia, comparaciones e insights
 * 
 * NOTA: Esta pantalla NO usa Scaffold propio para evitar doble padding
 * ya que MainActivity ya proporciona el padding necesario
 */
@Composable
fun InBodyAnalysisScreen(
    onBack: () -> Unit,
    viewModel: InBodyAnalysisViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (!state.hasSufficientData) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            ScreenHeader(
                title = "Análisis InBody",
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
                    text = "No hay mediciones InBody.\nRegistra una medición para ver análisis.",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header fijo
            ScreenHeader(
                title = "Análisis InBody",
                onBack = onBack
            )
            
            // Contenido scrolleable
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PlenaSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(PlenaSpacing.xl)
            ) {
                // Comparación última vs anterior
                state.comparison?.let { comparison ->
                    Text(
                        text = "Comparación",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    InBodyComparisonCard(comparison = comparison)
                }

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

                // Gráficas de tendencia
                Text(
                    text = "Tendencias",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                // Masa Muscular
                Text(
                    text = "Masa Muscular Esquelética (kg)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
                InBodyLineChart(
                    logs = state.allLogs,
                    metric = InBodyMetric.MUSCLE
                )

                // Grasa Corporal
                Text(
                    text = "Porcentaje de Grasa Corporal (%)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
                InBodyLineChart(
                    logs = state.allLogs,
                    metric = InBodyMetric.BODY_FAT
                )

                // Agua Corporal
                Text(
                    text = "Agua Corporal (L)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
                InBodyLineChart(
                    logs = state.allLogs,
                    metric = InBodyMetric.WATER
                )

                // BMR
                Text(
                    text = "Tasa Metabólica Basal (kcal)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
                InBodyLineChart(
                    logs = state.allLogs,
                    metric = InBodyMetric.BMR
                )

                // Historial completo
                Text(
                    text = "Historial",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                InBodyHistoryTable(logs = state.allLogs)

                // Espaciado final para el bottom nav
                Spacer(modifier = Modifier.height(PlenaSpacing.xl))
            }
        }
    }
}

/**
 * Header reutilizable para pantallas secundarias
 */
@Composable
private fun ScreenHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PlenaSpacing.sm, vertical = PlenaSpacing.md),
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
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
