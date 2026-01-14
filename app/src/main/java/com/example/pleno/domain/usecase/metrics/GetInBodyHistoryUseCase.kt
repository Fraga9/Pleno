package com.example.pleno.domain.usecase.metrics

import com.example.pleno.domain.model.InBodyLog
import com.example.pleno.domain.repository.MetricsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetInBodyHistoryUseCase @Inject constructor(
    private val metricsRepository: MetricsRepository
) {
    operator fun invoke(limit: Int = 12): Flow<List<InBodyLog>> {
        return metricsRepository.getRecentInBodyLogs(limit)
    }
}
