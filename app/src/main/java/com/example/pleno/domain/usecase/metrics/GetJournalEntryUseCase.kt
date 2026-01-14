package com.example.pleno.domain.usecase.metrics

import com.example.pleno.domain.model.JournalEntry
import com.example.pleno.domain.repository.MetricsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetJournalEntryUseCase @Inject constructor(
    private val metricsRepository: MetricsRepository
) {
    operator fun invoke(date: String): Flow<JournalEntry?> {
        return metricsRepository.getJournalEntry(date)
    }
}
