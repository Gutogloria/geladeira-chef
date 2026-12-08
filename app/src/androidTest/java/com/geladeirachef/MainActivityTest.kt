package com.geladeirachef

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class MainActivityTest {

    // O Hilt precisa montar o grafo antes de a Activity ser criada pela regra do Compose.
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun text(@StringRes id: Int): String = composeRule.activity.getString(id)

    private fun pressSystemBack() {
        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()
    }

    @Test
    fun mostraONomeDoApp() {
        composeRule.onNodeWithText(text(R.string.app_name)).assertIsDisplayed()
    }

    @Test
    fun voltarDoSistemaRefazOCaminhoAteATelaInicial() {
        composeRule.onNodeWithText(text(R.string.capture_placeholder_next)).performClick()
        composeRule.onNodeWithText(text(R.string.ingredients_placeholder_next)).performClick()
        composeRule.onNodeWithText(text(R.string.recipes_placeholder_next)).performClick()
        composeRule.onNodeWithText(text(R.string.recipe_detail_title)).assertIsDisplayed()

        pressSystemBack()
        composeRule.onNodeWithText(text(R.string.recipes_title)).assertIsDisplayed()

        pressSystemBack()
        composeRule.onNodeWithText(text(R.string.ingredients_title)).assertIsDisplayed()

        pressSystemBack()
        composeRule.onNodeWithText(text(R.string.capture_title)).assertIsDisplayed()
    }
}
