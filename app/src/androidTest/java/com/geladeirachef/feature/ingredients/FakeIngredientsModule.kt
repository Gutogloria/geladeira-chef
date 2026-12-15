package com.geladeirachef.feature.ingredients

import com.geladeirachef.feature.ingredients.di.IngredientsModule
import com.geladeirachef.feature.ingredients.domain.Ingredient
import com.geladeirachef.feature.ingredients.domain.IngredientRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Inject

/** Ingredientes fixos devolvidos pelo repositório falso nos testes instrumentados. */
val FAKE_INGREDIENTS = listOf("Ovos", "Tomate", "Queijo")

/** Emojis dos ingredientes falsos; "Queijo" fica sem, para cobrir o ícone genérico. */
val FAKE_EMOJIS = mapOf("Ovos" to "🥚", "Tomate" to "🍅")

class FakeIngredientRepository @Inject constructor() : IngredientRepository {
    override suspend fun recognizeIngredients(photoUri: String): Result<List<Ingredient>> =
        Result.success(FAKE_INGREDIENTS.map { Ingredient(it, FAKE_EMOJIS[it]) })
}

/** Troca o reconhecimento real (foto + Gemini) por [FakeIngredientRepository] em todos os testes instrumentados. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [IngredientsModule::class])
abstract class FakeIngredientsModule {
    @Binds
    abstract fun bindIngredientRepository(impl: FakeIngredientRepository): IngredientRepository
}
