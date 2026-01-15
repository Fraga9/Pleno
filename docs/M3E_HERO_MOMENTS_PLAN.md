# Plan de Implementación: M3 Expressive Hero Moments

## Resumen Ejecutivo

| Componente | Score Actual | Score Objetivo | Mejoras Clave |
|------------|--------------|----------------|---------------|
| CalorieProgressRing | 72/100 | 89/100 | Shape container, glow system, celebration |
| ProteinSummaryCard | 76/100 | 91/100 | Entry animations, elevation, achievement badge |

---

## FASE 1: CalorieProgressRing - Surface Container & Shape Morphing

### Objetivo
Convertir el anillo flotante en un componente contenido con Surface elevation y shape morphing usando PlenaShapes.

### Cambios Requeridos

```kotlin
// ANTES: Box sin surface
Box(modifier = modifier.size(240.dp))

// DESPUÉS: Surface con elevation y shape morphing
val animatedCornerRadius by animateDpAsState(
    targetValue = if (progress >= 1f) PlenaCorners.hero else PlenaCorners.prominent,
    animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow)
)

Surface(
    shape = RoundedCornerShape(animatedCornerRadius),
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    tonalElevation = 6.dp,
    shadowElevation = 4.dp
) {
    Box(
        modifier = Modifier.size(280.dp).padding(20.dp),
        contentAlignment = Alignment.Center
    ) { /* Ring content */ }
}
```

### Tokens M3E Utilizados
- `PlenaCorners.hero` (44.dp) → Estado completado
- `PlenaCorners.prominent` (36.dp) → Estado base
- `surfaceContainerHigh` → Color de superficie
- `tonalElevation: 6.dp` → Elevación tonal
- Spring: `dampingRatio 0.75f, StiffnessMediumLow`

---

## FASE 2: CalorieProgressRing - Sistema de Glow Multi-Capa

### Objetivo
Amplificar el glow effect de alpha 0.1f a un sistema de 3 capas con breathing animation.

### Arquitectura de Capas

```
┌─────────────────────────────────────┐
│  Outer Glow (260dp, alpha 0.15f)    │  ← Más difuso
│  ┌─────────────────────────────┐    │
│  │  Middle Glow (240dp, 0.25f) │    │  ← Breathing animation
│  │  ┌─────────────────────┐    │    │
│  │  │  Inner Glow (220dp) │    │    │  ← Más brillante (0.35f)
│  │  │  ┌─────────────┐    │    │    │
│  │  │  │  Track Ring │    │    │    │
│  │  │  │  Progress   │    │    │    │
│  │  │  │  Typography │    │    │    │
│  │  │  └─────────────┘    │    │    │
│  │  └─────────────────────┘    │    │
│  └─────────────────────────────┘    │
└─────────────────────────────────────┘
```

### Cambios Requeridos

```kotlin
// Glow alpha animado según progreso
val animatedGlowAlpha by animateFloatAsState(
    targetValue = if (progress >= 0.9f) 0.35f else 0.18f,
    animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium) // Effects spring
)

// Breathing animation para idle state
val infiniteTransition = rememberInfiniteTransition()
val breathingScale by infiniteTransition.animateFloat(
    initialValue = 1f,
    targetValue = 1.03f,
    animationSpec = infiniteRepeatable(
        animation = tween(2000, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Reverse
    )
)

// Capas con radial gradients
Canvas(modifier = Modifier.size(260.dp)) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                progressColor.copy(alpha = animatedGlowAlpha * 0.4f),
                progressColor.copy(alpha = 0f)
            )
        )
    )
}
```

### Tokens M3E Utilizados
- Effects Spring: `dampingRatio 0.85f, StiffnessMedium` (sin overshoot para color)
- Breathing: 2000ms cycle, FastOutSlowInEasing
- Alpha scale: 0.18f (base) → 0.35f (90%+ progreso)

---

## FASE 3: CalorieProgressRing - Typography Emphasis & Celebration

### Objetivo
Agregar scale animation en updates + celebración visual al alcanzar 100%.

### Cambios Requeridos

