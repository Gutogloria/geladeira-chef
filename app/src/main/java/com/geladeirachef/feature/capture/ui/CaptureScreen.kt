package com.geladeirachef.feature.capture.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.geladeirachef.R
import com.geladeirachef.core.designsystem.theme.GeladeiraChefTheme
import com.geladeirachef.core.designsystem.theme.extendedColors
import com.geladeirachef.core.designsystem.theme.spacing

/** Tela 1 do Stitch ("Tela inicial"): escolher entre tirar uma foto ou usar uma da galeria. */
@Composable
fun CaptureScreen(
    onTakePhotoClick: () -> Unit,
    onPickFromGalleryClick: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val spacing = MaterialTheme.spacing
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .pastelBackground(),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.pageMargin, vertical = spacing.md),
        ) {
            BrandHeader()
            Spacer(Modifier.weight(1f).heightIn(min = spacing.xl))
            Hero()
            Spacer(Modifier.size(spacing.xl))
            Button(
                onClick = onTakePhotoClick,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp),
            ) {
                Icon(painterResource(R.drawable.ic_photo_camera), contentDescription = null)
                Spacer(Modifier.size(spacing.sm + spacing.xs))
                Text(stringResource(R.string.capture_take_photo), style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.size(spacing.sm + spacing.xs))
            OutlinedButton(
                onClick = onPickFromGalleryClick,
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_photo_library),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                )
                Spacer(Modifier.size(spacing.sm + spacing.xs))
                Text(stringResource(R.string.capture_pick_gallery), style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.weight(1f).heightIn(min = spacing.xl))
            StepsFooter()
        }
    }
}

/** Degradê pastel do Stitch: brilho pêssego no canto superior direito e menta à esquerda. */
@Composable
private fun Modifier.pastelBackground(): Modifier {
    val peach = MaterialTheme.extendedColors.peachWash
    val mint = MaterialTheme.extendedColors.mintWash
    val background = MaterialTheme.colorScheme.background
    return drawBehind {
        drawRect(Brush.verticalGradient(listOf(mint, background, background)))
        drawRect(
            Brush.radialGradient(
                colors = listOf(peach, Color.Transparent),
                center = Offset(size.width * 0.88f, size.height * 0.12f),
                radius = size.maxDimension * 0.5f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                colors = listOf(mint, Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.18f),
                radius = size.maxDimension * 0.45f,
            ),
        )
    }
}

@Composable
private fun BrandHeader() {
    val spacing = MaterialTheme.spacing
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_kitchen),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.size(spacing.sm + spacing.xs))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Text(
                text = stringResource(R.string.capture_badge_practical),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = spacing.sm + spacing.xs, vertical = spacing.xs + 2.dp),
            )
        }
    }
}

@Composable
private fun Hero() {
    val spacing = MaterialTheme.spacing
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.extendedColors.peachWash) {
            Row(
                modifier = Modifier.padding(horizontal = spacing.sm + spacing.xs, vertical = spacing.xs + 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_auto_awesome),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.size(spacing.xs + 2.dp))
                Text(
                    text = stringResource(R.string.capture_badge_fast),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
        Spacer(Modifier.size(spacing.lg))
        Text(
            text = stringResource(R.string.capture_headline),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.size(spacing.md))
        Text(
            text = stringResource(R.string.capture_supporting),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun StepsFooter() {
    val spacing = MaterialTheme.spacing
    Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.size(spacing.md))
        Row(Modifier.fillMaxWidth()) {
            FooterStep(R.drawable.ic_photo_camera, R.string.capture_step_photo, MaterialTheme.colorScheme.primary)
            FooterStep(R.drawable.ic_checklist, R.string.capture_step_confirm, MaterialTheme.colorScheme.secondary)
            FooterStep(R.drawable.ic_skillet, R.string.capture_step_cook, MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun RowScope.FooterStep(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    tint: Color,
) {
    val painter: Painter = painterResource(icon)
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs),
    ) {
        Icon(painter = painter, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun CaptureScreenPreview() {
    GeladeiraChefTheme {
        CaptureScreen(onTakePhotoClick = {}, onPickFromGalleryClick = {})
    }
}
