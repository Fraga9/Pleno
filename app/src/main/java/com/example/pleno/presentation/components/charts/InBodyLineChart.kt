package com.example.pleno.presentation.components.charts

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pleno.domain.model.InBodyLog
import java.time.format.DateTimeFormatter

/**
 * Enum para seleccionar qué métrica de InBody graficar
 */
enum class InBodyMetric {
    MUSCLE,      // Masa muscular esquelética (kg)
    BODY_FAT,    // Porcentaje de grasa corporal (%)
    WATER,       // Agua corporal (L)
    BMR          // Tasa metabólica basal (kcal)
}

private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM")

@Composable
fun InBodyLineChart(
    logs: List<InBodyLog>,
    metric: InBodyMetric,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val errorColor = MaterialTheme.colorScheme.error
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    // Color según la métrica
    val metricColor = when (metric) {
        InBodyMetric.MUSCLE -> primaryColor          // Azul para músculo
        InBodyMetric.BODY_FAT -> errorColor         // Rojo para grasa
        InBodyMetric.WATER -> tertiaryColor         // Púrpura para agua
        InBodyMetric.BMR -> primaryColor.copy(alpha = 0.8f) // Azul oscuro para BMR
    }

    if (logs.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No hay mediciones disponibles",
                color = onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
        return
    }

    val sortedLogs = remember(logs) { logs.sortedBy { it.date } }
    val yValues = remember(sortedLogs, metric) {
        sortedLogs.map { log ->
            when (metric) {
                InBodyMetric.MUSCLE -> log.skeletalMuscleMassKg
                InBodyMetric.BODY_FAT -> log.bodyFatPercent
                InBodyMetric.WATER -> log.bodyWaterLiters
                InBodyMetric.BMR -> log.basalMetabolicRate.toDouble()
            }
        }
    }

    // Calcular min/max para escalar
    val minVal = (yValues.minOrNull() ?: 0.0).toFloat() * 0.95f
    val maxVal = (yValues.maxOrNull() ?: 100.0).toFloat() * 1.05f

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(top = 16.dp, bottom = 24.dp, start = 16.dp, end = 16.dp)
    ) {
        val width = size.width
        val height = size.height
        val xStep = if (sortedLogs.size > 1) width / (sortedLogs.size - 1) else 0f

        fun getY(value: Number): Float {
            val range = maxVal - minVal
            if (range == 0f) return height / 2
            val normalized = (value.toFloat() - minVal) / range
            return height - (normalized * height)
        }

        if (sortedLogs.isNotEmpty()) {
            val path = Path()
            var previousPoint = Offset(0f, 0f)

            sortedLogs.forEachIndexed { index, _ ->
                val x = if (sortedLogs.size > 1) index * xStep else width / 2
                val y = getY(yValues[index])
                val point = Offset(x, y)

                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    val controlPoint1 = Offset((previousPoint.x + x) / 2, previousPoint.y)
                    val controlPoint2 = Offset((previousPoint.x + x) / 2, y)
                    path.cubicTo(
                        controlPoint1.x, controlPoint1.y,
                        controlPoint2.x, controlPoint2.y,
                        x, y
                    )
                }
                previousPoint = point
                
                // Puntos
                drawCircle(
                    color = metricColor,
                    radius = 4.dp.toPx(),
                    center = point
                )
                
                // Inner dot white
                drawCircle(
                    color = Color.White,
                    radius = 2.dp.toPx(),
                    center = point
                )
            }

            // Dibujar línea
            drawPath(
                path = path,
                color = metricColor,
                style = Stroke(
                    width = 3.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Relleno degradado
            if (sortedLogs.size > 1) {
                val fillPath = Path()
                fillPath.addPath(path)
                fillPath.lineTo(width, height)
                fillPath.lineTo(0f, height)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            metricColor.copy(alpha = 0.15f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = height
                    )
                )
            }

            // Etiquetas Eje X
            val textPaint = Paint().apply {
                color = onSurfaceVariant.copy(alpha = 0.6f).toArgb()
                textSize = 10.sp.toPx()
                textAlign = Paint.Align.CENTER
            }

            val indicesToDraw = if (sortedLogs.size > 4) {
                listOf(0, sortedLogs.size / 2, sortedLogs.size - 1)
            } else {
                sortedLogs.indices.toList()
            }

            indicesToDraw.forEach { index ->
                val dateStr = sortedLogs[index].date.format(dateFormatter)
                val x = if (sortedLogs.size > 1) index * xStep else width / 2
                val adjustedX = x.coerceIn(20f, width - 20f)
                
                drawContext.canvas.nativeCanvas.drawText(
                    dateStr,
                    adjustedX,
                    height + 20.dp.toPx(),
                    textPaint
                )
            }
        }
    }
}