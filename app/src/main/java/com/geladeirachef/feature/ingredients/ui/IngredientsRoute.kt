package com.geladeirachef.feature.ingredients.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Liga a tela 2 ao [IngredientsViewModel] criado para a foto [photoUri]. */
@Composable
fun IngredientsRoute(
    photoUri: String,
    onBackClick: () -> Unit,
    onSuggestRecipes: (ingredients: List<String>) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: IngredientsViewModel = hiltViewModel<IngredientsViewModel, IngredientsViewModel.Factory>(
        creationCallback = { factory -> factory.create(photoUri) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    IngredientsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onRetryClick = viewModel::onRetryClick,
        onNewIngredientChange = viewModel::onNewIngredientChange,
        onAddIngredientClick = viewModel::onAddIngredientClick,
        onRemoveIngredientClick = viewModel::onRemoveIngredientClick,
        onSuggestRecipesClick = onSuggestRecipes,
        modifier = modifier,
    )
}
