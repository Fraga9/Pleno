package com.example.pleno.domain.usecase.metrics

import com.example.pleno.domain.model.WeightLog
import com.example.pleno.domain.repository.MetricsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetWeightHistoryUseCase @Inject constructor(
    private val metricsRepository: MetricsRepository
) {
    operator fun invoke(limit: Int = 30): Flow<List<WeightLog>> {
        return metricsRepository.getRecentWeightLogs(limit)
    }
}
