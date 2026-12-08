package com.geladeirachef.feature.ingredients.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.geladeirachef.feature.ingredients.ui.IngredientsRoute
import kotlinx.serialization.Serializable

/** Rota da tela 2 do Stitch ("Ingredientes reconhecidos"). Leva a URI da foto a analisar. */
@Serializable
data class IngredientsDestination(val photoUri: String)

fun NavController.navigateToIngredients(photoUri: String) {
    navigate(IngredientsDestination(photoUri))
}

fun NavGraphBuilder.ingredientsScreen(
    onBackClick: () -> Unit,
    onSuggestRecipes: (ingredients: List<String>) -> Unit,
) {
    composable<IngredientsDestination> { backStackEntry ->
        val destination = backStackEntry.toRoute<IngredientsDestination>()
        IngredientsRoute(
            photoUri = destination.photoUri,
            onBackClick = onBackClick,
            onSuggestRecipes = onSuggestRecipes,
        )
    }
}
