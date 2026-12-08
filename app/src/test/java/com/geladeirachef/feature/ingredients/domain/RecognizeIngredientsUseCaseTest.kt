package com.geladeirachef.feature.ingredients.domain

import com.geladeirachef.core.common.AiFailure
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecognizeIngredientsUseCaseTest {

    private class FakeRepository(private val result: Result<List<String>>) : IngredientRepository {
        var receivedUri: String? = null
        override suspend fun recognizeIngredients(photoUri: String): Result<List<String>> {
            receivedUri = photoUri
            return result
        }
    }

    @Test
    fun limpaANomesRepetidosEVazios() = runTest {
        val repository = FakeRepository(Result.success(listOf(" ovos ", "Ovos", "", "tomate.", "queijo   muçarela")))

        val result = RecognizeIngredientsUseCase(repository)("content://foto")

        assertEquals(listOf("Ovos", "Tomate", "Queijo muçarela"), result.getOrThrow())
        assertEquals("content://foto", repository.receivedUri)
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
