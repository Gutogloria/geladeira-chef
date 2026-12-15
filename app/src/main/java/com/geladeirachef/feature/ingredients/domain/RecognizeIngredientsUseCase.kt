package com.geladeirachef.feature.ingredients.domain

import javax.inject.Inject

/**
 * Reconhece os ingredientes da foto e devolve a lista já limpa: nomes arrumados, sem vazios nem
 * repetidos, e só emojis válidos (os inválidos viram `null`, e a tela usa o ícone).
 */
class RecognizeIngredientsUseCase @Inject constructor(
    private val repository: IngredientRepository,
) {
    suspend operator fun invoke(photoUri: String): Result<List<Ingredient>> =
        repository.recognizeIngredients(photoUri).map { ingredients ->
            val seen = mutableListOf<String>()
            ingredients.mapNotNull { ingredient ->
                val name = IngredientNames.normalize(ingredient.name) ?: return@mapNotNull null
                if (IngredientNames.contains(seen, name)) return@mapNotNull null
                seen += name
                Ingredient(name, IngredientEmoji.validOrNull(ingredient.emoji))
            }
        }
}
