package com.geladeirachef.feature.capture.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.geladeirachef.feature.capture.ui.CaptureRoute
import kotlinx.serialization.Serializable

/** Rota da tela 1 do Stitch ("Tela inicial"), destino inicial do app. */
@Serializable
data object CaptureDestination

fun NavGraphBuilder.captureScreen(onPhotoSelected: (photoUri: String) -> Unit) {
    composable<CaptureDestination> {
        CaptureRoute(onPhotoSelected = onPhotoSelected)
    }
}
