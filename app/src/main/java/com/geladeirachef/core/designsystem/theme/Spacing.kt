package com.geladeirachef.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Espaçamentos do Stitch, em múltiplos de 4 dp. */
@Immutable
data class Spacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val section: Dp = 40.dp,
    val pageMargin: Dp = 20.dp,
)

internal val LocalSpacing = staticCompositionLocalOf { Spacing() }

/** Espaçamentos do tema atual, ao lado de `MaterialTheme.shapes`. */
val MaterialTheme.spacing: Spacing
    @Composable
    @ReadOnlyComposable
    get() = LocalSpacing.current
