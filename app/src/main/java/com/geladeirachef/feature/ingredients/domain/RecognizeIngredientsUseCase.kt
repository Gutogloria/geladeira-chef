package com.geladeirachef.feature.ingredients.domain

import javax.inject.Inject

/** Reconhece os ingredientes da foto e devolve a lista já limpa (sem vazios nem repetidos). */
class RecognizeIngredientsUseCase @Inject constructor(
    private val repository: IngredientRepository,
) {
    suspend operator fun invoke(photoUri: String): Result<List<String>> =
        repository.recognizeIngredients(photoUri).map(IngredientNames::clean)
}
