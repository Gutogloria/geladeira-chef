package com.geladeirachef.core.network.gemini

import com.geladeirachef.core.common.AiFailure
import com.geladeirachef.core.di.IoDispatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonObject
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** Imagem já pronta para envio: bytes em base64 e tipo MIME. */
data class GeminiImage(val mimeType: String, val base64Data: String)

/**
 * Pede ao Gemini uma resposta em JSON que segue [schema].
 * Devolve o texto JSON gerado ou falha com uma [AiFailure].
 */
@Singleton
class GeminiClient @Inject constructor(
    private val api: GeminiApi,
    private val config: GeminiConfig,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun generateJson(
        prompt: String,
        schema: JsonObject,
        image: GeminiImage? = null,
    ): Result<String> = withContext(ioDispatcher) {
        if (config.apiKey.isBlank()) return@withContext Result.failure(AiFailure.MissingApiKey())

        val parts = buildList {
            image?.let { add(GeminiPart(inlineData = GeminiBlob(it.mimeType, it.base64Data))) }
            add(GeminiPart(text = prompt))
        }
        val request = GenerateContentRequest(
            contents = listOf(GeminiContent(parts = parts, role = "user")),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                responseJsonSchema = schema,
            ),
        )

        try {
            val response = api.generateContent(config.model, request)
            Result.success(response.jsonTextOrThrow())
        } catch (e: CancellationException) {
            throw e
        } catch (e: AiFailure) {
            Result.failure(e)
        } catch (e: HttpException) {
            Result.failure(e.toAiFailure())
        } catch (e: IOException) {
            Result.failure(AiFailure.NoInternet(e))
        } catch (e: SerializationException) {
            Result.failure(AiFailure.InvalidResponse(e))
        }
    }

    private fun GenerateContentResponse.jsonTextOrThrow(): String {
        promptFeedback?.blockReason?.let { throw AiFailure.Blocked(it) }
        val candidate = candidates.firstOrNull() ?: throw AiFailure.InvalidResponse()
        if (candidate.finishReason in BLOCKING_FINISH_REASONS) {
            throw AiFailure.Blocked(candidate.finishReason.orEmpty())
        }
        val text = candidate.content?.parts.orEmpty().mapNotNull { it.text }.joinToString("")
        return text.stripCodeFence().ifBlank { throw AiFailure.InvalidResponse() }
    }

    private fun HttpException.toAiFailure(): AiFailure {
        val body = runCatching { response()?.errorBody()?.string() }.getOrNull().orEmpty()
        return when {
            code() == 400 && ("API_KEY_INVALID" in body || "API key" in body) -> AiFailure.InvalidApiKey()
            code() == 401 || code() == 403 -> AiFailure.InvalidApiKey()
            code() == 429 -> AiFailure.RateLimited()
            else -> AiFailure.ServiceUnavailable(code())
        }
    }

    /** Alguns modelos embrulham o JSON em ```json ... ```, mesmo com saída estruturada. */
    private fun String.stripCodeFence(): String = trim()
        .removePrefix("```json").removePrefix("```")
        .removeSuffix("```")
        .trim()

    private companion object {
        val BLOCKING_FINISH_REASONS = setOf(
            "SAFETY", "BLOCKLIST", "PROHIBITED_CONTENT", "SPII", "IMAGE_SAFETY", "RECITATION",
        )
    }
}
