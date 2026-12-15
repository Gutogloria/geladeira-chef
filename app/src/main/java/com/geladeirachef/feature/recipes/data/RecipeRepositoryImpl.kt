package com.geladeirachef.feature.recipes.data

import com.geladeirachef.feature.recipes.domain.Recipe
import com.geladeirachef.feature.recipes.domain.RecipeImageRepository
import com.geladeirachef.feature.recipes.domain.RecipeRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fonte única das receitas: pede ao Gemini só quando a lista de ingredientes muda e guarda
 * o resultado em memória e em arquivo (para o detalhe e para depois da morte do processo).
 * Quando chegam receitas novas, as fotos das anteriores são apagadas ([RecipeImageRepository.clear]).
 */
@Singleton
class RecipeRepositoryImpl @Inject constructor(
    private val remoteDataSource: RecipeRemoteDataSource,
    private val localDataSource: RecipeLocalDataSource,
    private val imageRepository: RecipeImageRepository,
) : RecipeRepository {

    private val mutex = Mutex()
    private var memory: CachedSuggestions? = null

    override suspend fun suggestRecipes(ingredients: List<String>): Result<List<Recipe>> = mutex.withLock {
        val key = keyOf(ingredients)
        cached()?.takeIf { it.ingredientsKey == key }?.let { return@withLock Result.success(it.recipes) }

        remoteDataSource.suggestRecipes(ingredients, idPrefix = idPrefixOf(key)).onSuccess { recipes ->
            // Os ids se repetem para a mesma lista; sem isto, uma foto antiga poderia ir para uma receita nova.
            imageRepository.clear()
            val suggestions = CachedSuggestions(key, recipes)
            memory = suggestions
            localDataSource.save(suggestions)
        }
    }

    override suspend fun getRecipe(id: String): Recipe? = mutex.withLock {
        cached()?.recipes?.firstOrNull { it.id == id }
    }

    private suspend fun cached(): CachedSuggestions? = memory ?: localDataSource.load()?.also { memory = it }

    private companion object {
        val locale: Locale = Locale.forLanguageTag("pt-BR")

        /** A mesma lista, em qualquer ordem e com qualquer caixa, gera a mesma chave. */
        fun keyOf(ingredients: List<String>): String =
            ingredients.map { it.trim().lowercase(locale) }.sorted().joinToString("|")

        fun idPrefixOf(key: String): String = key.hashCode().toUInt().toString(16)
    }
}
