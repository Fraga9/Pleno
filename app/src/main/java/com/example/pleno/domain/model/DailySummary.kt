package com.example.pleno.domain.model

/**
 * Modelo de dominio para resumen diario completo
 * Usado para exportación y "Resumen del Día" copiable
 *
 * Formato de ejemplo:
 * "📅 08/Enero | 💪 Gym: Sí (Prensa 110kg) | 🍔 2850 kcal | 💧 3.1L | 💊 Creatina: Sí"
 */
data class DailySummary(
    val date: String,  // "yyyy-MM-dd"

    // Nutrición
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,

    // Agua y checks
    val waterLiters: Double,
    val creatine: Boolean,
    val sleep: Boolean,

    // Entrenamiento
    val workoutCompleted: Boolean,
    val workoutSummary: String? = null,  // "Prensa 110kg, Sentadilla 100kg"

    // Métricas
    val weightKg: Double?,
    val journal: String?
) {
    /**
     * Formatea el resumen para copiar al portapapeles
     * Formato WhatsApp/Notas friendly
     */
    fun toClipboardFormat(): String {
        val dateParts = date.split("-")
        val day = dateParts.getOrNull(2) ?: "??"
        val monthName = getMonthName(dateParts.getOrNull(1)?.toIntOrNull() ?: 1)

        val workoutText = if (workoutCompleted && workoutSummary != null) {
            "Gym: Sí ($workoutSummary)"
        } else if (workoutCompleted) {
            "Gym: Sí"
        } else {
            "Gym: No"
        }

        return buildString {
            append("📅 $day/$monthName")
            append(" | 💪 $workoutText")
            append(" | 🍔 $calories kcal")
            append(" | 💧 ${String.format("%.1f", waterLiters)}L")
            append(" | 💊 Creatina: ${if (creatine) "Sí" else "No"}")
            weightKg?.let { append(" | ⚖️ ${String.format("%.1f", it)}kg") }
        }
    }

    /**
     * Formatea el resumen para JSON/CSV
     */
    fun toExportFormat(): Map<String, Any?> {
        return mapOf(
            "date" to date,
            "calories" to calories,
            "protein" to protein,
            "carbs" to carbs,
            "fat" to fat,
            "waterLiters" to waterLiters,
            "creatine" to creatine,
            "sleep" to sleep,
            "workoutCompleted" to workoutCompleted,
            "workoutSummary" to workoutSummary,
            "weightKg" to weightKg,
            "journal" to journal
        )
    }

    private fun getMonthName(month: Int): String {
        return when (month) {
            1 -> "Enero"
            2 -> "Febrero"
            3 -> "Marzo"
            4 -> "Abril"
            5 -> "Mayo"
            6 -> "Junio"
            7 -> "Julio"
            8 -> "Agosto"
            9 -> "Septiembre"
            10 -> "Octubre"
            11 -> "Noviembre"
            12 -> "Diciembre"
            else -> "???"
        }
    }
}
