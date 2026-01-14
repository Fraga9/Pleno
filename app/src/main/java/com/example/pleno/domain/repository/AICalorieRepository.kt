package com.example.pleno.domain.repository

import android.graphics.Bitmap
import com.example.pleno.domain.model.AICalorieResult

/**
 * Repositorio para análisis de comidas con IA (Gemini)
 */
interface AICalorieRepository {
    /**
     * Analiza descripción de comida en texto y retorna valores nutricionales estimados
     *
     * Ejemplo: "2 huevos revueltos con queso" → 250 kcal, 18g prot, etc.
     *
     * @param description Descripción en español de la comida
     * @return Result con AICalorieResult si tuvo éxito, o excepción si falló
     */
    suspend fun analyzeFoodText(description: String): Result<AICalorieResult>

    /**
     * Analiza foto de comida y retorna valores nutricionales estimados
     * (Placeholder para Fase 3)
     *
     * @param bitmap Imagen de la comida
     * @return Result con AICalorieResult si tuvo éxito, o excepción si falló
     */
    suspend fun analyzeFoodImage(bitmap: Bitmap): Result<AICalorieResult>
}
