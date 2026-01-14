package com.example.pleno.presentation.components

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pleno.core.theme.ExpressiveShapes
import com.example.pleno.core.theme.PlenaAlpha
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaSpacing
import com.example.pleno.core.theme.PlenaTextSize
import kotlin.math.roundToInt

/**
 * Contador de agua con barra de progreso
 *
 * Características:
 * - Muestra ml consumidos / meta (3000ml)
 * - Barra de progreso animada
 * - Botones +250ml / -250ml (undo) con vibración
 * - Porcentaje de progreso
 * - Material 3 Expresivo
 */
@Composable
fun WaterCounter(
    waterMl: Int,
    waterGoal: Int,
    onAddWater: () -> Unit,
    onRemoveWater: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val progress = (waterMl.toFloat() / waterGoal).coerceIn(0f, 1f)

    // Función para vibrar
    fun vibrate() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(VibratorManager::class.java)
                val vibrator = vibratorManager?.defaultVibrator
                vibrator?.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Vibrator::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(30)
                }
            }
        } catch (e: Exception) {
            // Ignorar si no hay vibrador disponible
        }
    }

    // M3 Expressive Tactic 5: Spring physics for fluid motion
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(
            dampingRatio = 0.7f, // Natural feel
            stiffness = Spring.StiffnessLow // Elegant
        ),
        label = "water_progress"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(ExpressiveShapes.Slanted) // Asymmetrical Expressive Shape
            .background(MaterialTheme.colorScheme.surface.copy(alpha = PlenaAlpha.glass))
            .padding(PlenaSpacing.xl) // 24dp
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.8f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        verticalArrangement = Arrangement.spacedBy(PlenaSpacing.lg) // 16dp
    ) {
        // M3 Expressive Tactic 4: Content Containment
        // Header section with clear visual hierarchy
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom // Align to baseline
        ) {
            // Label with subtle emphasis
            Text(
                text = "Hidratación",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // M3 Expressive Tactic 3: Hero numbers
            // Large, bold, colorful - the star of the show
            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "$waterMl",
                    fontSize = PlenaTextSize.displayMedium, // 48sp - Expressive!
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                    lineHeight = 48.sp
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "ml",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
        }

        // Progress bar with enhanced styling
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp) // Taller for prominence
                .clip(RoundedCornerShape(PlenaCorners.small))
        ) {
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
            )
        }

        // Goal and percentage row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Meta: ${waterGoal}ml",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )

            Text(
                text = "${(progress * 100).roundToInt()}%",
                fontSize = 18.sp, // Slightly larger
                fontWeight = FontWeight.Bold,
                color = if (progress >= 1f) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp)) // Extra breathing room

        // M3 Expressive: Action buttons with distinct styling
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.md), // More space between
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Primary action: +250ml - Prominent pill button
            FilledIconButton(
                onClick = {
                    vibrate()
                    onAddWater()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp), // Slightly taller
                shape = ExpressiveShapes.Arch, // Expressive Arch Shape
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Agregar agua",
                        modifier = Modifier.size(28.dp) // Larger icon
                    )
                    Text(
                        text = "+250ml",
                        fontSize = 18.sp, // Larger text
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Secondary action: Undo - Subtle icon button
            FilledIconButton(
                onClick = {
                    vibrate()
                    onRemoveWater()
                },
                modifier = Modifier.size(64.dp), // Matching height
                shape = ExpressiveShapes.Slanted, // Matching container style
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                enabled = waterMl > 0
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar último registro",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
