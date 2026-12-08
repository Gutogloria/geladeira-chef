package com.geladeirachef.feature.capture.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.geladeirachef.R
import com.geladeirachef.core.designsystem.theme.GeladeiraChefTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CaptureScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun text(id: Int): String = context.getString(id)

    @Test
    fun mostraOConteudoDoStitchEDisparaCameraEGaleria() {
        var camera = 0
        var gallery = 0
        composeRule.setContent {
            GeladeiraChefTheme {
                CaptureScreen(onTakePhotoClick = { camera++ }, onPickFromGalleryClick = { gallery++ })
            }
        }

        composeRule.onNodeWithText(text(R.string.capture_headline)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.capture_badge_fast)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.capture_step_cook)).performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText(text(R.string.capture_take_photo)).performScrollTo().performClick()
        composeRule.onNodeWithText(text(R.string.capture_pick_gallery)).performScrollTo().performClick()

        assertEquals(1, camera)
        assertEquals(1, gallery)
    }
}
