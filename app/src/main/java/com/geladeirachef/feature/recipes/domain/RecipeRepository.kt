package com.geladeirachef.feature.recipes.domain

interface RecipeRepository {
    /**
     * Sugere receitas para [ingredients]. Para a mesma lista, devolve as receitas já guardadas
     * em vez de pedir de novo. Falhas chegam como [com.geladeirachef.core.common.AiFailure].
     */
    suspend fun suggestRecipes(ingredients: List<String>): Result<List<Recipe>>

    /** Receita das últimas sugestões, ou `null` se não estiver mais guardada. */
    suspend fun getRecipe(id: String): Recipe?
}
