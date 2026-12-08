package com.geladeirachef.testing

import com.geladeirachef.core.network.gemini.GeminiApi
import com.geladeirachef.core.network.gemini.GeminiCandidate
import com.geladeirachef.core.network.gemini.GeminiClient
import com.geladeirachef.core.network.gemini.GeminiConfig
import com.geladeirachef.core.network.gemini.GeminiContent
import com.geladeirachef.core.network.gemini.GeminiPart
import com.geladeirachef.core.network.gemini.GenerateContentRequest
import com.geladeirachef.core.network.gemini.GenerateContentResponse
import kotlinx.coroutines.Dispatchers

/** Gemini falso: responde sempre [text] como saída do modelo e guarda os pedidos. */
class FakeGeminiApi(var text: String) : GeminiApi {
    val requests = mutableListOf<GenerateContentRequest>()

    override suspend fun generateContent(model: String, request: GenerateContentRequest): GenerateContentResponse {
        requests += request
        return GenerateContentResponse(
            candidates = listOf(GeminiCandidate(GeminiContent(listOf(GeminiPart(text = text))), "STOP")),
        )
    }

    fun client(): GeminiClient = GeminiClient(this, GeminiConfig(apiKey = "chave-de-teste"), Dispatchers.Unconfined)
}
