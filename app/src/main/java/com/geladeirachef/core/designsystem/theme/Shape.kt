package com.geladeirachef.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Raios do Stitch: sm 8, DEFAULT 12, md 16, lg 20, xl 28 dp.
 * Pílulas (`full`) usam `CircleShape` direto nos botões e etiquetas.
 */
internal val GeladeiraChefShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
