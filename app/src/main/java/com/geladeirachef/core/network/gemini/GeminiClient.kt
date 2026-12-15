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
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

/** Imagem já pronta para envio: bytes em base64 e tipo MIME. */
data class GeminiImage(val mimeType: String, val base64Data: String)

/** Imagem gerada pelo modelo: tipo MIME e bytes. */
class GeneratedImage(val mimeType: String, val bytes: ByteArray)

/**
 * Cliente do Gemini: [generateJson] pede uma resposta em JSON que segue um schema e
 * [generateImage] gera uma imagem. Toda falha vira uma [AiFailure].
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

        call(config.model, request) { response ->
            val text = response.okCandidateParts().mapNotNull { it.text }.joinToString("")
            text.stripCodeFence().ifBlank { throw AiFailure.InvalidResponse() }
        }
    }

    /**
     * Gera uma imagem com o modelo de imagem ([GeminiConfig.imageModel]).
     * Devolve os bytes já decodificados do base64 ou falha com uma [AiFailure].
     */
    suspend fun generateImage(prompt: String, aspectRatio: String): Result<GeneratedImage> =
        withContext(ioDispatcher) {
            if (config.apiKey.isBlank()) return@withContext Result.failure(AiFailure.MissingApiKey())

            val request = GenerateContentRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)), role = "user")),
                generationConfig = GenerationConfig(
                    responseModalities = listOf("IMAGE"),
                    imageConfig = ImageConfig(aspectRatio = aspectRatio),
                ),
            )

            call(config.imageModel, request) { response ->
                val blob = response.okCandidateParts().firstNotNullOfOrNull { part ->
                    part.inlineData?.takeIf { it.mimeType.startsWith("image/") && it.data.isNotBlank() }
                } ?: throw AiFailure.InvalidResponse()
                val bytes = try {
                    Base64.getMimeDecoder().decode(blob.data)
                } catch (e: IllegalArgumentException) {
                    throw AiFailure.InvalidResponse(e)
                }
                GeneratedImage(blob.mimeType, bytes)
            }
        }

    /** Faz a chamada e converte qualquer falha numa [AiFailure]. */
    private suspend fun <T> call(
        model: String,
        request: GenerateContentRequest,
        read: (GenerateContentResponse) -> T,
    ): Result<T> = try {
        Result.success(read(api.generateContent(model, request)))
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

    /** Partes da primeira resposta, ou a falha de bloqueio / resposta vazia. */
    private fun GenerateContentResponse.okCandidateParts(): List<GeminiPart> {
        promptFeedback?.blockReason?.let { throw AiFailure.Blocked(it) }
        val candidate = candidates.firstOrNull() ?: throw AiFailure.InvalidResponse()
        if (candidate.finishReason in BLOCKING_FINISH_REASONS) {
            throw AiFailure.Blocked(candidate.finishReason.orEmpty())
        }
        return candidate.content?.parts.orEmpty()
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
