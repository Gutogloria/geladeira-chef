package com.geladeirachef.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.geladeirachef.feature.capture.navigation.CaptureDestination
import com.geladeirachef.feature.capture.navigation.captureScreen
import com.geladeirachef.feature.ingredients.navigation.ingredientsScreen
import com.geladeirachef.feature.ingredients.navigation.navigateToIngredients
import com.geladeirachef.feature.recipes.navigation.navigateToRecipeDetail
import com.geladeirachef.feature.recipes.navigation.navigateToRecipes
import com.geladeirachef.feature.recipes.navigation.recipeDetailScreen
import com.geladeirachef.feature.recipes.navigation.recipesScreen

/**
 * Grafo de navegação do app, uma rota por tela do Stitch:
 * 1. Tela inicial → 2. Ingredientes reconhecidos → 3. Receitas sugeridas → 4. Detalhe da receita.
 */
@Composable
fun GeladeiraChefNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = CaptureDestination,
        modifier = modifier,
    ) {
        captureScreen(onPhotoSelected = navController::navigateToIngredients)
        ingredientsScreen(
            onBackClick = { navController.popBackStack() },
            onSuggestRecipes = navController::navigateToRecipes,
        )
        recipesScreen(
            onBackClick = { navController.popBackStack() },
            onRecipeClick = navController::navigateToRecipeDetail,
        )
        recipeDetailScreen(onBackClick = { navController.popBackStack() })
    }
}
