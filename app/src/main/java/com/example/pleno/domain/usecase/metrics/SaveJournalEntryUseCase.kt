package com.example.pleno.domain.usecase.metrics

import com.example.pleno.domain.model.JournalEntry
import com.example.pleno.domain.repository.MetricsRepository
import javax.inject.Inject

class SaveJournalEntryUseCase @Inject constructor(
    private val metricsRepository: MetricsRepository
) {
    suspend operator fun invoke(date: String, content: String) {
        val entry = JournalEntry(
            date = date,
            content = content,
            timestamp = System.currentTimeMillis()
        )
        metricsRepository.saveJournalEntry(entry)
    }
}
