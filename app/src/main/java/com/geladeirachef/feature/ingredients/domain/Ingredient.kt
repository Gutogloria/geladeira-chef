package com.geladeirachef.feature.ingredients.domain

/**
 * Ingrediente reconhecido na foto.
 *
 * @property emoji emoji que representa o alimento (🥔, 🫑...), ou `null` para usar o ícone genérico.
 */
data class Ingredient(
    val name: String,
    val emoji: String? = null,
)

/** Aceita só emojis de verdade, para a lista não mostrar texto solto no lugar do ícone. */
object IngredientEmoji {
    // Um emoji com modificadores (tom de pele, ZWJ, seletor de variação) cabe com folga aqui.
    private const val MAX_CODE_POINTS = 10

    private const val ZERO_WIDTH_JOINER = 0x200D
    private const val VARIATION_SELECTOR_16 = 0xFE0F
    private const val COMBINING_KEYCAP = 0x20E3
    private val SKIN_TONES = 0x1F3FB..0x1F3FF
    private val TAGS = 0xE0020..0xE007F

    /** Devolve o emoji sem espaços, ou `null` se vier vazio, longo demais ou com algo que não é emoji. */
    fun validOrNull(raw: String?): String? {
        val emoji = raw?.trim().orEmpty()
        if (emoji.isEmpty()) return null
        val codePoints = emoji.codePoints().toArray()
        if (codePoints.size > MAX_CODE_POINTS) return null
        val allowed = codePoints.all { cp ->
            Character.getType(cp) == Character.OTHER_SYMBOL.toInt() ||
                cp == ZERO_WIDTH_JOINER || cp == VARIATION_SELECTOR_16 || cp == COMBINING_KEYCAP ||
                cp in SKIN_TONES || cp in TAGS
        }
        val hasSymbol = codePoints.any { Character.getType(it) == Character.OTHER_SYMBOL.toInt() }
        return if (allowed && hasSymbol) emoji else null
    }
}
