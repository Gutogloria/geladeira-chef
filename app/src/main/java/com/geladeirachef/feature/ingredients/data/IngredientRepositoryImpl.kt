package com.geladeirachef.feature.ingredients.data

import com.geladeirachef.feature.ingredients.domain.Ingredient
import com.geladeirachef.feature.ingredients.domain.IngredientRepository
import javax.inject.Inject

class IngredientRepositoryImpl @Inject constructor(
    private val remoteDataSource: IngredientRemoteDataSource,
) : IngredientRepository {
    override suspend fun recognizeIngredients(photoUri: String): Result<List<Ingredient>> =
        remoteDataSource.recognizeIngredients(photoUri)
}
