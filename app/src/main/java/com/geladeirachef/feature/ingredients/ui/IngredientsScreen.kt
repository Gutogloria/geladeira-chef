package com.geladeirachef.feature.ingredients.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.geladeirachef.R
import com.geladeirachef.core.common.AiFailure
import com.geladeirachef.core.designsystem.component.CountBadge
import com.geladeirachef.core.designsystem.component.ErrorState
import com.geladeirachef.core.designsystem.component.LoadingState
import com.geladeirachef.core.designsystem.component.StepTopBar
import com.geladeirachef.core.designsystem.component.userMessageRes
import com.geladeirachef.core.designsystem.theme.GeladeiraChefTheme
import com.geladeirachef.core.designsystem.theme.extendedColors
import com.geladeirachef.core.designsystem.theme.spacing

/** Tela 2 do Stitch ("Ingredientes reconhecidos"): conferir e editar a lista antes das receitas. */
@Composable
fun IngredientsScreen(
    uiState: IngredientsUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onNewIngredientChange: (String) -> Unit,
    onAddIngredientClick: () -> Unit,
    onRemoveIngredientClick: (String) -> Unit,
    onSuggestRecipesClick: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            StepTopBar(
                step = 2,
                title = stringResource(R.string.ingredients_title),
                backContentDescription = stringResource(R.string.cd_back_to_capture),
                onBackClick = onBackClick,
            ) {
                if (uiState is IngredientsUiState.Ready) {
                    CountBadge(ingredientCountText(uiState.ingredients.size))
                }
            }
        },
        bottomBar = {
            if (uiState is IngredientsUiState.Ready) {
                SuggestRecipesBar(
                    enabled = uiState.canSuggestRecipes,
                    onClick = { onSuggestRecipesClick(uiState.ingredients) },
                )
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            IngredientsUiState.Loading -> LoadingState(
                message = stringResource(R.string.ingredients_loading),
                modifier = contentModifier,
            )

            is IngredientsUiState.Error -> ErrorState(
                message = stringResource(uiState.failure.userMessageRes()),
                onRetryClick = onRetryClick,
                modifier = contentModifier,
            )

            is IngredientsUiState.Ready -> IngredientList(
                state = uiState,
                onNewIngredientChange = onNewIngredientChange,
                onAddIngredientClick = onAddIngredientClick,
                onRemoveIngredientClick = onRemoveIngredientClick,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun ingredientCountText(count: Int): String =
    if (count == 0) {
        stringResource(R.string.ingredients_count_zero)
    } else {
        pluralStringResource(R.plurals.ingredients_count, count, count)
    }

@Composable
private fun IngredientList(
    state: IngredientsUiState.Ready,
    onNewIngredientChange: (String) -> Unit,
    onAddIngredientClick: () -> Unit,
    onRemoveIngredientClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = spacing.pageMargin, vertical = spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm + spacing.xs),
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Text(
                    text = stringResource(R.string.ingredients_headline),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = stringResource(R.string.ingredients_supporting),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item(key = "add") {
            AddIngredientRow(
                text = state.newIngredient,
                onTextChange = onNewIngredientChange,
                onAddClick = onAddIngredientClick,
                modifier = Modifier.padding(top = spacing.sm, bottom = spacing.sm),
            )
        }
        if (state.ingredients.isEmpty()) {
            item(key = "empty") {
                Text(
                    text = stringResource(R.string.ingredients_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = spacing.md),
                )
            }
        }
        itemsIndexed(state.ingredients, key = { _, name -> name }) { index, name ->
            IngredientItem(
                name = name,
                emoji = state.emojis[name],
                highlightSecondary = index % 2 == 1,
                onRemoveClick = { onRemoveIngredientClick(name) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Composable
private fun AddIngredientRow(
    text: String,
    onTextChange: (String) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Text(
            text = stringResource(R.string.ingredients_add_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = { Text(stringResource(R.string.ingredients_add_placeholder)) },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_add_circle),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge,
                shape = MaterialTheme.shapes.small,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { onAddClick() }),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            )
            Button(
                onClick = onAddClick,
                enabled = text.isNotBlank(),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.extendedColors.peachWash,
                    contentColor = MaterialTheme.colorScheme.secondary,
                ),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.ingredients_add_button), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun IngredientItem(
    name: String,
    emoji: String?,
    highlightSecondary: Boolean,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 56.dp)
                .padding(start = spacing.md, end = spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                if (emoji != null) {
                    // Decorativo para o leitor de tela (o nome ao lado já diz o que é); a tag serve aos testes.
                    Text(
                        text = emoji,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.clearAndSetSemantics { testTag = emojiTestTag(emoji) },
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_nutrition),
                        contentDescription = null,
                        tint = if (highlightSecondary) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(Modifier.size(spacing.sm + spacing.xs))
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onRemoveClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.ingredients_remove, name),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/** Tag de teste do emoji de um ingrediente. */
internal fun emojiTestTag(emoji: String) = "ingredient-emoji-$emoji"

@Composable
private fun SuggestRecipesBar(enabled: Boolean, onClick: () -> Unit) {
    val spacing = MaterialTheme.spacing
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Button(
                onClick = onClick,
                enabled = enabled,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.pageMargin, vertical = spacing.md)
                    .heightIn(min = 52.dp),
            ) {
                Icon(painterResource(R.drawable.ic_restaurant_menu), contentDescription = null)
                Spacer(Modifier.size(spacing.sm + spacing.xs))
                Text(stringResource(R.string.ingredients_suggest_recipes), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun IngredientsScreenReadyPreview() {
    GeladeiraChefTheme {
        IngredientsScreen(
            uiState = IngredientsUiState.Ready(
                ingredients = listOf("Ovos", "Tomate", "Queijo muçarela", "Cebola"),
                emojis = mapOf("Ovos" to "🥚", "Tomate" to "🍅", "Queijo muçarela" to "🧀"),
            ),
            onBackClick = {}, onRetryClick = {}, onNewIngredientChange = {},
            onAddIngredientClick = {}, onRemoveIngredientClick = {}, onSuggestRecipesClick = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 600)
@Composable
private fun IngredientsScreenErrorPreview() {
    GeladeiraChefTheme {
        IngredientsScreen(
            uiState = IngredientsUiState.Error(AiFailure.NoInternet()),
            onBackClick = {}, onRetryClick = {}, onNewIngredientChange = {},
            onAddIngredientClick = {}, onRemoveIngredientClick = {}, onSuggestRecipesClick = {},
        )
    }
}
