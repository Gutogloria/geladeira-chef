package com.geladeirachef.feature.ingredients.domain

/** Reconhece os ingredientes que aparecem numa foto. */
interface IngredientRepository {
    /** @param photoUri URI `content://` da foto. Falhas chegam como [com.geladeirachef.core.common.AiFailure]. */
    suspend fun recognizeIngredients(photoUri: String): Result<List<Ingredient>>
}
