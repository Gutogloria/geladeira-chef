package com.geladeirachef.feature.recipes.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.geladeirachef.feature.recipes.domain.GetRecipeImageUseCase
import com.geladeirachef.feature.recipes.domain.Recipe
import com.geladeirachef.feature.recipes.domain.SuggestRecipesUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado da tela 3 ("Receitas sugeridas"). */
sealed interface RecipesUiState {
    data object Loading : RecipesUiState
    data class Error(val failure: Throwable) : RecipesUiState
    /** @property images caminho da foto de cada receita (por id), conforme as fotos chegam. */
    data class Ready(
        val recipes: List<Recipe>,
        val images: Map<String, String> = emptyMap(),
    ) : RecipesUiState
}

/**
 * Pede as receitas para a lista confirmada na tela 2. O repositório guarda o resultado,
 * então recriar a tela não gera outra chamada ao Gemini. Depois que as receitas chegam,
 * pede as fotos dos pratos, todas em paralelo.
 */
@HiltViewModel(assistedFactory = RecipesViewModel.Factory::class)
class RecipesViewModel @AssistedInject constructor(
    @Assisted val ingredients: List<String>,
    private val suggestRecipes: SuggestRecipesUseCase,
    private val getRecipeImage: GetRecipeImageUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RecipesUiState>(RecipesUiState.Loading)
    val uiState: StateFlow<RecipesUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onRetryClick() {
        load()
    }

    private fun load() {
        _uiState.value = RecipesUiState.Loading
        viewModelScope.launch {
            suggestRecipes(ingredients)
                .onSuccess { recipes ->
                    _uiState.value = RecipesUiState.Ready(recipes)
                    loadImages(recipes)
                }
                .onFailure { _uiState.value = RecipesUiState.Error(it) }
        }
    }

    private fun loadImages(recipes: List<Recipe>) {
        recipes.forEach { recipe ->
            viewModelScope.launch {
                val path = getRecipeImage(recipe) ?: return@launch
                _uiState.update { state ->
                    if (state is RecipesUiState.Ready && recipe in state.recipes) {
                        state.copy(images = state.images + (recipe.id to path))
                    } else {
                        state
                    }
                }
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(ingredients: List<String>): RecipesViewModel
    }
}
