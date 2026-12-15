package com.geladeirachef.feature.recipes.data

import com.geladeirachef.core.common.AiFailure
import com.geladeirachef.core.network.di.NetworkModule
import com.geladeirachef.feature.recipes.domain.Recipe
import com.geladeirachef.feature.recipes.domain.RecipeImageRepository
import com.geladeirachef.testing.FakeGeminiApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class RecipeDataTest {

    @get:Rule
    val temp = TemporaryFolder()

    private val json = NetworkModule.provideJson()

    private fun recipeJson(name: String, steps: Int = 2) = """
        {"nome":"$name","descricao":" Prato dourado e cremoso. ","tempoMinutos":20,"dificuldade":"Fácil","porcoes":2,
         "ingredientesQueTenho":["2 ovos"," "],"ingredientesQueFaltam":[" alho"],
         "passos":[${(1..steps).joinToString(",") { """{"titulo":"Passo $it","descricao":"Faça $it"}""" }}]}
    """.trimIndent()

    private fun response(vararg recipes: String) = """{"receitas":[${recipes.joinToString(",")}]}"""

    private fun remote(api: FakeGeminiApi) = RecipeRemoteDataSource(api.client(), json)

    private fun local(file: File = File(temp.root, "receitas.json")) = RecipeLocalDataSource(file, json, Dispatchers.Unconfined)

    /** Conta quantas vezes as fotos foram limpas. */
    private class FakeImages : RecipeImageRepository {
        var clears = 0
        override suspend fun getImage(recipe: Recipe): String? = null
        override suspend fun clear() {
            clears++
        }
    }

    private val images = FakeImages()

    private fun repository(api: FakeGeminiApi, file: File = File(temp.root, "receitas.json")) =
        RecipeRepositoryImpl(remote(api), local(file), images)

    @Test
    fun remotoConverteAsReceitasComIdsELimpaListas() = runTest {
        val api = FakeGeminiApi(response(recipeJson("Omelete"), recipeJson("Sopa"), recipeJson("Torta")))

        val recipes = remote(api).suggestRecipes(listOf("Ovos", "Batata"), idPrefix = "abc").getOrThrow()

        assertEquals(listOf("abc-1", "abc-2", "abc-3"), recipes.map { it.id })
        assertEquals(listOf("2 ovos"), recipes[0].usedIngredients)
        assertEquals(listOf("Alho"), recipes[0].missingIngredients)
        assertEquals("Passo 1", recipes[0].steps[0].title)
        assertEquals("Prato dourado e cremoso.", recipes[0].description)
        val prompt = api.requests.single().contents[0].parts.single().text.orEmpty()
        assertTrue("O prompt leva a lista: $prompt", "Ovos, Batata" in prompt)
        assertEquals(RecipeRemoteDataSource.SCHEMA, api.requests.single().generationConfig?.responseJsonSchema)
    }

    @Test
    fun remotoDescartaReceitasSemNomeOuSemPassosELimitaA3() = runTest {
        val api = FakeGeminiApi(
            response(recipeJson(""), recipeJson("Sem passos", steps = 0), recipeJson("A"), recipeJson("B"), recipeJson("C"), recipeJson("D")),
        )

        val recipes = remote(api).suggestRecipes(listOf("Ovos"), "x").getOrThrow()

        assertEquals(listOf("A", "B", "C"), recipes.map { it.name })
    }

    @Test
    fun remotoSemReceitaValidaViraRespostaInvalida() = runTest {
        val result = remote(FakeGeminiApi(response(recipeJson("")))).suggestRecipes(listOf("Ovos"), "x")
        assertTrue(result.exceptionOrNull() is AiFailure.InvalidResponse)
    }

    @Test
    fun repositorioReusaAsReceitasParaAMesmaLista() = runTest {
        val api = FakeGeminiApi(response(recipeJson("Omelete")))
        val repository = repository(api)

        val first = repository.suggestRecipes(listOf("Ovos", "Batata")).getOrThrow()
        val again = repository.suggestRecipes(listOf("batata", "ovos")).getOrThrow()

        assertEquals(first, again)
        assertEquals(1, api.requests.size)

        repository.suggestRecipes(listOf("Ovos"))
        assertEquals("Lista diferente pede de novo", 2, api.requests.size)
    }

    @Test
    fun receitasNovasLimpamAsFotosEReceitasReaproveitadasNao() = runTest {
        val api = FakeGeminiApi(response(recipeJson("Omelete")))
        val repository = repository(api)

        repository.suggestRecipes(listOf("Ovos")).getOrThrow()
        assertEquals("Receitas novas apagam as fotos anteriores", 1, images.clears)

        repository.suggestRecipes(listOf("ovos")).getOrThrow()
        assertEquals("Mesmas receitas guardadas mantêm as fotos", 1, images.clears)

        repository.suggestRecipes(listOf("Batata")).getOrThrow()
        repository.suggestRecipes(listOf("Ovos")).getOrThrow() // volta à 1ª lista: mesmos ids, receitas novas
        assertEquals(3, images.clears)
    }

    @Test
    fun falhaAoSugerirNaoApagaAsFotos() = runTest {
        val repository = repository(FakeGeminiApi("não é json"))
        repository.suggestRecipes(listOf("Ovos"))
        assertEquals(0, images.clears)
    }

    @Test
    fun receitasSobrevivemAMorteDoProcessoPeloArquivo() = runTest {
        val file = File(temp.root, "receitas.json")
        val api = FakeGeminiApi(response(recipeJson("Omelete")))
        val id = repository(api, file).suggestRecipes(listOf("Ovos")).getOrThrow().single().id

        // Novo repositório (memória vazia), mesmo arquivo: como depois de o sistema matar o processo.
        val restored = repository(api, file)

        assertEquals("Omelete", restored.getRecipe(id)?.name)
        assertNull(restored.getRecipe("nao-existe"))
        assertNotNull(restored.suggestRecipes(listOf("Ovos")).getOrNull())
        assertEquals(1, api.requests.size)
    }

    @Test
    fun receitasGuardadasAntesDaDescricaoContinuamAbrindo() = runTest {
        val file = File(temp.root, "receitas.json").apply {
            writeText(
                """{"ingredientsKey":"ovos","recipes":[{"id":"a-1","name":"Omelete","prepTimeMinutes":10,
                "difficulty":"Fácil","servings":1,"usedIngredients":["2 ovos"],"missingIngredients":[],
                "steps":[{"title":"Bata","description":"Bata os ovos"}]}]}""",
            )
        }
        val recipe = local(file).load()!!.recipes.single()
        assertEquals("Omelete", recipe.name)
        assertEquals("", recipe.description)
    }

    @Test
    fun arquivoCorrompidoEhIgnorado() = runTest {
        val file = File(temp.root, "receitas.json").apply { writeText("{quebrado") }
        assertNull(local(file).load())
    }
}
