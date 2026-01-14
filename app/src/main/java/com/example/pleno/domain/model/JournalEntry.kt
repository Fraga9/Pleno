package com.example.pleno.domain.model

/**
 * Modelo de dominio para entradas del diario ("El Sentir")
 */
data class JournalEntry(
    val date: String,  // "yyyy-MM-dd"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
) {
    /**
     * Obtiene un preview del contenido (primeras N palabras)
     */
    fun getPreview(wordCount: Int = 20): String {
        val words = content.split(" ")
        return if (words.size > wordCount) {
            words.take(wordCount).joinToString(" ") + "..."
        } else {
            content
        }
    }

    /**
     * Calcula el conteo de palabras
     */
    val wordCount: Int
        get() = content.split("\\s+".toRegex()).size
}
