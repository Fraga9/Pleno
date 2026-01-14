package com.example.pleno.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad para rutinas de entrenamiento
 * Ejemplo: "Día A: Full Body", "Día B: Upper Body"
 */
@Entity(tableName = "workout_routines")
data class WorkoutRoutineEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,  // Nombre de la rutina (ej. "Día A: Full Body")
    val description: String? = null,  // Descripción opcional
    val orderIndex: Int,  // Para mantener orden personalizado
    val isActive: Boolean = true,  // Rutinas activas vs archivadas
    val createdAt: Long = System.currentTimeMillis()
)
