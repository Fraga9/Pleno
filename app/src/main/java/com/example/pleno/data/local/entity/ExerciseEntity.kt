package com.example.pleno.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad para ejercicios dentro de una rutina
 * Ejemplo: "Sentadilla", "Leg Press", "Chest Press"
 */
@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutRoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE  // Si se elimina la rutina, se eliminan sus ejercicios
        )
    ],
    indices = [
        Index(value = ["routineId"])
    ]
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val routineId: Long,  // FK a WorkoutRoutineEntity

    val name: String,  // Nombre del ejercicio (ej. "Sentadilla", "Leg Press")
    val orderIndex: Int,  // Para mantener orden dentro de la rutina
    val notes: String? = null  // Notas sobre el ejercicio (forma, consejos, etc.)
)