```kotlin
// Scale animation para número principal
var currentCalories by remember { mutableStateOf(caloriesConsumed) }
val animatedScale by animateFloatAsState(
    targetValue = if (currentCalories != caloriesConsumed) 1.15f else 1f,
    animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
    finishedListener = { currentCalories = caloriesConsumed }
)

// Celebration state
var showCelebration by remember { mutableStateOf(false) }
LaunchedEffect(progress) {
    if (progress >= 1f && !showCelebration) {
        showCelebration = true
        // Haptic feedback
    }
}

// Celebration burst
val celebrationScale by animateFloatAsState(
    targetValue = if (showCelebration) 1.2f else 1f,
    animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow)
)

// AnimatedContent para porcentaje
AnimatedContent(
    targetState = "${(progress * 100).roundToInt()}%",
    transitionSpec = {
        slideInVertically { it } + fadeIn() togetherWith
        slideOutVertically { -it } + fadeOut()
    }
) { percentage ->
    Text(text = percentage, /* ... */)
}

// Mensaje de celebración
AnimatedVisibility(
    visible = showCelebration,
    enter = fadeIn(spring(dampingRatio = 0.7f)) + scaleIn(spring(dampingRatio = 0.6f))
) {
    Text(text = "Meta alcanzada", /* ... */)
}
```

### Tokens M3E Utilizados
- Number scale: `dampingRatio 0.55f, StiffnessMedium` (bounce leve)
- Celebration: `dampingRatio 0.45f, StiffnessLow` (bounce pronunciado)
- Text shadow: `blurRadius 12f, offset 4f`

---

## FASE 4: ProteinSummaryCard - Sistema de Motion Fluido

### Objetivo
Agregar entry animations con stagger delays y spring-based progress bar.

### Arquitectura de Stagger

```
Timeline (ms):
0     100   150   250   350   450
│      │     │     │     │     │
│      │     │     │     │     └── Progress bar (expandHorizontally)
│      │     │     │     └── Meta text (fadeIn)
│      │     │     └── Número principal (scaleIn)
│      │     └── Header row (slideInHorizontally)
│      └── Card entry (slideInVertically)
│
Start
```

### Cambios Requeridos

```kotlin
// Entry animation state
var isVisible by remember { mutableStateOf(false) }
LaunchedEffect(Unit) { isVisible = true }

// Slide entry
val slideOffset by animateDpAsState(
    targetValue = if (isVisible) 0.dp else 40.dp,
    animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow)
)

// Spring-based progress
val animatedProgress by animateFloatAsState(
    targetValue = progress,
    animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)
)

// Staggered visibility para cada elemento
AnimatedVisibility(
    visible = isVisible,
    enter = fadeIn(tween(300, delayMillis = 250)) + scaleIn(
        animationSpec = spring(dampingRatio = 0.65f),
        initialScale = 0.8f
    )
) {
    // Número principal
}

// Custom progress bar con gradient
@Composable
private fun CustomProteinProgressBar(progress: Float, color: Color, trackColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.horizontalGradient(listOf(color.copy(0.8f), color)))
        )
    }
}
```

### Tokens M3E Utilizados
- Entry: `dampingRatio 0.75f, StiffnessMediumLow`
- Progress: `dampingRatio 0.7f, StiffnessMediumLow`
- Stagger delays: 150ms, 250ms, 350ms, 450ms
- Progress bar gradient: 80% → 100% opacity

---

## FASE 5: ProteinSummaryCard - Sistema de Elevation

### Objetivo
Convertir a Surface con elevation animada según completion state.

### Cambios Requeridos

```kotlin
// Elevation animada
val animatedElevation by animateDpAsState(
    targetValue = if (progress >= 1f) 8.dp else 4.dp,
    animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium)
)

// Surface container
Surface(
    shape = RoundedCornerShape(
        topStart = PlenaCorners.prominent,
        topEnd = PlenaCorners.prominent,
        bottomStart = 20.dp,
        bottomEnd = 20.dp
    ),
    color = MaterialTheme.colorScheme.secondaryContainer,
    tonalElevation = animatedElevation,
    shadowElevation = animatedElevation / 2
) {
    // Surface tint overlay
    Box(
        modifier = Modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = 200f
                )
            )
            .padding(24.dp)
    ) { /* Content */ }
}
```

