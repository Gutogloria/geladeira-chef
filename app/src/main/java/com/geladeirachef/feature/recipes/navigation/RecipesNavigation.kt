package com.geladeirachef.feature.recipes.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.geladeirachef.feature.recipes.ui.RecipeDetailScreen
import com.geladeirachef.feature.recipes.ui.RecipesScreen
import kotlinx.serialization.Serializable

/** Rota da tela 3 do Stitch ("Receitas sugeridas"). Leva a lista de ingredientes confirmada na tela 2. */
@Serializable
data class RecipesDestination(val ingredients: List<String>)

/** Rota da tela 4 do Stitch ("Detalhe da receita"). Só o id viaja na navegação. */
@Serializable
data class RecipeDetailDestination(val recipeId: String)

fun NavController.navigateToRecipes(ingredients: List<String>) {
    navigate(RecipesDestination(ingredients))
}

fun NavController.navigateToRecipeDetail(recipeId: String) {
    navigate(RecipeDetailDestination(recipeId))
}

fun NavGraphBuilder.recipesScreen(onRecipeClick: (recipeId: String) -> Unit) {
    composable<RecipesDestination> {
        RecipesScreen(onRecipeClick = onRecipeClick)
    }
}

fun NavGraphBuilder.recipeDetailScreen() {
    composable<RecipeDetailDestination> { backStackEntry ->
        val destination = backStackEntry.toRoute<RecipeDetailDestination>()
        RecipeDetailScreen(recipeId = destination.recipeId)
    }
}
