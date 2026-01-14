package com.example.pleno.domain.usecase.export

import com.example.pleno.domain.model.DailySummary
import com.example.pleno.domain.repository.ExportRepository
import javax.inject.Inject

/**
 * Use case para obtener el resumen diario
 * Combina todos los datos del día en un formato copiable
 */
class GetDailySummaryUseCase @Inject constructor(
    private val exportRepository: ExportRepository
) {
    suspend operator fun invoke(date: String): DailySummary {
        return exportRepository.getDailySummary(date)
    }
}
