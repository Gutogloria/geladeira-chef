package com.geladeirachef.feature.recipes.data

import android.content.Context
import com.geladeirachef.core.di.IoDispatcher
import com.geladeirachef.feature.recipes.domain.Recipe
import com.geladeirachef.feature.recipes.domain.RecipeImageRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Gera cada foto uma única vez e a guarda em `cache/fotos_receitas/`. A geração roda num escopo
 * próprio: se o usuário abrir o detalhe enquanto a foto do cartão ainda está sendo gerada, o
 * detalhe espera a mesma geração. Uma falha também fica guardada (sem nova tentativa até o app
 * reabrir), para não gastar cota repetindo o pedido; a tela mantém o ícone.
 */
@Singleton
class RecipeImageRepositoryImpl(
    private val remoteDataSource: RecipeImageRemoteDataSource,
    private val directory: File,
    ioDispatcher: CoroutineDispatcher,
) : RecipeImageRepository {

    @Inject
    constructor(
        remoteDataSource: RecipeImageRemoteDataSource,
        @ApplicationContext context: Context,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ) : this(remoteDataSource, File(context.cacheDir, DIRECTORY_NAME), ioDispatcher)

    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)
    private val mutex = Mutex()
    private val generations = mutableMapOf<String, Deferred<String?>>()

    override suspend fun getImage(recipe: Recipe): String? {
        val generation = mutex.withLock {
            generations.getOrPut(recipe.id) { scope.async { loadOrGenerate(recipe) } }
        }
        return generation.await()
    }

    private suspend fun loadOrGenerate(recipe: Recipe): String? {
        val file = fileFor(recipe.id)
        if (file.isFile && file.length() > 0) return file.absolutePath

        val image = remoteDataSource.generate(recipe).getOrNull() ?: return null
        return try {
            directory.mkdirs()
            // Grava num temporário e renomeia: um arquivo pela metade nunca vira "a foto".
            val temp = File(directory, "${file.name}.tmp")
            temp.writeBytes(image.bytes)
            if (!temp.renameTo(file)) return null
            file.absolutePath
        } catch (_: IOException) {
            null
        }
    }

    private fun fileFor(recipeId: String): File =
        File(directory, recipeId.replace(UNSAFE_CHARS, "_") + ".img")

    private companion object {
        const val DIRECTORY_NAME = "fotos_receitas"
        val UNSAFE_CHARS = Regex("[^A-Za-z0-9_-]")
    }
}
