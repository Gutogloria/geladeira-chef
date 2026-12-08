package com.geladeirachef.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.ResourceFont
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GeladeiraChefThemeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var colors: ColorScheme
    private lateinit var extended: ExtendedColors
    private lateinit var typography: Typography
    private lateinit var spacing: Spacing

    private fun capture(darkTheme: Boolean, dynamicColor: Boolean = false) {
        composeRule.setContent {
            GeladeiraChefTheme(darkTheme = darkTheme, dynamicColor = dynamicColor) {
                colors = MaterialTheme.colorScheme
                extended = MaterialTheme.extendedColors
                typography = MaterialTheme.typography
                spacing = MaterialTheme.spacing
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun temaClaroUsaAsCoresDoStitch() {
        capture(darkTheme = false)

        assertEquals(Color(0xFF00552E), colors.primary)
        assertEquals(Color(0xFFA14000), colors.secondary)
        assertEquals(Color(0xFFFAF9F5), colors.background)
        assertEquals(Color(0xFFFFFFFF), colors.surfaceContainerLowest)
        assertEquals(Color(0xFFBFC9BF), colors.outlineVariant)
        assertEquals(Color(0xFFE9F4E8), extended.mintWash)
        assertEquals(Color(0xFFFFEDE6), extended.peachWash)
    }

    @Test
    fun temaEscuroUsaAsCoresDerivadas() {
        capture(darkTheme = true)

        assertEquals(Color(0xFF8ED6A4), colors.primary)
        assertEquals(Color(0xFFFFB694), colors.secondary)
        assertEquals(Color(0xFF121412), colors.background)
        assertEquals(Color(0xFFE3E2DF), colors.onBackground)
        assertEquals(Color(0xFF00391D), extended.mintWash)
    }

    @Test
    fun corDinamicaDesligadaMantemAsCoresDoStitch() {
        capture(darkTheme = false, dynamicColor = false)

        assertEquals(Color(0xFF00552E), colors.primary)
    }

    @Test
    fun titulosUsamGildaDisplayETextoUsaInter() {
        capture(darkTheme = false)

        assertEquals(GildaDisplay, typography.displaySmall.fontFamily)
        assertEquals(GildaDisplay, typography.headlineMedium.fontFamily)
        assertEquals(Inter, typography.bodyLarge.fontFamily)
        assertEquals(Inter, typography.labelLarge.fontFamily)
    }

    // Sem o eixo "wght" explícito, o Android usava o peso padrão do arquivo variável
    // e todo texto em Inter saía regular (bug encontrado na Fase 4).
    @Test
    fun interAplicaCadaPesoNoEixoWghtDoArquivoVariavel() {
        val fonts = (Inter as FontListFontFamily).fonts.map { it as ResourceFont }

        assertEquals(
            listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold),
            fonts.map { it.weight },
        )
        fonts.forEach { font ->
            val wght = font.variationSettings.settings.single { it.axisName == "wght" }
            assertEquals(font.weight.weight.toFloat(), wght.toVariationValue(null), 0f)
        }
    }

    @Test
    fun espacamentosSaoOsDoStitch() {
        capture(darkTheme = false)

        assertEquals(Spacing(), spacing)
        assertEquals(20f, spacing.pageMargin.value)
    }
}
