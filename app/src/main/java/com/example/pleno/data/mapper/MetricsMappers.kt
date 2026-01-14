package com.example.pleno.data.mapper

import com.example.pleno.data.local.entity.InBodyLogEntity
import com.example.pleno.data.local.entity.JournalEntryEntity
import com.example.pleno.data.local.entity.UserPreferencesEntity
import com.example.pleno.data.local.entity.WeightLogEntity
import com.example.pleno.domain.model.InBodyLog
import com.example.pleno.domain.model.JournalEntry
import com.example.pleno.domain.model.UserPreferences
import com.example.pleno.domain.model.WeightLog

// ========== WeightLog Mappers ==========

fun WeightLogEntity.toDomain(): WeightLog {
    return WeightLog(
        date = date,
        weightKg = weightKg,
        timestamp = timestamp
    )
}

fun WeightLog.toEntity(): WeightLogEntity {
    return WeightLogEntity(
        date = date,
        weightKg = weightKg,
        timestamp = timestamp
    )
}

// ========== JournalEntry Mappers ==========

fun JournalEntryEntity.toDomain(): JournalEntry {
    return JournalEntry(
        date = date,
        content = content,
        timestamp = timestamp
    )
}

fun JournalEntry.toEntity(): JournalEntryEntity {
    return JournalEntryEntity(
        date = date,
        content = content,
        timestamp = timestamp
    )
}

// ========== InBodyLog Mappers ==========

fun InBodyLogEntity.toDomain(): InBodyLog {
    return InBodyLog(
        date = date,
        weightKg = weightKg,
        skeletalMuscleMassKg = skeletalMuscleMassKg,
        bodyFatPercent = bodyFatPercent,
        bodyWaterLiters = bodyWaterLiters,
        basalMetabolicRate = basalMetabolicRate,
        timestamp = timestamp
    )
}

fun InBodyLog.toEntity(): InBodyLogEntity {
    return InBodyLogEntity(
        date = date,
        weightKg = weightKg,
        skeletalMuscleMassKg = skeletalMuscleMassKg,
        bodyFatPercent = bodyFatPercent,
        bodyWaterLiters = bodyWaterLiters,
        basalMetabolicRate = basalMetabolicRate,
        timestamp = timestamp
    )
}

// ========== UserPreferences Mappers ==========

fun UserPreferencesEntity.toDomain(): UserPreferences {
    return UserPreferences(
        currentTdee = currentTdee,
        tdeeCalculatedAt = tdeeCalculatedAt,
        isAdaptiveTdee = isAdaptiveTdee,
        tdeeErrorMargin = tdeeErrorMargin,
        calorieGoal = calorieGoal,
        proteinGoal = proteinGoal,
        activityFactor = activityFactor,
        bulkingSurplus = bulkingSurplus,
        tdeeWindowDays = tdeeWindowDays,
        proteinPerKg = proteinPerKg,
        updatedAt = updatedAt
    )
}

fun UserPreferences.toEntity(): UserPreferencesEntity {
    return UserPreferencesEntity(
        id = 1,  // Siempre singleton con id = 1
        currentTdee = currentTdee,
        tdeeCalculatedAt = tdeeCalculatedAt,
        isAdaptiveTdee = isAdaptiveTdee,
        tdeeErrorMargin = tdeeErrorMargin,
        calorieGoal = calorieGoal,
        proteinGoal = proteinGoal,
        activityFactor = activityFactor,
        bulkingSurplus = bulkingSurplus,
        tdeeWindowDays = tdeeWindowDays,
        proteinPerKg = proteinPerKg,
        updatedAt = updatedAt
    )
}