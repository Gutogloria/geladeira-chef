package com.geladeirachef.feature.ingredients.ui

import androidx.lifecycle.SavedStateHandle
import com.geladeirachef.core.common.AiFailure
import com.geladeirachef.feature.ingredients.domain.Ingredient
import com.geladeirachef.feature.ingredients.domain.IngredientRepository
import com.geladeirachef.feature.ingredients.domain.RecognizeIngredientsUseCase
import com.geladeirachef.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class IngredientsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeRepository(var result: Result<List<Ingredient>>) : IngredientRepository {
        var calls = 0
        override suspend fun recognizeIngredients(photoUri: String): Result<List<Ingredient>> {
            calls++
            return result
        }
    }

    private fun names(vararg names: String) = Result.success(names.map { Ingredient(it) })

    private val repository = FakeRepository(Result.success(listOf(Ingredient("Ovos", "🥚"), Ingredient("Tomate"))))
    private val savedStateHandle = SavedStateHandle()

    private fun viewModel() = IngredientsViewModel(
        photoUri = "content://foto",
        savedStateHandle = savedStateHandle,
        recognizeIngredients = RecognizeIngredientsUseCase(repository),
    )

    private val IngredientsViewModel.ready: IngredientsUiState.Ready
        get() = uiState.value as IngredientsUiState.Ready

    @Test
    fun analisaAFotoAoAbrir() {
        val viewModel = viewModel()

        assertEquals(listOf("Ovos", "Tomate"), viewModel.ready.ingredients)
        assertTrue(viewModel.ready.canSuggestRecipes)
        assertEquals(1, repository.calls)
    }

    @Test
    fun erroETentarDeNovo() {
        repository.result = Result.failure(AiFailure.NoInternet())
        val viewModel = viewModel()
        val error = viewModel.uiState.value as IngredientsUiState.Error
        assertTrue(error.failure is AiFailure.NoInternet)

        repository.result = names("Leite")
        viewModel.onRetryClick()

        assertEquals(listOf("Leite"), viewModel.ready.ingredients)
        assertEquals(2, repository.calls)
    }

    @Test
    fun adicionaIngredienteArrumadoELimpaOCampo() {
        val viewModel = viewModel()

        viewModel.onNewIngredientChange("  queijo ")
        viewModel.onAddIngredientClick()

        assertEquals(listOf("Ovos", "Tomate", "Queijo"), viewModel.ready.ingredients)
        assertEquals("", viewModel.ready.newIngredient)
    }

    @Test
    fun naoAdicionaRepetidoNemVazio() {
        val viewModel = viewModel()

        viewModel.onNewIngredientChange("OVOS")
        viewModel.onAddIngredientClick()
        viewModel.onNewIngredientChange("   ")
        viewModel.onAddIngredientClick()

        assertEquals(listOf("Ovos", "Tomate"), viewModel.ready.ingredients)
    }

    @Test
    fun removerAteEsvaziarDesligaSugerirReceitas() {
        val viewModel = viewModel()

        viewModel.onRemoveIngredientClick("Ovos")
        viewModel.onRemoveIngredientClick("Tomate")

        assertEquals(emptyList<String>(), viewModel.ready.ingredients)
        assertFalse(viewModel.ready.canSuggestRecipes)
    }

    @Test
    fun listaVaziaDoGeminiAindaPermiteAdicionar() {
        repository.result = Result.success(emptyList())
        val viewModel = viewModel()

        viewModel.onNewIngredientChange("Arroz")
        viewModel.onAddIngredientClick()

        assertEquals(listOf("Arroz"), viewModel.ready.ingredients)
    }

    @Test
    fun listaEditadaSobreviveARecriacaoSemChamarOGeminiDeNovo() {
        viewModel().onRemoveIngredientClick("Tomate")

        val recreated = viewModel()

        assertEquals(listOf("Ovos"), recreated.ready.ingredients)
        assertEquals(mapOf("Ovos" to "🥚"), recreated.ready.emojis)
        assertEquals(1, repository.calls)
    }

    @Test
    fun emojisDoGeminiFicamNoEstadoEOsAdicionadosAMaoUsamOIcone() {
        val viewModel = viewModel()
        assertEquals(mapOf("Ovos" to "🥚"), viewModel.ready.emojis)

        viewModel.onNewIngredientChange("Arroz")
        viewModel.onAddIngredientClick()
        viewModel.onRemoveIngredientClick("Ovos")

        assertEquals(listOf("Tomate", "Arroz"), viewModel.ready.ingredients)
        assertEquals(emptyMap<String, String>(), viewModel.ready.emojis)
    }
}
