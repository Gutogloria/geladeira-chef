package com.geladeirachef.feature.recipes.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.geladeirachef.feature.recipes.domain.Recipe
import com.geladeirachef.feature.recipes.domain.SuggestRecipesUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Estado da tela 3 ("Receitas sugeridas"). */
sealed interface RecipesUiState {
    data object Loading : RecipesUiState
    data class Error(val failure: Throwable) : RecipesUiState
    data class Ready(val recipes: List<Recipe>) : RecipesUiState
}

/**
 * Pede as receitas para a lista confirmada na tela 2. O repositório guarda o resultado,
 * então recriar a tela não gera outra chamada ao Gemini.
 */
@HiltViewModel(assistedFactory = RecipesViewModel.Factory::class)
class RecipesViewModel @AssistedInject constructor(
    @Assisted val ingredients: List<String>,
    private val suggestRecipes: SuggestRecipesUseCase,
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
                .onSuccess { _uiState.value = RecipesUiState.Ready(it) }
                .onFailure { _uiState.value = RecipesUiState.Error(it) }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(ingredients: List<String>): RecipesViewModel
    }
}
