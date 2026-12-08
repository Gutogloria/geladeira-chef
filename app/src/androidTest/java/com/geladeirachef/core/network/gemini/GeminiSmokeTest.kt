package com.geladeirachef.core.network.gemini

import com.geladeirachef.BuildConfig
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

/**
 * Chamada real ao Gemini com o cliente do app. Só roda quando há `GEMINI_API_KEY`
 * no local.properties; sem chave, o teste é ignorado.
 */
@HiltAndroidTest
class GeminiSmokeTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var client: GeminiClient

    @Before
    fun setUp() {
        assumeTrue("Sem GEMINI_API_KEY no local.properties", BuildConfig.GEMINI_API_KEY.isNotBlank())
        hiltRule.inject()
    }

    @Test
    fun geminiRespondeJsonNoFormatoPedido() = runTest {
        val schema = buildJsonObject {
            put("type", "object")
            put("properties", buildJsonObject {
                put("resposta", buildJsonObject { put("type", "string") })
            })
            put("required", buildJsonArray { add(kotlinx.serialization.json.JsonPrimitive("resposta")) })
        }

        val text = client.generateJson("Responda com a palavra ok no campo resposta.", schema).getOrThrow()

        val json = Json.parseToJsonElement(text).jsonObject
        assertTrue("Resposta sem o campo pedido: $text", "resposta" in json)
    }
}
