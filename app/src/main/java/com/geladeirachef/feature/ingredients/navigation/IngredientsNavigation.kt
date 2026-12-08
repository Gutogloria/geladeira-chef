package com.geladeirachef.feature.ingredients.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.geladeirachef.feature.ingredients.ui.IngredientsScreen
import kotlinx.serialization.Serializable

/** Rota da tela 2 do Stitch ("Ingredientes reconhecidos"). */
@Serializable
data object IngredientsDestination

fun NavController.navigateToIngredients() {
    navigate(IngredientsDestination)
}

fun NavGraphBuilder.ingredientsScreen(onSuggestRecipes: () -> Unit) {
    composable<IngredientsDestination> {
        IngredientsScreen(onSuggestRecipesClick = onSuggestRecipes)
    }
}
