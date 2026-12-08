package com.geladeirachef.feature.capture.ui

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.geladeirachef.R

private val IMAGE_MIME_TYPES = arrayOf("image/*")

/** Liga a tela inicial ao [CaptureViewModel], à câmera do aparelho e ao seletor de arquivos. */
@Composable
fun CaptureRoute(
    onPhotoSelected: (photoUri: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CaptureViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val cameraUnavailableMessage = stringResource(R.string.capture_camera_unavailable)

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        viewModel.onPhotoCaptured(success)
    }
    // Seletor de arquivos do sistema (OPEN_DOCUMENT): abre direto com pastas como Downloads.
    // GetContent com image/* é redirecionado ao Photo Picker no Android 14+, que não mostra Downloads.
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        viewModel.onGalleryPhotoPicked(uri?.toString())
    }

    uiState.cameraRequest?.let { uri ->
        LaunchedEffect(uri) {
            try {
                cameraLauncher.launch(uri.toUri())
            } catch (_: ActivityNotFoundException) {
                viewModel.onCameraUnavailable()
            }
            viewModel.onCameraRequestHandled()
        }
    }

    uiState.selectedPhoto?.let { uri ->
        LaunchedEffect(uri) {
            viewModel.onPhotoSelectionHandled()
            onPhotoSelected(uri)
        }
    }

    if (uiState.showCameraUnavailable) {
        LaunchedEffect(Unit) {
            viewModel.onCameraUnavailableShown()
            snackbarHostState.showSnackbar(cameraUnavailableMessage)
        }
    }

    CaptureScreen(
        onTakePhotoClick = viewModel::onTakePhotoClick,
        onPickFromGalleryClick = {
            try {
                galleryLauncher.launch(IMAGE_MIME_TYPES)
            } catch (_: ActivityNotFoundException) {
                viewModel.onGalleryPhotoPicked(null)
            }
        },
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}
