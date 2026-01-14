package com.example.pleno.presentation.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.pleno.core.theme.ExpressiveShapes
import com.example.pleno.core.theme.PlenaAlpha
import com.example.pleno.core.theme.PlenaCorners
import com.example.pleno.core.theme.PlenaSpacing
import com.example.pleno.core.theme.PlenaTextSize
import com.example.pleno.presentation.components.CalorieProgressRing
import com.example.pleno.presentation.components.ChecklistItem
import com.example.pleno.presentation.components.WaterCounter
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Pantalla del Dashboard
 *
 * Vista de águila del día con:
 * - Saludo contextual + fecha
 * - Anillo de calorías (hero component)
 * - Resumen de proteína con barra de progreso
 * - Checklist (creatina, sueño)
 * - Contador de agua
 * - Animaciones de entrada escalonadas
 *
 * Diseño: Material 3 Expresivo con números grandes y breathing room
 */
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Estados para animaciones escalonadas
    var showGreeting by remember { mutableStateOf(false) }
    var showCalorieRing by remember { mutableStateOf(false) }
    var showProteinCard by remember { mutableStateOf(false) }
    var showChecklist by remember { mutableStateOf(false) }
    var showWaterCounter by remember { mutableStateOf(false) }
    
    // M3 Expressive: Staggered entrance with breathing room
    // Trigger animaciones escalonadas
    LaunchedEffect(state.isLoading) {
        if (!state.isLoading) {
            showGreeting = true
            delay(80) // More spacing for spring animations to breathe
            showCalorieRing = true
            delay(100) // Extra time for hero moment
            showProteinCard = true
            delay(80)
            showChecklist = true
            delay(80)
            showWaterCounter = true
        }
    }

    // Mostrar errores en snackbar
    LaunchedEffect(state.error) {
        state.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp)
    ) { paddingValues ->
        // M3 Expressive: Background decorative layer
        Box(modifier = Modifier.fillMaxSize()) {
            // Floating semicircle in background
            Box(
                modifier = Modifier
                    .padding(top = 100.dp, start = (-40).dp)
                    .size(160.dp)
                    .clip(ExpressiveShapes.Semicircle)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.03f))
            )
            
            // Floating fan in bottom background
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 100.dp, end = (-40).dp)
                    .size(200.dp)
                    .clip(ExpressiveShapes.Fan)
                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.03f))
            )
        }
        if (state.isLoading) {
            // Loading state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(PlenaSpacing.xl), // 24dp
                verticalArrangement = Arrangement.spacedBy(PlenaSpacing.xl), // 24dp
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // M3 Expressive Tactic 5: Spring physics for fluid entrance animations
                // Saludo contextual + Fecha
                AnimatedVisibility(
                    visible = showGreeting,
                    enter = fadeIn(
                        animationSpec = spring(
                            dampingRatio = 0.8f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + slideInVertically(
                        initialOffsetY = { -30 },
                        animationSpec = spring(
                            dampingRatio = 0.7f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                ) {
                    GreetingHeader()
                }

                // HERO: Anillo de calorías - Main hero moment
                AnimatedVisibility(
                    visible = showCalorieRing,
                    enter = fadeIn(
                        animationSpec = spring(
                            dampingRatio = 0.8f,
                            stiffness = Spring.StiffnessLow
                        )
                    ) + slideInVertically(
                        initialOffsetY = { 80 },
                        animationSpec = spring(
                            dampingRatio = 0.6f, // More bounce for hero
                            stiffness = Spring.StiffnessLow
                        )
                    )
                ) {
                    CalorieProgressRing(
                        caloriesConsumed = state.dailyProgress.caloriesConsumed,
                        caloriesGoal = state.dailyProgress.caloriesGoal
                    )
                }

                // Resumen de Proteína (Card con barra de progreso)
                AnimatedVisibility(
                    visible = showProteinCard,
                    enter = fadeIn(
                        animationSpec = spring(
                            dampingRatio = 0.8f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + slideInVertically(
                        initialOffsetY = { 50 },
                        animationSpec = spring(
                            dampingRatio = 0.7f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                ) {
                    ProteinSummaryCard(
                        proteinGrams = state.dailyProgress.proteinGrams,
                        proteinGoal = state.dailyProgress.proteinGoal
                    )
                }

                // Checklist: Creatina y Sueño
                AnimatedVisibility(
                    visible = showChecklist,
                    enter = fadeIn(
                        animationSpec = spring(
                            dampingRatio = 0.8f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + slideInVertically(
                        initialOffsetY = { 50 },
                        animationSpec = spring(
                            dampingRatio = 0.7f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(PlenaSpacing.lg) // 16dp
                    ) {
                        ChecklistItem(
                            label = "Creatina tomada",
                            checked = state.dailyProgress.creatineChecked,
                            onCheckedChange = { viewModel.toggleCreatine() }
                        )

                        ChecklistItem(
                            label = "Sueño 7-8h",
                            checked = state.dailyProgress.sleepChecked,
                            onCheckedChange = { viewModel.toggleSleep() }
                        )
                    }
                }

                // Contador de agua
                AnimatedVisibility(
                    visible = showWaterCounter,
                    enter = fadeIn(
                        animationSpec = spring(
                            dampingRatio = 0.8f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + slideInVertically(
                        initialOffsetY = { 50 },
                        animationSpec = spring(
                            dampingRatio = 0.7f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                ) {
                    WaterCounter(
                        waterMl = state.dailyProgress.waterMl,
                        waterGoal = state.dailyProgress.waterGoal,
                        onAddWater = { viewModel.addWater() },
                        onRemoveWater = { viewModel.removeLastWater() }
                    )
                }

                // Espaciado final
                Spacer(modifier = Modifier.height(PlenaSpacing.ultra)) // 48dp
            }
        }
    }
}

/**
 * Header con saludo contextual y fecha
 */
@Composable
private fun GreetingHeader(
    modifier: Modifier = Modifier
) {
    val currentHour = LocalTime.now().hour
    val greeting = when (currentHour) {
        in 5..11 -> "Buenos días"
        in 12..18 -> "Buenas tardes"
        in 19..23 -> "Buenas noches"
        else -> "Transnochando"  // 0 a 4 AM
    }
    
    val today = LocalDate.now()
    val dateFormatter = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("es", "ES"))
    val formattedDate = today.format(dateFormatter).replaceFirstChar { it.uppercase() }
    
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        // M3 Expressive Tactic 3: Emphasized Typography
        // Display-level size with ExtraBold weight for emotional impact
        Text(
            text = greeting,
            fontSize = PlenaTextSize.heroTitle, // 44sp - Editorial moment
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary, // Vibrant color
            letterSpacing = (-0.5).sp // Tight tracking for drama
        )
        
        Spacer(modifier = Modifier.height(PlenaSpacing.md)) // 12dp breathing room
        
        Text(
            text = formattedDate,
            fontSize = PlenaTextSize.bodyLarge, // 18sp
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
        )
    }
}

/**
 * Card de resumen de proteína con barra de progreso
 * Muestra gramos consumidos vs meta + indicador visual
 */
@Composable
private fun ProteinSummaryCard(
    proteinGrams: Double,
    proteinGoal: Double,
    modifier: Modifier = Modifier
) {
    val progress = (proteinGrams / proteinGoal).coerceIn(0.0, 1.0).toFloat()
    val percentage = (progress * 100).toInt()

    // M3 Expressive Tactic 1: Shape Variety
    // Mixed corners create visual tension and break monotony
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(ExpressiveShapes.Slanted) // Asymmetrical Expressive Shape
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = PlenaAlpha.glass))
            .padding(PlenaSpacing.xl) // 24dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PlenaSpacing.lg) // 16dp
        ) {
            // Header con título y porcentaje
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Proteína",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                
                Text(
                    text = "$percentage%",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (progress >= 1f) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    }
                )
            }

            // Números expresivos
            // M3 Expressive Tactic 3: Hero numbers with emphasis
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${proteinGrams.toInt()}",
                    fontSize = PlenaTextSize.displayMedium, // 56sp more expressive
                    fontWeight = FontWeight.Black, // Maximum weight
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    lineHeight = 48.sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "g",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                )
            }

            Text(
                text = "de ${proteinGoal.toInt()}g meta",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
            )
            
            // Barra de progreso
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(PlenaCorners.small))
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.1f),
                )
            }
        }
    }
}
