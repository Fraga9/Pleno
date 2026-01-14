package com.example.pleno.domain.usecase.metrics

import com.example.pleno.domain.model.InBodyLog
import com.example.pleno.domain.repository.MetricsRepository
import javax.inject.Inject

class SaveInBodyLogUseCase @Inject constructor(
    private val metricsRepository: MetricsRepository
) {
    suspend operator fun invoke(
        date: String,
        weightKg: Double,
        skeletalMuscleMassKg: Double,
        bodyFatPercent: Double,
        bodyWaterLiters: Double,
        basalMetabolicRate: Int
    ) {
        val log = InBodyLog(
            date = date,
            weightKg = weightKg,
            skeletalMuscleMassKg = skeletalMuscleMassKg,
            bodyFatPercent = bodyFatPercent,
            bodyWaterLiters = bodyWaterLiters,
            basalMetabolicRate = basalMetabolicRate,
            timestamp = System.currentTimeMillis()
        )
        metricsRepository.saveInBodyLog(log)
    }
}