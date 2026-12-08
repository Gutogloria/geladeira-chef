package com.geladeirachef.feature.capture.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.geladeirachef.feature.capture.domain.PhotoStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * Estado da tela inicial. Os pedidos únicos (abrir a câmera, ir para a tela 2, avisar que não há câmera)
 * ficam no estado e a tela confirma quando os tratou.
 */
data class CaptureUiState(
    /** URI onde a câmera deve gravar; não nulo enquanto a câmera precisa ser aberta. */
    val cameraRequest: String? = null,
    /** Foto escolhida, pronta para a análise; não nulo até a navegação acontecer. */
    val selectedPhoto: String? = null,
    val showCameraUnavailable: Boolean = false,
)

@HiltViewModel
class CaptureViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val photoStorage: PhotoStorage,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CaptureUiState())
    val uiState: StateFlow<CaptureUiState> = _uiState.asStateFlow()

    fun onTakePhotoClick() {
        val uri = photoStorage.createCaptureUri()
        // Guardado para sobreviver à morte do processo enquanto o app de câmera está aberto.
        savedStateHandle[KEY_PENDING_CAPTURE] = uri
        _uiState.update { it.copy(cameraRequest = uri) }
    }

    fun onCameraRequestHandled() {
        _uiState.update { it.copy(cameraRequest = null) }
    }

    fun onCameraUnavailable() {
        savedStateHandle.remove<String>(KEY_PENDING_CAPTURE)
        _uiState.update { it.copy(showCameraUnavailable = true) }
    }

    fun onCameraUnavailableShown() {
        _uiState.update { it.copy(showCameraUnavailable = false) }
    }

    fun onPhotoCaptured(success: Boolean) {
        val uri = savedStateHandle.remove<String>(KEY_PENDING_CAPTURE)
        if (success && uri != null) {
            _uiState.update { it.copy(selectedPhoto = uri) }
        }
    }

    fun onGalleryPhotoPicked(uri: String?) {
        if (uri != null) {
            _uiState.update { it.copy(selectedPhoto = uri) }
        }
    }

    fun onPhotoSelectionHandled() {
        _uiState.update { it.copy(selectedPhoto = null) }
    }

    private companion object {
        const val KEY_PENDING_CAPTURE = "pending_capture_uri"
    }
}
