package com.geladeirachef.feature.recipes.data

import com.geladeirachef.core.common.AiFailure
import com.geladeirachef.core.network.gemini.GeminiClient
import com.geladeirachef.feature.recipes.domain.Recipe
import com.geladeirachef.feature.recipes.domain.RecipeStep
import com.geladeirachef.feature.recipes.domain.SUGGESTED_RECIPES_COUNT
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

// Formato pedido ao Gemini (ver RecipeRemoteDataSource.SCHEMA). Campos em português, como no prompt.
@Serializable
internal data class RecipesResponseDto(val receitas: List<RecipeDto> = emptyList())

@Serializable
internal data class RecipeDto(
    val nome: String = "",
    val descricao: String = "",
    val tempoMinutos: Int = 0,
    val dificuldade: String = "",
    val porcoes: Int = 0,
    val ingredientesQueTenho: List<String> = emptyList(),
    val ingredientesQueFaltam: List<String> = emptyList(),
    val passos: List<StepDto> = emptyList(),
)

@Serializable
internal data class StepDto(val titulo: String = "", val descricao: String = "")

/** Pede as receitas ao Gemini e converte a resposta para o modelo do domínio. */
class RecipeRemoteDataSource @Inject constructor(
    private val client: GeminiClient,
    private val json: Json,
) {
    /** @param idPrefix prefixo dos ids, para distinguir receitas de listas de ingredientes diferentes. */
    suspend fun suggestRecipes(ingredients: List<String>, idPrefix: String): Result<List<Recipe>> =
        client.generateJson(prompt(ingredients), SCHEMA).mapCatching { text ->
            val response = try {
                json.decodeFromString(RecipesResponseDto.serializer(), text)
            } catch (e: SerializationException) {
                throw AiFailure.InvalidResponse(e)
            } catch (e: IllegalArgumentException) {
                throw AiFailure.InvalidResponse(e)
            }
            response.receitas
                .mapNotNull { it.toDomainOrNull() }
                .take(SUGGESTED_RECIPES_COUNT)
                .mapIndexed { index, recipe -> recipe.copy(id = "$idPrefix-${index + 1}") }
                .ifEmpty { throw AiFailure.InvalidResponse() }
        }

    private fun RecipeDto.toDomainOrNull(): Recipe? {
        val steps = passos
            .filter { it.titulo.isNotBlank() || it.descricao.isNotBlank() }
            .map { RecipeStep(title = it.titulo.trim(), description = it.descricao.trim()) }
        if (nome.isBlank() || steps.isEmpty()) return null
        return Recipe(
            id = "",
            name = nome.trim(),
            prepTimeMinutes = tempoMinutos.coerceAtLeast(1),
            difficulty = dificuldade.trim().ifEmpty { "Fácil" },
            servings = porcoes.coerceAtLeast(1),
            usedIngredients = ingredientesQueTenho.cleanLines(),
            missingIngredients = ingredientesQueFaltam.cleanLines(),
            steps = steps,
            description = descricao.trim(),
        )
    }

    /** Sem linhas vazias e com a primeira letra maiúscula ("manteiga" → "Manteiga"; "2 ovos" fica igual). */
    private fun List<String>.cleanLines(): List<String> =
        map { it.trim().replaceFirstChar { c -> c.titlecase(LOCALE) } }.filter(String::isNotEmpty)

    internal companion object {
        private val LOCALE: java.util.Locale = java.util.Locale.forLanguageTag("pt-BR")

        val DIFFICULTIES = listOf("Muito fácil", "Fácil", "Média", "Difícil")

        fun prompt(ingredients: List<String>): String = """
            Você é um chef de cozinha caseira brasileira. Sugira exatamente $SUGGESTED_RECIPES_COUNT receitas
            diferentes e práticas que usem principalmente estes ingredientes que a pessoa tem em casa:
            ${ingredients.joinToString(", ")}.
            Regras:
            - Tudo em português do Brasil, com acentuação correta (ex.: "xícara", "óleo", "até").
            - Considere que ela tem sal, óleo e água; qualquer outro item que não está na lista vai em "ingredientesQueFaltam" (no máximo 4).
            - "ingredientesQueTenho": os itens da lista que a receita usa, com quantidade (ex.: "2 ovos", "1/2 cebola picada").
            - "descricao": uma frase curta e apetitosa sobre o prato pronto (aparência, textura, como é servido).
            - "tempoMinutos": tempo total realista, em minutos.
            - "passos": de 3 a 6 passos, cada um com um título curto e uma descrição de uma ou duas frases.
            - Prefira receitas que usem mais ingredientes da lista e precisem de menos compras.
        """.trimIndent()

        val SCHEMA: JsonObject = obj(
            "type" to JsonPrimitive("object"),
            "properties" to obj(
                "receitas" to obj(
                    "type" to JsonPrimitive("array"),
                    "minItems" to JsonPrimitive(SUGGESTED_RECIPES_COUNT),
                    "maxItems" to JsonPrimitive(SUGGESTED_RECIPES_COUNT),
                    "items" to obj(
                        "type" to JsonPrimitive("object"),
                        "properties" to obj(
                            "nome" to stringType(),
                            "descricao" to stringType(),
                            "tempoMinutos" to obj("type" to JsonPrimitive("integer")),
                            "dificuldade" to obj(
                                "type" to JsonPrimitive("string"),
                                "enum" to JsonArray(DIFFICULTIES.map(::JsonPrimitive)),
                            ),
                            "porcoes" to obj("type" to JsonPrimitive("integer")),
                            "ingredientesQueTenho" to stringArray(),
                            "ingredientesQueFaltam" to stringArray(),
                            "passos" to obj(
                                "type" to JsonPrimitive("array"),
                                "items" to obj(
                                    "type" to JsonPrimitive("object"),
                                    "properties" to obj("titulo" to stringType(), "descricao" to stringType()),
                                    "required" to required("titulo", "descricao"),
                                ),
                            ),
                        ),
                        "required" to required(
                            "nome", "descricao", "tempoMinutos", "dificuldade", "porcoes",
                            "ingredientesQueTenho", "ingredientesQueFaltam", "passos",
                        ),
                    ),
                ),
            ),
            "required" to required("receitas"),
        )

        private fun obj(vararg entries: Pair<String, kotlinx.serialization.json.JsonElement>) =
            JsonObject(mapOf(*entries))

        private fun stringType() = buildJsonObject { put("type", "string") }

        private fun stringArray() = obj("type" to JsonPrimitive("array"), "items" to stringType())

        private fun required(vararg names: String) = JsonArray(names.map(::JsonPrimitive))
    }
}
