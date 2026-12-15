package com.geladeirachef.feature.recipes.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.geladeirachef.feature.recipes.domain.GetRecipeImageUseCase
import com.geladeirachef.feature.recipes.domain.GetRecipeUseCase
import com.geladeirachef.feature.recipes.domain.Recipe
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Estado da tela 4 ("Detalhe da receita"). */
sealed interface RecipeDetailUiState {
    data object Loading : RecipeDetailUiState
    data object NotFound : RecipeDetailUiState
    /** @property imagePath foto do prato, quando houver. */
    data class Ready(val recipe: Recipe, val imagePath: String? = null) : RecipeDetailUiState
}

/**
 * Lê a receita [recipeId] das sugestões guardadas, sem chamar o Gemini para o texto. A foto é a
 * mesma do cartão da tela 3: já pronta, ou a mesma geração ainda em andamento.
 */
@HiltViewModel(assistedFactory = RecipeDetailViewModel.Factory::class)
class RecipeDetailViewModel @AssistedInject constructor(
    @Assisted private val recipeId: String,
    private val getRecipe: GetRecipeUseCase,
    private val getRecipeImage: GetRecipeImageUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RecipeDetailUiState>(RecipeDetailUiState.Loading)
    val uiState: StateFlow<RecipeDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val recipe = getRecipe(recipeId)
            if (recipe == null) {
                _uiState.value = RecipeDetailUiState.NotFound
                return@launch
            }
            _uiState.value = RecipeDetailUiState.Ready(recipe)
            getRecipeImage(recipe)?.let { path ->
                _uiState.value = RecipeDetailUiState.Ready(recipe, imagePath = path)
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(recipeId: String): RecipeDetailViewModel
    }
}
