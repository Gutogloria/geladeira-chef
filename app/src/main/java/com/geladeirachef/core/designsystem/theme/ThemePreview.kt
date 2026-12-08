package com.geladeirachef.core.designsystem.theme

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.geladeirachef.R

// Previews do tema. Os rótulos das amostras são nomes de tokens (identificadores de código),
// não textos de interface, por isso não vão para strings.xml.

@Composable
private fun ThemeShowcase(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val extended = MaterialTheme.extendedColors
    val type = MaterialTheme.typography
    val spacing = MaterialTheme.spacing
    val appName = stringResource(R.string.app_name)

    Surface(modifier = modifier, color = colors.background) {
        Column(
            modifier = Modifier.padding(spacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Text(appName, style = type.displaySmall, color = colors.onBackground)
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Swatch("primary", colors.primary)
                Swatch("pContainer", colors.primaryContainer)
                Swatch("secondary", colors.secondary)
                Swatch("sContainer", colors.secondaryContainer)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Swatch("surface", colors.surface)
                Swatch("lowest", colors.surfaceContainerLowest)
                Swatch("container", colors.surfaceContainer)
                Swatch("outlineV", colors.outlineVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Swatch("mintWash", extended.mintWash)
                Swatch("peachWash", extended.peachWash)
                Swatch("success", extended.success)
                Swatch("warning", extended.warning)
            }
            TypeSample("headlineMedium", type.headlineMedium)
            TypeSample("titleLarge", type.titleLarge)
            TypeSample("bodyLarge", type.bodyLarge)
            TypeSample("labelLarge", type.labelLarge)
            TypeSample("labelSmall", type.labelSmall)
        }
    }
}

@Composable
private fun Swatch(name: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(color, MaterialTheme.shapes.small)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small),
        )
        Text(name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TypeSample(name: String, style: TextStyle, modifier: Modifier = Modifier) {
    Text(
        text = "$name · ${stringResource(R.string.app_name)}",
        modifier = modifier,
        style = style,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Preview(name = "Tema claro", showBackground = true, widthDp = 360)
@Composable
private fun ThemeLightPreview() {
    GeladeiraChefTheme(darkTheme = false) { ThemeShowcase() }
}

@Preview(
    name = "Tema escuro",
    showBackground = true,
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun ThemeDarkPreview() {
    GeladeiraChefTheme(darkTheme = true) { ThemeShowcase() }
}
