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
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Gera cada foto uma única vez e a guarda em `cache/fotos_receitas/`. A geração roda num escopo
 * próprio: se o usuário abrir o detalhe enquanto a foto do cartão ainda está sendo gerada, o
 * detalhe espera a mesma geração. Uma falha também fica guardada (sem nova tentativa até o app
 * reabrir ou chegarem receitas novas), para não gastar cota repetindo o pedido; a tela mantém o ícone.
 *
 * Fotos de execuções anteriores nunca são reaproveitadas por engano:
 * - [clear] apaga tudo quando chegam receitas novas;
 * - o nome do arquivo leva o id e um resumo do conteúdo da receita (nome e descrição), então
 *   um arquivo antigo com o mesmo id, ou posto ali por fora, não é aceito;
 * - se o arquivo some (cache limpo pelo sistema), a foto é gerada de novo.
 */
@Singleton
class RecipeImageRepositoryImpl(
    private val remoteDataSource: RecipeImageRemoteDataSource,
    private val directory: File,
    private val ioDispatcher: CoroutineDispatcher,
) : RecipeImageRepository {

    @Inject
    constructor(
        remoteDataSource: RecipeImageRemoteDataSource,
        @ApplicationContext context: Context,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ) : this(remoteDataSource, File(context.cacheDir, DIRECTORY_NAME), ioDispatcher)

    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)
    private val mutex = Mutex()

    /** Gerações por nome de arquivo (id + conteúdo da receita). */
    private val generations = mutableMapOf<String, Deferred<String?>>()

    override suspend fun getImage(recipe: Recipe): String? {
        val file = fileFor(recipe)
        val generation = generationFor(file, recipe)
        val path = generation.await()
        if (path == null || File(path).isFile) return path

        // O arquivo sumiu depois de gerado: esquece o caminho e gera de novo.
        mutex.withLock { if (generations[file.name] === generation) generations.remove(file.name) }
        return generationFor(file, recipe).await()
    }

    override suspend fun clear() {
        mutex.withLock {
            generations.values.forEach { it.cancel() }
            generations.clear()
            withContext(ioDispatcher) { directory.listFiles()?.forEach { it.delete() } }
        }
    }

    private suspend fun generationFor(file: File, recipe: Recipe): Deferred<String?> = mutex.withLock {
        generations.getOrPut(file.name) { scope.async { loadOrGenerate(file, recipe) } }
    }

    private suspend fun loadOrGenerate(file: File, recipe: Recipe): String? {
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

    private fun fileFor(recipe: Recipe): File {
        val id = recipe.id.replace(UNSAFE_CHARS, "_")
        val content = "${recipe.name}|${recipe.description}".hashCode().toUInt().toString(16)
        return File(directory, "$id-$content.img")
    }

    private companion object {
        const val DIRECTORY_NAME = "fotos_receitas"
        val UNSAFE_CHARS = Regex("[^A-Za-z0-9_-]")
    }
}
