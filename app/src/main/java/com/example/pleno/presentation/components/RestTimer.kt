package com.example.pleno.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pleno.core.theme.PlenaCorners
import kotlinx.coroutines.delay

/**
 * FAB de Temporizador de Descanso
 *
 * Funcionalidad:
 * - Click para iniciar/pausar/reiniciar
 * - Muestra cuenta regresiva (default 2:00)
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun RestTimer(
    defaultTimeSeconds: Int = 120, // 2:00
    modifier: Modifier = Modifier
) {
    var timeLeft by remember { mutableStateOf(defaultTimeSeconds) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning, timeLeft) {
        if (isRunning && timeLeft > 0) {
            delay(1000L)
            timeLeft--
        } else if (timeLeft == 0) {
            isRunning = false
        }
    }

    ExtendedFloatingActionButton(
        onClick = {
            if (isRunning) {
                // Si está corriendo, pausar
                isRunning = false
            } else if (timeLeft == 0) {
                // Si terminó, reiniciar
                timeLeft = defaultTimeSeconds
                isRunning = true
            } else {
                // Si está pausado o inicio, arrancar
                isRunning = true
            }
        },
        modifier = modifier,
        containerColor = if (isRunning) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary,
        contentColor = if (isRunning) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(PlenaCorners.standard)
    ) {
        val minutes = timeLeft / 60
        val seconds = timeLeft % 60
        val timeString = String.format("%d:%02d", minutes, seconds)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (timeLeft == 0) Icons.Default.Refresh else Icons.Default.PlayArrow,
                contentDescription = if (isRunning) "Pausar" else "Iniciar"
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = timeString,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
