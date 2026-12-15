package com.geladeirachef.navigation

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.navigation.toRoute
import com.geladeirachef.HiltTestActivity
import com.geladeirachef.R
import com.geladeirachef.core.designsystem.theme.GeladeiraChefTheme
import com.geladeirachef.feature.capture.navigation.CaptureDestination
import androidx.compose.ui.test.onNodeWithTag
import com.geladeirachef.feature.ingredients.FAKE_EMOJIS
import com.geladeirachef.feature.ingredients.FAKE_INGREDIENTS
import com.geladeirachef.feature.ingredients.ui.emojiTestTag
import com.geladeirachef.feature.ingredients.navigation.IngredientsDestination
import com.geladeirachef.feature.recipes.FAKE_RECIPES
import com.geladeirachef.feature.recipes.navigation.RecipeDetailDestination
import com.geladeirachef.feature.recipes.navigation.RecipesDestination
import com.geladeirachef.testing.saveScreenshot
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Fluxo das 4 telas com o reconhecimento e as receitas falsos (FakeIngredientsModule e FakeRecipesModule). */
@HiltAndroidTest
class GeladeiraChefNavHostTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    private lateinit var navController: TestNavHostController

    private fun text(id: Int, vararg args: Any): String = composeRule.activity.getString(id, *args)

    private inline fun <reified T : Any> assertCurrentRoute() {
        val destination = navController.currentBackStackEntry?.destination
        assertTrue("Destino atual: ${destination?.route}", destination?.hasRoute<T>() == true)
    }

    /** Simula a foto escolhida na tela 1 (câmera e galeria são apps externos). */
    private fun selectPhoto() {
        composeRule.runOnUiThread { navController.navigate(IngredientsDestination(PHOTO_URI)) }
        composeRule.waitForIdle()
    }

    private fun pressBack(contentDescription: Int) {
        composeRule.onNodeWithContentDescription(text(contentDescription)).performClick()
        composeRule.waitForIdle()
    }

    @Before
    fun setUp() {
        hiltRule.inject()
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
        composeRule.onNodeWithText(text(R.string.capture_take_photo)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.capture_pick_gallery)).assertIsDisplayed()
    }

    @Test
    fun fotoEscolhidaMostraOsIngredientesReconhecidos() {
        selectPhoto()

        assertCurrentRoute<IngredientsDestination>()
        assertEquals(PHOTO_URI, navController.currentBackStackEntry?.toRoute<IngredientsDestination>()?.photoUri)
        FAKE_INGREDIENTS.forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
        FAKE_EMOJIS.values.forEach { composeRule.onNodeWithTag(emojiTestTag(it)).assertIsDisplayed() }
    }

    @Test
    fun fluxoCompletoDaFotoAoDetalheDaReceita() {
        selectPhoto()
        composeRule.saveScreenshot("tela2")
        composeRule.onNodeWithContentDescription(text(R.string.ingredients_remove, "Tomate")).performClick()

        composeRule.onNodeWithText(text(R.string.ingredients_suggest_recipes)).performClick()
        composeRule.waitForIdle()

        assertCurrentRoute<RecipesDestination>()
        assertEquals(listOf("Ovos", "Queijo"), navController.currentBackStackEntry?.toRoute<RecipesDestination>()?.ingredients)
        composeRule.onNodeWithText("3 opções").assertIsDisplayed()
        composeRule.saveScreenshot("tela3")

        val recipe = FAKE_RECIPES.first()
        composeRule.onNodeWithText(recipe.name).performClick()
        composeRule.waitForIdle()

        assertCurrentRoute<RecipeDetailDestination>()
        assertEquals(recipe.id, navController.currentBackStackEntry?.toRoute<RecipeDetailDestination>()?.recipeId)
        composeRule.onNodeWithText(text(R.string.recipe_have)).assertIsDisplayed()
        composeRule.saveScreenshot("tela4")
    }

    @Test
    fun voltarPelasBarrasRefazOCaminhoAteATelaInicial() {
        selectPhoto()
        composeRule.onNodeWithText(text(R.string.ingredients_suggest_recipes)).performClick()
        composeRule.onNodeWithText(FAKE_RECIPES.first().name).performClick()
        composeRule.waitForIdle()

        pressBack(R.string.cd_back_to_recipes)
        assertCurrentRoute<RecipesDestination>()

        pressBack(R.string.cd_back_to_ingredients)
        assertCurrentRoute<IngredientsDestination>()

        pressBack(R.string.cd_back_to_capture)
        assertCurrentRoute<CaptureDestination>()
    }

    @Test
    fun voltarDaTela3MantemAListaEditada() {
        selectPhoto()
        composeRule.onNodeWithContentDescription(text(R.string.ingredients_remove, "Ovos")).performClick()
        composeRule.onNodeWithText(text(R.string.ingredients_suggest_recipes)).performClick()

        pressBack(R.string.cd_back_to_ingredients)

        assertCurrentRoute<IngredientsDestination>()
        composeRule.onNodeWithText("Ovos").assertDoesNotExist()
        composeRule.onNodeWithText("Tomate").assertIsDisplayed()
    }

    private companion object {
        const val PHOTO_URI = "content://com.geladeirachef.fileprovider/fotos/teste.jpg"
    }
}
