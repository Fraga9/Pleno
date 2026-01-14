package com.example.pleno.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad para la bitácora de sensaciones diarias ("El Sentir")
 * Permite registrar cómo te sentiste ese día (texto libre)
 * Ejemplo: "Hoy me sentí con mucha energía", "Me dio el bajón por el azúcar"
 */
@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey
    val date: String,  // Formato: "yyyy-MM-dd" - PK para una entrada por día

    val content: String,  // Texto libre con las sensaciones del día
    val timestamp: Long = System.currentTimeMillis()
)
