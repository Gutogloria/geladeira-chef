package com.geladeirachef.feature.ingredients.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.geladeirachef.feature.ingredients.domain.IngredientNames
import com.geladeirachef.feature.ingredients.domain.RecognizeIngredientsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado da tela 2 ("Ingredientes reconhecidos"). */
sealed interface IngredientsUiState {
    data object Loading : IngredientsUiState

    data class Error(val failure: Throwable) : IngredientsUiState

    /** @property emojis emoji de cada ingrediente pelo nome; quem não está aqui usa o ícone genérico. */
    data class Ready(
        val ingredients: List<String>,
        val newIngredient: String = "",
        val emojis: Map<String, String> = emptyMap(),
    ) : IngredientsUiState {
        val canSuggestRecipes: Boolean get() = ingredients.isNotEmpty()
    }
}

/**
 * Analisa a foto uma única vez e guarda a lista editada no [SavedStateHandle]: rotação e morte do
 * processo não repetem a chamada ao Gemini.
 */
@HiltViewModel(assistedFactory = IngredientsViewModel.Factory::class)
class IngredientsViewModel @AssistedInject constructor(
    @Assisted private val photoUri: String,
    private val savedStateHandle: SavedStateHandle,
    private val recognizeIngredients: RecognizeIngredientsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<IngredientsUiState>(IngredientsUiState.Loading)
    val uiState: StateFlow<IngredientsUiState> = _uiState.asStateFlow()

    init {
        val saved = savedStateHandle.get<ArrayList<String>>(KEY_INGREDIENTS)
        if (saved != null) {
            val emojis = savedStateHandle.get<HashMap<String, String>>(KEY_EMOJIS).orEmpty()
            _uiState.value = IngredientsUiState.Ready(saved.toList(), emojis = emojis)
        } else {
            analyzePhoto()
        }
    }

    fun onRetryClick() {
        analyzePhoto()
    }

    fun onNewIngredientChange(text: String) {
        _uiState.update { state ->
            if (state is IngredientsUiState.Ready) state.copy(newIngredient = text) else state
        }
    }

    fun onAddIngredientClick() {
        val state = _uiState.value as? IngredientsUiState.Ready ?: return
        val name = IngredientNames.normalize(state.newIngredient) ?: return
        val ingredients = if (IngredientNames.contains(state.ingredients, name)) {
            state.ingredients
        } else {
            state.ingredients + name
        }
        setReady(ingredients, emojis = state.emojis)
    }

    fun onRemoveIngredientClick(name: String) {
        val state = _uiState.value as? IngredientsUiState.Ready ?: return
        setReady(state.ingredients - name, newIngredient = state.newIngredient, emojis = state.emojis - name)
    }

    private fun analyzePhoto() {
        _uiState.value = IngredientsUiState.Loading
        viewModelScope.launch {
            recognizeIngredients(photoUri)
                .onSuccess { ingredients ->
                    setReady(
                        ingredients = ingredients.map { it.name },
                        emojis = ingredients.mapNotNull { i -> i.emoji?.let { i.name to it } }.toMap(),
                    )
                }
                .onFailure { _uiState.value = IngredientsUiState.Error(it) }
        }
    }

    private fun setReady(
        ingredients: List<String>,
        newIngredient: String = "",
        emojis: Map<String, String> = emptyMap(),
    ) {
        savedStateHandle[KEY_INGREDIENTS] = ArrayList(ingredients)
        savedStateHandle[KEY_EMOJIS] = HashMap(emojis)
        _uiState.value = IngredientsUiState.Ready(ingredients, newIngredient, emojis)
    }

    @AssistedFactory
    interface Factory {
        fun create(photoUri: String): IngredientsViewModel
    }

    private companion object {
        const val KEY_INGREDIENTS = "ingredients"
        const val KEY_EMOJIS = "ingredient_emojis"
    }
}
