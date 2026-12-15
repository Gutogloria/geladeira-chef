package com.geladeirachef.feature.recipes

import com.geladeirachef.feature.recipes.di.RecipesModule
import com.geladeirachef.feature.recipes.domain.Recipe
import com.geladeirachef.feature.recipes.domain.RecipeImageRepository
import com.geladeirachef.feature.recipes.domain.RecipeRepository
import com.geladeirachef.feature.recipes.domain.RecipeStep
import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Inject

/** Receitas fixas (as do protótipo do Stitch) devolvidas pelo repositório falso. */
val FAKE_RECIPES = listOf(
    Recipe(
        id = "fake-1", name = "Frigideira rústica de linguiça e batata", prepTimeMinutes = 25,
        difficulty = "Fácil", servings = 2,
        usedIngredients = listOf(
            "200 g de linguiça calabresa em rodelas", "2 batatas inglesas médias em cubos",
            "1/2 pimentão vermelho em tiras", "1 colher de sopa de manteiga sem sal", "Cheiro-verde picado a gosto",
        ),
        missingIngredients = listOf("1 dente de alho amassado", "Sal e pimenta-do-reino a gosto"),
        steps = listOf(
            RecipeStep("Doure a linguiça", "Aqueça uma frigideira larga em fogo médio e doure as rodelas de linguiça por 4 minutos."),
            RecipeStep("Cozinhe as batatas", "Junte a manteiga e os cubos de batata. Tampe e cozinhe em fogo baixo por 12 minutos."),
            RecipeStep("Refogue o pimentão e o alho", "Acrescente o pimentão e o alho, refogando por mais 5 minutos."),
            RecipeStep("Finalize e sirva", "Ajuste o sal e a pimenta e salpique o cheiro-verde antes de servir."),
        ),
    ),
    Recipe(
        id = "fake-2", name = "Tortilha de pimentão e ovos", prepTimeMinutes = 15, difficulty = "Muito fácil",
        servings = 2, usedIngredients = listOf("4 ovos", "1/2 pimentão vermelho"), missingIngredients = emptyList(),
        steps = listOf(RecipeStep("Bata os ovos", "Bata os ovos com uma pitada de sal.")),
    ),
    Recipe(
        id = "fake-3", name = "Purê gratinado com cheiro-verde", prepTimeMinutes = 35, difficulty = "Média",
        servings = 4, usedIngredients = listOf("3 batatas"), missingIngredients = listOf("Queijo ralado"),
        steps = listOf(RecipeStep("Cozinhe as batatas", "Cozinhe as batatas até ficarem macias.")),
    ),
)

class FakeRecipeRepository @Inject constructor() : RecipeRepository {
    override suspend fun suggestRecipes(ingredients: List<String>): Result<List<Recipe>> = Result.success(FAKE_RECIPES)
    override suspend fun getRecipe(id: String): Recipe? = FAKE_RECIPES.firstOrNull { it.id == id }
}

/** Sem fotos nos testes instrumentados: os cartões e o detalhe ficam com o ícone. */
class FakeRecipeImageRepository @Inject constructor() : RecipeImageRepository {
    override suspend fun getImage(recipe: Recipe): String? = null
    override suspend fun clear() = Unit
}

/** Troca as receitas e as fotos do Gemini por fakes em todos os testes instrumentados. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [RecipesModule::class])
abstract class FakeRecipesModule {
    @Binds
    abstract fun bindRecipeRepository(impl: FakeRecipeRepository): RecipeRepository

    @Binds
    abstract fun bindRecipeImageRepository(impl: FakeRecipeImageRepository): RecipeImageRepository
}
