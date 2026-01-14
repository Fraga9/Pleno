package com.example.pleno.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad Singleton para preferencias globales del usuario
 *
 * Single Source of Truth para:
 * - TDEE Adaptativo (calculado desde historial real de peso/calorías)
 * - Metas nutricionales globales (calorías, proteína)
 * - Configuración de cálculo (factor de actividad, superávit)
 *
 * IMPORTANTE: Solo debe existir 1 registro (id = 1)
 */
@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey
    val id: Int = 1,  // Singleton - siempre id = 1

    // ========== TDEE Adaptativo ==========

    /**
     * TDEE calculado adaptativamente desde datos reales
     * Fuente: Regresión lineal sobre WeightLog + MealLog
     */
    val currentTdee: Int,

    /**
     * Timestamp de última actualización del TDEE adaptativo
     * Para determinar si es necesario recalcular
     */
    val tdeeCalculatedAt: Long,

    /**
     * Si true, usa TDEE adaptativo (calculado desde datos reales)
     * Si false, usa fórmula clásica (BMR × Activity Factor)
     */
    val isAdaptiveTdee: Boolean = false,

    /**
     * Margen de error del TDEE adaptativo (en kcal)
     * Ejemplo: Si TDEE = 2800 ± 150, entonces errorMargin = 150
     */
    val tdeeErrorMargin: Int? = null,

    // ========== Metas Nutricionales ==========

    /**
     * Meta de calorías diarias (TDEE + superávit)
     * Esta es la meta visible en Dashboard y Nutrition
     */
    val calorieGoal: Int,

    /**
     * Meta de proteína diaria (gramos)
     * Calculada típicamente como: peso_kg × 2.0-2.5
     */
    val proteinGoal: Int,

    // ========== Configuración de Cálculo ==========

    /**
     * Factor de actividad para cálculo de TDEE clásico
     * Valores típicos:
     * - 1.2: Sedentario
     * - 1.375: Ligera actividad (1-3 días gym)
     * - 1.55: Actividad moderada (3-5 días gym) ← Default para ectomorfo
     * - 1.725: Muy activo (6-7 días gym)
     * - 1.9: Extremadamente activo (atleta profesional)
     */
    val activityFactor: Double = 1.55,

    /**
     * Superávit calórico deseado para bulking (kcal)
     * Típicamente 300-500 kcal para ganancia muscular limpia
     */
    val bulkingSurplus: Int = 500,

    /**
     * Ventana de días para regresión lineal del TDEE adaptativo
     * Default: 21 días (3 semanas) para balance entre estabilidad y adaptación
     */
    val tdeeWindowDays: Int = 21,

    /**
     * Multiplicador de proteína por kg de peso
     * Rango típico: 1.6-2.5 g/kg
     * Ectomorfo en bulking: 2.0-2.5 g/kg
     */
    val proteinPerKg: Double = 2.5,

    // ========== Metadata ==========

    /**
     * Timestamp de última actualización de cualquier campo
     */
    val updatedAt: Long = System.currentTimeMillis()
)
