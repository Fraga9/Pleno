package com.example.pleno.presentation.metrics

import com.example.pleno.domain.model.InBodyLog
import com.example.pleno.domain.model.JournalEntry
import com.example.pleno.domain.model.WeightLog

data class MetricsState(
    val weightHistory: List<WeightLog> = emptyList(),
    val currentWeight: Double? = null,
    val journalEntry: JournalEntry? = null, // Entrada de hoy
    val recentInBodyLogs: List<InBodyLog> = emptyList(),
    
    val showInBodyDialog: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
)
