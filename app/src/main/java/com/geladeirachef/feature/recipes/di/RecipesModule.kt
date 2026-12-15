package com.geladeirachef.feature.recipes.di

import com.geladeirachef.feature.recipes.data.RecipeImageRepositoryImpl
import com.geladeirachef.feature.recipes.data.RecipeRepositoryImpl
import com.geladeirachef.feature.recipes.domain.RecipeImageRepository
import com.geladeirachef.feature.recipes.domain.RecipeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RecipesModule {
    @Binds
    abstract fun bindRecipeRepository(impl: RecipeRepositoryImpl): RecipeRepository

    @Binds
    abstract fun bindRecipeImageRepository(impl: RecipeImageRepositoryImpl): RecipeImageRepository
}
