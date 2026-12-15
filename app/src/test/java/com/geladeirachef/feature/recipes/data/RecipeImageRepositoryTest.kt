package com.geladeirachef.feature.recipes.data

import com.geladeirachef.core.network.gemini.GeminiApi
import com.geladeirachef.core.network.gemini.GeminiBlob
import com.geladeirachef.core.network.gemini.GeminiCandidate
import com.geladeirachef.core.network.gemini.GeminiClient
import com.geladeirachef.core.network.gemini.GeminiConfig
import com.geladeirachef.core.network.gemini.GeminiContent
import com.geladeirachef.core.network.gemini.GeminiPart
import com.geladeirachef.core.network.gemini.GenerateContentRequest
import com.geladeirachef.core.network.gemini.GenerateContentResponse
import com.geladeirachef.feature.recipes.domain.Recipe
import com.geladeirachef.feature.recipes.domain.RecipeStep
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import retrofit2.HttpException
import retrofit2.Response
import java.io.File
import java.util.Base64

class RecipeImageRepositoryTest {

    @get:Rule
    val temp = TemporaryFolder()

    private val pngBytes = byteArrayOf(0x89.toByte(), 'P'.code.toByte(), 'N'.code.toByte(), 'G'.code.toByte())

    /** Modelo de imagem falso: conta os pedidos; pode segurar a resposta ([gate]) ou falhar com HTTP [failWith]. */
    private inner class ImageGeminiApi(var failWith: Int? = null) : GeminiApi {
        val requests = mutableListOf<Pair<String, GenerateContentRequest>>()
        var gate: CompletableDeferred<Unit>? = null

        override suspend fun generateContent(model: String, request: GenerateContentRequest): GenerateContentResponse {
            requests += model to request
            gate?.await()
            failWith?.let { throw HttpException(Response.error<Any>(it, "{}".toResponseBody())) }
            val blob = GeminiBlob("image/png", Base64.getEncoder().encodeToString(pngBytes))
            return GenerateContentResponse(listOf(GeminiCandidate(GeminiContent(listOf(GeminiPart(inlineData = blob))), "STOP")))
        }
    }

    private fun recipe(id: String, description: String = "Ovos batidos dourados, dobrados ao meio") = Recipe(
        id = id, name = "Omelete de queijo", prepTimeMinutes = 10, difficulty = "Fácil", servings = 1,
        usedIngredients = listOf("2 ovos"), missingIngredients = emptyList(),
        steps = listOf(RecipeStep("Bata", "Bata os ovos")), description = description,
    )

    private fun repository(api: GeminiApi, dir: File = temp.root) = RecipeImageRepositoryImpl(
        RecipeImageRemoteDataSource(GeminiClient(api, GeminiConfig(apiKey = "chave-de-teste"), Dispatchers.Unconfined)),
        dir,
        Dispatchers.Unconfined,
    )

    @Test
    fun geraAFotoComOModeloDeImagemEGuardaNoArquivo() = runTest {
        val api = ImageGeminiApi()

        val path = repository(api).getImage(recipe("abc-1"))

        assertNotNull(path)
        assertArrayEquals(pngBytes, File(path!!).readBytes())
        val (model, request) = api.requests.single()
        assertEquals(GeminiConfig.DEFAULT_IMAGE_MODEL, model)
        assertEquals(listOf("IMAGE"), request.generationConfig?.responseModalities)
        assertEquals("16:9", request.generationConfig?.imageConfig?.aspectRatio)
        val prompt = request.contents.single().parts.single().text.orEmpty()
        assertTrue("O prompt leva o nome: $prompt", "Omelete de queijo" in prompt)
        assertTrue("O prompt leva a descrição: $prompt", "Ovos batidos dourados" in prompt)
    }

