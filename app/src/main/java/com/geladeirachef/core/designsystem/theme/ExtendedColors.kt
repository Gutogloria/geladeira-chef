package com.geladeirachef.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Cores do Stitch que não têm papel no Material 3.
 * - `mintWash` / `peachWash`: fundos suaves de etiquetas (tempo de preparo, dificuldade).
 * - `success`: ingredientes que o usuário já tem.
 * - `warning`: ingredientes que faltam.
 */
@Immutable
data class ExtendedColors(
    val mintWash: Color,
    val peachWash: Color,
    val success: Color,
    val onSuccess: Color,
    val warning: Color,
    val onWarning: Color,
)

internal val LightExtendedColors = ExtendedColors(
    mintWash = Color(0xFFE9F4E8),
    peachWash = Color(0xFFFFEDE6),
    success = Color(0xFF1C6C41),
    onSuccess = Color(0xFFFFFFFF),
    warning = Color(0xFFC85307),
    onWarning = Color(0xFF070707),
)

internal val DarkExtendedColors = ExtendedColors(
    mintWash = Color(0xFF00391D),
    peachWash = Color(0xFF571F00),
    success = Color(0xFF8AD7A3),
    onSuccess = Color(0xFF00391D),
    warning = Color(0xFFFFB694),
    onWarning = Color(0xFF571F00),
)

internal val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

/** Cores extras do tema atual, ao lado de `MaterialTheme.colorScheme`. */
val MaterialTheme.extendedColors: ExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalExtendedColors.current
