package com.geladeirachef.feature.ingredients.ui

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

/** Tela 2 do Stitch ("Ingredientes reconhecidos"). Provisória: o layout real vem na Fase 11. */
@Composable
fun IngredientsScreen(
    onSuggestRecipesClick: () -> Unit,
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
                text = stringResource(R.string.ingredients_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.placeholder_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onSuggestRecipesClick, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.ingredients_placeholder_next))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IngredientsScreenPreview() {
    GeladeiraChefTheme {
        IngredientsScreen(onSuggestRecipesClick = {})
    }
}
