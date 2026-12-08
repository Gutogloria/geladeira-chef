package com.geladeirachef.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.geladeirachef.R

/** Títulos: Gilda Display, sempre regular (o Stitch proíbe negrito e itálico). */
val GildaDisplay = FontFamily(
    Font(R.font.gilda_display_regular, FontWeight.Normal),
)

/** Texto funcional: Inter variável; cada peso ajusta o eixo `wght` do mesmo arquivo. */
val Inter = FontFamily(
    interWeight(FontWeight.Normal),
    interWeight(FontWeight.Medium),
    interWeight(FontWeight.SemiBold),
)

private fun interWeight(weight: FontWeight) = Font(
    resId = R.font.inter_variable,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

private fun style(
    family: FontFamily,
    weight: FontWeight,
    size: TextUnit,
    lineHeight: TextUnit,
    letterSpacing: TextUnit = 0.sp,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
)

/** Tokens de tipografia do Stitch mapeados nos papéis do Material 3 (tabela no plano da Fase 3). */
internal val GeladeiraChefTypography = Typography(
    displayLarge = style(GildaDisplay, FontWeight.Normal, 44.sp, 48.sp, (-0.5).sp),
    displayMedium = style(GildaDisplay, FontWeight.Normal, 34.sp, 40.sp, (-0.25).sp),
    displaySmall = style(GildaDisplay, FontWeight.Normal, 32.sp, 36.sp, (-0.25).sp),
    headlineLarge = style(GildaDisplay, FontWeight.Normal, 28.sp, 34.sp, (-0.2).sp),
    headlineMedium = style(GildaDisplay, FontWeight.Normal, 24.sp, 30.sp, (-0.1).sp),
    headlineSmall = style(GildaDisplay, FontWeight.Normal, 22.sp, 28.sp),
    titleLarge = style(Inter, FontWeight.SemiBold, 20.sp, 26.sp, (-0.1).sp),
    titleMedium = style(Inter, FontWeight.SemiBold, 16.sp, 22.sp),
    titleSmall = style(Inter, FontWeight.SemiBold, 14.sp, 20.sp),
    bodyLarge = style(Inter, FontWeight.Normal, 16.sp, 24.sp),
    bodyMedium = style(Inter, FontWeight.Normal, 14.sp, 20.sp),
    bodySmall = style(Inter, FontWeight.Normal, 12.sp, 16.sp),
    labelLarge = style(Inter, FontWeight.SemiBold, 15.sp, 20.sp),
    labelMedium = style(Inter, FontWeight.Medium, 13.sp, 18.sp, 0.1.sp),
    labelSmall = style(Inter, FontWeight.Medium, 12.sp, 16.sp, 0.2.sp),
)
