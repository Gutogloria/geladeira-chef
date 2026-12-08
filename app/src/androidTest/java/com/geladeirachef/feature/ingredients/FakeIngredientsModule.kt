package com.geladeirachef.feature.ingredients

import com.geladeirachef.feature.ingredients.di.IngredientsModule
import com.geladeirachef.feature.ingredients.domain.IngredientRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Inject

/** Ingredientes fixos devolvidos pelo repositório falso nos testes instrumentados. */
val FAKE_INGREDIENTS = listOf("Ovos", "Tomate", "Queijo")

class FakeIngredientRepository @Inject constructor() : IngredientRepository {
    override suspend fun recognizeIngredients(photoUri: String): Result<List<String>> =
        Result.success(FAKE_INGREDIENTS)
}

/** Troca o reconhecimento real (foto + Gemini) por [FakeIngredientRepository] em todos os testes instrumentados. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [IngredientsModule::class])
abstract class FakeIngredientsModule {
    @Binds
    abstract fun bindIngredientRepository(impl: FakeIngredientRepository): IngredientRepository
}
