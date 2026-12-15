package com.geladeirachef.feature.recipes.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.geladeirachef.R
import com.geladeirachef.core.designsystem.component.CountBadge
import com.geladeirachef.core.designsystem.component.ErrorState
import com.geladeirachef.core.designsystem.component.LoadingState
import com.geladeirachef.core.designsystem.component.StepTopBar
import com.geladeirachef.core.designsystem.component.userMessageRes
import com.geladeirachef.core.designsystem.theme.GeladeiraChefTheme
import com.geladeirachef.core.designsystem.theme.spacing
import com.geladeirachef.feature.recipes.domain.Recipe
import com.geladeirachef.feature.recipes.domain.RecipeStep

/** Tela 3 do Stitch ("Receitas sugeridas"): 3 cartões, cada um leva ao detalhe. */
@Composable
fun RecipesScreen(
    uiState: RecipesUiState,
    ingredientCount: Int,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            StepTopBar(
                step = 3,
                title = stringResource(R.string.recipes_title),
                backContentDescription = stringResource(R.string.cd_back_to_ingredients),
                onBackClick = onBackClick,
            ) {
                if (uiState is RecipesUiState.Ready) {
                    val count = uiState.recipes.size
                    CountBadge(pluralStringResource(R.plurals.recipes_count, count, count))
                }
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            RecipesUiState.Loading -> LoadingState(stringResource(R.string.recipes_loading), contentModifier)
            is RecipesUiState.Error -> ErrorState(
                message = stringResource(uiState.failure.userMessageRes()),
                onRetryClick = onRetryClick,
                modifier = contentModifier,
            )
            is RecipesUiState.Ready -> RecipeList(uiState, ingredientCount, onRecipeClick, contentModifier)
        }
    }
}

@Composable
private fun RecipeList(
    state: RecipesUiState.Ready,
    ingredientCount: Int,
    onRecipeClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = spacing.pageMargin, vertical = spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        item(key = "header") {
            Column(
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
                modifier = Modifier.padding(bottom = spacing.sm),
            ) {
                Text(
                    text = stringResource(R.string.recipes_headline),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = pluralStringResource(R.plurals.recipes_supporting, ingredientCount, ingredientCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        itemsIndexed(state.recipes, key = { _, recipe -> recipe.id }) { index, recipe ->
            RecipeCard(
                recipe = recipe,
                imagePath = state.images[recipe.id],
                index = index,
                onClick = { onRecipeClick(recipe.id) },
            )
        }
    }
}

@Composable
private fun RecipeCard(recipe: Recipe, imagePath: String?, index: Int, onClick: () -> Unit) {
    val spacing = MaterialTheme.spacing
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            RecipePhoto(imagePath = imagePath, index = index, height = 128.dp)
            Column(
                modifier = Modifier.padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm + spacing.xs),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = recipe.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    TimeChip(recipe)
                    DifficultyChip(recipe)
                }
            }
        }
    }
}

internal val previewRecipes = listOf(
    Recipe(
        id = "r1", name = "Frigideira rústica de linguiça e batata", prepTimeMinutes = 25,
        difficulty = "Fácil", servings = 2,
        usedIngredients = listOf("200 g de linguiça calabresa em rodelas", "2 batatas médias em cubos"),
        missingIngredients = listOf("1 dente de alho amassado"),
        steps = listOf(
            RecipeStep("Doure a linguiça", "Aqueça a frigideira e doure as rodelas por 4 minutos."),
            RecipeStep("Cozinhe as batatas", "Junte as batatas, tampe e cozinhe por 12 minutos."),
        ),
    ),
    Recipe(
        id = "r2", name = "Tortilha de pimentão e ovos", prepTimeMinutes = 15, difficulty = "Muito fácil",
        servings = 2, usedIngredients = listOf("4 ovos"), missingIngredients = emptyList(),
        steps = listOf(RecipeStep("Bata os ovos", "Bata os ovos com sal.")),
    ),
    Recipe(
        id = "r3", name = "Purê gratinado com cheiro-verde", prepTimeMinutes = 35, difficulty = "Média",
        servings = 4, usedIngredients = listOf("3 batatas"), missingIngredients = listOf("Queijo ralado"),
        steps = listOf(RecipeStep("Cozinhe as batatas", "Cozinhe até ficarem macias.")),
    ),
)

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun RecipesScreenPreview() {
    GeladeiraChefTheme {
        RecipesScreen(
            uiState = RecipesUiState.Ready(previewRecipes),
            ingredientCount = 6,
            onBackClick = {}, onRetryClick = {}, onRecipeClick = {},
        )
    }
}
