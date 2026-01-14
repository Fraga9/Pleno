package com.example.pleno.data.mapper

import com.example.pleno.data.local.entity.FrequentMealEntity
import com.example.pleno.data.local.entity.MealLogEntity
import com.example.pleno.domain.model.FrequentMeal
import com.example.pleno.domain.model.MealLog

// ========== FrequentMeal Mappers ==========

fun FrequentMealEntity.toDomain(): FrequentMeal {
    return FrequentMeal(
        id = id,
        name = name,
        calories = calories,
        proteinGrams = proteinGrams,
        carbsGrams = carbsGrams,
        fatGrams = fatGrams,
        servingSize = servingSize,
        servingUnit = servingUnit,
        isFavorite = isFavorite,
        createdAt = createdAt
    )
}

fun FrequentMeal.toEntity(): FrequentMealEntity {
    return FrequentMealEntity(
        id = id,
        name = name,
        calories = calories,
        proteinGrams = proteinGrams,
        carbsGrams = carbsGrams,
        fatGrams = fatGrams,
        servingSize = servingSize,
        servingUnit = servingUnit,
        isFavorite = isFavorite,
        createdAt = createdAt
    )
}

// ========== MealLog Mappers ==========

fun MealLogEntity.toDomain(): MealLog {
    return MealLog(
        id = id,
        frequentMealId = frequentMealId,
        date = date,
        mealName = mealName,
        calories = calories,
        proteinGrams = proteinGrams,
        carbsGrams = carbsGrams,
        fatGrams = fatGrams,
        servingMultiplier = servingMultiplier,
        servingSize = servingSize,
        servingUnit = servingUnit,
        source = source,
        aiConfidence = aiConfidence,
        notes = notes,
        timestamp = timestamp
    )
}

fun MealLog.toEntity(): MealLogEntity {
    return MealLogEntity(
        id = id,
        frequentMealId = frequentMealId,
        date = date,
        mealName = mealName,
        calories = calories,
        proteinGrams = proteinGrams,
        carbsGrams = carbsGrams,
        fatGrams = fatGrams,
        servingMultiplier = servingMultiplier,
        servingSize = servingSize,
        servingUnit = servingUnit,
        source = source,
        aiConfidence = aiConfidence,
        notes = notes,
        timestamp = timestamp
    )
}
