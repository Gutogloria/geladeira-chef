package com.geladeirachef.feature.recipes.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Liga a tela 3 ao [RecipesViewModel] criado para a lista [ingredients]. */
@Composable
fun RecipesRoute(
    ingredients: List<String>,
    onBackClick: () -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecipesViewModel = hiltViewModel<RecipesViewModel, RecipesViewModel.Factory>(
        creationCallback = { factory -> factory.create(ingredients) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RecipesScreen(
        uiState = uiState,
        ingredientCount = viewModel.ingredients.size,
        onBackClick = onBackClick,
        onRetryClick = viewModel::onRetryClick,
        onRecipeClick = onRecipeClick,
        modifier = modifier,
    )
}

/** Liga a tela 4 ao [RecipeDetailViewModel] da receita [recipeId]. */
@Composable
fun RecipeDetailRoute(
    recipeId: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecipeDetailViewModel = hiltViewModel<RecipeDetailViewModel, RecipeDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(recipeId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RecipeDetailScreen(uiState = uiState, onBackClick = onBackClick, modifier = modifier)
}
