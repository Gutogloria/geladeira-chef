package com.geladeirachef.feature.recipes.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.geladeirachef.R
import com.geladeirachef.core.designsystem.theme.GeladeiraChefTheme
import com.geladeirachef.core.designsystem.theme.spacing

/** Id fixo usado pela tela provisória até as receitas virem do Gemini (Fase 14). */
internal const val PLACEHOLDER_RECIPE_ID = "exemplo"

/** Tela 3 do Stitch ("Receitas sugeridas"). Provisória: o layout real vem na Fase 15. */
@Composable
fun RecipesScreen(
    onRecipeClick: (recipeId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(spacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Text(
                text = stringResource(R.string.recipes_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.placeholder_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = { onRecipeClick(PLACEHOLDER_RECIPE_ID) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.recipes_placeholder_next))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RecipesScreenPreview() {
    GeladeiraChefTheme {
        RecipesScreen(onRecipeClick = {})
    }
}
