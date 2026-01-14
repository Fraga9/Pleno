package com.example.pleno.domain.usecase.metrics

import com.example.pleno.domain.model.InBodyComparison
import com.example.pleno.domain.repository.MetricsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Use case para obtener comparación entre última medición InBody y la anterior
 * Calcula automáticamente los deltas de cada métrica
 */
class GetInBodyComparisonUseCase @Inject constructor(
    private val metricsRepository: MetricsRepository
) {
    operator fun invoke(): Flow<InBodyComparison?> {
        return metricsRepository.getAllInBodyLogs().map { logs ->
            if (logs.isEmpty()) return@map null

            val sorted = logs.sortedByDescending { it.date }
            val latest = sorted.firstOrNull() ?: return@map null
            val previous = sorted.getOrNull(1)

            InBodyComparison(
                latest = latest,
                previous = previous,
                muscleChange = if (previous != null)
                    latest.skeletalMuscleMassKg - previous.skeletalMuscleMassKg
                else 0.0,
                fatPercentChange = if (previous != null)
                    latest.bodyFatPercent - previous.bodyFatPercent
                else 0.0,
                waterChange = if (previous != null)
                    latest.bodyWaterLiters - previous.bodyWaterLiters
                else 0.0,
                bmrChange = if (previous != null)
                    latest.basalMetabolicRate - previous.basalMetabolicRate
                else 0
            )
        }
    }
}
