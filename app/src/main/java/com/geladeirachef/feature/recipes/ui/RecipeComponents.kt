package com.geladeirachef.feature.recipes.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.geladeirachef.R
import com.geladeirachef.core.designsystem.theme.extendedColors
import com.geladeirachef.core.designsystem.theme.spacing
import com.geladeirachef.feature.recipes.domain.Recipe
import java.io.File

private val artIcons = listOf(R.drawable.ic_skillet, R.drawable.ic_restaurant_menu, R.drawable.ic_nutrition)

/**
 * Foto do prato (Stitch) gerada por IA, sobre a [RecipeArt]: enquanto [imagePath] é `null`,
 * ou se o arquivo não puder ser lido, aparece a área ilustrada com o ícone.
 */
@Composable
fun RecipePhoto(imagePath: String?, index: Int, height: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        RecipeArt(index = index, height = height)
        if (imagePath != null) {
            AsyncImage(
                model = File(imagePath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .testTag(RECIPE_PHOTO_TEST_TAG),
            )
        }
    }
}

/** Tag de teste da foto do prato. */
internal const val RECIPE_PHOTO_TEST_TAG = "recipe-photo"

/**
 * Área ilustrada usada enquanto a foto do prato não chega (ou se ela falhar):
 * degradê menta/pêssego do tema com um ícone de cozinha, variando por receita.
 */
@Composable
fun RecipeArt(index: Int, height: Dp, modifier: Modifier = Modifier) {
    val mint = MaterialTheme.extendedColors.mintWash
    val peach = MaterialTheme.extendedColors.peachWash
    val colors = if (index % 2 == 0) listOf(mint, peach) else listOf(peach, mint)
    val tint = if (index % 2 == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(Brush.linearGradient(colors)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(artIcons[index.mod(artIcons.size)]),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(36.dp),
            )
        }
    }
}

/** Selo pequeno com ícone e texto (tempo, dificuldade, porções). */
@Composable
fun MetaChip(@DrawableRes icon: Int, text: String, modifier: Modifier = Modifier) {
    val spacing = MaterialTheme.spacing
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.sm + spacing.xs / 2, vertical = spacing.xs + 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.size(spacing.xs + 2.dp))
            Text(text, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun TimeChip(recipe: Recipe) =
    MetaChip(R.drawable.ic_schedule, stringResource(R.string.recipe_minutes, recipe.prepTimeMinutes))

@Composable
fun DifficultyChip(recipe: Recipe) = MetaChip(R.drawable.ic_skillet, recipe.difficulty)

@Composable
fun ServingsChip(recipe: Recipe) =
    MetaChip(R.drawable.ic_group, pluralStringResource(R.plurals.recipe_servings, recipe.servings, recipe.servings))
