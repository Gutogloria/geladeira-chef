package com.geladeirachef.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/*
 * Cores do design system "Geladeira Chef" do Stitch.
 * Claro: valores exatos do Stitch. Escuro: derivado das mesmas cores-chave com as paletas
 * tonais do Material 3 (detalhes em specs/2026-12-08-tema/plano.md).
 */

internal val LightColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF00552E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF1F6E43),
    onPrimaryContainer = Color(0xFFFFFFFF),
    inversePrimary = Color(0xFF8ED6A4),
    secondary = Color(0xFFA14000),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDBCC),
    onSecondaryContainer = Color(0xFF571F00),
    tertiary = Color(0xFF7B313A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDADB),
    onTertiaryContainer = Color(0xFF3E030F),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFFAF9F5),
    onBackground = Color(0xFF1B1C1A),
    surface = Color(0xFFFAF9F5),
    onSurface = Color(0xFF1B1C1A),
    surfaceVariant = Color(0xFFDBE5DA),
    onSurfaceVariant = Color(0xFF404941),
    surfaceTint = Color(0xFF00552E),
    inverseSurface = Color(0xFF2F312E),
    inverseOnSurface = Color(0xFFF2F1ED),
    outline = Color(0xFF707A70),
    outlineVariant = Color(0xFFBFC9BF),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFDBDAD6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F4F0),
    surfaceContainer = Color(0xFFEFEEEA),
    surfaceContainerHigh = Color(0xFFE9E8E4),
    surfaceContainerHighest = Color(0xFFE3E2DF),
)

internal val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF8ED6A4),
    onPrimary = Color(0xFF00391D),
    primaryContainer = Color(0xFF00522C),
    onPrimaryContainer = Color(0xFFA9F3BE),
    inversePrimary = Color(0xFF226B42),
    secondary = Color(0xFFFFB694),
    onSecondary = Color(0xFF571F00),
    secondaryContainer = Color(0xFF7B2F00),
    onSecondaryContainer = Color(0xFFFFDBCC),
    tertiary = Color(0xFFFFB2B7),
    onTertiary = Color(0xFF5B1822),
    tertiaryContainer = Color(0xFF782E38),
    onTertiaryContainer = Color(0xFFFFDADB),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690004),
    errorContainer = Color(0xFF930009),
    onErrorContainer = Color(0xFFFFDAD5),
    background = Color(0xFF121412),
    onBackground = Color(0xFFE3E2DF),
    surface = Color(0xFF121412),
    onSurface = Color(0xFFE3E2DF),
    surfaceVariant = Color(0xFF404941),
    onSurfaceVariant = Color(0xFFBFC9BF),
    surfaceTint = Color(0xFF8ED6A4),
    inverseSurface = Color(0xFFE3E2DF),
    inverseOnSurface = Color(0xFF2F312E),
    outline = Color(0xFF89938A),
    outlineVariant = Color(0xFF404941),
    surfaceBright = Color(0xFF383937),
    surfaceDim = Color(0xFF121412),
    surfaceContainerLowest = Color(0xFF0D0F0D),
    surfaceContainerLow = Color(0xFF1B1C1A),
    surfaceContainer = Color(0xFF1F201E),
    surfaceContainerHigh = Color(0xFF292A28),
    surfaceContainerHighest = Color(0xFF343533),
)
