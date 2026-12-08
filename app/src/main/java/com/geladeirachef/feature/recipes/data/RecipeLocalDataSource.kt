package com.geladeirachef.feature.recipes.data

import android.content.Context
import com.geladeirachef.core.di.IoDispatcher
import com.geladeirachef.feature.recipes.domain.Recipe
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import javax.inject.Inject

/** Últimas receitas sugeridas e a lista de ingredientes (normalizada) que as gerou. */
@Serializable
data class CachedSuggestions(
    val ingredientsKey: String,
    val recipes: List<Recipe>,
)

/** Guarda as últimas sugestões num arquivo, para sobreviverem à morte do processo. */
class RecipeLocalDataSource(
    private val file: File,
    private val json: Json,
    private val ioDispatcher: CoroutineDispatcher,
) {
    @Inject
    constructor(
        @ApplicationContext context: Context,
        json: Json,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ) : this(File(context.cacheDir, FILE_NAME), json, ioDispatcher)

    suspend fun load(): CachedSuggestions? = withContext(ioDispatcher) {
        try {
            if (!file.exists()) return@withContext null
            json.decodeFromString(CachedSuggestions.serializer(), file.readText())
        } catch (_: IOException) {
            null
        } catch (_: SerializationException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    suspend fun save(suggestions: CachedSuggestions) = withContext(ioDispatcher) {
        try {
            file.parentFile?.mkdirs()
            file.writeText(json.encodeToString(CachedSuggestions.serializer(), suggestions))
        } catch (_: IOException) {
            // Sem o arquivo, as receitas continuam em memória; só a morte do processo pede de novo.
        }
    }

    private companion object {
        const val FILE_NAME = "receitas.json"
    }
}
