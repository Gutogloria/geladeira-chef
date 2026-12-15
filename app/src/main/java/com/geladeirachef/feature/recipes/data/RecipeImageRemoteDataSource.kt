package com.geladeirachef.feature.recipes.data

import com.geladeirachef.core.network.gemini.GeminiClient
import com.geladeirachef.core.network.gemini.GeneratedImage
import com.geladeirachef.feature.recipes.domain.Recipe
import javax.inject.Inject

/** Pede ao modelo de imagem do Gemini uma foto realista do prato. */
class RecipeImageRemoteDataSource @Inject constructor(
    private val client: GeminiClient,
) {
    suspend fun generate(recipe: Recipe): Result<GeneratedImage> =
        client.generateImage(prompt(recipe), ASPECT_RATIO)

    internal companion object {
        /** Mais larga que alta, como a área da foto no cartão e no detalhe. */
        const val ASPECT_RATIO = "16:9"

        fun prompt(recipe: Recipe): String = buildString {
            append("Fotografia de comida realista e profissional, estilo revista de culinária: ")
            append(recipe.name.trim())
            if (recipe.description.isNotBlank()) append(". ").append(recipe.description.trim())
            append(". Prato caseiro brasileiro pronto para servir, em louça simples sobre uma mesa de madeira, ")
            append("luz natural suave, foco no prato, fundo levemente desfocado. ")
            append("Sem texto, sem letras, sem marcas d'água e sem pessoas.")
        }
    }
}
