package com.geladeirachef.navigation

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.navigation.toRoute
import androidx.test.platform.app.InstrumentationRegistry
import com.geladeirachef.R
import com.geladeirachef.core.designsystem.theme.GeladeiraChefTheme
import com.geladeirachef.feature.capture.navigation.CaptureDestination
import com.geladeirachef.feature.ingredients.navigation.IngredientsDestination
import com.geladeirachef.feature.recipes.navigation.RecipeDetailDestination
import com.geladeirachef.feature.recipes.navigation.RecipesDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class GeladeiraChefNavHostTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var navController: TestNavHostController

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun text(id: Int, vararg args: Any): String = context.getString(id, *args)

    private inline fun <reified T : Any> assertCurrentRoute() {
        val destination = navController.currentBackStackEntry?.destination
        assertTrue(
            "Destino atual: ${destination?.route}",
            destination?.hasRoute<T>() == true,
        )
    }

    @Before
    fun setUp() {
        composeRule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            GeladeiraChefTheme {
                GeladeiraChefNavHost(navController = navController)
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun comecaNaTelaInicial() {
        assertCurrentRoute<CaptureDestination>()
        composeRule.onNodeWithText(text(R.string.capture_title)).assertIsDisplayed()
    }

    @Test
    fun avancaDaTela1AteATela4ComOIdDaReceita() {
        composeRule.onNodeWithText(text(R.string.capture_placeholder_next)).performClick()
        assertCurrentRoute<IngredientsDestination>()

        composeRule.onNodeWithText(text(R.string.ingredients_placeholder_next)).performClick()
        assertCurrentRoute<RecipesDestination>()

        composeRule.onNodeWithText(text(R.string.recipes_placeholder_next)).performClick()
        assertCurrentRoute<RecipeDetailDestination>()

        val detail = navController.currentBackStackEntry?.toRoute<RecipeDetailDestination>()
        assertEquals("exemplo", detail?.recipeId)
        composeRule.onNodeWithText(text(R.string.recipe_detail_placeholder_id, "exemplo"))
            .assertIsDisplayed()
    }

    @Test
    fun voltarDesempilhaUmaTelaPorVez() {
        composeRule.onNodeWithText(text(R.string.capture_placeholder_next)).performClick()
        composeRule.onNodeWithText(text(R.string.ingredients_placeholder_next)).performClick()
        composeRule.onNodeWithText(text(R.string.recipes_placeholder_next)).performClick()

        composeRule.runOnUiThread { navController.popBackStack() }
        composeRule.waitForIdle()
        assertCurrentRoute<RecipesDestination>()

        composeRule.runOnUiThread { navController.popBackStack() }
        composeRule.waitForIdle()
        assertCurrentRoute<IngredientsDestination>()

        composeRule.runOnUiThread { navController.popBackStack() }
        composeRule.waitForIdle()
        assertCurrentRoute<CaptureDestination>()
        composeRule.onNodeWithText(text(R.string.capture_title)).assertIsDisplayed()
    }
}
