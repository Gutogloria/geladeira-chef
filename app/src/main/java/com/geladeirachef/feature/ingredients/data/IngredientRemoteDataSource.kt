package com.geladeirachef.feature.ingredients.data

import com.geladeirachef.core.common.AiFailure
import com.geladeirachef.core.network.gemini.GeminiClient
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

/** Resposta pedida ao Gemini (formato fixado por [IngredientRemoteDataSource.SCHEMA]). */
@Serializable
internal data class IngredientsResponse(val ingredientes: List<String> = emptyList())

/** Envia a foto ao Gemini e lê a lista de ingredientes. */
class IngredientRemoteDataSource @Inject constructor(
    private val client: GeminiClient,
    private val photoEncoder: PhotoEncoder,
    private val json: Json,
) {
    suspend fun recognizeIngredients(photoUri: String): Result<List<String>> {
        val image = try {
            photoEncoder.encode(photoUri)
        } catch (e: CancellationException) {
            throw e
        } catch (e: AiFailure) {
            return Result.failure(e)
        }

        return client.generateJson(PROMPT, SCHEMA, image).mapCatching { text ->
            try {
                json.decodeFromString(IngredientsResponse.serializer(), text).ingredientes
            } catch (e: SerializationException) {
                throw AiFailure.InvalidResponse(e)
            } catch (e: IllegalArgumentException) {
                throw AiFailure.InvalidResponse(e)
            }
        }
    }

    internal companion object {
        val PROMPT = """
            Você é um assistente de cozinha. Olhe a foto (geladeira, despensa ou bancada) e liste os
            alimentos e ingredientes culinários que dá para identificar.
            Regras:
            - Nomes curtos e simples em português do Brasil, como se fala no mercado e com acentuação correta (ex.: "Ovos", "Tomate", "Queijo muçarela", "Iogurte").
            - Sem quantidades, sem marcas e sem repetir o mesmo ingrediente.
            - Ignore embalagens vazias e objetos que não são comida.
            - Se não houver nenhum alimento na foto, devolva a lista vazia.
        """.trimIndent()

        val SCHEMA: JsonObject = buildJsonObject {
            put("type", "object")
            put("properties", buildJsonObject {
                put("ingredientes", buildJsonObject {
                    put("type", "array")
                    put("description", "Ingredientes visíveis na foto, em português do Brasil.")
                    put("items", buildJsonObject { put("type", "string") })
                })
            })
            put("required", buildJsonArray { add(kotlinx.serialization.json.JsonPrimitive("ingredientes")) })
        }
    }
}
