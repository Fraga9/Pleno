package com.example.pleno.presentation.components.charts

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pleno.core.theme.PlenaAlpha
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaElevation
import com.example.pleno.core.theme.PlenaSemanticColors
import com.example.pleno.domain.model.DailyNutritionSummary
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

// Formato amigable: "Lun 9", "Mar 10"
private fun formatDayLabel(dateString: String): String {
    return try {
        val date = java.time.LocalDate.parse(dateString)
        val dayOfWeek = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("es", "ES"))
            .replaceFirstChar { it.uppercase() }
            .take(3)
        "$dayOfWeek ${date.dayOfMonth}"
    } catch (e: Exception) {
        dateString.takeLast(2) // Fallback: solo los últimos 2 dígitos (día)
    }
}

/**
 * Gráfica de tendencia de calorías premium
 * 
 * Material Design 3 Expressive con:
 * - Eje Y visible con etiquetas cada 400 kcal
 * - Grid horizontal alineado
 * - Curvas bezier suaves
 * - Relleno degradado premium
 * - Líneas de referencia visibles (Meta y TDEE) con etiquetas
 * - Tooltip interactivo con fecha, calorías y comparación vs meta
 */
@Composable
fun CalorieTrendChart(
    dailyData: List<DailyNutritionSummary>,
    targetCalories: Int,
    maintenanceCalories: Int,
    modifier: Modifier = Modifier
) {
    val cardColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = PlenaAlpha.glass)
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val inverseSurface = MaterialTheme.colorScheme.inverseSurface
    val inverseOnSurface = MaterialTheme.colorScheme.inverseOnSurface
    
    // Colores más distintivos para las líneas de referencia
    val metaColor = Color(0xFFE57373)  // Rojo rosado vibrante para Meta
    val tdeeColor = Color(0xFF81C784)  // Verde suave para TDEE

    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp),  // Más altura para acomodar etiquetas
        shape = RoundedCornerShape(PlenaCorners.standard),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = PlenaElevation.small)
    ) {
        if (dailyData.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Sin datos suficientes", color = onSurfaceVariant)
            }
        } else {
            val sortedData = remember(dailyData) { dailyData.sortedBy { it.date } }
            
            val yAxisStep = 400f
            val consumptionValues = sortedData.map { it.totalCalories }
            val minConsumed = consumptionValues.minOrNull()?.toFloat() ?: 0f
            val maxConsumed = consumptionValues.maxOrNull()?.toFloat() ?: 0f
            
            val allRelevantValues = listOf(minConsumed, maxConsumed, targetCalories.toFloat(), maintenanceCalories.toFloat())
            val dataMin = allRelevantValues.minOrNull() ?: 0f
            val dataMax = allRelevantValues.maxOrNull() ?: 2400f
            
            val minY = (floor((dataMin * 0.9f) / yAxisStep) * yAxisStep).coerceAtLeast(0f)
            val maxY = ceil((dataMax * 1.05f) / yAxisStep) * yAxisStep

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = 8.dp,
                        end = 16.dp,
                        top = 24.dp,
                        bottom = 44.dp  // Más espacio para etiquetas X
                    )
                    .pointerInput(sortedData) {
                        detectTapGestures { tapOffset ->
                            val yAxisWidth = 44.dp.toPx()
                            val chartLeft = yAxisWidth
                            val chartRight = size.width - 8.dp.toPx()
                            val chartWidth = chartRight - chartLeft
                            val xStep = if (sortedData.size > 1) chartWidth / (sortedData.size - 1) else 0f
                            
                            if (sortedData.isNotEmpty() && xStep > 0) {
                                val relativeX = tapOffset.x - chartLeft
                                val estimatedIndex = (relativeX / xStep).toInt().coerceIn(0, sortedData.size - 1)
                                val pointX = chartLeft + (estimatedIndex * xStep)
                                if (abs(tapOffset.x - pointX) < 30.dp.toPx()) {
                                    selectedIndex = if (selectedIndex == estimatedIndex) null else estimatedIndex
                                } else {
                                    selectedIndex = null
                                }
                            }
                        }
                    }
            ) {
                val totalWidth = size.width
                val totalHeight = size.height
                
                val yAxisWidth = 44.dp.toPx()
                val chartLeft = yAxisWidth
                val chartRight = totalWidth - 8.dp.toPx()
                val chartWidth = chartRight - chartLeft
                val chartTop = 0f
                val chartBottom = totalHeight
                val chartHeight = chartBottom - chartTop
                
                val xStep = if (sortedData.size > 1) chartWidth / (sortedData.size - 1) else 0f
                
                fun getY(value: Number): Float {
                    val range = maxY - minY
                    if (range <= 0f) return chartHeight / 2
                    val normalized = (value.toFloat() - minY) / range
                    return chartBottom - (normalized * chartHeight)
                }
                
                val yLabels = generateSequence(minY) { it + yAxisStep }
                    .takeWhile { it <= maxY }
                    .toList()

                val yAxisPaint = Paint().apply {
                    color = onSurfaceVariant.copy(alpha = 0.6f).toArgb()
                    textSize = 11.sp.toPx()
                    textAlign = Paint.Align.RIGHT
                    isAntiAlias = true
                }
                
                // 1. Grid horizontal
                yLabels.forEach { value ->
                    val y = getY(value)
                    drawLine(
                        color = onSurfaceVariant.copy(alpha = 0.08f),
                        start = Offset(chartLeft, y),
                        end = Offset(chartRight, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        value.toInt().toString(),
                        yAxisWidth - 8.dp.toPx(),
                        y + 4.dp.toPx(),
                        yAxisPaint
                    )
                }

                // 2. Líneas de Referencia MÁS VISIBLES con etiquetas
                val labelPaint = Paint().apply {
                    textSize = 9.sp.toPx()
                    isAntiAlias = true
                    isFakeBoldText = true
                }
                
                // TDEE (verde)
                val tdeeY = getY(maintenanceCalories)
                if (tdeeY in chartTop..chartBottom) {
                    drawLine(
                        color = tdeeColor,
                        start = Offset(chartLeft, tdeeY),
                        end = Offset(chartRight, tdeeY),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    )
                    // Etiqueta TDEE
                    labelPaint.color = tdeeColor.toArgb()
                    drawContext.canvas.nativeCanvas.drawText(
                        "TDEE",
                        chartRight - 28.dp.toPx(),
                        tdeeY - 4.dp.toPx(),
                        labelPaint
                    )
                }

                // Meta (rojo rosado)
                val targetY = getY(targetCalories)
                if (targetY in chartTop..chartBottom) {
                    drawLine(
                        color = metaColor,
                        start = Offset(chartLeft, targetY),
                        end = Offset(chartRight, targetY),
                        strokeWidth = 2.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                    // Etiqueta Meta
                    labelPaint.color = metaColor.toArgb()
                    drawContext.canvas.nativeCanvas.drawText(
                        "Meta",
                        chartRight - 28.dp.toPx(),
                        targetY - 4.dp.toPx(),
                        labelPaint
                    )
                }

                // 3. Gráfica de Consumo
                if (sortedData.isNotEmpty()) {
                    val path = Path()
                    val points = mutableListOf<Offset>()

                    sortedData.forEachIndexed { index, item ->
                        val x = if (sortedData.size > 1) chartLeft + (index * xStep) else (chartLeft + chartRight) / 2
                        val y = getY(item.totalCalories)
                        points.add(Offset(x, y))

                        if (index == 0) {
                            path.moveTo(x, y)
                        } else {
                            val prev = points[index - 1]
                            val controlX = (prev.x + x) / 2
                            path.cubicTo(controlX, prev.y, controlX, y, x, y)
                        }
                    }

                    // Relleno degradado
                    if (sortedData.size > 1) {
                        val fillPath = Path()
                        fillPath.addPath(path)
                        fillPath.lineTo(points.last().x, chartBottom)
                        fillPath.lineTo(points.first().x, chartBottom)
                        fillPath.close()
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(primaryColor.copy(alpha = 0.25f), Color.Transparent),
                                startY = chartTop, 
                                endY = chartBottom
                            )
                        )
                    }

                    // Línea principal
                    drawPath(
                        path = path,
                        color = primaryColor,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Puntos
                    points.forEachIndexed { index, point ->
                        val isSelected = selectedIndex == index
                        val radius = if (isSelected) 7.dp.toPx() else 5.dp.toPx()
                        val innerRadius = if (isSelected) 3.5.dp.toPx() else 2.5.dp.toPx()
                        
                        drawCircle(color = primaryColor, radius = radius, center = point)
                        drawCircle(color = cardColor, radius = innerRadius, center = point)
                    }

                    // 5. Tooltip ENRIQUECIDO
                    selectedIndex?.let { index ->
                        if (index in points.indices) {
                            val point = points[index]
                            val data = sortedData[index]
                            
                            // Línea vertical punteada
                            drawLine(
                                color = onSurfaceVariant.copy(alpha = 0.5f),
                                start = Offset(point.x, point.y + 10.dp.toPx()),
                                end = Offset(point.x, chartBottom),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                            )
                            
                            // Calcular diferencia vs meta
                            val diff = data.totalCalories - targetCalories
                            val diffSign = if (diff >= 0) "+" else ""
                            val diffText = "$diffSign$diff vs meta"
                            
                            // Línea 1: Fecha (ej: "Sáb 11")
                            val dateText = formatDayLabel(data.date)
                            // Línea 2: Calorías
                            val calText = "${data.totalCalories} kcal"
                            
                            val tooltipPaint = Paint().apply {
                                color = inverseOnSurface.toArgb()
                                textSize = 11.sp.toPx()
                                textAlign = Paint.Align.CENTER
                                isAntiAlias = true
                            }
                            val boldPaint = Paint().apply {
                                color = inverseOnSurface.toArgb()
                                textSize = 13.sp.toPx()
                                textAlign = Paint.Align.CENTER
                                isAntiAlias = true
                                isFakeBoldText = true
                            }
                            val diffPaint = Paint().apply {
                                color = if (diff >= 0) metaColor.toArgb() else tdeeColor.toArgb()
                                textSize = 10.sp.toPx()
                                textAlign = Paint.Align.CENTER
                                isAntiAlias = true
                                isFakeBoldText = true
                            }
                            
                            val maxTextWidth = maxOf(
                                tooltipPaint.measureText(dateText),
                                boldPaint.measureText(calText),
                                diffPaint.measureText(diffText)
                            )
                            val pillWidth = maxTextWidth + 28.dp.toPx()
                            val pillHeight = 56.dp.toPx()  // Más alto para 3 líneas
                            val pillX = (point.x - pillWidth / 2).coerceIn(chartLeft, chartRight - pillWidth)
                            val pillY = (point.y - pillHeight - 14.dp.toPx()).coerceAtLeast(0f)
                            
                            // Pill
                            drawRoundRect(
                                color = inverseSurface,
                                topLeft = Offset(pillX, pillY),
                                size = Size(pillWidth, pillHeight),
                                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                            )
                            
                            // Textos del tooltip
                            val centerX = pillX + pillWidth / 2
                            drawContext.canvas.nativeCanvas.drawText(
                                dateText, centerX, pillY + 16.dp.toPx(), tooltipPaint
                            )
                            drawContext.canvas.nativeCanvas.drawText(
                                calText, centerX, pillY + 32.dp.toPx(), boldPaint
                            )
                            drawContext.canvas.nativeCanvas.drawText(
                                diffText, centerX, pillY + 48.dp.toPx(), diffPaint
                            )
                        }
                    }
                }

                // 4. Eje X con formato amigable
                val xAxisPaint = Paint().apply {
                    color = onSurfaceVariant.copy(alpha = 0.7f).toArgb()
                    textSize = 10.sp.toPx()
                    textAlign = Paint.Align.CENTER
                    isAntiAlias = true
                }

                val indicesToDraw = when {
                    sortedData.size <= 5 -> sortedData.indices.toList()
                    sortedData.size <= 10 -> sortedData.indices.filter { it % 2 == 0 || it == sortedData.size - 1 }
                    else -> listOf(0, sortedData.size / 2, sortedData.size - 1)
                }

                indicesToDraw.forEach { index ->
                    val dateStr = formatDayLabel(sortedData[index].date)
                    val x = if (sortedData.size > 1) chartLeft + (index * xStep) else (chartLeft + chartRight) / 2
                    drawContext.canvas.nativeCanvas.drawText(
                        dateStr, 
                        x, 
                        chartBottom + 28.dp.toPx(), 
                        xAxisPaint
                    )
                }
            }
        }
    }
}