### Tokens M3E Utilizados
- Elevation base: 4.dp → Elevation completado: 8.dp
- Shadow: elevation / 2
- Surface tint: secondary @ 8% alpha gradient

---

## FASE 6: ProteinSummaryCard - Achievement Badge

### Objetivo
Agregar badge de celebración cuando se alcanza 100% de proteína.

### Cambios Requeridos

```kotlin
// Achievement state
var showAchievement by remember { mutableStateOf(false) }
LaunchedEffect(progress) {
    if (progress >= 1f && !showAchievement) {
        showAchievement = true
        // Haptic feedback
    }
}

// Achievement badge
AnimatedVisibility(
    visible = showAchievement,
    enter = fadeIn(spring(dampingRatio = 0.7f)) + scaleIn(
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow),
        initialScale = 0.5f
    )
) {
    Surface(
        shape = RoundedCornerShape(PlenaCorners.small), // 16.dp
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
                text = "Meta de proteína alcanzada",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}
```

### Tokens M3E Utilizados
- Badge shape: `PlenaCorners.small` (16.dp)
- Celebration spring: `dampingRatio 0.5f, StiffnessMediumLow`
- Badge elevation: 2.dp

---

## Resumen de Motion Tokens

### Spatial Springs (posición, tamaño, layout)

| Nombre | Damping | Stiffness | Uso |
|--------|---------|-----------|-----|
| Entry smooth | 0.75f | MediumLow | Entrada de componentes |
| Number scale | 0.55f | Medium | Bounce en updates |
| Celebration burst | 0.45f | Low | Bounce pronunciado |
| Shape morph | 0.75f | MediumLow | Transición de corners |

### Effects Springs (color, opacity)

| Nombre | Damping | Stiffness | Uso |
|--------|---------|-----------|-----|
| Glow alpha | 0.85f | Medium | Transición suave de glow |
| Elevation | 0.75f | Medium | Cambio de elevation |

### Timing

| Animación | Duración/Delay |
|-----------|----------------|
| Breathing cycle | 2000ms |
| Stagger base | 100ms |
| Stagger increment | ~100ms |
| AnimatedContent | default spring |

---

## Checklist de Implementación

### CalorieProgressRing
- [ ] Envolver en Surface con `surfaceContainerHigh`
- [ ] Agregar shape morphing (`PlenaCorners.hero` ↔ `prominent`)
- [ ] Implementar glow de 3 capas con radial gradients
- [ ] Agregar breathing animation (2000ms cycle)
- [ ] Scale animation en número principal
- [ ] AnimatedContent para porcentaje
- [ ] Celebration burst al 100%
- [ ] Mensaje "Meta alcanzada"
- [ ] Text shadows en números
- [ ] Haptic feedback en celebration

### ProteinSummaryCard
- [ ] Convertir Box a Surface
- [ ] Agregar elevation animada (4dp → 8dp)
- [ ] Surface tint gradient overlay
- [ ] Entry animation con stagger
- [ ] Spring-based progress bar
- [ ] Custom progress bar con gradient
- [ ] Scale animation en número
- [ ] Achievement badge component
- [ ] Haptic feedback en achievement

---

## Orden de Implementación Recomendado

1. **CalorieProgressRing - Surface Container** (1h)
   - Mayor impacto visual inmediato

2. **ProteinSummaryCard - Motion System** (1.5h)
   - Crítico para UX, muy notorio

3. **CalorieProgressRing - Glow System** (1h)
   - Profundidad y expresividad

4. **CalorieProgressRing - Celebration** (1h)
   - Hero moment amplification

5. **ProteinSummaryCard - Elevation** (0.5h)
   - Refinamiento de surface

6. **ProteinSummaryCard - Achievement** (0.5h)
   - Visual reward system

**Total estimado: 5-6 horas**

---

## Testing Crítico

- [ ] Performance en dispositivos gama baja
- [ ] Contrast ratios WCAG AA en dark mode
- [ ] Screen reader support para celebraciones
- [ ] Breathing animation pause en background
- [ ] Memory leaks con infinite transitions
- [ ] Haptic feedback en diferentes dispositivos
