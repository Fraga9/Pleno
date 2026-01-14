package com.example.pleno.data.mapper

import com.example.pleno.data.local.dao.DailyNutritionSummaryEntity
import com.example.pleno.domain.model.DailyNutritionSummary

/**
 * Mapper para DailyNutritionSummary
 * Convierte entre entity (data layer) y modelo de dominio
 */
fun DailyNutritionSummaryEntity.toDomain(): DailyNutritionSummary {
    return DailyNutritionSummary(
        date = date,
        totalCalories = totalCalories,
        totalProtein = totalProtein,
        totalCarbs = totalCarbs,
        totalFat = totalFat
    )
}

/**
 * Extensión de lista para mapear múltiples elementos
 */
fun List<DailyNutritionSummaryEntity>.toDomain(): List<DailyNutritionSummary> {
    return map { it.toDomain() }
}
