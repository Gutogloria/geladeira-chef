package com.geladeirachef.core.network.gemini

import com.geladeirachef.core.common.AiFailure
import com.geladeirachef.core.network.di.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GeminiClientTest {

    private val server = MockWebServer()
    private val json = NetworkModule.provideJson()
    private val schema: JsonObject = buildJsonObject { put("type", "object") }

    @Before
    fun setUp() {
        server.start()
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun client(
        apiKey: String = "chave-de-teste",
        baseUrl: String = server.url("/").toString(),
    ): GeminiClient {
        val config = GeminiConfig(apiKey = apiKey, model = "modelo-teste", baseUrl = baseUrl, imageModel = "modelo-imagem")
        val okHttp = NetworkModule.provideOkHttpClient(config)
        val api = NetworkModule.provideGeminiApi(NetworkModule.provideRetrofit(config, okHttp, json))
        return GeminiClient(api, config, Dispatchers.Unconfined)
    }

    private fun enqueue(code: Int, body: String) {
        server.enqueue(MockResponse.Builder().code(code).body(body).build())
    }

    private fun successBody(text: String, finishReason: String = "STOP"): String {
        val encoded = Json.encodeToString(String.serializer(), text)
        return """{"candidates":[{"content":{"role":"model","parts":[{"text":$encoded}]},"finishReason":"$finishReason"}]}"""
    }

    private inline fun <reified T : AiFailure> Result<String>.assertFailure() {
        val error = exceptionOrNull()
        assertTrue("Esperava ${T::class.simpleName}, veio $error", error is T)
    }

    @Test
    fun enviaChaveNoCabecalhoModeloNaUrlSchemaEImagem() = runTest {
        enqueue(200, successBody("""{"ok":true}"""))

        client().generateJson("Descreva", schema, GeminiImage("image/jpeg", "QUJD"))

        val request = server.takeRequest()
        assertEquals("chave-de-teste", request.headers[ApiKeyInterceptor.HEADER])
        assertEquals("/v1beta/models/modelo-teste:generateContent", request.url.encodedPath)
        assertNull("A chave não pode ir na URL", request.url.queryParameter("key"))

        val body = json.parseToJsonElement(request.body!!.utf8()).jsonObject
        val config = body.getValue("generationConfig").jsonObject
        assertEquals("application/json", config.getValue("responseMimeType").jsonPrimitive.content)
        assertEquals(schema, config.getValue("responseJsonSchema"))
        val parts = body.getValue("contents").jsonArray[0].jsonObject.getValue("parts").jsonArray
        val inline = parts[0].jsonObject.getValue("inlineData").jsonObject
        assertEquals("image/jpeg", inline.getValue("mimeType").jsonPrimitive.content)
        assertEquals("QUJD", inline.getValue("data").jsonPrimitive.content)
        assertEquals("Descreva", parts[1].jsonObject.getValue("text").jsonPrimitive.content)
    }

    @Test
    fun devolveOTextoJsonGerado() = runTest {
        enqueue(200, successBody("""{"ingredientes":["ovo"]}"""))

        val result = client().generateJson("p", schema)

        assertEquals("""{"ingredientes":["ovo"]}""", result.getOrThrow())
    }

    @Test
    fun removeCercaDeCodigoMarkdown() = runTest {
        enqueue(200, successBody("```json\n{\"a\":1}\n```"))

        assertEquals("""{"a":1}""", client().generateJson("p", schema).getOrThrow())
    }

    @Test
    fun semChaveFalhaSemChamarOServidor() = runTest {
        client(apiKey = "").generateJson("p", schema).assertFailure<AiFailure.MissingApiKey>()
        assertEquals(0, server.requestCount)
    }

    @Test
    fun chaveInvalidaVira400ApiKeyInvalid() = runTest {
        enqueue(400, """{"error":{"code":400,"message":"API key not valid.","status":"INVALID_ARGUMENT","details":[{"reason":"API_KEY_INVALID"}]}}""")
        client().generateJson("p", schema).assertFailure<AiFailure.InvalidApiKey>()
    }

    @Test
    fun http401E403ViramChaveInvalida() = runTest {
        enqueue(401, """{"error":{"code":"authentication","message":"invalid key"}}""")
        client().generateJson("p", schema).assertFailure<AiFailure.InvalidApiKey>()
        enqueue(403, """{"error":{"code":403,"status":"PERMISSION_DENIED"}}""")
        client().generateJson("p", schema).assertFailure<AiFailure.InvalidApiKey>()
    }

    @Test
    fun http429ViraLimiteDeUso() = runTest {
        enqueue(429, """{"error":{"code":429,"status":"RESOURCE_EXHAUSTED"}}""")
        client().generateJson("p", schema).assertFailure<AiFailure.RateLimited>()
    }

    @Test
    fun http503ViraServicoIndisponivel() = runTest {
        enqueue(503, """{"error":{"code":503,"status":"UNAVAILABLE"}}""")
        val result = client().generateJson("p", schema)
        result.assertFailure<AiFailure.ServiceUnavailable>()
        assertEquals(503, (result.exceptionOrNull() as AiFailure.ServiceUnavailable).httpCode)
    }

    @Test
    fun pedidoBloqueadoViraBlocked() = runTest {
        enqueue(200, """{"promptFeedback":{"blockReason":"SAFETY"}}""")
        client().generateJson("p", schema).assertFailure<AiFailure.Blocked>()
    }

    @Test
    fun respostaInterrompidaPorSegurancaViraBlocked() = runTest {
        enqueue(200, successBody("{}", finishReason = "SAFETY"))
        client().generateJson("p", schema).assertFailure<AiFailure.Blocked>()
    }

    @Test
    fun respostaSemCandidatosViraRespostaInvalida() = runTest {
        enqueue(200, """{"candidates":[]}""")
        client().generateJson("p", schema).assertFailure<AiFailure.InvalidResponse>()
    }

    @Test
    fun corpoQueNaoEJsonViraRespostaInvalida() = runTest {
        enqueue(200, "<html>erro</html>")
        client().generateJson("p", schema).assertFailure<AiFailure.InvalidResponse>()
    }

    @Test
    fun servidorForaDoArViraSemInternet() = runTest {
        val unreachable = server.url("/").toString()
        server.close()
        client(baseUrl = unreachable).generateJson("p", schema).assertFailure<AiFailure.NoInternet>()
    }

    // ---- generateImage ----

    private fun imageBody(mimeType: String = "image/png", data: String = "UE5H") =
        """{"candidates":[{"content":{"role":"model","parts":[{"inlineData":{"mimeType":"$mimeType","data":"$data"}}]},"finishReason":"STOP"}]}"""

    @Test
    fun imagemUsaOModeloDeImagemPedeIMAGEEDevolveOsBytes() = runTest {
        enqueue(200, imageBody(data = "UE5H")) // "PNG" em base64

        val image = client().generateImage("Foto de omelete", aspectRatio = "16:9").getOrThrow()

        assertEquals("image/png", image.mimeType)
        assertEquals("PNG", image.bytes.decodeToString())
        val request = server.takeRequest()
        assertEquals("/v1beta/models/modelo-imagem:generateContent", request.url.encodedPath)
        assertEquals("chave-de-teste", request.headers[ApiKeyInterceptor.HEADER])
        val body = json.parseToJsonElement(request.body!!.utf8()).jsonObject
        val config = body.getValue("generationConfig").jsonObject
        assertEquals(listOf("IMAGE"), config.getValue("responseModalities").jsonArray.map { it.jsonPrimitive.content })
        assertEquals("16:9", config.getValue("imageConfig").jsonObject.getValue("aspectRatio").jsonPrimitive.content)
        assertTrue("Sem schema JSON no pedido de imagem", "responseJsonSchema" !in config)
        val parts = body.getValue("contents").jsonArray[0].jsonObject.getValue("parts").jsonArray
        assertEquals("Foto de omelete", parts.single().jsonObject.getValue("text").jsonPrimitive.content)
    }

    @Test
    fun imagemIgnoraTextoAntesDaImagem() = runTest {
        enqueue(
            200,
            """{"candidates":[{"content":{"parts":[{"text":"Aqui está"},{"inlineData":{"mimeType":"image/jpeg","data":"SlBH"}}]}}]}""",
        )
        val image = client().generateImage("p", "16:9").getOrThrow()
        assertEquals("image/jpeg", image.mimeType)
        assertEquals("JPG", image.bytes.decodeToString())
    }

    @Test
    fun respostaSemImagemViraRespostaInvalida() = runTest {
        enqueue(200, successBody("Não consigo gerar"))
        assertTrue(client().generateImage("p", "16:9").exceptionOrNull() is AiFailure.InvalidResponse)
    }

    @Test
    fun imagemSemCotaViraLimiteDeUso() = runTest {
        enqueue(429, """{"error":{"code":429,"status":"RESOURCE_EXHAUSTED"}}""")
        assertTrue(client().generateImage("p", "16:9").exceptionOrNull() is AiFailure.RateLimited)
    }

    @Test
    fun imagemBloqueadaViraBlocked() = runTest {
        enqueue(200, """{"candidates":[{"finishReason":"IMAGE_SAFETY"}]}""")
        assertTrue(client().generateImage("p", "16:9").exceptionOrNull() is AiFailure.Blocked)
    }

    @Test
    fun imagemSemChaveFalhaSemChamarOServidor() = runTest {
        assertTrue(client(apiKey = "").generateImage("p", "16:9").exceptionOrNull() is AiFailure.MissingApiKey)
        assertEquals(0, server.requestCount)
    }

    @Test
    fun toStringDaConfigNaoMostraAChave() {
        val config = GeminiConfig(apiKey = "segredo")
        assertTrue("segredo" !in config.toString())
    }
}
