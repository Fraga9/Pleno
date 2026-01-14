package com.example.pleno.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad para sets individuales de ejercicios
 * CRÍTICA para el feature "Ghost" - permite ver el último registro del ejercicio
 *
 * Ejemplo de registro:
 * - exerciseId: 1 (Leg Press)
 * - date: "2026-01-08"
 * - setNumber: 1
 * - weightKg: 110.0
 * - reps: 10
 * - rpe: 7
 */
@Entity(
    tableName = "exercise_sets",
    foreignKeys = [
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE  // Si se elimina el ejercicio, se eliminan sus sets
        )
    ],
    indices = [
        Index(value = ["exerciseId"]),
        Index(value = ["date"]),  // CRÍTICO para Ghost feature (query por fecha)
        Index(value = ["exerciseId", "date"])  // Índice compuesto para queries optimizadas
    ]
)
data class ExerciseSetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val exerciseId: Long,  // FK a ExerciseEntity

    val date: String,  // Formato: "yyyy-MM-dd" - CRÍTICO para Ghost feature
    val setNumber: Int,  // Número de serie (1, 2, 3, ...)

    // Datos del set
    val weightKg: Double,  // Peso en kilogramos
    val reps: Int,  // Repeticiones
    val rpe: Int,  // Rate of Perceived Exertion (1-10)

    val notes: String? = null,  // Notas opcionales (ej. "Me dolió la muñeca")
    val timestamp: Long = System.currentTimeMillis()  // Para ordenar sets dentro del mismo día
)
