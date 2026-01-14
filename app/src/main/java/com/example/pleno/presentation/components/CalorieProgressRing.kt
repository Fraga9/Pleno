package com.example.pleno.presentation.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import com.example.pleno.core.theme.ExpressiveShapes
import com.example.pleno.core.theme.PlenaAlpha
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaTextSize
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import kotlin.math.roundToInt

/**
 * Anillo de progreso de calorías - Componente HERO del Dashboard
 *
 * Características:
 * - Anillo circular de 240dp
 * - Números expresivos grandes (72sp+)
 * - Animación suave del progreso
 * - Color dinámico (verde si alcanza meta, rojo si falta)
 * - Material 3 Expresivo
 */
@Composable
fun CalorieProgressRing(
    caloriesConsumed: Int,
    caloriesGoal: Int,
    modifier: Modifier = Modifier
) {
    val progress = (caloriesConsumed.toFloat() / caloriesGoal).coerceIn(0f, 1f)

    // M3 Expressive Tactic 5: Spring physics for fluid, natural motion
    // Replaces linear tween with physics-based animation
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(
            dampingRatio = 0.65f, // Natural bounce
            stiffness = Spring.StiffnessLow // Elegant, not jarring
        ),
        label = "calorie_progress"
    )

    // Infinite transition for background shape rotation
    val infiniteTransition = rememberInfiniteTransition(label = "background_rotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = InfiniteRepeatableSpec(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // Dynamic color based on progress - M3 Expressive Tactic 2: Rich Colors
    val progressColor = when {
        progress >= 0.9f -> MaterialTheme.colorScheme.primary // Goal achieved - celebration!
        progress >= 0.7f -> MaterialTheme.colorScheme.tertiary // Getting close
        else -> MaterialTheme.colorScheme.error // Need more calories
    }
    
    // Secondary color for gradient effect
    val progressColorSecondary = when {
        progress >= 0.9f -> MaterialTheme.colorScheme.primaryContainer
        progress >= 0.7f -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.errorContainer
    }

    // M3 Expressive Tactic 7: Hero Moment
    // This is THE key interaction - make it emotionally impactful
    Box(
        modifier = modifier.size(280.dp), // Increased for decorative shapes
        contentAlignment = Alignment.Center
    ) {
        // M3 Expressive: Decorative abstract background shape (SoftBurst)
        Box(
            modifier = Modifier
                .size(240.dp)
                .rotate(rotation)
                .clip(ExpressiveShapes.SoftBurst)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            progressColor.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Glow effect behind the ring for depth
        Canvas(modifier = Modifier.size(280.dp)) {
            drawCircle(
                color = progressColor.copy(alpha = 0.1f),
                radius = 120.dp.toPx()
            )
        }
        
        // Track ring (background)
        Canvas(modifier = Modifier.size(260.dp)) {
            drawArc(
                color = Color.White.copy(alpha = 0.08f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(
                    width = 28.dp.toPx(), // Thicker for prominence
                    cap = StrokeCap.Round
                )
            )
        }

        // Progress arc with gradient effect
        Canvas(modifier = Modifier.size(260.dp)) {
            // Main progress arc
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(
                    width = 28.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )
        }

        // Central content - HERO numbers with M3 Expressive emphasis
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Primary number - Maximum expressivity (Tactic 3)
            Text(
                text = caloriesConsumed.toString(),
                fontSize = PlenaTextSize.displayLarge, // 72sp
                fontWeight = FontWeight.Black, // Maximum weight for impact
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = PlenaTextSize.displayLarge,
                letterSpacing = (-1).sp // Tight tracking for drama
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Goal text with subtle emphasis
            Text(
                text = "de $caloriesGoal kcal",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Percentage with dynamic color - matching progress
            Text(
                text = "${(progress * 100).roundToInt()}%",
                fontSize = 28.sp, // Larger for emphasis
                fontWeight = FontWeight.Bold,
                color = progressColor
            )
        }
    }
}
