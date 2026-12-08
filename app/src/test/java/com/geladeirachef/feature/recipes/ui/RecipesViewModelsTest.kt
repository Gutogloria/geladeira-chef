package com.geladeirachef.feature.recipes.ui

import com.geladeirachef.core.common.AiFailure
import com.geladeirachef.feature.recipes.domain.GetRecipeUseCase
import com.geladeirachef.feature.recipes.domain.Recipe
import com.geladeirachef.feature.recipes.domain.RecipeRepository
import com.geladeirachef.feature.recipes.domain.RecipeStep
import com.geladeirachef.feature.recipes.domain.SuggestRecipesUseCase
import com.geladeirachef.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RecipesViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun recipe(id: String) = Recipe(
        id = id, name = "Receita $id", prepTimeMinutes = 10, difficulty = "Fácil", servings = 2,
        usedIngredients = listOf("Ovos"), missingIngredients = emptyList(),
        steps = listOf(RecipeStep("Faça", "Faça agora")),
    )

    private inner class FakeRepository : RecipeRepository {
        var result: Result<List<Recipe>> = Result.success((1..4).map { recipe("r$it") })
        var calls = 0
        var lastIngredients: List<String>? = null

        override suspend fun suggestRecipes(ingredients: List<String>): Result<List<Recipe>> {
            calls++
            lastIngredients = ingredients
            return result
        }

        override suspend fun getRecipe(id: String): Recipe? = result.getOrNull()?.firstOrNull { it.id == id }
    }

    private val repository = FakeRepository()

    private fun recipesViewModel(ingredients: List<String> = listOf("Ovos", "Tomate")) =
        RecipesViewModel(ingredients, SuggestRecipesUseCase(repository))

    @Test
    fun mostraNoMaximo3ReceitasParaALista() {
        val viewModel = recipesViewModel()

        val state = viewModel.uiState.value as RecipesUiState.Ready
        assertEquals(listOf("r1", "r2", "r3"), state.recipes.map { it.id })
        assertEquals(listOf("Ovos", "Tomate"), repository.lastIngredients)
    }

    @Test
    fun erroETentarDeNovo() {
        repository.result = Result.failure(AiFailure.RateLimited())
        val viewModel = recipesViewModel()
        assertTrue((viewModel.uiState.value as RecipesUiState.Error).failure is AiFailure.RateLimited)

        repository.result = Result.success(listOf(recipe("r9")))
        viewModel.onRetryClick()

        assertEquals(listOf("r9"), (viewModel.uiState.value as RecipesUiState.Ready).recipes.map { it.id })
        assertEquals(2, repository.calls)
    }

    @Test
    fun respostaSemReceitasViraErro() {
        repository.result = Result.success(emptyList())
        val state = recipesViewModel().uiState.value as RecipesUiState.Error
        assertTrue(state.failure is AiFailure.InvalidResponse)
    }

    @Test
    fun listaVaziaNaoChamaAIa() {
        val state = recipesViewModel(ingredients = emptyList()).uiState.value
        assertTrue(state is RecipesUiState.Error)
        assertEquals(0, repository.calls)
    }

    @Test
    fun detalheMostraAReceitaGuardada() {
        val viewModel = RecipeDetailViewModel("r2", GetRecipeUseCase(repository))
        assertEquals("Receita r2", (viewModel.uiState.value as RecipeDetailUiState.Ready).recipe.name)
    }

    @Test
    fun detalheDeReceitaQueNaoExisteMaisMostraAviso() {
        val viewModel = RecipeDetailViewModel("sumiu", GetRecipeUseCase(repository))
        assertEquals(RecipeDetailUiState.NotFound, viewModel.uiState.value)
    }
}
