package com.example.pleno.presentation.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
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
    LaunchedEffect(state.isLoading) {
        if (!state.isLoading) {
            showGreeting = true
            delay(80)
            showCalorieRing = true
            delay(100)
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
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(PlenaSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(PlenaSpacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // M3 Expressive Tactic 5: Spring physics for fluid entrance animations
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
                            dampingRatio = 0.6f,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                ) {
                    CalorieProgressRing(
                        caloriesConsumed = state.dailyProgress.caloriesConsumed,
                        caloriesGoal = state.dailyProgress.caloriesGoal
                    )
                }

                // Resumen de Proteína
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
                        verticalArrangement = Arrangement.spacedBy(PlenaSpacing.lg)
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

                Spacer(modifier = Modifier.height(PlenaSpacing.ultra))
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
        else -> "Transnochando"
    }

    val today = LocalDate.now()
    val dateFormatter = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("es", "ES"))
    val formattedDate = today.format(dateFormatter).replaceFirstChar { it.uppercase() }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        // M3 Expressive Tactic 3: Emphasized Typography
        Text(
            text = greeting,
            fontSize = PlenaTextSize.heroTitle,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = (-0.5).sp
        )

        Spacer(modifier = Modifier.height(PlenaSpacing.md))

        Text(
            text = formattedDate,
            fontSize = PlenaTextSize.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
        )
    }
}

/**
 * Card de resumen de proteína con barra de progreso
 *
 * M3 Expressive:
 * - Mixed corner radii (prominent top, smaller bottom)
 * - Animated progress bar
 * - Achievement indicator al 100%
 */
@Composable
private fun ProteinSummaryCard(
    proteinGrams: Double,
    proteinGoal: Double,
    modifier: Modifier = Modifier
) {
    val progress = (proteinGrams / proteinGoal).coerceIn(0.0, 1.0).toFloat()
    val percentage = (progress * 100).toInt()

    // Spring animation para progress bar
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(
            dampingRatio = 0.7f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "protein_progress"
    )

    // Achievement state
    var showAchievement by remember { mutableStateOf(false) }
    LaunchedEffect(progress) {
        showAchievement = progress >= 1f
    }

    // M3 Expressive Tactic 1: Mixed corner radii for visual tension
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    topStart = PlenaCorners.prominent,
                    topEnd = PlenaCorners.prominent,
                    bottomStart = 20.dp,
                    bottomEnd = 20.dp
                )
            )
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = PlenaAlpha.glass))
            .padding(PlenaSpacing.xl)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PlenaSpacing.lg)
        ) {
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

            // M3 Expressive Tactic 3: Hero numbers with emphasis
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${proteinGrams.toInt()}",
                    fontSize = PlenaTextSize.displayMedium,
                    fontWeight = FontWeight.Black,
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

            // Progress bar con gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(PlenaCorners.small))
                    .background(MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.1f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedProgress)
                        .clip(RoundedCornerShape(PlenaCorners.small))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
                                    MaterialTheme.colorScheme.secondary
                                )
                            )
                        )
                )
            }

            // Achievement badge
            AnimatedVisibility(
                visible = showAchievement,
                enter = fadeIn(spring(dampingRatio = 0.7f)) + scaleIn(
                    spring(dampingRatio = 0.5f),
                    initialScale = 0.5f
                ),
                exit = fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(PlenaCorners.small),
                    color = MaterialTheme.colorScheme.primary,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Meta alcanzada",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}
