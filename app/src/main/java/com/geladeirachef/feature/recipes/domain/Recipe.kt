package com.geladeirachef.feature.recipes.domain

import kotlinx.serialization.Serializable

/**
 * Receita sugerida. `@Serializable` só para o cache local (kotlinx.serialization é Kotlin puro).
 *
 * @property usedIngredients ingredientes que o usuário já tem, com quantidade ("2 ovos").
 * @property missingIngredients o que precisaria comprar.
 */
@Serializable
data class Recipe(
    val id: String,
    val name: String,
    val prepTimeMinutes: Int,
    val difficulty: String,
    val servings: Int,
    val usedIngredients: List<String>,
    val missingIngredients: List<String>,
    val steps: List<RecipeStep>,
    /** Uma frase sobre o prato; usada no pedido da foto. Vazia nas receitas guardadas antes da Entrega 4. */
    val description: String = "",
)

@Serializable
data class RecipeStep(
    val title: String,
    val description: String,
)
