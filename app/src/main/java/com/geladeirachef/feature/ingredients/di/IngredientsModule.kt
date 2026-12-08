package com.geladeirachef.feature.ingredients.di

import com.geladeirachef.feature.ingredients.data.AndroidPhotoEncoder
import com.geladeirachef.feature.ingredients.data.IngredientRepositoryImpl
import com.geladeirachef.feature.ingredients.data.PhotoEncoder
import com.geladeirachef.feature.ingredients.domain.IngredientRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class IngredientsModule {
    @Binds
    abstract fun bindIngredientRepository(impl: IngredientRepositoryImpl): IngredientRepository

    @Binds
    abstract fun bindPhotoEncoder(impl: AndroidPhotoEncoder): PhotoEncoder
}
