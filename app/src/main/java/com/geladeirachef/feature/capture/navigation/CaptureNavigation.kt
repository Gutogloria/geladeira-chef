package com.geladeirachef.feature.capture.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.geladeirachef.feature.capture.ui.CaptureScreen
import kotlinx.serialization.Serializable

/** Rota da tela 1 do Stitch ("Tela inicial"), destino inicial do app. */
@Serializable
data object CaptureDestination

fun NavGraphBuilder.captureScreen(onContinue: () -> Unit) {
    composable<CaptureDestination> {
        CaptureScreen(onContinueClick = onContinue)
    }
}
