package com.geladeirachef.feature.recipes.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.platform.app.InstrumentationRegistry
import com.geladeirachef.R
import com.geladeirachef.core.common.AiFailure
import com.geladeirachef.core.designsystem.theme.GeladeiraChefTheme
import com.geladeirachef.feature.recipes.FAKE_RECIPES
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RecipeScreensTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun text(id: Int, vararg args: Any): String = context.getString(id, *args)

    private var retries = 0
    private var clicked: String? = null
    private var backs = 0

    private fun showRecipes(state: RecipesUiState) = composeRule.setContent {
        GeladeiraChefTheme {
            RecipesScreen(
                uiState = state, ingredientCount = 6,
                onBackClick = { backs++ }, onRetryClick = { retries++ }, onRecipeClick = { clicked = it },
            )
        }
    }

    private fun showDetail(state: RecipeDetailUiState) = composeRule.setContent {
        GeladeiraChefTheme { RecipeDetailScreen(uiState = state, onBackClick = { backs++ }) }
    }

    @Test
    fun receitasCarregando() {
        showRecipes(RecipesUiState.Loading)
        composeRule.onNodeWithText(text(R.string.recipes_loading)).assertIsDisplayed()
    }

    @Test
    fun receitasErroTentaDeNovo() {
        showRecipes(RecipesUiState.Error(AiFailure.ServiceUnavailable(503)))

        composeRule.onNodeWithText(text(R.string.error_service_unavailable)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.action_retry)).performClick()

        assertEquals(1, retries)
    }

    @Test
    fun receitasMostraCartoesEAbreODetalhe() {
        showRecipes(RecipesUiState.Ready(FAKE_RECIPES))

        composeRule.onNodeWithText("3 opções").assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.recipes_headline)).assertIsDisplayed()
        composeRule.onNodeWithText("Selecionadas a partir dos 6 ingredientes da sua geladeira.").assertIsDisplayed()
        composeRule.onNodeWithText("25 min").assertIsDisplayed()

        composeRule.onNodeWithText(FAKE_RECIPES[0].name).performClick()
        assertEquals("fake-1", clicked)
    }

    @Test
    fun detalheMostraTenhoFaltamEPassos() {
        val recipe = FAKE_RECIPES[0]
        showDetail(RecipeDetailUiState.Ready(recipe))

        composeRule.onNodeWithText(recipe.name).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.step_indicator, 4, 4)).assertIsDisplayed()
        composeRule.onNodeWithText("5 itens").assertIsDisplayed()
        val list = composeRule.onNode(hasScrollAction())
        list.performScrollToNode(hasText(text(R.string.recipe_missing)))
        composeRule.onNodeWithText(recipe.missingIngredients[0]).assertIsDisplayed()
        list.performScrollToNode(hasText(recipe.steps.last().title))
        composeRule.onNodeWithContentDescription(text(R.string.recipe_step_number, 4)).assertIsDisplayed()
    }

    @Test
    fun detalheSemIngredientesFaltandoAvisa() {
        showDetail(RecipeDetailUiState.Ready(FAKE_RECIPES[1]))
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(text(R.string.recipe_nothing_missing)))
        composeRule.onNodeWithText(text(R.string.recipe_nothing_missing)).assertIsDisplayed()
    }

    @Test
    fun detalheNaoEncontradoVolta() {
        showDetail(RecipeDetailUiState.NotFound)

        composeRule.onNodeWithText(text(R.string.recipe_not_found)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.action_back)).performClick()

        assertEquals(1, backs)
    }
}
