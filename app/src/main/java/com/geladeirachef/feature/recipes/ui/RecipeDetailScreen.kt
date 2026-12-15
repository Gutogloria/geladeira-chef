package com.geladeirachef.feature.recipes.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.geladeirachef.R
import com.geladeirachef.core.designsystem.component.CountBadge
import com.geladeirachef.core.designsystem.component.LoadingState
import com.geladeirachef.core.designsystem.component.StepTopBar
import com.geladeirachef.core.designsystem.theme.GeladeiraChefTheme
import com.geladeirachef.core.designsystem.theme.spacing
import com.geladeirachef.feature.recipes.domain.Recipe
import com.geladeirachef.feature.recipes.domain.RecipeStep

/** Tela 4 do Stitch ("Detalhe da receita"): ingredientes que tem, que faltam e passo a passo. */
@Composable
fun RecipeDetailScreen(
    uiState: RecipeDetailUiState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            StepTopBar(
                step = 4,
                title = stringResource(R.string.recipe_detail_title),
                backContentDescription = stringResource(R.string.cd_back_to_recipes),
                onBackClick = onBackClick,
            )
        },
    ) { innerPadding ->
        when (uiState) {
            RecipeDetailUiState.Loading -> LoadingState(message = "", modifier = Modifier.padding(innerPadding))
            RecipeDetailUiState.NotFound -> NotFound(onBackClick, Modifier.padding(innerPadding))
            is RecipeDetailUiState.Ready -> RecipeDetail(uiState.recipe, uiState.imagePath, innerPadding)
        }
    }
}

@Composable
private fun RecipeDetail(recipe: Recipe, imagePath: String?, innerPadding: PaddingValues) {
    val spacing = MaterialTheme.spacing
    val layoutDirection = LocalLayoutDirection.current
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection) + spacing.pageMargin,
            end = innerPadding.calculateEndPadding(layoutDirection) + spacing.pageMargin,
            top = innerPadding.calculateTopPadding() + spacing.lg,
            bottom = innerPadding.calculateBottomPadding() + bottomInset + spacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.sm + spacing.xs),
    ) {
        item(key = "hero") { Hero(recipe, imagePath) }

        section(key = "have", title = R.string.recipe_have, count = recipe.usedIngredients.size)
        itemsIndexed(recipe.usedIngredients, key = { i, _ -> "have-$i" }) { _, text ->
            IngredientLine(R.drawable.ic_check_circle_fill, MaterialTheme.colorScheme.primary, text)
        }

        section(key = "missing", title = R.string.recipe_missing, count = recipe.missingIngredients.size)
        if (recipe.missingIngredients.isEmpty()) {
            item(key = "nothing-missing") {
                Text(
                    text = stringResource(R.string.recipe_nothing_missing),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        itemsIndexed(recipe.missingIngredients, key = { i, _ -> "missing-$i" }) { _, text ->
            IngredientLine(R.drawable.ic_shopping_bag, MaterialTheme.colorScheme.secondary, text)
        }

        section(key = "steps", title = R.string.recipe_steps, count = null)
        itemsIndexed(recipe.steps, key = { i, _ -> "step-$i" }) { index, step ->
            StepItem(number = index + 1, step = step)
        }
    }
}

@Composable
private fun Hero(recipe: Recipe, imagePath: String?) {
    val spacing = MaterialTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
        RecipePhoto(
            imagePath = imagePath,
            // Mesmo ícone e cores do cartão da tela 3 (ids terminam com a posição: "...-1", "...-2").
            index = recipe.id.substringAfterLast('-').toIntOrNull()?.minus(1) ?: 0,
            height = 180.dp,
            modifier = Modifier.clip(MaterialTheme.shapes.large),
        )
        Text(
            text = recipe.name,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            TimeChip(recipe)
            DifficultyChip(recipe)
            ServingsChip(recipe)
        }
    }
}

private fun LazyListScope.section(key: String, title: Int, count: Int?) {
    item(key = key) {
        val spacing = MaterialTheme.spacing
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            if (count != null) {
                CountBadge(
                    if (count == 0) {
                        stringResource(R.string.ingredients_count_zero)
                    } else {
                        pluralStringResource(R.plurals.ingredients_count, count, count)
                    },
                )
            }
        }
    }
}

@Composable
private fun IngredientLine(@DrawableRes icon: Int, tint: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.size(MaterialTheme.spacing.sm + MaterialTheme.spacing.xs))
        Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun StepItem(number: Int, step: RecipeStep) {
    val spacing = MaterialTheme.spacing
    val stepLabel = stringResource(R.string.recipe_step_number, number)
    Row(modifier = Modifier.padding(vertical = spacing.xs)) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape)
                .clearAndSetSemantics { contentDescription = stepLabel },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
        Spacer(Modifier.size(spacing.sm + spacing.xs))
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            if (step.title.isNotBlank()) {
                Text(step.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            }
            Text(
                step.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NotFound(onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    val spacing = MaterialTheme.spacing
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(spacing.pageMargin),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.recipe_not_found),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.size(spacing.lg))
        Button(onClick = onBackClick, shape = CircleShape, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.action_back), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun RecipeDetailScreenPreview() {
    GeladeiraChefTheme {
        RecipeDetailScreen(uiState = RecipeDetailUiState.Ready(previewRecipes.first()), onBackClick = {})
    }
}
