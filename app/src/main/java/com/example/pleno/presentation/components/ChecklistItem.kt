package com.example.pleno.presentation.components

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pleno.core.theme.ExpressiveShapes
import com.example.pleno.core.theme.PlenaAlpha
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaSpacing

/**
 * Item de checklist (creatina, sueño)
 *
 * Características:
 * - Checkbox con animación
 * - Fondo glass con alpha
 * - Corners hyper-rounded
 * - Feedback visual al completar
 * - Vibración háptica
 */
@Composable
fun ChecklistItem(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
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
    
    // M3 Expressive Tactic 5: Spring physics for fluid animations
    val backgroundColor by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = PlenaAlpha.glass)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = PlenaAlpha.glass)
        },
        animationSpec = spring(
            dampingRatio = 0.7f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "checklist_bg"
    )
    
    // M3 Expressive: Scale animation for tactile feedback
    val scale by animateFloatAsState(
        targetValue = if (checked) 1.02f else 1f,
        animationSpec = spring(
            dampingRatio = 0.5f, // Bouncy for delight
            stiffness = Spring.StiffnessMedium
        ),
        label = "checklist_scale"
    )

    val textAlpha by animateFloatAsState(
        targetValue = if (checked) 0.7f else 1f,
        animationSpec = spring(
            dampingRatio = 0.8f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "checklist_text_alpha"
    )
    
    // M3 Expressive Tactic 2: Rich colors with gradient border
    val borderColor = if (checked) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
    }

    // M3 Expressive: Scale wrapper for tactile feedback
    Box(
        modifier = modifier
            .scale(scale)
            .fillMaxWidth()
            .clip(ExpressiveShapes.Slanted) // Asymmetrical Expressive Shape
            .background(backgroundColor)
            .clickable { 
                vibrate()
                onCheckedChange(!checked) 
            }
            .padding(horizontal = PlenaSpacing.lg, vertical = PlenaSpacing.md + 4.dp) // Extra vertical padding
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PlenaSpacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Custom checkbox area with Material 3 Expressive Cookie4 shape
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(ExpressiveShapes.Cookie4)
                    .background(
                        if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Check icon with enhanced visual states
                Icon(
                    imageVector = if (checked) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = if (checked) "Completado" else "No completado",
                    modifier = Modifier.size(28.dp),
                    tint = if (checked) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    }
                )
            }

            // Label with dynamic styling
            Text(
                text = label,
                fontSize = 18.sp,
                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.alpha(textAlpha)
            )
        }
    }
}
