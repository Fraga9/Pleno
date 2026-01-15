package com.example.pleno.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.star
import androidx.graphics.shapes.toPath
import com.example.pleno.core.theme.PlenaTextSize
import kotlin.math.roundToInt

/**
 * Anillo de progreso de calorías - Componente HERO del Dashboard
 *
 * Material Design 3 Expressive:
 * - Anillo flotante sin contenedor pesado
 * - Glow sutil que respira
 * - Colores vibrantes basados en progreso
 * - Animaciones fluidas con spring physics
 */
@Composable
fun CalorieProgressRing(
    caloriesConsumed: Int,
    caloriesGoal: Int,
    modifier: Modifier = Modifier
) {
    val progress = (caloriesConsumed.toFloat() / caloriesGoal).coerceIn(0f, 1f)

    // Spring animation para el progreso
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessLow
        ),
        label = "calorie_progress"
    )

    // Color dinámico vibrante basado en progreso
    val progressColor = when {
        progress >= 0.9f -> MaterialTheme.colorScheme.primary
        progress >= 0.7f -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.error
    }

    // Glow intensity basado en progreso
    val glowAlpha by animateFloatAsState(
        targetValue = if (progress >= 0.9f) 0.4f else 0.25f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium),
        label = "glow_alpha"
    )

    // Breathing animation sutil
    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing_scale"
    )

    // Estado de celebración
    var showCelebration by remember { mutableStateOf(false) }
    var hasReachedGoal by remember { mutableStateOf(false) }

    LaunchedEffect(progress) {
        if (progress >= 1f && !hasReachedGoal) {
            hasReachedGoal = true
            showCelebration = true
        } else if (progress < 1f) {
            hasReachedGoal = false
            showCelebration = false
        }
    }

    // Scale para número cuando cambia
    var lastCalories by remember { mutableIntStateOf(caloriesConsumed) }
    val numberScale by animateFloatAsState(
        targetValue = if (lastCalories != caloriesConsumed) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "number_scale",
        finishedListener = { lastCalories = caloriesConsumed }
    )

    // --- M3 Expressive Shapes & Morphing ---

    // Estado del morph (0f = Cookie, 1f = Star)
    val morphProgress by animateFloatAsState(
        targetValue = if (hasReachedGoal) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.7f,
            stiffness = Spring.StiffnessLow
        ),
        label = "morph_progress"
    )

    // Rotación suave para el sol/estrella
    val infiniteRotation = rememberInfiniteTransition(label = "rotation")
    val rotation by infiniteRotation.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_rotation"
    )

    // Definición de formas
    val shapes = remember {
        // "Cookie": 10-sided wavy polygon (Casi circular pero ondulado)
        val cookie = RoundedPolygon.star(
            numVerticesPerRadius = 12,
            innerRadius = 0.92f, // Muy suave, casi circulo
            rounding = CornerRounding(radius = 0.4f)
        )
        // "Star" (Sunny): 8-point star (Más picuda y distintiva)
        val star = RoundedPolygon.star(
            numVerticesPerRadius = 8,
            innerRadius = 0.65f, // Puntas más profundas
            rounding = CornerRounding(radius = 0.15f) // Puntas más afiladas
        )
        Morph(cookie, star)
    }

    Box(
        modifier = modifier.size(240.dp),
        contentAlignment = Alignment.Center
    ) {
        // Background Morphing Shape (Reemplaza al glow simple)
        Canvas(
            modifier = Modifier
                .size(260.dp) // Tamaño del canvas para la forma de fondo
                .scale(breathingScale)
        ) {
            // Calcular el path interpolado
            val morphPath = shapes.toPath(progress = morphProgress).asComposePath()

            // Calcular escala para llenar el canvas (las formas son ~2.0 de ancho/alto: -1 a 1)
            // Queremos que llene el canvas (size.minDimension) dejando un pequeño margen
            val shapeSize = 2f // Tamaño aproximado de la forma normalizada
            val targetSize = size.minDimension
            val scaleFactor = targetSize / shapeSize

            rotate(degrees = rotation * morphProgress) {
                translate(left = size.width / 2, top = size.height / 2) {
                    scale(scale = scaleFactor) {
                        // Dibujar relleno
                        drawPath(
                            path = morphPath,
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    progressColor.copy(alpha = if (hasReachedGoal) 0.3f else 0.15f),
                                    progressColor.copy(alpha = if (hasReachedGoal) 0.1f else 0.05f),
                                    Color.Transparent
                                ),
                                radius = 1f // Radio relativo al espacio escalado (aprox 1.0)
                            )
                        )
                        
                        // Dibujar borde para definición extra
                        drawPath(
                            path = morphPath,
                            color = progressColor.copy(alpha = if (hasReachedGoal) 0.5f else 0.2f),
                            style = Stroke(width = 0.015f) // Stroke relativo a la escala (muy fino)
                        )
                    }
                }
            }
        }

        // Track ring (background)
        Canvas(modifier = Modifier.size(220.dp)) {
            drawArc(
                color = Color.White.copy(alpha = 0.08f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(
                    width = 20.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )
        }

        // Progress arc con gradiente
        Canvas(modifier = Modifier.size(220.dp)) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        progressColor.copy(alpha = 0.7f),
                        progressColor,
                        progressColor
                    )
                ),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(
                    width = 20.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )
        }

        // Contenido central
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Número principal con scale animation
            // Ajuste de tamaño para soportar 4 dígitos (ej. 2850)
            Text(
                text = caloriesConsumed.toString(),
                modifier = Modifier.scale(numberScale),
                fontSize = if (caloriesConsumed > 999) 56.sp else PlenaTextSize.displayLarge, // Reducir si son 4 dígitos
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                letterSpacing = (-2).sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "de $caloriesGoal", // "kcal" removido para ahorrar espacio vertical
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${(progress * 100).roundToInt()}%",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = progressColor
            )
        }
    }
}
