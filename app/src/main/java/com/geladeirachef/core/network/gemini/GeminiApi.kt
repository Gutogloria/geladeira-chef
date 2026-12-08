package com.geladeirachef.core.network.gemini

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

/** Endpoint REST do Gemini. A chave vai no cabeçalho pelo [ApiKeyInterceptor]. */
interface GeminiApi {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Body request: GenerateContentRequest,
    ): GenerateContentResponse
}
