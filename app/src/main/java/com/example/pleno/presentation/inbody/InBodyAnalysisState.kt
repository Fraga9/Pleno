package com.example.pleno.presentation.inbody

import com.example.pleno.domain.model.InBodyComparison
import com.example.pleno.domain.model.InBodyInsight
import com.example.pleno.domain.model.InBodyLog

/**
 * Estado de la pantalla de Análisis InBody
 */
data class InBodyAnalysisState(
    val allLogs: List<InBodyLog> = emptyList(),
    val comparison: InBodyComparison? = null,
    val insights: List<InBodyInsight> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
) {
    /**
     * Indica si hay datos suficientes para mostrar análisis
     */
    val hasSufficientData: Boolean
        get() = allLogs.isNotEmpty()
}
