package com.geladeirachef.core.network.gemini

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

// DTOs do endpoint generateContent da API do Gemini. Ficam na camada de rede;
// as features recebem só o texto JSON gerado.

@Serializable
data class GenerateContentRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GenerationConfig? = null,
)

@Serializable
data class GeminiContent(
    val parts: List<GeminiPart> = emptyList(),
    val role: String? = null,
)

@Serializable
data class GeminiPart(
    val text: String? = null,
    val inlineData: GeminiBlob? = null,
)

@Serializable
data class GeminiBlob(
    val mimeType: String,
    /** Bytes da mídia em base64. */
    val data: String,
)

@Serializable
data class GenerationConfig(
    val responseMimeType: String? = null,
    val responseJsonSchema: JsonObject? = null,
    val temperature: Double? = null,
    /** `["IMAGE"]` para pedir uma imagem aos modelos de imagem. Vazio equivale a só texto. */
    val responseModalities: List<String>? = null,
    val imageConfig: ImageConfig? = null,
)

@Serializable
data class ImageConfig(
    /** Proporção da imagem, por exemplo `"16:9"`. */
    val aspectRatio: String? = null,
)

@Serializable
data class GenerateContentResponse(
    val candidates: List<GeminiCandidate> = emptyList(),
    val promptFeedback: PromptFeedback? = null,
)

@Serializable
data class GeminiCandidate(
    val content: GeminiContent? = null,
    val finishReason: String? = null,
)

@Serializable
data class PromptFeedback(
    val blockReason: String? = null,
)
