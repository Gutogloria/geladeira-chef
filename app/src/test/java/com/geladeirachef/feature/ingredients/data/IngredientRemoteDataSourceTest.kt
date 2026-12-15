package com.geladeirachef.feature.ingredients.data

import com.geladeirachef.core.common.AiFailure
import com.geladeirachef.core.network.di.NetworkModule
import com.geladeirachef.core.network.gemini.GeminiApi
import com.geladeirachef.core.network.gemini.GeminiCandidate
import com.geladeirachef.core.network.gemini.GeminiClient
import com.geladeirachef.core.network.gemini.GeminiConfig
import com.geladeirachef.core.network.gemini.GeminiContent
import com.geladeirachef.core.network.gemini.GeminiImage
import com.geladeirachef.core.network.gemini.GeminiPart
import com.geladeirachef.core.network.gemini.GenerateContentRequest
import com.geladeirachef.core.network.gemini.GenerateContentResponse
import com.geladeirachef.feature.ingredients.domain.Ingredient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IngredientRemoteDataSourceTest {

    private class FakeGeminiApi(private val text: String) : GeminiApi {
        var lastRequest: GenerateContentRequest? = null
        override suspend fun generateContent(model: String, request: GenerateContentRequest): GenerateContentResponse {
            lastRequest = request
            return GenerateContentResponse(
                candidates = listOf(GeminiCandidate(GeminiContent(listOf(GeminiPart(text = text))), "STOP")),
            )
        }
    }

    private class FakeEncoder(private val failure: AiFailure? = null) : PhotoEncoder {
        override suspend fun encode(photoUri: String): GeminiImage {
            failure?.let { throw it }
            return GeminiImage("image/jpeg", "Rk9UTw==")
        }
    }

    private fun dataSource(api: GeminiApi, encoder: PhotoEncoder = FakeEncoder()) = IngredientRemoteDataSource(
        client = GeminiClient(api, GeminiConfig(apiKey = "chave-de-teste"), Dispatchers.Unconfined),
        photoEncoder = encoder,
        json = NetworkModule.provideJson(),
    )

    @Test
    fun enviaAFotoComOSchemaELeAListaComEmojis() = runTest {
        val api = FakeGeminiApi("""{"ingredientes":[{"nome":"Ovos","emoji":"🥚"},{"nome":"Tomate"}]}""")

        val result = dataSource(api).recognizeIngredients("content://foto")

        assertEquals(listOf(Ingredient("Ovos", "🥚"), Ingredient("Tomate", "")), result.getOrThrow())
        val request = api.lastRequest!!
        assertEquals("Rk9UTw==", request.contents[0].parts[0].inlineData?.data)
        assertEquals(IngredientRemoteDataSource.SCHEMA, request.generationConfig?.responseJsonSchema)
        assertTrue("O schema pede o emoji", "\"emoji\"" in IngredientRemoteDataSource.SCHEMA.toString())
        assertTrue("O prompt pede o emoji", "emoji" in IngredientRemoteDataSource.PROMPT)
    }

    @Test
    fun jsonForaDoFormatoViraRespostaInvalida() = runTest {
        val result = dataSource(FakeGeminiApi("""{"ingredientes":"ovos"}""")).recognizeIngredients("uri")
        assertTrue(result.exceptionOrNull() is AiFailure.InvalidResponse)
    }

    @Test
    fun fotoIlegivelFalhaSemChamarOGemini() = runTest {
        val api = FakeGeminiApi("{}")

        val result = dataSource(api, FakeEncoder(AiFailure.ImageUnreadable())).recognizeIngredients("uri")

        assertTrue(result.exceptionOrNull() is AiFailure.ImageUnreadable)
        assertNull(api.lastRequest)
    }
}
