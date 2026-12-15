package com.geladeirachef.feature.ingredients.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.geladeirachef.R
import com.geladeirachef.core.common.AiFailure
import com.geladeirachef.core.designsystem.theme.GeladeiraChefTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class IngredientsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun text(id: Int, vararg args: Any): String = context.getString(id, *args)

    private var retries = 0
    private var removed: String? = null
    private var suggested: List<String>? = null

    private fun show(state: IngredientsUiState) {
        composeRule.setContent {
            GeladeiraChefTheme {
                IngredientsScreen(
                    uiState = state,
                    onBackClick = {},
                    onRetryClick = { retries++ },
                    onNewIngredientChange = {},
                    onAddIngredientClick = {},
                    onRemoveIngredientClick = { removed = it },
                    onSuggestRecipesClick = { suggested = it },
                )
            }
        }
    }

    @Test
    fun carregandoMostraAMensagem() {
        show(IngredientsUiState.Loading)
        composeRule.onNodeWithText(text(R.string.ingredients_loading)).assertIsDisplayed()
    }

    @Test
    fun erroMostraAMensagemDaFalhaETentaDeNovo() {
        show(IngredientsUiState.Error(AiFailure.MissingApiKey()))

        composeRule.onNodeWithText(text(R.string.error_missing_api_key)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.action_retry)).performClick()

        assertEquals(1, retries)
    }

    @Test
    fun listaMostraContadorRemoverESugerir() {
        show(IngredientsUiState.Ready(listOf("Ovos", "Tomate")))

        composeRule.onNodeWithText("2 itens").assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.step_indicator, 2, 4)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(text(R.string.ingredients_remove, "Tomate")).performClick()
        assertEquals("Tomate", removed)

        composeRule.onNodeWithText(text(R.string.ingredients_suggest_recipes)).assertIsEnabled().performClick()
        assertEquals(listOf("Ovos", "Tomate"), suggested)
    }

    @Test
    fun ingredienteComEmojiMostraOEmojiESemEmojiMostraOIcone() {
        show(IngredientsUiState.Ready(listOf("Batata", "Arroz"), emojis = mapOf("Batata" to "🥔")))

        composeRule.onNodeWithTag(emojiTestTag("🥔")).assertIsDisplayed()
        composeRule.onAllNodes(hasTestTagPrefix("ingredient-emoji-")).assertCountEquals(1)
        composeRule.onNodeWithText("Arroz").assertIsDisplayed()
    }

    private fun hasTestTagPrefix(prefix: String) = SemanticsMatcher("testTag começa com $prefix") { node ->
        node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith(prefix) == true
    }

    @Test
    fun listaVaziaMostraAvisoEDesligaSugerir() {
        show(IngredientsUiState.Ready(emptyList()))

        composeRule.onNodeWithText(text(R.string.ingredients_empty)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.ingredients_count_zero)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.ingredients_suggest_recipes)).assertIsNotEnabled()
    }
}
