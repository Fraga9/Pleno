package com.example.pleno.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.pleno.BuildConfig
import com.example.pleno.domain.model.AICalorieResult
import com.example.pleno.domain.model.AISource
import com.example.pleno.domain.repository.AICalorieRepository
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject

private const val TAG = "AICalorieRepository"

/**
 * Implementación del repositorio de IA para análisis calórico con Gemini
 */
class AICalorieRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : AICalorieRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val generativeModel by lazy {
        Log.d(TAG, "Inicializando GenerativeModel con modelo: gemini-3-flash-preview")
        Log.d(TAG, "API Key length: ${BuildConfig.GEMINI_API_KEY.length}, starts with: ${BuildConfig.GEMINI_API_KEY.take(8)}...")
        GenerativeModel(
            modelName = "gemini-3-flash-preview",
            apiKey = BuildConfig.GEMINI_API_KEY,
            generationConfig = generationConfig {
                temperature = 0.4f
                topK = 32
                topP = 1f
                maxOutputTokens = 1024
            }
        )
    }

    override suspend fun analyzeFoodText(description: String): Result<AICalorieResult> = withContext(Dispatchers.IO) {
        Log.d(TAG, "=== INICIO ANÁLISIS AI ===")
        Log.d(TAG, "Descripción recibida: '$description'")
        
        try {
            val prompt = buildPrompt(description)
            Log.d(TAG, "Prompt construido (${prompt.length} chars)")
            
            Log.d(TAG, "Llamando a Gemini API...")
            val response = generativeModel.generateContent(prompt)
            Log.d(TAG, "Respuesta recibida de Gemini")
            
            val responseText = response.text
            Log.d(TAG, "Texto de respuesta: $responseText")
            
            if (responseText.isNullOrBlank()) {
                Log.e(TAG, "Respuesta vacía de Gemini")
                return@withContext Result.failure(Exception("Respuesta vacía de Gemini"))
            }
            
            val jsonText = extractJson(responseText)
            Log.d(TAG, "JSON extraído: $jsonText")
            
            val result = parseNutritionJson(jsonText)
            Log.d(TAG, "Resultado parseado: $result")
            Log.d(TAG, "=== ANÁLISIS EXITOSO ===")
            
            Result.success(result)
        } catch (e: Exception) {
            Log.e(TAG, "=== ERROR EN ANÁLISIS ===")
            Log.e(TAG, "Tipo de error: ${e.javaClass.simpleName}")
            Log.e(TAG, "Mensaje: ${e.message}")
            Log.e(TAG, "Causa: ${e.cause?.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }

    override suspend fun analyzeFoodImage(bitmap: Bitmap): Result<AICalorieResult> {
        // Placeholder para Fase 3 (análisis de fotos)
        return Result.failure(NotImplementedError("Photo analysis coming in Phase 3"))
    }

    /**
     * Construye el prompt en español para Gemini con instrucciones específicas
     */
    private fun buildPrompt(description: String): String = """
        Analiza esta descripción de comida en español y proporciona información nutricional PRECISA en formato JSON.

        Descripción del usuario: "$description"

        IMPORTANTE:
        - Interpreta cantidades y porciones en español: "2 huevos", "150g de pollo", "un plato de arroz", "media taza de leche"
        - Si no se especifica cantidad, asume UNA PORCIÓN ESTÁNDAR
        - Usa bases de datos nutricionales confiables (USDA, tablas estándar)
        - Sé conservador en las estimaciones de calorías
        - Los valores deben ser realistas y basados en datos nutricionales reales

        Retorna SOLO este JSON (sin markdown, sin texto adicional):
        {
          "foodName": "nombre descriptivo de la comida",
          "calories": valor numérico de calorías totales,
          "protein": gramos de proteína (decimal),
          "carbs": gramos de carbohidratos (decimal),
          "fat": gramos de grasa (decimal),
          "servingSize": tamaño de porción (número),
          "servingUnit": unidad ("g", "ml", "unidad", "taza", "porción"),
          "confidence": confianza en la estimación 0.0-1.0 (float)
        }

        Ejemplos:
        Input: "2 huevos revueltos"
        Output: {"foodName": "Huevos revueltos", "calories": 180, "protein": 12.6, "carbs": 1.2, "fat": 12.0, "servingSize": 2, "servingUnit": "unidad", "confidence": 0.9}

        Input: "150g de pechuga de pollo a la plancha"
        Output: {"foodName": "Pechuga de pollo a la plancha", "calories": 248, "protein": 46.5, "carbs": 0, "fat": 5.4, "servingSize": 150, "servingUnit": "g", "confidence": 0.95}

        Input: "un plato de arroz integral"
        Output: {"foodName": "Arroz integral", "calories": 218, "protein": 4.5, "carbs": 45.8, "fat": 1.6, "servingSize": 1, "servingUnit": "taza", "confidence": 0.75}
    """.trimIndent()

    /**
     * Extrae JSON de la respuesta de Gemini (elimina markdown si existe)
     */
    private fun extractJson(text: String): String {
        return text
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    /**
     * Modelo interno para parsear respuesta JSON de Gemini
     */
    @Serializable
    private data class GeminiNutritionResponse(
        val foodName: String,
        val calories: Int,
        val protein: Double,
        val carbs: Double,
        val fat: Double,
        val servingSize: Double,
        val servingUnit: String,
        val confidence: Float
    )

    /**
     * Parsea JSON de Gemini y convierte a AICalorieResult
     */
    private fun parseNutritionJson(jsonString: String): AICalorieResult {
        val response = json.decodeFromString<GeminiNutritionResponse>(jsonString)
        return AICalorieResult(
            foodName = response.foodName,
            calories = response.calories,
            protein = response.protein,
            carbs = response.carbs,
            fat = response.fat,
            servingSize = response.servingSize,
            servingUnit = response.servingUnit,
            confidence = response.confidence,
            source = AISource.TEXT
        )
    }
}
