package com.example.pleno.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pleno.domain.model.WeightLog
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottomAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStartAxis
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Gráfico de historial de peso usando Vico Charts 2.0
 */
@Composable
fun WeightChart(
    weightLogs: List<WeightLog>,
    modifier: Modifier = Modifier
) {
    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(weightLogs) {
        withContext(Dispatchers.Default) {
            modelProducer.runTransaction {
                // Invertimos la lista para que vaya cronológicamente (antiguo -> nuevo)
                val sortedLogs = weightLogs.sortedBy { it.date }
                
                // Mapeamos a X (días desde epoch o índice) e Y (peso)
                // Usaremos índice simple 0..N para simplificar, 
                // idealmente mapearíamos fechas reales.
                lineSeries {
                    series(
                        x = sortedLogs.mapIndexed { index, _ -> index },
                        y = sortedLogs.map { it.weightKg }
                    )
                }
            }
        }
    }

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(),
            startAxis = rememberStartAxis(),
            bottomAxis = rememberBottomAxis(),
        ),
        modelProducer = modelProducer,
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
    )
}