    @Test
    fun cartaoEDetalheAoMesmoTempoGeramUmaVezSo() = runTest {
        val api = ImageGeminiApi().apply { gate = CompletableDeferred() }
        val repository = repository(api)

        val card = async { repository.getImage(recipe("abc-1")) }
        val detail = async { repository.getImage(recipe("abc-1")) }
        runCurrent() // os dois pedidos começam; a geração fica presa no gate
        assertEquals(1, api.requests.size)
        api.gate!!.complete(Unit)

        assertEquals(card.await(), detail.await())
        assertEquals(1, api.requests.size)
    }

    @Test
    fun cadaReceitaTemSuaFotoEPedidosRepetidosReusamOArquivo() = runTest {
        val api = ImageGeminiApi()
        val repository = repository(api)

        val first = repository.getImage(recipe("abc-1"))
        val second = repository.getImage(recipe("abc-2"))
        val again = repository.getImage(recipe("abc-1"))

        assertTrue(first != second)
        assertEquals(first, again)
        assertEquals(2, api.requests.size)
    }

    @Test
    fun arquivoGuardadoServeDepoisDaMorteDoProcesso() = runTest {
        val api = ImageGeminiApi()
        val path = repository(api).getImage(recipe("abc-1"))

        // Repositório novo (memória vazia), mesma pasta.
        val restored = repository(api).getImage(recipe("abc-1"))

        assertEquals(path, restored)
        assertEquals(1, api.requests.size)
    }

    @Test
    fun falhaDevolveNuloENaoTentaDeNovo() = runTest {
        val api = ImageGeminiApi(failWith = 429)
        val repository = repository(api)

        assertNull(repository.getImage(recipe("abc-1")))
        assertNull(repository.getImage(recipe("abc-1")))

        assertEquals(1, api.requests.size)
        assertEquals(0, temp.root.listFiles()!!.size)
    }

    @Test
    fun arquivoAntigoComOMesmoIdNaoEhReaproveitado() = runTest {
        // Como a imagem de teste posta à mão no cache, com o nome que só leva o id.
        File(temp.root, "abc-1.img").writeBytes(byteArrayOf(1, 2, 3))
        val api = ImageGeminiApi()

        val path = repository(api).getImage(recipe("abc-1"))

        assertTrue(path != File(temp.root, "abc-1.img").absolutePath)
        assertArrayEquals(pngBytes, File(path!!).readBytes())
        assertEquals(1, api.requests.size)
    }

    @Test
    fun receitaNovaComOMesmoIdGeraOutraFoto() = runTest {
        val api = ImageGeminiApi()
        val repository = repository(api)

        val old = repository.getImage(recipe("abc-1", description = "Omelete antiga"))
        val new = repository.getImage(recipe("abc-1", description = "Omelete nova"))

        assertTrue(old != new)
        assertEquals(2, api.requests.size)
    }

    @Test
    fun clearApagaAsFotosEEsqueceAsGeracoes() = runTest {
        val api = ImageGeminiApi()
        val repository = repository(api)
        repository.getImage(recipe("abc-1"))
        // Uma falha guardada também é esquecida.
        api.failWith = 429
        assertNull(repository.getImage(recipe("abc-2")))
        api.failWith = null

        repository.clear()

        assertEquals(0, temp.root.listFiles()!!.size)
        assertNotNull(repository.getImage(recipe("abc-2")))
        assertNotNull(repository.getImage(recipe("abc-1")))
        assertEquals("Depois de limpar, gera de novo", 4, api.requests.size)
    }

    @Test
    fun arquivoQueSumiuEhGeradoDeNovo() = runTest {
        val api = ImageGeminiApi()
        val repository = repository(api)
        val path = repository.getImage(recipe("abc-1"))!!

        File(path).delete() // o sistema limpou o cache com o app aberto

        val again = repository.getImage(recipe("abc-1"))
        assertTrue(File(again!!).isFile)
        assertEquals(2, api.requests.size)
    }

    @Test
    fun promptSemDescricaoAindaFunciona() {
        val prompt = RecipeImageRemoteDataSource.prompt(recipe("x", description = ""))
        assertTrue("Omelete de queijo" in prompt)
        assertTrue("Sem texto" in prompt)
    }
}
