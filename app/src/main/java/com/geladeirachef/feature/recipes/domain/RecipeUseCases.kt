package com.geladeirachef.feature.recipes.domain

import com.geladeirachef.core.common.AiFailure
import javax.inject.Inject

/** Quantas receitas a tela 3 mostra. */
const val SUGGESTED_RECIPES_COUNT = 3

/** Sugere até [SUGGESTED_RECIPES_COUNT] receitas; uma lista vazia de ingredientes não chama a IA. */
class SuggestRecipesUseCase @Inject constructor(
    private val repository: RecipeRepository,
) {
    suspend operator fun invoke(ingredients: List<String>): Result<List<Recipe>> {
        if (ingredients.isEmpty()) return Result.failure(IllegalArgumentException("Lista de ingredientes vazia"))
        return repository.suggestRecipes(ingredients).mapCatching { recipes ->
            recipes.take(SUGGESTED_RECIPES_COUNT).ifEmpty { throw AiFailure.InvalidResponse() }
        }
    }
}

/** Busca uma receita das últimas sugestões pelo id. */
class GetRecipeUseCase @Inject constructor(
    private val repository: RecipeRepository,
) {
    suspend operator fun invoke(id: String): Recipe? = repository.getRecipe(id)
}
