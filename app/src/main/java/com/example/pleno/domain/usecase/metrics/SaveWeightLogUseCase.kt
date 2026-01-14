package com.example.pleno.domain.usecase.metrics

import com.example.pleno.domain.model.WeightLog
import com.example.pleno.domain.repository.MetricsRepository
import javax.inject.Inject

class SaveWeightLogUseCase @Inject constructor(
    private val metricsRepository: MetricsRepository
) {
    suspend operator fun invoke(weight: Double, date: String) {
        val log = WeightLog(
            date = date,
            weightKg = weight,
            timestamp = System.currentTimeMillis()
        )
        metricsRepository.saveWeightLog(log)
    }
}
