package com.geladeirachef.feature.recipes.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.geladeirachef.feature.recipes.ui.RecipeDetailRoute
import com.geladeirachef.feature.recipes.ui.RecipesRoute
import kotlinx.serialization.Serializable

/** Rota da tela 3 do Stitch ("Receitas sugeridas"). Leva a lista de ingredientes confirmada na tela 2. */
@Serializable
data class RecipesDestination(val ingredients: List<String>)

/** Rota da tela 4 do Stitch ("Detalhe da receita"). Só o id viaja; a receita vem do repositório. */
@Serializable
data class RecipeDetailDestination(val recipeId: String)

fun NavController.navigateToRecipes(ingredients: List<String>) {
    navigate(RecipesDestination(ingredients))
}

fun NavController.navigateToRecipeDetail(recipeId: String) {
    navigate(RecipeDetailDestination(recipeId))
}

fun NavGraphBuilder.recipesScreen(
    onBackClick: () -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
) {
    composable<RecipesDestination> { backStackEntry ->
        val destination = backStackEntry.toRoute<RecipesDestination>()
        RecipesRoute(
            ingredients = destination.ingredients,
            onBackClick = onBackClick,
            onRecipeClick = onRecipeClick,
        )
    }
}

fun NavGraphBuilder.recipeDetailScreen(onBackClick: () -> Unit) {
    composable<RecipeDetailDestination> { backStackEntry ->
        val destination = backStackEntry.toRoute<RecipeDetailDestination>()
        RecipeDetailRoute(recipeId = destination.recipeId, onBackClick = onBackClick)
    }
}
