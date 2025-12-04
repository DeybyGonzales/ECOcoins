package com.gonzales.ecocoins.ai

import android.graphics.Bitmap
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiService {

    // ⚠️ TEMPORAL - reemplazar con BuildConfig después del rebuild
    private val chatModel = GenerativeModel(
        modelName = "gemini-1.5-flash-latest",
        apiKey = "AIzaSyCD9OOBrcNmnfOpv5DWNTIuEFp7n1ioN64"  // ← Pega tu key aquí por ahora
    )

    private val visionModel = GenerativeModel(
        modelName = "gemini-1.5-flash-latest",
        apiKey = "AIzaSyCD9OOBrcNmnfOpv5DWNTIuEFp7n1ioN64"  // ← La misma
    )


    suspend fun sendChatMessage(message: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val prompt = """
                    Eres un asistente de reciclaje y sostenibilidad llamado EcoBot.
                    Respondes preguntas sobre:
                    - Cómo reciclar diferentes materiales
                    - Beneficios del reciclaje
                    - EcoCoins (monedas virtuales por reciclar)
                    - Consejos de sostenibilidad
                    
                    Responde de forma amigable, concisa y educativa en español.
                    
                    Usuario pregunta: $message
                """.trimIndent()

                val response = chatModel.generateContent(prompt)
                response.text ?: "Lo siento, no pude procesar tu pregunta."

            } catch (e: Exception) {
                "Error: ${e.message ?: "No se pudo conectar con el servicio de IA"}"
            }
        }
    }

    suspend fun classifyRecyclable(bitmap: Bitmap): ClassificationResult {
        return withContext(Dispatchers.IO) {
            try {
                val prompt = """
                    Analiza esta imagen e identifica el material reciclable.
                    
                    Responde SOLO en este formato JSON:
                    {
                        "material": "nombre del material (ej: Plástico PET, Aluminio, Cartón, Vidrio, Papel)",
                        "confidence": porcentaje de confianza (0-100),
                        "ecocoins": cantidad de EcoCoins que vale (10-100 según valor del material),
                        "tips": "consejo breve de reciclaje (máximo 50 palabras)"
                    }
                    
                    Si NO es reciclable o no se puede identificar, usa:
                    {
                        "material": "No identificado",
                        "confidence": 0,
                        "ecocoins": 0,
                        "tips": "No se pudo identificar el material. Intenta con mejor iluminación."
                    }
                """.trimIndent()

                val response = visionModel.generateContent(
                    content {
                        image(bitmap)
                        text(prompt)
                    }
                )

                val text = response.text ?: return@withContext ClassificationResult(
                    material = "Error",
                    confidence = 0,
                    ecocoins = 0,
                    tips = "No se pudo analizar la imagen"
                )

                parseClassificationResponse(text)

            } catch (e: Exception) {
                ClassificationResult(
                    material = "Error",
                    confidence = 0,
                    ecocoins = 0,
                    tips = "Error: ${e.message}"
                )
            }
        }
    }

    private fun parseClassificationResponse(jsonText: String): ClassificationResult {
        return try {
            val cleanJson = jsonText
                .substringAfter("{")
                .substringBeforeLast("}")
                .let { "{$it}" }

            val material = cleanJson
                .substringAfter("\"material\":")
                .substringBefore(",")
                .trim()
                .removeSurrounding("\"")

            val confidence = cleanJson
                .substringAfter("\"confidence\":")
                .substringBefore(",")
                .trim()
                .toIntOrNull() ?: 0

            val ecocoins = cleanJson
                .substringAfter("\"ecocoins\":")
                .substringBefore(",")
                .trim()
                .toIntOrNull() ?: 0

            val tips = cleanJson
                .substringAfter("\"tips\":")
                .trim()
                .removeSurrounding("\"")
                .removeSuffix("}")
                .trim()

            ClassificationResult(material, confidence, ecocoins, tips)

        } catch (e: Exception) {
            ClassificationResult(
                material = "Error al procesar",
                confidence = 0,
                ecocoins = 0,
                tips = "No se pudo interpretar la respuesta de la IA"
            )
        }
    }
}

data class ClassificationResult(
    val material: String,
    val confidence: Int,
    val ecocoins: Int,
    val tips: String
)