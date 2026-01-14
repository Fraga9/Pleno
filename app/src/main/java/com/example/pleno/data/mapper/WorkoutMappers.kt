package com.example.pleno.data.mapper

import com.example.pleno.data.local.entity.ExerciseEntity
import com.example.pleno.data.local.entity.ExerciseSetEntity
import com.example.pleno.data.local.entity.WorkoutRoutineEntity
import com.example.pleno.domain.model.Exercise
import com.example.pleno.domain.model.ExerciseSet
import com.example.pleno.domain.model.GhostSet
import com.example.pleno.domain.model.WorkoutRoutine

// ========== WorkoutRoutine Mappers ==========

fun WorkoutRoutineEntity.toDomain(): WorkoutRoutine {
    return WorkoutRoutine(
        id = id,
        name = name,
        description = description,
        orderIndex = orderIndex,
        isActive = isActive,
        createdAt = createdAt
    )
}

fun WorkoutRoutine.toEntity(): WorkoutRoutineEntity {
    return WorkoutRoutineEntity(
        id = id,
        name = name,
        description = description,
        orderIndex = orderIndex,
        isActive = isActive,
        createdAt = createdAt
    )
}

// ========== Exercise Mappers ==========

fun ExerciseEntity.toDomain(): Exercise {
    return Exercise(
        id = id,
        routineId = routineId,
        name = name,
        orderIndex = orderIndex,
        notes = notes
    )
}

fun Exercise.toEntity(): ExerciseEntity {
    return ExerciseEntity(
        id = id,
        routineId = routineId,
        name = name,
        orderIndex = orderIndex,
        notes = notes
    )
}

// ========== ExerciseSet Mappers ==========

fun ExerciseSetEntity.toDomain(): ExerciseSet {
    return ExerciseSet(
        id = id,
        exerciseId = exerciseId,
        date = date,
        setNumber = setNumber,
        weightKg = weightKg,
        reps = reps,
        rpe = rpe,
        notes = notes,
        timestamp = timestamp
    )
}

fun ExerciseSet.toEntity(): ExerciseSetEntity {
    return ExerciseSetEntity(
        id = id,
        exerciseId = exerciseId,
        date = date,
        setNumber = setNumber,
        weightKg = weightKg,
        reps = reps,
        rpe = rpe,
        notes = notes,
        timestamp = timestamp
    )
}

// ========== GhostSet Mapper (Entity -> GhostSet) ==========

/**
 * Convierte un ExerciseSetEntity a GhostSet
 * Usado específicamente para el Ghost feature
 */
fun ExerciseSetEntity.toGhostSet(): GhostSet {
    return GhostSet(
        setNumber = setNumber,
        weightKg = weightKg,
        reps = reps,
        rpe = rpe
    )
}
