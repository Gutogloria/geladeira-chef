package com.geladeirachef.feature.ingredients.domain

import com.geladeirachef.core.common.AiFailure
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecognizeIngredientsUseCaseTest {

    private class FakeRepository(private val result: Result<List<Ingredient>>) : IngredientRepository {
        var receivedUri: String? = null
        override suspend fun recognizeIngredients(photoUri: String): Result<List<Ingredient>> {
            receivedUri = photoUri
            return result
        }
    }

    @Test
    fun limpaANomesRepetidosEVazios() = runTest {
        val repository = FakeRepository(
            Result.success(listOf(" ovos ", "Ovos", "", "tomate.", "queijo   muçarela").map { Ingredient(it) }),
        )

        val result = RecognizeIngredientsUseCase(repository)("content://foto")

        assertEquals(listOf("Ovos", "Tomate", "Queijo muçarela"), result.getOrThrow().map { it.name })
        assertEquals("content://foto", repository.receivedUri)
    }

    @Test
    fun mantemEmojisValidosEDescartaOsInvalidos() = runTest {
        val repository = FakeRepository(
            Result.success(
                listOf(
                    Ingredient("batata", " 🥔 "),
                    Ingredient("Pimentão", "🫑"),
                    Ingredient("Ovos", ""),
                    Ingredient("Queijo", "queijo"),
                    Ingredient("Leite", null),
                    Ingredient("batata", "🍟"), // repetido: fica o primeiro
                ),
            ),
        )

        val result = RecognizeIngredientsUseCase(repository)("uri").getOrThrow()

        assertEquals(
            listOf(
                Ingredient("Batata", "🥔"), Ingredient("Pimentão", "🫑"), Ingredient("Ovos", null),
                Ingredient("Queijo", null), Ingredient("Leite", null),
            ),
            result,
        )
    }

    @Test
    fun validacaoDeEmoji() {
        assertEquals("🥔", IngredientEmoji.validOrNull("🥔"))
        assertEquals("🌶️", IngredientEmoji.validOrNull("🌶️")) // com seletor de variação
        assertEquals("🧑‍🍳", IngredientEmoji.validOrNull("🧑‍🍳")) // sequência com ZWJ
        assertNull(IngredientEmoji.validOrNull(null))
        assertNull(IngredientEmoji.validOrNull("  "))
        assertNull(IngredientEmoji.validOrNull("batata"))
        assertNull(IngredientEmoji.validOrNull("🥔 batata"))
        assertNull(IngredientEmoji.validOrNull("123"))
        assertNull(IngredientEmoji.validOrNull("🥔🥔🥔🥔🥔🥔🥔🥔🥔🥔🥔"))
    }

    @Test
    fun repassaAFalha() = runTest {
        val failure = AiFailure.RateLimited()
        val result = RecognizeIngredientsUseCase(FakeRepository(Result.failure(failure)))("uri")
        assertEquals(failure, result.exceptionOrNull())
    }

    @Test
    fun normalizeDevolveNuloParaTextoEmBranco() {
        assertNull(IngredientNames.normalize("   "))
        assertEquals("Alho", IngredientNames.normalize("  alho "))
    }

    @Test
    fun containsIgnoraMaiusculas() {
        assertTrue(IngredientNames.contains(listOf("Ovos"), "OVOS"))
        assertFalse(IngredientNames.contains(listOf("Ovos"), "Ovo"))
    }
}
